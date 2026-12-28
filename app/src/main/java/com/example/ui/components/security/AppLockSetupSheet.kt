package com.example.ui.components.security

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ui.animation.iosSheetUpwardRubberBand
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.security.BiometricHelper
import com.example.security.UnlockMethod
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isWallpaperActiveFor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop

private val SetupBlue = Color(0xFF0A84FF)
private val SetupPurple = Color(0xFF5E5CE6)
private val SetupAmber = Color(0xFFFF9F0A)
private val SetupEmerald = Color(0xFF30D158)
private val SetupErrorRed = Color(0xFFFF453A)

private enum class SetupStep {
    SELECT_METHOD,
    SETUP_PIN_CREATE,
    SETUP_PIN_CONFIRM,
    SETUP_PATTERN_CREATE,
    SETUP_PATTERN_CONFIRM,
    SETUP_PASSWORD_CREATE,
    SETUP_PASSWORD_CONFIRM
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockSetupSheet(
    isChangeMethodFlow: Boolean = false,
    onCompleteSetup: (method: UnlockMethod, credential: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val fragmentActivity = context as? FragmentActivity

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary

    val sheetBg = when {
        isAmoled -> Color(0xFF121418)
        isDark -> Color(0xFF151820)
        else -> Color(0xFFF4F5F8)
    }
    val cardBg = when {
        isAmoled -> Color(0xFF1A1D24)
        isDark -> Color(0xFF1E222B)
        else -> Color.White
    }
    val cardBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    val dividerColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)
    val primaryText = if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    var currentStep by remember { mutableStateOf(SetupStep.SELECT_METHOD) }

    // PIN State
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    // Pattern State
    var firstPattern by remember { mutableStateOf<List<Int>>(emptyList()) }
    var patternError by remember { mutableStateOf<String?>(null) }
    var isPatternError by remember { mutableStateOf(false) }

    // Password State
    var firstPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passVisible1 by remember { mutableStateOf(false) }
    var passVisible2 by remember { mutableStateOf(false) }

    val biometricStatus = remember { BiometricHelper.getBiometricStatus(context) }
    val isBiometricAvailable = biometricStatus == BiometricHelper.BiometricStatus.AVAILABLE

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APP_LOCK_AND_LOGIN, isDark = isDark, isAmoled = isAmoled)
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val setupPaintBackdrop: ContentDrawScope.() -> Unit = remember(sheetBg) {
        {
            drawRect(sheetBg)
            drawContent()
        }
    }
    val setupBackdrop = rememberLayerBackdrop(onDraw = setupPaintBackdrop)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (LiquidGlassPreference.enabled && !MaterialLookPreference.enabled) Color.Transparent else sheetBg,
        shape = sheetShape,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .iosSheetUpwardRubberBand()
        ) {
            // Strictly CLOSED in-sheet background-only sibling Box (zero cross-window or cyclic sampling)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .layerBackdrop(setupBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = accentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APP_LOCK_AND_LOGIN
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.11f),
                                        sheetBg,
                                        SetupPurple.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f)
                                    )
                                )
                            )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .appLockGlassSurface(
                        shape = sheetShape,
                        backdrop = setupBackdrop,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        area = LiquidGlassArea.MENUS_AND_DIALOGS,
                        fallbackBg = sheetBg,
                        fallbackBorder = cardBorder,
                        isMenu = true
                    )
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag Handle Pill
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp, bottom = 10.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(if (isDark || isAmoled) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.18f))
                )

                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep != SetupStep.SELECT_METHOD) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .padding(4.dp)
                                .appLockGlassSurface(
                                    shape = CircleShape,
                                    backdrop = setupBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    fallbackBg = cardBg,
                                    fallbackBorder = cardBorder
                                )
                                .clickable {
                                    currentStep = SetupStep.SELECT_METHOD
                                    pinError = null
                                    patternError = null
                                    passwordError = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Text(
                        text = if (isChangeMethodFlow) "Change Unlock Method" else "Protect BaagBaan Boi",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .padding(4.dp)
                            .appLockGlassSurface(
                                shape = CircleShape,
                                backdrop = setupBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                fallbackBg = cardBg,
                                fallbackBorder = cardBorder
                            )
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = secondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "SetupStepTransition"
                ) { step ->
                    when (step) {
                        SetupStep.SELECT_METHOD -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Choose how you want to unlock your app.",
                                    fontSize = 13.5.sp,
                                    color = secondaryText,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                val bioSubtitle = when (biometricStatus) {
                                    BiometricHelper.BiometricStatus.AVAILABLE -> "Use your device fingerprint"
                                    BiometricHelper.BiometricStatus.NONE_ENROLLED -> "No fingerprint enrolled in settings"
                                    BiometricHelper.BiometricStatus.NOT_SUPPORTED -> "Biometric hardware not supported"
                                    BiometricHelper.BiometricStatus.UNAVAILABLE -> "Biometric currently unavailable"
                                }

                                val cardShape = RoundedCornerShape(20.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .appLockGlassSurface(
                                            shape = cardShape,
                                            backdrop = setupBackdrop,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            fallbackBg = cardBg,
                                            fallbackBorder = cardBorder
                                        )
                                ) {
                                SetupMethodRow(
                                    icon = Icons.Default.Pin,
                                    badgeColor = SetupBlue,
                                    title = "PIN",
                                    subtitle = "4-digit numeric passcode",
                                    enabled = true,
                                    primaryText = primaryText,
                                    secondaryText = secondaryText,
                                    onClick = {
                                        haptics.play(Haptic.Tick)
                                        firstPin = ""
                                        confirmPin = ""
                                        pinError = null
                                        currentStep = SetupStep.SETUP_PIN_CREATE
                                    }
                                )

                                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 66.dp))

                                SetupMethodRow(
                                    icon = Icons.Default.Pattern,
                                    badgeColor = SetupPurple,
                                    title = "Pattern",
                                    subtitle = "Connect at least 4 dots",
                                    enabled = true,
                                    primaryText = primaryText,
                                    secondaryText = secondaryText,
                                    onClick = {
                                        haptics.play(Haptic.Tick)
                                        firstPattern = emptyList()
                                        patternError = null
                                        isPatternError = false
                                        currentStep = SetupStep.SETUP_PATTERN_CREATE
                                    }
                                )

                                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 66.dp))

                                SetupMethodRow(
                                    icon = Icons.Default.Password,
                                    badgeColor = SetupAmber,
                                    title = "Password",
                                    subtitle = "Custom alphanumeric password",
                                    enabled = true,
                                    primaryText = primaryText,
                                    secondaryText = secondaryText,
                                    onClick = {
                                        haptics.play(Haptic.Tick)
                                        firstPassword = ""
                                        confirmPassword = ""
                                        passwordError = null
                                        currentStep = SetupStep.SETUP_PASSWORD_CREATE
                                    }
                                )

                                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 66.dp))

                                SetupMethodRow(
                                    icon = Icons.Default.Fingerprint,
                                    badgeColor = SetupEmerald,
                                    title = "Biometric",
                                    subtitle = bioSubtitle,
                                    enabled = isBiometricAvailable,
                                    primaryText = primaryText,
                                    secondaryText = secondaryText,
                                    onClick = {
                                        if (isBiometricAvailable && fragmentActivity != null) {
                                            BiometricHelper.authenticate(
                                                activity = fragmentActivity,
                                                title = "Set up Biometric Lock",
                                                subtitle = "Verify your fingerprint to enable",
                                                negativeButtonText = "Cancel",
                                                onSuccess = {
                                                    haptics.play(Haptic.Success)
                                                    onCompleteSetup(UnlockMethod.BIOMETRIC, null)
                                                },
                                                onError = { _, _ -> },
                                                onFailed = { }
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }

                    SetupStep.SETUP_PIN_CREATE -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Create PIN", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Enter a 4-digit passcode", fontSize = 13.sp, color = secondaryText)
                            Spacer(modifier = Modifier.height(10.dp))
                            PinKeypadView(
                                pinLength = 4,
                                currentPin = firstPin,
                                onPinChange = { newPin ->
                                    pinError = null
                                    firstPin = newPin
                                    if (newPin.length == 4) {
                                        currentStep = SetupStep.SETUP_PIN_CONFIRM
                                    }
                                },
                                errorMessage = pinError,
                                backdrop = setupBackdrop
                            )
                        }
                    }

                    SetupStep.SETUP_PIN_CONFIRM -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Confirm PIN", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pinError ?: "Re-enter your 4-digit passcode",
                                fontSize = 13.sp,
                                color = if (!pinError.isNullOrBlank()) SetupErrorRed else secondaryText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            PinKeypadView(
                                pinLength = 4,
                                currentPin = confirmPin,
                                onPinChange = { newPin ->
                                    pinError = null
                                    confirmPin = newPin
                                    if (newPin.length == 4) {
                                        if (newPin == firstPin) {
                                            haptics.play(Haptic.Success)
                                            onCompleteSetup(UnlockMethod.PIN, newPin)
                                        } else {
                                            pinError = "PINs do not match"
                                            confirmPin = ""
                                        }
                                    }
                                },
                                errorMessage = pinError,
                                backdrop = setupBackdrop
                            )
                        }
                    }

                    SetupStep.SETUP_PATTERN_CREATE -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Create Pattern", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = patternError ?: "Connect at least 4 dots",
                                fontSize = 13.sp,
                                color = if (!patternError.isNullOrBlank()) SetupErrorRed else secondaryText
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PatternLockView(
                                onPatternCompleted = { patternNodes ->
                                    if (patternNodes.size < 4) {
                                        isPatternError = true
                                        patternError = "Connect at least 4 dots"
                                    } else {
                                        isPatternError = false
                                        patternError = null
                                        firstPattern = patternNodes
                                        currentStep = SetupStep.SETUP_PATTERN_CONFIRM
                                    }
                                },
                                isError = isPatternError,
                                errorMessage = patternError,
                                backdrop = setupBackdrop
                            )
                        }
                    }

                    SetupStep.SETUP_PATTERN_CONFIRM -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Confirm Pattern", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = patternError ?: "Draw your pattern again to confirm",
                                fontSize = 13.sp,
                                color = if (!patternError.isNullOrBlank()) SetupErrorRed else secondaryText
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PatternLockView(
                                onPatternCompleted = { patternNodes ->
                                    if (patternNodes == firstPattern) {
                                        isPatternError = false
                                        patternError = null
                                        haptics.play(Haptic.Success)
                                        onCompleteSetup(UnlockMethod.PATTERN, patternNodes.joinToString("-"))
                                    } else {
                                        isPatternError = true
                                        patternError = "Patterns do not match"
                                    }
                                },
                                isError = isPatternError,
                                errorMessage = patternError,
                                backdrop = setupBackdrop
                            )
                        }
                    }

                    SetupStep.SETUP_PASSWORD_CREATE -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Create Password", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryText)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Use at least 4 characters", fontSize = 13.sp, color = secondaryText)
                            }

                            SetupPasswordField(
                                value = firstPassword,
                                onValueChange = {
                                    firstPassword = it
                                    passwordError = null
                                },
                                placeholder = "Enter password",
                                visible = passVisible1,
                                onToggleVisible = { passVisible1 = !passVisible1 },
                                isError = !passwordError.isNullOrBlank(),
                                isDark = isDark,
                                isAmoled = isAmoled,
                                backdrop = setupBackdrop,
                                accentColor = accentColor,
                                primaryText = primaryText,
                                secondaryText = secondaryText,
                                testTag = "create_password_input"
                            )

                            AnimatedVisibility(visible = !passwordError.isNullOrBlank()) {
                                Text(
                                    text = passwordError ?: "",
                                    color = SetupErrorRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            val continueEnabled = firstPassword.isNotBlank()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .appLockGlassSurface(
                                        shape = CircleShape,
                                        backdrop = setupBackdrop,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        fallbackBg = if (continueEnabled) accentColor else accentColor.copy(alpha = 0.35f),
                                        fallbackBorder = Color.White.copy(alpha = 0.22f),
                                        accentBorder = if (continueEnabled) accentColor.copy(alpha = 0.6f) else null
                                    )
                                    .background(
                                        if (continueEnabled) accentColor.copy(alpha = 0.78f) else accentColor.copy(alpha = 0.26f),
                                        CircleShape
                                    )
                            ) {
                                Button(
                                    onClick = {
                                        if (firstPassword.length < 4) {
                                            passwordError = "Password must be at least 4 characters"
                                        } else {
                                            passwordError = null
                                            currentStep = SetupStep.SETUP_PASSWORD_CONFIRM
                                        }
                                    },
                                    enabled = continueEnabled,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        disabledContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Continue", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }

                    SetupStep.SETUP_PASSWORD_CONFIRM -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Confirm Password", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryText)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Re-enter your password to confirm", fontSize = 13.sp, color = secondaryText)
                            }

                            SetupPasswordField(
                                value = confirmPassword,
                                onValueChange = {
                                    confirmPassword = it
                                    passwordError = null
                                },
                                placeholder = "Re-enter password",
                                visible = passVisible2,
                                onToggleVisible = { passVisible2 = !passVisible2 },
                                isError = !passwordError.isNullOrBlank(),
                                isDark = isDark,
                                isAmoled = isAmoled,
                                backdrop = setupBackdrop,
                                accentColor = accentColor,
                                primaryText = primaryText,
                                secondaryText = secondaryText,
                                testTag = "confirm_password_input"
                            )

                            AnimatedVisibility(visible = !passwordError.isNullOrBlank()) {
                                Text(
                                    text = passwordError ?: "",
                                    color = SetupErrorRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            val confirmEnabled = confirmPassword.isNotBlank()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .appLockGlassSurface(
                                        shape = CircleShape,
                                        backdrop = setupBackdrop,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        fallbackBg = if (confirmEnabled) accentColor else accentColor.copy(alpha = 0.35f),
                                        fallbackBorder = Color.White.copy(alpha = 0.22f),
                                        accentBorder = if (confirmEnabled) accentColor.copy(alpha = 0.6f) else null
                                    )
                                    .background(
                                        if (confirmEnabled) accentColor.copy(alpha = 0.78f) else accentColor.copy(alpha = 0.26f),
                                        CircleShape
                                    )
                            ) {
                                Button(
                                    onClick = {
                                        if (confirmPassword == firstPassword) {
                                            passwordError = null
                                            haptics.play(Haptic.Success)
                                            onCompleteSetup(UnlockMethod.PASSWORD, confirmPassword)
                                        } else {
                                            haptics.play(Haptic.Error)
                                            passwordError = "Passwords do not match"
                                        }
                                    },
                                    enabled = confirmEnabled,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        disabledContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Confirm & Save", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun SetupMethodRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    enabled: Boolean,
    primaryText: Color,
    secondaryText: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.48f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryText
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = secondaryText
            )
        }
        if (enabled) {
            ThemedIcon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = secondaryText.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SetupPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    isError: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: LayerBackdrop?,
    accentColor: Color,
    primaryText: Color,
    secondaryText: Color,
    testTag: String
) {
    val isDarkOrAmoled = isDark || isAmoled
    var focused by remember { mutableStateOf(false) }
    val bg = if (isDarkOrAmoled) Color.White.copy(alpha = 0.08f) else Color.White
    val baseBorder = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> SetupErrorRed
            focused -> accentColor
            else -> baseBorder
        },
        animationSpec = tween(160),
        label = "SetupPwdBorder"
    )
    val fieldShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .appLockGlassSurface(
                shape = fieldShape,
                backdrop = backdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                fallbackBg = bg,
                fallbackBorder = baseBorder,
                accentBorder = if (focused || isError) borderColor else null
            )
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ThemedIcon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = if (isError) SetupErrorRed else accentColor,
            modifier = Modifier.size(19.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(text = placeholder, fontSize = 14.5.sp, color = secondaryText)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.5.sp, color = primaryText),
                cursorBrush = SolidColor(accentColor),
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
                    .testTag(testTag)
            )
        }
        IconButton(onClick = onToggleVisible) {
            ThemedIcon(
                imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                contentDescription = if (visible) "Hide password" else "Show password",
                tint = secondaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
