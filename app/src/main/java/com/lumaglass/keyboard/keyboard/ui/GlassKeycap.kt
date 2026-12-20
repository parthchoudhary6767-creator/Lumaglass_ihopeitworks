package com.lumaglass.keyboard.keyboard.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.lumaglass.keyboard.animation.LumaGlassMotion
import com.lumaglass.keyboard.keyboard.EditorActionKind
import com.lumaglass.keyboard.keyboard.KeyAction
import com.lumaglass.keyboard.keyboard.KeySpec
import com.lumaglass.keyboard.keyboard.ShiftState
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class KeyPopupPreview(
    val keyId: String,
    val label: String,
    val coordinates: LayoutCoordinates,
)

@Composable
fun GlassKeycap(
    key: KeySpec,
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    fontFamily: FontFamily,
    shiftState: ShiftState,
    editorAction: EditorActionKind,
    animationIntensity: Float,
    modifier: Modifier = Modifier,
    onPressFeedback: () -> Unit,
    onKeyAction: (KeyAction) -> Unit,
    onAlternativeSelected: (String) -> Unit,
    onKeyPopupChanged: (KeyPopupPreview?) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var isPressed by remember { mutableStateOf(false) }
    var showAlternatives by remember { mutableStateOf(false) }
    var keyCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val currentShiftState by rememberUpdatedState(shiftState)
    val currentSettings by rememberUpdatedState(settings)
    val currentOnPressFeedback by rememberUpdatedState(onPressFeedback)
    val currentOnKeyAction by rememberUpdatedState(onKeyAction)
    val currentOnAlternativeSelected by rememberUpdatedState(onAlternativeSelected)
    val currentOnKeyPopupChanged by rememberUpdatedState(onKeyPopupChanged)

    val isShifted = shiftState != ShiftState.OFF
    val cornerDp = settings.keyCornerRadiusDp.coerceIn(3f, 22f)
    val cornerShape = RoundedCornerShape(cornerDp.dp)

    val pressScaleTarget = when {
        isPressed && settings.softTypingFeedback -> 0.94f
        isPressed -> 0.97f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = pressScaleTarget,
        animationSpec = LumaGlassMotion.keySpringSpec(animationIntensity),
        label = "key_scale",
    )

    val baseBg = when {
        key.isEnter -> theme.enterBg
        key.action == KeyAction.Shift && shiftState != ShiftState.OFF -> {
            if (theme.isDark) Color(0xF0E2E8F0) else Color(0xFFFFFFFF)
        }
        key.isSpecial -> theme.specialBg.copy(alpha = (settings.keyOpacity * 0.98f).coerceIn(0.25f, 1f))
        else -> theme.keyBg.copy(alpha = settings.keyOpacity.coerceIn(0.25f, 1f))
    }

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed && settings.softTypingFeedback) {
            if (theme.isDark) Color(0xF5646B7D) else theme.accent.copy(alpha = 0.22f)
        } else {
            baseBg
        },
        animationSpec = LumaGlassMotion.keySpringSpec(animationIntensity),
        label = "key_bg",
    )

    val shiftActiveTint = if (key.action == KeyAction.Shift && shiftState != ShiftState.OFF) {
        Color(0xFF0F172A)
    } else {
        theme.text
    }

    val displayText = when (key.action) {
        is KeyAction.Text -> if (isShifted) key.shiftedLabel else key.label
        KeyAction.Space -> "space"
        KeyAction.Enter -> editorAction.label.lowercase()
        else -> key.label
    }

    val contentDesc = when (key.action) {
        KeyAction.Shift -> "Shift"
        KeyAction.Backspace -> "Backspace"
        KeyAction.Enter -> editorAction.label
        KeyAction.Space -> "Space"
        KeyAction.ToggleEmoji -> "Emoji"
        KeyAction.ToggleSymbols -> "Symbols"
        KeyAction.ToggleSymbolsMore -> "More symbols"
        KeyAction.ToggleAlpha -> "Letters"
        KeyAction.SwitchLanguage -> "Switch language"
        else -> displayText
    }

    val ledgeAlpha = (if (theme.isDark) 0.45f else 0.24f) * settings.shadowIntensity.coerceIn(0.1f, 1f)
    val ledgeColor = Color.Black.copy(alpha = ledgeAlpha)
    val fontWeight = FontWeight(settings.fontWeightValue.coerceIn(300, 700))
    val altPopupOffsetPx = remember(density) { with(density) { (-54).dp.roundToPx() } }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .onGloballyPositioned { keyCoordinates = it }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(key.id)
            .semantics { contentDescription = contentDesc }
            .pointerInput(key.id, key.action) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    currentOnPressFeedback()

                    val coords = keyCoordinates
                    if (currentSettings.showKeyPopups && key.action is KeyAction.Text && coords != null && coords.isAttached) {
                        val popupLabel = if (currentShiftState != ShiftState.OFF) key.shiftedLabel else key.label
                        currentOnKeyPopupChanged(KeyPopupPreview(key.id, popupLabel, coords))
                    }

                    var consumedByLongPress = false
                    val longPressJob = scope.launch {
                        delay(380L)
                        if (key.action == KeyAction.Backspace) {
                            consumedByLongPress = true
                            while (isPressed) {
                                currentOnKeyAction(KeyAction.Backspace)
                                delay(65L)
                            }
                        } else if (key.alternatives.isNotEmpty()) {
                            consumedByLongPress = true
                            currentOnKeyPopupChanged(null)
                            showAlternatives = true
                        } else if (key.action == KeyAction.Shift) {
                            consumedByLongPress = true
                            currentOnKeyAction(KeyAction.ToggleCapsLock)
                        }
                    }

                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val tracked = event.changes.firstOrNull { it.id == down.id }
                        if (tracked == null || !tracked.pressed) {
                            if (tracked?.isConsumed == true) cancelled = true
                            break
                        }
                    }

                    longPressJob.cancel()
                    isPressed = false
                    currentOnKeyPopupChanged(null)

                    if (!cancelled && !consumedByLongPress) {
                        currentOnKeyAction(key.action)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 1.4.dp)
                .drawBehind {
                    val r = cornerDp.dp.toPx()
                    drawRoundRect(
                        color = ledgeColor,
                        topLeft = Offset(0f, 1.4.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                }
                .clip(cornerShape)
                .background(animatedBg)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = if (theme.isDark) 0.12f else 0.55f),
                        0.38f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = if (theme.isDark) 0.08f else 0.02f),
                    )
                )
                .then(
                    if (settings.keyBorderThicknessDp > 0.05f) {
                        Modifier.border(
                            width = settings.keyBorderThicknessDp.dp,
                            color = if (isPressed && settings.softTypingFeedback) {
                                theme.accent.copy(alpha = 0.7f)
                            } else {
                                theme.border
                            },
                            shape = cornerShape,
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (key.action) {
                KeyAction.Backspace -> Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = null,
                    tint = theme.text,
                    modifier = Modifier.size(19.dp),
                )

                KeyAction.Shift, KeyAction.ToggleCapsLock -> Icon(
                    imageVector = if (shiftState == ShiftState.CAPS_LOCK) {
                        Icons.Rounded.KeyboardCapslock
                    } else {
                        Icons.Rounded.ArrowUpward
                    },
                    contentDescription = null,
                    tint = shiftActiveTint,
                    modifier = Modifier.size(20.dp),
                )

                KeyAction.ToggleEmoji -> Icon(
                    imageVector = Icons.Rounded.EmojiEmotions,
                    contentDescription = null,
                    tint = theme.text,
                    modifier = Modifier.size(19.dp),
                )

                KeyAction.SwitchLanguage -> Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = theme.text,
                    modifier = Modifier.size(19.dp),
                )

                KeyAction.Enter -> {
                    when (editorAction) {
                        EditorActionKind.SEARCH -> Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )

                        EditorActionKind.SEND -> Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )

                        EditorActionKind.DONE -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )

                        else -> Text(
                            text = displayText,
                            color = Color.White,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            maxLines = 1,
                        )
                    }
                }

                KeyAction.Space -> Text(
                    text = "space",
                    color = theme.text.copy(alpha = 0.78f),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    maxLines = 1,
                )

                else -> Text(
                    text = displayText,
                    color = theme.text,
                    fontFamily = fontFamily,
                    fontWeight = if (key.isSpecial) FontWeight.Medium else fontWeight,
                    fontSize = if (key.isSpecial) {
                        (settings.fontSizeSp - 5f).coerceIn(12f, 16f).sp
                    } else {
                        settings.fontSizeSp.sp
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        }

        // Non-focusable alternative character bar (safe inside InputMethodService without BadTokenException)
        if (showAlternatives && key.alternatives.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, altPopupOffsetPx),
                onDismissRequest = { showAlternatives = false },
                properties = PopupProperties(focusable = false, dismissOnClickOutside = true),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (theme.isDark) Color(0xF7242834) else Color(0xFCFFFFFF),
                    border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.75f)),
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        key.alternatives.forEach { alt ->
                            val outChar = if (isShifted && alt.length == 1) alt.uppercase() else alt
                            Box(
                                modifier = Modifier
                                    .size(width = 34.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(theme.keyBg.copy(alpha = 0.55f))
                                    .clickable {
                                        currentOnAlternativeSelected(outChar)
                                        showAlternatives = false
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = outChar,
                                    color = theme.text,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = settings.fontSizeSp.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
