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
import com.example.data.InventoryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val STOCK_A4_WIDTH = 595
private const val STOCK_A4_HEIGHT = 842
private const val STOCK_MARGIN = 28f

private fun csvEscape(value: String): String {
    val clean = value.replace("\r", " ").replace("\n", " ")
    return if (clean.contains(',') || clean.contains('"')) {
        "\"${clean.replace("\"", "\"\"")}\""
    } else {
        clean
    }
}

private fun stockStatusLabel(item: InventoryItem): String = when {
    item.isOutOfStock() -> "OUT"
    item.isLowStock() -> "LOW"
    else -> "IN STOCK"
}

private fun shareStockFile(
    context: Context,
    file: File,
    mimeType: String,
    chooserTitle: String
) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, chooserTitle)
        clipData = ClipData.newUri(context.contentResolver, chooserTitle, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

internal suspend fun generateAndShareInventoryPdf(
    context: Context,
    items: List<InventoryItem>,
    businessInfo: BusinessInfo,
    filterSummary: String = "All Items"
) {
    if (items.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No inventory items to export", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val result = withContext(Dispatchers.IO) {
        runCatching {
            val totalValue = items.sumOf { it.currentQuantity.coerceAtLeast(0) * it.unitPrice.coerceAtLeast(0.0) }
            val totalAvailable = items.sumOf { it.currentQuantity.coerceAtLeast(0) }
            val totalSold = items.sumOf { it.getItemsSold() }
            val lowCount = items.count { !it.isOutOfStock() && it.isLowStock() }
            val outCount = items.count { it.isOutOfStock() }
            val dateStamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val fileStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())

            val pdf = PdfDocument()
            try {
                val contentWidth = STOCK_A4_WIDTH - STOCK_MARGIN * 2f
                val bgPaint = Paint().apply { color = AndroidColor.WHITE }
                val headerBannerPaint = Paint().apply { color = AndroidColor.rgb(15, 23, 42) }
                val kpiBgPaint = Paint().apply { color = AndroidColor.rgb(241, 245, 249) }
                val tableHeaderPaint = Paint().apply { color = AndroidColor.rgb(226, 232, 240) }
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
                    color = AndroidColor.rgb(203, 213, 225)
                    textSize = 8.5f
                }
                val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(71, 85, 105)
                    textSize = 7.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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

                // Column fractions summing to 1.0
                val colWidths = floatArrayOf(
                    contentWidth * 0.24f, // Item / Variety
                    contentWidth * 0.14f, // Category
                    contentWidth * 0.09f, // SKU
                    contentWidth * 0.08f, // Initial
                    contentWidth * 0.09f, // Sold
                    contentWidth * 0.09f, // Avail
                    contentWidth * 0.14f, // Unit Price
                    contentWidth * 0.13f  // Status
                )
                val colHeaders = listOf("Item / Variety", "Category", "SKU", "Initial", "Sold", "Avail", "Unit Price", "Status")
                val colX = FloatArray(colWidths.size)
                var runningX = STOCK_MARGIN
                for (i in colWidths.indices) {
                    colX[i] = runningX
                    runningX += colWidths[i]
                }

                fun drawTableHeader(canvas: android.graphics.Canvas, y: Float): Float {
                    canvas.drawRect(STOCK_MARGIN, y, STOCK_MARGIN + contentWidth, y + 18f, tableHeaderPaint)
                    for (i in colHeaders.indices) {
                        val isNum = i in 3..6
                        val tx = if (isNum) colX[i] + colWidths[i] - 5f else colX[i] + 4f
                        thPaint.textAlign = if (isNum) Paint.Align.RIGHT else Paint.Align.LEFT
                        canvas.drawText(colHeaders[i], tx, y + 12f, thPaint)
                    }
                    canvas.drawLine(STOCK_MARGIN, y + 18f, STOCK_MARGIN + contentWidth, y + 18f, linePaint)
                    return y + 18f
                }

                var pageNumber = 1
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(STOCK_A4_WIDTH, STOCK_A4_HEIGHT, pageNumber).create())
                var canvas = page.canvas
                canvas.drawRect(0f, 0f, STOCK_A4_WIDTH.toFloat(), STOCK_A4_HEIGHT.toFloat(), bgPaint)

                // Header Banner
                canvas.drawRoundRect(STOCK_MARGIN, STOCK_MARGIN, STOCK_MARGIN + contentWidth, STOCK_MARGIN + 56f, 8f, 8f, headerBannerPaint)
                canvas.drawText(
                    businessInfo.businessName.ifBlank { "BAAGBAAN BOI" }.uppercase(Locale.getDefault()),
                    STOCK_MARGIN + 14f,
                    STOCK_MARGIN + 23f,
                    titlePaint
                )
                canvas.drawText(
                    "Nursery Stock Sheet  •  $filterSummary  •  Generated $dateStamp",
                    STOCK_MARGIN + 14f,
                    STOCK_MARGIN + 38f,
                    subTitlePaint
                )
                val contactLine = listOfNotNull(
                    businessInfo.address.takeIf { it.isNotBlank() },
                    businessInfo.contactNumbers.firstOrNull()?.takeIf { it.isNotBlank() }
                ).joinToString("  •  ")
                if (contactLine.isNotBlank()) {
                    canvas.drawText(
                        TextUtils.ellipsize(contactLine, TextPaint(subTitlePaint), contentWidth - 28f, TextUtils.TruncateAt.END).toString(),
                        STOCK_MARGIN + 14f,
                        STOCK_MARGIN + 49f,
                        subTitlePaint
                    )
                }

                // KPI Strip
                var y = STOCK_MARGIN + 66f
                val kpiGap = 8f
                val kpiWidth = (contentWidth - kpiGap * 3f) / 4f
                val kpis = listOf(
                    "TOTAL STOCK VALUE" to AppFormatter.formatMoneyWhole(totalValue),
                    "AVAILABLE UNITS" to "$totalAvailable",
                    "BOOKED / SOLD" to "$totalSold",
                    "ALERTS (LOW / OUT)" to "$lowCount / $outCount"
                )
                kpis.forEachIndexed { idx, (label, value) ->
                    val left = STOCK_MARGIN + idx * (kpiWidth + kpiGap)
                    canvas.drawRoundRect(left, y, left + kpiWidth, y + 38f, 6f, 6f, kpiBgPaint)
                    canvas.drawText(label, left + 8f, y + 14f, kpiLabelPaint)
                    canvas.drawText(value, left + 8f, y + 29f, kpiValuePaint)
                }

                y += 48f
                y = drawTableHeader(canvas, y)
                val rowHeight = 20f
                val maxY = STOCK_A4_HEIGHT - 36f

                items.forEachIndexed { idx, item ->
                    if (y + rowHeight > maxY) {
                        canvas.drawText("Page $pageNumber  •  ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}", STOCK_MARGIN, STOCK_A4_HEIGHT - 16f, footerPaint)
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(STOCK_A4_WIDTH, STOCK_A4_HEIGHT, pageNumber).create())
                        canvas = page.canvas
                        canvas.drawRect(0f, 0f, STOCK_A4_WIDTH.toFloat(), STOCK_A4_HEIGHT.toFloat(), bgPaint)
                        y = STOCK_MARGIN
                        y = drawTableHeader(canvas, y)
                    }

                    if (idx % 2 == 1) {
                        canvas.drawRect(STOCK_MARGIN, y, STOCK_MARGIN + contentWidth, y + rowHeight, zebraPaint)
                    }

                    val itemLabel = buildString {
                        append(item.itemName.ifBlank { "Unnamed Item" })
                        if (item.variety.isNotBlank()) append(" (${item.variety})")
                    }
                    val status = stockStatusLabel(item)
                    val statusColor = when (status) {
                        "OUT" -> AndroidColor.rgb(220, 38, 38)
                        "LOW" -> AndroidColor.rgb(217, 119, 6)
                        else -> AndroidColor.rgb(5, 150, 105)
                    }

                    cellBoldPaint.textAlign = Paint.Align.LEFT
                    cellPaint.textAlign = Paint.Align.LEFT

                    val clippedItem = TextUtils.ellipsize(itemLabel, cellBoldPaint, colWidths[0] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(clippedItem, colX[0] + 4f, y + 13f, cellBoldPaint)

                    val clippedCat = TextUtils.ellipsize(item.category.ifBlank { "—" }, cellPaint, colWidths[1] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(clippedCat, colX[1] + 4f, y + 13f, cellPaint)

                    val clippedSku = TextUtils.ellipsize(item.sku.ifBlank { "—" }, cellPaint, colWidths[2] - 8f, TextUtils.TruncateAt.END).toString()
                    canvas.drawText(clippedSku, colX[2] + 4f, y + 13f, cellPaint)

                    cellPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText("${item.initialQuantity}", colX[3] + colWidths[3] - 5f, y + 13f, cellPaint)
                    canvas.drawText("${item.getItemsSold()}", colX[4] + colWidths[4] - 5f, y + 13f, cellPaint)

                    cellBoldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText("${item.currentQuantity}", colX[5] + colWidths[5] - 5f, y + 13f, cellBoldPaint)

                    val priceStr = if (item.unitPrice > 0) AppFormatter.formatMoneyWhole(item.unitPrice) else "—"
                    cellPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(priceStr, colX[6] + colWidths[6] - 5f, y + 13f, cellPaint)

                    val oldColor = cellBoldPaint.color
                    cellBoldPaint.color = statusColor
                    cellBoldPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(status, colX[7] + 6f, y + 13f, cellBoldPaint)
                    cellBoldPaint.color = oldColor

                    canvas.drawLine(STOCK_MARGIN, y + rowHeight, STOCK_MARGIN + contentWidth, y + rowHeight, linePaint)
                    y += rowHeight
                }

                canvas.drawText(
                    "Page $pageNumber  •  ${items.size} items  •  ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}",
                    STOCK_MARGIN,
                    STOCK_A4_HEIGHT - 16f,
                    footerPaint
                )
                pdf.finishPage(page)

                val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val outFile = File(outDir, "Nursery_Stock_Sheet_$fileStamp.pdf")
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
                shareStockFile(context, file, "application/pdf", "Share Nursery Stock Sheet PDF")
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to share PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }.onFailure { e ->
            Toast.makeText(context, "PDF export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

internal suspend fun generateAndShareInventoryCsv(
    context: Context,
    items: List<InventoryItem>
) {
    if (items.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No inventory items to export", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val result = withContext(Dispatchers.IO) {
        runCatching {
            val fileStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val sb = StringBuilder()
            sb.append('\uFEFF') // UTF-8 BOM for clean Excel opening
            sb.appendLine("Item Name,Variety,Category,SKU,Initial Qty,Sold/Booked Qty,Available Qty,Low Stock Threshold,Unit Price (INR),Stock Value (INR),Status,Supplier Name,Supplier Contact")
            items.forEach { item ->
                val stockVal = item.currentQuantity.coerceAtLeast(0) * item.unitPrice.coerceAtLeast(0.0)
                val row = listOf(
                    csvEscape(item.itemName),
                    csvEscape(item.variety),
                    csvEscape(item.category),
                    csvEscape(item.sku),
                    item.initialQuantity.toString(),
                    item.getItemsSold().toString(),
                    item.currentQuantity.toString(),
                    item.lowStockThreshold.toString(),
                    String.format(Locale.US, "%.2f", item.unitPrice),
                    String.format(Locale.US, "%.2f", stockVal),
                    csvEscape(stockStatusLabel(item)),
                    csvEscape(item.supplierName),
                    csvEscape(item.supplierContact)
                )
                sb.appendLine(row.joinToString(","))
            }
            val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(outDir, "Nursery_Stock_Export_$fileStamp.csv")
            outFile.writeText(sb.toString(), Charsets.UTF_8)
            outFile
        }
    }

    withContext(Dispatchers.Main) {
        result.onSuccess { file ->
            try {
                shareStockFile(context, file, "text/csv", "Export Nursery Stock CSV")
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to share CSV: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }.onFailure { e ->
            Toast.makeText(context, "CSV export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
