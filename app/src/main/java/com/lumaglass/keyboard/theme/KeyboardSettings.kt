package com.lumaglass.keyboard.theme

enum class OneHandedMode(val label: String) {
    NONE("Standard"),
    LEFT("Left Handed"),
    RIGHT("Right Handed"),
}

enum class KeyboardTypePreset(
    val title: String,
    val subtitle: String,
) {
    CLASSIC_4_ROW("Classic 4-Row", "Clean iPhone-style layout with wide spacebar"),
    NUMBER_ROW_5_ROW("Number Row", "5-row layout with 1–0 numbers pinned on top"),
    FLOATING_DECK("Floating Deck", "Detached rounded card floating above the screen"),
    COMPACT_MINI("Compact Slim", "Low-profile keys leaving more room for apps"),
    ONE_HANDED_LEFT("Left Thumb", "Docked left for comfortable one-hand reach"),
    ONE_HANDED_RIGHT("Right Thumb", "Docked right for comfortable one-hand reach"),
}

enum class KeycapShapeStyle(
    val title: String,
    val cornerDp: Float,
) {
    APPLE_ROUNDED("Classic Rounded", 7.5f),
    SOFT_SQUIRCLE("Soft Squircle", 12f),
    PILL_CAPSULE("Pill Glass", 20f),
    SHARP_MINIMAL("Crisp Minimal", 4f),
}

enum class KeyboardBackgroundMode(val label: String) {
    GRADIENT("Clean Matte"),
    PASTEL_WASH("Gouache Wash"),
    BOTANICAL_DUSK("Misty Ridges"),
    AURORA_ART("Silk Ribbons"),
    HERO_ART("Liquid Glass"),
    CUSTOM_IMAGE("My Photo"),
}

enum class KeyboardLanguage(val code: String, val label: String) {
    EN_US("EN-US", "English (US)"),
    EN_GB("EN-GB", "English (UK)"),
}

data class CustomKeyboardProfile(
    val id: String,
    val name: String,
    val themeId: String,
    val fontId: String,
    val keycapShape: KeycapShapeStyle,
    val backgroundMode: KeyboardBackgroundMode,
    val customBgPath: String?,
    val showNumberRow: Boolean,
    val floatingMode: Boolean,
    val compactMode: Boolean,
    val oneHandedMode: OneHandedMode,
    val keyboardHeightDp: Float,
    val keyOpacity: Float,
)

data class KeyboardSettings(
    val activeThemeId: String = BuiltInThemes.DARK_GLASS.id,
    val customThemes: List<KeyboardTheme> = emptyList(),
    val activeFontId: String = "inter",
    val customFontPath: String? = null,
    val fontSizeSp: Float = 20f,
    val fontWeightValue: Int = 400,
    val keyboardHeightDp: Float = 228f,
    val keyboardWidthPercent: Float = 100f,
    val keySpacingDp: Float = 5.5f,
    val keyCornerRadiusDp: Float = 7.5f,
    val keycapShapeStyle: KeycapShapeStyle = KeycapShapeStyle.APPLE_ROUNDED,
    val keyOpacity: Float = 0.92f,
    val blurIntensity: Float = 18f,
    val backgroundDimOpacity: Float = 0.28f,
    val shadowIntensity: Float = 0.45f,
    val keyBorderThicknessDp: Float = 0.7f,
    val suggestionStripHeightDp: Float = 40f,
    val emojiPanelHeightDp: Float = 256f,
    val emojiSizeSp: Float = 26f,
    val emojiSkinTone: String = "",
    val recentEmojis: List<String> = listOf("✨", "😊", "🔥", "❤️", "👍", "🎉", "🙏", "😎"),
    val favoriteEmojis: List<String> = listOf("✨", "❤️", "😂", "🔥"),
    val backgroundMode: KeyboardBackgroundMode = KeyboardBackgroundMode.GRADIENT,
    val customBackgroundImagePath: String? = null,
    val savedCustomBackgrounds: List<String> = emptyList(),
    val customProfiles: List<CustomKeyboardProfile> = emptyList(),
    val showNumberRow: Boolean = false,
    val showSuggestionStrip: Boolean = true,
    val showEmojiButton: Boolean = true,
    val showClipboardButton: Boolean = true,
    val showSettingsShortcut: Boolean = true,
    val showMicrophoneShortcut: Boolean = false,
    val oneHandedMode: OneHandedMode = OneHandedMode.NONE,
    val floatingMode: Boolean = false,
    val compactMode: Boolean = false,
    val activeLanguage: KeyboardLanguage = KeyboardLanguage.EN_US,
    val softTypingFeedback: Boolean = true,
    val animationIntensity: Float = 0.85f,
    val respectReducedMotion: Boolean = true,
    val hapticEnabled: Boolean = true,
    val vibrationIntensity: Float = 0.55f,
    val soundEnabled: Boolean = false,
    val autoCapitalization: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val showKeyPopups: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
) {
    fun resolveActiveTheme(): KeyboardTheme {
        return customThemes.firstOrNull { it.id == activeThemeId }
            ?: BuiltInThemes.all.firstOrNull { it.id == activeThemeId }
            ?: BuiltInThemes.DARK_GLASS
    }

    fun resolveKeyboardTypePreset(): KeyboardTypePreset = when {
        oneHandedMode == OneHandedMode.LEFT -> KeyboardTypePreset.ONE_HANDED_LEFT
        oneHandedMode == OneHandedMode.RIGHT -> KeyboardTypePreset.ONE_HANDED_RIGHT
        floatingMode -> KeyboardTypePreset.FLOATING_DECK
        compactMode -> KeyboardTypePreset.COMPACT_MINI
        showNumberRow -> KeyboardTypePreset.NUMBER_ROW_5_ROW
        else -> KeyboardTypePreset.CLASSIC_4_ROW
    }

    fun allThemes(): List<KeyboardTheme> = BuiltInThemes.all + customThemes
}
