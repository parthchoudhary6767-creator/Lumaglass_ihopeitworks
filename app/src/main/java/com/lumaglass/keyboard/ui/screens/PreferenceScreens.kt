package com.lumaglass.keyboard.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MicNone
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumaglass.keyboard.animation.LumaGlassMotion
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.GlassSliderRow
import com.lumaglass.keyboard.components.GlassToggleRow
import com.lumaglass.keyboard.components.LumaTopBar
import com.lumaglass.keyboard.emoji.SkinTone
import com.lumaglass.keyboard.theme.KeyboardLanguage
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.OneHandedMode
import kotlin.math.roundToInt

@Composable
fun EmojiSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateFloat: (String, Float) -> Unit,
    onUpdateString: (String, String) -> Unit,
    onClearHistory: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Emoji Settings",
            subtitle = "Unicode categories, skin tones & sizing",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassPanelCard {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "LumaGlass inserts standard Unicode emoji. Recipient apps render emojis using their own system or app emoji font.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            GlassPanelCard {
                GlassSliderRow(
                    title = "Emoji Grid Icon Size",
                    value = settings.emojiSizeSp,
                    valueRange = 20f..34f,
                    valueLabel = "${settings.emojiSizeSp.roundToInt()} sp",
                    testTag = "slider_emoji_size",
                    onValueChange = { onUpdateFloat("emojiSizeSp", it) },
                )
                GlassSliderRow(
                    title = "Emoji Panel Height",
                    value = settings.emojiPanelHeightDp,
                    valueRange = 220f..360f,
                    valueLabel = "${settings.emojiPanelHeightDp.roundToInt()} dp",
                    testTag = "slider_emoji_panel_h",
                    onValueChange = { onUpdateFloat("emojiPanelHeightDp", it) },
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Preview: 😀  ✨  🔥  ❤️  🚀",
                    fontSize = settings.emojiSizeSp.sp,
                )
            }

            GlassPanelCard {
                Text("Default Skin Tone", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SkinTone.entries.forEach { tone ->
                        val selected = settings.emojiSkinTone == tone.modifier
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onUpdateString("emojiSkinTone", tone.modifier) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(tone.preview, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onClearHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_clear_emoji_history"),
            ) {
                Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Clear Recent Emoji History")
            }
        }
    }
}

@Composable
fun LayoutSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateBoolean: (String, Boolean) -> Unit,
    onUpdateString: (String, String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Layout Settings",
            subtitle = "Rows, toolbar shortcuts & ergonomics",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassPanelCard {
                GlassToggleRow(
                    title = "Dedicated Number Row",
                    subtitle = "Display 1–0 above the QWERTY row",
                    checked = settings.showNumberRow,
                    icon = Icons.Rounded.Numbers,
                    testTag = "toggle_number_row",
                    onCheckedChange = { onUpdateBoolean("showNumberRow", it) },
                )
                GlassToggleRow(
                    title = "Suggestion & Toolbar Strip",
                    subtitle = "Offline word completions & quick action buttons",
                    checked = settings.showSuggestionStrip,
                    icon = Icons.Rounded.AutoAwesome,
                    testTag = "toggle_suggestion_strip",
                    onCheckedChange = { onUpdateBoolean("showSuggestionStrip", it) },
                )
                GlassToggleRow(
                    title = "Emoji Button",
                    subtitle = "Show quick Emoji toggle on keyboard & toolbar",
                    checked = settings.showEmojiButton,
                    icon = Icons.Rounded.EmojiEmotions,
                    testTag = "toggle_emoji_btn",
                    onCheckedChange = { onUpdateBoolean("showEmojiButton", it) },
                )
                GlassToggleRow(
                    title = "Clipboard Quick Button",
                    subtitle = "On-demand clip preview (disabled in passwords)",
                    checked = settings.showClipboardButton,
                    icon = Icons.Rounded.ContentPaste,
                    testTag = "toggle_clipboard_btn",
                    onCheckedChange = { onUpdateBoolean("showClipboardButton", it) },
                )
                GlassToggleRow(
                    title = "Settings Shortcut",
                    subtitle = "Open LumaGlass Studio directly from the toolbar",
                    checked = settings.showSettingsShortcut,
                    icon = Icons.Rounded.Settings,
                    testTag = "toggle_settings_shortcut",
                    onCheckedChange = { onUpdateBoolean("showSettingsShortcut", it) },
                )
                GlassToggleRow(
                    title = "Optional Mic Icon Shortcut",
                    subtitle = "Display icon only — never records audio",
                    checked = settings.showMicrophoneShortcut,
                    icon = Icons.Rounded.MicNone,
                    testTag = "toggle_mic_shortcut",
                    onCheckedChange = { onUpdateBoolean("showMicrophoneShortcut", it) },
                )
            }

            GlassPanelCard {
                Text("One-Handed & Floating Modes", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OneHandedMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.oneHandedMode == mode,
                            onClick = { onUpdateString("oneHandedMode", mode.name) },
                            label = { Text(mode.label) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                GlassToggleRow(
                    title = "Floating Keyboard Deck",
                    subtitle = "Rounded floating glass shell with margin padding",
                    checked = settings.floatingMode,
                    testTag = "toggle_floating_mode",
                    onCheckedChange = { onUpdateBoolean("floatingMode", it) },
                )
                GlassToggleRow(
                    title = "Compact Height Mode",
                    subtitle = "Reduces vertical height by 15% for more screen space",
                    checked = settings.compactMode,
                    testTag = "toggle_compact_mode",
                    onCheckedChange = { onUpdateBoolean("compactMode", it) },
                )
            }

            GlassPanelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Keyboard Locale Variant", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyboardLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = settings.activeLanguage == lang,
                            onClick = { onUpdateString("activeLanguage", lang.name) },
                            label = { Text(lang.label) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TypingPreferencesScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateBoolean: (String, Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Typing Preferences",
            subtitle = "Auto-capitalization, popups & soft feedback",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassPanelCard {
                GlassToggleRow(
                    title = "Soft Typing Feedback",
                    subtitle = "Smooth scale-down, soft accent glow, and spring release on key taps",
                    checked = settings.softTypingFeedback,
                    icon = Icons.Rounded.AutoAwesome,
                    testTag = "toggle_soft_typing",
                    onCheckedChange = { onUpdateBoolean("softTypingFeedback", it) },
                )
                GlassToggleRow(
                    title = "Auto-Capitalization",
                    subtitle = "Automatically capitalize the first letter of new sentences",
                    checked = settings.autoCapitalization,
                    testTag = "toggle_auto_caps",
                    onCheckedChange = { onUpdateBoolean("autoCapitalization", it) },
                )
                GlassToggleRow(
                    title = "Double-Space Period",
                    subtitle = "Tap spacebar twice quickly to insert a period and space",
                    checked = settings.doubleSpacePeriod,
                    testTag = "toggle_double_space",
                    onCheckedChange = { onUpdateBoolean("doubleSpacePeriod", it) },
                )
                GlassToggleRow(
                    title = "Key Press Popups",
                    subtitle = "Show floating magnified character bubble above pressed keys",
                    checked = settings.showKeyPopups,
                    testTag = "toggle_key_popups",
                    onCheckedChange = { onUpdateBoolean("showKeyPopups", it) },
                )
            }
        }
    }
}

@Composable
fun AnimationSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateFloat: (String, Float) -> Unit,
    onUpdateBoolean: (String, Boolean) -> Unit,
) {
    var pulse by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pulse) 0.90f else 1f,
        animationSpec = LumaGlassMotion.keySpringSpec(settings.animationIntensity),
        label = "anim_demo_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Animation Settings",
            subtitle = "Spring motion & accessibility compliance",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassPanelCard {
                GlassToggleRow(
                    title = "Soft Typing Feedback",
                    subtitle = "Enable fluid key highlight & spring press feedback",
                    checked = settings.softTypingFeedback,
                    testTag = "anim_soft_typing",
                    onCheckedChange = { onUpdateBoolean("softTypingFeedback", it) },
                )
                GlassToggleRow(
                    title = "Respect System Reduced Motion",
                    subtitle = "Honor Android Animator Duration Scale accessibility settings",
                    checked = settings.respectReducedMotion,
                    testTag = "anim_reduced_motion",
                    onCheckedChange = { onUpdateBoolean("respectReducedMotion", it) },
                )
                GlassSliderRow(
                    title = "Animation Intensity",
                    value = settings.animationIntensity,
                    valueRange = 0f..1f,
                    valueLabel = "${(settings.animationIntensity * 100).roundToInt()}%",
                    testTag = "slider_anim_intensity",
                    onValueChange = { onUpdateFloat("animationIntensity", it) },
                )
            }

            GlassPanelCard {
                Text("Spring Response Sandbox", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                        .clickable { pulse = !pulse },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Tap to Test Spring Physics",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
fun HapticSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateFloat: (String, Float) -> Unit,
    onUpdateBoolean: (String, Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Haptics & Sound",
            subtitle = "Tactile vibration strength & audio clicks",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassPanelCard {
                GlassToggleRow(
                    title = "Key Press Vibration",
                    subtitle = "Subtle tactile pulse when tapping keys",
                    checked = settings.hapticEnabled,
                    icon = Icons.Rounded.Vibration,
                    testTag = "toggle_haptic",
                    onCheckedChange = { onUpdateBoolean("hapticEnabled", it) },
                )
                GlassSliderRow(
                    title = "Vibration Intensity",
                    value = settings.vibrationIntensity,
                    valueRange = 0.1f..1f,
                    valueLabel = "${(settings.vibrationIntensity * 100).roundToInt()}%",
                    testTag = "slider_vibration",
                    onValueChange = { onUpdateFloat("vibrationIntensity", it) },
                )
                GlassToggleRow(
                    title = "Key Click Sound",
                    subtitle = "Play subtle Android system keypress sound",
                    checked = settings.soundEnabled,
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    testTag = "toggle_sound",
                    onCheckedChange = { onUpdateBoolean("soundEnabled", it) },
                )
            }

            Button(
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_test_haptic"),
            ) {
                Icon(Icons.Rounded.TouchApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Test Tactile Pulse")
            }
        }
    }
}
