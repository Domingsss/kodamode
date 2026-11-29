package com.kodora.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kodora.app.R

val KodoraSans = FontFamily(
    Font(R.font.nunito_400, FontWeight.Normal),
    Font(R.font.nunito_400, FontWeight.Medium),
    Font(R.font.nunito_600, FontWeight.SemiBold),
    Font(R.font.nunito_700, FontWeight.Bold),
    Font(R.font.nunito_800, FontWeight.ExtraBold),
    Font(R.font.nunito_900, FontWeight.Black),
)

val KodoraMono = FontFamily(
    Font(R.font.jetbrains_mono_600, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_700, FontWeight.Bold),
)

private val BaseTypography = Typography()

val KodoraTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = KodoraSans),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = KodoraSans),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = KodoraSans),
    headlineLarge = TextStyle(
        fontFamily = KodoraSans,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = KodoraSans,
        fontWeight = FontWeight.Black,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = KodoraSans),
    titleLarge = TextStyle(
        fontFamily = KodoraSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = KodoraSans,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = KodoraSans),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = KodoraSans),
    bodyMedium = TextStyle(
        fontFamily = KodoraSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = KodoraSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = KodoraSans),
    labelMedium = TextStyle(
        fontFamily = KodoraMono,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
    ),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = KodoraSans),
)
