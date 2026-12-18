package com.lumaglass.keyboard.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lumaglass.keyboard.fonts.FontImportManager
import com.lumaglass.keyboard.ime.ImeStatusHelper
import com.lumaglass.keyboard.ime.ImeSystemStatus
import com.lumaglass.keyboard.storage.KeyboardPreferencesRepository
import com.lumaglass.keyboard.theme.CustomKeyboardProfile
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme
import com.lumaglass.keyboard.theme.KeyboardTypePreset
import com.lumaglass.keyboard.theme.KeycapShapeStyle
import com.lumaglass.keyboard.theme.ThemeSerializer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LumaGlassViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KeyboardPreferencesRepository =
        (application as com.lumaglass.keyboard.LumaGlassApplication).preferencesRepository

    val settings: StateFlow<KeyboardSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KeyboardSettings(),
    )

    private val _imeStatus = MutableStateFlow(ImeStatusHelper.queryStatus(application))
    val imeStatus: StateFlow<ImeSystemStatus> = _imeStatus.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    fun refreshImeStatus() {
        _imeStatus.value = ImeStatusHelper.queryStatus(getApplication())
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusBannerMessage.value = msg
    }

    fun selectTheme(themeId: String) {
        viewModelScope.launch { repository.selectTheme(themeId) }
    }

    fun saveCustomTheme(theme: KeyboardTheme) {
        viewModelScope.launch {
            repository.saveCustomTheme(theme, activate = true)
            _statusBannerMessage.value = "Saved theme \"${theme.name}\""
        }
    }

    fun renameCustomTheme(themeId: String, newName: String) {
        viewModelScope.launch {
            repository.renameCustomTheme(themeId, newName)
            _statusBannerMessage.value = "Renamed theme to \"$newName\""
        }
    }

    fun duplicateTheme(theme: KeyboardTheme, newName: String) {
        viewModelScope.launch {
            repository.duplicateTheme(theme, newName)
            _statusBannerMessage.value = "Created copy \"$newName\""
        }
    }

    fun deleteCustomTheme(themeId: String) {
        viewModelScope.launch {
            repository.deleteCustomTheme(themeId)
            _statusBannerMessage.value = "Deleted custom theme"
        }
    }

    fun resetThemes() {
        viewModelScope.launch {
            repository.resetThemesToDefaults()
            _statusBannerMessage.value = "Themes reset to defaults"
        }
    }

    fun updateActiveThemeColor(updater: (KeyboardTheme) -> KeyboardTheme) {
        viewModelScope.launch { repository.updateActiveThemeColor(updater) }
    }

    fun selectFont(fontId: String) {
        viewModelScope.launch { repository.selectFont(fontId) }
    }

    fun importFont(uri: Uri) {
        viewModelScope.launch {
            val result = FontImportManager.importFontFromUri(getApplication(), uri)
            result.onSuccess { path ->
                repository.setCustomFontPath(path)
                _statusBannerMessage.value = "Custom font imported and applied"
            }.onFailure { err ->
                _statusBannerMessage.value = "Font import failed: ${err.message}"
            }
        }
    }

    fun resetFont() {
        viewModelScope.launch {
            repository.resetFont()
            _statusBannerMessage.value = "Font reset to Inter"
        }
    }

    fun applyKeyboardTypePreset(preset: KeyboardTypePreset) {
        viewModelScope.launch { repository.applyKeyboardTypePreset(preset) }
    }

    fun applyKeycapShape(shape: KeycapShapeStyle) {
        viewModelScope.launch { repository.applyKeycapShape(shape) }
    }

    fun saveCustomBackgroundImage(uri: Uri) {
        viewModelScope.launch {
            repository.saveCustomBackgroundImage(uri)
                .onSuccess { _statusBannerMessage.value = "Custom background added" }
                .onFailure { _statusBannerMessage.value = "Could not load selected photo" }
        }
    }

    fun selectSavedCustomBackground(path: String) {
        viewModelScope.launch { repository.selectSavedCustomBackground(path) }
    }

    fun deleteSavedCustomBackground(path: String) {
        viewModelScope.launch {
            repository.deleteSavedCustomBackground(path)
            _statusBannerMessage.value = "Removed photo"
        }
    }

    fun saveCustomProfile(name: String) {
        viewModelScope.launch {
            repository.saveCustomProfile(name, settings.value)
            _statusBannerMessage.value = "Saved custom keyboard \"${name.trim().ifBlank { "Custom" }}\""
        }
    }

    fun applyCustomProfile(profile: CustomKeyboardProfile) {
        viewModelScope.launch {
            repository.applyCustomProfile(profile)
            _statusBannerMessage.value = "Switched to \"${profile.name}\""
        }
    }

    fun deleteCustomProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteCustomProfile(profileId)
            _statusBannerMessage.value = "Removed custom keyboard"
        }
    }

    fun importThemeJson(rawJson: String): Boolean {
        val parsed = ThemeSerializer.importThemeBundle(rawJson)
        return parsed.fold(
            onSuccess = { bundle ->
                viewModelScope.launch {
                    repository.applyImportedBundle(bundle)
                    _statusBannerMessage.value = "Imported theme \"${bundle.theme.name}\""
                }
                true
            },
            onFailure = { err ->
                _statusBannerMessage.value = "Invalid theme JSON: ${err.message}"
                false
            },
        )
    }

    fun exportActiveThemeJson(): String {
        val current = settings.value
        return ThemeSerializer.exportThemeBundle(current.resolveActiveTheme(), current)
    }

    fun recordEmojiUsed(emoji: String) {
        viewModelScope.launch { repository.recordEmojiUsed(emoji) }
    }

    fun toggleFavoriteEmoji(emoji: String) {
        viewModelScope.launch { repository.toggleFavoriteEmoji(emoji) }
    }

    fun clearEmojiHistory() {
        viewModelScope.launch {
            repository.clearEmojiHistory()
            _statusBannerMessage.value = "Recent emoji history cleared"
        }
    }

    fun updateFloat(key: String, value: Float) {
        viewModelScope.launch { repository.updateFloat(key, value) }
    }

    fun updateInt(key: String, value: Int) {
        viewModelScope.launch { repository.updateInt(key, value) }
    }

    fun updateBoolean(key: String, value: Boolean) {
        viewModelScope.launch { repository.updateBoolean(key, value) }
    }

    fun updateString(key: String, value: String) {
        viewModelScope.launch { repository.updateString(key, value) }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            repository.resetAllSettings()
            _statusBannerMessage.value = "All LumaGlass settings reset to defaults"
        }
    }
}
