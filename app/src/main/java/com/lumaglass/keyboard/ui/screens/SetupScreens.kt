package com.lumaglass.keyboard.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lumaglass.keyboard.components.GlassPanelCard
import com.lumaglass.keyboard.components.LiveKeyboardPreview
import com.lumaglass.keyboard.components.LumaTopBar
import com.lumaglass.keyboard.components.StatusPillBadge
import com.lumaglass.keyboard.ime.ImeStatusHelper
import com.lumaglass.keyboard.ime.ImeSystemStatus
import com.lumaglass.keyboard.theme.KeyboardSettings

@Composable
fun WelcomeScreen(
    settings: KeyboardSettings,
    imeStatus: ImeSystemStatus,
    onContinueToDashboard: () -> Unit,
    onOpenSizeCustomization: () -> Unit,
    onRefreshStatus: () -> Unit,
) {
    val context = LocalContext.current
    val isReady = imeStatus.isEnabled && imeStatus.isDefault

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF191B20),
                border = BorderStroke(0.8.dp, Color(0xFF2D313B)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    StatusPillBadge(
                        label = if (isReady) "Default Keyboard Active" else "Default Keyboard Required",
                        isPositive = isReady,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "LumaGlass Keyboard",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Enable and select LumaGlass as your default keyboard to enter the full app. You can still adjust keyboard size right now.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Live preview & anytime Keyboard Size Customization
            GlassPanelCard {
                LiveKeyboardPreview(
                    settings = settings,
                    showTypedPreviewLine = false,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenSizeCustomization,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("welcome_size_custom_btn"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.AspectRatio, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Keyboard Size Customization")
                }
            }

            // Mandatory Default Keyboard Permission / Activation Steps
            GlassPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Required Keyboard Setup",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Icon(
                        imageVector = if (isReady) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (isReady) Color(0xFF6EE7B7) else MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Android requires your explicit permission in system settings to enable and select LumaGlass as the default keyboard. Zero extra data or permissions are requested.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))

                // Step 1: Enable
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "1. Enable in Input Method Settings",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPillBadge(
                        label = if (imeStatus.isEnabled) "Done" else "Required",
                        isPositive = imeStatus.isEnabled,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        ImeStatusHelper.openInputMethodSettings(context)
                        onRefreshStatus()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("gate_enable_btn"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (imeStatus.isEnabled) "Enabled in Settings ✓" else "Enable LumaGlass Keyboard")
                }

                Spacer(Modifier.height(14.dp))

                // Step 2: Set as Default
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "2. Set as Default Keyboard",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPillBadge(
                        label = if (imeStatus.isDefault) "Active" else "Required",
                        isPositive = imeStatus.isDefault,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        ImeStatusHelper.showInputMethodPicker(context)
                        onRefreshStatus()
                    },
                    enabled = imeStatus.isEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("gate_default_btn"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Keyboard, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (imeStatus.isDefault) "Selected as Default ✓" else "Select Default Keyboard")
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRefreshStatus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("gate_refresh_btn"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Check Activation Status")
                }
            }

            Button(
                onClick = onContinueToDashboard,
                enabled = isReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("welcome_primary_btn"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = if (isReady) "Enter LumaGlass Studio" else "Set as Default Keyboard to Continue",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun EnableKeyboardScreen(
    imeStatus: ImeSystemStatus,
    onBack: () -> Unit,
    onContinueToDefaultPicker: () -> Unit,
    onRefreshStatus: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Enable Keyboard",
            subtitle = "Step 1 of 2 — System Input Method",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "System Registration",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    StatusPillBadge(
                        label = if (imeStatus.isEnabled) "Enabled" else "Action Needed",
                        isPositive = imeStatus.isEnabled,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Android requires users to explicitly enable third-party keyboards in system settings. LumaGlass never bypasses this security check.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                StepRow(1, "Tap \"Enable Keyboard\" below to open Android Input Method Settings.")
                StepRow(2, "Toggle \"LumaGlass Keyboard\" ON and confirm the system prompt.")
                StepRow(3, "Return to this app — status updates automatically.")
            }

            Button(
                onClick = {
                    ImeStatusHelper.openInputMethodSettings(context)
                    onRefreshStatus()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_open_ime_settings"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Enable Keyboard in Android Settings")
            }

            OutlinedButton(
                onClick = onContinueToDefaultPicker,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_next_set_default"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (imeStatus.isEnabled) "Next: Select Default Keyboard" else "Continue to Picker")
            }
        }
    }
}

@Composable
fun SetDefaultKeyboardScreen(
    imeStatus: ImeSystemStatus,
    onBack: () -> Unit,
    onGoToTestKeyboard: () -> Unit,
    onRefreshStatus: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Default Keyboard",
            subtitle = "Step 2 of 2 — Choose Active IME",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Active Input Method",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    StatusPillBadge(
                        label = if (imeStatus.isDefault) "Active Default" else "Not Default",
                        isPositive = imeStatus.isDefault,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Open Android's keyboard switcher dialog and choose LumaGlass Keyboard so it opens whenever you tap a text field across your apps.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!imeStatus.isEnabled) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Tip: LumaGlass must be enabled in Step 1 before it appears inside the system picker.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Button(
                onClick = {
                    ImeStatusHelper.showInputMethodPicker(context)
                    onRefreshStatus()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_show_ime_picker"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Keyboard, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Select Default Keyboard")
            }

            OutlinedButton(
                onClick = onRefreshStatus,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_refresh_ime_status"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Refresh Status")
            }

            Button(
                onClick = onGoToTestKeyboard,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_go_test_screen"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.TouchApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Keyboard Test Arena")
            }
        }
    }
}

@Composable
fun KeyboardTestScreen(
    imeStatus: ImeSystemStatus,
    onBack: () -> Unit,
    onOpenPicker: () -> Unit,
) {
    val context = LocalContext.current
    var standardText by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    var chatText by remember { mutableStateOf("") }
    var passwordText by remember { mutableStateOf("") }
    var lastActionEvent by remember { mutableStateOf("Tap any field below to type with LumaGlass") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumaTopBar(
            title = "Keyboard Test",
            subtitle = "Verify real IME input, actions, and privacy",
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (imeStatus.isDefault) "LumaGlass is Active" else "Switch to LumaGlass",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = lastActionEvent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            ImeStatusHelper.showInputMethodPicker(context)
                            onOpenPicker()
                        },
                        modifier = Modifier.testTag("test_switch_ime_btn"),
                    ) {
                        Text("Picker")
                    }
                }
            }

            GlassPanelCard {
                Text("1. Standard & Auto-Capitalization Field", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = standardText,
                    onValueChange = { standardText = it },
                    placeholder = { Text("Try typing sentences, long-press accents, emojis...") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { lastActionEvent = "IME Action triggered: Next" }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_field_standard"),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Length: ${standardText.length} chars",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            GlassPanelCard {
                Text("2. Search Action Field", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Enter key shows Search icon") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        lastActionEvent = "IME Action triggered: Search (\"$searchText\")"
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_field_search"),
                )
            }

            GlassPanelCard {
                Text("3. Chat Send Field", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = chatText,
                    onValueChange = { chatText = it },
                    singleLine = true,
                    trailingIcon = { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null) },
                    placeholder = { Text("Enter key shows Send action") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        lastActionEvent = "IME Action triggered: Send (\"$chatText\")"
                        chatText = ""
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_field_send"),
                )
            }

            GlassPanelCard {
                Text("4. Private Password Field", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Notice that LumaGlass automatically hides suggestions & clipboard preview here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = passwordText,
                    onValueChange = { passwordText = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    placeholder = { Text("Password test field") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        lastActionEvent = "IME Action triggered: Done (password length ${passwordText.length})"
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_field_password"),
                )
            }
        }
    }
}

@Composable
private fun StepRow(number: Int, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
