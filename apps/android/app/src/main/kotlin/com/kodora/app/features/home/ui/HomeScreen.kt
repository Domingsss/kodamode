package com.kodora.app.features.home.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.TechArea
import com.kodora.app.features.home.model.ActiveUnit
import com.kodora.app.features.home.model.LessonNode
import com.kodora.app.features.home.model.LessonNodeKind
import com.kodora.app.features.home.model.LessonNodeStatus
import com.kodora.app.features.home.model.UserStats
import com.kodora.app.features.home.viewmodel.HomeViewModel
import com.kodora.app.ui.components.BoltIcon
import com.kodora.app.ui.components.CheckIcon
import com.kodora.app.ui.components.ChevronDownIcon
import com.kodora.app.ui.components.ClockIcon
import com.kodora.app.ui.components.CodeBracketsIcon
import com.kodora.app.ui.components.FlameIcon
import com.kodora.app.ui.components.LanguagePickerSheet
import com.kodora.app.ui.components.LockIcon
import com.kodora.app.ui.components.PlayIcon
import com.kodora.app.ui.components.RefreshIcon
import com.kodora.app.ui.components.RoadmapIcon
import com.kodora.app.ui.components.TrophyIcon
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraBorder
import com.kodora.app.ui.theme.KodoraBorderStrong
import com.kodora.app.ui.theme.KodoraBorderSubtle
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraCoralSoft
import com.kodora.app.ui.theme.KodoraErrorText
import com.kodora.app.ui.theme.KodoraGold
import com.kodora.app.ui.theme.KodoraHairline
import com.kodora.app.ui.theme.KodoraMint
import com.kodora.app.ui.theme.KodoraMintSoft
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraOrange
import com.kodora.app.ui.theme.KodoraPurple
import com.kodora.app.ui.theme.KodoraPurpleLight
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

// Tela principal da trilha no estilo Developer Studio + Linha do Tempo Editorial.
@Composable
fun HomeScreen(
    userName: String,
    preferredArea: TechArea,
    dailyStudyMinutes: Int,
    viewModel: HomeViewModel,
    onLanguageChanged: (TargetLanguage) -> Unit,
    onStartLesson: (LessonNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val snapshot = state.snapshot
    val activeUnit = snapshot.activeUnit
    val focusLesson = snapshot.nodes.firstOrNull { it.id == activeUnit.currentLessonId }
        ?: snapshot.nodes.lastOrNull()
    var showLanguagePicker by rememberSaveable { mutableStateOf(false) }

    val firstName = userName.trim()
        .split(Regex("\\s+"))
        .firstOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: "Dev"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(KodoraBg),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 112.dp,
        ),
    ) {
        item(key = "header") {
            TopHeaderRow(
                firstName = firstName,
                activeLanguage = state.activeLanguage,
                stats = snapshot.stats,
                onOpenLanguagePicker = { showLanguagePicker = true },
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        item(key = "hero_card") {
            // O CTA principal abre diretamente a lição em foco no player interativo.
            HeroStudioCard(
                unit = activeUnit,
                onResume = {
                    if (focusLesson != null) {
                        viewModel.clearSelection()
                        onStartLesson(focusLesson)
                    }
                },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item(key = "timeline_header") {
            TimelineSectionHeader(
                courseTitle = activeUnit.courseTitle,
                dailyStudyMinutes = dailyStudyMinutes,
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        itemsIndexed(
            items = snapshot.nodes,
            key = { _, node -> node.id },
        ) { index, node ->
            val previousNode = snapshot.nodes.getOrNull(index - 1)
            val nextNode = snapshot.nodes.getOrNull(index + 1)
            val isUnitStart = index == 0 || previousNode?.unitNumber != node.unitNumber
            val isUnitEnd = index == snapshot.nodes.lastIndex || nextNode?.unitNumber != node.unitNumber

            Column(modifier = Modifier.fillMaxWidth()) {
                if (isUnitStart) {
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(22.dp))
                    }
                    UnitChapterHeader(
                        unitNumber = node.unitNumber,
                        unitTitle = node.unitTitle,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                TimelineLessonRow(
                    node = node,
                    previousStatus = previousNode?.status,
                    isFirst = isUnitStart,
                    isLast = isUnitEnd,
                    onSelectNode = viewModel::selectNode,
                )
            }
        }
    }

    if (showLanguagePicker) {
        LanguagePickerSheet(
            currentLanguage = state.activeLanguage,
            preferredArea = preferredArea,
            onSelectLanguage = { language ->
                onLanguageChanged(language)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false },
        )
    }

    state.selectedLesson?.let { lesson ->
        LessonDetailSheet(
            lesson = lesson,
            onDismiss = viewModel::clearSelection,
            onStart = {
                viewModel.clearSelection()
                onStartLesson(lesson)
            },
        )
    }
}

@Composable
private fun TopHeaderRow(
    firstName: String,
    activeLanguage: TargetLanguage,
    stats: UserStats,
    onOpenLanguagePicker: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = "Olá, $firstName",
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(KodoraSurface)
                    .border(1.dp, KodoraHairline, CircleShape)
                    .clickable(onClick = onOpenLanguagePicker)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(KodoraPurpleSoft)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = activeLanguage.tag,
                        color = KodoraPurpleLight,
                        fontFamily = KodoraMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = activeLanguage.label,
                    color = KodoraTextPrimary,
                    fontFamily = KodoraSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ChevronDownIcon(
                    tint = KodoraTextSecondary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderStatPill(
                value = stats.streakDays.toString(),
                icon = { FlameIcon(tint = KodoraOrange, modifier = Modifier.size(16.dp)) },
            )
            HeaderStatPill(
                value = stats.xp.toString(),
                icon = { BoltIcon(tint = KodoraGold, modifier = Modifier.size(16.dp)) },
            )
        }
    }
}

@Composable
private fun HeaderStatPill(
    value: String,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(KodoraSurface)
            .border(1.dp, KodoraHairline, CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        icon()
        Text(
            text = value,
            color = KodoraTextPrimary,
            fontFamily = KodoraMono,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun HeroStudioCard(
    unit: ActiveUnit,
    onResume: () -> Unit,
) {
    val targetFraction = (unit.progressPercent.coerceIn(0, 100)) / 100f
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 500),
        label = "unitProgressBar",
    )

    val cardShape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(KodoraSurfaceCardTop, KodoraSurfaceCardBottom),
                ),
            )
            .border(1.dp, KodoraHairline, cardShape)
            .padding(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = unit.unitTitle,
                color = KodoraTextLight,
                fontFamily = KodoraSans,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(KodoraSurfaceMuted)
                    .border(1.dp, KodoraHairline, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "${unit.completedCount}/${unit.totalCount}",
                    color = KodoraTextLight,
                    fontFamily = KodoraMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = unit.currentLessonTitle,
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 25.sp,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = unit.unitTagline,
            color = KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )

        Spacer(modifier = Modifier.height(14.dp))

        CodeSnippetBlock(code = unit.currentCodeSnippet)

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(KodoraBorderSubtle),
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(KodoraPurple, KodoraCoral),
                            ),
                        ),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${unit.estimatedMinutes} min · ${unit.progressPercent}%",
                color = KodoraTextSecondary,
                fontFamily = KodoraMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(KodoraCoral)
                    .clickable(onClick = onResume)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Continuar lição →",
                    color = KodoraTextPrimary,
                    fontFamily = KodoraSans,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

// Bloco reutilizado no card principal e no detalhe da lição para manter padrão visual único.
@Composable
private fun CodeSnippetBlock(
    code: String,
    modifier: Modifier = Modifier,
) {
    val blockShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(blockShape)
            .background(KodoraBg)
            .border(1.dp, KodoraBorderSubtle, blockShape),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(KodoraPurple),
        )
        Text(
            text = code,
            color = KodoraTextLight,
            fontFamily = KodoraMono,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun TimelineSectionHeader(
    courseTitle: String,
    dailyStudyMinutes: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Roteiro de $courseTitle",
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(KodoraSurface)
                .border(1.dp, KodoraHairline, CircleShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            ClockIcon(
                tint = KodoraPurpleLight,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "Meta ${dailyStudyMinutes}m/dia",
                color = KodoraTextLight,
                fontFamily = KodoraMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

// Separador editorial que marca o início de cada unidade da trilha na linha do tempo.
@Composable
private fun UnitChapterHeader(
    unitNumber: Int,
    unitTitle: String,
) {
    val chapterTitle = unitTitle.substringAfter("·").trim().ifEmpty { unitTitle }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(KodoraPurpleSoft)
                .border(1.dp, KodoraPurple.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
            Text(
                text = "Unidade $unitNumber",
                color = KodoraPurpleLight,
                fontFamily = KodoraMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        if (chapterTitle.isNotEmpty()) {
            Text(
                text = chapterTitle,
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(KodoraHairline),
        )
    }
}

@Composable
private fun TimelineLessonRow(
    node: LessonNode,
    previousStatus: LessonNodeStatus?,
    isFirst: Boolean,
    isLast: Boolean,
    onSelectNode: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        TimelineRail(
            status = node.status,
            previousStatus = previousStatus,
            isFirst = isFirst,
            isLast = isLast,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp),
        ) {
            EditorialLessonCard(
                node = node,
                onClick = { onSelectNode(node.id) },
            )
        }
    }
}

// O trilho usa Canvas para ligar os conectores exatamente atrás do indicador circular sem falhas.
@Composable
private fun TimelineRail(
    status: LessonNodeStatus,
    previousStatus: LessonNodeStatus?,
    isFirst: Boolean,
    isLast: Boolean,
) {
    Box(
        modifier = Modifier
            .width(36.dp)
            .fillMaxHeight(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val indicatorCenterY = 14.dp.toPx() + 18.dp.toPx()
            val strokeWidth = 2.dp.toPx()

            if (!isFirst) {
                val topColor = if (previousStatus == LessonNodeStatus.COMPLETED) {
                    KodoraMint
                } else {
                    KodoraBorder
                }
                drawLine(
                    color = topColor,
                    start = Offset(centerX, 0f),
                    end = Offset(centerX, indicatorCenterY),
                    strokeWidth = strokeWidth,
                )
            }

            if (!isLast) {
                val bottomColor = if (status == LessonNodeStatus.COMPLETED) {
                    KodoraMint
                } else {
                    KodoraBorder
                }
                drawLine(
                    color = bottomColor,
                    start = Offset(centerX, indicatorCenterY),
                    end = Offset(centerX, size.height),
                    strokeWidth = strokeWidth,
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(top = 14.dp)
                .size(36.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (status) {
                LessonNodeStatus.COMPLETED -> {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(KodoraBg)
                            .background(KodoraMintSoft)
                            .border(1.5.dp, KodoraMint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        CheckIcon(
                            tint = KodoraMint,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                LessonNodeStatus.CURRENT -> {
                    val pulse = rememberInfiniteTransition(label = "currentNodePulse")
                    val ringAlpha by pulse.animateFloat(
                        initialValue = 0.18f,
                        targetValue = 0.48f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1300),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "currentNodeRingAlpha",
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(KodoraCoral.copy(alpha = ringAlpha)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(KodoraCoral),
                            contentAlignment = Alignment.Center,
                        ) {
                            PlayIcon(
                                tint = KodoraTextPrimary,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }

                LessonNodeStatus.LOCKED -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(KodoraSurfaceMuted)
                            .border(1.dp, KodoraBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        LockIcon(
                            tint = KodoraTextMuted,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialLessonCard(
    node: LessonNode,
    onClick: () -> Unit,
) {
    val isCurrent = node.status == LessonNodeStatus.CURRENT
    val isCompleted = node.status == LessonNodeStatus.COMPLETED
    val isLocked = node.status == LessonNodeStatus.LOCKED

    val containerColor = when (node.status) {
        LessonNodeStatus.CURRENT -> KodoraSurfaceElevated
        LessonNodeStatus.COMPLETED -> KodoraSurface
        LessonNodeStatus.LOCKED -> KodoraSurface.copy(alpha = 0.55f)
    }
    val borderColor = if (isCurrent) KodoraCoral else KodoraBorderSubtle
    val borderWidth = if (isCurrent) 1.5.dp else 1.dp
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .clickable(enabled = node.canOpen, onClick = onClick)
            .padding(if (isCurrent) 16.dp else 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Lição ${node.number}",
                    color = if (isCurrent) KodoraCoral else KodoraTextMuted,
                    fontFamily = KodoraMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                LessonKindChip(kind = node.kind, status = node.status)
            }

            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(KodoraMintSoft)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "+${node.xpReward} XP",
                        color = KodoraMint,
                        fontFamily = KodoraMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (isLocked) {
                Text(
                    text = "${node.estimatedMinutes} min",
                    color = KodoraTextMuted,
                    fontFamily = KodoraMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = node.title,
            color = when {
                isCurrent -> KodoraTextPrimary
                isCompleted -> KodoraTextLight
                else -> KodoraTextMuted
            },
            fontFamily = KodoraSans,
            fontSize = if (isCurrent) 16.sp else 15.sp,
            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
            lineHeight = 20.sp,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = node.summary,
            color = if (isLocked) KodoraTextMuted.copy(alpha = 0.8f) else KodoraTextSecondary,
            fontFamily = KodoraSans,
            fontSize = if (isCurrent) 13.sp else 12.sp,
            lineHeight = 18.sp,
            maxLines = if (isCurrent) 3 else 2,
            overflow = TextOverflow.Ellipsis,
        )

        if (isCurrent) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LessonMetricsRow(
                    estimatedMinutes = node.estimatedMinutes,
                    xpReward = node.xpReward,
                    xpTextColor = KodoraTextLight,
                    iconSize = 13.dp,
                    fontSize = 11.sp,
                )

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KodoraCoral)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    PlayIcon(
                        tint = KodoraTextPrimary,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "Iniciar",
                        color = KodoraTextPrimary,
                        fontFamily = KodoraSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonMetricsRow(
    estimatedMinutes: Int,
    xpReward: Int,
    xpTextColor: Color,
    iconSize: Dp,
    fontSize: TextUnit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ClockIcon(
                tint = KodoraTextSecondary,
                modifier = Modifier.size(iconSize),
            )
            Text(
                text = "$estimatedMinutes min",
                color = KodoraTextSecondary,
                fontFamily = KodoraMono,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BoltIcon(
                tint = KodoraGold,
                modifier = Modifier.size(iconSize),
            )
            Text(
                text = "+$xpReward XP",
                color = xpTextColor,
                fontFamily = KodoraMono,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun LessonKindChip(
    kind: LessonNodeKind,
    status: LessonNodeStatus,
) {
    val (bgColor, contentColor) = when (status) {
        LessonNodeStatus.CURRENT -> KodoraCoralSoft to KodoraErrorText
        LessonNodeStatus.COMPLETED -> KodoraSurfaceMuted to KodoraTextSecondary
        LessonNodeStatus.LOCKED -> KodoraBg to KodoraTextMuted
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LessonKindIcon(kind = kind, tint = contentColor)
        Text(
            text = kind.label,
            color = contentColor,
            fontFamily = KodoraSans,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun LessonKindIcon(
    kind: LessonNodeKind,
    tint: Color,
) {
    val iconModifier = Modifier.size(12.dp)
    when (kind) {
        LessonNodeKind.LESSON -> RoadmapIcon(tint = tint, modifier = iconModifier)
        LessonNodeKind.PRACTICE -> CodeBracketsIcon(tint = tint, modifier = iconModifier)
        LessonNodeKind.REVIEW -> RefreshIcon(tint = tint, modifier = iconModifier)
        LessonNodeKind.CHECKPOINT -> TrophyIcon(tint = tint, modifier = iconModifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LessonDetailSheet(
    lesson: LessonNode,
    onDismiss: () -> Unit,
    onStart: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isCompleted = lesson.status == LessonNodeStatus.COMPLETED

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KodoraSurface,
        contentColor = KodoraTextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = KodoraBorderStrong) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LessonKindChip(kind = lesson.kind, status = lesson.status)
                    Text(
                        text = "Lição ${lesson.number}",
                        color = KodoraTextSecondary,
                        fontFamily = KodoraMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                LessonMetricsRow(
                    estimatedMinutes = lesson.estimatedMinutes,
                    xpReward = lesson.xpReward,
                    xpTextColor = KodoraGold,
                    iconSize = 14.dp,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = lesson.title,
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 26.sp,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = lesson.summary,
                color = KodoraTextSecondary,
                fontFamily = KodoraSans,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            CodeSnippetBlock(code = lesson.codeSnippet)

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "O que você vai praticar",
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                lesson.learningPoints.forEach { point ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CheckIcon(
                            tint = KodoraMint,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp),
                        )
                        Text(
                            text = point,
                            color = KodoraTextLight,
                            fontFamily = KodoraSans,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            val buttonShape = RoundedCornerShape(14.dp)
            val buttonBg = if (isCompleted) KodoraSurfaceElevated else KodoraCoral
            val buttonModifier = Modifier
                .fillMaxWidth()
                .clip(buttonShape)
                .background(buttonBg)
                .let { base ->
                    if (isCompleted) base.border(1.dp, KodoraHairline, buttonShape) else base
                }
                .clickable(onClick = onStart)
                .padding(vertical = 14.dp)

            Box(
                modifier = buttonModifier,
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isCompleted) "Praticar novamente" else "Iniciar lição →",
                    color = KodoraTextPrimary,
                    fontFamily = KodoraSans,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
