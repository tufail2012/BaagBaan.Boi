package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintJob
import android.print.PrintJobInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.FileProvider
import com.example.data.BusinessInfo
import com.example.data.BusinessInfoRepository
import com.example.ui.components.AppFormatter
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.ReceiptTemplateStyle
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PrintDiagnosticTrace {
    val logs = mutableStateListOf<String>()

    fun log(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$time] $msg"
        if (Looper.myLooper() == Looper.getMainLooper()) {
            logs.add(entry)
        } else {
            Handler(Looper.getMainLooper()).post {
                logs.add(entry)
            }
        }
    }

    fun clear() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            logs.clear()
        } else {
            Handler(Looper.getMainLooper()).post {
                logs.clear()
            }
        }
    }

    fun getTraceString(): String {
        return logs.joinToString("\n")
    }
}

data class ReceiptData(
    val serialNumber: String,
    val bookingDate: String,
    val farmerName: String,
    val contactNumber: String,
    val address: String,
    val orchardLocation: String,
    val serviceCategory: String,
    val plantVariety: String,
    val quantity: String,
    val totalAmount: Double,
    val amountPaid: Double,
    val remainingBalance: Double,
    val paymentStatus: String,
    val expectedDelivery: String,
    val rootstock: String = "",
    val feathers: String = "",
    val saplingAge: String = "",
    val rootDiameter: String = "",
    val scionVariety: String = "",
    val plantOrigin: String = "",
    val recordType: String = "",
    val recordId: Long = 0L,
    val varietyLinesJson: String = "",
    val totalKanalArea: Double = 0.0,
    val costPerPlant: Double = 0.0,
    val isReceived: Boolean = false,
    val receivedDate: String = "",
    val isCancelled: Boolean = false
)

fun resolveCropSaplingAge(serviceType: String, healthStage: String): String {
    val isPlantService = serviceType.equals("Local Plants", ignoreCase = true) ||
        serviceType.equals("Imported", ignoreCase = true) ||
        serviceType.equals("Imported Plants", ignoreCase = true)
    return if (isPlantService) healthStage.trim() else ""
}

object ReceiptGenerator {

    fun generateReceiptBitmap(
        data: ReceiptData,
        context: Context? = null,
        businessInfo: BusinessInfo? = null,
        styleOverride: ReceiptTemplateStyle? = null
    ): Bitmap {
        val info = businessInfo ?: BusinessInfoRepository.currentBusinessInfo
        val style = styleOverride ?: DisplayPreferences.receiptTemplateStyle
        return when (style) {
            ReceiptTemplateStyle.CLASSIC -> generateClassicReceiptBitmap(data, context, info)
            ReceiptTemplateStyle.EXECUTIVE_EMERALD -> generateExecutiveEmeraldReceiptBitmap(data, context, info)
            ReceiptTemplateStyle.MINIMAL_STUDIO -> generateMinimalStudioReceiptBitmap(data, context, info)
            ReceiptTemplateStyle.ROYAL_HERITAGE -> generateRoyalHeritageReceiptBitmap(data, context, info)
        }
    }

    private fun generateClassicReceiptBitmap(
        data: ReceiptData,
        context: Context?,
        info: BusinessInfo
    ): Bitmap {
        val parsedLines = com.example.data.parseVarietyLines(data.varietyLinesJson)
        val isGardenPlanning = data.serviceCategory.equals("Garden Planning", ignoreCase = true) ||
                data.recordType.equals("gardenplanning", ignoreCase = true) ||
                data.serviceCategory.contains("Garden", ignoreCase = true)
        val isRootstock = data.serviceCategory.equals("Rootstocks", ignoreCase = true) ||
                data.serviceCategory.contains("Rootstock", ignoreCase = true) ||
                data.serviceCategory.equals("Imported Rootstocks", ignoreCase = true) ||
                data.serviceCategory.equals("Imported Rootstock", ignoreCase = true)

        val orderDetailsItems = if (parsedLines.isNotEmpty()) {
            emptyList()
        } else if (isGardenPlanning) {
            val list = mutableListOf<Pair<String, String>>()
            list.add("Service Category" to "Garden Planning")
            if (data.plantOrigin.isNotBlank()) {
                list.add("Plant Origin" to data.plantOrigin)
            }
            val itemVariety = if (data.rootstock.isNotBlank()) {
                val baseVariety = data.plantVariety.ifBlank { "Apple Plants" }
                if (baseVariety.contains(data.rootstock) || baseVariety.contains("/")) {
                    baseVariety
                } else {
                    "$baseVariety / ${data.rootstock}"
                }
            } else {
                data.plantVariety.ifBlank { "Apple Plants" }
            }
            list.add("Item / Variety" to itemVariety)
            if (data.feathers.isNotBlank()) {
                list.add("Feathers" to if (data.feathers.all { it.isDigit() }) "${data.feathers} branches" else data.feathers)
            }
            if (data.saplingAge.isNotBlank()) {
                list.add("Sapling Age" to data.saplingAge.trim())
            }
            val kanalAreaStr = if (data.totalKanalArea > 0.0) {
                val areaFormatted = if (data.totalKanalArea % 1.0 == 0.0) "${data.totalKanalArea.toInt()}" else "${data.totalKanalArea}"
                "$areaFormatted Kanals"
            } else {
                "N/A"
            }
            list.add("Kanal Area" to kanalAreaStr)

            val cleanQty = data.quantity.replace("Plants", "", ignoreCase = true).trim()
            val qtyRateStr = if (data.costPerPlant > 0.0) {
                val rateFormatted = if (data.costPerPlant % 1.0 == 0.0) "${data.costPerPlant}" else "${data.costPerPlant}"
                "$cleanQty Plants @ ₹$rateFormatted"
            } else {
                "$cleanQty Plants"
            }
            list.add("Quantity / Units" to qtyRateStr)
            list.add("Expected Delivery" to AppFormatter.formatDisplayDateString(data.expectedDelivery).ifBlank { "To be scheduled" })
            list
        } else if (isRootstock) {
            val actualRootstock = data.rootstock.ifBlank { "M9-T337" }
            val rawDiam = data.rootDiameter.ifBlank { "9 to 12 mm" }
            val formattedDiam = if (rawDiam.lowercase().contains("mm")) rawDiam else "$rawDiam mm"
            val actualScion = data.scionVariety.ifBlank { data.plantVariety }
            val qtyStr = if (data.quantity.lowercase().endsWith("plants") || data.quantity.lowercase().endsWith("rootstocks")) {
                data.quantity
            } else {
                "${data.quantity} Rootstocks"
            }

            val list = mutableListOf(
                "Service Category" to data.serviceCategory.ifBlank { "Imported Rootstocks" },
                "Rootstock" to actualRootstock,
                "Root Diameter (mm)" to formattedDiam
            )
            if (actualScion.isNotBlank()) {
                list.add("Scion Variety" to actualScion)
            }
            list.add("Quantity / Units" to qtyStr)
            list.add("Expected Delivery" to AppFormatter.formatDisplayDateString(data.expectedDelivery).ifBlank { "To be scheduled" })
            list
        } else {
            val list = mutableListOf<Pair<String, String>>()
            list.add("Service Category" to data.serviceCategory.ifBlank { "N/A" })
            if (data.plantOrigin.isNotBlank()) {
                list.add("Plant Origin" to data.plantOrigin)
            }
            val itemVariety = if (data.rootstock.isNotBlank()) {
                val baseVariety = data.plantVariety.ifBlank { data.serviceCategory }
                if (baseVariety.contains(data.rootstock) || baseVariety.contains("/")) {
                    baseVariety
                } else {
                    "$baseVariety / ${data.rootstock}"
                }
            } else {
                data.plantVariety.ifBlank { data.serviceCategory }
            }
            list.add("Item / Variety" to itemVariety)
            if (data.feathers.isNotBlank()) {
                list.add("Feathers" to if (data.feathers.all { it.isDigit() }) "${data.feathers} branches" else data.feathers)
            }
            if (data.saplingAge.isNotBlank()) {
                list.add("Sapling Age" to data.saplingAge.trim())
            }
            list.add("Quantity / Units" to "${data.quantity} Plants")
            list.add("Expected Delivery" to AppFormatter.formatDisplayDateString(data.expectedDelivery).ifBlank { "To be scheduled" })
            list
        }

        val paymentCount = 4 +
                (if (info.accountNumber.isNotBlank()) 1 else 0) +
                (if (info.ifscCode.isNotBlank()) 1 else 0) +
                (if (info.accountHolderName.isNotBlank()) 1 else 0)
        val section1H = 52f + 38f + (6 * 44f) + 20f
        val section2H = if (parsedLines.isNotEmpty()) {
            70f + 32f + (parsedLines.size * 36f) + 45f + 20f + 20f
        } else {
            52f + 38f + (orderDetailsItems.size * 44f) + 20f
        }
        val section3H = 52f + 38f + (paymentCount * 44f) + 20f
        val extraHeight = if (parsedLines.size > 1) ((parsedLines.size - 1) * 55) else 0
        val width = 1080
        val height = maxOf(1720 + extraHeight, (435f + section1H + section2H + section3H + 400f).toInt())
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Color palette matching Baagbaan Boi branding
        val darkGreen = Color.parseColor("#122E1F")
        val headerBg = Color.parseColor("#1B3B2B")
        val maroonBg = Color.parseColor("#801B1B")
        val creamCard = Color.parseColor("#FAF8F2")
        val creamBg = Color.parseColor("#F5F2E9")
        val textDark = Color.parseColor("#1C2520")
        val textGray = Color.parseColor("#5A6B62")
        val cardBorder = Color.parseColor("#E0D8C8")
        val goldAccent = Color.parseColor("#D4AF37")

        // Status Colors
        val (statusBg, statusText) = when (data.paymentStatus.lowercase()) {
            "fully paid" -> Color.parseColor("#E8F5E9") to Color.parseColor("#2E7D32")
            "advance paid" -> Color.parseColor("#FFF3E0") to Color.parseColor("#E65100")
            else -> Color.parseColor("#FFEBEE") to Color.parseColor("#C62828")
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Main Background
        canvas.drawColor(creamBg)

        // Outer Decorative Border
        paint.color = darkGreen
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 12f
        canvas.drawRect(24f, 24f, width - 24f, height - 24f, paint)

        paint.strokeWidth = 2f
        canvas.drawRect(34f, 34f, width - 34f, height - 34f, paint)

        // 2. Header Box (Dark Green)
        paint.style = Paint.Style.FILL
        paint.color = headerBg
        val headerRect = RectF(48f, 48f, width - 48f, 320f)
        canvas.drawRoundRect(headerRect, 20f, 20f, paint)

        // Header Title: Business Name
        val displayName = info.businessName.ifBlank { "BAAGBAAN BOI" }.uppercase()
        paint.color = Color.WHITE
        paint.textSize = 50f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(displayName, width / 2f, 115f, paint)

        // Company Registration Number (GSTIN) directly below company header
        if (info.registrationNumber.isNotBlank()) {
            paint.textSize = 21f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = goldAccent
            canvas.drawText("Registration Number: ${info.registrationNumber}", width / 2f, 155f, paint)
        }

        // Subtitle (Tagline & Location/Address)
        val subtitle = buildString {
            if (info.tagline.isNotBlank()) {
                append(info.tagline)
            }
            val shortAddress = info.address.split(",").firstOrNull()?.trim() ?: info.address
            if (shortAddress.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(shortAddress)
            }
        }.ifBlank { "The Streets of Kashmir • Ramnagri 192303" }

        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        paint.color = Color.WHITE
        canvas.drawText(subtitle, width / 2f, 195f, paint)

        // Contacts Row(s)
        val contacts = info.contactNumbers.filter { it.isNotBlank() }
        paint.textSize = 19f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.WHITE
        if (contacts.isNotEmpty()) {
            val firstRow = contacts.take(2).joinToString("  |  ")
            canvas.drawText("Contacts: $firstRow", width / 2f, 235f, paint)
            if (contacts.size > 2) {
                val secondRow = contacts.drop(2).take(2).joinToString("  |  ")
                canvas.drawText(secondRow, width / 2f, 275f, paint)
            }
        } else {
            canvas.drawText("Contacts: +916006143037  |  +917006996169", width / 2f, 235f, paint)
            canvas.drawText("+91 7051826858  |  +91 6005096439", width / 2f, 275f, paint)
        }

        // 3. Official Digital Receipt Banner
        paint.color = maroonBg
        paint.style = Paint.Style.FILL
        val bannerRect = RectF(180f, 340f, width - 180f, 410f)
        canvas.drawRoundRect(bannerRect, 16f, 16f, paint)

        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("OFFICIAL DIGITAL RECEIPT", width / 2f, 385f, paint)

        var currentY = 435f

        // Helper function for drawing a section card
        fun drawSectionCard(
            title: String,
            items: List<Pair<String, String>>,
            extraBadge: Pair<String, Pair<Int, Int>>? = null
        ) {
            val startY = currentY
            val padding = 26f
            val lineHeight = 44f
            val cardHeight = padding * 2 + 38f + items.size * lineHeight

            val cardRect = RectF(60f, startY, width - 60f, startY + cardHeight)

            // Card Background & Border
            paint.style = Paint.Style.FILL
            paint.color = creamCard
            canvas.drawRoundRect(cardRect, 22f, 22f, paint)

            paint.style = Paint.Style.STROKE
            paint.color = cardBorder
            paint.strokeWidth = 3f
            canvas.drawRoundRect(cardRect, 22f, 22f, paint)

            // Section Title
            paint.style = Paint.Style.FILL
            paint.color = darkGreen
            paint.textSize = 25f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(title, 90f, startY + 48f, paint)

            // Draw Title underline
            paint.color = cardBorder
            paint.strokeWidth = 2f
            canvas.drawLine(90f, startY + 62f, width - 90f, startY + 62f, paint)

            var rowY = startY + 105f

            items.forEach { (label, value) ->
                paint.color = textGray
                paint.textSize = 21f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(label, 90f, rowY, paint)

                paint.color = textDark
                paint.textSize = 21f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(": $value", 380f, rowY, paint)

                rowY += lineHeight
            }

            if (extraBadge != null) {
                val (bText, bColors) = extraBadge
                val (bBg, bFg) = bColors

                paint.style = Paint.Style.FILL
                paint.color = bBg
                val badgeRect = RectF(width - 280f, startY + 25f, width - 90f, startY + 68f)
                canvas.drawRoundRect(badgeRect, 12f, 12f, paint)

                paint.color = bFg
                paint.textSize = 19f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText(bText, badgeRect.centerX(), badgeRect.centerY() + 6f, paint)

                if (data.isReceived && !data.isCancelled) {
                    drawReceivedPillBadge(
                        canvas = canvas,
                        rightX = badgeRect.left - 12f,
                        topY = startY + 25f,
                        height = 43f,
                        receivedDate = data.receivedDate,
                        maxWidth = 310f,
                        fontSize = 16.5f,
                        strokeWidth = 2f
                    )
                }
            }

            currentY = startY + cardHeight + 20f
        }

        // Section 1: Farmer / Customer Details
        drawSectionCard(
            title = "👤 FARMER / CUSTOMER DETAILS",
            items = listOf(
                "Receipt / Serial #" to data.serialNumber.ifBlank { "N/A" },
                "Booking Date" to AppFormatter.formatDisplayDateString(data.bookingDate).ifBlank { "N/A" },
                "Customer Name" to data.farmerName.ifBlank { "N/A" },
                "Contact Phone" to data.contactNumber.ifBlank { "N/A" },
                "Address" to data.address.ifBlank { "N/A" },
                "Orchard / Location" to data.orchardLocation.ifBlank { "N/A" }
            )
        )

        // Section 2: Order & Service Details (Itemized Table if multi-variety, else standard card)
        if (parsedLines.isNotEmpty()) {
            val startY = currentY
            val tableRowHeight = 36f
            val headerHeight = 70f
            val tableHeaderHeight = 32f
            val footerHeight = 45f
            val cardHeight = headerHeight + tableHeaderHeight + (parsedLines.size * tableRowHeight) + footerHeight + 20f

            val cardRect = RectF(60f, startY, width - 60f, startY + cardHeight)

            paint.style = Paint.Style.FILL
            paint.color = creamCard
            canvas.drawRoundRect(cardRect, 16f, 16f, paint)

            paint.style = Paint.Style.STROKE
            paint.color = cardBorder
            paint.strokeWidth = 2.5f
            canvas.drawRoundRect(cardRect, 16f, 16f, paint)

            // Section Title
            paint.style = Paint.Style.FILL
            paint.color = darkGreen
            paint.textSize = 25f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("🌱 ORDER & VARIETIES BREAKDOWN", 90f, startY + 44f, paint)

            // Category tag on right
            paint.color = textGray
            paint.textSize = 19f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(data.serviceCategory.ifBlank { "Plant Booking" }, width - 90f, startY + 44f, paint)

            // Title Underline
            paint.color = cardBorder
            paint.strokeWidth = 2f
            canvas.drawLine(90f, startY + 58f, width - 90f, startY + 58f, paint)

            // Table Column Headers: Variety | Qty | Unit Price | Subtotal
            val tableHeadY = startY + 86f
            paint.textSize = 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = textGray

            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Variety / Item", 90f, tableHeadY, paint)

            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Qty", 520f, tableHeadY, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Unit Price", 750f, tableHeadY, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Subtotal", width - 90f, tableHeadY, paint)

            // Header line
            paint.color = cardBorder
            paint.strokeWidth = 1.5f
            canvas.drawLine(90f, tableHeadY + 8f, width - 90f, tableHeadY + 8f, paint)

            var rowY = tableHeadY + 34f
            var totalQtySum = 0
            var subtotalSum = 0.0

            parsedLines.forEach { line ->
                totalQtySum += line.quantity
                val lineTotal = line.quantity * line.unitPrice
                subtotalSum += lineTotal

                val varietyLabel = buildString {
                    append(line.variety.ifBlank { "Plant Sapling" })
                    if (line.rootstock.isNotBlank()) append(" (${line.rootstock})")
                    if (line.feathers.isNotBlank()) append(" [${line.feathers}]")
                    if (line.saplingAge.isNotBlank()) append(" • ${line.saplingAge.trim()}")
                }

                paint.color = textDark
                paint.textSize = 20f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(varietyLabel, 90f, rowY, paint)

                paint.textAlign = Paint.Align.CENTER
                canvas.drawText("${line.quantity}", 520f, rowY, paint)

                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText("₹${line.unitPrice.toInt()}", 750f, rowY, paint)

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(AppFormatter.formatMoney(lineTotal), width - 90f, rowY, paint)

                rowY += tableRowHeight
            }

            // Summary Divider
            paint.color = cardBorder
            paint.strokeWidth = 1.5f
            canvas.drawLine(90f, rowY - 6f, width - 90f, rowY - 6f, paint)

            // Total Row
            paint.color = darkGreen
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Total (${totalQtySum} Plants)", 90f, rowY + 22f, paint)

            if (data.expectedDelivery.isNotBlank()) {
                paint.color = textGray
                paint.textSize = 17f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText("Exp. Delivery: ${AppFormatter.formatDisplayDateString(data.expectedDelivery)}", 520f, rowY + 22f, paint)
            }

            paint.color = darkGreen
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(AppFormatter.formatMoney(subtotalSum), width - 90f, rowY + 22f, paint)

            currentY = startY + cardHeight + 20f
        } else {
            drawSectionCard(
                title = "🌱 ORDER & SERVICE DETAILS",
                items = orderDetailsItems
            )
        }

        // Section 3: Payment Breakdown
        val paymentBreakdownItems = mutableListOf(
            "Total Amount" to AppFormatter.formatMoney(data.totalAmount),
            "Advance Paid" to AppFormatter.formatMoney(data.amountPaid),
            "Balance Due" to AppFormatter.formatMoney(data.remainingBalance),
            "Payment Status" to data.paymentStatus
        )
        if (info.accountNumber.isNotBlank()) {
            paymentBreakdownItems.add("Account No" to info.accountNumber)
        }
        if (info.ifscCode.isNotBlank()) {
            paymentBreakdownItems.add("IFSC Code" to info.ifscCode)
        }
        if (info.accountHolderName.isNotBlank()) {
            paymentBreakdownItems.add("Account Holder" to info.accountHolderName)
        }

        drawSectionCard(
            title = "💳 PAYMENT BREAKDOWN",
            items = paymentBreakdownItems,
            extraBadge = data.paymentStatus to (statusBg to statusText)
        )

        // 4. Footer Section
        paint.style = Paint.Style.FILL
        paint.color = maroonBg
        val footerRect = RectF(60f, height - 150f, width - 60f, height - 55f)
        canvas.drawRoundRect(footerRect, 20f, 20f, paint)

        paint.color = Color.WHITE
        paint.textSize = 25f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("THANK YOU FOR CHOOSING ${displayName}!", width / 2f, height - 102f, paint)

        paint.textSize = 19f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = goldAccent
        val footerAddress = info.address.ifBlank { "Ramnagri 192303, Shopian, Jammu & Kashmir" }
        canvas.drawText(footerAddress, width / 2f, height - 70f, paint)

        // 5. QR Code Section
        drawQrCodeSection(canvas, data, width.toFloat(), height.toFloat())

        // 6. Stamp Overlay
        drawStampOverlay(canvas, width.toFloat(), height.toFloat(), context)

        return bitmap
    }

    private fun generateQrBitmap(content: String, size: Int): Bitmap? {
        return try {
            val hints = java.util.EnumMap<com.google.zxing.EncodeHintType, Any>(com.google.zxing.EncodeHintType::class.java).apply {
                put(com.google.zxing.EncodeHintType.MARGIN, 1)
                put(com.google.zxing.EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M)
            }
            val bitMatrix = com.google.zxing.qrcode.QRCodeWriter().encode(
                content,
                com.google.zxing.BarcodeFormat.QR_CODE,
                size,
                size,
                hints
            )
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val darkGreen = Color.parseColor("#122E1F")
            for (x in 0 until size) {
                for (y in 0 until size) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) darkGreen else Color.WHITE)
                }
            }
            bmp
        } catch (e: Exception) {
            null
        }
    }

    private fun drawQrCodeSection(
        canvas: Canvas,
        data: ReceiptData,
        width: Float,
        height: Float
    ) {
        val isGarden = data.recordType.equals("gardenplanning", ignoreCase = true) ||
                (data.recordType.isBlank() && data.serviceCategory.contains("Garden", ignoreCase = true))
        val typeParam = if (isGarden) "gardenplanning" else "croprecord"
        val deepLinkUrl = if (data.recordId > 0L) {
            "baagbaanboi://record?type=$typeParam&id=${data.recordId}"
        } else if (data.serialNumber.isNotBlank() && data.serialNumber != "N/A") {
            "baagbaanboi://record?type=$typeParam&id=0&serial=${data.serialNumber}"
        } else {
            "baagbaanboi://record?type=$typeParam&id=0"
        }

        val qrSize = 140
        val qrBitmap = generateQrBitmap(deepLinkUrl, qrSize) ?: return

        val qrCardLeft = 60f
        val qrCardBottom = height - 165f
        val qrCardTop = qrCardBottom - 210f
        val qrCardRight = qrCardLeft + 250f
        val qrCardRect = RectF(qrCardLeft, qrCardTop, qrCardRight, qrCardBottom)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Background card
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#FAF8F2")
        canvas.drawRoundRect(qrCardRect, 16f, 16f, paint)

        // Card border
        paint.style = Paint.Style.STROKE
        paint.color = Color.parseColor("#E0D8C8")
        paint.strokeWidth = 2.5f
        canvas.drawRoundRect(qrCardRect, 16f, 16f, paint)

        // Draw QR code image
        val qrX = qrCardLeft + (qrCardRight - qrCardLeft - qrSize) / 2f
        val qrY = qrCardTop + 14f
        canvas.drawBitmap(qrBitmap, qrX, qrY, null)

        // Caption beneath QR
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#122E1F")
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Scan to view booking", qrCardRect.centerX(), qrCardBottom - 18f, paint)
    }

    private fun drawStampOverlay(canvas: Canvas, width: Float, height: Float, context: Context?) {
        val stampCx = width - 230f
        val stampCy = height - 175f
        val stampSize = 290f
        val stampRadius = stampSize / 2f

        var stampBitmap: Bitmap? = null
        if (context != null) {
            try {
                val resId = context.resources.getIdentifier("stamp_streets_of_kashmir", "drawable", context.packageName)
                if (resId != 0) {
                    val original = android.graphics.BitmapFactory.decodeResource(context.resources, resId)
                    if (original != null) {
                        stampBitmap = Bitmap.createScaledBitmap(original, stampSize.toInt(), stampSize.toInt(), true)
                    }
                }
            } catch (e: Exception) {
                stampBitmap = null
            }
        }

        canvas.save()
        canvas.rotate(-15f, stampCx, stampCy)

        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        stampPaint.alpha = 160

        if (stampBitmap != null) {
            canvas.drawBitmap(stampBitmap, stampCx - stampRadius, stampCy - stampRadius, stampPaint)
        } else {
            val stampColor = Color.parseColor("#381E72")

            stampPaint.color = stampColor
            stampPaint.style = Paint.Style.STROKE
            stampPaint.strokeWidth = 6f
            canvas.drawCircle(stampCx, stampCy, stampRadius, stampPaint)

            stampPaint.strokeWidth = 2.5f
            canvas.drawCircle(stampCx, stampCy, stampRadius - 8f, stampPaint)
            canvas.drawCircle(stampCx, stampCy, stampRadius - 16f, stampPaint)

            stampPaint.style = Paint.Style.FILL
            stampPaint.textAlign = Paint.Align.CENTER

            stampPaint.textSize = 18f
            stampPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("THE STREETS OF", stampCx, stampCy - 50f, stampPaint)

            stampPaint.textSize = 34f
            stampPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("KASHMIR", stampCx, stampCy - 5f, stampPaint)

            stampPaint.alpha = 255
            stampPaint.textSize = 16f
            stampPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Pioneering Kashmir's Orchard Future", stampCx, stampCy + 32f, stampPaint)
            stampPaint.alpha = 160

            stampPaint.strokeWidth = 2f
            stampPaint.style = Paint.Style.STROKE
            canvas.drawLine(stampCx - 75f, stampCy + 55f, stampCx - 14f, stampCy + 55f, stampPaint)
            canvas.drawLine(stampCx + 14f, stampCy + 55f, stampCx + 75f, stampCy + 55f, stampPaint)
            stampPaint.style = Paint.Style.FILL
            canvas.drawCircle(stampCx, stampCy + 55f, 4f, stampPaint)
        }

        canvas.restore()
    }

    fun saveReceiptImageAndGetUri(context: Context, bitmap: Bitmap, serialNumber: String): Uri? {
        return com.example.util.saveReceiptImageAndGetUri(context, bitmap, serialNumber)
    }

    fun printReceiptBitmap(context: Context, bitmap: Bitmap, serialNumber: String = "Entry") {
        PrintDiagnosticTrace.clear()
        PrintDiagnosticTrace.log("Initiating print for Receipt_${serialNumber.ifBlank { "Entry" }}...")

        val printManager = try {
            context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        } catch (e: Exception) {
            PrintDiagnosticTrace.log("Error obtaining PrintManager service: ${e.message}")
            null
        }

        if (printManager == null) {
            PrintDiagnosticTrace.log("PrintManager is null. Genuine 'No printer found' or print service unavailable on device.")
            android.widget.Toast.makeText(context, "No printer found. Please connect a printer and try again.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val jobName = "Receipt_${serialNumber.ifBlank { "Entry" }}"
            PrintDiagnosticTrace.log("Building PrintDocumentAdapter for '$jobName' (${bitmap.width}x${bitmap.height}px)...")

            val printAdapter = object : PrintDocumentAdapter() {
                private var printedPdfDoc: PrintedPdfDocument? = null

                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    PrintDiagnosticTrace.log("Adapter: onLayout called. MediaSize: ${newAttributes?.mediaSize?.id ?: "default"}")
                    if (cancellationSignal?.isCanceled == true) {
                        PrintDiagnosticTrace.log("Adapter: onLayout cancelled by user/system")
                        callback?.onLayoutCancelled()
                        return
                    }

                    printedPdfDoc = PrintedPdfDocument(context, newAttributes ?: PrintAttributes.Builder().build())

                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()

                    val changed = newAttributes != oldAttributes
                    PrintDiagnosticTrace.log("Adapter: onLayout finished successfully. PageCount: 1, Changed: $changed")
                    callback?.onLayoutFinished(info, changed)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    PrintDiagnosticTrace.log("Adapter: onWrite called. Writing bitmap to PDF stream...")
                    if (cancellationSignal?.isCanceled == true) {
                        PrintDiagnosticTrace.log("Adapter: onWrite cancelled")
                        callback?.onWriteCancelled()
                        return
                    }

                    val pdfDoc = printedPdfDoc
                    if (pdfDoc == null || destination == null) {
                        PrintDiagnosticTrace.log("Adapter: onWrite failed - pdfDoc or destination is null")
                        callback?.onWriteFailed("PDF document or file descriptor is null")
                        return
                    }

                    val page = pdfDoc.startPage(0)
                    try {
                        val pdfCanvas = page.canvas
                        val pageW = page.info.pageWidth.toFloat()
                        val pageH = page.info.pageHeight.toFloat()

                        val scale = Math.min(pageW / bitmap.width.toFloat(), pageH / bitmap.height.toFloat())
                        val scaledW = bitmap.width.toFloat() * scale
                        val scaledH = bitmap.height.toFloat() * scale
                        val left = (pageW - scaledW) / 2f
                        val top = (pageH - scaledH) / 2f

                        val destRect = RectF(left, top, left + scaledW, top + scaledH)
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                        pdfCanvas.drawBitmap(bitmap, null, destRect, paint)

                        pdfDoc.finishPage(page)

                        FileOutputStream(destination.fileDescriptor).use { outStream ->
                            pdfDoc.writeTo(outStream)
                        }

                        PrintDiagnosticTrace.log("Adapter: onWrite finished successfully (1 page written)")
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        PrintDiagnosticTrace.log("Adapter: onWrite exception: ${e.javaClass.simpleName}: ${e.message}")
                        callback?.onWriteFailed(e.message)
                    } finally {
                        pdfDoc.close()
                        printedPdfDoc = null
                    }
                }

                override fun onFinish() {
                    super.onFinish()
                    PrintDiagnosticTrace.log("Adapter: onFinish completed")
                }
            }

            val printAttributes = PrintAttributes.Builder()
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()

            PrintDiagnosticTrace.log("Submitting job '$jobName' to PrintManager.print()...")
            val printJob: PrintJob? = printManager.print(jobName, printAdapter, printAttributes)

            if (printJob == null) {
                PrintDiagnosticTrace.log("PrintManager.print() returned NULL (Job creation failed or user cancelled dialog immediately)")
                return
            }

            PrintDiagnosticTrace.log("PrintJob created! Initial state: ${getPrintJobStateName(printJob.info.state)} (id=${printJob.id})")

            // Start 30-second polling on main thread
            val handler = Handler(Looper.getMainLooper())
            var pollCount = 0
            var lastState = -1
            var lastBlockedReason: String? = null

            val pollRunnable = object : Runnable {
                override fun run() {
                    pollCount++
                    try {
                        val info: PrintJobInfo = printJob.info
                        val currentState = info.state
                        val stateName = getPrintJobStateName(currentState)

                        if (currentState != lastState) {
                            val stateDetails = buildString {
                                append("STATE TRANSITION [Sec $pollCount]: $stateName")
                                if (currentState == PrintJobInfo.STATE_BLOCKED) {
                                    append(" (Blocked/Pending printer response)")
                                } else if (currentState == PrintJobInfo.STATE_FAILED) {
                                    append(" (Failed to deliver to printer)")
                                }
                            }
                            PrintDiagnosticTrace.log(stateDetails)
                            lastState = currentState
                        }

                        val isComplete = currentState == PrintJobInfo.STATE_COMPLETED ||
                                currentState == PrintJobInfo.STATE_FAILED ||
                                currentState == PrintJobInfo.STATE_CANCELED

                        if (isComplete) {
                            PrintDiagnosticTrace.log("Print job reached terminal state: $stateName at second $pollCount")
                            return
                        }

                        if (pollCount < 30) {
                            handler.postDelayed(this, 1000L)
                        } else {
                            PrintDiagnosticTrace.log("Polling completed (30s timeout). Current state remains: $stateName")
                        }
                    } catch (e: Exception) {
                        PrintDiagnosticTrace.log("Error polling printJob status: ${e.message}")
                    }
                }
            }

            handler.postDelayed(pollRunnable, 1000L)

        } catch (e: Exception) {
            PrintDiagnosticTrace.log("Exception in printReceiptBitmap: ${e.javaClass.name}: ${e.message}")
            android.widget.Toast.makeText(context, "Print error: ${e.localizedMessage ?: e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun getPrintJobStateName(state: Int): String {
        return when (state) {
            PrintJobInfo.STATE_CREATED -> "STATE_CREATED"
            PrintJobInfo.STATE_QUEUED -> "STATE_QUEUED"
            PrintJobInfo.STATE_STARTED -> "STATE_STARTED"
            PrintJobInfo.STATE_BLOCKED -> "STATE_BLOCKED"
            PrintJobInfo.STATE_COMPLETED -> "STATE_COMPLETED"
            PrintJobInfo.STATE_FAILED -> "STATE_FAILED"
            PrintJobInfo.STATE_CANCELED -> "STATE_CANCELED"
            else -> "UNKNOWN_STATE($state)"
        }
    }
}

fun saveReceiptImageAndGetUri(context: Context, bitmap: Bitmap, serialNumber: String): Uri? {
    return try {
        val cachePath = File(context.cacheDir, "receipts")
        if (!cachePath.exists()) {
            cachePath.mkdirs()
        }
        val fileName = "Receipt_${serialNumber.ifBlank { "Entry" }}.png"
        val file = File(cachePath, fileName)
        val fileOutputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream)
        fileOutputStream.flush()
        fileOutputStream.close()

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
