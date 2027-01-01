package com.example.ui.components.attendance

import android.app.DatePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdvancePayment
import com.example.data.AttendanceStatus
import com.example.data.BusinessInfoRepository
import com.example.data.Worker
import com.example.ui.AttendanceViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.components.CountUpText
import com.example.ui.components.GlassSlideToConfirm
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.MorphAlertDialog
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
import java.util.Locale

private enum class CalendarBrushMode(val shortLabel: String, val label: String) {
    PRESENT("P", "Present"),
    HALF_DAY("H", "Half"),
    ABSENT("A", "Absent"),
    CLEAR("✕", "Clear")
}

@Composable
fun WorkerDetailCalendarScreen(
    viewModel: AttendanceViewModel,
    worker: Worker,
    onNavigateBack: () -> Unit
) {
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsState()
    val monthRecords by viewModel.attendanceForSelectedMonth.collectAsState()
    val advancePayments by viewModel.selectedWorkerAdvancePayments.collectAsState()
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()
    val todayDate = viewModel.getTodayString()
    val isCurrentMonth = selectedMonthYear == viewModel.getCurrentMonthString()

    val palette = rememberAttendancePalette()
    val isDark = palette.isDark
    val isAmoled = palette.isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val accentColor = MaterialTheme.colorScheme.primary
    val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background

    val context = LocalContext.current
    val haptics = rememberHaptics()
    val completionBurst = com.example.ui.components.LocalCompletionBurstController.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    listState.rememberScrollHapticFeedback()

    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }

    var showDigitalReceipt by remember { mutableStateOf(false) }
    var showRecordAdvanceDialog by remember { mutableStateOf(false) }
    var showEditRateDialog by remember { mutableStateOf(false) }
    var showSettleSalaryDialog by remember { mutableStateOf(false) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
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
    var selectedBrushMode by remember { mutableStateOf(CalendarBrushMode.PRESENT) }

    val breakdown by produceState(
        initialValue = remember(worker.workerId, selectedMonthYear) {
            computeWorkerPayrollBreakdown(
                worker = worker,
                workerMonthRecords = emptyList(),
                allWorkerAdvances = emptyList(),
                yearMonth = selectedMonthYear
            )
        },
        keys = arrayOf(worker, workerMonthRecords, advancePayments, selectedMonthYear)
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            computeWorkerPayrollBreakdown(
                worker = worker,
                workerMonthRecords = workerMonthRecords,
                allWorkerAdvances = advancePayments,
                yearMonth = selectedMonthYear
            )
        }
    }
    val presentDays = breakdown.presentCount
    val halfDays = breakdown.halfDayCount
    val absentDays = breakdown.absentCount
    val effectiveDays = breakdown.effectiveDays
    val totalEarnings = breakdown.grossEarnings
    val advancePaid = breakdown.advancesTaken
    val remainingBalance = breakdown.netPayable
    val isOverAdvanced = breakdown.isOverAdvanced
    val overAdvancedAmount = breakdown.overAdvancedAmount
    val isSalarySettled = breakdown.netPayable in -0.01..0.01 && breakdown.grossEarnings > 0.0
    val advanceRatio = if (totalEarnings > 0.0) {
        (advancePaid / totalEarnings).toFloat().coerceIn(0f, 1f)
    } else if (advancePaid > 0.0) {
        1f
    } else 0f
    val animatedAdvanceRatio by animateFloatAsState(
        targetValue = advanceRatio,
        animationSpec = tween(420),
        label = "WorkerAdvanceRatio"
    )

    val hazeState = remember { HazeState() }
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val sendWhatsAppSlip = {
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
        val msg = buildWorkerWhatsAppSlipText(
            businessInfo = businessInfo,
            worker = worker,
            monthDisplayName = monthDisplayName,
            presentDays = presentDays,
            halfDays = halfDays,
            absentDays = absentDays,
            effectiveDays = effectiveDays,
            totalEarnings = totalEarnings,
            advancePaid = advancePaid,
            remainingBalance = remainingBalance
        )
        openWorkerWhatsApp(context, worker.phoneNumber, msg)
    }

    val exportPayslipPdf = {
        if (!isGeneratingPdf) {
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            isGeneratingPdf = true
            scope.launch {
                try {
                    val ok = generateAndShareWorkerPayslipPdf(
                        context = context,
                        businessInfo = businessInfo,
                        worker = worker,
                        monthDisplayName = monthDisplayName,
                        yearMonth = selectedMonthYear,
                        monthRecords = workerMonthRecords,
                        advancePayments = advancePayments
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

    val workerWallpaperActive = com.example.ui.components.isWallpaperActiveFor(
        screen = com.example.ui.theme.WallpaperScreen.ATTENDANCE,
        isDark = isDark,
        isAmoled = isAmoled
    )
    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) hazeState else null)
    ) {
    Box(modifier = Modifier.fillMaxSize().background(if (workerWallpaperActive) Color.Transparent else canvasBg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (workerWallpaperActive) Color.Transparent else canvasBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (workerWallpaperActive) Color.Transparent else canvasBg)
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = hazeState, zIndex = 0f)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (workerWallpaperActive) {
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
                        .iosElasticOverscroll(allowTopPull = false)
                        .imePadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = 48.dp + navBarBottom
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "large_title", contentType = "large_title") {
                        IosLargeTitleBlock(
                            title = worker.name,
                            subtitle = worker.phoneNumber.ifBlank { "Workforce Payroll & Calendar" },
                            isCollapsed = isLargeTitleCollapsed
                        )
                    }

                    // 1. Sleek 26.dp Worker Payroll Hero Card
                    item(key = "worker_hero_card", contentType = "worker_hero_card") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .attendanceWalletCardSurface(
                                                                        cornerRadius = 26.dp,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    tintAccent = accentColor,
                                    elevateSpecular = true
                                )
                                .padding(18.dp)
                                .testTag("worker_payroll_summary_card"),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val headlineColor = when {
                                isOverAdvanced -> palette.halfDayColor
                                remainingBalance > 0.0 -> accentColor
                                else -> palette.presentColor
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (isOverAdvanced) "OVER-ADVANCED BALANCE" else "NET PAYABLE BALANCE",
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.6.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOverAdvanced) palette.halfDayColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    CountUpText(
                                        targetValue = if (isOverAdvanced) overAdvancedAmount else remainingBalance,
                                        formatter = { formatRupees(it) },
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = headlineColor
                                    )
                                    Text(
                                        text = when {
                                            isOverAdvanced -> "Over-Advanced ${formatRupees(overAdvancedAmount)} for $monthDisplayName"
                                            remainingBalance > 0.0 -> "$monthDisplayName • Earnings minus advances"
                                            else -> "All dues settled for $monthDisplayName"
                                        },
                                        fontSize = 11.5.sp,
                                        color = if (isOverAdvanced) palette.halfDayColor.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(percent = 50))
                                            .clickable {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                showEditRateDialog = true
                                            }
                                            .testTag("edit_rate_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit daily rate",
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (worker.dailyRate > 0) "${formatRupees(worker.dailyRate)}/d" else "Set Rate",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                style = TextStyle(fontFeatureSettings = "tnum")
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = palette.halfDayContainer,
                                        border = BorderStroke(0.75.dp, palette.halfDayBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(percent = 50))
                                            .clickable {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                showRecordAdvanceDialog = true
                                            }
                                            .testTag("quick_add_advance_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "+₹ Advance",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = palette.halfDayColor
                                            )
                                        }
                                    }
                                }
                            }

                            // Crisp 3-Line Payroll Breakdown Box (Gross - Advances = Net Payable / Over-Advanced)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                            alpha = if (palette.isDarkOrAmoled) 0.42f else 0.64f
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "1. Gross Earned (${presentDays}P + ${halfDays}H)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatRupees(totalEarnings),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "2. Less: Advances Taken",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "-${formatRupees(advancePaid)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.halfDayColor,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(0.75.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isOverAdvanced) "3. Over-Advanced" else "3. Net Payable",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isOverAdvanced) palette.halfDayColor else palette.presentColor
                                    )
                                    Text(
                                        text = formatRupees(if (isOverAdvanced) overAdvancedAmount else remainingBalance),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isOverAdvanced) palette.halfDayColor else palette.presentColor,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }

                            // Earned vs Advances Progress Ratio Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.presentContainer)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = animatedAdvanceRatio)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(palette.halfDayColor)
                                )
                            }

                            // Month Attendance Summary Pill Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                            alpha = if (palette.isDarkOrAmoled) 0.34f else 0.52f
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Present: $presentDays  |  Half: $halfDays  |  Absent: $absentDays",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                                Text(
                                    text = "${formatEffectiveDays(effectiveDays)}d",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.presentColor,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                            // 1-Tap Settle Salary Action or Compact Emerald Settled Pill
                            if (breakdown.netPayable > 0.01) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = palette.presentColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            showSettleSalaryDialog = true
                                        }
                                        .testTag("settle_salary_button")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Settle Salary • ${formatRupees(breakdown.netPayable)}",
                                            fontSize = 13.5.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            color = Color.White,
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else if (isSalarySettled) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = palette.presentContainer,
                                    border = BorderStroke(1.dp, palette.presentBorder),
                                    modifier = Modifier
                                        .align(Alignment.Start)
                                        .testTag("salary_settled_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = palette.presentColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Settled",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.presentColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. 4-Column iOS Circular Action Row
                    item(key = "circular_action_row", contentType = "circular_action_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AttendanceCircularActionButton(
                                icon = Icons.Rounded.Phone,
                                label = "Call",
                                tint = accentColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                enabled = worker.phoneNumber.isNotBlank(),
                                testTag = "worker_action_call",
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    openWorkerDialer(context, worker.phoneNumber)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            AttendanceCircularActionButton(
                                icon = Icons.Rounded.Chat,
                                label = "WhatsApp Slip",
                                tint = palette.whatsappColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                testTag = "worker_action_whatsapp",
                                onClick = sendWhatsAppSlip,
                                modifier = Modifier.weight(1f)
                            )
                            AttendanceCircularActionButton(
                                icon = Icons.Rounded.PictureAsPdf,
                                label = if (isGeneratingPdf) "Saving..." else "PDF Slip",
                                tint = palette.presentColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                isLoading = isGeneratingPdf,
                                testTag = "worker_action_pdf",
                                onClick = exportPayslipPdf,
                                modifier = Modifier.weight(1f)
                            )
                            AttendanceCircularActionButton(
                                icon = Icons.Rounded.Add,
                                label = "Add Advance",
                                tint = palette.halfDayColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                testTag = "open_record_advance_button",
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    showRecordAdvanceDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 3. Polished iOS Monthly Calendar Grid (1-Tap Status Cycling)
                    item(key = "calendar_card", contentType = "calendar_card") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .attendanceWalletCardSurface(
                                                                        cornerRadius = 24.dp,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    tintAccent = accentColor,
                                    elevateSpecular = false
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
                                    onClick = {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        viewModel.setSelectedMonthYear(attendancePreviousMonth(selectedMonthYear))
                                    },
                                    modifier = Modifier.size(48.dp)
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
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis)
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    if (!isCurrentMonth) {
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(percent = 50))
                                                .background(accentColor.copy(alpha = 0.14f))
                                                .clickable {
                                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                    viewModel.jumpToToday()
                                                }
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
                                                    tint = accentColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "Today",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accentColor
                                                )
                                            }
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        viewModel.setSelectedMonthYear(attendanceNextMonth(selectedMonthYear))
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Next Month",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            val neutralPillBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.03f)
                            val neutralPillBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)
                            val neutralPillFg = if (isDark || isAmoled) Color.White.copy(alpha = 0.80f) else Color(0xFF334155)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("calendar_brush_selector_row"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CalendarBrushMode.entries.forEach { mode ->
                                        val isActive = selectedBrushMode == mode
                                        val activeBg = when (mode) {
                                            CalendarBrushMode.PRESENT -> palette.presentContainer
                                            CalendarBrushMode.HALF_DAY -> palette.halfDayContainer
                                            CalendarBrushMode.ABSENT -> palette.absentContainer
                                            CalendarBrushMode.CLEAR -> MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                        val activeBorder = when (mode) {
                                            CalendarBrushMode.PRESENT -> palette.presentBorder
                                            CalendarBrushMode.HALF_DAY -> palette.halfDayBorder
                                            CalendarBrushMode.ABSENT -> palette.absentBorder
                                            CalendarBrushMode.CLEAR -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                        }
                                        val activeFg = when (mode) {
                                            CalendarBrushMode.PRESENT -> palette.presentColor
                                            CalendarBrushMode.HALF_DAY -> palette.halfDayColor
                                            CalendarBrushMode.ABSENT -> palette.absentColor
                                            CalendarBrushMode.CLEAR -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isActive) activeBg else neutralPillBg,
                                            animationSpec = tween(140),
                                            label = "BrushPillBg_${mode.name}"
                                        )
                                        val pillBorderColor = if (isActive) activeBorder else neutralPillBorder
                                        val pillTextColor = if (isActive) activeFg else neutralPillFg
                                        val pillLabel = if (mode == CalendarBrushMode.CLEAR) {
                                            mode.label
                                        } else {
                                            "${mode.shortLabel} · ${mode.label}"
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                    selectedBrushMode = mode
                                                }
                                                .testTag("calendar_brush_${mode.name.lowercase(Locale.ROOT)}"),
                                            shape = RoundedCornerShape(12.dp),
                                            color = pillBg,
                                            border = BorderStroke(if (isActive) 1.25.dp else 0.75.dp, pillBorderColor)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = pillLabel,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                    color = pillTextColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = when (selectedBrushMode) {
                                        CalendarBrushMode.PRESENT -> "Tap any day to mark Present (tap again to clear)"
                                        CalendarBrushMode.HALF_DAY -> "Tap any day to mark Half-Day (tap again to clear)"
                                        CalendarBrushMode.ABSENT -> "Tap any day to mark Absent (tap again to clear)"
                                        CalendarBrushMode.CLEAR -> "Tap any marked day to clear attendance"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Days of week header
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { dayLabel ->
                                    Text(
                                        text = dayLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            // Calendar Week Rows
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

                                                val targetBg = when (status) {
                                                    AttendanceStatus.PRESENT -> palette.presentContainer
                                                    AttendanceStatus.HALF_DAY -> palette.halfDayContainer
                                                    AttendanceStatus.ABSENT -> palette.absentContainer
                                                    null -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                                        alpha = if (isFuture) 0.22f else 0.44f
                                                    )
                                                }
                                                val cellBg by animateColorAsState(
                                                    targetValue = targetBg,
                                                    animationSpec = tween(180),
                                                    label = "CalendarCellBg"
                                                )
                                                val cellFg = when (status) {
                                                    AttendanceStatus.PRESENT -> palette.presentColor
                                                    AttendanceStatus.HALF_DAY -> palette.halfDayColor
                                                    AttendanceStatus.ABSENT -> palette.absentColor
                                                    null -> if (isFuture) {
                                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.30f)
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    }
                                                }
                                                val cellBorder = when {
                                                    isToday -> BorderStroke(2.dp, accentColor)
                                                    status == AttendanceStatus.PRESENT -> BorderStroke(1.dp, palette.presentBorder)
                                                    status == AttendanceStatus.HALF_DAY -> BorderStroke(1.dp, palette.halfDayBorder)
                                                    status == AttendanceStatus.ABSENT -> BorderStroke(1.dp, palette.absentBorder)
                                                    else -> null
                                                }

                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .clip(RoundedCornerShape(13.dp))
                                                        .clickable(enabled = !isFuture) {
                                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                            when (selectedBrushMode) {
                                                                CalendarBrushMode.PRESENT -> {
                                                                    if (status == AttendanceStatus.PRESENT) {
                                                                        viewModel.deleteAttendanceRecord(worker.workerId, dateStr)
                                                                    } else {
                                                                        viewModel.setAttendanceStatus(worker.workerId, dateStr, AttendanceStatus.PRESENT)
                                                                    }
                                                                }
                                                                CalendarBrushMode.HALF_DAY -> {
                                                                    if (status == AttendanceStatus.HALF_DAY) {
                                                                        viewModel.deleteAttendanceRecord(worker.workerId, dateStr)
                                                                    } else {
                                                                        viewModel.setAttendanceStatus(worker.workerId, dateStr, AttendanceStatus.HALF_DAY)
                                                                    }
                                                                }
                                                                CalendarBrushMode.ABSENT -> {
                                                                    if (status == AttendanceStatus.ABSENT) {
                                                                        viewModel.deleteAttendanceRecord(worker.workerId, dateStr)
                                                                    } else {
                                                                        viewModel.setAttendanceStatus(worker.workerId, dateStr, AttendanceStatus.ABSENT)
                                                                    }
                                                                }
                                                                CalendarBrushMode.CLEAR -> {
                                                                    if (status != null) {
                                                                        viewModel.deleteAttendanceRecord(worker.workerId, dateStr)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    color = cellBg,
                                                    shape = RoundedCornerShape(13.dp),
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
                                                            color = cellFg,
                                                            style = TextStyle(fontFeatureSettings = "tnum")
                                                        )
                                                        if (status != null) {
                                                            Text(
                                                                text = when (status) {
                                                                    AttendanceStatus.PRESENT -> "P"
                                                                    AttendanceStatus.HALF_DAY -> "H"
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

                            // Compact Legend + Digital Receipt chip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AttendanceLegendDot("P", palette.presentColor)
                                    AttendanceLegendDot("H", palette.halfDayColor)
                                    AttendanceLegendDot("A", palette.absentColor)
                                    AttendanceLegendDot("Today", accentColor)
                                }
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            showDigitalReceipt = true
                                        }
                                        .testTag("digital_receipt_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.ReceiptLong,
                                            contentDescription = "View Receipt",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Receipt",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Grouped Advances & Payments History Card
                    item(key = "advances_history_card", contentType = "advances_history_card") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .attendanceWalletCardSurface(
                                                                        cornerRadius = 24.dp,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    tintAccent = palette.halfDayColor,
                                    elevateSpecular = false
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
                                        text = "Advances & Payments History",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis)
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${advancePayments.size} installments • $monthDisplayName ${formatRupees(advancePaid)}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = palette.halfDayContainer,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            showRecordAdvanceDialog = true
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = palette.halfDayColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Add",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.halfDayColor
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
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "No advances recorded yet",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Tap Add Advance above to log an installment or cash payout.",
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
                                                        alpha = if (palette.isDarkOrAmoled) 0.40f else 0.58f
                                                    )
                                                )
                                                .padding(start = 12.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = payment.date,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    style = TextStyle(fontFeatureSettings = "tnum")
                                                )
                                                if (payment.note.isNotBlank()) {
                                                    Text(
                                                        text = payment.note,
                                                        fontSize = 11.5.sp,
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
                                                    fontSize = 14.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.halfDayColor,
                                                    style = TextStyle(fontFeatureSettings = "tnum")
                                                )
                                                IconButton(
                                                    onClick = {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        advanceToDelete = payment
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("delete_advance_${payment.paymentId}")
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
            }
        }

        // iOS 27 lineless floating compact top bar
        IosCompactFloatingTopBar(
            title = worker.name,
            isCollapsed = isLargeTitleCollapsed,
            onBack = onNavigateBack,
            hazeState = hazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "worker_detail_back_button",
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showDigitalReceipt = true
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = "Salary Receipt",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )
    }

    if (showDigitalReceipt) {
        DigitalReceiptDialog(
            worker = worker,
            presentDays = presentDays,
            halfDayDays = halfDays,
            absentDays = absentDays,
            advancePayments = advancePayments,
            monthYear = selectedMonthYear,
            onSettleSalary = {
                showDigitalReceipt = false
                showSettleSalaryDialog = true
            },
            onDismiss = { showDigitalReceipt = false }
        )
    }

    if (showSettleSalaryDialog && breakdown.netPayable > 0.01) {
        MorphAlertDialog(
            onDismissRequest = { showSettleSalaryDialog = false },
            title = { Text("Settle Salary?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Record final salary settlement for ${worker.name} for $monthDisplayName?",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Worker", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(worker.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Month", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(monthDisplayName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Gross Earnings", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatRupees(totalEarnings), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Advances Taken", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("-${formatRupees(advancePaid)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.halfDayColor)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.75.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Net Payable to Settle", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = palette.presentColor)
                            Text(
                                text = formatRupees(breakdown.netPayable),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.presentColor,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                GlassSlideToConfirm(
                    label = "Slide to Settle ${formatRupees(breakdown.netPayable)}",
                    accentColor = palette.presentColor,
                    onConfirmed = {
                        viewModel.settleWorkerMonthSalary(worker, breakdown.netPayable, selectedMonthYear)
                        showSettleSalaryDialog = false
                        completionBurst?.trigger(
                            title = "Salary Settled",
                            subtitle = worker.name
                        )
                    },
                    modifier = Modifier.testTag("confirm_settle_salary_button")
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showSettleSalaryDialog = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            },
            stackActions = true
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
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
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
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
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
}

@Composable
private fun AttendanceLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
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
    val haptics = rememberHaptics()
    var dateText by remember { mutableStateOf(defaultDateStr) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun openDatePicker() {
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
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
        } catch (_: Exception) {
        }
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
                Text(
                    "Log an advance or installment paid to $workerName.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(500, 1000, 2000, 5000).forEach { preset ->
                        val isSelected = amountText.trim() == preset.toString()
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    amountText = preset.toString()
                                }
                                .testTag("advance_preset_$preset")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "₹$preset",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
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
                    if (amount <= 0.0 || dateText.isBlank()) {
                        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                        return@Button
                    }
                    if (!isSaving) {
                        isSaving = true
                        coroutineScope.launch {
                            try {
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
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
        val sdf = ATTENDANCE_ISO_DATE_FMT.get()!!
        val cal = Calendar.getInstance()
        val parts = yearMonthStr.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt() - 1
        cal.set(year, month, 1)

        var firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 2
        if (firstDayOfWeek < 0) firstDayOfWeek += 7
        repeat(firstDayOfWeek) { list.add(CalendarDay(0, null)) }

        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..maxDays) {
            cal.set(year, month, day)
            list.add(CalendarDay(day, sdf.format(cal.time)))
        }
    } catch (_: Exception) {
    }
    return list
}
