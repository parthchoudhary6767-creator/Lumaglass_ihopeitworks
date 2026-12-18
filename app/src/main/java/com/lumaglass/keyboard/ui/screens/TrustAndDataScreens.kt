package com.lumaglass.keyboard.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.LumaTopBar
import com.lumaglass.keyboard.components.StatusPillBadge
import com.lumaglass.keyboard.theme.KeyboardSettings

@Composable
fun PrivacyScreen(
    onBack: () -> Unit,
    onResetAllSettings: () -> Unit,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Privacy & Security",
            subtitle = "Offline by architecture",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Privacy Guarantees", style = MaterialTheme.typography.titleLarge)
                    StatusPillBadge(label = "No Internet Permission", isPositive = true)
                }
                Spacer(Modifier.height(10.dp))
                PrivacyRow(
                    title = "What the Keyboard Processes",
                    body = "Keystrokes are sent solely to the active Android InputConnection of the app you are typing in. Password fields automatically suppress suggestions and clipboard previews.",
                )
                PrivacyRow(
                    title = "What It Stores Locally",
                    body = "Only your visual preferences (selected theme, custom colors, bundled/imported font, layout sliders, and your most recent 24 emojis) are stored locally in Android DataStore.",
                )
                PrivacyRow(
                    title = "Network & Telemetry",
                    body = "LumaGlass declares ZERO network permissions (no android.permission.INTERNET), zero analytics SDKs, zero ad libraries, and zero keylogging.",
                )
                PrivacyRow(
                    title = "Custom Themes & Assets",
                    body = "Custom themes, imported fonts, and background photos stay inside the app's private sandbox directory unless you explicitly export a JSON file.",
                )
            }

            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_privacy_reset_all"),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Reset All Settings & Custom Data")
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Everything?") },
            text = { Text("This clears all custom themes, imported fonts, background images, recent emojis, and restores factory defaults.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllSettings()
                        showResetDialog = false
                    },
                ) {
                    Text("Reset All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun PrivacyRow(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(2.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ImportExportScreen(
    settings: KeyboardSettings,
    exportJsonProvider: () -> String,
    onImportJson: (String) -> Boolean,
    onPostMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val currentExportJson = remember(settings) { exportJsonProvider() }
    var importText by remember { mutableStateOf("") }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(currentExportJson.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onPostMessage("Exported theme JSON file")
            }.onFailure {
                onPostMessage("Failed to save file: ${it.message}")
            }
        }
    }

    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader().readText()
                }.orEmpty()
            }.onSuccess { content ->
                importText = content
                onImportJson(content)
            }.onFailure {
                onPostMessage("Failed to read file: ${it.message}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Import & Export",
            subtitle = "Share or back up glass theme bundles",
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
                Text("Export Active Theme & Dimensions", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Active theme: ${settings.resolveActiveTheme().name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { saveFileLauncher.launch("lumaglass-theme.json") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_export_file"),
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Save JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(currentExportJson))
                            onPostMessage("Theme JSON copied to clipboard")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_copy_json"),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy JSON")
                    }
                }
            }

            GlassPanelCard {
                Text("Import Theme Bundle", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { openFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_import_file"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Pick .json Theme File")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Or paste LumaGlass theme JSON here") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_import_json"),
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (onImportJson(importText)) {
                            importText = ""
                        }
                    },
                    enabled = importText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_apply_pasted_json"),
                ) {
                    Text("Validate & Apply JSON Theme")
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "About LumaGlass",
            subtitle = "Native Kotlin & Jetpack Compose IME",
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
                Text("LumaGlass Keyboard", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} • Offline Glassmorphism IME",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Built from scratch in native Kotlin, Jetpack Compose, Material 3, Android InputMethodService, RenderEffect glass blur, and DataStore Preferences.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            GlassPanelCard {
                Text("Open-Source & Font Attributions", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "• 10 Bundled Fonts (Inter, Roboto, Poppins, Nunito, Montserrat, Lato, Open Sans, Manrope, Rubik, Space Grotesk): Licensed under the SIL Open Font License 1.1 / Apache 2.0 via Google Fonts.\n\n" +
                        "• AndroidX, Jetpack Compose, Material Icons & DataStore: Licensed under Apache License 2.0.\n\n" +
                        "• Architecture & IME best practices informed by official Android InputMethodService documentation and community open-source Android keyboards (HeliBoard architectural reference).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
