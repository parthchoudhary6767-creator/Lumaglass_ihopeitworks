package com.lumaglass.keyboard.keyboard

enum class ShiftState {
    OFF,
    ON,
    CAPS_LOCK,
}

enum class KeyboardPage {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2,
    EMOJI,
    CLIPBOARD,
}

enum class EditorActionKind(val label: String) {
    ENTER("Return"),
    DONE("Done"),
    SEARCH("Search"),
    SEND("Send"),
    NEXT("Next"),
    GO("Go"),
    PREVIOUS("Prev"),
}

sealed interface KeyAction {
    data class Text(val value: String) : KeyAction
    data object Shift : KeyAction
    data object ToggleCapsLock : KeyAction
    data object Backspace : KeyAction
    data object Space : KeyAction
    data object Enter : KeyAction
    data object ToggleSymbols : KeyAction
    data object ToggleSymbolsMore : KeyAction
    data object ToggleAlpha : KeyAction
    data object ToggleEmoji : KeyAction
    data object SwitchLanguage : KeyAction
    data object OpenClipboard : KeyAction
    data object OpenSettings : KeyAction
    data object MicShortcut : KeyAction
}

data class KeySpec(
    val id: String,
    val label: String,
    val shiftedLabel: String = label.uppercase(),
    val weight: Float = 1f,
    val action: KeyAction,
    val isSpecial: Boolean = false,
    val isEnter: Boolean = false,
    val alternatives: List<String> = emptyList(),
)
