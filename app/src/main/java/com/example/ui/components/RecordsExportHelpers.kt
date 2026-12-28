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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewHeadline
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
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

    fun prev(): RecordsDateRangeFilter {
        val list = entries
        return list[(ordinal - 1 + list.size) % list.size]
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
    val notReceived: Int = 0,
    val deliveryDue: Int = 0,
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

private val cachedDateParsers: List<ThreadLocal<SimpleDateFormat>> = listOf(
    "yyyy-MM-dd",
    "dd/MM/yyyy",
    "d/M/yyyy",
    "dd-MM-yyyy",
    "d MMM yyyy",
    "dd MMM yyyy"
).map { pattern ->
    ThreadLocal.withInitial {
        SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
    }
}

private val cachedShortDayMonthFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("d MMM", Locale.US)
}

internal fun parseBookingDateMillis(bookingDate: String, fallbackTimestamp: Long): Long {
    val trimmed = bookingDate.trim()
    if (trimmed.isNotEmpty()) {
        for (tl in cachedDateParsers) {
            try {
                val parsed = tl.get()?.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
    }
    return fallbackTimestamp
}

internal enum class DeliveryUrgency { NONE, SOON, OVERDUE }

internal fun computeDeliveryUrgency(
    expectedDelivery: String,
    isCancelled: Boolean,
    isReceived: Boolean,
    nowMillis: Long = System.currentTimeMillis()
): DeliveryUrgency {
    if (isCancelled || isReceived || expectedDelivery.isBlank()) return DeliveryUrgency.NONE
    val deliveryMs = parseBookingDateMillis(expectedDelivery, -1L)
    if (deliveryMs <= 0L) return DeliveryUrgency.NONE

    val startOfToday = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val endOfSoonWindow = startOfToday + (8L * 24L * 60L * 60L * 1000L) - 1L
    return when {
        deliveryMs < startOfToday -> DeliveryUrgency.OVERDUE
        deliveryMs <= endOfSoonWindow -> DeliveryUrgency.SOON
        else -> DeliveryUrgency.NONE
    }
}

internal fun matchesVarietyFilter(
    plantVariety: String,
    varietyLinesJson: String,
    targetVariety: String?
): Boolean {
    val target = targetVariety?.trim().orEmpty()
    if (target.isEmpty()) return true
    if (plantVariety.trim().equals(target, ignoreCase = true)) return true
    if (varietyLinesJson.isNotBlank()) {
        val lines = parseVarietyLines(varietyLinesJson)
        if (lines.any { it.variety.trim().equals(target, ignoreCase = true) }) return true
    }
    return false
}

internal fun formatLastPaymentHint(
    paymentHistoryJson: String,
    amountPaid: Double,
    bookingDate: String
): String? {
    if (amountPaid <= 0.01) return null
    val parsed = if (paymentHistoryJson.isNotBlank()) {
        try {
            val arr = org.json.JSONArray(paymentHistoryJson)
            val count = arr.length()
            if (count > 0) {
                var latestDateRaw = ""
                var latestMillis = -1L
                for (i in 0 until count) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val d = obj.optString("date", "").ifBlank { obj.optString("timestamp", "") }
                    val ms = if (d.all { it.isDigit() } && d.length >= 10) {
                        d.toLongOrNull() ?: -1L
                    } else {
                        parseBookingDateMillis(d, -1L)
                    }
                    if (ms >= latestMillis && d.isNotBlank()) {
                        latestMillis = ms
                        latestDateRaw = d
                    }
                }
                val dateLabel = if (latestMillis > 0L) {
                    cachedShortDayMonthFormatter.get()?.format(Date(latestMillis)) ?: ""
                } else {
                    latestDateRaw.take(10)
                }
                val word = if (count == 1) "payment" else "payments"
                if (dateLabel.isNotBlank()) "$count $word • Last: $dateLabel" else "$count $word"
            } else null
        } catch (_: Exception) {
            null
        }
    } else null

    if (parsed != null) return parsed
    val fallbackMs = parseBookingDateMillis(bookingDate, -1L)
    return if (fallbackMs > 0L) {
        val dateLabel = cachedShortDayMonthFormatter.get()?.format(Date(fallbackMs)) ?: ""
        if (dateLabel.isNotBlank()) "1 payment • Last: $dateLabel" else "Advance recorded"
    } else null
}

internal fun buildDirectWhatsAppReminderMessage(
    farmerName: String,
    serialNumber: String,
    totalAmount: Double,
    amountPaid: Double,
    dueAmount: Double,
    varietySummary: String,
    expectedDelivery: String = ""
): String = buildString {
    val cleanName = farmerName.trim().ifBlank { "Farmer" }
    append("Asalamualaikum $cleanName ji, ")
    append("this is a gentle reminder for your booking")
    if (serialNumber.isNotBlank()) append(" #$serialNumber")
    if (varietySummary.isNotBlank()) append(" ($varietySummary)")
    append(". Total: ${AppFormatter.formatMoneyWhole(totalAmount)}, Paid: ${AppFormatter.formatMoneyWhole(amountPaid)}")
    if (dueAmount > 0.01) {
        append(", Pending Balance: ${AppFormatter.formatMoneyWhole(dueAmount)}.")
    } else {
        append(". Payment status: Settled.")
    }
    if (expectedDelivery.isNotBlank()) {
        append(" Expected Delivery: ${AppFormatter.formatDisplayDateString(expectedDelivery)}.")
    }
    append(" JazakAllah.")
}

internal fun gardenEntryToDispatchCropRecord(entry: com.example.data.GardenPlanningEntry): CropRecord {
    val totalPlants = if (entry.varietyLinesJson.isNotBlank()) {
        val lines = parseVarietyLines(entry.varietyLinesJson)
        if (lines.isNotEmpty()) lines.sumOf { it.effectiveQuantity } else Math.round(entry.totalKanalArea * entry.plantsPerKanal).toInt()
    } else {
        Math.round(entry.totalKanalArea * entry.plantsPerKanal).toInt()
    }
    val isCancelled = entry.paymentStatus.equals("Cancelled", ignoreCase = true)
    val isReceived = entry.paymentStatus.equals("Received", ignoreCase = true)
    return CropRecord(
        id = entry.id,
        serialNumber = entry.serialNumber,
        farmerName = entry.farmerName,
        farmerAddress = entry.farmerAddress,
        contactNumber = entry.contactNumber,
        serviceType = "Garden Planning",
        plantVariety = entry.plantVariety,
        rootstock = entry.rootStock,
        feathers = entry.feathers,
        quantity = totalPlants,
        landAreaAcres = entry.totalKanalArea,
        notes = entry.notes,
        amountPaid = entry.amountPaid,
        paymentStatus = entry.paymentStatus,
        bookingDate = entry.bookingDate,
        expectedDelivery = entry.expectedDelivery,
        varietyLinesJson = entry.varietyLinesJson,
        isCancelled = isCancelled,
        isReceived = isReceived
    )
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
    onExportCsv: () -> Unit,
    onOpenVillageDispatch: (() -> Unit)? = null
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
                if (onOpenVillageDispatch != null) {
                    ExportActionRow(
                        icon = Icons.Rounded.LocalShipping,
                        iconTint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                        title = "Village Dispatch & Loading Sheet",
                        subtitle = "Truck loading tally & village-wise pending deliveries",
                        onClick = onOpenVillageDispatch,
                        testTag = "export_option_village_dispatch"
                    )
                }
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
    onPreviousDateRange: (() -> Unit)? = null,
    onPreviousSort: (() -> Unit)? = null,
    includeTrellisChip: Boolean = false,
    availableVillages: List<Pair<String, Int>> = emptyList(),
    selectedVillage: String? = null,
    onSelectVillage: ((String?) -> Unit)? = null,
    testTagPrefix: String = "records",
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val visLevel = LocalFontVisibilityLevel.current
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val red = if (isDark || isAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    var showVillageDropdown by remember { mutableStateOf(false) }

    val statusChips = remember(counts, isDark, isAmoled, accentColor, includeTrellisChip, activeStatusKey) {
        buildList {
            add(Triple("All Records", "All (${counts.all})", accentColor))
            add(Triple("Pending", "Pending Due (${counts.pendingDue})", red))
            add(Triple("Advance Paid", "Partial (${counts.partial})", amber))
            add(Triple("Fully Paid", "Paid (${counts.paid})", emerald))
            if (counts.deliveryDue > 0 || activeStatusKey == "Delivery Due") {
                add(Triple("Delivery Due", "Delivery Due (${counts.deliveryDue})", amber))
            }
            if (counts.notReceived > 0 || activeStatusKey == "Not Received") {
                add(Triple("Not Received", "Not Received (${counts.notReceived})", if (isDark || isAmoled) Color(0xFFFB923C) else Color(0xFFEA580C)))
            }
            if (counts.received > 0 || activeStatusKey == "Received") {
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

    val calmInactiveBg = when {
        isAmoled -> Color(0xFF141416)
        isDark -> Color.White.copy(alpha = 0.07f)
        else -> Color.Black.copy(alpha = 0.04f)
    }
    val calmInactiveBorder = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.Black.copy(alpha = 0.10f)
    }
    val calmInactiveFg = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.84f)
    } else {
        Color(0xFF1E293B)
    }
    val calmInactiveIconTint = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.65f)
    } else {
        Color(0xFF475569)
    }
    val activeAccentFg = if (accentColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        // Payment Status Pills with live counts (calm neutral when inactive, vivid when selected)
        items(statusChips, key = { "${testTagPrefix}_${it.first}" }) { (key, label, chipColor) ->
            val isSelected = activeStatusKey == key
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) chipColor else calmInactiveBg,
                animationSpec = tween(140),
                label = "${testTagPrefix}_status_bg_$key"
            )
            val activeFg = if (chipColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
            val fgColor = if (isSelected) activeFg else calmInactiveFg
            val borderColor = if (isSelected) chipColor else calmInactiveBorder
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = bgColor,
                border = BorderStroke(if (isSelected) 1.dp else 0.75.dp, borderColor),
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
                    fontWeight = boostTextWeight(if (isSelected) FontWeight.Bold else FontWeight.Medium, visLevel),
                    color = fgColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }

        // Village Filter Dropdown Pill
        if (availableVillages.isNotEmpty() && onSelectVillage != null) {
            item(key = "${testTagPrefix}_village_filter_pill") {
                val isVillageActive = !selectedVillage.isNullOrBlank()
                val pillBg = if (isVillageActive) accentColor else calmInactiveBg
                val pillFg = if (isVillageActive) activeAccentFg else calmInactiveFg
                val pillIconTint = if (isVillageActive) activeAccentFg else calmInactiveIconTint
                val pillBorder = if (isVillageActive) accentColor else calmInactiveBorder
                val label = if (isVillageActive) "Village: $selectedVillage" else "Village: All"

                Box {
                    var villageAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                    val villageRecoil = rememberMorphTriggerRecoilController()
                    Surface(
                        onClick = {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            showVillageDropdown = true
                        },
                        shape = RoundedCornerShape(percent = 50),
                        color = pillBg,
                        border = BorderStroke(if (isVillageActive) 1.dp else 0.75.dp, pillBorder),
                        modifier = Modifier
                            .onGloballyPositioned { villageAnchorBounds = it.boundsInWindow() }
                            .morphMenuTriggerRecoil(controller = villageRecoil)
                            .clip(RoundedCornerShape(percent = 50))
                            .testTag("${testTagPrefix}_village_filter_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Filter by village",
                                tint = pillIconTint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = boostTextWeight(if (isVillageActive) FontWeight.Bold else FontWeight.Medium, visLevel),
                                color = pillFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ThemedIcon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = pillIconTint,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    MorphPopupMenu(
                        expanded = showVillageDropdown,
                        anchorBounds = villageAnchorBounds,
                        onDismissRequest = { showVillageDropdown = false },
                        width = 210.dp,
                        triggerRecoil = villageRecoil
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "All Villages",
                                    fontWeight = if (selectedVillage.isNullOrBlank()) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedVillage.isNullOrBlank()) accentColor else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                showVillageDropdown = false
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                onSelectVillage(null)
                            }
                        )
                        availableVillages.forEach { (village, count) ->
                            val isSelected = selectedVillage.equals(village, ignoreCase = true)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$village ($count)",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                onClick = {
                                    showVillageDropdown = false
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    onSelectVillage(village)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Quick Date Range Pill (supports tap + long-press rubber-band drag left/right)
        item(key = "${testTagPrefix}_date_range_pill") {
            val isActive = dateRangeFilter != RecordsDateRangeFilter.ALL_TIME
            val pillBg = if (isActive) accentColor else calmInactiveBg
            val pillFg = if (isActive) activeAccentFg else calmInactiveFg
            val pillIconTint = if (isActive) activeAccentFg else calmInactiveIconTint
            val pillBorder = if (isActive) accentColor else calmInactiveBorder
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(if (isActive) 1.dp else 0.75.dp, pillBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .testTag("${testTagPrefix}_date_range_pill")
            ) {
                RubberTextSwitcher(
                    currentLabel = dateRangeFilter.label,
                    previousLabel = dateRangeFilter.prev().label,
                    nextLabel = dateRangeFilter.next().label,
                    onStepNext = onCycleDateRange,
                    onStepPrevious = onPreviousDateRange ?: onCycleDateRange,
                    textColor = pillFg,
                    textStyle = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(if (isActive) FontWeight.Bold else FontWeight.Medium, visLevel)
                    ),
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    leadingIcon = {
                        ThemedIcon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Filter by date range",
                            tint = pillIconTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }
        }

        // Sort Cycle Pill (calm when at default SERIAL_DESC, highlighted when changed; tap + long-press rubber-band drag)
        item(key = "${testTagPrefix}_sort_cycle_pill") {
            val isSortActive = sortOrder != RecordsSortOrder.SERIAL_DESC
            val sortBg = if (isSortActive) accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f) else calmInactiveBg
            val sortBorder = if (isSortActive) accentColor.copy(alpha = 0.72f) else calmInactiveBorder
            val sortFg = if (isSortActive) accentColor else calmInactiveFg
            val sortIconTint = if (isSortActive) accentColor else calmInactiveIconTint
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = sortBg,
                border = BorderStroke(if (isSortActive) 1.dp else 0.75.dp, sortBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .testTag("${testTagPrefix}_sort_pill")
            ) {
                RubberTextSwitcher(
                    currentLabel = sortOrder.label,
                    previousLabel = sortOrder.prev().label,
                    nextLabel = sortOrder.next().label,
                    onStepNext = onCycleSort,
                    onStepPrevious = onPreviousSort ?: onCycleSort,
                    textColor = sortFg,
                    textStyle = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(if (isSortActive) FontWeight.Bold else FontWeight.Medium, visLevel)
                    ),
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    leadingIcon = {
                        ThemedIcon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Sort records",
                            tint = sortIconTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }
        }

        // View Density Toggle Pill
        item(key = "${testTagPrefix}_density_toggle_pill") {
            val pillBg = if (isCompactView) accentColor else calmInactiveBg
            val pillFg = if (isCompactView) activeAccentFg else calmInactiveFg
            val pillIconTint = if (isCompactView) activeAccentFg else calmInactiveIconTint
            val pillBorder = if (isCompactView) accentColor else calmInactiveBorder
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(if (isCompactView) 1.dp else 0.75.dp, pillBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        onToggleViewDensity()
                    }
                    .testTag("${testTagPrefix}_density_toggle_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = if (isCompactView) Icons.Rounded.ViewHeadline else Icons.Rounded.ViewAgenda,
                        contentDescription = if (isCompactView) "Compact Row View" else "Detailed Card View",
                        tint = pillIconTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isCompactView) "Compact" else "Cards",
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(if (isCompactView) FontWeight.Bold else FontWeight.Medium, visLevel),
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

// ─────────────────────────────────────────────────────────────────────────────
// VILLAGE / ROUTE-WISE DISPATCH & TRUCK LOADING SHEET (PDF + WHATSAPP)
// ─────────────────────────────────────────────────────────────────────────────

private fun normalizeDispatchVillage(raw: String?): String =
    raw.orEmpty().trim().ifBlank { "Unspecified Village" }

private fun isRecordCancelledForDispatch(rec: CropRecord): Boolean =
    rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)

private fun filterPendingDeliveryRecords(
    records: List<CropRecord>,
    selectedVillages: Set<String>
): List<CropRecord> {
    val normSelected = selectedVillages.map { it.trim().lowercase(Locale.ROOT) }.toSet()
    return records.filter { rec ->
        if (isRecordCancelledForDispatch(rec) || rec.isReceived) return@filter false
        if (normSelected.isEmpty()) return@filter true
        normalizeDispatchVillage(rec.farmerAddress).lowercase(Locale.ROOT) in normSelected
    }
}

private fun extractVarietyTallyForRecord(rec: CropRecord): List<Pair<String, Int>> {
    if (rec.varietyLinesJson.isNotBlank()) {
        val parsed = parseVarietyLines(rec.varietyLinesJson)
        if (parsed.isNotEmpty()) {
            return parsed.mapNotNull { line ->
                val qty = if (line.quantity > 0) line.quantity else line.totalPlants
                if (qty <= 0) return@mapNotNull null
                val varName = line.variety.trim().ifBlank { rec.plantVariety.trim().ifBlank { rec.serviceType } }
                val root = line.rootstock.trim().ifBlank { rec.rootstock.trim() }
                val label = if (root.isNotEmpty()) "$varName • $root" else varName
                label to qty
            }
        }
    }
    val qty = rec.countedQuantity()
    if (qty <= 0) return emptyList()
    val varName = rec.plantVariety.trim().ifBlank { rec.serviceType }
    val root = rec.rootstock.trim()
    val label = if (root.isNotEmpty()) "$varName • $root" else varName
    return listOf(label to qty)
}

private fun formatRecordVarietiesCompact(rec: CropRecord): String {
    val pairs = extractVarietyTallyForRecord(rec)
    if (pairs.isEmpty()) {
        val fallback = rec.plantVariety.trim().ifBlank { rec.serviceType }
        return "$fallback (${rec.countedQuantity()})"
    }
    return pairs.joinToString(", ") { (label, qty) -> "$label ($qty)" }
}

private fun postToast(context: Context, message: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}

internal fun exportVillageDispatchSheetPdf(
    context: Context,
    records: List<CropRecord>,
    bookTitle: String,
    selectedVillages: Set<String> = emptySet()
) {
    val pending = filterPendingDeliveryRecords(records, selectedVillages)
    if (pending.isEmpty()) {
        postToast(context, "No pending deliveries found for the selected villages")
        return
    }

    val villageGroups = pending
        .groupBy { normalizeDispatchVillage(it.farmerAddress) }
        .entries
        .sortedWith(
            compareByDescending<Map.Entry<String, List<CropRecord>>> { entry -> entry.value.sumOf { it.countedQuantity() } }
                .thenBy { it.key.lowercase(Locale.ROOT) }
        )

    val varietyTally = linkedMapOf<String, Int>()
    for (rec in pending) {
        for ((label, qty) in extractVarietyTallyForRecord(rec)) {
            varietyTally[label] = (varietyTally[label] ?: 0) + qty
        }
    }
    val sortedTally = varietyTally.entries.sortedByDescending { it.value }

    val totalVillages = villageGroups.size
    val totalFarmers = pending.size
    val totalPlants = pending.sumOf { it.countedQuantity() }
    val totalDue = pending.sumOf { it.calculateRemainingBalance().coerceAtLeast(0.0) }
    val generatedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())

    val pageWidth = 595
    val pageHeight = 842
    val margin = 28f
    val contentWidth = pageWidth - margin * 2f
    val bottomLimit = pageHeight - 38f

    val doc = PdfDocument()
    try {
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(15, 23, 42) }
        val accentBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(5, 150, 105) }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(203, 213, 225)
            textSize = 9.5f
        }
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(241, 245, 249) }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val villageBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(236, 253, 245) }
        val villageTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(6, 95, 70)
            textSize = 9.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowAltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(248, 250, 252) }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 8.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(51, 65, 85)
            textSize = 8.1f
        }
        val duePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(185, 28, 28)
            textSize = 8.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val checkBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(71, 85, 105)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(100, 116, 139)
            textSize = 7.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(148, 163, 184)
            textSize = 7.5f
        }

        fun drawFooter() {
            canvas.drawLine(margin, pageHeight - 28f, pageWidth - margin, pageHeight - 28f, cardBorderPaint)
            canvas.drawText("BaagBaan Boi • Dispatch & Truck Loading Sheet", margin, pageHeight - 16f, footerPaint)
            val pgText = "Page $pageNum"
            canvas.drawText(pgText, pageWidth - margin - footerPaint.measureText(pgText), pageHeight - 16f, footerPaint)
        }

        fun startNextPage() {
            drawFooter()
            doc.finishPage(page)
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            canvas = page.canvas
            y = 32f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > bottomLimit) {
                startNextPage()
            }
        }

        // Branded top banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 66f, headerPaint)
        canvas.drawRect(0f, 66f, pageWidth.toFloat(), 70f, accentBarPaint)
        canvas.drawText("Dispatch & Truck Loading Sheet", margin, 30f, titlePaint)
        val filterSubtitle = if (selectedVillages.isEmpty()) "All Pending Villages" else "${selectedVillages.size} Selected Village${if (selectedVillages.size == 1) "" else "s"}"
        canvas.drawText("$bookTitle  •  $filterSubtitle  •  $generatedDate", margin, 50f, subtitlePaint)
        y = 84f

        // Top Truck Loading Summary Box (4 KPI cells)
        val kpiBoxH = 48f
        val kpiCellW = contentWidth / 4f
        canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + kpiBoxH), 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + kpiBoxH), 8f, 8f, cardBorderPaint)
        val kpis = listOf(
            "VILLAGES" to "$totalVillages",
            "FARMERS TO DELIVER" to "$totalFarmers",
            "TOTAL PLANTS" to AppFormatter.formatNumber(totalPlants),
            "BALANCE DUE" to AppFormatter.formatMoneyWhole(totalDue)
        )
        kpis.forEachIndexed { idx, (label, value) ->
            val cx = margin + idx * kpiCellW + 10f
            if (idx > 0) {
                canvas.drawLine(margin + idx * kpiCellW, y + 8f, margin + idx * kpiCellW, y + kpiBoxH - 8f, cardBorderPaint)
            }
            canvas.drawText(label, cx, y + 18f, kpiLabelPaint)
            canvas.drawText(value, cx, y + 36f, kpiValPaint)
        }
        y += kpiBoxH + 16f

        // Variety-Wise Loading Tally Table
        if (sortedTally.isNotEmpty()) {
            canvas.drawText("Variety-Wise Truck Loading Tally (Sort by Bundle Count)", margin, y, sectionTitlePaint)
            y += 7f
            val tallyRowH = 18f
            val halfW = (contentWidth - 8f) / 2f
            val rowsNeeded = (sortedTally.size + 1) / 2
            for (r in 0 until rowsNeeded) {
                ensureSpace(tallyRowH + 4f)
                for (c in 0..1) {
                    val i = r * 2 + c
                    if (i >= sortedTally.size) break
                    val (label, qty) = sortedTally[i]
                    val x = margin + c * (halfW + 8f)
                    if (r % 2 == 0) {
                        canvas.drawRect(x, y, x + halfW, y + tallyRowH, rowAltPaint)
                    }
                    canvas.drawRect(x, y, x + halfW, y + tallyRowH, cardBorderPaint)
                    val qtyStr = "${AppFormatter.formatNumber(qty)} pcs"
                    val qtyW = cellBoldPaint.measureText(qtyStr)
                    canvas.drawText(ellipsizeText(label, cellPaint, halfW - qtyW - 18f), x + 6f, y + 12f, cellPaint)
                    canvas.drawText(qtyStr, x + halfW - qtyW - 6f, y + 12f, cellBoldPaint)
                }
                y += tallyRowH
            }
            y += 16f
        }

        // Village-by-Village Delivery Manifest
        ensureSpace(28f)
        canvas.drawText("Village-by-Village Delivery Manifest", margin, y, sectionTitlePaint)
        y += 10f

        val colSerialW = 54f
        val colFarmerW = 132f
        val colVarietyW = 200f
        val colDueW = 72f
        val colRecW = contentWidth - colSerialW - colFarmerW - colVarietyW - colDueW

        villageGroups.forEach { (village, list) ->
            val vPlants = list.sumOf { it.countedQuantity() }
            val vDue = list.sumOf { it.calculateRemainingBalance().coerceAtLeast(0.0) }
            ensureSpace(58f)

            // Village header bar
            val vBarH = 22f
            canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + vBarH), 4f, 4f, villageBarPaint)
            canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + vBarH), 4f, 4f, cardBorderPaint)
            canvas.drawText(ellipsizeText(village, villageTextPaint, 220f), margin + 8f, y + 14.5f, villageTextPaint)
            val stats = "${list.size} Farmer${if (list.size == 1) "" else "s"}  •  ${AppFormatter.formatNumber(vPlants)} Plants  •  Due ${AppFormatter.formatMoneyWhole(vDue)}"
            canvas.drawText(stats, margin + contentWidth - villageTextPaint.measureText(stats) - 8f, y + 14.5f, villageTextPaint)
            y += vBarH + 2f

            // Table column headers
            val thH = 15f
            canvas.drawRect(margin, y, margin + contentWidth, y + thH, cardBgPaint)
            var tx = margin + 4f
            canvas.drawText("SERIAL", tx, y + 10.5f, kpiLabelPaint); tx += colSerialW
            canvas.drawText("FARMER & PHONE", tx, y + 10.5f, kpiLabelPaint); tx += colFarmerW
            canvas.drawText("VARIETIES & QTY", tx, y + 10.5f, kpiLabelPaint); tx += colVarietyW
            canvas.drawText("BAL DUE", tx, y + 10.5f, kpiLabelPaint); tx += colDueW
            canvas.drawText("REC'D", tx, y + 10.5f, kpiLabelPaint)
            y += thH

            list.sortedBy { it.serialNumber }.forEachIndexed { idx, rec ->
                val rowH = 26f
                ensureSpace(rowH + 6f)
                if (idx % 2 == 1) {
                    canvas.drawRect(margin, y, margin + contentWidth, y + rowH, rowAltPaint)
                }
                canvas.drawLine(margin, y + rowH, margin + contentWidth, y + rowH, cardBorderPaint)

                var rx = margin + 4f
                canvas.drawText(ellipsizeText("#${rec.serialNumber.ifBlank { "-" }}", cellBoldPaint, colSerialW - 6f), rx, y + 16f, cellBoldPaint)
                rx += colSerialW

                canvas.drawText(ellipsizeText(rec.farmerName.ifBlank { "Unnamed" }, cellBoldPaint, colFarmerW - 8f), rx, y + 11.5f, cellBoldPaint)
                canvas.drawText(ellipsizeText(rec.contactNumber.ifBlank { "-" }, cellPaint, colFarmerW - 8f), rx, y + 21f, cellPaint)
                rx += colFarmerW

                val varText = formatRecordVarietiesCompact(rec)
                canvas.drawText(ellipsizeText(varText, cellPaint, colVarietyW - 8f), rx, y + 15.5f, cellPaint)
                rx += colVarietyW

                val rem = rec.calculateRemainingBalance().coerceAtLeast(0.0)
                val remText = if (rem <= 0.01) "Paid" else AppFormatter.formatMoneyWhole(rem)
                canvas.drawText(remText, rx, y + 15.5f, if (rem > 0.01) duePaint else cellBoldPaint)
                rx += colDueW

                // Printable "[  ] Rec'd" checkbox
                val cbX = rx + 2f
                val cbY = y + 8f
                canvas.drawRect(cbX, cbY, cbX + 10f, cbY + 10f, checkBoxPaint)
                canvas.drawText("Rec'd", cbX + 13f, y + 16f, cellPaint)
                y += rowH
            }
            y += 12f
        }

        drawFooter()
        doc.finishPage(page)

        val outDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(outDir, "${sanitizeFileName(bookTitle)}_dispatch_$stamp.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        Handler(Looper.getMainLooper()).post {
            try {
                shareExportFile(context, file, "application/pdf", "$bookTitle Dispatch & Loading Sheet")
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to share PDF: ${e.message ?: "error"}", Toast.LENGTH_SHORT).show()
            }
        }
    } catch (e: Exception) {
        postToast(context, "Failed to generate Dispatch PDF: ${e.message ?: "error"}")
    } finally {
        doc.close()
    }
}

internal fun buildWhatsAppTruckLoadingText(
    records: List<CropRecord>,
    bookTitle: String,
    selectedVillages: Set<String> = emptySet()
): String {
    val pending = filterPendingDeliveryRecords(records, selectedVillages)
    if (pending.isEmpty()) {
        return "Asalamualaikum, there are currently no pending deliveries to load for $bookTitle."
    }
    val varietyTally = linkedMapOf<String, Int>()
    for (rec in pending) {
        for ((label, qty) in extractVarietyTallyForRecord(rec)) {
            varietyTally[label] = (varietyTally[label] ?: 0) + qty
        }
    }
    val villageGroups = pending
        .groupBy { normalizeDispatchVillage(it.farmerAddress) }
        .entries
        .sortedWith(
            compareByDescending<Map.Entry<String, List<CropRecord>>> { e -> e.value.sumOf { it.countedQuantity() } }
                .thenBy { it.key.lowercase(Locale.ROOT) }
        )

    val totalPlants = pending.sumOf { it.countedQuantity() }
    val totalDue = pending.sumOf { it.calculateRemainingBalance().coerceAtLeast(0.0) }

    return buildString {
        appendLine("Asalamualaikum,")
        appendLine("*Truck Loading & Dispatch List — $bookTitle*")
        if (selectedVillages.isNotEmpty()) {
            appendLine("Selected Villages: ${selectedVillages.joinToString(", ")}")
        }
        appendLine()
        appendLine("*Variety-Wise Loading Tally:*")
        varietyTally.entries.sortedByDescending { it.value }.forEachIndexed { idx, (label, qty) ->
            appendLine("${idx + 1}. $label — *${AppFormatter.formatNumber(qty)} pcs*")
        }
        appendLine()
        appendLine("*Village-Wise Delivery Counts:*")
        villageGroups.forEach { (village, list) ->
            val vPlants = list.sumOf { it.countedQuantity() }
            val vDue = list.sumOf { it.calculateRemainingBalance().coerceAtLeast(0.0) }
            appendLine("• *$village*: ${list.size} farmer${if (list.size == 1) "" else "s"}, ${AppFormatter.formatNumber(vPlants)} plants (Due ${AppFormatter.formatMoneyWhole(vDue)})")
        }
        appendLine()
        appendLine("*Grand Total:* ${villageGroups.size} villages · ${pending.size} farmers · *${AppFormatter.formatNumber(totalPlants)} plants* · Due ${AppFormatter.formatMoneyWhole(totalDue)}")
    }.trim()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun VillageDispatchFilterSheet(
    records: List<CropRecord>,
    bookTitle: String,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isGenerating by remember { mutableStateOf(false) }

    val pendingAll = remember(records) { filterPendingDeliveryRecords(records, emptySet()) }
    val villageStats = remember(pendingAll) {
        pendingAll
            .groupBy { normalizeDispatchVillage(it.farmerAddress) }
            .map { (village, list) ->
                Triple(village, list.size, list.sumOf { it.countedQuantity() })
            }
            .sortedWith(compareByDescending<Triple<String, Int, Int>> { it.third }.thenBy { it.first.lowercase(Locale.ROOT) })
    }
    var selectedVillages by remember { mutableStateOf<Set<String>>(emptySet()) }
    val filteredCount = remember(pendingAll, selectedVillages) {
        val list = filterPendingDeliveryRecords(pendingAll, selectedVillages)
        list.size to list.sumOf { it.countedQuantity() }
    }

    val sheetBg = when {
        isAmoled -> Color(0xFF0C0C0E)
        isDark -> Color(0xFF151922)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)

    ModalBottomSheet(
        onDismissRequest = { if (!isGenerating) onDismiss() },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
        containerColor = sheetBg,
        modifier = Modifier.testTag("village_dispatch_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Village Dispatch Sheet",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${filteredCount.first} pending farmer${if (filteredCount.first == 1) "" else "s"} · ${AppFormatter.formatNumber(filteredCount.second)} plants",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { if (!isGenerating) onDismiss() }) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (villageStats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "All bookings in this book are delivered or cancelled!",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val allSelected = selectedVillages.isEmpty()
                        Surface(
                            shape = CircleShape,
                            color = if (allSelected) accentColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                0.75.dp,
                                if (allSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    selectedVillages = emptySet()
                                }
                                .testTag("dispatch_village_all")
                        ) {
                            Text(
                                text = "All Villages (${pendingAll.sumOf { it.countedQuantity() }})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                            )
                        }

                        villageStats.forEach { (village, farmerCount, plantTotal) ->
                            val isSelected = village in selectedVillages
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(
                                    0.75.dp,
                                    if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedVillages = if (isSelected) selectedVillages - village else selectedVillages + village
                                    }
                                    .testTag("dispatch_village_chip_$village")
                            ) {
                                Text(
                                    text = "$village · $plantTotal ($farmerCount)",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isGenerating) return@Button
                        isGenerating = true
                        haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                        val snapshot = pendingAll.toList()
                        val sel = selectedVillages.toSet()
                        scope.launch {
                            kotlinx.coroutines.withContext(Dispatchers.IO) {
                                exportVillageDispatchSheetPdf(
                                    context = context,
                                    records = snapshot,
                                    bookTitle = bookTitle,
                                    selectedVillages = sel
                                )
                            }
                            isGenerating = false
                            onDismiss()
                        }
                    },
                    enabled = !isGenerating && filteredCount.first > 0,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("dispatch_generate_pdf_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Generating PDF...", fontWeight = FontWeight.Bold)
                    } else {
                        ThemedIcon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Dispatch PDF", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                        val msg = buildWhatsAppTruckLoadingText(pendingAll, bookTitle, selectedVillages)
                        shareTextPlain(context, "$bookTitle Truck Loading List", msg)
                        onDismiss()
                    },
                    enabled = !isGenerating && filteredCount.first > 0,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f),
                        contentColor = emerald
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("dispatch_share_whatsapp_button")
                ) {
                    ThemedIcon(Icons.Rounded.Share, contentDescription = null, tint = emerald, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Driver Loading List (WhatsApp)", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

internal data class ActiveFilterChipItem(
    val key: String,
    val label: String,
    val onRemove: () -> Unit
)

@Composable
internal fun ActiveFilterSummaryStrip(
    chips: List<ActiveFilterChipItem>,
    resultCount: Int,
    onClearAll: () -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: com.kyant.backdrop.Backdrop? = null,
    testTagPrefix: String = "records",
    modifier: Modifier = Modifier
) {
    if (chips.isEmpty()) return
    val haptics = rememberHaptics()
    val stripShape = RoundedCornerShape(14.dp)
    val summaryText = remember(chips, resultCount) {
        val names = chips.joinToString(" • ") { it.label }
        "Filtered: $names ($resultCount)"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = stripShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = accentColor.copy(alpha = 0.35f),
                activeBorderWidthDp = 0.85f
            )
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag("${testTagPrefix}_active_filter_strip"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = summaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f),
                border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.38f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onClearAll()
                    }
                    .testTag("${testTagPrefix}_clear_all_filters")
            ) {
                Text(
                    text = "× Clear All",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(chips, key = { "${testTagPrefix}_af_${it.key}" }) { chip ->
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f),
                    border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.32f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            chip.onRemove()
                        }
                        .testTag("${testTagPrefix}_active_chip_${chip.key}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = chip.label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        ThemedIcon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove ${chip.label} filter",
                            tint = accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}
