package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.key
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.data.DeviceSessionManager
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.TabTransitionStyle
import kotlin.math.abs
import kotlin.math.absoluteValue
import com.example.ui.components.AgriBottomNav
import com.example.ui.components.AgriHeader
import com.example.ui.components.BottomEdgeProgressiveScrim
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import com.example.ui.components.AgriSegmentedControl
import com.example.ui.components.LocalMorphMenuOverlayController
import com.example.ui.components.MorphMenuOverlayController
import com.example.ui.components.MorphMenuOverlayHost
import com.example.ui.components.FarmerFormScreen
import com.example.ui.components.FarmerRecordsScreen
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.GlobalSearchResultsScreen
import com.example.ui.components.PruningSubTabs
import com.example.ui.components.RootstockSubTabs
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.theme.AgriRedPrimary
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.ui.theme.getSectionAccentColor
import com.example.ui.theme.toHexRgb

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import com.example.ui.components.attendance.AttendanceMainScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.components.UserAttendanceSection
import com.example.ui.components.UserBookingsSection

import com.example.ui.components.LoginScreen
import com.example.ui.components.BackupRestoreDialog
import com.example.ui.components.ContactDirectoryDialog
import com.example.ui.components.BookingConfirmationOverlay
import com.example.ui.components.BottomBarMorphController
import com.example.ui.components.BottomBarMorphHost
import com.example.ui.components.CompletionBurstController
import com.example.ui.components.CompletionBurstHost
import com.example.ui.components.LocalBottomBarMorphController
import com.example.ui.components.LocalCompletionBurstController
import com.example.ui.components.PaymentRemindersDialog
import com.example.ui.components.BusinessInfoDialog
import com.example.ui.components.MessageTemplateManagerScreen
import com.example.ui.components.AgriDashboardScreen
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.example.data.BusinessInfoRepository
import com.example.data.MessageTemplateRepository
import com.example.security.AppLockManager
import com.example.ui.components.security.AccountSettingsScreen
import com.example.ui.components.security.AppLockScreen
import com.example.ui.components.security.SettingsScreen
import com.google.firebase.auth.FirebaseAuth
import androidx.credentials.CredentialManager
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.exceptions.ClearCredentialException

import com.example.ui.animation.IosMotion
import com.example.ui.animation.iosSwipeBack
import com.example.ui.animation.pageOpenRise

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgriCropMainScreen(
    viewModel: CropViewModel,
    attendanceViewModel: AttendanceViewModel,
    notificationViewModel: NotificationViewModel? = null,
    appLockManager: AppLockManager? = null,
    payFlowViewModel: PayFlowViewModel? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val db = remember { com.example.data.AppDatabase.getDatabase(context, coroutineScope) }
    val resolvedPayFlowViewModel = payFlowViewModel ?: remember(db) {
        PayFlowViewModel(com.example.data.PayFlowRepository(db.payFlowDao()))
    }
    val auth = com.example.util.SafeFirebase.getAuth(context)
    var currentUser by remember { mutableStateOf(auth?.currentUser) }
    var isAttendanceActive by remember { mutableStateOf(false) }
    var isGardenPlanningActive by remember { mutableStateOf(false) }
    var isDashboardActive by remember {
        mutableStateOf(com.example.ui.theme.DisplayPreferences.defaultOpenTab == "Dashboard")
    }
    var isPayFlowActive by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var payFlowInitialPartyId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var isSettingsActive by remember { mutableStateOf(false) }
    var isAccountSettingsActive by remember { mutableStateOf(false) }
    var activeVarietyQuantityRequest by remember { mutableStateOf<VarietyQuantityOverlayRequest?>(null) }
    var lastVarietyQuantityRequest by remember { mutableStateOf<VarietyQuantityOverlayRequest?>(null) }
    LaunchedEffect(activeVarietyQuantityRequest) {
        if (activeVarietyQuantityRequest != null) {
            lastVarietyQuantityRequest = activeVarietyQuantityRequest
        }
    }

    val effectiveAppLockManager = remember { appLockManager ?: AppLockManager.getInstance(context.applicationContext) }
    val isAppLockEnabled by effectiveAppLockManager.isAppLockEnabled.collectAsState()
    val isAppLocked by effectiveAppLockManager.isLocked.collectAsState()

    val gardenPlanningViewModel: GardenPlanningViewModel = remember {
        val repository = com.example.data.GardenPlanningRepository(
            dao = db.gardenPlanningDao(),
            farmerContactDao = db.farmerContactDao(),
            recycleBinDao = db.recycleBinDao()
        )
        GardenPlanningViewModel(repository)
    }
    var isLoginActive by remember { mutableStateOf(currentUser == null) }
    var showNotificationCenter by remember { mutableStateOf(false) }
    var showBackupRestoreDialog by remember { mutableStateOf(false) }
    var showContactDirectoryDialog by remember { mutableStateOf(false) }
    var showPaymentRemindersDialog by remember { mutableStateOf(false) }
    val showPaymentRemindersFromVm by viewModel.showPaymentRemindersDialog.collectAsState()
    var showSeasonalRemindersDialog by remember { mutableStateOf(false) }
    val showSeasonalRemindersFromVm by viewModel.showSeasonalRemindersDialog.collectAsState()
    var showRecycleBinDialog by remember { mutableStateOf(false) }
    var showInventoryDialog by remember { mutableStateOf(false) }
    val showInventoryFromVm by viewModel.showInventoryDialog.collectAsState()
    var showThemePreferencesDialog by remember { mutableStateOf(false) }
    var showSetupWizardReplay by remember { mutableStateOf(false) }
    var showBusinessInfoDialog by remember { mutableStateOf(false) }
    var showQrScannerDialog by remember { mutableStateOf(false) }
    var isMessageTemplatesActive by remember { mutableStateOf(false) }
    var gardenEditNavTick by remember { mutableIntStateOf(0) }
    val dashboardListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val settingsListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val contactsListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val floatingRefreshOverlay = remember { com.example.ui.components.FloatingRefreshOverlayState() }

    LaunchedEffect(Unit) {
        val startTab = com.example.ui.theme.DisplayPreferences.defaultOpenTab
        if (startTab != "Dashboard") {
            viewModel.selectServiceCategory(startTab)
        }
        BusinessInfoRepository.startListening(context)
        MessageTemplateRepository.startListening(context)
    }

    val pendingWidgetAction by viewModel.pendingWidgetAction.collectAsState()
    LaunchedEffect(pendingWidgetAction, currentUser) {
        val action = pendingWidgetAction ?: return@LaunchedEffect
        if (currentUser == null) return@LaunchedEffect
        isSettingsActive = false
        isAccountSettingsActive = false
        isMessageTemplatesActive = false
        isAttendanceActive = false
        isDashboardActive = false
        isGardenPlanningActive = false
        showBusinessInfoDialog = false
        showContactDirectoryDialog = false
        showInventoryDialog = false
        viewModel.dismissInventoryManagement()
        showPaymentRemindersDialog = false
        viewModel.dismissPaymentReminders()
        showSeasonalRemindersDialog = false
        viewModel.dismissSeasonalReminders()
        showThemePreferencesDialog = false
        viewModel.closeGlobalSearch()
        when (action) {
            "records" -> {
                isPayFlowActive = false
                payFlowInitialPartyId = null
                viewModel.setViewMode(1)
                gardenPlanningViewModel.selectedTabIndex.value = 1
            }
            "payflow" -> {
                payFlowInitialPartyId = null
                isPayFlowActive = true
            }
            "new_entry" -> {
                isPayFlowActive = false
                payFlowInitialPartyId = null
                viewModel.setViewMode(0)
                gardenPlanningViewModel.resetToNewEntry()
            }
        }
        viewModel.clearWidgetAction()
    }

    val notifications by (notificationViewModel?.notifications?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val unreadCount by (notificationViewModel?.unreadCount?.collectAsState() ?: remember { mutableStateOf(0) })

    val selectedService by viewModel.selectedService.collectAsState()
    val viewMode by viewModel.viewMode.collectAsState()
    val gardenTabIndex by gardenPlanningViewModel.selectedTabIndex.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val pureBlackEnabled by viewModel.pureBlackEnabled.collectAsState()
    val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isDark = when (themeMode) {
        com.example.ui.AppThemeMode.SYSTEM -> isSystemDark
        com.example.ui.AppThemeMode.LIGHT -> false
        com.example.ui.AppThemeMode.DARK, com.example.ui.AppThemeMode.AMOLED -> true
    }
    val isMaterialLook = com.example.ui.theme.MaterialLookPreference.enabled
    val materialDynamicPrimary = MaterialTheme.colorScheme.primary
    val accentColorHex by viewModel.accentColorHex.collectAsState()
    val effectiveAccentHex = remember(materialDynamicPrimary) { materialDynamicPrimary.toHexRgb() }
    val selectedPaletteId by viewModel.selectedPaletteId.collectAsState()
    val parsedPaletteColor = materialDynamicPrimary
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isGlobalSearchActive by viewModel.isGlobalSearchActive.collectAsState()

    val selectedPruningSubTab by viewModel.selectedPruningSubTab.collectAsState()
    val selectedRootstockSubTab by viewModel.selectedRootstockSubTab.collectAsState()
    val selectedGenevaOption by viewModel.selectedGenevaOption.collectAsState()
    val filteredCropRecords by viewModel.filteredRecords.collectAsState()
    val cropRecordsCount = filteredCropRecords.size

    val hazeState = remember { HazeState() }

    val snackbarHostState = remember { SnackbarHostState() }
    val morphMenuOverlayController = remember { MorphMenuOverlayController() }
    val recordCardMorphController = remember { com.example.ui.animation.RecordCardMorphController() }
    val bottomBarMorphController = remember { BottomBarMorphController() }
    val completionBurstController = remember { CompletionBurstController() }

    val userDashboardViewModel = remember { UserDashboardViewModel() }
    val dashboardUserMsg by userDashboardViewModel.userMessage.collectAsState()

    LaunchedEffect(currentUser) {
        userDashboardViewModel.refreshUser()
    }

    val performLogout: () -> Unit = {
        val loggingOutUid = currentUser?.uid
        coroutineScope.launch {
            if (!loggingOutUid.isNullOrBlank()) {
                withTimeoutOrNull(1500L) {
                    runCatching {
                        DeviceSessionManager.markCurrentSessionLoggedOut(context, loggingOutUid)
                    }
                }
            }
            auth?.signOut()
            try {
                val credentialManager = CredentialManager.create(context)
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: ClearCredentialException) {
                e.printStackTrace()
            } catch (e: Throwable) {
                e.printStackTrace()
            } finally {
                currentUser = null
                isAccountSettingsActive = false
                isSettingsActive = false
                isLoginActive = true
            }
        }
    }

    DisposableEffect(currentUser?.uid) {
        val activeUid = currentUser?.uid
        var listener: ListenerRegistration? = null
        var isDisposed = false
        var hasTriggeredRevocation = false

        val setupJob = if (!activeUid.isNullOrBlank()) {
            coroutineScope.launch {
                // Verify server session status FIRST so a remotely revoked device that was
                // closed or offline never overwrites revoked=true back to false.
                val isValid = DeviceSessionManager.registerOrRefreshSession(
                    context = context,
                    uid = activeUid,
                    isFreshSignIn = false
                )
                if (isDisposed) return@launch
                if (!isValid) {
                    if (!hasTriggeredRevocation) {
                        hasTriggeredRevocation = true
                        android.widget.Toast.makeText(
                            context,
                            "You were logged out from another device",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("You were logged out from another device")
                        }
                        performLogout()
                    }
                    return@launch
                }
                listener = DeviceSessionManager.observeCurrentSessionRevocation(context, activeUid) {
                    if (isDisposed || hasTriggeredRevocation) return@observeCurrentSessionRevocation
                    hasTriggeredRevocation = true
                    android.widget.Toast.makeText(
                        context,
                        "You were logged out from another device",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("You were logged out from another device")
                    }
                    performLogout()
                }
            }
        } else {
            null
        }

        onDispose {
            isDisposed = true
            setupJob?.cancel()
            listener?.remove()
            listener = null
        }
    }

    val statusHaptics = com.example.ui.haptics.rememberHaptics()
    LaunchedEffect(dashboardUserMsg) {
        dashboardUserMsg?.let { msg ->
            val lower = msg.lowercase()
            val isErr = listOf("error", "failed", "invalid", "unable", "cannot", "required", "please").any { it in lower }
            statusHaptics.play(
                if (isErr) com.example.ui.haptics.Haptic.Error else com.example.ui.haptics.Haptic.Success,
                com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS
            )
            snackbarHostState.showSnackbar(msg)
            userDashboardViewModel.clearUserMessage()
        }
    }

    LaunchedEffect(Unit) {
        val user = auth?.currentUser
        if (user != null && !user.isEmailVerified) {
            performLogout()
        }
    }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            val lower = msg.lowercase()
            val isErr = listOf("error", "failed", "invalid", "unable", "cannot", "required", "please").any { it in lower }
            statusHaptics.play(
                if (isErr) com.example.ui.haptics.Haptic.Error else com.example.ui.haptics.Haptic.Success,
                com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS
            )
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    CompositionLocalProvider(
        com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) hazeState else null),
        LocalMorphMenuOverlayController provides morphMenuOverlayController,
        com.example.ui.animation.LocalRecordCardMorphController provides recordCardMorphController,
        LocalBottomBarMorphController provides bottomBarMorphController,
        LocalCompletionBurstController provides completionBurstController
    ) {
    if (showNotificationCenter && notificationViewModel != null) {
        NotificationCenterSheet(
            notifications = notifications,
            unreadCount = unreadCount,
            onDismiss = { showNotificationCenter = false },
            onMarkAsRead = { notificationViewModel.markAsRead(it) },
            onMarkAllAsRead = { notificationViewModel.markAllAsRead() },
            onDeleteNotification = { notificationViewModel.deleteNotification(it) },
            onClearAll = { notificationViewModel.deleteAllNotifications() },
            onClearRead = { notificationViewModel.deleteReadNotifications() },
            onUndoDelete = { notification -> notificationViewModel.reinsertNotification(notification) },
            onScheduleReminder = { title, message, triggerAtMillis ->
                notificationViewModel.sendReminder(context, title, message, triggerAtMillis)
            }
        )
    }

    if (showBackupRestoreDialog) {
        BackupRestoreDialog(
            onDismiss = { showBackupRestoreDialog = false }
        )
    }

    if (showRecycleBinDialog) {
        com.example.ui.components.RecycleBinDialog(
            onDismissRequest = { showRecycleBinDialog = false },
            db = db,
            isDark = isDark
        )
    }

    val selectedDetailCropRecord by viewModel.selectedDetailCropRecord.collectAsState()
    val selectedDetailGardenEntry by viewModel.selectedDetailGardenEntry.collectAsState()
    var lastDetailCropRecord by remember { mutableStateOf<com.example.data.CropRecord?>(null) }
    var lastDetailGardenEntry by remember { mutableStateOf<com.example.data.GardenPlanningEntry?>(null) }
    LaunchedEffect(selectedDetailCropRecord) {
        if (selectedDetailCropRecord != null) {
            lastDetailCropRecord = selectedDetailCropRecord
        }
    }
    LaunchedEffect(selectedDetailGardenEntry) {
        if (selectedDetailGardenEntry != null) {
            lastDetailGardenEntry = selectedDetailGardenEntry
        }
    }

    val currentRootScreen = when {
        isLoginActive -> "LOGIN"
        showThemePreferencesDialog -> "THEME"
        showQrScannerDialog -> "SCAN_QR"
        showContactDirectoryDialog -> "CONTACTS"
        showInventoryDialog || showInventoryFromVm -> "INVENTORY"
        showPaymentRemindersDialog || showPaymentRemindersFromVm -> "PAYMENT_REMINDERS"
        showSeasonalRemindersDialog || showSeasonalRemindersFromVm -> "SEASONAL_REMINDERS"
        isMessageTemplatesActive -> "TEMPLATES"
        showBusinessInfoDialog -> "BUSINESS_INFO"
        isAccountSettingsActive && currentUser != null -> "ACCOUNT_SETTINGS"
        isSettingsActive -> "SETTINGS"
        isDashboardActive -> "DASHBOARD"
        isAttendanceActive -> "ATTENDANCE"
        isGlobalSearchActive -> "SEARCH"
        else -> "MAIN"
    }

    val isLockedNow = isAppLockEnabled && isAppLocked
    val shouldShowSetupWizard = !isLoginActive && !isLockedNow && (
        showSetupWizardReplay || !com.example.ui.theme.OnboardingPreferences.hasCompletedSetup
    )
    val isMainChromeVisible = currentRootScreen == "MAIN" &&
        !isPayFlowActive &&
        activeVarietyQuantityRequest == null &&
        selectedDetailCropRecord == null &&
        selectedDetailGardenEntry == null &&
        !shouldShowSetupWizard &&
        !isLockedNow &&
        !showNotificationCenter &&
        !showBackupRestoreDialog &&
        !showRecycleBinDialog

    val crashScreenLabel = when (currentRootScreen) {
        "LOGIN" -> "Login"
        "THEME" -> "Appearance & Theme"
        "SCAN_QR" -> "QR Scanner"
        "CONTACTS" -> "Contacts Directory"
        "INVENTORY" -> "Inventory"
        "PAYMENT_REMINDERS" -> "Payment Reminders"
        "SEASONAL_REMINDERS" -> "Seasonal Reminders"
        "TEMPLATES" -> "Message Templates"
        "BUSINESS_INFO" -> "Business Info"
        "ACCOUNT_SETTINGS" -> "Account Settings"
        "SETTINGS" -> "Settings"
        "DASHBOARD" -> "Dashboard"
        "ATTENDANCE" -> "Attendance"
        "SEARCH" -> "Global Search"
        else -> when {
            selectedService.equals("Bookings", ignoreCase = true) -> "Bookings"
            selectedService.equals("Attendance", ignoreCase = true) -> "Attendance"
            selectedService.equals("Garden Planning", ignoreCase = true) ->
                "Garden Planning - ${if (gardenTabIndex == 0) "New Entry" else "Records"}"
            else -> "$selectedService - ${if (viewMode == 0) "New Entry" else "Records"}"
        }
    }
    androidx.compose.runtime.SideEffect {
        com.example.util.CrashReporter.currentScreenName = when {
            activeVarietyQuantityRequest != null -> "Variety Quantity"
            isPayFlowActive -> "PayFlow"
            else -> crashScreenLabel
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentRootScreen,
        transitionSpec = {
            if (com.example.ui.theme.LiquidGlassPreference.enabled && !com.example.ui.theme.MaterialLookPreference.enabled) {
                fadeIn(tween(120)) togetherWith ExitTransition.None
            } else {
                val isReduced = IosMotion.isReducedMotion(context)
                val topLevelScreens = setOf("MAIN", "DASHBOARD", "ATTENDANCE")
                val isTopLevelTransition = initialState in topLevelScreens && targetState in topLevelScreens

                if (isTopLevelTransition) {
                    val tabOrder = { s: String ->
                        when (s) {
                            "MAIN" -> 0
                            "DASHBOARD" -> 1
                            "ATTENDANCE" -> 2
                            else -> 0
                        }
                    }
                    val direction = if (tabOrder(targetState) >= tabOrder(initialState)) 1 else -1
                    IosMotion.tabCrossfade(isReduced, direction)
                } else if (initialState == "LOGIN" || targetState == "LOGIN") {
                    val direction = if (targetState == "LOGIN") -1 else 1
                    IosMotion.tabCrossfade(isReduced, direction)
                } else {
                    val rootRank = { s: String ->
                        when (s) {
                            "MAIN" -> 0
                            "DASHBOARD" -> 0
                            "ATTENDANCE" -> 0
                            "SEARCH" -> 1
                            "SETTINGS" -> 2
                            "ACCOUNT_SETTINGS" -> 3
                            "TEMPLATES" -> 3
                            "BUSINESS_INFO" -> 2
                            "SEASONAL_REMINDERS" -> 2
                            "PAYMENT_REMINDERS" -> 2
                            "INVENTORY" -> 2
                            "CONTACTS" -> 2
                            "SCAN_QR" -> 2
                            "THEME" -> 3
                            "PERMISSION_ONBOARDING" -> 4
                            else -> 5
                        }
                    }
                    val forward = rootRank(targetState) >= rootRank(initialState)
                    if (forward) {
                        IosMotion.forwardTransition(isReduced)
                    } else {
                        IosMotion.backTransition(isReduced)
                    }
                }
            }
        },
        label = "RootScreenTransition",
        modifier = modifier.fillMaxSize()
    ) { targetScreen ->
        val showPushEdgeShadow = transition.isRunning &&
            targetScreen != "MAIN" && targetScreen != "DASHBOARD" &&
            targetScreen != "ATTENDANCE" && targetScreen != "LOGIN"
        val swipeBackAction: (() -> Unit)? = when (targetScreen) {
            "SETTINGS" -> { { isSettingsActive = false } }
            "ACCOUNT_SETTINGS" -> { { isAccountSettingsActive = false } }
            "TEMPLATES" -> { { isMessageTemplatesActive = false } }
            "BUSINESS_INFO" -> { { showBusinessInfoDialog = false } }
            "DASHBOARD" -> { { isDashboardActive = false } }
            "SEARCH" -> { { viewModel.closeGlobalSearch() } }
            "INVENTORY" -> { { showInventoryDialog = false; viewModel.dismissInventoryManagement() } }
            "PAYMENT_REMINDERS" -> { { showPaymentRemindersDialog = false; viewModel.dismissPaymentReminders() } }
            "SEASONAL_REMINDERS" -> { { showSeasonalRemindersDialog = false; viewModel.dismissSeasonalReminders() } }
            "THEME" -> { { showThemePreferencesDialog = false } }
            "CONTACTS" -> { { showContactDirectoryDialog = false } }
            else -> null
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .iosSwipeBack(
                    enabled = swipeBackAction != null,
                    onBack = { swipeBackAction?.invoke() }
                )
                .drawBehind {
                    if (showPushEdgeShadow) {
                        val shadowWidthPx = 18.dp.toPx()
                        val peakAlpha = if (isDark) 0.38f else 0.16f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = peakAlpha)),
                                startX = -shadowWidthPx,
                                endX = 0f
                            ),
                            topLeft = Offset(-shadowWidthPx, 0f),
                            size = Size(shadowWidthPx, size.height)
                        )
                    }
                }
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (targetScreen) {
            "LOGIN" -> {
                LoginScreen(
                    onLoginSuccess = { userEmail ->
                        val signedInUser = auth?.currentUser
                        currentUser = signedInUser
                        userDashboardViewModel.refreshUser()
                        isLoginActive = false
                        signedInUser?.uid?.let { uid ->
                            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                DeviceSessionManager.registerOrRefreshSession(
                                    context = context,
                                    uid = uid,
                                    isFreshSignIn = true
                                )
                            }
                        }
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                com.example.data.FirestoreSyncManager().syncFromCloudToLocal(db.cropRecordDao(), db.attendanceDao(), db.gardenPlanningDao())
                            } catch (e: Exception) {
                                // Silent fail pattern matching onCreate / manual sync
                            }
                        }
                    },
                    onContinueAsGuest = {
                        isLoginActive = false
                    },
                    modifier = modifier
                )
            }
            "SETTINGS" -> {
                SettingsScreen(
                    appLockManager = effectiveAppLockManager,
                    themeMode = themeMode,
                    currentUserEmail = currentUser?.email,
                    currentUserPhotoUrl = currentUser?.photoUrl?.toString(),
                    onOpenThemeDialog = { showThemePreferencesDialog = true },
                    onNavigateToAccounts = {
                        if (currentUser != null) {
                            isAccountSettingsActive = true
                        } else {
                            isSettingsActive = false
                            isLoginActive = true
                        }
                    },
                    onLogout = {
                        isAccountSettingsActive = false
                        isSettingsActive = false
                        performLogout()
                    },
                    onNavigateToBackupRestore = { showBackupRestoreDialog = true },
                    onOpenRecycleBin = { showRecycleBinDialog = true },
                    onNavigateToBusinessInfo = { showBusinessInfoDialog = true },
                    onNavigateToMessageTemplates = { isMessageTemplatesActive = true },
                    onBack = { isSettingsActive = false },
                    customPaletteColor = parsedPaletteColor,
                    listState = settingsListState,
                    modifier = modifier
                )
            }
            "ACCOUNT_SETTINGS" -> {
                val activeUser = currentUser
                if (activeUser != null) {
                    AccountSettingsScreen(
                        user = activeUser,
                        themeMode = themeMode,
                        onBack = { isAccountSettingsActive = false },
                        onSwitchAccount = {
                            isAccountSettingsActive = false
                            isSettingsActive = false
                            performLogout()
                            isLoginActive = true
                        },
                        onLogout = {
                            isAccountSettingsActive = false
                            isSettingsActive = false
                            performLogout()
                        },
                        onAccountDeleted = {
                            isAccountSettingsActive = false
                            isSettingsActive = false
                            performLogout()
                        },
                        onSyncNow = {
                            try {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    com.example.data.FirestoreSyncManager().syncFromCloudToLocal(
                                        db.cropRecordDao(),
                                        db.attendanceDao(),
                                        db.gardenPlanningDao()
                                    )
                                }
                                Result.success(Unit)
                            } catch (e: Exception) {
                                Result.failure(e)
                            }
                        },
                        onUserUpdated = {
                            currentUser = auth?.currentUser
                            userDashboardViewModel.refreshUser()
                        },
                        customPaletteColor = parsedPaletteColor,
                        modifier = modifier
                    )
                }
            }
            "TEMPLATES" -> {
                MessageTemplateManagerScreen(
                    onNavigateBack = { isMessageTemplatesActive = false },
                    modifier = modifier
                )
            }
            "BUSINESS_INFO" -> {
                BusinessInfoDialog(
                    onDismiss = { showBusinessInfoDialog = false },
                    modifier = modifier
                )
            }
            "DASHBOARD" -> {
                AgriDashboardScreen(
                    viewModel = viewModel,
                    userDashboardViewModel = userDashboardViewModel,
                    gardenPlanningViewModel = gardenPlanningViewModel,
                    currentUserEmail = currentUser?.email,
                    onBack = { isDashboardActive = false },
                    onNavigateToCategory = { category ->
                        viewModel.selectServiceCategory(category)
                        gardenPlanningViewModel.resetToNewEntry()
                        isDashboardActive = false
                    },
                    onNavigateToSettings = { isSettingsActive = true },
                    onNavigateToInventory = { showInventoryDialog = true },
                    onNavigateToContactDirectory = { showContactDirectoryDialog = true },
                    onNavigateToAttendance = { isAttendanceActive = true },
                    onNavigateToPaymentReminders = { showPaymentRemindersDialog = true },
                    onNavigateToCalendar = {
                        viewModel.selectServiceCategory("Garden Planning")
                        gardenPlanningViewModel.resetToNewEntry()
                        isDashboardActive = false
                    },
                    onNavigateToSeasonalReminders = { showSeasonalRemindersDialog = true },
                    onNavigateToQrCode = { showQrScannerDialog = true },
                    onNavigateToPayFlow = {
                        payFlowInitialPartyId = null
                        isPayFlowActive = true
                    },
                    hazeState = hazeState,
                    listState = dashboardListState,
                    modifier = modifier
                )
            }
            "ATTENDANCE" -> {
                AttendanceMainScreen(
                    viewModel = attendanceViewModel,
                    onNavigateBackToMain = { isAttendanceActive = false },
                    themeMode = themeMode,
                    selectedColorHex = effectiveAccentHex,
                    onSelectThemeMode = { mode -> viewModel.setThemeMode(context, mode) },
                    onSelectColorHex = { hex -> viewModel.setAccentColorHex(context, hex) },
                    searchQuery = searchQuery,
                    onSearchQueryChange = { newQuery -> viewModel.setSearchQuery(newQuery) },
                    isSearchActive = isGlobalSearchActive,
                    onSearchActiveChange = { active -> if (active) viewModel.openGlobalSearch() else viewModel.closeGlobalSearch() },
                    onToggleSearch = { viewModel.openGlobalSearch() },
                    onNavigateToAttendance = { isAttendanceActive = true },
                    onNavigateToBookings = { viewModel.selectServiceCategory("Bookings") },
                    onNavigateToBackupRestore = { showBackupRestoreDialog = true },
                    onNavigateToContactDirectory = { showContactDirectoryDialog = true },
                    onNavigateToPaymentReminders = { showPaymentRemindersDialog = true },
                    onNavigateToSeasonalReminders = { showSeasonalRemindersDialog = true },
                    onNavigateToInventory = { showInventoryDialog = true },
                    onOpenRecycleBin = { showRecycleBinDialog = true },
                    onNavigateToDashboard = { isDashboardActive = true },
                    onNavigateToLogin = { isLoginActive = true },
                    onNavigateToGardenPlanning = {
                        isAttendanceActive = false
                        viewModel.selectServiceCategory("Garden Planning")
                    },
                    unreadNotificationCount = unreadCount,
                    onOpenNotifications = { showNotificationCenter = true },
                    currentUserEmail = currentUser?.email,
                    currentUserPhotoUrl = currentUser?.photoUrl?.toString(),
                    onLogout = performLogout,
                    onManualSync = {
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            com.example.data.FirestoreSyncManager().syncFromCloudToLocal(db.cropRecordDao(), db.attendanceDao(), db.gardenPlanningDao())
                        }
                    },
                    onNavigateToSettings = { isSettingsActive = true },
                    modifier = modifier
                )
            }
            "SEARCH" -> {
                GlobalSearchResultsScreen(
                    viewModel = viewModel,
                    gardenPlanningViewModel = gardenPlanningViewModel,
                    onBack = { viewModel.closeGlobalSearch() },
                    onOpenContactDirectory = { showContactDirectoryDialog = true },
                    onOpenPayFlowParty = { partyId ->
                        payFlowInitialPartyId = partyId
                        isPayFlowActive = true
                    },
                    onOpenInventory = { showInventoryDialog = true },
                    onOpenWorkers = { isAttendanceActive = true },
                    modifier = modifier
                )
            }
            "INVENTORY" -> {
                com.example.ui.components.InventoryManagementDialog(
                    onDismissRequest = {
                        showInventoryDialog = false
                        viewModel.dismissInventoryManagement()
                    },
                    db = db,
                    isDark = isDark,
                    viewModel = viewModel,
                    selectedColorHex = effectiveAccentHex,
                    modifier = modifier
                )
            }
            "PAYMENT_REMINDERS" -> {
                PaymentRemindersDialog(
                    onDismiss = {
                        showPaymentRemindersDialog = false
                        viewModel.dismissPaymentReminders()
                    },
                    viewModel = viewModel,
                    customPaletteColor = parsedPaletteColor,
                    onOpenPayFlowParty = { partyId ->
                        payFlowInitialPartyId = partyId
                        isPayFlowActive = true
                    },
                    modifier = modifier
                )
            }
            "SEASONAL_REMINDERS" -> {
                com.example.ui.components.SeasonalRemindersDialog(
                    onDismiss = {
                        showSeasonalRemindersDialog = false
                        viewModel.dismissSeasonalReminders()
                    },
                    viewModel = viewModel,
                    customPaletteColor = parsedPaletteColor,
                    modifier = modifier
                )
            }
            "THEME" -> {
                com.example.ui.components.ThemeColoursDialog(
                    themeMode = themeMode,
                    pureBlackEnabled = pureBlackEnabled,
                    selectedColorHex = accentColorHex,
                    selectedPaletteId = selectedPaletteId,
                    onSelectThemeMode = { mode -> viewModel.setThemeMode(context, mode) },
                    onSetPureBlackEnabled = { enabled -> viewModel.setPureBlackEnabled(context, enabled) },
                    onSelectColorHex = { hex -> viewModel.setAccentColorHex(context, hex) },
                    onSelectPaletteId = { id -> viewModel.setSelectedPaletteId(context, id) },
                    onDismissRequest = { showThemePreferencesDialog = false },
                    onOpenSetupWizard = { showSetupWizardReplay = true },
                    modifier = modifier
                )
            }
            "SCAN_QR" -> {
                com.example.ui.components.QrScannerDialog(
                    onDismissRequest = { showQrScannerDialog = false },
                    onQrScanned = { rawQr ->
                        showQrScannerDialog = false
                        viewModel.handleDeepLinkString(rawQr) { errMsg ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(errMsg)
                            }
                        }
                    },
                    customPaletteColor = parsedPaletteColor,
                    modifier = modifier
                )
            }
            "CONTACTS" -> {
                ContactDirectoryDialog(
                    onDismiss = { showContactDirectoryDialog = false },
                    customPaletteColor = parsedPaletteColor,
                    listState = contactsListState,
                    modifier = modifier
                )
            }
            else -> {
                val displayHeaderTitle = when {
                    selectedService.equals("Imported", ignoreCase = true) -> "Imported Plants"
                    selectedService.equals("Rootstocks", ignoreCase = true) -> "Imported Rootstocks"
                    selectedService.equals("Bookings", ignoreCase = true) -> "Bookings"
                    selectedService.equals("Attendance", ignoreCase = true) -> "Worker Attendance"
                    selectedService.equals("Garden Planning", ignoreCase = true) || selectedService.equals("Garden", ignoreCase = true) -> "Garden Planning"
                    else -> selectedService
                }

                val sectionAccentColor = if (DisplayPreferences.sectionAccentEnabled) {
                    materialDynamicPrimary
                } else {
                    materialDynamicPrimary
                }

                val isAmoled = (themeMode == AppThemeMode.AMOLED) || (isDark && pureBlackEnabled)
                val materialBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
                val rootBgBrush = remember(isDark, isAmoled, sectionAccentColor, isMaterialLook, materialBg) {
                    if (isMaterialLook) {
                        androidx.compose.ui.graphics.SolidColor(materialBg)
                    } else {
                        getAppDimBackgroundBrush(sectionAccentColor, isDark = isDark, isAmoled = isAmoled)
                    }
                }

                val mainTabs = remember {
                    listOf(
                        "Local Plants",
                        "Imported",
                        "Rootstocks",
                        "Site Visit",
                        "Pruning",
                        "Garden Planning"
                    )
                }

                val initialTabIndex = remember {
                    val idx = mainTabs.indexOfFirst { it.equals(selectedService, ignoreCase = true) }
                    if (idx >= 0) idx else 0
                }

                val pagerState = rememberPagerState(
                    initialPage = initialTabIndex,
                    pageCount = { mainTabs.size }
                )

                var animatingNavTargetPage by remember { mutableIntStateOf(-1) }
                var navAnimationJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
                val pagerAlpha = remember { Animatable(1f) }
                var navRiseTarget by remember { mutableIntStateOf(-1) }
                var navRiseTick by remember { mutableIntStateOf(0) }

                // Synchronize tab when user finishes swiping to a new page
                LaunchedEffect(pagerState.settledPage, pagerState.isScrollInProgress) {
                    if (!pagerState.isScrollInProgress && animatingNavTargetPage == -1 && pagerState.settledPage in mainTabs.indices) {
                        val targetCategory = mainTabs[pagerState.settledPage]
                        if (!selectedService.equals(targetCategory, ignoreCase = true)) {
                            viewModel.selectServiceCategory(targetCategory)
                            if (targetCategory.equals("Garden Planning", ignoreCase = true)) {
                                gardenPlanningViewModel.resetToNewEntry()
                            }
                        }
                    }
                }

                // Synchronize pager when tab is selected from outside (e.g. dashboard, search, edit)
                LaunchedEffect(selectedService, gardenEditNavTick) {
                    val targetIndex = mainTabs.indexOfFirst { it.equals(selectedService, ignoreCase = true) }
                    if (targetIndex >= 0 &&
                        (gardenEditNavTick > 0 && selectedService.equals("Garden Planning", ignoreCase = true) && pagerState.currentPage != targetIndex ||
                            (targetIndex != pagerState.currentPage &&
                                targetIndex != pagerState.targetPage &&
                                targetIndex != animatingNavTargetPage))
                    ) {
                        navAnimationJob?.cancel()
                        navAnimationJob = null
                        animatingNavTargetPage = -1
                        pagerState.scrollToPage(targetIndex)
                    }
                }

                CompositionLocalProvider(
                    com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) hazeState else null)
                ) {
                    var isHeaderBlurActive by remember { mutableStateOf(false) }
                    LaunchedEffect(pagerState.currentPage) {
                        isHeaderBlurActive = false
                    }
                    val isCurrentTabGarden = selectedService.equals("Garden Planning", ignoreCase = true)
                    val isNewEntryActive = !selectedService.equals("Bookings", ignoreCase = true) &&
                        !selectedService.equals("Attendance", ignoreCase = true) &&
                        (if (isCurrentTabGarden) gardenTabIndex == 0 else viewMode == 0)
                    val currentPageCategory = mainTabs.getOrElse(pagerState.currentPage) { "Local Plants" }
                    val isCurrentPageNewEntry = !selectedService.equals("Bookings", ignoreCase = true) &&
                        !selectedService.equals("Attendance", ignoreCase = true) &&
                        (if (currentPageCategory.equals("Garden Planning", ignoreCase = true)) {
                            gardenTabIndex == 0
                        } else {
                            viewMode == 0
                        })
                    com.example.ui.theme.EnsureLegibleStatusBarIcons(
                        isDark = isDark,
                        isAmoled = isAmoled,
                        forceSolidLightCanvas = false
                    )

                    Box(
                        modifier = modifier.fillMaxSize()
                    ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(rootBgBrush)
                            .then(
                                if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                    Modifier.hazeSource(state = hazeState, zIndex = 0f)
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        if (!selectedService.equals("Bookings", ignoreCase = true) &&
                            !selectedService.equals("Attendance", ignoreCase = true)
                        ) {
                            val currentTabCategory = mainTabs.getOrElse(pagerState.currentPage) { "Local Plants" }
                            val isCurrentTabGarden = currentTabCategory.equals("Garden Planning", ignoreCase = true)
                            val isRecordsActiveNow = if (isCurrentTabGarden) gardenTabIndex == 1 else viewMode != 0
                            val mainWallpaperScreen = if (isRecordsActiveNow) {
                                com.example.ui.theme.WallpaperScreen.RECORDS
                            } else {
                                com.example.ui.theme.WallpaperScreen.NEW_ENTRY
                            }
                            PremiumGlassAmbientBackdrop(
                                accentColor = sectionAccentColor ?: Color(0xFF4CAF50),
                                isDark = isDark,
                                isAmoled = isAmoled,
                                screen = mainWallpaperScreen
                            )
                        }
                    }
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { _ ->
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            CompositionLocalProvider(
                                com.example.ui.components.LocalFloatingRefreshOverlay provides floatingRefreshOverlay
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                if (selectedService.equals("Bookings", ignoreCase = true)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                                    Modifier.hazeSource(state = hazeState, zIndex = 1f)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        UserBookingsSection(viewModel = userDashboardViewModel)
                                    }
                                } else if (selectedService.equals("Attendance", ignoreCase = true)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                                    Modifier.hazeSource(state = hazeState, zIndex = 1f)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        UserAttendanceSection(viewModel = userDashboardViewModel)
                                    }
                                } else {
                                    Box(modifier = Modifier.fillMaxSize()) {

                                        val overlayReducedMotion = remember(context) {
                                            IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled || !DisplayPreferences.pageAnimationsEnabled
                                        }
                                        val isFullScreenOverlayOpen = isPayFlowActive ||
                                            activeVarietyQuantityRequest != null ||
                                            selectedDetailCropRecord != null ||
                                            selectedDetailGardenEntry != null
                                        val isAnyMajorModalOpen = isFullScreenOverlayOpen ||
                                            showBackupRestoreDialog ||
                                            showRecycleBinDialog ||
                                            showNotificationCenter
                                        val overlayParallaxShift by animateFloatAsState(
                                            targetValue = if (isFullScreenOverlayOpen) 1f else 0f,
                                            animationSpec = if (overlayReducedMotion) snap() else spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = 322f
                                            ),
                                            label = "MainOverlayParallax"
                                        )
                                        val modalDepthScale by animateFloatAsState(
                                            targetValue = if (isAnyMajorModalOpen && !overlayReducedMotion) 0.965f else 1f,
                                            animationSpec = if (overlayReducedMotion) snap() else IosMotion.IosInteractiveSpring,
                                            label = "MainModalDepthScale"
                                        )
                                        val modalDepthAlpha by animateFloatAsState(
                                            targetValue = if (isAnyMajorModalOpen && !overlayReducedMotion) 0.92f else 1f,
                                            animationSpec = if (overlayReducedMotion) snap() else IosMotion.IosInteractiveSpring,
                                            label = "MainModalDepthAlpha"
                                        )
                                        val onGardenSelectThemeMode = remember(viewModel, context) {
                                            { mode: AppThemeMode -> viewModel.setThemeMode(context, mode) }
                                        }
                                        val onGardenSelectColorHex = remember(viewModel, context) {
                                            { hex: String -> viewModel.setAccentColorHex(context, hex) }
                                        }
                                        val onGardenSearchQueryChange = remember(viewModel) {
                                            { newQuery: String -> viewModel.setSearchQuery(newQuery) }
                                        }
                                        val onGardenSearchActiveChange = remember(viewModel) {
                                            { active: Boolean ->
                                                if (active) viewModel.openGlobalSearch() else viewModel.closeGlobalSearch()
                                            }
                                        }
                                        val onGardenToggleSearch = remember(viewModel) { { viewModel.openGlobalSearch() } }
                                        val onGardenNavigateAttendance = remember { { isAttendanceActive = true } }
                                        val onGardenNavigateBookings = remember(viewModel) { { viewModel.selectServiceCategory("Bookings") } }
                                        val onGardenNavigateBackup = remember { { showBackupRestoreDialog = true } }
                                        val onGardenNavigateContacts = remember { { showContactDirectoryDialog = true } }
                                        val onGardenNavigatePayReminders = remember { { showPaymentRemindersDialog = true } }
                                        val onGardenNavigateSeasonalReminders = remember { { showSeasonalRemindersDialog = true } }
                                        val onGardenNavigateInventory = remember { { showInventoryDialog = true } }
                                        val onGardenOpenRecycleBin = remember { { showRecycleBinDialog = true } }
                                        val onGardenNavigateDashboard = remember { { isDashboardActive = true } }
                                        val onGardenNavigateLogin = remember { { isLoginActive = true } }
                                        val onGardenNavigateGarden = remember(viewModel) { { viewModel.selectServiceCategory("Garden Planning") } }
                                        val onGardenOpenNotifications = remember { { showNotificationCenter = true } }
                                        val onGardenManualSync = remember(coroutineScope, db) {
                                            {
                                                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                    com.example.data.FirestoreSyncManager().syncFromCloudToLocal(
                                                        db.cropRecordDao(),
                                                        db.attendanceDao(),
                                                        db.gardenPlanningDao()
                                                    )
                                                }
                                                Unit
                                            }
                                        }
                                        val onGardenNavigateSettings = remember { { isSettingsActive = true } }
                                        val onGardenOpenDetail = remember(viewModel) {
                                            { entry: com.example.data.GardenPlanningEntry -> viewModel.openGardenEntryDetail(entry) }
                                        }
                                        val onOpenVarietyQuantity = remember {
                                            { request: VarietyQuantityOverlayRequest -> activeVarietyQuantityRequest = request }
                                        }

                                        HorizontalPager(
                                            state = pagerState,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .then(
                                                    if (
                                                        pagerAlpha.value != 1f ||
                                                        overlayParallaxShift != 0f ||
                                                        modalDepthScale != 1f ||
                                                        modalDepthAlpha != 1f
                                                    ) {
                                                        Modifier.graphicsLayer {
                                                            alpha = pagerAlpha.value * modalDepthAlpha
                                                            scaleX = modalDepthScale
                                                            scaleY = modalDepthScale
                                                            translationX = -overlayParallaxShift * (size.width * 0.08f)
                                                        }
                                                    } else {
                                                        Modifier
                                                    }
                                                ),
                                            beyondViewportPageCount = 0,
                                            key = { page -> mainTabs.getOrElse(page) { "$page" } }
                                        ) { page ->
                                            val tabCategory = mainTabs.getOrElse(page) { "Local Plants" }
                                            val formListState = androidx.compose.foundation.lazy.rememberLazyListState()
                                            val recordsListState = androidx.compose.foundation.lazy.rememberLazyListState()

                                            val isGarden = tabCategory.equals("Garden Planning", ignoreCase = true)
                                            val isRecordsActive = if (isGarden) gardenTabIndex == 1 else viewMode != 0
                                            val activeTabListState = if (isRecordsActive) recordsListState else formListState

                                            LaunchedEffect(activeTabListState, isRecordsActive, pagerState.currentPage, page) {
                                                if (pagerState.currentPage == page) {
                                                    androidx.compose.runtime.snapshotFlow {
                                                        activeTabListState.canScrollBackward
                                                    }
                                                        .distinctUntilChanged()
                                                        .collect { canScroll ->
                                                            if (pagerState.currentPage == page) {
                                                                isHeaderBlurActive = canScroll
                                                            }
                                                        }
                                                }
                                            }

                                            val pagerReducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
                                            Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .pageOpenRise(pagerState = pagerState, page = page, navTarget = navRiseTarget, navTick = navRiseTick)
                                                        .graphicsLayer {
                                                            if (pagerReducedMotion || !DisplayPreferences.animationsEnabled) {
                                                                scaleX = 1f
                                                                scaleY = 1f
                                                                alpha = 1f
                                                                translationX = 0f
                                                            } else {
                                                                val pageOffset = pagerState.getOffsetDistanceInPages(page)
                                                                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                                                                if (absOffset <= 0.001f) {
                                                                    scaleX = 1f
                                                                    scaleY = 1f
                                                                    alpha = 1f
                                                                    translationX = 0f
                                                                } else {
                                                                    val scale = lerp(1f, 0.985f, absOffset)
                                                                    scaleX = scale
                                                                    scaleY = scale
                                                                    alpha = lerp(1f, 0.85f, absOffset)
                                                                    translationX = 0f
                                                                }
                                                            }
                                                        }
                                                ) {
                                                    if (tabCategory.equals("Garden Planning", ignoreCase = true)) {
                                                        com.example.ui.components.GardenPlanningScreen(
                                                            viewModel = gardenPlanningViewModel,
                                                            onBack = null,
                                                            showHeader = false,
                                                            formListState = formListState,
                                                            recordsListState = recordsListState,
                                                            isDark = isDark,
                                                            themeMode = themeMode,
                                                            selectedColorHex = effectiveAccentHex,
                                                            hazeState = hazeState,
                                                            onSelectThemeMode = onGardenSelectThemeMode,
                                                            onSelectColorHex = onGardenSelectColorHex,
                                                            searchQuery = searchQuery,
                                                            onSearchQueryChange = onGardenSearchQueryChange,
                                                            isSearchActive = isGlobalSearchActive,
                                                            onSearchActiveChange = onGardenSearchActiveChange,
                                                            onToggleSearch = onGardenToggleSearch,
                                                            onNavigateToAttendance = onGardenNavigateAttendance,
                                                            onNavigateToBookings = onGardenNavigateBookings,
                                                            onNavigateToBackupRestore = onGardenNavigateBackup,
                                                            onNavigateToContactDirectory = onGardenNavigateContacts,
                                                            onNavigateToPaymentReminders = onGardenNavigatePayReminders,
                                                            onNavigateToSeasonalReminders = onGardenNavigateSeasonalReminders,
                                                            onNavigateToInventory = onGardenNavigateInventory,
                                                            onOpenRecycleBin = onGardenOpenRecycleBin,
                                                            onNavigateToDashboard = onGardenNavigateDashboard,
                                                            onNavigateToLogin = onGardenNavigateLogin,
                                                            onNavigateToGardenPlanning = onGardenNavigateGarden,
                                                            unreadNotificationCount = unreadCount,
                                                            onOpenNotifications = onGardenOpenNotifications,
                                                            currentUserEmail = currentUser?.email,
                                                            currentUserPhotoUrl = currentUser?.photoUrl?.toString(),
                                                            onLogout = performLogout,
                                                            onManualSync = onGardenManualSync,
                                                            onNavigateToSettings = onGardenNavigateSettings,
                                                            onOpenDetail = onGardenOpenDetail,
                                                            onOpenVarietyQuantity = onOpenVarietyQuantity,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        val density = LocalDensity.current
                                                        var pageFloatingControlsHeightPx by remember { mutableIntStateOf(0) }
                                                        val pageFloatingControlsHeightDp = with(density) { pageFloatingControlsHeightPx.toDp() }
                                                        val editingRecordId by viewModel.editingRecordId.collectAsState()
                                                        val isEditingCurrentRecord = editingRecordId != null
                                                        val allCropRecords by viewModel.allRecords.collectAsState(initial = emptyList())
                                                        val pageRecordsCount = remember(
                                                            allCropRecords,
                                                            tabCategory,
                                                            selectedPruningSubTab,
                                                            selectedRootstockSubTab,
                                                            selectedGenevaOption
                                                        ) {
                                                            allCropRecords.count { record ->
                                                                if (!record.serviceType.equals(tabCategory, ignoreCase = true)) return@count false
                                                                when {
                                                                    tabCategory.equals("Pruning", ignoreCase = true) ->
                                                                        record.plantVariety.equals(selectedPruningSubTab, ignoreCase = true)
                                                                    tabCategory.equals("Rootstocks", ignoreCase = true) -> {
                                                                        val genevaOption = selectedGenevaOption
                                                                        if (selectedRootstockSubTab.startsWith("Geneva") && genevaOption != null) {
                                                                            record.rootstock.contains(genevaOption, ignoreCase = true)
                                                                        } else {
                                                                            record.rootstock.contains(selectedRootstockSubTab, ignoreCase = true)
                                                                        }
                                                                    }
                                                                    else -> true
                                                                }
                                                            }
                                                        }
                                                        val pageAccentColor = sectionAccentColor

                                                        Box(modifier = Modifier.fillMaxSize()) {
                                                            AnimatedContent(
                                                                targetState = viewMode,
                                                                transitionSpec = {
                                                                    val direction = if (targetState > initialState) 1 else -1
                                                                    IosMotion.segmentedGlide(pagerReducedMotion, direction)
                                                                },
                                                                modifier = Modifier.fillMaxSize(),
                                                                label = "FormRecordsSwitch"
                                                            ) { activeMode ->
                                                                when (activeMode) {
                                                                    0 -> FarmerFormScreen(
                                                                        viewModel = viewModel,
                                                                        pageCategory = tabCategory,
                                                                        hazeState = hazeState,
                                                                        lazyListState = formListState,
                                                                        showFloatingTabs = false,
                                                                        externalFloatingControlsHeightDp = pageFloatingControlsHeightDp
                                                                    )
                                                                    else -> {
                                                                        com.example.util.CrashReporter.currentScreenName = "Records (FarmerRecordsScreen)"
                                                                        FarmerRecordsScreen(
                                                                            viewModel = viewModel,
                                                                            pageCategory = tabCategory,
                                                                            hazeState = hazeState,
                                                                            listState = recordsListState,
                                                                            onOpenVarietyQuantity = onOpenVarietyQuantity,
                                                                            showFloatingTabs = false,
                                                                            externalFloatingControlsHeightDp = pageFloatingControlsHeightDp
                                                                        )
                                                                    }
                                                                }
                                                            }

                                                            Column(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopCenter)
                                                                    .fillMaxWidth()
                                                                    .padding(
                                                                        start = 16.dp,
                                                                        end = 16.dp,
                                                                        top = rememberScrollUnderHeaderTopPadding()
                                                                    )
                                                                    .onSizeChanged { pageFloatingControlsHeightPx = it.height }
                                                                    .then(
                                                                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                                                            Modifier.hazeSource(state = hazeState, zIndex = 2f)
                                                                        } else {
                                                                            Modifier
                                                                        }
                                                                    ),
                                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                                            ) {
                                                                AgriSegmentedControl(
                                                                    selectedMode = viewMode,
                                                                    onModeSelected = { viewModel.setViewMode(it) },
                                                                    hazeState = hazeState,
                                                                    newEntryLabel = if (isEditingCurrentRecord) "Edit Entry" else "New Entry",
                                                                    recordsLabel = "Records ($pageRecordsCount)",
                                                                    accentColor = pageAccentColor,
                                                                    modifier = Modifier.fillMaxWidth()
                                                                )
                                                                if (tabCategory.equals("Pruning", ignoreCase = true)) {
                                                                    PruningSubTabs(
                                                                        selectedSubTab = selectedPruningSubTab,
                                                                        onSelectSubTab = { viewModel.selectPruningSubTab(it) },
                                                                        accentColor = pageAccentColor,
                                                                        hazeState = hazeState,
                                                                        modifier = Modifier.fillMaxWidth()
                                                                    )
                                                                } else if (tabCategory.equals("Rootstocks", ignoreCase = true)) {
                                                                    RootstockSubTabs(
                                                                        selectedSubTab = selectedRootstockSubTab,
                                                                        selectedGenevaOption = selectedGenevaOption,
                                                                        onSelectSubTab = { subTab, genevaOpt ->
                                                                            viewModel.selectRootstockSubTab(subTab, genevaOpt)
                                                                        },
                                                                        accentColor = pageAccentColor,
                                                                        hazeState = hazeState,
                                                                        modifier = Modifier.fillMaxWidth()
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                            if (isMainChromeVisible) {
                            // Floating Top Header with Progressive Scrim — composed AFTER scrolling content so
                            // both Compose draw order and glass layering order always keep it on top.
                            AgriHeader(
                                title = displayHeaderTitle,
                                isScrolling = isHeaderBlurActive,
                                scrollOffset = 0f,
                                themeMode = themeMode,
                                accentColor = sectionAccentColor,
                                selectedColorHex = effectiveAccentHex,
                                onSelectThemeMode = { mode -> viewModel.setThemeMode(context, mode) },
                                onSelectColorHex = { hex -> viewModel.setAccentColorHex(context, hex) },
                                searchQuery = searchQuery,
                                onSearchQueryChange = { newQuery ->
                                    viewModel.setSearchQuery(newQuery)
                                },
                                isSearchActive = isGlobalSearchActive,
                                onSearchActiveChange = { active ->
                                    if (active) viewModel.openGlobalSearch() else viewModel.closeGlobalSearch()
                                },
                                onToggleSearch = {
                                    viewModel.openGlobalSearch()
                                },
                                onNavigateToAttendance = {
                                    coroutineScope.launch {
                                        kotlinx.coroutines.yield()
                                        isAttendanceActive = true
                                    }
                                },
                                onNavigateToBookings = {
                                    viewModel.selectServiceCategory("Bookings")
                                },
                                onNavigateToBackupRestore = {
                                    showBackupRestoreDialog = true
                                },
                                onNavigateToContactDirectory = {
                                    showContactDirectoryDialog = true
                                },
                                onNavigateToPaymentReminders = {
                                    showPaymentRemindersDialog = true
                                },
                                onNavigateToSeasonalReminders = {
                                    showSeasonalRemindersDialog = true
                                },
                                onNavigateToInventory = {
                                    showInventoryDialog = true
                                },
                                onOpenRecycleBin = {
                                    showRecycleBinDialog = true
                                },
                                onOpenThemeDialog = {
                                    showThemePreferencesDialog = true
                                },
                                onNavigateToDashboard = {
                                    coroutineScope.launch {
                                        kotlinx.coroutines.yield()
                                        isDashboardActive = true
                                    }
                                },
                                onNavigateToPayFlow = {
                                    coroutineScope.launch {
                                        kotlinx.coroutines.yield()
                                        isDashboardActive = false
                                        isAttendanceActive = false
                                        isSettingsActive = false
                                        isAccountSettingsActive = false
                                        isMessageTemplatesActive = false
                                        viewModel.closeGlobalSearch()
                                        isPayFlowActive = true
                                    }
                                },
                                onNavigateToLogin = {
                                    coroutineScope.launch {
                                        kotlinx.coroutines.yield()
                                        isLoginActive = true
                                    }
                                },
                                onNavigateToGardenPlanning = {
                                    viewModel.selectServiceCategory("Garden Planning")
                                    gardenPlanningViewModel.resetToNewEntry()
                                },
                                onNavigateToSettings = {
                                    coroutineScope.launch {
                                        kotlinx.coroutines.yield()
                                        isSettingsActive = true
                                    }
                                },
                                onNavigateToBusinessInfo = {
                                    showBusinessInfoDialog = true
                                },
                                onNavigateToMessageTemplates = {
                                    coroutineScope.launch {
                                        kotlinx.coroutines.yield()
                                        isMessageTemplatesActive = true
                                    }
                                },
                                unreadNotificationCount = unreadCount,
                                onOpenNotifications = {
                                    showNotificationCenter = true
                                },
                                currentUserEmail = currentUser?.email,
                                currentUserPhotoUrl = currentUser?.photoUrl?.toString(),
                                onLogout = performLogout,
                                onManualSync = {
                                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        com.example.data.FirestoreSyncManager().syncFromCloudToLocal(db.cropRecordDao(), db.attendanceDao(), db.gardenPlanningDao())
                                    }
                                },
                                onBack = if (isAttendanceActive) ({ isAttendanceActive = false }) else if (selectedService.equals("Attendance", ignoreCase = true)) ({ viewModel.selectServiceCategory("Local Plants") }) else null,
                                hazeState = hazeState,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .zIndex(20f)
                            )
                            }

                            if (floatingRefreshOverlay.entries.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .zIndex(100f)
                                ) {
                                    floatingRefreshOverlay.entries.forEach { entry ->
                                        com.example.ui.components.FloatingLeafRefreshIndicator(
                                            state = entry.state,
                                            isRefreshing = entry.isRefreshing,
                                            modifier = Modifier.align(Alignment.TopCenter)
                                        )
                                    }
                                }
                            }

                            // Matching Bottom Progressive Edge Blur directly behind AgriBottomNav
                            // (skipped in Liquid Glass mode so the nav bar refracts the live screen directly with zero double blur)
                            if (!com.example.ui.theme.LiquidGlassPreference.enabled || com.example.ui.theme.MaterialLookPreference.enabled) {
                                BottomEdgeProgressiveScrim(
                                    hazeState = hazeState,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .zIndex(9f)
                                )
                            }

                            val onBottomNavCategorySelected = remember(mainTabs, gardenPlanningViewModel, viewModel, pagerState, coroutineScope, context) {
                                { category: String ->
                                    val targetIndex = mainTabs.indexOfFirst { it.equals(category, ignoreCase = true) }
                                    if (category.equals("Garden Planning", ignoreCase = true) || category.equals("Garden", ignoreCase = true)) {
                                        gardenPlanningViewModel.resetToNewEntry()
                                    }
                                    viewModel.selectServiceCategory(category)
                                    if (targetIndex >= 0 && targetIndex != pagerState.currentPage) {
                                        animatingNavTargetPage = targetIndex
                                        navAnimationJob?.cancel()
                                        navAnimationJob = coroutineScope.launch {
                                            try {
                                                // Skip nav tab slide and fade when global or page animations are disabled.
                                                val reduce = IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled || !DisplayPreferences.pageAnimationsEnabled
                                                val distance = abs(targetIndex - pagerState.currentPage)
                                                if (reduce) {
                                                    pagerAlpha.snapTo(1f)
                                                    pagerState.scrollToPage(targetIndex)
                                                } else if (distance <= 1) {
                                                    pagerState.animateScrollToPage(page = targetIndex, animationSpec = IosMotion.tabPagerSpring())
                                                } else {
                                                    // Far tab: instant snap with crisp subtle crossfade-settle (no intermediate tab flicker).
                                                    pagerAlpha.snapTo(0.92f)
                                                    navRiseTarget = targetIndex
                                                    navRiseTick++
                                                    pagerState.scrollToPage(targetIndex)
                                                    withContext(NonCancellable) {
                                                        pagerAlpha.animateTo(1f, tween(durationMillis = 140))
                                                    }
                                                }
                                            } finally {
                                                if (animatingNavTargetPage == targetIndex) {
                                                    animatingNavTargetPage = -1
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (isMainChromeVisible) {
                            // Floating Bottom Navigation Bar with Liquid-Glass Lens + contextual Bottom Bar Morph
                            BottomBarMorphHost(
                                controller = bottomBarMorphController,
                                collapsedContent = {
                                    AgriBottomNav(
                                        selectedCategory = selectedService,
                                        onCategorySelected = onBottomNavCategorySelected,
                                        hazeState = hazeState,
                                        accentColor = sectionAccentColor,
                                        pagerState = pagerState
                                    )
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .zIndex(10f)
                            )
                            }

                            // Full-screen booking confirmation overlay
                            BookingConfirmationOverlay()

                            // Centered milestone Completion Burst celebration badge
                            CompletionBurstHost(
                                controller = completionBurstController,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .zIndex(25f)
                            )

                            val onPostSaveNewEntry = remember(gardenPlanningViewModel, viewModel) {
                                { snapshot: com.example.ui.components.PostSaveBookingSnapshot ->
                                    if (snapshot.recordType == "gardenplanning") {
                                        gardenPlanningViewModel.resetToNewEntry()
                                        viewModel.selectServiceCategory("Garden Planning")
                                    } else {
                                        viewModel.resetForm()
                                        viewModel.setViewMode(0)
                                    }
                                }
                            }
                            // Dismissible post-save confirmation bar with 1-tap WhatsApp Receipt / Confirm / New Entry
                            com.example.ui.components.PostSaveBookingActionSheet(
                                isDark = isDark,
                                isAmoled = isAmoled,
                                accentColor = sectionAccentColor,
                                onDoneNewEntry = onPostSaveNewEntry,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .zIndex(15f)
                            )
                        }
                    }
                }
                }
            }
        }
        }
    }

        val skipOverlayAnim = remember(context) {
            IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled || !DisplayPreferences.pageAnimationsEnabled
        }
        val iosParallaxIntSpring = remember(skipOverlayAnim) {
            if (skipOverlayAnim) snap<IntOffset>()
            else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 322f)
        }
        val iosParallaxFloatSpring = remember(skipOverlayAnim) {
            if (skipOverlayAnim) snap<Float>()
            else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 322f)
        }
        val overlayEnter = slideInHorizontally(animationSpec = iosParallaxIntSpring) { it } +
            fadeIn(animationSpec = iosParallaxFloatSpring, initialAlpha = 0.92f)
        val overlayExit = slideOutHorizontally(animationSpec = iosParallaxIntSpring) { it } +
            fadeOut(animationSpec = iosParallaxFloatSpring)

        val onDismissCropDetail = remember(viewModel) { { viewModel.dismissCropRecordDetail() } }
        val onEditCropDetail = remember(viewModel) {
            { rec: com.example.data.CropRecord ->
                viewModel.dismissCropRecordDetail()
                viewModel.loadRecordForEditing(rec)
                isSettingsActive = false
                isAccountSettingsActive = false
                isDashboardActive = false
                isAttendanceActive = false
                isPayFlowActive = false
                isMessageTemplatesActive = false
                viewModel.closeGlobalSearch()
            }
        }
        val onDeleteCropDetail = remember(viewModel) {
            { rec: com.example.data.CropRecord ->
                viewModel.dismissCropRecordDetail()
                viewModel.deleteRecord(rec)
            }
        }
        val onUpdateCropDetail: suspend (com.example.data.CropRecord) -> Unit = remember(viewModel) {
            { updatedRec ->
                viewModel.openCropRecordDetail(updatedRec)
                viewModel.updateRecordSync(updatedRec)
            }
        }

        // Full-screen edge-to-edge View Details overlays hosted inside MainActivity's window
        com.example.ui.animation.RecordCardMorphOverlay(
            visible = selectedDetailCropRecord != null,
            sourceBounds = recordCardMorphController.cropSourceBounds,
            skipAnimation = skipOverlayAnim,
            fallbackEnter = overlayEnter,
            fallbackExit = overlayExit,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(30f)
        ) {
            val activeRecord = selectedDetailCropRecord ?: lastDetailCropRecord
            if (activeRecord != null) {
                key(activeRecord.id) {
                    com.example.ui.components.BookingRecordDetailDialog(
                        record = activeRecord,
                        onDismiss = onDismissCropDetail,
                        onEdit = onEditCropDetail,
                        onDelete = onDeleteCropDetail,
                        onUpdateRecord = onUpdateCropDetail,
                        customPaletteColor = parsedPaletteColor,
                        hazeState = hazeState
                    )
                }
            }
        }

        val onDismissGardenDetail = remember(viewModel) { { viewModel.dismissGardenEntryDetail() } }
        val onEditGardenDetail = remember(viewModel, gardenPlanningViewModel) {
            { edited: com.example.data.GardenPlanningEntry ->
                gardenPlanningViewModel.loadEntryForEdit(edited)
                gardenPlanningViewModel.selectedTabIndex.value = 0
                viewModel.selectServiceCategory("Garden Planning")
                gardenEditNavTick++
                viewModel.dismissGardenEntryDetail()
                isSettingsActive = false
                isAccountSettingsActive = false
                isDashboardActive = false
                isAttendanceActive = false
                isPayFlowActive = false
                isMessageTemplatesActive = false
                viewModel.closeGlobalSearch()
            }
        }

        com.example.ui.animation.RecordCardMorphOverlay(
            visible = selectedDetailGardenEntry != null,
            sourceBounds = recordCardMorphController.gardenSourceBounds,
            skipAnimation = skipOverlayAnim,
            fallbackEnter = overlayEnter,
            fallbackExit = overlayExit,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(30f)
        ) {
            val activeEntry = selectedDetailGardenEntry ?: lastDetailGardenEntry
            if (activeEntry != null) {
                key(activeEntry.id) {
                    com.example.ui.components.GardenBookingRecordDetailDialog(
                        entry = activeEntry,
                        viewModel = gardenPlanningViewModel,
                        isDark = isDark,
                        onDismiss = onDismissGardenDetail,
                        onEdit = onEditGardenDetail,
                        paletteAccent = parsedPaletteColor ?: MaterialTheme.colorScheme.primary,
                        hazeState = hazeState
                    )
                }
            }
        }

        val onClosePayFlow = remember {
            {
                isPayFlowActive = false
                payFlowInitialPartyId = null
            }
        }
        androidx.activity.compose.BackHandler(enabled = isPayFlowActive, onBack = onClosePayFlow)

        AnimatedVisibility(
            visible = isPayFlowActive,
            enter = overlayEnter,
            exit = overlayExit,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(25f)
        ) {
            com.example.ui.components.payflow.PayFlowScreen(
                viewModel = resolvedPayFlowViewModel,
                initialPartyId = payFlowInitialPartyId,
                customPaletteColor = parsedPaletteColor,
                onBack = onClosePayFlow
            )
        }

        val onCloseVarietyQuantity = remember { { activeVarietyQuantityRequest = null } }
        androidx.activity.compose.BackHandler(
            enabled = activeVarietyQuantityRequest != null,
            onBack = onCloseVarietyQuantity
        )

        AnimatedVisibility(
            visible = activeVarietyQuantityRequest != null,
            enter = overlayEnter,
            exit = overlayExit,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(30f)
        ) {
            val req = activeVarietyQuantityRequest ?: lastVarietyQuantityRequest
            if (req != null) {
                com.example.ui.components.VarietyQuantityScreen(
                    title = req.bookTitle,
                    rows = req.rows,
                    totalQuantity = req.totalQuantity,
                    unitLabel = req.unitLabel,
                    isDark = isDark,
                    paletteAccent = req.accentColor,
                    totalBookings = req.totalBookings,
                    wallpaperScreen = com.example.ui.theme.WallpaperScreen.RECORDS,
                    onRenameOrMergeVariety = { oldName, newName ->
                        val updatedCount = req.onRenameVariety(oldName, newName)
                        if (updatedCount > 0) {
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                activeVarietyQuantityRequest?.let { current ->
                                    val mergedRows = com.example.ui.components.mergeVarietyRowsAfterRename(
                                        current.rows,
                                        oldName,
                                        newName
                                    )
                                    activeVarietyQuantityRequest = current.copy(rows = mergedRows)
                                }
                            }
                        }
                        updatedCount
                    },
                    onSelectVarietyFilter = { varietyName ->
                        req.onSelectVariety(varietyName)
                        activeVarietyQuantityRequest = null
                    },
                    onBack = onCloseVarietyQuantity
                )
            }
        }

        // First-time Setup Wizard (shown right after login when not yet completed, or replayed from Appearance).
        // Strictly placed BELOW AppLockScreen so App Lock is NEVER bypassed.
        AnimatedVisibility(
            visible = shouldShowSetupWizard,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(220)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(50f)
        ) {
            com.example.ui.components.AppSetupOnboardingScreen(
                themeMode = themeMode,
                pureBlackEnabled = pureBlackEnabled,
                selectedPaletteId = selectedPaletteId,
                onSelectThemeMode = { mode -> viewModel.setThemeMode(context, mode) },
                onSetPureBlackEnabled = { enabled -> viewModel.setPureBlackEnabled(context, enabled) },
                onSelectPaletteId = { id -> viewModel.setSelectedPaletteId(context, id) },
                onComplete = {
                    showSetupWizardReplay = false
                },
                isReplayFromSettings = showSetupWizardReplay,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Production-ready App Lock authentication overlay when enabled and locked
        if (isLockedNow) {
            AppLockScreen(
                appLockManager = effectiveAppLockManager,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(100f)
            )
        }

        // In-window host for MorphPopupMenu overlays so Liquid Glass refraction works safely above all screens.
        MorphMenuOverlayHost(
            controller = morphMenuOverlayController,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(999f)
        )
    }
}

data class VarietyQuantityOverlayRequest(
    val bookTitle: String,
    val rows: List<com.example.util.VarietyQuantityRow>,
    val totalQuantity: Int,
    val unitLabel: String,
    val accentColor: Color,
    val isGardenPlanning: Boolean,
    val totalBookings: Int? = null,
    val onSelectVariety: (String) -> Unit,
    val onRenameVariety: suspend (oldName: String, newName: String) -> Int
)


