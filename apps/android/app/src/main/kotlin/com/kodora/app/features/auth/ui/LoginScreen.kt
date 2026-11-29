package com.kodora.app.features.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraBorder
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraPurple
import com.kodora.app.ui.theme.KodoraPurpleShadow
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraTextMuted
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary
import com.kodora.app.ui.theme.KodoraTheme

@Composable
fun LoginScreen(
    error: String?,
    onLogin: (email: String, password: String) -> Unit,
    onStartRegister: () -> Unit,
    onBackToWelcome: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KodoraBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KodoraBackButton(onClick = onBackToWelcome)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(KodoraPurpleShadow)
                        .padding(bottom = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(KodoraPurple),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "</>",
                        color = KodoraTextPrimary,
                        fontFamily = KodoraMono,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Entrar no Kodora",
                    color = KodoraTextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Continue sua sequência de estudos de onde parou.",
                    color = KodoraTextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            KodoraTextField(
                label = "E-mail",
                value = email,
                onValueChange = { email = it },
                placeholder = "voce@exemplo.com",
                keyboardType = KeyboardType.Email,
            )

            Spacer(modifier = Modifier.height(14.dp))

            KodoraTextField(
                label = "Senha",
                value = password,
                onValueChange = { password = it },
                placeholder = "Digite sua senha",
                keyboardType = KeyboardType.Password,
                isPassword = true,
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(14.dp))
                KodoraErrorBanner(message = error)
            }

            Spacer(modifier = Modifier.height(20.dp))

            KodoraTactileButton(
                text = "Entrar",
                onClick = { onLogin(email, password) },
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(KodoraSurface)
                .border(2.dp, KodoraBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Ainda não tem conta?",
                color = KodoraTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Crie seu perfil e monte sua trilha personalizada em menos de 1 minuto.",
                color = KodoraTextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            KodoraPurpleButton(
                text = "Sou novo · Criar conta",
                onClick = onStartRegister,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    KodoraTheme {
        LoginScreen(
            error = null,
            onLogin = { _, _ -> },
            onStartRegister = {},
            onBackToWelcome = {},
        )
    }
}
