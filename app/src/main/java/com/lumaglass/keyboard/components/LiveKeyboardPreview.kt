package com.lumaglass.keyboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import com.lumaglass.keyboard.keyboard.EditorActionKind
import com.lumaglass.keyboard.keyboard.KeyAction
import com.lumaglass.keyboard.keyboard.KeyboardPage
import com.lumaglass.keyboard.keyboard.OfflineWordSuggester
import com.lumaglass.keyboard.keyboard.ShiftState
import com.lumaglass.keyboard.keyboard.ui.GlassKeyboardSurface
import com.lumaglass.keyboard.theme.KeyboardSettings

@Composable
fun LiveKeyboardPreview(
    settings: KeyboardSettings,
    modifier: Modifier = Modifier,
    showTypedPreviewLine: Boolean = true,
    onOpenFullCustomizer: (() -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current
    var page by remember { mutableStateOf(KeyboardPage.ALPHA) }
    var shiftState by remember { mutableStateOf(ShiftState.OFF) }
    var typedPreview by remember { mutableStateOf("LumaGlass") }

    val currentWord = remember(typedPreview) {
        typedPreview.takeLastWhile { it.isLetterOrDigit() || it == '\'' }
    }
    val suggestions = remember(currentWord) {
        OfflineWordSuggester.suggest(currentWord, isPasswordField = false)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showTypedPreviewLine) {
            Text(
                text = "Preview buffer: \"$typedPreview|\"",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        GlassKeyboardSurface(
            settings = settings,
            page = page,
            shiftState = shiftState,
            editorAction = EditorActionKind.SEND,
            suggestions = suggestions,
            isPasswordField = false,
            clipboardPreview = "Sample clip: Frosted glassmorphism",
            applyNavBarInsets = false,
            onPressFeedback = {
                if (settings.hapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            },
            onKeyAction = { action ->
                when (action) {
                    is KeyAction.Text -> {
                        val out = if (shiftState != ShiftState.OFF) action.value.uppercase() else action.value
                        typedPreview = (typedPreview + out).takeLast(42)
                        if (shiftState == ShiftState.ON) shiftState = ShiftState.OFF
                    }

                    KeyAction.Shift -> {
                        shiftState = when (shiftState) {
                            ShiftState.OFF -> ShiftState.ON
                            ShiftState.ON, ShiftState.CAPS_LOCK -> ShiftState.OFF
                        }
                    }

                    KeyAction.ToggleCapsLock -> {
                        shiftState = if (shiftState == ShiftState.CAPS_LOCK) ShiftState.OFF else ShiftState.CAPS_LOCK
                    }

                    KeyAction.Backspace -> {
                        if (typedPreview.isNotEmpty()) typedPreview = typedPreview.dropLast(1)
                    }

                    KeyAction.Space -> typedPreview = (typedPreview + " ").takeLast(42)
                    KeyAction.Enter -> typedPreview = ""
                    KeyAction.ToggleSymbols -> page = KeyboardPage.SYMBOLS_1
                    KeyAction.ToggleSymbolsMore -> page = KeyboardPage.SYMBOLS_2
                    KeyAction.ToggleAlpha -> page = KeyboardPage.ALPHA
                    KeyAction.ToggleEmoji -> page = if (page == KeyboardPage.EMOJI) KeyboardPage.ALPHA else KeyboardPage.EMOJI
                    KeyAction.OpenClipboard -> page = if (page == KeyboardPage.CLIPBOARD) KeyboardPage.ALPHA else KeyboardPage.CLIPBOARD
                    KeyAction.OpenSettings -> onOpenFullCustomizer?.invoke()
                    else -> {}
                }
            },
            onAlternativeSelected = { alt ->
                typedPreview = (typedPreview + alt).takeLast(42)
            },
            onSuggestionClick = { word ->
                val base = typedPreview.dropLast(currentWord.length)
                typedPreview = (base + word + " ").takeLast(42)
            },
            onEmojiSelected = { emoji ->
                typedPreview = (typedPreview + emoji).takeLast(42)
            },
            onToggleFavoriteEmoji = {},
            onSkinToneSelected = {},
            onPasteClipboard = { clip ->
                typedPreview = (typedPreview + clip).takeLast(42)
                page = KeyboardPage.ALPHA
            },
            onCloseSubPanel = { page = KeyboardPage.ALPHA },
            onToggleOneHandedSide = {},
            onRestoreFullWidth = {},
        )
    }
}
