package com.lumaglass.keyboard.fonts

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.annotation.FontRes
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R
import java.io.File

enum class BuiltInFont(
    val id: String,
    val displayName: String,
    val category: String,
    val sampleNote: String,
    @FontRes val resId: Int,
) {
    INTER(
        id = "inter",
        displayName = "Inter",
        category = "Neo-Grotesque Sans",
        sampleNote = "Crisp optical spacing built for high-legibility key legends.",
        resId = R.font.inter,
    ),
    ROBOTO(
        id = "roboto",
        displayName = "Roboto",
        category = "Android System Sans",
        sampleNote = "Balanced geometric curves with familiar Android clarity.",
        resId = R.font.roboto,
    ),
    POPPINS(
        id = "poppins",
        displayName = "Poppins",
        category = "Geometric Sans",
        sampleNote = "Friendly circular letterforms with modern studio polish.",
        resId = R.font.poppins,
    ),
    NUNITO(
        id = "nunito",
        displayName = "Nunito",
        category = "Rounded Sans",
        sampleNote = "Soft rounded terminals that complement frosted glass keys.",
        resId = R.font.nunito,
    ),
    MONTSERRAT(
        id = "montserrat",
        displayName = "Montserrat",
        category = "Urban Geometric",
        sampleNote = "Wide, confident proportions inspired by modernist signage.",
        resId = R.font.montserrat,
    ),
    LATO(
        id = "lato",
        displayName = "Lato",
        category = "Humanist Sans",
        sampleNote = "Warm, semi-rounded details with crisp technical precision.",
        resId = R.font.lato,
    ),
    OPEN_SANS(
        id = "open_sans",
        displayName = "Open Sans",
        category = "Neutral Humanist",
        sampleNote = "Open apertures for effortless long typing sessions.",
        resId = R.font.open_sans,
    ),
    MANROPE(
        id = "manrope",
        displayName = "Manrope",
        category = "Modern Semi-Condensed",
        sampleNote = "Clean contemporary geometry with refined numeric glyphs.",
        resId = R.font.manrope,
    ),
    RUBIK(
        id = "rubik",
        displayName = "Rubik",
        category = "Soft Square Sans",
        sampleNote = "Slightly rounded corners echoing tactile glass keycaps.",
        resId = R.font.rubik,
    ),
    SPACE_GROTESK(
        id = "space_grotesk",
        displayName = "Space Grotesk",
        category = "Tech Grotesk",
        sampleNote = "Distinctive editorial personality with sharp technical flair.",
        resId = R.font.space_grotesk,
    );

    fun toFontFamily(): FontFamily = FontFamily(
        Font(resId, FontWeight.Light),
        Font(resId, FontWeight.Normal),
        Font(resId, FontWeight.Medium),
        Font(resId, FontWeight.SemiBold),
        Font(resId, FontWeight.Bold),
    )

    companion object {
        fun fromId(id: String): BuiltInFont =
            entries.firstOrNull { it.id == id } ?: INTER
    }
}

object FontImportManager {
    private const val CUSTOM_FONT_DIR = "custom_fonts"
    private const val CUSTOM_FONT_FILE = "imported_keyboard_font.ttf"

    fun importFontFromUri(context: Context, uri: Uri): Result<String> = runCatching {
        val dir = File(context.filesDir, CUSTOM_FONT_DIR).apply { mkdirs() }
        val target = File(dir, CUSTOM_FONT_FILE)
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: error("Unable to open selected font file.")

        // Validate that Android can actually parse this font file
        Typeface.createFromFile(target)
        target.absolutePath
    }

    fun resolveFontFamily(
        fontId: String,
        customFontPath: String?,
    ): FontFamily {
        if (fontId == "custom" && !customFontPath.isNullOrBlank()) {
            val file = File(customFontPath)
            if (file.exists() && file.canRead()) {
                return runCatching {
                    val typeface = Typeface.createFromFile(file)
                    FontFamily(typeface)
                }.getOrElse { BuiltInFont.INTER.toFontFamily() }
            }
        }
        return BuiltInFont.fromId(fontId).toFontFamily()
    }

    fun clearCustomFont(context: Context) {
        val dir = File(context.filesDir, CUSTOM_FONT_DIR)
        if (dir.exists()) {
            dir.deleteRecursively()
        }
    }
}
