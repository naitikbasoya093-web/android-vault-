package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.security.BiometricHelper
import com.example.security.BiometricStatus
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.LocalLiquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LockScreen(
    isPinConfigured: Boolean,
    configuredPinLength: Int,
    biometricEnabled: Boolean,
    biometricStatus: BiometricStatus,
    lockError: String?,
    lockoutRemainingSeconds: Int,
    onSetupPin: (pin: String, enableBiometric: Boolean) -> Unit,
    onVerifyPin: (pin: String, onResult: (Boolean) -> Unit) -> Unit,
    onBiometricSuccess: () -> Unit,
    onBiometricError: (String) -> Unit,
    onClearError: () -> Unit,
    onReplayIntro: () -> Unit
) {
    val glass = LocalLiquidGlass.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Setup state
    var setupPinLength by remember { mutableIntStateOf(4) }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var enableBiometricChoice by remember {
        mutableStateOf(biometricStatus == BiometricStatus.AVAILABLE)
    }

    var enteredPin by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    val targetPinLength = if (isPinConfigured) configuredPinLength else setupPinLength
    val activeError = localError ?: lockError

    fun triggerShake() {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            listOf(18f, -18f, 14f, -14f, 8f, -8f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    fun launchBiometricPrompt() {
        val activity = context as? FragmentActivity ?: return
        BiometricHelper.authenticate(
            activity = activity,
            onSuccess = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onBiometricSuccess()
            },
            onError = { msg -> onBiometricError(msg) }
        )
    }

    // Automatically trigger biometric once when returning to lock screen if enabled & available
    LaunchedEffect(isPinConfigured, biometricEnabled, biometricStatus) {
        if (isPinConfigured && biometricEnabled && biometricStatus == BiometricStatus.AVAILABLE && lockoutRemainingSeconds == 0) {
            delay(280L)
            launchBiometricPrompt()
        }
    }

    fun handleDigit(digit: String) {
        if (lockoutRemainingSeconds > 0) return
        if (enteredPin.length >= targetPinLength) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        localError = null
        onClearError()
        val nextPin = enteredPin + digit
        enteredPin = nextPin

        if (nextPin.length == targetPinLength) {
            scope.launch {
                delay(120L)
                if (!isPinConfigured) {
                    if (firstSetupPin == null) {
                        firstSetupPin = nextPin
                        enteredPin = ""
                    } else if (firstSetupPin == nextPin) {
                        onSetupPin(nextPin, enableBiometricChoice && biometricStatus == BiometricStatus.AVAILABLE)
                        enteredPin = ""
                        firstSetupPin = null
                    } else {
                        localError = "PINs didn't match. Try creating again."
                        triggerShake()
                        firstSetupPin = null
                        enteredPin = ""
                    }
                } else {
                    onVerifyPin(nextPin) { success ->
                        if (!success) {
                            triggerShake()
                        }
                        enteredPin = ""
                    }
                }
            }
        }
    }

    fun handleBackspace() {
        if (enteredPin.isNotEmpty()) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            enteredPin = enteredPin.dropLast(1)
        }
    }

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with replay intro trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill(
                    text = "AES-256 OFFLINE",
                    accent = glass.accentEmerald,
                    leadingIcon = Icons.Rounded.Lock
                )
                IconButton(
                    onClick = onReplayIntro,
                    modifier = Modifier.testTag("replay_intro_lock_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = "Replay logo animation",
                        tint = glass.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Center header + dots
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black)
                        .border(
                            1.2.dp,
                            Brush.linearGradient(
                                listOf(glass.accentCyan.copy(alpha = 0.85f), Color(0xFF0088FF).copy(alpha = 0.7f))
                            ),
                            RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_android_vault_logo),
                        contentDescription = "Android Vault Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(
                    targetState = Triple(isPinConfigured, firstSetupPin != null, lockoutRemainingSeconds > 0),
                    label = "lock_title"
                ) { (configured, confirming, lockedOut) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when {
                                lockedOut -> "Vault Paused"
                                !configured && !confirming -> "Create Master PIN"
                                !configured && confirming -> "Confirm Master PIN"
                                else -> "Unlock Android Vault"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = glass.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when {
                                lockedOut -> "Try again in ${lockoutRemainingSeconds}s"
                                !configured && !confirming -> "Protects Aadhaar, cards & files locally on this device."
                                !configured && confirming -> "Re-enter the same $setupPinLength-digit PIN to seal your vault."
                                else -> "Enter your $configuredPinLength-digit PIN or use biometrics."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // First-run PIN length switcher (4 or 6 digits)
                if (!isPinConfigured && firstSetupPin == null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(4, 6).forEach { len ->
                            val selected = setupPinLength == len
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
                                    .clickable {
                                        setupPinLength = len
                                        enteredPin = ""
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("pin_len_${len}_chip")
                            ) {
                                Text(
                                    text = "$len-Digit PIN",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) glass.accentCyan else glass.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Glowing PIN Dot Indicator
                Row(
                    modifier = Modifier.graphicsLayer { translationX = shakeOffset.value },
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(targetPinLength) { index ->
                        val filled = index < enteredPin.length
                        val dotSize by animateDpAsState(
                            targetValue = if (filled) 18.dp else 14.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "dot_size"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = when {
                                activeError != null -> glass.accentCoral
                                filled -> glass.accentCyan
                                else -> glass.textTertiary.copy(alpha = 0.45f)
                            },
                            animationSpec = tween(150),
                            label = "dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .clip(CircleShape)
                                .background(if (filled) dotColor else Color.Transparent)
                                .border(2.dp, dotColor, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = activeError ?: " ",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.accentCoral,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.height(18.dp)
                )

                // Biometric toggle on first-time setup
                if (!isPinConfigured && biometricStatus == BiometricStatus.AVAILABLE) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = "Biometric unlock",
                                    tint = glass.accentCyan
                                )
                                Column {
                                    Text(
                                        text = "Enable Fingerprint / Face",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = glass.textPrimary
                                    )
                                    Text(
                                        text = "Unlock faster next time",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.textSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = enableBiometricChoice,
                                onCheckedChange = { enableBiometricChoice = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = glass.accentCyan
                                )
                            )
                        }
                    }
                }
            }

            // Liquid Glass Numeric Keypad
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { digit ->
                            KeypadDigitButton(
                                digit = digit,
                                enabled = lockoutRemainingSeconds == 0,
                                onClick = { handleDigit(digit) }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Biometric button slot
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable(
                                enabled = isPinConfigured && biometricEnabled && biometricStatus == BiometricStatus.AVAILABLE && lockoutRemainingSeconds == 0,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = glass.accentCyan)
                            ) { launchBiometricPrompt() }
                            .testTag("lock_biometric_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPinConfigured && biometricEnabled && biometricStatus == BiometricStatus.AVAILABLE) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = "Unlock with biometrics",
                                tint = glass.accentCyan,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    KeypadDigitButton(
                        digit = "0",
                        enabled = lockoutRemainingSeconds == 0,
                        onClick = { handleDigit("0") }
                    )

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable(
                                enabled = enteredPin.isNotEmpty(),
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = glass.accentCyan)
                            ) { handleBackspace() }
                            .testTag("lock_backspace_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Delete digit",
                            tint = if (enteredPin.isNotEmpty()) glass.textPrimary else glass.textTertiary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val glass = LocalLiquidGlass.current
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        glass.glassFillStrong.copy(alpha = if (glass.isDark) 0.16f else 0.90f),
                        glass.glassFill.copy(alpha = if (glass.isDark) 0.08f else 0.65f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        glass.borderTop.copy(alpha = if (glass.isDark) 0.34f else 0.95f),
                        glass.borderBottom.copy(alpha = if (glass.isDark) 0.10f else 0.30f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = glass.accentCyan)
            ) { onClick() }
            .testTag("keypad_digit_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) glass.textPrimary else glass.textTertiary
        )
    }
}
