package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.data.InventoryItem
import com.example.data.MessageTemplateRepository
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmount
import com.example.data.isPaymentCleared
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
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

enum class DashboardTimeRange(val label: String) {
    ALL("All"),
    MONTH("Month"),
    WEEK("Week"),
    TODAY("Today")
}

enum class ServiceChartMetric(val label: String) {
    REVENUE("Revenue"),
    PLANTS("Plants"),
    BOOKINGS("Bookings")
}

data class ServiceSummary(
    val serviceName: String,
    val shortLabel: String,
    val accentColor: Color,
    val bookingsCount: Int,
    val totalPlants: Int,
    val totalRevenue: Double,
    val totalPending: Double
)

data class TopDueItem(
    val id: String,
    val farmerName: String,
    val serviceType: String,
    val serialNumber: String,
    val contactNumber: String,
    val amountDue: Double
)

data class VarietyStat(
    val name: String,
    val totalPlants: Int,
    val bookingCount: Int
)

data class VillageStat(
    val village: String,
    val bookingsCount: Int,
    val totalPlants: Int,
    val totalRevenue: Double,
    val pendingDue: Double
)

data class RecentFeedItem(
    val id: String,
    val farmerName: String,
    val serviceType: String,
    val serialNumber: String,
    val plants: Int,
    val totalAmount: Double,
    val statusLabel: String,
    val isPaid: Boolean,
    val isAdvance: Boolean,
    val timestamp: Long
)

data class DashboardSnapshot(
    val totalRecordsCount: Int,
    val totalRevenue: Double,
    val totalPaid: Double,
    val totalPending: Double,
    val paidRatio: Float,
    val totalPlants: Int,
    val fullyPaidCount: Int,
    val pendingBookingsCount: Int,
    val lowStockCount: Int,
    val serviceSummaries: List<ServiceSummary>,
    val gardenSitesCount: Int,
    val totalKanalArea: Double,
    val trellisDoneCount: Int,
    val topDues: List<TopDueItem>,
    val topVarieties: List<VarietyStat>,
    val recentFeed: List<RecentFeedItem>,
    val totalActiveBookingsCount: Int = 0,
    val deliveredBookingsCount: Int = 0,
    val pendingDeliveryBookingsCount: Int = 0,
    val deliveredPlantsCount: Int = 0,
    val pendingDeliveryPlantsCount: Int = 0,
    val topVillages: List<VillageStat> = emptyList()
)

internal val DASHBOARD_SERVICES = listOf(
    "Local Plants",
    "Imported",
    "Rootstocks",
    "Site Visit",
    "Pruning",
    "Garden Planning"
)

internal fun serviceAccentColor(serviceName: String): Color = when (serviceName) {
    "Local Plants" -> Color(0xFF16A34A)
    "Imported" -> Color(0xFF2563EB)
    "Rootstocks" -> Color(0xFF7C3AED)
    "Site Visit" -> Color(0xFFD97706)
    "Pruning" -> Color(0xFFE11D48)
    "Garden Planning" -> Color(0xFF0D9488)
    else -> Color(0xFF64748B)
}

internal fun serviceShortLabel(serviceName: String): String = when (serviceName) {
    "Local Plants" -> "Local"
    "Imported" -> "Imported"
    "Rootstocks" -> "Rootstock"
    "Site Visit" -> "Site Visit"
    "Pruning" -> "Pruning"
    "Garden Planning" -> "Garden"
    else -> serviceName
}

internal fun timeOfDayGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }
}

internal fun filterCutoffMillis(range: DashboardTimeRange): Long {
    if (range == DashboardTimeRange.ALL) return Long.MIN_VALUE
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return when (range) {
        DashboardTimeRange.ALL -> Long.MIN_VALUE
        DashboardTimeRange.TODAY -> cal.timeInMillis
        DashboardTimeRange.WEEK -> {
            cal.add(Calendar.DAY_OF_YEAR, -6)
            cal.timeInMillis
        }
        DashboardTimeRange.MONTH -> {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.timeInMillis
        }
    }
}

internal fun cropRecordPlantCount(record: CropRecord): Int {
    if (record.varietyLinesJson.isNotBlank()) {
        val lines = parseVarietyLines(record.varietyLinesJson)
        if (lines.isNotEmpty()) {
            return lines.sumOf { it.effectiveQuantity.coerceAtLeast(0) }
        }
    }
    val isNonPlantService = record.serviceType.equals("Site Visit", ignoreCase = true) ||
        record.serviceType.equals("Pruning", ignoreCase = true)
    return if (isNonPlantService) 0 else record.quantity.coerceAtLeast(0)
}

internal fun gardenEntryPlantCount(entry: GardenPlanningEntry): Int {
    if (entry.varietyLinesJson.isNotBlank()) {
        val lines = parseVarietyLines(entry.varietyLinesJson)
        if (lines.isNotEmpty()) {
            return lines.sumOf { it.effectiveQuantity.coerceAtLeast(0) }
        }
    }
    return if (entry.totalKanalArea > 0.0 && entry.plantsPerKanal > 0) {
        (entry.totalKanalArea * entry.plantsPerKanal).roundToInt().coerceAtLeast(0)
    } else {
        0
    }
}

internal fun normalizeServiceBucket(rawService: String): String = when {
    rawService.equals("Local Plants", ignoreCase = true) -> "Local Plants"
    rawService.equals("Imported", ignoreCase = true) -> "Imported"
    rawService.contains("Rootstock", ignoreCase = true) -> "Rootstocks"
    rawService.equals("Site Visit", ignoreCase = true) -> "Site Visit"
    rawService.equals("Pruning", ignoreCase = true) -> "Pruning"
    rawService.equals("Garden Planning", ignoreCase = true) -> "Garden Planning"
    else -> "Local Plants"
}

internal fun computeDashboardSnapshot(
    allRecords: List<CropRecord>,
    allGardenEntries: List<GardenPlanningEntry>,
    inventoryItems: List<InventoryItem>,
    timeRange: DashboardTimeRange
): DashboardSnapshot {
    val cutoff = filterCutoffMillis(timeRange)
    val records = if (timeRange == DashboardTimeRange.ALL) {
        allRecords.filter { !it.isCancelled }
    } else {
        allRecords.filter { !it.isCancelled && it.timestamp >= cutoff }
    }
    val gardenEntries = if (timeRange == DashboardTimeRange.ALL) {
        allGardenEntries
    } else {
        allGardenEntries.filter { it.timestamp >= cutoff }
    }

    var totalRevenue = 0.0
    var totalPaid = 0.0
    var totalPending = 0.0
    var totalPlants = 0
    var fullyPaidCount = 0
    var pendingBookingsCount = 0
    var deliveredBookingsCount = 0
    var pendingDeliveryBookingsCount = 0
    var deliveredPlantsCount = 0
    var pendingDeliveryPlantsCount = 0

    val bucketBookings = IntArray(DASHBOARD_SERVICES.size)
    val bucketPlants = IntArray(DASHBOARD_SERVICES.size)
    val bucketRevenue = DoubleArray(DASHBOARD_SERVICES.size)
    val bucketPending = DoubleArray(DASHBOARD_SERVICES.size)

    val dueList = mutableListOf<TopDueItem>()
    val varietyPlants = HashMap<String, Int>()
    val varietyBookings = HashMap<String, Int>()
    val feedList = mutableListOf<RecentFeedItem>()

    data class VillageAccumulator(
        var displayName: String,
        var bookingsCount: Int = 0,
        var totalPlants: Int = 0,
        var totalRevenue: Double = 0.0,
        var pendingDue: Double = 0.0
    )
    val villageMap = HashMap<String, VillageAccumulator>()
    val whitespaceRegex = Regex("\\s+")
    fun recordVillage(rawAddress: String, plants: Int, rev: Double, rem: Double) {
        val cleaned = rawAddress.trim().replace(whitespaceRegex, " ")
        if (cleaned.isEmpty()) return
        val key = cleaned.lowercase(Locale.ROOT)
        val acc = villageMap.getOrPut(key) { VillageAccumulator(displayName = cleaned) }
        acc.bookingsCount++
        acc.totalPlants += plants
        acc.totalRevenue += rev
        acc.pendingDue += rem
    }

    for (rec in records) {
        val rev = rec.calculateTotalAmount()
        val paid = rec.amountPaid.coerceAtLeast(0.0)
        val rem = rec.calculateRemainingBalance()
        val plants = cropRecordPlantCount(rec)
        val cleared = rec.isPaymentCleared()

        totalRevenue += rev
        totalPaid += paid
        totalPending += rem
        totalPlants += plants
        if (cleared) fullyPaidCount++ else pendingBookingsCount++
        if (rec.isReceived) {
            deliveredBookingsCount++
            deliveredPlantsCount += plants
        } else {
            pendingDeliveryBookingsCount++
            pendingDeliveryPlantsCount += plants
        }
        recordVillage(rec.farmerAddress, plants, rev, rem)

        val bucket = normalizeServiceBucket(rec.serviceType)
        val idx = DASHBOARD_SERVICES.indexOf(bucket)
        if (idx >= 0) {
            bucketBookings[idx]++
            bucketPlants[idx] += plants
            bucketRevenue[idx] += rev
            bucketPending[idx] += rem
        }

        if (rem > 0.01) {
            dueList.add(
                TopDueItem(
                    id = "crop_${rec.id}",
                    farmerName = rec.farmerName.ifBlank { "Unnamed Farmer" },
                    serviceType = bucket,
                    serialNumber = rec.serialNumber.ifBlank { "#${rec.id}" },
                    contactNumber = rec.contactNumber,
                    amountDue = rem
                )
            )
        }

        // Aggregate varieties / rootstocks
        val parsedLines = if (rec.varietyLinesJson.isNotBlank()) parseVarietyLines(rec.varietyLinesJson) else emptyList()
        if (parsedLines.isNotEmpty()) {
            val seenNames = HashSet<String>()
            for (line in parsedLines) {
                val rawName = line.variety.trim().ifBlank { line.rootstock.trim() }
                if (rawName.isNotEmpty()) {
                    val qty = line.effectiveQuantity.coerceAtLeast(0)
                    varietyPlants[rawName] = (varietyPlants[rawName] ?: 0) + qty
                    if (seenNames.add(rawName)) {
                        varietyBookings[rawName] = (varietyBookings[rawName] ?: 0) + 1
                    }
                }
            }
        } else {
            val rawName = rec.plantVariety.trim().ifBlank { rec.rootstock.trim() }
            if (rawName.isNotEmpty() && plants > 0) {
                varietyPlants[rawName] = (varietyPlants[rawName] ?: 0) + plants
                varietyBookings[rawName] = (varietyBookings[rawName] ?: 0) + 1
            }
        }

        val isAdvance = !cleared && paid > 0.0
        val statusLabel = when {
            cleared -> "Paid"
            isAdvance -> "Advance"
            else -> "Pending"
        }
        feedList.add(
            RecentFeedItem(
                id = "crop_${rec.id}",
                farmerName = rec.farmerName.ifBlank { "Unnamed Farmer" },
                serviceType = bucket,
                serialNumber = rec.serialNumber.ifBlank { "#${rec.id}" },
                plants = plants,
                totalAmount = rev,
                statusLabel = statusLabel,
                isPaid = cleared,
                isAdvance = isAdvance,
                timestamp = rec.timestamp
            )
        )
    }

    val gardenIdx = DASHBOARD_SERVICES.indexOf("Garden Planning")
    var totalKanalArea = 0.0
    var trellisDoneCount = 0

    for (entry in gardenEntries) {
        val rev = entry.totalCost.coerceAtLeast(0.0)
        val paid = entry.amountPaid.coerceAtLeast(0.0)
        val rem = entry.remainingBalance.coerceAtLeast(0.0)
        val plants = gardenEntryPlantCount(entry)
        val cleared = entry.paymentStatus.equals("Fully Paid", ignoreCase = true) || rem <= 0.01

        totalRevenue += rev
        totalPaid += paid
        totalPending += rem
        totalPlants += plants
        totalKanalArea += entry.totalKanalArea.coerceAtLeast(0.0)
        if (entry.trellisCompleted) trellisDoneCount++
        if (cleared) fullyPaidCount++ else pendingBookingsCount++
        recordVillage(entry.farmerAddress, plants, rev, rem)

        if (gardenIdx >= 0) {
            bucketBookings[gardenIdx]++
            bucketPlants[gardenIdx] += plants
            bucketRevenue[gardenIdx] += rev
            bucketPending[gardenIdx] += rem
        }

        if (rem > 0.01) {
            dueList.add(
                TopDueItem(
                    id = "garden_${entry.id}",
                    farmerName = entry.farmerName.ifBlank { "Unnamed Farmer" },
                    serviceType = "Garden Planning",
                    serialNumber = entry.serialNumber.ifBlank { "#GP-${entry.id}" },
                    contactNumber = entry.contactNumber,
                    amountDue = rem
                )
            )
        }

        val parsedLines = if (entry.varietyLinesJson.isNotBlank()) parseVarietyLines(entry.varietyLinesJson) else emptyList()
        if (parsedLines.isNotEmpty()) {
            val seenNames = HashSet<String>()
            for (line in parsedLines) {
                val rawName = line.variety.trim().ifBlank { line.rootstock.trim() }
                if (rawName.isNotEmpty()) {
                    val qty = line.effectiveQuantity.coerceAtLeast(0)
                    varietyPlants[rawName] = (varietyPlants[rawName] ?: 0) + qty
                    if (seenNames.add(rawName)) {
                        varietyBookings[rawName] = (varietyBookings[rawName] ?: 0) + 1
                    }
                }
            }
        } else {
            val rawName = entry.plantVariety.trim().ifBlank { entry.rootStock.trim() }
            if (rawName.isNotEmpty() && plants > 0) {
                varietyPlants[rawName] = (varietyPlants[rawName] ?: 0) + plants
                varietyBookings[rawName] = (varietyBookings[rawName] ?: 0) + 1
            }
        }

        val isAdvance = !cleared && paid > 0.0
        val statusLabel = when {
            cleared -> "Paid"
            isAdvance -> "Advance"
            else -> "Pending"
        }
        feedList.add(
            RecentFeedItem(
                id = "garden_${entry.id}",
                farmerName = entry.farmerName.ifBlank { "Unnamed Farmer" },
                serviceType = "Garden Planning",
                serialNumber = entry.serialNumber.ifBlank { "#GP-${entry.id}" },
                plants = plants,
                totalAmount = rev,
                statusLabel = statusLabel,
                isPaid = cleared,
                isAdvance = isAdvance,
                timestamp = entry.timestamp
            )
        )
    }

    val totalCount = records.size + gardenEntries.size
    val paidRatio = if (totalRevenue > 0.0) (totalPaid / totalRevenue).toFloat().coerceIn(0f, 1f) else 0f
    val serviceSummaries = DASHBOARD_SERVICES.mapIndexed { idx, service ->
        ServiceSummary(
            serviceName = service,
            shortLabel = serviceShortLabel(service),
            accentColor = serviceAccentColor(service),
            bookingsCount = bucketBookings[idx],
            totalPlants = bucketPlants[idx],
            totalRevenue = bucketRevenue[idx],
            totalPending = bucketPending[idx]
        )
    }

    val topDues = dueList
        .sortedByDescending { it.amountDue }
        .take(5)

    val topVarieties = varietyPlants.entries
        .sortedByDescending { it.value }
        .take(5)
        .map { (name, qty) ->
            VarietyStat(
                name = name,
                totalPlants = qty,
                bookingCount = varietyBookings[name] ?: 1
            )
        }

    val recentFeed = feedList
        .sortedByDescending { it.timestamp }
        .take(5)

    val lowStockCount = inventoryItems.count { it.isLowStock() }

    val topVillages = villageMap.values
        .sortedWith(
            compareByDescending<VillageAccumulator> { it.totalPlants }
                .thenByDescending { it.totalRevenue }
                .thenByDescending { it.bookingsCount }
        )
        .take(5)
        .map { acc ->
            VillageStat(
                village = acc.displayName,
                bookingsCount = acc.bookingsCount,
                totalPlants = acc.totalPlants,
                totalRevenue = acc.totalRevenue,
                pendingDue = acc.pendingDue
            )
        }

    return DashboardSnapshot(
        totalRecordsCount = totalCount,
        totalRevenue = totalRevenue,
        totalPaid = totalPaid,
        totalPending = totalPending,
        paidRatio = paidRatio,
        totalPlants = totalPlants,
        fullyPaidCount = fullyPaidCount,
        pendingBookingsCount = pendingBookingsCount,
        lowStockCount = lowStockCount,
        serviceSummaries = serviceSummaries,
        gardenSitesCount = gardenEntries.size,
        totalKanalArea = totalKanalArea,
        trellisDoneCount = trellisDoneCount,
        topDues = topDues,
        topVarieties = topVarieties,
        recentFeed = recentFeed,
        totalActiveBookingsCount = records.size,
        deliveredBookingsCount = deliveredBookingsCount,
        pendingDeliveryBookingsCount = pendingDeliveryBookingsCount,
        deliveredPlantsCount = deliveredPlantsCount,
        pendingDeliveryPlantsCount = pendingDeliveryPlantsCount,
        topVillages = topVillages
    )
}

/**
 * Single clean 3-mode card surface helper for the Orchard Command Center dashboard:
 * 1. Liquid Glass (only when LiquidGlassPreference is ON and DASHBOARD_AND_TOOLS scope is ON)
 * 2. Material 3 Soft Blur (uses shared material3SoftBlurCard)
 * 3. Pure Flat (opaque surface + crisp hairline border)
 */
@Composable
internal fun Modifier.dashboardCardSurface(
    backdrop: Backdrop?,
    shape: Shape = appCardShape(),
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier {
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)
    val cornerShape = shape as? CornerBasedShape ?: appCardShape()

    return when {
        isLiquidGlass && backdrop != null && isGlassSupported() -> {
            this
                .clip(cornerShape)
                .liquidGlassNav(
                    shape = cornerShape,
                    backdrop = backdrop,
                    area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                )
                .glassEdge(cornerShape, LiquidGlassArea.DASHBOARD_AND_TOOLS)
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

internal fun dialFarmer(context: Context, phone: String) {
    val digits = phone.filter { it.isDigit() || it == '+' }
    if (digits.isBlank()) {
        Toast.makeText(context, "No phone number available", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")))
    } catch (_: Exception) {
        Toast.makeText(context, "Cannot open phone dialer", Toast.LENGTH_SHORT).show()
    }
}

internal fun sendDashboardWhatsAppReminder(context: Context, item: TopDueItem) {
    val formattedDue = AppFormatter.formatMoney(item.amountDue)
    val message = MessageTemplateRepository.renderTemplate(
        templateId = "quick_payment_reminder",
        data = mapOf(
            "farmerName" to item.farmerName,
            "serialNumber" to item.serialNumber,
            "serviceType" to item.serviceType,
            "amountDue" to formattedDue
        )
    )
    WhatsAppHelper.openWhatsAppChat(
        context = context,
        rawPhone = item.contactNumber,
        messageText = message,
        onInvalidNumber = {
            Toast.makeText(context, "No valid phone number for ${item.farmerName}", Toast.LENGTH_SHORT).show()
        }
    )
}
