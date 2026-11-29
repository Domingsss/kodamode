package com.kodora.app.features.auth.viewmodel

import androidx.lifecycle.ViewModel
import com.kodora.app.features.auth.model.AuthStep
import com.kodora.app.features.auth.model.AuthStorage
import com.kodora.app.features.auth.model.DailyStudyOption
import com.kodora.app.features.auth.model.DiscoverySource
import com.kodora.app.features.auth.model.LanguageLevel
import com.kodora.app.features.auth.model.LearningGoal
import com.kodora.app.features.auth.model.Occupation
import com.kodora.app.features.auth.model.OnboardingDraft
import com.kodora.app.features.auth.model.PersonalInfoDraft
import com.kodora.app.features.auth.model.REGISTRATION_STEPS
import com.kodora.app.features.auth.model.StoredUser
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.TechArea
import com.kodora.app.features.auth.model.TransitionDirection
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.auth.model.languagesForTechArea
import com.kodora.app.features.auth.model.normalizeEmail
import com.kodora.app.features.auth.model.validatePersonalInfo
import com.kodora.app.features.auth.model.validateProfileStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class AuthUiState(
    val step: AuthStep = AuthStep.WELCOME,
    val transitionDirection: TransitionDirection = TransitionDirection.FORWARD,
    val currentUser: UserProfile? = null,
    val personalInfo: PersonalInfoDraft = PersonalInfoDraft(),
    val onboarding: OnboardingDraft = OnboardingDraft(),
    val error: String? = null,
)

class AuthViewModel(
    private val storage: AuthStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(currentUser = restoreSession()),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun goToWelcome() {
        _uiState.update {
            it.copy(
                step = AuthStep.WELCOME,
                transitionDirection = TransitionDirection.BACKWARD,
                error = null,
            )
        }
    }

    fun goToLogin() {
        _uiState.update { state ->
            val direction = if (state.step == AuthStep.WELCOME) {
                TransitionDirection.FORWARD
            } else {
                TransitionDirection.BACKWARD
            }
            state.copy(
                step = AuthStep.LOGIN,
                transitionDirection = direction,
                error = null,
            )
        }
    }

    fun goToRegisterInfo() {
        _uiState.update {
            it.copy(
                step = AuthStep.REGISTER_INFO,
                transitionDirection = TransitionDirection.FORWARD,
                error = null,
            )
        }
    }

    fun goBackStep() {
        val currentStep = _uiState.value.step
        if (currentStep == AuthStep.LOGIN) {
            goToWelcome()
            return
        }

        val index = REGISTRATION_STEPS.indexOf(currentStep)
        if (index <= 0) {
            goToLogin()
            return
        }

        _uiState.update {
            it.copy(
                step = REGISTRATION_STEPS[index - 1],
                transitionDirection = TransitionDirection.BACKWARD,
                error = null,
            )
        }
    }

    fun updatePersonalInfo(transform: (PersonalInfoDraft) -> PersonalInfoDraft) {
        _uiState.update {
            it.copy(
                personalInfo = transform(it.personalInfo),
                error = null,
            )
        }
    }

    fun updateAge(age: String) = updateOnboarding { it.copy(age = age) }

    fun selectOccupation(occupation: Occupation) =
        updateOnboarding { it.copy(occupation = occupation) }

    fun updateOccupationDetail(detail: String) =
        updateOnboarding { it.copy(occupationDetail = detail) }

    fun selectDiscoverySource(source: DiscoverySource) =
        updateOnboarding { it.copy(discoverySource = source) }

    fun selectTechArea(area: TechArea) {
        _uiState.update { state ->
            val allowedLanguages = languagesForTechArea(area)
            val currentLang = state.onboarding.targetLanguage
            val keepLanguage = currentLang != null && currentLang in allowedLanguages

            state.copy(
                onboarding = state.onboarding.copy(
                    techArea = area,
                    targetLanguage = if (keepLanguage) currentLang else null,
                    languageLevel = if (keepLanguage) state.onboarding.languageLevel else null,
                ),
                error = null,
            )
        }
    }

    fun selectTargetLanguage(language: TargetLanguage) =
        updateOnboarding { it.copy(targetLanguage = language) }

    fun selectLanguageLevel(level: LanguageLevel) =
        updateOnboarding { it.copy(languageLevel = level) }

    fun selectLearningGoal(goal: LearningGoal) =
        updateOnboarding { it.copy(learningGoal = goal) }

    fun selectDailyStudyOption(option: DailyStudyOption) =
        updateOnboarding { it.copy(dailyStudyOption = option) }

    fun advanceRegistrationStep(): Boolean {
        val state = _uiState.value
        val onboarding = state.onboarding

        return when (state.step) {
            AuthStep.REGISTER_INFO -> {
                val validationError = validatePersonalInfo(state.personalInfo, storage.getUsers())
                if (validationError != null) {
                    setError(validationError)
                    false
                } else {
                    goToStep(AuthStep.REGISTER_PROFILE)
                    true
                }
            }
            AuthStep.REGISTER_PROFILE -> {
                val validationError = validateProfileStep(onboarding.age, onboarding.occupation)
                if (validationError != null) {
                    setError(validationError)
                    false
                } else {
                    goToStep(AuthStep.REGISTER_DISCOVERY)
                    true
                }
            }
            AuthStep.REGISTER_DISCOVERY -> {
                if (onboarding.discoverySource == null) {
                    setError("Selecione como você conheceu o Kodora.")
                    false
                } else {
                    goToStep(AuthStep.REGISTER_AREA)
                    true
                }
            }
            AuthStep.REGISTER_AREA -> {
                if (onboarding.techArea == null) {
                    setError("Selecione a área de tecnologia com a qual você mais se identifica.")
                    false
                } else {
                    goToStep(AuthStep.REGISTER_LANGUAGE)
                    true
                }
            }
            AuthStep.REGISTER_LANGUAGE -> {
                if (onboarding.targetLanguage == null) {
                    setError("Escolha a linguagem que você deseja aprender.")
                    false
                } else {
                    goToStep(AuthStep.REGISTER_LEVEL)
                    true
                }
            }
            AuthStep.REGISTER_LEVEL -> {
                if (onboarding.languageLevel == null) {
                    setError("Informe o seu nível atual nessa linguagem.")
                    false
                } else {
                    goToStep(AuthStep.REGISTER_GOAL)
                    true
                }
            }
            AuthStep.REGISTER_GOAL -> {
                if (onboarding.learningGoal == null) {
                    setError("Selecione o principal motivo para aprender essa linguagem.")
                    false
                } else {
                    goToStep(AuthStep.REGISTER_DAILY_GOAL)
                    true
                }
            }
            AuthStep.REGISTER_DAILY_GOAL -> completeRegistration()
            AuthStep.WELCOME, AuthStep.LOGIN -> false
        }
    }

    fun completeRegistration(): Boolean {
        val state = _uiState.value
        val onboarding = state.onboarding
        val dailyStudy = onboarding.dailyStudyOption
        if (dailyStudy == null) {
            setError("Escolha quanto tempo você quer estudar por dia.")
            return false
        }

        val existingUsers = storage.getUsers()
        val personalError = validatePersonalInfo(state.personalInfo, existingUsers)
        if (personalError != null) {
            _uiState.update {
                it.copy(
                    step = AuthStep.REGISTER_INFO,
                    transitionDirection = TransitionDirection.BACKWARD,
                    error = personalError,
                )
            }
            return false
        }

        val age = onboarding.age.trim().toIntOrNull()
        val occupation = onboarding.occupation
        val discoverySource = onboarding.discoverySource
        val techArea = onboarding.techArea
        val targetLanguage = onboarding.targetLanguage
        val languageLevel = onboarding.languageLevel
        val learningGoal = onboarding.learningGoal

        if (
            age == null ||
            occupation == null ||
            discoverySource == null ||
            techArea == null ||
            targetLanguage == null ||
            languageLevel == null ||
            learningGoal == null
        ) {
            setError("Complete todas as etapas do cadastro antes de continuar.")
            return false
        }

        val profile = UserProfile(
            id = UUID.randomUUID().toString(),
            name = state.personalInfo.name.trim(),
            email = normalizeEmail(state.personalInfo.email),
            age = age,
            occupation = occupation,
            occupationDetail = onboarding.occupationDetail.trim().ifBlank { null },
            discoverySource = discoverySource,
            techArea = techArea,
            targetLanguage = targetLanguage,
            languageLevel = languageLevel,
            learningGoal = learningGoal,
            dailyStudyMinutes = dailyStudy.minutes,
        )

        val storedUser = StoredUser(profile = profile, password = state.personalInfo.password)
        storage.saveUsers(existingUsers + storedUser)
        storage.saveSessionUserId(profile.id)

        _uiState.value = AuthUiState(
            step = AuthStep.WELCOME,
            transitionDirection = TransitionDirection.FORWARD,
            currentUser = profile,
        )
        return true
    }

    fun login(email: String, password: String): Boolean {
        val normalized = normalizeEmail(email)
        if (normalized.isBlank() || password.isBlank()) {
            setError("Preencha seu e-mail e sua senha para entrar.")
            return false
        }

        val matched = storage.getUsers().firstOrNull {
            normalizeEmail(it.profile.email) == normalized && it.password == password
        }
        if (matched == null) {
            setError("E-mail ou senha incorretos. Se for novo por aqui, crie sua conta.")
            return false
        }

        storage.saveSessionUserId(matched.profile.id)
        _uiState.update {
            it.copy(
                currentUser = matched.profile,
                error = null,
            )
        }
        return true
    }

    fun logout() {
        storage.saveSessionUserId(null)
        _uiState.value = AuthUiState(
            step = AuthStep.WELCOME,
            transitionDirection = TransitionDirection.BACKWARD,
            currentUser = null,
        )
    }

    /**
     * Atualiza a linguagem alvo do usuário logado e grava a mudança no storage local.
     */
    fun updateTargetLanguage(language: TargetLanguage) {
        updateCurrentUserProfile { it.copy(targetLanguage = language) }
    }

    /**
     * Atualiza a meta diária de estudo em minutos do usuário logado e grava no storage local.
     */
    fun updateDailyStudyMinutes(minutes: Int) {
        if (minutes <= 0) return
        updateCurrentUserProfile { it.copy(dailyStudyMinutes = minutes) }
    }

    private fun updateCurrentUserProfile(transform: (UserProfile) -> UserProfile) {
        val currentUser = _uiState.value.currentUser ?: return
        val updatedUser = transform(currentUser)
        if (updatedUser == currentUser) return

        val updatedUsers = storage.getUsers().map { stored ->
            if (stored.profile.id == updatedUser.id) {
                stored.copy(profile = updatedUser)
            } else {
                stored
            }
        }
        storage.saveUsers(updatedUsers)
        _uiState.update { state ->
            if (state.currentUser?.id == updatedUser.id) {
                state.copy(currentUser = updatedUser, error = null)
            } else {
                state
            }
        }
    }

    private fun updateOnboarding(transform: (OnboardingDraft) -> OnboardingDraft) {
        _uiState.update {
            it.copy(
                onboarding = transform(it.onboarding),
                error = null,
            )
        }
    }

    private fun goToStep(step: AuthStep) {
        _uiState.update {
            it.copy(
                step = step,
                transitionDirection = TransitionDirection.FORWARD,
                error = null,
            )
        }
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(error = message) }
    }

    private fun restoreSession(): UserProfile? {
        val sessionId = storage.getSessionUserId() ?: return null
        return storage.getUsers().firstOrNull { it.profile.id == sessionId }?.profile
    }
}
