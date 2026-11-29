package com.kodora.app.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kodora.app.features.auth.model.PersonalInfoDraft

@Composable
fun RegisterPersonalInfoScreen(
    stepNumber: Int,
    totalSteps: Int,
    draft: PersonalInfoDraft,
    error: String?,
    onChange: ((PersonalInfoDraft) -> PersonalInfoDraft) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    OnboardingShell(
        stepNumber = stepNumber,
        totalSteps = totalSteps,
        title = "Crie sua conta",
        subtitle = "Preencha suas informações pessoais para começarmos a montar seu perfil.",
        ctaLabel = "Continuar",
        ctaEnabled = true,
        error = error,
        onBack = onBack,
        onCtaClick = onContinue,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            KodoraTextField(
                label = "Nome completo",
                value = draft.name,
                onValueChange = { value -> onChange { it.copy(name = value) } },
                placeholder = "Ex.: Maria Silva",
            )
            KodoraTextField(
                label = "E-mail",
                value = draft.email,
                onValueChange = { value -> onChange { it.copy(email = value) } },
                placeholder = "voce@exemplo.com",
                keyboardType = KeyboardType.Email,
            )
            KodoraTextField(
                label = "Senha",
                value = draft.password,
                onValueChange = { value -> onChange { it.copy(password = value) } },
                placeholder = "Mínimo de 6 caracteres",
                keyboardType = KeyboardType.Password,
                isPassword = true,
            )
            KodoraTextField(
                label = "Confirmar senha",
                value = draft.confirmPassword,
                onValueChange = { value -> onChange { it.copy(confirmPassword = value) } },
                placeholder = "Repita sua senha",
                keyboardType = KeyboardType.Password,
                isPassword = true,
            )
        }
    }
}
