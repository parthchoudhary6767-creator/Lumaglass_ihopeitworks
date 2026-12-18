package com.lumaglass.keyboard.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.LiveKeyboardPreview
import com.lumaglass.keyboard.components.LumaTopBar
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.KeyboardTheme

@Composable
fun ThemesScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onSaveNewCustom: (KeyboardTheme) -> Unit,
    onRenameCustom: (String, String) -> Unit,
    onDuplicateTheme: (KeyboardTheme, String) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onResetThemes: () -> Unit,
    onOpenCustomizer: () -> Unit,
) {
    val activeTheme = settings.resolveActiveTheme()
    var renameTarget by remember { mutableStateOf<KeyboardTheme?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Glass Themes",
            subtitle = "10 curated presets + your custom themes",
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("themes_reset_btn"),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset themes")
                }
            },
        )

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassPanelCard(accentGlow = activeTheme.accent) {
                LiveKeyboardPreview(
                    settings = settings,
                    showTypedPreviewLine = false,
                    onOpenFullCustomizer = onOpenCustomizer,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            onSaveNewCustom(
                                activeTheme.copy(
                                    id = "custom_${System.currentTimeMillis()}",
                                    name = "${activeTheme.name} Remix",
                                    isBuiltIn = false,
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("themes_save_copy_btn"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Save as Custom")
                    }
                    OutlinedButton(
                        onClick = onOpenCustomizer,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Edit Colors")
                    }
                }
            }

            if (settings.customThemes.isNotEmpty()) {
                Text(
                    text = "Your Custom Themes",
                    style = MaterialTheme.typography.titleLarge,
                )
                settings.customThemes.forEach { theme ->
                    ThemeCardRow(
                        theme = theme,
                        isSelected = theme.id == activeTheme.id,
                        onSelect = { onSelectTheme(theme.id) },
                        onDuplicate = { onDuplicateTheme(theme, "${theme.name} Copy") },
                        onRename = {
                            renameTarget = theme
                            renameInput = theme.name
                        },
                        onDelete = { onDeleteCustom(theme.id) },
                    )
                }
            }

            Text(
                text = "Built-in Glass Presets (10)",
                style = MaterialTheme.typography.titleLarge,
            )
            settings.allThemes().filter { it.isBuiltIn }.forEach { theme ->
                ThemeCardRow(
                    theme = theme,
                    isSelected = theme.id == activeTheme.id,
                    onSelect = { onSelectTheme(theme.id) },
                    onDuplicate = { onDuplicateTheme(theme, "${theme.name} Custom") },
                    onRename = null,
                    onDelete = null,
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Theme") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true,
                    label = { Text("Theme Name") },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameCustom(target.id, renameInput)
                        renameTarget = null
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Themes?") },
            text = { Text("This removes custom themes and switches back to Dark Glass.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetThemes()
                        showResetConfirm = false
                    },
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ThemeCardRow(
    theme: KeyboardTheme,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDuplicate: () -> Unit,
    onRename: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) theme.accent else Color.White.copy(alpha = 0.14f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("theme_card_${theme.id}"),
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(theme.bgStart, theme.bgEnd)))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Swatch preview
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SwatchDot(theme.keyBg, theme.border)
                SwatchDot(theme.accent, theme.border)
                SwatchDot(theme.enterBg, theme.border)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.text,
                )
                Text(
                    text = if (theme.isDark) "Dark Glass" else "Light Frost",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.text.copy(alpha = 0.72f),
                )
            }
            IconButton(onClick = onDuplicate) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Duplicate theme",
                    tint = theme.text,
                )
            }
            if (onRename != null) {
                IconButton(onClick = onRename) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Rename theme",
                        tint = theme.text,
                    )
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete theme",
                        tint = theme.text,
                    )
                }
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(theme.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SwatchDot(fill: Color, border: Color) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(fill)
            .border(1.dp, border, CircleShape),
    )
}
