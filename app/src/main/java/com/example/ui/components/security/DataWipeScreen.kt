package com.example.ui.components.security

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppDatabase
import com.example.data.DataWipeManager
import com.example.data.WipeDataCategory
import com.example.security.AppLockManager
import com.example.security.UnlockMethod
import com.example.ui.AppThemeMode
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosSwipeBack
import com.example.ui.components.GlassRefractToggle
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.LocalAppGlassHazeState
import com.example.ui.components.LocalDropdownGlassBackdrop
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop as vendoredLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberVendoredLayerBackdrop
import com.example.ui.components.isWallpaperActiveFor
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.util.SafeFirebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private val CrimsonDanger = Color(0xFFFF3B30)

private enum class WipeAuthMode {
    EMAIL_PASSWORD,
    BIOMETRIC_ONLY,
    BIOMETRIC_OR_APP_LOCK,
    APP_LOCK,
    WIPE_PIN_SETUP,
    WIPE_PIN_VERIFY
}

@Composable
fun DataWipeScreen(
    appLockManager: AppLockManager,
    themeMode: AppThemeMode,
    currentUserEmail: String? = null,
    customPaletteColor: Color? = null,
    onBackupFirst: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val db = remember(context) { AppDatabase.getDatabase(context.applicationContext) }

    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == AppThemeMode.AMOLED ||
        (isDark && MaterialTheme.colorScheme.background == Color(0xFF000000))
    val pageBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val wpActive = isWallpaperActiveFor(WallpaperScreen.SETTINGS, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else pageBgColor
    val accentTint = customPaletteColor ?: MaterialTheme.colorScheme.primary

    val isAppLockEnabled by appLockManager.isAppLockEnabled.collectAsState()
    val currentUnlockMethod by appLockManager.currentUnlockMethod.collectAsState()

    var categoryCounts by remember { mutableStateOf<Map<WipeDataCategory, Int>>(emptyMap()) }
    var isLoadingCounts by remember { mutableStateOf(true) }
    var selectedCategories by remember { mutableStateOf<Set<WipeDataCategory>>(emptySet()) }
    var alsoEraseCloud by remember { mutableStateOf(true) }

    val wipePinStore = remember(context) { WipePinStore(context.applicationContext) }
    var hasWipePin by remember { mutableStateOf(wipePinStore.hasPin()) }
    var canUseDeviceBiometric by remember { mutableStateOf(canAuthenticateDeviceLockForWipe(context)) }

    var showAuthDialog by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var isWiping by remember { mutableStateOf(false) }
    var authInput by remember { mutableStateOf("") }
    var authConfirmPin by remember { mutableStateOf("") }
    var showPasswordText by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authNotice by remember { mutableStateOf<String?>(null) }

    val firebaseUser = remember(showAuthDialog) { SafeFirebase.auth?.currentUser }
    val resolvedEmail = remember(firebaseUser, currentUserEmail) {
        firebaseUser?.email?.takeIf { it.isNotBlank() }
            ?: currentUserEmail?.takeIf { it.isNotBlank() }
    }
    val isEmailPasswordUser = remember(firebaseUser) {
        firebaseUser?.providerData?.any {
            it.providerId == EmailAuthProvider.PROVIDER_ID
        } == true && !firebaseUser.email.isNullOrBlank()
    }
    val isGoogleSignInUser = remember(firebaseUser, isEmailPasswordUser) {
        firebaseUser?.providerData?.any {
            it.providerId == GoogleAuthProvider.PROVIDER_ID
        } == true && !isEmailPasswordUser
    }
    val hasAppLockCredential = remember(isAppLockEnabled, currentUnlockMethod) {
        isAppLockEnabled && currentUnlockMethod != UnlockMethod.BIOMETRIC
    }
    val authMode = remember(isEmailPasswordUser, canUseDeviceBiometric, hasAppLockCredential, hasWipePin) {
        when {
            isEmailPasswordUser -> WipeAuthMode.EMAIL_PASSWORD
            canUseDeviceBiometric && hasAppLockCredential -> WipeAuthMode.BIOMETRIC_OR_APP_LOCK
            canUseDeviceBiometric -> WipeAuthMode.BIOMETRIC_ONLY
            hasAppLockCredential -> WipeAuthMode.APP_LOCK
            hasWipePin -> WipeAuthMode.WIPE_PIN_VERIFY
            else -> WipeAuthMode.WIPE_PIN_SETUP
        }
    }

    LaunchedEffect(Unit) {
        categoryCounts = DataWipeManager.loadCategoryCounts(db)
        isLoadingCounts = false
    }

    BackHandler(enabled = !isWiping) {
        if (showAuthDialog) {
            if (!isVerifying) {
                showAuthDialog = false
                authInput = ""
                authConfirmPin = ""
                authError = null
                authNotice = null
            }
        } else {
            onBack()
        }
    }

    val listState = rememberLazyListState()
    val hazeState = remember { HazeState() }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val pageGlassBackdrop = rememberVendoredLayerBackdrop(onDraw = paintBackdrop)
    val pageCardsKyantBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val isHeaderScrolled by rememberIsLargeTitleCollapsed(listState)
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val allCategories = remember { WipeDataCategory.entries }
    val allSelected = selectedCategories.size == allCategories.size

    fun executeVerifiedWipe() {
        val targets = selectedCategories
        val wipeCloud = alsoEraseCloud
        showAuthDialog = false
        authInput = ""
        authConfirmPin = ""
        authError = null
        authNotice = null
        isWiping = true

        scope.launch {
            try {
                val result = DataWipeManager.executePermanentWipe(
                    context = context.applicationContext,
                    db = db,
                    selectedCategories = targets,
                    alsoDeleteCloud = wipeCloud
                )
                categoryCounts = DataWipeManager.loadCategoryCounts(db)
                selectedCategories = emptySet()
                haptics.play(Haptic.Success, HapticArea.BUTTONS_AND_ACTIONS)
                val message = when {
                    result.errorMessage != null ->
                        "Erased ${result.localCategoriesWiped} categories with some warnings"
                    result.cloudPartialFailure ->
                        "Device data erased. Some cloud items require internet retry."
                    result.cloudUnavailable && wipeCloud ->
                        "Device data erased (cloud unavailable or signed out)"
                    else ->
                        "Selected data permanently erased from device & database"
                }
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                Toast.makeText(
                    context,
                    "Failed to erase data: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isWiping = false
            }
        }
    }

    fun triggerBiometricVerification() {
        if (isVerifying || isWiping) return
        val activity = context.findFragmentActivity()
        if (activity == null) {
            canUseDeviceBiometric = false
            haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
            authError = "Device lock prompt unavailable — please use an alternative method"
            return
        }
        authError = null
        authNotice = null
        val launched = launchDataWipeBiometricPrompt(
            activity = activity,
            onAuthenticated = {
                executeVerifiedWipe()
            },
            onFailed = {
                haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                authError = "Identity not recognized — try again"
            },
            onError = { errMsg ->
                haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                authError = errMsg
            }
        )
        if (!launched) {
            canUseDeviceBiometric = false
        }
    }

    fun submitAuthAndWipe() {
        if (isVerifying || isWiping) return
        val input = authInput
        val trimmed = input.trim()
        authNotice = null

        when (authMode) {
            WipeAuthMode.EMAIL_PASSWORD -> {
                if (trimmed.isEmpty()) {
                    haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                    authError = "Enter your account password to confirm"
                    return
                }
                val user = SafeFirebase.auth?.currentUser
                val email = user?.email
                if (user == null || email.isNullOrBlank()) {
                    haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                    authError = "Unable to verify account — please sign in again"
                    return
                }
                authError = null
                isVerifying = true
                scope.launch {
                    try {
                        val credential = EmailAuthProvider.getCredential(email, input)
                        withContext(Dispatchers.IO) {
                            user.reauthenticate(credential).await()
                        }
                        isVerifying = false
                        executeVerifiedWipe()
                    } catch (e: CancellationException) {
                        isVerifying = false
                        throw e
                    } catch (_: Exception) {
                        isVerifying = false
                        haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                        authError = "Incorrect password — deletion cancelled"
                    }
                }
            }

            WipeAuthMode.BIOMETRIC_ONLY -> {
                triggerBiometricVerification()
            }

            WipeAuthMode.BIOMETRIC_OR_APP_LOCK,
            WipeAuthMode.APP_LOCK -> {
                if (trimmed.isEmpty()) {
                    haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                    authError = "Enter your App Lock credential to confirm"
                    return
                }
                val ok = appLockManager.verifyCredential(input) || appLockManager.verifyCredential(trimmed)
                if (ok) {
                    authError = null
                    executeVerifiedWipe()
                } else {
                    haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                    authError = "Incorrect App Lock credential — deletion cancelled"
                }
            }

            WipeAuthMode.WIPE_PIN_SETUP -> {
                val confirmTrimmed = authConfirmPin.trim()
                when {
                    !wipePinStore.isValidPinFormat(trimmed) -> {
                        haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                        authError = "Wipe PIN must be 4 to 6 digits"
                    }
                    trimmed != confirmTrimmed -> {
                        haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                        authError = "PIN entries do not match"
                    }
                    wipePinStore.savePin(trimmed) -> {
                        hasWipePin = true
                        authInput = ""
                        authConfirmPin = ""
                        authError = null
                        haptics.play(Haptic.Success, HapticArea.BUTTONS_AND_ACTIONS)
                        authNotice = "Wipe PIN saved. Enter it now to confirm erasing data."
                    }
                    else -> {
                        haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                        authError = "Unable to save Wipe PIN — please try again"
                    }
                }
            }

            WipeAuthMode.WIPE_PIN_VERIFY -> {
                if (!wipePinStore.isValidPinFormat(trimmed)) {
                    haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                    authError = "Enter your 4–6 digit Wipe Security PIN"
                    return
                }
                if (wipePinStore.verifyPin(trimmed)) {
                    authError = null
                    executeVerifiedWipe()
                } else {
                    haptics.play(Haptic.Error, HapticArea.BUTTONS_AND_ACTIONS)
                    authError = "Incorrect Wipe PIN — deletion cancelled"
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .iosSwipeBack(enabled = !isWiping, onBack = onBack)
            .background(paintBgColor)
    ) {
        // Strictly closed sibling background Box for optical Liquid Glass cards.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .vendoredLayerBackdrop(pageGlassBackdrop)
                .layerBackdrop(pageCardsKyantBackdrop)
        ) {
            if (wpActive) {
                PremiumGlassAmbientBackdrop(
                    accentColor = accentTint,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    screen = WallpaperScreen.SETTINGS
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(pageBgColor)
                )
            }
        }

        // Foreground capture container for top blur scrim and MorphAlertDialog backdrop.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.SETTINGS,
                LocalSettingsGlassBackdrop provides pageGlassBackdrop,
                LocalDropdownGlassBackdrop provides pageCardsKyantBackdrop,
                LocalAppGlassHazeState provides hazeState
            ) {
                DisablePlatformOverscroll {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .iosElasticOverscroll(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberIosLargeTitleContentTopPadding(),
                            bottom = navBarBottomPadding + 112.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "large_title") {
                            IosLargeTitleBlock(
                                title = "Erase Data",
                                subtitle = "Permanently wipe selected or all records",
                                isCollapsed = isHeaderScrolled,
                                titleTestTag = "data_wipe_large_title"
                            )
                        }

                        // Red-tinted glass warning banner with Backup First action
                        item(key = "warning_banner") {
                            val bannerShape = appCardShape()
                            val bannerTint = CrimsonDanger.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)
                            val bannerBorder = CrimsonDanger.copy(alpha = if (isDark || isAmoled) 0.40f else 0.28f)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(bannerShape)
                                    .background(bannerTint, bannerShape)
                                    .border(BorderStroke(0.9.dp, bannerBorder), bannerShape)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(CrimsonDanger.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = "Permanent deletion warning",
                                            tint = CrimsonDanger,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Permanent & Irreversible",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CrimsonDanger
                                        )
                                        Text(
                                            text = "Erased categories are removed permanently and bypass the Recycle Bin. Save a backup before wiping important records.",
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        onBackupFirst()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CrimsonDanger.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = if (isDark || isAmoled) Color(0xFFFF8A80) else Color(0xFFC62828)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("data_wipe_backup_first_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Backup First",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // Select All / Clear Selection header row
                        item(key = "selection_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "SELECT DATA CATEGORIES",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Surface(
                                    onClick = {
                                        haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                        selectedCategories = if (allSelected) {
                                            emptySet()
                                        } else {
                                            allCategories.toSet()
                                        }
                                    },
                                    shape = RoundedCornerShape(percent = 50),
                                    color = CrimsonDanger.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("data_wipe_select_all_pill")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (allSelected) "Clear Selection" else "Select All",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CrimsonDanger
                                        )
                                    }
                                }
                            }
                        }

                        // Grouped Liquid Glass checklist of all 7 categories
                        item(key = "categories_group") {
                            SettingsInsetGroup(
                                isAmoled = isAmoled,
                                isDark = isDark
                            ) {
                                allCategories.forEachIndexed { index, category ->
                                    val isSelected = category in selectedCategories
                                    val count = categoryCounts[category] ?: 0
                                    WipeCategoryRow(
                                        category = category,
                                        count = count,
                                        isLoadingCount = isLoadingCounts,
                                        isSelected = isSelected,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onToggle = {
                                            haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                            selectedCategories = if (isSelected) {
                                                selectedCategories - category
                                            } else {
                                                selectedCategories + category
                                            }
                                        }
                                    )
                                    if (index < allCategories.lastIndex) {
                                        SettingsInsetDivider()
                                    }
                                }
                            }
                        }

                        // Cloud database deletion toggle
                        item(key = "cloud_option") {
                            val isCloudSignedIn = !resolvedEmail.isNullOrBlank() || SafeFirebase.auth?.currentUser != null
                            SettingsInsetGroup(
                                title = "Cloud Sync",
                                isAmoled = isAmoled,
                                isDark = isDark
                            ) {
                                SettingsInsetRow(
                                    icon = if (alsoEraseCloud) Icons.Default.CloudSync else Icons.Default.CloudOff,
                                    tileColor = if (alsoEraseCloud) Color(0xFFFF3B30) else Color(0xFF8E8E93),
                                    title = "Also erase from Cloud Database (Firebase)",
                                    subtitle = if (isCloudSignedIn) {
                                        "Removes matching records under your account"
                                    } else {
                                        "Sign in required to erase cloud copies"
                                    },
                                    trailingContent = {
                                        GlassRefractToggle(
                                            checked = alsoEraseCloud,
                                            onCheckedChange = { alsoEraseCloud = it },
                                            description = "Also erase from Cloud Database",
                                            activeColor = CrimsonDanger,
                                            backdrop = pageCardsKyantBackdrop,
                                            modifier = Modifier.testTag("data_wipe_cloud_toggle")
                                        )
                                    },
                                    onClick = { alsoEraseCloud = !alsoEraseCloud },
                                    testTag = "data_wipe_cloud_row"
                                )
                            }
                        }

                        item(key = "security_note") {
                            Text(
                                text = when (authMode) {
                                    WipeAuthMode.EMAIL_PASSWORD ->
                                        "Your account password (or device lock) will be verified before any data is erased."
                                    WipeAuthMode.BIOMETRIC_ONLY,
                                    WipeAuthMode.BIOMETRIC_OR_APP_LOCK ->
                                        "Your fingerprint, face, or device screen lock will be verified before any data is erased."
                                    WipeAuthMode.APP_LOCK ->
                                        "Your App Lock credential will be verified before any data is erased."
                                    WipeAuthMode.WIPE_PIN_SETUP ->
                                        "You will be prompted to set and confirm a 4–6 digit Wipe Security PIN before erasing data."
                                    WipeAuthMode.WIPE_PIN_VERIFY ->
                                        "Your 4–6 digit Wipe Security PIN will be verified before any data is erased."
                                },
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating iOS 27 Compact Top Bar (single Back arrow, zero X button, zero divider)
        IosCompactFloatingTopBar(
            title = "Erase Data",
            isCollapsed = isHeaderScrolled,
            onBack = { if (!isWiping) onBack() },
            hazeState = hazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "data_wipe_back_button",
            titleTestTag = "data_wipe_top_title",
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Bottom crimson primary action bar
        val selectedCount = selectedCategories.size
        val buttonLabel = when (selectedCount) {
            0 -> "Erase Selected Data (0 categories)"
            1 -> "Erase Selected Data (1 category)"
            else -> "Erase Selected Data ($selectedCount categories)"
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            pageBgColor.copy(alpha = if (wpActive) 0.55f else 0.85f),
                            pageBgColor.copy(alpha = if (wpActive) 0.82f else 0.98f)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    canUseDeviceBiometric = canAuthenticateDeviceLockForWipe(context)
                    hasWipePin = wipePinStore.hasPin()
                    authInput = ""
                    authConfirmPin = ""
                    authError = null
                    authNotice = null
                    showPasswordText = false
                    showAuthDialog = true
                },
                enabled = selectedCount > 0 && !isWiping,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonDanger,
                    contentColor = Color.White,
                    disabledContainerColor = CrimsonDanger.copy(alpha = 0.28f),
                    disabledContentColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("data_wipe_confirm_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buttonLabel,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Tiered Identity Verification Dialog (renders with real optical Liquid Glass)
        if (showAuthDialog) {
            CompositionLocalProvider(
                LocalDropdownGlassBackdrop provides pageCardsKyantBackdrop,
                LocalAppGlassHazeState provides hazeState
            ) {
                val closeAuthDialog = {
                    if (!isVerifying) {
                        showAuthDialog = false
                        authInput = ""
                        authConfirmPin = ""
                        authError = null
                        authNotice = null
                    }
                }
                val isPinSetupMode = authMode == WipeAuthMode.WIPE_PIN_SETUP
                val isBiometricOnlyMode = authMode == WipeAuthMode.BIOMETRIC_ONLY
                val showBiometricButton = canUseDeviceBiometric && (
                    authMode == WipeAuthMode.EMAIL_PASSWORD ||
                        authMode == WipeAuthMode.BIOMETRIC_ONLY ||
                        authMode == WipeAuthMode.BIOMETRIC_OR_APP_LOCK
                    )
                val showCredentialInput = authMode != WipeAuthMode.BIOMETRIC_ONLY

                MorphAlertDialog(
                    onDismissRequest = closeAuthDialog,
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CrimsonDanger.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isEmailPasswordUser) Icons.Default.DeleteSweep else Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = CrimsonDanger,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = if (isEmailPasswordUser) "Confirm Permanent Wipe" else "Verify Identity to Erase Data",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .imePadding(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isGoogleSignInUser && !resolvedEmail.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f),
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Signed in with Google • $resolvedEmail",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Text(
                                text = when (authMode) {
                                    WipeAuthMode.EMAIL_PASSWORD ->
                                        "Enter your account password to permanently erase $selectedCount selected ${if (selectedCount == 1) "category" else "categories"}."
                                    WipeAuthMode.BIOMETRIC_ONLY ->
                                        "Verify your fingerprint, face, or phone screen lock to permanently erase $selectedCount selected ${if (selectedCount == 1) "category" else "categories"}."
                                    WipeAuthMode.BIOMETRIC_OR_APP_LOCK ->
                                        "Verify with your device lock or enter your App Lock ${currentUnlockMethod.name.lowercase().replaceFirstChar { it.uppercase() }} to erase $selectedCount selected ${if (selectedCount == 1) "category" else "categories"}."
                                    WipeAuthMode.APP_LOCK ->
                                        "Enter your App Lock ${currentUnlockMethod.name.lowercase().replaceFirstChar { it.uppercase() }} to permanently erase $selectedCount selected ${if (selectedCount == 1) "category" else "categories"}."
                                    WipeAuthMode.WIPE_PIN_SETUP ->
                                        if (isGoogleSignInUser) {
                                            "Since you signed in with Google and have no device lock, set a Wipe PIN to protect your data."
                                        } else {
                                            "No device lock or App Lock is active. Set a 4–6 digit Wipe Security PIN to protect your data."
                                        }
                                    WipeAuthMode.WIPE_PIN_VERIFY ->
                                        "Enter your 4–6 digit Wipe Security PIN to permanently erase $selectedCount selected ${if (selectedCount == 1) "category" else "categories"}."
                                },
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (showBiometricButton) {
                                val isPrimaryBiometric = !isEmailPasswordUser
                                if (isPrimaryBiometric) {
                                    Button(
                                        onClick = { triggerBiometricVerification() },
                                        enabled = !isVerifying,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CrimsonDanger,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("data_wipe_biometric_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fingerprint,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Verify with Fingerprint / Device Lock",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { triggerBiometricVerification() },
                                        enabled = !isVerifying,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("data_wipe_biometric_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fingerprint,
                                            contentDescription = null,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Verify with Fingerprint / Device Lock",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            if (authMode == WipeAuthMode.BIOMETRIC_OR_APP_LOCK) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Or use your App Lock ${currentUnlockMethod.name.lowercase().replaceFirstChar { it.uppercase() }}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (showCredentialInput) {
                                val isNumericPinField = authMode == WipeAuthMode.WIPE_PIN_SETUP ||
                                    authMode == WipeAuthMode.WIPE_PIN_VERIFY ||
                                    ((authMode == WipeAuthMode.APP_LOCK || authMode == WipeAuthMode.BIOMETRIC_OR_APP_LOCK) &&
                                        currentUnlockMethod == UnlockMethod.PIN)
                                val isSecretField = isNumericPinField ||
                                    authMode == WipeAuthMode.EMAIL_PASSWORD ||
                                    ((authMode == WipeAuthMode.APP_LOCK || authMode == WipeAuthMode.BIOMETRIC_OR_APP_LOCK) &&
                                        currentUnlockMethod != UnlockMethod.PATTERN)
                                val labelText = when (authMode) {
                                    WipeAuthMode.EMAIL_PASSWORD -> "Enter your account password to confirm"
                                    WipeAuthMode.BIOMETRIC_OR_APP_LOCK,
                                    WipeAuthMode.APP_LOCK ->
                                        if (currentUnlockMethod == UnlockMethod.PIN) "Enter your App Lock PIN"
                                        else "Enter your App Lock ${currentUnlockMethod.name.lowercase().replaceFirstChar { it.uppercase() }}"
                                    WipeAuthMode.WIPE_PIN_SETUP -> "Create Wipe PIN (4–6 digits)"
                                    WipeAuthMode.WIPE_PIN_VERIFY -> "Enter Wipe Security PIN"
                                    WipeAuthMode.BIOMETRIC_ONLY -> ""
                                }

                                OutlinedTextField(
                                    value = authInput,
                                    onValueChange = { raw ->
                                        authInput = if (authMode == WipeAuthMode.WIPE_PIN_SETUP || authMode == WipeAuthMode.WIPE_PIN_VERIFY) {
                                            raw.filter { it.isDigit() }.take(6)
                                        } else {
                                            raw
                                        }
                                        if (authError != null) authError = null
                                    },
                                    singleLine = true,
                                    enabled = !isVerifying,
                                    isError = authError != null,
                                    label = { Text(labelText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    visualTransformation = if (isSecretField && !showPasswordText) {
                                        PasswordVisualTransformation()
                                    } else {
                                        VisualTransformation.None
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (isNumericPinField) KeyboardType.NumberPassword else KeyboardType.Password
                                    ),
                                    trailingIcon = if (isSecretField) {
                                        {
                                            IconButton(
                                                onClick = { showPasswordText = !showPasswordText },
                                                modifier = Modifier.testTag("data_wipe_password_visibility_toggle")
                                            ) {
                                                Icon(
                                                    imageVector = if (showPasswordText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = if (showPasswordText) "Hide credential" else "Show credential"
                                                )
                                            }
                                        }
                                    } else null,
                                    shape = appInputShape(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CrimsonDanger,
                                        errorBorderColor = CrimsonDanger,
                                        cursorColor = CrimsonDanger
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag(
                                            when (authMode) {
                                                WipeAuthMode.WIPE_PIN_SETUP,
                                                WipeAuthMode.WIPE_PIN_VERIFY -> "data_wipe_pin_input"
                                                WipeAuthMode.APP_LOCK,
                                                WipeAuthMode.BIOMETRIC_OR_APP_LOCK -> "data_wipe_app_lock_input"
                                                else -> "data_wipe_password_input"
                                            }
                                        )
                                )

                                if (isPinSetupMode) {
                                    OutlinedTextField(
                                        value = authConfirmPin,
                                        onValueChange = { raw ->
                                            authConfirmPin = raw.filter { it.isDigit() }.take(6)
                                            if (authError != null) authError = null
                                        },
                                        singleLine = true,
                                        enabled = !isVerifying,
                                        isError = authError != null,
                                        label = { Text("Confirm Wipe PIN", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        visualTransformation = if (!showPasswordText) {
                                            PasswordVisualTransformation()
                                        } else {
                                            VisualTransformation.None
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        shape = appInputShape(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CrimsonDanger,
                                            errorBorderColor = CrimsonDanger,
                                            cursorColor = CrimsonDanger
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("data_wipe_pin_confirm_input")
                                    )
                                }
                            }

                            if (!authNotice.isNullOrBlank()) {
                                Text(
                                    text = authNotice ?: "",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("data_wipe_auth_notice")
                                )
                            }

                            if (!authError.isNullOrBlank()) {
                                Text(
                                    text = authError ?: "",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CrimsonDanger,
                                    modifier = Modifier.testTag("data_wipe_auth_error")
                                )
                            }
                        }
                    },
                    confirmButton = {
                        if (!isBiometricOnlyMode) {
                            Button(
                                onClick = { submitAuthAndWipe() },
                                enabled = !isVerifying,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonDanger,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("data_wipe_auth_confirm_button")
                            ) {
                                if (isVerifying) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Verifying...")
                                } else {
                                    Text(
                                        text = when (authMode) {
                                            WipeAuthMode.WIPE_PIN_SETUP -> "Save Wipe PIN"
                                            WipeAuthMode.BIOMETRIC_OR_APP_LOCK -> "Verify & Erase"
                                            else -> "Erase Forever"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = closeAuthDialog,
                            enabled = !isVerifying,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("data_wipe_auth_cancel_button")
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }

        // Non-dismissible wiping progress dialog
        if (isWiping) {
            CompositionLocalProvider(
                LocalDropdownGlassBackdrop provides pageCardsKyantBackdrop,
                LocalAppGlassHazeState provides hazeState
            ) {
                MorphAlertDialog(
                    onDismissRequest = { /* Non-dismissible while erasing */ },
                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false,
                        usePlatformDefaultWidth = false
                    ),
                    title = {
                        Text("Erasing Data...", fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = CrimsonDanger,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = if (alsoEraseCloud) {
                                    "Permanently removing selected records from this device and cloud database."
                                } else {
                                    "Permanently removing selected records from this device."
                                },
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    confirmButton = {}
                )
            }
        }
    }
}

@Composable
private fun WipeCategoryRow(
    category: WipeDataCategory,
    count: Int,
    isLoadingCount: Boolean,
    isSelected: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    onToggle: () -> Unit
) {
    val icon: ImageVector
    val tileColor: Color
    when (category) {
        WipeDataCategory.BOOKINGS -> {
            icon = Icons.Default.EventNote
            tileColor = Color(0xFF0A84FF)
        }
        WipeDataCategory.GARDEN_PLANNING -> {
            icon = Icons.Default.Park
            tileColor = Color(0xFF34C759)
        }
        WipeDataCategory.PAYFLOW -> {
            icon = Icons.Default.Payments
            tileColor = Color(0xFF5856D6)
        }
        WipeDataCategory.ATTENDANCE_PAYROLL -> {
            icon = Icons.Default.Badge
            tileColor = Color(0xFFFF9500)
        }
        WipeDataCategory.CONTACTS -> {
            icon = Icons.Default.Contacts
            tileColor = Color(0xFF30B0C7)
        }
        WipeDataCategory.INVENTORY -> {
            icon = Icons.Default.Inventory2
            tileColor = Color(0xFFAF52DE)
        }
        WipeDataCategory.NOTIFICATIONS_RECYCLE -> {
            icon = Icons.Default.Notifications
            tileColor = Color(0xFF8E8E93)
        }
    }

    val checkBg by animateColorAsState(
        targetValue = if (isSelected) CrimsonDanger else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "WipeCheckBg"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (isSelected) CrimsonDanger else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "WipeCheckBorder"
    )

    val rowTint = if (isSelected) {
        CrimsonDanger.copy(alpha = if (isDark || isAmoled) 0.11f else 0.06f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .background(rowTint)
            .clickable(onClick = onToggle)
            .testTag("data_wipe_row_${category.name.lowercase()}")
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconTile(
            icon = icon,
            tileColor = tileColor
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = category.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) CrimsonDanger else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = category.subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Live Room count badge
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = if (isSelected) {
                CrimsonDanger.copy(alpha = 0.16f)
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.07f)
            }
        ) {
            Text(
                text = if (isLoadingCount) "…" else count.toString(),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) CrimsonDanger else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Circular selection checkbox
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(checkBg, CircleShape)
                .border(BorderStroke(1.8.dp, checkBorder), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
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
