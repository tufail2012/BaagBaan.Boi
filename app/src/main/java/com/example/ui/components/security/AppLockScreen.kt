package com.example.ui.components.security

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.security.AppLockManager
import com.example.security.BiometricHelper
import com.example.security.UnlockMethod
import com.example.ui.components.MorphPopupMenu
import com.example.ui.components.morphMenuTriggerRecoil
import com.example.ui.components.rememberMorphTriggerRecoilController
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isWallpaperActiveFor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.WallpaperScreen

private val LockErrorRed = Color(0xFFFF453A)
private val LockEmerald = Color(0xFF30D158)
private val LockBlue = Color(0xFF0A84FF)
private val LockPurple = Color(0xFF5E5CE6)
private val LockAmber = Color(0xFFFF9F0A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockScreen(
    appLockManager: AppLockManager,
    modifier: Modifier = Modifier
) {
    // Intercept back press when locked so user cannot bypass
    BackHandler(enabled = true) {
        // Keeps the app locked
    }

    val context = LocalContext.current
    val haptics = rememberHaptics()
    val fragmentActivity = context as? FragmentActivity
    val configuredMethod = appLockManager.preferences.unlockMethod
    var activeMethod by remember { mutableStateOf(configuredMethod) }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary

    val pageBg = when {
        isAmoled -> Color(0xFF000000)
        isDark -> Color(0xFF0B0E13)
        else -> Color(0xFFF4F5F8)
    }
    val primaryText = if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val emblemBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.10f) else accentColor.copy(alpha = 0.10f)
    val emblemBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.22f) else accentColor.copy(alpha = 0.24f)
    val pillBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.90f)
    val pillBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f)

    var enteredPin by remember { mutableStateOf("") }
    var enteredPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPatternError by remember { mutableStateOf(false) }
    var showMethodPicker by remember { mutableStateOf(false) }

    fun triggerBiometricPrompt() {
        if (fragmentActivity != null && BiometricHelper.isBiometricAvailable(context)) {
            BiometricHelper.authenticate(
                activity = fragmentActivity,
                title = "App Locked",
                subtitle = "Unlock BaagBaan Boi to continue",
                negativeButtonText = "Use alternative method",
                onSuccess = {
                    errorMessage = null
                    haptics.play(Haptic.Success)
                    appLockManager.unlockApp()
                },
                onError = { _, err ->
                    errorMessage = err.toString().ifBlank { "Authentication failed" }
                },
                onFailed = {
                    haptics.play(Haptic.Error)
                    errorMessage = "Authentication failed"
                }
            )
        } else {
            errorMessage = "Biometric authentication not available"
        }
    }

    // Auto-trigger biometric on first launch if configured
    LaunchedEffect(Unit) {
        if (configuredMethod == UnlockMethod.BIOMETRIC) {
            triggerBiometricPrompt()
        }
    }

    val currentError = errorMessage
    val statusText = when {
        !currentError.isNullOrBlank() -> currentError
        activeMethod == UnlockMethod.BIOMETRIC -> "Touch sensor to unlock"
        activeMethod == UnlockMethod.PIN -> "Enter your 4-digit passcode"
        activeMethod == UnlockMethod.PATTERN -> "Draw your unlock pattern"
        else -> "Enter your password"
    }

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APP_LOCK_AND_LOGIN, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else pageBg

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
    ) {
        if (wpActive) {
            PremiumGlassAmbientBackdrop(
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled,
                screen = WallpaperScreen.APP_LOCK_AND_LOGIN
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (wpActive) Modifier else Modifier.drawBehind {
                        // Subtle procedural radial accent shield glow behind top emblem (120Hz, zero bitmaps)
                        val glowCenter = Offset(size.width * 0.5f, size.height * 0.22f)
                        val glowRadius = size.minDimension * 0.55f
                        val glowAlpha = if (isAmoled) 0.14f else if (isDark) 0.18f else 0.10f
                        val glowColor = if (!errorMessage.isNullOrBlank()) LockErrorRed else accentColor
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                                center = glowCenter,
                                radius = glowRadius
                            ),
                            center = glowCenter,
                            radius = glowRadius
                        )
                    }
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Top Emblem & Animated Status Subtitle ─────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(emblemBg, CircleShape)
                        .border(0.75.dp, emblemBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "App Locked",
                        tint = if (!errorMessage.isNullOrBlank()) LockErrorRed else accentColor,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "BaagBaan Boi",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )

                Spacer(modifier = Modifier.height(6.dp))

                AnimatedContent(
                    targetState = statusText to (!errorMessage.isNullOrBlank()),
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                    label = "LockStatusSubtitle"
                ) { (text, isErr) ->
                    Text(
                        text = text,
                        fontSize = 14.sp,
                        fontWeight = if (isErr) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isErr) LockErrorRed else secondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ── Active Unlock Method View ─────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activeMethod,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                    label = "UnlockMethodSwitch"
                ) { method ->
                    when (method) {
                        UnlockMethod.BIOMETRIC -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(104.dp)
                                        .clip(CircleShape)
                                        .background(emblemBg, CircleShape)
                                        .border(0.75.dp, emblemBorder, CircleShape)
                                        .clickable {
                                            haptics.play(Haptic.Tap)
                                            errorMessage = null
                                            triggerBiometricPrompt()
                                        }
                                        .testTag("biometric_unlock_trigger"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Fingerprint sensor",
                                        tint = accentColor,
                                        modifier = Modifier.size(54.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f), CircleShape)
                                        .border(0.5.dp, accentColor.copy(alpha = 0.28f), CircleShape)
                                        .clickable {
                                            haptics.play(Haptic.Tap)
                                            errorMessage = null
                                            triggerBiometricPrompt()
                                        }
                                        .padding(horizontal = 22.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Use Fingerprint",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        UnlockMethod.PIN -> {
                            PinKeypadView(
                                pinLength = 4,
                                currentPin = enteredPin,
                                onPinChange = { newPin ->
                                    errorMessage = null
                                    enteredPin = newPin
                                    if (newPin.length == 4) {
                                        if (appLockManager.verifyCredential(newPin)) {
                                            errorMessage = null
                                            haptics.play(Haptic.Success)
                                            appLockManager.unlockApp()
                                        } else {
                                            errorMessage = "Incorrect PIN"
                                            enteredPin = ""
                                        }
                                    }
                                },
                                errorMessage = errorMessage,
                                onBiometricClick = if (BiometricHelper.isBiometricAvailable(context)) {
                                    { triggerBiometricPrompt() }
                                } else null
                            )
                        }

                        UnlockMethod.PATTERN -> {
                            PatternLockView(
                                onPatternCompleted = { patternNodes ->
                                    val patternString = patternNodes.joinToString("-")
                                    if (appLockManager.verifyCredential(patternString)) {
                                        isPatternError = false
                                        errorMessage = null
                                        haptics.play(Haptic.Success)
                                        appLockManager.unlockApp()
                                    } else {
                                        isPatternError = true
                                        errorMessage = "Incorrect pattern"
                                    }
                                },
                                isError = isPatternError,
                                errorMessage = errorMessage
                            )
                        }

                        UnlockMethod.PASSWORD -> {
                            PasswordLockView(
                                password = enteredPassword,
                                onPasswordChange = {
                                    enteredPassword = it
                                    errorMessage = null
                                },
                                onUnlock = {
                                    if (appLockManager.verifyCredential(enteredPassword)) {
                                        errorMessage = null
                                        haptics.play(Haptic.Success)
                                        appLockManager.unlockApp()
                                    } else {
                                        haptics.play(Haptic.Error)
                                        errorMessage = "Incorrect password"
                                    }
                                },
                                errorMessage = errorMessage
                            )
                        }
                    }
                }
            }

            // ── Bottom Switch Unlock Method Translucent Pill ──────────────────
            var methodPickerAnchorBounds by remember { mutableStateOf(Rect.Zero) }
            val methodPickerRecoil = rememberMorphTriggerRecoilController()
            Box(
                modifier = Modifier.padding(bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .onGloballyPositioned { methodPickerAnchorBounds = it.boundsInWindow() }
                        .morphMenuTriggerRecoil(controller = methodPickerRecoil)
                        .clip(CircleShape)
                        .background(pillBg, CircleShape)
                        .border(0.6.dp, pillBorder, CircleShape)
                        .clickable {
                            haptics.play(Haptic.Tap)
                            showMethodPicker = true
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .testTag("use_another_method_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Switch Unlock Method",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryText
                        )
                    }
                }

                MorphPopupMenu(
                    expanded = showMethodPicker,
                    anchorBounds = methodPickerAnchorBounds,
                    onDismissRequest = { showMethodPicker = false },
                    triggerRecoil = methodPickerRecoil
                ) {
                    if (BiometricHelper.isBiometricAvailable(context)) {
                        DropdownMenuItem(
                            text = { Text("Fingerprint / Biometric") },
                            leadingIcon = {
                                MethodMenuBadge(Icons.Default.Fingerprint, LockEmerald)
                            },
                            onClick = {
                                showMethodPicker = false
                                activeMethod = UnlockMethod.BIOMETRIC
                                errorMessage = null
                                triggerBiometricPrompt()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("PIN") },
                        leadingIcon = {
                            MethodMenuBadge(Icons.Default.Pin, LockBlue)
                        },
                        onClick = {
                            showMethodPicker = false
                            activeMethod = UnlockMethod.PIN
                            enteredPin = ""
                            errorMessage = null
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Pattern") },
                        leadingIcon = {
                            MethodMenuBadge(Icons.Default.Pattern, LockPurple)
                        },
                        onClick = {
                            showMethodPicker = false
                            activeMethod = UnlockMethod.PATTERN
                            isPatternError = false
                            errorMessage = null
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Password") },
                        leadingIcon = {
                            MethodMenuBadge(Icons.Default.Password, LockAmber)
                        },
                        onClick = {
                            showMethodPicker = false
                            activeMethod = UnlockMethod.PASSWORD
                            enteredPassword = ""
                            errorMessage = null
                        }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun MethodMenuBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}
