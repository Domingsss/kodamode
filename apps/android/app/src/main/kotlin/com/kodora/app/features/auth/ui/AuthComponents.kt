package com.kodora.app.features.auth.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.ChoiceOption
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraBorder
import com.kodora.app.ui.theme.KodoraBorderSubtle
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraCoralShadow
import com.kodora.app.ui.theme.KodoraCoralSoft
import com.kodora.app.ui.theme.KodoraErrorText
import com.kodora.app.ui.theme.KodoraLockedShadow
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraPurple
import com.kodora.app.ui.theme.KodoraPurpleLight
import com.kodora.app.ui.theme.KodoraPurpleShadow
import com.kodora.app.ui.theme.KodoraPurpleSoft
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraSurfaceMuted
import com.kodora.app.ui.theme.KodoraTextMuted
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary

@Composable
fun KodoraTactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = KodoraCoral,
    shadowColor: Color = KodoraCoralShadow,
    cornerRadius: Dp = 16.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "buttonScale",
    )

    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (enabled) containerColor else KodoraSurfaceMuted
    val bottomColor = if (enabled) shadowColor else KodoraLockedShadow
    val contentColor = if (enabled) KodoraTextPrimary else KodoraTextMuted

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
            .padding(vertical = 15.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
fun KodoraPurpleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KodoraTactileButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = KodoraPurple,
        shadowColor = KodoraPurpleShadow,
        cornerRadius = 14.dp,
    )
}

@Composable
fun KodoraBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(KodoraSurface)
            .border(2.dp, KodoraBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "←",
            color = KodoraTextSecondary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
fun KodoraErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(KodoraCoralSoft)
            .border(1.dp, KodoraCoral.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = message,
            color = KodoraErrorText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 16.sp,
        )
    }
}

@Composable
fun KodoraTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    suffix: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label.uppercase(),
            color = KodoraTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = KodoraTextMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            suffix = suffix?.let {
                {
                    Text(
                        text = it,
                        color = KodoraTextMuted,
                        fontFamily = KodoraMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (isPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = KodoraSurface,
                unfocusedContainerColor = KodoraSurface,
                focusedBorderColor = KodoraPurple,
                unfocusedBorderColor = KodoraBorder,
                focusedTextColor = KodoraTextPrimary,
                unfocusedTextColor = KodoraTextPrimary,
                cursorColor = KodoraCoral,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun OnboardingShell(
    stepNumber: Int,
    totalSteps: Int,
    title: String,
    subtitle: String,
    ctaLabel: String,
    ctaEnabled: Boolean,
    error: String?,
    onBack: () -> Unit,
    onCtaClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val targetProgress = stepNumber.toFloat() / totalSteps.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "onboardingProgress",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KodoraBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // Top bar: Back + animated progress + step counter
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KodoraBackButton(onClick = onBack)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(KodoraBorderSubtle),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(KodoraPurple, KodoraCoral),
                            ),
                        ),
                )
            }

            Text(
                text = "%02d/%02d".format(stepNumber, totalSteps),
                color = KodoraTextSecondary,
                fontFamily = KodoraMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Scrollable content area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = title,
                color = KodoraTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 28.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = KodoraTextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            Spacer(modifier = Modifier.height(20.dp))

            content()

            if (error != null) {
                Spacer(modifier = Modifier.height(14.dp))
                KodoraErrorBanner(message = error)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        KodoraTactileButton(
            text = ctaLabel,
            enabled = ctaEnabled,
            onClick = onCtaClick,
        )
    }
}

@Composable
fun <T> ChoiceCard(
    option: ChoiceOption<T>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardScale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) KodoraCoral else KodoraBorder,
        animationSpec = tween(200),
        label = "cardBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) KodoraCoralSoft else KodoraSurface,
        animationSpec = tween(200),
        label = "cardBg",
    )

    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(shape)
            .background(if (selected) KodoraCoralShadow else Color.Transparent)
            .padding(bottom = if (selected) 3.dp else 0.dp)
            .clip(shape)
            .background(backgroundColor)
            .border(2.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (option.levelBars != null) {
                    SignalBars(level = option.levelBars, active = selected)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (option.tag != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) KodoraCoral else KodoraSurfaceMuted)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = option.tag,
                                    color = if (selected) KodoraTextPrimary else KodoraTextSecondary,
                                    fontFamily = KodoraMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Text(
                            text = option.label,
                            color = KodoraTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                        )

                        if (option.badge != null) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(KodoraPurpleSoft)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = option.badge,
                                    color = KodoraPurpleLight,
                                    fontFamily = KodoraMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = option.description,
                        color = KodoraTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Radio indicator
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) KodoraCoral else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (selected) KodoraCoral else Color(0xFF48506B),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(KodoraTextPrimary),
                    )
                }
            }
        }
    }
}

@Composable
private fun SignalBars(level: Int, active: Boolean) {
    val heights = listOf(8.dp, 12.dp, 16.dp, 20.dp)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(KodoraBg)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        heights.forEachIndexed { index, barHeight ->
            val filled = index < level
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(
                        when {
                            filled && active -> KodoraCoral
                            filled -> KodoraPurple
                            else -> KodoraBorder
                        },
                    ),
            )
        }
    }
}
