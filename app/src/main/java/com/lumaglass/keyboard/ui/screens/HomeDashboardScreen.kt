package com.lumaglass.keyboard.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.KeyboardTypePictureGrid
import com.lumaglass.keyboard.components.LiveKeyboardPreview
import com.lumaglass.keyboard.components.StatusPillBadge
import com.lumaglass.keyboard.fonts.BuiltInFont
import com.lumaglass.keyboard.ime.ImeSystemStatus
import com.lumaglass.keyboard.theme.CustomKeyboardProfile
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTypePreset

object AppRoutes {
    const val WELCOME = "welcome"
    const val DASHBOARD = "dashboard"
    const val ENABLE_KEYBOARD = "enable_keyboard"
    const val SET_DEFAULT = "set_default"
    const val KEYBOARD_TEST = "keyboard_test"
    const val THEMES = "themes"
    const val CUSTOMIZATION = "customization"
    const val FONTS = "fonts"
    const val EMOJI_SETTINGS = "emoji_settings"
    const val LAYOUT_SETTINGS = "layout_settings"
    const val TYPING_PREFS = "typing_prefs"
    const val ANIMATION_SETTINGS = "animation_settings"
    const val HAPTIC_SETTINGS = "haptic_settings"
    const val PRIVACY = "privacy"
    const val IMPORT_EXPORT = "import_export"
    const val ABOUT = "about"
}

@Composable
fun HomeDashboardScreen(
    settings: KeyboardSettings,
    imeStatus: ImeSystemStatus,
    onSelectTheme: (String) -> Unit,
    onApplyKeyboardTypePreset: (KeyboardTypePreset) -> Unit,
    onApplyCustomProfile: (CustomKeyboardProfile) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val activeTheme = settings.resolveActiveTheme()
    val fontDisplayName = if (settings.activeFontId == "custom") {
        "Custom Font"
    } else {
        BuiltInFont.fromId(settings.activeFontId).displayName
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Calm Editorial Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "LumaGlass",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${activeTheme.name} • $fontDisplayName • ${settings.backgroundMode.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPillBadge(
                    label = if (imeStatus.isDefault) "Active" else if (imeStatus.isEnabled) "Enabled" else "Off",
                    isPositive = imeStatus.isDefault,
                )
            }

            // Live Keyboard Preview + Quick Customize CTA
            GlassPanelCard {
                LiveKeyboardPreview(
                    settings = settings,
                    onOpenFullCustomizer = { onNavigate(AppRoutes.CUSTOMIZATION) },
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onNavigate(AppRoutes.CUSTOMIZATION) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dash_customize_btn"),
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Custom Keyboard & Photos")
                    }
                    OutlinedButton(
                        onClick = { onNavigate(AppRoutes.KEYBOARD_TEST) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dash_test_btn"),
                    ) {
                        Text("Test")
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    settings.allThemes().forEach { theme ->
                        val selected = theme.id == activeTheme.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 0.8.dp,
                                color = if (selected) theme.accent else Color(0xFF2D313B),
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectTheme(theme.id) }
                                .testTag("dash_theme_chip_${theme.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Brush.linearGradient(listOf(theme.bgStart, theme.bgEnd)))
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(theme.accent),
                                )
                                Text(
                                    text = theme.name,
                                    color = theme.text,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }

            // Saved Custom Keyboards Switcher (when saved)
            if (settings.customProfiles.isNotEmpty()) {
                GlassPanelCard {
                    Text(
                        text = "Your Saved Keyboards",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        settings.customProfiles.forEach { profile ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF14161A),
                                border = BorderStroke(0.8.dp, Color(0xFF2D313B)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onApplyCustomProfile(profile) },
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                    Text(
                                        text = profile.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${profile.keycapShape.title} • ${profile.backgroundMode.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Visual Keyboard Type Picture Picker right on Home
            GlassPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Keyboard Layout Style",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Pick by picture",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                KeyboardTypePictureGrid(
                    selectedPreset = settings.resolveKeyboardTypePreset(),
                    accentColor = activeTheme.accent,
                    onSelectPreset = onApplyKeyboardTypePreset,
                )
            }

            // Keyboard Activation Row (if needed or quick re-check)
            if (!imeStatus.isDefault) {
                GlassPanelCard {
                    Text(
                        text = "System Keyboard Status",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (imeStatus.isEnabled) {
                            "Enabled in Android Settings. Select LumaGlass as default to type in other apps."
                        } else {
                            "Enable LumaGlass in Android Input Method settings."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onNavigate(AppRoutes.ENABLE_KEYBOARD) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_enable_btn"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(if (imeStatus.isEnabled) "Enabled" else "Enable")
                        }
                        Button(
                            onClick = { onNavigate(AppRoutes.SET_DEFAULT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_default_btn"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Set Default")
                        }
                    }
                }
            }

            // Clean Grouped Settings Lists (iOS / Pixel Settings craft — no generic AI tile walls)
            SettingsSectionList(
                sectionTitle = "Appearance",
                rows = listOf(
                    DashboardRow("Custom Keyboard & Photos", "Type, key shape, photos, blur & colors", Icons.Rounded.Tune, AppRoutes.CUSTOMIZATION, "tile_customizer"),
                    DashboardRow("Themes", "10 presets + custom themes", Icons.Rounded.Palette, AppRoutes.THEMES, "tile_themes"),
                    DashboardRow("Fonts", "10 bundled fonts + .ttf import", Icons.Rounded.FontDownload, AppRoutes.FONTS, "tile_fonts"),
                    DashboardRow("Emoji", "Grid size, skin tone & history", Icons.Rounded.EmojiEmotions, AppRoutes.EMOJI_SETTINGS, "tile_emoji"),
                ),
                onNavigate = onNavigate,
            )

            SettingsSectionList(
                sectionTitle = "Typing & Feel",
                rows = listOf(
                    DashboardRow("Layout & Toolbar", "Number row, clipboard, one-handed", Icons.AutoMirrored.Rounded.ViewQuilt, AppRoutes.LAYOUT_SETTINGS, "tile_layout"),
                    DashboardRow("Typing", "Auto-capitalization, popups & period", Icons.Rounded.TextFields, AppRoutes.TYPING_PREFS, "tile_typing"),
                    DashboardRow("Motion", "Key press animation & reduced motion", Icons.Rounded.Animation, AppRoutes.ANIMATION_SETTINGS, "tile_animations"),
                    DashboardRow("Haptics & Sound", "Vibration strength & click audio", Icons.Rounded.Vibration, AppRoutes.HAPTIC_SETTINGS, "tile_haptics"),
                ),
                onNavigate = onNavigate,
            )

            SettingsSectionList(
                sectionTitle = "System & Data",
                rows = listOf(
                    DashboardRow("Test Keyboard", "Try real text fields & actions", Icons.Rounded.TouchApp, AppRoutes.KEYBOARD_TEST, "tile_test"),
                    DashboardRow("System Setup", "Enable or switch default keyboard", Icons.Rounded.Palette, AppRoutes.SET_DEFAULT, "tile_default_setup"),
                    DashboardRow("Backup & Share", "Export or import theme JSON", Icons.Rounded.ImportExport, AppRoutes.IMPORT_EXPORT, "tile_import_export"),
                    DashboardRow("Privacy", "Offline design & reset all data", Icons.Rounded.Security, AppRoutes.PRIVACY, "tile_privacy"),
                    DashboardRow("About", "Version & licenses", Icons.Rounded.Info, AppRoutes.ABOUT, "tile_about"),
                ),
                onNavigate = onNavigate,
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

private data class DashboardRow(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val testTag: String,
)

@Composable
private fun SettingsSectionList(
    sectionTitle: String,
    rows: List<DashboardRow>,
    onNavigate: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF191B20),
            border = BorderStroke(0.8.dp, Color(0xFF2D313B)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                rows.forEachIndexed { index, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(row.route) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag(row.testTag),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF23262E)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = row.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (index < rows.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 60.dp),
                            thickness = 0.6.dp,
                            color = Color(0xFF262A33),
                        )
                    }
                }
            }
        }
    }
}
