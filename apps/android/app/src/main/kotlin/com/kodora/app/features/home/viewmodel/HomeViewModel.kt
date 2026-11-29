package com.kodora.app.features.home.viewmodel

import androidx.lifecycle.ViewModel
import com.kodora.app.features.auth.model.LanguageLevel
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.home.model.CourseCatalog
import com.kodora.app.features.home.model.HomeSnapshot
import com.kodora.app.features.home.model.InMemoryProgressStorage
import com.kodora.app.features.home.model.LessonNode
import com.kodora.app.features.home.model.ProgressStorage
import com.kodora.app.features.home.model.UserProgressRecord
import com.kodora.app.features.home.model.initialCompletedIds
import com.kodora.app.features.home.model.initialHomeSnapshot
import com.kodora.app.features.home.model.snapshotForLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * Estado reativo da tela principal com a linguagem ativa, snapshot da trilha e lição aberta.
 */
data class HomeUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.SQL,
    val snapshot: HomeSnapshot = initialHomeSnapshot(),
    val selectedLesson: LessonNode? = null,
)

/**
 * ViewModel responsável por calibrar a trilha ao perfil do usuário, alternar linguagens e registrar conclusões.
 */
class HomeViewModel(
    private val progressStorage: ProgressStorage = InMemoryProgressStorage(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadedUserId: String? = null

    @Suppress("unused")
    private var loadedUserLevel: LanguageLevel = LanguageLevel.BEGINNER_ZERO
    private val completedByLanguage = mutableMapOf<TargetLanguage, MutableSet<String>>()
    private var totalXp: Int = 0
    private var streakDays: Int = 1
    private var activeWeekDays: MutableSet<Int> = mutableSetOf()

    /**
     * Carrega a trilha do usuário autenticado a partir da persistência ou recalibra o ponto inicial.
     */
    fun loadTrackForUser(user: UserProfile) {
        if (loadedUserId != user.id) {
            completedByLanguage.clear()
            loadedUserId = user.id
            loadedUserLevel = user.languageLevel

            val saved = progressStorage.loadProgress(user.id)
            if (saved != null) {
                saved.completedByLanguage.forEach { (language, ids) ->
                    completedByLanguage[language] = ids.toMutableSet()
                }
                completedByLanguage.getOrPut(user.targetLanguage) { mutableSetOf() }
                totalXp = saved.totalXp
                streakDays = saved.streakDays
                activeWeekDays = saved.activeWeekDays.toMutableSet()
                if (activeWeekDays.isEmpty()) {
                    activeWeekDays.add(todayWeekdayIndex())
                }
            } else {
                val initialIds = initialCompletedIds(user.targetLanguage, user.languageLevel)
                completedByLanguage[user.targetLanguage] = initialIds.toMutableSet()
                totalXp = CourseCatalog.trackFor(user.targetLanguage)
                    .lessons
                    .filter { it.id in initialIds }
                    .sumOf { it.xpReward }
                streakDays = 1
                activeWeekDays = mutableSetOf(todayWeekdayIndex())
                persistProgress()
            }

            emitLanguageSnapshot(user.targetLanguage)
            return
        }

        if (user.targetLanguage != _uiState.value.activeLanguage) {
            selectLanguage(user.targetLanguage)
        }
    }

    /**
     * Troca a trilha ativa preservando o progresso já concluído em cada linguagem na sessão.
     */
    fun selectLanguage(language: TargetLanguage) {
        completedByLanguage.getOrPut(language) { mutableSetOf() }
        emitLanguageSnapshot(language)
    }

    fun resumeCurrentLesson() {
        val snapshot = _uiState.value.snapshot
        val current = snapshot.nodes.firstOrNull { it.id == snapshot.activeUnit.currentLessonId }
            ?: return
        _uiState.update { it.copy(selectedLesson = current) }
    }

    fun selectNode(nodeId: String) {
        val node = _uiState.value.snapshot.nodes.firstOrNull { it.id == nodeId } ?: return
        if (!node.canOpen) return
        _uiState.update { it.copy(selectedLesson = node) }
    }

    fun clearSelection() {
        if (_uiState.value.selectedLesson == null) return
        _uiState.update { it.copy(selectedLesson = null) }
    }

    /**
     * Conclui uma lição da trilha atual, soma o XP apenas na primeira conclusão, marca o dia ativo e fecha o modal.
     */
    fun completeLesson(lessonId: String) {
        val currentState = _uiState.value
        val lesson = currentState.snapshot.nodes.firstOrNull { it.id == lessonId } ?: return
        val completedIds = completedByLanguage.getOrPut(currentState.activeLanguage) { mutableSetOf() }

        // Evita somar XP duplicado caso o aluno revise uma lição já concluída.
        if (completedIds.add(lessonId)) {
            totalXp += lesson.xpReward
        }
        activeWeekDays.add(todayWeekdayIndex())
        persistProgress()

        emitLanguageSnapshot(currentState.activeLanguage)
    }

    private fun persistProgress() {
        val userId = loadedUserId ?: return
        progressStorage.saveProgress(
            userId = userId,
            progress = UserProgressRecord(
                completedByLanguage = completedByLanguage.mapValues { (_, ids) -> ids.toSet() },
                totalXp = totalXp,
                streakDays = streakDays,
                activeWeekDays = activeWeekDays.toSet(),
            ),
        )
    }

    private fun todayWeekdayIndex(): Int =
        (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)

    private fun emitLanguageSnapshot(language: TargetLanguage) {
        val completedIds = completedByLanguage.getOrPut(language) { mutableSetOf() }
        _uiState.value = HomeUiState(
            activeLanguage = language,
            snapshot = snapshotForLanguage(
                language = language,
                completedIds = completedIds,
                totalXp = totalXp,
                streakDays = streakDays,
                activeWeekDays = activeWeekDays.toSet(),
            ),
            selectedLesson = null,
        )
    }
}
