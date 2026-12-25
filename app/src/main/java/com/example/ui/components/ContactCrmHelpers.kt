package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.BusinessInfo
import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.data.PayFlowParty
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.data.calculateTotalAmount
import com.example.data.parseVarietyLines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val CRM_DATE_FMT = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
}
private val CRM_DATE_TIME_FMT = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
}

enum class ContactCrmFilter(val label: String) {
    ALL("All"),
    PENDING_DUE("Pending Due"),
    REPEAT_BUYERS("Repeat Buyers"),
    RECENT("Recent")
}

enum class ContactSortOrder(val label: String) {
    HIGHEST_DUE("Highest Due"),
    MOST_ORDERS("Most Orders"),
    ALPHA("A–Z");

    fun next(): ContactSortOrder = entries[(ordinal + 1) % entries.size]
}

enum class ProfileTimelineFilter(val label: String) {
    ALL("All"),
    BOOKINGS("Bookings"),
    PAYFLOW("PayFlow")
}

data class OrchardNotesData(
    val orchardInfo: String = "",
    val personalNotes: String = ""
)

sealed interface FarmerTimelineEntry {
    val key: String
    val timestamp: Long
    val dateLabel: String

    data class BookingEntry(
        override val key: String,
        val serviceType: String,
        val serialNumber: String,
        override val dateLabel: String,
        override val timestamp: Long,
        val summary: String,
        val totalAmount: Double,
        val paidAmount: Double,
        val dueAmount: Double,
        val isCancelled: Boolean,
        val paymentStatus: String
    ) : FarmerTimelineEntry

    data class PayFlowEntry(
        override val key: String,
        val type: String,
        override val dateLabel: String,
        override val timestamp: Long,
        val reason: String,
        val paymentMode: String,
        val amount: Double
    ) : FarmerTimelineEntry
}

data class FarmerStatementTotals(
    val bookingsTotal: Double,
    val bookingsPaid: Double,
    val bookingsDue: Double,
    val payFlowGave: Double,
    val payFlowGot: Double,
    val payFlowNet: Double,
    val netPending: Double,
    val payFlowPaidOut: Double = 0.0
)

fun normalizeLast10Digits(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    return if (digits.length > 10) digits.takeLast(10) else digits
}

/**
 * Matches a candidate record/party to a farmer contact using normalized last-10-digit phone
 * when both have non-blank phones, falling back to case-insensitive trimmed name when either
 * phone is blank.
 */
fun matchesFarmerIdentity(
    contactPhone: String,
    contactName: String,
    candidatePhone: String,
    candidateName: String
): Boolean {
    val cPhone = normalizeLast10Digits(contactPhone)
    val rPhone = normalizeLast10Digits(candidatePhone)
    if (cPhone.isNotEmpty() && rPhone.isNotEmpty()) {
        return cPhone == rPhone
    }
    val cName = contactName.trim()
    val rName = candidateName.trim()
    return cName.isNotEmpty() && rName.isNotEmpty() && cName.equals(rName, ignoreCase = true)
}

fun parseOrchardNotes(raw: String): OrchardNotesData {
    if (raw.isBlank()) return OrchardNotesData()
    val lines = raw.replace("\r\n", "\n").split("\n")
    val first = lines.firstOrNull()?.trim().orEmpty()
    return if (first.startsWith("Orchard:", ignoreCase = true)) {
        val orchard = first.substringAfter(":").trim()
        val notes = if (lines.size > 1) lines.drop(1).joinToString("\n").trim() else ""
        OrchardNotesData(orchardInfo = orchard, personalNotes = notes)
    } else {
        OrchardNotesData(orchardInfo = "", personalNotes = raw.trim())
    }
}

fun formatOrchardNotes(orchardInfo: String, personalNotes: String): String {
    val orchard = orchardInfo.trim()
    val notes = personalNotes.trim()
    return when {
        orchard.isNotEmpty() && notes.isNotEmpty() -> "Orchard: $orchard\n$notes"
        orchard.isNotEmpty() -> "Orchard: $orchard"
        else -> notes
    }
}

fun formatRupeesCompact(amount: Double): String {
    val absVal = abs(amount)
    val symbols = DecimalFormatSymbols(Locale("en", "IN"))
    val pattern = if (absVal >= 10000000.0) "#,##,##,##0" else "#,##,##0"
    val formatted = DecimalFormat(pattern, symbols).format(absVal)
    return if (amount < -0.01) "-₹$formatted" else "₹$formatted"
}

fun formatCrmDate(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return CRM_DATE_FMT.get()!!.format(Date(timestamp))
}

fun cropRecordSummary(record: CropRecord): String {
    val lines = parseVarietyLines(record.varietyLinesJson)
    if (lines.isNotEmpty()) {
        val totalPlants = lines.sumOf { it.effectiveQuantity }
        val names = lines.mapNotNull { it.variety.trim().takeIf(String::isNotEmpty) }.distinct()
        val head = when {
            names.isEmpty() -> record.plantVariety.ifBlank { record.serviceType }
            names.size == 1 -> names.first()
            else -> "${names.first()} +${names.size - 1} more"
        }
        return if (totalPlants > 0) "$head • $totalPlants qty" else head
    }
    val variety = record.plantVariety.trim()
    val root = record.rootstock.trim()
    val qtyPart = if (record.quantity > 0) "${record.quantity} qty" else ""
    return listOf(variety, root, qtyPart).filter { it.isNotEmpty() }.joinToString(" • ")
        .ifBlank { record.serviceType }
}

fun gardenEntrySummary(entry: GardenPlanningEntry): String {
    val lines = parseVarietyLines(entry.varietyLinesJson)
    val head = when {
        lines.isNotEmpty() -> {
            val names = lines.mapNotNull { it.variety.trim().takeIf(String::isNotEmpty) }.distinct()
            if (names.size > 1) "${names.first()} +${names.size - 1} more"
            else names.firstOrNull().orEmpty().ifBlank { entry.plantVariety.ifBlank { entry.plantOrigin } }
        }
        else -> entry.plantVariety.ifBlank { entry.plantOrigin }
    }
    val area = if (entry.totalKanalArea > 0.0) {
        val a = if (entry.totalKanalArea % 1.0 == 0.0) entry.totalKanalArea.toInt().toString()
        else String.format(Locale.US, "%.1f", entry.totalKanalArea)
        "$a Kanal"
    } else ""
    val density = if (entry.plantsPerKanal > 0) "${entry.plantsPerKanal}/K" else ""
    return listOf(head, area, density).filter { it.isNotBlank() }.joinToString(" • ")
        .ifBlank { "Garden Planning" }
}

fun buildFarmerTimeline(
    cropRecords: List<CropRecord>,
    gardenEntries: List<GardenPlanningEntry>,
    payFlowTransactions: List<PayFlowTransaction>
): List<FarmerTimelineEntry> {
    val items = ArrayList<FarmerTimelineEntry>(cropRecords.size + gardenEntries.size + payFlowTransactions.size)

    cropRecords.forEach { rec ->
        val computedTotal = rec.calculateTotalAmount().let { if (it > 0.0) it else rec.amountPaid }
        val due = if (rec.isCancelled) 0.0 else maxOf(0.0, computedTotal - rec.amountPaid)
        items.add(
            FarmerTimelineEntry.BookingEntry(
                key = "crop_${rec.id}",
                serviceType = rec.serviceType.ifBlank { "Booking" },
                serialNumber = rec.serialNumber.ifBlank { "#${rec.id}" },
                dateLabel = rec.bookingDate.ifBlank { formatCrmDate(rec.timestamp) },
                timestamp = rec.timestamp,
                summary = cropRecordSummary(rec),
                totalAmount = computedTotal,
                paidAmount = rec.amountPaid,
                dueAmount = due,
                isCancelled = rec.isCancelled,
                paymentStatus = when {
                    rec.isCancelled -> "Cancelled"
                    rec.isReceived -> "Received"
                    due <= 0.01 && computedTotal > 0.0 -> "Settled"
                    else -> rec.paymentStatus.ifBlank { "Pending" }
                }
            )
        )
    }

    gardenEntries.forEach { entry ->
        val computedTotal = if (entry.totalCost > 0.0) entry.totalCost else entry.amountPaid
        val due = maxOf(0.0, computedTotal - entry.amountPaid)
        items.add(
            FarmerTimelineEntry.BookingEntry(
                key = "garden_${entry.id}",
                serviceType = "Garden Planning",
                serialNumber = entry.serialNumber.ifBlank { "GP-#${entry.id}" },
                dateLabel = entry.bookingDate.ifBlank { formatCrmDate(entry.timestamp) },
                timestamp = entry.timestamp,
                summary = gardenEntrySummary(entry),
                totalAmount = computedTotal,
                paidAmount = entry.amountPaid,
                dueAmount = due,
                isCancelled = false,
                paymentStatus = when {
                    due <= 0.01 && computedTotal > 0.0 -> "Settled"
                    else -> entry.paymentStatus.ifBlank { "Pending" }
                }
            )
        )
    }

    payFlowTransactions.forEach { tx ->
        val ts = if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt
        val normalizedType = tx.type.trim().uppercase(Locale.ROOT)
        val defaultReason = when (normalizedType) {
            PayFlowTxType.PAID -> "Paid Out"
            PayFlowTxType.GOT -> "Received"
            else -> "Lent"
        }
        items.add(
            FarmerTimelineEntry.PayFlowEntry(
                key = "pf_${tx.id}",
                type = normalizedType,
                dateLabel = formatCrmDate(ts),
                timestamp = ts,
                reason = tx.reason.ifBlank { defaultReason },
                paymentMode = tx.paymentMode.ifBlank { "Cash" },
                amount = tx.amount
            )
        )
    }

    return items.sortedByDescending { it.timestamp }
}

fun computeFarmerStatementTotals(
    cropRecords: List<CropRecord>,
    gardenEntries: List<GardenPlanningEntry>,
    payFlowTransactions: List<PayFlowTransaction>
): FarmerStatementTotals {
    var bookingsTotal = 0.0
    var bookingsPaid = 0.0
    cropRecords.forEach { rec ->
        if (!rec.isCancelled) {
            val tot = rec.calculateTotalAmount().let { if (it > 0.0) it else rec.amountPaid }
            bookingsTotal += tot
            bookingsPaid += rec.amountPaid
        }
    }
    gardenEntries.forEach { entry ->
        val tot = if (entry.totalCost > 0.0) entry.totalCost else entry.amountPaid
        bookingsTotal += tot
        bookingsPaid += entry.amountPaid
    }
    val bookingsDue = maxOf(0.0, bookingsTotal - bookingsPaid)
    var payFlowPaidOut = 0.0
    var payFlowGave = 0.0
    var payFlowGot = 0.0
    payFlowTransactions.forEach { tx ->
        when (tx.type.trim().uppercase(Locale.ROOT)) {
            PayFlowTxType.PAID -> payFlowPaidOut += tx.amount
            PayFlowTxType.GAVE -> payFlowGave += tx.amount
            PayFlowTxType.GOT -> payFlowGot += tx.amount
        }
    }
    // PAID transactions are non-returnable and NEVER inflate receivables or combined pending due.
    val payFlowNet = payFlowGave - payFlowGot
    val netPending = bookingsDue + payFlowNet
    return FarmerStatementTotals(
        bookingsTotal = bookingsTotal,
        bookingsPaid = bookingsPaid,
        bookingsDue = bookingsDue,
        payFlowGave = payFlowGave,
        payFlowGot = payFlowGot,
        payFlowNet = payFlowNet,
        netPending = netPending,
        payFlowPaidOut = payFlowPaidOut
    )
}

fun buildFarmerStatementWhatsAppText(
    businessInfo: BusinessInfo,
    farmerName: String,
    farmerPhone: String,
    farmerAddress: String,
    orchardInfo: String,
    timeline: List<FarmerTimelineEntry>,
    totals: FarmerStatementTotals
): String {
    val sb = StringBuilder()
    val today = CRM_DATE_FMT.get()!!.format(Date())
    val displayFarmer = farmerName.ifBlank { "Farmer" }
    sb.appendLine("Asalamualaikum $displayFarmer,")
    sb.appendLine("*${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}*")
    if (businessInfo.tagline.isNotBlank()) sb.appendLine(businessInfo.tagline)
    sb.appendLine("Account Statement • $today")
    sb.appendLine("────────────────────")
    sb.appendLine("*Farmer:* $displayFarmer")
    if (farmerPhone.isNotBlank()) sb.appendLine("*Phone:* $farmerPhone")
    if (farmerAddress.isNotBlank()) sb.appendLine("*Village/Address:* $farmerAddress")
    if (orchardInfo.isNotBlank()) sb.appendLine("*Orchard:* $orchardInfo")
    sb.appendLine()

    val bookings = timeline.filterIsInstance<FarmerTimelineEntry.BookingEntry>()
    if (bookings.isNotEmpty()) {
        sb.appendLine("*BOOKINGS (${bookings.size}):*")
        bookings.forEach { b ->
            val statusTag = if (b.isCancelled) " [CANCELLED]" else ""
            sb.appendLine(
                "• ${b.serviceType} (${b.serialNumber})$statusTag\n" +
                    "  Total: ${formatRupeesCompact(b.totalAmount)} | Paid: ${formatRupeesCompact(b.paidAmount)} | Due: ${formatRupeesCompact(b.dueAmount)}"
            )
        }
        sb.appendLine()
    }

    val pfEntries = timeline.filterIsInstance<FarmerTimelineEntry.PayFlowEntry>()
    if (pfEntries.isNotEmpty()) {
        sb.appendLine("*PAYFLOW LEDGER (${pfEntries.size} entries):*")
        sb.appendLine("• Total Lent: ${formatRupeesCompact(totals.payFlowGave)}")
        sb.appendLine("• Recovered: ${formatRupeesCompact(totals.payFlowGot)}")
        val pfLabel = when {
            totals.payFlowNet > 0.01 -> "To Receive ${formatRupeesCompact(totals.payFlowNet)}"
            totals.payFlowNet < -0.01 -> "To Pay / Credit ${formatRupeesCompact(abs(totals.payFlowNet))}"
            else -> "Settled (₹0)"
        }
        sb.appendLine("• PayFlow Receivables: $pfLabel")
        if (totals.payFlowPaidOut > 0.01) {
            sb.appendLine("• Paid Out (Non-Returnable): ${formatRupeesCompact(totals.payFlowPaidOut)}")
        }
        sb.appendLine()
    }

    if (bookings.isEmpty() && pfEntries.isEmpty()) {
        sb.appendLine("No bookings or ledger transactions recorded yet.")
        sb.appendLine()
    }

    sb.appendLine("────────────────────")
    sb.appendLine("*Total Booked:* ${formatRupeesCompact(totals.bookingsTotal)}")
    sb.appendLine("*Grand Total Paid:* ${formatRupeesCompact(totals.bookingsPaid + totals.payFlowGot)}")
    if (totals.payFlowPaidOut > 0.01) {
        sb.appendLine("*Normal Paid Out (No Return):* ${formatRupeesCompact(totals.payFlowPaidOut)}")
    }
    val pendingLine = when {
        totals.netPending > 0.01 -> "*Net Pending Balance:* ${formatRupeesCompact(totals.netPending)}"
        totals.netPending < -0.01 -> "*Net Advance / Credit:* ${formatRupeesCompact(abs(totals.netPending))}"
        else -> "*Net Pending Balance:* Settled (₹0)"
    }
    sb.appendLine(pendingLine)

    if (businessInfo.contactNumbers.isNotEmpty()) {
        sb.appendLine()
        sb.append("Support: ${businessInfo.contactNumbers.first()}")
    }
    return sb.toString()
}

fun shareStatementOnWhatsApp(
    context: Context,
    phone: String,
    message: String
) {
    val cleanDigits = phone.filter { it.isDigit() }
    val formattedPhone = when {
        cleanDigits.length == 10 -> "91$cleanDigits"
        cleanDigits.length > 10 -> cleanDigits
        else -> ""
    }

    if (formattedPhone.isNotEmpty()) {
        val encoded = try {
            URLEncoder.encode(message, "UTF-8")
        } catch (_: Exception) {
            ""
        }
        val waUri = Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=$encoded")
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Try next package / fallback
            }
        }
    }

    try {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Farmer Statement"))
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to share statement: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

suspend fun generateAndShareFarmerStatementPdf(
    context: Context,
    businessInfo: BusinessInfo,
    farmerName: String,
    farmerPhone: String,
    farmerAddress: String,
    farmerCategory: String,
    orchardInfo: String,
    timeline: List<FarmerTimelineEntry>,
    totals: FarmerStatementTotals
) {
    val pdfResult = withContext(Dispatchers.IO) {
        var document: PdfDocument? = null
        try {
            val pageWidth = 595 // A4 points
            val pageHeight = 842
            val margin = 36f
            val contentWidth = pageWidth - margin * 2f

            document = PdfDocument()
            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.argb(220, 255, 255, 255)
                textSize = 9.5f
            }
            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(27, 94, 32)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(90, 98, 106)
                textSize = 9f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(25, 28, 32)
                textSize = 9.5f
            }
            val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(25, 28, 32)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = AndroidColor.rgb(214, 220, 226)
            }

            val todayStr = CRM_DATE_TIME_FMT.get()!!.format(Date())

            fun drawFooter() {
                canvas.drawLine(margin, pageHeight - 40f, pageWidth - margin, pageHeight - 40f, strokePaint)
                canvas.drawText(
                    "${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} • Account Statement",
                    margin,
                    pageHeight - 25f,
                    labelPaint
                )
                val pText = "Page $pageNumber"
                val pWidth = labelPaint.measureText(pText)
                canvas.drawText(pText, pageWidth - margin - pWidth, pageHeight - 25f, labelPaint)
            }

            fun startNewPage(yStartHeader: String? = null): Float {
                drawFooter()
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                var cy = margin + 8f
                if (!yStartHeader.isNullOrBlank()) {
                    canvas.drawText(yStartHeader, margin, cy, sectionPaint)
                    cy += 16f
                }
                return cy
            }

            fun truncateText(text: String, maxWidth: Float, paint: Paint): String {
                if (paint.measureText(text) <= maxWidth) return text
                var s = text
                while (s.length > 3 && paint.measureText("$s…") > maxWidth) {
                    s = s.dropLast(1)
                }
                return if (s.length < text.length) "$s…" else s
            }

            // 1. Header Banner
            fillPaint.color = AndroidColor.rgb(27, 94, 32)
            canvas.drawRoundRect(RectF(margin, margin, pageWidth - margin, margin + 78f), 10f, 10f, fillPaint)
            canvas.drawText(
                businessInfo.businessName.ifBlank { "BaagBaan Boi" },
                margin + 16f,
                margin + 28f,
                titlePaint
            )
            val tagline = businessInfo.tagline.ifBlank { "Orchard & Nursery Services" }
            canvas.drawText(truncateText(tagline, contentWidth - 180f, subWhitePaint), margin + 16f, margin + 45f, subWhitePaint)
            val bizMeta = listOf(businessInfo.address, businessInfo.contactNumbers.firstOrNull().orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            if (bizMeta.isNotBlank()) {
                canvas.drawText(truncateText(bizMeta, contentWidth - 32f, subWhitePaint), margin + 16f, margin + 62f, subWhitePaint)
            }
            val stmtTag = "STATEMENT"
            val tagW = boldBodyPaint.measureText(stmtTag) + 18f
            fillPaint.color = AndroidColor.argb(46, 255, 255, 255)
            canvas.drawRoundRect(
                RectF(pageWidth - margin - tagW - 14f, margin + 14f, pageWidth - margin - 14f, margin + 34f),
                6f, 6f, fillPaint
            )
            val whiteSmallBold = Paint(subWhitePaint).apply {
                color = AndroidColor.WHITE
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(stmtTag, pageWidth - margin - tagW - 5f, margin + 27f, whiteSmallBold)

            var y = margin + 98f

            // 2. Farmer Info Box
            fillPaint.color = AndroidColor.rgb(245, 247, 250)
            val farmerBoxH = if (orchardInfo.isNotBlank()) 78f else 62f
            canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + farmerBoxH), 8f, 8f, fillPaint)
            canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + farmerBoxH), 8f, 8f, strokePaint)
            canvas.drawText("FARMER DETAILS", margin + 14f, y + 16f, sectionPaint)
            canvas.drawText(
                truncateText(farmerName.ifBlank { "Farmer" }, 260f, boldBodyPaint),
                margin + 14f, y + 32f, boldBodyPaint
            )
            canvas.drawText(
                "Category: ${farmerCategory.ifBlank { "Farmer" }}",
                pageWidth - margin - 150f, y + 16f, labelPaint
            )
            canvas.drawText("Generated: $todayStr", pageWidth - margin - 150f, y + 32f, labelPaint)
            val contactLine = listOf(
                if (farmerPhone.isNotBlank()) "Phone: $farmerPhone" else "Phone: N/A",
                if (farmerAddress.isNotBlank()) "Address: $farmerAddress" else ""
            ).filter { it.isNotBlank() }.joinToString("   |   ")
            canvas.drawText(truncateText(contactLine, contentWidth - 28f, bodyPaint), margin + 14f, y + 48f, bodyPaint)
            if (orchardInfo.isNotBlank()) {
                canvas.drawText(
                    truncateText("Orchard: $orchardInfo", contentWidth - 28f, bodyPaint),
                    margin + 14f, y + 64f, bodyPaint
                )
            }
            y += farmerBoxH + 16f

            // 3. Financial Summary Box (3 columns)
            val colW = (contentWidth - 16f) / 3f
            val boxH = 54f
            val cards = listOf(
                Triple("TOTAL BOOKED", formatRupeesCompact(totals.bookingsTotal), AndroidColor.rgb(25, 28, 32)),
                Triple("TOTAL PAID", formatRupeesCompact(totals.bookingsPaid + totals.payFlowGot), AndroidColor.rgb(27, 94, 32)),
                Triple(
                    if (totals.netPending < -0.01) "NET ADVANCE" else "PENDING BALANCE",
                    formatRupeesCompact(abs(totals.netPending)),
                    if (totals.netPending > 0.01) AndroidColor.rgb(198, 40, 40) else AndroidColor.rgb(27, 94, 32)
                )
            )
            cards.forEachIndexed { idx, (label, value, valueColor) ->
                val left = margin + idx * (colW + 8f)
                fillPaint.color = if (idx == 2 && totals.netPending > 0.01) AndroidColor.rgb(255, 241, 240)
                else AndroidColor.rgb(241, 248, 242)
                canvas.drawRoundRect(RectF(left, y, left + colW, y + boxH), 8f, 8f, fillPaint)
                canvas.drawRoundRect(RectF(left, y, left + colW, y + boxH), 8f, 8f, strokePaint)
                canvas.drawText(label, left + 12f, y + 18f, labelPaint)
                val valPaint = Paint(boldBodyPaint).apply {
                    color = valueColor
                    textSize = 14f
                }
                canvas.drawText(value, left + 12f, y + 39f, valPaint)
            }
            y += boxH + 22f

            // 4. Bookings & PayFlow Timeline Table
            val bookings = timeline.filterIsInstance<FarmerTimelineEntry.BookingEntry>()
            val pfEntries = timeline.filterIsInstance<FarmerTimelineEntry.PayFlowEntry>()

            canvas.drawText("BOOKINGS & SERVICES (${bookings.size})", margin, y, sectionPaint)
            y += 10f
            if (bookings.isEmpty()) {
                y += 14f
                canvas.drawText("No bookings recorded for this farmer.", margin + 4f, y, labelPaint)
                y += 18f
            } else {
                // Table header
                fillPaint.color = AndroidColor.rgb(232, 240, 233)
                canvas.drawRect(margin, y, pageWidth - margin, y + 20f, fillPaint)
                canvas.drawText("Date", margin + 6f, y + 13f, boldBodyPaint)
                canvas.drawText("Service / Serial", margin + 84f, y + 13f, boldBodyPaint)
                canvas.drawText("Summary", margin + 208f, y + 13f, boldBodyPaint)
                canvas.drawText("Total", margin + 358f, y + 13f, boldBodyPaint)
                canvas.drawText("Paid", margin + 416f, y + 13f, boldBodyPaint)
                canvas.drawText("Due", margin + 474f, y + 13f, boldBodyPaint)
                y += 22f

                bookings.forEachIndexed { idx, b ->
                    if (y > pageHeight - 72f) {
                        y = startNewPage("BOOKINGS & SERVICES (cont.)")
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = AndroidColor.rgb(249, 250, 251)
                        canvas.drawRect(margin, y - 2f, pageWidth - margin, y + 18f, fillPaint)
                    }
                    canvas.drawText(truncateText(b.dateLabel, 74f, bodyPaint), margin + 6f, y + 11f, bodyPaint)
                    canvas.drawText(
                        truncateText("${b.serviceType} (${b.serialNumber})", 120f, boldBodyPaint),
                        margin + 84f, y + 11f, boldBodyPaint
                    )
                    canvas.drawText(truncateText(b.summary, 144f, labelPaint), margin + 208f, y + 11f, labelPaint)
                    canvas.drawText(formatRupeesCompact(b.totalAmount), margin + 358f, y + 11f, bodyPaint)
                    canvas.drawText(formatRupeesCompact(b.paidAmount), margin + 416f, y + 11f, bodyPaint)
                    val duePaint = Paint(boldBodyPaint).apply {
                        color = if (b.dueAmount > 0.01) AndroidColor.rgb(198, 40, 40) else AndroidColor.rgb(27, 94, 32)
                    }
                    canvas.drawText(
                        if (b.isCancelled) "CNCL" else formatRupeesCompact(b.dueAmount),
                        margin + 474f, y + 11f, duePaint
                    )
                    y += 20f
                }
            }

            y += 14f
            if (y > pageHeight - 100f) {
                y = startNewPage()
            }
            canvas.drawText("PAYFLOW LEDGER (${pfEntries.size})", margin, y, sectionPaint)
            y += 10f
            if (pfEntries.isNotEmpty()) {
                val udhaarLabel = when {
                    totals.payFlowNet > 0.01 -> "Receivable ${formatRupeesCompact(totals.payFlowNet)}"
                    totals.payFlowNet < -0.01 -> "Payable ${formatRupeesCompact(abs(totals.payFlowNet))}"
                    else -> "Settled (₹0)"
                }
                val pfSummaryLine = buildString {
                    append("PayFlow Receivables (To Receive): $udhaarLabel")
                    if (totals.payFlowPaidOut > 0.01) {
                        append("   •   Paid Out (Non-Returnable): ${formatRupeesCompact(totals.payFlowPaidOut)}")
                    }
                }
                y += 6f
                fillPaint.color = AndroidColor.rgb(238, 242, 255)
                canvas.drawRoundRect(RectF(margin, y - 6f, pageWidth - margin, y + 14f), 4f, 4f, fillPaint)
                canvas.drawText(
                    truncateText(pfSummaryLine, contentWidth - 16f, labelPaint),
                    margin + 8f,
                    y + 7f,
                    Paint(labelPaint).apply {
                        color = AndroidColor.rgb(55, 65, 81)
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                )
                y += 18f
            }
            if (pfEntries.isEmpty()) {
                y += 14f
                canvas.drawText("No PayFlow ledger transactions matched this farmer.", margin + 4f, y, labelPaint)
                y += 18f
            } else {
                fillPaint.color = AndroidColor.rgb(232, 240, 233)
                canvas.drawRect(margin, y, pageWidth - margin, y + 20f, fillPaint)
                canvas.drawText("Date", margin + 6f, y + 13f, boldBodyPaint)
                canvas.drawText("Type", margin + 96f, y + 13f, boldBodyPaint)
                canvas.drawText("Reason / Mode", margin + 196f, y + 13f, boldBodyPaint)
                canvas.drawText("Amount", margin + 440f, y + 13f, boldBodyPaint)
                y += 22f

                pfEntries.forEachIndexed { idx, pf ->
                    if (y > pageHeight - 72f) {
                        y = startNewPage("PAYFLOW LEDGER (cont.)")
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = AndroidColor.rgb(249, 250, 251)
                        canvas.drawRect(margin, y - 2f, pageWidth - margin, y + 18f, fillPaint)
                    }
                    val txType = pf.type.trim().uppercase(Locale.ROOT)
                    canvas.drawText(truncateText(pf.dateLabel, 84f, bodyPaint), margin + 6f, y + 11f, bodyPaint)
                    val (typeLabel, typeColor) = when (txType) {
                        PayFlowTxType.PAID -> "Paid Out" to AndroidColor.rgb(51, 65, 85)
                        PayFlowTxType.GAVE -> "Lent" to AndroidColor.rgb(180, 83, 9)
                        else -> "Received" to AndroidColor.rgb(27, 94, 32)
                    }
                    val typePaint = Paint(boldBodyPaint).apply { color = typeColor }
                    canvas.drawText(typeLabel, margin + 96f, y + 11f, typePaint)
                    canvas.drawText(
                        truncateText("${pf.reason} • ${pf.paymentMode}", 236f, labelPaint),
                        margin + 196f, y + 11f, labelPaint
                    )
                    canvas.drawText(formatRupeesCompact(pf.amount), margin + 440f, y + 11f, typePaint)
                    y += 20f
                }
            }

            // 5. Net Balance Footer Box
            if (y > pageHeight - 96f) {
                y = startNewPage()
            } else {
                y += 12f
            }
            fillPaint.color = if (totals.netPending > 0.01) AndroidColor.rgb(255, 241, 240)
            else AndroidColor.rgb(232, 245, 233)
            canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 36f), 8f, 8f, fillPaint)
            canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 36f), 8f, 8f, strokePaint)
            val footerLabel = when {
                totals.netPending > 0.01 -> "NET PENDING BALANCE"
                totals.netPending < -0.01 -> "NET ADVANCE / CREDIT"
                else -> "ACCOUNT SETTLED"
            }
            val footerColor = if (totals.netPending > 0.01) AndroidColor.rgb(198, 40, 40) else AndroidColor.rgb(27, 94, 32)
            val fBold = Paint(boldBodyPaint).apply {
                color = footerColor
                textSize = 11.5f
            }
            canvas.drawText(footerLabel, margin + 14f, y + 22f, fBold)
            val amtText = formatRupeesCompact(abs(totals.netPending))
            val amtW = fBold.measureText(amtText)
            canvas.drawText(amtText, pageWidth - margin - amtW - 14f, y + 22f, fBold)

            drawFooter()
            document.finishPage(page)

            val safeName = farmerName.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "Farmer" }
            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val outFile = File(dir, "Statement_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try {
                document?.close()
            } catch (_: Exception) {
            }
        }
    }

    withContext(Dispatchers.Main) {
        pdfResult.onSuccess { file ->
            try {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Farmer Statement - $farmerName")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share PDF Statement"))
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to share PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }.onFailure { err ->
            Toast.makeText(context, "Failed to generate PDF: ${err.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

fun findMatchedPayFlowPartiesAndTx(
    contactPhone: String,
    contactName: String,
    parties: List<PayFlowParty>,
    transactions: List<PayFlowTransaction>
): Pair<List<PayFlowParty>, List<PayFlowTransaction>> {
    val matchedParties = parties.filter { p ->
        matchesFarmerIdentity(contactPhone, contactName, p.phone, p.name)
    }
    if (matchedParties.isEmpty()) return emptyList<PayFlowParty>() to emptyList()
    val partyIds = matchedParties.mapTo(HashSet()) { it.id }
    val matchedTx = transactions.filter { it.partyId in partyIds }
    return matchedParties to matchedTx
}

private fun csvEscape(value: String): String {
    val clean = value.replace("\r\n", " ").replace("\n", " ").replace("\r", " ")
    return if (clean.contains(',') || clean.contains('"')) {
        "\"${clean.replace("\"", "\"\"")}\""
    } else {
        clean
    }
}

/**
 * Exports the currently displayed/filtered Contacts CRM farmer list to a CSV file
 * and opens the Android share sheet via FileProvider.
 */
fun exportFarmerContactsCsv(
    context: Context,
    contacts: List<ContactDisplayItem>,
    filterLabel: String
): Boolean {
    if (contacts.isEmpty()) {
        Toast.makeText(context, "No contacts to export in this view", Toast.LENGTH_SHORT).show()
        return false
    }
    return try {
        val sb = StringBuilder()
        sb.appendLine("Farmer Name,Phone,Village/Address,Total Orders,Booking Total,Booking Paid,Booking Due,PayFlow Receivable Due,Combined Net Due,Notes")
        contacts.forEach { item ->
            val bookingDue = maxOf(0.0, item.totalBookedAmount - item.amountPaid)
            val row = listOf(
                csvEscape(item.name),
                csvEscape(item.phone),
                csvEscape(item.address),
                item.orderCount.toString(),
                String.format(Locale.US, "%.2f", item.totalBookedAmount),
                String.format(Locale.US, "%.2f", item.amountPaid),
                String.format(Locale.US, "%.2f", bookingDue),
                String.format(Locale.US, "%.2f", item.payFlowNetBalance),
                String.format(Locale.US, "%.2f", item.netPendingAmount),
                csvEscape(item.notes)
            )
            sb.appendLine(row.joinToString(","))
        }

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val safeFilter = filterLabel.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "All" }
        val outFile = File(dir, "Farmer_Contacts_${safeFilter}_${System.currentTimeMillis()}.csv")
        outFile.writeText(sb.toString(), Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Farmer Contacts CRM ($filterLabel)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export Contacts CSV"))
        true
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to export CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        false
    }
}
