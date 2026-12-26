package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.ui.AppThemeMode
import com.example.ui.CropViewModel
import com.example.ui.GardenPlanningViewModel
import com.example.ui.UserDashboardViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.waterDropRipple
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

private val DASHBOARD_ISO_EN_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
}

/**
 * Orchard Command Center Dashboard.
 * Signature floating capsule header, interactive time-range drag pill, 3-mode surface cards
 * (Liquid Glass / Material 3 Soft Blur / Pure Flat), live Corner Roundness, and memoized KPIs.
 */
@Composable
fun AgriDashboardScreen(
    viewModel: CropViewModel,
    userDashboardViewModel: UserDashboardViewModel,
    gardenPlanningViewModel: GardenPlanningViewModel,
    currentUserEmail: String? = null,
    onBack: () -> Unit,
    onNavigateToCategory: ((String) -> Unit)? = null,
    onNavigateToSettings: (() -> Unit)? = null,
    onNavigateToInventory: (() -> Unit)? = null,
    onNavigateToContactDirectory: (() -> Unit)? = null,
    onNavigateToAttendance: (() -> Unit)? = null,
    onNavigateToPaymentReminders: (() -> Unit)? = null,
    onNavigateToCalendar: (() -> Unit)? = null,
    onNavigateToSeasonalReminders: (() -> Unit)? = null,
    onNavigateToQrCode: (() -> Unit)? = null,
    onNavigateToPayFlow: (() -> Unit)? = null,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier
) {
    val fallbackHazeState = remember { HazeState() }
    val effectiveHazeState = hazeState ?: fallbackHazeState
    val haptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()

    val isDark = isAppInDarkMode()
    val themeMode by viewModel.themeMode.collectAsState()
    val isAmoled = themeMode == AppThemeMode.AMOLED || isAppInAmoledMode()
    val dashboardAccent = MaterialTheme.colorScheme.primary

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context, coroutineScope) }

    // Live data streams
    val allRecords by viewModel.allRecords.collectAsState()
    val gardenEntries by gardenPlanningViewModel.allEntries.collectAsState()
    val inventoryItems by db.inventoryDao().getAllItems().collectAsState(initial = emptyList())
    val payFlowParties by db.payFlowDao().getAllParties().collectAsState(initial = emptyList())
    val payFlowTransactions by db.payFlowDao().getAllTransactions().collectAsState(initial = emptyList())
    val payFlowSnapshot by produceState(
        initialValue = remember { computePayFlowUdhaarSnapshot(emptyList(), emptyList()) },
        key1 = payFlowParties,
        key2 = payFlowTransactions
    ) {
        value = withContext(Dispatchers.Default) {
            computePayFlowUdhaarSnapshot(payFlowParties, payFlowTransactions)
        }
    }

    val outOfStockCount = remember(inventoryItems) { inventoryItems.count { it.isOutOfStock() } }
    val lowStockCount = remember(inventoryItems) { inventoryItems.count { it.isLowStock() && !it.isOutOfStock() } }

    // Interactive filter & selection state
    var selectedTimeRange by remember { mutableStateOf(DashboardTimeRange.ALL) }
    var selectedChartMetric by remember { mutableStateOf(ServiceChartMetric.REVENUE) }
    var selectedServiceName by remember { mutableStateOf<String?>("Local Plants") }
    var isRefreshing by remember { mutableStateOf(false) }
    var isExportingPnlPdf by remember { mutableStateOf(false) }

    // Off-main-thread snapshot aggregation (keeps previous snapshot visible while recomputing for locked 120fps open)
    val snapshot by produceState(
        initialValue = remember {
            computeDashboardSnapshot(
                allRecords = emptyList(),
                allGardenEntries = emptyList(),
                inventoryItems = emptyList(),
                timeRange = DashboardTimeRange.ALL
            )
        },
        keys = arrayOf(allRecords, gardenEntries, inventoryItems, selectedTimeRange)
    ) {
        value = withContext(Dispatchers.Default) {
            computeDashboardSnapshot(
                allRecords = allRecords,
                allGardenEntries = gardenEntries,
                inventoryItems = inventoryItems,
                timeRange = selectedTimeRange
            )
        }
    }

    val triggerPnlPdfExport: () -> Unit = {
        if (!isExportingPnlPdf) {
            isExportingPnlPdf = true
            val rangeSnapshot = selectedTimeRange
            val currentSnapshot = snapshot
            val currentPayFlowSnap = payFlowSnapshot
            val currentPayFlowTxs = payFlowTransactions
            coroutineScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val cutoff = filterCutoffMillis(rangeSnapshot)
                        val dateFmt = DASHBOARD_ISO_EN_FMT.get()!!
                        fun parseIsoDate(dateStr: String): Long? = try {
                            dateFmt.parse(dateStr.trim())?.time
                        } catch (_: Exception) {
                            null
                        }

                        val attDao = db.attendanceDao()
                        val workers = attDao.getAllWorkersSync()
                        val allAdvances = attDao.getAllAdvancePaymentsSync()
                        val allAttendance = attDao.getAllAttendanceRecordsSync()

                        val filteredPayFlowTxs = if (rangeSnapshot == DashboardTimeRange.ALL) {
                            currentPayFlowTxs
                        } else {
                            currentPayFlowTxs.filter { it.dateMillis >= cutoff }
                        }
                        val filteredAdvances = if (rangeSnapshot == DashboardTimeRange.ALL) {
                            allAdvances
                        } else {
                            allAdvances.filter { adv ->
                                (parseIsoDate(adv.date) ?: adv.timestamp) >= cutoff
                            }
                        }
                        val filteredAttendance = if (rangeSnapshot == DashboardTimeRange.ALL) {
                            allAttendance
                        } else {
                            allAttendance.filter { rec ->
                                (parseIsoDate(rec.date) ?: rec.markedAt) >= cutoff
                            }
                        }

                        exportBusinessPnlPdf(
                            context = context,
                            timeRangeLabel = rangeSnapshot.label,
                            snapshot = currentSnapshot,
                            payFlowSnapshot = currentPayFlowSnap,
                            payFlowTransactions = filteredPayFlowTxs,
                            advancePayments = filteredAdvances,
                            attendanceRecords = filteredAttendance,
                            workers = workers
                        )
                    }
                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                } catch (_: Exception) {
                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                } finally {
                    isExportingPnlPdf = false
                }
            }
        }
    }

    // Greeting memoized once per composition
    val greeting = remember { timeOfDayGreeting() }

    // Backdrop pipeline (strictly non-cyclic: background sibling -> dashboardBackdrop; parent -> dashboardHeaderBackdrop)
    val baseBgColor = when {
        isAmoled -> Color.Black
        isDark -> MaterialTheme.colorScheme.background
        else -> MaterialTheme.colorScheme.background
    }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(baseBgColor) {
        {
            drawRect(baseBgColor)
            drawContent()
        }
    }
    val dashboardBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val vendoredDashboardBackdrop = remember(dashboardBackdrop) { dashboardBackdrop.asVendoredBackdrop() }
    val dashboardHeaderBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    val listState = rememberLazyListState()
    val isHeaderScrolled by rememberIsLargeTitleCollapsed(listState)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerShape = RoundedCornerShape(percent = 50)

    val timeRangeSegments = remember {
        DashboardTimeRange.entries.map { range ->
            Triple(range, range.label, "dashboard_time_range_${range.name.lowercase()}")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBgColor)
            .testTag("orchard_command_center_dashboard")
    ) {
        // Parent layer captured into hazeSource + headerBackdrop for the floating capsule header & scroll scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = effectiveHazeState)
                .layerBackdrop(dashboardHeaderBackdrop)
        ) {
            // Childless sibling background recorded ONLY into dashboardBackdrop (zero cycles)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(dashboardBackdrop)
            ) {
                DashboardAtmosphereCanvas(
                    accentColor = dashboardAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    baseBgColor = baseBgColor
                )
            }

            BrandedPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    if (isRefreshing) return@BrandedPullToRefreshBox
                    isRefreshing = true
                    coroutineScope.launch {
                        try {
                            userDashboardViewModel.refreshUser()
                            delay(550)
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        } catch (_: Exception) {
                            haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                        } finally {
                            isRefreshing = false
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .iosElasticOverscroll(allowTopPull = false),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // iOS 27 Collapsing Large Title
                    item(key = "large_title", contentType = "large_title") {
                        IosLargeTitleBlock(
                            title = "Dashboard",
                            subtitle = "$greeting · ${AppFormatter.formatNumber(snapshot.totalRecordsCount)} bookings · ${selectedTimeRange.label}",
                            isCollapsed = isHeaderScrolled,
                            titleTestTag = "dashboard_large_title",
                            modifier = Modifier.iosListEntrance(index = 0, key = "dash_title")
                        )
                    }

                    // 0. Interactive Time-Range Filter Pill (All | Month | Week | Today)
                    item(key = "time_range_pill", contentType = "time_range_pill") {
                        SegmentedLiquidGlassPill(
                            segments = timeRangeSegments,
                            selectedIndex = DashboardTimeRange.entries.indexOf(selectedTimeRange),
                            onSelect = { selectedTimeRange = it },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredDashboardBackdrop,
                            containerTestTag = "dashboard_time_range_pill",
                            modifier = Modifier.iosListEntrance(index = 1, key = "dash_range")
                        )
                    }

                    // 0b. Smart Low-Stock Nursery Alert Strip (hidden completely when stock is healthy)
                    if (lowStockCount > 0 || outOfStockCount > 0) {
                        item(key = "low_stock_alert_strip", contentType = "low_stock_alert") {
                            SmartLowStockAlertStrip(
                                outOfStockCount = outOfStockCount,
                                lowStockCount = lowStockCount,
                                backdrop = dashboardBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onTapRestock = {
                                    haptics.play(Haptic.Tap, HapticArea.SUCCESS_AND_ALERTS)
                                    onNavigateToInventory?.invoke()
                                }
                            )
                        }
                    }

                    // 1. Hero Financial & Collection Health Card
                    item(key = "hero_financial", contentType = "hero_financial") {
                        Box(
                            modifier = Modifier
                                .iosListEntrance(index = 2, key = "dash_hero")
                                .iosPressScale(scaleDown = 0.98f)
                                .waterDropRipple(shape = appCardShape())
                        ) {
                            HeroFinancialHealthCard(
                                snapshot = snapshot,
                                backdrop = dashboardBackdrop,
                                accentColor = dashboardAccent,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onTapPendingDues = { onNavigateToPaymentReminders?.invoke() }
                            )
                        }
                    }

                    // 1b. PayFlow Cash & Udhaar Snapshot Card
                    item(key = "payflow_udhaar_snapshot", contentType = "payflow_snapshot") {
                        Box(
                            modifier = Modifier
                                .iosListEntrance(index = 3, key = "dash_payflow")
                                .iosPressScale(scaleDown = 0.98f)
                                .waterDropRipple(shape = appCardShape())
                        ) {
                            PayFlowUdhaarSnapshotCard(
                                snapshot = payFlowSnapshot,
                                backdrop = dashboardBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onOpenPayFlow = { onNavigateToPayFlow?.invoke() }
                            )
                        }
                    }

                    // 2. Interactive Service Performance Chart Card
                    item(key = "service_chart", contentType = "service_chart") {
                        Box(modifier = Modifier.iosListEntrance(index = 4, key = "dash_chart")) {
                            ServicePerformanceChartCard(
                                summaries = snapshot.serviceSummaries,
                                selectedMetric = selectedChartMetric,
                                onSelectMetric = { selectedChartMetric = it },
                                selectedServiceName = selectedServiceName,
                                onSelectService = { clicked ->
                                    selectedServiceName = if (selectedServiceName == clicked) null else clicked
                                },
                                onOpenService = { service -> onNavigateToCategory?.invoke(service) },
                                backdrop = dashboardBackdrop,
                                accentColor = dashboardAccent,
                                isDark = isDark,
                                isAmoled = isAmoled
                            )
                        }
                    }

                    // 3. Quick Command Hub (2×4 Tactile Action Grid + 1-tap P&L Report PDF)
                    item(key = "quick_command_hub", contentType = "quick_command_hub") {
                        Box(modifier = Modifier.iosListEntrance(index = 5, key = "dash_hub")) {
                            QuickCommandHubCard(
                                pendingPaymentsCount = snapshot.pendingBookingsCount,
                                hasLowStock = lowStockCount > 0 || outOfStockCount > 0,
                                onOpenPayments = { onNavigateToPaymentReminders?.invoke() },
                                onOpenInventory = { onNavigateToInventory?.invoke() },
                                onOpenAttendance = { onNavigateToAttendance?.invoke() },
                                onOpenSeasonal = { onNavigateToSeasonalReminders?.invoke() },
                                onOpenContacts = { onNavigateToContactDirectory?.invoke() },
                                onOpenQrScan = { onNavigateToQrCode?.invoke() },
                                onOpenGardenPlan = { onNavigateToCalendar?.invoke() ?: onNavigateToCategory?.invoke("Garden Planning") },
                                onOpenNewEntry = { onNavigateToCategory?.invoke("Local Plants") },
                                backdrop = dashboardBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onExportPnlPdf = triggerPnlPdfExport,
                                isExportingPnlPdf = isExportingPnlPdf
                            )
                        }
                    }

                    // 3b. Delivery Readiness & Fulfillment Tracker Card
                    item(key = "delivery_readiness", contentType = "delivery_readiness") {
                        Box(
                            modifier = Modifier
                                .iosListEntrance(index = 6, key = "dash_delivery")
                                .iosPressScale(scaleDown = 0.985f)
                                .waterDropRipple(shape = appCardShape())
                        ) {
                            DeliveryReadinessCard(
                                snapshot = snapshot,
                                accent = dashboardAccent,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                backdrop = dashboardBackdrop,
                                onOpenRecords = { onNavigateToCategory?.invoke("Local Plants") }
                            )
                        }
                    }

                    // 4. Garden Planning & Trellis Progress Card
                    item(key = "garden_progress", contentType = "garden_progress") {
                        Box(
                            modifier = Modifier
                                .iosListEntrance(index = 7, key = "dash_garden")
                                .iosPressScale(scaleDown = 0.985f)
                                .waterDropRipple(shape = appCardShape())
                        ) {
                            GardenPlanningProgressCard(
                                gardenSitesCount = snapshot.gardenSitesCount,
                                totalKanalArea = snapshot.totalKanalArea,
                                trellisDoneCount = snapshot.trellisDoneCount,
                                backdrop = dashboardBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onOpenGardenPlanning = { onNavigateToCategory?.invoke("Garden Planning") }
                            )
                        }
                    }

                    // 5. Top Pending Dues — Quick Follow-Up Card
                    item(key = "top_pending_dues", contentType = "top_pending_dues") {
                        TopPendingDuesCard(
                            topDues = snapshot.topDues,
                            backdrop = dashboardBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onViewAll = { onNavigateToPaymentReminders?.invoke() }
                        )
                    }

                    // 6. Top Varieties & Rootstocks Leaderboard Card
                    item(key = "top_varieties", contentType = "top_varieties") {
                        TopVarietiesLeaderboardCard(
                            varieties = snapshot.topVarieties,
                            backdrop = dashboardBackdrop,
                            accentColor = dashboardAccent,
                            isDark = isDark,
                            isAmoled = isAmoled
                        )
                    }

                    // 6b. Top Villages Leaderboard Card
                    item(key = "top_villages", contentType = "top_villages") {
                        TopVillagesLeaderboardCard(
                            villages = snapshot.topVillages,
                            accent = dashboardAccent,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            backdrop = dashboardBackdrop
                        )
                    }

                    // 7. Recent Bookings Feed
                    item(key = "recent_bookings", contentType = "recent_bookings") {
                        RecentBookingsFeedCard(
                            feedItems = snapshot.recentFeed,
                            backdrop = dashboardBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onOpenCategory = { service -> onNavigateToCategory?.invoke(service) }
                        )
                    }

                    item(key = "bottom_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                }
            }
        }

        // iOS 27 Compact Floating Top Bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Dashboard",
            isCollapsed = isHeaderScrolled,
            onBack = {
                haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                onBack()
            },
            hazeState = effectiveHazeState,
            backdrop = dashboardHeaderBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "dashboard_back_button",
            titleTestTag = "dashboard_title",
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onNavigateToQrCode?.invoke()
                    },
                    modifier = Modifier.testTag("dashboard_qr_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A84FF), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR Code",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onNavigateToSettings?.invoke()
                    },
                    modifier = Modifier.testTag("dashboard_settings_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        )
    }
}

/**
 * Calm, atmospheric background canvas behind the cards so Liquid Glass & M3 Soft Blur
 * refract subtle organic depth without visual noise. Pure matte black in AMOLED Flat mode.
 */
@Composable
private fun DashboardAtmosphereCanvas(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    baseBgColor: Color
) {
    if (isWallpaperActiveFor(
            screen = com.example.ui.theme.WallpaperScreen.DASHBOARD,
            isDark = isDark,
            isAmoled = isAmoled
        )
    ) {
        PremiumGlassAmbientBackdrop(
            accentColor = accentColor,
            isDark = isDark,
            isAmoled = isAmoled,
            screen = com.example.ui.theme.WallpaperScreen.DASHBOARD,
            modifier = Modifier.fillMaxSize()
        )
        return
    }
    val showBlooms = LiquidGlassPreference.enabled || MaterialLookPreference.enabled
    if (!showBlooms) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(baseBgColor)
        )
        return
    }

    val primaryAlpha = if (isAmoled) 0.14f else if (isDark) 0.18f else 0.13f
    val secondaryAlpha = if (isAmoled) 0.10f else if (isDark) 0.14f else 0.10f
    val emerald = Color(0xFF10B981)
    val teal = Color(0xFF0EA5E9)

    val auroraColors = remember {
        listOf(
            Color(0xFFD97736), // Warm Copper
            Color(0xFFF59E0B), // Orchard Amber
            Color(0xFF1E3A5F)  // Midnight Slate
        )
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(baseBgColor)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val c1 = Offset(w * 0.88f, h * 0.10f)
                    val r1 = (w * 0.78f).coerceAtLeast(1f)
                    val b1 = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = primaryAlpha), Color.Transparent),
                        center = c1,
                        radius = r1
                    )
                    val c2 = Offset(w * 0.12f, h * 0.38f)
                    val r2 = (w * 0.72f).coerceAtLeast(1f)
                    val b2 = Brush.radialGradient(
                        colors = listOf(emerald.copy(alpha = secondaryAlpha), Color.Transparent),
                        center = c2,
                        radius = r2
                    )
                    val c3 = Offset(w * 0.84f, h * 0.76f)
                    val r3 = (w * 0.74f).coerceAtLeast(1f)
                    val b3 = Brush.radialGradient(
                        colors = listOf(teal.copy(alpha = secondaryAlpha), Color.Transparent),
                        center = c3,
                        radius = r3
                    )
                    onDrawBehind {
                        drawCircle(brush = b1, center = c1, radius = r1)
                        drawCircle(brush = b2, center = c2, radius = r2)
                        drawCircle(brush = b3, center = c3, radius = r3)
                    }
                }
        )
        if (!isAmoled) {
            com.example.ui.animation.MeshAuroraBackdrop(
                intensity = 0.18f,
                colors = auroraColors
            )
        }
    }
}

/**
 * Sleek amber/crimson glass alert strip shown near the top of the Dashboard
 * ONLY when one or more nursery inventory items are low or out of stock.
 */
@Composable
private fun SmartLowStockAlertStrip(
    outOfStockCount: Int,
    lowStockCount: Int,
    backdrop: com.kyant.backdrop.Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onTapRestock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCritical = outOfStockCount > 0
    val alertColor = when {
        isCritical && (isDark || isAmoled) -> Color(0xFFFB7185)
        isCritical -> Color(0xFFDC2626)
        isDark || isAmoled -> Color(0xFFFBBF24)
        else -> Color(0xFFD97706)
    }
    val shape = appCardShape()
    val summaryParts = buildList {
        if (outOfStockCount > 0) add("$outOfStockCount out of stock")
        if (lowStockCount > 0) add("$lowStockCount low stock")
    }.joinToString(" • ")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .dashboardCardSurface(
                backdrop = backdrop,
                shape = shape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .clip(shape)
            .background(alertColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f))
            .border(
                width = 0.9.dp,
                color = alertColor.copy(alpha = if (isDark || isAmoled) 0.42f else 0.34f),
                shape = shape
            )
            .clickable(onClick = onTapRestock)
            .padding(horizontal = 13.dp, vertical = 10.dp)
            .testTag("dashboard_low_stock_alert_strip")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(appSmallShape())
                    .background(alertColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = if (isCritical) Icons.Default.Warning else Icons.Default.Inventory2,
                    contentDescription = "Stock alert",
                    tint = alertColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Stock Alert: $summaryParts — Tap to restock",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ThemedIcon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open Inventory",
                tint = alertColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}