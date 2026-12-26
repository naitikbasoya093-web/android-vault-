package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AutoLockTimeout
import com.example.data.formatBytesCompact
import com.example.security.BiometricStatus
import com.example.ui.VaultUiState
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLiquidGlass

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: VaultUiState,
    userEmail: String,
    userDisplayName: String,
    adFreeMinutesRemaining: Long = 0L,
    isRewardedAdReady: Boolean = false,
    onWatchAdForAdFree: () -> Unit = {},
    onToggleBiometric: (Boolean) -> Unit,
    onToggleScreenPrivacy: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onChangeAutoLock: (AutoLockTimeout) -> Unit,
    onChangePin: (String, () -> Unit) -> Unit,
    onReplayIntro: () -> Unit,
    onLockVault: () -> Unit,
    onSignOut: () -> Unit,
    onWipeVault: () -> Unit,
    contentPadding: PaddingValues
) {
    val glass = LocalLiquidGlass.current
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showWipeDialog by remember { mutableStateOf(false) }
    var wipeConfirmStep by remember { mutableStateOf(false) }

    val totalEncryptedBytes = remember(uiState.documents) {
        uiState.documents.sumOf { it.totalAttachmentBytes }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 114.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Security & Account",
                    style = MaterialTheme.typography.headlineLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = "Cloud restore profile, passcode, biometrics & glass theme",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }

        // Cloud Account Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                accentTint = glass.accentCyan,
                strong = true
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = "Cloud account",
                                tint = glass.accentCyan,
                                modifier = Modifier.size(34.dp)
                            )
                            Column {
                                Text(
                                    text = uiState.userProfile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Vault User" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = userEmail.ifBlank { "Signed in" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                        LiquidGlassPill(
                            text = "SYNCED",
                            accent = glass.accentEmerald,
                            leadingIcon = Icons.Rounded.CloudDone
                        )
                    }

                    Text(
                        text = "Your document records are safely backed up to your account and automatically restore if you reinstall Android Vault.",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
        }

        // Security Protection Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                accentTint = glass.accentEmerald
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = glass.accentEmerald
                            )
                            Text(
                                text = "Protection Diagnostics",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                        }
                        LiquidGlassPill(
                            text = if (uiState.keystoreReady) "ACTIVE" else "READY",
                            accent = glass.accentEmerald
                        )
                    }

                    DiagnosticRow("Local File Encryption", "AES-256-GCM (random IV)")
                    DiagnosticRow("Key Storage", if (uiState.keystoreReady) "Android Keystore" else "App Private")
                    DiagnosticRow("Passcode Hash", "PBKDF2-SHA256 (120k)")
                    DiagnosticRow("Cloud Restore", "Enabled (per-user isolated)")
                    DiagnosticRow("Encrypted Local Files", formatBytesCompact(totalEncryptedBytes))
                }
            }
        }

        // Authentication Controls
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Fingerprint,
                        title = "Biometric Unlock",
                        subtitle = when (uiState.biometricStatus) {
                            BiometricStatus.AVAILABLE -> "Fingerprint or Face Unlock ready"
                            BiometricStatus.NOT_ENROLLED -> "Enroll fingerprint in Android Settings first"
                            BiometricStatus.UNAVAILABLE -> "Not available on this device"
                        },
                        checked = uiState.settings.biometricEnabled && uiState.biometricStatus == BiometricStatus.AVAILABLE,
                        enabled = uiState.biometricStatus == BiometricStatus.AVAILABLE,
                        onCheckedChange = onToggleBiometric,
                        testTag = "settings_biometric_switch"
                    )
                    HorizontalDivider(color = glass.borderBottom)
                    SettingsActionRow(
                        icon = Icons.Rounded.Pin,
                        title = "Change Master PIN",
                        subtitle = "Currently ${uiState.settings.pinLength}-digit salted hash",
                        onClick = { showChangePinDialog = true },
                        testTag = "settings_change_pin_row"
                    )
                    HorizontalDivider(color = glass.borderBottom)
                    SettingsToggleRow(
                        icon = Icons.Rounded.Screenshot,
                        title = "Block Screenshots",
                        subtitle = "Hides vault from screenshots & recent apps",
                        checked = uiState.settings.screenPrivacyEnabled,
                        enabled = true,
                        onCheckedChange = onToggleScreenPrivacy,
                        testTag = "settings_screenshot_switch"
                    )
                }
            }
        }

        // Auto-lock selector
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = glass.accentCyan
                        )
                        Text(
                            text = "Auto-Lock When Minimized",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AutoLockTimeout.entries.forEach { timeout ->
                            val selected = uiState.settings.autoLockTimeout == timeout
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) glass.accentCyan.copy(alpha = 0.22f)
                                        else glass.glassFillSubtle
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) glass.accentCyan else glass.borderBottom,
                                        CircleShape
                                    )
                                    .clickable { onChangeAutoLock(timeout) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("autolock_${timeout.name.lowercase()}")
                            ) {
                                Text(
                                    text = timeout.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) glass.accentCyan else glass.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Appearance & Signature Intro Animation
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                    SettingsToggleRow(
                        icon = if (uiState.settings.darkThemeEnabled) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        title = "Obsidian Liquid Glass",
                        subtitle = if (uiState.settings.darkThemeEnabled) "Dark frosted aurora theme" else "Light frosted pearl theme",
                        checked = uiState.settings.darkThemeEnabled,
                        enabled = true,
                        onCheckedChange = onToggleDarkTheme,
                        testTag = "settings_theme_switch"
                    )
                    HorizontalDivider(color = glass.borderBottom)
                    SettingsActionRow(
                        icon = Icons.Rounded.PlayCircle,
                        title = "Replay Intro Animation",
                        subtitle = "Watch the Android Vault logo reveal again",
                        onClick = onReplayIntro,
                        testTag = "settings_replay_intro_row"
                    )
                }
            }
        }

        // Ads & Privacy (Rewarded 1-Hour Ad-Free Pass)
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                accentTint = if (adFreeMinutesRemaining > 0L) glass.accentEmerald else glass.accentGold
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (adFreeMinutesRemaining > 0L) glass.accentEmerald else glass.accentGold
                            )
                            Text(
                                text = "Ads & Privacy",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                        }
                        if (adFreeMinutesRemaining > 0L) {
                            LiquidGlassPill(
                                text = "${adFreeMinutesRemaining}M AD-FREE",
                                accent = glass.accentEmerald
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.ad_privacy_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )

                    Button(
                        onClick = onWatchAdForAdFree,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = glass.accentGold.copy(alpha = 0.22f),
                            contentColor = glass.accentGold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_watch_rewarded_ad_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OndemandVideo,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = when {
                                adFreeMinutesRemaining > 0L -> "Extend Ad-Free Pass (+1 Hour)"
                                isRewardedAdReady -> "Watch Short Ad for 1 Hour Ad-Free"
                                else -> "Loading Rewarded Ad..."
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Account & Vault Actions
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Lock,
                        title = "Lock Vault Now",
                        subtitle = "Require PIN or biometrics to reopen",
                        onClick = onLockVault,
                        testTag = "settings_lock_now_row"
                    )
                    HorizontalDivider(color = glass.borderBottom)
                    SettingsActionRow(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        title = "Sign Out",
                        subtitle = "Your cloud documents stay safe for next sign-in",
                        onClick = onSignOut,
                        testTag = "settings_sign_out_row"
                    )
                    HorizontalDivider(color = glass.borderBottom)
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteForever,
                        title = "Wipe Entire Vault",
                        subtitle = "Permanently deletes cloud & local records + PIN",
                        tint = glass.accentCoral,
                        onClick = {
                            wipeConfirmStep = false
                            showWipeDialog = true
                        },
                        testTag = "settings_wipe_vault_row"
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = glass.textTertiary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Android Vault v1.0 • Encrypted & Cloud Backed Up",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textTertiary
                )
            }
        }
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onDismiss = { showChangePinDialog = false },
            onSave = { newPin ->
                onChangePin(newPin) { showChangePinDialog = false }
            }
        )
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = glass.accentCoral
                )
            },
            title = {
                Text(if (wipeConfirmStep) "Final Confirmation" else "Wipe Entire Vault?")
            },
            text = {
                Text(
                    if (wipeConfirmStep) {
                        "This cannot be undone. Every document in your cloud backup, local encrypted file, and your Master PIN will be permanently erased."
                    } else {
                        "Do you want to delete all backed-up documents, local files, and reset your Master PIN?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!wipeConfirmStep) {
                            wipeConfirmStep = true
                        } else {
                            showWipeDialog = false
                            onWipeVault()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.accentCoral)
                ) {
                    Text(if (wipeConfirmStep) "Erase Forever" else "Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) glass.accentCyan else glass.textTertiary,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) glass.textPrimary else glass.textTertiary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = glass.accentCyan
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tint: Color? = null,
    testTag: String
) {
    val glass = LocalLiquidGlass.current
    val effectiveTint = tint ?: glass.accentCyan
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = effectiveTint,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = tint ?: glass.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
        }
    }
}

@Composable
private fun ChangePinDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Master PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Choose a 4 or 6 digit numeric PIN.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = pin1,
                    onValueChange = {
                        if (it.length <= 6 && it.all(Char::isDigit)) {
                            pin1 = it; error = null
                        }
                    },
                    label = { Text("New PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = {
                        if (it.length <= 6 && it.all(Char::isDigit)) {
                            pin2 = it; error = null
                        }
                    },
                    label = { Text("Confirm New PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        pin1.length != 4 && pin1.length != 6 -> error = "PIN must be 4 or 6 digits."
                        pin1 != pin2 -> error = "PINs do not match."
                        else -> onSave(pin1)
                    }
                }
            ) {
                Text("Update PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
