package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewHeadline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CropRecord
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmountMultiVariety
import com.example.data.isPaymentCleared
import com.example.data.parseVarietyLines
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.util.countedQuantity
import com.example.ui.components.backdrop.Backdrop
import java.util.Locale

enum class RecordsSortOrder(val label: String) {
    NEWEST("Newest"),
    HIGHEST_TOTAL("Highest ₹"),
    HIGHEST_DUE("Highest Due"),
    SERIAL_DESC("Serial #"),
    NAME_AZ("Name A–Z");

    fun next(): RecordsSortOrder {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    fun prev(): RecordsSortOrder {
        val list = entries
        return list[(ordinal - 1 + list.size) % list.size]
    }
}

data class RecordsStatusCounts(
    val all: Int = 0,
    val pending: Int = 0,
    val advance: Int = 0,
    val paid: Int = 0,
    val received: Int = 0,
    val cancelled: Int = 0
)

internal fun recordStatusKey(record: CropRecord): String = when {
    record.isCancelled || record.paymentStatus.equals("Cancelled", ignoreCase = true) -> "Cancelled"
    record.isReceived -> "Received"
    record.isPaymentCleared() -> "Fully Paid"
    record.amountPaid > 0.0 -> "Advance Paid"
    else -> "Pending"
}

internal fun recordStatusColor(record: CropRecord, isDark: Boolean): Color = when {
    record.isCancelled || record.paymentStatus.equals("Cancelled", ignoreCase = true) ->
        if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    record.isReceived ->
        if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)
    record.isPaymentCleared() ->
        if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    record.amountPaid > 0.0 ->
        if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    else ->
        if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
}

internal fun computeRecordsStatusCounts(records: List<CropRecord>): RecordsStatusCounts {
    var pending = 0
    var advance = 0
    var paid = 0
    var received = 0
    var cancelled = 0
    for (rec in records) {
        when (recordStatusKey(rec)) {
            "Cancelled" -> cancelled++
            "Received" -> received++
            "Fully Paid" -> paid++
            "Advance Paid" -> advance++
            else -> pending++
        }
    }
    return RecordsStatusCounts(
        all = records.size,
        pending = pending,
        advance = advance,
        paid = paid,
        received = received,
        cancelled = cancelled
    )
}

private fun normalizeRecordPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length > 10 && digits.startsWith("91")) digits.removePrefix("91") else digits
}

internal fun computeInBookMatchScore(record: CropRecord, rawQuery: String): Int {
    if (rawQuery.isBlank()) return 1
    val q = normalizeSearchText(rawQuery)
    val qSerial = normalizeSerialKey(rawQuery)
    val qIsPureDigits = qSerial.isNotEmpty() && qSerial.all { it.isDigit() }
    val qPhone = normalizeRecordPhone(rawQuery)

    val serialNorm = normalizeSerialKey(record.serialNumber)
    val serialDigits = extractSerialTrailingDigits(record.serialNumber)
    val nameNorm = normalizeSearchText(record.farmerName)
    val addrNorm = normalizeSearchText(record.farmerAddress)
    val phoneDigits = record.contactNumber.filter { it.isDigit() }
    val phoneNoCountry = normalizeRecordPhone(record.contactNumber)

    return when {
        serialNorm.isNotEmpty() && (serialNorm == qSerial || (qIsPureDigits && serialDigits == qSerial)) -> 1000
        nameNorm.isNotEmpty() && nameNorm == q -> 950
        addrNorm.isNotEmpty() && addrNorm == q -> 920
        qPhone.length >= 10 && (phoneNoCountry == qPhone || phoneDigits == qPhone) -> 900
        serialNorm.isNotEmpty() && qSerial.isNotEmpty() && serialNorm.startsWith(qSerial) -> 850
        nameNorm.startsWith(q) -> 800
        addrNorm.startsWith(q) -> 750
        nameNorm.contains(q) -> 700
        addrNorm.contains(q) -> 650
        qPhone.length >= 4 && (phoneNoCountry.contains(qPhone) || phoneDigits.contains(qPhone)) -> 500
        serialNorm.isNotEmpty() && qSerial.length >= 2 && serialNorm.contains(qSerial) -> 480
        else -> 300
    }
}

private fun serialSortKey(serial: String): Pair<Int, String> {
    val trailing = extractSerialTrailingDigits(serial).toIntOrNull() ?: Int.MIN_VALUE
    return trailing to serial.lowercase(Locale.ROOT)
}

internal fun rankAndSortBookRecords(
    records: List<CropRecord>,
    searchQuery: String,
    sortOrder: RecordsSortOrder
): List<CropRecord> {
    if (records.isEmpty()) return records

    val hasQuery = searchQuery.isNotBlank()
    val scored = if (hasQuery) {
        records.map { it to computeInBookMatchScore(it, searchQuery) }
    } else {
        records.map { it to 0 }
    }

    val comparator: Comparator<Pair<CropRecord, Int>> = when (sortOrder) {
        RecordsSortOrder.NEWEST ->
            compareByDescending<Pair<CropRecord, Int>> { it.second }
                .thenByDescending { it.first.timestamp }
                .thenByDescending { serialSortKey(it.first.serialNumber).first }
        RecordsSortOrder.HIGHEST_TOTAL ->
            compareByDescending<Pair<CropRecord, Int>> { it.second }
                .thenByDescending { it.first.calculateTotalAmountMultiVariety() }
        RecordsSortOrder.HIGHEST_DUE ->
            compareByDescending<Pair<CropRecord, Int>> { it.second }
                .thenByDescending {
                    if (it.first.isCancelled || it.first.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
                    else it.first.calculateRemainingBalance()
                }
        RecordsSortOrder.SERIAL_DESC ->
            compareByDescending<Pair<CropRecord, Int>> { it.second }
                .thenByDescending { serialSortKey(it.first.serialNumber).first }
                .thenByDescending { serialSortKey(it.first.serialNumber).second }
        RecordsSortOrder.NAME_AZ ->
            compareByDescending<Pair<CropRecord, Int>> { it.second }
                .thenBy { it.first.farmerName.lowercase(Locale.ROOT) }
    }

    return scored.sortedWith(comparator).map { it.first }
}

/**
 * 3-mode card/surface modifier enforcing strict Pure Flat / AMOLED opaqueness,
 * Material 3 Soft Blur, and Liquid Glass (RECORDS_AND_CARDS) without cyclic backdrops.
 */
@Composable
internal fun Modifier.recordsCardSurface(
    backdrop: Backdrop?,
    shape: Shape = appCardShape(),
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    activeBorderColor: Color? = null,
    activeBorderWidthDp: Float = 1.5f,
    area: LiquidGlassArea = LiquidGlassArea.RECORDS_AND_CARDS
): Modifier {
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(area)
    val cornerShape = shape as? CornerBasedShape ?: appCardShape()

    val baseModifier = when {
        isLiquidGlass && backdrop != null && isGlassSupported() -> {
            this.recordsLiquidGlass(
                backdrop = backdrop,
                shape = cornerShape,
                area = area
            )
        }
        isMaterialLook -> {
            this.material3SoftBlurCard(
                backdrop = backdrop,
                shape = cornerShape
            )
        }
        else -> {
            val containerColor = when {
                isAmoled -> Color(0xFF141416)
                isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> Color.White
            }
            val borderColor = when {
                isAmoled -> Color.White.copy(alpha = 0.08f)
                isDark -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
            val shadowElevation = when (DisplayPreferences.cardShadowLevel) {
                CardShadowLevel.FLAT -> 0.dp
                CardShadowLevel.SOFT -> if (isDark || isAmoled) 0.dp else 1.5.dp
                CardShadowLevel.STRONG -> if (isDark || isAmoled) 2.dp else 4.dp
            }
            this
                .then(
                    if (shadowElevation > 0.dp) {
                        Modifier.shadow(
                            elevation = shadowElevation,
                            shape = cornerShape,
                            spotColor = Color.Black.copy(alpha = 0.10f),
                            ambientColor = Color.Black.copy(alpha = 0.06f)
                        )
                    } else Modifier
                )
                .clip(cornerShape)
                .background(containerColor, cornerShape)
                .then(
                    if (DisplayPreferences.cardBorderEnabled && activeBorderColor == null) {
                        Modifier.border(0.75.dp, borderColor, cornerShape)
                    } else Modifier
                )
        }
    }

    return if (activeBorderColor != null) {
        baseModifier.border(activeBorderWidthDp.dp, activeBorderColor, cornerShape)
    } else {
        baseModifier
    }
}

internal fun shareTextPlain(context: Context, title: String, text: String) {
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    } catch (_: Exception) {
    }
}

internal fun buildRecordsLedgerShareText(
    title: String,
    records: List<CropRecord>,
    unitLabel: String
): String {
    val totalAmount = records.sumOf { it.calculateTotalAmountMultiVariety() }
    val receivedAmount = records.sumOf { it.amountPaid }
    val pendingAmount = records.sumOf {
        if (it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
        else it.calculateRemainingBalance()
    }
    val totalQty = records.sumOf { it.countedQuantity() }

    return buildString {
        appendLine("📒 $title")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("Bookings: ${records.size}")
        appendLine("Total $unitLabel: ${AppFormatter.formatNumber(totalQty)}")
        appendLine("Total Amount: ${AppFormatter.formatMoneyWhole(totalAmount)}")
        appendLine("Received: ${AppFormatter.formatMoneyWhole(receivedAmount)}")
        appendLine("Pending Due: ${AppFormatter.formatMoneyWhole(pendingAmount)}")
        if (records.size <= 25 && records.isNotEmpty()) {
            appendLine()
            appendLine("Entries:")
            records.forEachIndexed { idx, rec ->
                val serial = if (rec.serialNumber.isNotBlank()) "#${rec.serialNumber}" else "—"
                val name = rec.farmerName.ifBlank { "Farmer" }
                val amt = AppFormatter.formatMoneyWhole(rec.calculateTotalAmountMultiVariety())
                val due = if (rec.isCancelled) "Cancelled" else {
                    val rem = rec.calculateRemainingBalance()
                    if (rem <= 0.01) "Paid" else "Due ${AppFormatter.formatMoneyWhole(rem)}"
                }
                appendLine("${idx + 1}. $name ($serial) · $amt · $due")
            }
        }
    }.trim()
}

@Composable
internal fun RecordsLedgerControlsStrip(
    sortOrder: RecordsSortOrder,
    onCycleSort: () -> Unit,
    isCompactView: Boolean,
    onToggleViewDensity: () -> Unit,
    activeStatusChip: String,
    statusCounts: RecordsStatusCounts,
    onSelectStatusChip: (String) -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    availableVillages: List<Pair<String, Int>> = emptyList(),
    selectedVillage: String? = null,
    onSelectVillage: ((String?) -> Unit)? = null
) {
    val haptics = rememberHaptics()
    val visLevel = LocalFontVisibilityLevel.current
    val secondaryChipColor = MaterialTheme.colorScheme.secondary
    val chips = remember(statusCounts, isDark, secondaryChipColor) {
        buildList {
            add(Triple("All Records", "All (${statusCounts.all})", secondaryChipColor))
            add(Triple("Pending", "Pending (${statusCounts.pending})", if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)))
            add(Triple("Advance Paid", "Advance (${statusCounts.advance})", if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)))
            add(Triple("Fully Paid", "Paid (${statusCounts.paid})", if (isDark) Color(0xFF34D399) else Color(0xFF059669)))
            add(Triple("Received", "Received (${statusCounts.received})", if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)))
            if (statusCounts.cancelled > 0) {
                add(Triple("Cancelled", "Cancelled (${statusCounts.cancelled})", if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)))
            }
        }
    }

    val calmInactiveBg = MaterialTheme.colorScheme.surfaceContainer
    val calmInactiveBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.55f else 0.70f)
    val calmInactiveFg = MaterialTheme.colorScheme.onSurfaceVariant
    val calmInactiveIconTint = MaterialTheme.colorScheme.onSurfaceVariant

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        // 1. Sort Cycle Pill (calm when at default SERIAL_DESC, highlighted with Secondary when changed)
        item(key = "records_sort_cycle_pill") {
            val isSortActive = sortOrder != RecordsSortOrder.SERIAL_DESC
            val sortBg = if (isSortActive) MaterialTheme.colorScheme.secondaryContainer else calmInactiveBg
            val sortBorder = if (isSortActive) MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f) else calmInactiveBorder
            val sortFg = if (isSortActive) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveFg
            val sortIconTint = if (isSortActive) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveIconTint
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = sortBg,
                border = BorderStroke(if (isSortActive) 1.dp else 0.75.dp, sortBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onCycleSort()
                    }
                    .testTag("records_sort_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Sort records",
                        tint = sortIconTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = sortOrder.label,
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(if (isSortActive) FontWeight.Bold else FontWeight.Medium, visLevel),
                        color = sortFg,
                        maxLines = 1
                    )
                }
            }
        }

        // 2. View Density Toggle Pill
        item(key = "records_density_toggle_pill") {
            val pillBg = if (isCompactView) MaterialTheme.colorScheme.secondaryContainer else calmInactiveBg
            val pillFg = if (isCompactView) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveFg
            val pillIconTint = if (isCompactView) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveIconTint
            val pillBorder = if (isCompactView) MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f) else calmInactiveBorder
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
                    .testTag("records_density_toggle_pill")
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

        // 2b. Optional Village Filter Dropdown Pill
        if (availableVillages.isNotEmpty() && onSelectVillage != null) {
            item(key = "records_village_filter_pill") {
                var villageMenuExpanded by remember { mutableStateOf(false) }
                val isVillageActive = !selectedVillage.isNullOrBlank()
                val pillBg = if (isVillageActive) MaterialTheme.colorScheme.secondaryContainer else calmInactiveBg
                val pillFg = if (isVillageActive) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveFg
                val pillIconTint = if (isVillageActive) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveIconTint
                val pillBorder = if (isVillageActive) MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f) else calmInactiveBorder
                val villageLabel = if (isVillageActive) "Village: $selectedVillage" else "Village: All"
                var villageAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                val villageRecoil = rememberMorphTriggerRecoilController()
                Box {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = pillBg,
                        border = BorderStroke(if (isVillageActive) 1.dp else 0.75.dp, pillBorder),
                        modifier = Modifier
                            .onGloballyPositioned { villageAnchorBounds = it.boundsInWindow() }
                            .morphMenuTriggerRecoil(controller = villageRecoil)
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                villageMenuExpanded = true
                            }
                            .testTag("records_ledger_village_filter_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Filter by village",
                                tint = pillIconTint,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = villageLabel,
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
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    MorphPopupMenu(
                        expanded = villageMenuExpanded,
                        anchorBounds = villageAnchorBounds,
                        onDismissRequest = { villageMenuExpanded = false },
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
                                villageMenuExpanded = false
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
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    villageMenuExpanded = false
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    onSelectVillage(village)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. Status Filter Chips with Live Counts
        items(chips, key = { it.first }) { (key, label, chipColor) ->
            val isSelected = activeStatusChip == key
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) chipColor else calmInactiveBg,
                animationSpec = tween(140),
                label = "records_status_bg_$key"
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
                        onSelectStatusChip(key)
                    }
                    .testTag("records_status_chip_${key.lowercase().replace(" ", "_")}")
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
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CompactFarmerRecordRow(
    record: CropRecord,
    searchQuery: String,
    isSelected: Boolean,
    inSelectionMode: Boolean,
    onToggleSelect: () -> Unit,
    onOpenDetail: () -> Unit,
    backdrop: Backdrop? = null,
    paletteColor: Color = MaterialTheme.colorScheme.primary
) {
    val haptics = rememberHaptics()
    val visLevel = LocalFontVisibilityLevel.current
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val rowShape = appSmallShape()
    val statusColor = remember(record.isCancelled, record.paymentStatus, record.isReceived, record.amountPaid, isDark) {
        recordStatusColor(record, isDark)
    }
    val totalAmount = remember(record) {
        record.calculateTotalAmountMultiVariety()
    }
    val isCancelled = record.isCancelled || record.paymentStatus.equals("Cancelled", ignoreCase = true)
    val remBalance = remember(totalAmount, record.amountPaid, isCancelled) {
        if (isCancelled) 0.0 else record.calculateRemainingBalance()
    }
    val initial = remember(record.farmerName) {
        record.farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    }
    val village = remember(record.farmerAddress) {
        record.farmerAddress.trim().split(",").firstOrNull()?.trim().orEmpty()
    }
    val formattedTotal = remember(totalAmount) { AppFormatter.formatMoneyWhole(totalAmount) }
    val formattedDue = remember(remBalance) { AppFormatter.formatMoneyWhole(remBalance) }
    val avatarBrush = remember(isSelected, paletteColor, isDark) {
        if (isSelected) {
            Brush.linearGradient(listOf(paletteColor, paletteColor.copy(alpha = 0.85f)))
        } else {
            Brush.linearGradient(
                listOf(
                    paletteColor.copy(alpha = if (isDark) 0.30f else 0.18f),
                    paletteColor.copy(alpha = if (isDark) 0.16f else 0.10f)
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = rowShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = if (isSelected) paletteColor else null,
                activeBorderWidthDp = 1.75f
            )
            .clip(rowShape)
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                        onToggleSelect()
                    } else {
                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                        onOpenDetail()
                    }
                },
                onLongClick = {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    onToggleSelect()
                }
            )
            .testTag("farmer_record_card_${record.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Initial Avatar / Selection Check
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(avatarBrush)
                    .border(
                        1.dp,
                        paletteColor.copy(alpha = if (isSelected) 0.9f else 0.32f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    ThemedIcon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = initial,
                        color = if (isDark) Color.White else paletteColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Two-line identity & village
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HighlightedText(
                        text = record.farmerName.ifBlank { "Farmer" },
                        query = searchQuery,
                        fontSize = 13.5.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, visLevel),
                        color = when {
                            visLevel == FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color.White else Color.Black
                            isDark -> Color.White
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        isDark = isDark,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (record.serialNumber.isNotBlank()) {
                        Text(
                            text = "#${record.serialNumber}",
                            fontSize = 10.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, visLevel),
                            color = MaterialTheme.colorScheme.tertiary,
                            maxLines = 1
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.5.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = village.ifBlank { recordStatusKey(record) },
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.Normal, visLevel),
                        color = when (visLevel) {
                            FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right Total & Red Due pill
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = formattedTotal,
                    fontSize = 13.sp,
                    fontWeight = boostTextWeight(FontWeight.ExtraBold, visLevel),
                    color = when {
                        visLevel == FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color.White else Color.Black
                        isDark -> Color.White
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1
                )
                if (remBalance > 0.01) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFFEF4444).copy(alpha = if (isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = "Due $formattedDue",
                            fontSize = 9.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, visLevel),
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                } else if (record.isCancelled) {
                    Text(
                        text = "Cancelled",
                        fontSize = 10.sp,
                        fontWeight = boostTextWeight(FontWeight.SemiBold, visLevel),
                        color = statusColor,
                        maxLines = 1
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFF10B981).copy(alpha = if (isDark) 0.20f else 0.12f),
                        modifier = Modifier.liquidMetalSheen(
                            enabled = true,
                            baseTint = Color(0xFF10B981),
                            intensity = 0.62f
                        )
                    ) {
                        Text(
                            text = "Settled",
                            fontSize = 9.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, visLevel),
                            color = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuickPayRecordDialog(
    record: CropRecord,
    onDismiss: () -> Unit,
    onConfirmPayment: (addedAmount: Double, paymentModeNote: String, paymentDate: String) -> Unit
) {
    val totalAmount = record.calculateTotalAmountMultiVariety()
    val alreadyPaid = record.amountPaid
    val remainingDue = record.calculateRemainingBalance().coerceAtLeast(0.0)
    val isDark = isAppInDarkMode()
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var amountInput by remember(record.id) {
        mutableStateOf(
            if (remainingDue > 0.0) {
                if (remainingDue % 1.0 == 0.0) remainingDue.toLong().toString() else String.format(Locale.US, "%.2f", remainingDue)
            } else ""
        )
    }
    var paymentModeInput by remember(record.id) { mutableStateOf("Cash") }
    var selectedDateMillis by remember(record.id) { mutableStateOf(System.currentTimeMillis()) }
    var amountFieldFocused by remember(record.id) { mutableStateOf(false) }

    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0

    val addQuickAmount: (Double) -> Unit = { delta ->
        val base = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
        val next = (base + delta).let { if (remainingDue > 0.0) it.coerceAtMost(remainingDue) else it }
        amountInput = if (next % 1.0 == 0.0) {
            next.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", next)
        }
    }

    val quickChips = remember(remainingDue) {
        listOf(
            "+₹500" to 500.0,
            "+₹1,000" to 1_000.0,
            "+₹5,000" to 5_000.0
        )
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Record Payment",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${record.farmerName.ifBlank { "Farmer" }}${if (record.serialNumber.isNotBlank()) " · #${record.serialNumber}" else ""}",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary strip
                Surface(
                    shape = appSmallShape(),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.5f else 0.7f),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("Total", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(totalAmount),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = tnumStyle
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Already Paid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(alreadyPaid),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                style = tnumStyle
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Remaining Due", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(remainingDue),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                style = tnumStyle
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) amountInput = cleaned
                    },
                    label = { Text("Amount Received (₹)") },
                    singleLine = true,
                    textStyle = tnumStyle,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassTextMagnifier()
                        .onFocusChanged { amountFieldFocused = it.isFocused }
                        .borderBeam(
                            active = amountFieldFocused,
                            cornerRadius = 16.dp,
                            colors = rememberAccentBeamColors(MaterialTheme.colorScheme.primary),
                            strokeWidth = 1.6.dp
                        )
                        .testTag("quick_pay_amount_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickChips.forEach { (label, deltaAmount) ->
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = emerald.copy(alpha = if (isDark) 0.16f else 0.10f),
                            border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { addQuickAmount(deltaAmount) }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                style = tnumStyle,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                    if (remainingDue > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = emerald,
                            border = BorderStroke(0.75.dp, emerald),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    amountInput = if (remainingDue % 1.0 == 0.0) {
                                        remainingDue.toLong().toString()
                                    } else {
                                        String.format(Locale.US, "%.2f", remainingDue)
                                    }
                                }
                        ) {
                            Text(
                                text = "Full Due (${AppFormatter.formatMoneyWhole(remainingDue)})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                style = tnumStyle,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                QuickPayDatePickerSection(
                    selectedDateMillis = selectedDateMillis,
                    onDateSelectedMillis = { selectedDateMillis = it },
                    accentColor = emerald,
                    isDark = isDark,
                    testTagPrefix = "quick_pay"
                )

                PaymentModeInputSection(
                    paymentModeInput = paymentModeInput,
                    onPaymentModeChange = { paymentModeInput = it },
                    accentColor = emerald,
                    isDark = isDark,
                    fieldTestTag = "quick_pay_mode_input"
                )

                if (isValid) {
                    val newPaid = (alreadyPaid + parsedAmount).coerceAtMost(totalAmount)
                    val newDue = (totalAmount - newPaid).coerceAtLeast(0.0)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Text(
                        text = if (newDue <= 0.01) {
                            "This payment will mark the booking Fully Paid."
                        } else {
                            "Remaining due after payment: ${AppFormatter.formatMoneyWhole(newDue)}"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (newDue <= 0.01) emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = tnumStyle
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalModeNote = paymentModeInput.trim().ifBlank { "Cash" }
                    onConfirmPayment(parsedAmount, finalModeNote, formatDateMillisDdMmYyyy(selectedDateMillis))
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("quick_pay_save_button")
            ) {
                Text("Record Payment", fontWeight = FontWeight.Bold)
            }
        }
    )
}

private val QUICK_PAYMENT_MODE_SHORTCUTS = listOf("Cash", "mPay", "GPay", "Bank", "Cheque")

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PaymentModeInputSection(
    paymentModeInput: String,
    onPaymentModeChange: (String) -> Unit,
    accentColor: Color,
    isDark: Boolean,
    fieldTestTag: String
) {
    val haptics = rememberHaptics()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Payment Mode / Method",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = paymentModeInput,
            onValueChange = onPaymentModeChange,
            label = { Text("Payment Mode / Note") },
            placeholder = { Text("e.g. mPay, GPay, Bank, Cash...") },
            singleLine = true,
            shape = appInputShape(),
            trailingIcon = {
                if (paymentModeInput.isNotEmpty()) {
                    IconButton(onClick = { onPaymentModeChange("") }) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear payment mode",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .glassTextMagnifier()
                .testTag(fieldTestTag)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            QUICK_PAYMENT_MODE_SHORTCUTS.forEach { chipLabel ->
                val isSelected = paymentModeInput.trim().equals(chipLabel, ignoreCase = true)
                val bgColor = if (isSelected) {
                    accentColor.copy(alpha = if (isDark) 0.28f else 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.45f else 0.65f)
                }
                val borderColor = if (isSelected) {
                    accentColor
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                }
                val textColor = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = bgColor,
                    border = BorderStroke(if (isSelected) 1.2.dp else 0.75.dp, borderColor),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            onPaymentModeChange(chipLabel)
                        }
                        .testTag("${fieldTestTag}_chip_${chipLabel.lowercase(Locale.ROOT)}")
                ) {
                    Text(
                        text = chipLabel,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun FloatingMultiSelectBar(
    selectedRecords: List<CropRecord>,
    totalVisibleCount: Int,
    onSelectAllOrClear: () -> Unit,
    onMarkPaidSelected: () -> Unit,
    onMarkReceivedSelected: () -> Unit = {},
    onExportPdfSelected: () -> Unit,
    onShareSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onExitSelection: () -> Unit,
    backdrop: Backdrop?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val allSelected = selectedRecords.size >= totalVisibleCount && totalVisibleCount > 0
    val selectedTotal = remember(selectedRecords) {
        selectedRecords.sumOf { it.calculateTotalAmountMultiVariety() }
    }
    val selectedDue = remember(selectedRecords) {
        selectedRecords.sumOf {
            if (it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
            else it.calculateRemainingBalance()
        }
    }
    val barShape = RoundedCornerShape(22.dp)
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val red = if (isDark || isAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = barShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = accentColor.copy(alpha = 0.45f),
                activeBorderWidthDp = 1f,
                area = LiquidGlassArea.NAV_AND_HEADER
            )
            .testTag("records_multi_select_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onExitSelection,
                    modifier = Modifier.testTag("multi_select_close_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit selection",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${selectedRecords.size} selected · ${AppFormatter.formatMoneyWhole(selectedTotal)}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = tnumStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Due ${AppFormatter.formatMoneyWhole(selectedDue)}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedDue > 0.01) red else emerald,
                        style = tnumStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = onSelectAllOrClear,
                    modifier = Modifier.testTag("multi_select_all_toggle")
                ) {
                    Text(
                        text = if (allSelected) "Deselect" else "Select All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                IconButton(
                    onClick = onShareSelected,
                    modifier = Modifier.testTag("multi_select_share_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share selected summary",
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            val canMarkReceived = remember(selectedRecords) {
                selectedRecords.any {
                    val isCanc = it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)
                    !isCanc && !it.isReceived
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onMarkPaidSelected,
                    enabled = selectedDue > 0.01,
                    shape = RoundedCornerShape(percent = 50),
                    color = emerald.copy(alpha = if (selectedDue > 0.01) 0.16f else 0.07f),
                    border = BorderStroke(0.75.dp, emerald.copy(alpha = if (selectedDue > 0.01) 0.45f else 0.2f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("multi_select_mark_paid_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Mark selected paid",
                            tint = if (selectedDue > 0.01) emerald else emerald.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Mark Paid",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedDue > 0.01) emerald else emerald.copy(alpha = 0.5f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = onMarkReceivedSelected,
                    enabled = canMarkReceived,
                    shape = RoundedCornerShape(percent = 50),
                    color = emerald.copy(alpha = if (canMarkReceived) 0.18f else 0.07f),
                    border = BorderStroke(0.75.dp, emerald.copy(alpha = if (canMarkReceived) 0.50f else 0.2f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("multi_select_mark_received_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = "Mark selected received",
                            tint = if (canMarkReceived) emerald else emerald.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Received",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canMarkReceived) emerald else emerald.copy(alpha = 0.5f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = onExportPdfSelected,
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("multi_select_export_pdf_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Export selected PDF",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Export PDF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = onDeleteSelected,
                    shape = RoundedCornerShape(percent = 50),
                    color = red.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, red.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("multi_select_delete_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete selected",
                            tint = red,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Delete",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = red,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
