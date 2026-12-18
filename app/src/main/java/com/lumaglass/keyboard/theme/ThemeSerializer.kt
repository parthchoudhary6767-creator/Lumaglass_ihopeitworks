package com.lumaglass.keyboard.theme

object ThemeSerializer {

    fun themeToJsonString(theme: KeyboardTheme): String = buildString {
        append("{")
        append("\"id\":\"${escapeJson(theme.id)}\",")
        append("\"name\":\"${escapeJson(theme.name)}\",")
        append("\"isDark\":${theme.isDark},")
        append("\"isBuiltIn\":${theme.isBuiltIn},")
        append("\"backgroundColor\":${theme.backgroundColor},")
        append("\"backgroundGradientEnd\":${theme.backgroundGradientEnd},")
        append("\"keyColor\":${theme.keyColor},")
        append("\"textColor\":${theme.textColor},")
        append("\"accentColor\":${theme.accentColor},")
        append("\"borderColor\":${theme.borderColor},")
        append("\"suggestionStripColor\":${theme.suggestionStripColor},")
        append("\"enterKeyColor\":${theme.enterKeyColor},")
        append("\"specialKeyColor\":${theme.specialKeyColor}")
        append("}")
    }

    fun themeFromMap(map: Map<String, Any?>): KeyboardTheme {
        val base = BuiltInThemes.DARK_GLASS
        return KeyboardTheme(
            id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: "imported_${System.currentTimeMillis()}",
            name = (map["name"] as? String)?.takeIf { it.isNotBlank() } ?: "Imported Theme",
            isDark = (map["isDark"] as? Boolean) ?: base.isDark,
            isBuiltIn = false,
            backgroundColor = (map["backgroundColor"] as? Number)?.toLong() ?: base.backgroundColor,
            backgroundGradientEnd = (map["backgroundGradientEnd"] as? Number)?.toLong() ?: base.backgroundGradientEnd,
            keyColor = (map["keyColor"] as? Number)?.toLong() ?: base.keyColor,
            textColor = (map["textColor"] as? Number)?.toLong() ?: base.textColor,
            accentColor = (map["accentColor"] as? Number)?.toLong() ?: base.accentColor,
            borderColor = (map["borderColor"] as? Number)?.toLong() ?: base.borderColor,
            suggestionStripColor = (map["suggestionStripColor"] as? Number)?.toLong() ?: base.suggestionStripColor,
            enterKeyColor = (map["enterKeyColor"] as? Number)?.toLong() ?: base.enterKeyColor,
            specialKeyColor = (map["specialKeyColor"] as? Number)?.toLong() ?: base.specialKeyColor,
        )
    }

    fun themesListToJson(themes: List<KeyboardTheme>): String =
        themes.joinToString(prefix = "[", postfix = "]", separator = ",") { themeToJsonString(it) }

    @Suppress("UNCHECKED_CAST")
    fun themesListFromJson(raw: String): List<KeyboardTheme> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val parsed = MiniJsonParser(raw).parseValue() as? List<*> ?: return emptyList()
            parsed.mapNotNull { item ->
                (item as? Map<String, Any?>)?.let { themeFromMap(it) }
            }
        }.getOrDefault(emptyList())
    }

    fun exportThemeBundle(theme: KeyboardTheme, settings: KeyboardSettings): String = buildString {
        append("{\n")
        append("  \"format\": \"lumaglass_theme_v1\",\n")
        append("  \"exportedAt\": ${System.currentTimeMillis()},\n")
        append("  \"theme\": ${themeToJsonString(theme)},\n")
        append("  \"style\": {\n")
        append("    \"fontId\": \"${escapeJson(settings.activeFontId)}\",\n")
        append("    \"fontSizeSp\": ${settings.fontSizeSp},\n")
        append("    \"fontWeightValue\": ${settings.fontWeightValue},\n")
        append("    \"keyboardHeightDp\": ${settings.keyboardHeightDp},\n")
        append("    \"keyboardWidthPercent\": ${settings.keyboardWidthPercent},\n")
        append("    \"keySpacingDp\": ${settings.keySpacingDp},\n")
        append("    \"keyCornerRadiusDp\": ${settings.keyCornerRadiusDp},\n")
        append("    \"keyOpacity\": ${settings.keyOpacity},\n")
        append("    \"blurIntensity\": ${settings.blurIntensity},\n")
        append("    \"shadowIntensity\": ${settings.shadowIntensity},\n")
        append("    \"keyBorderThicknessDp\": ${settings.keyBorderThicknessDp},\n")
        append("    \"suggestionStripHeightDp\": ${settings.suggestionStripHeightDp}\n")
        append("  }\n")
        append("}")
    }

    data class ImportedBundle(
        val theme: KeyboardTheme,
        val fontId: String?,
        val fontSizeSp: Float?,
        val fontWeightValue: Int?,
        val keyboardHeightDp: Float?,
        val keyboardWidthPercent: Float?,
        val keySpacingDp: Float?,
        val keyCornerRadiusDp: Float?,
        val keyOpacity: Float?,
        val blurIntensity: Float?,
        val shadowIntensity: Float?,
        val keyBorderThicknessDp: Float?,
        val suggestionStripHeightDp: Float?,
    )

    @Suppress("UNCHECKED_CAST")
    fun importThemeBundle(rawJson: String): Result<ImportedBundle> = runCatching {
        val root = MiniJsonParser(rawJson).parseValue() as? Map<String, Any?>
            ?: error("Expected JSON object")
        val themeMap = (root["theme"] as? Map<String, Any?>) ?: root
        val parsedTheme = themeFromMap(themeMap).copy(
            id = "custom_${System.currentTimeMillis()}",
            isBuiltIn = false,
        )
        val style = root["style"] as? Map<String, Any?>
        ImportedBundle(
            theme = parsedTheme,
            fontId = (style?.get("fontId") as? String)?.takeIf { it.isNotBlank() },
            fontSizeSp = (style?.get("fontSizeSp") as? Number)?.toFloat()?.coerceIn(12f, 24f),
            fontWeightValue = (style?.get("fontWeightValue") as? Number)?.toInt()?.coerceIn(300, 700),
            keyboardHeightDp = (style?.get("keyboardHeightDp") as? Number)?.toFloat()?.coerceIn(190f, 360f),
            keyboardWidthPercent = (style?.get("keyboardWidthPercent") as? Number)?.toFloat()?.coerceIn(70f, 100f),
            keySpacingDp = (style?.get("keySpacingDp") as? Number)?.toFloat()?.coerceIn(1f, 12f),
            keyCornerRadiusDp = (style?.get("keyCornerRadiusDp") as? Number)?.toFloat()?.coerceIn(2f, 24f),
            keyOpacity = (style?.get("keyOpacity") as? Number)?.toFloat()?.coerceIn(0.2f, 1f),
            blurIntensity = (style?.get("blurIntensity") as? Number)?.toFloat()?.coerceIn(0f, 32f),
            shadowIntensity = (style?.get("shadowIntensity") as? Number)?.toFloat()?.coerceIn(0f, 1f),
            keyBorderThicknessDp = (style?.get("keyBorderThicknessDp") as? Number)?.toFloat()?.coerceIn(0f, 3f),
            suggestionStripHeightDp = (style?.get("suggestionStripHeightDp") as? Number)?.toFloat()?.coerceIn(32f, 56f),
        )
    }

    private fun escapeJson(value: String): String = buildString {
        value.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private class MiniJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) error("Unexpected end of JSON")
            return when (val ch = src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> error("Unexpected character '$ch' at $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            pos++ // '{'
            val map = linkedMapOf<String, Any?>()
            skipWhitespace()
            if (pos < src.length && src[pos] == '}') {
                pos++
                return map
            }
            while (pos < src.length) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                require(pos < src.length && src[pos] == ':') { "Expected ':' at $pos" }
                pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos < src.length && src[pos] == ',') {
                    pos++
                } else if (pos < src.length && src[pos] == '}') {
                    pos++
                    return map
                } else {
                    error("Expected ',' or '}' at $pos")
                }
            }
            error("Unterminated JSON object")
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            val list = mutableListOf<Any?>()
            skipWhitespace()
            if (pos < src.length && src[pos] == ']') {
                pos++
                return list
            }
            while (pos < src.length) {
                list.add(parseValue())
                skipWhitespace()
                if (pos < src.length && src[pos] == ',') {
                    pos++
                } else if (pos < src.length && src[pos] == ']') {
                    pos++
                    return list
                } else {
                    error("Expected ',' or ']' at $pos")
                }
            }
            error("Unterminated JSON array")
        }

        private fun parseString(): String {
            require(pos < src.length && src[pos] == '"') { "Expected '\"' at $pos" }
            pos++
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) error("Unterminated escape")
                        when (val esc = src[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            error("Unterminated string")
        }

        private fun parseBoolean(): Boolean {
            return if (src.startsWith("true", pos)) {
                pos += 4
                true
            } else if (src.startsWith("false", pos)) {
                pos += 5
                false
            } else {
                error("Invalid boolean at $pos")
            }
        }

        private fun parseNull(): Any? {
            if (src.startsWith("null", pos)) {
                pos += 4
                return null
            }
            error("Invalid null at $pos")
        }

        private fun parseNumber(): Number {
            val start = pos
            while (pos < src.length && src[pos] in "0123456789.-+eE") {
                pos++
            }
            val token = src.substring(start, pos)
            return if ('.' in token || 'e' in token || 'E' in token) {
                token.toDouble()
            } else {
                token.toLong()
            }
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
    }
}
