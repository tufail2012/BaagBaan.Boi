package com.example.ui.components.security

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.unit.Dp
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
import com.example.ui.components.isGlassSupported
import com.example.ui.components.isWallpaperActiveFor
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay

/**
 * Shared 3-mode optical glass surface helper for App Lock and all its sub-tabs/sub-screens.
 * [backdrop] MUST always come from a strictly closed background-only sibling Box (or in-window
 * backdrop inside Dialog/ModalBottomSheet) — never an ancestor of the consumer.
 */
@Composable
internal fun Modifier.appLockGlassSurface(
    shape: CornerBasedShape,
    backdrop: LayerBackdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    area: LiquidGlassArea = LiquidGlassArea.DASHBOARD_AND_TOOLS,
    fallbackBg: Color = if (isDark || isAmoled) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.90f),
    fallbackBorder: Color = if (isDark || isAmoled) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f),
    borderWidth: Dp = 0.75.dp,
    accentBorder: Color? = null,
    isMenu: Boolean = false
): Modifier {
    val isMaterialLook = MaterialLookPreference.enabled
    val useRealGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(area) &&
        backdrop != null

    return when {
        useRealGlass && backdrop != null -> {
            val rimBrush = if (accentBorder != null) {
                Brush.verticalGradient(colors = listOf(accentBorder, accentBorder.copy(alpha = 0.55f)))
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.34f else 0.80f),
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.10f else 0.30f),
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.04f else 0.16f)
                    )
                )
            }
            this
                .clip(shape)
                .liquidGlassNav(
                    shape = shape,
                    backdrop = backdrop,
                    isMenu = isMenu,
                    area = area
                )
                .border(width = if (accentBorder != null) 1.25.dp else 0.85.dp, brush = rimBrush, shape = shape)
        }
        isMaterialLook && backdrop != null -> {
            this
                .material3SoftBlurSurface(
                    backdrop = backdrop,
                    shape = shape,
                    blurRadius = 22.dp,
                    darkAlpha = 0.66f,
                    lightAlpha = 0.76f
                )
                .then(
                    if (accentBorder != null) Modifier.border(1.25.dp, accentBorder, shape) else Modifier
                )
        }
        else -> {
            this
                .clip(shape)
                .background(fallbackBg, shape)
                .border(
                    width = if (accentBorder != null) 1.25.dp else borderWidth,
                    color = accentBorder ?: fallbackBorder,
                    shape = shape
                )
        }
    }
}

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
    var isUnlockingSuccess by remember { mutableStateOf(false) }
    var isPinErrorAnimating by remember { mutableStateOf(false) }
    var showMethodPicker by remember { mutableStateOf(false) }

    LaunchedEffect(isUnlockingSuccess) {
        if (isUnlockingSuccess) {
            delay(300L)
            appLockManager.unlockApp()
        }
    }

    LaunchedEffect(isPinErrorAnimating) {
        if (isPinErrorAnimating) {
            delay(400L)
            enteredPin = ""
            isPinErrorAnimating = false
        }
    }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (isUnlockingSuccess) 0f else 1f,
        animationSpec = tween(durationMillis = 280),
        label = "AppLockOverlayAlpha"
    )
    val overlayScale by animateFloatAsState(
        targetValue = if (isUnlockingSuccess) 1.04f else 1f,
        animationSpec = tween(durationMillis = 280),
        label = "AppLockOverlayScale"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (isUnlockingSuccess) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "AppLockEmblemScale"
    )
    val emblemIconTint by animateColorAsState(
        targetValue = when {
            isUnlockingSuccess -> LockEmerald
            !errorMessage.isNullOrBlank() -> LockErrorRed
            else -> accentColor
        },
        animationSpec = tween(durationMillis = 180),
        label = "AppLockEmblemTint"
    )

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
    val appLockPaintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val appLockBackdrop = rememberLayerBackdrop(onDraw = appLockPaintBackdrop)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = overlayAlpha
                scaleX = overlayScale
                scaleY = overlayScale
            }
            .background(paintBgColor)
    ) {
        // Strictly CLOSED background-only sibling Box feeding appLockBackdrop (zero cyclic RenderNode risk)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(appLockBackdrop)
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
                        .fillMaxSize()
                        .background(pageBg)
                        .drawBehind {
                            val glowCenter = Offset(size.width * 0.5f, size.height * 0.22f)
                            val glowRadius = size.minDimension * 0.62f
                            val glowAlpha = if (isAmoled) 0.16f else if (isDark) 0.22f else 0.14f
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
                            val lowCenter = Offset(size.width * 0.78f, size.height * 0.80f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(LockPurple.copy(alpha = if (isAmoled) 0.10f else if (isDark) 0.14f else 0.08f), Color.Transparent),
                                    center = lowCenter,
                                    radius = size.minDimension * 0.55f
                                ),
                                center = lowCenter,
                                radius = size.minDimension * 0.55f
                            )
                        }
                )
            }
        }

        // Foreground sibling Box — strictly AFTER the closed background Box
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                        .appLockGlassSurface(
                            shape = CircleShape,
                            backdrop = appLockBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            fallbackBg = if (isUnlockingSuccess) LockEmerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f) else emblemBg,
                            fallbackBorder = emblemBorder,
                            accentBorder = when {
                                isUnlockingSuccess -> LockEmerald.copy(alpha = 0.70f)
                                !errorMessage.isNullOrBlank() -> LockErrorRed.copy(alpha = 0.65f)
                                else -> null
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = isUnlockingSuccess,
                        transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                        label = "AppLockIconMorph"
                    ) { unlocked ->
                        ThemedIcon(
                            imageVector = if (unlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = if (unlocked) "App Unlocked" else "App Locked",
                            tint = emblemIconTint,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "BaagBaan Boi",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedContent(
                    targetState = statusText to (!errorMessage.isNullOrBlank()),
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                    label = "LockStatusSubtitle"
                ) { (text, isErr) ->
                    if (isErr) {
                        Box(
                            modifier = Modifier
                                .appLockGlassSurface(
                                    shape = CircleShape,
                                    backdrop = appLockBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    fallbackBg = LockErrorRed.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f),
                                    fallbackBorder = LockErrorRed.copy(alpha = 0.45f),
                                    accentBorder = LockErrorRed.copy(alpha = 0.55f)
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LockErrorRed,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = secondaryText,
                            textAlign = TextAlign.Center
                        )
                    }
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
                                        .appLockGlassSurface(
                                            shape = CircleShape,
                                            backdrop = appLockBackdrop,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            fallbackBg = emblemBg,
                                            fallbackBorder = emblemBorder
                                        )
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
                                        .appLockGlassSurface(
                                            shape = CircleShape,
                                            backdrop = appLockBackdrop,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            fallbackBg = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f),
                                            fallbackBorder = accentColor.copy(alpha = 0.28f),
                                            accentBorder = accentColor.copy(alpha = 0.35f)
                                        )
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
                                    if (isUnlockingSuccess || isPinErrorAnimating) return@PinKeypadView
                                    errorMessage = null
                                    enteredPin = newPin
                                    if (newPin.length == 4) {
                                        if (appLockManager.verifyCredential(newPin)) {
                                            errorMessage = null
                                            haptics.play(Haptic.Success)
                                            isUnlockingSuccess = true
                                        } else {
                                            errorMessage = "Incorrect PIN"
                                            isPinErrorAnimating = true
                                        }
                                    }
                                },
                                errorMessage = errorMessage,
                                isSuccess = isUnlockingSuccess,
                                onBiometricClick = if (BiometricHelper.isBiometricAvailable(context)) {
                                    { if (!isUnlockingSuccess) triggerBiometricPrompt() }
                                } else null,
                                backdrop = appLockBackdrop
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
                                errorMessage = errorMessage,
                                backdrop = appLockBackdrop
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
                                errorMessage = errorMessage,
                                backdrop = appLockBackdrop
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
                        .appLockGlassSurface(
                            shape = CircleShape,
                            backdrop = appLockBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            area = LiquidGlassArea.NAV_AND_HEADER,
                            fallbackBg = pillBg,
                            fallbackBorder = pillBorder
                        )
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
