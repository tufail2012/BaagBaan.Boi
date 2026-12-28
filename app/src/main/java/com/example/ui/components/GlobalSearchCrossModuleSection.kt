package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FarmerContact
import com.example.data.InventoryItem
import com.example.data.PayFlowParty
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.data.Worker
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.example.ui.components.backdrop.Backdrop
import java.util.Locale
import kotlin.math.abs

/**
 * Top-level module filter pills for Universal Everything-Search.
 */
enum class SpotlightModuleFilter(val label: String, val accent: Color) {
    ALL("All", Color(0xFF64748B)),
    BOOKINGS("Bookings", Color(0xFF16A34A)),
    GARDEN("Garden", Color(0xFF0D9488)),
    PAYFLOW("PayFlow", Color(0xFF6366F1)),
    CONTACTS("Contacts", Color(0xFF2563EB)),
    INVENTORY("Inventory", Color(0xFFF59E0B)),
    WORKERS("Workers", Color(0xFFEC4899))
}

/**
 * Pure aggregated PayFlow balance for a single party.
 * Strictly excludes `type == "PAID"` from GAVE/GOT Udhaar balance math.
 */
data class PayFlowComputedParty(
    val party: PayFlowParty,
    val totalGave: Double,
    val totalGot: Double,
    val totalPaidOut: Double,
    val netBalance: Double,
    val txCount: Int
)

/**
 * Pure aggregated PayFlow cash & recoverable Udhaar snapshot shared across
 * Dashboard, Payment Reminders, and Global Search.
 */
data class PayFlowUdhaarSnapshot(
    val computedParties: List<PayFlowComputedParty>,
    val recoverableUdhaarTotal: Double,
    val totalNormalPaidOut: Double,
    val pendingUdhaarPartyCount: Int
)

fun computePayFlowUdhaarSnapshot(
    parties: List<PayFlowParty>,
    transactions: List<PayFlowTransaction>
): PayFlowUdhaarSnapshot {
    val txByParty = transactions.groupBy { it.partyId }
    var totalNormalPaidOut = 0.0
    val computed = parties.map { party ->
        val partyTxs = txByParty[party.id].orEmpty()
        var gave = 0.0
        var got = 0.0
        var paidOut = 0.0
        partyTxs.forEach { tx ->
            val t = tx.type.trim().uppercase(Locale.ROOT)
            when (t) {
                "PAID" -> {
                    paidOut += tx.amount
                    totalNormalPaidOut += tx.amount
                }
                PayFlowTxType.GOT -> got += tx.amount
                PayFlowTxType.GAVE -> gave += tx.amount
                else -> gave += tx.amount
            }
        }
        PayFlowComputedParty(
            party = party,
            totalGave = gave,
            totalGot = got,
            totalPaidOut = paidOut,
            netBalance = gave - got,
            txCount = partyTxs.size
        )
    }
    // Include orphan PAID transactions whose partyId might not be in parties list
    val knownPartyIds = parties.mapTo(HashSet()) { it.id }
    transactions.forEach { tx ->
        if (tx.partyId !in knownPartyIds && tx.type.trim().equals("PAID", ignoreCase = true)) {
            totalNormalPaidOut += tx.amount
        }
    }
    val recoverableParties = computed.filter { it.netBalance > 0.01 }
    return PayFlowUdhaarSnapshot(
        computedParties = computed,
        recoverableUdhaarTotal = recoverableParties.sumOf { it.netBalance },
        totalNormalPaidOut = totalNormalPaidOut,
        pendingUdhaarPartyCount = recoverableParties.size
    )
}

internal fun filterContactsForSearch(contacts: List<FarmerContact>, rawQuery: String): List<FarmerContact> {
    val q = normalizeSearchText(rawQuery)
    if (q.isEmpty()) return contacts
    val qDigits = q.filter { it.isDigit() }
    return contacts.filter { c ->
        c.name.lowercase(Locale.ROOT).contains(q) ||
            c.address.lowercase(Locale.ROOT).contains(q) ||
            c.notes.lowercase(Locale.ROOT).contains(q) ||
            c.category.lowercase(Locale.ROOT).contains(q) ||
            (qDigits.isNotEmpty() && c.phone.filter { it.isDigit() }.contains(qDigits)) ||
            c.phone.lowercase(Locale.ROOT).contains(q)
    }
}

internal fun filterPayFlowForSearch(
    parties: List<PayFlowComputedParty>,
    rawQuery: String
): List<PayFlowComputedParty> {
    val q = normalizeSearchText(rawQuery)
    if (q.isEmpty()) return parties.sortedByDescending { it.netBalance }
    val qDigits = q.filter { it.isDigit() }
    return parties.filter { cp ->
        cp.party.name.lowercase(Locale.ROOT).contains(q) ||
            cp.party.notes.lowercase(Locale.ROOT).contains(q) ||
            cp.party.address.lowercase(Locale.ROOT).contains(q) ||
            cp.party.category.lowercase(Locale.ROOT).contains(q) ||
            (qDigits.isNotEmpty() && cp.party.phone.filter { it.isDigit() }.contains(qDigits)) ||
            cp.party.phone.lowercase(Locale.ROOT).contains(q)
    }.sortedByDescending { it.netBalance }
}

internal fun filterInventoryForSearch(items: List<InventoryItem>, rawQuery: String): List<InventoryItem> {
    val q = normalizeSearchText(rawQuery)
    if (q.isEmpty()) return items
    return items.filter { item ->
        item.itemName.lowercase(Locale.ROOT).contains(q) ||
            item.variety.lowercase(Locale.ROOT).contains(q) ||
            item.category.lowercase(Locale.ROOT).contains(q) ||
            item.sku.lowercase(Locale.ROOT).contains(q) ||
            item.supplierName.lowercase(Locale.ROOT).contains(q)
    }
}

internal fun filterWorkersForSearch(workers: List<Worker>, rawQuery: String): List<Worker> {
    val q = normalizeSearchText(rawQuery)
    if (q.isEmpty()) return workers
    val qDigits = q.filter { it.isDigit() }
    return workers.filter { w ->
        w.name.lowercase(Locale.ROOT).contains(q) ||
            (qDigits.isNotEmpty() && w.phoneNumber.filter { it.isDigit() }.contains(qDigits)) ||
            w.phoneNumber.lowercase(Locale.ROOT).contains(q)
    }
}

@Composable
internal fun SpotlightSectionHeader(
    title: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(Locale.ROOT),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.9.sp,
            color = accent
        )
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = accent.copy(alpha = 0.14f)
        ) {
            Text(
                text = "$count",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
internal fun SpotlightContactResultCard(
    contact: FarmerContact,
    searchQuery: String,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val badgeColor = Color(0xFF2563EB)
    val highlightBg = accentColor.copy(alpha = if (isDark || isAmoled) 0.34f else 0.20f)
    val highlightFg = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .spotlightCardSurface(backdrop = backdrop, shape = cardShape, isDark = isDark, isAmoled = isAmoled)
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("spotlight_contact_card_${contact.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CrossModuleIconBadge(Icons.Rounded.Contacts, badgeColor)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = highlightSearchMatch(contact.name.ifBlank { "Unnamed Contact" }, searchQuery, highlightBg, highlightFg),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = listOf(contact.category, contact.address, contact.phone)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = highlightSearchMatch(subtitle, searchQuery, highlightBg, highlightFg),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (contact.notes.isNotBlank()) {
                    Text(
                        text = highlightSearchMatch(contact.notes, searchQuery, highlightBg, highlightFg),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (contact.phone.isNotBlank()) {
                IconButton(onClick = onCall) {
                    ThemedIcon(Icons.Rounded.Call, contentDescription = "Call contact", tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onWhatsApp) {
                    ThemedIcon(Icons.Rounded.Chat, contentDescription = "WhatsApp contact", tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                }
            } else {
                ThemedIcon(Icons.Rounded.ChevronRight, contentDescription = "Open contact", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun SpotlightPayFlowResultCard(
    item: PayFlowComputedParty,
    searchQuery: String,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val badgeColor = Color(0xFF6366F1)
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val rose = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)
    val highlightBg = accentColor.copy(alpha = if (isDark || isAmoled) 0.34f else 0.20f)
    val highlightFg = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface

    val (balanceLabel, balanceColor) = when {
        item.netBalance > 0.01 -> "Get ${AppFormatter.formatMoneyWhole(item.netBalance)}" to rose
        item.netBalance < -0.01 -> "Give ${AppFormatter.formatMoneyWhole(abs(item.netBalance))}" to emerald
        else -> "Settled" to emerald
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .spotlightCardSurface(backdrop = backdrop, shape = cardShape, isDark = isDark, isAmoled = isAmoled)
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("spotlight_payflow_card_${item.party.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CrossModuleIconBadge(Icons.Rounded.AccountBalanceWallet, badgeColor)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = highlightSearchMatch(item.party.name.ifBlank { "Party" }, searchQuery, highlightBg, highlightFg),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = balanceColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f),
                        border = BorderStroke(0.6.dp, balanceColor.copy(alpha = 0.40f))
                    ) {
                        Text(
                            text = balanceLabel,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = balanceColor,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                val meta = listOf(item.party.category, item.party.phone, item.party.notes)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                if (meta.isNotBlank()) {
                    Text(
                        text = highlightSearchMatch(meta, searchQuery, highlightBg, highlightFg),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (item.party.phone.isNotBlank()) {
                IconButton(onClick = onCall) {
                    ThemedIcon(Icons.Rounded.Call, contentDescription = "Call party", tint = emerald, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onWhatsApp) {
                    ThemedIcon(Icons.Rounded.Chat, contentDescription = "WhatsApp party", tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                }
            } else {
                ThemedIcon(Icons.Rounded.ChevronRight, contentDescription = "Open PayFlow party", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun SpotlightInventoryResultCard(
    item: InventoryItem,
    searchQuery: String,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val amber = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val rose = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)
    val highlightBg = accentColor.copy(alpha = if (isDark || isAmoled) 0.34f else 0.20f)
    val highlightFg = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface

    val stockColor = when {
        item.currentQuantity <= 0 -> rose
        item.currentQuantity <= item.lowStockThreshold -> amber
        else -> emerald
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .spotlightCardSurface(backdrop = backdrop, shape = cardShape, isDark = isDark, isAmoled = isAmoled)
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("spotlight_inventory_card_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CrossModuleIconBadge(Icons.Rounded.Inventory2, Color(0xFFF59E0B))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = highlightSearchMatch(item.itemName.ifBlank { item.variety }, searchQuery, highlightBg, highlightFg),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOf(item.variety, item.category, item.sku.takeIf { it.isNotBlank() }?.let { "SKU: $it" }.orEmpty(), item.supplierName)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                if (meta.isNotBlank()) {
                    Text(
                        text = highlightSearchMatch(meta, searchQuery, highlightBg, highlightFg),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = stockColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)
                ) {
                    Text(
                        text = "${AppFormatter.formatNumber(item.currentQuantity)} in stock",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = stockColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (item.unitPrice > 0.0) {
                    Text(
                        text = "${AppFormatter.formatMoneyWhole(item.unitPrice)}/unit",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SpotlightWorkerResultCard(
    worker: Worker,
    searchQuery: String,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onCall: () -> Unit,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val statusColor = if (worker.isActive) emerald else muted
    val highlightBg = accentColor.copy(alpha = if (isDark || isAmoled) 0.34f else 0.20f)
    val highlightFg = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .spotlightCardSurface(backdrop = backdrop, shape = cardShape, isDark = isDark, isAmoled = isAmoled)
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("spotlight_worker_card_${worker.workerId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CrossModuleIconBadge(Icons.Rounded.Engineering, Color(0xFFEC4899))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = highlightSearchMatch(worker.name.ifBlank { "Worker" }, searchQuery, highlightBg, highlightFg),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = statusColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)
                    ) {
                        Text(
                            text = if (worker.isActive) "Active" else "Inactive",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                val meta = buildString {
                    if (worker.dailyRate > 0.0) append("${AppFormatter.formatMoneyWhole(worker.dailyRate)}/day")
                    if (worker.phoneNumber.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(worker.phoneNumber)
                    }
                }
                if (meta.isNotBlank()) {
                    Text(
                        text = highlightSearchMatch(meta, searchQuery, highlightBg, highlightFg),
                        fontSize = 12.sp,
                        color = muted,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (worker.phoneNumber.isNotBlank()) {
                IconButton(onClick = onCall) {
                    ThemedIcon(Icons.Rounded.Call, contentDescription = "Call worker", tint = emerald, modifier = Modifier.size(18.dp))
                }
            } else {
                ThemedIcon(Icons.Rounded.ChevronRight, contentDescription = "Open worker", tint = muted)
            }
        }
    }
}

@Composable
private fun CrossModuleIconBadge(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(appSmallShape())
            .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
    }
}
