package com.kodora.app.features.lesson.model

/**
 * Tipos de etapas interativas e conceituais que compõem uma lição prática do Kodora.
 */
sealed interface LessonExercise {
    val id: String
    val prompt: String

    data class Concept(
        override val id: String,
        override val prompt: String,
        val explanation: String,
        val codeSnippet: String,
        val bulletPoints: List<String>,
    ) : LessonExercise

    data class FillBlank(
        override val id: String,
        override val prompt: String,
        val codeWithBlank: String,
        val options: List<String>,
        val correctOption: String,
        val explanation: String,
    ) : LessonExercise

    data class OrderCode(
        override val id: String,
        override val prompt: String,
        val shuffledTokens: List<String>,
        val correctOrder: List<String>,
        val explanation: String,
    ) : LessonExercise

    data class MultipleChoice(
        override val id: String,
        override val prompt: String,
        val codeSnippet: String?,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String,
    ) : LessonExercise
}

data class ExerciseFeedback(
    val isCorrect: Boolean,
    val title: String,
    val explanation: String,
)

data class LessonPlayerUiState(
    val lessonId: String,
    val lessonTitle: String,
    val languageLabel: String,
    val xpReward: Int,
    val currentExercise: LessonExercise?,
    val stepNumber: Int,
    val totalSteps: Int,
    val progressFraction: Float,
    val hearts: Int,
    val maxHearts: Int = 3,
    val selectedBlankOption: String? = null,
    val orderedTokenIndices: List<Int> = emptyList(),
    val selectedChoiceIndex: Int? = null,
    val feedback: ExerciseFeedback? = null,
    val isCompleted: Boolean = false,
    val accuracyPercent: Int = 100,
    val totalInteractiveSteps: Int = 0,
    val firstTryCorrect: Int = 0,
) {
    val canCheckAnswer: Boolean
        get() = feedback == null && when (val ex = currentExercise) {
            is LessonExercise.Concept -> true
            is LessonExercise.FillBlank -> selectedBlankOption != null
            is LessonExercise.OrderCode -> orderedTokenIndices.size == ex.correctOrder.size
            is LessonExercise.MultipleChoice -> selectedChoiceIndex != null
            null -> false
        }
}
