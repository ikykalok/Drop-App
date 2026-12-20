package com.ikykalok.Drop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import com.ikykalok.Drop.domain.model.AppFont
import com.ikykalok.Drop.domain.model.AppThemeStyle
import com.ikykalok.Drop.domain.model.ThemeMode
import com.ikykalok.Drop.ui.utils.LocalHapticsEnabled
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import java.io.File

val DefaultThemeColor = Color(0xFFED5564)

val LocalAppThemeStyle = staticCompositionLocalOf { AppThemeStyle.NEO_BRUTALIST }

val isNeoBrutalist: Boolean
    @Composable
    @ReadOnlyComposable
    get() = true

@Composable
fun resolveActiveFontFamily(selectedFont: String, customFontPath: String): FontFamily =
    remember(selectedFont, customFontPath) {
        when (AppFont.fromValue(selectedFont)) {
            AppFont.SYSTEM -> FontFamily.Default
            AppFont.GOOGLE_SANS -> GoogleSansFontFamily
            AppFont.SANS_FLEX -> SansFlexFontFamily
            AppFont.OUTFIT -> OutfitFontFamily
            AppFont.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
            AppFont.CUSTOM -> {
                runCatching {
                    val f = File(customFontPath)
                    if (customFontPath.isNotEmpty() && f.exists()) {
                        val typeface = android.graphics.Typeface.createFromFile(f)
                        FontFamily(androidx.compose.ui.text.font.Typeface(typeface))
                    } else {
                        FontFamily.Default
                    }
                }.getOrDefault(FontFamily.Default)
            }
        }
    }

@Composable
fun DropTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    themeColorArgb: Int = DefaultThemeColor.toArgb(),
    selectedFont: String = AppFont.SYSTEM.value,
    customFontPath: String = "",
    appThemeStyle: AppThemeStyle = AppThemeStyle.NEO_BRUTALIST,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val isNothingTheme = themeMode == ThemeMode.NOTHING || themeMode == ThemeMode.NOTHING_LIGHT
    val isMonochrome = themeMode == ThemeMode.MONOCHROME || themeMode == ThemeMode.MONOCHROME_OLED
    val pureBlack = themeMode == ThemeMode.AMOLED || themeMode == ThemeMode.MONOCHROME_OLED || themeMode == ThemeMode.NOTHING

    val isDark = when (themeMode) {
        ThemeMode.NOTHING -> true
        ThemeMode.NOTHING_LIGHT -> false
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AMOLED -> true
        ThemeMode.MONOCHROME -> systemDark
        ThemeMode.MONOCHROME_OLED -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val themeColor = remember(themeColorArgb) {
        if (themeColorArgb == 0) DefaultThemeColor else Color(themeColorArgb)
    }

    val useSystemDynamic = !isNothingTheme &&
        !isMonochrome &&
        dynamicColor &&
        themeColor == DefaultThemeColor &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val useCustomHue = !isNothingTheme && !isMonochrome && themeColor != DefaultThemeColor

    val baseColorScheme: ColorScheme = when {
        isNothingTheme -> remember(isDark) { nothingColorScheme(isDark) }
        isMonochrome -> {
            val dynamicMono = rememberDynamicColorScheme(
                seedColor = Color(0xFF808080),
                isDark = isDark,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
                style = PaletteStyle.Monochrome,
            )
            remember(dynamicMono) { dynamicMono.toGrayscaleColorScheme() }
        }
        useSystemDynamic -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useCustomHue -> {
            rememberDynamicColorScheme(
                seedColor = themeColor,
                isDark = isDark,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
                style = PaletteStyle.TonalSpot,
            )
        }
        else -> {
            if (isDark) NeoBrutalistDarkColorScheme else NeoBrutalistLightColorScheme
        }
    }

    val colorScheme = remember(baseColorScheme, pureBlack, isDark, isNothingTheme) {
        if (!isNothingTheme && isDark && pureBlack) {
            baseColorScheme.pureBlack(true)
        } else {
            baseColorScheme
        }
    }

    val dropColors = remember(themeMode, isDark, useSystemDynamic, useCustomHue, colorScheme) {
        buildDropColors(
            themeMode = themeMode,
            isDark = isDark,
            useCustomPalette = useSystemDynamic || useCustomHue,
            colorScheme = colorScheme
        )
    }

    val nothingTokens = remember(isDark) {
        if (isDark) NothingDarkTokens else NothingLightTokens
    }

    val userFont = resolveActiveFontFamily(selectedFont, customFontPath)
    val effectiveFont = remember(isNothingTheme, selectedFont, userFont) {
        if (isNothingTheme && AppFont.fromValue(selectedFont) == AppFont.SYSTEM) {
            NothingDotMatrixFont
        } else {
            userFont
        }
    }
    val activeTypography = remember(effectiveFont) {
        buildDropTypography(effectiveFont)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            var ctx = view.context
            while (ctx is android.content.ContextWrapper) {
                if (ctx is Activity) break
                ctx = ctx.baseContext
            }
            if (ctx is Activity) {
                val window = ctx.window
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalMorphColors provides if (isDark) darkMorphColors else lightMorphColors,
        LocalAppThemeStyle provides AppThemeStyle.NEO_BRUTALIST,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalIsNothingTheme provides isNothingTheme,
        LocalNothingTokens provides nothingTokens,
        LocalDropColors provides dropColors,
        LocalDropFontFamily provides effectiveFont,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = activeTypography
        ) {
            ProvideTextStyle(value = activeTypography.bodyMedium, content = content)
        }
    }
}
