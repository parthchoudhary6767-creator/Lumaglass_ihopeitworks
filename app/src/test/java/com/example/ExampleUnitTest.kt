package com.example

import com.lumaglass.keyboard.emoji.EmojiCatalog
import com.lumaglass.keyboard.emoji.EmojiCategory
import com.lumaglass.keyboard.emoji.SkinTone
import com.lumaglass.keyboard.fonts.BuiltInFont
import com.lumaglass.keyboard.keyboard.KeyboardLayouts
import com.lumaglass.keyboard.keyboard.OfflineWordSuggester
import com.lumaglass.keyboard.theme.BuiltInThemes
import com.lumaglass.keyboard.theme.KeyboardBackgroundMode
import com.lumaglass.keyboard.theme.KeyboardLanguage
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTypePreset
import com.lumaglass.keyboard.theme.KeycapShapeStyle
import com.lumaglass.keyboard.theme.OneHandedMode
import com.lumaglass.keyboard.theme.ThemeSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `all 10 built-in fonts are configured with distinct resource ids`() {
        assertEquals(10, BuiltInFont.entries.size)
        val distinctResIds = BuiltInFont.entries.map { it.resId }.toSet()
        assertEquals(10, distinctResIds.size)
    }

    @Test
    fun `all 10 built-in glass themes are present and unique`() {
        assertEquals(10, BuiltInThemes.all.size)
        assertEquals(10, BuiltInThemes.all.map { it.id }.toSet().size)
    }

    @Test
    fun `theme bundle export and import roundtrip preserves values`() {
        val settings = KeyboardSettings(
            activeThemeId = BuiltInThemes.AURORA.id,
            activeFontId = BuiltInFont.SPACE_GROTESK.id,
            keyboardHeightDp = 276f,
            blurIntensity = 22f,
        )
        val json = ThemeSerializer.exportThemeBundle(BuiltInThemes.AURORA, settings)
        val imported = ThemeSerializer.importThemeBundle(json).getOrThrow()

        assertEquals(BuiltInThemes.AURORA.name, imported.theme.name)
        assertEquals(BuiltInThemes.AURORA.accentColor, imported.theme.accentColor)
        assertEquals(BuiltInFont.SPACE_GROTESK.id, imported.fontId)
        assertEquals(276f, imported.keyboardHeightDp)
        assertEquals(22f, imported.blurIntensity)
    }

    @Test
    fun `emoji catalog supports all categories search and skin tones`() {
        assertTrue(EmojiCatalog.search("rocket", "").contains("🚀"))
        val people = EmojiCatalog.forCategory(
            category = EmojiCategory.PEOPLE,
            recent = emptyList(),
            favorites = emptyList(),
            skinTone = SkinTone.MEDIUM.modifier,
        )
        assertTrue(people.any { it.contains(SkinTone.MEDIUM.modifier) })
    }

    @Test
    fun `offline word suggester returns prefixes and suppresses password fields`() {
        val suggestions = OfflineWordSuggester.suggest("luma", isPasswordField = false)
        assertTrue(suggestions.any { it.equals("lumaglass", ignoreCase = true) })

        val passwordSuggestions = OfflineWordSuggester.suggest("luma", isPasswordField = true)
        assertTrue(passwordSuggestions.isEmpty())
    }

    @Test
    fun `keyboard layouts generate QWERTY, number row, and symbols pages`() {
        val alphaWithNumbers = KeyboardLayouts.alphaRows(
            showNumberRow = true,
            showEmojiButton = true,
            language = KeyboardLanguage.EN_US,
        )
        assertEquals(5, alphaWithNumbers.size)
        assertEquals(10, alphaWithNumbers.first().size)

        val alphaNoNumbers = KeyboardLayouts.alphaRows(
            showNumberRow = false,
            showEmojiButton = false,
            language = KeyboardLanguage.EN_GB,
        )
        assertEquals(4, alphaNoNumbers.size)
        assertEquals(4, KeyboardLayouts.symbolsPage1Rows().size)
        assertEquals(4, KeyboardLayouts.symbolsPage2Rows().size)
    }

    @Test
    fun `keyboard type preset resolution and visual style options are consistent`() {
        assertEquals(KeyboardTypePreset.CLASSIC_4_ROW, KeyboardSettings().resolveKeyboardTypePreset())
        assertEquals(
            KeyboardTypePreset.NUMBER_ROW_5_ROW,
            KeyboardSettings(showNumberRow = true).resolveKeyboardTypePreset(),
        )
        assertEquals(
            KeyboardTypePreset.FLOATING_DECK,
            KeyboardSettings(floatingMode = true).resolveKeyboardTypePreset(),
        )
        assertEquals(
            KeyboardTypePreset.ONE_HANDED_LEFT,
            KeyboardSettings(oneHandedMode = OneHandedMode.LEFT).resolveKeyboardTypePreset(),
        )
        assertEquals(4, KeycapShapeStyle.entries.size)
        assertEquals(6, KeyboardBackgroundMode.entries.size)
    }
}
