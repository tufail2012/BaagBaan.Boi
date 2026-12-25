package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Handler
import android.os.Looper
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.AdvancePayment
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.BusinessInfoRepository
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.data.Worker
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Generates and shares a branded A4 Executive Business P&L & Cashflow Report PDF.
 * Designed to run on a background thread (e.g., Dispatchers.IO); all UI actions
 * (Toast / share chooser) are safely dispatched to the main looper.
 */
internal fun exportBusinessPnlPdf(
    context: Context,
    timeRangeLabel: String,
    snapshot: DashboardSnapshot,
    payFlowSnapshot: PayFlowUdhaarSnapshot,
    payFlowTransactions: List<PayFlowTransaction>,
    advancePayments: List<AdvancePayment>,
    attendanceRecords: List<AttendanceRecord>,
    workers: List<Worker>
) {
    val mainHandler = Handler(Looper.getMainLooper())
    val business = BusinessInfoRepository.currentBusinessInfo

    // --- 1. Aggregate 3-Type PayFlow Cash Inflows / Outflows ---
    var payFlowGot = 0.0
    var payFlowPaidOut = 0.0
    var payFlowGave = 0.0
    for (tx in payFlowTransactions) {
        val amount = tx.amount.coerceAtLeast(0.0)
        when (tx.type.trim().uppercase(Locale.ROOT)) {
            PayFlowTxType.GOT -> payFlowGot += amount
            PayFlowTxType.PAID -> payFlowPaidOut += amount
            PayFlowTxType.GAVE -> payFlowGave += amount
            else -> payFlowGave += amount
        }
    }

    // --- 2. Aggregate Worker Advances & Estimated Wages ---
    val workerAdvancesPaid = advancePayments.sumOf { it.amount.coerceAtLeast(0.0) }
    val workersById = workers.associateBy { it.workerId }
    var estimatedWages = 0.0
    var presentDays = 0
    var halfDays = 0
    for (rec in attendanceRecords) {
        val dailyRate = workersById[rec.workerId]?.dailyRate?.coerceAtLeast(0.0) ?: 0.0
        when (rec.status) {
            AttendanceStatus.PRESENT -> {
                estimatedWages += dailyRate
                presentDays++
            }
            AttendanceStatus.HALF_DAY -> {
                estimatedWages += dailyRate * 0.5
                halfDays++
            }
            AttendanceStatus.ABSENT -> Unit
        }
    }

    // --- 3. Totals & Ratios ---
    val bookingCollections = snapshot.totalPaid.coerceAtLeast(0.0)
    val totalInflows = bookingCollections + payFlowGot
    val totalOutflows = payFlowPaidOut + payFlowGave + workerAdvancesPaid + estimatedWages
    val netCashflow = totalInflows - totalOutflows

    val totalTrackedPlants = snapshot.deliveredPlantsCount + snapshot.pendingDeliveryPlantsCount
    val deliveryPct = when {
        totalTrackedPlants > 0 -> (snapshot.deliveredPlantsCount.toFloat() / totalTrackedPlants.toFloat())
        snapshot.totalActiveBookingsCount > 0 -> (snapshot.deliveredBookingsCount.toFloat() / snapshot.totalActiveBookingsCount.toFloat())
        else -> 0f
    }.coerceIn(0f, 1f)
    val deliveryPctInt = (deliveryPct * 100f).roundToInt()

    val pageW = 595
    val pageH = 842
    val marginX = 32f
    val contentW = pageW - (marginX * 2f)
    val footerReserve = 42f
    val maxContentY = pageH - footerReserve

    val slateDark = Color.parseColor("#0F172A")
    val slateMid = Color.parseColor("#334155")
    val slateMuted = Color.parseColor("#64748B")
    val emeraldDark = Color.parseColor("#047857")
    val emeraldBg = Color.parseColor("#ECFDF5")
    val emeraldBorder = Color.parseColor("#A7F3D0")
    val crimsonDark = Color.parseColor("#BE123C")
    val crimsonBg = Color.parseColor("#FFF1F2")
    val crimsonBorder = Color.parseColor("#FECDD3")
    val indigoDark = Color.parseColor("#4338CA")
    val indigoBg = Color.parseColor("#EEF2FF")
    val indigoBorder = Color.parseColor("#C7D2FE")
    val amberDark = Color.parseColor("#B45309")
    val amberBg = Color.parseColor("#FFFBEB")
    val amberBorder = Color.parseColor("#FDE68A")
    val rowAltBg = Color.parseColor("#F8FAFC")
    val lineColor = Color.parseColor("#E2E8F0")

    val generatedStamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())

    // Reusable paints
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 0.85f
    }
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineColor
        strokeWidth = 0.7f
    }
    val headerBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        textSize = 9.2f
    }
    val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#34D399")
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 8.6f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateDark
        textSize = 10.6f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateDark
        textSize = 8.6f
    }
    val cellBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateDark
        textSize = 8.6f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val cellMutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateMuted
        textSize = 7.8f
    }
    val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 8f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateMuted
        textSize = 7.2f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 12.6f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val kpiSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateMuted
        textSize = 7.1f
    }
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateMuted
        textSize = 7.6f
    }

    fun ellipsize(text: String, paint: TextPaint, maxW: Float): String {
        if (maxW <= 4f) return ""
        return TextUtils.ellipsize(text, paint, maxW, TextUtils.TruncateAt.END).toString()
    }

    fun drawMoneyRight(canvas: Canvas, text: String, rightX: Float, y: Float, paint: TextPaint) {
        val w = paint.measureText(text)
        canvas.drawText(text, rightX - w, y, paint)
    }

    val pdf = PdfDocument()
    val startedPages = mutableListOf<PdfDocument.Page>()
    var currentPage: PdfDocument.Page? = null
    lateinit var canvas: Canvas
    var y = 0f

    fun startNewPage(isContinuation: Boolean) {
        currentPage?.let { pdf.finishPage(it) }
        val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, startedPages.size + 1).create()
        val page = pdf.startPage(pageInfo)
        startedPages.add(page)
        currentPage = page
        canvas = page.canvas

        if (!isContinuation) {
            // Full branded executive header
            bgPaint.color = slateDark
            canvas.drawRect(0f, 0f, pageW.toFloat(), 112f, bgPaint)

            // Emerald accent top stripe
            bgPaint.color = Color.parseColor("#10B981")
            canvas.drawRect(0f, 0f, pageW.toFloat(), 4f, bgPaint)

            val brandText = business.businessName.ifBlank { "BAAGBAAN BOI" }
            canvas.drawText(brandText, marginX, 34f, headerBrandPaint)
            val tagline = listOf(business.tagline, business.address)
                .filter { it.isNotBlank() }
                .joinToString("  •  ")
            if (tagline.isNotEmpty()) {
                canvas.drawText(ellipsize(tagline, TextPaint(headerSubPaint), contentW - 140f), marginX, 50f, headerSubPaint)
            }
            val contactLine = buildString {
                if (business.contactNumbers.isNotEmpty()) {
                    append(business.contactNumbers.take(2).joinToString(" / "))
                }
                if (business.registrationNumber.isNotBlank()) {
                    if (isNotEmpty()) append("  •  ")
                    append("Reg: ${business.registrationNumber}")
                }
            }
            if (contactLine.isNotEmpty()) {
                canvas.drawText(ellipsize(contactLine, TextPaint(headerSubPaint), contentW - 140f), marginX, 64f, headerSubPaint)
            }

            canvas.drawText("EXECUTIVE BUSINESS P&L & CASHFLOW REPORT", marginX, 90f, headerTitlePaint)
            canvas.drawText("Generated $generatedStamp", marginX, 102f, headerSubPaint)

            // Period pill on top-right
            val pillLabel = "PERIOD: ${timeRangeLabel.uppercase(Locale.ROOT)}"
            val pillW = (badgeTextPaint.measureText(pillLabel) + 22f).coerceAtLeast(88f)
            val pillRect = RectF(pageW - marginX - pillW, 24f, pageW - marginX, 46f)
            bgPaint.color = Color.parseColor("#10B981")
            canvas.drawRoundRect(pillRect, 11f, 11f, bgPaint)
            canvas.drawText(pillLabel, pillRect.centerX(), pillRect.centerY() + 3.2f, badgeTextPaint)

            y = 132f
        } else {
            // Compact continuation header
            bgPaint.color = slateDark
            canvas.drawRect(0f, 0f, pageW.toFloat(), 44f, bgPaint)
            bgPaint.color = Color.parseColor("#10B981")
            canvas.drawRect(0f, 0f, pageW.toFloat(), 3f, bgPaint)
            canvas.drawText(
                "${business.businessName.ifBlank { "BAAGBAAN BOI" }}  —  Executive P&L & Cashflow ($timeRangeLabel)",
                marginX,
                28f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 10.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )
            y = 64f
        }
    }

    fun ensureSpace(needed: Float) {
        if (y + needed > maxContentY) {
            startNewPage(isContinuation = true)
        }
    }

    fun drawSectionTitle(label: String, accentColor: Int) {
        ensureSpace(28f)
        bgPaint.color = accentColor
        canvas.drawRoundRect(RectF(marginX, y - 9f, marginX + 4f, y + 3f), 2f, 2f, bgPaint)
        canvas.drawText(label, marginX + 10f, y + 1f, sectionTitlePaint)
        y += 12f
    }

    fun drawLineItemRow(
        label: String,
        subtitle: String?,
        amountText: String,
        amountColor: Int,
        rowLeft: Float,
        rowWidth: Float,
        rowY: Float,
        alt: Boolean,
        isTotal: Boolean = false
    ): Float {
        val rowH = if (subtitle.isNullOrBlank()) 22f else 28f
        if (isTotal) {
            bgPaint.color = Color.parseColor("#F1F5F9")
            canvas.drawRect(rowLeft, rowY, rowLeft + rowWidth, rowY + rowH, bgPaint)
            canvas.drawLine(rowLeft, rowY, rowLeft + rowWidth, rowY, Paint(linePaint).apply { color = slateMid; strokeWidth = 1f })
        } else if (alt) {
            bgPaint.color = rowAltBg
            canvas.drawRect(rowLeft, rowY, rowLeft + rowWidth, rowY + rowH, bgPaint)
        }
        val textPaint = if (isTotal) cellBoldPaint else cellPaint
        val labelMaxW = rowWidth - 96f
        canvas.drawText(
            ellipsize(label, textPaint, labelMaxW),
            rowLeft + 8f,
            rowY + if (subtitle.isNullOrBlank()) 14.5f else 12.5f,
            textPaint
        )
        if (!subtitle.isNullOrBlank()) {
            canvas.drawText(
                ellipsize(subtitle, cellMutedPaint, labelMaxW),
                rowLeft + 8f,
                rowY + 23f,
                cellMutedPaint
            )
        }
        val moneyPaint = TextPaint(cellBoldPaint).apply { color = amountColor }
        drawMoneyRight(
            canvas,
            amountText,
            rowLeft + rowWidth - 8f,
            rowY + (rowH / 2f) + 3.2f,
            moneyPaint
        )
        canvas.drawLine(rowLeft, rowY + rowH, rowLeft + rowWidth, rowY + rowH, linePaint)
        return rowY + rowH
    }

    try {
        startNewPage(isContinuation = false)

        // ============================================================
        // SECTION 1 & 2: CASH INFLOWS & CASH OUTFLOWS (side-by-side)
        // ============================================================
        val colGap = 14f
        val halfW = (contentW - colGap) / 2f
        val leftColX = marginX
        val rightColX = marginX + halfW + colGap

        // Left Card: CASH INFLOWS
        val panelTopY = y
        val headerH = 24f
        bgPaint.color = emeraldDark
        canvas.drawRoundRect(RectF(leftColX, panelTopY, leftColX + halfW, panelTopY + headerH), 6f, 6f, bgPaint)
        canvas.drawRect(leftColX, panelTopY + 12f, leftColX + halfW, panelTopY + headerH, bgPaint)
        canvas.drawText("1. CASH INFLOWS", leftColX + 10f, panelTopY + 15.5f, tableHeaderPaint)

        var inY = panelTopY + headerH
        inY = drawLineItemRow(
            label = "Booking Collections",
            subtitle = "Paid across all 6 booking books",
            amountText = AppFormatter.formatMoneyWhole(bookingCollections),
            amountColor = emeraldDark,
            rowLeft = leftColX,
            rowWidth = halfW,
            rowY = inY,
            alt = false
        )
        inY = drawLineItemRow(
            label = "PayFlow Udhaar Recovered",
            subtitle = "Transactions marked Wapas Mila (GOT)",
            amountText = AppFormatter.formatMoneyWhole(payFlowGot),
            amountColor = emeraldDark,
            rowLeft = leftColX,
            rowWidth = halfW,
            rowY = inY,
            alt = true
        )
        // Spacer lines to visually balance with the 4-row outflows card
        val balancedBottomPad = 28f + 28f
        bgPaint.color = Color.WHITE
        canvas.drawRect(leftColX, inY, leftColX + halfW, inY + balancedBottomPad, bgPaint)
        canvas.drawText(
            "Total Inflows includes cash/UPI/bank receipts",
            leftColX + 8f,
            inY + 18f,
            cellMutedPaint
        )
        canvas.drawText(
            "received in the selected period ($timeRangeLabel).",
            leftColX + 8f,
            inY + 30f,
            cellMutedPaint
        )
        inY += balancedBottomPad
        inY = drawLineItemRow(
            label = "TOTAL CASH INFLOWS",
            subtitle = null,
            amountText = AppFormatter.formatMoneyWhole(totalInflows),
            amountColor = emeraldDark,
            rowLeft = leftColX,
            rowWidth = halfW,
            rowY = inY,
            alt = false,
            isTotal = true
        )
        strokePaint.color = emeraldBorder
        canvas.drawRoundRect(RectF(leftColX, panelTopY, leftColX + halfW, inY), 6f, 6f, strokePaint)

        // Right Card: CASH OUTFLOWS
        bgPaint.color = crimsonDark
        canvas.drawRoundRect(RectF(rightColX, panelTopY, rightColX + halfW, panelTopY + headerH), 6f, 6f, bgPaint)
        canvas.drawRect(rightColX, panelTopY + 12f, rightColX + halfW, panelTopY + headerH, bgPaint)
        canvas.drawText("2. CASH OUTFLOWS", rightColX + 10f, panelTopY + 15.5f, tableHeaderPaint)

        var outY = panelTopY + headerH
        outY = drawLineItemRow(
            label = "PayFlow Normal Paid Out",
            subtitle = "Non-returnable expenses (PAID)",
            amountText = AppFormatter.formatMoneyWhole(payFlowPaidOut),
            amountColor = crimsonDark,
            rowLeft = rightColX,
            rowWidth = halfW,
            rowY = outY,
            alt = false
        )
        outY = drawLineItemRow(
            label = "PayFlow Udhaar Disbursed",
            subtitle = "Lent / recoverable given (GAVE)",
            amountText = AppFormatter.formatMoneyWhole(payFlowGave),
            amountColor = crimsonDark,
            rowLeft = rightColX,
            rowWidth = halfW,
            rowY = outY,
            alt = true
        )
        outY = drawLineItemRow(
            label = "Worker Advances Paid",
            subtitle = "${advancePayments.size} advance ${if (advancePayments.size == 1) "entry" else "entries"}",
            amountText = AppFormatter.formatMoneyWhole(workerAdvancesPaid),
            amountColor = crimsonDark,
            rowLeft = rightColX,
            rowWidth = halfW,
            rowY = outY,
            alt = false
        )
        outY = drawLineItemRow(
            label = "Estimated Worker Wages",
            subtitle = "$presentDays full + $halfDays half days",
            amountText = AppFormatter.formatMoneyWhole(estimatedWages),
            amountColor = crimsonDark,
            rowLeft = rightColX,
            rowWidth = halfW,
            rowY = outY,
            alt = true
        )
        outY = drawLineItemRow(
            label = "TOTAL CASH OUTFLOWS",
            subtitle = null,
            amountText = AppFormatter.formatMoneyWhole(totalOutflows),
            amountColor = crimsonDark,
            rowLeft = rightColX,
            rowWidth = halfW,
            rowY = outY,
            alt = false,
            isTotal = true
        )
        strokePaint.color = crimsonBorder
        canvas.drawRoundRect(RectF(rightColX, panelTopY, rightColX + halfW, outY), 6f, 6f, strokePaint)

        y = maxOf(inY, outY) + 20f

        // ============================================================
        // SECTION 3: NET CASH POSITION & RECEIVABLES (4 KPI Cards)
        // ============================================================
        drawSectionTitle("3. NET CASH POSITION, RECEIVABLES & DELIVERY READINESS", indigoDark)
        ensureSpace(78f)

        val cardGap = 8f
        val kpiW = (contentW - cardGap * 3f) / 4f
        val kpiH = 68f
        val netPositive = netCashflow >= 0.0

        data class PdfKpi(
            val label: String,
            val value: String,
            val sub: String,
            val bg: Int,
            val border: Int,
            val textColor: Int,
            val progress: Float? = null
        )

        val kpis = listOf(
            PdfKpi(
                label = "NET CASHFLOW",
                value = (if (netPositive) "+" else "-") + AppFormatter.formatMoneyWhole(kotlin.math.abs(netCashflow)),
                sub = "Inflows - Outflows",
                bg = if (netPositive) emeraldBg else crimsonBg,
                border = if (netPositive) emeraldBorder else crimsonBorder,
                textColor = if (netPositive) emeraldDark else crimsonDark
            ),
            PdfKpi(
                label = "PENDING BOOKING DUES",
                value = AppFormatter.formatMoneyWhole(snapshot.totalPending),
                sub = "${snapshot.pendingBookingsCount} unpaid/partial",
                bg = amberBg,
                border = amberBorder,
                textColor = amberDark
            ),
            PdfKpi(
                label = "WAPAS LENA (UDHAAR)",
                value = AppFormatter.formatMoneyWhole(payFlowSnapshot.recoverableUdhaarTotal),
                sub = "${payFlowSnapshot.pendingUdhaarPartyCount} parties (GAVE - GOT)",
                bg = indigoBg,
                border = indigoBorder,
                textColor = indigoDark
            ),
            PdfKpi(
                label = "DELIVERY READINESS",
                value = "$deliveryPctInt%",
                sub = "${AppFormatter.formatNumber(snapshot.deliveredPlantsCount)} del. / ${AppFormatter.formatNumber(snapshot.pendingDeliveryPlantsCount)} left",
                bg = emeraldBg,
                border = emeraldBorder,
                textColor = emeraldDark,
                progress = deliveryPct
            )
        )

        kpis.forEachIndexed { i, kpi ->
            val left = marginX + i * (kpiW + cardGap)
            val rect = RectF(left, y, left + kpiW, y + kpiH)
            bgPaint.color = kpi.bg
            canvas.drawRoundRect(rect, 8f, 8f, bgPaint)
            strokePaint.color = kpi.border
            canvas.drawRoundRect(rect, 8f, 8f, strokePaint)

            canvas.drawText(ellipsize(kpi.label, TextPaint(kpiLabelPaint), kpiW - 14f), left + 8f, y + 16f, kpiLabelPaint)
            kpiValuePaint.color = kpi.textColor
            val valueSize = if (kpi.value.length > 10) 10.6f else 12.6f
            kpiValuePaint.textSize = valueSize
            canvas.drawText(ellipsize(kpi.value, TextPaint(kpiValuePaint), kpiW - 14f), left + 8f, y + 36f, kpiValuePaint)
            canvas.drawText(ellipsize(kpi.sub, kpiSubPaint, kpiW - 14f), left + 8f, y + (if (kpi.progress != null) 49f else 54f), kpiSubPaint)

            if (kpi.progress != null) {
                val barLeft = left + 8f
                val barRight = left + kpiW - 8f
                val barTop = y + 56f
                val barH = 5f
                bgPaint.color = Color.parseColor("#CBD5E1")
                canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barTop + barH), 2.5f, 2.5f, bgPaint)
                if (kpi.progress > 0.01f) {
                    bgPaint.color = emeraldDark
                    val filledW = (barRight - barLeft) * kpi.progress.coerceIn(0f, 1f)
                    canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + filledW, barTop + barH), 2.5f, 2.5f, bgPaint)
                }
            }
        }
        y += kpiH + 22f

        // ============================================================
        // SECTION 4: SERVICE BREAKDOWN TABLE (All 6 Booking Categories)
        // ============================================================
        drawSectionTitle("4. SERVICE BREAKDOWN (ALL 6 BOOKING CATEGORIES)", Color.parseColor("#0D9488"))
        ensureSpace(24f + (snapshot.serviceSummaries.size + 1) * 21f)

        val svcCols = floatArrayOf(0.28f, 0.11f, 0.12f, 0.17f, 0.16f, 0.16f)
        val svcWidths = FloatArray(svcCols.size) { svcCols[it] * contentW }
        val svcLeft = FloatArray(svcCols.size)
        var accX = marginX
        for (i in svcWidths.indices) {
            svcLeft[i] = accX
            accX += svcWidths[i]
        }

        // Table Header
        bgPaint.color = slateDark
        canvas.drawRoundRect(RectF(marginX, y, marginX + contentW, y + 22f), 5f, 5f, bgPaint)
        canvas.drawRect(marginX, y + 11f, marginX + contentW, y + 22f, bgPaint)
        val svcHeaders = arrayOf("Service Category", "Bookings", "Plants", "Total Value", "Collected", "Pending")
        for (i in svcHeaders.indices) {
            if (i == 0) {
                canvas.drawText(svcHeaders[i], svcLeft[i] + 8f, y + 14.5f, tableHeaderPaint)
            } else {
                val tw = tableHeaderPaint.measureText(svcHeaders[i])
                canvas.drawText(svcHeaders[i], svcLeft[i] + svcWidths[i] - 8f - tw, y + 14.5f, tableHeaderPaint)
            }
        }
        y += 22f

        var totBookings = 0
        var totPlants = 0
        var totRev = 0.0
        var totCollected = 0.0
        var totPending = 0.0

        snapshot.serviceSummaries.forEachIndexed { idx, svc ->
            ensureSpace(22f)
            val collected = (svc.totalRevenue - svc.totalPending).coerceAtLeast(0.0)
            totBookings += svc.bookingsCount
            totPlants += svc.totalPlants
            totRev += svc.totalRevenue
            totCollected += collected
            totPending += svc.totalPending

            val rowH = 21f
            if (idx % 2 == 1) {
                bgPaint.color = rowAltBg
                canvas.drawRect(marginX, y, marginX + contentW, y + rowH, bgPaint)
            }
            canvas.drawText(ellipsize(svc.serviceName, cellBoldPaint, svcWidths[0] - 12f), svcLeft[0] + 8f, y + 14f, cellBoldPaint)
            drawMoneyRight(canvas, AppFormatter.formatNumber(svc.bookingsCount), svcLeft[1] + svcWidths[1] - 8f, y + 14f, cellPaint)
            drawMoneyRight(canvas, AppFormatter.formatNumber(svc.totalPlants), svcLeft[2] + svcWidths[2] - 8f, y + 14f, cellPaint)
            drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(svc.totalRevenue), svcLeft[3] + svcWidths[3] - 8f, y + 14f, cellPaint)
            drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(collected), svcLeft[4] + svcWidths[4] - 8f, y + 14f, TextPaint(cellPaint).apply { color = emeraldDark })
            drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(svc.totalPending), svcLeft[5] + svcWidths[5] - 8f, y + 14f, TextPaint(cellPaint).apply { color = if (svc.totalPending > 0.01) crimsonDark else slateMuted })
            canvas.drawLine(marginX, y + rowH, marginX + contentW, y + rowH, linePaint)
            y += rowH
        }

        // Totals Row
        val totalRowH = 23f
        bgPaint.color = Color.parseColor("#E2E8F0")
        canvas.drawRect(marginX, y, marginX + contentW, y + totalRowH, bgPaint)
        canvas.drawText("TOTAL (ALL SERVICES)", svcLeft[0] + 8f, y + 15f, cellBoldPaint)
        drawMoneyRight(canvas, AppFormatter.formatNumber(totBookings), svcLeft[1] + svcWidths[1] - 8f, y + 15f, cellBoldPaint)
        drawMoneyRight(canvas, AppFormatter.formatNumber(totPlants), svcLeft[2] + svcWidths[2] - 8f, y + 15f, cellBoldPaint)
        drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(totRev), svcLeft[3] + svcWidths[3] - 8f, y + 15f, cellBoldPaint)
        drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(totCollected), svcLeft[4] + svcWidths[4] - 8f, y + 15f, TextPaint(cellBoldPaint).apply { color = emeraldDark })
        drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(totPending), svcLeft[5] + svcWidths[5] - 8f, y + 15f, TextPaint(cellBoldPaint).apply { color = if (totPending > 0.01) crimsonDark else slateDark })
        y += totalRowH + 22f

        // ============================================================
        // SECTION 5: TOP 5 VARIETIES & TOP 5 VILLAGES
        // ============================================================
        val tableHeightEst = 36f + maxOf(snapshot.topVarieties.size, snapshot.topVillages.size, 1) * 21f
        ensureSpace(tableHeightEst)
        drawSectionTitle("5. TOP 5 VARIETIES & TOP 5 VILLAGES", amberDark)

        val leaderTopY = y
        val leadGap = 14f
        val leftLeadW = contentW * 0.43f
        val rightLeadW = contentW - leftLeadW - leadGap
        val leftLeadX = marginX
        val rightLeadX = marginX + leftLeadW + leadGap

        // Left: Top 5 Varieties
        bgPaint.color = slateMid
        canvas.drawRoundRect(RectF(leftLeadX, leaderTopY, leftLeadX + leftLeadW, leaderTopY + 21f), 5f, 5f, bgPaint)
        canvas.drawRect(leftLeadX, leaderTopY + 11f, leftLeadX + leftLeadW, leaderTopY + 21f, bgPaint)
        canvas.drawText("#   Variety / Rootstock", leftLeadX + 8f, leaderTopY + 14f, tableHeaderPaint)
        val pHead = "Plants / Bk."
        canvas.drawText(pHead, leftLeadX + leftLeadW - 8f - tableHeaderPaint.measureText(pHead), leaderTopY + 14f, tableHeaderPaint)

        var vy = leaderTopY + 21f
        if (snapshot.topVarieties.isEmpty()) {
            canvas.drawText("No variety data in this period.", leftLeadX + 8f, vy + 15f, cellMutedPaint)
            vy += 22f
        } else {
            snapshot.topVarieties.forEachIndexed { idx, v ->
                if (idx % 2 == 1) {
                    bgPaint.color = rowAltBg
                    canvas.drawRect(leftLeadX, vy, leftLeadX + leftLeadW, vy + 21f, bgPaint)
                }
                canvas.drawText("${idx + 1}.", leftLeadX + 8f, vy + 14f, cellBoldPaint)
                canvas.drawText(ellipsize(v.name, cellPaint, leftLeadW - 96f), leftLeadX + 24f, vy + 14f, cellPaint)
                drawMoneyRight(
                    canvas,
                    "${AppFormatter.formatNumber(v.totalPlants)} (${v.bookingCount})",
                    leftLeadX + leftLeadW - 8f,
                    vy + 14f,
                    cellBoldPaint
                )
                canvas.drawLine(leftLeadX, vy + 21f, leftLeadX + leftLeadW, vy + 21f, linePaint)
                vy += 21f
            }
        }
        strokePaint.color = lineColor
        canvas.drawRoundRect(RectF(leftLeadX, leaderTopY, leftLeadX + leftLeadW, vy), 5f, 5f, strokePaint)

        // Right: Top 5 Villages
        bgPaint.color = slateMid
        canvas.drawRoundRect(RectF(rightLeadX, leaderTopY, rightLeadX + rightLeadW, leaderTopY + 21f), 5f, 5f, bgPaint)
        canvas.drawRect(rightLeadX, leaderTopY + 11f, rightLeadX + rightLeadW, leaderTopY + 21f, bgPaint)
        canvas.drawText("#   Village", rightLeadX + 8f, leaderTopY + 14f, tableHeaderPaint)
        val vPlantsHdr = "Plants"
        val vRevHdr = "Revenue"
        val vDueHdr = "Due"
        canvas.drawText(vDueHdr, rightLeadX + rightLeadW - 8f - tableHeaderPaint.measureText(vDueHdr), leaderTopY + 14f, tableHeaderPaint)
        canvas.drawText(vRevHdr, rightLeadX + rightLeadW - 64f - tableHeaderPaint.measureText(vRevHdr), leaderTopY + 14f, tableHeaderPaint)
        canvas.drawText(vPlantsHdr, rightLeadX + rightLeadW - 122f - tableHeaderPaint.measureText(vPlantsHdr), leaderTopY + 14f, tableHeaderPaint)

        var lvy = leaderTopY + 21f
        if (snapshot.topVillages.isEmpty()) {
            canvas.drawText("No village data in this period.", rightLeadX + 8f, lvy + 15f, cellMutedPaint)
            lvy += 22f
        } else {
            snapshot.topVillages.forEachIndexed { idx, v ->
                if (idx % 2 == 1) {
                    bgPaint.color = rowAltBg
                    canvas.drawRect(rightLeadX, lvy, rightLeadX + rightLeadW, lvy + 21f, bgPaint)
                }
                canvas.drawText("${idx + 1}.", rightLeadX + 8f, lvy + 14f, cellBoldPaint)
                canvas.drawText(ellipsize(v.village, cellPaint, rightLeadW - 170f), rightLeadX + 24f, lvy + 14f, cellPaint)
                drawMoneyRight(canvas, AppFormatter.formatNumber(v.totalPlants), rightLeadX + rightLeadW - 122f, lvy + 14f, cellPaint)
                drawMoneyRight(canvas, AppFormatter.formatMoneyWhole(v.totalRevenue), rightLeadX + rightLeadW - 64f, lvy + 14f, cellPaint)
                drawMoneyRight(
                    canvas,
                    AppFormatter.formatMoneyWhole(v.pendingDue),
                    rightLeadX + rightLeadW - 8f,
                    lvy + 14f,
                    TextPaint(cellBoldPaint).apply { color = if (v.pendingDue > 0.01) crimsonDark else emeraldDark }
                )
                canvas.drawLine(rightLeadX, lvy + 21f, rightLeadX + rightLeadW, lvy + 21f, linePaint)
                lvy += 21f
            }
        }
        strokePaint.color = lineColor
        canvas.drawRoundRect(RectF(rightLeadX, leaderTopY, rightLeadX + rightLeadW, lvy), 5f, 5f, strokePaint)

        y = maxOf(vy, lvy) + 18f

        // Accounting Note Footer Box
        ensureSpace(34f)
        bgPaint.color = Color.parseColor("#F8FAFC")
        canvas.drawRoundRect(RectF(marginX, y, marginX + contentW, y + 30f), 6f, 6f, bgPaint)
        strokePaint.color = lineColor
        canvas.drawRoundRect(RectF(marginX, y, marginX + contentW, y + 30f), 6f, 6f, strokePaint)
        canvas.drawText(
            "Accounting Note: PayFlow PAID entries are non-returnable expenses and never affect Wapas Lena (recoverable Udhaar = GAVE - GOT).",
            marginX + 8f,
            y + 12.5f,
            cellMutedPaint
        )
        canvas.drawText(
            "Garden Planning sites in period: ${snapshot.gardenSitesCount} (${AppFormatter.formatNumber(snapshot.totalKanalArea, minFractionDigits = 0, maxFractionDigits = 2)} Kanal)  •  Trellis completed: ${snapshot.trellisDoneCount}  •  Generated for executive review.",
            marginX + 8f,
            y + 23f,
            cellMutedPaint
        )

        // Draw footer on last active page and finalize
        val totalPages = startedPages.size
        canvas.drawLine(marginX, pageH - 28f, pageW - marginX, pageH - 28f, linePaint)
        canvas.drawText(
            "${business.businessName.ifBlank { "BaagBaan Boi" }}  •  Executive P&L ($timeRangeLabel)",
            marginX,
            pageH - 14f,
            footerPaint
        )
        val pgLabel = "Page $totalPages of $totalPages"
        canvas.drawText(pgLabel, pageW - marginX - footerPaint.measureText(pgLabel), pageH - 14f, footerPaint)

        currentPage?.let { pdf.finishPage(it) }
        currentPage = null

        val outDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val safeRange = timeRangeLabel.replace(Regex("[^a-zA-Z0-9]+"), "_")
        val fileName = "Business_PnL_${safeRange}_${System.currentTimeMillis()}.pdf"
        val outFile = File(outDir, fileName)
        FileOutputStream(outFile).use { fos ->
            pdf.writeTo(fos)
        }

        mainHandler.post {
            try {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Executive Business P&L & Cashflow — $timeRangeLabel")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Executive P&L PDF"))
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to share P&L PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    } catch (e: Exception) {
        mainHandler.post {
            Toast.makeText(context, "Failed to generate P&L PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    } finally {
        try {
            currentPage?.let { pdf.finishPage(it) }
        } catch (_: Exception) {
        }
        try {
            pdf.close()
        } catch (_: Exception) {
        }
    }
}
