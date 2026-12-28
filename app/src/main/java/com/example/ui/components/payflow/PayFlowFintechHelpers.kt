package com.example.ui.components.payflow

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.BusinessInfo
import com.example.data.PAYFLOW_REASON_CHIPS
import com.example.data.PayFlowParty
import com.example.data.PayFlowPartySummary
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTransactionWithRunningBalance
import com.example.data.PayFlowTxType
import com.example.ui.components.AppFormatter
import com.example.ui.components.ThemedIcon
import com.example.ui.components.glassEdge
import com.example.ui.components.isGlassSupported
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.recordsLiquidGlass
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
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
import java.util.TimeZone
import kotlin.math.abs

enum class PayFlowPeriodFilter(val label: String) {
    ALL("All"),
    MONTH("Month"),
    WEEK("Week"),
    TODAY("Today")
}

data class PayFlowDayBar(
    val dayLabel: String,
    val gotAmount: Double,
    val gaveAmount: Double,
    val paidAmount: Double = 0.0
)

data class PayFlowModeTotal(
    val mode: String,
    val totalVolume: Double,
    val gotTotal: Double,
    val gaveTotal: Double,
    val count: Int,
    val paidTotal: Double = 0.0
)

@Composable
internal fun payFlowAmber(isDarkOrAmoled: Boolean): Color =
    if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)

@Composable
internal fun payFlowBlueSlate(isDarkOrAmoled: Boolean): Color =
    MaterialTheme.colorScheme.primary

internal fun payFlowTxTypeLabel(type: String): String = when (type.uppercase(Locale.ROOT)) {
    PayFlowTxType.PAID -> "Paid Out"
    PayFlowTxType.GOT -> "Received"
    else -> "Lent"
}

internal fun payFlowTxTypeShortVerb(type: String): String = when (type.uppercase(Locale.ROOT)) {
    PayFlowTxType.PAID -> "Paid Out"
    PayFlowTxType.GOT -> "Received"
    else -> "Lent"
}

data class PayFlowCategoryStyle(
    val primaryColor: Color,
    val secondaryColor: Color,
    val icon: ImageVector
)

val PAYFLOW_KNOWN_MODES = listOf("Cash", "mPay", "GPay", "Bank", "Cheque")

fun payFlowCategoryStyle(category: String, isDarkOrAmoled: Boolean): PayFlowCategoryStyle {
    return when (category.trim().lowercase(Locale.ROOT)) {
        "supplier" -> PayFlowCategoryStyle(
            primaryColor = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706),
            secondaryColor = if (isDarkOrAmoled) Color(0xFFF97316) else Color(0xFFEA580C),
            icon = Icons.Rounded.LocalShipping
        )
        "worker" -> PayFlowCategoryStyle(
            primaryColor = if (isDarkOrAmoled) Color(0xFF38BDF8) else Color(0xFF0284C7),
            secondaryColor = if (isDarkOrAmoled) Color(0xFF6366F1) else Color(0xFF4F46E5),
            icon = Icons.Rounded.Badge
        )
        "personal" -> PayFlowCategoryStyle(
            primaryColor = if (isDarkOrAmoled) Color(0xFFC084FC) else Color(0xFF9333EA),
            secondaryColor = if (isDarkOrAmoled) Color(0xFFF472B6) else Color(0xFFDB2777),
            icon = Icons.Rounded.Person
        )
        else -> PayFlowCategoryStyle(
            primaryColor = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669),
            secondaryColor = if (isDarkOrAmoled) Color(0xFF2DD4BF) else Color(0xFF0D9488),
            icon = Icons.Rounded.Storefront
        )
    }
}

fun filterTransactionsByPeriod(
    transactions: List<PayFlowTransaction>,
    period: PayFlowPeriodFilter,
    nowMillis: Long = System.currentTimeMillis()
): List<PayFlowTransaction> {
    if (period == PayFlowPeriodFilter.ALL) return transactions
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val cutoff = when (period) {
        PayFlowPeriodFilter.TODAY -> {
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }
        PayFlowPeriodFilter.WEEK -> {
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.add(Calendar.DAY_OF_YEAR, -6)
            cal.timeInMillis
        }
        PayFlowPeriodFilter.MONTH -> {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }
        PayFlowPeriodFilter.ALL -> 0L
    }
    return transactions.filter { tx ->
        val ts = if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt
        ts >= cutoff
    }
}

private val PAYFLOW_EEE_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("EEE", Locale.getDefault())
}
private val PAYFLOW_ISO_US_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
}
private val PAYFLOW_DAY_KEY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyyMMdd", Locale.US)
}
internal val PAYFLOW_DD_MMM_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM", Locale.getDefault())
}
internal val PAYFLOW_DD_MMM_YY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM yy", Locale.getDefault())
}
internal val PAYFLOW_DD_MMM_YYYY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
}
private val PAYFLOW_MMMM_YYYY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("MMMM yyyy", Locale.getDefault())
}
internal val PAYFLOW_DD_MMM_TIME_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM · hh:mm a", Locale.getDefault())
}
private val PAYFLOW_PDF_STAMP_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
}

fun computeLast7DaysCashflow(
    transactions: List<PayFlowTransaction>,
    nowMillis: Long = System.currentTimeMillis()
): List<PayFlowDayBar> {
    val labelFmt = PAYFLOW_EEE_FMT.get()!!
    val dayKeyFmt = PAYFLOW_ISO_US_FMT.get()!!

    val bucketLabels = LinkedHashMap<String, String>()
    val bucketGot = HashMap<String, Double>()
    val bucketGave = HashMap<String, Double>()
    val bucketPaid = HashMap<String, Double>()
    for (offset in 6 downTo 0) {
        val c = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -offset)
        }
        val key = dayKeyFmt.format(c.time)
        val label = if (offset == 0) "Today" else labelFmt.format(c.time).take(3)
        bucketLabels[key] = label
        bucketGot[key] = 0.0
        bucketGave[key] = 0.0
        bucketPaid[key] = 0.0
    }

    transactions.forEach { tx ->
        val ts = if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt
        val key = dayKeyFmt.format(Date(ts))
        if (!bucketLabels.containsKey(key)) return@forEach
        when (tx.type.uppercase(Locale.ROOT)) {
            PayFlowTxType.GOT -> bucketGot[key] = (bucketGot[key] ?: 0.0) + tx.amount
            PayFlowTxType.PAID -> bucketPaid[key] = (bucketPaid[key] ?: 0.0) + tx.amount
            else -> bucketGave[key] = (bucketGave[key] ?: 0.0) + tx.amount
        }
    }

    return bucketLabels.entries.map { (key, label) ->
        PayFlowDayBar(
            dayLabel = label,
            gotAmount = bucketGot[key] ?: 0.0,
            gaveAmount = bucketGave[key] ?: 0.0,
            paidAmount = bucketPaid[key] ?: 0.0
        )
    }
}

fun computePaymentModeBreakdown(transactions: List<PayFlowTransaction>): List<PayFlowModeTotal> {
    data class ModeAcc(var got: Double = 0.0, var gave: Double = 0.0, var paid: Double = 0.0, var count: Int = 0)
    val byMode = LinkedHashMap<String, ModeAcc>()
    PAYFLOW_KNOWN_MODES.forEach { mode ->
        byMode[mode] = ModeAcc()
    }

    transactions.forEach { tx ->
        val rawMode = tx.paymentMode.trim().ifBlank { "Cash" }
        val normalizedKey = byMode.keys.firstOrNull { it.equals(rawMode, ignoreCase = true) } ?: rawMode
        val acc = byMode.getOrPut(normalizedKey) { ModeAcc() }
        when (tx.type.uppercase(Locale.ROOT)) {
            PayFlowTxType.GOT -> acc.got += tx.amount
            PayFlowTxType.PAID -> acc.paid += tx.amount
            else -> acc.gave += tx.amount
        }
        acc.count++
    }

    return byMode.entries
        .map { (mode, acc) ->
            PayFlowModeTotal(
                mode = mode,
                totalVolume = acc.got + acc.gave + acc.paid,
                gotTotal = acc.got,
                gaveTotal = acc.gave,
                count = acc.count,
                paidTotal = acc.paid
            )
        }
        .sortedWith(compareByDescending<PayFlowModeTotal> { it.totalVolume > 0.0 }.thenByDescending { it.totalVolume })
}

internal data class PayFlowCategoryTotal(
    val category: String,
    val total: Double,
    val count: Int
)

internal data class OldestPendingReceivable(
    val summary: PayFlowPartySummary,
    val oldestTxMillis: Long,
    val daysWaiting: Int
)

internal fun computePaymentsCategoryBreakdown(
    transactions: List<PayFlowTransaction>
): List<PayFlowCategoryTotal> {
    data class Acc(var total: Double = 0.0, var count: Int = 0)
    val byCat = LinkedHashMap<String, Acc>()
    transactions.forEach { tx ->
        val (cat, _) = decodeCategoryAndNote(tx.reason)
        val key = cat.ifBlank { "Other" }
        val existingKey = byCat.keys.firstOrNull { it.equals(key, ignoreCase = true) } ?: key
        val acc = byCat.getOrPut(existingKey) { Acc() }
        acc.total += tx.amount
        acc.count++
    }
    return byCat.entries
        .map { (cat, acc) -> PayFlowCategoryTotal(category = cat, total = acc.total, count = acc.count) }
        .sortedByDescending { it.total }
}

internal fun computeOldestPendingReceivable(
    udhaarSummaries: List<PayFlowPartySummary>,
    allTransactions: List<PayFlowTransaction>,
    nowMillis: Long = System.currentTimeMillis()
): OldestPendingReceivable? {
    val pending = udhaarSummaries.filter { it.netBalance > 0.01 }
    if (pending.isEmpty()) return null
    val gaveByParty = allTransactions
        .filter { it.type.equals(PayFlowTxType.GAVE, ignoreCase = true) }
        .groupBy { it.partyId }
    var best: OldestPendingReceivable? = null
    pending.forEach { s ->
        val oldestTs = gaveByParty[s.party.id]
            ?.map { if (it.dateMillis > 0L) it.dateMillis else it.createdAt }
            ?.filter { it > 0L }
            ?.minOrNull()
            ?: s.lastTransactionAt
        if (oldestTs > 0L) {
            val days = ((nowMillis - oldestTs) / (24L * 60L * 60L * 1000L)).toInt().coerceAtLeast(0)
            if (best == null || oldestTs < best!!.oldestTxMillis) {
                best = OldestPendingReceivable(summary = s, oldestTxMillis = oldestTs, daysWaiting = days)
            }
        }
    }
    return best
}

internal fun buildPayFlowPaymentProofText(
    businessName: String,
    partyName: String,
    tx: PayFlowTransaction
): String {
    val biz = businessName.ifBlank { "BaagBaan Boi" }
    val (category, note) = decodeCategoryAndNote(tx.reason)
    val modeLabel = normalizePayFlowDualMode(tx.paymentMode)
    val ts = if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt
    val dateStr = PAYFLOW_DD_MMM_YYYY_FMT.get()!!.format(Date(ts))
    return buildString {
        appendLine("Asalamualaikum $partyName,")
        appendLine()
        appendLine("Payment confirmation from *$biz*:")
        appendLine("• Amount Paid: *${AppFormatter.formatMoneyWhole(tx.amount)}*")
        appendLine("• Date: $dateStr")
        appendLine("• Mode: $modeLabel")
        appendLine("• Reason: $category${if (note.isNotBlank()) " — $note" else ""}")
        appendLine()
        append("JazakAllah Khair.")
    }.trim()
}

fun formatRelativePayFlowDate(millis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    if (millis <= 0L) return ""
    val dayFmt = PAYFLOW_DAY_KEY_FMT.get()!!
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val txCal = Calendar.getInstance().apply { timeInMillis = millis }

    if (dayFmt.format(nowCal.time) == dayFmt.format(txCal.time)) return "Today"
    val yestCal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, -1)
    }
    if (dayFmt.format(yestCal.time) == dayFmt.format(txCal.time)) return "Yesterday"

    val diffDays = ((nowMillis - millis) / (24L * 60L * 60L * 1000L)).toInt()
    return if (diffDays in 2..6) "${diffDays}d ago"
    else PAYFLOW_DD_MMM_FMT.get()!!.format(Date(millis))
}

fun formatTimelineGroupHeader(millis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val dayFmt = PAYFLOW_DAY_KEY_FMT.get()!!
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val txCal = Calendar.getInstance().apply { timeInMillis = millis }
    if (dayFmt.format(nowCal.time) == dayFmt.format(txCal.time)) return "Today"

    val yestCal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, -1)
    }
    if (dayFmt.format(yestCal.time) == dayFmt.format(txCal.time)) return "Yesterday"

    return PAYFLOW_MMMM_YYYY_FMT.get()!!.format(Date(millis))
}

@Composable
internal fun Modifier.payFlowWalletCardSurface(
    backdrop: Backdrop?,
    cornerRadius: Dp,
    isDark: Boolean,
    isAmoled: Boolean,
    tintAccent: Color = Color.Transparent,
    elevateSpecular: Boolean = true
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val themeAccent = MaterialTheme.colorScheme.primary
    val effectiveAccent = if (tintAccent != Color.Transparent) tintAccent else themeAccent
    val isMaterial = MaterialLookPreference.enabled
    val useGlass = !isMaterial &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS) &&
        backdrop != null

    val baseSurface = when {
        isAmoled -> Color(0xFF0E1014)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.White
    }
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val borderBrush = remember(isAmoled, isDark, effectiveAccent, outlineVariant) {
        Brush.verticalGradient(
            colors = when {
                isAmoled -> listOf(
                    Color.White.copy(alpha = 0.24f),
                    effectiveAccent.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.08f)
                )
                isDark -> listOf(
                    Color.White.copy(alpha = 0.20f),
                    effectiveAccent.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.06f)
                )
                else -> listOf(
                    Color.White.copy(alpha = 0.85f),
                    effectiveAccent.copy(alpha = 0.16f),
                    outlineVariant.copy(alpha = 0.42f)
                )
            }
        )
    }
    val glassTintBrush = remember(tintAccent, isAmoled, isDark) {
        if (tintAccent != Color.Transparent) {
            Brush.verticalGradient(
                listOf(
                    tintAccent.copy(alpha = if (isAmoled) 0.10f else if (isDark) 0.08f else 0.05f),
                    Color.Transparent
                )
            )
        } else null
    }
    val flatFillBrush = remember(tintAccent, baseSurface) {
        Brush.verticalGradient(
            colors = listOf(
                if (tintAccent != Color.Transparent) {
                    Color(
                        red = (baseSurface.red * 0.94f + tintAccent.red * 0.06f).coerceIn(0f, 1f),
                        green = (baseSurface.green * 0.94f + tintAccent.green * 0.06f).coerceIn(0f, 1f),
                        blue = (baseSurface.blue * 0.94f + tintAccent.blue * 0.06f).coerceIn(0f, 1f),
                        alpha = 1f
                    )
                } else baseSurface,
                baseSurface
            )
        )
    }

    return this
        .clip(shape)
        .then(
            when {
                useGlass -> Modifier
                    .recordsLiquidGlass(
                        backdrop = backdrop,
                        shape = shape,
                        area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                    )
                    .then(
                        if (glassTintBrush != null) {
                            Modifier.background(glassTintBrush, shape = shape)
                        } else Modifier
                    )
                isMaterial -> Modifier
                    .material3SoftBlurSurface(
                        backdrop = backdrop,
                        shape = shape,
                        blurRadius = 22.dp,
                        darkAlpha = if (isAmoled) 0.84f else 0.72f,
                        lightAlpha = 0.88f
                    )
                    .border(0.85.dp, borderBrush, shape)
                else -> Modifier
                    .background(flatFillBrush, shape = shape)
                    .border(0.85.dp, borderBrush, shape)
            }
        )
        .then(
            if (elevateSpecular) {
                Modifier.drawWithCache {
                    val r = cornerRadius.toPx()
                    val cornerRad = CornerRadius(r, r)
                    val lineY = 0.75.dp.toPx()
                    val startX = r * 0.7f
                    val endX = size.width - startX
                    val strokeW = 1.dp.toPx()
                    val sheenBrush = Brush.linearGradient(
                        colors = listOf(
                            effectiveAccent.copy(alpha = if (isDark || isAmoled) 0.14f else 0.08f),
                            Color.White.copy(alpha = if (isDark || isAmoled) 0.06f else 0.22f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.72f, size.height * 0.72f)
                    )
                    val gleamBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark || isAmoled) 0.30f else 0.75f),
                            Color.Transparent
                        )
                    )
                    onDrawWithContent {
                        drawContent()
                        drawRoundRect(brush = sheenBrush, cornerRadius = cornerRad)
                        drawLine(
                            brush = gleamBrush,
                            start = Offset(startX, lineY),
                            end = Offset(endX, lineY),
                            strokeWidth = strokeW
                        )
                    }
                }
            } else Modifier
        )
}

@Composable
internal fun Modifier.payFlowGlassFilterChip(
    selected: Boolean,
    selectedColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean
): Modifier {
    val shape = CircleShape
    val isMaterial = MaterialLookPreference.enabled
    val useGlass = !isMaterial &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS) &&
        backdrop != null

    if (selected) {
        val specularBorder = remember(isDark, isAmoled, selectedColor) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark || isAmoled) 0.42f else 0.58f),
                    selectedColor.copy(alpha = 0.85f)
                )
            )
        }
        return this
            .clip(shape)
            .background(selectedColor, shape)
            .border(0.9.dp, specularBorder, shape)
    }

    return this
        .clip(shape)
        .then(
            when {
                useGlass -> Modifier
                    .liquidGlassNav(
                        shape = shape,
                        backdrop = backdrop,
                        area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                    )
                    .glassEdge(shape, LiquidGlassArea.DASHBOARD_AND_TOOLS)
                isMaterial -> Modifier
                    .material3SoftBlurSurface(
                        backdrop = backdrop,
                        shape = shape,
                        blurRadius = 18.dp,
                        darkAlpha = if (isAmoled) 0.78f else 0.68f,
                        lightAlpha = 0.82f
                    )
                    .border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f),
                        shape = shape
                    )
                else -> Modifier
                    .background(
                        color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = shape
                    )
                    .border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                        shape = shape
                    )
            }
        )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PayFlowQuickEntrySheet(
    summaries: List<PayFlowPartySummary>,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    onSaveTransaction: (party: PayFlowParty, type: String, amount: Double, reason: String, paymentMode: String, dateMillis: Long) -> Unit,
    initialPartySummary: PayFlowPartySummary? = null,
    initialType: String? = null
) {
    val haptics = rememberHaptics()
    val fontVis = LocalFontVisibilityLevel.current
    val isDarkOrAmoled = isDark || isAmoled
    val emerald = payFlowEmerald(isDarkOrAmoled)
    val amber = payFlowAmber(isDarkOrAmoled)
    val blueSlate = payFlowBlueSlate(isDarkOrAmoled)
    val slate = payFlowSlate(isDarkOrAmoled)
    val accent = MaterialTheme.colorScheme.primary

    var searchQuery by remember { mutableStateOf("") }
    var selectedSummary by remember(initialPartySummary) { mutableStateOf(initialPartySummary) }
    var txType by remember(initialPartySummary, initialType) {
        mutableStateOf(
            when {
                !initialType.isNullOrBlank() -> initialType.uppercase(Locale.ROOT)
                initialPartySummary != null && initialPartySummary.netBalance > 0.01 -> PayFlowTxType.GOT
                else -> PayFlowTxType.GAVE
            }
        )
    }
    var amountInput by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var selectedPresetMode by remember { mutableStateOf("Cash") }
    var customModeText by remember { mutableStateOf("") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateDisplay = remember(dateMillis) {
        PAYFLOW_DD_MMM_YYYY_FMT.get()!!.format(Date(dateMillis))
    }

    val filteredParties = remember(summaries, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) summaries.sortedByDescending { it.lastTransactionAt }
        else summaries.filter {
            it.party.name.lowercase(Locale.ROOT).contains(q) ||
                it.party.phone.lowercase(Locale.ROOT).contains(q) ||
                it.party.category.lowercase(Locale.ROOT).contains(q)
        }
    }

    val activeColor = when (txType.uppercase(Locale.ROOT)) {
        PayFlowTxType.GOT -> emerald
        PayFlowTxType.PAID -> blueSlate
        else -> amber
    }
    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
        containerColor = if (isAmoled) Color(0xFF121216) else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedSummary == null) "Quick Entry" else "Log Entry",
                        fontSize = 20.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedSummary?.let { "${it.party.name} • ${it.party.category}" }
                            ?: "Select a person to record cashflow in seconds",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (selectedSummary != null) {
                    TextButtonOrChip(label = "Change") {
                        selectedSummary = null
                    }
                }
            }

            if (selectedSummary == null) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search person by name or phone…") },
                    leadingIcon = {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = appInputShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_entry_search")
                )

                if (filteredParties.isEmpty()) {
                    Text(
                        text = "No parties match your search.",
                        fontSize = 13.sp,
                        color = slate,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(
                            items = filteredParties,
                            key = { "qe_${it.party.id}" },
                            contentType = { "quick_entry_party" }
                        ) { item ->
                            val catStyle = payFlowCategoryStyle(item.party.category, isDarkOrAmoled)
                            val avatarBrush = remember(catStyle.primaryColor, catStyle.secondaryColor) {
                                Brush.linearGradient(
                                    listOf(catStyle.primaryColor.copy(alpha = 0.28f), catStyle.secondaryColor.copy(alpha = 0.14f))
                                )
                            }
                            val balColor = when {
                                item.netBalance > 0.01 -> amber
                                item.netBalance < -0.01 -> blueSlate
                                else -> emerald
                            }
                            Surface(
                                shape = appMediumShape(),
                                color = if (isAmoled) Color(0xFF1A1B20) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(appMediumShape())
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedSummary = item
                                        txType = if (item.netBalance > 0.01) PayFlowTxType.GOT else PayFlowTxType.GAVE
                                    }
                                    .testTag("quick_entry_party_${item.party.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(avatarBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.party.name.trim().take(1).uppercase().ifEmpty { "P" },
                                            fontWeight = FontWeight.ExtraBold,
                                            color = catStyle.primaryColor,
                                            fontSize = 15.sp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.party.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.party.category + if (item.party.phone.isNotBlank()) " · ${item.party.phone}" else "",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = if (abs(item.netBalance) <= 0.01) "Settled ✓" else AppFormatter.formatMoneyWhole(abs(item.netBalance)),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = balColor,
                                        style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val activePartySummary = selectedSummary
                if (activePartySummary != null) {
                    // 3-Way Pill Selector: Paid Out (PAID) | Lent (GAVE) | Received (GOT)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val typeOptions = listOf(
                            Triple(PayFlowTxType.PAID, "Paid Out", "Non-returnable") to blueSlate,
                            Triple(PayFlowTxType.GAVE, "Lent", "To receive") to amber,
                            Triple(PayFlowTxType.GOT, "Received", "Recovery") to emerald
                        )
                        typeOptions.forEach { (meta, chipColor) ->
                            val (key, title, subtitle) = meta
                            val isSelected = txType.equals(key, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) chipColor else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, if (isSelected) chipColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        txType = key
                                    }
                                    .testTag("quick_entry_type_${key.lowercase(Locale.ROOT)}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitle,
                                        fontSize = 9.5.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Helper banner clarifying selected accounting effect
                    val hintText = when (txType.uppercase(Locale.ROOT)) {
                        PayFlowTxType.PAID -> "Non-returnable payment • excluded from Receivables balance."
                        PayFlowTxType.GOT -> "Recovery recorded • reduces pending To Receive balance."
                        else -> "Amount lent • increases pending To Receive balance."
                    }
                    Text(
                        text = hintText,
                        fontSize = 11.sp,
                        color = activeColor,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }
                            if (clean.count { it == '.' } <= 1) amountInput = clean
                        },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        shape = appInputShape(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_entry_amount")
                    )

                    // Quick Amount Chips (+₹500, +₹1,000, +₹5,000, Half, Full Settle)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("+₹500" to 500.0, "+₹1,000" to 1000.0, "+₹5,000" to 5000.0).forEach { (label, delta) ->
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = activeColor.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f),
                                border = BorderStroke(0.75.dp, activeColor.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        val next = (amountInput.toDoubleOrNull() ?: 0.0) + delta
                                        amountInput = if (next % 1.0 == 0.0) next.toLong().toString()
                                        else String.format(Locale.US, "%.2f", next)
                                    }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = activeColor,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                        if (abs(activePartySummary.netBalance) > 0.01 && txType != PayFlowTxType.PAID) {
                            val dueAbs = abs(activePartySummary.netBalance)
                            val halfDue = (dueAbs / 2.0)
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f),
                                border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        amountInput = if (halfDue % 1.0 == 0.0) halfDue.toLong().toString()
                                        else String.format(Locale.US, "%.2f", halfDue)
                                    }
                                    .testTag("quick_entry_half_button")
                            ) {
                                Text(
                                    text = "Half ${AppFormatter.formatMoneyWhole(halfDue)}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emerald,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = accent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                                border = BorderStroke(0.75.dp, accent.copy(alpha = 0.48f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        amountInput = if (dueAbs % 1.0 == 0.0) dueAbs.toLong().toString()
                                        else String.format(Locale.US, "%.2f", dueAbs)
                                        if (reason.isBlank()) reason = "Settlement"
                                    }
                                    .testTag("quick_entry_full_settle_button")
                            ) {
                                Text(
                                    text = "Full Settle ${AppFormatter.formatMoneyWhole(dueAbs)}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Selectable Date Row (Default Today + Material 3 DatePickerDialog)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Date: $dateDisplay",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Today" to { dateMillis = System.currentTimeMillis() },
                                "Yesterday" to {
                                    dateMillis = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
                                }
                            ).forEach { (label, action) ->
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.55f else 0.78f),
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            action()
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = activeColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                                border = BorderStroke(0.75.dp, activeColor.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        showDatePicker = true
                                    }
                                    .testTag("quick_entry_pick_date_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = "Pick date",
                                        tint = activeColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Pick Date",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = activeColor
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason (optional)") },
                        singleLine = true,
                        shape = appInputShape(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PAYFLOW_REASON_CHIPS.forEach { chip ->
                            val sel = reason.trim().equals(chip, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = if (sel) activeColor.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                                border = BorderStroke(0.75.dp, if (sel) activeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        reason = chip
                                    }
                            ) {
                                Text(
                                    text = chip,
                                    fontSize = 11.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) activeColor else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.5.dp)
                                )
                            }
                        }
                    }

                    PayFlowPaymentModeSelector(
                        selectedPresetMode = selectedPresetMode,
                        customModeText = customModeText,
                        onSelectPreset = { preset ->
                            selectedPresetMode = preset
                            customModeText = ""
                        },
                        onCustomModeChange = { customModeText = it },
                        accentColor = activeColor,
                        isDarkOrAmoled = isDarkOrAmoled,
                        testTagPrefix = "quick_entry_mode"
                    )

                    Button(
                        onClick = {
                            onSaveTransaction(
                                activePartySummary.party,
                                txType,
                                parsedAmount,
                                reason.trim(),
                                resolvePayFlowPaymentMode(selectedPresetMode, customModeText),
                                dateMillis
                            )
                        },
                        enabled = parsedAmount > 0.0,
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quick_entry_save_button")
                    ) {
                        Text(
                            text = when (txType.uppercase(Locale.ROOT)) {
                                PayFlowTxType.PAID -> "Save Paid Out ₹"
                                PayFlowTxType.GOT -> "Save Received ₹"
                                else -> "Save Lent ₹"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = utcMillis
                            }
                            val localCal = Calendar.getInstance().apply {
                                timeInMillis = dateMillis
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            dateMillis = localCal.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun TextButtonOrChip(label: String, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = accent.copy(alpha = 0.14f),
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

suspend fun buildPayFlowPdfSummary(
    context: Context,
    businessInfo: BusinessInfo,
    summaries: List<PayFlowPartySummary>,
    totalToReceive: Double,
    totalToPay: Double,
    totalGaveAll: Double,
    totalGotAll: Double
) {
    val result = withContext(Dispatchers.IO) {
        var doc: PdfDocument? = null
        try {
            val pageW = 595
            val pageH = 842
            val margin = 36f
            val contentW = pageW - margin * 2f

            doc = PdfDocument()
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            var canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.argb(220, 255, 255, 255)
                textSize = 9.5f
            }
            val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(15, 118, 110)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(95, 102, 112)
                textSize = 9f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 9.5f
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = AndroidColor.rgb(214, 220, 226)
            }

            fun truncate(s: String, maxW: Float, p: Paint): String {
                if (p.measureText(s) <= maxW) return s
                var t = s
                while (t.length > 2 && p.measureText("$t…") > maxW) t = t.dropLast(1)
                return if (t.length < s.length) "$t…" else t
            }

            fun drawFooter() {
                canvas.drawLine(margin, pageH - 40f, pageW - margin, pageH - 40f, strokePaint)
                canvas.drawText(
                    "${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} • PayFlow Summary",
                    margin, pageH - 24f, lblPaint
                )
                val pTxt = "Page $pageNum"
                canvas.drawText(pTxt, pageW - margin - lblPaint.measureText(pTxt), pageH - 24f, lblPaint)
            }

            fun newPage(header: String): Float {
                drawFooter()
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                canvas = page.canvas
                canvas.drawText(header, margin, margin + 8f, secPaint)
                return margin + 26f
            }

            // Header banner
            fillPaint.color = AndroidColor.rgb(15, 23, 42)
            canvas.drawRoundRect(RectF(margin, margin, pageW - margin, margin + 78f), 10f, 10f, fillPaint)
            canvas.drawText(businessInfo.businessName.ifBlank { "BaagBaan Boi" }, margin + 16f, margin + 28f, titlePaint)
            canvas.drawText(
                truncate("PayFlow Cashflow & Khata Summary • ${PAYFLOW_PDF_STAMP_FMT.get()!!.format(Date())}", contentW - 32f, subWhite),
                margin + 16f, margin + 46f, subWhite
            )
            val bizMeta = listOf(businessInfo.address, businessInfo.contactNumbers.firstOrNull().orEmpty())
                .filter { it.isNotBlank() }.joinToString(" • ")
            if (bizMeta.isNotBlank()) {
                canvas.drawText(truncate(bizMeta, contentW - 32f, subWhite), margin + 16f, margin + 62f, subWhite)
            }

            var y = margin + 96f
            val net = totalToReceive - totalToPay
            val boxW = (contentW - 16f) / 3f
            val cards = listOf(
                Triple("TO RECEIVE", AppFormatter.formatMoneyWhole(totalToReceive), AndroidColor.rgb(5, 150, 105)),
                Triple("TO PAY", AppFormatter.formatMoneyWhole(totalToPay), AndroidColor.rgb(220, 38, 38)),
                Triple(
                    if (net > 0.01) "NET TO RECEIVE" else if (net < -0.01) "NET TO PAY" else "NET POSITION",
                    AppFormatter.formatMoneyWhole(abs(net)),
                    if (net >= -0.01) AndroidColor.rgb(5, 150, 105) else AndroidColor.rgb(220, 38, 38)
                )
            )
            cards.forEachIndexed { idx, (label, value, colorInt) ->
                val x = margin + idx * (boxW + 8f)
                fillPaint.color = AndroidColor.rgb(245, 247, 250)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 54f), 8f, 8f, fillPaint)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 54f), 8f, 8f, strokePaint)
                canvas.drawText(label, x + 12f, y + 18f, lblPaint)
                val vp = Paint(boldPaint).apply { color = colorInt; textSize = 14f }
                canvas.drawText(value, x + 12f, y + 39f, vp)
            }
            y += 68f
            canvas.drawText(
                "Lifetime Flow: Total Gave ${AppFormatter.formatMoneyWhole(totalGaveAll)}  •  Total Got ${AppFormatter.formatMoneyWhole(totalGotAll)}  •  Parties: ${summaries.size}",
                margin, y, lblPaint
            )
            y += 18f

            canvas.drawText("ALL PARTIES (${summaries.size})", margin, y, secPaint)
            y += 10f

            fun drawHeaderRow() {
                fillPaint.color = AndroidColor.rgb(232, 240, 238)
                canvas.drawRect(margin, y, pageW - margin, y + 20f, fillPaint)
                canvas.drawText("Party", margin + 6f, y + 13f, boldPaint)
                canvas.drawText("Category", margin + 178f, y + 13f, boldPaint)
                canvas.drawText("Gave", margin + 272f, y + 13f, boldPaint)
                canvas.drawText("Got", margin + 350f, y + 13f, boldPaint)
                canvas.drawText("Net Balance", margin + 426f, y + 13f, boldPaint)
                y += 22f
            }

            if (summaries.isEmpty()) {
                canvas.drawText("No parties recorded in PayFlow yet.", margin + 6f, y + 16f, lblPaint)
            } else {
                drawHeaderRow()
                summaries.sortedByDescending { abs(it.netBalance) }.forEachIndexed { idx, s ->
                    if (y > pageH - 64f) {
                        y = newPage("ALL PARTIES (cont.)")
                        drawHeaderRow()
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = AndroidColor.rgb(249, 250, 251)
                        canvas.drawRect(margin, y - 2f, pageW - margin, y + 18f, fillPaint)
                    }
                    canvas.drawText(truncate(s.party.name, 166f, boldPaint), margin + 6f, y + 11f, boldPaint)
                    canvas.drawText(truncate(s.party.category, 86f, lblPaint), margin + 178f, y + 11f, lblPaint)
                    canvas.drawText(AppFormatter.formatMoneyWhole(s.totalGave), margin + 272f, y + 11f, bodyPaint)
                    canvas.drawText(AppFormatter.formatMoneyWhole(s.totalGot), margin + 350f, y + 11f, bodyPaint)
                    val netColor = when {
                        s.netBalance > 0.01 -> AndroidColor.rgb(5, 150, 105)
                        s.netBalance < -0.01 -> AndroidColor.rgb(220, 38, 38)
                        else -> AndroidColor.rgb(95, 102, 112)
                    }
                    val np = Paint(boldPaint).apply { color = netColor }
                    val statusTag = when {
                        s.netBalance > 0.01 -> "${AppFormatter.formatMoneyWhole(s.netBalance)} Get"
                        s.netBalance < -0.01 -> "${AppFormatter.formatMoneyWhole(abs(s.netBalance))} Give"
                        else -> "Settled"
                    }
                    canvas.drawText(statusTag, margin + 426f, y + 11f, np)
                    y += 20f
                }
            }

            drawFooter()
            doc.finishPage(page)

            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val outFile = File(dir, "PayFlow_Summary_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { doc?.close() } catch (_: Exception) {}
        }
    }

    withContext(Dispatchers.Main) {
        shareGeneratedPdf(context, result, "PayFlow Summary Report")
    }
}

suspend fun buildPayFlowPartyLedgerPdf(
    context: Context,
    businessInfo: BusinessInfo,
    summary: PayFlowPartySummary,
    entries: List<PayFlowTransactionWithRunningBalance>
) {
    val result = withContext(Dispatchers.IO) {
        var doc: PdfDocument? = null
        try {
            val pageW = 595
            val pageH = 842
            val margin = 36f
            val contentW = pageW - margin * 2f
            val dateFmt = PAYFLOW_DD_MMM_YY_FMT.get()!!

            doc = PdfDocument()
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            var canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.argb(220, 255, 255, 255)
                textSize = 9.5f
            }
            val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(15, 118, 110)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(95, 102, 112)
                textSize = 9f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 9f
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = AndroidColor.rgb(214, 220, 226)
            }

            fun truncate(s: String, maxW: Float, p: Paint): String {
                if (p.measureText(s) <= maxW) return s
                var t = s
                while (t.length > 2 && p.measureText("$t…") > maxW) t = t.dropLast(1)
                return if (t.length < s.length) "$t…" else t
            }

            fun drawFooter() {
                canvas.drawLine(margin, pageH - 40f, pageW - margin, pageH - 40f, strokePaint)
                canvas.drawText(
                    "${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} • ${summary.party.name} Ledger",
                    margin, pageH - 24f, lblPaint
                )
                val pTxt = "Page $pageNum"
                canvas.drawText(pTxt, pageW - margin - lblPaint.measureText(pTxt), pageH - 24f, lblPaint)
            }

            fun newPage(header: String): Float {
                drawFooter()
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                canvas = page.canvas
                canvas.drawText(header, margin, margin + 8f, secPaint)
                return margin + 26f
            }

            // Header Banner
            fillPaint.color = AndroidColor.rgb(15, 23, 42)
            canvas.drawRoundRect(RectF(margin, margin, pageW - margin, margin + 74f), 10f, 10f, fillPaint)
            canvas.drawText(businessInfo.businessName.ifBlank { "BaagBaan Boi" }, margin + 16f, margin + 28f, titlePaint)
            canvas.drawText(
                "PayFlow Party Statement • ${PAYFLOW_DD_MMM_YYYY_FMT.get()!!.format(Date())}",
                margin + 16f, margin + 46f, subWhite
            )
            if (businessInfo.contactNumbers.isNotEmpty()) {
                canvas.drawText("Contact: ${businessInfo.contactNumbers.first()}", margin + 16f, margin + 61f, subWhite)
            }

            var y = margin + 90f
            // Party Box
            fillPaint.color = AndroidColor.rgb(245, 247, 250)
            canvas.drawRoundRect(RectF(margin, y, pageW - margin, y + 54f), 8f, 8f, fillPaint)
            canvas.drawRoundRect(RectF(margin, y, pageW - margin, y + 54f), 8f, 8f, strokePaint)
            canvas.drawText(truncate(summary.party.name, 260f, boldPaint), margin + 12f, y + 20f, boldPaint)
            canvas.drawText(
                listOf(summary.party.category, summary.party.phone, summary.party.address)
                    .filter { it.isNotBlank() }.joinToString("  •  "),
                margin + 12f, y + 38f, lblPaint
            )
            y += 66f

            // 4 Distinct Summary KPI Boxes: Paid Out (Non-Returnable), Total Lent, Recovered, To Receive
            val boxW = (contentW - 18f) / 4f
            val kpis = listOf(
                Triple("PAID OUT", AppFormatter.formatMoneyWhole(summary.totalPaidOut), AndroidColor.rgb(37, 99, 235)),
                Triple("TOTAL LENT", AppFormatter.formatMoneyWhole(summary.totalGave), AndroidColor.rgb(217, 119, 6)),
                Triple("RECOVERED", AppFormatter.formatMoneyWhole(summary.totalGot), AndroidColor.rgb(5, 150, 105)),
                Triple(
                    when {
                        summary.netBalance > 0.01 -> "TO RECEIVE"
                        summary.netBalance < -0.01 -> "PAYABLE"
                        else -> "SETTLED"
                    },
                    AppFormatter.formatMoneyWhole(abs(summary.netBalance)),
                    when {
                        summary.netBalance > 0.01 -> AndroidColor.rgb(217, 119, 6)
                        summary.netBalance < -0.01 -> AndroidColor.rgb(220, 38, 38)
                        else -> AndroidColor.rgb(5, 150, 105)
                    }
                )
            )
            kpis.forEachIndexed { idx, (label, value, colorInt) ->
                val x = margin + idx * (boxW + 6f)
                fillPaint.color = AndroidColor.rgb(245, 247, 250)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 52f), 8f, 8f, fillPaint)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 52f), 8f, 8f, strokePaint)
                val lp = Paint(lblPaint).apply { textSize = 7.5f }
                canvas.drawText(label, x + 8f, y + 15f, lp)
                val vp = Paint(boldPaint).apply { color = colorInt; textSize = 11.5f }
                canvas.drawText(truncate(value, boxW - 14f, vp), x + 8f, y + 34f, vp)
                if (idx == 0) {
                    val np = Paint(lblPaint).apply { textSize = 7f; color = AndroidColor.rgb(100, 116, 139) }
                    canvas.drawText("Non-returnable", x + 8f, y + 46f, np)
                }
            }
            y += 66f

            canvas.drawText("PASSBOOK ENTRIES (${entries.size})", margin, y, secPaint)
            y += 10f

            fun drawTableHead() {
                fillPaint.color = AndroidColor.rgb(232, 240, 238)
                canvas.drawRect(margin, y, pageW - margin, y + 20f, fillPaint)
                canvas.drawText("Date", margin + 5f, y + 13f, boldPaint)
                canvas.drawText("Type", margin + 62f, y + 13f, boldPaint)
                canvas.drawText("Reason", margin + 134f, y + 13f, boldPaint)
                canvas.drawText("Mode", margin + 278f, y + 13f, boldPaint)
                canvas.drawText("Amount", margin + 344f, y + 13f, boldPaint)
                canvas.drawText("Receivable Bal", margin + 414f, y + 13f, boldPaint)
                y += 22f
            }

            if (entries.isEmpty()) {
                canvas.drawText("No transactions recorded yet.", margin + 6f, y + 16f, lblPaint)
            } else {
                drawTableHead()
                entries.forEachIndexed { idx, item ->
                    if (y > pageH - 64f) {
                        y = newPage("PASSBOOK ENTRIES (cont.)")
                        drawTableHead()
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = AndroidColor.rgb(249, 250, 251)
                        canvas.drawRect(margin, y - 2f, pageW - margin, y + 18f, fillPaint)
                    }
                    val tx = item.transaction
                    val upperType = tx.type.uppercase(Locale.ROOT)
                    val isGot = upperType == PayFlowTxType.GOT
                    val isPaid = upperType == PayFlowTxType.PAID
                    val typeColor = when {
                        isGot -> AndroidColor.rgb(5, 150, 105)
                        isPaid -> AndroidColor.rgb(37, 99, 235)
                        else -> AndroidColor.rgb(217, 119, 6)
                    }
                    val typeLabel = payFlowTxTypeLabel(upperType)
                    val tp = Paint(boldPaint).apply { color = typeColor; textSize = 8.5f }
                    canvas.drawText(dateFmt.format(Date(tx.dateMillis)), margin + 5f, y + 11f, bodyPaint)
                    canvas.drawText(typeLabel, margin + 62f, y + 11f, tp)
                    canvas.drawText(
                        truncate(tx.reason.ifBlank { typeLabel }, 138f, bodyPaint),
                        margin + 134f, y + 11f, bodyPaint
                    )
                    canvas.drawText(truncate(tx.paymentMode.trim().ifBlank { "Cash" }, 58f, lblPaint), margin + 278f, y + 11f, lblPaint)
                    val amtText = AppFormatter.formatMoneyWhole(tx.amount)
                    canvas.drawText(amtText, margin + 344f, y + 11f, tp)
                    val balTxt = if (isPaid) {
                        "Non-returnable"
                    } else {
                        when {
                            item.runningBalance > 0.01 -> "${AppFormatter.formatMoneyWhole(item.runningBalance)} Due"
                            item.runningBalance < -0.01 -> "${AppFormatter.formatMoneyWhole(abs(item.runningBalance))} Overpaid"
                            else -> "Settled"
                        }
                    }
                    val bp = if (isPaid) Paint(lblPaint).apply { color = AndroidColor.rgb(100, 116, 139); textSize = 8.0f } else boldPaint
                    canvas.drawText(truncate(balTxt, 104f, bp), margin + 414f, y + 11f, bp)
                    y += 20f
                }
            }

            drawFooter()
            doc.finishPage(page)

            val safeName = summary.party.name.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "Party" }
            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val outFile = File(dir, "PayFlow_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { doc?.close() } catch (_: Exception) {}
        }
    }

    withContext(Dispatchers.Main) {
        shareGeneratedPdf(context, result, "PayFlow Statement - ${summary.party.name}")
    }
}

suspend fun exportPayFlowPeriodSummaryPdf(
    context: Context,
    businessInfo: BusinessInfo,
    summaries: List<PayFlowPartySummary>,
    transactions: List<PayFlowTransaction>,
    periodLabel: String
) {
    val result = withContext(Dispatchers.IO) {
        var doc: PdfDocument? = null
        try {
            val pageW = 595
            val pageH = 842
            val margin = 36f
            val contentW = pageW - margin * 2f

            val totalPaidOut = transactions.filter { it.type.equals(PayFlowTxType.PAID, ignoreCase = true) }.sumOf { it.amount }
            val totalUdhaarGave = transactions.filter { it.type.equals(PayFlowTxType.GAVE, ignoreCase = true) }.sumOf { it.amount }
            val totalUdhaarGot = transactions.filter { it.type.equals(PayFlowTxType.GOT, ignoreCase = true) }.sumOf { it.amount }
            val netRecoverableUdhaar = summaries.filter { it.netBalance > 0.01 }.sumOf { it.netBalance }

            val modeBuckets = linkedMapOf<String, Pair<Int, Double>>()
            PAYFLOW_DUAL_MODES.forEach { modeBuckets[it] = Pair(0, 0.0) }
            transactions.forEach { tx ->
                val displayMode = normalizePayFlowDualMode(tx.paymentMode)
                val key = modeBuckets.keys.firstOrNull { it.equals(displayMode, ignoreCase = true) } ?: displayMode
                val cur = modeBuckets[key] ?: Pair(0, 0.0)
                modeBuckets[key] = Pair(cur.first + 1, cur.second + tx.amount)
            }
            val visibleModeBuckets = modeBuckets.entries
                .filter { it.value.first > 0 || PAYFLOW_DUAL_MODES.any { p -> p.equals(it.key, ignoreCase = true) } }
                .sortedWith(compareByDescending<Map.Entry<String, Pair<Int, Double>>> { it.value.second > 0.0 }.thenByDescending { it.value.second })

            // Compute per-party period totals
            val txByParty = transactions.groupBy { it.partyId }
            val partyMap = summaries.associateBy { it.party.id }
            data class PeriodRow(
                val name: String,
                val phone: String,
                val paidOut: Double,
                val gave: Double,
                val got: Double,
                val netWapasLena: Double
            )
            val rows = summaries.map { s ->
                val ptxs = txByParty[s.party.id].orEmpty()
                val paid = ptxs.filter { it.type.equals(PayFlowTxType.PAID, ignoreCase = true) }.sumOf { it.amount }
                val gave = ptxs.filter { it.type.equals(PayFlowTxType.GAVE, ignoreCase = true) }.sumOf { it.amount }
                val got = ptxs.filter { it.type.equals(PayFlowTxType.GOT, ignoreCase = true) }.sumOf { it.amount }
                PeriodRow(
                    name = s.party.name,
                    phone = s.party.phone,
                    paidOut = paid,
                    gave = gave,
                    got = got,
                    netWapasLena = partyMap[s.party.id]?.netBalance ?: (gave - got)
                )
            }.sortedWith(compareByDescending<PeriodRow> { it.netWapasLena }.thenByDescending { it.paidOut + it.gave + it.got })

            doc = PdfDocument()
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            var canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.argb(225, 255, 255, 255)
                textSize = 9.5f
            }
            val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(15, 118, 110)
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(95, 102, 112)
                textSize = 8.5f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 8.5f
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = AndroidColor.rgb(214, 220, 226)
            }

            fun truncate(s: String, maxW: Float, p: Paint): String {
                if (p.measureText(s) <= maxW) return s
                var t = s
                while (t.length > 2 && p.measureText("$t…") > maxW) t = t.dropLast(1)
                return if (t.length < s.length) "$t…" else t
            }

            fun drawFooter() {
                canvas.drawLine(margin, pageH - 40f, pageW - margin, pageH - 40f, strokePaint)
                canvas.drawText(
                    "${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} • Cashflow & Receivables Summary ($periodLabel)",
                    margin, pageH - 24f, lblPaint
                )
                val pTxt = "Page $pageNum"
                canvas.drawText(pTxt, pageW - margin - lblPaint.measureText(pTxt), pageH - 24f, lblPaint)
            }

            fun newPage(header: String): Float {
                drawFooter()
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                canvas = page.canvas
                canvas.drawText(header, margin, margin + 8f, secPaint)
                return margin + 26f
            }

            // Header Banner
            fillPaint.color = AndroidColor.rgb(15, 23, 42)
            canvas.drawRoundRect(RectF(margin, margin, pageW - margin, margin + 78f), 10f, 10f, fillPaint)
            canvas.drawText(
                truncate("${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} — Cashflow Summary", contentW - 32f, titlePaint),
                margin + 16f, margin + 28f, titlePaint
            )
            canvas.drawText(
                "Period: $periodLabel  •  Generated ${PAYFLOW_PDF_STAMP_FMT.get()!!.format(Date())}",
                margin + 16f, margin + 47f, subWhite
            )
            canvas.drawText(
                "Entries: ${transactions.size}  •  Parties: ${summaries.size}  •  Paid Out excluded from recoverable Receivables",
                margin + 16f, margin + 63f, subWhite
            )

            var y = margin + 94f
            // Executive Totals (4 cards)
            val boxW = (contentW - 18f) / 4f
            val execCards = listOf(
                Triple("TOTAL PAID OUT", AppFormatter.formatMoneyWhole(totalPaidOut), AndroidColor.rgb(37, 99, 235)),
                Triple("TOTAL LENT", AppFormatter.formatMoneyWhole(totalUdhaarGave), AndroidColor.rgb(217, 119, 6)),
                Triple("RECOVERED", AppFormatter.formatMoneyWhole(totalUdhaarGot), AndroidColor.rgb(5, 150, 105)),
                Triple("TOTAL TO RECEIVE", AppFormatter.formatMoneyWhole(netRecoverableUdhaar), AndroidColor.rgb(217, 119, 6))
            )
            execCards.forEachIndexed { idx, (label, value, colorInt) ->
                val x = margin + idx * (boxW + 6f)
                fillPaint.color = AndroidColor.rgb(245, 247, 250)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 54f), 8f, 8f, fillPaint)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 54f), 8f, 8f, strokePaint)
                val lp = Paint(lblPaint).apply { textSize = 7.3f }
                canvas.drawText(label, x + 8f, y + 16f, lp)
                val vp = Paint(boldPaint).apply { color = colorInt; textSize = 11.5f }
                canvas.drawText(truncate(value, boxW - 14f, vp), x + 8f, y + 36f, vp)
                val sub = when (idx) {
                    0 -> "Non-returnable"
                    3 -> "Lifetime active"
                    else -> periodLabel
                }
                val sp = Paint(lblPaint).apply { textSize = 7f }
                canvas.drawText(sub, x + 8f, y + 48f, sp)
            }
            y += 70f

            // Payment Mode Breakdown (preserves all custom modes cleanly, 3 per row)
            canvas.drawText("PAYMENT MODE BREAKDOWN ($periodLabel)", margin, y, secPaint)
            y += 8f
            val modeBoxW = (contentW - 16f) / 3f
            visibleModeBuckets.chunked(3).forEach { rowItems ->
                if (y > pageH - 80f) {
                    y = newPage("PAYMENT MODE BREAKDOWN (cont.)")
                }
                rowItems.forEachIndexed { colIdx, entry ->
                    val x = margin + colIdx * (modeBoxW + 8f)
                    fillPaint.color = AndroidColor.rgb(248, 250, 252)
                    canvas.drawRoundRect(RectF(x, y, x + modeBoxW, y + 44f), 7f, 7f, fillPaint)
                    canvas.drawRoundRect(RectF(x, y, x + modeBoxW, y + 44f), 7f, 7f, strokePaint)
                    canvas.drawText(truncate(entry.key, modeBoxW - 16f, lblPaint), x + 10f, y + 16f, lblPaint)
                    val vp = Paint(boldPaint).apply { textSize = 11f }
                    canvas.drawText(
                        truncate("${AppFormatter.formatMoneyWhole(entry.value.second)}  (${entry.value.first})", modeBoxW - 16f, vp),
                        x + 10f, y + 34f, vp
                    )
                }
                y += 52f
            }
            y += 10f

            // Party-wise Ledger Table
            canvas.drawText("PARTY-WISE LEDGER (${rows.size})", margin, y, secPaint)
            y += 10f

            fun drawTableHead() {
                fillPaint.color = AndroidColor.rgb(232, 240, 238)
                canvas.drawRect(margin, y, pageW - margin, y + 20f, fillPaint)
                canvas.drawText("Party Name", margin + 5f, y + 13f, boldPaint)
                canvas.drawText("Phone", margin + 144f, y + 13f, boldPaint)
                canvas.drawText("Paid Out", margin + 226f, y + 13f, boldPaint)
                canvas.drawText("Total Lent", margin + 292f, y + 13f, boldPaint)
                canvas.drawText("Recovered", margin + 368f, y + 13f, boldPaint)
                canvas.drawText("To Receive", margin + 436f, y + 13f, boldPaint)
                y += 22f
            }

            if (rows.isEmpty()) {
                canvas.drawText("No parties recorded yet.", margin + 6f, y + 16f, lblPaint)
            } else {
                drawTableHead()
                rows.forEachIndexed { idx, row ->
                    if (y > pageH - 64f) {
                        y = newPage("PARTY-WISE LEDGER (cont.)")
                        drawTableHead()
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = AndroidColor.rgb(249, 250, 251)
                        canvas.drawRect(margin, y - 2f, pageW - margin, y + 18f, fillPaint)
                    }
                    canvas.drawText(truncate(row.name, 132f, boldPaint), margin + 5f, y + 11f, boldPaint)
                    canvas.drawText(truncate(row.phone.ifBlank { "—" }, 76f, lblPaint), margin + 144f, y + 11f, lblPaint)
                    val blueP = Paint(bodyPaint).apply { color = AndroidColor.rgb(37, 99, 235) }
                    val ambP = Paint(bodyPaint).apply { color = AndroidColor.rgb(217, 119, 6) }
                    val emP = Paint(bodyPaint).apply { color = AndroidColor.rgb(5, 150, 105) }
                    canvas.drawText(AppFormatter.formatMoneyWhole(row.paidOut), margin + 226f, y + 11f, blueP)
                    canvas.drawText(AppFormatter.formatMoneyWhole(row.gave), margin + 292f, y + 11f, ambP)
                    canvas.drawText(AppFormatter.formatMoneyWhole(row.got), margin + 368f, y + 11f, emP)
                    val netStr = when {
                        row.netWapasLena > 0.01 -> AppFormatter.formatMoneyWhole(row.netWapasLena)
                        row.netWapasLena < -0.01 -> "-${AppFormatter.formatMoneyWhole(abs(row.netWapasLena))}"
                        else -> "Settled"
                    }
                    val netP = Paint(boldPaint).apply {
                        color = when {
                            row.netWapasLena > 0.01 -> AndroidColor.rgb(217, 119, 6)
                            row.netWapasLena < -0.01 -> AndroidColor.rgb(220, 38, 38)
                            else -> AndroidColor.rgb(5, 150, 105)
                        }
                    }
                    canvas.drawText(netStr, margin + 436f, y + 11f, netP)
                    y += 20f
                }
            }

            drawFooter()
            doc.finishPage(page)

            val safePeriod = periodLabel.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "All" }
            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val outFile = File(dir, "PayFlow_Cashflow_${safePeriod}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { doc?.close() } catch (_: Exception) {}
        }
    }

    withContext(Dispatchers.Main) {
        shareGeneratedPdf(context, result, "PayFlow Cashflow Summary ($periodLabel)")
    }
}

suspend fun exportPayFlowPaymentsThreadPdf(
    context: Context,
    businessInfo: BusinessInfo,
    party: PayFlowParty,
    transactions: List<PayFlowTransaction>,
    filterLabel: String = "All"
) {
    val result = withContext(Dispatchers.IO) {
        var doc: PdfDocument? = null
        try {
            val paidRows = transactions
                .filter { it.type.equals(PayFlowTxType.PAID, ignoreCase = true) }
                .sortedByDescending { if (it.dateMillis > 0L) it.dateMillis else it.createdAt }
            val totalPaid = paidRows.sumOf { it.amount }
            val modeTotals = linkedMapOf<String, Double>()
            paidRows.forEach { tx ->
                val displayMode = normalizePayFlowDualMode(tx.paymentMode)
                val key = modeTotals.keys.firstOrNull { it.equals(displayMode, ignoreCase = true) } ?: displayMode
                modeTotals[key] = (modeTotals[key] ?: 0.0) + tx.amount
            }
            val gpayUpiTotal = modeTotals.entries.firstOrNull { it.key.equals("GPay / UPI", ignoreCase = true) }?.value ?: 0.0
            val cashTotal = modeTotals.entries.firstOrNull { it.key.equals("Cash", ignoreCase = true) }?.value ?: 0.0
            val bankChequeTotal = modeTotals.entries
                .filter { it.key.equals("Bank", ignoreCase = true) || it.key.equals("Cheque", ignoreCase = true) }
                .sumOf { it.value }
            val customModeEntries = modeTotals.entries.filter { (mode, amt) ->
                amt > 0.01 && PAYFLOW_DUAL_MODES.none { it.equals(mode, ignoreCase = true) }
            }

            val pageW = 595
            val pageH = 842
            val margin = 36f
            val contentW = pageW - margin * 2f
            val dateFmt = PAYFLOW_DD_MMM_YYYY_FMT.get()!!

            doc = PdfDocument()
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            var canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.argb(225, 255, 255, 255)
                textSize = 9.5f
            }
            val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(37, 99, 235)
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(95, 102, 112)
                textSize = 8.5f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 8.5f
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(24, 28, 34)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = AndroidColor.rgb(214, 220, 226)
            }

            fun truncate(s: String, maxW: Float, p: Paint): String {
                if (p.measureText(s) <= maxW) return s
                var t = s
                while (t.length > 2 && p.measureText("$t…") > maxW) t = t.dropLast(1)
                return if (t.length < s.length) "$t…" else t
            }

            fun drawFooter() {
                canvas.drawLine(margin, pageH - 40f, pageW - margin, pageH - 40f, strokePaint)
                canvas.drawText(
                    "${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} • Payments History (Non-Returnable)",
                    margin, pageH - 24f, lblPaint
                )
                val pTxt = "Page $pageNum"
                canvas.drawText(pTxt, pageW - margin - lblPaint.measureText(pTxt), pageH - 24f, lblPaint)
            }

            fun newPage(header: String): Float {
                drawFooter()
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                canvas = page.canvas
                canvas.drawText(header, margin, margin + 8f, secPaint)
                return margin + 26f
            }

            // Header Banner (neutral royal blue for Payments Out)
            fillPaint.color = AndroidColor.rgb(30, 58, 138)
            canvas.drawRoundRect(RectF(margin, margin, pageW - margin, margin + 74f), 10f, 10f, fillPaint)
            canvas.drawText(
                truncate(businessInfo.businessName.ifBlank { "BaagBaan Boi" }, contentW - 32f, titlePaint),
                margin + 16f, margin + 28f, titlePaint
            )
            canvas.drawText(
                "Payments Statement • Non-Returnable History • ${PAYFLOW_DD_MMM_YYYY_FMT.get()!!.format(Date())}",
                margin + 16f, margin + 46f, subWhite
            )
            if (filterLabel != "All") {
                canvas.drawText("Category Filter: $filterLabel", margin + 16f, margin + 61f, subWhite)
            } else if (businessInfo.contactNumbers.isNotEmpty()) {
                canvas.drawText("Contact: ${businessInfo.contactNumbers.first()}", margin + 16f, margin + 61f, subWhite)
            }

            var y = margin + 90f
            // Payee Box
            fillPaint.color = AndroidColor.rgb(245, 247, 250)
            canvas.drawRoundRect(RectF(margin, y, pageW - margin, y + 52f), 8f, 8f, fillPaint)
            canvas.drawRoundRect(RectF(margin, y, pageW - margin, y + 52f), 8f, 8f, strokePaint)
            canvas.drawText(truncate(party.name, 280f, boldPaint), margin + 12f, y + 20f, boldPaint)
            canvas.drawText(
                listOf(party.phone, party.address, "Non-Returnable Payments Only")
                    .filter { it.isNotBlank() }.joinToString("  •  "),
                margin + 12f, y + 38f, lblPaint
            )
            y += 64f

            // KPI Boxes (Total Paid Out, Count, GPay/UPI, Cash/Bank + custom mode line when present)
            val boxW = (contentW - 18f) / 4f
            val customTotal = customModeEntries.sumOf { it.value }
            val kpis = listOf(
                Triple("TOTAL PAID OUT", AppFormatter.formatMoneyWhole(totalPaid), AndroidColor.rgb(37, 99, 235)),
                Triple("PAYMENTS COUNT", "${paidRows.size}", AndroidColor.rgb(15, 23, 42)),
                Triple("GPAY / UPI", AppFormatter.formatMoneyWhole(gpayUpiTotal), AndroidColor.rgb(37, 99, 235)),
                Triple(
                    if (customTotal > 0.01) "CASH/BANK/OTHER" else "CASH / BANK",
                    AppFormatter.formatMoneyWhole(cashTotal + bankChequeTotal + customTotal),
                    AndroidColor.rgb(51, 65, 85)
                )
            )
            kpis.forEachIndexed { idx, (label, value, colorInt) ->
                val x = margin + idx * (boxW + 6f)
                fillPaint.color = AndroidColor.rgb(245, 247, 250)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 48f), 8f, 8f, fillPaint)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + 48f), 8f, 8f, strokePaint)
                val lp = Paint(lblPaint).apply { textSize = 7.4f }
                canvas.drawText(label, x + 8f, y + 16f, lp)
                val vp = Paint(boldPaint).apply { color = colorInt; textSize = 11.5f }
                canvas.drawText(truncate(value, boxW - 14f, vp), x + 8f, y + 35f, vp)
            }
            y += 58f
            if (customModeEntries.isNotEmpty()) {
                val customSummary = "Custom Modes: " + customModeEntries.joinToString("  •  ") {
                    "${it.key}: ${AppFormatter.formatMoneyWhole(it.value)}"
                }
                canvas.drawText(truncate(customSummary, contentW - 8f, lblPaint), margin + 4f, y + 4f, lblPaint)
                y += 16f
            } else {
                y += 6f
            }

            canvas.drawText("PAYMENT HISTORY (${paidRows.size})", margin, y, secPaint)
            y += 10f

            fun drawTableHead() {
                fillPaint.color = AndroidColor.rgb(235, 242, 255)
                canvas.drawRect(margin, y, pageW - margin, y + 20f, fillPaint)
                canvas.drawText("Date", margin + 6f, y + 13f, boldPaint)
                canvas.drawText("Category", margin + 82f, y + 13f, boldPaint)
                canvas.drawText("Note", margin + 170f, y + 13f, boldPaint)
                canvas.drawText("Mode", margin + 350f, y + 13f, boldPaint)
                canvas.drawText("Amount Paid", margin + 432f, y + 13f, boldPaint)
                y += 22f
            }

            if (paidRows.isEmpty()) {
                canvas.drawText("No payments recorded for this filter.", margin + 6f, y + 16f, lblPaint)
            } else {
                drawTableHead()
                paidRows.forEachIndexed { idx, tx ->
                    if (y > pageH - 64f) {
                        y = newPage("PAYMENT HISTORY (cont.)")
                        drawTableHead()
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = AndroidColor.rgb(249, 250, 251)
                        canvas.drawRect(margin, y - 2f, pageW - margin, y + 18f, fillPaint)
                    }
                    val (cat, note) = decodeCategoryAndNote(tx.reason)
                    val amtPaint = Paint(boldPaint).apply { color = AndroidColor.rgb(37, 99, 235) }
                    canvas.drawText(dateFmt.format(Date(if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt)), margin + 6f, y + 11f, bodyPaint)
                    canvas.drawText(truncate(cat, 80f, boldPaint), margin + 82f, y + 11f, boldPaint)
                    canvas.drawText(truncate(note.ifBlank { "—" }, 170f, bodyPaint), margin + 170f, y + 11f, bodyPaint)
                    canvas.drawText(truncate(normalizePayFlowDualMode(tx.paymentMode), 74f, lblPaint), margin + 350f, y + 11f, lblPaint)
                    canvas.drawText(AppFormatter.formatMoneyWhole(tx.amount), margin + 432f, y + 11f, amtPaint)
                    y += 20f
                }
            }

            drawFooter()
            doc.finishPage(page)

            val safeName = party.name.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "Payee" }
            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val outFile = File(dir, "Payments_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { doc?.close() } catch (_: Exception) {}
        }
    }

    withContext(Dispatchers.Main) {
        shareGeneratedPdf(context, result, "Payments History - ${party.name}")
    }
}

private fun shareGeneratedPdf(context: Context, result: Result<File>, subject: String) {
    result.onSuccess { file ->
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to share PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }.onFailure { err ->
        Toast.makeText(context, "Failed to generate PDF: ${err.message}", Toast.LENGTH_SHORT).show()
    }
}
