package com.kodora.app.features.lesson.viewmodel

import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.home.model.LessonNode
import com.kodora.app.features.lesson.model.ExerciseFeedback
import com.kodora.app.features.lesson.model.LessonExercise
import com.kodora.app.features.lesson.model.LessonExerciseBank
import com.kodora.app.features.lesson.model.LessonPlayerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Controlador de sessão interativa para reprodução passo a passo de uma lição do Kodora.
 */
class LessonPlayerSession internal constructor(
    private val lesson: LessonNode,
    language: TargetLanguage,
    exercises: List<LessonExercise>,
) {
    constructor(
        lesson: LessonNode,
        language: TargetLanguage,
    ) : this(
        lesson = lesson,
        language = language,
        exercises = LessonExerciseBank.exercisesFor(lesson, language),
    )

    private val queue: MutableList<LessonExercise> = exercises.toMutableList()
    private val attemptedExerciseIds: MutableSet<String> = mutableSetOf()
    private var currentIndex: Int = 0

    private val totalInteractive: Int = exercises.count { it !is LessonExercise.Concept }

    private val _uiState = MutableStateFlow(
        LessonPlayerUiState(
            lessonId = lesson.id,
            lessonTitle = lesson.title,
            languageLabel = language.label,
            xpReward = lesson.xpReward,
            currentExercise = queue.firstOrNull(),
            stepNumber = if (queue.isEmpty()) 0 else 1,
            totalSteps = queue.size,
            progressFraction = if (queue.isEmpty()) 1f else 0f,
            hearts = MAX_HEARTS,
            maxHearts = MAX_HEARTS,
            isCompleted = queue.isEmpty(),
            totalInteractiveSteps = totalInteractive,
            firstTryCorrect = 0,
        ),
    )
    val uiState: StateFlow<LessonPlayerUiState> = _uiState.asStateFlow()

    fun selectBlankOption(option: String) {
        val state = _uiState.value
        if (state.isCompleted || state.feedback != null) return
        if (state.currentExercise !is LessonExercise.FillBlank) return
        _uiState.update { it.copy(selectedBlankOption = option) }
    }

    fun tapBankToken(tokenIndex: Int) {
        val state = _uiState.value
        if (state.isCompleted || state.feedback != null) return
        val exercise = state.currentExercise as? LessonExercise.OrderCode ?: return
        if (tokenIndex !in exercise.shuffledTokens.indices) return
        if (tokenIndex in state.orderedTokenIndices) return
        _uiState.update { it.copy(orderedTokenIndices = it.orderedTokenIndices + tokenIndex) }
    }

    fun removeOrderedToken(positionInAnswer: Int) {
        val state = _uiState.value
        if (state.isCompleted || state.feedback != null) return
        if (state.currentExercise !is LessonExercise.OrderCode) return
        if (positionInAnswer !in state.orderedTokenIndices.indices) return
        val updated = state.orderedTokenIndices.toMutableList().apply { removeAt(positionInAnswer) }
        _uiState.update { it.copy(orderedTokenIndices = updated) }
    }

    fun clearOrderedTokens() {
        val state = _uiState.value
        if (state.isCompleted || state.feedback != null) return
        if (state.currentExercise !is LessonExercise.OrderCode) return
        _uiState.update { it.copy(orderedTokenIndices = emptyList()) }
    }

    fun selectChoice(index: Int) {
        val state = _uiState.value
        if (state.isCompleted || state.feedback != null) return
        val exercise = state.currentExercise as? LessonExercise.MultipleChoice ?: return
        if (index !in exercise.options.indices) return
        _uiState.update { it.copy(selectedChoiceIndex = index) }
    }

    fun checkCurrentAnswer() {
        val state = _uiState.value
        if (state.isCompleted || state.feedback != null || !state.canCheckAnswer) return
        val exercise = state.currentExercise ?: return
        if (exercise is LessonExercise.Concept) return

        val isCorrect = when (exercise) {
            is LessonExercise.FillBlank -> state.selectedBlankOption == exercise.correctOption
            is LessonExercise.OrderCode -> {
                val assembled = state.orderedTokenIndices.map { exercise.shuffledTokens[it] }
                assembled == exercise.correctOrder
            }
            is LessonExercise.MultipleChoice -> state.selectedChoiceIndex == exercise.correctIndex
            is LessonExercise.Concept -> return
        }

        val isFirstAttempt = attemptedExerciseIds.add(exercise.id)
        val updatedFirstTry = if (isCorrect && isFirstAttempt) {
            state.firstTryCorrect + 1
        } else {
            state.firstTryCorrect
        }

        val updatedHearts = if (isCorrect) {
            state.hearts
        } else {
            queue.add(exercise)
            maxOf(0, state.hearts - 1)
        }

        val feedbackTitle = if (isCorrect) {
            POSITIVE_TITLES[currentIndex % POSITIVE_TITLES.size]
        } else {
            RETRY_TITLES[currentIndex % RETRY_TITLES.size]
        }

        val explanation = when (exercise) {
            is LessonExercise.FillBlank -> exercise.explanation
            is LessonExercise.OrderCode -> exercise.explanation
            is LessonExercise.MultipleChoice -> exercise.explanation
            is LessonExercise.Concept -> exercise.explanation
        }

        _uiState.update {
            it.copy(
                hearts = updatedHearts,
                totalSteps = queue.size,
                firstTryCorrect = updatedFirstTry,
                feedback = ExerciseFeedback(
                    isCorrect = isCorrect,
                    title = feedbackTitle,
                    explanation = explanation,
                ),
            )
        }
    }

    fun continueToNext() {
        val state = _uiState.value
        if (state.isCompleted) return
        val current = state.currentExercise ?: return
        if (current !is LessonExercise.Concept && state.feedback == null) return

        currentIndex++
        if (currentIndex >= queue.size) {
            val accuracy = if (state.totalInteractiveSteps == 0) {
                100
            } else {
                ((state.firstTryCorrect * 100) / state.totalInteractiveSteps).coerceIn(0, 100)
            }
            _uiState.update {
                it.copy(
                    currentExercise = null,
                    stepNumber = queue.size,
                    totalSteps = queue.size,
                    progressFraction = 1f,
                    selectedBlankOption = null,
                    orderedTokenIndices = emptyList(),
                    selectedChoiceIndex = null,
                    feedback = null,
                    isCompleted = true,
                    accuracyPercent = accuracy,
                )
            }
            return
        }

        val rawProgress = currentIndex.toFloat() / queue.size.coerceAtLeast(1)
        val monotonicProgress = maxOf(state.progressFraction, rawProgress).coerceIn(0f, 1f)

        _uiState.update {
            it.copy(
                currentExercise = queue[currentIndex],
                stepNumber = currentIndex + 1,
                totalSteps = queue.size,
                progressFraction = monotonicProgress,
                selectedBlankOption = null,
                orderedTokenIndices = emptyList(),
                selectedChoiceIndex = null,
                feedback = null,
            )
        }
    }

    fun refillHearts() {
        _uiState.update { it.copy(hearts = it.maxHearts) }
    }

    private companion object {
        const val MAX_HEARTS = 3
        val POSITIVE_TITLES = listOf("Mandou bem!", "Isso mesmo!", "Excelente!")
        val RETRY_TITLES = listOf("Quase lá!", "Vamos revisar depois!", "Quase! Você tenta de novo já já")
    }
}
