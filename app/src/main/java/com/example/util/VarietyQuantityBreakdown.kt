package com.example.util

import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.data.parseVarietyLines
import com.example.data.serializeVarietyLines

import kotlin.math.roundToInt

data class VarietyQuantityRow(
    val variety: String,
    val quantity: Int,
    val bookingCount: Int = 0
)

fun CropRecord.isCancelledBooking(): Boolean =
    isCancelled || paymentStatus.equals("Cancelled", ignoreCase = true)

fun GardenPlanningEntry.isCancelledBooking(): Boolean =
    paymentStatus.equals("Cancelled", ignoreCase = true)

fun CropRecord.countedQuantity(): Int {
    if (isCancelledBooking()) return 0
    val lines = parseVarietyLines(varietyLinesJson)
    return if (lines.isNotEmpty()) {
        lines.sumOf { it.effectiveQuantity }
    } else {
        quantity
    }
}

fun GardenPlanningEntry.countedQuantity(): Int {
    if (isCancelledBooking()) return 0
    val lines = parseVarietyLines(varietyLinesJson)
    return if (lines.isNotEmpty()) {
        lines.sumOf { it.quantity }
    } else if (totalKanalArea > 0 && plantsPerKanal > 0) {
        (totalKanalArea * plantsPerKanal).roundToInt()
    } else {
        0
    }
}

fun varietyQuantityRowsForRecords(records: List<CropRecord>): List<VarietyQuantityRow> {
    val entries = ArrayList<Triple<String, Int, String>>(records.size)
    for (record in records) {
        if (record.isCancelledBooking()) continue
        val recordKey = "rec_${record.id}"
        val recordFallback = record.plantVariety.trim().ifEmpty { "No variety" }
        val lines = parseVarietyLines(record.varietyLinesJson)
        if (lines.isNotEmpty()) {
            for (line in lines) {
                val varietyName = line.variety.trim().ifEmpty { recordFallback }
                entries.add(Triple(varietyName, line.effectiveQuantity, recordKey))
            }
        } else {
            entries.add(Triple(recordFallback, record.quantity, recordKey))
        }
    }
    return groupAndSortVarietyQuantities(entries)
}

fun varietyQuantityRowsForGarden(entries: List<GardenPlanningEntry>): List<VarietyQuantityRow> {
    val items = ArrayList<Triple<String, Int, String>>(entries.size)
    for (entry in entries) {
        if (entry.isCancelledBooking()) continue
        val entryKey = "garden_${entry.id}"
        val entryFallback = entry.plantVariety.trim().ifEmpty { "No variety" }
        val lines = parseVarietyLines(entry.varietyLinesJson)
        if (lines.isNotEmpty()) {
            for (line in lines) {
                val varietyName = line.variety.trim().ifEmpty { entryFallback }
                items.add(Triple(varietyName, line.quantity, entryKey))
            }
        } else {
            val qty = if (entry.totalKanalArea > 0 && entry.plantsPerKanal > 0) {
                (entry.totalKanalArea * entry.plantsPerKanal).roundToInt()
            } else {
                0
            }
            items.add(Triple(entryFallback, qty, entryKey))
        }
    }
    return groupAndSortVarietyQuantities(items)
}

private fun groupAndSortVarietyQuantities(
    items: List<Triple<String, Int, String>>
): List<VarietyQuantityRow> {
    if (items.isEmpty()) return emptyList()
    data class Acc(var qty: Int = 0, val bookingKeys: HashSet<String> = HashSet())
    val grouped = LinkedHashMap<String, Acc>()
    for ((rawVariety, qty, bookingKey) in items) {
        val normalizedVariety = rawVariety.trim().ifEmpty { "No variety" }
        val acc = grouped.getOrPut(normalizedVariety) { Acc() }
        acc.qty += qty
        acc.bookingKeys.add(bookingKey)
    }
    return grouped.entries
        .map { (variety, acc) ->
            VarietyQuantityRow(
                variety = variety,
                quantity = acc.qty,
                bookingCount = acc.bookingKeys.size
            )
        }
        .sortedWith(compareByDescending<VarietyQuantityRow> { it.quantity }.thenBy { it.variety })
}

/**
 * Rewrites variety spelling in a [CropRecord] across both [CropRecord.plantVariety]
 * and every matching line inside [CropRecord.varietyLinesJson] using case-insensitive
 * trimmed matching. Returns null when nothing changed so untouched records are skipped.
 */
fun replaceVarietySpellingInCropRecord(
    record: CropRecord,
    oldVariety: String,
    newVariety: String
): CropRecord? {
    val targetOld = oldVariety.trim()
    val targetNew = newVariety.trim()
    if (targetOld.isEmpty() || targetNew.isEmpty()) return null

    var changed = false
    val currentMain = record.plantVariety
    val updatedMain = if (currentMain.trim().equals(targetOld, ignoreCase = true) && currentMain != targetNew) {
        changed = true
        targetNew
    } else {
        currentMain
    }

    val updatedJson = if (record.varietyLinesJson.isNotBlank()) {
        val lines = parseVarietyLines(record.varietyLinesJson)
        if (lines.isNotEmpty()) {
            var jsonChanged = false
            val newLines = lines.map { line ->
                val rawLineVariety = line.variety
                val matchesDirectly = rawLineVariety.trim().equals(targetOld, ignoreCase = true)
                val matchesViaFallback = rawLineVariety.trim().isEmpty() &&
                    currentMain.trim().equals(targetOld, ignoreCase = true)
                if ((matchesDirectly || matchesViaFallback) && rawLineVariety != targetNew) {
                    jsonChanged = true
                    line.copy(variety = targetNew)
                } else {
                    line
                }
            }
            if (jsonChanged) {
                changed = true
                serializeVarietyLines(newLines)
            } else {
                record.varietyLinesJson
            }
        } else {
            record.varietyLinesJson
        }
    } else {
        record.varietyLinesJson
    }

    if (!changed) return null
    return record.copy(
        plantVariety = updatedMain,
        varietyLinesJson = updatedJson
    )
}

/**
 * Rewrites variety spelling in a [GardenPlanningEntry] across both
 * [GardenPlanningEntry.plantVariety] and every matching line inside
 * [GardenPlanningEntry.varietyLinesJson] using case-insensitive trimmed matching.
 * Returns null when nothing changed so untouched entries are skipped.
 */
fun replaceVarietySpellingInGardenEntry(
    entry: GardenPlanningEntry,
    oldVariety: String,
    newVariety: String
): GardenPlanningEntry? {
    val targetOld = oldVariety.trim()
    val targetNew = newVariety.trim()
    if (targetOld.isEmpty() || targetNew.isEmpty()) return null

    var changed = false
    val currentMain = entry.plantVariety
    val updatedMain = if (currentMain.trim().equals(targetOld, ignoreCase = true) && currentMain != targetNew) {
        changed = true
        targetNew
    } else {
        currentMain
    }

    val updatedJson = if (entry.varietyLinesJson.isNotBlank()) {
        val lines = parseVarietyLines(entry.varietyLinesJson)
        if (lines.isNotEmpty()) {
            var jsonChanged = false
            val newLines = lines.map { line ->
                val rawLineVariety = line.variety
                val matchesDirectly = rawLineVariety.trim().equals(targetOld, ignoreCase = true)
                val matchesViaFallback = rawLineVariety.trim().isEmpty() &&
                    currentMain.trim().equals(targetOld, ignoreCase = true)
                if ((matchesDirectly || matchesViaFallback) && rawLineVariety != targetNew) {
                    jsonChanged = true
                    line.copy(variety = targetNew)
                } else {
                    line
                }
            }
            if (jsonChanged) {
                changed = true
                serializeVarietyLines(newLines)
            } else {
                entry.varietyLinesJson
            }
        } else {
            entry.varietyLinesJson
        }
    } else {
        entry.varietyLinesJson
    }

    if (!changed) return null
    return entry.copy(
        plantVariety = updatedMain,
        varietyLinesJson = updatedJson
    )
}
