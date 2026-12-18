package com.lumaglass.keyboard.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.GlassSliderRow
import com.lumaglass.keyboard.components.LumaTopBar
import com.lumaglass.keyboard.fonts.BuiltInFont
import com.lumaglass.keyboard.fonts.FontImportManager
import com.lumaglass.keyboard.theme.KeyboardSettings
import kotlin.math.roundToInt

@Composable
fun FontSelectionScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onSelectFont: (String) -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateFontWeight: (Int) -> Unit,
    onImportFont: (Uri) -> Unit,
    onResetFont: () -> Unit,
) {
    var sampleText by remember { mutableStateOf("Quick frosted glass keys • 1234567890") }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImportFont(uri)
        }
    }

    val activeFontFamily = remember(settings.activeFontId, settings.customFontPath) {
        FontImportManager.resolveFontFamily(settings.activeFontId, settings.customFontPath)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Typography & Fonts",
            subtitle = "10 bundled Google Fonts + custom .ttf",
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = onResetFont,
                    modifier = Modifier.testTag("font_reset_btn"),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset font")
                }
            },
        )

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Honest technical disclosure
            GlassPanelCard {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Keyboard fonts customize keycaps, the suggestion strip, and LumaGlass Studio UI. Android recipient apps render inserted text using their own app typography.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Live Font Specimen & Weight/Size Controls
            GlassPanelCard {
                Text("Live Specimen", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = sampleText,
                    fontFamily = activeFontFamily,
                    fontSize = settings.fontSizeSp.sp,
                    fontWeight = FontWeight(settings.fontWeightValue),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
                OutlinedTextField(
                    value = sampleText,
                    onValueChange = { sampleText = it },
                    label = { Text("Sample text") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("font_sample_input"),
                )
                Spacer(Modifier.height(8.dp))
                GlassSliderRow(
                    title = "Key Legend Size",
                    value = settings.fontSizeSp,
                    valueRange = 13f..23f,
                    valueLabel = "${settings.fontSizeSp.roundToInt()} sp",
                    testTag = "slider_font_size",
                    onValueChange = onUpdateFontSize,
                )
                Text(
                    text = "Font Weight",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        400 to "Regular",
                        500 to "Medium",
                        600 to "SemiBold",
                        700 to "Bold",
                    ).forEach { (w, label) ->
                        FilterChip(
                            selected = settings.fontWeightValue == w,
                            onClick = { onUpdateFontWeight(w) },
                            label = { Text(label) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_import_font"),
                ) {
                    Icon(Icons.Rounded.FileOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Import Custom .ttf / .otf Font")
                }
            }

            if (settings.activeFontId == "custom" && !settings.customFontPath.isNullOrBlank()) {
                GlassPanelCard {
                    Text(
                        text = "Active Imported Custom Font",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Loaded from private app storage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = "10 Bundled Font Styles",
                style = MaterialTheme.typography.titleLarge,
            )

            BuiltInFont.entries.forEach { font ->
                val selected = settings.activeFontId == font.id
                val family = remember(font.id) { font.toFontFamily() }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                    },
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.12f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectFont(font.id) }
                        .testTag("font_card_${font.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = font.displayName,
                                fontFamily = family,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${font.category} • ${font.sampleNote}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Aa Bb Cc • Q W E R T Y • 1 2 3",
                                fontFamily = family,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected font",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
