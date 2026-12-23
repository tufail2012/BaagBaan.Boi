package com.example.ui.components.attendance

import android.app.DatePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceStatus
import com.example.data.Worker
import com.example.ui.AttendanceViewModel
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.MorphPopupMenu
import com.example.ui.components.morphMenuTriggerRecoil
import com.example.ui.components.rememberMorphTriggerRecoilController
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.ThemedIcon
import com.example.ui.components.TopHeaderScrollScrim
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.example.util.rememberScrollHapticFeedback
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class DailyFilter {
    ALL, PRESENT, HALF_DAY, ABSENT, UNMARKED
}

@Composable
fun DailyMarkingScreen(
    viewModel: AttendanceViewModel,
    onNavigateBack: () -> Unit
) {
    val activeWorkers by viewModel.activeWorkers.collectAsState()
    val selectedDate by viewModel.selectedDailyDate.collectAsState()
    val dateRecords by viewModel.attendanceForSelectedDate.collectAsState()
    val todayDate = viewModel.getTodayString()
    val isToday = selectedDate == todayDate

    val palette = rememberAttendancePalette()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    listState.rememberScrollHapticFeedback()

    var showOverflowMenu by remember { mutableStateOf(false) }
    var overflowAnchor by remember { mutableStateOf(Rect.Zero) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf(DailyFilter.ALL) }

    val formattedDisplayDate = remember(selectedDate) { formatFullDateDisplay(selectedDate) }
    val recordsByWorker = remember(dateRecords) { dateRecords.associateBy { it.workerId } }

    val presentCount = activeWorkers.count { recordsByWorker[it.workerId]?.status == AttendanceStatus.PRESENT }
    val halfDayCount = activeWorkers.count { recordsByWorker[it.workerId]?.status == AttendanceStatus.HALF_DAY }
    val absentCount = activeWorkers.count { recordsByWorker[it.workerId]?.status == AttendanceStatus.ABSENT }
    val unmarkedCount = (activeWorkers.size - (presentCount + halfDayCount + absentCount)).coerceAtLeast(0)

    val filteredWorkers = remember(activeWorkers, recordsByWorker, activeFilter) {
        when (activeFilter) {
            DailyFilter.ALL -> activeWorkers
            DailyFilter.PRESENT -> activeWorkers.filter { recordsByWorker[it.workerId]?.status == AttendanceStatus.PRESENT }
            DailyFilter.HALF_DAY -> activeWorkers.filter { recordsByWorker[it.workerId]?.status == AttendanceStatus.HALF_DAY }
            DailyFilter.ABSENT -> activeWorkers.filter { recordsByWorker[it.workerId]?.status == AttendanceStatus.ABSENT }
            DailyFilter.UNMARKED -> activeWorkers.filter { recordsByWorker[it.workerId]?.status == null }
        }
    }

    val hazeState = remember { HazeState() }
    val windowBackground = MaterialTheme.colorScheme.surface
    val paintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(windowBackground) {
            {
                drawRect(windowBackground)
                drawContent()
            }
        }
    val screenBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val isHeaderScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }

    fun openDatePicker() {
        val cal = Calendar.getInstance()
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(selectedDate)
            if (parsed != null) cal.time = parsed
        } catch (_: Exception) {}
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val dateStr = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                viewModel.setSelectedDailyDate(dateStr)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Single non-cyclic hazeSource + headerBackdrop wrapping BOTH wallpaper backdrop and scrollable content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Dedicated non-cyclic ambient backdrop for in-page cards, buttons, and chips
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(screenBackdrop)
            ) {
                PremiumGlassAmbientBackdrop(
                    accentColor = MaterialTheme.colorScheme.primary,
                    isDark = palette.isDark,
                    isAmoled = palette.isAmoled
                )
            }

            // Scrollable edge-to-edge list
            LazyColumn(
                state = listState,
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
            // Interactive Date Navigator Card
            item(key = "date_navigator") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .attendanceCardSurface(
                            backdrop = screenBackdrop,
                            cornerRadius = 22.dp,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { viewModel.setSelectedDailyDate(attendancePreviousDay(selectedDate)) }
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Previous Day",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { openDatePicker() }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("daily_date_picker_trigger")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Pick Date",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formattedDisplayDate,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val isNextDisabled = selectedDate >= todayDate
                        IconButton(
                            onClick = {
                                if (!isNextDisabled) {
                                    viewModel.setSelectedDailyDate(attendanceNextDay(selectedDate))
                                }
                            },
                            enabled = !isNextDisabled
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Next Day",
                                tint = if (isNextDisabled) {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (!isToday) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(36.dp)
                                    .attendanceButtonSurface(
                                        backdrop = screenBackdrop,
                                        shape = RoundedCornerShape(percent = 50),
                                        isSelected = true,
                                        accentColor = MaterialTheme.colorScheme.primary
                                    )
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable { viewModel.setSelectedDailyDate(todayDate) }
                                    .padding(horizontal = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.Today,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Jump to Today",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4-Column Compact Live Status Counter Row (tappable to filter)
            item(key = "status_counters") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyCounterTile(
                        count = presentCount,
                        label = "Present",
                        isSelected = activeFilter == DailyFilter.PRESENT,
                        fg = palette.presentColor,
                        accentColor = palette.presentColor,
                        backdrop = screenBackdrop,
                        onClick = {
                            activeFilter = if (activeFilter == DailyFilter.PRESENT) DailyFilter.ALL else DailyFilter.PRESENT
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DailyCounterTile(
                        count = halfDayCount,
                        label = "Half-Day",
                        isSelected = activeFilter == DailyFilter.HALF_DAY,
                        fg = palette.halfDayColor,
                        accentColor = palette.halfDayColor,
                        backdrop = screenBackdrop,
                        onClick = {
                            activeFilter = if (activeFilter == DailyFilter.HALF_DAY) DailyFilter.ALL else DailyFilter.HALF_DAY
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DailyCounterTile(
                        count = absentCount,
                        label = "Absent",
                        isSelected = activeFilter == DailyFilter.ABSENT,
                        fg = palette.absentColor,
                        accentColor = palette.absentColor,
                        backdrop = screenBackdrop,
                        onClick = {
                            activeFilter = if (activeFilter == DailyFilter.ABSENT) DailyFilter.ALL else DailyFilter.ABSENT
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DailyCounterTile(
                        count = unmarkedCount,
                        label = "Unmarked",
                        isSelected = activeFilter == DailyFilter.UNMARKED,
                        fg = palette.unmarkedColor,
                        accentColor = null,
                        backdrop = screenBackdrop,
                        onClick = {
                            activeFilter = if (activeFilter == DailyFilter.UNMARKED) DailyFilter.ALL else DailyFilter.UNMARKED
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (activeWorkers.isEmpty()) {
                item(key = "no_workers") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .attendanceCardSurface(
                                backdrop = screenBackdrop,
                                cornerRadius = 22.dp,
                                accentColor = MaterialTheme.colorScheme.primary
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
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No Active Workers",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Add workers from the Attendance home screen first to begin daily roll-call.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (filteredWorkers.isEmpty()) {
                item(key = "empty_filter") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .attendanceCardSurface(
                                backdrop = screenBackdrop,
                                cornerRadius = 22.dp,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No workers in this status",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(onClick = { activeFilter = DailyFilter.ALL }) {
                                Text("Show All Workers", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredWorkers, key = { it.workerId }) { worker ->
                    val status = recordsByWorker[worker.workerId]?.status
                    WorkerDailyMarkingRow(
                        worker = worker,
                        status = status,
                        palette = palette,
                        backdrop = screenBackdrop,
                        onSetStatus = { newStatus ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setAttendanceStatus(worker.workerId, selectedDate, newStatus)
                        },
                        onClearStatus = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.deleteAttendanceRecord(worker.workerId, selectedDate)
                        }
                    )
                }
            }
        }
        }

        // Floating Pill Header Overlay with Scroll Scrim
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            TopHeaderScrollScrim(
                isScrolling = isHeaderScrolled,
                scrollOffset = 0f,
                hazeState = hazeState,
                isDark = palette.isDark,
                isAmoled = palette.isAmoled
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .attendanceHeaderPillSurface(
                        backdrop = headerBackdrop,
                        shape = RoundedCornerShape(percent = 50),
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("daily_marking_back_button")
                    ) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = headerBackdrop,
                                size = 36.dp
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Roll-Call",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isToday) "Today • $formattedDisplayDate" else formattedDisplayDate,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (activeWorkers.isNotEmpty()) {
                    val overflowRecoil = rememberMorphTriggerRecoilController()
                    Box(
                        modifier = Modifier.onGloballyPositioned { overflowAnchor = it.boundsInWindow() }
                    ) {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier
                                .morphMenuTriggerRecoil(controller = overflowRecoil)
                                .testTag("daily_roll_call_menu_button")
                        ) {
                            Box(
                                modifier = Modifier.attendanceIconCircleSurface(
                                    backdrop = headerBackdrop,
                                    size = 36.dp
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Roll-Call Actions",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        MorphPopupMenu(
                            expanded = showOverflowMenu,
                            anchorBounds = overflowAnchor,
                            onDismissRequest = { showOverflowMenu = false },
                            triggerRecoil = overflowRecoil
                        ) {
                            DropdownMenuItem(
                                text = { Text("Mark All Present", fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        tint = palette.presentColor
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.markAllPresent(selectedDate, activeWorkers)
                                },
                                modifier = Modifier.testTag("mark_all_present_button")
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Clear Day",
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    showClearConfirm = true
                                },
                                modifier = Modifier.testTag("clear_day_menu_item")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Attendance?", fontWeight = FontWeight.Bold) },
            text = {
                Text("This will remove all attendance marks for $formattedDisplayDate so you can start fresh.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        viewModel.clearAllForDate(selectedDate, activeWorkers)
                    }
                ) {
                    Text("Clear Day", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DailyCounterTile(
    count: Int,
    label: String,
    isSelected: Boolean,
    fg: Color,
    accentColor: Color?,
    backdrop: LayerBackdrop?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .attendanceButtonSurface(
                backdrop = backdrop,
                shape = RoundedCornerShape(16.dp),
                isSelected = isSelected,
                accentColor = accentColor
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag("daily_counter_${label.lowercase().replace("-", "_")}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$count",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fg
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WorkerDailyMarkingRow(
    worker: Worker,
    status: AttendanceStatus?,
    palette: AttendancePalette,
    backdrop: LayerBackdrop?,
    onSetStatus: (AttendanceStatus) -> Unit,
    onClearStatus: () -> Unit
) {
    val statusColor by animateColorAsState(
        targetValue = when (status) {
            AttendanceStatus.PRESENT -> palette.presentColor
            AttendanceStatus.HALF_DAY -> palette.halfDayColor
            AttendanceStatus.ABSENT -> palette.absentColor
            null -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "WorkerDailyStatusColor"
    )
    val statusText = when (status) {
        AttendanceStatus.PRESENT -> "Present"
        AttendanceStatus.HALF_DAY -> "Half-Day (0.5)"
        AttendanceStatus.ABSENT -> "Absent"
        null -> "Unmarked"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .attendanceCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                accentColor = MaterialTheme.colorScheme.primary
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Avatar + Name + Rate/Status
        Box(modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                statusColor.copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = workerInitials(worker.name),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (status != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = worker.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (worker.dailyRate > 0) {
                    Text(
                        text = "${formatRupees(worker.dailyRate)}/d",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "•",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    fontWeight = if (status != null) FontWeight.Bold else FontWeight.Normal,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Compact 3-Segment Pill Toggle: P | ½ | A
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                        alpha = if (palette.isDarkOrAmoled) 0.55f else 0.72f
                    )
                )
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MarkingSegmentButton(
                label = "P",
                contentDescription = "Mark Present",
                isActive = status == AttendanceStatus.PRESENT,
                activeColor = palette.presentColor,
                activeContentColor = if (palette.isDarkOrAmoled) Color(0xFF052E16) else Color.White,
                onClick = {
                    if (status == AttendanceStatus.PRESENT) onClearStatus() else onSetStatus(AttendanceStatus.PRESENT)
                },
                testTag = "mark_present_${worker.workerId}"
            )
            MarkingSegmentButton(
                label = "½",
                contentDescription = "Mark Half-Day",
                isActive = status == AttendanceStatus.HALF_DAY,
                activeColor = palette.halfDayColor,
                activeContentColor = if (palette.isDarkOrAmoled) Color(0xFF2B1800) else Color.White,
                onClick = {
                    if (status == AttendanceStatus.HALF_DAY) onClearStatus() else onSetStatus(AttendanceStatus.HALF_DAY)
                },
                testTag = "mark_half_day_${worker.workerId}"
            )
            MarkingSegmentButton(
                label = "A",
                contentDescription = "Mark Absent",
                isActive = status == AttendanceStatus.ABSENT,
                activeColor = palette.absentColor,
                activeContentColor = MaterialTheme.colorScheme.onError,
                onClick = {
                    if (status == AttendanceStatus.ABSENT) onClearStatus() else onSetStatus(AttendanceStatus.ABSENT)
                },
                testTag = "mark_absent_${worker.workerId}"
            )
        }
    }
}

@Composable
private fun MarkingSegmentButton(
    label: String,
    contentDescription: String,
    isActive: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val bg by animateColorAsState(
        targetValue = if (isActive) activeColor else Color.Transparent,
        animationSpec = tween(180),
        label = "SegmentBg"
    )
    val fg by animateColorAsState(
        targetValue = if (isActive) activeContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "SegmentFg"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(width = 40.dp, height = 36.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = if (label == "½") 14.sp else 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg
        )
    }
}
