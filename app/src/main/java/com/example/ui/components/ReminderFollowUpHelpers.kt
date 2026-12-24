package com.example.ui.components

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.BusinessInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Lightweight SharedPreferences store for snoozing Payment Reminders without Room schema changes.
 */
object ReminderSnoozePreferences {
    private const val PREFS_NAME = "baagbaan_reminder_snooze_prefs"
    private const val KEY_PREFIX = "snooze_until_"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun keyFor(source: String, id: Long): String = "${source}_$id"

    fun getSnoozeUntilMillis(context: Context, key: String): Long {
        return prefs(context).getLong("$KEY_PREFIX$key", 0L)
    }

    fun getAllActiveSnoozes(context: Context): Map<String, Long> {
        val now = System.currentTimeMillis()
        val result = mutableMapOf<String, Long>()
        prefs(context).all.forEach { (k, v) ->
            if (k.startsWith(KEY_PREFIX) && v is Long && v > now) {
                result[k.removePrefix(KEY_PREFIX)] = v
            }
        }
        return result
    }

    fun snoozeForDays(context: Context, key: String, days: Int): Long {
        val until = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(days.toLong().coerceAtLeast(1))
        prefs(context).edit().putLong("$KEY_PREFIX$key", until).apply()
        return until
    }

    fun clearSnooze(context: Context, key: String) {
        prefs(context).edit().remove("$KEY_PREFIX$key").apply()
    }
}

/**
 * Lightweight SharedPreferences store for Seasonal task completion checkmarks keyed by year + task ID.
 * Zero Room database schema changes required.
 */
object SeasonalCompletionPreferences {
    private const val PREFS_NAME = "baagbaan_seasonal_completion_prefs"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    private fun keyFor(taskId: String, year: Int): String = "done_${year}_$taskId"

    fun getCompletedTaskIdsForYear(context: Context, year: Int = currentYear()): Set<String> {
        val prefix = "done_${year}_"
        val out = mutableSetOf<String>()
        prefs(context).all.forEach { (k, v) ->
            if (k.startsWith(prefix) && v == true) {
                out.add(k.removePrefix(prefix))
            }
        }
        return out
    }

    fun setCompleted(context: Context, taskId: String, completed: Boolean, year: Int = currentYear()) {
        val editor = prefs(context).edit()
        if (completed) {
            editor.putBoolean(keyFor(taskId, year), true)
        } else {
            editor.remove(keyFor(taskId, year))
        }
        editor.apply()
    }
}

enum class DuePriorityBucket(val label: String) {
    OVERDUE("Overdue"),
    TODAY("Today"),
    UPCOMING("Upcoming")
}

private val REMINDER_DATE_FORMATS = listOf(
    "yyyy-MM-dd",
    "dd/MM/yyyy",
    "dd-MM-yyyy",
    "dd MMM yyyy",
    "dd MMMM yyyy",
    "MM/dd/yyyy",
    "yyyy/MM/dd"
)

internal fun parseBookingDateMillis(rawDate: String): Long? {
    val clean = rawDate.trim()
    if (clean.isEmpty()) return null
    for (pattern in REMINDER_DATE_FORMATS) {
        try {
            val fmt = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
            val parsed = fmt.parse(clean)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
        }
    }
    return null
}

private fun startOfDayMillis(millis: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

internal fun computeDaysPending(bookingDate: String): Int {
    val parsed = parseBookingDateMillis(bookingDate) ?: return 0
    val diffMs = startOfDayMillis(System.currentTimeMillis()) - startOfDayMillis(parsed)
    return TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
}

internal fun computeDuePriorityBucket(bookingDate: String): DuePriorityBucket {
    val parsed = parseBookingDateMillis(bookingDate) ?: return DuePriorityBucket.UPCOMING
    val days = computeDaysPending(bookingDate)
    return when {
        days > 7 -> DuePriorityBucket.OVERDUE
        days == 0 -> DuePriorityBucket.TODAY
        else -> DuePriorityBucket.UPCOMING
    }
}

internal fun formatDaysPendingLabel(daysPending: Int, hasValidDate: Boolean): String {
    if (!hasValidDate) return "Scheduled"
    return when {
        daysPending > 0 -> "${daysPending}d pending"
        daysPending == 0 -> "Today"
        else -> "In ${-daysPending}d"
    }
}

internal suspend fun generateAndSharePendingDuesPdf(
    context: Context,
    items: List<PendingPaymentItem>,
    businessInfo: BusinessInfo,
    filterSummary: String = "Active Due Queue"
) {
    if (items.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No pending dues to export", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val result = withContext(Dispatchers.IO) {
        runCatching {
            val a4W = 595
            val a4H = 842
            val margin = 28f
            val contentWidth = a4W - margin * 2f

            val totalDue = items.sumOf { it.amountDue }
            val totalPaid = items.sumOf { it.amountPaid }
            val overdueCount = items.count { computeDuePriorityBucket(it.bookingDate) == DuePriorityBucket.OVERDUE }
            val uniqueFarmers = items.map { it.farmerName.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }.toSet().size
            val dateStamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val fileStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())

            val pdf = PdfDocument()
            try {
                val bgPaint = Paint().apply { color = AndroidColor.WHITE }
                val bannerPaint = Paint().apply { color = AndroidColor.rgb(127, 29, 29) }
                val kpiBgPaint = Paint().apply { color = AndroidColor.rgb(254, 242, 242) }
                val thBgPaint = Paint().apply { color = AndroidColor.rgb(226, 232, 240) }
                val zebraPaint = Paint().apply { color = AndroidColor.rgb(248, 250, 252) }
                val linePaint = Paint().apply {
                    color = AndroidColor.rgb(203, 213, 225)
                    strokeWidth = 0.7f
                }

                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.WHITE
                    textSize = 15f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(254, 202, 202)
                    textSize = 8.5f
                }
                val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(127, 29, 29)
                    textSize = 7.4f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val kpiValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(15, 23, 42)
                    textSize = 11.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(30, 41, 59)
                    textSize = 7.2f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(30, 41, 59)
                    textSize = 7.4f
                }
                val cellBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(15, 23, 42)
                    textSize = 7.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(100, 116, 139)
                    textSize = 7.2f
                }

                val colWidths = floatArrayOf(
                    contentWidth * 0.22f, // Farmer
                    contentWidth * 0.14f, // Phone
                    contentWidth * 0.15f, // Village / Address
                    contentWidth * 0.14f, // Service / Serial
                    contentWidth * 0.10f, // Priority
                    contentWidth * 0.11f, // Paid
                    contentWidth * 0.14f  // Due Amount
                )
                val headers = listOf("Farmer Name", "Phone", "Village", "Service / #", "Status", "Paid", "Due Amount")
                val colX = FloatArray(colWidths.size)
                var rx = margin
                for (i in colWidths.indices) {
                    colX[i] = rx
                    rx += colWidths[i]
                }

                fun drawHeader(canvas: android.graphics.Canvas, y: Float): Float {
                    canvas.drawRect(margin, y, margin + contentWidth, y + 18f, thBgPaint)
                    headers.forEachIndexed { i, title ->
                        val isRight = i >= 5
                        thPaint.textAlign = if (isRight) Paint.Align.RIGHT else Paint.Align.LEFT
                        val tx = if (isRight) colX[i] + colWidths[i] - 5f else colX[i] + 4f
                        canvas.drawText(title, tx, y + 12f, thPaint)
                    }
                    canvas.drawLine(margin, y + 18f, margin + contentWidth, y + 18f, linePaint)
                    return y + 18f
                }

                var pageNumber = 1
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(a4W, a4H, pageNumber).create())
                var canvas = page.canvas
                canvas.drawRect(0f, 0f, a4W.toFloat(), a4H.toFloat(), bgPaint)

                canvas.drawRoundRect(margin, margin, margin + contentWidth, margin + 54f, 8f, 8f, bannerPaint)
                canvas.drawText(
                    "${businessInfo.businessName.ifBlank { "BAAGBAAN BOI" }.uppercase(Locale.getDefault())} — PENDING DUES",
                    margin + 14f,
                    margin + 23f,
                    titlePaint
                )
                canvas.drawText(
                    "Follow-Up Sheet  •  $filterSummary  •  Generated $dateStamp",
                    margin + 14f,
                    margin + 39f,
                    subTitlePaint
                )

                var y = margin + 64f
                val gap = 8f
                val kpiW = (contentWidth - gap * 3f) / 4f
                listOf(
                    "TOTAL PENDING DUE" to AppFormatter.formatMoneyWhole(totalDue),
                    "COLLECTED SO FAR" to AppFormatter.formatMoneyWhole(totalPaid),
                    "PENDING FARMERS" to "$uniqueFarmers (${items.size} accts)",
                    "OVERDUE (>7 DAYS)" to "$overdueCount"
                ).forEachIndexed { idx, (label, value) ->
                    val left = margin + idx * (kpiW + gap)
                    canvas.drawRoundRect(left, y, left + kpiW, y + 38f, 6f, 6f, kpiBgPaint)
                    canvas.drawText(label, left + 8f, y + 14f, kpiLabelPaint)
                    canvas.drawText(value, left + 8f, y + 29f, kpiValPaint)
                }

                y += 48f
                y = drawHeader(canvas, y)
                val rowH = 21f
                val maxY = a4H - 36f

                items.forEachIndexed { idx, item ->
                    if (y + rowH > maxY) {
                        canvas.drawText("Page $pageNumber  •  ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}", margin, a4H - 16f, footerPaint)
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(a4W, a4H, pageNumber).create())
                        canvas = page.canvas
                        canvas.drawRect(0f, 0f, a4W.toFloat(), a4H.toFloat(), bgPaint)
                        y = margin
                        y = drawHeader(canvas, y)
                    }
                    if (idx % 2 == 1) {
                        canvas.drawRect(margin, y, margin + contentWidth, y + rowH, zebraPaint)
                    }

                    val bucket = computeDuePriorityBucket(item.bookingDate)
                    val days = computeDaysPending(item.bookingDate)
                    val hasValidDate = parseBookingDateMillis(item.bookingDate) != null
                    val priorityLabel = when (bucket) {
                        DuePriorityBucket.OVERDUE -> if (hasValidDate) "OVR ${days}d" else "OVERDUE"
                        DuePriorityBucket.TODAY -> "TODAY"
                        DuePriorityBucket.UPCOMING -> if (hasValidDate && days > 0) "${days}d" else "OPEN"
                    }
                    val priorityColor = when (bucket) {
                        DuePriorityBucket.OVERDUE -> AndroidColor.rgb(220, 38, 38)
                        DuePriorityBucket.TODAY -> AndroidColor.rgb(217, 119, 6)
                        DuePriorityBucket.UPCOMING -> AndroidColor.rgb(37, 99, 235)
                    }

                    cellBoldPaint.textAlign = Paint.Align.LEFT
                    cellPaint.textAlign = Paint.Align.LEFT

                    val name = TextUtils.ellipsize(item.farmerName.ifBlank { "Unknown Farmer" }, cellBoldPaint, colWidths[0] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(name, colX[0] + 4f, y + 13.5f, cellBoldPaint)

                    val phone = TextUtils.ellipsize(item.contactNumber.ifBlank { "—" }, cellPaint, colWidths[1] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(phone, colX[1] + 4f, y + 13.5f, cellPaint)

                    val village = TextUtils.ellipsize(item.farmerAddress.ifBlank { "—" }, cellPaint, colWidths[2] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(village, colX[2] + 4f, y + 13.5f, cellPaint)

                    val svcText = buildString {
                        append(item.serviceType.take(12))
                        if (item.serialNumber.isNotBlank()) append(" #${item.serialNumber}")
                    }
                    val clippedSvc = TextUtils.ellipsize(svcText, cellPaint, colWidths[3] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(clippedSvc, colX[3] + 4f, y + 13.5f, cellPaint)

                    val oldColor = cellBoldPaint.color
                    cellBoldPaint.color = priorityColor
                    canvas.drawText(priorityLabel, colX[4] + 4f, y + 13.5f, cellBoldPaint)

                    cellPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(AppFormatter.formatMoneyWhole(item.amountPaid), colX[5] + colWidths[5] - 5f, y + 13.5f, cellPaint)

                    cellBoldPaint.color = AndroidColor.rgb(185, 28, 28)
                    cellBoldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(AppFormatter.formatMoneyWhole(item.amountDue), colX[6] + colWidths[6] - 5f, y + 13.5f, cellBoldPaint)
                    cellBoldPaint.color = oldColor

                    canvas.drawLine(margin, y + rowH, margin + contentWidth, y + rowH, linePaint)
                    y += rowH
                }

                canvas.drawText(
                    "Page $pageNumber  •  ${items.size} pending accounts  •  ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}",
                    margin,
                    a4H - 16f,
                    footerPaint
                )
                pdf.finishPage(page)

                val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val outFile = File(outDir, "Pending_Dues_FollowUp_$fileStamp.pdf")
                FileOutputStream(outFile).use { stream ->
                    pdf.writeTo(stream)
                }
                outFile
            } finally {
                pdf.close()
            }
        }
    }

    withContext(Dispatchers.Main) {
        result.onSuccess { file ->
            try {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Pending Dues Follow-Up Sheet")
                    clipData = ClipData.newUri(context.contentResolver, "Pending Dues Follow-Up Sheet", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(intent, "Share Pending Dues PDF").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to share PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }.onFailure { e ->
            Toast.makeText(context, "PDF export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
