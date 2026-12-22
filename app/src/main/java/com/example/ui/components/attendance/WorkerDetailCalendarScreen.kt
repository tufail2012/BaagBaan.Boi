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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdvancePayment
import com.example.data.AttendanceStatus
import com.example.data.Worker
import com.example.ui.AttendanceViewModel
import com.example.ui.components.CountUpText
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.PremiumGlassAmbientBackdrop
import com.example.ui.components.ThemedIcon
import com.example.ui.components.TopHeaderScrollScrim
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun WorkerDetailCalendarScreen(
    viewModel: AttendanceViewModel,
    worker: Worker,
    onNavigateBack: () -> Unit
) {
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsState()
    val monthRecords by viewModel.attendanceForSelectedMonth.collectAsState()
    val advancePayments by viewModel.selectedWorkerAdvancePayments.collectAsState()
    val todayDate = viewModel.getTodayString()
    val isCurrentMonth = selectedMonthYear == viewModel.getCurrentMonthString()

    val palette = rememberAttendancePalette()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    var selectedMarkMode by remember { mutableStateOf(AttendanceStatus.PRESENT) }
    var showDigitalReceipt by remember { mutableStateOf(false) }
    var showRecordAdvanceDialog by remember { mutableStateOf(false) }
    var showEditRateDialog by remember { mutableStateOf(false) }
    var advanceToDelete by remember { mutableStateOf<AdvancePayment?>(null) }

    val workerMonthRecords = remember(monthRecords, worker.workerId) {
        monthRecords.filter { it.workerId == worker.workerId }
    }
    val recordsByDate = remember(workerMonthRecords) {
        workerMonthRecords.associateBy { it.date }
    }

    val monthDisplayName = remember(selectedMonthYear) { formatMonthDisplay(selectedMonthYear) }
    val calendarDays = remember(selectedMonthYear) { getCalendarDaysForMonth(selectedMonthYear) }
    val calendarWeeks = remember(calendarDays) { calendarDays.chunked(7) }

    val presentDays = workerMonthRecords.count { it.status == AttendanceStatus.PRESENT }
    val halfDays = workerMonthRecords.count { it.status == AttendanceStatus.HALF_DAY }
    val absentDays = workerMonthRecords.count { it.status == AttendanceStatus.ABSENT }
    val effectiveDays = effectiveWorkedDays(presentDays, halfDays)
    val totalEarnings = effectiveDays * worker.dailyRate
    val advancePaid = worker.advancePaid
    val remainingBalance = (totalEarnings - advancePaid).coerceAtLeast(0.0)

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
    val headerScrollOffset by remember {
        derivedStateOf {
            if (scrollState.canScrollBackward) scrollState.value.toFloat() else 0f
        }
    }

    val sendWhatsAppSummary = {
        val msg = "Hello ${worker.name}, here is your $monthDisplayName payroll summary:\n" +
            "• Present: $presentDays days\n" +
            "• Half-Day: $halfDays days\n" +
            "• Absent: $absentDays days\n" +
            "• Effective Worked: ${formatEffectiveDays(effectiveDays)} days @ ${formatRupees(worker.dailyRate)}/day\n" +
            "• Total Earned: ${formatRupees(totalEarnings)}\n" +
            "• Advances Paid: ${formatRupees(advancePaid)}\n" +
            "• Net Payable Due: ${formatRupees(remainingBalance)}"
        openWorkerWhatsApp(context, worker.phoneNumber, msg)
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberScrollUnderHeaderTopPadding() + 8.dp,
                        bottom = 36.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // 1. Redesigned Payroll Summary Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .attendanceCardSurface(
                        backdrop = screenBackdrop,
                        cornerRadius = 22.dp,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    .padding(16.dp)
                    .testTag("worker_payroll_summary_card"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = screenBackdrop,
                                size = 40.dp,
                                accentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Payroll Summary",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$monthDisplayName • ${if (worker.dailyRate > 0) "${formatRupees(worker.dailyRate)}/day" else "Rate not set"}",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3-Metric Row: Days Worked | Total Earned | Advance Paid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PayrollMetricTile(
                        label = "Days Worked",
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = formatEffectiveDays(effectiveDays),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.presentColor
                        )
                        Text(
                            text = "${presentDays}P • ${halfDays}H",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    PayrollMetricTile(
                        label = "Total Earned",
                        modifier = Modifier.weight(1f)
                    ) {
                        CountUpText(
                            targetValue = totalEarnings,
                            formatter = { formatRupees(it) },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (worker.dailyRate > 0) "${formatEffectiveDays(effectiveDays)} × ${formatRupees(worker.dailyRate)}" else "Set rate",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    PayrollMetricTile(
                        label = "Advance Paid",
                        modifier = Modifier.weight(1f)
                    ) {
                        CountUpText(
                            targetValue = advancePaid,
                            formatter = { formatRupees(it) },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.halfDayColor
                        )
                        Text(
                            text = "${advancePayments.size} entries",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Prominent Net Payable Balance Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (remainingBalance > 0.0) {
                                MaterialTheme.colorScheme.primaryContainer.copy(
                                    alpha = if (palette.isDarkOrAmoled) 0.50f else 0.72f
                                )
                            } else {
                                palette.presentContainer
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Net Payable Balance",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (remainingBalance > 0.0) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                palette.presentColor
                            }
                        )
                        Text(
                            text = if (remainingBalance > 0.0) "Earnings minus advances" else "All dues settled",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CountUpText(
                        targetValue = remainingBalance,
                        formatter = { formatRupees(it) },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (remainingBalance > 0.0) MaterialTheme.colorScheme.primary else palette.presentColor
                    )
                }

                // Clean Action Row: Record Advance | Edit Rate | Receipt
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(46.dp)
                            .attendanceButtonSurface(
                                backdrop = screenBackdrop,
                                shape = RoundedCornerShape(percent = 50),
                                isPrimary = true,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable { showRecordAdvanceDialog = true }
                            .padding(horizontal = 10.dp)
                            .testTag("open_record_advance_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Advance",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .attendanceButtonSurface(
                                backdrop = screenBackdrop,
                                shape = RoundedCornerShape(percent = 50),
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable { showEditRateDialog = true }
                            .padding(horizontal = 10.dp)
                            .testTag("edit_rate_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Edit Rate",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .attendanceButtonSurface(
                                backdrop = screenBackdrop,
                                shape = RoundedCornerShape(percent = 50),
                                accentColor = MaterialTheme.colorScheme.tertiary
                            )
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable { showDigitalReceipt = true }
                            .padding(horizontal = 10.dp)
                            .testTag("digital_receipt_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Receipt",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 2. Interactive Monthly Calendar Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .attendanceCardSurface(
                        backdrop = screenBackdrop,
                        cornerRadius = 22.dp,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Month Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.setSelectedMonthYear(attendancePreviousMonth(selectedMonthYear)) }
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous Month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = monthDisplayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        if (!isCurrentMonth) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .attendanceButtonSurface(
                                        backdrop = screenBackdrop,
                                        shape = RoundedCornerShape(percent = 50),
                                        isSelected = true,
                                        accentColor = MaterialTheme.colorScheme.primary
                                    )
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable { viewModel.jumpToToday() }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.Today,
                                        contentDescription = "Jump to Today",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Today",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.setSelectedMonthYear(attendanceNextMonth(selectedMonthYear)) }
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Next Month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 3 Selectable Brush Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalendarBrushChip(
                        label = "Present",
                        count = presentDays,
                        icon = Icons.Rounded.TaskAlt,
                        isSelected = selectedMarkMode == AttendanceStatus.PRESENT,
                        fg = palette.presentColor,
                        backdrop = screenBackdrop,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMarkMode = AttendanceStatus.PRESENT
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("indicator_days_present")
                    )
                    CalendarBrushChip(
                        label = "Half-Day",
                        count = halfDays,
                        icon = Icons.Rounded.Timelapse,
                        isSelected = selectedMarkMode == AttendanceStatus.HALF_DAY,
                        fg = palette.halfDayColor,
                        backdrop = screenBackdrop,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMarkMode = AttendanceStatus.HALF_DAY
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("indicator_days_half_day")
                    )
                    CalendarBrushChip(
                        label = "Absent",
                        count = absentDays,
                        icon = Icons.Rounded.Cancel,
                        isSelected = selectedMarkMode == AttendanceStatus.ABSENT,
                        fg = palette.absentColor,
                        backdrop = screenBackdrop,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMarkMode = AttendanceStatus.ABSENT
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("indicator_days_absent")
                    )
                }

                Text(
                    text = "Tap any past or today date to apply ${
                        when (selectedMarkMode) {
                            AttendanceStatus.PRESENT -> "Present"
                            AttendanceStatus.HALF_DAY -> "Half-Day"
                            AttendanceStatus.ABSENT -> "Absent"
                        }
                    } • Tap again to clear",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Days of week header
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { dayLabel ->
                        Text(
                            text = dayLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Dynamic week rows (never clips 6-week months!)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    calendarWeeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (i in 0 until 7) {
                                val calDay = week.getOrNull(i)
                                if (calDay?.dateStr == null) {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                } else {
                                    val dateStr = calDay.dateStr
                                    val status = recordsByDate[dateStr]?.status
                                    val isToday = dateStr == todayDate
                                    val isFuture = dateStr > todayDate

                                    val cellBg = when (status) {
                                        AttendanceStatus.PRESENT -> palette.presentContainer
                                        AttendanceStatus.HALF_DAY -> palette.halfDayContainer
                                        AttendanceStatus.ABSENT -> palette.absentContainer
                                        null -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                            alpha = if (isFuture) 0.25f else 0.45f
                                        )
                                    }
                                    val cellFg = when (status) {
                                        AttendanceStatus.PRESENT -> palette.presentColor
                                        AttendanceStatus.HALF_DAY -> palette.halfDayColor
                                        AttendanceStatus.ABSENT -> palette.absentColor
                                        null -> if (isFuture) {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    }
                                    val cellBorder = when {
                                        isToday -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                        status == AttendanceStatus.PRESENT -> BorderStroke(1.dp, palette.presentBorder)
                                        status == AttendanceStatus.HALF_DAY -> BorderStroke(1.dp, palette.halfDayBorder)
                                        status == AttendanceStatus.ABSENT -> BorderStroke(1.dp, palette.absentBorder)
                                        else -> null
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(enabled = !isFuture) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (status == selectedMarkMode) {
                                                    viewModel.deleteAttendanceRecord(worker.workerId, dateStr)
                                                } else {
                                                    viewModel.setAttendanceStatus(worker.workerId, dateStr, selectedMarkMode)
                                                }
                                            },
                                        color = cellBg,
                                        shape = RoundedCornerShape(12.dp),
                                        border = cellBorder
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "${calDay.dayOfMonth}",
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isToday || status != null) FontWeight.ExtraBold else FontWeight.Medium,
                                                color = cellFg
                                            )
                                            if (status != null) {
                                                Text(
                                                    text = when (status) {
                                                        AttendanceStatus.PRESENT -> "P"
                                                        AttendanceStatus.HALF_DAY -> "½"
                                                        AttendanceStatus.ABSENT -> "A"
                                                    },
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = cellFg,
                                                    lineHeight = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Legend
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AttendanceLegendDot("Present", palette.presentColor)
                    AttendanceLegendDot("Half-Day", palette.halfDayColor)
                    AttendanceLegendDot("Absent", palette.absentColor)
                    AttendanceLegendDot("Today", MaterialTheme.colorScheme.primary)
                }
            }

            // 3. Advance Payment Ledger Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .attendanceCardSurface(
                        backdrop = screenBackdrop,
                        cornerRadius = 22.dp,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Advance Payment Ledger",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${advancePayments.size} recorded installments • Total ${formatRupees(advancePaid)}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .attendanceButtonSurface(
                                backdrop = screenBackdrop,
                                shape = RoundedCornerShape(percent = 50),
                                isSelected = true,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable { showRecordAdvanceDialog = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Add",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (advancePayments.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.35f))
                            .padding(vertical = 22.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "No advance payments yet",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tap + Add to log an installment or cash advance.",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        advancePayments.forEach { payment ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                            alpha = if (palette.isDarkOrAmoled) 0.42f else 0.58f
                                        )
                                    )
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.CalendarMonth,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = payment.date,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    if (payment.note.isNotBlank()) {
                                        Text(
                                            text = payment.note,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = formatRupees(payment.amount),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.halfDayColor
                                    )
                                    IconButton(
                                        onClick = { advanceToDelete = payment },
                                        modifier = Modifier.testTag("delete_advance_${payment.paymentId}")
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete Advance",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(19.dp)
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

        // Floating Pill Header Overlay
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            TopHeaderScrollScrim(
                isScrolling = scrollState.canScrollBackward,
                scrollOffset = headerScrollOffset,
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
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("worker_detail_back_button")
                    ) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = headerBackdrop,
                                size = 34.dp
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = worker.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = worker.phoneNumber.ifBlank { "Attendance & Payroll" },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (worker.phoneNumber.isNotBlank()) {
                        IconButton(onClick = { openWorkerDialer(context, worker.phoneNumber) }) {
                            Box(
                                modifier = Modifier.attendanceIconCircleSurface(
                                    backdrop = headerBackdrop,
                                    size = 34.dp,
                                    accentColor = MaterialTheme.colorScheme.primary
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = "Call Worker",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                    IconButton(onClick = sendWhatsAppSummary) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = headerBackdrop,
                                size = 34.dp,
                                accentColor = palette.whatsappColor
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = "WhatsApp Summary",
                                tint = palette.whatsappColor,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    IconButton(onClick = { showDigitalReceipt = true }) {
                        Box(
                            modifier = Modifier.attendanceIconCircleSurface(
                                backdrop = headerBackdrop,
                                size = 34.dp
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = "Salary Receipt",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDigitalReceipt) {
        DigitalReceiptDialog(
            worker = worker,
            presentDays = presentDays,
            halfDayDays = halfDays,
            absentDays = absentDays,
            advancePayments = advancePayments,
            onDismiss = { showDigitalReceipt = false }
        )
    }

    if (showRecordAdvanceDialog) {
        RecordAdvanceDialog(
            workerName = worker.name,
            defaultDateStr = formatDateDdMmYyyy(todayDate),
            onDismiss = { showRecordAdvanceDialog = false },
            onConfirm = { amount, date, note ->
                viewModel.recordAdvancePayment(worker, amount, date, note)
                showRecordAdvanceDialog = false
            }
        )
    }

    if (showEditRateDialog) {
        var rateInputText by remember(worker.dailyRate) {
            mutableStateOf(if (worker.dailyRate > 0) worker.dailyRate.toInt().toString() else "")
        }
        MorphAlertDialog(
            onDismissRequest = { showEditRateDialog = false },
            title = { Text("Update Daily Wage Rate", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter per-day wage rate for ${worker.name}:", fontSize = 13.sp)
                    OutlinedTextField(
                        value = rateInputText,
                        onValueChange = { rateInputText = it },
                        label = { Text("Daily Rate (₹/day)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_rate_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateWorkerRate(worker, rateInputText.toDoubleOrNull() ?: 0.0)
                        showEditRateDialog = false
                    },
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.testTag("save_rate_button")
                ) {
                    Text("Save Rate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditRateDialog = false }) { Text("Cancel") }
            }
        )
    }

    advanceToDelete?.let { payment ->
        MorphAlertDialog(
            onDismissRequest = { advanceToDelete = null },
            title = { Text("Remove Advance Entry?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Delete the advance payment of ${formatRupees(payment.amount)} recorded on ${payment.date}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAdvancePayment(worker, payment)
                        advanceToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { advanceToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PayrollMetricTile(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        content()
    }
}

@Composable
private fun CalendarBrushChip(
    label: String,
    count: Int,
    icon: ImageVector,
    isSelected: Boolean,
    fg: Color,
    backdrop: LayerBackdrop?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .attendanceButtonSurface(
                backdrop = backdrop,
                shape = RoundedCornerShape(14.dp),
                isSelected = isSelected,
                accentColor = fg
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ThemedIcon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "$count",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = fg
                )
            }
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AttendanceLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RecordAdvanceDialog(
    workerName: String,
    defaultDateStr: String,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, date: String, note: String) -> Unit
) {
    val context = LocalContext.current
    var dateText by remember { mutableStateOf(defaultDateStr) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun openDatePicker() {
        val cal = Calendar.getInstance()
        try {
            if (dateText.contains("/")) {
                val parts = dateText.split("/")
                if (parts.size == 3) {
                    cal.set(Calendar.DAY_OF_MONTH, parts[0].toInt())
                    cal.set(Calendar.MONTH, parts[1].toInt() - 1)
                    cal.set(Calendar.YEAR, parts[2].toInt())
                }
            }
        } catch (_: Exception) {}
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dateText = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Advance", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Log an advance or installment paid to $workerName.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date (DD/MM/YYYY)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = {
                        IconButton(onClick = { openDatePicker() }) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Pick date",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_advance_date_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹) *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_advance_input")
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("e.g. Cash paid at orchard") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_advance_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0 && dateText.isNotBlank() && !isSaving) {
                        isSaving = true
                        coroutineScope.launch {
                            try {
                                onConfirm(amount, dateText.trim(), noteText.trim())
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                },
                enabled = !isSaving && (amountText.toDoubleOrNull() ?: 0.0) > 0,
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("add_advance_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Advance")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private data class CalendarDay(
    val dayOfMonth: Int,
    val dateStr: String?
)

private fun getCalendarDaysForMonth(yearMonthStr: String): List<CalendarDay> {
    val list = mutableListOf<CalendarDay>()
    try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val parts = yearMonthStr.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt() - 1
        cal.set(year, month, 1)

        // Monday = 0 .. Sunday = 6
        var firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 2
        if (firstDayOfWeek < 0) firstDayOfWeek += 7
        repeat(firstDayOfWeek) { list.add(CalendarDay(0, null)) }

        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..maxDays) {
            cal.set(year, month, day)
            list.add(CalendarDay(day, sdf.format(cal.time)))
        }
    } catch (_: Exception) {}
    return list
}
