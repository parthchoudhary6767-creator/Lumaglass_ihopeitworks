package com.lumaglass.keyboard.storage

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lumaglass.keyboard.fonts.FontImportManager
import com.lumaglass.keyboard.theme.BuiltInThemes
import com.lumaglass.keyboard.theme.CustomKeyboardProfile
import com.lumaglass.keyboard.theme.KeyboardBackgroundMode
import com.lumaglass.keyboard.theme.KeyboardLanguage
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme
import com.lumaglass.keyboard.theme.KeyboardTypePreset
import com.lumaglass.keyboard.theme.KeycapShapeStyle
import com.lumaglass.keyboard.theme.OneHandedMode
import com.lumaglass.keyboard.theme.ThemeSerializer
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lumaGlassDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumaglass_keyboard_prefs"
)

class KeyboardPreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val CUSTOM_THEMES_JSON = stringPreferencesKey("custom_themes_json")
        val ACTIVE_FONT_ID = stringPreferencesKey("active_font_id")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val FONT_WEIGHT = intPreferencesKey("font_weight")
        val KEYBOARD_HEIGHT_DP = floatPreferencesKey("keyboard_height_dp")
        val KEYBOARD_WIDTH_PERCENT = floatPreferencesKey("keyboard_width_percent")
        val KEY_SPACING_DP = floatPreferencesKey("key_spacing_dp")
        val KEY_CORNER_RADIUS_DP = floatPreferencesKey("key_corner_radius_dp")
        val KEYCAP_SHAPE_STYLE = stringPreferencesKey("keycap_shape_style")
        val KEY_OPACITY = floatPreferencesKey("key_opacity")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val BACKGROUND_DIM_OPACITY = floatPreferencesKey("background_dim_opacity")
        val SHADOW_INTENSITY = floatPreferencesKey("shadow_intensity")
        val KEY_BORDER_THICKNESS_DP = floatPreferencesKey("key_border_thickness_dp")
        val SUGGESTION_STRIP_HEIGHT_DP = floatPreferencesKey("suggestion_strip_height_dp")
        val EMOJI_PANEL_HEIGHT_DP = floatPreferencesKey("emoji_panel_height_dp")
        val EMOJI_SIZE_SP = floatPreferencesKey("emoji_size_sp")
        val EMOJI_SKIN_TONE = stringPreferencesKey("emoji_skin_tone")
        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
        val FAVORITE_EMOJIS = stringPreferencesKey("favorite_emojis")
        val BACKGROUND_MODE = stringPreferencesKey("background_mode")
        val CUSTOM_BG_IMAGE_PATH = stringPreferencesKey("custom_bg_image_path")
        val SAVED_CUSTOM_BGS = stringPreferencesKey("saved_custom_bgs")
        val CUSTOM_PROFILES = stringPreferencesKey("custom_profiles")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val SHOW_SUGGESTION_STRIP = booleanPreferencesKey("show_suggestion_strip")
        val SHOW_EMOJI_BUTTON = booleanPreferencesKey("show_emoji_button")
        val SHOW_CLIPBOARD_BUTTON = booleanPreferencesKey("show_clipboard_button")
        val SHOW_SETTINGS_SHORTCUT = booleanPreferencesKey("show_settings_shortcut")
        val SHOW_MICROPHONE_SHORTCUT = booleanPreferencesKey("show_microphone_shortcut")
        val ONE_HANDED_MODE = stringPreferencesKey("one_handed_mode")
        val FLOATING_MODE = booleanPreferencesKey("floating_mode")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val SOFT_TYPING_FEEDBACK = booleanPreferencesKey("soft_typing_feedback")
        val ANIMATION_INTENSITY = floatPreferencesKey("animation_intensity")
        val RESPECT_REDUCED_MOTION = booleanPreferencesKey("respect_reduced_motion")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val VIBRATION_INTENSITY = floatPreferencesKey("vibration_intensity")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val AUTO_CAPITALIZATION = booleanPreferencesKey("auto_capitalization")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val SHOW_KEY_POPUPS = booleanPreferencesKey("show_key_popups")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    private val defaults = KeyboardSettings()

    val settingsFlow: Flow<KeyboardSettings> = context.lumaGlassDataStore.data.map { prefs ->
        val recentRaw = prefs[Keys.RECENT_EMOJIS]
        val favRaw = prefs[Keys.FAVORITE_EMOJIS]
        val savedBgRaw = prefs[Keys.SAVED_CUSTOM_BGS]
        val savedBgs = savedBgRaw?.split("|")?.filter { it.isNotBlank() && File(it).exists() } ?: emptyList()

        KeyboardSettings(
            activeThemeId = prefs[Keys.ACTIVE_THEME_ID] ?: defaults.activeThemeId,
            customThemes = ThemeSerializer.themesListFromJson(prefs[Keys.CUSTOM_THEMES_JSON].orEmpty()),
            activeFontId = prefs[Keys.ACTIVE_FONT_ID] ?: defaults.activeFontId,
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: defaults.fontSizeSp,
            fontWeightValue = prefs[Keys.FONT_WEIGHT] ?: defaults.fontWeightValue,
            keyboardHeightDp = prefs[Keys.KEYBOARD_HEIGHT_DP] ?: defaults.keyboardHeightDp,
            keyboardWidthPercent = prefs[Keys.KEYBOARD_WIDTH_PERCENT] ?: defaults.keyboardWidthPercent,
            keySpacingDp = prefs[Keys.KEY_SPACING_DP] ?: defaults.keySpacingDp,
            keyCornerRadiusDp = prefs[Keys.KEY_CORNER_RADIUS_DP] ?: defaults.keyCornerRadiusDp,
            keycapShapeStyle = prefs[Keys.KEYCAP_SHAPE_STYLE]?.let { name ->
                KeycapShapeStyle.entries.firstOrNull { it.name == name }
            } ?: defaults.keycapShapeStyle,
            keyOpacity = prefs[Keys.KEY_OPACITY] ?: defaults.keyOpacity,
            blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: defaults.blurIntensity,
            backgroundDimOpacity = prefs[Keys.BACKGROUND_DIM_OPACITY] ?: defaults.backgroundDimOpacity,
            shadowIntensity = prefs[Keys.SHADOW_INTENSITY] ?: defaults.shadowIntensity,
            keyBorderThicknessDp = prefs[Keys.KEY_BORDER_THICKNESS_DP] ?: defaults.keyBorderThicknessDp,
            suggestionStripHeightDp = prefs[Keys.SUGGESTION_STRIP_HEIGHT_DP] ?: defaults.suggestionStripHeightDp,
            emojiPanelHeightDp = prefs[Keys.EMOJI_PANEL_HEIGHT_DP] ?: defaults.emojiPanelHeightDp,
            emojiSizeSp = prefs[Keys.EMOJI_SIZE_SP] ?: defaults.emojiSizeSp,
            emojiSkinTone = prefs[Keys.EMOJI_SKIN_TONE] ?: defaults.emojiSkinTone,
            recentEmojis = recentRaw?.split("|")?.filter { it.isNotBlank() } ?: defaults.recentEmojis,
            favoriteEmojis = favRaw?.split("|")?.filter { it.isNotBlank() } ?: defaults.favoriteEmojis,
            backgroundMode = prefs[Keys.BACKGROUND_MODE]?.let { name ->
                KeyboardBackgroundMode.entries.firstOrNull { it.name == name }
            } ?: defaults.backgroundMode,
            customBackgroundImagePath = prefs[Keys.CUSTOM_BG_IMAGE_PATH],
            savedCustomBackgrounds = savedBgs,
            customProfiles = decodeProfiles(prefs[Keys.CUSTOM_PROFILES].orEmpty()),
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: defaults.showNumberRow,
            showSuggestionStrip = prefs[Keys.SHOW_SUGGESTION_STRIP] ?: defaults.showSuggestionStrip,
            showEmojiButton = prefs[Keys.SHOW_EMOJI_BUTTON] ?: defaults.showEmojiButton,
            showClipboardButton = prefs[Keys.SHOW_CLIPBOARD_BUTTON] ?: defaults.showClipboardButton,
            showSettingsShortcut = prefs[Keys.SHOW_SETTINGS_SHORTCUT] ?: defaults.showSettingsShortcut,
            showMicrophoneShortcut = prefs[Keys.SHOW_MICROPHONE_SHORTCUT] ?: defaults.showMicrophoneShortcut,
            oneHandedMode = prefs[Keys.ONE_HANDED_MODE]?.let { name ->
                OneHandedMode.entries.firstOrNull { it.name == name }
            } ?: defaults.oneHandedMode,
            floatingMode = prefs[Keys.FLOATING_MODE] ?: defaults.floatingMode,
            compactMode = prefs[Keys.COMPACT_MODE] ?: defaults.compactMode,
            activeLanguage = prefs[Keys.ACTIVE_LANGUAGE]?.let { name ->
                KeyboardLanguage.entries.firstOrNull { it.name == name }
            } ?: defaults.activeLanguage,
            softTypingFeedback = prefs[Keys.SOFT_TYPING_FEEDBACK] ?: defaults.softTypingFeedback,
            animationIntensity = prefs[Keys.ANIMATION_INTENSITY] ?: defaults.animationIntensity,
            respectReducedMotion = prefs[Keys.RESPECT_REDUCED_MOTION] ?: defaults.respectReducedMotion,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: defaults.hapticEnabled,
            vibrationIntensity = prefs[Keys.VIBRATION_INTENSITY] ?: defaults.vibrationIntensity,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: defaults.soundEnabled,
            autoCapitalization = prefs[Keys.AUTO_CAPITALIZATION] ?: defaults.autoCapitalization,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: defaults.doubleSpacePeriod,
            showKeyPopups = prefs[Keys.SHOW_KEY_POPUPS] ?: defaults.showKeyPopups,
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: defaults.hasCompletedOnboarding,
        )
    }

    suspend fun applyKeyboardTypePreset(preset: KeyboardTypePreset) {
        context.lumaGlassDataStore.edit { prefs ->
            when (preset) {
                KeyboardTypePreset.CLASSIC_4_ROW -> {
                    prefs[Keys.SHOW_NUMBER_ROW] = false
                    prefs[Keys.FLOATING_MODE] = false
                    prefs[Keys.COMPACT_MODE] = false
                    prefs[Keys.ONE_HANDED_MODE] = OneHandedMode.NONE.name
                }
                KeyboardTypePreset.NUMBER_ROW_5_ROW -> {
                    prefs[Keys.SHOW_NUMBER_ROW] = true
                    prefs[Keys.FLOATING_MODE] = false
                    prefs[Keys.COMPACT_MODE] = false
                    prefs[Keys.ONE_HANDED_MODE] = OneHandedMode.NONE.name
                }
                KeyboardTypePreset.FLOATING_DECK -> {
                    prefs[Keys.FLOATING_MODE] = true
                    prefs[Keys.COMPACT_MODE] = false
                    prefs[Keys.ONE_HANDED_MODE] = OneHandedMode.NONE.name
                }
                KeyboardTypePreset.COMPACT_MINI -> {
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.FLOATING_MODE] = false
                    prefs[Keys.ONE_HANDED_MODE] = OneHandedMode.NONE.name
                }
                KeyboardTypePreset.ONE_HANDED_LEFT -> {
                    prefs[Keys.ONE_HANDED_MODE] = OneHandedMode.LEFT.name
                    prefs[Keys.FLOATING_MODE] = false
                }
                KeyboardTypePreset.ONE_HANDED_RIGHT -> {
                    prefs[Keys.ONE_HANDED_MODE] = OneHandedMode.RIGHT.name
                    prefs[Keys.FLOATING_MODE] = false
                }
            }
        }
    }

    suspend fun applyKeycapShape(shape: KeycapShapeStyle) {
        context.lumaGlassDataStore.edit { prefs ->
            prefs[Keys.KEYCAP_SHAPE_STYLE] = shape.name
            prefs[Keys.KEY_CORNER_RADIUS_DP] = shape.cornerDp
        }
    }

    suspend fun saveCustomBackgroundImage(uri: Uri): Result<String> = runCatching {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val dir = File(context.filesDir, "custom_backgrounds").apply { mkdirs() }
            val target = File(dir, "bg_${System.currentTimeMillis()}.jpg")

            val bitmap = decodeScaledOrientedBitmap(uri, maxDim = 1280)
                ?: error("Could not decode selected image")
            try {
                target.outputStream().use { output ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, output)
                }
            } finally {
                bitmap.recycle()
            }

            context.lumaGlassDataStore.edit { prefs ->
                val current = prefs[Keys.SAVED_CUSTOM_BGS]?.split("|")
                    ?.filter { it.isNotBlank() && File(it).exists() }
                    .orEmpty()
                val updated = (listOf(target.absolutePath) + current).take(8)
                prefs[Keys.SAVED_CUSTOM_BGS] = updated.joinToString("|")
                prefs[Keys.CUSTOM_BG_IMAGE_PATH] = target.absolutePath
                prefs[Keys.BACKGROUND_MODE] = KeyboardBackgroundMode.CUSTOM_IMAGE.name
            }
            target.absolutePath
        }
    }

    private fun decodeScaledOrientedBitmap(uri: Uri, maxDim: Int): android.graphics.Bitmap? {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            return android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                val largest = maxOf(w, h)
                if (largest > maxDim) {
                    val ratio = maxDim.toFloat() / largest.toFloat()
                    decoder.setTargetSize(
                        (w * ratio).toInt().coerceAtLeast(1),
                        (h * ratio).toInt().coerceAtLeast(1),
                    )
                }
                decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        val boundsOpts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            android.graphics.BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        var sample = 1
        while (boundsOpts.outWidth / sample > maxDim * 2 || boundsOpts.outHeight / sample > maxDim * 2) {
            sample *= 2
        }
        val decodeOpts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
        return context.contentResolver.openInputStream(uri)?.use {
            android.graphics.BitmapFactory.decodeStream(it, null, decodeOpts)
        }
    }

    suspend fun selectSavedCustomBackground(path: String) {
        context.lumaGlassDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_BG_IMAGE_PATH] = path
            prefs[Keys.BACKGROUND_MODE] = KeyboardBackgroundMode.CUSTOM_IMAGE.name
        }
    }

    suspend fun deleteSavedCustomBackground(path: String) {
        runCatching { File(path).delete() }
        context.lumaGlassDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_CUSTOM_BGS]?.split("|")
                ?.filter { it.isNotBlank() && it != path && File(it).exists() }
                .orEmpty()
            prefs[Keys.SAVED_CUSTOM_BGS] = current.joinToString("|")
            if (prefs[Keys.CUSTOM_BG_IMAGE_PATH] == path) {
                val fallback = current.firstOrNull()
                if (fallback != null) {
                    prefs[Keys.CUSTOM_BG_IMAGE_PATH] = fallback
                } else {
                    prefs.remove(Keys.CUSTOM_BG_IMAGE_PATH)
                    prefs[Keys.BACKGROUND_MODE] = KeyboardBackgroundMode.GRADIENT.name
                }
            }
        }
    }

    suspend fun saveCustomProfile(name: String, current: KeyboardSettings) {
        val cleanName = name.trim().ifBlank { "My Keyboard ${current.customProfiles.size + 1}" }
        val profile = CustomKeyboardProfile(
            id = "prof_${System.currentTimeMillis()}",
            name = cleanName,
            themeId = current.activeThemeId,
            fontId = current.activeFontId,
            keycapShape = current.keycapShapeStyle,
            backgroundMode = current.backgroundMode,
            customBgPath = current.customBackgroundImagePath,
            showNumberRow = current.showNumberRow,
            floatingMode = current.floatingMode,
            compactMode = current.compactMode,
            oneHandedMode = current.oneHandedMode,
            keyboardHeightDp = current.keyboardHeightDp,
            keyOpacity = current.keyOpacity,
        )
        context.lumaGlassDataStore.edit { prefs ->
            val updated = (listOf(profile) + decodeProfiles(prefs[Keys.CUSTOM_PROFILES].orEmpty())).take(12)
            prefs[Keys.CUSTOM_PROFILES] = encodeProfiles(updated)
        }
    }

    suspend fun applyCustomProfile(profile: CustomKeyboardProfile) {
        context.lumaGlassDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_THEME_ID] = profile.themeId
            prefs[Keys.ACTIVE_FONT_ID] = profile.fontId
            prefs[Keys.KEYCAP_SHAPE_STYLE] = profile.keycapShape.name
            prefs[Keys.KEY_CORNER_RADIUS_DP] = profile.keycapShape.cornerDp
            prefs[Keys.BACKGROUND_MODE] = profile.backgroundMode.name
            if (!profile.customBgPath.isNullOrBlank() && File(profile.customBgPath).exists()) {
                prefs[Keys.CUSTOM_BG_IMAGE_PATH] = profile.customBgPath
            }
            prefs[Keys.SHOW_NUMBER_ROW] = profile.showNumberRow
            prefs[Keys.FLOATING_MODE] = profile.floatingMode
            prefs[Keys.COMPACT_MODE] = profile.compactMode
            prefs[Keys.ONE_HANDED_MODE] = profile.oneHandedMode.name
            prefs[Keys.KEYBOARD_HEIGHT_DP] = profile.keyboardHeightDp
            prefs[Keys.KEY_OPACITY] = profile.keyOpacity
        }
    }

    suspend fun deleteCustomProfile(profileId: String) {
        context.lumaGlassDataStore.edit { prefs ->
            val updated = decodeProfiles(prefs[Keys.CUSTOM_PROFILES].orEmpty()).filterNot { it.id == profileId }
            prefs[Keys.CUSTOM_PROFILES] = encodeProfiles(updated)
        }
    }

    suspend fun selectTheme(themeId: String) {
        context.lumaGlassDataStore.edit { it[Keys.ACTIVE_THEME_ID] = themeId }
    }

    suspend fun saveCustomTheme(theme: KeyboardTheme, activate: Boolean = true) {
        context.lumaGlassDataStore.edit { prefs ->
            val current = ThemeSerializer.themesListFromJson(prefs[Keys.CUSTOM_THEMES_JSON].orEmpty())
                .toMutableList()
            val normalized = theme.copy(isBuiltIn = false)
            val index = current.indexOfFirst { it.id == normalized.id }
            if (index >= 0) {
                current[index] = normalized
            } else {
                current.add(normalized)
            }
            prefs[Keys.CUSTOM_THEMES_JSON] = ThemeSerializer.themesListToJson(current)
            if (activate) {
                prefs[Keys.ACTIVE_THEME_ID] = normalized.id
            }
        }
    }

    suspend fun renameCustomTheme(themeId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        context.lumaGlassDataStore.edit { prefs ->
            val current = ThemeSerializer.themesListFromJson(prefs[Keys.CUSTOM_THEMES_JSON].orEmpty())
                .map { if (it.id == themeId) it.copy(name = trimmed) else it }
            prefs[Keys.CUSTOM_THEMES_JSON] = ThemeSerializer.themesListToJson(current)
        }
    }

    suspend fun duplicateTheme(source: KeyboardTheme, newName: String) {
        val copy = source.copy(
            id = "custom_${System.currentTimeMillis()}",
            name = newName.ifBlank { "${source.name} Copy" },
            isBuiltIn = false,
        )
        saveCustomTheme(copy, activate = true)
    }

    suspend fun deleteCustomTheme(themeId: String) {
        context.lumaGlassDataStore.edit { prefs ->
            val current = ThemeSerializer.themesListFromJson(prefs[Keys.CUSTOM_THEMES_JSON].orEmpty())
                .filterNot { it.id == themeId }
            prefs[Keys.CUSTOM_THEMES_JSON] = ThemeSerializer.themesListToJson(current)
            if (prefs[Keys.ACTIVE_THEME_ID] == themeId) {
                prefs[Keys.ACTIVE_THEME_ID] = BuiltInThemes.DARK_GLASS.id
            }
        }
    }

    suspend fun resetThemesToDefaults() {
        context.lumaGlassDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_THEMES_JSON)
            prefs[Keys.ACTIVE_THEME_ID] = BuiltInThemes.DARK_GLASS.id
        }
    }

    suspend fun updateActiveThemeColor(updater: (KeyboardTheme) -> KeyboardTheme) {
        context.lumaGlassDataStore.edit { prefs ->
            val activeId = prefs[Keys.ACTIVE_THEME_ID] ?: BuiltInThemes.DARK_GLASS.id
            val customs = ThemeSerializer.themesListFromJson(prefs[Keys.CUSTOM_THEMES_JSON].orEmpty())
                .toMutableList()
            val existingCustomIdx = customs.indexOfFirst { it.id == activeId }
            if (existingCustomIdx >= 0) {
                customs[existingCustomIdx] = updater(customs[existingCustomIdx]).copy(isBuiltIn = false)
                prefs[Keys.CUSTOM_THEMES_JSON] = ThemeSerializer.themesListToJson(customs)
            } else {
                val base = BuiltInThemes.byId(activeId)
                val forked = updater(base).copy(
                    id = "custom_${base.id}_${System.currentTimeMillis()}",
                    name = "${base.name} Custom",
                    isBuiltIn = false,
                )
                customs.add(forked)
                prefs[Keys.CUSTOM_THEMES_JSON] = ThemeSerializer.themesListToJson(customs)
                prefs[Keys.ACTIVE_THEME_ID] = forked.id
            }
        }
    }

    suspend fun selectFont(fontId: String) {
        context.lumaGlassDataStore.edit { it[Keys.ACTIVE_FONT_ID] = fontId }
    }

    suspend fun setCustomFontPath(path: String) {
        context.lumaGlassDataStore.edit {
            it[Keys.CUSTOM_FONT_PATH] = path
            it[Keys.ACTIVE_FONT_ID] = "custom"
        }
    }

    suspend fun resetFont() {
        FontImportManager.clearCustomFont(context)
        context.lumaGlassDataStore.edit {
            it.remove(Keys.CUSTOM_FONT_PATH)
            it[Keys.ACTIVE_FONT_ID] = defaults.activeFontId
            it[Keys.FONT_SIZE_SP] = defaults.fontSizeSp
            it[Keys.FONT_WEIGHT] = defaults.fontWeightValue
        }
    }

    suspend fun applyImportedBundle(bundle: ThemeSerializer.ImportedBundle) {
        saveCustomTheme(bundle.theme, activate = true)
        context.lumaGlassDataStore.edit { prefs ->
            bundle.fontId?.let { prefs[Keys.ACTIVE_FONT_ID] = it }
            bundle.fontSizeSp?.let { prefs[Keys.FONT_SIZE_SP] = it }
            bundle.fontWeightValue?.let { prefs[Keys.FONT_WEIGHT] = it }
            bundle.keyboardHeightDp?.let { prefs[Keys.KEYBOARD_HEIGHT_DP] = it }
            bundle.keyboardWidthPercent?.let { prefs[Keys.KEYBOARD_WIDTH_PERCENT] = it }
            bundle.keySpacingDp?.let { prefs[Keys.KEY_SPACING_DP] = it }
            bundle.keyCornerRadiusDp?.let { prefs[Keys.KEY_CORNER_RADIUS_DP] = it }
            bundle.keyOpacity?.let { prefs[Keys.KEY_OPACITY] = it }
            bundle.blurIntensity?.let { prefs[Keys.BLUR_INTENSITY] = it }
            bundle.shadowIntensity?.let { prefs[Keys.SHADOW_INTENSITY] = it }
            bundle.keyBorderThicknessDp?.let { prefs[Keys.KEY_BORDER_THICKNESS_DP] = it }
            bundle.suggestionStripHeightDp?.let { prefs[Keys.SUGGESTION_STRIP_HEIGHT_DP] = it }
        }
    }

    suspend fun recordEmojiUsed(emoji: String) {
        context.lumaGlassDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_EMOJIS]?.split("|")?.filter { it.isNotBlank() }
                ?: defaults.recentEmojis
            val updated = (listOf(emoji) + current.filterNot { it == emoji }).take(24)
            prefs[Keys.RECENT_EMOJIS] = updated.joinToString("|")
        }
    }

    suspend fun toggleFavoriteEmoji(emoji: String) {
        context.lumaGlassDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_EMOJIS]?.split("|")?.filter { it.isNotBlank() }
                ?: defaults.favoriteEmojis
            val updated = if (emoji in current) {
                current.filterNot { it == emoji }
            } else {
                (listOf(emoji) + current).take(24)
            }
            prefs[Keys.FAVORITE_EMOJIS] = updated.joinToString("|")
        }
    }

    suspend fun clearEmojiHistory() {
        context.lumaGlassDataStore.edit { prefs ->
            prefs[Keys.RECENT_EMOJIS] = ""
        }
    }

    suspend fun updateFloat(key: String, value: Float) {
        context.lumaGlassDataStore.edit { prefs ->
            when (key) {
                "fontSizeSp" -> prefs[Keys.FONT_SIZE_SP] = value
                "keyboardHeightDp" -> prefs[Keys.KEYBOARD_HEIGHT_DP] = value
                "keyboardWidthPercent" -> prefs[Keys.KEYBOARD_WIDTH_PERCENT] = value
                "keySpacingDp" -> prefs[Keys.KEY_SPACING_DP] = value
                "keyCornerRadiusDp" -> prefs[Keys.KEY_CORNER_RADIUS_DP] = value
                "keyOpacity" -> prefs[Keys.KEY_OPACITY] = value
                "blurIntensity" -> prefs[Keys.BLUR_INTENSITY] = value
                "backgroundDimOpacity" -> prefs[Keys.BACKGROUND_DIM_OPACITY] = value
                "shadowIntensity" -> prefs[Keys.SHADOW_INTENSITY] = value
                "keyBorderThicknessDp" -> prefs[Keys.KEY_BORDER_THICKNESS_DP] = value
                "suggestionStripHeightDp" -> prefs[Keys.SUGGESTION_STRIP_HEIGHT_DP] = value
                "emojiPanelHeightDp" -> prefs[Keys.EMOJI_PANEL_HEIGHT_DP] = value
                "emojiSizeSp" -> prefs[Keys.EMOJI_SIZE_SP] = value
                "animationIntensity" -> prefs[Keys.ANIMATION_INTENSITY] = value
                "vibrationIntensity" -> prefs[Keys.VIBRATION_INTENSITY] = value
            }
        }
    }

    suspend fun updateInt(key: String, value: Int) {
        context.lumaGlassDataStore.edit { prefs ->
            when (key) {
                "fontWeightValue" -> prefs[Keys.FONT_WEIGHT] = value
            }
        }
    }

    suspend fun updateBoolean(key: String, value: Boolean) {
        context.lumaGlassDataStore.edit { prefs ->
            when (key) {
                "showNumberRow" -> prefs[Keys.SHOW_NUMBER_ROW] = value
                "showSuggestionStrip" -> prefs[Keys.SHOW_SUGGESTION_STRIP] = value
                "showEmojiButton" -> prefs[Keys.SHOW_EMOJI_BUTTON] = value
                "showClipboardButton" -> prefs[Keys.SHOW_CLIPBOARD_BUTTON] = value
                "showSettingsShortcut" -> prefs[Keys.SHOW_SETTINGS_SHORTCUT] = value
                "showMicrophoneShortcut" -> prefs[Keys.SHOW_MICROPHONE_SHORTCUT] = value
                "floatingMode" -> prefs[Keys.FLOATING_MODE] = value
                "compactMode" -> prefs[Keys.COMPACT_MODE] = value
                "softTypingFeedback" -> prefs[Keys.SOFT_TYPING_FEEDBACK] = value
                "respectReducedMotion" -> prefs[Keys.RESPECT_REDUCED_MOTION] = value
                "hapticEnabled" -> prefs[Keys.HAPTIC_ENABLED] = value
                "soundEnabled" -> prefs[Keys.SOUND_ENABLED] = value
                "autoCapitalization" -> prefs[Keys.AUTO_CAPITALIZATION] = value
                "doubleSpacePeriod" -> prefs[Keys.DOUBLE_SPACE_PERIOD] = value
                "showKeyPopups" -> prefs[Keys.SHOW_KEY_POPUPS] = value
                "hasCompletedOnboarding" -> prefs[Keys.HAS_COMPLETED_ONBOARDING] = value
            }
        }
    }

    suspend fun updateString(key: String, value: String) {
        context.lumaGlassDataStore.edit { prefs ->
            when (key) {
                "emojiSkinTone" -> prefs[Keys.EMOJI_SKIN_TONE] = value
                "backgroundMode" -> prefs[Keys.BACKGROUND_MODE] = value
                "oneHandedMode" -> prefs[Keys.ONE_HANDED_MODE] = value
                "activeLanguage" -> prefs[Keys.ACTIVE_LANGUAGE] = value
            }
        }
    }

    suspend fun resetAllSettings() {
        FontImportManager.clearCustomFont(context)
        File(context.filesDir, "custom_backgrounds").deleteRecursively()
        context.lumaGlassDataStore.edit { it.clear() }
    }

    private fun encodeProfiles(profiles: List<CustomKeyboardProfile>): String =
        profiles.joinToString("\n") { p ->
            listOf(
                p.id,
                p.name.replace(";", " "),
                p.themeId,
                p.fontId,
                p.keycapShape.name,
                p.backgroundMode.name,
                p.customBgPath.orEmpty(),
                p.showNumberRow.toString(),
                p.floatingMode.toString(),
                p.compactMode.toString(),
                p.oneHandedMode.name,
                p.keyboardHeightDp.toString(),
                p.keyOpacity.toString(),
            ).joinToString(";")
        }

    private fun decodeProfiles(raw: String): List<CustomKeyboardProfile> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            val parts = line.split(";")
            if (parts.size < 13) return@mapNotNull null
            runCatching {
                CustomKeyboardProfile(
                    id = parts[0],
                    name = parts[1],
                    themeId = parts[2],
                    fontId = parts[3],
                    keycapShape = KeycapShapeStyle.valueOf(parts[4]),
                    backgroundMode = KeyboardBackgroundMode.valueOf(parts[5]),
                    customBgPath = parts[6].ifBlank { null },
                    showNumberRow = parts[7].toBooleanStrict(),
                    floatingMode = parts[8].toBooleanStrict(),
                    compactMode = parts[9].toBooleanStrict(),
                    oneHandedMode = OneHandedMode.valueOf(parts[10]),
                    keyboardHeightDp = parts[11].toFloat(),
                    keyOpacity = parts[12].toFloat(),
                )
            }.getOrNull()
        }.toList()
    }
}
