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
import com.kyant.backdrop.Backdrop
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
    val remainingDue: Double
)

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
    return buildString {
        appendLine("*$shopName*")
        appendLine("Monthly Attendance & Salary Slip — $monthDisplayName")
        appendLine("──────────────────")
        appendLine("Worker: *${worker.name}*")
        appendLine("Daily Wage: ${formatRupees(worker.dailyRate)}/day")
        appendLine("Present: $presentDays  |  Half-Day: $halfDays  |  Absent: $absentDays")
        appendLine("Effective Days: *${formatEffectiveDays(effectiveDays)} days*")
        appendLine("──────────────────")
        appendLine("Gross Earned: ${formatRupees(totalEarnings)}")
        appendLine("Advances Paid: ${formatRupees(advancePaid)}")
        appendLine("*Net Payable Due: ${formatRupees(remainingBalance)}*")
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
        val totalAdvances = rows.sumOf { it.worker.advancePaid }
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
                canvas.drawText(formatRupees(row.worker.advancePaid), colAdvRight, ty, rightPaint)
                val duePaint = Paint(rightBoldPaint).apply {
                    color = if (row.remainingDue > 0.0) AndroidColor.rgb(20, 83, 45) else AndroidColor.rgb(100, 112, 126)
                }
                canvas.drawText(formatRupees(row.remainingDue), colDueRight, ty, duePaint)
                canvas.drawLine(margin, y + 24f, pageWidth - margin, y + 24f, strokePaint)
                y += 24f
            }
        }

        // Totals footer row
        y += 6f
        fillPaint.color = AndroidColor.rgb(232, 245, 236)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 28f), 6f, 6f, fillPaint)
        val fy = y + 17.5f
        canvas.drawText("TOTAL (${rows.size} Workers)", colNameX, fy, boldPaint)
        canvas.drawText(formatEffectiveDays(totalEffDays), colEffRight, fy, rightBoldPaint)
        canvas.drawText(formatRupees(totalEarned), colEarnRight, fy, rightBoldPaint)
        canvas.drawText(formatRupees(totalAdvances), colAdvRight, fy, rightBoldPaint)
        val totalDuePaint = Paint(rightBoldPaint).apply { color = AndroidColor.rgb(20, 83, 45) }
        canvas.drawText(formatRupees(totalDue), colDueRight, fy, totalDuePaint)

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
        val advancePaid = worker.advancePaid
        val netDue = (totalEarned - advancePaid).coerceAtLeast(0.0)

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
            "ADVANCES PAID" to formatRupees(advancePaid),
            "NET PAYABLE" to formatRupees(netDue)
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
        fillPaint.color = AndroidColor.rgb(232, 245, 236)
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 36f), 8f, 8f, fillPaint)
        canvas.drawText("NET PAYABLE BALANCE", margin + 14f, y + 22f, sectionPaint)
        canvas.drawText(
            formatRupees(netDue),
            pageWidth - margin - 14f,
            y + 23f,
            Paint(rightBoldPaint).apply {
                textSize = 14f
                color = AndroidColor.rgb(20, 83, 45)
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
