package com.kodora.app.features.lesson

import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.home.model.CourseCatalog
import com.kodora.app.features.home.model.LessonNode
import com.kodora.app.features.home.model.LessonNodeKind
import com.kodora.app.features.home.model.LessonNodeStatus
import com.kodora.app.features.home.model.LessonTemplate
import com.kodora.app.features.lesson.model.LessonExercise
import com.kodora.app.features.lesson.model.LessonExerciseBank
import com.kodora.app.features.lesson.viewmodel.LessonPlayerSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonViewModelTest {

    @Test
    fun exerciseBankGeneratesValidFourStepSequenceForEveryTrackAndLesson() {
        val tracks = CourseCatalog.allTracks()
        assertEquals(21, tracks.size)

        tracks.forEach { track ->
            assertTrue("Trilha ${track.language} vazia", track.lessons.isNotEmpty())
            track.lessons.forEach { template ->
                val node = template.toNode()
                val exercises = LessonExerciseBank.exercisesFor(node, track.language)

                assertEquals("Esperados 4 exercícios para ${node.id}", 4, exercises.size)
                assertEquals(
                    listOf(
                        "${node.id}-concept",
                        "${node.id}-blank",
                        "${node.id}-order",
                        "${node.id}-choice",
                    ),
                    exercises.map { it.id },
                )

                val concept = exercises[0] as? LessonExercise.Concept
                assertNotNull("Passo 0 deve ser Concept em ${node.id}", concept)
                concept!!
                assertTrue(concept.prompt.isNotBlank())
                assertTrue(concept.explanation.isNotBlank())
                assertTrue(concept.codeSnippet.isNotBlank())
                assertTrue(concept.bulletPoints.isNotEmpty())
                assertTrue(concept.bulletPoints.all { it.isNotBlank() })

                val fillBlank = exercises[1] as? LessonExercise.FillBlank
                assertNotNull("Passo 1 deve ser FillBlank em ${node.id}", fillBlank)
                fillBlank!!
                assertTrue("Lacuna ausente em ${node.id}", "_____" in fillBlank.codeWithBlank)
                assertEquals(4, fillBlank.options.size)
                assertEquals(
                    "Opções duplicadas em FillBlank de ${node.id}: ${fillBlank.options}",
                    4,
                    fillBlank.options.distinct().size,
                )
                assertTrue(fillBlank.options.all { it.isNotBlank() })
                assertTrue(
                    "Resposta correta fora das opções em ${node.id}",
                    fillBlank.correctOption in fillBlank.options,
                )
                assertTrue(fillBlank.explanation.isNotBlank())

                val orderCode = exercises[2] as? LessonExercise.OrderCode
                assertNotNull("Passo 2 deve ser OrderCode em ${node.id}", orderCode)
                orderCode!!
                assertTrue(
                    "OrderCode deve ter >= 3 tokens em ${node.id}: ${orderCode.correctOrder}",
                    orderCode.correctOrder.size >= 3,
                )
                assertTrue(orderCode.correctOrder.all { it.isNotBlank() })
                assertEquals(
                    "Tokens embaralhados devem preservar multiset em ${node.id}",
                    orderCode.correctOrder.sorted(),
                    orderCode.shuffledTokens.sorted(),
                )
                assertNotEquals(
                    "Tokens embaralhados não podem ser iguais à ordem correta em ${node.id}",
                    orderCode.correctOrder,
                    orderCode.shuffledTokens,
                )
                assertTrue(orderCode.explanation.isNotBlank())

                val multipleChoice = exercises[3] as? LessonExercise.MultipleChoice
                assertNotNull("Passo 3 deve ser MultipleChoice em ${node.id}", multipleChoice)
                multipleChoice!!
                assertEquals(4, multipleChoice.options.size)
                assertEquals(
                    "Opções duplicadas em MultipleChoice de ${node.id}: ${multipleChoice.options}",
                    4,
                    multipleChoice.options.distinct().size,
                )
                assertTrue(multipleChoice.options.all { it.isNotBlank() })
                assertTrue(multipleChoice.correctIndex in 0..3)
                assertTrue(multipleChoice.explanation.isNotBlank())

                assertEquals(
                    "Geração deve ser determinística em ${node.id}",
                    exercises,
                    LessonExerciseBank.exercisesFor(node, track.language),
                )
            }
        }
    }

    @Test
    fun happyPathCompletesLessonWithFullAccuracyAndThreeHearts() {
        val track = CourseCatalog.trackFor(TargetLanguage.KOTLIN)
        val lesson = track.lessons.first().toNode()
        val session = LessonPlayerSession(lesson, TargetLanguage.KOTLIN)

        assertEquals(1, session.uiState.value.stepNumber)
        assertEquals(4, session.uiState.value.totalSteps)
        assertEquals(3, session.uiState.value.hearts)
        assertEquals(3, session.uiState.value.totalInteractiveSteps)
        assertTrue(session.uiState.value.canCheckAnswer)
        assertFalse(session.uiState.value.isCompleted)

        // Passo 1: Concept -> avança imediatamente
        session.continueToNext()
        assertEquals(2, session.uiState.value.stepNumber)
        assertFalse(session.uiState.value.canCheckAnswer)

        // Passo 2: FillBlank
        val blank = session.uiState.value.currentExercise as LessonExercise.FillBlank
        session.selectBlankOption(blank.correctOption)
        assertTrue(session.uiState.value.canCheckAnswer)
        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)
        assertEquals(1, session.uiState.value.firstTryCorrect)
        session.continueToNext()
        assertNull(session.uiState.value.selectedBlankOption)
        assertNull(session.uiState.value.feedback)

        // Passo 3: OrderCode
        val order = session.uiState.value.currentExercise as LessonExercise.OrderCode
        solveOrderExercise(session, order)
        assertTrue(session.uiState.value.canCheckAnswer)
        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)
        assertEquals(2, session.uiState.value.firstTryCorrect)
        session.continueToNext()
        assertTrue(session.uiState.value.orderedTokenIndices.isEmpty())

        // Passo 4: MultipleChoice
        val choice = session.uiState.value.currentExercise as LessonExercise.MultipleChoice
        session.selectChoice(choice.correctIndex)
        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)
        assertEquals(3, session.uiState.value.firstTryCorrect)
        session.continueToNext()

        val completed = session.uiState.value
        assertTrue(completed.isCompleted)
        assertNull(completed.currentExercise)
        assertEquals(1f, completed.progressFraction)
        assertEquals(100, completed.accuracyPercent)
        assertEquals(3, completed.hearts)
        assertEquals(3, completed.firstTryCorrect)
        assertEquals(lesson.xpReward, completed.xpReward)
    }

    @Test
    fun wrongAnswerDecrementsHeartsQueuesRetryAndLowersAccuracy() {
        val lesson = CourseCatalog.trackFor(TargetLanguage.SQL).lessons.first().toNode()
        val session = LessonPlayerSession(lesson, TargetLanguage.SQL)

        // Avança do Concept para FillBlank
        session.continueToNext()
        val blank = session.uiState.value.currentExercise as LessonExercise.FillBlank
        val wrongOption = blank.options.first { it != blank.correctOption }

        session.selectBlankOption(wrongOption)
        session.checkCurrentAnswer()

        val afterWrong = session.uiState.value
        assertFalse(afterWrong.feedback!!.isCorrect)
        assertEquals(2, afterWrong.hearts)
        assertEquals(0, afterWrong.firstTryCorrect)
        assertEquals(5, afterWrong.totalSteps)

        // Tentativa de alterar seleção com feedback visível deve ser ignorada
        session.selectBlankOption(blank.correctOption)
        assertEquals(wrongOption, session.uiState.value.selectedBlankOption)

        session.continueToNext()

        // OrderCode correto
        solveOrderExercise(session, session.uiState.value.currentExercise as LessonExercise.OrderCode)
        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)
        session.continueToNext()

        // MultipleChoice correto
        val choice = session.uiState.value.currentExercise as LessonExercise.MultipleChoice
        session.selectChoice(choice.correctIndex)
        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)
        session.continueToNext()

        // Deve apresentar a revisão re-enfileirada do FillBlank antes de concluir
        val retryState = session.uiState.value
        assertFalse(retryState.isCompleted)
        assertEquals(5, retryState.stepNumber)
        val retriedBlank = retryState.currentExercise as LessonExercise.FillBlank
        assertEquals(blank.id, retriedBlank.id)

        session.selectBlankOption(retriedBlank.correctOption)
        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)
        // Acertar na revisão não aumenta firstTryCorrect
        assertEquals(2, session.uiState.value.firstTryCorrect)
        session.continueToNext()

        val finished = session.uiState.value
        assertTrue(finished.isCompleted)
        assertEquals(2, finished.hearts)
        assertEquals(2, finished.firstTryCorrect)
        assertEquals(66, finished.accuracyPercent)
        assertEquals(1f, finished.progressFraction)
    }

    @Test
    fun orderCodeHandlesDuplicateTokensRemoveClearAndFeedbackGuards() {
        val sampleLesson = sampleLessonNode("custom-dup", TargetLanguage.PYTHON)
        val duplicateOrder = LessonExercise.OrderCode(
            id = "custom-dup-order",
            prompt = "Ordene os tokens com repetição:",
            shuffledTokens = listOf("x", ")", "x", "+", "("),
            correctOrder = listOf("(", "x", "+", "x", ")"),
            explanation = "Agrupa x + x entre parênteses.",
        )
        val exercises = listOf(
            LessonExercise.Concept(
                id = "custom-dup-concept",
                prompt = sampleLesson.title,
                explanation = sampleLesson.summary,
                codeSnippet = sampleLesson.codeSnippet,
                bulletPoints = sampleLesson.learningPoints,
            ),
            LessonExercise.FillBlank(
                id = "custom-dup-blank",
                prompt = "Complete:",
                codeWithBlank = "val total = _____",
                options = listOf("1", "2", "3", "4"),
                correctOption = "1",
                explanation = "Explicação.",
            ),
            duplicateOrder,
            LessonExercise.MultipleChoice(
                id = "custom-dup-choice",
                prompt = "Escolha:",
                codeSnippet = null,
                options = listOf("A", "B", "C", "D"),
                correctIndex = 0,
                explanation = "Explicação.",
            ),
        )

        val session = LessonPlayerSession(sampleLesson, TargetLanguage.PYTHON, exercises)
        session.continueToNext() // -> FillBlank
        session.selectBlankOption("1")
        session.checkCurrentAnswer()
        session.continueToNext() // -> OrderCode

        // Índices inválidos e repetição do mesmo índice devem ser ignorados
        session.tapBankToken(-1)
        session.tapBankToken(99)
        assertTrue(session.uiState.value.orderedTokenIndices.isEmpty())

        session.tapBankToken(4) // "("
        session.tapBankToken(0) // primeiro "x"
        session.tapBankToken(0) // mesmo índice -> no-op
        assertEquals(listOf(4, 0), session.uiState.value.orderedTokenIndices)

        // Segundo "x" tem índice diferente (2) e deve ser aceito
        session.tapBankToken(2)
        assertEquals(listOf(4, 0, 2), session.uiState.value.orderedTokenIndices)

        // Remover por posição e limpar
        session.removeOrderedToken(99)
        assertEquals(listOf(4, 0, 2), session.uiState.value.orderedTokenIndices)
        session.removeOrderedToken(1)
        assertEquals(listOf(4, 2), session.uiState.value.orderedTokenIndices)

        session.clearOrderedTokens()
        assertTrue(session.uiState.value.orderedTokenIndices.isEmpty())

        // Montar usando os dois índices distintos de "x" em ordem válida
        session.tapBankToken(4) // "("
        session.tapBankToken(2) // "x"
        session.tapBankToken(3) // "+"
        session.tapBankToken(0) // "x"
        session.tapBankToken(1) // ")"
        assertTrue(session.uiState.value.canCheckAnswer)

        session.checkCurrentAnswer()
        assertTrue(session.uiState.value.feedback?.isCorrect == true)

        // Mutações com feedback aberto devem ser no-op
        session.removeOrderedToken(0)
        session.clearOrderedTokens()
        session.tapBankToken(0)
        assertEquals(listOf(4, 2, 3, 0, 1), session.uiState.value.orderedTokenIndices)
    }

    @Test
    fun refillHeartsRestoresMaxHeartsAfterDepletion() {
        val lesson = CourseCatalog.trackFor(TargetLanguage.PYTHON).lessons.first().toNode()
        val session = LessonPlayerSession(lesson, TargetLanguage.PYTHON)

        session.continueToNext() // -> FillBlank
        val blank = session.uiState.value.currentExercise as LessonExercise.FillBlank
        val wrongBlank = blank.options.first { it != blank.correctOption }

        // Erro 1 -> 2 vidas
        session.selectBlankOption(wrongBlank)
        session.checkCurrentAnswer()
        assertEquals(2, session.uiState.value.hearts)
        session.continueToNext()

        // Erro 2 em OrderCode -> 1 vida
        val order = session.uiState.value.currentExercise as LessonExercise.OrderCode
        order.shuffledTokens.indices.forEach { session.tapBankToken(it) }
        session.checkCurrentAnswer()
        assertEquals(1, session.uiState.value.hearts)
        session.continueToNext()

        // Erro 3 em MultipleChoice -> 0 vidas
        val choice = session.uiState.value.currentExercise as LessonExercise.MultipleChoice
        val wrongChoice = (0..3).first { it != choice.correctIndex }
        session.selectChoice(wrongChoice)
        session.checkCurrentAnswer()
        assertEquals(0, session.uiState.value.hearts)

        session.refillHearts()
        assertEquals(3, session.uiState.value.hearts)
        assertEquals(session.uiState.value.maxHearts, session.uiState.value.hearts)
    }

    @Test
    fun guardsPreventPrematureContinueAndEmptyCheck() {
        val lesson = CourseCatalog.trackFor(TargetLanguage.JAVA).lessons.first().toNode()
        val session = LessonPlayerSession(lesson, TargetLanguage.JAVA)

        session.continueToNext() // -> FillBlank
        assertEquals(2, session.uiState.value.stepNumber)

        // Sem seleção: checkCurrentAnswer e continueToNext não avançam
        session.checkCurrentAnswer()
        assertNull(session.uiState.value.feedback)
        session.continueToNext()
        assertEquals(2, session.uiState.value.stepNumber)
    }

    private fun solveOrderExercise(
        session: LessonPlayerSession,
        order: LessonExercise.OrderCode,
    ) {
        val usedIndices = mutableSetOf<Int>()
        for (expectedToken in order.correctOrder) {
            val idx = order.shuffledTokens.indices.first { index ->
                index !in usedIndices && order.shuffledTokens[index] == expectedToken
            }
            usedIndices.add(idx)
            session.tapBankToken(idx)
        }
    }

    private fun LessonTemplate.toNode(): LessonNode = LessonNode(
        id = id,
        number = number,
        title = title,
        summary = summary,
        codeSnippet = codeSnippet,
        learningPoints = learningPoints,
        kind = kind,
        estimatedMinutes = estimatedMinutes,
        xpReward = xpReward,
        status = LessonNodeStatus.CURRENT,
    )

    private fun sampleLessonNode(
        id: String,
        @Suppress("UNUSED_PARAMETER") language: TargetLanguage,
    ): LessonNode = LessonNode(
        id = id,
        number = "01",
        title = "Exemplo de Teste",
        summary = "Resumo de teste para sessão.",
        codeSnippet = "val x = 1",
        learningPoints = listOf("Ponto de estudo 1", "Ponto de estudo 2"),
        kind = LessonNodeKind.LESSON,
        estimatedMinutes = 4,
        xpReward = 20,
        status = LessonNodeStatus.CURRENT,
    )
}
