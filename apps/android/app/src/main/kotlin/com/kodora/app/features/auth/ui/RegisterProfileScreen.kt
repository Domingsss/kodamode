package com.kodora.app.features.auth.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.Occupation
import com.kodora.app.ui.theme.KodoraBorder
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraCoralShadow
import com.kodora.app.ui.theme.KodoraCoralSoft
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraSurfaceMuted
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary

@Composable
fun RegisterProfileScreen(
    stepNumber: Int,
    totalSteps: Int,
    userName: String,
    age: String,
    occupation: Occupation?,
    occupationDetail: String,
    error: String?,
    onAgeChange: (String) -> Unit,
    onOccupationSelect: (Occupation) -> Unit,
    onOccupationDetailChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val firstName = userName.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
    val title = if (firstName.isNotEmpty()) {
        "Conte um pouco sobre você, $firstName"
    } else {
        "Conte um pouco sobre você"
    }

    OnboardingShell(
        stepNumber = stepNumber,
        totalSteps = totalSteps,
        title = title,
        subtitle = "Saber sua idade e ocupação ajuda a adaptar exemplos e desafios ao seu dia a dia.",
        ctaLabel = "Continuar",
        ctaEnabled = true,
        error = error,
        onBack = onBack,
        onCtaClick = onContinue,
    ) {
        KodoraTextField(
            label = "Qual é a sua idade?",
            value = age,
            onValueChange = { raw -> onAgeChange(raw.filter { it.isDigit() }.take(3)) },
            placeholder = "Ex.: 22",
            keyboardType = KeyboardType.Number,
            suffix = "anos",
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "COM O QUE VOCÊ TRABALHA HOJE?",
            color = KodoraTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2-column grid of occupations
        val rows = Occupation.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { item ->
                        OccupationCard(
                            occupation = item,
                            selected = occupation == item,
                            onClick = { onOccupationSelect(item) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (occupation != null) {
            Spacer(modifier = Modifier.height(16.dp))
            KodoraTextField(
                label = "Cargo ou área específica (opcional)",
                value = occupationDetail,
                onValueChange = onOccupationDetailChange,
                placeholder = "Ex.: Engenharia, Administração, Vendas...",
            )
        }
    }
}

@Composable
private fun OccupationCard(
    occupation: Occupation,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) KodoraCoral else KodoraBorder,
        animationSpec = tween(200),
        label = "occBorder",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) KodoraCoralSoft else KodoraSurface,
        animationSpec = tween(200),
        label = "occBg",
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) KodoraCoralShadow else Color.Transparent)
            .padding(bottom = if (selected) 3.dp else 0.dp)
            .clip(shape)
            .background(bgColor)
            .border(2.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) KodoraCoral else KodoraSurfaceMuted)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = occupation.tag,
                    color = if (selected) KodoraTextPrimary else KodoraTextSecondary,
                    fontFamily = KodoraMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = occupation.label,
                color = KodoraTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 16.sp,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = occupation.description,
                color = KodoraTextSecondary,
                fontSize = 11.sp,
                lineHeight = 14.sp,
            )
        }
    }
}
