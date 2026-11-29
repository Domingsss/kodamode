package com.kodora.app.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.kodora.app.features.auth.model.ChoiceOption

@Composable
fun <T> RegisterChoiceScreen(
    stepNumber: Int,
    totalSteps: Int,
    title: String,
    subtitle: String,
    options: List<ChoiceOption<T>>,
    selectedValue: T?,
    ctaLabel: String,
    error: String?,
    onSelect: (T) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    OnboardingShell(
        stepNumber = stepNumber,
        totalSteps = totalSteps,
        title = title,
        subtitle = subtitle,
        ctaLabel = ctaLabel,
        ctaEnabled = selectedValue != null,
        error = error,
        onBack = onBack,
        onCtaClick = onContinue,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                ChoiceCard(
                    option = option,
                    selected = selectedValue == option.id,
                    onClick = { onSelect(option.id) },
                )
            }
        }
    }
}
