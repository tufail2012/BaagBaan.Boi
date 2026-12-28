package com.example.ui.components.attendance

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.AdvancePayment
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.BusinessInfo
import com.example.data.Worker
import com.example.ui.animation.iosPressScale
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isGlassSupported
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.recordsLiquidGlass
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.boostTextWeight
import com.example.ui.components.backdrop.Backdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal data class AttendancePayrollRowData(
    val worker: Worker,
    val presentCount: Int,
    val halfDayCount: Int,
    val absentCount: Int,
    val effectiveDays: Double,
    val totalEarnings: Double,
    val remainingDue: Double,
    val advanceTaken: Double = worker.advancePaid
)

internal data class WorkerPayrollBreakdown(
    val worker: Worker,
    val presentCount: Int,
    val halfDayCount: Int,
    val absentCount: Int,
    val effectiveDays: Double,
    val grossEarnings: Double,
    val advancesTaken: Double,
    val netPayable: Double
) {
    val isOverAdvanced: Boolean get() = netPayable < -0.01
    val overAdvancedAmount: Double get() = if (netPayable < 0.0) -netPayable else 0.0
}

internal fun daysInYearMonth(yearMonth: String): Int {
    return try {
        val parts = yearMonth.split("-")
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.YEAR, parts[0].toInt())
        cal.set(Calendar.MONTH, parts[1].toInt() - 1)
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    } catch (_: Exception) {
        31
    }
}

internal fun advanceMatchesYearMonth(dateStr: String, yearMonth: String): Boolean {
    val trimmed = dateStr.trim()
    if (trimmed.isEmpty() || yearMonth.length < 7) return false
    if (trimmed.startsWith(yearMonth)) return true
    val parts = yearMonth.split("-")
    if (parts.size < 2) return false
    val targetYear = parts[0].toIntOrNull() ?: return false
    val targetMonth = parts[1].toIntOrNull() ?: return false
    val slashParts = trimmed.split("/")
    if (slashParts.size == 3) {
        val m = slashParts[1].toIntOrNull()
        val y = slashParts[2].take(4).toIntOrNull()
        if (m == targetMonth && y == targetYear) return true
    }
    val formats = listOf("dd MMM yyyy", "d MMM yyyy", "dd-MM-yyyy", "d-M-yyyy", "yyyy/MM/dd")
    val cal = Calendar.getInstance()
    for (pattern in formats) {
        try {
            val parsed = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(trimmed)
            if (parsed != null) {
                cal.time = parsed
                if (cal.get(Calendar.YEAR) == targetYear && cal.get(Calendar.MONTH) + 1 == targetMonth) {
                    return true
                }
            }
        } catch (_: Exception) {
        }
    }
    return false
}

internal fun computeWorkerMonthAdvance(
    worker: Worker,
    allWorkerAdvances: List<AdvancePayment>,
    yearMonth: String
): Double {
    return if (allWorkerAdvances.isNotEmpty()) {
        allWorkerAdvances
            .filter { advanceMatchesYearMonth(it.date, yearMonth) }
            .sumOf { it.amount }
    } else {
        worker.advancePaid.coerceAtLeast(0.0)
    }
}

internal fun computeWorkerPayrollBreakdown(
    worker: Worker,
    workerMonthRecords: List<AttendanceRecord>,
    allWorkerAdvances: List<AdvancePayment>,
    yearMonth: String
): WorkerPayrollBreakdown {
    val pCount = workerMonthRecords.count { it.status == AttendanceStatus.PRESENT }
    val hCount = workerMonthRecords.count { it.status == AttendanceStatus.HALF_DAY }
    val aCount = workerMonthRecords.count { it.status == AttendanceStatus.ABSENT }
    val effDays = effectiveWorkedDays(pCount, hCount)
    val gross = effDays * worker.dailyRate
    val adv = computeWorkerMonthAdvance(worker, allWorkerAdvances, yearMonth)
    return WorkerPayrollBreakdown(
        worker = worker,
        presentCount = pCount,
        halfDayCount = hCount,
        absentCount = aCount,
        effectiveDays = effDays,
        grossEarnings = gross,
        advancesTaken = adv,
        netPayable = gross - adv
    )
}

internal data class AttendanceQuickDayItem(
    val dateStr: String,
    val dayShort: String,
    val dayNumber: String,
    val isToday: Boolean
)

/**
 * Apple Wallet-grade elevated rounded card surface matching PayFlow's hero & ledger cards,
 * strictly respecting Liquid Glass / Material 3 Soft Blur / Pure Flat + Pure Black AMOLED.
 */
@Composable
internal fun Modifier.attendanceWalletCardSurface(
    backdrop: Backdrop?,
    cornerRadius: Dp = 28.dp,
    isDark: Boolean,
    isAmoled: Boolean,
    tintAccent: Color = MaterialTheme.colorScheme.primary,
    elevateSpecular: Boolean = true
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val isMaterial = MaterialLookPreference.enabled
    val glassOn = LiquidGlassPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)
    val isPureFlat = !isMaterial && !glassOn

    val surfaceBase = when {
        isAmoled -> Color(0xFF101215)
        isDark -> Color(0xFF191D23)
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }

    val topSpecularAlpha = if (isDark || isAmoled) 0.16f else 0.72f
    val bottomRimAlpha = if (isDark || isAmoled) 0.05f else 0.10f

    return when {
        isPureFlat -> this
            .clip(shape)
            .background(
                if (isAmoled) Color(0xFF101012) else MaterialTheme.colorScheme.surfaceContainerLow,
                shape
            )
            .border(
                BorderStroke(
                    width = if (elevateSpecular) 1.dp else 0.75.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (elevateSpecular) tintAccent.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
                        )
                    )
                ),
                shape
            )
        isMaterial -> this
            .material3SoftBlurSurface(
                backdrop = backdrop,
                shape = shape,
                blurRadius = 24.dp,
                darkAlpha = if (elevateSpecular) 0.86f else 0.76f,
                lightAlpha = if (elevateSpecular) 0.96f else 0.92f
            )
            .background(
                Brush.verticalGradient(
                    listOf(
                        tintAccent.copy(alpha = if (isDark || isAmoled) 0.11f else 0.05f),
                        Color.Transparent
                    )
                ),
                shape
            )
            .border(
                BorderStroke(
                    0.9.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDark || isAmoled) 0.14f else 0.72f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                    )
                ),
                shape
            )
        backdrop != null && isGlassSupported() -> this
            .recordsLiquidGlass(
                backdrop = backdrop,
                shape = shape,
                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
            )
            .background(
                Brush.verticalGradient(
                    listOf(
                        surfaceBase.copy(alpha = if (isDark || isAmoled) 0.78f else 0.84f),
                        surfaceBase.copy(alpha = if (isDark || isAmoled) 0.66f else 0.74f)
                    )
                ),
                shape
            )
            .drawWithContent {
                drawContent()
                if (elevateSpecular) {
                    val cr = cornerRadius.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = topSpecularAlpha),
                            0.18f to Color.White.copy(alpha = 0.02f),
                            1f to Color.Black.copy(alpha = bottomRimAlpha)
                        ),
                        topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                        size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                        cornerRadius = CornerRadius(cr, cr),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        else -> this
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        tintAccent.copy(alpha = if (isDark || isAmoled) 0.12f else 0.06f),
                        surfaceBase
                    )
                ),
                shape
            )
            .border(
                BorderStroke(
                    0.9.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDark || isAmoled) 0.16f else 0.65f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f)
                        )
                    )
                ),
                shape
            )
    }
}

@Composable
internal fun AttendanceCircularActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontVis = LocalFontVisibilityLevel.current
    val circleBg = tint.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f)
    val circleBorder = tint.copy(alpha = if (isDark || isAmoled) 0.34f else 0.22f)
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .iosPressScale(
                interactionSource = interactionSource,
                scaleDown = 0.94f,
                enabled = enabled && !isLoading
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled && !isLoading,
                onClick = onClick
            )
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(circleBg, CircleShape)
                .border(0.85.dp, circleBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = tint
                )
            } else {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) tint else tint.copy(alpha = 0.45f),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal fun buildLast7DaysList(todayDateStr: String): List<AttendanceQuickDayItem> {
    val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val shortDayFmt = SimpleDateFormat("EEE", Locale.getDefault())
    val dayNumFmt = SimpleDateFormat("d", Locale.getDefault())
    val cal = Calendar.getInstance()
    cal.time = try {
        isoFmt.parse(todayDateStr) ?: Date()
    } catch (_: Exception) {
        Date()
    }
    cal.add(Calendar.DAY_OF_MONTH, -6)
    return buildList {
        repeat(7) {
            val d = cal.time
            val dStr = isoFmt.format(d)
            add(
                AttendanceQuickDayItem(
                    dateStr = dStr,
                    dayShort = shortDayFmt.format(d).take(3),
                    dayNumber = dayNumFmt.format(d),
                    isToday = dStr == todayDateStr
                )
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
    }
}

internal fun buildWorkerWhatsAppSlipText(
    businessInfo: BusinessInfo,
    worker: Worker,
    monthDisplayName: String,
    presentDays: Int,
    halfDays: Int,
    absentDays: Int,
    effectiveDays: Double,
    totalEarnings: Double,
    advancePaid: Double,
    remainingBalance: Double
): String {
    val shopName = businessInfo.businessName.ifBlank { "BaagBaan Boi Nursery" }
    val primaryPhone = businessInfo.contactNumbers.firstOrNull().orEmpty()
    val contactLine = primaryPhone.takeIf { it.isNotBlank() }?.let { "\nContact: $it" } ?: ""
    val netLine = if (remainingBalance < -0.01) {
        "*Over-Advanced: ${formatRupees(-remainingBalance)}* (excess carried forward)"
    } else {
        "*Net Payable: ${formatRupees(remainingBalance)}*"
    }
    return buildString {
        appendLine("Asalamualaikum ${worker.name},")
        appendLine()
        appendLine("*$shopName*")
        appendLine("Monthly Attendance & Salary Slip — $monthDisplayName")
        appendLine("──────────────────")
        appendLine("Worker: *${worker.name}*")
        appendLine("Daily Rate: ${formatRupees(worker.dailyRate)}/day")
        appendLine("Present Days: $presentDays  |  Half Days: $halfDays  |  Absent: $absentDays")
        appendLine("Effective Days: *${formatEffectiveDays(effectiveDays)} days*")
        appendLine("──────────────────")
        appendLine("1. Gross Earned: ${formatRupees(totalEarnings)}")
        appendLine("2. Advances Deducted: -${formatRupees(advancePaid)}")
        appendLine("3. $netLine")
        if (contactLine.isNotBlank()) append(contactLine)
    }.trim()
}

/**
 * Generates and opens the share sheet for a branded A4 Monthly Attendance & Wage Sheet PDF
 * covering all active workers for the selected month. Runs strictly on [Dispatchers.IO].
 */
internal suspend fun generateAndShareMonthlyPayrollPdf(
    context: Context,
    businessInfo: BusinessInfo,
    monthDisplayName: String,
    yearMonth: String,
    rows: List<AttendancePayrollRowData>
): Boolean = withContext(Dispatchers.IO) {
    val doc = PdfDocument()
    try {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = pageWidth - (margin * 2f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(220, 232, 224)
            textSize = 10.5f
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(32, 38, 46)
            textSize = 9.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(22, 28, 36)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(100, 112, 126)
            textSize = 8.5f
        }
        val rightPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightBoldPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = AndroidColor.rgb(222, 228, 234)
        }

        val totalEarned = rows.sumOf { it.totalEarnings }
        val totalAdvances = rows.sumOf { it.advanceTaken }
        val totalDue = rows.sumOf { it.remainingDue }
        val totalEffDays = rows.sumOf { it.effectiveDays }

        val colNameX = margin + 8f
        val colDaysRight = margin + 235f
        val colEffRight = margin + 285f
        val colRateRight = margin + 345f
        val colEarnRight = margin + 410f
        val colAdvRight = margin + 468f
        val colDueRight = pageWidth - margin - 8f

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        fun drawHeader(isFirstPage: Boolean) {
            fillPaint.color = AndroidColor.rgb(20, 83, 45)
            val headerHeight = if (isFirstPage) 92f else 54f
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), headerHeight, fillPaint)
            val shopName = businessInfo.businessName.ifBlank { "BaagBaan Boi Nursery" }
            canvas.drawText(shopName, margin, 32f, titlePaint)
            canvas.drawText("Monthly Workforce Payroll & Attendance Sheet — $monthDisplayName", margin, 50f, subtitlePaint)
            if (isFirstPage) {
                val primaryPhone = businessInfo.contactNumbers.firstOrNull().orEmpty()
                val metaParts = listOfNotNull(
                    primaryPhone.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
                    businessInfo.address.takeIf { it.isNotBlank() },
                    "Generated: ${SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date())}"
                )
                canvas.drawText(metaParts.joinToString("  •  "), margin, 72f, subtitlePaint)
            }
            y = headerHeight + 18f
        }

        fun drawTableHeader() {
            fillPaint.color = AndroidColor.rgb(238, 243, 240)
            canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 24f), 6f, 6f, fillPaint)
            val ty = y + 15.5f
            canvas.drawText("Worker", colNameX, ty, boldPaint)
            canvas.drawText("P/H/A", colDaysRight, ty, rightBoldPaint)
            canvas.drawText("Days", colEffRight, ty, rightBoldPaint)
            canvas.drawText("Rate", colRateRight, ty, rightBoldPaint)
            canvas.drawText("Earned", colEarnRight, ty, rightBoldPaint)
            canvas.drawText("Advance", colAdvRight, ty, rightBoldPaint)
            canvas.drawText("Net Due", colDueRight, ty, rightBoldPaint)
            y += 28f
        }

        drawHeader(isFirstPage = true)

        // Summary KPI strip on page 1
        val cardW = (contentWidth - 18f) / 4f
        val kpiData = listOf(
            "WORKERS" to "${rows.size}",
            "TOTAL EARNED" to formatRupees(totalEarned),
            "ADVANCES PAID" to formatRupees(totalAdvances),
            "NET PAYABLE" to formatRupees(totalDue)
        )
        kpiData.forEachIndexed { idx, (label, value) ->
            val left = margin + idx * (cardW + 6f)
            fillPaint.color = if (idx == 3) AndroidColor.rgb(232, 245, 236) else AndroidColor.rgb(246, 248, 250)
            val rect = RectF(left, y, left + cardW, y + 48f)
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
            canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
            canvas.drawText(label, left + 10f, y + 16f, mutedPaint)
            val valPaint = Paint(boldPaint).apply {
                textSize = 12f
                color = if (idx == 3) AndroidColor.rgb(20, 83, 45) else AndroidColor.rgb(20, 26, 34)
            }
            canvas.drawText(value, left + 10f, y + 36f, valPaint)
        }
        y += 64f

        drawTableHeader()

        if (rows.isEmpty()) {
            canvas.drawText("No active workers recorded for $monthDisplayName.", margin + 8f, y + 18f, mutedPaint)
            y += 32f
        } else {
            rows.forEachIndexed { idx, row ->
                if (y > pageHeight - 86f) {
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    drawHeader(isFirstPage = false)
                    drawTableHeader()
                }
                if (idx % 2 == 1) {
                    fillPaint.color = AndroidColor.rgb(249, 251, 252)
                    canvas.drawRect(margin, y, pageWidth - margin, y + 24f, fillPaint)
                }
                val ty = y + 15.5f
                val name = row.worker.name.take(24)
                canvas.drawText(name, colNameX, ty, bodyPaint)
                canvas.drawText("${row.presentCount}/${row.halfDayCount}/${row.absentCount}", colDaysRight, ty, rightPaint)
                canvas.drawText(formatEffectiveDays(row.effectiveDays), colEffRight, ty, rightPaint)
                canvas.drawText(formatRupees(row.worker.dailyRate), colRateRight, ty, rightPaint)
                canvas.drawText(formatRupees(row.totalEarnings), colEarnRight, ty, rightPaint)
                canvas.drawText(formatRupees(row.advanceTaken), colAdvRight, ty, rightPaint)
                val dueLabel = if (row.remainingDue < -0.01) {
                    "Over ${formatRupees(-row.remainingDue)}"
                } else {
                    formatRupees(row.remainingDue)
                }
                val duePaint = Paint(rightBoldPaint).apply {
                    color = when {
                        row.remainingDue < -0.01 -> AndroidColor.rgb(180, 83, 9)
                        row.remainingDue > 0.0 -> AndroidColor.rgb(20, 83, 45)
                        else -> AndroidColor.rgb(100, 112, 126)
                    }
                }
                canvas.drawText(dueLabel, colDueRight, ty, duePaint)
                canvas.drawLine(margin, y + 24f, pageWidth - margin, y + 24f, strokePaint)
                y += 24f
            }
        }

        // Totals footer row
        y += 6f
        fillPaint.color = if (totalDue < -0.01) AndroidColor.rgb(254, 243, 199) else AndroidColor.rgb(232, 245, 236)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 28f), 6f, 6f, fillPaint)
        val fy = y + 17.5f
        canvas.drawText("TOTAL (${rows.size} Workers)", colNameX, fy, boldPaint)
        canvas.drawText(formatEffectiveDays(totalEffDays), colEffRight, fy, rightBoldPaint)
        canvas.drawText(formatRupees(totalEarned), colEarnRight, fy, rightBoldPaint)
        canvas.drawText(formatRupees(totalAdvances), colAdvRight, fy, rightBoldPaint)
        val totalDueLabel = if (totalDue < -0.01) "Over ${formatRupees(-totalDue)}" else formatRupees(totalDue)
        val totalDuePaint = Paint(rightBoldPaint).apply {
            color = if (totalDue < -0.01) AndroidColor.rgb(180, 83, 9) else AndroidColor.rgb(20, 83, 45)
        }
        canvas.drawText(totalDueLabel, colDueRight, fy, totalDuePaint)

        // Footer watermark
        canvas.drawText("Page $pageNum  •  Generated by BaagBaan Boi", margin, pageHeight - 20f, mutedPaint)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "payroll_${yearMonth.replace("-", "_")}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Monthly Payroll Sheet - $monthDisplayName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(Intent.createChooser(shareIntent, "Share Payroll PDF"))
        }
        true
    } catch (t: Throwable) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Could not generate Payroll PDF", Toast.LENGTH_SHORT).show()
        }
        false
    } finally {
        doc.close()
    }
}

/**
 * Generates and shares an A4 Monthly Worker Payslip PDF with daily attendance breakdown
 * and advances ledger. Runs strictly on [Dispatchers.IO].
 */
internal suspend fun generateAndShareWorkerPayslipPdf(
    context: Context,
    businessInfo: BusinessInfo,
    worker: Worker,
    monthDisplayName: String,
    yearMonth: String,
    monthRecords: List<AttendanceRecord>,
    advancePayments: List<AdvancePayment>
): Boolean = withContext(Dispatchers.IO) {
    val doc = PdfDocument()
    try {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = pageWidth - (margin * 2f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(220, 232, 224)
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(20, 83, 45)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(32, 38, 46)
            textSize = 9.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(22, 28, 36)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(100, 112, 126)
            textSize = 8.5f
        }
        val rightPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightBoldPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = AndroidColor.rgb(222, 228, 234)
        }

        val sortedRecords = monthRecords.sortedBy { it.date }
        val presentDays = sortedRecords.count { it.status == AttendanceStatus.PRESENT }
        val halfDays = sortedRecords.count { it.status == AttendanceStatus.HALF_DAY }
        val absentDays = sortedRecords.count { it.status == AttendanceStatus.ABSENT }
        val effDays = effectiveWorkedDays(presentDays, halfDays)
        val totalEarned = effDays * worker.dailyRate
        val advancePaid = computeWorkerMonthAdvance(worker, advancePayments, yearMonth)
        val netDue = totalEarned - advancePaid

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        fun drawHeader(isFirstPage: Boolean) {
            fillPaint.color = AndroidColor.rgb(20, 83, 45)
            val h = if (isFirstPage) 94f else 52f
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), h, fillPaint)
            canvas.drawText(businessInfo.businessName.ifBlank { "BaagBaan Boi Nursery" }, margin, 32f, titlePaint)
            canvas.drawText("Worker Salary Slip — $monthDisplayName", margin, 50f, subtitlePaint)
            if (isFirstPage) {
                val workerMeta = buildString {
                    append("Worker: ${worker.name}")
                    if (worker.phoneNumber.isNotBlank()) append("  •  ${worker.phoneNumber}")
                    append("  •  Rate: ${formatRupees(worker.dailyRate)}/day")
                }
                canvas.drawText(workerMeta, margin, 72f, subtitlePaint)
            }
            y = h + 20f
        }

        fun checkPageBreak(neededHeight: Float = 28f) {
            if (y + neededHeight > pageHeight - 48f) {
                canvas.drawText("Page $pageNum  •  ${worker.name} — $monthDisplayName", margin, pageHeight - 20f, mutedPaint)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                drawHeader(isFirstPage = false)
            }
        }

        drawHeader(isFirstPage = true)

        // KPI Summary Cards
        val cardW = (contentWidth - 18f) / 4f
        val kpis = listOf(
            "EFFECTIVE DAYS" to "${formatEffectiveDays(effDays)}d (${presentDays}P/${halfDays}H/${absentDays}A)",
            "GROSS EARNED" to formatRupees(totalEarned),
            "ADVANCES TAKEN" to formatRupees(advancePaid),
            if (netDue < -0.01) "OVER-ADVANCED" to formatRupees(-netDue) else "NET PAYABLE" to formatRupees(netDue)
        )
        kpis.forEachIndexed { idx, (label, value) ->
            val left = margin + idx * (cardW + 6f)
            fillPaint.color = if (idx == 3) AndroidColor.rgb(232, 245, 236) else AndroidColor.rgb(246, 248, 250)
            val rect = RectF(left, y, left + cardW, y + 50f)
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
            canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
            canvas.drawText(label, left + 8f, y + 16f, mutedPaint)
            val vp = Paint(boldPaint).apply {
                textSize = if (idx == 0) 9.8f else 12f
                color = if (idx == 3) AndroidColor.rgb(20, 83, 45) else AndroidColor.rgb(20, 26, 34)
            }
            canvas.drawText(value, left + 8f, y + 36f, vp)
        }
        y += 68f

        // Attendance Records Table
        canvas.drawText("Attendance Breakdown ($monthDisplayName)", margin, y, sectionPaint)
        y += 10f
        fillPaint.color = AndroidColor.rgb(238, 243, 240)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 22f), 5f, 5f, fillPaint)
        canvas.drawText("Date", margin + 10f, y + 14.5f, boldPaint)
        canvas.drawText("Status", margin + 210f, y + 14.5f, boldPaint)
        canvas.drawText("Wage", pageWidth - margin - 10f, y + 14.5f, rightBoldPaint)
        y += 24f

        if (sortedRecords.isEmpty()) {
            canvas.drawText("No attendance records marked for this month.", margin + 10f, y + 16f, mutedPaint)
            y += 28f
        } else {
            sortedRecords.forEachIndexed { idx, rec ->
                checkPageBreak(22f)
                if (idx % 2 == 1) {
                    fillPaint.color = AndroidColor.rgb(249, 251, 252)
                    canvas.drawRect(margin, y, pageWidth - margin, y + 20f, fillPaint)
                }
                val statusLabel = when (rec.status) {
                    AttendanceStatus.PRESENT -> "Present"
                    AttendanceStatus.HALF_DAY -> "Half-Day"
                    AttendanceStatus.ABSENT -> "Absent"
                }
                val dayWage = when (rec.status) {
                    AttendanceStatus.PRESENT -> worker.dailyRate
                    AttendanceStatus.HALF_DAY -> worker.dailyRate * 0.5
                    AttendanceStatus.ABSENT -> 0.0
                }
                canvas.drawText(formatFullDateDisplay(rec.date), margin + 10f, y + 13.5f, bodyPaint)
                val statusColor = when (rec.status) {
                    AttendanceStatus.PRESENT -> AndroidColor.rgb(22, 163, 74)
                    AttendanceStatus.HALF_DAY -> AndroidColor.rgb(217, 119, 6)
                    AttendanceStatus.ABSENT -> AndroidColor.rgb(220, 38, 38)
                }
                canvas.drawText(statusLabel, margin + 210f, y + 13.5f, Paint(boldPaint).apply { color = statusColor })
                canvas.drawText(formatRupees(dayWage), pageWidth - margin - 10f, y + 13.5f, rightPaint)
                canvas.drawLine(margin, y + 20f, pageWidth - margin, y + 20f, strokePaint)
                y += 20f
            }
        }

        y += 20f
        checkPageBreak(60f)

        // Advances & Payments Table
        canvas.drawText("Advances & Payments History", margin, y, sectionPaint)
        y += 10f
        fillPaint.color = AndroidColor.rgb(238, 243, 240)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 22f), 5f, 5f, fillPaint)
        canvas.drawText("Date", margin + 10f, y + 14.5f, boldPaint)
        canvas.drawText("Note", margin + 140f, y + 14.5f, boldPaint)
        canvas.drawText("Amount", pageWidth - margin - 10f, y + 14.5f, rightBoldPaint)
        y += 24f

        if (advancePayments.isEmpty()) {
            canvas.drawText("No advance installments logged.", margin + 10f, y + 16f, mutedPaint)
            y += 26f
        } else {
            advancePayments.forEachIndexed { idx, adv ->
                checkPageBreak(22f)
                if (idx % 2 == 1) {
                    fillPaint.color = AndroidColor.rgb(249, 251, 252)
                    canvas.drawRect(margin, y, pageWidth - margin, y + 20f, fillPaint)
                }
                canvas.drawText(adv.date, margin + 10f, y + 13.5f, bodyPaint)
                canvas.drawText(adv.note.ifBlank { "Advance / installment" }.take(44), margin + 140f, y + 13.5f, bodyPaint)
                canvas.drawText(formatRupees(adv.amount), pageWidth - margin - 10f, y + 13.5f, rightBoldPaint)
                canvas.drawLine(margin, y + 20f, pageWidth - margin, y + 20f, strokePaint)
                y += 20f
            }
        }

        // Net Payable Box
        y += 16f
        checkPageBreak(44f)
        val isOverAdv = netDue < -0.01
        fillPaint.color = if (isOverAdv) AndroidColor.rgb(254, 243, 199) else AndroidColor.rgb(232, 245, 236)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 36f), 8f, 8f, fillPaint)
        val netHeaderColor = if (isOverAdv) AndroidColor.rgb(180, 83, 9) else AndroidColor.rgb(20, 83, 45)
        canvas.drawText(
            if (isOverAdv) "OVER-ADVANCED BALANCE" else "NET PAYABLE BALANCE",
            margin + 14f,
            y + 22f,
            Paint(sectionPaint).apply { color = netHeaderColor }
        )
        canvas.drawText(
            formatRupees(if (isOverAdv) -netDue else netDue),
            pageWidth - margin - 14f,
            y + 23f,
            Paint(rightBoldPaint).apply {
                textSize = 14f
                color = netHeaderColor
            }
        )

        canvas.drawText("Page $pageNum  •  Generated by BaagBaan Boi", margin, pageHeight - 20f, mutedPaint)
        doc.finishPage(page)

        val safeName = worker.name.replace("[^A-Za-z0-9]+".toRegex(), "_").take(24).ifBlank { "worker" }
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "payslip_${safeName}_${yearMonth.replace("-", "_")}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Salary Slip - ${worker.name} ($monthDisplayName)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(Intent.createChooser(shareIntent, "Share Payslip PDF"))
        }
        true
    } catch (t: Throwable) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Could not generate Payslip PDF", Toast.LENGTH_SHORT).show()
        }
        false
    } finally {
        doc.close()
    }
}

/**
 * Generates and shares a crisp Landscape A4 Monthly Attendance Matrix PDF showing
 * ALL active workers and every day 1..[daysInMonth] on a single register sheet.
 * Runs strictly on [Dispatchers.IO].
 */
internal suspend fun exportMonthlyAttendanceMatrixPdf(
    context: Context,
    monthLabel: String,
    daysInMonth: Int,
    workers: List<Worker>,
    attendanceRecords: List<AttendanceRecord>,
    advancePayments: List<AdvancePayment>,
    businessInfo: BusinessInfo = BusinessInfo(),
    yearMonth: String = ""
): Boolean = withContext(Dispatchers.IO) {
    val doc = PdfDocument()
    try {
        val pageWidth = 842
        val pageHeight = 595
        val margin = 24f
        val contentWidth = pageWidth - (margin * 2f)
        val safeDays = daysInMonth.coerceIn(28, 31)

        val resolvedYearMonth = yearMonth.ifBlank {
            attendanceRecords.firstOrNull()?.date?.take(7)
                ?: SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        }

        // Fixed column widths summing precisely to 794pt (contentWidth = 842 - 48)
        val nameColW = 104f
        val pColW = 24f
        val hColW = 24f
        val grossColW = 54f
        val advColW = 52f
        val netColW = 60f
        val daysTotalW = contentWidth - nameColW - pColW - hColW - grossColW - advColW - netColW
        val dayColW = daysTotalW / safeDays.toFloat()

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(220, 232, 224)
            textSize = 9.5f
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(22, 28, 36)
            textSize = 7.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerCenterPaint = Paint(headerPaint).apply { textAlign = Paint.Align.CENTER }
        val headerRightPaint = Paint(headerPaint).apply { textAlign = Paint.Align.RIGHT }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(28, 34, 42)
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 6.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val numRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(32, 38, 46)
            textSize = 7.5f
            textAlign = Paint.Align.RIGHT
        }
        val numCenterPaint = Paint(numRightPaint).apply { textAlign = Paint.Align.CENTER }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(100, 112, 126)
            textSize = 7.8f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.55f
            color = AndroidColor.rgb(218, 225, 232)
        }

        val recordsByWorker = attendanceRecords.groupBy { it.workerId }
        val advancesByWorker = advancePayments.groupBy { it.workerId }
        val sortedWorkers = workers.sortedBy { it.name.lowercase() }

        val breakdowns = sortedWorkers.map { worker ->
            computeWorkerPayrollBreakdown(
                worker = worker,
                workerMonthRecords = recordsByWorker[worker.workerId].orEmpty(),
                allWorkerAdvances = advancesByWorker[worker.workerId].orEmpty(),
                yearMonth = resolvedYearMonth
            )
        }

        val grandManDays = breakdowns.sumOf { it.effectiveDays }
        val grandGross = breakdowns.sumOf { it.grossEarnings }
        val grandAdvances = breakdowns.sumOf { it.advancesTaken }
        val grandNet = breakdowns.sumOf { it.netPayable }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        val colDaysStartX = margin + nameColW
        val colPStartX = colDaysStartX + daysTotalW
        val colHStartX = colPStartX + pColW
        val colGrossStartX = colHStartX + hColW
        val colAdvStartX = colGrossStartX + grossColW
        val colNetStartX = colAdvStartX + advColW

        fun drawBanner(isFirstPage: Boolean) {
            val h = if (isFirstPage) 68f else 44f
            fillPaint.color = AndroidColor.rgb(20, 83, 45)
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), h, fillPaint)
            val shopName = businessInfo.businessName.ifBlank { "BaagBaan Boi Nursery" }
            canvas.drawText(shopName, margin, 26f, titlePaint)
            canvas.drawText("Monthly Attendance Register Matrix — $monthLabel", margin, 42f, subtitlePaint)
            if (isFirstPage) {
                val primaryPhone = businessInfo.contactNumbers.firstOrNull().orEmpty()
                val metaParts = listOfNotNull(
                    primaryPhone.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
                    "${sortedWorkers.size} Active Workers",
                    "Generated: ${SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date())}"
                )
                canvas.drawText(metaParts.joinToString("  •  "), margin, 57f, subtitlePaint)
            }
            y = h + 14f
        }

        fun drawMatrixHeader() {
            val rowH = 22f
            fillPaint.color = AndroidColor.rgb(232, 240, 235)
            canvas.drawRect(margin, y, pageWidth - margin, y + rowH, fillPaint)
            canvas.drawRect(margin, y, pageWidth - margin, y + rowH, strokePaint)
            val ty = y + 14f
            canvas.drawText("Worker Name", margin + 5f, ty, headerPaint)
            for (d in 1..safeDays) {
                val x = colDaysStartX + (d - 1) * dayColW
                canvas.drawLine(x, y, x, y + rowH, strokePaint)
                canvas.drawText(d.toString(), x + dayColW / 2f, ty, headerCenterPaint)
            }
            canvas.drawLine(colPStartX, y, colPStartX, y + rowH, strokePaint)
            canvas.drawText("P", colPStartX + pColW / 2f, ty, headerCenterPaint)
            canvas.drawLine(colHStartX, y, colHStartX, y + rowH, strokePaint)
            canvas.drawText("H", colHStartX + hColW / 2f, ty, headerCenterPaint)
            canvas.drawLine(colGrossStartX, y, colGrossStartX, y + rowH, strokePaint)
            canvas.drawText("Gross ₹", colAdvStartX - 4f, ty, headerRightPaint)
            canvas.drawLine(colAdvStartX, y, colAdvStartX, y + rowH, strokePaint)
            canvas.drawText("Adv ₹", colNetStartX - 4f, ty, headerRightPaint)
            canvas.drawLine(colNetStartX, y, colNetStartX, y + rowH, strokePaint)
            canvas.drawText("Net ₹", pageWidth - margin - 4f, ty, headerRightPaint)
            y += rowH
        }

        drawBanner(isFirstPage = true)
        drawMatrixHeader()

        if (breakdowns.isEmpty()) {
            canvas.drawText("No active workers recorded for $monthLabel.", margin + 8f, y + 20f, mutedPaint)
            y += 32f
        } else {
            val rowH = 19.5f
            breakdowns.forEachIndexed { idx, bd ->
                if (y + rowH > pageHeight - 66f) {
                    canvas.drawText("Page $pageNum  •  BaagBaan Boi Attendance Matrix — $monthLabel", margin, pageHeight - 16f, mutedPaint)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    drawBanner(isFirstPage = false)
                    drawMatrixHeader()
                }
                if (idx % 2 == 1) {
                    fillPaint.color = AndroidColor.rgb(248, 250, 252)
                    canvas.drawRect(margin, y, pageWidth - margin, y + rowH, fillPaint)
                }
                val dayMap = recordsByWorker[bd.worker.workerId]
                    .orEmpty()
                    .mapNotNull { rec ->
                        val day = rec.date.takeLast(2).toIntOrNull()
                        if (day != null && day in 1..safeDays) day to rec.status else null
                    }
                    .toMap()

                val ty = y + 12.8f
                canvas.drawText(bd.worker.name.take(19), margin + 5f, ty, namePaint)

                for (d in 1..safeDays) {
                    val x = colDaysStartX + (d - 1) * dayColW
                    val status = dayMap[d]
                    val (bgCol, fgCol, sym) = when (status) {
                        AttendanceStatus.PRESENT -> Triple(AndroidColor.rgb(220, 252, 231), AndroidColor.rgb(21, 128, 61), "P")
                        AttendanceStatus.HALF_DAY -> Triple(AndroidColor.rgb(254, 243, 199), AndroidColor.rgb(180, 83, 9), "H")
                        AttendanceStatus.ABSENT -> Triple(AndroidColor.rgb(254, 226, 226), AndroidColor.rgb(185, 28, 28), "A")
                        null -> Triple(null, AndroidColor.rgb(176, 184, 194), "-")
                    }
                    if (bgCol != null) {
                        fillPaint.color = bgCol
                        canvas.drawRect(x + 0.5f, y + 0.5f, x + dayColW - 0.5f, y + rowH - 0.5f, fillPaint)
                    }
                    cellPaint.color = fgCol
                    canvas.drawText(sym, x + dayColW / 2f, ty, cellPaint)
                    canvas.drawLine(x, y, x, y + rowH, strokePaint)
                }

                canvas.drawLine(colPStartX, y, colPStartX, y + rowH, strokePaint)
                canvas.drawText("${bd.presentCount}", colPStartX + pColW / 2f, ty, numCenterPaint)
                canvas.drawLine(colHStartX, y, colHStartX, y + rowH, strokePaint)
                canvas.drawText("${bd.halfDayCount}", colHStartX + hColW / 2f, ty, numCenterPaint)
                canvas.drawLine(colGrossStartX, y, colGrossStartX, y + rowH, strokePaint)
                canvas.drawText(formatRupees(bd.grossEarnings), colAdvStartX - 4f, ty, numRightPaint)
                canvas.drawLine(colAdvStartX, y, colAdvStartX, y + rowH, strokePaint)
                canvas.drawText(formatRupees(bd.advancesTaken), colNetStartX - 4f, ty, numRightPaint)
                canvas.drawLine(colNetStartX, y, colNetStartX, y + rowH, strokePaint)
                val netPaint = Paint(numRightPaint).apply {
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    color = when {
                        bd.isOverAdvanced -> AndroidColor.rgb(180, 83, 9)
                        bd.netPayable > 0.0 -> AndroidColor.rgb(20, 83, 45)
                        else -> AndroidColor.rgb(100, 112, 126)
                    }
                }
                val netLabel = if (bd.isOverAdvanced) "-${formatRupees(bd.overAdvancedAmount)}" else formatRupees(bd.netPayable)
                canvas.drawText(netLabel, pageWidth - margin - 4f, ty, netPaint)

                canvas.drawRect(margin, y, pageWidth - margin, y + rowH, strokePaint)
                y += rowH
            }
        }

        // Grand Totals Footer Row
        y += 6f
        val footerH = 26f
        val totalOver = grandNet < -0.01
        fillPaint.color = if (totalOver) AndroidColor.rgb(254, 243, 199) else AndroidColor.rgb(232, 245, 236)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + footerH), 5f, 5f, fillPaint)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + footerH), 5f, 5f, strokePaint)
        val fy = y + 16f
        val totalBoldPaint = Paint(headerPaint).apply {
            textSize = 8.4f
            color = AndroidColor.rgb(20, 28, 36)
        }
        val totalRightPaint = Paint(totalBoldPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("GRAND TOTALS (${breakdowns.size} Workers)", margin + 6f, fy, totalBoldPaint)
        canvas.drawText(
            "Total Man-Days: ${formatEffectiveDays(grandManDays)}",
            colPStartX - 8f,
            fy,
            totalRightPaint
        )
        canvas.drawText(formatRupees(grandGross), colAdvStartX - 4f, fy, totalRightPaint)
        canvas.drawText(formatRupees(grandAdvances), colNetStartX - 4f, fy, totalRightPaint)
        val netTotalColor = if (totalOver) AndroidColor.rgb(180, 83, 9) else AndroidColor.rgb(20, 83, 45)
        canvas.drawText(
            if (totalOver) "Over ${formatRupees(-grandNet)}" else formatRupees(grandNet),
            pageWidth - margin - 4f,
            fy,
            Paint(totalRightPaint).apply { color = netTotalColor }
        )

        // Legend & Watermark
        val legendY = pageHeight - 16f
        canvas.drawText(
            "Legend:  P = Present (Green)  •  H = Half-Day (Amber)  •  A = Absent (Red)  •  - = Unmarked   |   Page $pageNum  •  BaagBaan Boi",
            margin,
            legendY,
            mutedPaint
        )
        doc.finishPage(page)

        val safeMonth = monthLabel.replace("[^A-Za-z0-9]+".toRegex(), "_").ifBlank { resolvedYearMonth.replace("-", "_") }
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "attendance_matrix_${safeMonth}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Monthly Attendance Matrix - $monthLabel")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(Intent.createChooser(shareIntent, "Share Attendance Matrix PDF"))
        }
        true
    } catch (t: Throwable) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Could not generate Matrix PDF", Toast.LENGTH_SHORT).show()
        }
        false
    } finally {
        doc.close()
    }
}
