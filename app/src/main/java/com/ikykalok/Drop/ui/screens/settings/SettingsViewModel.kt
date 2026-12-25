package com.ikykalok.Drop.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikykalok.Drop.BuildConfig
import com.ikykalok.Drop.domain.model.AppThemeStyle
import com.ikykalok.Drop.domain.model.ThemeMode
import com.ikykalok.Drop.domain.repository.SettingsRepository
import com.ikykalok.Drop.util.FileHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import kotlin.math.roundToInt

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.NEO_PASTEL,
    val appThemeStyle: AppThemeStyle = AppThemeStyle.NEO_BRUTALIST,
    val dynamicColorEnabled: Boolean = false,
    val themeColorArgb: Int = 0,
    val selectedFont: String = com.ikykalok.Drop.domain.model.AppFont.SYSTEM.value,
    val customFontPath: String = "",
    val highRefreshRate: Boolean = true,
    val inkTransitionEnabled: Boolean = true,
    val inkTransitionDurationSec: Float = 1.5f,
    val hapticsEnabled: Boolean = true,
    val selectedAppIcon: String = "default",
    val defaultOutputDirectory: String = "Downloads/Drop",
    val cacheSizeFormatted: String = "0 B",
    val appVersion: String = "v${BuildConfig.VERSION_NAME}",
    val buildNumber: Int = BuildConfig.VERSION_CODE
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            settingsRepository.outputFolderName.collect { folderName ->
                _uiState.update { it.copy(defaultOutputDirectory = folderName) }
            }
        }
        viewModelScope.launch {
            settingsRepository.dynamicColorEnabled.collect { enabled ->
                _uiState.update { it.copy(dynamicColorEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepository.appThemeStyle.collect { style ->
                _uiState.update { it.copy(appThemeStyle = style) }
            }
        }
        viewModelScope.launch {
            settingsRepository.hapticsEnabled.collect { enabled ->
                _uiState.update { it.copy(hapticsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepository.selectedAppIcon.collect { iconId ->
                _uiState.update { it.copy(selectedAppIcon = iconId) }
            }
        }
        viewModelScope.launch {
            settingsRepository.selectedFont.collect { font ->
                _uiState.update { it.copy(selectedFont = font) }
            }
        }
        viewModelScope.launch {
            settingsRepository.customFontPath.collect { path ->
                _uiState.update { it.copy(customFontPath = path) }
            }
        }
        viewModelScope.launch {
            settingsRepository.themeColorArgb.collect { argb ->
                _uiState.update { it.copy(themeColorArgb = argb) }
            }
        }
        viewModelScope.launch {
            settingsRepository.highRefreshRate.collect { enabled ->
                _uiState.update { it.copy(highRefreshRate = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepository.inkTransitionEnabled.collect { enabled ->
                _uiState.update { it.copy(inkTransitionEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepository.inkTransitionDurationSec.collect { sec ->
                _uiState.update { it.copy(inkTransitionDurationSec = sec) }
            }
        }
    }

    fun setSelectedFont(fontValue: String) {
        viewModelScope.launch {
            settingsRepository.setSelectedFont(fontValue)
        }
    }

    fun setCustomFontPath(path: String) {
        viewModelScope.launch {
            settingsRepository.setCustomFontPath(path)
        }
    }

    fun setThemeColorArgb(argb: Int) {
        viewModelScope.launch {
            settingsRepository.setThemeColorArgb(argb)
        }
    }

    fun setHighRefreshRate(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHighRefreshRate(enabled)
        }
    }

    fun setInkTransitionEnabled(enabled: Boolean) {
        _uiState.update { it.copy(inkTransitionEnabled = enabled) }
        viewModelScope.launch {
            settingsRepository.setInkTransitionEnabled(enabled)
        }
    }

    fun setInkTransitionDurationSec(seconds: Float) {
        val rounded = ((seconds.coerceIn(0.1f, 5.0f)) * 10f).roundToInt() / 10f
        _uiState.update { it.copy(inkTransitionDurationSec = rounded) }
        viewModelScope.launch {
            settingsRepository.setInkTransitionDurationSec(rounded)
        }
    }

    fun selectAppIcon(iconId: String) {
        viewModelScope.launch {
            val applied = withContext(Dispatchers.Default) {
                com.ikykalok.Drop.util.AppIconManager.applyIcon(context, iconId)
            }
            settingsRepository.setSelectedAppIcon(applied.id)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }
    }

    fun setAppThemeStyle(style: AppThemeStyle) {
        viewModelScope.launch {
            settingsRepository.setAppThemeStyle(style)
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColorEnabled(enabled)
        }
    }

    fun calculateCacheSize(context: Context) {
        viewModelScope.launch {
            val size = withContext(Dispatchers.IO) {
                val cacheDirs = mutableListOf<File>()
                context.cacheDir?.let { cacheDirs.add(it) }
                context.externalCacheDir?.let { cacheDirs.add(it) }
                
                cacheDirs.sumOf { dir ->
                    if (dir.exists()) {
                        dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                    } else 0L
                }
            }
            _uiState.update { it.copy(cacheSizeFormatted = FileHelper.formatFileSize(size)) }
        }
    }

    fun clearCache(context: Context) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val cacheDirs = mutableListOf<File>()
                context.cacheDir?.let { cacheDirs.add(it) }
                context.externalCacheDir?.let { cacheDirs.add(it) }
                
                cacheDirs.forEach { dir ->
                    if (dir.exists()) {
                        dir.listFiles()?.forEach { file ->
                            try {
                                file.deleteRecursively()
                            } catch (e: Exception) {
                                // Ignore files that cannot be deleted
                            }
                        }
                    }
                }
            }
            calculateCacheSize(context)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun updateOutputFolderName(name: String) {
        viewModelScope.launch {
            settingsRepository.setOutputFolderName(name)
        }
    }
}
