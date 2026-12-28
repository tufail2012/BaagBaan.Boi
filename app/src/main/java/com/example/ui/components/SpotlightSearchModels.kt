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
import com.example.ui.components.backdrop.Backdrop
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

private const val EXACT_MATCH_THRESHOLD = 900

private fun normalizePhoneDigits(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length > 10 && digits.startsWith("91")) digits.removePrefix("91") else digits
}

internal fun normalizeSearchText(raw: String): String =
    raw.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

internal fun normalizeSerialKey(raw: String): String =
    raw.trim().lowercase(Locale.ROOT).removePrefix("#").replace(Regex("[\\s\\-]+"), "")

internal fun extractSerialTrailingDigits(raw: String): String {
    val trimmed = raw.trim()
    var idx = trimmed.length - 1
    while (idx >= 0 && trimmed[idx].isDigit()) {
        idx--
    }
    return trimmed.substring(idx + 1)
}

internal fun parsedVarietySearchText(item: GlobalSearchResult): String = when (item) {
    is GlobalSearchResult.Crop -> {
        val rec = item.record
        val lines = if (rec.varietyLinesJson.isNotBlank()) parseVarietyLines(rec.varietyLinesJson) else emptyList()
        buildList {
            if (rec.plantVariety.isNotBlank()) add(rec.plantVariety)
            if (rec.rootstock.isNotBlank()) add(rec.rootstock)
            for (line in lines) {
                if (line.variety.isNotBlank()) add(line.variety)
                if (line.rootstock.isNotBlank()) add(line.rootstock)
            }
        }.distinct().joinToString(" ")
    }
    is GlobalSearchResult.Garden -> {
        val entry = item.entry
        val lines = if (entry.varietyLinesJson.isNotBlank()) parseVarietyLines(entry.varietyLinesJson) else emptyList()
        buildList {
            if (entry.plantVariety.isNotBlank()) add(entry.plantVariety)
            if (entry.rootStock.isNotBlank()) add(entry.rootStock)
            for (line in lines) {
                if (line.variety.isNotBlank()) add(line.variety)
                if (line.rootstock.isNotBlank()) add(line.rootstock)
            }
        }.distinct().joinToString(" ")
    }
}

internal fun computeSpotlightMatchScore(item: GlobalSearchResult, rawQuery: String): Int {
    if (rawQuery.isBlank()) return 1

    val q = normalizeSearchText(rawQuery)
    if (q.isEmpty()) return 1
    val qTokens = q.split(" ").filter { it.isNotBlank() }
    val qSerial = normalizeSerialKey(rawQuery)
    val qIsPureDigits = qSerial.isNotEmpty() && qSerial.all { it.isDigit() }
    val qPhone = normalizePhoneDigits(rawQuery)
    val rawTrimmed = rawQuery.trim()
    val qIsPhoneLike = qPhone.length >= 4 && rawTrimmed.all { it.isDigit() || it in setOf('+', '-', ' ', '(', ')') }

    val nameNorm = normalizeSearchText(item.farmerName)
    val addrNorm = normalizeSearchText(item.farmerAddress)
    val serialNorm = normalizeSerialKey(item.serialNumber)
    val serialDigits = extractSerialTrailingDigits(item.serialNumber)
    val phoneDigits = item.contactNumber.filter { it.isDigit() }
    val phoneNoCountry = normalizePhoneDigits(item.contactNumber)
    val varietyNorm = normalizeSearchText(parsedVarietySearchText(item))
    val serviceNorm = normalizeSearchText(item.serviceType)
    val notesNorm = normalizeSearchText(
        when (item) {
            is GlobalSearchResult.Crop -> item.record.notes
            is GlobalSearchResult.Garden -> item.entry.notes
        }
    )

    return when {
        // Tier 1 — Exact Serial Match
        serialNorm.isNotEmpty() && (serialNorm == qSerial || (qIsPureDigits && serialDigits == qSerial)) -> 1000
        // Tier 2 — Exact Full Name Match
        nameNorm.isNotEmpty() && nameNorm == q -> 950
        // Tier 3 — Exact Full Address Match
        addrNorm.isNotEmpty() && addrNorm == q -> 920
        // Tier 4 — Exact Phone Match
        qPhone.length >= 10 && (phoneNoCountry == qPhone || phoneDigits == qPhone) -> 900
        // Tier 5 — Serial Starts With
        serialNorm.isNotEmpty() && qSerial.isNotEmpty() && serialNorm.startsWith(qSerial) -> 850
        // Tier 6 — Full Name Starts With
        nameNorm.startsWith(q) -> 800
        // Tier 7 — Address Starts With
        addrNorm.startsWith(q) -> 750
        // Tier 8 — Full Name Contains Full Phrase
        nameNorm.contains(q) -> 700
        // Tier 9 — Address Contains Full Phrase
        addrNorm.contains(q) -> 650
        // Tier 10 — All Typed Words Match Inside Name
        qTokens.size > 1 && qTokens.all { nameNorm.contains(it) } -> 600
        // Tier 11 — All Typed Words Match Inside Address
        qTokens.size > 1 && qTokens.all { addrNorm.contains(it) } -> 550
        // Tier 12 — Phone Substring Match (phone-like queries only so short serials never collide with phone numbers)
        qIsPhoneLike && (phoneNoCountry.contains(qPhone) || phoneDigits.contains(qPhone)) -> 500
        // Tier 13 — Serial Contains
        serialNorm.isNotEmpty() && qSerial.length >= 2 && serialNorm.contains(qSerial) -> 480
        // Tier 14 — Parsed Variety / Rootstock Match
        varietyNorm.contains(q) || (qTokens.size > 1 && qTokens.all { varietyNorm.contains(it) }) -> 450
        // Tier 15 — Combined Cross-Field Multi-Word AND Match
        qTokens.size > 1 && run {
            val combinedText = "$nameNorm $addrNorm $serialNorm $varietyNorm $serviceNorm"
            qTokens.all { combinedText.contains(it) }
        } -> 400
        // Tier 16 — Service Type or Notes Match
        serviceNorm.contains(q) || notesNorm.contains(q) -> 300
        else -> 0
    }
}

internal fun filterAndRankSpotlightResults(
    items: List<GlobalSearchResult>,
    rawQuery: String,
    order: SpotlightSortOrder
): List<GlobalSearchResult> {
    if (rawQuery.isBlank()) return sortSpotlightResults(items, order)

    val scored = buildList {
        for (item in items) {
            val score = computeSpotlightMatchScore(item, rawQuery)
            if (score > 0) add(item to score)
        }
    }
    if (scored.isEmpty()) return emptyList()

    val hasExactMatch = scored.any { it.second >= EXACT_MATCH_THRESHOLD }
    val kept = if (hasExactMatch) {
        scored.filter { it.second >= EXACT_MATCH_THRESHOLD }
    } else {
        scored
    }

    val comparator = when (order) {
        SpotlightSortOrder.NEWEST ->
            compareByDescending<Pair<GlobalSearchResult, Int>> { it.second }
                .thenByDescending { it.first.timestamp }
        SpotlightSortOrder.HIGHEST_TOTAL ->
            compareByDescending<Pair<GlobalSearchResult, Int>> { it.second }
                .thenByDescending { it.first.totalAmount }
        SpotlightSortOrder.HIGHEST_DUE ->
            compareByDescending<Pair<GlobalSearchResult, Int>> { it.second }
                .thenByDescending { spotlightResultRemaining(it.first) }
        SpotlightSortOrder.NAME_AZ ->
            compareByDescending<Pair<GlobalSearchResult, Int>> { it.second }
                .thenBy { it.first.farmerName.lowercase(Locale.ROOT) }
    }
    return kept.sortedWith(comparator).map { it.first }
}

internal fun matchesSpotlightQuery(item: GlobalSearchResult, rawQuery: String): Boolean =
    computeSpotlightMatchScore(item, rawQuery) > 0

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
    val lowerQuery = normalizeSearchText(trimmed)
    if (lowerQuery.isEmpty()) return AnnotatedString(text)

    val rawRanges = mutableListOf<IntRange>()

    // First try exact normalized phrase match
    var idx = lowerText.indexOf(lowerQuery)
    while (idx >= 0) {
        val endExclusive = (idx + lowerQuery.length).coerceAtMost(text.length)
        if (endExclusive > idx) {
            rawRanges.add(idx until endExclusive)
        }
        idx = lowerText.indexOf(lowerQuery, startIndex = endExclusive)
    }

    // Fallback: highlight each matching whitespace token (length >= 2, leading '#' stripped)
    if (rawRanges.isEmpty()) {
        val tokens = query.trim()
            .split(Regex("\\s+"))
            .map { it.removePrefix("#").lowercase(Locale.ROOT) }
            .filter { it.length >= 2 }
            .distinct()
        for (token in tokens) {
            var tokenIdx = lowerText.indexOf(token)
            while (tokenIdx >= 0) {
                val endExclusive = (tokenIdx + token.length).coerceAtMost(text.length)
                if (endExclusive > tokenIdx) {
                    rawRanges.add(tokenIdx until endExclusive)
                }
                tokenIdx = lowerText.indexOf(token, startIndex = endExclusive)
            }
        }
    }

    if (rawRanges.isEmpty()) return AnnotatedString(text)

    // Merge overlapping or adjacent highlight spans
    val sortedRanges = rawRanges.sortedWith(compareBy({ it.first }, { it.last }))
    val mergedRanges = mutableListOf<IntRange>()
    for (range in sortedRanges) {
        val last = mergedRanges.lastOrNull()
        if (last != null && range.first <= last.last + 1) {
            mergedRanges[mergedRanges.lastIndex] = last.first..maxOf(last.last, range.last)
        } else {
            mergedRanges.add(range)
        }
    }

    return buildAnnotatedString {
        append(text)
        for (range in mergedRanges) {
            addStyle(
                style = SpanStyle(
                    background = highlightBg,
                    color = highlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = range.first,
                end = range.last + 1
            )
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
