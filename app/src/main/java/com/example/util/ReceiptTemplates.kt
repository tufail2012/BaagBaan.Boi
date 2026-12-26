package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.BusinessInfo
import com.example.data.VarietyLine
import com.example.data.parseVarietyLines
import com.example.ui.components.AppFormatter
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.util.EnumMap

private data class StatusColors(
    val bg: Int,
    val fg: Int,
    val border: Int
)

private fun resolveStatusColors(status: String): StatusColors = when {
    status.contains("fully", ignoreCase = true) || status.equals("paid", ignoreCase = true) ->
        StatusColors(
            bg = Color.parseColor("#ECFDF5"),
            fg = Color.parseColor("#047857"),
            border = Color.parseColor("#A7F3D0")
        )
    status.contains("advance", ignoreCase = true) || status.contains("partial", ignoreCase = true) ->
        StatusColors(
            bg = Color.parseColor("#FFFBEB"),
            fg = Color.parseColor("#B45309"),
            border = Color.parseColor("#FDE68A")
        )
    else ->
        StatusColors(
            bg = Color.parseColor("#FEF2F2"),
            fg = Color.parseColor("#B91C1C"),
            border = Color.parseColor("#FECACA")
        )
}

internal fun buildReceiptDeepLink(data: ReceiptData): String {
    val isGarden = data.recordType.equals("gardenplanning", ignoreCase = true) ||
        (data.recordType.isBlank() && data.serviceCategory.contains("Garden", ignoreCase = true))
    val typeParam = if (isGarden) "gardenplanning" else "croprecord"
    return when {
        data.recordId > 0L -> "baagbaanboi://record?type=$typeParam&id=${data.recordId}"
        data.serialNumber.isNotBlank() && data.serialNumber != "N/A" ->
            "baagbaanboi://record?type=$typeParam&id=0&serial=${data.serialNumber}"
        else -> "baagbaanboi://record?type=$typeParam&id=0"
    }
}

private fun generateStyledQrBitmap(
    content: String,
    size: Int,
    darkColor: Int,
    lightColor: Int = Color.WHITE
): Bitmap? = try {
    val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
        put(EncodeHintType.MARGIN, 1)
        put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M)
    }
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(size * size)
    for (y in 0 until size) {
        val offset = y * size
        for (x in 0 until size) {
            pixels[offset + x] = if (bitMatrix.get(x, y)) darkColor else lightColor
        }
    }
    bmp.setPixels(pixels, 0, size, 0, 0, size, size)
    bmp
} catch (_: Exception) {
    null
}

private fun fitText(text: String, paint: Paint, maxWidth: Float): String {
    if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) return text
    val ellipsis = "…"
    var end = text.length
    while (end > 1 && paint.measureText(text.substring(0, end) + ellipsis) > maxWidth) {
        end--
    }
    return text.substring(0, end).trimEnd() + ellipsis
}

private fun buildSubtitle(info: BusinessInfo): String = buildString {
    if (info.tagline.isNotBlank()) append(info.tagline)
    val shortAddress = info.address.split(",").firstOrNull()?.trim() ?: info.address
    if (shortAddress.isNotBlank()) {
        if (isNotEmpty()) append(" • ")
        append(shortAddress)
    }
}.ifBlank { "The Streets of Kashmir • Ramnagri 192303" }

private fun buildContactsLines(info: BusinessInfo): List<String> {
    val contacts = info.contactNumbers.filter { it.isNotBlank() }
    return if (contacts.isNotEmpty()) {
        val first = contacts.take(2).joinToString("  •  ")
        val second = contacts.drop(2).take(2).joinToString("  •  ")
        listOfNotNull(first.ifBlank { null }, second.ifBlank { null })
    } else {
        listOf("+916006143037  •  +917006996169", "+91 7051826858  •  +91 6005096439")
    }
}

private fun buildOrderSpecs(data: ReceiptData): List<Pair<String, String>> {
    val isGardenPlanning = data.serviceCategory.equals("Garden Planning", ignoreCase = true) ||
        data.recordType.equals("gardenplanning", ignoreCase = true) ||
        data.serviceCategory.contains("Garden", ignoreCase = true)
    val isRootstock = data.serviceCategory.equals("Rootstocks", ignoreCase = true) ||
        data.serviceCategory.contains("Rootstock", ignoreCase = true)

    return when {
        isGardenPlanning -> buildList {
            add("Service Category" to "Garden Planning")
            if (data.plantOrigin.isNotBlank()) add("Plant Origin" to data.plantOrigin)
            val baseVariety = data.plantVariety.ifBlank { "Apple Plants" }
            val itemVariety = if (data.rootstock.isNotBlank() &&
                !baseVariety.contains(data.rootstock) && !baseVariety.contains("/")
            ) "$baseVariety / ${data.rootstock}" else baseVariety
            add("Item / Variety" to itemVariety)
            if (data.feathers.isNotBlank()) {
                add("Feathers" to if (data.feathers.all { it.isDigit() }) "${data.feathers} branches" else data.feathers)
            }
            if (data.saplingAge.isNotBlank()) {
                add("Sapling Age" to data.saplingAge.trim())
            }
            if (data.totalKanalArea > 0.0) {
                val area = if (data.totalKanalArea % 1.0 == 0.0) "${data.totalKanalArea.toInt()}" else "${data.totalKanalArea}"
                add("Kanal Area" to "$area Kanals")
            }
            val cleanQty = data.quantity.replace("Plants", "", ignoreCase = true).trim()
            val qtyStr = if (data.costPerPlant > 0.0) {
                val rate = if (data.costPerPlant % 1.0 == 0.0) "${data.costPerPlant.toInt()}" else "${data.costPerPlant}"
                "$cleanQty Plants @ ₹$rate"
            } else {
                "$cleanQty Plants"
            }
            add("Quantity / Rate" to qtyStr)
            add("Expected Delivery" to AppFormatter.formatDisplayDateString(data.expectedDelivery).ifBlank { "To be scheduled" })
        }
        isRootstock -> buildList {
            add("Service Category" to data.serviceCategory.ifBlank { "Imported Rootstocks" })
            add("Rootstock" to data.rootstock.ifBlank { "M9-T337" })
            val rawDiam = data.rootDiameter.ifBlank { "9 to 12 mm" }
            add("Root Diameter" to if (rawDiam.lowercase().contains("mm")) rawDiam else "$rawDiam mm")
            val scion = data.scionVariety.ifBlank { data.plantVariety }
            if (scion.isNotBlank()) add("Scion Variety" to scion)
            val qtyStr = if (data.quantity.lowercase().endsWith("plants") || data.quantity.lowercase().endsWith("rootstocks")) {
                data.quantity
            } else {
                "${data.quantity} Rootstocks"
            }
            add("Quantity / Units" to qtyStr)
            add("Expected Delivery" to AppFormatter.formatDisplayDateString(data.expectedDelivery).ifBlank { "To be scheduled" })
        }
        else -> buildList {
            add("Service Category" to data.serviceCategory.ifBlank { "Plant Booking" })
            if (data.plantOrigin.isNotBlank()) add("Plant Origin" to data.plantOrigin)
            val baseVariety = data.plantVariety.ifBlank { data.serviceCategory.ifBlank { "Plants" } }
            val itemVariety = if (data.rootstock.isNotBlank() &&
                !baseVariety.contains(data.rootstock) && !baseVariety.contains("/")
            ) "$baseVariety / ${data.rootstock}" else baseVariety
            add("Item / Variety" to itemVariety)
            if (data.feathers.isNotBlank()) {
                add("Feathers" to if (data.feathers.all { it.isDigit() }) "${data.feathers} branches" else data.feathers)
            }
            if (data.saplingAge.isNotBlank()) {
                add("Sapling Age" to data.saplingAge.trim())
            }
            val cleanQty = data.quantity.replace("Plants", "", ignoreCase = true).trim()
            val qtyStr = if (data.costPerPlant > 0.0) {
                val rate = if (data.costPerPlant % 1.0 == 0.0) "${data.costPerPlant.toInt()}" else "${data.costPerPlant}"
                "$cleanQty Plants @ ₹$rate"
            } else {
                "$cleanQty Plants"
            }
            add("Quantity / Units" to qtyStr)
            add("Expected Delivery" to AppFormatter.formatDisplayDateString(data.expectedDelivery).ifBlank { "To be scheduled" })
        }
    }
}

private fun formatVarietyLabel(line: VarietyLine): String = buildString {
    append(line.variety.ifBlank { "Plant Sapling" })
    if (line.rootstock.isNotBlank()) append(" (${line.rootstock})")
    if (line.feathers.isNotBlank()) append(" [${line.feathers}]")
    if (line.saplingAge.isNotBlank()) append(" • ${line.saplingAge.trim()}")
}

private fun loadNurseryStamp(context: Context?, sizePx: Int): Bitmap? {
    if (context == null) return null
    return try {
        val resId = context.resources.getIdentifier("stamp_streets_of_kashmir", "drawable", context.packageName)
        if (resId != 0) {
            BitmapFactory.decodeResource(context.resources, resId)?.let {
                Bitmap.createScaledBitmap(it, sizePx, sizePx, true)
            }
        } else null
    } catch (_: Exception) {
        null
    }
}

private fun hasBankDetails(info: BusinessInfo): Boolean =
    info.accountNumber.isNotBlank() || info.ifscCode.isNotBlank() || info.accountHolderName.isNotBlank()

private fun formatDisplayDateOrFallback(raw: String): String =
    AppFormatter.formatDisplayDateString(raw).ifBlank { raw.ifBlank { "N/A" } }

// =========================================================================
// TEMPLATE 2: EXECUTIVE EMERALD
// =========================================================================
internal fun generateExecutiveEmeraldReceiptBitmap(
    data: ReceiptData,
    context: Context? = null,
    info: BusinessInfo
): Bitmap {
    val parsedLines = parseVarietyLines(data.varietyLinesJson)
    val specs = if (parsedLines.isEmpty()) buildOrderSpecs(data) else emptyList()
    val hasBank = hasBankDetails(info)
    val width = 1080

    val headerH = 290f
    val statusRowH = 88f
    val farmerCardH = 248f
    val orderCardH = if (parsedLines.isNotEmpty()) {
        118f + 46f + (parsedLines.size * 58f) + 64f
    } else {
        84f + (specs.size * 48f) + 28f
    }
    val summaryStripH = 148f
    val bankCardH = if (hasBank) 120f else 0f
    val footerCardH = 232f
    val bottomBarH = 68f

    val height = (headerH + statusRowH + farmerCardH + 26f + orderCardH + 26f +
        summaryStripH + (if (hasBank) bankCardH + 24f else 0f) + 28f + footerCardH + 28f + bottomBarH).toInt()

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val emeraldDeep = Color.parseColor("#064E3B")
    val emeraldMid = Color.parseColor("#047857")
    val goldBar = Color.parseColor("#D97706")
    val goldSoft = Color.parseColor("#FDE68A")
    val bgCanvas = Color.parseColor("#F4F6F5")
    val white = Color.WHITE
    val cardTint = Color.parseColor("#F8FAFC")
    val borderColor = Color.parseColor("#E2E8F0")
    val textPrimary = Color.parseColor("#0F172A")
    val textSecondary = Color.parseColor("#475569")
    val textMuted = Color.parseColor("#64748B")
    val paidGreen = Color.parseColor("#059669")
    val dueRed = Color.parseColor("#DC2626")

    canvas.drawColor(bgCanvas)

    // 1. Emerald Gradient Header
    paint.style = Paint.Style.FILL
    paint.shader = LinearGradient(0f, 0f, width.toFloat(), headerH, emeraldDeep, emeraldMid, Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, width.toFloat(), headerH - 8f, paint)
    paint.shader = null

    // Subtle geometric accent arcs on right
    paint.color = Color.argb(20, 255, 255, 255)
    canvas.drawCircle(width - 90f, 40f, 210f, paint)
    paint.color = Color.argb(14, 255, 255, 255)
    canvas.drawCircle(width - 20f, 220f, 120f, paint)

    // Gold accent bottom bar
    paint.color = goldBar
    canvas.drawRect(0f, headerH - 8f, width.toFloat(), headerH, paint)

    val displayName = info.businessName.ifBlank { "BAAGBAAN BOI" }.uppercase()
    paint.color = white
    paint.textSize = 46f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    paint.textAlign = Paint.Align.LEFT
    canvas.drawText(fitText(displayName, paint, 620f), 54f, 88f, paint)

    var hy = 126f
    if (info.registrationNumber.isNotBlank()) {
        paint.color = goldSoft
        paint.textSize = 19f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("REG: ${info.registrationNumber}", 54f, hy, paint)
        hy += 34f
    }
    paint.color = Color.argb(230, 255, 255, 255)
    paint.textSize = 21f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText(fitText(buildSubtitle(info), paint, 630f), 54f, hy, paint)
    hy += 36f
    paint.textSize = 18f
    paint.color = Color.argb(205, 255, 255, 255)
    buildContactsLines(info).forEach { line ->
        canvas.drawText(fitText(line, paint, 630f), 54f, hy, paint)
        hy += 28f
    }

    // Serial Pill Badge on Header Right
    val serialRect = RectF(width - 336f, 56f, width - 54f, 146f)
    paint.style = Paint.Style.FILL
    paint.color = Color.argb(38, 255, 255, 255)
    canvas.drawRoundRect(serialRect, 20f, 20f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2f
    paint.color = Color.argb(120, 253, 230, 138)
    canvas.drawRoundRect(serialRect, 20f, 20f, paint)

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.CENTER
    paint.color = goldSoft
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("DIGITAL RECEIPT", serialRect.centerX(), serialRect.top + 32f, paint)

    paint.color = white
    paint.textSize = 30f
    canvas.drawText(fitText(data.serialNumber.ifBlank { "N/A" }, paint, 250f), serialRect.centerX(), serialRect.top + 70f, paint)

    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    paint.color = Color.argb(225, 255, 255, 255)
    canvas.drawText("Date: ${formatDisplayDateOrFallback(data.bookingDate)}", serialRect.centerX(), serialRect.bottom + 36f, paint)

    // 2. Service Category & Payment Status Row
    var curY = headerH + 22f
    val statusColors = resolveStatusColors(data.paymentStatus)
    val showReceivedTag = data.isReceived && !data.isCancelled

    paint.style = Paint.Style.FILL
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    val stLabel = data.paymentStatus.ifBlank { "Pending" }.uppercase()
    val stWidth = (paint.measureText(stLabel) + 52f).coerceAtLeast(180f)
    val stRect = RectF(width - 54f - stWidth, curY, width - 54f, curY + 46f)

    val receivedBadgeW = if (showReceivedTag) {
        drawReceivedPillBadge(
            canvas = canvas,
            rightX = stRect.left - 12f,
            topY = curY,
            height = 46f,
            receivedDate = data.receivedDate,
            maxWidth = 310f,
            fontSize = 16.5f,
            strokeWidth = 2f
        )
    } else 0f

    val maxCatWidth = if (showReceivedTag) {
        ((stRect.left - 12f - receivedBadgeW - 14f) - 54f).coerceIn(180f, 520f)
    } else 520f
    val catLabel = data.serviceCategory.ifBlank { "Plant Booking" }.uppercase()
    val catWidth = (paint.measureText(catLabel) + 44f).coerceAtMost(maxCatWidth)
    val catRect = RectF(54f, curY, 54f + catWidth, curY + 46f)
    paint.color = Color.parseColor("#E6F4EF")
    canvas.drawRoundRect(catRect, 23f, 23f, paint)
    paint.color = emeraldDeep
    paint.textAlign = Paint.Align.CENTER
    canvas.drawText(fitText(catLabel, paint, catWidth - 24f), catRect.centerX(), catRect.centerY() + 7f, paint)

    paint.style = Paint.Style.FILL
    paint.color = statusColors.bg
    canvas.drawRoundRect(stRect, 23f, 23f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2f
    paint.color = statusColors.border
    canvas.drawRoundRect(stRect, 23f, 23f, paint)
    paint.style = Paint.Style.FILL
    paint.color = statusColors.fg
    canvas.drawText(stLabel, stRect.centerX(), stRect.centerY() + 7f, paint)

    curY += statusRowH - 22f

    // 3. Farmer Info Card (Slate tinted + emerald accent bar)
    val farmerRect = RectF(54f, curY, width - 54f, curY + farmerCardH)
    paint.style = Paint.Style.FILL
    paint.color = cardTint
    canvas.drawRoundRect(farmerRect, 20f, 20f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f
    paint.color = borderColor
    canvas.drawRoundRect(farmerRect, 20f, 20f, paint)

    // Left emerald accent pill
    paint.style = Paint.Style.FILL
    paint.color = emeraldMid
    canvas.drawRoundRect(RectF(54f, curY + 18f, 62f, curY + farmerCardH - 18f), 4f, 4f, paint)

    paint.textAlign = Paint.Align.LEFT
    paint.color = emeraldDeep
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("FARMER & BOOKING DETAILS", 90f, curY + 44f, paint)

    val colLeftX = 90f
    val colRightX = 565f
    val halfW = 435f

    fun drawLabeledValue(label: String, value: String, x: Float, y: Float, maxW: Float) {
        paint.textAlign = Paint.Align.LEFT
        paint.color = textMuted
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(label.uppercase(), x, y, paint)

        paint.color = textPrimary
        paint.textSize = 23f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(fitText(value.ifBlank { "N/A" }, paint, maxW), x, y + 30f, paint)
    }

    drawLabeledValue("Farmer Name", data.farmerName, colLeftX, curY + 86f, halfW)
    drawLabeledValue("Contact Phone", data.contactNumber, colRightX, curY + 86f, halfW)
    drawLabeledValue("Address", data.address, colLeftX, curY + 166f, halfW)
    drawLabeledValue("Orchard / Location", data.orchardLocation, colRightX, curY + 166f, halfW)

    curY += farmerCardH + 26f

    // 4. Order / Varieties Card
    val orderRect = RectF(54f, curY, width - 54f, curY + orderCardH)
    paint.style = Paint.Style.FILL
    paint.color = white
    canvas.drawRoundRect(orderRect, 20f, 20f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f
    paint.color = borderColor
    canvas.drawRoundRect(orderRect, 20f, 20f, paint)

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = emeraldDeep
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText(
        if (parsedLines.isNotEmpty()) "ITEMIZED ORDER BREAKDOWN" else "ORDER SPECIFICATIONS",
        86f,
        curY + 46f,
        paint
    )

    if (data.expectedDelivery.isNotBlank()) {
        paint.textAlign = Paint.Align.RIGHT
        paint.color = textMuted
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("Delivery: ${formatDisplayDateOrFallback(data.expectedDelivery)}", width - 86f, curY + 46f, paint)
    }

    if (parsedLines.isNotEmpty()) {
        val thRect = RectF(74f, curY + 66f, width - 74f, curY + 114f)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#ECFDF5")
        canvas.drawRoundRect(thRect, 10f, 10f, paint)

        paint.color = emeraldDeep
        paint.textSize = 17f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("VARIETY / ROOTSTOCK", 94f, thRect.centerY() + 6f, paint)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("QTY", 585f, thRect.centerY() + 6f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("RATE", 775f, thRect.centerY() + 6f, paint)
        canvas.drawText("AMOUNT", width - 94f, thRect.centerY() + 6f, paint)

        var rY = thRect.bottom + 8f
        var qtySum = 0
        var subSum = 0.0
        parsedLines.forEachIndexed { idx, line ->
            val rowTop = rY
            val rowBottom = rY + 56f
            if (idx % 2 == 1) {
                paint.style = Paint.Style.FILL
                paint.color = cardTint
                canvas.drawRect(74f, rowTop, width - 74f, rowBottom, paint)
            }
            qtySum += line.quantity
            val amt = line.quantity * line.unitPrice
            subSum += amt
            val midY = (rowTop + rowBottom) / 2f + 7f

            paint.color = textPrimary
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(fitText(formatVarietyLabel(line), paint, 430f), 94f, midY, paint)

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText("${line.quantity}", 585f, midY, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(AppFormatter.formatMoney(line.unitPrice), 775f, midY, paint)

            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(AppFormatter.formatMoney(amt), width - 94f, midY, paint)

            rY += 58f
        }

        paint.color = borderColor
        paint.strokeWidth = 1.5f
        canvas.drawLine(86f, rY + 4f, width - 86f, rY + 4f, paint)

        paint.color = emeraldDeep
        paint.textSize = 21f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Total ($qtySum Plants)", 94f, rY + 42f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(AppFormatter.formatMoney(subSum), width - 94f, rY + 42f, paint)
    } else {
        paint.color = borderColor
        paint.strokeWidth = 1.5f
        canvas.drawLine(86f, curY + 64f, width - 86f, curY + 64f, paint)

        var rY = curY + 104f
        specs.forEachIndexed { idx, (label, value) ->
            if (idx % 2 == 1) {
                paint.style = Paint.Style.FILL
                paint.color = cardTint
                canvas.drawRect(74f, rY - 30f, width - 74f, rY + 18f, paint)
            }
            paint.textAlign = Paint.Align.LEFT
            paint.color = textSecondary
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(label, 94f, rY, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = textPrimary
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(fitText(value, paint, 560f), width - 94f, rY, paint)
            rY += 48f
        }
    }

    curY += orderCardH + 26f

    // 5. Three-Column Financial Summary Strip
    val gap = 18f
    val tileW = (width - 108f - (gap * 2)) / 3f
    val dueColor = if (data.remainingBalance > 0.01) dueRed else paidGreen
    val dueBg = if (data.remainingBalance > 0.01) Color.parseColor("#FEF2F2") else Color.parseColor("#ECFDF5")
    val dueBorder = if (data.remainingBalance > 0.01) Color.parseColor("#FECACA") else Color.parseColor("#A7F3D0")

    val tiles = listOf(
        Triple("TOTAL AMOUNT", AppFormatter.formatMoney(data.totalAmount), Triple(Color.parseColor("#FFFFFF"), textPrimary, borderColor)),
        Triple("AMOUNT PAID", AppFormatter.formatMoney(data.amountPaid), Triple(Color.parseColor("#ECFDF5"), paidGreen, Color.parseColor("#A7F3D0"))),
        Triple("BALANCE DUE", AppFormatter.formatMoney(data.remainingBalance), Triple(dueBg, dueColor, dueBorder))
    )

    tiles.forEachIndexed { idx, (label, amount, colors) ->
        val left = 54f + idx * (tileW + gap)
        val rect = RectF(left, curY, left + tileW, curY + summaryStripH)
        paint.style = Paint.Style.FILL
        paint.color = colors.first
        canvas.drawRoundRect(rect, 20f, 20f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = colors.third
        canvas.drawRoundRect(rect, 20f, 20f, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = textMuted
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(label, rect.centerX(), rect.top + 48f, paint)

        paint.color = colors.second
        paint.textSize = 31f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(fitText(amount, paint, tileW - 28f), rect.centerX(), rect.top + 102f, paint)
    }

    curY += summaryStripH + 24f

    // 6. Optional Bank Details Card
    if (hasBank) {
        val bankRect = RectF(54f, curY, width - 54f, curY + bankCardH)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#FFFFFF")
        canvas.drawRoundRect(bankRect, 18f, 18f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = borderColor
        canvas.drawRoundRect(bankRect, 18f, 18f, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        paint.color = emeraldDeep
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("BANK TRANSFER DETAILS", 86f, curY + 38f, paint)

        val parts = buildList {
            if (info.accountHolderName.isNotBlank()) add("A/C Holder: ${info.accountHolderName}")
            if (info.accountNumber.isNotBlank()) add("A/C No: ${info.accountNumber}")
            if (info.ifscCode.isNotBlank()) add("IFSC: ${info.ifscCode}")
        }
        paint.color = textPrimary
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText(fitText(parts.take(2).joinToString("   •   "), paint, width - 172f), 86f, curY + 74f, paint)
        if (parts.size > 2) {
            canvas.drawText(fitText(parts[2], paint, width - 172f), 86f, curY + 102f, paint)
        }
        curY += bankCardH + 24f
    }

    curY += 4f

    // 7. QR Verification (Left) + Authorized Signature & Thank-You (Right)
    val qrCardRect = RectF(54f, curY, 470f, curY + footerCardH)
    paint.style = Paint.Style.FILL
    paint.color = white
    canvas.drawRoundRect(qrCardRect, 20f, 20f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f
    paint.color = borderColor
    canvas.drawRoundRect(qrCardRect, 20f, 20f, paint)

    val qrBitmap = generateStyledQrBitmap(buildReceiptDeepLink(data), 160, emeraldDeep, white)
    if (qrBitmap != null) {
        canvas.drawBitmap(qrBitmap, qrCardRect.left + 26f, qrCardRect.top + 36f, null)
    }
    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = emeraldDeep
    paint.textSize = 19f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("Scan to Verify", qrCardRect.left + 206f, qrCardRect.top + 88f, paint)

    paint.color = textMuted
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText("Open official digital", qrCardRect.left + 206f, qrCardRect.top + 118f, paint)
    canvas.drawText("booking record in", qrCardRect.left + 206f, qrCardRect.top + 140f, paint)
    canvas.drawText("BaagBaan Boi app.", qrCardRect.left + 206f, qrCardRect.top + 162f, paint)

    // Right Signature Card
    val sigRect = RectF(496f, curY, width - 54f, curY + footerCardH)
    paint.style = Paint.Style.FILL
    paint.color = white
    canvas.drawRoundRect(sigRect, 20f, 20f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f
    paint.color = borderColor
    canvas.drawRoundRect(sigRect, 20f, 20f, paint)

    loadNurseryStamp(context, 130)?.let { stamp ->
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 110 }
        canvas.save()
        canvas.rotate(-12f, sigRect.right - 102f, sigRect.top + 96f)
        canvas.drawBitmap(stamp, sigRect.right - 167f, sigRect.top + 31f, sp)
        canvas.restore()
    }

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = emeraldDeep
    paint.textSize = 19f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("Thank you for choosing us!", sigRect.left + 32f, sigRect.top + 54f, paint)

    paint.color = borderColor
    paint.strokeWidth = 2f
    canvas.drawLine(sigRect.left + 32f, sigRect.bottom - 70f, sigRect.right - 32f, sigRect.bottom - 70f, paint)

    paint.color = textPrimary
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("Authorized Signatory", sigRect.left + 32f, sigRect.bottom - 40f, paint)

    paint.color = textMuted
    paint.textSize = 15f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText(fitText(info.businessName.ifBlank { "BaagBaan Boi" }, paint, 230f), sigRect.right - 32f - paint.measureText(fitText(info.businessName.ifBlank { "BaagBaan Boi" }, paint, 230f)), sigRect.bottom - 40f, paint)

    // 8. Bottom Address Bar
    paint.style = Paint.Style.FILL
    paint.color = emeraldDeep
    canvas.drawRect(0f, height - bottomBarH, width.toFloat(), height.toFloat(), paint)
    paint.color = Color.argb(235, 255, 255, 255)
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    paint.textAlign = Paint.Align.CENTER
    val fullAddr = info.address.ifBlank { "Ramnagri 192303, Shopian, Jammu & Kashmir" }
    canvas.drawText(fitText(fullAddr, paint, width - 96f), width / 2f, height - 26f, paint)

    return bitmap
}

// =========================================================================
// TEMPLATE 3: MINIMAL STUDIO
// =========================================================================
internal fun generateMinimalStudioReceiptBitmap(
    data: ReceiptData,
    @Suppress("UNUSED_PARAMETER") context: Context? = null,
    info: BusinessInfo
): Bitmap {
    val parsedLines = parseVarietyLines(data.varietyLinesJson)
    val specs = if (parsedLines.isEmpty()) buildOrderSpecs(data) else emptyList()
    val hasBank = hasBankDetails(info)
    val width = 1080

    val tableRowsH = if (parsedLines.isNotEmpty()) {
        54f + (parsedLines.size * 70f)
    } else {
        54f + (specs.size * 52f)
    }
    val bankH = if (hasBank) 92f else 0f
    val height = (158f + 168f + 220f + 56f + tableRowsH + 228f + bankH + 240f + 90f).toInt()

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val white = Color.WHITE
    val ink = Color.parseColor("#0F172A")
    val slate = Color.parseColor("#475569")
    val muted = Color.parseColor("#64748B")
    val hairline = Color.parseColor("#E2E8F0")
    val cardGrey = Color.parseColor("#F8FAFC")
    val paidEmerald = Color.parseColor("#059669")
    val dueRed = Color.parseColor("#DC2626")

    val padX = 72f
    val contentW = width - (padX * 2)

    canvas.drawColor(white)

    // 1. Clean Top Header
    val displayName = info.businessName.ifBlank { "BaagBaan Boi" }
    val showMinimalReceivedTag = data.isReceived && !data.isCancelled

    // Status Pill Right
    val statusColors = resolveStatusColors(data.paymentStatus)
    val statusLabel = data.paymentStatus.ifBlank { "Pending" }.uppercase()
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    val pillW = (paint.measureText(statusLabel) + 44f).coerceAtLeast(156f)
    val pillRect = RectF(width - padX - pillW, 56f, width - padX, 98f)
    paint.style = Paint.Style.FILL
    paint.color = statusColors.bg
    canvas.drawRoundRect(pillRect, 21f, 21f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f
    paint.color = statusColors.border
    canvas.drawRoundRect(pillRect, 21f, 21f, paint)
    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.CENTER
    paint.color = statusColors.fg
    canvas.drawText(statusLabel, pillRect.centerX(), pillRect.centerY() + 6f, paint)

    val minimalReceivedW = if (showMinimalReceivedTag) {
        drawReceivedPillBadge(
            canvas = canvas,
            rightX = pillRect.left - 12f,
            topY = 56f,
            height = 42f,
            receivedDate = data.receivedDate,
            maxWidth = 280f,
            fontSize = 15f,
            strokeWidth = 1.5f
        )
    } else 0f

    val businessNameMaxW = if (showMinimalReceivedTag) {
        ((pillRect.left - 12f - minimalReceivedW - 18f) - padX).coerceAtLeast(260f)
    } else 590f
    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = ink
    paint.textSize = 36f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText(fitText(displayName, paint, businessNameMaxW), padX, 82f, paint)

    paint.color = muted
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    val topMeta = buildString {
        if (info.registrationNumber.isNotBlank()) append("Reg: ${info.registrationNumber}  ·  ")
        append(buildContactsLines(info).firstOrNull().orEmpty())
    }
    canvas.drawText(fitText(topMeta, paint, 620f), padX, 118f, paint)

    paint.textAlign = Paint.Align.RIGHT
    paint.color = muted
    paint.textSize = 14f
    canvas.drawText("DIGITAL RECEIPT", width - padX, 122f, paint)

    // Hairline
    paint.color = hairline
    paint.strokeWidth = 1.5f
    canvas.drawLine(padX, 152f, width - padX, 152f, paint)

    // 2. Hero Total Amount + Serial/Date Block
    var curY = 198f
    paint.textAlign = Paint.Align.LEFT
    paint.color = muted
    paint.textSize = 15f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("TOTAL AMOUNT", padX, curY, paint)

    paint.color = ink
    paint.textSize = 64f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText(fitText(AppFormatter.formatMoney(data.totalAmount), paint, 560f), padX, curY + 72f, paint)

    paint.textAlign = Paint.Align.RIGHT
    paint.color = muted
    paint.textSize = 15f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("RECEIPT NO.", width - padX, curY, paint)

    paint.color = ink
    paint.textSize = 26f
    canvas.drawText(fitText(data.serialNumber.ifBlank { "N/A" }, paint, 280f), width - padX, curY + 34f, paint)

    paint.color = slate
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText(formatDisplayDateOrFallback(data.bookingDate), width - padX, curY + 68f, paint)

    curY += 116f
    paint.color = hairline
    paint.strokeWidth = 1.5f
    canvas.drawLine(padX, curY, width - padX, curY, paint)

    // 3. Two-Column Farmer & Delivery Grid
    curY += 44f
    val col2X = padX + (contentW / 2f) + 20f

    paint.textAlign = Paint.Align.LEFT
    paint.color = muted
    paint.textSize = 15f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("BILLED TO", padX, curY, paint)
    canvas.drawText("BOOKING DETAILS", col2X, curY, paint)

    paint.color = ink
    paint.textSize = 26f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText(fitText(data.farmerName.ifBlank { "N/A" }, paint, 440f), padX, curY + 40f, paint)
    canvas.drawText(fitText(data.serviceCategory.ifBlank { "Plant Booking" }, paint, 440f), col2X, curY + 40f, paint)

    paint.color = slate
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText(fitText(data.contactNumber.ifBlank { "N/A" }, paint, 440f), padX, curY + 76f, paint)
    canvas.drawText(fitText("Delivery: ${formatDisplayDateOrFallback(data.expectedDelivery)}", paint, 440f), col2X, curY + 76f, paint)

    canvas.drawText(fitText(data.address.ifBlank { "N/A" }, paint, 440f), padX, curY + 110f, paint)
    val originText = if (data.plantOrigin.isNotBlank()) "Origin: ${data.plantOrigin}" else "Verified Nursery Record"
    canvas.drawText(fitText(originText, paint, 440f), col2X, curY + 110f, paint)

    canvas.drawText(fitText("Orchard: ${data.orchardLocation.ifBlank { "N/A" }}", paint, 440f), padX, curY + 144f, paint)

    curY += 188f

    // 4. Minimalist Line-Item Table
    paint.color = muted
    paint.textSize = 15f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    paint.textAlign = Paint.Align.LEFT
    canvas.drawText(if (parsedLines.isNotEmpty()) "ITEM & SPECIFICATION" else "PARTICULARS", padX, curY, paint)
    if (parsedLines.isNotEmpty()) {
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("QTY", 640f, curY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("RATE", 810f, curY, paint)
        canvas.drawText("AMOUNT", width - padX, curY, paint)
    } else {
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("DETAILS", width - padX, curY, paint)
    }

    curY += 16f
    paint.color = ink
    paint.strokeWidth = 2f
    canvas.drawLine(padX, curY, width - padX, curY, paint)
    curY += 8f

    if (parsedLines.isNotEmpty()) {
        parsedLines.forEach { line ->
            val midY = curY + 38f
            paint.textAlign = Paint.Align.LEFT
            paint.color = ink
            paint.textSize = 22f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(fitText(line.variety.ifBlank { "Plant Sapling" }, paint, 460f), padX, midY - 6f, paint)

            val subSpec = buildList {
                if (line.rootstock.isNotBlank()) add(line.rootstock)
                if (line.feathers.isNotBlank()) add(line.feathers)
                if (line.saplingAge.isNotBlank()) add(line.saplingAge.trim())
            }.joinToString(" · ").ifBlank { "Nursery Grade" }
            paint.color = muted
            paint.textSize = 16f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(fitText(subSpec, paint, 460f), padX, midY + 18f, paint)

            paint.textAlign = Paint.Align.CENTER
            paint.color = ink
            paint.textSize = 21f
            canvas.drawText("${line.quantity}", 640f, midY + 4f, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = slate
            canvas.drawText(AppFormatter.formatMoney(line.unitPrice), 810f, midY + 4f, paint)

            paint.color = ink
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(AppFormatter.formatMoney(line.quantity * line.unitPrice), width - padX, midY + 4f, paint)

            curY += 70f
            paint.color = hairline
            paint.strokeWidth = 1f
            canvas.drawLine(padX, curY - 4f, width - padX, curY - 4f, paint)
        }
    } else {
        specs.forEach { (label, value) ->
            paint.textAlign = Paint.Align.LEFT
            paint.color = slate
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(label, padX, curY + 32f, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = ink
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(fitText(value, paint, 560f), width - padX, curY + 32f, paint)

            curY += 52f
            paint.color = hairline
            paint.strokeWidth = 1f
            canvas.drawLine(padX, curY - 2f, width - padX, curY - 2f, paint)
        }
    }

    // 5. Right-Aligned Financial Summary
    curY += 38f
    val sumLabelX = 560f

    paint.textAlign = Paint.Align.LEFT
    paint.color = slate
    paint.textSize = 21f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText("Subtotal", sumLabelX, curY, paint)
    paint.textAlign = Paint.Align.RIGHT
    paint.color = ink
    canvas.drawText(AppFormatter.formatMoney(data.totalAmount), width - padX, curY, paint)

    curY += 44f
    paint.textAlign = Paint.Align.LEFT
    paint.color = slate
    canvas.drawText("Amount Paid", sumLabelX, curY, paint)
    paint.textAlign = Paint.Align.RIGHT
    paint.color = paidEmerald
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("− ${AppFormatter.formatMoney(data.amountPaid)}", width - padX, curY, paint)

    curY += 26f
    paint.color = ink
    paint.strokeWidth = 2f
    canvas.drawLine(sumLabelX, curY, width - padX, curY, paint)

    curY += 46f
    paint.textAlign = Paint.Align.LEFT
    paint.color = ink
    paint.textSize = 24f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("Balance Due", sumLabelX, curY, paint)

    paint.textAlign = Paint.Align.RIGHT
    paint.color = if (data.remainingBalance > 0.01) dueRed else paidEmerald
    paint.textSize = 30f
    canvas.drawText(AppFormatter.formatMoney(data.remainingBalance), width - padX, curY, paint)

    curY += 56f

    // Optional Bank Details Line
    if (hasBank) {
        val bankText = buildList {
            if (info.accountHolderName.isNotBlank()) add(info.accountHolderName)
            if (info.accountNumber.isNotBlank()) add("A/C ${info.accountNumber}")
            if (info.ifscCode.isNotBlank()) add("IFSC ${info.ifscCode}")
        }.joinToString("  ·  ")
        val bankRect = RectF(padX, curY, width - padX, curY + 68f)
        paint.style = Paint.Style.FILL
        paint.color = cardGrey
        canvas.drawRoundRect(bankRect, 14f, 14f, paint)
        paint.textAlign = Paint.Align.LEFT
        paint.color = slate
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText(fitText("Bank Transfer:  $bankText", paint, contentW - 48f), padX + 24f, bankRect.centerY() + 6f, paint)
        curY += bankH
    }

    // 6. Sleek Rounded Light-Grey QR Verification Card
    val qrCardRect = RectF(padX, curY, width - padX, curY + 216f)
    paint.style = Paint.Style.FILL
    paint.color = cardGrey
    canvas.drawRoundRect(qrCardRect, 24f, 24f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f
    paint.color = hairline
    canvas.drawRoundRect(qrCardRect, 24f, 24f, paint)

    val qrBitmap = generateStyledQrBitmap(buildReceiptDeepLink(data), 160, ink, white)
    if (qrBitmap != null) {
        val qrBgRect = RectF(qrCardRect.left + 26f, qrCardRect.top + 24f, qrCardRect.left + 194f, qrCardRect.top + 192f)
        paint.style = Paint.Style.FILL
        paint.color = white
        canvas.drawRoundRect(qrBgRect, 16f, 16f, paint)
        canvas.drawBitmap(qrBitmap, qrBgRect.left + 4f, qrBgRect.top + 4f, null)
    }

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = ink
    paint.textSize = 23f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("Verified Digital Receipt", qrCardRect.left + 228f, qrCardRect.top + 74f, paint)

    paint.color = slate
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    canvas.drawText("Scan this QR code with BaagBaan Boi to view", qrCardRect.left + 228f, qrCardRect.top + 112f, paint)
    canvas.drawText("live order details, payments, and delivery status.", qrCardRect.left + 228f, qrCardRect.top + 140f, paint)

    paint.color = muted
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    canvas.drawText("Serial ${data.serialNumber.ifBlank { "N/A" }}  ·  ${info.businessName.ifBlank { "BaagBaan Boi" }}", qrCardRect.left + 228f, qrCardRect.top + 178f, paint)

    // 7. Clean Minimal Footer
    paint.textAlign = Paint.Align.CENTER
    paint.color = muted
    paint.textSize = 17f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    val addr = info.address.ifBlank { "Ramnagri 192303, Shopian, Jammu & Kashmir" }
    canvas.drawText(fitText(addr, paint, contentW), width / 2f, height - 38f, paint)

    return bitmap
}

// =========================================================================
// TEMPLATE 4: ROYAL HERITAGE
// =========================================================================
internal fun generateRoyalHeritageReceiptBitmap(
    data: ReceiptData,
    context: Context? = null,
    info: BusinessInfo
): Bitmap {
    val parsedLines = parseVarietyLines(data.varietyLinesJson)
    val specs = if (parsedLines.isEmpty()) buildOrderSpecs(data) else emptyList()
    val hasBank = hasBankDetails(info)
    val width = 1080

    val orderBlockH = if (parsedLines.isNotEmpty()) {
        118f + (parsedLines.size * 52f) + 60f
    } else {
        84f + (specs.size * 46f) + 24f
    }
    val bankRows = buildList {
        if (info.accountHolderName.isNotBlank()) add("Account Holder" to info.accountHolderName)
        if (info.accountNumber.isNotBlank()) add("Account No." to info.accountNumber)
        if (info.ifscCode.isNotBlank()) add("IFSC Code" to info.ifscCode)
    }
    val finBoxH = 66f + (3 * 52f) + (if (hasBank) (bankRows.size * 42f + 22f) else 0f) + 24f
    val height = (330f + 278f + 28f + orderBlockH + 28f + finBoxH + 290f + 110f).toInt()

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val ivory = Color.parseColor("#FDFBF7")
    val parchment = Color.parseColor("#F8F3E8")
    val forest = Color.parseColor("#1B4332")
    val bronze = Color.parseColor("#B08968")
    val bronzeDark = Color.parseColor("#7F5539")
    val ink = Color.parseColor("#1F2924")
    val muted = Color.parseColor("#5C6660")

    canvas.drawColor(ivory)

    // 1. Double Heritage Border + Corner Ornaments
    paint.style = Paint.Style.STROKE
    paint.color = forest
    paint.strokeWidth = 6f
    canvas.drawRect(26f, 26f, width - 26f, height - 26f, paint)

    paint.color = bronze
    paint.strokeWidth = 2f
    canvas.drawRect(40f, 40f, width - 40f, height - 40f, paint)

    // Corner square flourishes
    paint.style = Paint.Style.FILL
    paint.color = forest
    val corners = listOf(
        Pair(26f, 26f), Pair(width - 42f, 26f),
        Pair(26f, height - 42f), Pair(width - 42f, height - 42f)
    )
    corners.forEach { (cx, cy) ->
        canvas.drawRect(cx, cy, cx + 16f, cy + 16f, paint)
    }

    // 2. Centered Serif Nursery Header
    val displayName = info.businessName.ifBlank { "BAAGBAAN BOI" }.uppercase()
    paint.textAlign = Paint.Align.CENTER
    paint.color = forest
    paint.textSize = 50f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText(fitText(displayName, paint, width - 160f), width / 2f, 118f, paint)

    // Ornamental divider with centered diamond
    paint.color = bronze
    paint.strokeWidth = 2f
    paint.style = Paint.Style.STROKE
    canvas.drawLine(170f, 142f, width / 2f - 24f, 142f, paint)
    canvas.drawLine(width / 2f + 24f, 142f, width - 170f, 142f, paint)
    val diamond = Path().apply {
        moveTo(width / 2f, 132f)
        lineTo(width / 2f + 10f, 142f)
        lineTo(width / 2f, 152f)
        lineTo(width / 2f - 10f, 142f)
        close()
    }
    paint.style = Paint.Style.FILL
    canvas.drawPath(diamond, paint)

    var hy = 180f
    if (info.registrationNumber.isNotBlank()) {
        paint.color = bronzeDark
        paint.textSize = 19f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText("Registration No. ${info.registrationNumber}", width / 2f, hy, paint)
        hy += 32f
    }
    paint.color = ink
    paint.textSize = 21f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    canvas.drawText(fitText(buildSubtitle(info), paint, width - 180f), width / 2f, hy, paint)
    hy += 32f

    paint.color = muted
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    buildContactsLines(info).forEach { line ->
        canvas.drawText(fitText(line, paint, width - 180f), width / 2f, hy, paint)
        hy += 26f
    }

    // Tracked Title Banner
    paint.color = forest
    paint.textSize = 24f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText("—  OFFICIAL BOOKING RECEIPT  —", width / 2f, 306f, paint)

    // Top-right Angled Heritage Seal Badge
    val sealCx = width - 150f
    val sealCy = 240f
    val sealColors = resolveStatusColors(data.paymentStatus)
    canvas.save()
    canvas.rotate(-14f, sealCx, sealCy)
    val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sealColors.fg }
    sealPaint.alpha = 210
    sealPaint.style = Paint.Style.STROKE
    sealPaint.strokeWidth = 4f
    canvas.drawCircle(sealCx, sealCy, 66f, sealPaint)
    sealPaint.strokeWidth = 1.5f
    canvas.drawCircle(sealCx, sealCy, 56f, sealPaint)

    sealPaint.style = Paint.Style.FILL
    sealPaint.textAlign = Paint.Align.CENTER
    sealPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    val stampWords = data.paymentStatus.ifBlank { "PENDING" }.uppercase().split(" ")
    if (stampWords.size >= 2) {
        sealPaint.textSize = 17f
        canvas.drawText(stampWords[0], sealCx, sealCy - 4f, sealPaint)
        canvas.drawText(stampWords.drop(1).joinToString(" "), sealCx, sealCy + 18f, sealPaint)
    } else {
        sealPaint.textSize = 18f
        canvas.drawText(stampWords.first(), sealCx, sealCy + 7f, sealPaint)
    }
    canvas.restore()

    // Symmetric Top-left Angled Emerald RECEIVED Seal when marked received
    if (data.isReceived && !data.isCancelled) {
        val rx = 132f
        val ry = 240f
        val receivedEmerald = Color.parseColor("#047857")
        val receivedFill = Color.parseColor("#E6F4EF")
        canvas.save()
        canvas.rotate(12f, rx, ry)
        val rSealPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        rSealPaint.color = receivedFill
        rSealPaint.alpha = 215
        rSealPaint.style = Paint.Style.FILL
        canvas.drawCircle(rx, ry, 58f, rSealPaint)

        rSealPaint.color = receivedEmerald
        rSealPaint.alpha = 235
        rSealPaint.style = Paint.Style.STROKE
        rSealPaint.strokeWidth = 4f
        canvas.drawCircle(rx, ry, 58f, rSealPaint)
        rSealPaint.strokeWidth = 1.5f
        canvas.drawCircle(rx, ry, 49f, rSealPaint)

        rSealPaint.style = Paint.Style.FILL
        rSealPaint.textAlign = Paint.Align.CENTER
        rSealPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val displayRecDate = data.receivedDate.trim().takeIf { it.isNotBlank() }?.let {
            AppFormatter.formatDisplayDateString(it).ifBlank { it }
        }
        if (displayRecDate != null) {
            rSealPaint.textSize = 14.5f
            canvas.drawText("✓ RECEIVED", rx, ry - 4f, rSealPaint)
            rSealPaint.textSize = 11.5f
            rSealPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(fitText(displayRecDate, rSealPaint, 84f), rx, ry + 16f, rSealPaint)
        } else {
            rSealPaint.textSize = 15.5f
            canvas.drawText("✓ RECEIVED", rx, ry + 6f, rSealPaint)
        }
        canvas.restore()
    }

    // 3. Boxed Farmer Particulars Ledger
    var curY = 338f
    val fRect = RectF(72f, curY, width - 72f, curY + 266f)
    paint.style = Paint.Style.FILL
    paint.color = parchment
    canvas.drawRect(fRect, paint)
    paint.style = Paint.Style.STROKE
    paint.color = bronze
    paint.strokeWidth = 2f
    canvas.drawRect(fRect, paint)

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = forest
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText("PARTICULARS OF CUSTOMER", 98f, curY + 38f, paint)
    paint.color = bronze
    paint.strokeWidth = 1.5f
    canvas.drawLine(98f, curY + 52f, width - 98f, curY + 52f, paint)

    val farmerRows = listOf(
        Pair("Receipt / Serial No.", data.serialNumber.ifBlank { "N/A" }) to Pair("Booking Date", formatDisplayDateOrFallback(data.bookingDate)),
        Pair("Customer Name", data.farmerName.ifBlank { "N/A" }) to Pair("Contact Phone", data.contactNumber.ifBlank { "N/A" }),
        Pair("Address", data.address.ifBlank { "N/A" }) to Pair("Orchard / Location", data.orchardLocation.ifBlank { "N/A" })
    )
    var fy = curY + 98f
    farmerRows.forEach { (left, right) ->
        paint.textAlign = Paint.Align.LEFT
        paint.color = bronzeDark
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText(left.first.uppercase(), 98f, fy, paint)
        canvas.drawText(right.first.uppercase(), 560f, fy, paint)

        paint.color = ink
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        canvas.drawText(fitText(left.second, paint, 430f), 98f, fy + 28f, paint)
        canvas.drawText(fitText(right.second, paint, 415f), 560f, fy + 28f, paint)
        fy += 68f
    }

    curY += 294f

    // 4. Schedule of Order
    val oRect = RectF(72f, curY, width - 72f, curY + orderBlockH)
    paint.style = Paint.Style.FILL
    paint.color = Color.WHITE
    canvas.drawRect(oRect, paint)
    paint.style = Paint.Style.STROKE
    paint.color = bronze
    paint.strokeWidth = 2f
    canvas.drawRect(oRect, paint)

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = forest
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText("SCHEDULE OF ORDER", 98f, curY + 38f, paint)
    paint.textAlign = Paint.Align.RIGHT
    paint.color = bronzeDark
    paint.textSize = 17f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    canvas.drawText(data.serviceCategory.ifBlank { "Plant Booking" }, width - 98f, curY + 38f, paint)
    paint.color = bronze
    paint.strokeWidth = 1.5f
    canvas.drawLine(98f, curY + 52f, width - 98f, curY + 52f, paint)

    if (parsedLines.isNotEmpty()) {
        val thY = curY + 86f
        paint.color = bronzeDark
        paint.textSize = 17f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("VARIETY", 98f, thY, paint)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("QTY", 580f, thY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("RATE", 770f, thY, paint)
        canvas.drawText("SUBTOTAL", width - 98f, thY, paint)
        paint.color = bronze
        paint.strokeWidth = 1.2f
        canvas.drawLine(98f, thY + 12f, width - 98f, thY + 12f, paint)

        var ry = thY + 46f
        var sumQty = 0
        var sumAmt = 0.0
        parsedLines.forEach { line ->
            sumQty += line.quantity
            val amt = line.quantity * line.unitPrice
            sumAmt += amt
            paint.color = ink
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(fitText(formatVarietyLabel(line), paint, 430f), 98f, ry, paint)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("${line.quantity}", 580f, ry, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(AppFormatter.formatMoney(line.unitPrice), 770f, ry, paint)
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            canvas.drawText(AppFormatter.formatMoney(amt), width - 98f, ry, paint)
            ry += 52f
        }
        paint.color = bronze
        paint.strokeWidth = 1.5f
        canvas.drawLine(98f, ry - 20f, width - 98f, ry - 20f, paint)
        paint.color = forest
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Total ($sumQty Plants)  ·  Delivery: ${formatDisplayDateOrFallback(data.expectedDelivery)}", 98f, ry + 14f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(AppFormatter.formatMoney(sumAmt), width - 98f, ry + 14f, paint)
    } else {
        var ry = curY + 96f
        specs.forEach { (label, value) ->
            paint.textAlign = Paint.Align.LEFT
            paint.color = muted
            paint.textSize = 19f
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            canvas.drawText(label, 98f, ry, paint)
            paint.textAlign = Paint.Align.RIGHT
            paint.color = ink
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            canvas.drawText(fitText(value, paint, 540f), width - 98f, ry, paint)
            ry += 46f
        }
    }

    curY += orderBlockH + 28f

    // 5. Bold Tabular Financial Box
    val finRect = RectF(72f, curY, width - 72f, curY + finBoxH)
    paint.style = Paint.Style.FILL
    paint.color = parchment
    canvas.drawRect(finRect, paint)
    paint.style = Paint.Style.STROKE
    paint.color = forest
    paint.strokeWidth = 2.5f
    canvas.drawRect(finRect, paint)

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.color = forest
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText("FINANCIAL SUMMARY", 98f, curY + 38f, paint)
    paint.color = bronze
    paint.strokeWidth = 1.5f
    canvas.drawLine(98f, curY + 52f, width - 98f, curY + 52f, paint)

    var finY = curY + 96f
    val finItems = listOf(
        Triple("Total Amount", AppFormatter.formatMoney(data.totalAmount), ink),
        Triple("Amount Paid", AppFormatter.formatMoney(data.amountPaid), Color.parseColor("#047857")),
        Triple("Remaining Balance Due", AppFormatter.formatMoney(data.remainingBalance), if (data.remainingBalance > 0.01) Color.parseColor("#991B1B") else Color.parseColor("#047857"))
    )
    finItems.forEachIndexed { idx, (label, amt, col) ->
        if (idx == 2) {
            paint.color = Color.parseColor("#EFE9DA")
            canvas.drawRect(74f, finY - 32f, width - 74f, finY + 18f, paint)
        }
        paint.textAlign = Paint.Align.LEFT
        paint.color = if (idx == 2) forest else ink
        paint.textSize = if (idx == 2) 22f else 20f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText(label, 98f, finY, paint)
        paint.textAlign = Paint.Align.RIGHT
        paint.color = col
        canvas.drawText(amt, width - 98f, finY, paint)
        finY += 52f
    }

    if (hasBank) {
        paint.color = bronze
        paint.strokeWidth = 1f
        canvas.drawLine(98f, finY - 22f, width - 98f, finY - 22f, paint)
        finY += 12f
        bankRows.forEach { (label, valStr) ->
            paint.textAlign = Paint.Align.LEFT
            paint.color = muted
            paint.textSize = 18f
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            canvas.drawText(label, 98f, finY, paint)
            paint.textAlign = Paint.Align.RIGHT
            paint.color = ink
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            canvas.drawText(fitText(valStr, paint, 500f), width - 98f, finY, paint)
            finY += 42f
        }
    }

    curY += finBoxH + 34f

    // 6. Bottom QR Frame (Left) + Formal Authorized Signatory (Right)
    val qrFrame = RectF(72f, curY, 312f, curY + 240f)
    paint.style = Paint.Style.FILL
    paint.color = Color.WHITE
    canvas.drawRect(qrFrame, paint)
    paint.style = Paint.Style.STROKE
    paint.color = bronze
    paint.strokeWidth = 2f
    canvas.drawRect(qrFrame, paint)

    val qrBitmap = generateStyledQrBitmap(buildReceiptDeepLink(data), 168, forest, Color.WHITE)
    if (qrBitmap != null) {
        canvas.drawBitmap(qrBitmap, qrFrame.centerX() - 84f, qrFrame.top + 20f, null)
    }
    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.CENTER
    paint.color = forest
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText("Scan to Verify", qrFrame.centerX(), qrFrame.bottom - 18f, paint)

    // Right Authorized Signatory Block
    loadNurseryStamp(context, 150)?.let { stamp ->
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 115 }
        canvas.save()
        canvas.rotate(-10f, width - 250f, curY + 110f)
        canvas.drawBitmap(stamp, width - 325f, curY + 35f, sp)
        canvas.restore()
    }

    paint.textAlign = Paint.Align.RIGHT
    paint.color = forest
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    canvas.drawText("For ${info.businessName.ifBlank { "BaagBaan Boi" }}", width - 86f, curY + 58f, paint)

    paint.color = forest
    paint.strokeWidth = 2f
    canvas.drawLine(width - 420f, curY + 186f, width - 86f, curY + 186f, paint)

    paint.color = ink
    paint.textSize = 20f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    paint.textAlign = Paint.Align.CENTER
    canvas.drawText("Authorized Signatory", width - 253f, curY + 216f, paint)

    // 7. Heritage Footer
    paint.textAlign = Paint.Align.CENTER
    paint.color = bronzeDark
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    canvas.drawText("Thank you for your valued patronage", width / 2f, height - 82f, paint)
    paint.color = muted
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    val fullAddr = info.address.ifBlank { "Ramnagri 192303, Shopian, Jammu & Kashmir" }
    canvas.drawText(fitText(fullAddr, paint, width - 160f), width / 2f, height - 56f, paint)

    return bitmap
}

internal fun drawReceivedPillBadge(
    canvas: Canvas,
    rightX: Float,
    topY: Float,
    height: Float,
    receivedDate: String,
    maxWidth: Float,
    fontSize: Float = 16f,
    strokeWidth: Float = 2f
): Float {
    val bg = Color.parseColor("#E6F4EF")
    val border = Color.parseColor("#059669")
    val fg = Color.parseColor("#047857")
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = fontSize
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val cleanDate = receivedDate.trim().takeIf { it.isNotBlank() }?.let {
        AppFormatter.formatDisplayDateString(it).ifBlank { it }
    }
    val withDate = if (cleanDate != null) "✓ RECEIVED • $cleanDate" else "✓ RECEIVED"
    val label = if (paint.measureText(withDate) + 34f <= maxWidth) withDate else "✓ RECEIVED"
    val pillW = (paint.measureText(label) + 34f).coerceIn(124f, maxWidth)
    val rect = RectF(rightX - pillW, topY, rightX, topY + height)

    paint.style = Paint.Style.FILL
    paint.color = bg
    canvas.drawRoundRect(rect, height / 2f, height / 2f, paint)

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = strokeWidth
    paint.color = border
    canvas.drawRoundRect(rect, height / 2f, height / 2f, paint)

    paint.style = Paint.Style.FILL
    paint.color = fg
    paint.textAlign = Paint.Align.CENTER
    val textBaseline = rect.centerY() - ((paint.descent() + paint.ascent()) / 2f)
    canvas.drawText(label, rect.centerX(), textBaseline, paint)
    return pillW
}
