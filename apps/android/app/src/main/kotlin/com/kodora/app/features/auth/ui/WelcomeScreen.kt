package com.kodora.app.features.auth.ui

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.ui.components.BoltIcon
import com.kodora.app.ui.components.FlameIcon
import com.kodora.app.ui.theme.KodoraBg
import com.kodora.app.ui.theme.KodoraBlue
import com.kodora.app.ui.theme.KodoraBorder
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraGold
import com.kodora.app.ui.theme.KodoraGoldSoft
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraOrange
import com.kodora.app.ui.theme.KodoraOrangeSoft
import com.kodora.app.ui.theme.KodoraPurple
import com.kodora.app.ui.theme.KodoraPurpleLight
import com.kodora.app.ui.theme.KodoraPurpleShadow
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraTextLight
import com.kodora.app.ui.theme.KodoraTextMuted
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary
import com.kodora.app.ui.theme.KodoraTheme

@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcomeFloat")
    val floatOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cardFloatY",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        KodoraPurple.copy(alpha = 0.14f),
                        KodoraBg,
                        KodoraCoral.copy(alpha = 0.10f),
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top brand bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(KodoraPurpleShadow)
                            .padding(bottom = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(KodoraPurple),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "</>",
                            color = KodoraTextPrimary,
                            fontFamily = KodoraMono,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "KODORA",
                        color = KodoraTextPrimary,
                        fontFamily = KodoraMono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KodoraSurface)
                        .border(1.dp, KodoraBorder, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "ANDROID · BETA",
                        color = KodoraTextSecondary,
                        fontFamily = KodoraMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Center hero visual + copy
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Floating code & gamification preview card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = floatOffsetY.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(KodoraSurface)
                        .border(2.dp, KodoraBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(KodoraCoral))
                            Box(Modifier.size(10.dp).clip(CircleShape).background(KodoraGold))
                            Box(Modifier.size(10.dp).clip(CircleShape).background(KodoraPurple))
                        }
                        Text(
                            text = "TRILHA_DIARIA.SQL",
                            color = KodoraTextSecondary,
                            fontFamily = KodoraMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(KodoraBg)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = KodoraPurpleLight)) { append("SELECT ") }
                                withStyle(SpanStyle(color = KodoraTextPrimary)) { append("evolucao") }
                            },
                            fontFamily = KodoraMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = KodoraPurpleLight)) { append("FROM ") }
                                withStyle(SpanStyle(color = KodoraBlue)) { append("kodora_trilhas") }
                            },
                            fontFamily = KodoraMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = KodoraPurpleLight)) { append("WHERE ") }
                                withStyle(SpanStyle(color = KodoraTextPrimary)) { append("pratica_diaria ") }
                                withStyle(SpanStyle(color = KodoraCoral)) { append("= ") }
                                withStyle(SpanStyle(color = KodoraGold)) { append("true") }
                                withStyle(SpanStyle(color = KodoraTextMuted)) { append(";") }
                            },
                            fontFamily = KodoraMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(KodoraOrangeSoft)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            FlameIcon(
                                tint = KodoraOrange,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "10 min/dia",
                                color = KodoraOrange,
                                fontFamily = KodoraMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(KodoraGoldSoft)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            BoltIcon(
                                tint = KodoraGold,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "+20 XP",
                                color = KodoraGold,
                                fontFamily = KodoraMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Aprenda tecnologia no seu ritmo, todos os dias.",
                    color = KodoraTextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Lições curtas, código na prática e uma trilha personalizada para o seu momento na área de tech.",
                    color = KodoraTextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Lições curtas", "Prática real", "Sob medida").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(KodoraSurface)
                                .border(1.dp, KodoraBorder, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = tag,
                                color = KodoraTextLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }

            // Bottom floating speech bubble ("balãozinho") + Começar button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(KodoraSurface)
                        .border(2.dp, KodoraBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "Pronto para sua primeira linha de código?",
                        color = KodoraTextLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                KodoraTactileButton(
                    text = "Começar  →",
                    onClick = onStart,
                    cornerRadius = 99.dp,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    KodoraTheme {
        WelcomeScreen(onStart = {})
    }
}
