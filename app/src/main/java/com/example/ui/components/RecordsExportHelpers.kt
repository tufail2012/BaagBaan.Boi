package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewHeadline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.BusinessInfo
import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmountMultiVariety
import com.example.data.parseVarietyLines
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.boostTextWeight
import com.example.util.countedQuantity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal enum class RecordsDateRangeFilter(val label: String) {
    ALL_TIME("All Time"),
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month");

    fun next(): RecordsDateRangeFilter {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

internal enum class RecordsQuickPayStatusFilter(val label: String) {
    ALL("All"),
    PENDING_DUE("Pending Due"),
    PARTIAL("Partial"),
    PAID("Paid")
}

internal data class RecordsQuickStatusCounts(
    val all: Int = 0,
    val pendingDue: Int = 0,
    val partial: Int = 0,
    val paid: Int = 0,
    val received: Int = 0,
    val trellisCompleted: Int = 0,
    val cancelled: Int = 0
)

internal fun classifyQuickPayStatus(
    isCancelled: Boolean,
    paidAmount: Double,
    dueAmount: Double
): RecordsQuickPayStatusFilter? {
    if (isCancelled) return null
    return when {
        dueAmount <= 0.01 -> RecordsQuickPayStatusFilter.PAID
        paidAmount > 0.01 -> RecordsQuickPayStatusFilter.PARTIAL
        else -> RecordsQuickPayStatusFilter.PENDING_DUE
    }
}

private fun parseBookingDateMillis(bookingDate: String, fallbackTimestamp: Long): Long {
    val trimmed = bookingDate.trim()
    if (trimmed.isNotEmpty()) {
        val patterns = arrayOf(
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "d/M/yyyy",
            "dd-MM-yyyy",
            "d MMM yyyy",
            "dd MMM yyyy"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.isLenient = false
                val parsed = sdf.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
    }
    return fallbackTimestamp
}

internal fun matchesRecordsDateRange(
    bookingDate: String,
    timestamp: Long,
    filter: RecordsDateRangeFilter
): Boolean {
    if (filter == RecordsDateRangeFilter.ALL_TIME) return true
    val recordTime = parseBookingDateMillis(bookingDate, timestamp)
    if (recordTime <= 0L) return false

    val nowCal = Calendar.getInstance()
    val recCal = Calendar.getInstance().apply { timeInMillis = recordTime }

    return when (filter) {
        RecordsDateRangeFilter.ALL_TIME -> true
        RecordsDateRangeFilter.TODAY -> {
            nowCal.get(Calendar.YEAR) == recCal.get(Calendar.YEAR) &&
                nowCal.get(Calendar.DAY_OF_YEAR) == recCal.get(Calendar.DAY_OF_YEAR)
        }
        RecordsDateRangeFilter.THIS_WEEK -> {
            val startOfWeek = Calendar.getInstance().apply {
                firstDayOfWeek = Calendar.MONDAY
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfToday = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
            // Handle case where Sunday is before Monday in US default calendar
            val adjustedStart = if (startOfWeek > endOfToday) {
                startOfWeek - 7L * 24L * 60L * 60L * 1000L
            } else {
                startOfWeek
            }
            recordTime in adjustedStart..endOfToday
        }
        RecordsDateRangeFilter.THIS_MONTH -> {
            nowCal.get(Calendar.YEAR) == recCal.get(Calendar.YEAR) &&
                nowCal.get(Calendar.MONTH) == recCal.get(Calendar.MONTH)
        }
    }
}

internal data class ExportRegisterRow(
    val serialNumber: String,
    val date: String,
    val farmerName: String,
    val phone: String,
    val village: String,
    val serviceOrSubTab: String,
    val detailsAndQty: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val status: String
)

internal fun cropRecordToExportRow(
    record: CropRecord,
    serviceLabel: String,
    unitLabel: String
): ExportRegisterRow {
    val total = record.calculateTotalAmountMultiVariety()
    val isCancelled = record.isCancelled || record.paymentStatus.equals("Cancelled", ignoreCase = true)
    val due = if (isCancelled) 0.0 else record.calculateRemainingBalance().coerceAtLeast(0.0)
    val lines = parseVarietyLines(record.varietyLinesJson)
    val details = if (lines.isNotEmpty()) {
        lines.joinToString(", ") { line ->
            val name = line.variety.trim().ifBlank { line.rootstock.trim() }.ifBlank { "Item" }
            if (line.quantity > 0) "$name (${line.quantity})" else name
        }
    } else {
        buildString {
            if (record.plantVariety.isNotBlank()) append(record.plantVariety.trim())
            if (record.rootstock.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(record.rootstock.trim())
            }
            val qty = record.countedQuantity()
            if (qty > 0) {
                if (isNotEmpty()) append(" · ")
                append("$qty $unitLabel")
            }
        }.ifBlank { "${record.countedQuantity()} $unitLabel" }
    }
    val dateStr = record.bookingDate.trim().ifBlank {
        if (record.timestamp > 0L) {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(record.timestamp))
        } else ""
    }
    val statusStr = when {
        isCancelled -> "Cancelled"
        record.isReceived -> "Received"
        due <= 0.01 -> "Paid"
        record.amountPaid > 0.01 -> "Partial"
        else -> "Pending Due"
    }
    return ExportRegisterRow(
        serialNumber = record.serialNumber.trim().ifBlank { "—" },
        date = dateStr,
        farmerName = record.farmerName.trim().ifBlank { "Farmer" },
        phone = record.contactNumber.trim(),
        village = record.farmerAddress.trim(),
        serviceOrSubTab = serviceLabel.ifBlank { record.serviceType },
        detailsAndQty = details,
        totalAmount = total,
        paidAmount = record.amountPaid,
        dueAmount = due,
        status = statusStr
    )
}

internal fun gardenEntryToExportRow(entry: GardenPlanningEntry): ExportRegisterRow {
    val isCancelled = entry.paymentStatus.equals("Cancelled", ignoreCase = true)
    val total = entry.totalCost
    val due = if (isCancelled) 0.0 else (total - entry.amountPaid).coerceAtLeast(0.0)
    val qty = calculateGardenRecordPlants(entry)
    val lines = parseVarietyLines(entry.varietyLinesJson)
    val details = if (lines.isNotEmpty()) {
        lines.joinToString(", ") { line ->
            val name = line.variety.trim().ifBlank { line.rootstock.trim() }.ifBlank { "Item" }
            if (line.effectiveQuantity > 0) "$name (${line.effectiveQuantity})" else name
        }
    } else {
        buildString {
            if (entry.plantVariety.isNotBlank()) append(entry.plantVariety.trim())
            if (entry.rootStock.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(entry.rootStock.trim())
            }
            if (qty > 0) {
                if (isNotEmpty()) append(" · ")
                append("$qty Plants")
            }
        }.ifBlank { if (qty > 0) "$qty Plants" else "Garden Plan" }
    }
    val dateStr = entry.bookingDate.trim().ifBlank {
        if (entry.timestamp > 0L) {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(entry.timestamp))
        } else ""
    }
    val statusStr = when {
        isCancelled -> "Cancelled"
        entry.paymentStatus.equals("Received", ignoreCase = true) -> "Received"
        due <= 0.01 -> "Paid"
        entry.amountPaid > 0.01 -> "Partial"
        else -> "Pending Due"
    }
    return ExportRegisterRow(
        serialNumber = entry.serialNumber.trim().ifBlank { "—" },
        date = dateStr,
        farmerName = entry.farmerName.trim().ifBlank { "Farmer" },
        phone = entry.contactNumber.trim(),
        village = entry.farmerAddress.trim(),
        serviceOrSubTab = "Garden Planning",
        detailsAndQty = details,
        totalAmount = total,
        paidAmount = entry.amountPaid,
        dueAmount = due,
        status = statusStr
    )
}

private fun escapeCsvField(value: String): String {
    val clean = value.replace("\r\n", " ").replace("\n", " ").replace("\r", " ")
    return if (clean.contains(',') || clean.contains('"')) {
        "\"${clean.replace("\"", "\"\"")}\""
    } else {
        clean
    }
}

private fun sanitizeFileName(raw: String): String =
    raw.lowercase(Locale.US)
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifBlank { "register" }

private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
    val tp = TextPaint(paint)
    return TextUtils.ellipsize(text, tp, maxWidth.coerceAtLeast(8f), TextUtils.TruncateAt.END).toString()
}

private fun shareExportFile(
    context: Context,
    file: File,
    mimeType: String,
    subject: String
) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}

internal suspend fun generateAndShareRegisterPdf(
    context: Context,
    businessInfo: BusinessInfo,
    bookTitle: String,
    filterLabel: String,
    rows: List<ExportRegisterRow>,
    filePrefix: String = "booking_register"
): Boolean {
    if (rows.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No records to export", Toast.LENGTH_SHORT).show()
        }
        return false
    }

    val pdfFile = withContext(Dispatchers.IO) {
        val pageWidth = 595
        val pageHeight = 842
        val marginX = 28f
        val contentWidth = pageWidth - marginX * 2f

        val colWidths = floatArrayOf(58f, 134f, 162f, 62f, 62f, 61f) // sum = 539f
        val colHeaders = arrayOf("Serial No.", "Farmer & Village", "Details / Qty", "Total", "Paid", "Due")
        val colLeft = FloatArray(colWidths.size)
        var accX = marginX
        for (i in colWidths.indices) {
            colLeft[i] = accX
            accX += colWidths[i]
        }

        val totalAmount = rows.sumOf { it.totalAmount }
        val totalPaid = rows.sumOf { it.paidAmount }
        val totalDue = rows.sumOf { it.dueAmount }
        val generatedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val brandName = businessInfo.businessName.trim().ifBlank { "BAAGBAAN BOI" }
        val brandPhone = businessInfo.contactNumbers.firstOrNull()?.trim().orEmpty()

        val brandColor = AndroidColor.rgb(16, 108, 72)
        val darkText = AndroidColor.rgb(15, 23, 42)
        val mutedText = AndroidColor.rgb(71, 85, 105)
        val emeraldText = AndroidColor.rgb(5, 150, 105)
        val redText = AndroidColor.rgb(220, 38, 38)
        val zebraBg = AndroidColor.rgb(248, 250, 252)
        val headerRowBg = AndroidColor.rgb(236, 253, 245)
        val dividerColor = AndroidColor.rgb(226, 232, 240)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(209, 250, 229)
            textSize = 8.8f
        }
        val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brandColor
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 7.8f
        }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 7.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellMutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 6.9f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 7.2f
        }

        val doc = PdfDocument()
        val rowHeight = 29f
        val rowsStartFirstPage = 162f
        val rowsStartNextPage = 72f
        val bottomLimit = pageHeight - 46f

        val pages = mutableListOf<List<ExportRegisterRow>>()
        var cursor = 0
        val firstPageCap = ((bottomLimit - rowsStartFirstPage - 24f) / rowHeight).toInt().coerceAtLeast(1)
        val nextPageCap = ((bottomLimit - rowsStartNextPage - 24f) / rowHeight).toInt().coerceAtLeast(1)
        while (cursor < rows.size) {
            val cap = if (pages.isEmpty()) firstPageCap else nextPageCap
            val end = (cursor + cap).coerceAtMost(rows.size)
            pages.add(rows.subList(cursor, end))
            cursor = end
        }
        val totalPages = pages.size

        fun drawTableHeader(canvas: Canvas, topY: Float) {
            paint.color = headerRowBg
            paint.style = Paint.Style.FILL
            canvas.drawRect(marginX, topY, pageWidth - marginX, topY + 21f, paint)
            paint.color = brandColor
            paint.strokeWidth = 0.9f
            canvas.drawLine(marginX, topY + 21f, pageWidth - marginX, topY + 21f, paint)
            for (i in colHeaders.indices) {
                val isNum = i >= 3
                thPaint.textAlign = if (isNum) Paint.Align.RIGHT else Paint.Align.LEFT
                val x = if (isNum) colLeft[i] + colWidths[i] - 5f else colLeft[i] + 5f
                canvas.drawText(colHeaders[i], x, topY + 13.5f, thPaint)
            }
        }

        pages.forEachIndexed { pageIdx, pageRows ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIdx + 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            var y: Float

            if (pageIdx == 0) {
                // Branded Header Banner
                paint.color = brandColor
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(RectF(marginX, 24f, pageWidth - marginX, 86f), 8f, 8f, paint)

                titlePaint.textAlign = Paint.Align.LEFT
                canvas.drawText(brandName, marginX + 14f, 46f, titlePaint)
                subtitlePaint.textAlign = Paint.Align.LEFT
                val subLine = if (brandPhone.isNotBlank()) "$bookTitle  •  $brandPhone" else bookTitle
                canvas.drawText(ellipsizeText(subLine, subtitlePaint, contentWidth - 150f), marginX + 14f, 62f, subtitlePaint)
                canvas.drawText("Filter: $filterLabel", marginX + 14f, 75f, subtitlePaint)

                subtitlePaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("REGISTER REPORT", pageWidth - marginX - 14f, 45f, subtitlePaint)
                canvas.drawText(generatedDate, pageWidth - marginX - 14f, 62f, subtitlePaint)

                // KPI Summary Strip
                val kpiTop = 96f
                val kpiH = 42f
                paint.color = zebraBg
                canvas.drawRoundRect(RectF(marginX, kpiTop, pageWidth - marginX, kpiTop + kpiH), 6f, 6f, paint)
                paint.color = dividerColor
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 0.8f
                canvas.drawRoundRect(RectF(marginX, kpiTop, pageWidth - marginX, kpiTop + kpiH), 6f, 6f, paint)
                paint.style = Paint.Style.FILL

                val kpiItems = listOf(
                    Triple("TOTAL RECORDS", rows.size.toString(), darkText),
                    Triple("TOTAL AMOUNT", AppFormatter.formatMoneyWhole(totalAmount), darkText),
                    Triple("RECEIVED", AppFormatter.formatMoneyWhole(totalPaid), emeraldText),
                    Triple("PENDING DUE", AppFormatter.formatMoneyWhole(totalDue), if (totalDue > 0.01) redText else emeraldText)
                )
                val segW = contentWidth / kpiItems.size
                kpiItems.forEachIndexed { idx, (label, value, color) ->
                    val segX = marginX + idx * segW
                    if (idx > 0) {
                        paint.color = dividerColor
                        canvas.drawLine(segX, kpiTop + 7f, segX, kpiTop + kpiH - 7f, paint)
                    }
                    kpiLabelPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(label, segX + 10f, kpiTop + 15f, kpiLabelPaint)
                    kpiValuePaint.color = color
                    kpiValuePaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(ellipsizeText(value, kpiValuePaint, segW - 14f), segX + 10f, kpiTop + 32f, kpiValuePaint)
                }

                y = rowsStartFirstPage - 21f
                drawTableHeader(canvas, y)
                y = rowsStartFirstPage
            } else {
                // Continuation Header
                cellBoldPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("$brandName — $bookTitle (cont.)", marginX, 34f, cellBoldPaint)
                footerPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Filter: $filterLabel", pageWidth - marginX, 34f, footerPaint)
                y = rowsStartNextPage - 21f
                drawTableHeader(canvas, y)
                y = rowsStartNextPage
            }

            pageRows.forEachIndexed { rowIdx, row ->
                if (rowIdx % 2 == 1) {
                    paint.color = zebraBg
                    paint.style = Paint.Style.FILL
                    canvas.drawRect(marginX, y, pageWidth - marginX, y + rowHeight, paint)
                }

                // Serial + Date
                cellBoldPaint.color = darkText
                cellBoldPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(ellipsizeText(row.serialNumber, cellBoldPaint, colWidths[0] - 8f), colLeft[0] + 5f, y + 12f, cellBoldPaint)
                cellMutedPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(ellipsizeText(row.date, cellMutedPaint, colWidths[0] - 8f), colLeft[0] + 5f, y + 22f, cellMutedPaint)

                // Farmer & Village
                canvas.drawText(ellipsizeText(row.farmerName, cellBoldPaint, colWidths[1] - 8f), colLeft[1] + 5f, y + 12f, cellBoldPaint)
                val villagePhone = listOfNotNull(
                    row.village.takeIf { it.isNotBlank() },
                    row.phone.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                canvas.drawText(ellipsizeText(villagePhone, cellMutedPaint, colWidths[1] - 8f), colLeft[1] + 5f, y + 22f, cellMutedPaint)

                // Details / Qty
                cellPaint.color = darkText
                cellPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(ellipsizeText(row.detailsAndQty, cellPaint, colWidths[2] - 8f), colLeft[2] + 5f, y + 12f, cellPaint)
                canvas.drawText(ellipsizeText(row.status, cellMutedPaint, colWidths[2] - 8f), colLeft[2] + 5f, y + 22f, cellMutedPaint)

                // Total
                cellPaint.color = darkText
                cellPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(AppFormatter.formatMoneyWhole(row.totalAmount), colLeft[3] + colWidths[3] - 5f, y + 16f, cellPaint)

                // Paid
                cellPaint.color = emeraldText
                canvas.drawText(AppFormatter.formatMoneyWhole(row.paidAmount), colLeft[4] + colWidths[4] - 5f, y + 16f, cellPaint)

                // Due
                cellBoldPaint.color = when {
                    row.status == "Cancelled" -> mutedText
                    row.dueAmount > 0.01 -> redText
                    else -> emeraldText
                }
                cellBoldPaint.textAlign = Paint.Align.RIGHT
                val dueLabel = when {
                    row.status == "Cancelled" -> "Cancelled"
                    row.dueAmount > 0.01 -> AppFormatter.formatMoneyWhole(row.dueAmount)
                    else -> "Paid"
                }
                canvas.drawText(dueLabel, colLeft[5] + colWidths[5] - 5f, y + 16f, cellBoldPaint)

                paint.color = dividerColor
                paint.strokeWidth = 0.5f
                canvas.drawLine(marginX, y + rowHeight, pageWidth - marginX, y + rowHeight, paint)
                y += rowHeight
            }

            // Totals Row on Last Page
            if (pageIdx == totalPages - 1) {
                paint.color = headerRowBg
                paint.style = Paint.Style.FILL
                canvas.drawRect(marginX, y, pageWidth - marginX, y + 22f, paint)
                cellBoldPaint.color = brandColor
                cellBoldPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("TOTAL (${rows.size} records)", colLeft[0] + 5f, y + 14.5f, cellBoldPaint)
                cellBoldPaint.textAlign = Paint.Align.RIGHT
                cellBoldPaint.color = darkText
                canvas.drawText(AppFormatter.formatMoneyWhole(totalAmount), colLeft[3] + colWidths[3] - 5f, y + 14.5f, cellBoldPaint)
                cellBoldPaint.color = emeraldText
                canvas.drawText(AppFormatter.formatMoneyWhole(totalPaid), colLeft[4] + colWidths[4] - 5f, y + 14.5f, cellBoldPaint)
                cellBoldPaint.color = if (totalDue > 0.01) redText else emeraldText
                canvas.drawText(AppFormatter.formatMoneyWhole(totalDue), colLeft[5] + colWidths[5] - 5f, y + 14.5f, cellBoldPaint)
            }

            // Footer
            footerPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("Generated by $brandName", marginX, pageHeight - 20f, footerPaint)
            footerPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Page ${pageIdx + 1} of $totalPages", pageWidth - marginX, pageHeight - 20f, footerPaint)

            doc.finishPage(page)
        }

        val outDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(outDir, "${sanitizeFileName(filePrefix)}_${stamp}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }

    return try {
        shareExportFile(context, pdfFile, "application/pdf", "$bookTitle PDF Register")
        true
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Unable to share PDF: ${e.message ?: "error"}", Toast.LENGTH_SHORT).show()
        }
        false
    }
}

internal suspend fun generateAndShareRegisterCsv(
    context: Context,
    bookTitle: String,
    rows: List<ExportRegisterRow>,
    filePrefix: String = "booking_register"
): Boolean {
    if (rows.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No records to export", Toast.LENGTH_SHORT).show()
        }
        return false
    }

    val csvFile = withContext(Dispatchers.IO) {
        val sb = StringBuilder()
        // UTF-8 BOM for clean Excel opening
        sb.append('\uFEFF')
        sb.appendLine(
            listOf(
                "Serial No.",
                "Date",
                "Farmer Name",
                "Phone",
                "Village",
                "Service/Sub-Tab",
                "Varieties/Details",
                "Total Amount",
                "Paid Amount",
                "Due Amount",
                "Status"
            ).joinToString(",") { escapeCsvField(it) }
        )
        rows.forEach { row ->
            sb.appendLine(
                listOf(
                    row.serialNumber,
                    row.date,
                    row.farmerName,
                    row.phone,
                    row.village,
                    row.serviceOrSubTab,
                    row.detailsAndQty,
                    String.format(Locale.US, "%.2f", row.totalAmount),
                    String.format(Locale.US, "%.2f", row.paidAmount),
                    String.format(Locale.US, "%.2f", row.dueAmount),
                    row.status
                ).joinToString(",") { escapeCsvField(it) }
            )
        }
        val outDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(outDir, "${sanitizeFileName(filePrefix)}_${stamp}.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        file
    }

    return try {
        shareExportFile(context, csvFile, "text/csv", "$bookTitle CSV Export")
        true
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Unable to share CSV: ${e.message ?: "error"}", Toast.LENGTH_SHORT).show()
        }
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecordsExportActionSheet(
    bookTitle: String,
    recordCount: Int,
    activeFilterLabel: String,
    isExporting: Boolean,
    onDismiss: () -> Unit,
    onShareTextSummary: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = isAppInDarkMode()
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val accent = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = { if (!isExporting) onDismiss() },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Export & Share Register",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$bookTitle · $recordCount record${if (recordCount == 1) "" else "s"} ($activeFilterLabel)",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isExporting) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Preparing export file...",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                ExportActionRow(
                    icon = Icons.Rounded.Description,
                    iconTint = accent,
                    title = "Share Text Summary",
                    subtitle = "Plain-text summary for WhatsApp or SMS",
                    onClick = onShareTextSummary,
                    testTag = "export_option_text"
                )
                ExportActionRow(
                    icon = Icons.Rounded.PictureAsPdf,
                    iconTint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                    title = "Export Register PDF",
                    subtitle = "Branded A4 table with totals & KPI header",
                    onClick = onExportPdf,
                    testTag = "export_option_pdf"
                )
                ExportActionRow(
                    icon = Icons.Rounded.TableChart,
                    iconTint = emerald,
                    title = "Export CSV (Excel)",
                    subtitle = "Spreadsheet-ready file with all columns",
                    onClick = onExportCsv,
                    testTag = "export_option_csv"
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
            TextButton(
                onClick = onDismiss,
                enabled = !isExporting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Cancel", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExportActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ThemedIcon(
                imageVector = Icons.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun RecordsSmartFilterStrip(
    activeStatusKey: String,
    counts: RecordsQuickStatusCounts,
    onSelectStatusKey: (String) -> Unit,
    dateRangeFilter: RecordsDateRangeFilter,
    onCycleDateRange: () -> Unit,
    sortOrder: RecordsSortOrder,
    onCycleSort: () -> Unit,
    isCompactView: Boolean,
    onToggleViewDensity: () -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    includeTrellisChip: Boolean = false,
    testTagPrefix: String = "records",
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val visLevel = LocalFontVisibilityLevel.current
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val red = if (isDark || isAmoled) Color(0xFFF87171) else Color(0xFFDC2626)

    val statusChips = remember(counts, isDark, isAmoled, accentColor, includeTrellisChip) {
        buildList {
            add(Triple("All Records", "All (${counts.all})", accentColor))
            add(Triple("Pending", "Pending Due (${counts.pendingDue})", red))
            add(Triple("Advance Paid", "Partial (${counts.partial})", amber))
            add(Triple("Fully Paid", "Paid (${counts.paid})", emerald))
            if (counts.received > 0) {
                add(Triple("Received", "Received (${counts.received})", if (isDark || isAmoled) Color(0xFF22D3EE) else Color(0xFF0891B2)))
            }
            if (includeTrellisChip && counts.trellisCompleted > 0) {
                add(Triple("Trellis Comp.", "Trellis Comp. (${counts.trellisCompleted})", emerald))
            }
            if (counts.cancelled > 0) {
                add(Triple("Cancelled", "Cancelled (${counts.cancelled})", if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)))
            }
        }
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        // Payment Status Pills with live counts
        items(statusChips, key = { "${testTagPrefix}_${it.first}" }) { (key, label, chipColor) ->
            val isSelected = activeStatusKey == key
            val bgColor by animateColorAsState(
                targetValue = when {
                    isSelected -> accentColor
                    isAmoled -> Color(0xFF1A1A1E)
                    isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                    else -> Color.White
                },
                animationSpec = tween(140),
                label = "${testTagPrefix}_status_bg_$key"
            )
            val fgColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
            val borderColor = if (isSelected) {
                accentColor
            } else {
                chipColor.copy(alpha = if (isDark || isAmoled) 0.42f else 0.35f)
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = bgColor,
                border = BorderStroke(0.85.dp, borderColor),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onSelectStatusKey(key)
                    }
                    .testTag("${testTagPrefix}_status_chip_${key.lowercase(Locale.ROOT).replace(" ", "_").replace(".", "")}")
            ) {
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = boostTextWeight(if (isSelected) FontWeight.Bold else FontWeight.SemiBold, visLevel),
                    color = fgColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                )
            }
        }

        // Quick Date Range Pill
        item(key = "${testTagPrefix}_date_range_pill") {
            val isActive = dateRangeFilter != RecordsDateRangeFilter.ALL_TIME
            val pillBg = when {
                isActive -> accentColor
                isAmoled -> Color(0xFF1A1A1E)
                isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> Color.White
            }
            val pillFg = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface
            val pillBorder = if (isActive) {
                accentColor
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.38f else 0.55f)
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(0.85.dp, pillBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onCycleDateRange()
                    }
                    .testTag("${testTagPrefix}_date_range_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Filter by date range",
                        tint = if (isActive) Color.White else accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = dateRangeFilter.label,
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, visLevel),
                        color = pillFg,
                        maxLines = 1
                    )
                }
            }
        }

        // Sort Cycle Pill
        item(key = "${testTagPrefix}_sort_cycle_pill") {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                border = BorderStroke(0.85.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onCycleSort()
                    }
                    .testTag("${testTagPrefix}_sort_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Sort records",
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = sortOrder.label,
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, visLevel),
                        color = accentColor,
                        maxLines = 1
                    )
                }
            }
        }

        // View Density Toggle Pill
        item(key = "${testTagPrefix}_density_toggle_pill") {
            val pillBg = when {
                isCompactView -> accentColor
                isAmoled -> Color(0xFF1A1A1E)
                isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> Color.White
            }
            val pillFg = if (isCompactView) Color.White else MaterialTheme.colorScheme.onSurface
            val pillBorder = if (isCompactView) {
                accentColor
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.35f else 0.55f)
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(0.75.dp, pillBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        onToggleViewDensity()
                    }
                    .testTag("${testTagPrefix}_density_toggle_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = if (isCompactView) Icons.Rounded.ViewHeadline else Icons.Rounded.ViewAgenda,
                        contentDescription = if (isCompactView) "Compact Row View" else "Detailed Card View",
                        tint = pillFg,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isCompactView) "Compact" else "Cards",
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(FontWeight.SemiBold, visLevel),
                        color = pillFg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun BulkMarkPaidConfirmationDialog(
    selectedCount: Int,
    pendingAmount: Double,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    testTagPrefix: String = "multi_select"
) {
    val isDark = isAppInDarkMode()
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = emerald,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Mark $selectedCount booking${if (selectedCount == 1) "" else "s"} Paid?",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (pendingAmount > 0.01) {
                        "This will settle ${AppFormatter.formatMoneyWhole(pendingAmount)} across the selected booking${if (selectedCount == 1) "" else "s"} and mark balance as ₹0."
                    } else {
                        "All selected bookings are already fully settled."
                    },
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = pendingAmount > 0.01,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("${testTagPrefix}_confirm_mark_paid_button")
            ) {
                Text("Mark Paid", fontWeight = FontWeight.Bold)
            }
        }
    )
}
