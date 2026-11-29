package com.kodora.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.auth.model.TechArea
import com.kodora.app.features.auth.model.languagesForTechArea
import com.kodora.app.ui.theme.KodoraBorderStrong
import com.kodora.app.ui.theme.KodoraCoral
import com.kodora.app.ui.theme.KodoraCoralSoft
import com.kodora.app.ui.theme.KodoraHairline
import com.kodora.app.ui.theme.KodoraMint
import com.kodora.app.ui.theme.KodoraMintSoft
import com.kodora.app.ui.theme.KodoraMono
import com.kodora.app.ui.theme.KodoraPurpleLight
import com.kodora.app.ui.theme.KodoraPurpleSoft
import com.kodora.app.ui.theme.KodoraSurface
import com.kodora.app.ui.theme.KodoraSurfaceElevated
import com.kodora.app.ui.theme.KodoraTextPrimary
import com.kodora.app.ui.theme.KodoraTextSecondary

/**
 * Sheet modal para troca rápida de linguagem ativa, filtrável por área de tecnologia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    currentLanguage: TargetLanguage,
    preferredArea: TechArea,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Garante que a linguagem atual apareça visível logo na abertura do seletor
    var selectedArea by remember(currentLanguage, preferredArea) {
        mutableStateOf(
            if (currentLanguage in languagesForTechArea(preferredArea)) preferredArea else null,
        )
    }

    val areaFilters: List<TechArea?> = remember { listOf(null) + TechArea.entries }
    val displayedLanguages = remember(selectedArea) {
        if (selectedArea == null) TargetLanguage.entries else languagesForTechArea(selectedArea)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KodoraSurface,
        contentColor = KodoraTextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = KodoraBorderStrong) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Escolher linguagem",
                    color = KodoraTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Troque de trilha quando quiser.",
                    color = KodoraTextSecondary,
                    fontSize = 13.sp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = areaFilters,
                    key = { it?.name ?: "ALL" },
                ) { area ->
                    AreaFilterChip(
                        label = area?.label ?: "Todas",
                        selected = selectedArea == area,
                        onClick = { selectedArea = area },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(KodoraHairline),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 14.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = displayedLanguages,
                    key = { it.name },
                ) { language ->
                    LanguageOptionCard(
                        language = language,
                        selected = language == currentLanguage,
                        onClick = {
                            onSelectLanguage(language)
                            onDismiss()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AreaFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) KodoraCoralSoft else KodoraSurfaceElevated,
        animationSpec = tween(durationMillis = 180),
        label = "filterChipBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) KodoraCoral else KodoraHairline,
        animationSpec = tween(durationMillis = 180),
        label = "filterChipBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) KodoraTextPrimary else KodoraTextSecondary,
        animationSpec = tween(durationMillis = 180),
        label = "filterChipText",
    )

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun LanguageOptionCard(
    language: TargetLanguage,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) KodoraCoralSoft else KodoraSurfaceElevated,
        animationSpec = tween(durationMillis = 180),
        label = "languageCardBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) KodoraCoral else KodoraHairline,
        animationSpec = tween(durationMillis = 180),
        label = "languageCardBorder",
    )
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) KodoraCoral else KodoraPurpleSoft)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = language.tag,
                        color = if (selected) KodoraTextPrimary else KodoraPurpleLight,
                        fontFamily = KodoraMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Text(
                    text = language.label,
                    color = KodoraTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = language.description,
                color = KodoraTextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(KodoraMintSoft)
                    .border(width = 1.dp, color = KodoraMint, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CheckIcon(
                    tint = KodoraMint,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
