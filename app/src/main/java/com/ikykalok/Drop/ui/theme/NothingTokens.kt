package com.ikykalok.Drop.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils

val NothingRed = Color(0xFFD71921)

@Immutable
data class NothingTokens(
    val isDark: Boolean,
    val canvas: Color,
    val surface1: Color,
    val surface2: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentRed: Color = NothingRed,
    val cardRadius: Dp = 22.dp,
    val sheetRadius: Dp = 26.dp,
    val pillRadius: Dp = 999.dp,
    val borderWidth: Dp = 1.dp,
)

val NothingDarkTokens = NothingTokens(
    isDark = true,
    canvas = Color(0xFF000000),
    surface1 = Color(0xFF111111),
    surface2 = Color(0xFF1C1C1E),
    border = Color(0xFF2A2A2D),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8E8E93),
    textMuted = Color(0xFF48484A),
)

val NothingLightTokens = NothingTokens(
    isDark = false,
    canvas = Color(0xFFF4F4F4),
    surface1 = Color(0xFFFFFFFF),
    surface2 = Color(0xFFE8E8EA),
    border = Color(0xFFD4D4D8),
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF636366),
    textMuted = Color(0xFFAEAEB2),
)

val LocalIsNothingTheme = staticCompositionLocalOf { false }
val LocalNothingTokens = staticCompositionLocalOf { NothingLightTokens }

val MaterialTheme.isNothingTheme: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalIsNothingTheme.current

val MaterialTheme.nothing: NothingTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalNothingTokens.current

fun nothingColorScheme(darkTheme: Boolean): ColorScheme {
    val t = if (darkTheme) NothingDarkTokens else NothingLightTokens
    return if (darkTheme) {
        darkColorScheme(
            primary = NothingRed,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF2B090C),
            onPrimaryContainer = Color(0xFFFFDAD6),
            secondary = t.textPrimary,
            onSecondary = t.canvas,
            secondaryContainer = t.surface2,
            onSecondaryContainer = t.textPrimary,
            tertiary = NothingRed,
            onTertiary = Color.White,
            background = t.canvas,
            onBackground = t.textPrimary,
            surface = t.canvas,
            onSurface = t.textPrimary,
            surfaceVariant = t.surface1,
            onSurfaceVariant = t.textSecondary,
            surfaceContainerLowest = t.canvas,
            surfaceContainerLow = t.surface1,
            surfaceContainer = t.surface1,
            surfaceContainerHigh = t.surface2,
            surfaceContainerHighest = Color(0xFF2C2C2E),
            outline = t.border,
            outlineVariant = t.border,
        )
    } else {
        lightColorScheme(
            primary = NothingRed,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE5E6),
            onPrimaryContainer = Color(0xFF410002),
            secondary = t.textPrimary,
            onSecondary = t.surface1,
            secondaryContainer = t.surface2,
            onSecondaryContainer = t.textPrimary,
            tertiary = NothingRed,
            onTertiary = Color.White,
            background = t.canvas,
            onBackground = t.textPrimary,
            surface = t.canvas,
            onSurface = t.textPrimary,
            surfaceVariant = t.surface1,
            onSurfaceVariant = t.textSecondary,
            surfaceContainerLowest = t.surface1,
            surfaceContainerLow = t.canvas,
            surfaceContainer = t.surface2,
            surfaceContainerHigh = Color(0xFFE0E0E3),
            surfaceContainerHighest = Color(0xFFD6D6DA),
            outline = t.border,
            outlineVariant = t.border,
        )
    }
}

fun ColorScheme.pureBlack(apply: Boolean): ColorScheme =
    if (apply) {
        copy(
            surface = Color.Black,
            background = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0C0C0C),
            surfaceContainer = Color(0xFF141414),
            surfaceContainerHigh = Color(0xFF1B1B1B),
            surfaceContainerHighest = Color(0xFF222222),
        )
    } else {
        this
    }

fun ColorScheme.toGrayscaleColorScheme(): ColorScheme {
    fun convert(color: Color): Color {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color.toArgb(), hsl)
        hsl[1] = 0f
        return Color(ColorUtils.HSLToColor(hsl)).copy(alpha = color.alpha)
    }

    return copy(
        primary = convert(primary),
        onPrimary = convert(onPrimary),
        primaryContainer = convert(primaryContainer),
        onPrimaryContainer = convert(onPrimaryContainer),
        inversePrimary = convert(inversePrimary),
        secondary = convert(secondary),
        onSecondary = convert(onSecondary),
        secondaryContainer = convert(secondaryContainer),
        onSecondaryContainer = convert(onSecondaryContainer),
        tertiary = convert(tertiary),
        onTertiary = convert(onTertiary),
        tertiaryContainer = convert(tertiaryContainer),
        onTertiaryContainer = convert(onTertiaryContainer),
        background = convert(background),
        onBackground = convert(onBackground),
        surface = convert(surface),
        onSurface = convert(onSurface),
        surfaceVariant = convert(surfaceVariant),
        onSurfaceVariant = convert(onSurfaceVariant),
        surfaceTint = convert(surfaceTint),
        inverseSurface = convert(inverseSurface),
        inverseOnSurface = convert(inverseOnSurface),
        error = convert(error),
        onError = convert(onError),
        errorContainer = convert(errorContainer),
        onErrorContainer = convert(onErrorContainer),
        outline = convert(outline),
        outlineVariant = convert(outlineVariant),
        scrim = convert(scrim),
        surfaceBright = convert(surfaceBright),
        surfaceDim = convert(surfaceDim),
        surfaceContainer = convert(surfaceContainer),
        surfaceContainerHigh = convert(surfaceContainerHigh),
        surfaceContainerHighest = convert(surfaceContainerHighest),
        surfaceContainerLow = convert(surfaceContainerLow),
        surfaceContainerLowest = convert(surfaceContainerLowest),
    )
}
