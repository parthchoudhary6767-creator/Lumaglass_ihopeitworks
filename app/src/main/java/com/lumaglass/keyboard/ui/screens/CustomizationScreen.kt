package com.lumaglass.keyboard.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.lumaglass.keyboard.components.BackgroundPictureGallery
import com.lumaglass.keyboard.components.ColorPickerDialog
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.GlassSliderRow
import com.lumaglass.keyboard.components.GlassToggleRow
import com.lumaglass.keyboard.components.KeyboardTypePictureGrid
import com.lumaglass.keyboard.components.KeycapShapePictureGrid
import com.lumaglass.keyboard.components.LiveKeyboardPreview
import com.lumaglass.keyboard.components.LumaTopBar
import com.lumaglass.keyboard.theme.CustomKeyboardProfile
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme
import com.lumaglass.keyboard.theme.KeyboardTypePreset
import com.lumaglass.keyboard.theme.KeycapShapeStyle
import kotlin.math.roundToInt

private enum class ColorSlot(val title: String) {
    BACKGROUND("Background Top"),
    BACKGROUND_END("Background Bottom"),
    KEY("Keycap Fill"),
    TEXT("Key Letters"),
    ACCENT("Accent Color"),
    BORDER("Key Border"),
    SUGGESTION("Suggestion Bar"),
    ENTER("Return / Enter Key"),
    SPECIAL("Shift & Backspace"),
}

@Composable
fun CustomizationScreen(
    settings: KeyboardSettings,
    sizeOnlyMode: Boolean = false,
    onBack: () -> Unit,
    onUpdateFloat: (String, Float) -> Unit,
    onUpdateBoolean: (String, Boolean) -> Unit,
    onUpdateString: (String, String) -> Unit,
    onUpdateThemeColor: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onApplyKeyboardTypePreset: (KeyboardTypePreset) -> Unit,
    onApplyKeycapShape: (KeycapShapeStyle) -> Unit,
    onPickBackgroundImage: (Uri) -> Unit,
    onSelectSavedBackground: (String) -> Unit,
    onDeleteSavedBackground: (String) -> Unit,
    onSaveCustomProfile: (String) -> Unit,
    onApplyCustomProfile: (CustomKeyboardProfile) -> Unit,
    onDeleteCustomProfile: (String) -> Unit,
) {
    val activeTheme = settings.resolveActiveTheme()
    val currentPreset = settings.resolveKeyboardTypePreset()
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingSlot by remember { mutableStateOf<ColorSlot?>(null) }
    var showSaveProfileDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickBackgroundImage(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = if (sizeOnlyMode) "Keyboard Size" else "Custom Keyboard",
            subtitle = if (sizeOnlyMode) {
                "Choose layout type, height & width anytime"
            } else {
                "Pick keyboard type, background photo & key style"
            },
            onBack = onBack,
            trailingAction = if (!sizeOnlyMode) {
                {
                    OutlinedButton(
                        onClick = {
                            newProfileName = "My Keyboard ${settings.customProfiles.size + 1}"
                            showSaveProfileDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("btn_save_custom_profile"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = "Save custom keyboard",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Save")
                    }
                }
            } else null,
        )

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            GlassPanelCard {
                LiveKeyboardPreview(
                    settings = settings,
                    showTypedPreviewLine = false,
                )
            }

            Spacer(Modifier.height(10.dp))

            if (!sizeOnlyMode) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF191B20),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = activeTheme.accent,
                            )
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.8.dp, Color(0xFF2D313B), RoundedCornerShape(12.dp)),
                ) {
                    listOf("Type & Size", "Backgrounds", "Colors").forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label) },
                            modifier = Modifier.testTag("customizer_tab_$idx"),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (sizeOnlyMode || selectedTab == 0) {
                    GlassPanelCard {
                        Text(
                            text = "Choose Keyboard Type",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Tap an illustration to switch layout instantly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        KeyboardTypePictureGrid(
                            selectedPreset = currentPreset,
                            accentColor = activeTheme.accent,
                            onSelectPreset = onApplyKeyboardTypePreset,
                        )
                    }

                    if (!sizeOnlyMode) {
                        GlassPanelCard {
                            Text(
                                text = "Keycap Shape",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(10.dp))
                            KeycapShapePictureGrid(
                                selectedShape = settings.keycapShapeStyle,
                                accentColor = activeTheme.accent,
                                onSelectShape = onApplyKeycapShape,
                            )
                        }
                    }

                    GlassPanelCard {
                        Text(
                            text = "Dimensions & Spacing",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        GlassSliderRow(
                            title = "Keyboard Height",
                            value = settings.keyboardHeightDp,
                            valueRange = 196f..340f,
                            valueLabel = "${settings.keyboardHeightDp.roundToInt()} dp",
                            testTag = "slider_kb_height",
                            onValueChange = { onUpdateFloat("keyboardHeightDp", it) },
                        )
                        GlassSliderRow(
                            title = "Keyboard Width",
                            value = settings.keyboardWidthPercent,
                            valueRange = 72f..100f,
                            valueLabel = "${settings.keyboardWidthPercent.roundToInt()}%",
                            testTag = "slider_kb_width",
                            onValueChange = { onUpdateFloat("keyboardWidthPercent", it) },
                        )
                        GlassSliderRow(
                            title = "Key Spacing",
                            value = settings.keySpacingDp,
                            valueRange = 2f..10f,
                            valueLabel = String.format("%.1f dp", settings.keySpacingDp),
                            testTag = "slider_key_spacing",
                            onValueChange = { onUpdateFloat("keySpacingDp", it) },
                        )
                        GlassSliderRow(
                            title = "Key Corner Radius",
                            value = settings.keyCornerRadiusDp,
                            valueRange = 3f..22f,
                            valueLabel = String.format("%.1f dp", settings.keyCornerRadiusDp),
                            testTag = "slider_key_radius",
                            onValueChange = { onUpdateFloat("keyCornerRadiusDp", it) },
                        )
                        GlassToggleRow(
                            title = "Compact Height",
                            subtitle = "Lowers keyboard height by 15%",
                            checked = settings.compactMode,
                            testTag = "customizer_compact_toggle",
                            onCheckedChange = { onUpdateBoolean("compactMode", it) },
                        )
                        GlassToggleRow(
                            title = "Floating Keyboard",
                            subtitle = "Detached rounded frame with side padding",
                            checked = settings.floatingMode,
                            testTag = "customizer_floating_toggle",
                            onCheckedChange = { onUpdateBoolean("floatingMode", it) },
                        )

                        if (!sizeOnlyMode) {
                            GlassSliderRow(
                                title = "Suggestion Strip Height",
                                value = settings.suggestionStripHeightDp,
                                valueRange = 34f..54f,
                                valueLabel = "${settings.suggestionStripHeightDp.roundToInt()} dp",
                                testTag = "slider_strip_height",
                                onValueChange = { onUpdateFloat("suggestionStripHeightDp", it) },
                            )
                            GlassSliderRow(
                                title = "Emoji Panel Height",
                                value = settings.emojiPanelHeightDp,
                                valueRange = 220f..360f,
                                valueLabel = "${settings.emojiPanelHeightDp.roundToInt()} dp",
                                testTag = "slider_emoji_height",
                                onValueChange = { onUpdateFloat("emojiPanelHeightDp", it) },
                            )
                        }
                    }

                    if (!sizeOnlyMode) {
                        GlassPanelCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Saved Custom Keyboards",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Save your favorite layout, photo & key combinations.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            if (settings.customProfiles.isEmpty()) {
                                Text(
                                    text = "No saved custom keyboards yet. Tap Save above to keep this setup.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    settings.customProfiles.forEach { profile ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF14161A),
                                            border = BorderStroke(0.8.dp, Color(0xFF2D313B)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onApplyCustomProfile(profile) }
                                                .testTag("profile_row_${profile.id}"),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = profile.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    Text(
                                                        text = "${profile.keycapShape.title} • ${profile.backgroundMode.label} • ${profile.keyboardHeightDp.roundToInt()}dp",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                                IconButton(onClick = { onDeleteCustomProfile(profile.id) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Delete custom keyboard",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedTab == 1) {
                    GlassPanelCard {
                        BackgroundPictureGallery(
                            settings = settings,
                            activeTheme = activeTheme,
                            onSelectMode = { mode -> onUpdateString("backgroundMode", mode.name) },
                            onAddPhotoClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onSelectSavedPhoto = onSelectSavedBackground,
                            onDeleteSavedPhoto = onDeleteSavedBackground,
                        )
                    }

                    GlassPanelCard {
                        Text(
                            text = "Photo & Glass Finish",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        GlassSliderRow(
                            title = "Background Dim Veil",
                            value = settings.backgroundDimOpacity,
                            valueRange = 0f..0.85f,
                            valueLabel = "${(settings.backgroundDimOpacity * 100).roundToInt()}%",
                            testTag = "slider_bg_dim",
                            onValueChange = { onUpdateFloat("backgroundDimOpacity", it) },
                        )
                        GlassSliderRow(
                            title = "Background Blur (Android 12+)",
                            value = settings.blurIntensity,
                            valueRange = 0f..32f,
                            valueLabel = "${settings.blurIntensity.roundToInt()} px",
                            testTag = "slider_blur",
                            onValueChange = { onUpdateFloat("blurIntensity", it) },
                        )
                        GlassSliderRow(
                            title = "Key Transparency",
                            value = settings.keyOpacity,
                            valueRange = 0.30f..1.0f,
                            valueLabel = "${(settings.keyOpacity * 100).roundToInt()}%",
                            testTag = "slider_key_opacity",
                            onValueChange = { onUpdateFloat("keyOpacity", it) },
                        )
                        GlassSliderRow(
                            title = "Key Bottom Lip Depth",
                            value = settings.shadowIntensity,
                            valueRange = 0f..1f,
                            valueLabel = "${(settings.shadowIntensity * 100).roundToInt()}%",
                            testTag = "slider_shadow",
                            onValueChange = { onUpdateFloat("shadowIntensity", it) },
                        )
                        GlassSliderRow(
                            title = "Key Border Thickness",
                            value = settings.keyBorderThicknessDp,
                            valueRange = 0f..2.5f,
                            valueLabel = String.format("%.1f dp", settings.keyBorderThicknessDp),
                            testTag = "slider_border",
                            onValueChange = { onUpdateFloat("keyBorderThicknessDp", it) },
                        )
                    }
                } else {
                    GlassPanelCard {
                        Text(
                            text = "Custom Palette",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Tap any color circle to customize it. Built-in themes save as a custom copy automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        ColorSlot.entries.forEach { slot ->
                            val color = when (slot) {
                                ColorSlot.BACKGROUND -> activeTheme.bgStart
                                ColorSlot.BACKGROUND_END -> activeTheme.bgEnd
                                ColorSlot.KEY -> activeTheme.keyBg
                                ColorSlot.TEXT -> activeTheme.text
                                ColorSlot.ACCENT -> activeTheme.accent
                                ColorSlot.BORDER -> activeTheme.border
                                ColorSlot.SUGGESTION -> activeTheme.suggestionBg
                                ColorSlot.ENTER -> activeTheme.enterBg
                                ColorSlot.SPECIAL -> activeTheme.specialBg
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { editingSlot = slot }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("color_slot_${slot.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = slot.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "Edit",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showSaveProfileDialog) {
        AlertDialog(
            onDismissRequest = { showSaveProfileDialog = false },
            title = { Text("Save Custom Keyboard") },
            text = {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    singleLine = true,
                    label = { Text("Keyboard Name") },
                    placeholder = { Text("e.g. Clean Minimal, Photo Dark") },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCustomProfile(newProfileName)
                        showSaveProfileDialog = false
                    },
                ) {
                    Text("Save Keyboard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveProfileDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    editingSlot?.let { slot ->
        val current = when (slot) {
            ColorSlot.BACKGROUND -> activeTheme.bgStart
            ColorSlot.BACKGROUND_END -> activeTheme.bgEnd
            ColorSlot.KEY -> activeTheme.keyBg
            ColorSlot.TEXT -> activeTheme.text
            ColorSlot.ACCENT -> activeTheme.accent
            ColorSlot.BORDER -> activeTheme.border
            ColorSlot.SUGGESTION -> activeTheme.suggestionBg
            ColorSlot.ENTER -> activeTheme.enterBg
            ColorSlot.SPECIAL -> activeTheme.specialBg
        }
        ColorPickerDialog(
            title = "Customize ${slot.title}",
            initialColor = current,
            onDismiss = { editingSlot = null },
            onConfirm = { newArgb ->
                onUpdateThemeColor { theme ->
                    when (slot) {
                        ColorSlot.BACKGROUND -> theme.copy(backgroundColor = newArgb)
                        ColorSlot.BACKGROUND_END -> theme.copy(backgroundGradientEnd = newArgb)
                        ColorSlot.KEY -> theme.copy(keyColor = newArgb)
                        ColorSlot.TEXT -> theme.copy(textColor = newArgb)
                        ColorSlot.ACCENT -> theme.copy(accentColor = newArgb)
                        ColorSlot.BORDER -> theme.copy(borderColor = newArgb)
                        ColorSlot.SUGGESTION -> theme.copy(suggestionStripColor = newArgb)
                        ColorSlot.ENTER -> theme.copy(enterKeyColor = newArgb)
                        ColorSlot.SPECIAL -> theme.copy(specialKeyColor = newArgb)
                    }
                }
                editingSlot = null
            },
        )
    }
}
