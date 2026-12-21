package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GlobalSearchResult
import com.example.data.MessageTemplateRepository
import com.example.data.parseVarietyLines
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.util.WhatsAppHelper
import com.kyant.backdrop.Backdrop
import org.json.JSONArray
import java.util.Calendar
import java.util.Locale

internal val SPOTLIGHT_AUTO_SERIALS = setOf("LP-1001", "IMP-2042", "RS-3088", "SV-4012", "PR-5005")

enum class SpotlightCategoryFilter(val label: String, val shortLabel: String) {
    ALL("All", "All"),
    LOCAL("Local Plants", "Local"),
    IMPORTED("Imported", "Imported"),
    ROOTSTOCKS("Rootstocks", "Rootstocks"),
    SITE_VISIT("Site Visit", "Site Visit"),
    PRUNING("Pruning", "Pruning"),
    GARDEN("Garden Planning", "Garden")
}

enum class SpotlightStatusFilter(val label: String) {
    ALL("All Status"),
    PENDING("Pending Dues"),
    ADVANCE("Advance Paid"),
    PAID("Fully Paid"),
    TRELLIS_DONE("Trellis Comp.")
}

enum class SpotlightSortOrder(val label: String) {
    NEWEST("Newest"),
    HIGHEST_TOTAL("Highest ₹"),
    HIGHEST_DUE("Highest Due"),
    NAME_AZ("Name A–Z");

    fun next(): SpotlightSortOrder {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

enum class SpotlightShortcut(val title: String, val subtitle: String) {
    PENDING_DUES("Pending Dues", "Unpaid & partial"),
    TRELLIS_COMPLETED("Trellis Comp.", "Completed sites"),
    TODAY_BOOKINGS("Today's Bookings", "Added today"),
    HIGH_VALUE("High Value", "₹50,000+ orders")
}

data class SpotlightSummary(
    val count: Int,
    val totalPlants: Int,
    val totalAmount: Double,
    val totalPending: Double
)

data class SpotlightDiscoveryData(
    val topVillages: List<String>,
    val topVarieties: List<String>
)

object SearchHistoryStore {
    private const val PREFS_NAME = "global_search_history"
    private const val KEY_QUERIES = "recent_queries_json"
    private const val MAX_ITEMS = 6

    fun load(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_QUERIES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }.take(MAX_ITEMS)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(context: Context, query: String): List<String> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return load(context)
        val updated = (listOf(trimmed) + load(context).filterNot { it.equals(trimmed, ignoreCase = true) })
            .take(MAX_ITEMS)
        save(context, updated)
        return updated
    }

    fun clear(context: Context): List<String> {
        save(context, emptyList())
        return emptyList()
    }

    private fun save(context: Context, items: List<String>) {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_QUERIES, arr.toString())
            .apply()
    }
}

internal fun spotlightResultRemaining(item: GlobalSearchResult): Double = when (item) {
    is GlobalSearchResult.Crop -> maxOf(0.0, item.totalAmount - item.amountPaid)
    is GlobalSearchResult.Garden -> item.entry.remainingBalance.coerceAtLeast(0.0)
}

internal fun spotlightResultPlants(item: GlobalSearchResult): Int = when (item) {
    is GlobalSearchResult.Crop -> cropRecordPlantCount(item.record)
    is GlobalSearchResult.Garden -> gardenEntryPlantCount(item.entry)
}

internal fun spotlightResultVarietyLabel(item: GlobalSearchResult): String = when (item) {
    is GlobalSearchResult.Crop -> {
        val rec = item.record
        val lines = if (rec.varietyLinesJson.isNotBlank()) parseVarietyLines(rec.varietyLinesJson) else emptyList()
        if (lines.isNotEmpty()) {
            lines.mapNotNull { line ->
                val v = line.variety.trim().ifBlank { line.rootstock.trim() }
                if (v.isEmpty()) null else v
            }.distinct().take(2).joinToString(", ").let { base ->
                if (lines.size > 2) "$base +${lines.size - 2}" else base
            }
        } else {
            listOf(rec.plantVariety.trim(), rec.rootstock.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
        }
    }
    is GlobalSearchResult.Garden -> {
        val entry = item.entry
        val lines = if (entry.varietyLinesJson.isNotBlank()) parseVarietyLines(entry.varietyLinesJson) else emptyList()
        if (lines.isNotEmpty()) {
            lines.mapNotNull { line ->
                val v = line.variety.trim().ifBlank { line.rootstock.trim() }
                if (v.isEmpty()) null else v
            }.distinct().take(2).joinToString(", ").let { base ->
                if (lines.size > 2) "$base +${lines.size - 2}" else base
            }
        } else {
            listOf(entry.plantVariety.trim(), entry.rootStock.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
        }
    }
}

internal fun spotlightBucket(item: GlobalSearchResult): SpotlightCategoryFilter = when {
    item is GlobalSearchResult.Garden || item.serviceType.equals("Garden Planning", ignoreCase = true) ->
        SpotlightCategoryFilter.GARDEN
    item.serviceType.contains("Rootstock", ignoreCase = true) ->
        SpotlightCategoryFilter.ROOTSTOCKS
    item.serviceType.equals("Imported", ignoreCase = true) || item.serviceType.contains("Imported", ignoreCase = true) ->
        SpotlightCategoryFilter.IMPORTED
    item.serviceType.equals("Site Visit", ignoreCase = true) ->
        SpotlightCategoryFilter.SITE_VISIT
    item.serviceType.equals("Pruning", ignoreCase = true) ->
        SpotlightCategoryFilter.PRUNING
    else ->
        SpotlightCategoryFilter.LOCAL
}

internal fun spotlightCategoryColor(filter: SpotlightCategoryFilter): Color = when (filter) {
    SpotlightCategoryFilter.LOCAL -> Color(0xFF16A34A)
    SpotlightCategoryFilter.IMPORTED -> Color(0xFF2563EB)
    SpotlightCategoryFilter.ROOTSTOCKS -> Color(0xFF7C3AED)
    SpotlightCategoryFilter.SITE_VISIT -> Color(0xFFD97706)
    SpotlightCategoryFilter.PRUNING -> Color(0xFFE11D48)
    SpotlightCategoryFilter.GARDEN -> Color(0xFF0D9488)
    SpotlightCategoryFilter.ALL -> Color(0xFF64748B)
}

internal fun matchesSpotlightCategory(item: GlobalSearchResult, filter: SpotlightCategoryFilter): Boolean =
    filter == SpotlightCategoryFilter.ALL || spotlightBucket(item) == filter

internal fun matchesSpotlightStatus(item: GlobalSearchResult, filter: SpotlightStatusFilter): Boolean = when (filter) {
    SpotlightStatusFilter.ALL -> true
    SpotlightStatusFilter.PENDING -> !item.isPaymentCleared && spotlightResultRemaining(item) > 0.01
    SpotlightStatusFilter.ADVANCE -> !item.isPaymentCleared && item.amountPaid > 0.0
    SpotlightStatusFilter.PAID -> item.isPaymentCleared
    SpotlightStatusFilter.TRELLIS_DONE -> item is GlobalSearchResult.Garden && item.entry.trellisCompleted
}

internal fun isTimestampToday(timestamp: Long): Boolean {
    val startOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    return timestamp >= startOfToday
}

private fun normalizePhoneDigits(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length > 10 && digits.startsWith("91")) digits.removePrefix("91") else digits
}

internal fun matchesSpotlightQuery(item: GlobalSearchResult, rawQuery: String): Boolean {
    val q = rawQuery.trim()
    if (q.isEmpty()) return true
    val lower = q.lowercase(Locale.ROOT)
    val qNoHash = lower.removePrefix("#").replace(" ", "")
    val qPhone = normalizePhoneDigits(q)

    if (item.farmerName.contains(q, ignoreCase = true)) return true
    if (item.farmerAddress.contains(q, ignoreCase = true)) return true
    if (item.serviceType.contains(q, ignoreCase = true)) return true

    val serialClean = item.serialNumber.lowercase(Locale.ROOT).removePrefix("#").replace(" ", "")
    if (qNoHash.isNotEmpty() && serialClean.contains(qNoHash)) return true

    val phoneClean = item.contactNumber.filter { it.isDigit() }
    val phoneNoCountry = normalizePhoneDigits(item.contactNumber)
    if (qPhone.length >= 2 && (phoneClean.contains(qPhone) || phoneNoCountry.contains(qPhone))) return true
    if (item.contactNumber.contains(q, ignoreCase = true)) return true

    return when (item) {
        is GlobalSearchResult.Crop -> {
            val rec = item.record
            rec.plantVariety.contains(q, ignoreCase = true) ||
                rec.rootstock.contains(q, ignoreCase = true) ||
                rec.notes.contains(q, ignoreCase = true) ||
                (rec.varietyLinesJson.isNotBlank() && rec.varietyLinesJson.lowercase(Locale.ROOT).contains(lower))
        }
        is GlobalSearchResult.Garden -> {
            val entry = item.entry
            entry.plantVariety.contains(q, ignoreCase = true) ||
                entry.rootStock.contains(q, ignoreCase = true) ||
                entry.notes.contains(q, ignoreCase = true) ||
                (entry.varietyLinesJson.isNotBlank() && entry.varietyLinesJson.lowercase(Locale.ROOT).contains(lower))
        }
    }
}

internal fun sortSpotlightResults(
    items: List<GlobalSearchResult>,
    order: SpotlightSortOrder
): List<GlobalSearchResult> = when (order) {
    SpotlightSortOrder.NEWEST -> items.sortedByDescending { it.timestamp }
    SpotlightSortOrder.HIGHEST_TOTAL -> items.sortedByDescending { it.totalAmount }
    SpotlightSortOrder.HIGHEST_DUE -> items.sortedByDescending { spotlightResultRemaining(it) }
    SpotlightSortOrder.NAME_AZ -> items.sortedBy { it.farmerName.lowercase(Locale.ROOT) }
}

internal fun computeSpotlightSummary(items: List<GlobalSearchResult>): SpotlightSummary {
    var totalPlants = 0
    var totalAmount = 0.0
    var totalPending = 0.0
    for (item in items) {
        totalPlants += spotlightResultPlants(item)
        totalAmount += item.totalAmount
        totalPending += spotlightResultRemaining(item)
    }
    return SpotlightSummary(
        count = items.size,
        totalPlants = totalPlants,
        totalAmount = totalAmount,
        totalPending = totalPending
    )
}

internal fun computeSpotlightDiscovery(items: List<GlobalSearchResult>): SpotlightDiscoveryData {
    val villageCounts = HashMap<String, Int>()
    val varietyCounts = HashMap<String, Int>()

    for (item in items) {
        val rawAddr = item.farmerAddress.trim()
        if (rawAddr.length >= 3) {
            val token = rawAddr.split(",").firstOrNull()?.trim().orEmpty()
            if (token.length >= 3) {
                villageCounts[token] = (villageCounts[token] ?: 0) + 1
            }
        }

        val varieties = when (item) {
            is GlobalSearchResult.Crop -> {
                val lines = if (item.record.varietyLinesJson.isNotBlank()) parseVarietyLines(item.record.varietyLinesJson) else emptyList()
                if (lines.isNotEmpty()) lines.map { it.variety.trim().ifBlank { it.rootstock.trim() } }
                else listOf(item.record.plantVariety.trim(), item.record.rootstock.trim())
            }
            is GlobalSearchResult.Garden -> {
                val lines = if (item.entry.varietyLinesJson.isNotBlank()) parseVarietyLines(item.entry.varietyLinesJson) else emptyList()
                if (lines.isNotEmpty()) lines.map { it.variety.trim().ifBlank { it.rootstock.trim() } }
                else listOf(item.entry.plantVariety.trim(), item.entry.rootStock.trim())
            }
        }
        varieties.filter { it.length >= 2 }.distinct().forEach { v ->
            varietyCounts[v] = (varietyCounts[v] ?: 0) + 1
        }
    }

    return SpotlightDiscoveryData(
        topVillages = villageCounts.entries.sortedByDescending { it.value }.take(6).map { it.key },
        topVarieties = varietyCounts.entries.sortedByDescending { it.value }.take(6).map { it.key }
    )
}

internal fun highlightSearchMatch(
    text: String,
    query: String,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString {
    val trimmed = query.trim().removePrefix("#")
    if (trimmed.isEmpty() || text.isEmpty()) return AnnotatedString(text)
    val lowerText = text.lowercase(Locale.ROOT)
    val lowerQuery = trimmed.lowercase(Locale.ROOT)
    val startIdx = lowerText.indexOf(lowerQuery)
    if (startIdx < 0) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        var idx = startIdx
        while (idx >= 0) {
            val end = (idx + lowerQuery.length).coerceAtMost(text.length)
            addStyle(
                style = SpanStyle(
                    background = highlightBg,
                    color = highlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = idx,
                end = end
            )
            idx = lowerText.indexOf(lowerQuery, startIndex = end)
        }
    }
}

/**
 * 3-mode card surface helper honoring RECORDS_AND_CARDS Liquid Glass, Material 3 Soft Blur, and Pure Flat.
 */
@Composable
internal fun Modifier.spotlightCardSurface(
    backdrop: Backdrop?,
    shape: Shape = appCardShape(),
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier {
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
    val cornerShape = shape as? CornerBasedShape ?: appCardShape()

    return when {
        isLiquidGlass && backdrop != null && isGlassSupported() -> {
            this
                .clip(cornerShape)
                .liquidGlassNav(
                    shape = cornerShape,
                    backdrop = backdrop,
                    area = LiquidGlassArea.RECORDS_AND_CARDS
                )
                .glassEdge(cornerShape, LiquidGlassArea.RECORDS_AND_CARDS)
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
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.52f)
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
                            ambientColor = Color.Black.copy(alpha = 0.08f)
                        )
                    } else Modifier
                )
                .clip(cornerShape)
                .background(containerColor, cornerShape)
                .then(
                    if (DisplayPreferences.cardBorderEnabled) {
                        Modifier.border(0.75.dp, borderColor, cornerShape)
                    } else Modifier
                )
        }
    }
}

internal fun sendSpotlightWhatsApp(context: Context, item: GlobalSearchResult) {
    val due = spotlightResultRemaining(item)
    val message = if (due > 0.01) {
        MessageTemplateRepository.renderTemplate(
            templateId = "quick_payment_reminder",
            data = mapOf(
                "farmerName" to item.farmerName.ifBlank { "Valued Customer" },
                "serialNumber" to item.serialNumber,
                "serviceType" to item.serviceType,
                "amountDue" to AppFormatter.formatMoney(due)
            )
        )
    } else {
        "Hello ${item.farmerName.ifBlank { "Sir/Madam" }}, regarding your booking #${item.serialNumber.removePrefix("#")} (${item.serviceType}) with BaagBaan Boi."
    }
    WhatsAppHelper.openWhatsAppChat(
        context = context,
        rawPhone = item.contactNumber,
        messageText = message,
        onInvalidNumber = {
            Toast.makeText(context, "No valid phone number for ${item.farmerName}", Toast.LENGTH_SHORT).show()
        }
    )
}
