package com.kodora.app.features.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import com.kodora.app.features.auth.model.AuthStep
import com.kodora.app.features.auth.model.ChoiceOption
import com.kodora.app.features.auth.model.DailyStudyOption
import com.kodora.app.features.auth.model.DiscoverySource
import com.kodora.app.features.auth.model.LanguageLevel
import com.kodora.app.features.auth.model.LearningGoal
import com.kodora.app.features.auth.model.REGISTRATION_STEPS
import com.kodora.app.features.auth.model.TechArea
import com.kodora.app.features.auth.model.TransitionDirection
import com.kodora.app.features.auth.model.languagesForTechArea
import com.kodora.app.features.auth.viewmodel.AuthUiState
import com.kodora.app.features.auth.viewmodel.AuthViewModel

@Composable
fun AuthFlowScreen(
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    // Support Android's native system Back gesture/button across onboarding steps
    BackHandler(enabled = state.step != AuthStep.WELCOME) {
        viewModel.goBackStep()
    }

    val totalSteps = REGISTRATION_STEPS.size
    val firstName = state.personalInfo.name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
    val selectedAreaLabel = state.onboarding.techArea?.label ?: "Tecnologia"
    val selectedLanguageLabel = state.onboarding.targetLanguage?.label ?: "essa linguagem"

    AnimatedContent(
        targetState = state.step,
        transitionSpec = {
            val isForward = state.transitionDirection == TransitionDirection.FORWARD
            val slideIn = slideInHorizontally(
                animationSpec = tween(320),
                initialOffsetX = { width -> if (isForward) width / 3 else -width / 3 },
            ) + fadeIn(animationSpec = tween(260))
            val slideOut = slideOutHorizontally(
                animationSpec = tween(260),
                targetOffsetX = { width -> if (isForward) -width / 4 else width / 4 },
            ) + fadeOut(animationSpec = tween(200))
            slideIn togetherWith slideOut
        },
        label = "authStepTransition",
    ) { step ->
        when (step) {
            AuthStep.WELCOME -> WelcomeScreen(
                onStart = viewModel::goToLogin,
            )

            AuthStep.LOGIN -> LoginScreen(
                error = state.error,
                onLogin = { email, password -> viewModel.login(email, password) },
                onStartRegister = viewModel::goToRegisterInfo,
                onBackToWelcome = viewModel::goToWelcome,
            )

            AuthStep.REGISTER_INFO -> RegisterPersonalInfoScreen(
                stepNumber = 1,
                totalSteps = totalSteps,
                draft = state.personalInfo,
                error = state.error,
                onChange = viewModel::updatePersonalInfo,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_PROFILE -> RegisterProfileScreen(
                stepNumber = 2,
                totalSteps = totalSteps,
                userName = state.personalInfo.name,
                age = state.onboarding.age,
                occupation = state.onboarding.occupation,
                occupationDetail = state.onboarding.occupationDetail,
                error = state.error,
                onAgeChange = viewModel::updateAge,
                onOccupationSelect = viewModel::selectOccupation,
                onOccupationDetailChange = viewModel::updateOccupationDetail,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_DISCOVERY -> RegisterChoiceScreen(
                stepNumber = 3,
                totalSteps = totalSteps,
                title = "Como você ficou sabendo do Kodora?",
                subtitle = "Isso nos ajuda a entender onde nossa comunidade está crescendo.",
                options = DiscoverySource.entries.map {
                    ChoiceOption(it, it.label, it.description, tag = it.tag)
                },
                selectedValue = state.onboarding.discoverySource,
                ctaLabel = "Continuar",
                error = state.error,
                onSelect = viewModel::selectDiscoverySource,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_AREA -> RegisterChoiceScreen(
                stepNumber = 4,
                totalSteps = totalSteps,
                title = if (firstName.isNotEmpty()) {
                    "$firstName, qual área de Tecnologia você mais se identifica?"
                } else {
                    "Qual área de Tecnologia você mais se identifica?"
                },
                subtitle = "Vamos filtrar as linguagens e trilhas de acordo com a área escolhida.",
                options = TechArea.entries.map {
                    ChoiceOption(it, it.label, it.description, tag = it.tag)
                },
                selectedValue = state.onboarding.techArea,
                ctaLabel = "Continuar",
                error = state.error,
                onSelect = viewModel::selectTechArea,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_LANGUAGE -> RegisterChoiceScreen(
                stepNumber = 5,
                totalSteps = totalSteps,
                title = "Qual linguagem de $selectedAreaLabel você quer aprender?",
                subtitle = "Mostrando apenas as linguagens mais usadas na área que você escolheu.",
                options = languagesForTechArea(state.onboarding.techArea).map {
                    ChoiceOption(it, it.label, it.description, tag = it.tag)
                },
                selectedValue = state.onboarding.targetLanguage,
                ctaLabel = "Continuar",
                error = state.error,
                onSelect = viewModel::selectTargetLanguage,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_LEVEL -> RegisterChoiceScreen(
                stepNumber = 6,
                totalSteps = totalSteps,
                title = "Quanto você já sabe de $selectedLanguageLabel?",
                subtitle = "Assim calibramos o ponto de partida ideal para você não perder tempo.",
                options = LanguageLevel.entries.map {
                    ChoiceOption(it, it.label, it.description, levelBars = it.levelBars)
                },
                selectedValue = state.onboarding.languageLevel,
                ctaLabel = "Continuar",
                error = state.error,
                onSelect = viewModel::selectLanguageLevel,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_GOAL -> RegisterChoiceScreen(
                stepNumber = 7,
                totalSteps = totalSteps,
                title = "Por que você quer aprender $selectedLanguageLabel?",
                subtitle = "Saber seu objetivo ajuda a manter o foco nos desafios que mais importam.",
                options = LearningGoal.entries.map {
                    ChoiceOption(it, it.label, it.description, tag = it.tag)
                },
                selectedValue = state.onboarding.learningGoal,
                ctaLabel = "Continuar",
                error = state.error,
                onSelect = viewModel::selectLearningGoal,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )

            AuthStep.REGISTER_DAILY_GOAL -> RegisterChoiceScreen(
                stepNumber = 8,
                totalSteps = totalSteps,
                title = "Quanto tempo você quer estudar por dia?",
                subtitle = "Constância vence intensidade. Você pode ajustar sua meta depois.",
                options = DailyStudyOption.entries.map {
                    ChoiceOption(it, it.label, it.description, tag = it.tag, badge = it.badge)
                },
                selectedValue = state.onboarding.dailyStudyOption,
                ctaLabel = "Concluir e começar",
                error = state.error,
                onSelect = viewModel::selectDailyStudyOption,
                onContinue = { viewModel.advanceRegistrationStep() },
                onBack = viewModel::goBackStep,
            )
        }
    }
}
