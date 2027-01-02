package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.AttendanceRepository
import com.example.data.CropRecordRepository
import com.example.data.GardenPlanningRepository
import com.example.data.PayFlowRepository
import com.example.security.AppLockManager
import com.example.ui.AgriCropMainScreen
import com.example.ui.AppThemeMode
import com.example.ui.AttendanceViewModel
import com.example.ui.AttendanceViewModelFactory
import com.example.ui.CropViewModel
import com.example.ui.CropViewModelFactory
import com.example.ui.PayFlowViewModel
import com.example.ui.PayFlowViewModelFactory
import com.example.ui.theme.MyApplicationTheme

import com.example.data.NotificationRepository
import com.example.notifications.NotificationHelper
import com.example.ui.NotificationViewModel
import com.example.ui.NotificationViewModelFactory

import com.example.data.FirestoreSyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    companion object {
        var createCount: Int = 0
        private var hasShownLaunchOverlayThisProcess: Boolean = false
    }

    private lateinit var appLockManager: AppLockManager
    private var cropViewModel: CropViewModel? = null
    @Volatile
    private var isRootGestureActive: Boolean = false

    override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
        when (ev?.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> isRootGestureActive = true
            android.view.MotionEvent.ACTION_UP,
            android.view.MotionEvent.ACTION_CANCEL -> isRootGestureActive = false
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        createCount++
        super.onCreate(savedInstanceState)

        com.example.util.CrashReporter.install(applicationContext)
        com.example.util.SafeFirebase.init(this)
        com.example.util.CrashReporter.reinstallAfterSdkInit(applicationContext)

        appLockManager = AppLockManager.getInstance(applicationContext)
        com.example.ui.theme.LiquidGlassPreference.init(applicationContext)
        com.example.ui.theme.LiquidGlassScopePreferences.init(applicationContext)
        com.example.ui.theme.MaterialLookPreference.init(applicationContext)
        com.example.ui.theme.LiquidGlassSettings.init(applicationContext)
        com.example.ui.theme.IconPresetSettings.init(applicationContext)
        com.example.ui.theme.CustomBackgroundPreference.init(applicationContext)
        com.example.ui.theme.WallpaperScopePreferences.init(applicationContext)
        com.example.ui.theme.DisplayPreferences.init(applicationContext)
        com.example.ui.theme.HapticScopePreferences.init(applicationContext)
        com.example.ui.theme.OnboardingPreferences.init(applicationContext)
        com.example.ui.theme.DisplayPreferences.applyRefreshRate(this)
        appLockManager.applySecureWindowFlag(this)

        enableEdgeToEdge()

        NotificationHelper.createNotificationChannels(this)

        val database = AppDatabase.getDatabase(this, lifecycleScope)
        val gardenPlanningRepository = GardenPlanningRepository(database.gardenPlanningDao(), database.farmerContactDao(), database.recycleBinDao())
        val cropRepository = CropRecordRepository(database.cropRecordDao(), database.farmerContactDao(), database.recycleBinDao(), database.inventoryDao(), context = this)
        val cropFactory = CropViewModelFactory(cropRepository, gardenPlanningRepository)
        val cropViewModel = ViewModelProvider(this, cropFactory)[CropViewModel::class.java]
        this.cropViewModel = cropViewModel

        cropViewModel.handleDeepLinkUri(intent?.data)
        handleWidgetPaymentIntent(intent)
        handleSeasonalIntent(intent)
        handleInventoryIntent(intent)
        handleOrchardWidgetActionIntent(intent)

        com.example.data.SeasonalTaskRepository.startListening(this)

        val attendanceRepository = AttendanceRepository(database.attendanceDao())
        val attendanceFactory = AttendanceViewModelFactory(attendanceRepository)
        val attendanceViewModel = ViewModelProvider(this, attendanceFactory)[AttendanceViewModel::class.java]

        val notificationRepository = NotificationRepository(database.notificationDao())
        val notificationFactory = NotificationViewModelFactory(notificationRepository)
        val notificationViewModel = ViewModelProvider(this, notificationFactory)[NotificationViewModel::class.java]

        val payFlowRepository = PayFlowRepository(database.payFlowDao())
        val payFlowFactory = PayFlowViewModelFactory(payFlowRepository)
        val payFlowViewModel = ViewModelProvider(this, payFlowFactory)[PayFlowViewModel::class.java]

        // Asynchronously sync Cloud Firestore database records (Local Plants, Imported Plants, Pruning, Site Visit, Rootstocks, Bookings, Attendance & Inventory)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val syncManager = FirestoreSyncManager()
                syncManager.syncFromCloudToLocal(database.cropRecordDao(), database.attendanceDao())
                syncManager.syncInventoryFromCloudToLocal(database.inventoryDao())
            } catch (e: Exception) {
                // Log or ignore network error during initial offline sync
            }
        }

        cropViewModel.loadThemeSettings(this)

        cropViewModel.setOnBookingSavedListener { farmerName, serviceType, serialNo, expectedDelivery ->
            notificationViewModel.sendBookingConfirmation(
                context = this,
                farmerName = farmerName,
                serviceType = serviceType,
                serialNo = serialNo
            )
            if (expectedDelivery.isNotBlank()) {
                notificationViewModel.sendReminder(
                    context = this,
                    title = "Expected Delivery Reminder",
                    message = "Delivery for $farmerName ($serviceType) is scheduled for $expectedDelivery."
                )
            }
        }

        // Synchronously capture any recent ANR, native crash, signal kill, or unlogged crash
        // BEFORE reading crash_log.txt so CrashDiagnosticScreen shows on Frame 1.
        val capturedAbnormalExit = runCatching {
            com.example.util.CrashReporter.captureRecentAbnormalExitSync(this)
        }.getOrDefault(false)

        // Rapid-crash loop detector: trigger Safe Mode (Pure Flat, zero backdrop/RenderEffect
        // overhead) immediately after an abnormal exit or repeated interrupted launches (<6s).
        val isConfigRecreation = savedInstanceState != null
        val safetyPrefs = applicationContext.getSharedPreferences("startup_safety_prefs", android.content.Context.MODE_PRIVATE)
        val previousQuickCrashes = safetyPrefs.getInt("consecutive_quick_crashes", 0)
        if (capturedAbnormalExit || (!isConfigRecreation && previousQuickCrashes >= 2)) {
            runCatching {
                com.example.ui.theme.LiquidGlassPreference.setEnabled(applicationContext, false)
            }
            if (!capturedAbnormalExit && !isConfigRecreation && previousQuickCrashes >= 2) {
                runCatching {
                    val existing = com.example.util.CrashReporter.readCrashLog(this)
                    if (existing.isNullOrBlank()) {
                        val note = buildString {
                            appendLine("=== SAFE MODE ACTIVATED ===")
                            appendLine("Detected an interrupted launch ($previousQuickCrashes quick exit(s) under 6s).")
                            appendLine("Safe Mode (Pure Flat) was enabled to bypass Liquid Glass shaders and backdrop effects.")
                            appendLine("You can re-enable Liquid Glass anytime in Appearance settings.")
                        }
                        com.example.util.CrashReporter.writeCrashLog(this, note)
                    }
                }
            }
        }

        val initialCrashLog = runCatching {
            com.example.util.CrashReporter.readCrashLog(this)
        }.getOrNull()

        if (initialCrashLog != null) {
            runCatching {
                com.example.ui.theme.LiquidGlassPreference.setEnabled(applicationContext, false)
            }
            safetyPrefs.edit()
                .putInt("consecutive_quick_crashes", 0)
                .apply()
        } else if (!isConfigRecreation) {
            safetyPrefs.edit()
                .putInt("consecutive_quick_crashes", previousQuickCrashes + 1)
                .apply()
        }

        setContent {
            var activeCrashLog by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(initialCrashLog)
            }

            // Once UI stays alive for 6 seconds, clear the rapid-crash counter.
            androidx.compose.runtime.LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(6000L)
                safetyPrefs.edit()
                    .putInt("consecutive_quick_crashes", 0)
                    .apply()
            }

            val crashLogSnapshot = activeCrashLog
            if (crashLogSnapshot != null) {
                com.example.util.CrashDiagnosticScreen(
                    context = this@MainActivity,
                    crashLog = crashLogSnapshot,
                    onResetGlassSettings = {
                        runCatching {
                            com.example.ui.theme.LiquidGlassPreference.setEnabled(applicationContext, false)
                            com.example.ui.theme.LiquidGlassSettings.resetPrefsAndDefaultsNoSnapshot(
                                context = applicationContext,
                                isDark = false
                            )
                        }
                        safetyPrefs.edit().putInt("consecutive_quick_crashes", 0).commit()
                        com.example.util.CrashReporter.clearCrashLog(this@MainActivity)
                        activeCrashLog = null
                    },
                    onDismiss = {
                        activeCrashLog = null
                    }
                )
            } else {
                val themeMode by cropViewModel.themeMode.collectAsState()
                val pureBlackEnabled by cropViewModel.pureBlackEnabled.collectAsState()
                val accentHex by cropViewModel.accentColorHex.collectAsState()
                val selectedPaletteId by cropViewModel.selectedPaletteId.collectAsState()

                val isDarkSystem = isSystemInDarkTheme()
                val effectiveIsDark = when (themeMode) {
                    AppThemeMode.SYSTEM -> isDarkSystem
                    AppThemeMode.LIGHT -> false
                    AppThemeMode.DARK, AppThemeMode.AMOLED -> true
                }
                val effectiveIsAmoled = (themeMode == AppThemeMode.AMOLED) || (effectiveIsDark && pureBlackEnabled)

                val customAccentArgb = com.example.ui.theme.DisplayPreferences.customAccentArgb
                val manualPalette = androidx.compose.runtime.remember(selectedPaletteId) {
                    com.example.ui.theme.getPredefinedPaletteById(selectedPaletteId)
                }
                val usePhoneWallpaperPalette = manualPalette == null &&
                    customAccentArgb == 0 &&
                    android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                val effectivePaletteForTheme = androidx.compose.runtime.remember(
                    manualPalette,
                    usePhoneWallpaperPalette,
                    accentHex,
                    selectedPaletteId,
                    customAccentArgb
                ) {
                    when {
                        manualPalette != null -> com.example.ui.theme.resolveAppPalette(selectedPaletteId, accentHex)
                        customAccentArgb != 0 -> com.example.ui.theme.resolveAppPalette(selectedPaletteId, accentHex)
                        usePhoneWallpaperPalette -> null
                        else -> com.example.ui.theme.resolveAppPalette("apple_bloom", accentHex)
                    }
                }

                val accentColor = androidx.compose.runtime.remember(effectivePaletteForTheme, effectiveIsDark, effectiveIsAmoled) {
                    effectivePaletteForTheme?.getPrimary(isDark = effectiveIsDark, isAmoled = effectiveIsAmoled)
                        ?: com.example.ui.theme.AgriRedPrimary
                }

                MyApplicationTheme(
                    themeMode = themeMode,
                    pureBlackEnabled = pureBlackEnabled,
                    accentColor = accentColor,
                    palette = effectivePaletteForTheme,
                    dynamicColor = usePhoneWallpaperPalette
                ) {
                    com.example.ui.theme.EnsureLegibleStatusBarIcons(
                        isDark = effectiveIsDark,
                        isAmoled = effectiveIsAmoled
                    )
                    var showLaunchOverlay by androidx.compose.runtime.remember {
                        val shouldShow = !hasShownLaunchOverlayThisProcess &&
                            !com.example.ui.animation.IosMotion.isReducedMotion(this@MainActivity) &&
                            com.example.ui.theme.DisplayPreferences.animationsEnabled
                        if (!shouldShow) {
                            hasShownLaunchOverlayThisProcess = true
                        }
                        androidx.compose.runtime.mutableStateOf(shouldShow)
                    }
                    val rootBgColor = if (effectiveIsAmoled) {
                        androidx.compose.ui.graphics.Color.Black
                    } else {
                        androidx.compose.material3.MaterialTheme.colorScheme.background
                    }
                    val inWindowDialogHost = androidx.compose.runtime.remember {
                        com.example.ui.components.InWindowDialogHostState()
                    }
                    val morphMenuOverlayController = androidx.compose.runtime.remember {
                        com.example.ui.components.MorphMenuOverlayController()
                    }
                    val glassMagnifierController = androidx.compose.runtime.remember {
                        com.example.ui.components.GlassMagnifierController()
                    }
                    val sheetPushBackState = androidx.compose.runtime.remember {
                        com.example.ui.components.LiquidSheetPushBackState()
                    }
                    val reduceMotionRoot = androidx.compose.runtime.remember(this@MainActivity) {
                        com.example.ui.animation.IosMotion.isReducedMotion(this@MainActivity)
                    }
                    val skipPushBack = reduceMotionRoot || !com.example.ui.theme.DisplayPreferences.animationsEnabled
                    val pushBackProgress by animateFloatAsState(
                        targetValue = if (sheetPushBackState.isActive && !skipPushBack) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.90f, stiffness = 360f),
                        label = "SheetPushBackProgress"
                    )
                    val realGlassActive = com.example.ui.theme.isRealGlassActive()
                    val attachRootHazeSource = realGlassActive || com.example.ui.theme.MaterialLookPreference.enabled
                    val rootHazeState = rememberHazeState()
                    CompositionLocalProvider(
                        com.example.ui.components.LocalInWindowDialogHost provides inWindowDialogHost,
                        com.example.ui.components.LocalMorphMenuOverlayController provides morphMenuOverlayController,
                        com.example.ui.components.LocalInWindowGlassHostAvailable provides realGlassActive,
                        com.example.ui.components.LocalAppGlassHazeState provides (if (realGlassActive) rootHazeState else null),
                        com.example.ui.components.LocalGlassMagnifierController provides glassMagnifierController,
                        com.example.ui.components.LocalSheetPushBackState provides sheetPushBackState
                    ) {
                        val rootHostContent: @Composable () -> Unit = {
                            val pushBackFrameColor = if (pushBackProgress > 0.005f) {
                                if (effectiveIsDark || effectiveIsAmoled) Color.Black
                                else Color.Black.copy(alpha = 0.22f * pushBackProgress)
                            } else {
                                Color.Transparent
                            }
                            Box(
                                modifier = Modifier.fillMaxSize()
                            ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(rootBgColor)
                                    .then(
                                        if (attachRootHazeSource) {
                                            Modifier.hazeSource(state = rootHazeState, zIndex = 0f)
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(pushBackFrameColor)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(
                                            if (attachRootHazeSource) {
                                                Modifier.hazeSource(state = rootHazeState, zIndex = 1f)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .then(
                                            if (pushBackProgress > 0.005f) {
                                                Modifier.graphicsLayer {
                                                    val scale = lerp(1f, 0.945f, pushBackProgress)
                                                    scaleX = scale
                                                    scaleY = scale
                                                    translationY = 10.dp.toPx() * pushBackProgress
                                                    transformOrigin = TransformOrigin(0.5f, 0.08f)
                                                }
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    val mainScreenContent: @Composable () -> Unit = {
                                        AgriCropMainScreen(
                                            viewModel = cropViewModel,
                                            attendanceViewModel = attendanceViewModel,
                                            notificationViewModel = notificationViewModel,
                                            appLockManager = appLockManager,
                                            payFlowViewModel = payFlowViewModel
                                        )
                                        com.example.ui.components.AmbientScreenEffectOverlay(
                                            effect = com.example.ui.theme.DisplayPreferences.ambientScreenEffect,
                                            intensity = com.example.ui.theme.DisplayPreferences.ambientEffectIntensity,
                                            isDark = effectiveIsDark
                                        )
                                    }
                                    if (realGlassActive) {
                                        com.wexpa.liquidglass.LiquidGlassTheme(
                                            dark = effectiveIsDark || effectiveIsAmoled,
                                            background = rootBgColor
                                        ) {
                                            mainScreenContent()
                                        }
                                    } else {
                                        mainScreenContent()
                                    }
                                }
                                com.example.ui.components.InWindowDialogOverlayHost(
                                    hostState = inWindowDialogHost,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .zIndex(100f)
                                )
                                com.example.ui.components.MorphMenuOverlayHost(
                                    controller = morphMenuOverlayController,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .zIndex(140f)
                                )
                                com.example.ui.components.LiquidGlassToastHost(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .zIndex(150f)
                                )
                            }
                            com.example.ui.components.GlassTextMagnifierOverlay(
                                controller = glassMagnifierController,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(200f)
                            )
                            if (showLaunchOverlay) {
                                com.example.ui.components.BaagBaanLaunchOverlay(
                                    themeMode = themeMode,
                                    accentColor = accentColor,
                                    isDark = effectiveIsDark,
                                    isAmoled = effectiveIsAmoled,
                                    onFinished = {
                                        hasShownLaunchOverlayThisProcess = true
                                        showLaunchOverlay = false
                                    }
                                )
                            }
                            }
                        }
                        rootHostContent()
                    }
                }
            }
        }

        window.decorView.post {
            com.example.ui.theme.DisplayPreferences.applyRefreshRate(this)
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { uri ->
            cropViewModel?.handleDeepLinkUri(uri)
        }
        handleWidgetPaymentIntent(intent)
        handleSeasonalIntent(intent)
        handleInventoryIntent(intent)
        handleOrchardWidgetActionIntent(intent)
    }

    private fun handleWidgetPaymentIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val isOpenPayments = intent.getBooleanExtra("OPEN_PAYMENT_REMINDERS", false) ||
                intent.action == "com.baagbaan.boi.ACTION_OPEN_PAYMENT_REMINDERS" ||
                (intent.data?.scheme == "baagbaanboi" && intent.data?.host == "payments")
        if (isOpenPayments) {
            cropViewModel?.openPaymentReminders()
        }
    }

    private fun handleSeasonalIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val isOpenSeasonal = intent.getBooleanExtra("OPEN_SEASONAL_REMINDERS", false) ||
                intent.action == "com.baagbaan.boi.ACTION_OPEN_SEASONAL_REMINDERS" ||
                (intent.data?.scheme == "baagbaanboi" && (intent.data?.host == "seasonal" || intent.data?.host == "seasonal_reminders"))
        if (isOpenSeasonal) {
            cropViewModel?.openSeasonalReminders()
        }
    }

    private fun handleInventoryIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val isOpenInventory = intent.getBooleanExtra("OPEN_INVENTORY", false) ||
                intent.action == "com.baagbaan.boi.ACTION_OPEN_INVENTORY" ||
                (intent.data?.scheme == "baagbaanboi" && (intent.data?.host == "inventory" || intent.data?.host == "inventory_management"))
        if (isOpenInventory) {
            cropViewModel?.openInventoryManagement()
        }
    }

    private fun handleOrchardWidgetActionIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val extraAction = intent.getStringExtra("widget_action")?.trim()?.lowercase()
        val uriAction = if (intent.data?.scheme == "baagbaanboi" && intent.data?.host == "widget") {
            intent.data?.path?.trim('/')?.lowercase()
        } else {
            null
        }
        val resolvedAction = extraAction?.takeIf { it.isNotEmpty() } ?: uriAction
        if (resolvedAction == "new_entry" || resolvedAction == "records" || resolvedAction == "payflow") {
            cropViewModel?.requestWidgetAction(resolvedAction)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::appLockManager.isInitialized) {
            appLockManager.applySecureWindowFlag(this)
        }
        com.example.ui.theme.DisplayPreferences.applyRefreshRate(this)
        com.example.widget.PendingPaymentsWidgetUpdater.triggerUpdate(this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            com.example.ui.theme.DisplayPreferences.applyRefreshRate(this)
        }
    }

    override fun onDestroy() {
        if (isChangingConfigurations) {
            applicationContext
                .getSharedPreferences("startup_safety_prefs", android.content.Context.MODE_PRIVATE)
                .edit()
                .putInt("consecutive_quick_crashes", 0)
                .commit()
        }
        super.onDestroy()
    }
}

