package com.kodora.app.features.home.model

import com.kodora.app.features.auth.model.LanguageLevel
import com.kodora.app.features.auth.model.TargetLanguage

/**
 * Métricas principais exibidas no cabeçalho da trilha e no perfil do aluno.
 */
data class UserStats(
    val level: Int,
    val streakDays: Int,
    val xp: Int,
    val completedLessonsCount: Int,
    val activeWeekDays: Set<Int> = emptySet(),
)

/**
 * Resumo da unidade ativa usado no card principal de "Continuar aprendendo".
 */
data class ActiveUnit(
    val language: TargetLanguage,
    val courseTitle: String,
    val unitTitle: String,
    val unitTagline: String,
    val currentLessonId: String,
    val currentLessonCode: String,
    val currentLessonTitle: String,
    val currentCodeSnippet: String,
    val estimatedMinutes: Int,
    val progressPercent: Int,
    val completedCount: Int,
    val totalCount: Int,
)

enum class LessonNodeStatus {
    COMPLETED,
    CURRENT,
    LOCKED,
}

enum class LessonNodeKind(val label: String) {
    LESSON("Aula"),
    PRACTICE("Prática"),
    REVIEW("Revisão"),
    CHECKPOINT("Desafio"),
}

/**
 * Nó individual da linha do tempo editorial com conteúdo prático da lição.
 */
data class LessonNode(
    val id: String,
    val number: String,
    val title: String,
    val summary: String,
    val codeSnippet: String,
    val learningPoints: List<String>,
    val kind: LessonNodeKind,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val status: LessonNodeStatus,
    val unitNumber: Int = 1,
    val unitTitle: String = "",
) {
    val canOpen: Boolean
        get() = status == LessonNodeStatus.COMPLETED || status == LessonNodeStatus.CURRENT
}

data class HomeSnapshot(
    val stats: UserStats,
    val activeUnit: ActiveUnit,
    val nodes: List<LessonNode>,
)

/**
 * Define quais lições iniciais já começam concluídas de acordo com o nível informado no cadastro.
 */
fun initialCompletedIds(
    language: TargetLanguage,
    level: LanguageLevel,
): Set<String> {
    val initialCompletedCount = when (level) {
        LanguageLevel.BEGINNER_ZERO -> 0
        LanguageLevel.BASIC -> 1
        LanguageLevel.INTERMEDIATE -> 2
        LanguageLevel.ADVANCED -> 3
    }
    if (initialCompletedCount == 0) return emptySet()

    return CourseCatalog.trackFor(language)
        .lessons
        .take(initialCompletedCount)
        .mapTo(linkedSetOf()) { it.id }
}

/**
 * Monta o estado completo da trilha para a linguagem ativa a partir das lições concluídas e do XP.
 */
fun snapshotForLanguage(
    language: TargetLanguage,
    completedIds: Set<String> = emptySet(),
    totalXp: Int = 0,
    streakDays: Int = 1,
    activeWeekDays: Set<Int> = emptySet(),
): HomeSnapshot {
    val track = CourseCatalog.trackFor(language)

    // Apenas o primeiro nó ainda não concluído fica liberado como CURRENT; os seguintes seguem LOCKED.
    var currentAssigned = false
    val nodes = track.lessons.map { template ->
        val status = when {
            template.id in completedIds -> LessonNodeStatus.COMPLETED
            !currentAssigned -> {
                currentAssigned = true
                LessonNodeStatus.CURRENT
            }
            else -> LessonNodeStatus.LOCKED
        }
        LessonNode(
            id = template.id,
            number = template.number,
            title = template.title,
            summary = template.summary,
            codeSnippet = template.codeSnippet,
            learningPoints = template.learningPoints,
            kind = template.kind,
            estimatedMinutes = template.estimatedMinutes,
            xpReward = template.xpReward,
            status = status,
            unitNumber = template.unitNumber,
            unitTitle = template.unitTitle,
        )
    }

    val completedCount = nodes.count { it.status == LessonNodeStatus.COMPLETED }
    val totalCount = track.lessons.size
    val progressPercent = if (totalCount == 0) 0 else (completedCount * 100) / totalCount
    val focusLesson = nodes.firstOrNull { it.status == LessonNodeStatus.CURRENT } ?: nodes.last()
    val level = 1 + (totalXp / 100)

    return HomeSnapshot(
        stats = UserStats(
            level = level,
            streakDays = streakDays,
            xp = totalXp,
            completedLessonsCount = completedCount,
            activeWeekDays = activeWeekDays,
        ),
        activeUnit = ActiveUnit(
            language = language,
            courseTitle = language.label,
            unitTitle = focusLesson.unitTitle.ifBlank { track.unitTitle },
            unitTagline = track.unitTagline,
            currentLessonId = focusLesson.id,
            currentLessonCode = "Lição ${focusLesson.number}",
            currentLessonTitle = focusLesson.title,
            currentCodeSnippet = focusLesson.codeSnippet,
            estimatedMinutes = focusLesson.estimatedMinutes,
            progressPercent = progressPercent,
            completedCount = completedCount,
            totalCount = totalCount,
        ),
        nodes = nodes,
    )
}

fun initialHomeSnapshot(language: TargetLanguage = TargetLanguage.SQL): HomeSnapshot =
    snapshotForLanguage(language)
