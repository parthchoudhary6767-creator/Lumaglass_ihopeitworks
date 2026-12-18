package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import com.lumaglass.keyboard.emoji.EmojiCatalog
import com.lumaglass.keyboard.emoji.EmojiCategory
import com.lumaglass.keyboard.emoji.SkinTone
import com.lumaglass.keyboard.fonts.BuiltInFont
import com.lumaglass.keyboard.ime.LumaGlassImeService
import com.lumaglass.keyboard.keyboard.KeyboardLayouts
import com.lumaglass.keyboard.keyboard.OfflineWordSuggester
import com.lumaglass.keyboard.storage.KeyboardPreferencesRepository
import com.lumaglass.keyboard.theme.BuiltInThemes
import com.lumaglass.keyboard.theme.KeyboardLanguage
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.ThemeSerializer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name and all 10 bundled font resources resolve`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("LumaGlass", context.getString(R.string.app_name))
        assertEquals(10, BuiltInFont.entries.size)
        BuiltInFont.entries.forEach { font ->
            val typeface = ResourcesCompat.getFont(context, font.resId)
            assertNotNull("Expected bundled font ${font.displayName} to load", typeface)
        }
    }

    @Test
    fun `manifest registers IME service and omits internet permission`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(
            context.packageName,
            PackageManager.GET_SERVICES or PackageManager.GET_PERMISSIONS,
        )
        val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertFalse("Offline keyboard must not request INTERNET", Manifest.permission.INTERNET in permissions)
        assertTrue(Manifest.permission.VIBRATE in permissions)

        val imeService = pkgInfo.services?.firstOrNull { it.name == LumaGlassImeService::class.java.name }
        assertNotNull("LumaGlassImeService must be declared in AndroidManifest", imeService)
        assertEquals(Manifest.permission.BIND_INPUT_METHOD, imeService?.permission)
    }

    @Test
    fun `all 10 built-in themes and JSON import export roundtrip`() {
        assertEquals(10, BuiltInThemes.all.size)
        val settings = KeyboardSettings(
            activeThemeId = BuiltInThemes.AURORA.id,
            activeFontId = BuiltInFont.SPACE_GROTESK.id,
            keyboardHeightDp = 272f,
        )
        val json = ThemeSerializer.exportThemeBundle(BuiltInThemes.AURORA, settings)
        val imported = ThemeSerializer.importThemeBundle(json).getOrThrow()

        assertEquals(BuiltInThemes.AURORA.name, imported.theme.name)
        assertEquals(BuiltInThemes.AURORA.accentColor, imported.theme.accentColor)
        assertEquals(BuiltInFont.SPACE_GROTESK.id, imported.fontId)
        assertEquals(272f, imported.keyboardHeightDp)
    }

    @Test
    fun `emoji catalog supports categories search and skin tone`() {
        val searchResults = EmojiCatalog.search("rocket", "")
        assertTrue("🚀" in searchResults)

        val peopleDefault = EmojiCatalog.forCategory(EmojiCategory.PEOPLE, emptyList(), emptyList(), "")
        val peopleMedium = EmojiCatalog.forCategory(EmojiCategory.PEOPLE, emptyList(), emptyList(), SkinTone.MEDIUM.modifier)
        assertTrue(peopleDefault.isNotEmpty())
        assertTrue(peopleMedium.any { it.contains(SkinTone.MEDIUM.modifier) })
    }

    @Test
    fun `offline suggester suppresses output on password fields`() {
        val normal = OfflineWordSuggester.suggest("luma", isPasswordField = false)
        assertTrue(normal.any { it.equals("lumaglass", ignoreCase = true) })

        val password = OfflineWordSuggester.suggest("luma", isPasswordField = true)
        assertTrue(password.isEmpty())
    }

    @Test
    fun `keyboard layouts include number row and symbols pages`() {
        val withNumbers = KeyboardLayouts.alphaRows(
            showNumberRow = true,
            showEmojiButton = true,
            language = KeyboardLanguage.EN_US,
        )
        assertEquals(5, withNumbers.size)
        val withoutNumbers = KeyboardLayouts.alphaRows(
            showNumberRow = false,
            showEmojiButton = true,
            language = KeyboardLanguage.EN_GB,
        )
        assertEquals(4, withoutNumbers.size)
        assertEquals(4, KeyboardLayouts.symbolsPage1Rows().size)
        assertEquals(4, KeyboardLayouts.symbolsPage2Rows().size)
    }

    @Test
    fun `datastore persists theme font and height settings`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KeyboardPreferencesRepository(context)
        repo.selectTheme(BuiltInThemes.OCEAN.id)
        repo.selectFont(BuiltInFont.POPPINS.id)
        repo.updateFloat("keyboardHeightDp", 280f)

        val saved = repo.settingsFlow.first()
        assertEquals(BuiltInThemes.OCEAN.id, saved.activeThemeId)
        assertEquals(BuiltInFont.POPPINS.id, saved.activeFontId)
        assertEquals(280f, saved.keyboardHeightDp)
    }
}
