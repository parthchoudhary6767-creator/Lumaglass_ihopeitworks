package com.lumaglass.keyboard.keyboard

import com.lumaglass.keyboard.theme.KeyboardLanguage

object KeyboardLayouts {

    private val charAlternatives: Map<String, List<String>> = mapOf(
        "a" to listOf("à", "á", "â", "ä", "æ", "ã", "å", "@"),
        "c" to listOf("ç", "ć", "č"),
        "e" to listOf("è", "é", "ê", "ë", "ē", "€"),
        "i" to listOf("ì", "í", "î", "ï", "ī"),
        "n" to listOf("ñ", "ń"),
        "o" to listOf("ò", "ó", "ô", "ö", "ø", "õ", "œ"),
        "s" to listOf("ß", "ś", "š", "$"),
        "u" to listOf("ù", "ú", "û", "ü", "ū"),
        "y" to listOf("ÿ", "ý"),
        "z" to listOf("ž", "ź", "ż"),
        "." to listOf(",", "?", "!", ":", ";", "'", "\"", ".com", ".org"),
        "," to listOf("'", "\"", ";", ":"),
        "1" to listOf("¹", "½", "⅓", "¼"),
        "2" to listOf("²", "⅔"),
        "3" to listOf("³", "¾"),
        "0" to listOf("°", "∅"),
        "$" to listOf("€", "£", "¥", "₹", "¢"),
    )

    private fun charKey(
        ch: String,
        weight: Float = 1f,
        altOverride: List<String>? = null,
    ): KeySpec = KeySpec(
        id = "key_$ch",
        label = ch,
        shiftedLabel = ch.uppercase(),
        weight = weight,
        action = KeyAction.Text(ch),
        alternatives = altOverride ?: charAlternatives[ch].orEmpty(),
    )

    val numberRow: List<KeySpec> =
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { charKey(it) }

    fun alphaRows(
        showNumberRow: Boolean,
        showEmojiButton: Boolean,
        language: KeyboardLanguage,
    ): List<List<KeySpec>> {
        val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map { charKey(it) }
        val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map { charKey(it) }
        val row3 = buildList {
            add(
                KeySpec(
                    id = "key_shift",
                    label = "SHIFT",
                    shiftedLabel = "SHIFT",
                    weight = 1.38f,
                    action = KeyAction.Shift,
                    isSpecial = true,
                )
            )
            listOf("z", "x", "c", "v", "b", "n", "m").forEach { add(charKey(it)) }
            add(
                KeySpec(
                    id = "key_backspace",
                    label = "DEL",
                    shiftedLabel = "DEL",
                    weight = 1.38f,
                    action = KeyAction.Backspace,
                    isSpecial = true,
                )
            )
        }

        // Authentic iPhone bottom row proportions: wide spacebar, clean side keys
        val row4 = buildList {
            add(
                KeySpec(
                    id = "key_symbols",
                    label = "123",
                    shiftedLabel = "123",
                    weight = 1.35f,
                    action = KeyAction.ToggleSymbols,
                    isSpecial = true,
                )
            )
            if (showEmojiButton) {
                add(
                    KeySpec(
                        id = "key_emoji",
                        label = "EMOJI",
                        shiftedLabel = "EMOJI",
                        weight = 1.15f,
                        action = KeyAction.ToggleEmoji,
                        isSpecial = true,
                    )
                )
            }
            add(
                KeySpec(
                    id = "key_space",
                    label = language.code,
                    shiftedLabel = language.code,
                    weight = if (showEmojiButton) 4.95f else 5.85f,
                    action = KeyAction.Space,
                )
            )
            add(charKey(".", weight = 0.90f))
            add(
                KeySpec(
                    id = "key_enter",
                    label = "return",
                    shiftedLabel = "return",
                    weight = 1.65f,
                    action = KeyAction.Enter,
                    isEnter = true,
                )
            )
        }

        return buildList {
            if (showNumberRow) add(numberRow)
            add(row1)
            add(row2)
            add(row3)
            add(row4)
        }
    }

    fun symbolsPage1Rows(): List<List<KeySpec>> {
        val r1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { charKey(it) }
        val r2 = listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\"").map { charKey(it) }
        val r3 = buildList {
            add(
                KeySpec(
                    id = "key_sym_more",
                    label = "#+=",
                    weight = 1.38f,
                    action = KeyAction.ToggleSymbolsMore,
                    isSpecial = true,
                )
            )
            listOf(".", ",", "?", "!", "'", "_", "*").forEach { add(charKey(it)) }
            add(
                KeySpec(
                    id = "key_backspace",
                    label = "DEL",
                    weight = 1.38f,
                    action = KeyAction.Backspace,
                    isSpecial = true,
                )
            )
        }
        val r4 = listOf(
            KeySpec(
                id = "key_alpha",
                label = "ABC",
                weight = 1.45f,
                action = KeyAction.ToggleAlpha,
                isSpecial = true,
            ),
            charKey(",", weight = 0.95f),
            KeySpec(
                id = "key_space",
                label = "space",
                weight = 5.05f,
                action = KeyAction.Space,
            ),
            charKey(".", weight = 0.95f),
            KeySpec(
                id = "key_enter",
                label = "return",
                weight = 1.65f,
                action = KeyAction.Enter,
                isEnter = true,
            ),
        )
        return listOf(r1, r2, r3, r4)
    }

    fun symbolsPage2Rows(): List<List<KeySpec>> {
        val r1 = listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "=").map { charKey(it) }
        val r2 = listOf("_", "\\", "|", "~", "<", ">", "€", "£", "¥", "•").map { charKey(it) }
        val r3 = buildList {
            add(
                KeySpec(
                    id = "key_sym_back",
                    label = "123",
                    weight = 1.38f,
                    action = KeyAction.ToggleSymbols,
                    isSpecial = true,
                )
            )
            listOf(".", ",", "?", "!", "'", "©", "™").forEach { add(charKey(it)) }
            add(
                KeySpec(
                    id = "key_backspace",
                    label = "DEL",
                    weight = 1.38f,
                    action = KeyAction.Backspace,
                    isSpecial = true,
                )
            )
        }
        val r4 = listOf(
            KeySpec(
                id = "key_alpha",
                label = "ABC",
                weight = 1.45f,
                action = KeyAction.ToggleAlpha,
                isSpecial = true,
            ),
            charKey("'", weight = 0.95f),
            KeySpec(
                id = "key_space",
                label = "space",
                weight = 5.05f,
                action = KeyAction.Space,
            ),
            charKey("/", weight = 0.95f),
            KeySpec(
                id = "key_enter",
                label = "return",
                weight = 1.65f,
                action = KeyAction.Enter,
                isEnter = true,
            ),
        )
        return listOf(r1, r2, r3, r4)
    }
}
