package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.DeviceControlHelper
import com.example.core.NuetronLanguages
import com.example.data.UserProfile
import com.example.service.NuetronAccessibilityService
import com.example.service.NuetronFloatingCoreService
import com.example.ui.theme.NuetronCrimson
import com.example.ui.theme.NuetronDeepSlate
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronEmerald
import com.example.ui.theme.NuetronGlassCard
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMutedSilver
import com.example.ui.theme.NuetronSilver

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    onBack: () -> Unit,
    onUpdateLanguage: (String, Boolean) -> Unit,
    onUpdateVoice: (String, Boolean) -> Unit,
    onRequestDialConfirmation: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val selectedLangCode = profile?.preferredLanguageCode ?: "en"
    val autoDetect = profile?.autoDetectLanguage ?: true
    val voiceGender = profile?.voiceGender ?: "FEMALE"
    val wakePhraseEnabled = profile?.wakePhraseEnabled ?: false

    var overlayPermitted by remember { mutableStateOf(DeviceControlHelper.canDrawOverlays(context)) }
    var systemBubbleRunning by remember { mutableStateOf(NuetronFloatingCoreService.isRunning) }
    var dialInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = NuetronSilver
                )
            }
            Text(
                text = "NUETRON SETTINGS",
                style = MaterialTheme.typography.headlineMedium,
                color = NuetronSilver
            )
        }

        // Voice & Wake Phrase Settings
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = NuetronIcyCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voice & Wake Phrase", style = MaterialTheme.typography.titleMedium, color = NuetronSilver)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("In-App \"Hey NUETRON\" Wake Handling", color = NuetronSilver)
                    Switch(
                        checked = wakePhraseEnabled,
                        onCheckedChange = { onUpdateVoice(voiceGender, it) },
                        modifier = Modifier.testTag("wake_phrase_switch")
                    )
                }

                Text("Preferred Voice Profile (where supported by device TTS):", color = NuetronMutedSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onUpdateVoice("FEMALE", wakePhraseEnabled) }
                    ) {
                        RadioButton(
                            selected = voiceGender == "FEMALE",
                            onClick = { onUpdateVoice("FEMALE", wakePhraseEnabled) }
                        )
                        Text("Female", color = NuetronSilver)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onUpdateVoice("MALE", wakePhraseEnabled) }
                    ) {
                        RadioButton(
                            selected = voiceGender == "MALE",
                            onClick = { onUpdateVoice("MALE", wakePhraseEnabled) }
                        )
                        Text("Male", color = NuetronSilver)
                    }
                }
            }
        }

        // System Floating Neural Core & Accessibility Permissions
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Layers, contentDescription = null, tint = NuetronIcyCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("System Overlay & Accessibility", style = MaterialTheme.typography.titleMedium, color = NuetronSilver)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("System-Wide Floating Neural Core", color = NuetronSilver)
                        Text(
                            text = if (overlayPermitted) "Overlay permission granted" else "Overlay permission required",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (overlayPermitted) NuetronEmerald else NuetronMutedSilver
                        )
                    }
                    OutlinedButton(onClick = {
                        DeviceControlHelper.openOverlayPermissionSettings(context)
                        overlayPermitted = DeviceControlHelper.canDrawOverlays(context)
                    }) {
                        Text("Permission", color = NuetronIcyCyan)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable System Overlay Bubble", color = NuetronSilver)
                    Switch(
                        checked = systemBubbleRunning,
                        onCheckedChange = { enable ->
                            overlayPermitted = DeviceControlHelper.canDrawOverlays(context)
                            if (enable) {
                                if (NuetronFloatingCoreService.startIfPermitted(context)) {
                                    systemBubbleRunning = true
                                    onFeedback("System Floating Neural Core enabled.")
                                } else {
                                    DeviceControlHelper.openOverlayPermissionSettings(context)
                                    onFeedback("Grant Display Over Other Apps permission first.")
                                }
                            } else {
                                NuetronFloatingCoreService.stop(context)
                                systemBubbleRunning = false
                                onFeedback("System Floating Neural Core stopped.")
                            }
                        },
                        modifier = Modifier.testTag("system_overlay_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = NuetronIcyCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Voice Scroll Accessibility", color = NuetronSilver)
                        }
                        Text(
                            text = if (NuetronAccessibilityService.isEnabled()) "Active" else "Disabled",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (NuetronAccessibilityService.isEnabled()) NuetronEmerald else NuetronMutedSilver
                        )
                    }
                    OutlinedButton(onClick = { DeviceControlHelper.openAccessibilitySettings(context) }) {
                        Text("Configure", color = NuetronIcyCyan)
                    }
                }
            }
        }

        // Android System Shortcuts & Confirmed Dialer
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Android Device Controls", style = MaterialTheme.typography.titleMedium, color = NuetronSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { DeviceControlHelper.openSystemSettings(context, "wifi") }) {
                        Text("Wi-Fi")
                    }
                    OutlinedButton(onClick = { DeviceControlHelper.openSystemSettings(context, "bluetooth") }) {
                        Text("Bluetooth")
                    }
                    OutlinedButton(onClick = { DeviceControlHelper.openSystemSettings(context, "general") }) {
                        Text("Settings")
                    }
                }
                OutlinedTextField(
                    value = dialInput,
                    onValueChange = { dialInput = it },
                    label = { Text("Phone number (opens dialer after confirmation)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (dialInput.isNotBlank()) onRequestDialConfirmation(dialInput)
                    },
                    enabled = dialInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NuetronElectricBlue)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call with Confirmation")
                }
            }
        }

        // All 17 Indian Languages + Uttara Kannada + English
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = NuetronIcyCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Languages (${NuetronLanguages.all.size} Supported)",
                        style = MaterialTheme.typography.titleMedium,
                        color = NuetronSilver
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto-Detect & Mixed Language", color = NuetronSilver)
                    Switch(
                        checked = autoDetect,
                        onCheckedChange = { onUpdateLanguage(selectedLangCode, it) }
                    )
                }

                NuetronLanguages.all.forEach { lang ->
                    val isSelected = lang.code.equals(selectedLangCode, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF1A2D5A) else NuetronDeepSlate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUpdateLanguage(lang.code, autoDetect) }
                            .testTag("lang_option_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) NuetronIcyCyan else NuetronSilver
                                )
                                Text(
                                    text = lang.englishName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NuetronMutedSilver
                                )
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { onUpdateLanguage(lang.code, autoDetect) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    userEmail: String,
    userId: String,
    onBack: () -> Unit,
    onUpdateCompliance: (Boolean, Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountAndData: () -> Unit
) {
    BackHandler { onBack() }

    var ageConfirmed by remember(profile?.ageConfirmed) { mutableStateOf(profile?.ageConfirmed ?: true) }
    var guardianConsent by remember(profile?.guardianConsentConfirmed) {
        mutableStateOf(profile?.guardianConsentConfirmed ?: false)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account & Data?") },
            text = {
                Text("This permanently deletes your NUETRON profile, chat history, reminders, paper trades, and transaction records from Firestore, and removes your Firebase session.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountAndData()
                    }
                ) {
                    Text("Delete Everything", color = NuetronCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("profile_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = NuetronSilver
                )
            }
            Text(
                text = "ACCOUNT & SECURITY",
                style = MaterialTheme.typography.headlineMedium,
                color = NuetronSilver
            )
        }

        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = profile?.displayName ?: "NUETRON Explorer",
                    style = MaterialTheme.typography.titleLarge,
                    color = NuetronSilver
                )
                Text(
                    text = userEmail.ifBlank { "Google Account Connected" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronIcyCyan
                )
                Text(
                    text = "UID: $userId",
                    style = MaterialTheme.typography.labelSmall,
                    color = NuetronMutedSilver
                )
            }
        }

        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Age & Guardian Compliance",
                    style = MaterialTheme.typography.titleMedium,
                    color = NuetronSilver
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = ageConfirmed,
                        onCheckedChange = {
                            ageConfirmed = it
                            onUpdateCompliance(it, guardianConsent)
                        }
                    )
                    Text("I confirm I meet minimum eligible age requirements.", color = NuetronSilver)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = guardianConsent,
                        onCheckedChange = {
                            guardianConsent = it
                            onUpdateCompliance(ageConfirmed, it)
                        }
                    )
                    Text("Verifiable parent/guardian consent confirmed (if under 18).", color = NuetronSilver)
                }
            }
        }

        Button(
            onClick = onSignOut,
            colors = ButtonDefaults.buttonColors(containerColor = NuetronElectricBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out")
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("delete_account_button")
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = NuetronCrimson)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete Account & Cloud Data", color = NuetronCrimson)
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}
