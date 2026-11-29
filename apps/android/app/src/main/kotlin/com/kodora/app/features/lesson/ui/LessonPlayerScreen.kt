package com.kodora.app.features.lesson.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.home.model.LessonNode
import com.kodora.app.features.lesson.model.ExerciseFeedback
import com.kodora.app.features.lesson.model.LessonExercise
import com.kodora.app.features.lesson.model.LessonPlayerUiState
import com.kodora.app.features.lesson.viewmodel.LessonPlayerSession
import com.kodora.app.ui.components.AwardIcon
import com.kodora.app.ui.components.BoltIcon
import com.kodora.app.ui.components.BookOpenIcon
import com.kodora.app.ui.components.CheckIcon
import com.kodora.app.ui.components.CloseIcon
import com.kodora.app.ui.components.HeartIcon
import com.kodora.app.ui.components.SparkleIcon
import com.kodora.app.ui.components.TargetIcon
import com.kodora.app.ui.components.UndoIcon
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraBorderSubtle
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraCoralShadow
import com.kodora.app.ui.theme.KodoraCoralSoft
import com.kodora.app.ui.theme.KodoraErrorText
import com.kodora.app.ui.theme.KodoraGold
import com.kodora.app.ui.theme.KodoraGoldSoft
import com.kodora.app.ui.theme.KodoraHairline
import com.kodora.app.ui.theme.KodoraLockedShadow
import com.kodora.app.ui.theme.KodoraMint
import com.kodora.app.ui.theme.KodoraMintSoft
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraPurple
import com.kodora.app.ui.theme.KodoraPurpleLight
import com.kodora.app.ui.theme.KodoraPurpleShadow
import com.kodora.app.ui.theme.KodoraPurpleSoft
import com.kodora.app.ui.theme.KodoraSans
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraSurfaceCardBottom
import com.kodora.app.ui.theme.KodoraSurfaceCardTop
import com.kodora.app.ui.theme.KodoraSurfaceElevated
import com.kodora.app.ui.theme.KodoraSurfaceMuted
import com.kodora.app.ui.theme.KodoraTextLight
import com.kodora.app.ui.theme.KodoraTextMuted
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary

private val KodoraMintShadow = Color(0xFF1D9E70)
private const val BLANK_PLACEHOLDER = "_____"

/**
 * Tela interativa do player de lições do Kodora com exercícios práticos passo a passo.
 */
@Composable
fun LessonPlayerScreen(
    lesson: LessonNode,
    language: TargetLanguage,
    onClose: () -> Unit,
    onLessonCompleted: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val session = remember(lesson.id, language) { LessonPlayerSession(lesson, language) }
    val state by session.uiState.collectAsState()

    BackHandler(
        onBack = {
            if (state.isCompleted) {
                onLessonCompleted(lesson.id)
            } else {
                onClose()
            }
        },
    )

    // Mantém referência do exercício por passo para evitar troca visual prematura durante a saída do AnimatedContent.
    val exerciseCache = remember(lesson.id, language) {
        mutableMapOf<Pair<Int, String?>, LessonExercise?>()
    }
    val stepKey = state.stepNumber to state.currentExercise?.id
    if (state.currentExercise != null) {
        exerciseCache[stepKey] = state.currentExercise
    }

    // Guarda o último feedback exibido para preservar estilo e texto durante o slideOut.
    var lastFeedback by remember(lesson.id, language) { mutableStateOf<ExerciseFeedback?>(null) }
    if (state.feedback != null) {
        lastFeedback = state.feedback
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KodoraBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        if (state.isCompleted) {
            LessonCelebrationView(
                state = state,
                onBackToTrack = { onLessonCompleted(lesson.id) },
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                PlayerTopBar(
                    progressFraction = state.progressFraction,
                    hearts = state.hearts,
                    maxHearts = state.maxHearts,
                    onClose = onClose,
                )

                LessonContextStrip(
                    lessonTitle = state.lessonTitle,
                    languageLabel = state.languageLabel,
                    stepNumber = state.stepNumber,
                    totalSteps = state.totalSteps,
                )

                AnimatedContent(
                    targetState = stepKey,
                    transitionSpec = {
                        (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(260)))
                            .togetherWith(
                                slideOutHorizontally(tween(210)) { -it / 3 } + fadeOut(tween(180)),
                            )
                    },
                    modifier = Modifier.weight(1f),
                    label = "lessonExerciseTransition",
                ) { targetKey ->
                    val exercise = exerciseCache[targetKey] ?: state.currentExercise
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        when (exercise) {
                            is LessonExercise.Concept -> ConceptExerciseBody(exercise = exercise)
                            is LessonExercise.FillBlank -> FillBlankExerciseBody(
                                exercise = exercise,
                                selectedOption = state.selectedBlankOption,
                                feedback = state.feedback,
                                onSelectOption = session::selectBlankOption,
                            )
                            is LessonExercise.OrderCode -> OrderCodeExerciseBody(
                                exercise = exercise,
                                orderedTokenIndices = state.orderedTokenIndices,
                                feedback = state.feedback,
                                onTapToken = session::tapBankToken,
                                onRemoveToken = session::removeOrderedToken,
                                onClearTokens = session::clearOrderedTokens,
                            )
                            is LessonExercise.MultipleChoice -> MultipleChoiceExerciseBody(
                                exercise = exercise,
                                selectedIndex = state.selectedChoiceIndex,
                                feedback = state.feedback,
                                onSelectChoice = session::selectChoice,
                            )
                            null -> Unit
                        }

                        if (state.hearts == 0 && state.feedback == null) {
                            Spacer(modifier = Modifier.height(18.dp))
                            HeartsDepletedBanner(onRefill = session::refillHearts)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                PlayerBottomBar(
                    currentExercise = state.currentExercise,
                    canCheckAnswer = state.canCheckAnswer,
                    feedback = state.feedback,
                    lastFeedback = lastFeedback,
                    onCheck = session::checkCurrentAnswer,
                    onContinue = session::continueToNext,
                )
            }
        }
    }
}

@Composable
private fun PlayerTopBar(
    progressFraction: Float,
    hearts: Int,
    maxHearts: Int,
    onClose: () -> Unit,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 380),
        label = "lessonProgressBar",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KodoraSurface)
                .border(1.dp, KodoraHairline, RoundedCornerShape(12.dp))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            CloseIcon(
                tint = KodoraTextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(CircleShape)
                .background(KodoraBorderSubtle),
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(KodoraPurple, KodoraCoral),
                            ),
                        ),
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(KodoraSurface)
                .border(1.dp, KodoraHairline, CircleShape)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (index in 0 until maxHearts) {
                val hasHeart = index < hearts
                HeartIcon(
                    tint = if (hasHeart) KodoraCoral else KodoraTextMuted,
                    filled = hasHeart,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun LessonContextStrip(
    lessonTitle: String,
    languageLabel: String,
    stepNumber: Int,
    totalSteps: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$languageLabel · $lessonTitle",
            color = KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Text(
            text = "${stepNumber.coerceAtLeast(1)}/${totalSteps.coerceAtLeast(1)}",
            color = KodoraTextMuted,
            fontFamily = KodoraMono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ConceptExerciseBody(
    exercise: LessonExercise.Concept,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(KodoraPurpleSoft)
                .border(1.dp, KodoraPurple.copy(alpha = 0.45f), CircleShape)
                .padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BookOpenIcon(
                tint = KodoraPurpleLight,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "Conceito",
                color = KodoraPurpleLight,
                fontFamily = KodoraSans,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = exercise.prompt,
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 28.sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = exercise.explanation,
            color = KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        )

        if (exercise.codeSnippet.isNotBlank()) {
            Spacer(modifier = Modifier.height(18.dp))
            LessonCodeCard(code = exercise.codeSnippet)
        }

        if (exercise.bulletPoints.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(KodoraSurface)
                    .border(1.dp, KodoraHairline, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Pontos principais",
                    color = KodoraTextPrimary,
                    fontFamily = KodoraSans,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )

                exercise.bulletPoints.forEach { point ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(KodoraMintSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            CheckIcon(
                                tint = KodoraMint,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        Text(
                            text = point,
                            color = KodoraTextLight,
                            fontFamily = KodoraSans,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FillBlankExerciseBody(
    exercise: LessonExercise.FillBlank,
    selectedOption: String?,
    feedback: ExerciseFeedback?,
    onSelectOption: (String) -> Unit,
) {
    val blankText = selectedOption ?: BLANK_PLACEHOLDER
    val tokenColor = when {
        feedback?.isCorrect == true -> KodoraMint
        feedback?.isCorrect == false -> KodoraErrorText
        selectedOption != null -> KodoraMint
        else -> KodoraPurpleLight
    }
    val tokenBackground = when {
        feedback?.isCorrect == true -> KodoraMintSoft
        feedback?.isCorrect == false -> KodoraCoralSoft
        selectedOption != null -> KodoraMintSoft
        else -> KodoraPurpleSoft
    }
    val accentColor = when {
        feedback?.isCorrect == true -> KodoraMint
        feedback?.isCorrect == false -> KodoraCoral
        else -> KodoraPurple
    }

    val annotatedCode = remember(exercise.codeWithBlank, blankText, tokenColor, tokenBackground) {
        buildAnnotatedString {
            val parts = exercise.codeWithBlank.split(BLANK_PLACEHOLDER, limit = 2)
            withStyle(SpanStyle(color = KodoraTextLight)) {
                append(parts.firstOrNull().orEmpty())
            }
            if (parts.size > 1) {
                withStyle(
                    SpanStyle(
                        color = tokenColor,
                        background = tokenBackground,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                    ),
                ) {
                    append(blankText)
                }
                withStyle(SpanStyle(color = KodoraTextLight)) {
                    append(parts[1])
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = exercise.prompt,
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 26.sp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        LessonCodeCard(
            annotatedCode = annotatedCode,
            accentColor = accentColor,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Escolha o trecho correto",
            color = KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            exercise.options.chunked(2).forEach { rowOptions ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowOptions.forEach { option ->
                        FillBlankOptionKeycap(
                            option = option,
                            isSelected = option == selectedOption,
                            isCorrectOption = option == exercise.correctOption,
                            feedback = feedback,
                            onClick = { onSelectOption(option) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    if (rowOptions.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FillBlankOptionKeycap(
    option: String,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    feedback: ExerciseFeedback?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetBg = when {
        feedback != null && isCorrectOption -> KodoraMintSoft
        feedback != null && isSelected && !feedback.isCorrect -> KodoraCoralSoft
        feedback != null -> KodoraSurface.copy(alpha = 0.55f)
        isSelected -> KodoraCoralSoft
        else -> KodoraSurface
    }
    val targetBorder = when {
        feedback != null && isCorrectOption -> KodoraMint
        feedback != null && isSelected && !feedback.isCorrect -> KodoraCoral
        feedback != null -> KodoraBorderSubtle
        isSelected -> KodoraCoral
        else -> KodoraHairline
    }
    val targetLip = when {
        feedback != null && isCorrectOption -> KodoraMintShadow
        feedback != null && isSelected && !feedback.isCorrect -> KodoraCoralShadow
        feedback == null && isSelected -> KodoraCoralShadow
        else -> KodoraBorderSubtle
    }
    val textColor = when {
        feedback != null && isCorrectOption -> KodoraMint
        feedback != null && isSelected && !feedback.isCorrect -> KodoraErrorText
        feedback != null -> KodoraTextMuted
        isSelected -> KodoraTextPrimary
        else -> KodoraTextLight
    }

    val bgColor by animateColorAsState(targetBg, tween(180), label = "blankBg")
    val borderColor by animateColorAsState(targetBorder, tween(180), label = "blankBorder")
    val borderWidth = if (isSelected || (feedback != null && isCorrectOption)) 1.5.dp else 1.dp
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(targetLip)
            .padding(bottom = 3.dp)
            .clip(shape)
            .background(KodoraBg)
            .background(bgColor)
            .border(borderWidth, borderColor, shape)
            .clickable(enabled = feedback == null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = option,
            color = textColor,
            fontFamily = KodoraMono,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderCodeExerciseBody(
    exercise: LessonExercise.OrderCode,
    orderedTokenIndices: List<Int>,
    feedback: ExerciseFeedback?,
    onTapToken: (Int) -> Unit,
    onRemoveToken: (Int) -> Unit,
    onClearTokens: () -> Unit,
) {
    val targetBorderColor by animateColorAsState(
        targetValue = when {
            feedback?.isCorrect == true -> KodoraMint
            feedback?.isCorrect == false -> KodoraCoral
            orderedTokenIndices.isNotEmpty() -> KodoraPurple.copy(alpha = 0.65f)
            else -> KodoraHairline
        },
        animationSpec = tween(200),
        label = "orderTargetBorder",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = exercise.prompt,
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 26.sp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Linha montada",
                color = KodoraTextSecondary,
                fontFamily = KodoraSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )

            if (orderedTokenIndices.isNotEmpty() && feedback == null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KodoraSurface)
                        .border(1.dp, KodoraHairline, CircleShape)
                        .clickable(onClick = onClearTokens)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    UndoIcon(
                        tint = KodoraTextSecondary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "Limpar",
                        color = KodoraTextLight,
                        fontFamily = KodoraSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val targetShape = RoundedCornerShape(16.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 98.dp)
                .clip(targetShape)
                .background(KodoraBg)
                .border(1.5.dp, targetBorderColor, targetShape)
                .padding(14.dp),
            contentAlignment = if (orderedTokenIndices.isEmpty()) Alignment.CenterStart else Alignment.TopStart,
        ) {
            if (orderedTokenIndices.isEmpty()) {
                Text(
                    text = "Toque nos blocos abaixo na ordem correta",
                    color = KodoraTextMuted,
                    fontFamily = KodoraMono,
                    fontSize = 12.sp,
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    orderedTokenIndices.forEachIndexed { positionInAnswer, tokenIndex ->
                        val token = exercise.shuffledTokens.getOrNull(tokenIndex) ?: return@forEachIndexed
                        val chipBg = when {
                            feedback?.isCorrect == true -> KodoraMintSoft
                            feedback?.isCorrect == false -> KodoraCoralSoft
                            else -> KodoraSurfaceElevated
                        }
                        val chipBorder = when {
                            feedback?.isCorrect == true -> KodoraMint
                            feedback?.isCorrect == false -> KodoraCoral
                            else -> KodoraPurpleLight.copy(alpha = 0.55f)
                        }
                        val chipText = when {
                            feedback?.isCorrect == true -> KodoraMint
                            feedback?.isCorrect == false -> KodoraErrorText
                            else -> KodoraTextPrimary
                        }

                        CodeTokenChip(
                            token = token,
                            backgroundColor = chipBg,
                            borderColor = chipBorder,
                            lipColor = KodoraBorderSubtle,
                            textColor = chipText,
                            enabled = feedback == null,
                            onClick = { onRemoveToken(positionInAnswer) },
                        )
                    }
                }
            }
        }

        if (feedback?.isCorrect == false) {
            Spacer(modifier = Modifier.height(12.dp))
            LessonCodeCard(
                code = "Esperado: ${exercise.correctOrder.joinToString(" ")}",
                accentColor = KodoraMint,
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Blocos disponíveis",
            color = KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            exercise.shuffledTokens.forEachIndexed { index, token ->
                val isUsed = index in orderedTokenIndices
                if (isUsed) {
                    // Espaço reservado opaco evita que os blocos restantes saltem de posição ao tocar.
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(KodoraSurface.copy(alpha = 0.35f))
                            .border(1.dp, KodoraBorderSubtle, RoundedCornerShape(10.dp))
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = token,
                            fontFamily = KodoraMono,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.alpha(0f),
                        )
                    }
                } else {
                    CodeTokenChip(
                        token = token,
                        backgroundColor = KodoraSurface,
                        borderColor = KodoraHairline,
                        lipColor = KodoraBorderSubtle,
                        textColor = KodoraTextPrimary,
                        enabled = feedback == null,
                        onClick = { onTapToken(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeTokenChip(
    token: String,
    backgroundColor: Color,
    borderColor: Color,
    lipColor: Color,
    textColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(lipColor)
            .padding(bottom = 2.dp)
            .clip(shape)
            .background(KodoraBg)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = token,
            color = textColor,
            fontFamily = KodoraMono,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun MultipleChoiceExerciseBody(
    exercise: LessonExercise.MultipleChoice,
    selectedIndex: Int?,
    feedback: ExerciseFeedback?,
    onSelectChoice: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = exercise.prompt,
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 26.sp,
        )

        if (!exercise.codeSnippet.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            LessonCodeCard(code = exercise.codeSnippet)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            exercise.options.forEachIndexed { index, optionText ->
                val letter = ('A' + index).toString()
                val isSelected = index == selectedIndex
                val isCorrectOption = index == exercise.correctIndex

                val targetBg = when {
                    feedback != null && isCorrectOption -> KodoraMintSoft
                    feedback != null && isSelected && !feedback.isCorrect -> KodoraCoralSoft
                    feedback != null -> KodoraSurface.copy(alpha = 0.55f)
                    isSelected -> KodoraCoralSoft
                    else -> KodoraSurface
                }
                val targetBorder = when {
                    feedback != null && isCorrectOption -> KodoraMint
                    feedback != null && isSelected && !feedback.isCorrect -> KodoraCoral
                    feedback != null -> KodoraBorderSubtle
                    isSelected -> KodoraCoral
                    else -> KodoraHairline
                }
                val badgeBg = when {
                    feedback != null && isCorrectOption -> KodoraMint
                    feedback != null && isSelected && !feedback.isCorrect -> KodoraCoral
                    isSelected -> KodoraCoral
                    else -> KodoraSurfaceMuted
                }
                val badgeTextColor = when {
                    feedback != null && isCorrectOption -> KodoraBg
                    feedback != null && isSelected && !feedback.isCorrect -> KodoraTextPrimary
                    isSelected -> KodoraTextPrimary
                    else -> KodoraTextSecondary
                }
                val optionTextColor = when {
                    feedback != null && isCorrectOption -> KodoraTextPrimary
                    feedback != null && isSelected && !feedback.isCorrect -> KodoraErrorText
                    feedback != null -> KodoraTextMuted
                    isSelected -> KodoraTextPrimary
                    else -> KodoraTextLight
                }

                val bgColor by animateColorAsState(targetBg, tween(180), label = "choiceBg")
                val borderColor by animateColorAsState(targetBorder, tween(180), label = "choiceBorder")
                val borderWidth = if (isSelected || (feedback != null && isCorrectOption)) 1.5.dp else 1.dp
                val shape = RoundedCornerShape(16.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(KodoraBg)
                        .background(bgColor)
                        .border(borderWidth, borderColor, shape)
                        .clickable(enabled = feedback == null) { onSelectChoice(index) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(badgeBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter,
                            color = badgeTextColor,
                            fontFamily = KodoraMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = optionText,
                        color = optionTextColor,
                        fontFamily = KodoraSans,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f),
                    )

                    if (feedback != null && isCorrectOption) {
                        CheckIcon(
                            tint = KodoraMint,
                            modifier = Modifier.size(16.dp),
                        )
                    } else if (feedback != null && isSelected && !feedback.isCorrect) {
                        CloseIcon(
                            tint = KodoraCoral,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeartsDepletedBanner(
    onRefill: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(KodoraSurfaceElevated)
            .border(1.dp, KodoraPurple.copy(alpha = 0.55f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(KodoraCoralSoft),
                contentAlignment = Alignment.Center,
            ) {
                HeartIcon(
                    tint = KodoraCoral,
                    filled = false,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Suas vidas zeraram",
                    color = KodoraTextPrimary,
                    fontFamily = KodoraSans,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Recupere suas vidas para continuar praticando sem perder o progresso.",
                    color = KodoraTextSecondary,
                    fontFamily = KodoraSans,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        PlayerTactileButton(
            text = "Recarregar foco e continuar",
            onClick = onRefill,
            containerColor = KodoraPurple,
            shadowColor = KodoraPurpleShadow,
        )
    }
}

@Composable
private fun PlayerBottomBar(
    currentExercise: LessonExercise?,
    canCheckAnswer: Boolean,
    feedback: ExerciseFeedback?,
    lastFeedback: ExerciseFeedback?,
    onCheck: () -> Unit,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visible = feedback == null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                if (currentExercise is LessonExercise.Concept) {
                    PlayerTactileButton(
                        text = "Entendi, praticar →",
                        onClick = onContinue,
                        containerColor = KodoraCoral,
                        shadowColor = KodoraCoralShadow,
                    )
                } else {
                    PlayerTactileButton(
                        text = "Verificar resposta",
                        enabled = canCheckAnswer,
                        onClick = onCheck,
                        containerColor = KodoraCoral,
                        shadowColor = KodoraCoralShadow,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = feedback != null,
            enter = slideInVertically(tween(240)) { it } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(150)),
        ) {
            val activeFeedback = feedback ?: lastFeedback
            if (activeFeedback != null) {
                FeedbackBottomPanel(
                    feedback = activeFeedback,
                    onContinue = onContinue,
                )
            }
        }
    }
}

@Composable
private fun FeedbackBottomPanel(
    feedback: ExerciseFeedback,
    onContinue: () -> Unit,
) {
    val panelTint = if (feedback.isCorrect) KodoraMintSoft else KodoraCoralSoft
    val borderColor = if (feedback.isCorrect) KodoraMint else KodoraCoral
    val titleColor = if (feedback.isCorrect) KodoraMint else KodoraErrorText
    val panelShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(KodoraSurface)
            .background(panelTint)
            .border(1.5.dp, borderColor, panelShape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(panelTint)
                    .border(1.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (feedback.isCorrect) {
                    CheckIcon(
                        tint = KodoraMint,
                        modifier = Modifier.size(14.dp),
                    )
                } else {
                    CloseIcon(
                        tint = KodoraCoral,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Text(
                text = feedback.title,
                color = titleColor,
                fontFamily = KodoraSans,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = feedback.explanation,
            color = KodoraTextLight,
            fontFamily = KodoraSans,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        PlayerTactileButton(
            text = "Continuar →",
            onClick = onContinue,
            containerColor = if (feedback.isCorrect) KodoraMint else KodoraCoral,
            shadowColor = if (feedback.isCorrect) KodoraMintShadow else KodoraCoralShadow,
            contentColor = if (feedback.isCorrect) KodoraBg else KodoraTextPrimary,
        )
    }
}

@Composable
private fun LessonCelebrationView(
    state: LessonPlayerUiState,
    onBackToTrack: () -> Unit,
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }

    val badgeScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.65f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "celebrationAwardScale",
    )
    val haloTransition = rememberInfiniteTransition(label = "celebrationHaloPulse")
    val haloScale by haloTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "celebrationHaloScale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        KodoraGold.copy(alpha = 0.08f),
                        KodoraBg,
                        KodoraMint.copy(alpha = 0.07f),
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.scale(badgeScale),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .scale(haloScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(KodoraGoldSoft, KodoraMintSoft),
                            ),
                        )
                        .border(1.dp, KodoraGold.copy(alpha = 0.35f), CircleShape),
                )
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(KodoraSurfaceCardTop)
                        .background(KodoraGoldSoft)
                        .border(2.dp, KodoraGold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AwardIcon(
                        tint = KodoraGold,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Lição concluída!",
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.lessonTitle,
                color = KodoraTextSecondary,
                fontFamily = KodoraSans,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(KodoraPurpleSoft)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = state.languageLabel,
                    color = KodoraPurpleLight,
                    fontFamily = KodoraMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CelebrationMetricCard(
                    icon = { BoltIcon(tint = KodoraGold, modifier = Modifier.size(18.dp)) },
                    headline = "+${state.xpReward} XP",
                    subtitle = "Experiência",
                    accentColor = KodoraGold,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                CelebrationMetricCard(
                    icon = { TargetIcon(tint = KodoraMint, modifier = Modifier.size(18.dp)) },
                    headline = "${state.accuracyPercent}%",
                    subtitle = "precisão",
                    accentColor = KodoraMint,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                CelebrationMetricCard(
                    icon = { SparkleIcon(tint = KodoraPurpleLight, modifier = Modifier.size(18.dp)) },
                    headline = "${state.totalInteractiveSteps}",
                    subtitle = if (state.totalInteractiveSteps == 1) "desafio" else "desafios",
                    accentColor = KodoraPurpleLight,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            PlayerTactileButton(
                text = "Voltar para a trilha →",
                onClick = onBackToTrack,
                containerColor = KodoraCoral,
                shadowColor = KodoraCoralShadow,
            )
        }
    }
}

@Composable
private fun CelebrationMetricCard(
    icon: @Composable () -> Unit,
    headline: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(KodoraSurfaceCardTop, KodoraSurfaceCardBottom),
                ),
            )
            .border(1.dp, KodoraHairline, cardShape)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = headline,
            color = accentColor,
            fontFamily = KodoraMono,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            color = KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun LessonCodeCard(
    code: String,
    modifier: Modifier = Modifier,
    accentColor: Color = KodoraPurple,
) {
    LessonCodeCard(
        annotatedCode = AnnotatedString(code),
        modifier = modifier,
        accentColor = accentColor,
    )
}

@Composable
private fun LessonCodeCard(
    annotatedCode: AnnotatedString,
    modifier: Modifier = Modifier,
    accentColor: Color = KodoraPurple,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(KodoraBg)
            .border(1.dp, KodoraHairline, shape),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accentColor),
        )
        Text(
            text = annotatedCode,
            color = KodoraTextLight,
            fontFamily = KodoraMono,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun PlayerTactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = KodoraCoral,
    shadowColor: Color = KodoraCoralShadow,
    contentColor: Color = KodoraTextPrimary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "playerButtonScale",
    )

    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (enabled) containerColor else KodoraSurfaceMuted
    val bottomColor = if (enabled) shadowColor else KodoraLockedShadow
    val labelColor = if (enabled) contentColor else KodoraTextMuted

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(shape)
            .background(bottomColor)
            .padding(bottom = if (pressed && enabled) 1.dp else 4.dp)
            .clip(shape)
            .background(bgColor)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = labelColor,
            fontFamily = KodoraSans,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
    }
}
