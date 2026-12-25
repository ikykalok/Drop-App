package com.ikykalok.Drop

import com.ikykalok.Drop.domain.model.AppThemeStyle
import com.ikykalok.Drop.domain.model.ConversionType
import com.ikykalok.Drop.domain.model.ReadingMode
import com.ikykalok.Drop.domain.model.ThemeMode
import com.ikykalok.Drop.domain.repository.SettingsRepository
import com.ikykalok.Drop.ui.screens.history.resolveConversionType
import com.ikykalok.Drop.ui.screens.settings.SettingsUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SettingsViewModelTest {

    private class FakeSettingsRepository : SettingsRepository {
        val themeFlow = MutableStateFlow(ThemeMode.SYSTEM)
        val appThemeStyleFlow = MutableStateFlow(AppThemeStyle.NEO_BRUTALIST)
        val folderFlow = MutableStateFlow("Downloads/Drop")
        val hapticsFlow = MutableStateFlow(true)

        override val themeMode: Flow<ThemeMode> = themeFlow
        override val appThemeStyle: Flow<AppThemeStyle> = appThemeStyleFlow
        override val outputFolderName: Flow<String> = folderFlow
        private val inkTransitionEnabledFlow = MutableStateFlow(true)
        private val inkTransitionDurationFlow = MutableStateFlow(1.5f)
        override val hapticsEnabled: Flow<Boolean> = hapticsFlow
        override val inkTransitionEnabled: Flow<Boolean> = inkTransitionEnabledFlow
        override val inkTransitionDurationSec: Flow<Float> = inkTransitionDurationFlow
        override val hasSeenWelcome: Flow<Boolean> = MutableStateFlow(true)
        override val lastUpdateCheck: Flow<Long> = MutableStateFlow(0L)
        override val readingMode: Flow<ReadingMode> = MutableStateFlow(ReadingMode.DEFAULT)
        override val sepiaIntensity: Flow<Float> = MutableStateFlow(0.5f)
        override val markdownTextSize: Flow<Float> = MutableStateFlow(16f)
        override val lastImageFormat: Flow<String> = MutableStateFlow("PNG")
        override val lastImageQuality: Flow<Int> = MutableStateFlow(80)
        override val lastImageResizeOption: Flow<String> = MutableStateFlow("Original")
        override val lastStripMetadata: Flow<Boolean> = MutableStateFlow(false)
        override val hasSeenOcrDisclaimer: Flow<Boolean> = MutableStateFlow(true)
        override val skippedUpdateVersion: Flow<String> = MutableStateFlow("")
        override val lastSeenAppVersion: Flow<String> = MutableStateFlow("")
        override val dynamicColorEnabled: Flow<Boolean> = MutableStateFlow(true)
        override val selectedAppIcon: Flow<String> = MutableStateFlow("default")
        override val selectedFont: Flow<String> = MutableStateFlow("system")
        override val customFontPath: Flow<String> = MutableStateFlow("")
        override val themeColorArgb: Flow<Int> = MutableStateFlow(0)
        override val highRefreshRate: Flow<Boolean> = MutableStateFlow(true)
        override val lastOpenedPdf: Flow<com.ikykalok.Drop.domain.model.LastOpenedPdf?> = MutableStateFlow(null)

        override fun toolPreset(toolId: String): Flow<com.ikykalok.Drop.domain.model.ToolPreset?> =
            MutableStateFlow(null)

        override suspend fun setThemeMode(mode: ThemeMode) {
            themeFlow.value = mode
        }

        override suspend fun setAppThemeStyle(style: AppThemeStyle) {
            appThemeStyleFlow.value = style
        }

        override suspend fun setOutputFolderName(name: String) {
            folderFlow.value = name
        }

        override suspend fun setHasSeenWelcome(hasSeen: Boolean) {}
        override suspend fun setLastUpdateCheck(timestamp: Long) {}
        override suspend fun setReadingMode(mode: ReadingMode) {}
        override suspend fun setSepiaIntensity(intensity: Float) {}
        override suspend fun setMarkdownTextSize(size: Float) {}
        override suspend fun setLastImageFormat(format: String) {}
        override suspend fun setLastImageQuality(quality: Int) {}
        override suspend fun setLastImageResizeOption(option: String) {}
        override suspend fun setLastStripMetadata(strip: Boolean) {}
        override suspend fun setHasSeenOcrDisclaimer(hasSeen: Boolean) {}
        override suspend fun setSkippedUpdateVersion(version: String) {}
        override suspend fun setLastSeenAppVersion(version: String) {}
        override suspend fun setDynamicColorEnabled(enabled: Boolean) {}
        override suspend fun setHapticsEnabled(enabled: Boolean) {
            hapticsFlow.value = enabled
        }
        override suspend fun setSelectedAppIcon(iconId: String) {}
        override suspend fun setSelectedFont(fontValue: String) {}
        override suspend fun setCustomFontPath(path: String) {}
        override suspend fun setThemeColorArgb(argb: Int) {}
        override suspend fun setHighRefreshRate(enabled: Boolean) {}
        override suspend fun setInkTransitionEnabled(enabled: Boolean) {
            inkTransitionEnabledFlow.value = enabled
        }
        override suspend fun setInkTransitionDurationSec(seconds: Float) {
            inkTransitionDurationFlow.value = seconds.coerceIn(0.1f, 5.0f)
        }
        override suspend fun saveLastOpenedPdf(
            uri: String,
            page: Int,
            displayName: String,
            totalPages: Int
        ) {}
        override suspend fun clearLastOpenedPdf() {}
        override suspend fun saveToolPreset(
            toolId: String,
            preset: com.ikykalok.Drop.domain.model.ToolPreset
        ) {}
    }

    @Test
    fun defaultSettingsUiState_hasCorrectInitialValues() {
        val state = SettingsUiState()
        assertEquals(ThemeMode.SYSTEM, state.themeMode)
        assertEquals("Downloads/Drop", state.defaultOutputDirectory)
        assertEquals("0 B", state.cacheSizeFormatted)
        // Feedback default: haptics on.
        assertTrue(state.hapticsEnabled)
    }

    @Test
    fun fakeSettingsRepository_updatesFeedbackTogglesCorrectly() = runBlocking {
        val repo = FakeSettingsRepository()

        assertTrue(repo.hapticsFlow.value)
        repo.setHapticsEnabled(false)
        assertFalse(repo.hapticsFlow.value)
    }

    @Test
    fun fakeSettingsRepository_updatesThemeAndFolderCorrectly() = runBlocking {
        val repo = FakeSettingsRepository()

        assertEquals(ThemeMode.SYSTEM, repo.themeFlow.value)
        repo.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, repo.themeFlow.value)

        assertEquals("Downloads/Drop", repo.folderFlow.value)
        repo.setOutputFolderName("Drop/Converted")
        assertEquals("Drop/Converted", repo.folderFlow.value)
    }

    @Test
    fun resolveConversionType_correctlyResolvesAllTools() {
        val batchOcr = resolveConversionType("batch_ocr")
        assertNotNull(batchOcr)
        assertEquals("batch_ocr", batchOcr?.id)

        val markdownEditor = resolveConversionType("markdown_editor")
        assertNotNull(markdownEditor)
        assertEquals("markdown_editor", markdownEditor?.id)

        val watermarkPdf = resolveConversionType("watermark_pdf")
        assertNotNull(watermarkPdf)
        assertEquals("watermark_pdf", watermarkPdf?.id)

        val pageNumbers = resolveConversionType("page_numbers_pdf")
        assertNotNull(pageNumbers)
        assertEquals("page_numbers_pdf", pageNumbers?.id)

        val compressPdf = resolveConversionType("compress_pdf")
        assertNotNull(compressPdf)
        assertEquals("compress_pdf", compressPdf?.id)

        val rotatePdf = resolveConversionType("rotate_pdf")
        assertNotNull(rotatePdf)
        assertEquals("rotate_pdf", rotatePdf?.id)

        val pdfToImages = resolveConversionType("pdf_to_images")
        assertNotNull(pdfToImages)
        assertEquals("pdf_to_images", pdfToImages?.id)
    }
}
