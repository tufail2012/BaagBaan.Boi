package com.example.ui.components.attendance

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.AttendanceStatus
import com.example.data.BusinessInfoRepository
import com.example.data.Worker
import com.example.ui.AttendanceViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.IosMotion
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.iosPressable
import com.example.ui.components.AppDefaultWordKeyboardOptions
import com.example.ui.components.BrandedPullToRefreshBox
import com.example.ui.components.FloatingLeafRefreshIndicator
import com.example.ui.components.CountUpText
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.StaggeredEntranceWrapper
import com.example.ui.components.ThemedIcon
import com.example.ui.components.VoiceSearchIconButton
import com.example.ui.components.capitalizeWordsNaturally
import com.example.ui.components.glassEdge
import com.example.ui.components.interactiveLiquidPress
import com.example.ui.components.isGlassSupported
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.haptics.scrollEndHaptic
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.boostTextWeight
import com.example.util.rememberScrollHapticFeedback
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class WorkerFilter(val label: String) {
    ALL("All"),
    PRESENT_TODAY("Present Today"),
    ABSENT_TODAY("Absent Today"),
    BALANCE_DUE("Balance Due")
}

private enum class WorkerSort(val label: String) {
    NAME("Name"),
    HIGHEST_DUE("Highest Due"),
    MOST_DAYS("Most Days")
}

private data class WorkerMonthMetrics(
    val worker: Worker,
    val presentCount: Int,
    val halfDayCount: Int,
    val absentCount: Int,
    val effectiveDays: Double,
    val totalEarnings: Double,
    val advanceTaken: Double,
    val remainingDue: Double,
    val todayStatus: AttendanceStatus?
)

private data class AttendancePayrollSnapshot(
    val workerMetricsList: List<WorkerMonthMetrics> = emptyList(),
    val todayPresentCount: Int = 0,
    val todayHalfDayCount: Int = 0,
    val todayAbsentCount: Int = 0,
    val balanceDueCount: Int = 0,
    val totalEarnedMonth: Double = 0.0,
    val totalAdvances: Double = 0.0,
    val totalNetPayable: Double = 0.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHomeScreen(
    viewModel: AttendanceViewModel,
    onNavigateBack: () -> Unit,
    onOpenDailyMarking: () -> Unit,
    onSelectWorker: (Worker) -> Unit,
    themeMode: com.example.ui.AppThemeMode = com.example.ui.AppThemeMode.SYSTEM,
    selectedColorHex: String = "#D32F2F",
    onSelectThemeMode: (com.example.ui.AppThemeMode) -> Unit = {},
    onSelectColorHex: (String) -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    isSearchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onToggleSearch: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToBookings: () -> Unit = {},
    onNavigateToBackupRestore: () -> Unit = {},
    onNavigateToContactDirectory: () -> Unit = {},
    onNavigateToPaymentReminders: () -> Unit = {},
    onNavigateToSeasonalReminders: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onOpenRecycleBin: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToGardenPlanning: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    currentUserEmail: String? = null,
    currentUserPhotoUrl: String? = null,
    onLogout: () -> Unit = {},
    onManualSync: (() -> Unit)? = null,
    onNavigateToSettings: (() -> Unit)? = null,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState()
) {
    val activeWorkers by viewModel.activeWorkers.collectAsState()
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsState()
    val monthRecords by viewModel.attendanceForSelectedMonth.collectAsState()
    val todayRecords by viewModel.todayAttendanceRecords.collectAsState()
    val allAdvancePayments by viewModel.allAdvancePayments.collectAsState()
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    val palette = rememberAttendancePalette()
    val isDark = palette.isDark
    val isAmoled = palette.isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val accentColor = MaterialTheme.colorScheme.primary
    val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background

    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var workerToEdit by remember { mutableStateOf<Worker?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var isGeneratingMatrixPdf by remember { mutableStateOf(false) }
    var workerSearchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(WorkerFilter.ALL) }
    var selectedSort by remember { mutableStateOf(WorkerSort.NAME) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val focusManager = LocalFocusManager.current
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }

    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(140)
            try {
                searchFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        } else {
            focusManager.clearFocus()
        }
    }

    BackHandler(enabled = isSearchExpanded) {
        isSearchExpanded = false
    }

    val currentMonthStr = viewModel.getCurrentMonthString()
    val isCurrentMonth = selectedMonthYear == currentMonthStr
    val monthDisplayName = remember(selectedMonthYear) { formatMonthDisplay(selectedMonthYear) }

    // Off-main-thread monthly payroll & attendance aggregation (keeps prior snapshot visible while switching months)
    val payrollSnapshot by produceState(
        initialValue = AttendancePayrollSnapshot(),
        keys = arrayOf(activeWorkers, monthRecords, todayRecords, allAdvancePayments, selectedMonthYear)
    ) {
        value = withContext(Dispatchers.Default) {
            val monthByWorker = monthRecords.groupBy { it.workerId }
            val todayByWorker = todayRecords.associateBy { it.workerId }
            val advancesByWorker = allAdvancePayments.groupBy { it.workerId }
            val metrics = activeWorkers.map { worker ->
                val recs = monthByWorker[worker.workerId].orEmpty()
                val workerAdvances = advancesByWorker[worker.workerId].orEmpty()
                val breakdown = computeWorkerPayrollBreakdown(
                    worker = worker,
                    workerMonthRecords = recs,
                    allWorkerAdvances = workerAdvances,
                    yearMonth = selectedMonthYear
                )
                WorkerMonthMetrics(
                    worker = worker,
                    presentCount = breakdown.presentCount,
                    halfDayCount = breakdown.halfDayCount,
                    absentCount = breakdown.absentCount,
                    effectiveDays = breakdown.effectiveDays,
                    totalEarnings = breakdown.grossEarnings,
                    advanceTaken = breakdown.advancesTaken,
                    remainingDue = breakdown.netPayable,
                    todayStatus = todayByWorker[worker.workerId]?.status
                )
            }
            var present = 0
            var half = 0
            var absent = 0
            var balanceDue = 0
            var earned = 0.0
            var advances = 0.0
            var net = 0.0
            metrics.forEach { m ->
                when (m.todayStatus) {
                    AttendanceStatus.PRESENT -> present++
                    AttendanceStatus.HALF_DAY -> half++
                    AttendanceStatus.ABSENT -> absent++
                    null -> Unit
                }
                if (m.remainingDue > 0.0) balanceDue++
                earned += m.totalEarnings
                advances += m.advanceTaken
                net += m.remainingDue
            }
            AttendancePayrollSnapshot(
                workerMetricsList = metrics,
                todayPresentCount = present,
                todayHalfDayCount = half,
                todayAbsentCount = absent,
                balanceDueCount = balanceDue,
                totalEarnedMonth = earned,
                totalAdvances = advances,
                totalNetPayable = net
            )
        }
    }

    val workerMetricsList = payrollSnapshot.workerMetricsList
    val totalWorkers = activeWorkers.size
    val todayPresentCount = payrollSnapshot.todayPresentCount
    val todayHalfDayCount = payrollSnapshot.todayHalfDayCount
    val todayAbsentCount = payrollSnapshot.todayAbsentCount
    val todayUnmarkedCount = (totalWorkers - todayPresentCount - todayHalfDayCount - todayAbsentCount).coerceAtLeast(0)
    val balanceDueCount = payrollSnapshot.balanceDueCount

    val totalEarnedMonth = payrollSnapshot.totalEarnedMonth
    val totalAdvances = payrollSnapshot.totalAdvances
    val totalNetPayable = payrollSnapshot.totalNetPayable

    val displayedWorkers = remember(workerMetricsList, workerSearchQuery, selectedFilter, selectedSort) {
        val q = workerSearchQuery.trim().lowercase()
        val filtered = workerMetricsList.filter { m ->
            val matchesQuery = q.isEmpty() ||
                m.worker.name.lowercase().contains(q) ||
                m.worker.phoneNumber.contains(q)
            val matchesFilter = when (selectedFilter) {
                WorkerFilter.ALL -> true
                WorkerFilter.PRESENT_TODAY -> m.todayStatus == AttendanceStatus.PRESENT || m.todayStatus == AttendanceStatus.HALF_DAY
                WorkerFilter.ABSENT_TODAY -> m.todayStatus == AttendanceStatus.ABSENT
                WorkerFilter.BALANCE_DUE -> m.remainingDue > 0.0
            }
            matchesQuery && matchesFilter
        }
        when (selectedSort) {
            WorkerSort.NAME -> filtered.sortedBy { it.worker.name.lowercase() }
            WorkerSort.HIGHEST_DUE -> filtered.sortedByDescending { it.remainingDue }
            WorkerSort.MOST_DAYS -> filtered.sortedByDescending { it.effectiveDays }
        }
    }

    val hazeState = remember { HazeState() }
    val attendanceHomeListState = listState
    attendanceHomeListState.rememberScrollHapticFeedback()
    val animatedWorkerIds = remember { mutableSetOf<Any>() }

    val attendancePaintBackdrop: ContentDrawScope.() -> Unit = remember(canvasBg) {
        {
            drawRect(canvasBg)
            drawContent()
        }
    }
    val attendanceBackdrop = rememberLayerBackdrop(onDraw = attendancePaintBackdrop)
    val headerBackdrop = rememberLayerBackdrop(onDraw = attendancePaintBackdrop)
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(attendanceHomeListState)
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val exportPayrollPdf: () -> Unit = {
        if (!isGeneratingPdf) {
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            isGeneratingPdf = true
            scope.launch {
                try {
                    val rows = workerMetricsList
                        .sortedBy { it.worker.name.lowercase() }
                        .map {
                            AttendancePayrollRowData(
                                worker = it.worker,
                                presentCount = it.presentCount,
                                halfDayCount = it.halfDayCount,
                                absentCount = it.absentCount,
                                effectiveDays = it.effectiveDays,
                                totalEarnings = it.totalEarnings,
                                remainingDue = it.remainingDue,
                                advanceTaken = it.advanceTaken
                            )
                        }
                    val ok = generateAndShareMonthlyPayrollPdf(
                        context = context,
                        businessInfo = businessInfo,
                        monthDisplayName = monthDisplayName,
                        yearMonth = selectedMonthYear,
                        rows = rows
                    )
                    haptics.play(
                        if (ok) Haptic.Success else Haptic.Error,
                        HapticArea.SUCCESS_AND_ALERTS
                    )
                } finally {
                    isGeneratingPdf = false
                }
            }
        }
    }

    val exportMatrixPdf: () -> Unit = {
        if (!isGeneratingMatrixPdf) {
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            isGeneratingMatrixPdf = true
            scope.launch {
                try {
                    val ok = exportMonthlyAttendanceMatrixPdf(
                        context = context,
                        monthLabel = monthDisplayName,
                        daysInMonth = daysInYearMonth(selectedMonthYear),
                        workers = activeWorkers,
                        attendanceRecords = monthRecords,
                        advancePayments = allAdvancePayments,
                        businessInfo = businessInfo,
                        yearMonth = selectedMonthYear
                    )
                    haptics.play(
                        if (ok) Haptic.Success else Haptic.Error,
                        HapticArea.SUCCESS_AND_ALERTS
                    )
                } finally {
                    isGeneratingMatrixPdf = false
                }
            }
        }
    }

    val attWallpaperActive = com.example.ui.components.isWallpaperActiveFor(
        screen = com.example.ui.theme.WallpaperScreen.ATTENDANCE,
        isDark = isDark,
        isAmoled = isAmoled
    )
    val pullToRefreshState = rememberPullToRefreshState()
    Box(modifier = Modifier.fillMaxSize().background(if (attWallpaperActive) Color.Transparent else canvasBg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (attWallpaperActive) Color.Transparent else canvasBg)
                .hazeSource(state = hazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (attWallpaperActive) Color.Transparent else canvasBg)
                    .layerBackdrop(attendanceBackdrop)
            ) {
                if (attWallpaperActive) {
                    com.example.ui.components.PremiumGlassAmbientBackdrop(
                        accentColor = MaterialTheme.colorScheme.primary,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = com.example.ui.theme.WallpaperScreen.ATTENDANCE
                    )
                }
            }

            BrandedPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    if (isRefreshing) return@BrandedPullToRefreshBox
                    isRefreshing = true
                    scope.launch {
                        try {
                            delay(420)
                        } finally {
                            isRefreshing = false
                        }
                    }
                },
                state = pullToRefreshState,
                showInternalIndicator = false,
                modifier = Modifier.fillMaxSize()
            ) {
                DisablePlatformOverscroll {
                    LazyColumn(
                        state = attendanceHomeListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .scrollEndHaptic()
                            .iosElasticOverscroll(allowTopPull = false),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberIosLargeTitleContentTopPadding(),
                            bottom = 164.dp + navBarBottom
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "large_title") {
                            IosLargeTitleBlock(
                                title = "Worker Attendance",
                                subtitle = "$monthDisplayName • $totalWorkers active",
                                isCollapsed = isLargeTitleCollapsed,
                                modifier = Modifier.iosListEntrance(index = 0, key = "att_title")
                            )
                        }

                        // 1. Flagship 28.dp Workforce & Payroll Hero Card
                        item(key = "workforce_hero_card") {
                            Box(modifier = Modifier.iosListEntrance(index = 1, key = "att_hero")) {
                            WorkforcePayrollHeroCard(
                                monthDisplayName = monthDisplayName,
                                isCurrentMonth = isCurrentMonth,
                                totalWorkers = totalWorkers,
                                presentCount = todayPresentCount,
                                halfDayCount = todayHalfDayCount,
                                absentCount = todayAbsentCount,
                                unmarkedCount = todayUnmarkedCount,
                                totalEarnedMonth = totalEarnedMonth,
                                totalAdvances = totalAdvances,
                                totalNetPayable = totalNetPayable,
                                palette = palette,
                                backdrop = attendanceBackdrop,
                                accentColor = accentColor,
                                isGeneratingPdf = isGeneratingPdf,
                                isGeneratingMatrixPdf = isGeneratingMatrixPdf,
                                onPrevMonth = {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    viewModel.setSelectedMonthYear(attendancePreviousMonth(selectedMonthYear))
                                },
                                onNextMonth = {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    viewModel.setSelectedMonthYear(attendanceNextMonth(selectedMonthYear))
                                },
                                onJumpToday = {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    viewModel.jumpToToday()
                                },
                                onMarkToday = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onOpenDailyMarking()
                                },
                                onAddWorker = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    showAddWorkerDialog = true
                                },
                                onExportPdf = exportPayrollPdf,
                                onExportMatrixPdf = exportMatrixPdf
                            )
                            }
                        }

                        // 2. Smart Filter Chips with live counts + Sort cycle
                        if (activeWorkers.isNotEmpty()) {
                            item(key = "smart_filters") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Sort Cycle Pill
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(38.dp)
                                            .attendanceButtonSurface(
                                                backdrop = attendanceBackdrop,
                                                shape = RoundedCornerShape(percent = 50),
                                                accentColor = MaterialTheme.colorScheme.tertiary
                                            )
                                            .clip(RoundedCornerShape(percent = 50))
                                            .clickable {
                                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                val entries = WorkerSort.entries
                                                selectedSort = entries[(entries.indexOf(selectedSort) + 1) % entries.size]
                                            }
                                            .padding(horizontal = 13.dp)
                                            .testTag("worker_sort_chip"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.Tune,
                                                contentDescription = "Sort workers",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = selectedSort.label,
                                                fontSize = 12.sp,
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    WorkerFilter.entries.forEach { filter ->
                                        val isSelected = selectedFilter == filter
                                        val count = when (filter) {
                                            WorkerFilter.ALL -> totalWorkers
                                            WorkerFilter.PRESENT_TODAY -> todayPresentCount + todayHalfDayCount
                                            WorkerFilter.ABSENT_TODAY -> todayAbsentCount
                                            WorkerFilter.BALANCE_DUE -> balanceDueCount
                                        }
                                        val filterAccent = when (filter) {
                                            WorkerFilter.ALL -> accentColor
                                            WorkerFilter.PRESENT_TODAY -> palette.presentColor
                                            WorkerFilter.ABSENT_TODAY -> palette.absentColor
                                            WorkerFilter.BALANCE_DUE -> palette.halfDayColor
                                        }
                                        val chipFg by animateColorAsState(
                                            targetValue = if (isSelected) filterAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            animationSpec = tween(220),
                                            label = "WorkerFilterFg"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .height(38.dp)
                                                .attendanceButtonSurface(
                                                    backdrop = attendanceBackdrop,
                                                    shape = RoundedCornerShape(percent = 50),
                                                    isSelected = isSelected,
                                                    accentColor = if (isSelected) filterAccent else null
                                                )
                                                .clip(RoundedCornerShape(percent = 50))
                                                .clickable {
                                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                    selectedFilter = filter
                                                }
                                                .padding(horizontal = 13.dp)
                                                .testTag("worker_filter_${filter.name.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = filter.label,
                                                    fontSize = 12.sp,
                                                    fontWeight = boostTextWeight(
                                                        if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontVis
                                                    ),
                                                    color = chipFg,
                                                    maxLines = 1
                                                )
                                                Surface(
                                                    shape = CircleShape,
                                                    color = chipFg.copy(alpha = if (isSelected) 0.16f else 0.10f)
                                                ) {
                                                    Text(
                                                        text = "$count",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = chipFg,
                                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Roster Section Header / Empty State / Worker Cards
                        if (activeWorkers.isEmpty()) {
                            item(key = "empty_roster") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .attendanceWalletCardSurface(
                                            backdrop = attendanceBackdrop,
                                            cornerRadius = 26.dp,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            tintAccent = accentColor,
                                            elevateSpecular = false
                                        )
                                        .padding(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.Groups,
                                                contentDescription = null,
                                                modifier = Modifier.size(32.dp),
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Text(
                                            text = "No Active Workers Yet",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Add your orchard & nursery workers to track daily attendance, half-days, advances, and monthly payroll.",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .height(48.dp)
                                                .attendanceButtonSurface(
                                                    backdrop = attendanceBackdrop,
                                                    shape = RoundedCornerShape(percent = 50),
                                                    isPrimary = true,
                                                    accentColor = accentColor
                                                )
                                                .clip(RoundedCornerShape(percent = 50))
                                                .clickable {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    showAddWorkerDialog = true
                                                }
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.PersonAddAlt1,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    "Add First Worker",
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item(key = "roster_count") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (workerSearchQuery.isNotBlank()) {
                                            "Results (${displayedWorkers.size})"
                                        } else {
                                            "Workforce Roster (${displayedWorkers.size})"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis)
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Tap for calendar & payslip",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (displayedWorkers.isEmpty()) {
                                item(key = "no_match") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .attendanceWalletCardSurface(
                                                backdrop = attendanceBackdrop,
                                                cornerRadius = 22.dp,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                tintAccent = accentColor,
                                                elevateSpecular = false
                                            )
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "No matching workers found",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            TextButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    workerSearchQuery = ""
                                                    isSearchExpanded = false
                                                    selectedFilter = WorkerFilter.ALL
                                                }
                                            ) {
                                                Text("Reset filters", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    displayedWorkers,
                                    key = { _, item -> item.worker.workerId },
                                    contentType = { _, _ -> "worker_summary_card" }
                                ) { idx, metrics ->
                                    StaggeredEntranceWrapper(
                                        itemId = metrics.worker.workerId,
                                        index = idx,
                                        animatedItemIds = animatedWorkerIds,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = tween(150),
                                            placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                        )
                                    ) {
                                        WorkerSummaryCard(
                                            metrics = metrics,
                                            palette = palette,
                                            backdrop = attendanceBackdrop,
                                            accentColor = accentColor,
                                            onClick = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                onSelectWorker(metrics.worker)
                                            },
                                            onCallClick = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                openWorkerDialer(context, metrics.worker.phoneNumber)
                                            },
                                            onWhatsAppClick = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                val msg = buildWorkerWhatsAppSlipText(
                                                    businessInfo = businessInfo,
                                                    worker = metrics.worker,
                                                    monthDisplayName = monthDisplayName,
                                                    presentDays = metrics.presentCount,
                                                    halfDays = metrics.halfDayCount,
                                                    absentDays = metrics.absentCount,
                                                    effectiveDays = metrics.effectiveDays,
                                                    totalEarnings = metrics.totalEarnings,
                                                    advancePaid = metrics.advanceTaken,
                                                    remainingBalance = metrics.remainingDue
                                                )
                                                openWorkerWhatsApp(context, metrics.worker.phoneNumber, msg)
                                            },
                                            onEditClick = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                workerToEdit = metrics.worker
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // iOS 27 lineless floating compact top bar with seamless progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Worker Attendance",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onNavigateBack,
            hazeState = hazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "attendance_home_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )

        FloatingLeafRefreshIndicator(
            state = pullToRefreshState,
            isRefreshing = isRefreshing,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(100f)
        )

        // Floating Bottom-Right Control Cluster: + Add Worker FAB stacked above bottom-expanding Search pill
        BoxWithConstraints(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp + navBarBottom)
                .imePadding()
        ) {
            val maxSearchWidth = maxWidth
            val targetSearchWidth by animateDpAsState(
                targetValue = if (isSearchExpanded) maxSearchWidth else 52.dp,
                animationSpec = if (IosMotion.isReducedMotion(context)) {
                    tween(0)
                } else {
                    spring(dampingRatio = 0.86f, stiffness = 380f)
                },
                label = "AttendanceSearchPillWidth"
            )

            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // + Add Worker FAB
                AnimatedVisibility(
                    visible = !isSearchExpanded,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.8f),
                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.8f)
                ) {
                    val fabInteraction = remember { MutableInteractionSource() }
                    val useRealGlass = LiquidGlassPreference.enabled &&
                        isGlassSupported() &&
                        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)
                    val fabSurfaceModifier = when {
                        MaterialLookPreference.enabled -> Modifier
                            .clip(CircleShape)
                            .material3SoftBlurSurface(
                                backdrop = headerBackdrop,
                                shape = CircleShape,
                                blurRadius = 22.dp,
                                darkAlpha = 0.68f,
                                lightAlpha = 0.80f
                            )
                        useRealGlass -> Modifier
                            .clip(CircleShape)
                            .liquidGlassNav(
                                shape = CircleShape,
                                backdrop = headerBackdrop,
                                area = LiquidGlassArea.NAV_AND_HEADER
                            )
                            .glassEdge(CircleShape, LiquidGlassArea.NAV_AND_HEADER)
                        else -> Modifier
                            .clip(CircleShape)
                            .background(
                                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape
                            )
                            .border(
                                width = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                shape = CircleShape
                            )
                    }
                    val useAttendanceGlassFab = LiquidGlassPreference.enabled && !com.example.ui.theme.MaterialLookPreference.enabled
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .then(
                                if (useAttendanceGlassFab) {
                                    Modifier.interactiveLiquidPress(shape = CircleShape)
                                } else {
                                    Modifier.iosPressScale(interactionSource = fabInteraction, scaleDown = 0.92f)
                                }
                            )
                            .then(fabSurfaceModifier)
                            .clickable(
                                interactionSource = fabInteraction,
                                indication = LocalIndication.current
                            ) {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                showAddWorkerDialog = true
                            }
                            .testTag("attendance_add_worker_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Worker",
                            tint = accentColor,
                            keepTint = true,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                // Bottom-Expanding Horizontal Search Pill (matches Contacts & PayFlow)
                val pillShape = RoundedCornerShape(percent = 50)
                val pillContainerBg = if (isAmoled) {
                    Color(0xFF141418).copy(alpha = 0.96f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)
                }

                Row(
                    modifier = Modifier
                        .width(targetSearchWidth)
                        .height(52.dp)
                        .liquidGlassNav(
                            backdrop = headerBackdrop,
                            shape = pillShape,
                            area = LiquidGlassArea.NAV_AND_HEADER
                        )
                        .background(pillContainerBg, pillShape)
                        .border(
                            0.9.dp,
                            if (isSearchExpanded) accentColor.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            pillShape
                        )
                        .clip(pillShape)
                        .clickable(enabled = !isSearchExpanded) {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            isSearchExpanded = true
                        }
                        .testTag("attendance_bottom_search_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (isSearchExpanded) Arrangement.Start else Arrangement.Center
                ) {
                    if (!isSearchExpanded) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search workers",
                                tint = if (workerSearchQuery.isNotBlank()) accentColor else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                            if (workerSearchQuery.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(14.dp))
                        ThemedIcon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (workerSearchQuery.isEmpty()) {
                                Text(
                                    text = "Search worker name or phone...",
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = workerSearchQuery,
                                onValueChange = { workerSearchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(accentColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(searchFocusRequester)
                                    .testTag("worker_search_input")
                            )
                        }
                        if (workerSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    workerSearchQuery = ""
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            VoiceSearchIconButton(
                                onQueryChange = { workerSearchQuery = it },
                                accentColor = accentColor,
                                buttonSize = 36.dp,
                                iconSize = 18.dp,
                                testTag = "worker_voice_search_btn"
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                isSearchExpanded = false
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddWorkerDialog) {
        AddWorkerDialog(
            onDismiss = { showAddWorkerDialog = false },
            onConfirm = { name, phone, dailyRate, advancePaid ->
                viewModel.addWorker(name, phone, dailyRate, advancePaid)
                showAddWorkerDialog = false
            }
        )
    }

    workerToEdit?.let { worker ->
        EditWorkerDialog(
            worker = worker,
            onDismiss = { workerToEdit = null },
            onConfirm = { updatedWorker ->
                viewModel.updateWorker(updatedWorker)
                workerToEdit = null
            },
            onDeactivate = {
                viewModel.deactivateWorker(worker.workerId, worker.name)
                workerToEdit = null
            }
        )
    }
}

@Composable
private fun WorkforcePayrollHeroCard(
    monthDisplayName: String,
    isCurrentMonth: Boolean,
    totalWorkers: Int,
    presentCount: Int,
    halfDayCount: Int,
    absentCount: Int,
    unmarkedCount: Int,
    totalEarnedMonth: Double,
    totalAdvances: Double,
    totalNetPayable: Double,
    palette: AttendancePalette,
    backdrop: LayerBackdrop?,
    accentColor: Color,
    isGeneratingPdf: Boolean,
    isGeneratingMatrixPdf: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onMarkToday: () -> Unit,
    onAddWorker: () -> Unit,
    onExportPdf: () -> Unit,
    onExportMatrixPdf: () -> Unit
) {
    val fontVis = LocalFontVisibilityLevel.current
    val isDark = palette.isDark
    val isAmoled = palette.isAmoled
    val totalSafe = totalWorkers.coerceAtLeast(1).toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .attendanceWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 28.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                tintAccent = accentColor,
                elevateSpecular = true
            )
            .padding(16.dp)
            .testTag("workforce_hero_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Row: Month Switcher Pill (< Month Year >) + optional Today pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                            alpha = if (palette.isDarkOrAmoled) 0.45f else 0.72f
                        )
                    )
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.size(48.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Previous Month",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = monthDisplayName,
                    fontSize = 13.5.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.size(48.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Next Month",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (!isCurrentMonth) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(accentColor.copy(alpha = if (palette.isDarkOrAmoled) 0.22f else 0.12f))
                        .border(0.75.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(percent = 50))
                        .clickable(onClick = onJumpToday)
                        .padding(horizontal = 12.dp)
                        .testTag("attendance_jump_today_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = "Jump to Today",
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Today",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = palette.presentContainer
                ) {
                    Text(
                        text = "$totalWorkers Active",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.presentColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Live Today Attendance Pulse Bar
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY'S ATTENDANCE PULSE",
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${presentCount + halfDayCount} / $totalWorkers working",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            // Segmented Pulse Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                            alpha = if (palette.isDarkOrAmoled) 0.55f else 0.78f
                        )
                    ),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (totalWorkers > 0) {
                    val pW by animateFloatAsState(presentCount / totalSafe, tween(380), label = "pBar")
                    val hW by animateFloatAsState(halfDayCount / totalSafe, tween(380), label = "hBar")
                    val aW by animateFloatAsState(absentCount / totalSafe, tween(380), label = "aBar")
                    val uW by animateFloatAsState(unmarkedCount / totalSafe, tween(380), label = "uBar")
                    if (pW > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(pW)
                                .fillMaxHeight()
                                .background(palette.presentColor)
                        )
                    }
                    if (hW > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(hW)
                                .fillMaxHeight()
                                .background(palette.halfDayColor)
                        )
                    }
                    if (aW > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(aW)
                                .fillMaxHeight()
                                .background(palette.absentColor)
                        )
                    }
                    if (uW > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(uW)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PulseLegendChip("Present", presentCount, palette.presentColor)
                PulseLegendChip("Half", halfDayCount, palette.halfDayColor)
                PulseLegendChip("Absent", absentCount, palette.absentColor)
                PulseLegendChip("Unmarked", unmarkedCount, MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // 3 KPI Stat Tiles: Total Earned | Advances Paid | Net Payable
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeroKpiMiniTile(
                label = "Earned Wages",
                valueColor = MaterialTheme.colorScheme.onSurface,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                    alpha = if (palette.isDarkOrAmoled) 0.38f else 0.62f
                ),
                modifier = Modifier.weight(1f)
            ) {
                CountUpText(
                    targetValue = totalEarnedMonth,
                    formatter = { formatRupees(it) },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HeroKpiMiniTile(
                label = "Advances",
                valueColor = palette.halfDayColor,
                containerColor = palette.halfDayContainer.copy(alpha = if (palette.isDarkOrAmoled) 0.48f else 0.65f),
                modifier = Modifier.weight(1f)
            ) {
                CountUpText(
                    targetValue = totalAdvances,
                    formatter = { formatRupees(it) },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.halfDayColor
                )
            }

            val isOverAdvancedTotal = totalNetPayable < -0.01
            val netTileColor = when {
                isOverAdvancedTotal -> palette.halfDayColor
                totalNetPayable > 0.0 -> accentColor
                else -> palette.presentColor
            }
            val netTileBg = when {
                isOverAdvancedTotal -> palette.halfDayContainer.copy(alpha = if (palette.isDarkOrAmoled) 0.52f else 0.72f)
                totalNetPayable > 0.0 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (palette.isDarkOrAmoled) 0.46f else 0.68f)
                else -> palette.presentContainer
            }
            HeroKpiMiniTile(
                label = if (isOverAdvancedTotal) "Over-Adv" else "Net Payable",
                valueColor = netTileColor,
                containerColor = netTileBg,
                modifier = Modifier.weight(1f)
            ) {
                CountUpText(
                    targetValue = if (isOverAdvancedTotal) -totalNetPayable else totalNetPayable,
                    formatter = { formatRupees(it) },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = netTileColor
                )
            }
        }

        // Clean 2×2 Quick-Action Grid inside bottom of Hero Card (no truncation, >= 48.dp targets)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroQuickActionPill(
                    icon = Icons.Rounded.HowToReg,
                    label = "Mark Today",
                    isPrimary = true,
                    accentColor = accentColor,
                    onClick = onMarkToday,
                    testTag = "daily_marking_button",
                    modifier = Modifier.weight(1f)
                )
                HeroQuickActionPill(
                    icon = Icons.Rounded.PersonAddAlt1,
                    label = "Add Worker",
                    isPrimary = false,
                    accentColor = accentColor,
                    onClick = onAddWorker,
                    testTag = "add_worker_hero_button",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroQuickActionPill(
                    icon = Icons.Rounded.PictureAsPdf,
                    label = if (isGeneratingPdf) "Saving..." else "Payroll PDF",
                    isPrimary = false,
                    accentColor = palette.presentColor,
                    isLoading = isGeneratingPdf,
                    onClick = onExportPdf,
                    testTag = "attendance_payroll_pdf_button",
                    modifier = Modifier.weight(1f)
                )
                HeroQuickActionPill(
                    icon = Icons.Rounded.TableChart,
                    label = if (isGeneratingMatrixPdf) "Saving..." else "Matrix PDF",
                    isPrimary = false,
                    accentColor = palette.halfDayColor,
                    isLoading = isGeneratingMatrixPdf,
                    onClick = onExportMatrixPdf,
                    testTag = "attendance_matrix_pdf_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PulseLegendChip(label: String, count: Int, dotColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = "$label $count",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
    }
}

@Composable
private fun HeroKpiMiniTile(
    label: String,
    valueColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
    valueContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        valueContent()
    }
}

@Composable
private fun HeroQuickActionPill(
    icon: ImageVector,
    label: String,
    isPrimary: Boolean,
    accentColor: Color,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg = if (isPrimary) accentColor else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
    val fg = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor = if (isPrimary) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .height(48.dp)
            .iosPressScale(interactionSource = interactionSource, scaleDown = 0.95f, enabled = !isLoading)
            .clip(RoundedCornerShape(percent = 50))
            .background(bg, RoundedCornerShape(percent = 50))
            .border(0.75.dp, borderColor, RoundedCornerShape(percent = 50))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = !isLoading,
                onClick = onClick
            )
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(15.dp),
                    strokeWidth = 2.dp,
                    color = fg
                )
            } else {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPrimary) fg else accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WorkerSummaryCard(
    metrics: WorkerMonthMetrics,
    palette: AttendancePalette,
    backdrop: LayerBackdrop?,
    accentColor: Color,
    onClick: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val worker = metrics.worker
    val fontVis = LocalFontVisibilityLevel.current
    val todayDotColor = when (metrics.todayStatus) {
        AttendanceStatus.PRESENT -> palette.presentColor
        AttendanceStatus.HALF_DAY -> palette.halfDayColor
        AttendanceStatus.ABSENT -> palette.absentColor
        null -> MaterialTheme.colorScheme.outlineVariant
    }
    val todayLabel = when (metrics.todayStatus) {
        AttendanceStatus.PRESENT -> "Present"
        AttendanceStatus.HALF_DAY -> "Half-Day"
        AttendanceStatus.ABSENT -> "Absent"
        null -> "Unmarked"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .attendanceWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                isDark = palette.isDark,
                isAmoled = palette.isAmoled,
                tintAccent = accentColor,
                elevateSpecular = false
            )
            .iosPressable { onClick() }
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("worker_card_${worker.workerId}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
        val avatarBrush = remember(accentColor, palette.isDarkOrAmoled, secondaryContainerColor) {
            Brush.linearGradient(
                listOf(
                    accentColor.copy(alpha = if (palette.isDarkOrAmoled) 0.34f else 0.20f),
                    secondaryContainerColor
                )
            )
        }
        Box(modifier = Modifier.size(48.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(avatarBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = workerInitials(worker.name),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(todayDotColor)
            )
        }

        // Middle Identity + Chips + Today status
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = worker.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = if (worker.dailyRate > 0) "${formatRupees(worker.dailyRate)}/day" else "Set Rate",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = palette.presentContainer
                ) {
                    Text(
                        text = "${formatEffectiveDays(metrics.effectiveDays)}d",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.presentColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = todayLabel,
                    fontSize = 10.5.sp,
                    fontWeight = if (metrics.todayStatus != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (metrics.todayStatus != null) todayDotColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (metrics.totalEarnings > 0.0 || metrics.advanceTaken > 0.0) {
                Text(
                    text = "Gross ${formatRupees(metrics.totalEarnings)} • Adv -${formatRupees(metrics.advanceTaken)}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (worker.phoneNumber.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onCallClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = if (palette.isDarkOrAmoled) 0.16f else 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = "Call ${worker.name}",
                                tint = accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onWhatsAppClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.whatsappColor.copy(alpha = if (palette.isDarkOrAmoled) 0.18f else 0.11f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = "WhatsApp ${worker.name}",
                                tint = palette.whatsappColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit ${worker.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Right-aligned tabular-nums Net Payable + Chevron
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(end = 6.dp)
        ) {
            when {
                metrics.remainingDue > 0.0 -> {
                    Text(
                        text = formatRupees(metrics.remainingDue),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "net payable",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                metrics.remainingDue < -0.01 -> {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = palette.halfDayContainer
                    ) {
                        Text(
                            text = "Over-Adv ${formatRupees(-metrics.remainingDue)}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.halfDayColor,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = palette.presentContainer
                    ) {
                        Text(
                            text = "Settled",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.presentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (worker.phoneNumber.isBlank()) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${worker.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}


@Composable
fun AddWorkerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, dailyRate: Double, advancePaid: Double) -> Unit
) {
    val prefix = "+91 "
    var name by remember { mutableStateOf("") }
    var phoneTextFieldValue by remember {
        mutableStateOf(TextFieldValue(text = prefix, selection = TextRange(prefix.length)))
    }
    var phone by remember { mutableStateOf(prefix) }
    var dailyRateText by remember { mutableStateOf("") }
    var advanceText by remember { mutableStateOf("") }
    var isSavingWorker by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val haptics = rememberHaptics()

    val palette = rememberAttendancePalette()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (palette.isDarkOrAmoled) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.03f),
        unfocusedContainerColor = if (palette.isDarkOrAmoled) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.02f),
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = if (palette.isDarkOrAmoled) 0.45f else 0.55f),
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Worker", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = capitalizeWordsNaturally(it) },
                    label = { Text("Worker Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_name_input")
                )
                OutlinedTextField(
                    value = phoneTextFieldValue,
                    onValueChange = { newValue ->
                        val rawText = newValue.text
                        var cleanDigits = if (rawText.startsWith(prefix)) {
                            rawText.substring(prefix.length).filter { it.isDigit() }
                        } else {
                            rawText.removePrefix("+91").removePrefix("+").filter { it.isDigit() }
                        }
                        if (cleanDigits.length > 10) cleanDigits = cleanDigits.take(10)
                        val formattedText = prefix + cleanDigits
                        val targetSelStart = maxOf(prefix.length, minOf(newValue.selection.start, formattedText.length))
                        val targetSelEnd = maxOf(prefix.length, minOf(newValue.selection.end, formattedText.length))
                        phoneTextFieldValue = TextFieldValue(
                            text = formattedText,
                            selection = TextRange(targetSelStart, targetSelEnd)
                        )
                        phone = formattedText
                    },
                    label = { Text("Phone Number (Optional)") },
                    placeholder = { Text("e.g. 9876543210") },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_phone_input")
                )
                OutlinedTextField(
                    value = dailyRateText,
                    onValueChange = { dailyRateText = it },
                    label = { Text("Daily Wage Rate (₹/day) *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_rate_input")
                )
                OutlinedTextField(
                    value = advanceText,
                    onValueChange = { advanceText = it },
                    label = { Text("Initial Advance Paid (Optional ₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_advance_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                        return@Button
                    }
                    if (!isSavingWorker) {
                        isSavingWorker = true
                        coroutineScope.launch {
                            try {
                                val rate = dailyRateText.toDoubleOrNull() ?: 0.0
                                val advance = advanceText.toDoubleOrNull() ?: 0.0
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                onConfirm(name, phone, rate, advance)
                            } catch (t: Throwable) {
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                android.util.Log.e("AddWorker", "Error adding worker", t)
                            } finally {
                                isSavingWorker = false
                            }
                        }
                    }
                },
                enabled = !isSavingWorker && name.isNotBlank(),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("add_worker_confirm_button")
            ) {
                if (isSavingWorker) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Add Worker")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditWorkerDialog(
    worker: Worker,
    onDismiss: () -> Unit,
    onConfirm: (Worker) -> Unit,
    onDeactivate: () -> Unit
) {
    val context = LocalContext.current
    val palette = rememberAttendancePalette()
    val haptics = rememberHaptics()
    val prefix = "+91 "
    val initialPhone = remember(worker.phoneNumber) {
        val raw = worker.phoneNumber
        if (raw.isBlank()) {
            prefix
        } else if (!raw.startsWith("+91")) {
            var digits = raw.replace("[^0-9]".toRegex(), "")
            if (digits.startsWith("91") && digits.length > 10) {
                digits = digits.substring(digits.length - 10)
            }
            if (digits.length > 10) digits = digits.takeLast(10)
            if (digits.isNotEmpty()) "+91 $digits" else prefix
        } else raw
    }
    var name by remember { mutableStateOf(worker.name) }
    var phoneTextFieldValue by remember {
        mutableStateOf(TextFieldValue(text = initialPhone, selection = TextRange(initialPhone.length)))
    }
    var phone by remember { mutableStateOf(initialPhone) }
    var dailyRateText by remember { mutableStateOf(if (worker.dailyRate > 0) worker.dailyRate.toInt().toString() else "") }
    var advanceText by remember { mutableStateOf(if (worker.advancePaid > 0) worker.advancePaid.toInt().toString() else "") }
    var showConfirmDeactivate by remember { mutableStateOf(false) }
    var isSavingWorker by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    if (showConfirmDeactivate) {
        MorphAlertDialog(
            onDismissRequest = { showConfirmDeactivate = false },
            title = { Text("Deactivate Worker", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to deactivate '${worker.name}'? They will be removed from active daily marking, while past attendance records remain preserved.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showConfirmDeactivate = false
                        onDeactivate()
                    }
                ) {
                    Text("Deactivate", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeactivate = false }) { Text("Cancel") }
            }
        )
    } else {
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (palette.isDarkOrAmoled) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.03f),
            unfocusedContainerColor = if (palette.isDarkOrAmoled) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.02f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = if (palette.isDarkOrAmoled) 0.45f else 0.55f),
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MorphAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edit Worker Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = capitalizeWordsNaturally(it) },
                        label = { Text("Worker Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneTextFieldValue,
                        onValueChange = { newValue ->
                            val rawText = newValue.text
                            var cleanDigits = if (rawText.startsWith(prefix)) {
                                rawText.substring(prefix.length).filter { it.isDigit() }
                            } else {
                                rawText.removePrefix("+91").removePrefix("+").filter { it.isDigit() }
                            }
                            if (cleanDigits.length > 10) cleanDigits = cleanDigits.take(10)
                            val formattedText = prefix + cleanDigits
                            val targetSelStart = maxOf(prefix.length, minOf(newValue.selection.start, formattedText.length))
                            val targetSelEnd = maxOf(prefix.length, minOf(newValue.selection.end, formattedText.length))
                            phoneTextFieldValue = TextFieldValue(
                                text = formattedText,
                                selection = TextRange(targetSelStart, targetSelEnd)
                            )
                            phone = formattedText
                        },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    openWorkerWhatsApp(context, phone)
                                },
                                modifier = Modifier.testTag("whatsapp_worker_chat_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = "WhatsApp Chat",
                                    tint = palette.whatsappColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_worker_phone_input")
                    )
                    OutlinedTextField(
                        value = dailyRateText,
                        onValueChange = { dailyRateText = it },
                        label = { Text("Daily Wage Rate (₹/day)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = advanceText,
                        onValueChange = { advanceText = it },
                        label = { Text("Total Advance Paid (₹)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showConfirmDeactivate = true
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Deactivate Worker", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                            return@Button
                        }
                        if (!isSavingWorker) {
                            isSavingWorker = true
                            coroutineScope.launch {
                                try {
                                    val rate = dailyRateText.toDoubleOrNull() ?: 0.0
                                    val advance = advanceText.toDoubleOrNull() ?: 0.0
                                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                    onConfirm(
                                        worker.copy(
                                            name = name.trim(),
                                            phoneNumber = phone.trim(),
                                            dailyRate = rate,
                                            advancePaid = advance
                                        )
                                    )
                                } catch (t: Throwable) {
                                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                    android.util.Log.e("EditWorker", "Error updating worker", t)
                                } finally {
                                    isSavingWorker = false
                                }
                            }
                        }
                    },
                    enabled = !isSavingWorker && name.isNotBlank(),
                    shape = RoundedCornerShape(percent = 50)
                ) {
                    if (isSavingWorker) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Save Changes")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}
