package com.kodora.app.features.navigation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.home.model.LessonNode
import com.kodora.app.features.home.ui.HomeScreen
import com.kodora.app.features.home.viewmodel.HomeViewModel
import com.kodora.app.features.lesson.ui.LessonPlayerScreen
import com.kodora.app.features.navigation.model.NavTab
import com.kodora.app.features.profile.ui.ProfileScreen
import com.kodora.app.ui.components.ProfileIcon
import com.kodora.app.ui.components.RoadmapIcon
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraHairline
import com.kodora.app.ui.theme.KodoraSans
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary

// Shell autenticado com troca suave entre Trilha/Perfil e transição para o player interativo de lições.
@Composable
fun MainAppShell(
    currentUser: UserProfile,
    homeViewModel: HomeViewModel,
    onLanguageChanged: (TargetLanguage) -> Unit,
    onDailyMinutesChanged: (Int) -> Unit,
    onLogout: () -> Unit,
) {
    var activeTab by rememberSaveable { mutableStateOf(NavTab.HOME) }
    var activeLesson by remember { mutableStateOf<LessonNode?>(null) }
    val homeState by homeViewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KodoraBg)
            .statusBarsPadding(),
    ) {
        AnimatedContent(
            targetState = activeLesson,
            transitionSpec = {
                if (targetState != null) {
                    (fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 8 }) togetherWith
                        fadeOut(tween(180))
                } else {
                    fadeIn(tween(240)) togetherWith
                        (fadeOut(tween(200)) + slideOutVertically(tween(240)) { it / 8 })
                }
            },
            contentKey = { it?.id },
            label = "lessonPlayerTransition",
        ) { lesson ->
            if (lesson != null) {
                LessonPlayerScreen(
                    lesson = lesson,
                    language = homeState.activeLanguage,
                    onClose = { activeLesson = null },
                    onLessonCompleted = { lessonId ->
                        homeViewModel.completeLesson(lessonId)
                        activeLesson = null
                    },
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Crossfade(
                        targetState = activeTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "mainTabSwitch",
                    ) { tab ->
                        when (tab) {
                            NavTab.HOME -> HomeScreen(
                                userName = currentUser.name,
                                preferredArea = currentUser.techArea,
                                dailyStudyMinutes = currentUser.dailyStudyMinutes,
                                viewModel = homeViewModel,
                                onLanguageChanged = onLanguageChanged,
                                onStartLesson = { activeLesson = it },
                            )

                            NavTab.PROFILE -> ProfileScreen(
                                user = currentUser,
                                stats = homeState.snapshot.stats,
                                activeProgressPercent = homeState.snapshot.activeUnit.progressPercent,
                                onSelectLanguage = onLanguageChanged,
                                onSelectDailyMinutes = onDailyMinutesChanged,
                                onLogout = onLogout,
                            )
                        }
                    }

                    BottomNavBar(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = 260.dp)
            .fillMaxWidth()
            .clip(CircleShape)
            .background(KodoraSurface)
            .border(1.5.dp, KodoraHairline, CircleShape)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        NavTab.entries.forEach { tab ->
            val isActive = tab == activeTab
            val pillBg by animateColorAsState(
                targetValue = if (isActive) KodoraCoral else Color.Transparent,
                animationSpec = tween(durationMillis = 220),
                label = "navTabPillBg",
            )
            val contentTint by animateColorAsState(
                targetValue = if (isActive) KodoraTextPrimary else KodoraTextSecondary,
                animationSpec = tween(durationMillis = 220),
                label = "navTabContentTint",
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(pillBg)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (tab) {
                    NavTab.HOME -> RoadmapIcon(
                        tint = contentTint,
                        modifier = Modifier.size(18.dp),
                    )

                    NavTab.PROFILE -> ProfileIcon(
                        tint = contentTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tab.label,
                    color = contentTint,
                    fontFamily = KodoraSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
