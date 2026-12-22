package com.example.ui.components.attendance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.AttendanceStatus
import com.example.data.Worker
import com.example.ui.AttendanceViewModel
import com.example.ui.animation.iosPressable
import com.example.ui.components.AgriHeader
import com.example.ui.components.AppDefaultWordKeyboardOptions
import com.example.ui.components.BrandedPullToRefreshBox
import com.example.ui.components.CountUpText
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.StaggeredEntranceWrapper
import com.example.ui.components.ThemedIcon
import com.example.ui.components.VoiceSearchIconButton
import com.example.ui.components.capitalizeWordsNaturally
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.example.util.rememberScrollHapticFeedback
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class WorkerFilter(val label: String) {
    ALL("All"),
    PRESENT_TODAY("Present Today"),
    HALF_DAY_TODAY("Half-Day"),
    ABSENT_TODAY("Absent"),
    UNMARKED_TODAY("Unmarked"),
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
    val remainingDue: Double,
    val todayStatus: AttendanceStatus?
)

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
    onNavigateToSettings: (() -> Unit)? = null
) {
    val activeWorkers by viewModel.activeWorkers.collectAsState()
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsState()
    val monthRecords by viewModel.attendanceForSelectedMonth.collectAsState()
    val todayRecords by viewModel.todayAttendanceRecords.collectAsState()

    val palette = rememberAttendancePalette()
    val isDark = palette.isDark
    val isAmoled = palette.isAmoled
    val materialAttPrimary = MaterialTheme.colorScheme.primary
    val accentColor = materialAttPrimary

    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var workerToEdit by remember { mutableStateOf<Worker?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var workerSearchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(WorkerFilter.ALL) }
    var selectedSort by remember { mutableStateOf(WorkerSort.NAME) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val currentMonthStr = viewModel.getCurrentMonthString()
    val isCurrentMonth = selectedMonthYear == currentMonthStr
    val monthDisplayName = remember(selectedMonthYear) { formatMonthDisplay(selectedMonthYear) }

    val workerMetricsList = remember(activeWorkers, monthRecords, todayRecords) {
        val monthByWorker = monthRecords.groupBy { it.workerId }
        val todayByWorker = todayRecords.associateBy { it.workerId }
        activeWorkers.map { worker ->
            val recs = monthByWorker[worker.workerId].orEmpty()
            val pCount = recs.count { it.status == AttendanceStatus.PRESENT }
            val hCount = recs.count { it.status == AttendanceStatus.HALF_DAY }
            val aCount = recs.count { it.status == AttendanceStatus.ABSENT }
            val effDays = effectiveWorkedDays(pCount, hCount)
            val earned = effDays * worker.dailyRate
            val due = (earned - worker.advancePaid).coerceAtLeast(0.0)
            WorkerMonthMetrics(
                worker = worker,
                presentCount = pCount,
                halfDayCount = hCount,
                absentCount = aCount,
                effectiveDays = effDays,
                totalEarnings = earned,
                remainingDue = due,
                todayStatus = todayByWorker[worker.workerId]?.status
            )
        }
    }

    val totalWorkers = activeWorkers.size
    val todayPresentCount = workerMetricsList.count {
        it.todayStatus == AttendanceStatus.PRESENT || it.todayStatus == AttendanceStatus.HALF_DAY
    }
    val todayFullPresent = workerMetricsList.count { it.todayStatus == AttendanceStatus.PRESENT }
    val totalEarnedMonth = workerMetricsList.sumOf { it.totalEarnings }
    val totalAdvances = workerMetricsList.sumOf { it.worker.advancePaid }
    val totalNetPayable = workerMetricsList.sumOf { it.remainingDue }

    val displayedWorkers = remember(workerMetricsList, workerSearchQuery, selectedFilter, selectedSort) {
        val q = workerSearchQuery.trim().lowercase()
        val filtered = workerMetricsList.filter { m ->
            val matchesQuery = q.isEmpty() ||
                m.worker.name.lowercase().contains(q) ||
                m.worker.phoneNumber.contains(q)
            val matchesFilter = when (selectedFilter) {
                WorkerFilter.ALL -> true
                WorkerFilter.PRESENT_TODAY -> m.todayStatus == AttendanceStatus.PRESENT
                WorkerFilter.HALF_DAY_TODAY -> m.todayStatus == AttendanceStatus.HALF_DAY
                WorkerFilter.ABSENT_TODAY -> m.todayStatus == AttendanceStatus.ABSENT
                WorkerFilter.UNMARKED_TODAY -> m.todayStatus == null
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
    val attendanceHomeListState = rememberLazyListState()
    attendanceHomeListState.rememberScrollHapticFeedback()
    val animatedWorkerIds = remember { mutableSetOf<Any>() }

    val attendanceWindowBackground = MaterialTheme.colorScheme.surface
    val attendancePaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(attendanceWindowBackground) {
            {
                drawRect(attendanceWindowBackground)
                drawContent()
            }
        }
    val attendanceBackdrop = rememberLayerBackdrop(onDraw = attendancePaintBackdrop)
    val headerBackdrop = rememberLayerBackdrop(onDraw = attendancePaintBackdrop)
    val headerScrollOffset by remember {
        derivedStateOf {
            if (attendanceHomeListState.canScrollBackward) {
                attendanceHomeListState.firstVisibleItemIndex * 260f +
                    attendanceHomeListState.firstVisibleItemScrollOffset
            } else {
                0f
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Single non-cyclic hazeSource + headerBackdrop wrapping BOTH wallpaper backdrop and scrollable content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Dedicated non-cyclic backdrop source for in-page cards, buttons, and chips
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(attendanceBackdrop)
            ) {
                PremiumGlassAmbientBackdrop(accentColor = accentColor, isDark = isDark, isAmoled = isAmoled)
            }

            BrandedPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    if (isRefreshing) return@BrandedPullToRefreshBox
                    isRefreshing = true
                    scope.launch {
                        try {
                            delay(500)
                        } catch (_: Exception) {
                        } finally {
                            isRefreshing = false
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
            LazyColumn(
                state = attendanceHomeListState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = rememberScrollUnderHeaderTopPadding() + 8.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Month Selector Pill + Today Jump Chip
                item(key = "month_selector") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .attendanceCardSurface(
                                    backdrop = attendanceBackdrop,
                                    cornerRadius = 50.dp,
                                    accentColor = accentColor
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.setSelectedMonthYear(attendancePreviousMonth(selectedMonthYear))
                                }
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous Month",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Text(
                                text = monthDisplayName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            IconButton(
                                onClick = {
                                    viewModel.setSelectedMonthYear(attendanceNextMonth(selectedMonthYear))
                                }
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next Month",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .attendanceButtonSurface(
                                    backdrop = attendanceBackdrop,
                                    shape = RoundedCornerShape(percent = 50),
                                    isSelected = !isCurrentMonth,
                                    accentColor = if (!isCurrentMonth) MaterialTheme.colorScheme.primary else null
                                )
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { viewModel.jumpToToday() }
                                .padding(horizontal = 14.dp)
                                .testTag("attendance_jump_today_chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = null,
                                    tint = if (isCurrentMonth) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Today",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrentMonth) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }
                    }
                }

                // 2. Primary Action Hero Row (2 balanced pill buttons)
                item(key = "hero_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.35f)
                                .height(50.dp)
                                .attendanceButtonSurface(
                                    backdrop = attendanceBackdrop,
                                    shape = RoundedCornerShape(percent = 50),
                                    isPrimary = true,
                                    accentColor = MaterialTheme.colorScheme.primary
                                )
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable(onClick = onOpenDailyMarking)
                                .padding(horizontal = 14.dp)
                                .testTag("daily_marking_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.HowToReg,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Mark Daily Attendance",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.85f)
                                .height(50.dp)
                                .attendanceButtonSurface(
                                    backdrop = attendanceBackdrop,
                                    shape = RoundedCornerShape(percent = 50),
                                    accentColor = MaterialTheme.colorScheme.secondary
                                )
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { showAddWorkerDialog = true }
                                .padding(horizontal = 12.dp)
                                .testTag("add_worker_hero_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.PersonAddAlt1,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Worker",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 3. 2×2 Monthly Payroll & Attendance KPI Bento Grid
                item(key = "kpi_bento_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val progress = if (totalWorkers > 0) todayPresentCount.toFloat() / totalWorkers.toFloat() else 0f
                            val animatedProgress by animateFloatAsState(
                                targetValue = progress,
                                animationSpec = tween(420),
                                label = "TodayAttendanceProgress"
                            )
                            AttendanceKpiTile(
                                title = "Today's Attendance",
                                icon = Icons.Rounded.Groups,
                                iconTint = palette.presentColor,
                                iconBg = palette.presentContainer,
                                backdrop = attendanceBackdrop,
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "$todayPresentCount / $totalWorkers",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "present",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    color = palette.presentColor,
                                    trackColor = palette.presentContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                )
                                if (todayPresentCount > todayFullPresent) {
                                    Text(
                                        text = "${todayPresentCount - todayFullPresent} half-day included",
                                        fontSize = 10.sp,
                                        color = palette.halfDayColor,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }

                            AttendanceKpiTile(
                                title = "Total Earned",
                                icon = Icons.Rounded.Payments,
                                iconTint = MaterialTheme.colorScheme.primary,
                                iconBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                backdrop = attendanceBackdrop,
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            ) {
                                CountUpText(
                                    targetValue = totalEarnedMonth,
                                    formatter = { formatRupees(it) },
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = monthDisplayName,
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AttendanceKpiTile(
                                title = "Advances Paid",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                iconTint = palette.halfDayColor,
                                iconBg = palette.halfDayContainer,
                                backdrop = attendanceBackdrop,
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            ) {
                                CountUpText(
                                    targetValue = totalAdvances,
                                    formatter = { formatRupees(it) },
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Total installments",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            AttendanceKpiTile(
                                title = "Net Payable",
                                icon = Icons.Rounded.TaskAlt,
                                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                                iconBg = MaterialTheme.colorScheme.primaryContainer,
                                backdrop = attendanceBackdrop,
                                accentColor = MaterialTheme.colorScheme.primary,
                                highlightBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                modifier = Modifier.weight(1f)
                            ) {
                                CountUpText(
                                    targetValue = totalNetPayable,
                                    formatter = { formatRupees(it) },
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (totalNetPayable > 0) "Due across roster" else "All settled",
                                    fontSize = 10.5.sp,
                                    color = if (totalNetPayable > 0) MaterialTheme.colorScheme.primary else palette.presentColor,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Empty State or Search + Filter + Worker Cards
                if (activeWorkers.isEmpty()) {
                    item(key = "empty_roster") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .attendanceCardSurface(
                                    backdrop = attendanceBackdrop,
                                    cornerRadius = 22.dp,
                                    accentColor = accentColor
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
                                    text = "Add your orchard & nursery workers to track daily attendance, half-days, advances, and monthly wages.",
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
                                            accentColor = MaterialTheme.colorScheme.primary
                                        )
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable { showAddWorkerDialog = true }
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
                    item(key = "search_and_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Pill Search Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .attendanceCardSurface(
                                        backdrop = attendanceBackdrop,
                                        cornerRadius = 50.dp,
                                        accentColor = accentColor
                                    )
                                    .padding(start = 16.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (workerSearchQuery.isEmpty()) {
                                        Text(
                                            text = "Search worker by name or phone...",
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
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("worker_search_input")
                                    )
                                }
                                if (workerSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { workerSearchQuery = "" }) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "Clear search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                VoiceSearchIconButton(
                                    onQueryChange = { workerSearchQuery = it },
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    buttonSize = 36.dp,
                                    iconSize = 18.dp,
                                    testTag = "worker_voice_search_btn"
                                )
                            }

                            // Filter Chips + Sort Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Sort Cycle Chip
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
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                WorkerFilter.entries.forEach { filter ->
                                    val isSelected = selectedFilter == filter
                                    val chipFg by animateColorAsState(
                                        targetValue = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        label = "FilterChipFg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(38.dp)
                                            .attendanceButtonSurface(
                                                backdrop = attendanceBackdrop,
                                                shape = RoundedCornerShape(percent = 50),
                                                isSelected = isSelected,
                                                accentColor = if (isSelected) MaterialTheme.colorScheme.primary else null
                                            )
                                            .clip(RoundedCornerShape(percent = 50))
                                            .clickable { selectedFilter = filter }
                                            .padding(horizontal = 14.dp)
                                            .testTag("worker_filter_${filter.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = filter.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = chipFg,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Roster Header Label
                    item(key = "roster_count") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Roster (${displayedWorkers.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap a worker for calendar & receipt",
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
                                    .attendanceCardSurface(
                                        backdrop = attendanceBackdrop,
                                        cornerRadius = 22.dp,
                                        accentColor = accentColor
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
                                            workerSearchQuery = ""
                                            selectedFilter = WorkerFilter.ALL
                                        }
                                    ) {
                                        Text("Reset filters", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(displayedWorkers, key = { _, item -> item.worker.workerId }) { idx, metrics ->
                            StaggeredEntranceWrapper(
                                itemId = metrics.worker.workerId,
                                index = idx,
                                animatedItemIds = animatedWorkerIds,
                                modifier = Modifier.animateItem()
                            ) {
                                WorkerSummaryCard(
                                    metrics = metrics,
                                    palette = palette,
                                    backdrop = attendanceBackdrop,
                                    accentColor = accentColor,
                                    onClick = { onSelectWorker(metrics.worker) },
                                    onCallClick = { openWorkerDialer(context, metrics.worker.phoneNumber) },
                                    onWhatsAppClick = {
                                        val msg = "Hello ${metrics.worker.name}, your $monthDisplayName attendance summary: " +
                                            "${metrics.presentCount} Present, ${metrics.halfDayCount} Half-Day, " +
                                            "${metrics.absentCount} Absent. Earned: ${formatRupees(metrics.totalEarnings)}, " +
                                            "Advance: ${formatRupees(metrics.worker.advancePaid)}, Due: ${formatRupees(metrics.remainingDue)}."
                                        openWorkerWhatsApp(context, metrics.worker.phoneNumber, msg)
                                    },
                                    onEditClick = { workerToEdit = metrics.worker }
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        // Single clean floating top header (no bulky stacked Surface bars)
        AgriHeader(
            title = "Worker Attendance",
            themeMode = themeMode,
            onSelectThemeMode = onSelectThemeMode,
            selectedColorHex = selectedColorHex,
            onSelectColorHex = onSelectColorHex,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            isSearchActive = isSearchActive,
            onSearchActiveChange = onSearchActiveChange,
            onToggleSearch = onToggleSearch,
            onNavigateToAttendance = onNavigateToAttendance,
            onNavigateToBookings = onNavigateToBookings,
            onNavigateToBackupRestore = onNavigateToBackupRestore,
            onNavigateToContactDirectory = onNavigateToContactDirectory,
            onNavigateToPaymentReminders = onNavigateToPaymentReminders,
            onNavigateToSeasonalReminders = onNavigateToSeasonalReminders,
            onNavigateToDashboard = onNavigateToDashboard,
            onNavigateToInventory = onNavigateToInventory,
            onOpenRecycleBin = onOpenRecycleBin,
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToGardenPlanning = onNavigateToGardenPlanning,
            onNavigateToSettings = onNavigateToSettings,
            unreadNotificationCount = unreadNotificationCount,
            onOpenNotifications = onOpenNotifications,
            currentUserEmail = currentUserEmail,
            currentUserPhotoUrl = currentUserPhotoUrl,
            onLogout = onLogout,
            onManualSync = onManualSync,
            onBack = onNavigateBack,
            hazeState = hazeState,
            backdrop = headerBackdrop,
            isScrolling = attendanceHomeListState.canScrollBackward,
            scrollOffset = headerScrollOffset,
            modifier = Modifier.align(Alignment.TopCenter)
        )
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
private fun AttendanceKpiTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    backdrop: LayerBackdrop?,
    accentColor: Color,
    modifier: Modifier = Modifier,
    highlightBorder: Color? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .attendanceCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                accentColor = accentColor
            )
            .then(
                if (highlightBorder != null) {
                    Modifier.border(1.dp, highlightBorder, RoundedCornerShape(22.dp))
                } else Modifier
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier.attendanceIconCircleSurface(
                    backdrop = backdrop,
                    size = 32.dp,
                    accentColor = iconTint
                ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Column {
            content()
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
    val todayDotColor = when (metrics.todayStatus) {
        AttendanceStatus.PRESENT -> palette.presentColor
        AttendanceStatus.HALF_DAY -> palette.halfDayColor
        AttendanceStatus.ABSENT -> palette.absentColor
        null -> MaterialTheme.colorScheme.outlineVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .attendanceCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                accentColor = accentColor
            )
            .iosPressable { onClick() }
            .padding(14.dp)
            .testTag("worker_card_${worker.workerId}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Zone 1: Avatar with today dot + Name/Rate + Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.size(48.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        ),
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

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = worker.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = if (worker.dailyRate > 0) "${formatRupees(worker.dailyRate)}/day" else "Set Rate",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    val todayLabel = when (metrics.todayStatus) {
                        AttendanceStatus.PRESENT -> "Present"
                        AttendanceStatus.HALF_DAY -> "Half-Day"
                        AttendanceStatus.ABSENT -> "Absent"
                        null -> "Unmarked"
                    }
                    Text(
                        text = "• $todayLabel",
                        fontSize = 11.sp,
                        fontWeight = if (metrics.todayStatus != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (metrics.todayStatus != null) todayDotColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                if (worker.phoneNumber.isNotBlank()) {
                    IconButton(onClick = onCallClick) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = backdrop,
                                size = 34.dp,
                                accentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = "Call ${worker.name}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    IconButton(onClick = onWhatsAppClick) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = backdrop,
                                size = 34.dp,
                                accentColor = palette.whatsappColor
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = "WhatsApp ${worker.name}",
                                tint = palette.whatsappColor,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onEditClick) {
                    Box(
                        modifier = Modifier.attendanceIconCircleSurface(
                            backdrop = backdrop,
                            size = 34.dp
                        ),
                        contentAlignment = Alignment.Center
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

        // Zone 2: 3 Clean Pill Stat Badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AttendanceStatPill(
                icon = Icons.Rounded.TaskAlt,
                label = "Present (${metrics.presentCount})",
                fg = palette.presentColor,
                backdrop = backdrop,
                modifier = Modifier.weight(1f)
            )
            AttendanceStatPill(
                icon = Icons.Rounded.Timelapse,
                label = "Half (${metrics.halfDayCount})",
                fg = palette.halfDayColor,
                backdrop = backdrop,
                modifier = Modifier.weight(1f)
            )
            AttendanceStatPill(
                icon = Icons.Rounded.Cancel,
                label = "Absent (${metrics.absentCount})",
                fg = palette.absentColor,
                backdrop = backdrop,
                modifier = Modifier.weight(1f)
            )
        }

        // Zone 3: Payroll Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                        alpha = if (palette.isDarkOrAmoled) 0.42f else 0.58f
                    )
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Earned ${formatRupees(metrics.totalEarnings)}  •  Adv ${formatRupees(worker.advancePaid)}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (metrics.remainingDue > 0.0) {
                    Text(
                        text = "Due: ${formatRupees(metrics.remainingDue)}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = palette.presentContainer
                    ) {
                        Text(
                            text = "Settled",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.presentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                ThemedIcon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Open calendar and receipt",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AttendanceStatPill(
    icon: ImageVector,
    label: String,
    fg: Color,
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .attendanceButtonSurface(
                backdrop = backdrop,
                shape = RoundedCornerShape(percent = 50),
                accentColor = fg
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Worker", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = capitalizeWordsNaturally(it) },
                    label = { Text("Worker Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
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
                    if (name.isNotBlank() && !isSavingWorker) {
                        isSavingWorker = true
                        coroutineScope.launch {
                            try {
                                val rate = dailyRateText.toDoubleOrNull() ?: 0.0
                                val advance = advanceText.toDoubleOrNull() ?: 0.0
                                onConfirm(name, phone, rate, advance)
                            } catch (t: Throwable) {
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
        MorphAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edit Worker Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = capitalizeWordsNaturally(it) },
                        label = { Text("Worker Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        trailingIcon = {
                            IconButton(
                                onClick = { openWorkerWhatsApp(context, phone) },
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = advanceText,
                        onValueChange = { advanceText = it },
                        label = { Text("Total Advance Paid (₹)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = { showConfirmDeactivate = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Deactivate Worker", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && !isSavingWorker) {
                            isSavingWorker = true
                            coroutineScope.launch {
                                try {
                                    val rate = dailyRateText.toDoubleOrNull() ?: 0.0
                                    val advance = advanceText.toDoubleOrNull() ?: 0.0
                                    onConfirm(
                                        worker.copy(
                                            name = name.trim(),
                                            phoneNumber = phone.trim(),
                                            dailyRate = rate,
                                            advancePaid = advance
                                        )
                                    )
                                } catch (t: Throwable) {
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
