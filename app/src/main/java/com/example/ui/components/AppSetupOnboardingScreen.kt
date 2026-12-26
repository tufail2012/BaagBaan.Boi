package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Rectangle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.AppThemeMode
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticScopePreferences
import com.example.ui.theme.HapticStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.OnboardingPreferences
import com.example.ui.theme.PredefinedThemePalettes
import com.example.ui.theme.TouchSoundPreset
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.getAppDimBackgroundBrush
import kotlinx.coroutines.launch

private enum class OnboardingPermKind(
    val title: String,
    val reason: String,
    val icon: ImageVector,
    val tintHex: Long,
    val testTagPrefix: String
) {
    NOTIFICATIONS(
        title = "Notifications",
        reason = "Payment due alerts & seasonal orchard reminders",
        icon = Icons.Default.Notifications,
        tintHex = 0xFFF59E0B,
        testTagPrefix = "onboarding_perm_notifications"
    ),
    CAMERA(
        title = "Camera",
        reason = "Scan QR codes on digital receipts instantly",
        icon = Icons.Default.CameraAlt,
        tintHex = 0xFF0EA5E9,
        testTagPrefix = "onboarding_perm_camera"
    ),
    CONTACTS(
        title = "Contacts",
        reason = "1-tap farmer auto-fill & direct WhatsApp receipts",
        icon = Icons.Default.Contacts,
        tintHex = 0xFF10B981,
        testTagPrefix = "onboarding_perm_contacts"
    ),
    PHOTOS(
        title = "Photos & Media",
        reason = "Save digital receipts & pick custom wallpapers",
        icon = Icons.Default.PhotoLibrary,
        tintHex = 0xFF8B5CF6,
        testTagPrefix = "onboarding_perm_photos"
    )
}

private fun isPermissionGranted(context: Context, kind: OnboardingPermKind): Boolean {
    val perm = when (kind) {
        OnboardingPermKind.NOTIFICATIONS -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.POST_NOTIFICATIONS
            } else {
                return true
            }
        }
        OnboardingPermKind.CAMERA -> Manifest.permission.CAMERA
        OnboardingPermKind.CONTACTS -> Manifest.permission.READ_CONTACTS
        OnboardingPermKind.PHOTOS -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        }
    }
    return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
}

private fun manifestPermissionFor(kind: OnboardingPermKind): String? = when (kind) {
    OnboardingPermKind.NOTIFICATIONS ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.POST_NOTIFICATIONS else null
    OnboardingPermKind.CAMERA -> Manifest.permission.CAMERA
    OnboardingPermKind.CONTACTS -> Manifest.permission.READ_CONTACTS
    OnboardingPermKind.PHOTOS ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE
}

@Composable
fun AppSetupOnboardingScreen(
    themeMode: AppThemeMode,
    pureBlackEnabled: Boolean,
    selectedPaletteId: String?,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetPureBlackEnabled: (Boolean) -> Unit,
    onSelectPaletteId: (String?) -> Unit,
    onComplete: () -> Unit,
    isReplayFromSettings: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val wpActive = isWallpaperActiveFor(WallpaperScreen.APP_LOCK_AND_LOGIN, isDark = isDark, isAmoled = isAmoled)
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled
    val useRealGlass = !isMaterialLook &&
        isLiquidGlass &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)

    val onboardingBackdrop = rememberLayerBackdrop()
    val fallbackBrush = remember(accentColor, isDark, isAmoled) {
        getAppDimBackgroundBrush(accentColor = accentColor, isDark = isDark, isAmoled = isAmoled)
    }

    // Track live permission grant state
    var notificationsGranted by remember { mutableStateOf(isPermissionGranted(context, OnboardingPermKind.NOTIFICATIONS)) }
    var cameraGranted by remember { mutableStateOf(isPermissionGranted(context, OnboardingPermKind.CAMERA)) }
    var contactsGranted by remember { mutableStateOf(isPermissionGranted(context, OnboardingPermKind.CONTACTS)) }
    var photosGranted by remember { mutableStateOf(isPermissionGranted(context, OnboardingPermKind.PHOTOS)) }

    fun refreshPermissions() {
        notificationsGranted = isPermissionGranted(context, OnboardingPermKind.NOTIFICATIONS)
        cameraGranted = isPermissionGranted(context, OnboardingPermKind.CAMERA)
        contactsGranted = isPermissionGranted(context, OnboardingPermKind.CONTACTS)
        photosGranted = isPermissionGranted(context, OnboardingPermKind.PHOTOS)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted || isPermissionGranted(context, OnboardingPermKind.NOTIFICATIONS)
        if (notificationsGranted) haptics.play(Haptic.Success)
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted || isPermissionGranted(context, OnboardingPermKind.CAMERA)
        if (cameraGranted) haptics.play(Haptic.Success)
    }
    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        contactsGranted = granted || isPermissionGranted(context, OnboardingPermKind.CONTACTS)
        if (contactsGranted) haptics.play(Haptic.Success)
    }
    val photosLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        photosGranted = granted || isPermissionGranted(context, OnboardingPermKind.PHOTOS)
        if (photosGranted) haptics.play(Haptic.Success)
    }

    fun requestPermission(kind: OnboardingPermKind) {
        val perm = manifestPermissionFor(kind) ?: run {
            refreshPermissions()
            haptics.play(Haptic.Success)
            return
        }
        haptics.play(Haptic.Select)
        when (kind) {
            OnboardingPermKind.NOTIFICATIONS -> notificationsLauncher.launch(perm)
            OnboardingPermKind.CAMERA -> cameraLauncher.launch(perm)
            OnboardingPermKind.CONTACTS -> contactsLauncher.launch(perm)
            OnboardingPermKind.PHOTOS -> photosLauncher.launch(perm)
        }
    }

    val permissionStates = listOf(
        OnboardingPermKind.NOTIFICATIONS to notificationsGranted,
        OnboardingPermKind.CAMERA to cameraGranted,
        OnboardingPermKind.CONTACTS to contactsGranted,
        OnboardingPermKind.PHOTOS to photosGranted
    )
    val nextPendingPerm = permissionStates.firstOrNull { !it.second }?.first

    fun finishWizard() {
        OnboardingPreferences.setCompleted(context, true)
        haptics.play(Haptic.Success)
        onComplete()
    }

    BackHandler {
        if (pagerState.currentPage > 0) {
            haptics.play(Haptic.Tap)
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else if (isReplayFromSettings) {
            haptics.play(Haptic.Tap)
            onComplete()
        }
    }

    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val borderBrush = remember(isAmoled, isDark, accentColor, outlineVariant) {
        Brush.verticalGradient(
            when {
                isAmoled -> listOf(
                    Color.White.copy(alpha = 0.24f),
                    accentColor.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.08f)
                )
                isDark -> listOf(
                    Color.White.copy(alpha = 0.26f),
                    accentColor.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.07f)
                )
                else -> listOf(
                    Color.White.copy(alpha = 0.90f),
                    accentColor.copy(alpha = 0.14f),
                    outlineVariant.copy(alpha = 0.35f)
                )
            }
        )
    }

    val cardShape = remember { RoundedCornerShape(22.dp) }
    val pillShape = remember { RoundedCornerShape(percent = 50) }

    Box(modifier = modifier.fillMaxSize()) {
        // Closed background-only sibling captured for live optical Liquid Glass preview
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(onboardingBackdrop)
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
                        .background(fallbackBrush)
                )
                if (!isAmoled) {
                    val tertiaryAccent = MaterialTheme.colorScheme.tertiary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = if (isDark) 0.24f else 0.15f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.16f),
                                radius = size.minDimension * 0.72f
                            ),
                            center = Offset(size.width * 0.22f, size.height * 0.16f),
                            radius = size.minDimension * 0.72f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    tertiaryAccent.copy(alpha = if (isDark) 0.17f else 0.11f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.82f, size.height * 0.80f),
                                radius = size.minDimension * 0.66f
                            ),
                            center = Offset(size.width * 0.82f, size.height * 0.80f),
                            radius = size.minDimension * 0.66f
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header: animated liquid progress pill + Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("onboarding_progress_pills")
                ) {
                    repeat(3) { index ->
                        val isActive = index == pagerState.currentPage
                        val isDone = index < pagerState.currentPage
                        val width by animateDpAsState(
                            targetValue = if (isActive) 34.dp else 10.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 420f
                            ),
                            label = "ProgressPillWidth"
                        )
                        val color by animateColorAsState(
                            targetValue = when {
                                isActive -> accentColor
                                isDone -> accentColor.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.22f else 0.16f)
                            },
                            animationSpec = tween(220),
                            label = "ProgressPillColor"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(pillShape)
                                .background(color)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Step ${pagerState.currentPage + 1} of 3",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap)
                        finishWizard()
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = if (isReplayFromSettings) "Done" else "Skip",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            // Pager body
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) { page ->
                when (page) {
                    0 -> StepLookAndThemePage(
                        themeMode = themeMode,
                        pureBlackEnabled = pureBlackEnabled,
                        selectedPaletteId = selectedPaletteId,
                        isLiquidGlass = isLiquidGlass,
                        isMaterialLook = isMaterialLook,
                        useRealGlass = useRealGlass,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentColor = accentColor,
                        backdrop = onboardingBackdrop,
                        borderBrush = borderBrush,
                        cardShape = cardShape,
                        onSelectVisualStyle = { mode ->
                            haptics.play(Haptic.Select)
                            when (mode) {
                                0 -> {
                                    LiquidGlassPreference.setEnabled(context, true)
                                    MaterialLookPreference.setEnabled(context, false)
                                }
                                1 -> {
                                    MaterialLookPreference.setEnabled(context, true)
                                    LiquidGlassPreference.setEnabled(context, false)
                                }
                                else -> {
                                    LiquidGlassPreference.setEnabled(context, false)
                                    MaterialLookPreference.setEnabled(context, false)
                                }
                            }
                        },
                        onSelectThemeMode = { mode ->
                            haptics.play(Haptic.Select)
                            onSelectThemeMode(mode)
                        },
                        onTogglePureBlack = { enabled ->
                            haptics.play(if (enabled) Haptic.ToggleOn else Haptic.ToggleOff)
                            onSetPureBlackEnabled(enabled)
                        },
                        onSelectPalette = { paletteId ->
                            haptics.play(Haptic.Select)
                            onSelectPaletteId(paletteId)
                        }
                    )
                    1 -> StepHapticsAndSoundPage(
                        useRealGlass = useRealGlass,
                        isMaterialLook = isMaterialLook,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentColor = accentColor,
                        backdrop = onboardingBackdrop,
                        borderBrush = borderBrush,
                        cardShape = cardShape,
                        onToggleMasterHaptics = { enabled ->
                            DisplayPreferences.setHapticsEnabled(context, enabled)
                            if (enabled) {
                                haptics.play(Haptic.ToggleOn)
                            }
                        },
                        onSelectHapticStyle = { style ->
                            HapticScopePreferences.setHapticStyle(context, style)
                            if (!DisplayPreferences.hapticsEnabled) {
                                DisplayPreferences.setHapticsEnabled(context, true)
                            }
                            haptics.playStylePreview(Haptic.Select, style)
                        },
                        onSelectTouchSound = { preset ->
                            HapticScopePreferences.setTouchSoundPreset(context, preset)
                            if (preset != TouchSoundPreset.NONE) {
                                haptics.playSoundPreview(preset)
                            } else {
                                haptics.play(Haptic.Tap)
                            }
                        }
                    )
                    else -> StepPermissionsPage(
                        permissionStates = permissionStates,
                        useRealGlass = useRealGlass,
                        isMaterialLook = isMaterialLook,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentColor = accentColor,
                        backdrop = onboardingBackdrop,
                        borderBrush = borderBrush,
                        cardShape = cardShape,
                        onRequestPermission = ::requestPermission
                    )
                }
            }

            // Bottom sticky action bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                if (pagerState.currentPage < 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    haptics.play(Haptic.Tap)
                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(0.9.dp, borderBrush),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("onboarding_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Previous step",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Back",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Button(
                            onClick = {
                                haptics.play(Haptic.Select)
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Text(
                                text = "Next",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    haptics.play(Haptic.Tap)
                                    scope.launch { pagerState.animateScrollToPage(1) }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(0.9.dp, borderBrush),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("onboarding_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Previous step",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            if (nextPendingPerm != null) {
                                OutlinedButton(
                                    onClick = { requestPermission(nextPendingPerm) },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("onboarding_allow_next_button")
                                ) {
                                    Text(
                                        text = "Allow Next",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        maxLines = 1
                                    )
                                }
                            }

                            Button(
                                onClick = { finishWizard() },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("onboarding_get_started_button")
                            ) {
                                Text(
                                    text = if (isReplayFromSettings) "Finish" else "Get Started",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        if (nextPendingPerm != null && !isReplayFromSettings) {
                            TextButton(
                                onClick = { finishWizard() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_skip_for_now_button")
                            ) {
                                Text(
                                    text = "Skip for Now",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingGlassCard(
    useRealGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop,
    borderBrush: Brush,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val activeBorder = if (isSelected) {
        Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.72f)))
    } else {
        borderBrush
    }
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                when {
                    useRealGlass -> Modifier
                        .recordsLiquidGlass(
                            backdrop = backdrop,
                            shape = shape,
                            area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                        )
                        .background(
                            color = when {
                                isSelected -> accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.11f)
                                isAmoled -> Color.White.copy(alpha = 0.05f)
                                isDark -> Color(0xFF141923).copy(alpha = 0.34f)
                                else -> Color.White.copy(alpha = 0.56f)
                            },
                            shape = shape
                        )
                        .border(if (isSelected) 1.5.dp else 0.85.dp, activeBorder, shape)
                    isMaterialLook -> Modifier
                        .material3SoftBlurSurface(
                            backdrop = backdrop,
                            shape = shape,
                            blurRadius = 20.dp,
                            darkAlpha = if (isAmoled) 0.82f else 0.72f,
                            lightAlpha = 0.86f
                        )
                        .then(
                            if (isSelected) {
                                Modifier.background(
                                    accentColor.copy(alpha = if (isDark || isAmoled) 0.12f else 0.08f),
                                    shape
                                )
                            } else Modifier
                        )
                        .border(if (isSelected) 1.5.dp else 0.85.dp, activeBorder, shape)
                    else -> Modifier
                        .background(
                            color = when {
                                isSelected -> accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.09f)
                                isAmoled -> Color(0xFF111317)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            shape = shape
                        )
                        .border(if (isSelected) 1.5.dp else 0.85.dp, activeBorder, shape)
                }
            )
    ) {
        content()
    }
}

@Composable
private fun StepLookAndThemePage(
    themeMode: AppThemeMode,
    pureBlackEnabled: Boolean,
    selectedPaletteId: String?,
    isLiquidGlass: Boolean,
    isMaterialLook: Boolean,
    useRealGlass: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    backdrop: Backdrop,
    borderBrush: Brush,
    cardShape: RoundedCornerShape,
    onSelectVisualStyle: (Int) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onTogglePureBlack: (Boolean) -> Unit,
    onSelectPalette: (String?) -> Unit
) {
    val activeStyleIndex = when {
        isLiquidGlass && !isMaterialLook -> 0
        isMaterialLook -> 1
        else -> 2
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Choose Your Look & Theme",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Every choice previews live right on this screen.",
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Visual Style cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "VISUAL STYLE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            VisualStyleChoiceCard(
                title = "Liquid Glass",
                subtitle = "Optical frosted refraction",
                badge = "Recommended",
                icon = Icons.Default.BlurOn,
                selected = activeStyleIndex == 0,
                useRealGlass = useRealGlass,
                isMaterialLook = isMaterialLook,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor,
                backdrop = backdrop,
                borderBrush = borderBrush,
                shape = cardShape,
                testTag = "onboarding_style_liquid_glass",
                onClick = { onSelectVisualStyle(0) }
            )

            VisualStyleChoiceCard(
                title = "Material 3 Soft Blur",
                subtitle = "Clean translucent Material You",
                badge = null,
                icon = Icons.Default.Layers,
                selected = activeStyleIndex == 1,
                useRealGlass = useRealGlass,
                isMaterialLook = isMaterialLook,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor,
                backdrop = backdrop,
                borderBrush = borderBrush,
                shape = cardShape,
                testTag = "onboarding_style_material_blur",
                onClick = { onSelectVisualStyle(1) }
            )

            VisualStyleChoiceCard(
                title = "Pure Flat",
                subtitle = "Crisp solid high-contrast surfaces",
                badge = null,
                icon = Icons.Default.Rectangle,
                selected = activeStyleIndex == 2,
                useRealGlass = useRealGlass,
                isMaterialLook = isMaterialLook,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor,
                backdrop = backdrop,
                borderBrush = borderBrush,
                shape = cardShape,
                testTag = "onboarding_style_pure_flat",
                onClick = { onSelectVisualStyle(2) }
            )
        }

        // Theme mode pills + Pure Black (AMOLED) toggle
        OnboardingGlassCard(
            useRealGlass = useRealGlass,
            isMaterialLook = isMaterialLook,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            borderBrush = borderBrush,
            shape = cardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "THEME MODE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val effectiveSelectedMode = if (themeMode == AppThemeMode.AMOLED) AppThemeMode.DARK else themeMode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppThemeMode.SYSTEM to "System",
                        AppThemeMode.LIGHT to "Light",
                        AppThemeMode.DARK to "Dark"
                    ).forEach { (mode, label) ->
                        val selected = effectiveSelectedMode == mode
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.08f else 0.06f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectThemeMode(mode) }
                                .testTag("onboarding_theme_${mode.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pure Black (AMOLED)",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "True pitch-black backgrounds in dark mode",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    GlassRefractToggle(
                        checked = pureBlackEnabled || themeMode == AppThemeMode.AMOLED,
                        onCheckedChange = onTogglePureBlack,
                        activeColor = accentColor,
                        modifier = Modifier.testTag("onboarding_amoled_toggle")
                    )
                }
            }
        }

        // Accent color swatches
        OnboardingGlassCard(
            useRealGlass = useRealGlass,
            isMaterialLook = isMaterialLook,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            borderBrush = borderBrush,
            shape = cardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ACCENT COLOR",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PredefinedThemePalettes.forEach { palette ->
                        val swatchColor = remember(palette.id, isDark, isAmoled) {
                            palette.getPrimary(isDark = isDark, isAmoled = isAmoled)
                        }
                        val isSelected = selectedPaletteId.equals(palette.id, ignoreCase = true) ||
                            (selectedPaletteId == null && palette.id == "apple_bloom" && !isMaterialLook)
                        val shortName = palette.name.substringAfter(". ").substringBefore(" ")
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectPalette(palette.id) }
                                .padding(4.dp)
                                .testTag("onboarding_swatch_${palette.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.5.dp,
                                        color = if (isSelected) {
                                            if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                                        } else {
                                            Color.White.copy(alpha = 0.55f)
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected palette",
                                        tint = if (palette.id == "black_and_white" || palette.id == "monochrome") Color.White else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = shortName,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun VisualStyleChoiceCard(
    title: String,
    subtitle: String,
    badge: String?,
    icon: ImageVector,
    selected: Boolean,
    useRealGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    backdrop: Backdrop,
    borderBrush: Brush,
    shape: RoundedCornerShape,
    testTag: String,
    onClick: () -> Unit
) {
    OnboardingGlassCard(
        useRealGlass = useRealGlass,
        isMaterialLook = isMaterialLook,
        isDark = isDark,
        isAmoled = isAmoled,
        backdrop = backdrop,
        borderBrush = borderBrush,
        shape = shape,
        isSelected = selected,
        accentColor = accentColor,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (selected) accentColor.copy(alpha = if (isDark || isAmoled) 0.28f else 0.16f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = accentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)
                        ) {
                            Text(
                                text = badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) accentColor else Color.Transparent)
                    .border(
                        width = if (selected) 0.dp else 1.5.dp,
                        color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHapticsAndSoundPage(
    useRealGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    backdrop: Backdrop,
    borderBrush: Brush,
    cardShape: RoundedCornerShape,
    onToggleMasterHaptics: (Boolean) -> Unit,
    onSelectHapticStyle: (HapticStyle) -> Unit,
    onSelectTouchSound: (TouchSoundPreset) -> Unit
) {
    val masterEnabled = DisplayPreferences.hapticsEnabled
    val currentStyle = HapticScopePreferences.hapticStyle
    val currentSound = HapticScopePreferences.touchSoundPreset

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Feel, Haptics & Touch Sound",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Tap any pill below to feel or hear a live preview.",
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Master Haptics toggle card
        OnboardingGlassCard(
            useRealGlass = useRealGlass,
            isMaterialLook = isMaterialLook,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            borderBrush = borderBrush,
            shape = cardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Haptic Feedback",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (masterEnabled) "Crisp tactile pulses on taps & switches" else "Vibration feedback is off",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                GlassRefractToggle(
                    checked = masterEnabled,
                    onCheckedChange = onToggleMasterHaptics,
                    activeColor = accentColor,
                    modifier = Modifier.testTag("onboarding_master_haptics_toggle")
                )
            }
        }

        // Haptic Style pills (4 styles)
        OnboardingGlassCard(
            useRealGlass = useRealGlass,
            isMaterialLook = isMaterialLook,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            borderBrush = borderBrush,
            shape = cardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "HAPTIC STYLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val styles = HapticStyle.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    styles.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { style ->
                                val selected = currentStyle == style
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.08f else 0.05f),
                                    border = BorderStroke(
                                        width = if (selected) 1.dp else 0.75.dp,
                                        color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectHapticStyle(style) }
                                        .testTag("onboarding_haptic_${style.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = style.displayName,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = style.subtitle,
                                            fontSize = 10.5.sp,
                                            color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Touch Sound selector
        OnboardingGlassCard(
            useRealGlass = useRealGlass,
            isMaterialLook = isMaterialLook,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            borderBrush = borderBrush,
            shape = cardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "TOUCH SOUND",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TouchSoundPreset.entries.forEach { preset ->
                    val selected = currentSound == preset
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            accentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.13f)
                        } else {
                            Color.Transparent
                        },
                        border = BorderStroke(
                            width = if (selected) 1.dp else 0.6.dp,
                            color = if (selected) accentColor.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTouchSound(preset) }
                            .testTag("onboarding_sound_${preset.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (preset == TouchSoundPreset.NONE) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.displayName,
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = preset.subtitle,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected sound",
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun StepPermissionsPage(
    permissionStates: List<Pair<OnboardingPermKind, Boolean>>,
    useRealGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    backdrop: Backdrop,
    borderBrush: Brush,
    cardShape: RoundedCornerShape,
    onRequestPermission: (OnboardingPermKind) -> Unit
) {
    val emeraldColor = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Permissions",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Allow only what you need — you can change these anytime in Settings.",
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        permissionStates.forEach { (kind, granted) ->
            val iconTint = Color(kind.tintHex)
            OnboardingGlassCard(
                useRealGlass = useRealGlass,
                isMaterialLook = isMaterialLook,
                isDark = isDark,
                isAmoled = isAmoled,
                backdrop = backdrop,
                borderBrush = borderBrush,
                shape = cardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${kind.testTagPrefix}_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(iconTint.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = kind.icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = kind.title,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = kind.reason,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (granted) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = emeraldColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.13f),
                            border = BorderStroke(0.75.dp, emeraldColor.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("${kind.testTagPrefix}_allowed_badge")
                        ) {
                            Text(
                                text = "Allowed ✓",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = emeraldColor,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = { onRequestPermission(kind) },
                            shape = RoundedCornerShape(percent = 50),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("${kind.testTagPrefix}_allow_button")
                        ) {
                            Text(
                                text = "Allow",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        val allowedCount = permissionStates.count { it.second }
        Text(
            text = "$allowedCount of ${permissionStates.size} permissions enabled",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (allowedCount == permissionStates.size) emeraldColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))
    }
}
