package com.ikykalok.Drop.domain.repository

import com.ikykalok.Drop.domain.model.AppThemeStyle
import com.ikykalok.Drop.domain.model.ReadingMode
import com.ikykalok.Drop.domain.model.ThemeMode
import com.ikykalok.Drop.domain.model.LastOpenedPdf
import com.ikykalok.Drop.domain.model.ToolPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    /** Visual style (design language), separate from ThemeMode (brightness). */
    val appThemeStyle: Flow<AppThemeStyle>
    val outputFolderName: Flow<String>
    val hasSeenWelcome: Flow<Boolean>
    val lastUpdateCheck: Flow<Long>
    val readingMode: Flow<ReadingMode>
    val sepiaIntensity: Flow<Float>
    val markdownTextSize: Flow<Float>
    val lastImageFormat: Flow<String>
    val lastImageQuality: Flow<Int>
    val lastImageResizeOption: Flow<String>
    val lastStripMetadata: Flow<Boolean>
    val hasSeenOcrDisclaimer: Flow<Boolean>
    val skippedUpdateVersion: Flow<String>
    val lastSeenAppVersion: Flow<String>
    val dynamicColorEnabled: Flow<Boolean>

    /** Light vibration on taps and buttons. Defaults to true. */
    val hapticsEnabled: Flow<Boolean>

    /** Selected launcher app icon id. Defaults to "default". */
    val selectedAppIcon: Flow<String>

    /** Selected app font key (AppFont.value). Defaults to "system". */
    val selectedFont: Flow<String>

    /** Internal file path of imported custom .ttf/.otf font. */
    val customFontPath: Flow<String>

    /** Seed color ARGB for custom palette, or DefaultThemeColor when Dynamic. */
    val themeColorArgb: Flow<Int>

    /** Force highest supported display refresh rate (90/120/144Hz). */
    val highRefreshRate: Flow<Boolean>

    /** Enable organic ink-splatter transition when switching themes. Defaults to true. */
    val inkTransitionEnabled: Flow<Boolean> get() = flowOf(true)

    /** Duration of the ink-splatter theme transition in seconds (0.1f..5.0f). Defaults to 1.5f. */
    val inkTransitionDurationSec: Flow<Float> get() = flowOf(1.5f)

    /** Last PDF opened in the viewer + page, for the Home continue-reading card. */
    val lastOpenedPdf: Flow<LastOpenedPdf?>

    /** Per-tool conversion preset (last-used settings), keyed by tool id. */
    fun toolPreset(toolId: String): Flow<ToolPreset?>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAppThemeStyle(style: AppThemeStyle)
    suspend fun setOutputFolderName(name: String)
    suspend fun setHasSeenWelcome(hasSeen: Boolean)
    suspend fun setLastUpdateCheck(timestamp: Long)
    suspend fun setReadingMode(mode: ReadingMode)
    suspend fun setSepiaIntensity(intensity: Float)
    suspend fun setMarkdownTextSize(size: Float)
    suspend fun setLastImageFormat(format: String)
    suspend fun setLastImageQuality(quality: Int)
    suspend fun setLastImageResizeOption(option: String)
    suspend fun setLastStripMetadata(strip: Boolean)
    suspend fun setHasSeenOcrDisclaimer(hasSeen: Boolean)
    suspend fun setSkippedUpdateVersion(version: String)
    suspend fun setLastSeenAppVersion(version: String)
    suspend fun setDynamicColorEnabled(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSelectedAppIcon(iconId: String)
    suspend fun setSelectedFont(fontValue: String)
    suspend fun setCustomFontPath(path: String)
    suspend fun setThemeColorArgb(argb: Int)
    suspend fun setHighRefreshRate(enabled: Boolean)
    suspend fun setInkTransitionEnabled(enabled: Boolean) {}
    suspend fun setInkTransitionDurationSec(seconds: Float) {}
    suspend fun saveLastOpenedPdf(
        uri: String,
        page: Int,
        displayName: String = "",
        totalPages: Int = 0
    )
    suspend fun clearLastOpenedPdf()
    suspend fun saveToolPreset(toolId: String, preset: ToolPreset)
}
