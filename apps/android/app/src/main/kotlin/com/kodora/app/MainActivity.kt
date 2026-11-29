package com.kodora.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kodora.app.features.auth.model.SharedPreferencesAuthStorage
import com.kodora.app.features.auth.model.UserProfile
import com.kodora.app.features.auth.ui.AuthFlowScreen
import com.kodora.app.features.auth.viewmodel.AuthViewModel
import com.kodora.app.features.home.model.SharedPreferencesProgressStorage
import com.kodora.app.features.home.viewmodel.HomeViewModel
import com.kodora.app.features.navigation.ui.MainAppShell
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            KodoraTheme {
                val storage = remember { SharedPreferencesAuthStorage(applicationContext) }
                val progressStorage = remember { SharedPreferencesProgressStorage(applicationContext) }
                val authViewModel: AuthViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return AuthViewModel(storage) as T
                        }
                    },
                )
                // Persiste XP, lições concluídas e dias ativos localmente entre reinícios do app.
                val homeViewModel: HomeViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return HomeViewModel(progressStorage) as T
                        }
                    },
                )
                val authState by authViewModel.uiState.collectAsState()
                val currentUser = authState.currentUser

                // Mantém o último usuário autenticado durante a transição de saída no logout.
                var lastAuthenticatedUser by remember { mutableStateOf<UserProfile?>(null) }
                if (currentUser != null) {
                    lastAuthenticatedUser = currentUser
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = KodoraBg,
                ) {
                    // Chaveia pelo ID para que alterações de linguagem/meta no Perfil não recriem o shell nem resetem a aba ativa.
                    Crossfade(
                        targetState = currentUser?.id,
                        animationSpec = tween(durationMillis = 320),
                        label = "rootAuthSwitch",
                    ) { userId ->
                        val user = if (currentUser?.id == userId) currentUser else lastAuthenticatedUser
                        if (userId == null || user == null) {
                            AuthFlowScreen(
                                state = authState,
                                viewModel = authViewModel,
                            )
                        } else {
                            LaunchedEffect(user.id, user.targetLanguage) {
                                homeViewModel.loadTrackForUser(user)
                            }
                            MainAppShell(
                                currentUser = user,
                                homeViewModel = homeViewModel,
                                onLanguageChanged = { lang ->
                                    homeViewModel.selectLanguage(lang)
                                    authViewModel.updateTargetLanguage(lang)
                                },
                                onDailyMinutesChanged = authViewModel::updateDailyStudyMinutes,
                                onLogout = authViewModel::logout,
                            )
                        }
                    }
                }
            }
        }
    }
}
