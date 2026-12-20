package com.ikykalok.Drop.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.ikykalok.Drop.domain.model.ConversionType
import com.ikykalok.Drop.domain.model.ThemeMode

@Immutable
data class DropColors(
    val themeMode: ThemeMode,
    val isDark: Boolean,
    val isNothing: Boolean,
    val isMonochrome: Boolean,
    val useCustomPalette: Boolean,
    val accentHighlight: Color,
    val onAccentHighlight: Color,
    val destructiveFill: Color,
    val onDestructiveFill: Color,
    val conversionsFill: Color,
    val pdfToolsFill: Color,
    val imageToolsFill: Color,
    val audioFill: Color,
    val archivesFill: Color,
) {
    fun categoryFill(category: String, fallbackSurface: Color): Color = when (category) {
        ConversionType.CATEGORY_CONVERSIONS -> conversionsFill
        ConversionType.CATEGORY_PDF_TOOLS -> pdfToolsFill
        ConversionType.CATEGORY_IMAGE_TOOLS -> imageToolsFill
        ConversionType.CATEGORY_AUDIO -> audioFill
        ConversionType.CATEGORY_ARCHIVES -> archivesFill
        else -> fallbackSurface
    }
}

val LocalDropColors = staticCompositionLocalOf {
    DropColors(
        themeMode = ThemeMode.LIGHT,
        isDark = false,
        isNothing = false,
        isMonochrome = false,
        useCustomPalette = false,
        accentHighlight = BrutalistLemonLight,
        onAccentHighlight = BrutalistInk,
        destructiveFill = BrutalistRoseLight,
        onDestructiveFill = BrutalistInk,
        conversionsFill = BrutalistCreamLight,
        pdfToolsFill = BrutalistPeachLight,
        imageToolsFill = BrutalistMintLight,
        audioFill = BrutalistLemonLight,
        archivesFill = BrutalistPeriLight,
    )
}

val MaterialTheme.dropColors: DropColors
    @Composable
    @ReadOnlyComposable
    get() = LocalDropColors.current

fun buildDropColors(
    themeMode: ThemeMode,
    isDark: Boolean,
    useCustomPalette: Boolean,
    colorScheme: ColorScheme
): DropColors {
    val isNothing = themeMode == ThemeMode.NOTHING || themeMode == ThemeMode.NOTHING_LIGHT
    val isMonochrome = themeMode == ThemeMode.MONOCHROME || themeMode == ThemeMode.MONOCHROME_OLED
    val isAmoled = themeMode == ThemeMode.AMOLED || themeMode == ThemeMode.MONOCHROME_OLED

    return when {
        themeMode == ThemeMode.NOTHING -> DropColors(
            themeMode = themeMode,
            isDark = true,
            isNothing = true,
            isMonochrome = false,
            useCustomPalette = false,
            accentHighlight = NothingRed,
            onAccentHighlight = Color.White,
            destructiveFill = Color(0xFF3A0E12),
            onDestructiveFill = Color.White,
            conversionsFill = NothingDarkTokens.surface1,
            pdfToolsFill = NothingDarkTokens.surface1,
            imageToolsFill = NothingDarkTokens.surface1,
            audioFill = NothingDarkTokens.surface2,
            archivesFill = NothingDarkTokens.surface2,
        )
        themeMode == ThemeMode.NOTHING_LIGHT -> DropColors(
            themeMode = themeMode,
            isDark = false,
            isNothing = true,
            isMonochrome = false,
            useCustomPalette = false,
            accentHighlight = NothingRed,
            onAccentHighlight = Color.White,
            destructiveFill = Color(0xFFFFE5E6),
            onDestructiveFill = Color(0xFF410002),
            conversionsFill = NothingLightTokens.surface1,
            pdfToolsFill = NothingLightTokens.surface1,
            imageToolsFill = NothingLightTokens.surface1,
            audioFill = NothingLightTokens.surface2,
            archivesFill = NothingLightTokens.surface2,
        )
        isMonochrome -> DropColors(
            themeMode = themeMode,
            isDark = isDark,
            isNothing = false,
            isMonochrome = true,
            useCustomPalette = false,
            accentHighlight = colorScheme.primaryContainer,
            onAccentHighlight = colorScheme.onPrimaryContainer,
            destructiveFill = colorScheme.surfaceContainerHighest,
            onDestructiveFill = colorScheme.onSurface,
            conversionsFill = if (isAmoled) Color(0xFF0B0B0B) else colorScheme.surfaceContainerLow,
            pdfToolsFill = if (isAmoled) Color(0xFF0B0B0B) else colorScheme.surfaceContainer,
            imageToolsFill = if (isAmoled) Color(0xFF0B0B0B) else colorScheme.surfaceContainerLow,
            audioFill = if (isAmoled) Color(0xFF141414) else colorScheme.surfaceContainerHigh,
            archivesFill = if (isAmoled) Color(0xFF141414) else colorScheme.surfaceContainerHigh,
        )
        useCustomPalette -> DropColors(
            themeMode = themeMode,
            isDark = isDark,
            isNothing = false,
            isMonochrome = false,
            useCustomPalette = true,
            accentHighlight = colorScheme.primaryContainer,
            onAccentHighlight = colorScheme.onPrimaryContainer,
            destructiveFill = colorScheme.errorContainer,
            onDestructiveFill = colorScheme.onErrorContainer,
            conversionsFill = colorScheme.surfaceContainerLow,
            pdfToolsFill = colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.7f),
            imageToolsFill = colorScheme.tertiaryContainer.copy(alpha = if (isDark) 0.55f else 0.7f),
            audioFill = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.65f else 0.8f),
            archivesFill = colorScheme.surfaceContainerHigh,
        )
        isAmoled -> DropColors(
            themeMode = themeMode,
            isDark = true,
            isNothing = false,
            isMonochrome = false,
            useCustomPalette = false,
            accentHighlight = BrutalistLemonDark,
            onAccentHighlight = BrutalistPaper,
            destructiveFill = BrutalistRoseDark,
            onDestructiveFill = BrutalistPaper,
            conversionsFill = Color(0xFF0C0B0E),
            pdfToolsFill = Color(0xFF120C0C),
            imageToolsFill = Color(0xFF0A120E),
            audioFill = Color(0xFF14120A),
            archivesFill = Color(0xFF0C0E16),
        )
        isDark -> DropColors(
            themeMode = themeMode,
            isDark = true,
            isNothing = false,
            isMonochrome = false,
            useCustomPalette = false,
            accentHighlight = BrutalistLemonDark,
            onAccentHighlight = BrutalistPaper,
            destructiveFill = BrutalistRoseDark,
            onDestructiveFill = BrutalistPaper,
            conversionsFill = BrutalistCreamDark,
            pdfToolsFill = BrutalistPeachDark,
            imageToolsFill = BrutalistMintDark,
            audioFill = BrutalistLemonDark,
            archivesFill = BrutalistPeriDark,
        )
        else -> DropColors(
            themeMode = ThemeMode.LIGHT,
            isDark = false,
            isNothing = false,
            isMonochrome = false,
            useCustomPalette = false,
            accentHighlight = BrutalistLemonLight,
            onAccentHighlight = BrutalistInk,
            destructiveFill = BrutalistRoseLight,
            onDestructiveFill = BrutalistInk,
            conversionsFill = BrutalistCreamLight,
            pdfToolsFill = BrutalistPeachLight,
            imageToolsFill = BrutalistMintLight,
            audioFill = BrutalistLemonLight,
            archivesFill = BrutalistPeriLight,
        )
    }
}
