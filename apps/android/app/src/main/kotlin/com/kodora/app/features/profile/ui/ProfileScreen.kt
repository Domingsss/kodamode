package com.kodora.app.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.home.model.UserStats
import com.kodora.app.ui.components.BoltIcon
import com.kodora.app.ui.components.CheckIcon
import com.kodora.app.ui.components.ChevronRightIcon
import com.kodora.app.ui.components.ClockIcon
import com.kodora.app.ui.components.CodeBracketsIcon
import com.kodora.app.ui.components.CompassIcon
import com.kodora.app.ui.components.FlameIcon
import com.kodora.app.ui.components.LanguagePickerSheet
import com.kodora.app.ui.components.LogoutIcon
import com.kodora.app.ui.components.SparkleIcon
import com.kodora.app.ui.components.TargetIcon
import com.kodora.app.ui.components.TrophyIcon
import com.kodora.app.ui.theme.KodoraBg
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
import com.kodora.app.ui.theme.KodoraSans
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraSurfaceElevated
import com.kodora.app.ui.theme.KodoraTextLight
import com.kodora.app.ui.theme.KodoraTextMuted
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary
import java.time.LocalDate

private val DAILY_MINUTE_OPTIONS = listOf(5, 10, 15, 30)
private val WEEK_DAYS = listOf("S", "T", "Q", "Q", "S", "S", "D")

// Tela de perfil pessoal com métricas, ritmo semanal e ajustes rápidos do plano de estudos.
@Composable
fun ProfileScreen(
    user: UserProfile,
    stats: UserStats,
    activeProgressPercent: Int,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onSelectDailyMinutes: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLanguagePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KodoraBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PersonalHeaderCard(user = user)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ProfileMetricCard(
                label = "Sequência",
                value = "${stats.streakDays}d",
                icon = { FlameIcon(tint = KodoraOrange, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
            )
            ProfileMetricCard(
                label = "Experiência",
                value = "${stats.xp} XP",
                icon = { BoltIcon(tint = KodoraGold, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
            )
            ProfileMetricCard(
                label = "Nível",
                value = "Nv. ${stats.level}",
                icon = { TrophyIcon(tint = KodoraPurpleLight, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
            )
        }

        WeeklyRhythmCard(
            activeProgressPercent = activeProgressPercent,
            languageLabel = user.targetLanguage.label,
            activeWeekDays = stats.activeWeekDays,
        )

        StudyPlanCard(
            user = user,
            onOpenLanguagePicker = { showLanguagePicker = true },
            onSelectDailyMinutes = onSelectDailyMinutes,
        )

        LogoutButton(onClick = onLogout)
    }

    if (showLanguagePicker) {
        LanguagePickerSheet(
            currentLanguage = user.targetLanguage,
            preferredArea = user.techArea,
            onSelectLanguage = { language ->
                onSelectLanguage(language)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false },
        )
    }
}

@Composable
private fun PersonalHeaderCard(user: UserProfile) {
    val occupationDetail = user.occupationDetail?.trim()?.takeIf { it.isNotEmpty() }
    val bioPillText = if (occupationDetail != null) {
        "${user.occupation.label} ($occupationDetail) · ${user.age} anos"
    } else {
        "${user.occupation.label} · ${user.age} anos"
    }

    val cardShape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(KodoraSurface)
            .border(1.dp, KodoraHairline, cardShape)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(KodoraPurple, KodoraCoral),
                    ),
                )
                .padding(2.5.dp)
                .clip(CircleShape)
                .background(KodoraSurfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = extractInitials(user.name),
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = user.name,
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = user.email,
                color = KodoraTextSecondary,
                fontFamily = KodoraSans,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(KodoraSurfaceElevated)
                    .border(1.dp, KodoraHairline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = bioPillText,
                    color = KodoraTextLight,
                    fontFamily = KodoraSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ProfileMetricCard(
    label: String,
    value: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(cardShape)
            .background(KodoraSurface)
            .border(1.dp, KodoraHairline, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                color = KodoraTextPrimary,
                fontFamily = KodoraMono,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                color = KodoraTextSecondary,
                fontFamily = KodoraSans,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// Card semanal que destaca os dias efetivamente estudados (0 = segunda .. 6 = domingo) e o dia atual.
@Composable
private fun WeeklyRhythmCard(
    activeProgressPercent: Int,
    languageLabel: String,
    activeWeekDays: Set<Int>,
) {
    val todayIndex = remember { (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6) }
    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(KodoraSurface)
            .border(1.dp, KodoraHairline, cardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Ritmo da semana",
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$activeProgressPercent% em $languageLabel",
                color = KodoraMint,
                fontFamily = KodoraMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WEEK_DAYS.forEachIndexed { index, dayLabel ->
                val isStudied = index in activeWeekDays
                val isToday = index == todayIndex
                val pillShape = RoundedCornerShape(10.dp)

                val bgColor = when {
                    isStudied -> KodoraMintSoft
                    isToday -> KodoraCoralSoft
                    else -> KodoraBg
                }
                val borderColor = when {
                    isStudied -> KodoraMint
                    isToday -> KodoraCoral
                    else -> KodoraBorderSubtle
                }
                val labelColor = when {
                    isStudied -> KodoraMint
                    isToday -> KodoraCoral
                    else -> KodoraTextMuted
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(pillShape)
                        .background(bgColor)
                        .border(
                            width = if (isStudied || isToday) 1.25.dp else 1.dp,
                            color = borderColor,
                            shape = pillShape,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = dayLabel,
                        color = labelColor,
                        fontFamily = KodoraMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier.size(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            isStudied -> CheckIcon(
                                tint = KodoraMint,
                                modifier = Modifier.size(11.dp),
                            )
                            isToday -> Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(KodoraCoral),
                            )
                            else -> Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(KodoraBorderSubtle),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyPlanCard(
    user: UserProfile,
    onOpenLanguagePicker: () -> Unit,
    onSelectDailyMinutes: (Int) -> Unit,
) {
    val cardShape = RoundedCornerShape(20.dp)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Plano de estudos",
            color = KodoraTextPrimary,
            fontFamily = KodoraSans,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(KodoraSurface)
                .border(1.dp, KodoraHairline, cardShape),
        ) {
            StudyPlanRow(
                label = "Linguagem atual",
                value = user.targetLanguage.label,
                icon = {
                    CodeBracketsIcon(
                        tint = KodoraPurpleLight,
                        modifier = Modifier.size(17.dp),
                    )
                },
                trailing = {
                    ChevronRightIcon(
                        tint = KodoraTextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                },
                onClick = onOpenLanguagePicker,
            )

            HorizontalDivider(thickness = 1.dp, color = KodoraHairline)

            StudyPlanRow(
                label = "Área de tecnologia",
                value = user.techArea.label,
                icon = {
                    CompassIcon(
                        tint = KodoraPurpleLight,
                        modifier = Modifier.size(17.dp),
                    )
                },
            )

            HorizontalDivider(thickness = 1.dp, color = KodoraHairline)

            StudyPlanRow(
                label = "Nível inicial",
                value = user.languageLevel.label,
                icon = {
                    SparkleIcon(
                        tint = KodoraGold,
                        modifier = Modifier.size(17.dp),
                    )
                },
            )

            HorizontalDivider(thickness = 1.dp, color = KodoraHairline)

            StudyPlanRow(
                label = "Objetivo",
                value = user.learningGoal.label,
                icon = {
                    TargetIcon(
                        tint = KodoraCoral,
                        modifier = Modifier.size(17.dp),
                    )
                },
            )

            HorizontalDivider(thickness = 1.dp, color = KodoraHairline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ClockIcon(
                            tint = KodoraOrange,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = "Meta diária",
                            color = KodoraTextSecondary,
                            fontFamily = KodoraSans,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = "${user.dailyStudyMinutes} min / dia",
                        color = KodoraTextPrimary,
                        fontFamily = KodoraMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DAILY_MINUTE_OPTIONS.forEach { minutes ->
                        val isSelected = user.dailyStudyMinutes == minutes
                        val chipShape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(if (isSelected) KodoraCoralSoft else KodoraBg)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) KodoraCoral else KodoraHairline,
                                    shape = chipShape,
                                )
                                .clickable { onSelectDailyMinutes(minutes) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${minutes}m",
                                color = if (isSelected) KodoraTextPrimary else KodoraTextSecondary,
                                fontFamily = KodoraMono,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyPlanRow(
    label: String,
    value: String,
    icon: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }

    Row(
        modifier = rowModifier.padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            icon()
            Text(
                text = label,
                color = KodoraTextSecondary,
                fontFamily = KodoraSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                color = KodoraTextPrimary,
                fontFamily = KodoraSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailing != null) {
                Spacer(modifier = Modifier.width(6.dp))
                trailing()
            }
        }
    }
}

@Composable
private fun LogoutButton(onClick: () -> Unit) {
    val buttonShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(buttonShape)
            .background(KodoraCoralSoft)
            .border(1.dp, KodoraCoral.copy(alpha = 0.35f), buttonShape)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LogoutIcon(
            tint = KodoraErrorText,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Sair da conta",
            color = KodoraErrorText,
            fontFamily = KodoraSans,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

private fun extractInitials(fullName: String): String {
    val parts = fullName.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }

    return when {
        parts.isEmpty() -> "KD"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}
