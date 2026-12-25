package com.ikykalok.Drop.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Curated tokens from the Notype design system (notype-main, DESIGN.md, notype.io-DESIGN.md):
 * Ivory Mist paper canvas, warm stationery cards, Fjord Green primary, Lacquer Green deep ink,
 * and Attitude Grey strokes.
 */
object NotypeTokens {
    val PaperCanvas = Color(0xFFEFEADF)        // Ivory Mist (--paper / --neutral)
    val PaperPanel = Color(0xFFE2DCCF)         // Checklist panel (--paper-2 / Onboarding.panel)
    val CardPaper = Color(0xFFFAF8F0)          // Crisp stationery paper surface
    val PureWhite = Color(0xFFFFFFFF)          // Elevated card inset
    val WarmCreamCard = Color(0xFFF3ECE0)      // Stationery cream tint
    val ButterPaper = Color(0xFFF4F4DC)        // Butter ivory tint
    val AirmailTint = Color(0xFFE5ECF2)        // Airmail stationery tint
    val SageTint = Color(0xFFDCE7E2)           // Fjord-tinted sage container
    val SageCardFill = Color(0xFFE6EEEB)       // Muted sage paper card
    val BlushTint = Color(0xFFF4DCE2)          // Soft blush stationery tint

    val FjordGreen = Color(0xFF034F46)         // Signature brand accent (Color.notype)
    val LacquerGreen = Color(0xFF162F2B)       // Deep secondary accent
    val EditorialPlum = Color(0xFF5E224A)      // Secondary editorial plum (Color.notypePlum)
    val InkPrimary = Color(0xFF2A2825)         // Warm charcoal typewriter ink
    val InkSoft = Color(0xFF6B6458)            // Muted secondary copy
    val AttitudeGrey = Color(0xFF7C7C74)       // Subtle strokes & metadata
    val InkOutline = Color(0xFF4A453E)         // Crisp charcoal-graphite outline
    val HairlineDivider = Color(0x262A2825)    // 15% charcoal hairline (Onboarding.line)

    val ErrorCrimson = Color(0xFFA94442)       // Editorial restrained crimson
    val ErrorCrimsonSoft = Color(0xFFF5E1DF)
}

fun notypeColorScheme(): ColorScheme = lightColorScheme(
    primary = NotypeTokens.FjordGreen,
    onPrimary = NotypeTokens.CardPaper,
    primaryContainer = NotypeTokens.SageTint,
    onPrimaryContainer = NotypeTokens.LacquerGreen,
    secondary = NotypeTokens.LacquerGreen,
    onSecondary = NotypeTokens.PureWhite,
    secondaryContainer = NotypeTokens.PaperPanel,
    onSecondaryContainer = NotypeTokens.InkPrimary,
    tertiary = NotypeTokens.EditorialPlum,
    onTertiary = NotypeTokens.PureWhite,
    tertiaryContainer = NotypeTokens.BlushTint,
    onTertiaryContainer = NotypeTokens.EditorialPlum,
    background = NotypeTokens.PaperCanvas,
    onBackground = NotypeTokens.InkPrimary,
    surface = NotypeTokens.CardPaper,
    onSurface = NotypeTokens.InkPrimary,
    surfaceVariant = NotypeTokens.PaperPanel,
    onSurfaceVariant = NotypeTokens.InkSoft,
    surfaceContainerLowest = NotypeTokens.PureWhite,
    surfaceContainerLow = NotypeTokens.CardPaper,
    surfaceContainer = NotypeTokens.WarmCreamCard,
    surfaceContainerHigh = NotypeTokens.PaperPanel,
    surfaceContainerHighest = Color(0xFFD6CFC0),
    outline = NotypeTokens.InkOutline,
    outlineVariant = NotypeTokens.HairlineDivider,
    error = NotypeTokens.ErrorCrimson,
    onError = NotypeTokens.PureWhite,
    errorContainer = NotypeTokens.ErrorCrimsonSoft,
    onErrorContainer = Color(0xFF5D1D1C),
    inverseSurface = NotypeTokens.InkPrimary,
    inverseOnSurface = NotypeTokens.PaperCanvas,
    inversePrimary = Color(0xFF4FB3A2),
    scrim = Color(0xFF000000)
)
