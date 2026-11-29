package com.kodora.app.features.home

import com.kodora.app.features.auth.model.DiscoverySource
import com.kodora.app.features.auth.model.LanguageLevel
import com.kodora.app.features.auth.model.LearningGoal
import com.kodora.app.features.auth.model.Occupation
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.TechArea
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.home.model.CourseCatalog
import com.kodora.app.features.home.model.InMemoryProgressStorage
import com.kodora.app.features.home.model.LessonNodeKind
import com.kodora.app.features.home.model.LessonNodeStatus
import com.kodora.app.features.home.model.UserProgressRecord
import com.kodora.app.features.home.viewmodel.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HomeViewModelTest {

    @Test
    fun catalogCoversAll21LanguagesWithValidTwelveLessonStructure() {
        val tracks = CourseCatalog.allTracks()
        assertEquals(21, tracks.size)
        assertEquals(TargetLanguage.entries.toSet(), tracks.map { it.language }.toSet())
        assertEquals(252, tracks.sumOf { it.lessons.size })

        val expectedNumbers = (1..12).map { it.toString().padStart(2, '0') }
        val expectedKinds = listOf(
            LessonNodeKind.LESSON,
            LessonNodeKind.LESSON,
            LessonNodeKind.PRACTICE,
            LessonNodeKind.LESSON,
            LessonNodeKind.LESSON,
            LessonNodeKind.PRACTICE,
            LessonNodeKind.REVIEW,
            LessonNodeKind.CHECKPOINT,
            LessonNodeKind.LESSON,
            LessonNodeKind.PRACTICE,
            LessonNodeKind.REVIEW,
            LessonNodeKind.CHECKPOINT,
        )
        val expectedXp = listOf(20, 20, 25, 20, 20, 25, 30, 50, 25, 30, 35, 60)
        val seenIds = mutableSetOf<String>()

        tracks.forEach { track ->
            assertTrue(track.unitTitle.isNotBlank())
            assertTrue(track.unitTagline.isNotBlank())
            assertEquals(12, track.lessons.size)
            assertEquals(8, track.lessons.count { it.unitNumber == 1 })
            assertEquals(4, track.lessons.count { it.unitNumber == 2 })
            assertEquals(
                "Todas as 12 lições de ${track.language} devem compartilhar o mesmo slug",
                1,
                track.lessons.map { it.id.substringBeforeLast("-") }.distinct().size,
            )

            track.lessons.forEachIndexed { index, lesson ->
                val expectedUnit = if (index < 8) 1 else 2
                assertEquals(expectedNumbers[index], lesson.number)
                assertEquals(expectedKinds[index], lesson.kind)
                assertEquals(expectedXp[index], lesson.xpReward)
                assertEquals(expectedUnit, lesson.unitNumber)
                assertTrue(
                    "unitTitle inválido em ${lesson.id}: ${lesson.unitTitle}",
                    lesson.unitTitle.startsWith("Unidade $expectedUnit · "),
                )
                assertTrue(lesson.title.isNotBlank())
                assertTrue(lesson.summary.isNotBlank())
                assertTrue(lesson.codeSnippet.isNotBlank())
                assertTrue(lesson.learningPoints.size in 2..3)
                assertTrue(lesson.learningPoints.all { it.isNotBlank() })
                assertTrue(lesson.estimatedMinutes in 4..7)
                assertTrue("ID duplicado: ${lesson.id}", seenIds.add(lesson.id))
            }
        }
        assertEquals(252, seenIds.size)
    }

    @Test
    fun loadTrackForUserOpensChosenLanguageAndCalibratesToLevel() {
        val beginnerVm = HomeViewModel()
        beginnerVm.loadTrackForUser(sampleUser("u-1", TargetLanguage.KOTLIN, LanguageLevel.BEGINNER_ZERO))
        val beginnerState = beginnerVm.uiState.value
        assertEquals(TargetLanguage.KOTLIN, beginnerState.activeLanguage)
        assertEquals(TargetLanguage.KOTLIN, beginnerState.snapshot.activeUnit.language)
        assertEquals("Kotlin", beginnerState.snapshot.activeUnit.courseTitle)
        assertTrue(beginnerState.snapshot.activeUnit.unitTitle.startsWith("Unidade 1 · "))
        assertEquals(0, beginnerState.snapshot.activeUnit.completedCount)
        assertEquals(12, beginnerState.snapshot.activeUnit.totalCount)
        assertEquals(0, beginnerState.snapshot.stats.xp)
        assertEquals(1, beginnerState.snapshot.stats.level)
        assertEquals(LessonNodeStatus.CURRENT, beginnerState.snapshot.nodes[0].status)
        assertEquals(LessonNodeStatus.LOCKED, beginnerState.snapshot.nodes[1].status)

        val basicVm = HomeViewModel()
        basicVm.loadTrackForUser(sampleUser("u-2", TargetLanguage.PYTHON, LanguageLevel.BASIC))
        assertEquals(TargetLanguage.PYTHON, basicVm.uiState.value.activeLanguage)
        assertEquals(1, basicVm.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals(20, basicVm.uiState.value.snapshot.stats.xp)
        assertEquals(LessonNodeStatus.COMPLETED, basicVm.uiState.value.snapshot.nodes[0].status)
        assertEquals(LessonNodeStatus.CURRENT, basicVm.uiState.value.snapshot.nodes[1].status)

        val intermediateVm = HomeViewModel()
        intermediateVm.loadTrackForUser(sampleUser("u-3", TargetLanguage.JAVA, LanguageLevel.INTERMEDIATE))
        assertEquals(TargetLanguage.JAVA, intermediateVm.uiState.value.activeLanguage)
        assertEquals(2, intermediateVm.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals(40, intermediateVm.uiState.value.snapshot.stats.xp)
        assertEquals(LessonNodeStatus.CURRENT, intermediateVm.uiState.value.snapshot.nodes[2].status)

        val advancedVm = HomeViewModel()
        advancedVm.loadTrackForUser(sampleUser("u-4", TargetLanguage.GO, LanguageLevel.ADVANCED))
        assertEquals(TargetLanguage.GO, advancedVm.uiState.value.activeLanguage)
        assertEquals(3, advancedVm.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals(65, advancedVm.uiState.value.snapshot.stats.xp)
        assertEquals(LessonNodeStatus.CURRENT, advancedVm.uiState.value.snapshot.nodes[3].status)
        assertEquals(LessonNodeStatus.LOCKED, advancedVm.uiState.value.snapshot.nodes[4].status)
    }

    @Test
    fun completeLessonAddsXpOnceAndUnlocksNextNode() {
        val viewModel = HomeViewModel()
        viewModel.loadTrackForUser(sampleUser("u-kt", TargetLanguage.KOTLIN, LanguageLevel.BEGINNER_ZERO))

        viewModel.resumeCurrentLesson()
        assertEquals("kotlin-01", viewModel.uiState.value.selectedLesson?.id)

        viewModel.completeLesson("kotlin-01")
        assertNull(viewModel.uiState.value.selectedLesson)
        assertEquals(20, viewModel.uiState.value.snapshot.stats.xp)
        assertEquals(1, viewModel.uiState.value.snapshot.stats.completedLessonsCount)
        assertEquals(LessonNodeStatus.COMPLETED, viewModel.uiState.value.snapshot.nodes[0].status)
        assertEquals(LessonNodeStatus.CURRENT, viewModel.uiState.value.snapshot.nodes[1].status)
        assertEquals(LessonNodeStatus.LOCKED, viewModel.uiState.value.snapshot.nodes[2].status)

        // Concluir novamente uma lição já finalizada não deve duplicar XP.
        viewModel.completeLesson("kotlin-01")
        assertEquals(20, viewModel.uiState.value.snapshot.stats.xp)

        viewModel.completeLesson("kotlin-02")
        viewModel.completeLesson("kotlin-03")
        viewModel.completeLesson("kotlin-04")
        viewModel.completeLesson("kotlin-05")
        assertEquals(105, viewModel.uiState.value.snapshot.stats.xp)
        assertEquals(2, viewModel.uiState.value.snapshot.stats.level)

        viewModel.completeLesson("kotlin-06")
        viewModel.completeLesson("kotlin-07")
        viewModel.completeLesson("kotlin-08")
        assertEquals("kotlin-09", viewModel.uiState.value.snapshot.activeUnit.currentLessonId)
        assertTrue(viewModel.uiState.value.snapshot.activeUnit.unitTitle.startsWith("Unidade 2 · "))
    }

    @Test
    fun selectLanguageSwitchesTracksAndPreservesProgress() {
        val viewModel = HomeViewModel()
        viewModel.loadTrackForUser(sampleUser("u-mix", TargetLanguage.PYTHON, LanguageLevel.BASIC))
        viewModel.completeLesson("python-02")
        assertEquals(40, viewModel.uiState.value.snapshot.stats.xp)

        viewModel.selectLanguage(TargetLanguage.TYPESCRIPT)
        assertEquals(TargetLanguage.TYPESCRIPT, viewModel.uiState.value.activeLanguage)
        assertEquals(0, viewModel.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals("typescript-01", viewModel.uiState.value.snapshot.activeUnit.currentLessonId)
        assertEquals(40, viewModel.uiState.value.snapshot.stats.xp)

        viewModel.completeLesson("typescript-01")
        assertEquals(60, viewModel.uiState.value.snapshot.stats.xp)

        viewModel.selectLanguage(TargetLanguage.PYTHON)
        assertEquals(TargetLanguage.PYTHON, viewModel.uiState.value.activeLanguage)
        assertEquals(2, viewModel.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals("python-03", viewModel.uiState.value.snapshot.activeUnit.currentLessonId)
        assertEquals(60, viewModel.uiState.value.snapshot.stats.xp)
    }

    @Test
    fun lockedNodesCannotBeSelectedAndCompletedNodesCanBeReopened() {
        val viewModel = HomeViewModel()
        viewModel.loadTrackForUser(sampleUser("u-sql", TargetLanguage.SQL, LanguageLevel.BEGINNER_ZERO))

        viewModel.selectNode("sql-02")
        assertNull(viewModel.uiState.value.selectedLesson)

        viewModel.selectNode("sql-01")
        assertEquals("sql-01", viewModel.uiState.value.selectedLesson?.id)

        viewModel.completeLesson("sql-01")
        assertNull(viewModel.uiState.value.selectedLesson)

        viewModel.selectNode("sql-01")
        assertEquals("sql-01", viewModel.uiState.value.selectedLesson?.id)

        viewModel.clearSelection()
        assertNull(viewModel.uiState.value.selectedLesson)
    }

    @Test
    fun persistsCompletedLessonsXpAndActiveWeekDaysAcrossViewModelInstances() {
        val storage = InMemoryProgressStorage()
        val todayIndex = (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)
        val user = sampleUser("u-persist", TargetLanguage.KOTLIN, LanguageLevel.BASIC)

        val firstSessionVm = HomeViewModel(storage)
        firstSessionVm.loadTrackForUser(user)
        firstSessionVm.completeLesson("kotlin-02")
        firstSessionVm.selectLanguage(TargetLanguage.SQL)
        firstSessionVm.completeLesson("sql-01")

        assertEquals(60, firstSessionVm.uiState.value.snapshot.stats.xp)
        assertTrue(todayIndex in firstSessionVm.uiState.value.snapshot.stats.activeWeekDays)

        val restoredVm = HomeViewModel(storage)
        restoredVm.loadTrackForUser(user.copy(targetLanguage = TargetLanguage.SQL))

        assertEquals(TargetLanguage.SQL, restoredVm.uiState.value.activeLanguage)
        assertEquals(60, restoredVm.uiState.value.snapshot.stats.xp)
        assertEquals(1, restoredVm.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals("sql-02", restoredVm.uiState.value.snapshot.activeUnit.currentLessonId)
        assertTrue(todayIndex in restoredVm.uiState.value.snapshot.stats.activeWeekDays)

        restoredVm.selectLanguage(TargetLanguage.KOTLIN)
        assertEquals(2, restoredVm.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals("kotlin-03", restoredVm.uiState.value.snapshot.activeUnit.currentLessonId)

        // Verifica também restauração direta de registro pré-existente com múltiplos dias ativos.
        storage.saveProgress(
            userId = "u-custom",
            progress = UserProgressRecord(
                completedByLanguage = mapOf(
                    TargetLanguage.PYTHON to setOf("python-01", "python-02"),
                ),
                totalXp = 95,
                streakDays = 4,
                activeWeekDays = setOf(0, 2),
            ),
        )

        val customVm = HomeViewModel(storage)
        customVm.loadTrackForUser(sampleUser("u-custom", TargetLanguage.PYTHON, LanguageLevel.BEGINNER_ZERO))
        assertEquals(95, customVm.uiState.value.snapshot.stats.xp)
        assertEquals(4, customVm.uiState.value.snapshot.stats.streakDays)
        assertEquals(setOf(0, 2), customVm.uiState.value.snapshot.stats.activeWeekDays)
        assertEquals(2, customVm.uiState.value.snapshot.activeUnit.completedCount)
        assertEquals("python-03", customVm.uiState.value.snapshot.activeUnit.currentLessonId)
    }

    private fun sampleUser(
        id: String,
        targetLanguage: TargetLanguage,
        languageLevel: LanguageLevel,
    ) = UserProfile(
        id = id,
        name = "Ana Souza",
        email = "$id@exemplo.com",
        age = 24,
        occupation = Occupation.DEVELOPER,
        discoverySource = DiscoverySource.COMMUNITY,
        techArea = TechArea.BACKEND,
        targetLanguage = targetLanguage,
        languageLevel = languageLevel,
        learningGoal = LearningGoal.CAREER_GROWTH,
        dailyStudyMinutes = 15,
    )
}
