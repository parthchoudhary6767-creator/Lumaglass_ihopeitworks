package com.lumaglass.keyboard.theme

import androidx.compose.ui.graphics.Color

data class KeyboardTheme(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val isBuiltIn: Boolean,
    val backgroundColor: Long,
    val backgroundGradientEnd: Long,
    val keyColor: Long,
    val textColor: Long,
    val accentColor: Long,
    val borderColor: Long,
    val suggestionStripColor: Long,
    val enterKeyColor: Long,
    val specialKeyColor: Long,
) {
    val bgStart: Color get() = Color(backgroundColor)
    val bgEnd: Color get() = Color(backgroundGradientEnd)
    val keyBg: Color get() = Color(keyColor)
    val text: Color get() = Color(textColor)
    val accent: Color get() = Color(accentColor)
    val border: Color get() = Color(borderColor)
    val suggestionBg: Color get() = Color(suggestionStripColor)
    val enterBg: Color get() = Color(enterKeyColor)
    val specialBg: Color get() = Color(specialKeyColor)
}

object BuiltInThemes {
    // Sleek iPhone-inspired dark frosted glass
    val DARK_GLASS = KeyboardTheme(
        id = "dark_glass",
        name = "Dark Glass",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB151821,
        backgroundGradientEnd = 0xF51D212D,
        keyColor = 0xEA434857,
        textColor = 0xFFFFFFFF,
        accentColor = 0xFF0A84FF,
        borderColor = 0x2EFFFFFF,
        suggestionStripColor = 0x801C202B,
        enterKeyColor = 0xFF0A84FF,
        specialKeyColor = 0xE6292D3A,
    )

    // Classic iPhone-inspired crystal light frosted glass
    val LIGHT_GLASS = KeyboardTheme(
        id = "light_glass",
        name = "Light Glass",
        isDark = false,
        isBuiltIn = true,
        backgroundColor = 0xECD4D8E2,
        backgroundGradientEnd = 0xF5C7CCD8,
        keyColor = 0xFCFFFFFF,
        textColor = 0xFF11141C,
        accentColor = 0xFF007AFF,
        borderColor = 0x70FFFFFF,
        suggestionStripColor = 0x88E5E8F0,
        enterKeyColor = 0xFF007AFF,
        specialKeyColor = 0xECAEB5C4,
    )

    val MIDNIGHT_BLUE = KeyboardTheme(
        id = "midnight_blue",
        name = "Midnight Blue",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xED0B1426,
        backgroundGradientEnd = 0xF511203D,
        keyColor = 0xE6253A5E,
        textColor = 0xFFF0F6FF,
        accentColor = 0xFF38BDF8,
        borderColor = 0x3393C5FD,
        suggestionStripColor = 0x800F1C36,
        enterKeyColor = 0xFF0284C7,
        specialKeyColor = 0xE6172744,
    )

    val AURORA = KeyboardTheme(
        id = "aurora",
        name = "Aurora",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB0D1D24,
        backgroundGradientEnd = 0xF5162B3A,
        keyColor = 0xE624414F,
        textColor = 0xFFECFEFF,
        accentColor = 0xFF34D399,
        borderColor = 0x385EEAD4,
        suggestionStripColor = 0x80122833,
        enterKeyColor = 0xFF059669,
        specialKeyColor = 0xE6182D38,
    )

    val PURPLE_MIST = KeyboardTheme(
        id = "purple_mist",
        name = "Purple Mist",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB1A1429,
        backgroundGradientEnd = 0xF5261D3D,
        keyColor = 0xE63D305E,
        textColor = 0xFFF5F3FF,
        accentColor = 0xFFA855F7,
        borderColor = 0x38D8B4FE,
        suggestionStripColor = 0x80211936,
        enterKeyColor = 0xFF7E22CE,
        specialKeyColor = 0xE62B2145,
    )

    val EMERALD_GLASS = KeyboardTheme(
        id = "emerald_glass",
        name = "Emerald Glass",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB0C1F1A,
        backgroundGradientEnd = 0xF5122E27,
        keyColor = 0xE621463C,
        textColor = 0xFFECFDF5,
        accentColor = 0xFF10B981,
        borderColor = 0x366EE7B7,
        suggestionStripColor = 0x80102821,
        enterKeyColor = 0xFF059669,
        specialKeyColor = 0xE616312A,
    )

    val ROSE_GLASS = KeyboardTheme(
        id = "rose_glass",
        name = "Rose Glass",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB24131D,
        backgroundGradientEnd = 0xF5341B29,
        keyColor = 0xE6522C41,
        textColor = 0xFFFFF1F6,
        accentColor = 0xFFF43F5E,
        borderColor = 0x38F9A8D4,
        suggestionStripColor = 0x802D1724,
        enterKeyColor = 0xFFE11D48,
        specialKeyColor = 0xE63A1E2E,
    )

    val MINIMAL_FROST = KeyboardTheme(
        id = "minimal_frost",
        name = "Minimal Frost",
        isDark = false,
        isBuiltIn = true,
        backgroundColor = 0xEAE4E9F2,
        backgroundGradientEnd = 0xF5D9E0EC,
        keyColor = 0xFAFFFFFF,
        textColor = 0xFF0F172A,
        accentColor = 0xFF0EA5E9,
        borderColor = 0x80FFFFFF,
        suggestionStripColor = 0x88F1F5F9,
        enterKeyColor = 0xFF0F172A,
        specialKeyColor = 0xE6C3CBD9,
    )

    val OCEAN = KeyboardTheme(
        id = "ocean",
        name = "Ocean",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB0A1C2B,
        backgroundGradientEnd = 0xF5102D44,
        keyColor = 0xE61E4463,
        textColor = 0xFFE0F2FE,
        accentColor = 0xFF38BDF8,
        borderColor = 0x387DD3FC,
        suggestionStripColor = 0x800D2436,
        enterKeyColor = 0xFF0284C7,
        specialKeyColor = 0xE6153047,
    )

    val SUNSET = KeyboardTheme(
        id = "sunset",
        name = "Sunset",
        isDark = true,
        isBuiltIn = true,
        backgroundColor = 0xEB261519,
        backgroundGradientEnd = 0xF5381E23,
        keyColor = 0xE6573137,
        textColor = 0xFFFFF7ED,
        accentColor = 0xFFF97316,
        borderColor = 0x38FDBA74,
        suggestionStripColor = 0x802E191E,
        enterKeyColor = 0xFFEA580C,
        specialKeyColor = 0xE63D2227,
    )

    val all: List<KeyboardTheme> = listOf(
        DARK_GLASS,
        LIGHT_GLASS,
        MIDNIGHT_BLUE,
        AURORA,
        PURPLE_MIST,
        EMERALD_GLASS,
        ROSE_GLASS,
        MINIMAL_FROST,
        OCEAN,
        SUNSET,
    )

    fun byId(id: String): KeyboardTheme = all.firstOrNull { it.id == id } ?: DARK_GLASS
}
