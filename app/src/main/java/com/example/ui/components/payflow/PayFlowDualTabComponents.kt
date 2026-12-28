package com.example.ui.components.payflow

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PayFlowParty
import com.example.data.PayFlowPartySummary
import com.example.data.PayFlowTransaction
import com.example.ui.animation.RollingCurrencyText
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.iosPressable
import com.example.ui.animation.waterDropRipple
import com.example.ui.components.AppFormatter
import com.example.ui.components.LiquidGlassSegmentedSwitcher
import com.example.ui.components.SegmentedTabEntry
import com.example.ui.components.ThemedIcon
import com.example.ui.components.adaptiveGlassPillAccent
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.ui.components.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

internal val PAYMENTS_FILTER_CATEGORIES = listOf(
    "All", "Salary", "Purchase", "Bill Paid", "Transport", "Nursery", "Other"
)

internal val PAYMENTS_ENTRY_CATEGORIES = listOf(
    "Salary", "Purchase", "Bill Paid", "Transport", "Nursery", "Other"
)

internal val PAYFLOW_DUAL_MODES = listOf("GPay / UPI", "Cash", "Bank", "Cheque")

internal enum class PaymentsPeriodFilter(val label: String) {
    ALL("All Time"),
    MONTH("This Month"),
    LAST_30_DAYS("Last 30d"),
    TODAY("Today")
}

enum class PayFlowLedgerMode {
    PAYMENTS,
    RECEIVABLES
}

internal enum class UdhaarStatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending (To Receive)"),
    SETTLED("Settled ✓")
}

internal data class PayFlowPaymentThreadSummary(
    val party: PayFlowParty,
    val totalPaid: Double,
    val paymentCount: Int,
    val lastTransactionAt: Long,
    val lastMode: String,
    val lastCategory: String,
    val lastNote: String
)

internal fun buildPaymentThreadSummaries(
    parties: List<PayFlowParty>,
    paidTransactions: List<PayFlowTransaction>
): List<PayFlowPaymentThreadSummary> {
    if (paidTransactions.isEmpty()) return emptyList()
    val partyById = parties.associateBy { it.id }
    return paidTransactions
        .groupBy { it.partyId }
        .mapNotNull { (partyId, txs) ->
            val party = partyById[partyId] ?: return@mapNotNull null
            val latest = txs.maxByOrNull { if (it.dateMillis > 0L) it.dateMillis else it.createdAt } ?: return@mapNotNull null
            val (cat, note) = decodeCategoryAndNote(latest.reason)
            PayFlowPaymentThreadSummary(
                party = party,
                totalPaid = txs.sumOf { it.amount },
                paymentCount = txs.size,
                lastTransactionAt = if (latest.dateMillis > 0L) latest.dateMillis else latest.createdAt,
                lastMode = normalizePayFlowDualMode(latest.paymentMode),
                lastCategory = cat,
                lastNote = note
            )
        }
        .sortedByDescending { it.lastTransactionAt }
}

internal fun filterPaymentsByPeriod(
    transactions: List<PayFlowTransaction>,
    period: PaymentsPeriodFilter,
    nowMillis: Long = System.currentTimeMillis()
): List<PayFlowTransaction> {
    if (period == PaymentsPeriodFilter.ALL) return transactions
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val cutoff = when (period) {
        PaymentsPeriodFilter.TODAY -> {
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }
        PaymentsPeriodFilter.LAST_30_DAYS -> {
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.add(Calendar.DAY_OF_YEAR, -29)
            cal.timeInMillis
        }
        PaymentsPeriodFilter.MONTH -> {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }
        PaymentsPeriodFilter.ALL -> 0L
    }
    return transactions.filter { tx ->
        val ts = if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt
        ts >= cutoff
    }
}

internal fun normalizePayFlowDualMode(rawMode: String): String {
    val trimmed = rawMode.trim()
    if (trimmed.isBlank()) return "Cash"
    return PAYFLOW_DUAL_MODES.firstOrNull { it.equals(trimmed, ignoreCase = true) } ?: trimmed
}

internal fun splitPayFlowPaymentMode(
    existingMode: String?,
    defaultPreset: String = "GPay / UPI"
): Pair<String, String> {
    val trimmed = existingMode?.trim().orEmpty()
    if (trimmed.isEmpty()) return defaultPreset to ""
    val preset = PAYFLOW_DUAL_MODES.firstOrNull { it.equals(trimmed, ignoreCase = true) }
    return if (preset != null) preset to "" else defaultPreset to trimmed
}

internal fun resolvePayFlowPaymentMode(
    selectedPreset: String,
    customText: String
): String {
    val custom = customText.trim()
    if (custom.isNotEmpty()) return custom
    return selectedPreset.trim().ifBlank { "Cash" }
}

private const val NOTE_SEPARATOR = " — "

internal fun encodeCategoryAndNote(category: String, note: String): String {
    val cat = category.trim().ifBlank { "Other" }
    val cleanNote = note.trim()
    return if (cleanNote.isBlank()) cat else "$cat$NOTE_SEPARATOR$cleanNote"
}

internal fun decodeCategoryAndNote(rawReason: String): Pair<String, String> {
    val trimmed = rawReason.trim()
    if (trimmed.isBlank()) return "Other" to ""
    val sepIdx = trimmed.indexOf(NOTE_SEPARATOR)
    if (sepIdx > 0) {
        val left = trimmed.substring(0, sepIdx).trim()
        val right = trimmed.substring(sepIdx + NOTE_SEPARATOR.length).trim()
        return left.ifBlank { "Other" } to right
    }
    val matched = PAYMENTS_ENTRY_CATEGORIES.firstOrNull { it.equals(trimmed, ignoreCase = true) }
    return if (matched != null) {
        matched to ""
    } else {
        "Other" to trimmed
    }
}

internal fun paymentMatchesCategoryFilter(rawReason: String, filterCategory: String): Boolean {
    if (filterCategory == "All") return true
    val (cat, _) = decodeCategoryAndNote(rawReason)
    if (cat.equals(filterCategory, ignoreCase = true)) return true
    return rawReason.trim().startsWith(filterCategory, ignoreCase = true)
}

internal fun formatPayFlowFullDate(millis: Long): String {
    val ts = if (millis > 0L) millis else System.currentTimeMillis()
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))
}

internal fun formatAmountInput(amount: Double?): String {
    if (amount == null || amount <= 0.0) return ""
    return if (amount % 1.0 == 0.0) {
        amount.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", amount)
    }
}

@Composable
internal fun PaymentsTabHeroCard(
    selectedPeriod: PaymentsPeriodFilter,
    onPeriodSelect: (PaymentsPeriodFilter) -> Unit,
    totalPaidOut: Double,
    paymentCount: Int,
    modeTotals: Map<String, Double>,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    blueSlate: Color,
    hazeState: HazeState? = null
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 28.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                tintAccent = blueSlate.copy(alpha = 0.72f)
            )
            .iosPressScale(scaleDown = 0.985f)
            .waterDropRipple(shape = RoundedCornerShape(28.dp))
            .testTag("payflow_payments_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Draggable scroll-safe Liquid Glass period switcher: All Time | This Month | Last 30d | Today
            val periodEntries = remember {
                PaymentsPeriodFilter.entries.map {
                    SegmentedTabEntry(
                        title = it.label,
                        testTag = "payments_period_${it.name.lowercase(Locale.ROOT)}"
                    )
                }
            }
            val effectiveHaze = hazeState ?: remember { HazeState() }
            LiquidGlassSegmentedSwitcher(
                items = periodEntries,
                selectedIndex = selectedPeriod.ordinal,
                onItemSelected = { idx ->
                    val next = PaymentsPeriodFilter.entries.getOrNull(idx) ?: PaymentsPeriodFilter.ALL
                    if (next != selectedPeriod) onPeriodSelect(next)
                },
                hazeState = effectiveHaze,
                accentColor = blueSlate,
                backdrop = backdrop,
                barHeight = 38.dp,
                fontSize = 11.5.sp,
                softWrap = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payments_period_segmented_control")
            )

            // Center Total Paid Out metric (strictly non-returnable payments)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "TOTAL PAID OUT • ${selectedPeriod.label.uppercase(Locale.ROOT)}",
                    fontSize = 10.5.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    letterSpacing = 0.9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                RollingCurrencyText(
                    formattedAmount = if (totalPaidOut <= 0.01) "₹0" else AppFormatter.formatMoneyWhole(totalPaidOut),
                    numericValue = totalPaidOut,
                    style = TextStyle(
                        fontSize = 31.sp,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-0.6).sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.11f),
                    border = BorderStroke(0.75.dp, blueSlate.copy(alpha = 0.34f))
                ) {
                    Text(
                        text = "$paymentCount ${if (paymentCount == 1) "payment" else "payments"} • Non-Returnable",
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = blueSlate,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }

            // Payment mode chips (GPay / UPI, Cash, Bank)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val primaryModes = listOf("GPay / UPI", "Cash", "Bank")
                primaryModes.forEach { mode ->
                    val amount = modeTotals[mode] ?: 0.0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.13f else 0.07f),
                        border = BorderStroke(0.75.dp, blueSlate.copy(alpha = 0.24f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = mode,
                                fontSize = 10.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (amount <= 0.01) "₹0" else AppFormatter.formatMoneyWhole(amount),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (amount > 0.01) blueSlate else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            val extraModes = remember(modeTotals) {
                val primarySet = setOf("GPay / UPI", "Cash", "Bank")
                modeTotals.entries.filter { (mode, amt) ->
                    amt > 0.01 && primarySet.none { it.equals(mode, ignoreCase = true) }
                }
            }
            if (extraModes.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    extraModes.forEach { (modeName, amount) ->
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                            border = BorderStroke(0.75.dp, blueSlate.copy(alpha = 0.24f))
                        ) {
                            Text(
                                text = "$modeName: ${AppFormatter.formatMoneyWhole(amount)}",
                                fontSize = 10.5.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PaymentLogCard(
    transaction: PayFlowTransaction,
    payeeName: String,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    blueSlate: Color,
    onClick: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val (category, note) = remember(transaction.reason) { decodeCategoryAndNote(transaction.reason) }
    val modeLabel = remember(transaction.paymentMode) { normalizePayFlowDualMode(transaction.paymentMode) }
    val dateLabel = remember(transaction.dateMillis) { formatPayFlowFullDate(transaction.dateMillis) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 20.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                elevateSpecular = false
            )
            .iosPressable(onClick = onClick)
            .testTag("payment_log_card_${transaction.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(blueSlate.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f))
                    .border(1.dp, blueSlate.copy(alpha = 0.30f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.Payments,
                    contentDescription = "Payment paid out",
                    tint = blueSlate,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = payeeName.ifBlank { "Payee" },
                    fontSize = 15.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = appSmallShape(),
                        color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f)
                    ) {
                        Text(
                            text = category,
                            fontSize = 9.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = blueSlate,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.55f else 0.85f)
                    ) {
                        Text(
                            text = modeLabel,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = dateLabel,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                if (note.isNotBlank()) {
                    Text(
                        text = note,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = AppFormatter.formatMoneyWhole(transaction.amount),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = blueSlate,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1
                )
                Text(
                    text = "Paid Out",
                    fontSize = 10.sp,
                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                    color = blueSlate.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PaymentPersonThreadCard(
    thread: PayFlowPaymentThreadSummary,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    blueSlate: Color,
    onClick: () -> Unit,
    onQuickPay: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val initial = thread.party.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val lastDateText = remember(thread.lastTransactionAt) {
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(thread.lastTransactionAt))
    }
    val countLabel = "${thread.paymentCount} ${if (thread.paymentCount == 1) "payment" else "payments"}"
    val lastMeta = remember(lastDateText, thread.lastMode, thread.lastCategory) {
        listOf(lastDateText, thread.lastMode, thread.lastCategory)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                elevateSpecular = false
            )
            .waterDropRipple(shape = RoundedCornerShape(22.dp))
            .iosPressable(onClick = onClick)
            .testTag("payment_thread_card_${thread.party.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    blueSlate.copy(alpha = if (isDarkOrAmoled) 0.30f else 0.18f),
                                    blueSlate.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f)
                                )
                            )
                        )
                        .border(1.dp, blueSlate.copy(alpha = 0.34f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = blueSlate
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = thread.party.name,
                            fontSize = 15.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f)
                        ) {
                            Text(
                                text = countLabel,
                                fontSize = 9.5.sp,
                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                color = blueSlate,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (thread.party.phone.isNotBlank()) {
                        Text(
                            text = thread.party.phone,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "Total Paid",
                        fontSize = 10.sp,
                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = AppFormatter.formatMoneyWhole(thread.totalPaid),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = blueSlate,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = appSmallShape(),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.52f else 0.80f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = lastMeta,
                        fontSize = 10.5.sp,
                        fontWeight = boostTextWeight(FontWeight.Medium, fontVis),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                    border = BorderStroke(0.9.dp, blueSlate.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable(onClick = onQuickPay)
                        .testTag("payment_thread_quick_pay_${thread.party.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Pay ${thread.party.name}",
                            tint = blueSlate,
                            keepTint = true,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Pay",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = blueSlate,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun UdhaarTabHeroCard(
    totalWapasLena: Double,
    totalUdhaarDiya: Double,
    totalWapasMila: Double,
    pendingCount: Int,
    settledCount: Int,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    amber: Color,
    selectedPeriod: PaymentsPeriodFilter = PaymentsPeriodFilter.ALL,
    onPeriodSelect: ((PaymentsPeriodFilter) -> Unit)? = null,
    accentColor: Color = payFlowBlueSlate(isDark || isAmoled),
    hazeState: HazeState? = null
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val isAllSettled = totalWapasLena <= 0.01
    val heroAccent = if (isAllSettled) emerald else amber
    val ratioTarget = if (totalUdhaarDiya + totalWapasMila > 0.0) {
        (totalWapasMila / (totalUdhaarDiya + totalWapasMila)).toFloat().coerceIn(0.04f, 0.96f)
    } else 0.5f
    val animatedRatio by animateFloatAsState(
        targetValue = ratioTarget,
        animationSpec = tween(420),
        label = "udhaar_hero_ratio"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 28.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                tintAccent = if (isAllSettled) Color.Transparent else amber
            )
            .iosPressScale(scaleDown = 0.985f)
            .waterDropRipple(shape = RoundedCornerShape(28.dp))
            .testTag("payflow_udhaar_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (onPeriodSelect != null) {
                val periodEntries = remember {
                    PaymentsPeriodFilter.entries.map {
                        SegmentedTabEntry(
                            title = it.label,
                            testTag = "receivables_period_${it.name.lowercase(Locale.ROOT)}"
                        )
                    }
                }
                val effectiveHaze = hazeState ?: remember { HazeState() }
                LiquidGlassSegmentedSwitcher(
                    items = periodEntries,
                    selectedIndex = selectedPeriod.ordinal,
                    onItemSelected = { idx ->
                        val next = PaymentsPeriodFilter.entries.getOrNull(idx) ?: PaymentsPeriodFilter.ALL
                        if (next != selectedPeriod) onPeriodSelect(next)
                    },
                    hazeState = effectiveHaze,
                    accentColor = accentColor,
                    backdrop = backdrop,
                    barHeight = 38.dp,
                    fontSize = 11.5.sp,
                    softWrap = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receivables_period_segmented_control")
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "TOTAL TO RECEIVE",
                    fontSize = 10.5.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    letterSpacing = 1.0.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                RollingCurrencyText(
                    formattedAmount = if (isAllSettled) "₹0" else AppFormatter.formatMoneyWhole(totalWapasLena),
                    numericValue = totalWapasLena.coerceAtLeast(0.0),
                    style = TextStyle(
                        fontSize = 31.sp,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-0.6).sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = heroAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                    border = BorderStroke(0.75.dp, heroAccent.copy(alpha = 0.36f))
                ) {
                    Text(
                        text = if (isAllSettled) {
                            "All Receivables Settled ✓ ($settledCount)"
                        } else {
                            "$pendingCount Pending • $settledCount Settled"
                        },
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = heroAccent,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }

            // Recovery bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(
                        if (totalUdhaarDiya + totalWapasMila > 0.0) amber.copy(alpha = if (isDarkOrAmoled) 0.65f else 0.72f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
            ) {
                if (totalUdhaarDiya + totalWapasMila > 0.0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedRatio)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(emerald)
                    )
                }
            }

            // Two mini-metrics: Total Lent & Recovered (zero Paid Out mixed in)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = amber.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                    border = BorderStroke(0.75.dp, amber.copy(alpha = 0.30f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = amber,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Total Lent",
                                fontSize = 11.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = amber,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = AppFormatter.formatMoneyWhole(totalUdhaarDiya),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = amber,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = emerald.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                    border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.30f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = null,
                                tint = emerald,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Recovered",
                                fontSize = 11.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = emerald,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = AppFormatter.formatMoneyWhole(totalWapasMila),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun UdhaarPartyCard(
    summary: PayFlowPartySummary,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    amber: Color,
    onClick: () -> Unit,
    onMarkReceived: () -> Unit,
    onWhatsAppRemind: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val isPending = summary.netBalance > 0.01
    val statusColor = if (isPending) amber else emerald
    val catStyle = remember(summary.party.category, isDarkOrAmoled) {
        payFlowCategoryStyle(summary.party.category, isDarkOrAmoled)
    }
    val initial = summary.party.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val lastDateText = remember(summary.lastTransactionAt) {
        formatRelativePayFlowDate(summary.lastTransactionAt).ifBlank {
            formatPayFlowFullDate(summary.lastTransactionAt)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                elevateSpecular = false
            )
            .waterDropRipple(shape = RoundedCornerShape(22.dp))
            .iosPressable(onClick = onClick)
            .testTag("udhaar_party_card_${summary.party.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    catStyle.primaryColor.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.22f),
                                    catStyle.secondaryColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                                )
                            )
                        )
                        .border(1.dp, catStyle.primaryColor.copy(alpha = 0.38f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = catStyle.primaryColor
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = summary.party.name,
                        fontSize = 15.5.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val metaLine = buildList {
                        if (summary.party.phone.isNotBlank()) add(summary.party.phone)
                        if (lastDateText.isNotBlank()) add(lastDateText)
                    }.joinToString(" · ")
                    Text(
                        text = metaLine.ifBlank { summary.lastReason.ifBlank { "Receivables ledger" } },
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isPending) {
                            "To Receive: ${AppFormatter.formatMoneyWhole(summary.netBalance)}"
                        } else {
                            "Settled ✓"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                    Text(
                        text = "${summary.transactionCount} entries",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Breakdown row: Total Lent & Recovered
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = amber.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Total Lent ${AppFormatter.formatMoneyWhole(summary.totalGave)}",
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                        color = amber,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = emerald.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Recovered ${AppFormatter.formatMoneyWhole(summary.totalGot)}",
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                        color = emerald,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            // Action row on pending Receivable cards: Prominent emerald "Mark Received" + WhatsApp reminder
            if (isPending) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onMarkReceived,
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF059669),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("udhaar_mark_received_${summary.party.id}")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mark Received",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = onWhatsAppRemind,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.12f))
                            .border(0.75.dp, emerald.copy(alpha = 0.35f), CircleShape)
                            .testTag("udhaar_whatsapp_remind_${summary.party.id}")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = "Send WhatsApp reminder to ${summary.party.name}",
                            tint = emerald,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RecordPaymentBottomSheet(
    parties: List<PayFlowParty>,
    existingTransaction: PayFlowTransaction? = null,
    prefillTransaction: PayFlowTransaction? = null,
    lockedParty: PayFlowParty? = null,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    onDelete: ((PayFlowTransaction) -> Unit)? = null,
    onSave: (
        existingId: String?,
        existingPartyId: String?,
        payeeName: String,
        payeePhone: String,
        amount: Double,
        reason: String,
        paymentMode: String,
        dateMillis: Long
    ) -> Unit
) {
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val blueSlate = payFlowBlueSlate(isDarkOrAmoled)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val seedTx = existingTransaction ?: prefillTransaction
    val initialParty = lockedParty ?: seedTx?.let { tx ->
        parties.firstOrNull { it.id == tx.partyId }
    }
    val initialCatNote = remember(existingTransaction?.id, prefillTransaction?.id) {
        if (seedTx != null) decodeCategoryAndNote(seedTx.reason) else "Salary" to ""
    }

    var selectedPartyId by remember(existingTransaction?.id, prefillTransaction?.id, lockedParty?.id) { mutableStateOf(initialParty?.id) }
    var payeeName by remember(existingTransaction?.id, prefillTransaction?.id, lockedParty?.id) { mutableStateOf(initialParty?.name.orEmpty()) }
    var payeePhone by remember(existingTransaction?.id, prefillTransaction?.id, lockedParty?.id) { mutableStateOf(initialParty?.phone.orEmpty()) }
    var payeeSearch by remember(existingTransaction?.id, prefillTransaction?.id, lockedParty?.id) { mutableStateOf("") }
    var amountInput by remember(existingTransaction?.id, prefillTransaction?.id) { mutableStateOf(formatAmountInput(seedTx?.amount)) }
    var dateMillis by remember(existingTransaction?.id, prefillTransaction?.id) {
        mutableLongStateOf(existingTransaction?.dateMillis ?: System.currentTimeMillis())
    }
    val initialModePair = remember(existingTransaction?.id, prefillTransaction?.id) {
        splitPayFlowPaymentMode(seedTx?.paymentMode, defaultPreset = "GPay / UPI")
    }
    var selectedPresetMode by remember(existingTransaction?.id, prefillTransaction?.id) { mutableStateOf(initialModePair.first) }
    var customModeText by remember(existingTransaction?.id, prefillTransaction?.id) { mutableStateOf(initialModePair.second) }
    var category by remember(existingTransaction?.id, prefillTransaction?.id) { mutableStateOf(initialCatNote.first) }
    var note by remember(existingTransaction?.id, prefillTransaction?.id) { mutableStateOf(initialCatNote.second) }
    var showDatePicker by remember { mutableStateOf(false) }

    val filteredPayees = remember(parties, payeeSearch) {
        val q = payeeSearch.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) parties
        else parties.filter {
            it.name.lowercase(Locale.ROOT).contains(q) || it.phone.lowercase(Locale.ROOT).contains(q)
        }
    }

    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = payeeName.trim().isNotEmpty() && parsedAmount > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        containerColor = if (isAmoled) Color(0xFF0E1014) else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            existingTransaction != null -> "Edit Payment (Non-Returnable)"
                            lockedParty != null -> "Pay ${lockedParty.name}"
                            else -> "Record Payment (Non-Returnable)"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (lockedParty != null && existingTransaction == null) {
                            "Appends directly to this payee's payment thread."
                        } else {
                            "Salary, purchases, or bills — excluded from Receivables."
                        },
                        fontSize = 12.sp,
                        color = blueSlate
                    )
                }
                if (existingTransaction != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(existingTransaction) },
                        modifier = Modifier.testTag("payment_sheet_delete_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete payment",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (lockedParty == null && parties.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Saved Payee (or type new below)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (parties.size > 4) {
                        OutlinedTextField(
                            value = payeeSearch,
                            onValueChange = { payeeSearch = it },
                            placeholder = { Text("Search existing payee...", fontSize = 13.sp) },
                            leadingIcon = {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = blueSlate,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (payeeSearch.isNotBlank()) {
                                    IconButton(onClick = { payeeSearch = "" }) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = appInputShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_sheet_payee_search")
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filteredPayees, key = { "pay_party_${it.id}" }) { party ->
                            val isSelected = selectedPartyId == party.id
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = if (isSelected) blueSlate.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    if (isSelected) 1.2.dp else 0.75.dp,
                                    if (isSelected) blueSlate else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedPartyId = party.id
                                        payeeName = party.name
                                        payeePhone = party.phone
                                    }
                            ) {
                                Text(
                                    text = party.name,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) blueSlate else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = payeeName,
                onValueChange = { next ->
                    payeeName = next
                    if (lockedParty == null) {
                        val match = parties.firstOrNull { it.name.trim().equals(next.trim(), ignoreCase = true) }
                        selectedPartyId = match?.id
                        if (match != null && payeePhone.isBlank()) payeePhone = match.phone
                    }
                },
                readOnly = lockedParty != null,
                label = { Text("Payee Name *") },
                leadingIcon = {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = blueSlate,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = appInputShape(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_sheet_payee_input")
            )

            if (lockedParty == null && selectedPartyId == null) {
                OutlinedTextField(
                    value = payeePhone,
                    onValueChange = { raw ->
                        payeePhone = raw.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }
                        val digits = payeePhone.filter { it.isDigit() }.takeLast(10)
                        if (digits.length >= 7) {
                            val match = parties.firstOrNull {
                                it.phone.filter { ch -> ch.isDigit() }.takeLast(10) == digits
                            }
                            if (match != null) {
                                selectedPartyId = match.id
                                if (payeeName.isBlank()) payeeName = match.name
                            }
                        }
                    },
                    label = { Text("Phone Number (optional)") },
                    leadingIcon = {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = blueSlate,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_sheet_phone_input")
                )
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = { raw ->
                    amountInput = raw.filter { it.isDigit() || it == '.' }
                },
                label = { Text("Amount Paid (₹) *") },
                singleLine = true,
                shape = appInputShape(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_sheet_amount_input")
            )

            OutlinedButton(
                onClick = {
                    haptics.play(Haptic.Tick)
                    showDatePicker = true
                },
                shape = appInputShape(),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("payment_sheet_date_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = blueSlate,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Date: ${formatPayFlowFullDate(dateMillis)}",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            PayFlowPaymentModeSelector(
                selectedPresetMode = selectedPresetMode,
                customModeText = customModeText,
                onSelectPreset = { preset ->
                    selectedPresetMode = preset
                    customModeText = ""
                },
                onCustomModeChange = { customModeText = it },
                accentColor = blueSlate,
                isDarkOrAmoled = isDarkOrAmoled,
                testTagPrefix = "payment_sheet_mode"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category / Reason",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PAYMENTS_ENTRY_CATEGORIES.forEach { cat ->
                        val isSelected = category.equals(cat, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isSelected) blueSlate.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                            border = BorderStroke(
                                if (isSelected) 1.2.dp else 0.75.dp,
                                if (isSelected) blueSlate else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    category = cat
                                }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) blueSlate else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                maxLines = 2,
                shape = appInputShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_sheet_note_input")
            )

            Button(
                onClick = {
                    val encoded = encodeCategoryAndNote(category, note)
                    onSave(
                        existingTransaction?.id,
                        lockedParty?.id ?: selectedPartyId,
                        payeeName.trim(),
                        payeePhone.trim(),
                        parsedAmount,
                        encoded,
                        resolvePayFlowPaymentMode(selectedPresetMode, customModeText),
                        dateMillis
                    )
                },
                enabled = isValid,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = blueSlate,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("payment_sheet_save_button")
            ) {
                Text(
                    text = if (existingTransaction == null) "Save Payment" else "Update Payment",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun MarkReceivedBottomSheet(
    partyName: String,
    remainingBalance: Double,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, dateMillis: Long, paymentMode: String, note: String) -> Unit
) {
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val emerald = payFlowEmerald(isDarkOrAmoled)
    val amber = payFlowAmber(isDarkOrAmoled)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val safeRemaining = remainingBalance.coerceAtLeast(0.0)
    var amountInput by remember(safeRemaining) { mutableStateOf(formatAmountInput(safeRemaining)) }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedPresetMode by remember { mutableStateOf("GPay / UPI") }
    var customModeText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        containerColor = if (isAmoled) Color(0xFF0E1014) else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Mark Payment Received",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = partyName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = emerald
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = amber.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                border = BorderStroke(0.75.dp, amber.copy(alpha = 0.34f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Remaining Balance (To Receive)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = AppFormatter.formatMoneyWhole(safeRemaining),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = amber,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = { raw ->
                    amountInput = raw.filter { it.isDigit() || it == '.' }
                },
                label = { Text("Amount Received (₹) *") },
                singleLine = true,
                shape = appInputShape(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mark_received_amount_input")
            )

            if (safeRemaining > 0.01) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val half = safeRemaining / 2.0
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = emerald.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                        border = BorderStroke(0.9.dp, emerald.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                amountInput = formatAmountInput(safeRemaining)
                            }
                            .testTag("mark_received_full_chip")
                    ) {
                        Text(
                            text = "Full ${AppFormatter.formatMoneyWhole(safeRemaining)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = emerald,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                amountInput = formatAmountInput(half)
                            }
                            .testTag("mark_received_half_chip")
                    ) {
                        Text(
                            text = "Half ${AppFormatter.formatMoneyWhole(half)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    haptics.play(Haptic.Tick)
                    showDatePicker = true
                },
                shape = appInputShape(),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mark_received_date_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = emerald,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Received Date: ${formatPayFlowFullDate(dateMillis)}",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            PayFlowPaymentModeSelector(
                selectedPresetMode = selectedPresetMode,
                customModeText = customModeText,
                onSelectPreset = { preset ->
                    selectedPresetMode = preset
                    customModeText = ""
                },
                onCustomModeChange = { customModeText = it },
                accentColor = emerald,
                isDarkOrAmoled = isDarkOrAmoled,
                testTagPrefix = "mark_received_mode"
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                maxLines = 2,
                shape = appInputShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mark_received_note_input")
            )

            Button(
                onClick = {
                    onConfirm(
                        parsedAmount,
                        dateMillis,
                        resolvePayFlowPaymentMode(selectedPresetMode, customModeText),
                        note.trim().ifBlank { "Payment Received" }
                    )
                },
                enabled = isValid,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("mark_received_confirm_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mark Received",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun GiveUdhaarBottomSheet(
    parties: List<PayFlowParty>,
    lockedParty: PayFlowParty? = null,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        existingPartyId: String?,
        personName: String,
        phone: String,
        amount: Double,
        reason: String,
        paymentMode: String,
        dateMillis: Long
    ) -> Unit
) {
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val amber = payFlowAmber(isDarkOrAmoled)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedPartyId by remember(lockedParty?.id) { mutableStateOf(lockedParty?.id) }
    var personName by remember(lockedParty?.id) { mutableStateOf(lockedParty?.name.orEmpty()) }
    var phone by remember(lockedParty?.id) { mutableStateOf(lockedParty?.phone.orEmpty()) }
    var amountInput by remember { mutableStateOf("") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedPresetMode by remember { mutableStateOf("Cash") }
    var customModeText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = personName.trim().isNotEmpty() && parsedAmount > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        containerColor = if (isAmoled) Color(0xFF0E1014) else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Record Lending (To Receive)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Recoverable money tracked separately from Payments.",
                    fontSize = 12.sp,
                    color = amber
                )
            }

            if (lockedParty == null && parties.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Select Saved Person (or type new below)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(parties, key = { "udhaar_party_${it.id}" }) { party ->
                            val isSelected = selectedPartyId == party.id
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = if (isSelected) amber.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    if (isSelected) 1.2.dp else 0.75.dp,
                                    if (isSelected) amber else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedPartyId = party.id
                                        personName = party.name
                                        phone = party.phone
                                    }
                            ) {
                                Text(
                                    text = party.name,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) amber else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = personName,
                onValueChange = { next ->
                    personName = next
                    if (lockedParty == null) {
                        val match = parties.firstOrNull { it.name.equals(next.trim(), ignoreCase = true) }
                        selectedPartyId = match?.id
                        if (match != null && phone.isBlank()) phone = match.phone
                    }
                },
                readOnly = lockedParty != null,
                label = { Text("Person Name *") },
                leadingIcon = {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = amber,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = appInputShape(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("give_udhaar_name_input")
            )

            if (lockedParty == null && selectedPartyId == null) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' } },
                    label = { Text("Phone Number (optional)") },
                    leadingIcon = {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = amber,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("give_udhaar_phone_input")
                )
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = { raw ->
                    amountInput = raw.filter { it.isDigit() || it == '.' }
                },
                label = { Text("Lending Amount (₹) *") },
                singleLine = true,
                shape = appInputShape(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("give_udhaar_amount_input")
            )

            OutlinedButton(
                onClick = {
                    haptics.play(Haptic.Tick)
                    showDatePicker = true
                },
                shape = appInputShape(),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("give_udhaar_date_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = amber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Date: ${formatPayFlowFullDate(dateMillis)}",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            PayFlowPaymentModeSelector(
                selectedPresetMode = selectedPresetMode,
                customModeText = customModeText,
                onSelectPreset = { preset ->
                    selectedPresetMode = preset
                    customModeText = ""
                },
                onCustomModeChange = { customModeText = it },
                accentColor = amber,
                isDarkOrAmoled = isDarkOrAmoled,
                testTagPrefix = "give_udhaar_mode"
            )

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason / Note (optional)") },
                maxLines = 2,
                shape = appInputShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("give_udhaar_reason_input")
            )

            Button(
                onClick = {
                    onSave(
                        lockedParty?.id ?: selectedPartyId,
                        personName.trim(),
                        phone.trim(),
                        parsedAmount,
                        reason.trim().ifBlank { "Loan" },
                        resolvePayFlowPaymentMode(selectedPresetMode, customModeText),
                        dateMillis
                    )
                },
                enabled = isValid,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD97706),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("give_udhaar_save_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save Lending",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PayFlowPaymentModeSelector(
    selectedPresetMode: String,
    customModeText: String,
    onSelectPreset: (String) -> Unit,
    onCustomModeChange: (String) -> Unit,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val focusRequester = remember { FocusRequester() }
    val isCustomActive = customModeText.isNotBlank()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Payment Mode",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PAYFLOW_DUAL_MODES.forEach { mode ->
                val isSelected = !isCustomActive && selectedPresetMode.equals(mode, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = if (isSelected) {
                        accentColor.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.48f else 0.68f)
                    },
                    border = BorderStroke(
                        if (isSelected) 1.2.dp else 0.75.dp,
                        if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                            onSelectPreset(mode)
                        }
                        .testTag("${testTagPrefix}_chip_${mode.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_")}")
                ) {
                    Text(
                        text = mode,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = if (isCustomActive) {
                    accentColor.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.48f else 0.68f)
                },
                border = BorderStroke(
                    if (isCustomActive) 1.2.dp else 0.75.dp,
                    if (isCustomActive) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        try {
                            focusRequester.requestFocus()
                        } catch (_: Exception) {
                        }
                    }
                    .testTag("${testTagPrefix}_chip_custom")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = if (isCustomActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Custom",
                        fontSize = 11.5.sp,
                        fontWeight = if (isCustomActive) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCustomActive) accentColor else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        OutlinedTextField(
            value = customModeText,
            onValueChange = onCustomModeChange,
            placeholder = {
                Text(
                    text = "Or type payment mode manually (e.g. mPay, PhonePe, J&K Bank)",
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            shape = appInputShape(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = if (isCustomActive) {
                    accentColor.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                },
                focusedContainerColor = if (isDarkOrAmoled) {
                    Color.White.copy(alpha = 0.05f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                },
                unfocusedContainerColor = if (isDarkOrAmoled) {
                    Color.White.copy(alpha = 0.03f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.56f)
                },
                cursorColor = accentColor
            ),
            trailingIcon = {
                if (customModeText.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            onCustomModeChange("")
                        },
                        modifier = Modifier.testTag("${testTagPrefix}_custom_clear")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear custom payment mode",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .testTag("${testTagPrefix}_custom_input")
        )
    }
}
