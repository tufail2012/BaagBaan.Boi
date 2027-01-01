package com.example.ui.components.attendance

import android.app.DatePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceStatus
import com.example.data.Worker
import com.example.ui.AttendanceViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosPressScale
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.MorphPopupMenu
import com.example.ui.components.StaggeredEntranceWrapper
import com.example.ui.components.ThemedIcon
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.haptics.scrollEndHaptic
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.boostTextWeight
import com.example.util.rememberScrollHapticFeedback
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DailyMarkingScreen(
    viewModel: AttendanceViewModel,
    onNavigateBack: () -> Unit
) {
    val activeWorkers by viewModel.activeWorkers.collectAsState()
    val selectedDate by viewModel.selectedDailyDate.collectAsState()
    val dateRecords by viewModel.attendanceForSelectedDate.collectAsState()
    val recent7Records by viewModel.recent7DaysAttendance.collectAsState()
    val todayDate = viewModel.getTodayString()

    val palette = rememberAttendancePalette()
    val isDark = palette.isDark
    val isAmoled = palette.isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val accentColor = MaterialTheme.colorScheme.primary
    val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background

    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showConfirmClearDialog by remember { mutableStateOf(false) }

    val recordsByWorker = remember(dateRecords) {
        dateRecords.associateBy { it.workerId }
    }
    val recentByDate = remember(recent7Records) {
        recent7Records.groupBy { it.date }
    }
    val quickDays = remember(todayDate) {
        buildLast7DaysList(todayDate)
    }

    val presentCount = remember(dateRecords) {
        dateRecords.count { it.status == AttendanceStatus.PRESENT }
    }
    val halfDayCount = remember(dateRecords) {
        dateRecords.count { it.status == AttendanceStatus.HALF_DAY }
    }
    val absentCount = remember(dateRecords) {
        dateRecords.count { it.status == AttendanceStatus.ABSENT }
    }
    val totalLaborCost = remember(activeWorkers, recordsByWorker) {
        activeWorkers.sumOf { worker ->
            when (recordsByWorker[worker.workerId]?.status) {
                AttendanceStatus.PRESENT -> worker.dailyRate
                AttendanceStatus.HALF_DAY -> worker.dailyRate * 0.5
                else -> 0.0
            }
        }
    }

    val formattedDate = remember(selectedDate) { formatFullDateDisplay(selectedDate) }
    val isToday = selectedDate == todayDate

    val openDatePicker = {
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
        val cal = Calendar.getInstance()
        try {
            val sdf = ATTENDANCE_ISO_DATE_FMT.get()!!
            cal.time = sdf.parse(selectedDate) ?: Date()
        } catch (_: Exception) {
        }
        val dpd = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                val picked = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                viewModel.setSelectedDailyDate(picked)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dpd.datePicker.maxDate = System.currentTimeMillis()
        dpd.show()
    }

    val onMarkAllPresentWithUndo: () -> Unit = {
        if (activeWorkers.isNotEmpty()) {
            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
            val snapshot = dateRecords.toList()
            val targetDate = selectedDate
            viewModel.markAllPresent(targetDate, activeWorkers)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = "Marked ${activeWorkers.size} workers Present",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    viewModel.restoreAttendanceForDate(targetDate, snapshot, activeWorkers)
                }
            }
        }
    }

    val onCopyPrevDayWithUndo: () -> Unit = {
        if (activeWorkers.isNotEmpty()) {
            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
            val snapshot = dateRecords.toList()
            val targetDate = selectedDate
            viewModel.copyPreviousDayAttendance(
                targetDate = targetDate,
                activeWorkers = activeWorkers,
                onCopied = { count ->
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val result = snackbarHostState.showSnackbar(
                            message = "Copied $count statuses from previous day",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                            viewModel.restoreAttendanceForDate(targetDate, snapshot, activeWorkers)
                        }
                    }
                }
            )
        }
    }

    val hazeState = remember { HazeState() }
    val listState = rememberLazyListState()
    listState.rememberScrollHapticFeedback()
    val animatedRowIds = remember { mutableSetOf<Any>() }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)

    val dailyWallpaperActive = com.example.ui.components.isWallpaperActiveFor(
        screen = com.example.ui.theme.WallpaperScreen.ATTENDANCE,
        isDark = isDark,
        isAmoled = isAmoled
    )
    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) hazeState else null)
    ) {
    Box(modifier = Modifier.fillMaxSize().background(if (dailyWallpaperActive) Color.Transparent else canvasBg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (dailyWallpaperActive) Color.Transparent else canvasBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (dailyWallpaperActive) Color.Transparent else canvasBg)
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = hazeState, zIndex = 0f)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (dailyWallpaperActive) {
                    com.example.ui.components.PremiumGlassAmbientBackdrop(
                        accentColor = MaterialTheme.colorScheme.primary,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = com.example.ui.theme.WallpaperScreen.ATTENDANCE
                    )
                }
            }

            DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                Modifier.hazeSource(state = hazeState, zIndex = 1f)
                            } else {
                                Modifier
                            }
                        )
                        .scrollEndHaptic()
                        .iosElasticOverscroll(allowTopPull = false),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = 84.dp + navBarBottom
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "large_title") {
                        IosLargeTitleBlock(
                            title = "Daily Marking",
                            subtitle = if (isToday) "Today • $formattedDate" else formattedDate,
                            isCollapsed = isLargeTitleCollapsed
                        )
                    }

                    // 1. Horizontal 7-Day Quick Date Strip
                    item(key = "quick_date_strip") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .attendanceWalletCardSurface(
                                                                        cornerRadius = 22.dp,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    tintAccent = accentColor,
                                    elevateSpecular = false
                                )
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            quickDays.forEach { dayItem ->
                                val isSelected = dayItem.dateStr == selectedDate
                                val dayRecs = recentByDate[dayItem.dateStr].orEmpty()
                                val hasAnyMarked = dayRecs.isNotEmpty()
                                val dotColor = when {
                                    dayRecs.any { it.status == AttendanceStatus.ABSENT } && dayRecs.none { it.status == AttendanceStatus.PRESENT } -> palette.absentColor
                                    dayRecs.any { it.status == AttendanceStatus.HALF_DAY } && dayRecs.none { it.status == AttendanceStatus.PRESENT } -> palette.halfDayColor
                                    hasAnyMarked -> palette.presentColor
                                    else -> Color.Transparent
                                }
                                val pillBg by animateColorAsState(
                                    targetValue = if (isSelected) accentColor else Color.Transparent,
                                    animationSpec = tween(220),
                                    label = "DayStripBg"
                                )
                                val pillFg by animateColorAsState(
                                    targetValue = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        dayItem.isToday -> accentColor
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    animationSpec = tween(220),
                                    label = "DayStripFg"
                                )
                                val dayInteraction = remember { MutableInteractionSource() }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .iosPressScale(interactionSource = dayInteraction, scaleDown = 0.92f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(pillBg, RoundedCornerShape(14.dp))
                                        .then(
                                            if (!isSelected && dayItem.isToday) {
                                                Modifier.border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                            } else Modifier
                                        )
                                        .clickable(
                                            interactionSource = dayInteraction,
                                            indication = LocalIndication.current
                                        ) {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            viewModel.setSelectedDailyDate(dayItem.dateStr)
                                        }
                                        .padding(vertical = 8.dp)
                                        .testTag("quick_day_${dayItem.dateStr}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = dayItem.dayShort,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) pillFg.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = dayItem.dayNumber,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = pillFg,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected && hasAnyMarked) MaterialTheme.colorScheme.onPrimary
                                                else dotColor
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // 2. Compact 1-Tap Bulk Actions Bar (Mark All Present + Copy Prev Day)
                    item(key = "bulk_actions_bar") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bulkInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(48.dp)
                                    .iosPressScale(
                                        interactionSource = bulkInteraction,
                                        scaleDown = 0.96f,
                                        enabled = activeWorkers.isNotEmpty()
                                    )
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(palette.presentColor, RoundedCornerShape(percent = 50))
                                    .clickable(
                                        interactionSource = bulkInteraction,
                                        indication = LocalIndication.current,
                                        enabled = activeWorkers.isNotEmpty(),
                                        onClick = onMarkAllPresentWithUndo
                                    )
                                    .padding(horizontal = 12.dp)
                                    .testTag("mark_all_present_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = "Mark All Present",
                                        fontSize = 12.sp,
                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val copyInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .iosPressScale(
                                        interactionSource = copyInteraction,
                                        scaleDown = 0.96f,
                                        enabled = activeWorkers.isNotEmpty()
                                    )
                                    .attendanceWalletCardSurface(
                                                                                cornerRadius = 50.dp,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        tintAccent = accentColor,
                                        elevateSpecular = false
                                    )
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable(
                                        interactionSource = copyInteraction,
                                        indication = LocalIndication.current,
                                        enabled = activeWorkers.isNotEmpty(),
                                        onClick = onCopyPrevDayWithUndo
                                    )
                                    .padding(horizontal = 12.dp)
                                    .testTag("copy_prev_day_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Copy Prev Day",
                                        fontSize = 12.sp,
                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 3. Compact live status tally row + Live Labor Cost Pill
                    item(key = "live_tally_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "P $presentCount  •  H $halfDayCount  •  A $absentCount",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                                Text(
                                    text = "${activeWorkers.size - presentCount - halfDayCount - absentCount} unmarked",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .height(40.dp)
                                    .attendanceWalletCardSurface(
                                                                                cornerRadius = 50.dp,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        tintAccent = accentColor,
                                        elevateSpecular = false
                                    )
                                    .padding(horizontal = 12.dp)
                                    .testTag("daily_labor_cost_pill"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Labor Cost",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatRupees(totalLaborCost),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }

                    // 4. Worker Rows with Ultra-Tactile P / H / A Segmented Pills
                    if (activeWorkers.isEmpty()) {
                        item(key = "empty_workers") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .attendanceWalletCardSurface(
                                                                                cornerRadius = 24.dp,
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
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = "No Active Workers",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Add workers from the Attendance home screen to mark daily attendance.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            activeWorkers,
                            key = { _, w -> w.workerId },
                            contentType = { _, _ -> "daily_marking_row" }
                        ) { idx, worker ->
                            val currentStatus = recordsByWorker[worker.workerId]?.status
                            StaggeredEntranceWrapper(
                                itemId = worker.workerId,
                                index = idx,
                                animatedItemIds = animatedRowIds,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(150),
                                    placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                )
                            ) {
                                DailyMarkingWorkerRow(
                                    worker = worker,
                                    currentStatus = currentStatus,
                                    palette = palette,
                                                                        accentColor = accentColor,
                                    onSelectStatus = { status ->
                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                        if (currentStatus == status) {
                                            viewModel.deleteAttendanceRecord(worker.workerId, selectedDate)
                                        } else {
                                            viewModel.setAttendanceStatus(worker.workerId, selectedDate, status)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // iOS 27 lineless floating compact top bar with Calendar picker & Clear overflow
        IosCompactFloatingTopBar(
            title = "Daily Marking",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onNavigateBack,
            hazeState = hazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "daily_marking_back_button",
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = openDatePicker,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("daily_marking_date_picker")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Pick any date",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showOverflowMenu = true
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("daily_marking_overflow")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More actions",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    MorphPopupMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Mark All Present") },
                            leadingIcon = {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = null,
                                    tint = palette.presentColor
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onMarkAllPresentWithUndo()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Day", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                showOverflowMenu = false
                                showConfirmClearDialog = true
                            }
                        )
                    }
                }
            }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp + navBarBottom)
        )
    }

    if (showConfirmClearDialog) {
        MorphAlertDialog(
            onDismissRequest = { showConfirmClearDialog = false },
            title = { Text("Clear Attendance?", fontWeight = FontWeight.Bold) },
            text = { Text("Remove all marked attendance records for $formattedDate?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        viewModel.clearAllForDate(selectedDate, activeWorkers)
                        showConfirmClearDialog = false
                    }
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClearDialog = false }) { Text("Cancel") }
            }
        )
    }
    }
}

@Composable
private fun DailyMarkingWorkerRow(
    worker: Worker,
    currentStatus: AttendanceStatus?,
    palette: AttendancePalette,
    accentColor: Color,
    onSelectStatus: (AttendanceStatus) -> Unit
) {
    val fontVis = LocalFontVisibilityLevel.current
    val statusBorderTint = when (currentStatus) {
        AttendanceStatus.PRESENT -> palette.presentColor
        AttendanceStatus.HALF_DAY -> palette.halfDayColor
        AttendanceStatus.ABSENT -> palette.absentColor
        null -> accentColor
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .attendanceWalletCardSurface(
                cornerRadius = 20.dp,
                isDark = palette.isDark,
                isAmoled = palette.isAmoled,
                tintAccent = statusBorderTint,
                elevateSpecular = false
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("marking_row_${worker.workerId}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Initials Avatar with subtle status ring
        val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
        val avatarBrush = remember(statusBorderTint, currentStatus, secondaryContainerColor) {
            Brush.linearGradient(
                listOf(
                    statusBorderTint.copy(alpha = if (currentStatus != null) 0.28f else 0.14f),
                    secondaryContainerColor
                )
            )
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(avatarBrush),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = workerInitials(worker.name),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (currentStatus != null) statusBorderTint else MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = worker.name,
                fontSize = 14.5.sp,
                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (worker.dailyRate > 0) "${formatRupees(worker.dailyRate)}/day" else "No rate set",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
        }

        // Tactile P / H / A Segmented Pill Control
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                        alpha = if (palette.isDarkOrAmoled) 0.55f else 0.78f
                    )
                )
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SegmentedMarkPill(
                label = "P",
                isSelected = currentStatus == AttendanceStatus.PRESENT,
                activeBg = palette.presentColor,
                activeText = Color.White,
                inactiveText = palette.presentColor,
                onClick = { onSelectStatus(AttendanceStatus.PRESENT) },
                testTag = "mark_present_${worker.workerId}"
            )
            SegmentedMarkPill(
                label = "H",
                isSelected = currentStatus == AttendanceStatus.HALF_DAY,
                activeBg = palette.halfDayColor,
                activeText = Color.White,
                inactiveText = palette.halfDayColor,
                onClick = { onSelectStatus(AttendanceStatus.HALF_DAY) },
                testTag = "mark_half_${worker.workerId}"
            )
            SegmentedMarkPill(
                label = "A",
                isSelected = currentStatus == AttendanceStatus.ABSENT,
                activeBg = palette.absentColor,
                activeText = Color.White,
                inactiveText = palette.absentColor,
                onClick = { onSelectStatus(AttendanceStatus.ABSENT) },
                testTag = "mark_absent_${worker.workerId}"
            )
        }
    }
}

@Composable
private fun SegmentedMarkPill(
    label: String,
    isSelected: Boolean,
    activeBg: Color,
    activeText: Color,
    inactiveText: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) activeBg else Color.Transparent,
        animationSpec = tween(180),
        label = "MarkPillBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (isSelected) activeText else inactiveText,
        animationSpec = tween(180),
        label = "MarkPillFg"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(width = 40.dp, height = 38.dp)
            .iosPressScale(interactionSource = interactionSource, scaleDown = 0.88f)
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fgColor
        )
    }
}
