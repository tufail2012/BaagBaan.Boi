package com.example.ui.components.security

import android.app.Activity
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosSheetUpwardRubberBand
import com.example.ui.components.GlassToggle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.security.AppLockManager
import com.example.security.LockAfterDuration
import com.example.security.UnlockMethod
import com.example.ui.AppThemeMode
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.animation.iosSwipeBack
import com.example.ui.components.GlassRefractToggle
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.ThemedIcon
import com.example.ui.components.TopHeaderScrollScrim
import com.example.ui.components.glassEdge
import com.example.ui.components.iconTileColor
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.isWallpaperActiveFor
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.components.backdrop.backdrops.layerBackdrop as vendoredLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberVendoredLayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private data class SettingsSearchEntry(
    val id: String,
    val title: String,
    val subtitle: String?,
    val icon: ImageVector,
    val tileColor: Color,
    val keywords: String,
    val trailingValue: String? = null,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appLockManager: AppLockManager,
    themeMode: AppThemeMode,
    currentUserEmail: String? = null,
    currentUserPhotoUrl: String? = null,
    onOpenThemeDialog: () -> Unit,
    onNavigateToAccounts: () -> Unit = {},
    onLogout: () -> Unit = {},
    onNavigateToBackupRestore: () -> Unit,
    onOpenRecycleBin: () -> Unit = {},
    onNavigateToBusinessInfo: () -> Unit = {},
    onNavigateToMessageTemplates: () -> Unit = {},
    onBack: () -> Unit,
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val focusManager = LocalFocusManager.current

    val isAppLockEnabled by appLockManager.isAppLockEnabled.collectAsState()
    val unlockMethod by appLockManager.currentUnlockMethod.collectAsState()
    val lockAfterDuration by appLockManager.lockAfterDuration.collectAsState()
    val hideInRecentApps by appLockManager.hideInRecentApps.collectAsState()
    val protectNotifications by appLockManager.protectNotifications.collectAsState()

    var showSetupSheet by remember { mutableStateOf(false) }
    var isChangeMethodFlow by remember { mutableStateOf(false) }
    var showLockAfterSheet by remember { mutableStateOf(false) }
    var showDisableAuthDialog by remember { mutableStateOf(false) }
    var showChangeMethodAuthDialog by remember { mutableStateOf(false) }
    var showAppLockPage by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val haptics = com.example.ui.haptics.rememberHaptics()
    val softwareKeyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current

    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(80)
            try {
                searchFocusRequester.requestFocus()
                softwareKeyboard?.show()
            } catch (_: Exception) {
            }
        }
    }

    val collapseSearch: () -> Unit = {
        searchQuery = ""
        isSearchExpanded = false
        isSearchFocused = false
        focusManager.clearFocus()
        softwareKeyboard?.hide()
    }

    BackHandler {
        when {
            showLogoutDialog -> showLogoutDialog = false
            showDisableAuthDialog -> showDisableAuthDialog = false
            showChangeMethodAuthDialog -> showChangeMethodAuthDialog = false
            showLockAfterSheet -> showLockAfterSheet = false
            showSetupSheet -> showSetupSheet = false
            showAppLockPage -> showAppLockPage = false
            isSearchExpanded || searchQuery.isNotEmpty() || isSearchFocused -> collapseSearch()
            else -> onBack()
        }
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        MorphAlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Logout",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out from ${currentUserEmail ?: "your account"}?",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Logout",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = appDialogShape(),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // Lock After Bottom Sheet (safe in-sheet closed sibling backdrop — zero cross-window sampling)
    if (showLockAfterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val sheetDark = when (themeMode) {
            AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        }
        val sheetAmoled = themeMode == AppThemeMode.AMOLED ||
            (sheetDark && MaterialTheme.colorScheme.background == Color(0xFF000000))
        val sheetAccent = customPaletteColor ?: MaterialTheme.colorScheme.primary
        val sheetBaseBg = when {
            sheetAmoled -> Color(0xFF0B0C10)
            sheetDark -> Color(0xFF14161D)
            else -> Color(0xFFF3F4F8)
        }
        val sheetPaint: ContentDrawScope.() -> Unit = remember(sheetBaseBg) {
            {
                drawRect(sheetBaseBg)
                drawContent()
            }
        }
        val lockAfterBackdrop = rememberVendoredLayerBackdrop(onDraw = sheetPaint)
        val wpLockAfter = isWallpaperActiveFor(WallpaperScreen.SETTINGS, isDark = sheetDark, isAmoled = sheetAmoled)

        ModalBottomSheet(
            onDismissRequest = { showLockAfterSheet = false },
            sheetState = sheetState,
            containerColor = if (LiquidGlassPreference.enabled && !MaterialLookPreference.enabled) Color.Transparent else sheetBaseBg,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = null
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .iosSheetUpwardRubberBand()
            ) {
                // Closed background-only sibling layer inside the sheet window
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .vendoredLayerBackdrop(lockAfterBackdrop)
                ) {
                    if (wpLockAfter) {
                        PremiumGlassAmbientBackdrop(
                            accentColor = sheetAccent,
                            isDark = sheetDark,
                            isAmoled = sheetAmoled,
                            screen = WallpaperScreen.SETTINGS
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            sheetAccent.copy(alpha = if (sheetDark || sheetAmoled) 0.16f else 0.10f),
                                            sheetBaseBg
                                        )
                                    )
                                )
                        )
                    }
                }

                // Foreground sheet content sampling only the in-sheet sibling backdrop
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalSettingsGlassBackdrop provides lockAfterBackdrop
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .settingsLiquidGlassSurface(
                                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                                isDark = sheetDark,
                                isAmoled = sheetAmoled,
                                area = LiquidGlassArea.MENUS_AND_DIALOGS
                            )
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 12.dp)
                                .size(width = 36.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(if (sheetDark || sheetAmoled) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.18f))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lock After",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { showLockAfterSheet = false }) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = if (sheetDark || sheetAmoled) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LockAfterDuration.entries.forEach { option ->
                            val isSelected = option == lockAfterDuration
                            val rowShape = appInputShape()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .clip(rowShape)
                                                .background(sheetAccent.copy(alpha = if (sheetDark || sheetAmoled) 0.24f else 0.14f), rowShape)
                                                .border(0.8.dp, sheetAccent.copy(alpha = 0.55f), rowShape)
                                        } else {
                                            Modifier.settingsLiquidGlassSurface(
                                                shape = rowShape,
                                                isDark = sheetDark,
                                                isAmoled = sheetAmoled,
                                                area = LiquidGlassArea.MENUS_AND_DIALOGS
                                            )
                                        }
                                    )
                                    .clickable {
                                        haptics.play(com.example.ui.haptics.Haptic.Tick)
                                        appLockManager.updateLockAfterDuration(option)
                                        showLockAfterSheet = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("lock_after_option_${option.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option.label,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            if (sheetDark || sheetAmoled) Color.White else sheetAccent
                                        } else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isSelected) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = if (sheetDark || sheetAmoled) Color.White else sheetAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    // App Lock Setup Flow Sheet
    if (showSetupSheet) {
        AppLockSetupSheet(
            isChangeMethodFlow = isChangeMethodFlow,
            onCompleteSetup = { method, credential ->
                if (isChangeMethodFlow) {
                    appLockManager.updateUnlockMethod(method, credential)
                } else {
                    appLockManager.enableAppLock(method, credential)
                    if (activity != null) {
                        appLockManager.applySecureWindowFlag(activity)
                    }
                }
                showSetupSheet = false
                isChangeMethodFlow = false
            },
            onDismiss = {
                showSetupSheet = false
                isChangeMethodFlow = false
            }
        )
    }

    // Verification Dialog before Disabling App Lock
    if (showDisableAuthDialog) {
        AuthenticateVerificationDialog(
            title = "Disable App Lock?",
            subtitle = "Authenticate to turn off App Lock.",
            appLockManager = appLockManager,
            onSuccess = {
                showDisableAuthDialog = false
                appLockManager.disableAppLock()
                if (activity != null) {
                    appLockManager.applySecureWindowFlag(activity)
                }
            },
            onDismiss = { showDisableAuthDialog = false }
        )
    }

    // Verification Dialog before Changing Unlock Method
    if (showChangeMethodAuthDialog) {
        AuthenticateVerificationDialog(
            title = "Change Unlock Method",
            subtitle = "Authenticate to configure a new unlock method.",
            appLockManager = appLockManager,
            onSuccess = {
                showChangeMethodAuthDialog = false
                isChangeMethodFlow = true
                showSetupSheet = true
            },
            onDismiss = { showChangeMethodAuthDialog = false }
        )
    }

    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == AppThemeMode.AMOLED || (isDark && MaterialTheme.colorScheme.background == Color(0xFF000000))
    val pageBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled

    val activeModeSummary = remember(themeMode, isMaterialLook, isLiquidGlass) {
        val modeShort = when (themeMode) {
            AppThemeMode.SYSTEM -> "System"
            AppThemeMode.LIGHT -> "Light"
            AppThemeMode.DARK -> "Dark"
            AppThemeMode.AMOLED -> "AMOLED"
        }
        val styleShort = when {
            isLiquidGlass -> "Glass"
            isMaterialLook -> "Soft Blur"
            else -> "Flat"
        }
        "$modeShort · $styleShort"
    }

    val currentMethodName = when (unlockMethod) {
        UnlockMethod.BIOMETRIC -> "Fingerprint"
        UnlockMethod.PIN -> "PIN"
        UnlockMethod.PATTERN -> "Pattern"
        UnlockMethod.PASSWORD -> "Password"
    }
    val methodIcon = when (unlockMethod) {
        UnlockMethod.BIOMETRIC -> Icons.Default.Fingerprint
        UnlockMethod.PIN -> Icons.Default.Pin
        UnlockMethod.PATTERN -> Icons.Default.Pattern
        UnlockMethod.PASSWORD -> Icons.Default.Password
    }

    val allSearchEntries = remember(
        activeModeSummary,
        isAppLockEnabled,
        currentMethodName,
        lockAfterDuration,
        currentUserEmail,
        isMaterialLook,
        isLiquidGlass
    ) {
        buildList {
            add(
                SettingsSearchEntry(
                    id = "account",
                    title = currentUserEmail ?: "BaagBaan Account",
                    subtitle = "Account, Cloud Sync & Profile",
                    icon = Icons.Default.Settings,
                    tileColor = Color(0xFF0A84FF),
                    keywords = "account profile email google sync login sign in",
                    onClick = onNavigateToAccounts
                )
            )
            add(
                SettingsSearchEntry(
                    id = "appearance",
                    title = "Appearance & Display",
                    subtitle = "Theme, palettes & wallpaper",
                    icon = Icons.Default.Palette,
                    tileColor = Color(0xFF5856D6),
                    keywords = "theme color palette wallpaper blur dim background dark light amoled font display 120hz refresh tab icon material 3 liquid glass soft blur refractive style",
                    onClick = onOpenThemeDialog
                )
            )
            add(
                SettingsSearchEntry(
                    id = "business",
                    title = "Business Info",
                    subtitle = "Name, address, contacts & bank",
                    icon = Icons.Default.Storefront,
                    tileColor = Color(0xFF0A84FF),
                    keywords = "business nursery name address bank ifsc account phone contact registration",
                    onClick = onNavigateToBusinessInfo
                )
            )
            add(
                SettingsSearchEntry(
                    id = "templates",
                    title = "Message Templates",
                    subtitle = "WhatsApp & SMS message formats",
                    icon = Icons.Default.ReceiptLong,
                    tileColor = Color(0xFF34C759),
                    keywords = "whatsapp sms message template receipt reminder wording",
                    onClick = onNavigateToMessageTemplates
                )
            )
            add(
                SettingsSearchEntry(
                    id = "app_lock",
                    title = "App Lock",
                    subtitle = if (isAppLockEnabled) "Protected with $currentMethodName" else "Protect this app",
                    icon = Icons.Default.Lock,
                    tileColor = Color(0xFFFF9500),
                    keywords = "lock security privacy pin pattern password fingerprint biometric",
                    onClick = { showAppLockPage = true }
                )
            )
            if (isAppLockEnabled) {
                add(
                    SettingsSearchEntry(
                        id = "unlock_method",
                        title = "Unlock Method",
                        subtitle = currentMethodName,
                        icon = methodIcon,
                        tileColor = Color(0xFFFF3B30),
                        trailingValue = currentMethodName,
                        keywords = "fingerprint pin pattern password biometric change method",
                        onClick = { showChangeMethodAuthDialog = true }
                    )
                )
                add(
                    SettingsSearchEntry(
                        id = "lock_after",
                        title = "Lock After",
                        subtitle = lockAfterDuration.label,
                        icon = Icons.Default.Timer,
                        tileColor = Color(0xFF30B0C7),
                        trailingValue = lockAfterDuration.label,
                        keywords = "timer timeout auto lock duration",
                        onClick = { showLockAfterSheet = true }
                    )
                )
                add(
                    SettingsSearchEntry(
                        id = "hide_recents",
                        title = "Hide in Recent Apps",
                        subtitle = "Blur or hide app switcher preview",
                        icon = Icons.Default.VisibilityOff,
                        tileColor = Color(0xFF5856D6),
                        keywords = "recent apps switcher hide privacy screenshot",
                        onClick = {
                            val next = !hideInRecentApps
                            appLockManager.updateHideInRecentApps(next)
                            if (activity != null) appLockManager.applySecureWindowFlag(activity)
                        }
                    )
                )
                add(
                    SettingsSearchEntry(
                        id = "protect_notifications",
                        title = "Protect Notifications",
                        subtitle = "Hide sensitive details while locked",
                        icon = Icons.Default.NotificationsOff,
                        tileColor = Color(0xFFFF9F0A),
                        keywords = "notifications hide sensitive privacy locked",
                        onClick = { appLockManager.updateProtectNotifications(!protectNotifications) }
                    )
                )
            }
            add(
                SettingsSearchEntry(
                    id = "backup",
                    title = "Backup & Restore",
                    subtitle = "Local & cloud backup",
                    icon = Icons.Default.CloudSync,
                    tileColor = Color(0xFF32ADE6),
                    keywords = "backup restore export import cloud json excel database",
                    onClick = onNavigateToBackupRestore
                )
            )
            add(
                SettingsSearchEntry(
                    id = "recycle_bin",
                    title = "Recycle Bin",
                    subtitle = "Recover deleted records",
                    icon = Icons.Default.Delete,
                    tileColor = Color(0xFF8E8E93),
                    keywords = "recycle bin trash deleted recover restore",
                    onClick = onOpenRecycleBin
                )
            )
            if (!currentUserEmail.isNullOrBlank()) {
                add(
                    SettingsSearchEntry(
                        id = "logout",
                        title = "Logout",
                        subtitle = currentUserEmail,
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        tileColor = Color(0xFFFF3B30),
                        keywords = "logout sign out exit account",
                        isDestructive = true,
                        onClick = { showLogoutDialog = true }
                    )
                )
            }
        }
    }

    val filteredEntries = remember(searchQuery, allSearchEntries) {
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyList()
        else allSearchEntries.filter { entry ->
            entry.title.contains(q, ignoreCase = true) ||
                (entry.subtitle?.contains(q, ignoreCase = true) == true) ||
                entry.keywords.contains(q, ignoreCase = true)
        }
    }

    val wpActive = isWallpaperActiveFor(WallpaperScreen.SETTINGS, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else pageBgColor
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val settingsListState = rememberLazyListState()
    val settingsHazeState = remember { HazeState() }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val pageGlassBackdrop = rememberVendoredLayerBackdrop(onDraw = paintBackdrop)
    val isHeaderScrolled by rememberIsLargeTitleCollapsed(settingsListState)
    val headerShape = RoundedCornerShape(percent = 50)
    val accentTint = customPaletteColor ?: MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
    ) {
        // Strictly closed sibling background Box captured for true optical Liquid Glass cards
        // (NEVER wraps LazyColumn — zero cyclic RenderNode / SIGSEGV risk).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .vendoredLayerBackdrop(pageGlassBackdrop)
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

        // Foreground capture container for floating header & top blur scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = settingsHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.SETTINGS,
                LocalSettingsGlassBackdrop provides pageGlassBackdrop
            ) {
            DisablePlatformOverscroll {
            LazyColumn(
                state = settingsListState,
                modifier = Modifier
                    .fillMaxSize()
                    .iosElasticOverscroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = rememberIosLargeTitleContentTopPadding(),
                    bottom = navBarBottomPadding + 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // iOS 27 Collapsing Large Title
                item(key = "large_title") {
                    IosLargeTitleBlock(
                        title = "Settings",
                        isCollapsed = isHeaderScrolled,
                        titleTestTag = "settings_large_title"
                    )
                }

                if (searchQuery.isNotBlank()) {
                    item(key = "search_results") {
                        if (filteredEntries.isEmpty()) {
                            SettingsInsetGroup(
                                isAmoled = isAmoled,
                                isDark = isDark,
                                title = "0 results"
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "No matching settings",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Try \"wallpaper\", \"lock\", \"backup\", or \"templates\".",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            SettingsInsetGroup(
                                isAmoled = isAmoled,
                                isDark = isDark,
                                title = "${filteredEntries.size} ${if (filteredEntries.size == 1) "result" else "results"}"
                            ) {
                                filteredEntries.forEachIndexed { idx, entry ->
                                    SettingsInsetRow(
                                        icon = entry.icon,
                                        tileColor = entry.tileColor,
                                        title = entry.title,
                                        subtitle = entry.subtitle,
                                        trailingValue = entry.trailingValue,
                                        isDestructive = entry.isDestructive,
                                        onClick = {
                                            collapseSearch()
                                            entry.onClick()
                                        }
                                    )
                                    if (idx < filteredEntries.lastIndex) {
                                        SettingsInsetDivider()
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ==========================================
                    // TOP PROFILE CARD
                    // ==========================================
                    item(key = "profile_card") {
                        SettingsProfileCard(
                            email = currentUserEmail,
                            photoUrl = currentUserPhotoUrl,
                            accentColor = accentTint,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onClick = onNavigateToAccounts
                        )
                    }

                    // ==========================================
                    // GROUP 1: APPEARANCE
                    // ==========================================
                    item(key = "group_appearance") {
                        SettingsInsetGroup(
                            title = "Appearance",
                            isAmoled = isAmoled,
                            isDark = isDark
                        ) {
                            SettingsInsetRow(
                                icon = Icons.Default.Palette,
                                tileColor = Color(0xFF5856D6),
                                title = "Appearance & Display",
                                subtitle = "Theme, palettes & wallpaper",
                                onClick = onOpenThemeDialog,
                                testTag = "settings_theme_row"
                            )
                        }
                    }

                    // ==========================================
                    // GROUP 2: BUSINESS
                    // ==========================================
                    item(key = "group_business") {
                        SettingsInsetGroup(
                            title = "Business",
                            isAmoled = isAmoled,
                            isDark = isDark
                        ) {
                            SettingsInsetRow(
                                icon = Icons.Default.Storefront,
                                tileColor = Color(0xFF0A84FF),
                                title = "Business Info",
                                subtitle = "Name, address, contacts & bank",
                                onClick = onNavigateToBusinessInfo,
                                testTag = "settings_business_info_row"
                            )
                            SettingsInsetDivider()
                            SettingsInsetRow(
                                icon = Icons.Default.ReceiptLong,
                                tileColor = Color(0xFF34C759),
                                title = "Message Templates",
                                subtitle = "WhatsApp & SMS message formats",
                                onClick = onNavigateToMessageTemplates,
                                testTag = "settings_message_templates_row"
                            )
                        }
                    }

                    // ==========================================
                    // GROUP 3: PRIVACY & SECURITY
                    // ==========================================
                    item(key = "group_security") {
                        SettingsInsetGroup(
                            title = "Privacy & Security",
                            isAmoled = isAmoled,
                            isDark = isDark
                        ) {
                            SettingsInsetRow(
                                icon = if (isAppLockEnabled) Icons.Default.Lock else Icons.Default.LockOpen,
                                tileColor = Color(0xFFFF9500),
                                title = "App Lock",
                                subtitle = if (isAppLockEnabled) "Protected with $currentMethodName" else "Protect this app",
                                trailingValue = if (isAppLockEnabled) "On" else "Off",
                                onClick = { showAppLockPage = true },
                                testTag = "settings_app_lock_row"
                            )
                        }
                    }

                    // ==========================================
                    // GROUP 4: DATA & STORAGE
                    // ==========================================
                    item(key = "group_data") {
                        SettingsInsetGroup(
                            title = "Data & Storage",
                            isAmoled = isAmoled,
                            isDark = isDark
                        ) {
                            SettingsInsetRow(
                                icon = Icons.Default.CloudSync,
                                tileColor = Color(0xFF32ADE6),
                                title = "Backup & Restore",
                                subtitle = "Local & cloud backup",
                                onClick = onNavigateToBackupRestore,
                                testTag = "settings_backup_row"
                            )
                            SettingsInsetDivider()
                            SettingsInsetRow(
                                icon = Icons.Default.Delete,
                                tileColor = Color(0xFF8E8E93),
                                title = "Recycle Bin",
                                subtitle = "Recover deleted records",
                                onClick = onOpenRecycleBin,
                                testTag = "settings_recycle_bin_row"
                            )
                        }
                    }

                    // ==========================================
                    // GROUP 5: ACCOUNT ACTION (Logout)
                    // ==========================================
                    if (!currentUserEmail.isNullOrBlank()) {
                        item(key = "group_logout") {
                            SettingsInsetGroup(
                                isAmoled = isAmoled,
                                isDark = isDark
                            ) {
                                SettingsInsetRow(
                                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                                    tileColor = Color(0xFFFF3B30),
                                    title = "Logout",
                                    subtitle = currentUserEmail,
                                    isDestructive = true,
                                    onClick = { showLogoutDialog = true },
                                    testTag = "settings_logout_row"
                                )
                            }
                        }
                    }
                }
            }
            }
            }
        }

        // iOS 27 Compact Floating Top Bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Settings",
            isCollapsed = isHeaderScrolled,
            onBack = onBack,
            hazeState = settingsHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "settings_back_button",
            titleTestTag = "settings_title",
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Expandable Bottom-End Liquid Glass Search Control (collapsed 52.dp circle -> full-width pill)
        val searchActive = isSearchExpanded || searchQuery.isNotEmpty()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomEnd)
                .then(
                    if (searchActive) {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    pageBgColor.copy(alpha = 0.72f),
                                    pageBgColor.copy(alpha = 0.94f)
                                )
                            )
                        )
                    } else {
                        Modifier
                    }
                )
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            AnimatedContent(
                targetState = searchActive,
                transitionSpec = {
                    if (targetState) {
                        (fadeIn(spring(dampingRatio = 0.85f, stiffness = 360f)) +
                            expandHorizontally(
                                expandFrom = Alignment.End,
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
                            )) togetherWith
                            (fadeOut(spring(dampingRatio = 0.9f, stiffness = 420f)) +
                                scaleOut(targetScale = 0.8f))
                    } else {
                        (fadeIn(spring(dampingRatio = 0.85f, stiffness = 360f)) +
                            scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f))) togetherWith
                            (fadeOut(spring(dampingRatio = 0.9f, stiffness = 420f)) +
                                shrinkHorizontally(
                                    shrinkTowards = Alignment.End,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
                                ))
                    }
                },
                label = "SettingsExpandableSearch"
            ) { expanded ->
                if (!expanded) {
                    val fabShape = CircleShape
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .then(
                                when {
                                    LiquidGlassPreference.enabled && !isMaterialLook && com.example.ui.components.isGlassSupported() ->
                                        Modifier
                                            .liquidGlassNav(
                                                shape = fabShape,
                                                backdrop = headerBackdrop,
                                                area = LiquidGlassArea.NAV_AND_HEADER
                                            )
                                            .glassEdge(fabShape, LiquidGlassArea.NAV_AND_HEADER)
                                    isMaterialLook ->
                                        Modifier.material3SoftBlurSurface(
                                            backdrop = headerBackdrop,
                                            shape = fabShape,
                                            blurRadius = 22.dp,
                                            darkAlpha = 0.68f,
                                            lightAlpha = 0.78f
                                        )
                                    else ->
                                        Modifier
                                            .clip(fabShape)
                                            .background(
                                                if (isAmoled) Color(0xFF1A1A1E)
                                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                fabShape
                                            )
                                            .border(
                                                0.75.dp,
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                fabShape
                                            )
                                }
                            )
                            .clip(fabShape)
                            .clickable {
                                haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.NAV_AND_PILLS)
                                isSearchExpanded = true
                            }
                            .testTag("settings_search_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search settings",
                            tint = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    val searchShape = RoundedCornerShape(percent = 50)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .then(
                                    when {
                                        LiquidGlassPreference.enabled && !isMaterialLook && com.example.ui.components.isGlassSupported() ->
                                            Modifier
                                                .liquidGlassNav(
                                                    shape = searchShape,
                                                    backdrop = headerBackdrop,
                                                    area = LiquidGlassArea.NAV_AND_HEADER
                                                )
                                                .glassEdge(searchShape, LiquidGlassArea.NAV_AND_HEADER)
                                        isMaterialLook ->
                                            Modifier.material3SoftBlurSurface(
                                                backdrop = headerBackdrop,
                                                shape = searchShape,
                                                blurRadius = 22.dp,
                                                darkAlpha = 0.68f,
                                                lightAlpha = 0.78f
                                            )
                                        else ->
                                            Modifier
                                                .clip(searchShape)
                                                .background(
                                                    if (isAmoled) Color(0xFF1A1A1E)
                                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    searchShape
                                                )
                                                .border(
                                                    0.75.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                    searchShape
                                                )
                                    }
                                )
                                .then(
                                    if (isSearchFocused) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = accentTint.copy(alpha = 0.70f),
                                            shape = searchShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 16.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search settings",
                                    tint = if (isSearchFocused) accentTint else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search settings...",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 15.sp
                                        ),
                                        cursorBrush = SolidColor(accentTint),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(searchFocusRequester)
                                            .onFocusChanged { isSearchFocused = it.isFocused }
                                            .testTag("settings_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.testTag("settings_search_clear")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Circular Liquid Glass Collapse / Close button
                        val closeShape = CircleShape
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .then(
                                    when {
                                        LiquidGlassPreference.enabled && !isMaterialLook && com.example.ui.components.isGlassSupported() ->
                                            Modifier
                                                .liquidGlassNav(
                                                    shape = closeShape,
                                                    backdrop = headerBackdrop,
                                                    area = LiquidGlassArea.NAV_AND_HEADER
                                                )
                                                .glassEdge(closeShape, LiquidGlassArea.NAV_AND_HEADER)
                                        isMaterialLook ->
                                            Modifier.material3SoftBlurSurface(
                                                backdrop = headerBackdrop,
                                                shape = closeShape,
                                                blurRadius = 22.dp,
                                                darkAlpha = 0.68f,
                                                lightAlpha = 0.78f
                                            )
                                        else ->
                                            Modifier
                                                .clip(closeShape)
                                                .background(
                                                    if (isAmoled) Color(0xFF1A1A1E)
                                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    closeShape
                                                )
                                                .border(
                                                    0.75.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                    closeShape
                                                )
                                    }
                                )
                                .clip(closeShape)
                                .clickable {
                                    haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.NAV_AND_PILLS)
                                    collapseSearch()
                                }
                                .testTag("settings_search_close"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close search",
                                tint = accentTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dedicated Full-Screen App Lock Settings Page (real Liquid Glass + GlassRefractToggle)
        AnimatedVisibility(
            visible = showAppLockPage,
            enter = slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = spring(dampingRatio = 0.88f, stiffness = 360f)) + fadeIn(spring(stiffness = 420f)),
            exit = slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = spring(dampingRatio = 0.92f, stiffness = 420f)) + fadeOut(spring(stiffness = 480f))
        ) {
            BackHandler(enabled = showAppLockPage) { showAppLockPage = false }
            val appLockPageHazeState = remember { HazeState() }
            val appLockListState = rememberLazyListState()
            val appLockHeaderCollapsed by rememberIsLargeTitleCollapsed(appLockListState)
            val appLockWpActive = isWallpaperActiveFor(WallpaperScreen.APP_LOCK_AND_LOGIN, isDark = isDark, isAmoled = isAmoled)
            val appLockPaintBg = if (appLockWpActive) Color.Transparent else pageBgColor
            val appLockBgPaint: ContentDrawScope.() -> Unit = remember(appLockPaintBg) {
                {
                    drawRect(appLockPaintBg)
                    drawContent()
                }
            }
            val appLockPageBackdrop = rememberLayerBackdrop(onDraw = appLockBgPaint)
            val appLockPageVendoredBackdrop = rememberVendoredLayerBackdrop(onDraw = appLockBgPaint)
            val appLockHeaderBackdrop = rememberLayerBackdrop(onDraw = appLockBgPaint)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(appLockPaintBg)
                    .iosSwipeBack(onBack = { showAppLockPage = false })
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                // Strictly closed background-only sibling Box feeding BOTH vendored & kyant backdrops (zero cycles)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .vendoredLayerBackdrop(appLockPageVendoredBackdrop)
                        .layerBackdrop(appLockPageBackdrop)
                ) {
                    if (appLockWpActive) {
                        PremiumGlassAmbientBackdrop(
                            accentColor = accentTint,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            screen = WallpaperScreen.APP_LOCK_AND_LOGIN
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(pageBgColor)
                        )
                    }
                }

                // Scrollable foreground sibling feeding only the floating top bar haze/backdrop
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = appLockPageHazeState)
                        .layerBackdrop(appLockHeaderBackdrop)
                ) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        LocalWallpaperScreen provides WallpaperScreen.APP_LOCK_AND_LOGIN,
                        LocalSettingsGlassBackdrop provides appLockPageVendoredBackdrop
                    ) {
                        DisablePlatformOverscroll {
                            LazyColumn(
                                state = appLockListState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .iosElasticOverscroll(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = rememberIosLargeTitleContentTopPadding(),
                                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 40.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                item(key = "app_lock_large_title") {
                                    IosLargeTitleBlock(
                                        title = "App Lock",
                                        subtitle = if (isAppLockEnabled) "Protected with $currentMethodName" else "Protect this app with PIN, pattern, password, or biometrics",
                                        isCollapsed = appLockHeaderCollapsed
                                    )
                                }

                                item(key = "app_lock_master_group") {
                                    SettingsInsetGroup(
                                        title = "Protection",
                                        isAmoled = isAmoled,
                                        isDark = isDark
                                    ) {
                                        SettingsInsetRow(
                                            icon = if (isAppLockEnabled) Icons.Default.Lock else Icons.Default.LockOpen,
                                            tileColor = Color(0xFFFF9500),
                                            title = "App Lock",
                                            subtitle = if (isAppLockEnabled) "Active · $currentMethodName" else "Off",
                                            trailingContent = {
                                                GlassRefractToggle(
                                                    checked = isAppLockEnabled,
                                                    onCheckedChange = { checked ->
                                                        if (checked) {
                                                            isChangeMethodFlow = false
                                                            showSetupSheet = true
                                                        } else {
                                                            showDisableAuthDialog = true
                                                        }
                                                    },
                                                    description = "App Lock",
                                                    activeColor = MaterialTheme.colorScheme.primary,
                                                    backdrop = appLockPageBackdrop,
                                                    modifier = Modifier.testTag("app_lock_switch")
                                                )
                                            },
                                            onClick = {
                                                if (!isAppLockEnabled) {
                                                    isChangeMethodFlow = false
                                                    showSetupSheet = true
                                                } else {
                                                    showDisableAuthDialog = true
                                                }
                                            }
                                        )
                                    }
                                }

                                item(key = "app_lock_options_group") {
                                    AnimatedVisibility(
                                        visible = isAppLockEnabled,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        SettingsInsetGroup(
                                            title = "Security Options",
                                            isAmoled = isAmoled,
                                            isDark = isDark
                                        ) {
                                            SettingsInsetRow(
                                                icon = methodIcon,
                                                tileColor = Color(0xFFFF3B30),
                                                title = "Unlock Method",
                                                trailingValue = currentMethodName,
                                                onClick = { showChangeMethodAuthDialog = true },
                                                testTag = "settings_unlock_method"
                                            )
                                            SettingsInsetDivider()
                                            SettingsInsetRow(
                                                icon = Icons.Default.Timer,
                                                tileColor = Color(0xFF30B0C7),
                                                title = "Lock After",
                                                trailingValue = lockAfterDuration.label,
                                                onClick = { showLockAfterSheet = true },
                                                testTag = "settings_lock_after"
                                            )
                                            SettingsInsetDivider()
                                            SettingsInsetRow(
                                                icon = Icons.Default.VisibilityOff,
                                                tileColor = Color(0xFF5856D6),
                                                title = "Hide in Recent Apps",
                                                trailingContent = {
                                                    GlassRefractToggle(
                                                        checked = hideInRecentApps,
                                                        onCheckedChange = { checked ->
                                                            appLockManager.updateHideInRecentApps(checked)
                                                            if (activity != null) appLockManager.applySecureWindowFlag(activity)
                                                        },
                                                        description = "Hide in Recent Apps",
                                                        activeColor = MaterialTheme.colorScheme.primary,
                                                        backdrop = appLockPageBackdrop,
                                                        modifier = Modifier.testTag("hide_in_recents_switch")
                                                    )
                                                },
                                                onClick = {
                                                    val next = !hideInRecentApps
                                                    appLockManager.updateHideInRecentApps(next)
                                                    if (activity != null) appLockManager.applySecureWindowFlag(activity)
                                                }
                                            )
                                            SettingsInsetDivider()
                                            SettingsInsetRow(
                                                icon = Icons.Default.NotificationsOff,
                                                tileColor = Color(0xFFFF9F0A),
                                                title = "Protect Notifications",
                                                trailingContent = {
                                                    GlassRefractToggle(
                                                        checked = protectNotifications,
                                                        onCheckedChange = { checked ->
                                                            appLockManager.updateProtectNotifications(checked)
                                                        },
                                                        description = "Protect Notifications",
                                                        activeColor = MaterialTheme.colorScheme.primary,
                                                        backdrop = appLockPageBackdrop,
                                                        modifier = Modifier.testTag("protect_notifications_switch")
                                                    )
                                                },
                                                onClick = {
                                                    appLockManager.updateProtectNotifications(!protectNotifications)
                                                }
                                            )
                                            SettingsInsetDivider()
                                            SettingsInsetRow(
                                                icon = Icons.Default.LockOpen,
                                                tileColor = Color(0xFFFF3B30),
                                                title = "Disable App Lock",
                                                isDestructive = true,
                                                onClick = { showDisableAuthDialog = true },
                                                testTag = "disable_app_lock_button"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating top bar with single Back arrow
                IosCompactFloatingTopBar(
                    title = "App Lock",
                    isCollapsed = appLockHeaderCollapsed,
                    onBack = { showAppLockPage = false },
                    hazeState = appLockPageHazeState,
                    backdrop = appLockHeaderBackdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backButtonTestTag = "app_lock_page_back_button",
                    titleTestTag = "app_lock_page_title",
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun SettingsProfileCard(
    email: String?,
    photoUrl: String?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit
) {
    val displayTitle = remember(email) {
        if (email.isNullOrBlank()) {
            "BaagBaan Account"
        } else {
            val prefix = email.substringBefore("@").replace('.', ' ').replace('_', ' ')
            prefix.split(' ')
                .filter { it.isNotBlank() }
                .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
                .ifBlank { email }
        }
    }
    val initial = remember(displayTitle) {
        displayTitle.firstOrNull()?.uppercase() ?: "B"
    }
    val shape = appCardShape()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .settingsLiquidGlassSurface(
                shape = shape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .clickable(onClick = onClick)
            .testTag("settings_accounts_row")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.72f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = displayTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Account, Cloud Sync & Profile",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open account",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun CustomBackgroundPickerRow(
    label: String,
    hasImage: Boolean,
    previewFile: java.io.File,
    version: Long,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    testTagPrefix: String
) {
    var thumb by remember(version) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(version, hasImage) {
        thumb = if (hasImage) withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(previewFile.absolutePath)?.asImageBitmap()
        } else null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val t = thumb
            if (t != null) {
                Image(
                    bitmap = t,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                ThemedIcon(
                    Icons.Default.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(
                if (hasImage) "Custom image set" else "Using default background",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val chooseTag = when (testTagPrefix) {
            "custom_bg_light" -> "custom_bg_light_choose"
            "custom_bg_dark" -> "custom_bg_dark_choose"
            else -> "${testTagPrefix}_choose"
        }
        TextButton(onClick = onPick, modifier = Modifier.testTag(chooseTag)) { Text("Choose") }
        if (hasImage) {
            IconButton(onClick = onRemove, modifier = Modifier.testTag("${testTagPrefix}_remove")) {
                ThemedIcon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}