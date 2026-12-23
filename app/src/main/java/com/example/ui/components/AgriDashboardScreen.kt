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
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppThemeMode
import com.example.ui.CropViewModel
import com.example.ui.GardenPlanningViewModel
import com.example.ui.UserDashboardViewModel
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

    // Live data streams
    val allRecords by viewModel.allRecords.collectAsState()
    val gardenEntries by gardenPlanningViewModel.allEntries.collectAsState()
    val inventoryItems by viewModel.inventoryItems.collectAsState()

    // Interactive filter & selection state
    var selectedTimeRange by remember { mutableStateOf(DashboardTimeRange.ALL) }
    var selectedChartMetric by remember { mutableStateOf(ServiceChartMetric.REVENUE) }
    var selectedServiceName by remember { mutableStateOf<String?>("Local Plants") }
    var isRefreshing by remember { mutableStateOf(false) }

    // Pure memoized aggregation so scrolling stays locked at 120Hz
    val snapshot = remember(allRecords, gardenEntries, inventoryItems, selectedTimeRange) {
        computeDashboardSnapshot(
            allRecords = allRecords,
            allGardenEntries = gardenEntries,
            inventoryItems = inventoryItems,
            timeRange = selectedTimeRange
        )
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
    val isHeaderScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }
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
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = statusBarTop + 84.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 0. Interactive Time-Range Filter Pill (All | Month | Week | Today)
                    item(key = "time_range_pill") {
                        SegmentedLiquidGlassPill(
                            segments = timeRangeSegments,
                            selectedIndex = DashboardTimeRange.entries.indexOf(selectedTimeRange),
                            onSelect = { selectedTimeRange = it },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredDashboardBackdrop,
                            containerTestTag = "dashboard_time_range_pill"
                        )
                    }

                    // 1. Hero Financial & Collection Health Card
                    item(key = "hero_financial") {
                        HeroFinancialHealthCard(
                            snapshot = snapshot,
                            backdrop = dashboardBackdrop,
                            accentColor = dashboardAccent,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onTapPendingDues = { onNavigateToPaymentReminders?.invoke() }
                        )
                    }

                    // 2. Interactive Service Performance Chart Card
                    item(key = "service_chart") {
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

                    // 3. Quick Command Hub (2×4 Tactile Action Grid)
                    item(key = "quick_command_hub") {
                        QuickCommandHubCard(
                            pendingPaymentsCount = snapshot.pendingBookingsCount,
                            hasLowStock = snapshot.lowStockCount > 0,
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
                            isAmoled = isAmoled
                        )
                    }

                    // 4. Garden Planning & Trellis Progress Card
                    item(key = "garden_progress") {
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

                    // 5. Top Pending Dues — Quick Follow-Up Card
                    item(key = "top_pending_dues") {
                        TopPendingDuesCard(
                            topDues = snapshot.topDues,
                            backdrop = dashboardBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onViewAll = { onNavigateToPaymentReminders?.invoke() }
                        )
                    }

                    // 6. Top Varieties & Rootstocks Leaderboard Card
                    item(key = "top_varieties") {
                        TopVarietiesLeaderboardCard(
                            varieties = snapshot.topVarieties,
                            backdrop = dashboardBackdrop,
                            accentColor = dashboardAccent,
                            isDark = isDark,
                            isAmoled = isAmoled
                        )
                    }

                    // 7. Recent Bookings Feed
                    item(key = "recent_bookings") {
                        RecentBookingsFeedCard(
                            feedItems = snapshot.recentFeed,
                            backdrop = dashboardBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onOpenCategory = { service -> onNavigateToCategory?.invoke(service) }
                        )
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Progressive scroll blur scrim beneath floating capsule header
        TopHeaderScrollScrim(
            isScrolling = isHeaderScrolled,
            scrollOffset = 0f,
            hazeState = effectiveHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Signature Floating Pill Header
        val useLiquidGlassHeader = !MaterialLookPreference.enabled &&
            LiquidGlassPreference.enabled &&
            isGlassSupported() &&
            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        useLiquidGlassHeader -> Modifier
                            .liquidGlassNav(
                                shape = headerShape,
                                backdrop = dashboardHeaderBackdrop,
                                area = LiquidGlassArea.NAV_AND_HEADER
                            )
                            .glassEdge(headerShape, LiquidGlassArea.NAV_AND_HEADER)
                        MaterialLookPreference.enabled -> Modifier.material3SoftBlurSurface(
                            backdrop = dashboardHeaderBackdrop,
                            shape = headerShape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.64f,
                            lightAlpha = 0.72f
                        )
                        else -> Modifier
                            .background(
                                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = headerShape
                            )
                            .border(
                                width = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                shape = headerShape
                            )
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                        onBack()
                    },
                    modifier = Modifier.testTag("dashboard_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting · Dashboard",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("dashboard_title")
                    )
                    Text(
                        text = "${AppFormatter.formatNumber(snapshot.totalRecordsCount)} bookings · ${selectedTimeRange.label}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
        }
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

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(baseBgColor)
        ) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = primaryAlpha), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.10f),
                    radius = w * 0.78f
                ),
                center = Offset(w * 0.88f, h * 0.10f),
                radius = w * 0.78f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(emerald.copy(alpha = secondaryAlpha), Color.Transparent),
                    center = Offset(w * 0.12f, h * 0.38f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.12f, h * 0.38f),
                radius = w * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(teal.copy(alpha = secondaryAlpha), Color.Transparent),
                    center = Offset(w * 0.84f, h * 0.76f),
                    radius = w * 0.74f
                ),
                center = Offset(w * 0.84f, h * 0.76f),
                radius = w * 0.74f
            )
        }
        if (!isAmoled) {
            com.example.ui.animation.MeshAuroraBackdrop(
                intensity = 0.18f,
                colors = listOf(
                    Color(0xFFD97736), // Warm Copper
                    Color(0xFFF59E0B), // Orchard Amber
                    Color(0xFF1E3A5F)  // Midnight Slate
                )
            )
        }
    }
}