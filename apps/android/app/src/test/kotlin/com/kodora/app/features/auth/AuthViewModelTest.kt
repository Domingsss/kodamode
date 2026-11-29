package com.kodora.app.features.auth

import com.kodora.app.features.auth.model.AuthStep
import com.kodora.app.features.auth.model.AuthStorage
import com.kodora.app.features.auth.model.DailyStudyOption
import com.kodora.app.features.auth.model.DiscoverySource
import com.kodora.app.features.auth.model.LanguageLevel
import com.kodora.app.features.auth.model.LearningGoal
import com.kodora.app.features.auth.model.Occupation
import com.kodora.app.features.auth.model.StoredUser
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.TechArea
import com.kodora.app.features.auth.model.TransitionDirection
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.auth.model.languagesForTechArea
import com.kodora.app.features.auth.viewmodel.AuthViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class InMemoryAuthStorage(
    initialUsers: List<StoredUser> = emptyList(),
    initialSessionId: String? = null,
) : AuthStorage {
    private var users = initialUsers
    private var sessionId = initialSessionId

    override fun getUsers(): List<StoredUser> = users
    override fun saveUsers(users: List<StoredUser>) {
        this.users = users
    }
    override fun getSessionUserId(): String? = sessionId
    override fun saveSessionUserId(userId: String?) {
        this.sessionId = userId
    }
}

class AuthViewModelTest {

    @Test
    fun startsUnauthenticatedOnWelcomeStep() {
        val viewModel = AuthViewModel(InMemoryAuthStorage())

        assertNull(viewModel.uiState.value.currentUser)
        assertEquals(AuthStep.WELCOME, viewModel.uiState.value.step)

        viewModel.goToLogin()
        assertEquals(AuthStep.LOGIN, viewModel.uiState.value.step)
        assertEquals(TransitionDirection.FORWARD, viewModel.uiState.value.transitionDirection)

        viewModel.goBackStep()
        assertEquals(AuthStep.WELCOME, viewModel.uiState.value.step)
        assertEquals(TransitionDirection.BACKWARD, viewModel.uiState.value.transitionDirection)
    }

    @Test
    fun filtersLanguagesByTechAreaAndResetsIncompatibleSelection() {
        val backend = languagesForTechArea(TechArea.BACKEND)
        val frontend = languagesForTechArea(TechArea.FRONTEND)
        val mobile = languagesForTechArea(TechArea.MOBILE)

        assertTrue(TargetLanguage.JAVA in backend)
        assertFalse(TargetLanguage.SWIFT in backend)
        assertTrue(TargetLanguage.TYPESCRIPT in frontend)
        assertFalse(TargetLanguage.JAVA in frontend)
        assertTrue(TargetLanguage.KOTLIN in mobile)
        assertFalse(TargetLanguage.SQL in mobile)

        val viewModel = AuthViewModel(InMemoryAuthStorage())
        viewModel.selectTechArea(TechArea.BACKEND)
        viewModel.selectTargetLanguage(TargetLanguage.JAVA)
        viewModel.selectLanguageLevel(LanguageLevel.BASIC)

        viewModel.selectTechArea(TechArea.FRONTEND)
        assertNull(viewModel.uiState.value.onboarding.targetLanguage)
        assertNull(viewModel.uiState.value.onboarding.languageLevel)

        viewModel.selectTechArea(TechArea.BACKEND)
        viewModel.selectTargetLanguage(TargetLanguage.PYTHON)
        viewModel.selectLanguageLevel(LanguageLevel.INTERMEDIATE)

        viewModel.selectTechArea(TechArea.DATA)
        assertEquals(TargetLanguage.PYTHON, viewModel.uiState.value.onboarding.targetLanguage)
        assertEquals(LanguageLevel.INTERMEDIATE, viewModel.uiState.value.onboarding.languageLevel)
    }

    @Test
    fun completesFullEightStepOnboardingAndLogsIn() {
        val storage = InMemoryAuthStorage()
        val viewModel = AuthViewModel(storage)

        viewModel.goToLogin()
        viewModel.goToRegisterInfo()
        viewModel.updatePersonalInfo {
            it.copy(
                name = "Maria Silva",
                email = "maria@exemplo.com",
                password = "segredo123",
                confirmPassword = "segredo123",
            )
        }
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_PROFILE, viewModel.uiState.value.step)

        viewModel.updateAge("24")
        viewModel.selectOccupation(Occupation.CAREER_TRANSITION)
        viewModel.updateOccupationDetail("Administração")
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_DISCOVERY, viewModel.uiState.value.step)

        viewModel.selectDiscoverySource(DiscoverySource.YOUTUBE)
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_AREA, viewModel.uiState.value.step)

        viewModel.selectTechArea(TechArea.MOBILE)
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_LANGUAGE, viewModel.uiState.value.step)

        viewModel.selectTargetLanguage(TargetLanguage.KOTLIN)
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_LEVEL, viewModel.uiState.value.step)

        viewModel.selectLanguageLevel(LanguageLevel.BEGINNER_ZERO)
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_GOAL, viewModel.uiState.value.step)

        viewModel.selectLearningGoal(LearningGoal.FIRST_JOB)
        assertTrue(viewModel.advanceRegistrationStep())
        assertEquals(AuthStep.REGISTER_DAILY_GOAL, viewModel.uiState.value.step)

        viewModel.selectDailyStudyOption(DailyStudyOption.FOCUSED)
        assertTrue(viewModel.advanceRegistrationStep())

        val user = viewModel.uiState.value.currentUser
        assertNotNull(user)
        assertEquals("Maria Silva", user?.name)
        assertEquals(TechArea.MOBILE, user?.techArea)
        assertEquals(TargetLanguage.KOTLIN, user?.targetLanguage)
        assertEquals(15, user?.dailyStudyMinutes)
        assertEquals(1, storage.getUsers().size)
        assertEquals(user?.id, storage.getSessionUserId())
    }

    @Test
    fun restoresExistingSessionAndSupportsLogoutAndLogin() {
        val profile = UserProfile(
            id = "u-1",
            name = "Lucas Lima",
            email = "lucas@exemplo.com",
            age = 25,
            occupation = Occupation.DEVELOPER,
            discoverySource = DiscoverySource.COMMUNITY,
            techArea = TechArea.MOBILE,
            targetLanguage = TargetLanguage.KOTLIN,
            languageLevel = LanguageLevel.BASIC,
            learningGoal = LearningGoal.CAREER_GROWTH,
            dailyStudyMinutes = 10,
        )
        val storage = InMemoryAuthStorage(
            initialUsers = listOf(StoredUser(profile, "senha123")),
            initialSessionId = "u-1",
        )

        val viewModel = AuthViewModel(storage)
        assertEquals("u-1", viewModel.uiState.value.currentUser?.id)

        viewModel.logout()
        assertNull(viewModel.uiState.value.currentUser)
        assertEquals(AuthStep.WELCOME, viewModel.uiState.value.step)

        assertFalse(viewModel.login("lucas@exemplo.com", "errada"))
        assertTrue(viewModel.login("LUCAS@exemplo.com", "senha123"))
        assertEquals("u-1", viewModel.uiState.value.currentUser?.id)
    }

    @Test
    fun updatesTargetLanguageAndPersistsToStorage() {
        val profile = UserProfile(
            id = "u-2",
            name = "Marina Costa",
            email = "marina@exemplo.com",
            age = 27,
            occupation = Occupation.DATA_IT,
            discoverySource = DiscoverySource.SEARCH,
            techArea = TechArea.DATA,
            targetLanguage = TargetLanguage.SQL,
            languageLevel = LanguageLevel.BASIC,
            learningGoal = LearningGoal.CAREER_GROWTH,
            dailyStudyMinutes = 10,
        )
        val storage = InMemoryAuthStorage(
            initialUsers = listOf(StoredUser(profile, "segredo123")),
            initialSessionId = "u-2",
        )
        val viewModel = AuthViewModel(storage)

        viewModel.updateTargetLanguage(TargetLanguage.PYTHON)

        assertEquals(TargetLanguage.PYTHON, viewModel.uiState.value.currentUser?.targetLanguage)
        assertEquals(TargetLanguage.PYTHON, storage.getUsers().first().profile.targetLanguage)
        assertEquals("segredo123", storage.getUsers().first().password)

        val restoredViewModel = AuthViewModel(storage)
        assertEquals(TargetLanguage.PYTHON, restoredViewModel.uiState.value.currentUser?.targetLanguage)
    }

    @Test
    fun updatesDailyStudyMinutesAndPersistsToStorage() {
        val profile = UserProfile(
            id = "u-3",
            name = "Rafael Nunes",
            email = "rafael@exemplo.com",
            age = 22,
            occupation = Occupation.STUDENT,
            discoverySource = DiscoverySource.FRIENDS,
            techArea = TechArea.MOBILE,
            targetLanguage = TargetLanguage.KOTLIN,
            languageLevel = LanguageLevel.BEGINNER_ZERO,
            learningGoal = LearningGoal.FIRST_JOB,
            dailyStudyMinutes = 10,
        )
        val storage = InMemoryAuthStorage(
            initialUsers = listOf(StoredUser(profile, "senha456")),
            initialSessionId = "u-3",
        )
        val viewModel = AuthViewModel(storage)

        viewModel.updateDailyStudyMinutes(30)
        assertEquals(30, viewModel.uiState.value.currentUser?.dailyStudyMinutes)
        assertEquals(30, storage.getUsers().first().profile.dailyStudyMinutes)

        viewModel.updateDailyStudyMinutes(0)
        assertEquals(30, viewModel.uiState.value.currentUser?.dailyStudyMinutes)

        val restoredViewModel = AuthViewModel(storage)
        assertEquals(30, restoredViewModel.uiState.value.currentUser?.dailyStudyMinutes)
    }
}
