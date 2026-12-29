package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InventoryDemandSummary(
    val bookedUnits: Int,
    val activeBookingCount: Int,
    val netAfterDemand: Int,
    val shortageUnits: Int
)

sealed class StockValidationResult {
    data class Success(
        val item: InventoryItem?,
        val remainingStock: Int?
    ) : StockValidationResult()

    data class InsufficientStock(
        val item: InventoryItem? = null,
        val availableStock: Int = 0,
        val requestedQty: Int = 0,
        val customMessage: String? = null
    ) : StockValidationResult() {
        val errorMessage: String get() = customMessage ?: "Insufficient stock. Only $availableStock units are available."
    }
}

object InventoryStockManager {
    private const val TAG = "InventoryStockManager"

    fun normalizeCategory(serviceType: String): String {
        val lower = serviceType.lowercase().trim()
        return when {
            lower.contains("rootstock") -> "Imported Rootstock"
            lower.contains("imported") -> "Imported Plants"
            lower.contains("garden") -> "Garden Planning"
            lower.contains("local") -> "Local Plants"
            else -> serviceType.trim()
        }
    }

    /**
     * Determines whether stock should be deducted for this booking.
     * Non-inventory services ("Site Visit", "Pruning") and non-confirmed statuses
     * ("Draft", "Cancelled", "Canceled", "Failed", "Void") must NOT deduct stock.
     */
    fun isStockDeductible(serviceType: String, paymentStatus: String, notes: String = ""): Boolean {
        val sLower = serviceType.lowercase().trim()
        if (sLower.contains("site visit") || sLower.contains("pruning")) {
            return false
        }
        val pLower = paymentStatus.lowercase().trim()
        if (pLower.contains("cancel") || pLower.contains("draft") || pLower.contains("fail") || pLower.contains("void")) {
            return false
        }
        val nLower = notes.lowercase().trim()
        if (nLower.contains("[status: cancelled]") || nLower.contains("[status: canceled]") || nLower.contains("[status: draft]")) {
            return false
        }
        return true
    }

    fun isStockDeductible(record: CropRecord): Boolean {
        if (record.isCancelled) return false
        return isStockDeductible(record.serviceType, record.paymentStatus, record.notes)
    }

    /**
     * Finds the matching inventory item using ID, SKU, category, variety, rootstock, or name matching.
     */
    suspend fun findMatchingInventoryItem(
        inventoryDao: InventoryDao,
        serviceType: String,
        plantVariety: String,
        rootstock: String = "",
        notes: String = "",
        explicitId: Long? = null,
        explicitSku: String? = null,
        preloadedItems: List<InventoryItem>? = null
    ): InventoryItem? {
        try {
            // 1. Explicit ID
            if (explicitId != null && explicitId > 0L) {
                val byId = preloadedItems?.firstOrNull { it.id == explicitId } ?: inventoryDao.getItemById(explicitId)
                if (byId != null) return byId
            }

            // 2. [InventoryID: X] pattern in notes
            val idInNotes = Regex("""\[InventoryID:\s*(\d+)\]""", RegexOption.IGNORE_CASE)
                .find(notes)?.groupValues?.get(1)?.toLongOrNull()
            if (idInNotes != null && idInNotes > 0L) {
                val byId = preloadedItems?.firstOrNull { it.id == idInNotes } ?: inventoryDao.getItemById(idInNotes)
                if (byId != null) return byId
            }

            // 3. Explicit SKU or [SKU: X] in notes
            val skuInNotes = explicitSku?.takeIf { it.isNotBlank() }
                ?: Regex("""\[SKU:\s*([^\]]+)\]""", RegexOption.IGNORE_CASE).find(notes)?.groupValues?.get(1)?.trim()
            if (!skuInNotes.isNullOrBlank()) {
                val bySku = preloadedItems?.firstOrNull { it.sku.equals(skuInNotes, ignoreCase = true) } ?: inventoryDao.getItemBySku(skuInNotes)
                if (bySku != null) return bySku
            }

            val category = normalizeCategory(serviceType)
            val allItems = preloadedItems ?: inventoryDao.getAllItemsSync()
            if (allItems.isEmpty()) return null

            val candidateVariety = plantVariety.trim()
            val candidateRootstock = rootstock.trim()

            // 4. Exact SKU match across all items (if user entered a SKU directly in variety field)
            if (candidateVariety.isNotBlank()) {
                val skuMatch = allItems.firstOrNull { it.sku.equals(candidateVariety, ignoreCase = true) }
                if (skuMatch != null) return skuMatch
            }

            // Filter by normalized category if possible
            val categoryItems = allItems.filter {
                normalizeCategory(it.category).equals(category, ignoreCase = true) ||
                it.category.equals(serviceType, ignoreCase = true)
            }
            val pool = if (categoryItems.isNotEmpty()) categoryItems else allItems

            // 5. Match by Variety + Rootstock
            if (candidateVariety.isNotBlank() && candidateRootstock.isNotBlank()) {
                val match = pool.firstOrNull {
                    (it.variety.equals(candidateVariety, ignoreCase = true) || it.itemName.contains(candidateVariety, ignoreCase = true)) &&
                    (it.itemName.contains(candidateRootstock, ignoreCase = true) || it.variety.contains(candidateRootstock, ignoreCase = true))
                }
                if (match != null) return match
            }

            // 6. Match for Rootstocks category (where rootstock name is primary)
            if (category.equals("Imported Rootstock", ignoreCase = true) && candidateRootstock.isNotBlank()) {
                val rootstockMatch = pool.firstOrNull {
                    it.variety.equals(candidateRootstock, ignoreCase = true) ||
                    it.itemName.equals(candidateRootstock, ignoreCase = true) ||
                    it.itemName.contains(candidateRootstock, ignoreCase = true) ||
                    it.variety.contains(candidateRootstock, ignoreCase = true)
                }
                if (rootstockMatch != null) return rootstockMatch
            }

            // 7. Match by Variety
            if (candidateVariety.isNotBlank()) {
                // Exact variety match
                val exactVariety = pool.firstOrNull { it.variety.equals(candidateVariety, ignoreCase = true) }
                if (exactVariety != null) return exactVariety

                // Exact itemName match
                val exactName = pool.firstOrNull { it.itemName.equals(candidateVariety, ignoreCase = true) }
                if (exactName != null) return exactName

                // Substring match in itemName
                val containsName = pool.firstOrNull {
                    it.itemName.contains(candidateVariety, ignoreCase = true) || candidateVariety.contains(it.itemName, ignoreCase = true)
                }
                if (containsName != null) return containsName

                // Substring match in variety
                val containsVariety = pool.firstOrNull {
                    it.variety.isNotBlank() && (it.variety.contains(candidateVariety, ignoreCase = true) || candidateVariety.contains(it.variety, ignoreCase = true))
                }
                if (containsVariety != null) return containsVariety
            }

            // 8. If candidateRootstock is provided, try that
            if (candidateRootstock.isNotBlank()) {
                val matchRootstock = pool.firstOrNull {
                    it.variety.equals(candidateRootstock, ignoreCase = true) ||
                    it.itemName.contains(candidateRootstock, ignoreCase = true)
                }
                if (matchRootstock != null) return matchRootstock
            }

            // 9. Fallback if category has only a single item
            if (categoryItems.size == 1) {
                return categoryItems.first()
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error finding matching inventory item: ${e.message}", e)
        }
        return null
    }

    suspend fun findMatchingInventoryItem(
        inventoryDao: InventoryDao,
        record: CropRecord,
        preloadedItems: List<InventoryItem>? = null
    ): InventoryItem? {
        return findMatchingInventoryItem(
            inventoryDao = inventoryDao,
            serviceType = record.serviceType,
            plantVariety = record.plantVariety,
            rootstock = record.rootstock,
            notes = record.notes,
            preloadedItems = preloadedItems
        )
    }

    /**
     * Validates whether sufficient stock exists before creating or updating a booking.
     */
    suspend fun validateStock(
        inventoryDao: InventoryDao,
        record: CropRecord,
        oldRecord: CropRecord? = null
    ): StockValidationResult {
        // If the booking is not deductible (e.g. draft, cancelled, site visit), always pass validation
        if (!isStockDeductible(record)) {
            return StockValidationResult.Success(null, null)
        }

        val lines = parseVarietyLines(record.varietyLinesJson)
        if (lines.isEmpty()) {
            val item = findMatchingInventoryItem(inventoryDao, record) ?: return StockValidationResult.Success(null, null)

            val isOldDeductible = oldRecord != null && isStockDeductible(oldRecord)
            val oldItem = if (oldRecord != null) findMatchingInventoryItem(inventoryDao, oldRecord) else null

            val effectiveAvailableStock = if (isOldDeductible && oldItem != null && oldItem.id == item.id) {
                // When editing the same item, the previously booked quantity is added back to available stock
                item.currentQuantity + oldRecord.quantity
            } else {
                item.currentQuantity
            }

            return if (record.quantity > effectiveAvailableStock) {
                StockValidationResult.InsufficientStock(
                    item = item,
                    availableStock = effectiveAvailableStock,
                    requestedQty = record.quantity
                )
            } else {
                StockValidationResult.Success(
                    item = item,
                    remainingStock = effectiveAvailableStock - record.quantity
                )
            }
        }

        // Multi-variety atomic validation: check availability for ALL lines before deducting anything
        val allItems = inventoryDao.getAllItemsSync()
        val isOldDeductible = oldRecord != null && isStockDeductible(oldRecord)
        val oldLines = if (oldRecord != null) parseVarietyLines(oldRecord.varietyLinesJson) else emptyList()

        val deficientList = mutableListOf<String>()

        for (line in lines) {
            val item = findMatchingInventoryItem(
                inventoryDao = inventoryDao,
                serviceType = record.serviceType,
                plantVariety = line.variety,
                rootstock = line.rootstock.ifBlank { record.rootstock },
                notes = record.notes,
                preloadedItems = allItems
            ) ?: continue

            var previousBookedQty = 0
            if (isOldDeductible && oldRecord != null) {
                if (oldLines.isNotEmpty()) {
                    for (oldLine in oldLines) {
                        val matchedOldItem = findMatchingInventoryItem(
                            inventoryDao = inventoryDao,
                            serviceType = oldRecord.serviceType,
                            plantVariety = oldLine.variety,
                            rootstock = oldLine.rootstock.ifBlank { oldRecord.rootstock },
                            notes = oldRecord.notes,
                            preloadedItems = allItems
                        )
                        if (matchedOldItem?.id == item.id) {
                            previousBookedQty += oldLine.quantity
                        }
                    }
                } else {
                    val matchedOldItem = findMatchingInventoryItem(inventoryDao, oldRecord, preloadedItems = allItems)
                    if (matchedOldItem?.id == item.id) {
                        previousBookedQty += oldRecord.quantity
                    }
                }
            }

            val effectiveAvailableStock = item.currentQuantity + previousBookedQty
            if (line.quantity > effectiveAvailableStock) {
                val varName = line.variety.ifBlank { item.itemName }
                deficientList.add("$varName (requested ${line.quantity}, available $effectiveAvailableStock)")
            }
        }

        if (deficientList.isNotEmpty()) {
            return StockValidationResult.InsufficientStock(
                item = null,
                availableStock = 0,
                requestedQty = 0,
                customMessage = "Insufficient stock: " + deficientList.joinToString(", ")
            )
        }

        return StockValidationResult.Success(null, null)
    }

    /**
     * Centralized alert for low stock or out-of-stock events.
     * Only fires on genuine downward threshold crossings:
     * oldQuantity > item.lowStockThreshold AND item.currentQuantity <= item.lowStockThreshold
     */
    fun checkAndNotifyLowStock(
        context: Context,
        oldQuantity: Int,
        item: InventoryItem
    ) {
        if (oldQuantity > item.lowStockThreshold && item.currentQuantity <= item.lowStockThreshold) {
            val isOutOfStock = item.currentQuantity <= 0
            val title = if (isOutOfStock) "Out of Stock Alert! ⚠️" else "Low Stock Alert! 📦"
            val varietySuffix = if (item.variety.isNotBlank()) " (${item.variety})" else ""
            val message = if (isOutOfStock) {
                "${item.itemName}$varietySuffix is completely out of stock (0 units remaining)."
            } else {
                "${item.itemName}$varietySuffix is running low! Only ${item.currentQuantity} units remaining (Threshold: ${item.lowStockThreshold})."
            }

            val deepLinkUri = Uri.parse("baagbaanboi://inventory")

            NotificationHelper.postSystemNotification(
                context = context,
                title = title,
                message = message,
                channelId = NotificationHelper.CHANNEL_INVENTORY_ID,
                notificationId = (item.id.toInt() + 90000),
                deepLinkUri = deepLinkUri
            )

            // Insert into in-app Notification Center Room database asynchronously
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    db.notificationDao().insertNotification(
                        AppNotification(
                            title = title,
                            message = message,
                            type = "INVENTORY",
                            relatedRecordId = item.id
                        )
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to insert low stock in-app notification: ${e.message}")
                }
            }
        }
    }

    /**
     * Applies inventory stock deduction on booking save (creation).
     */
    suspend fun applyBookingSave(
        inventoryDao: InventoryDao,
        firestoreSyncManager: FirestoreSyncManager,
        record: CropRecord,
        context: Context? = null
    ) {
        if (!isStockDeductible(record)) return

        val lines = parseVarietyLines(record.varietyLinesJson)
        if (lines.isEmpty()) {
            val item = findMatchingInventoryItem(inventoryDao, record) ?: return
            val oldQty = item.currentQuantity
            val newQty = (item.currentQuantity - record.quantity).coerceAtLeast(0)
            inventoryDao.updateCurrentQuantity(item.id, newQty)

            val updated = inventoryDao.getItemById(item.id)
            if (updated != null) {
                firestoreSyncManager.saveInventoryItem(updated)
                if (context != null) {
                    checkAndNotifyLowStock(context, oldQty, updated)
                }
            }
            return
        }

        // Multi-variety atomic deduction
        val allItems = inventoryDao.getAllItemsSync()
        for (line in lines) {
            val item = findMatchingInventoryItem(
                inventoryDao = inventoryDao,
                serviceType = record.serviceType,
                plantVariety = line.variety,
                rootstock = line.rootstock.ifBlank { record.rootstock },
                notes = record.notes,
                preloadedItems = allItems
            ) ?: continue

            val oldQty = item.currentQuantity
            val newQty = (item.currentQuantity - line.quantity).coerceAtLeast(0)
            inventoryDao.updateCurrentQuantity(item.id, newQty)

            val updated = inventoryDao.getItemById(item.id)
            if (updated != null) {
                firestoreSyncManager.saveInventoryItem(updated)
                if (context != null) {
                    checkAndNotifyLowStock(context, oldQty, updated)
                }
            }
        }
    }

    /**
     * Returns stock to inventory when a booking is deleted or moved to Recycle Bin.
     */
    suspend fun applyBookingDelete(
        inventoryDao: InventoryDao,
        firestoreSyncManager: FirestoreSyncManager,
        record: CropRecord,
        context: Context? = null
    ) {
        if (!isStockDeductible(record)) return

        val lines = parseVarietyLines(record.varietyLinesJson)
        if (lines.isEmpty()) {
            val item = findMatchingInventoryItem(inventoryDao, record) ?: return
            val oldQty = item.currentQuantity
            val newQty = item.currentQuantity + record.quantity
            inventoryDao.updateCurrentQuantity(item.id, newQty)

            val updated = inventoryDao.getItemById(item.id)
            if (updated != null) {
                firestoreSyncManager.saveInventoryItem(updated)
                if (context != null) {
                    checkAndNotifyLowStock(context, oldQty, updated)
                }
            }
            return
        }

        // Multi-variety atomic restoration
        val allItems = inventoryDao.getAllItemsSync()
        for (line in lines) {
            val item = findMatchingInventoryItem(
                inventoryDao = inventoryDao,
                serviceType = record.serviceType,
                plantVariety = line.variety,
                rootstock = line.rootstock.ifBlank { record.rootstock },
                notes = record.notes,
                preloadedItems = allItems
            ) ?: continue

            val oldQty = item.currentQuantity
            val newQty = item.currentQuantity + line.quantity
            inventoryDao.updateCurrentQuantity(item.id, newQty)

            val updated = inventoryDao.getItemById(item.id)
            if (updated != null) {
                firestoreSyncManager.saveInventoryItem(updated)
                if (context != null) {
                    checkAndNotifyLowStock(context, oldQty, updated)
                }
            }
        }
    }

    /**
     * Adjusts inventory stock on booking update.
     * Correctly handles quantity changes, item category/variety reassignments,
     * multi-variety lines, and status transitions.
     */
    suspend fun applyBookingUpdate(
        inventoryDao: InventoryDao,
        firestoreSyncManager: FirestoreSyncManager,
        newRecord: CropRecord,
        oldRecord: CropRecord?,
        context: Context? = null
    ) {
        val wasDeductible = oldRecord != null && isStockDeductible(oldRecord)
        val isNowDeductible = isStockDeductible(newRecord)

        val oldLines = if (oldRecord != null) parseVarietyLines(oldRecord.varietyLinesJson) else emptyList()
        val newLines = parseVarietyLines(newRecord.varietyLinesJson)

        if (oldLines.isEmpty() && newLines.isEmpty()) {
            // Existing single-item update logic untouched
            val oldItem = if (oldRecord != null) findMatchingInventoryItem(inventoryDao, oldRecord) else null
            val newItem = findMatchingInventoryItem(inventoryDao, newRecord)

            when {
                wasDeductible && isNowDeductible -> {
                    if (oldItem != null && newItem != null && oldItem.id == newItem.id) {
                        val diff = newRecord.quantity - (oldRecord?.quantity ?: 0)
                        if (diff != 0) {
                            val oldQty = newItem.currentQuantity
                            val newStock = (newItem.currentQuantity - diff).coerceAtLeast(0)
                            inventoryDao.updateCurrentQuantity(newItem.id, newStock)
                            val updated = inventoryDao.getItemById(newItem.id)
                            if (updated != null) {
                                firestoreSyncManager.saveInventoryItem(updated)
                                if (context != null) {
                                    checkAndNotifyLowStock(context, oldQty, updated)
                                }
                            }
                        }
                    } else {
                        if (oldItem != null) {
                            val oldOldQty = oldItem.currentQuantity
                            val restoredStock = oldItem.currentQuantity + (oldRecord?.quantity ?: 0)
                            inventoryDao.updateCurrentQuantity(oldItem.id, restoredStock)
                            val updatedOld = inventoryDao.getItemById(oldItem.id)
                            if (updatedOld != null) {
                                firestoreSyncManager.saveInventoryItem(updatedOld)
                                if (context != null) {
                                    checkAndNotifyLowStock(context, oldOldQty, updatedOld)
                                }
                            }
                        }
                        if (newItem != null) {
                            val oldNewQty = newItem.currentQuantity
                            val deductedStock = (newItem.currentQuantity - newRecord.quantity).coerceAtLeast(0)
                            inventoryDao.updateCurrentQuantity(newItem.id, deductedStock)
                            val updatedNew = inventoryDao.getItemById(newItem.id)
                            if (updatedNew != null) {
                                firestoreSyncManager.saveInventoryItem(updatedNew)
                                if (context != null) {
                                    checkAndNotifyLowStock(context, oldNewQty, updatedNew)
                                }
                            }
                        }
                    }
                }
                wasDeductible && !isNowDeductible -> {
                    if (oldItem != null) {
                        val oldOldQty = oldItem.currentQuantity
                        val restoredStock = oldItem.currentQuantity + (oldRecord?.quantity ?: 0)
                        inventoryDao.updateCurrentQuantity(oldItem.id, restoredStock)
                        val updated = inventoryDao.getItemById(oldItem.id)
                        if (updated != null) {
                            firestoreSyncManager.saveInventoryItem(updated)
                            if (context != null) {
                                checkAndNotifyLowStock(context, oldOldQty, updated)
                            }
                        }
                    }
                }
                !wasDeductible && isNowDeductible -> {
                    if (newItem != null) {
                        val oldNewQty = newItem.currentQuantity
                        val deductedStock = (newItem.currentQuantity - newRecord.quantity).coerceAtLeast(0)
                        inventoryDao.updateCurrentQuantity(newItem.id, deductedStock)
                        val updated = inventoryDao.getItemById(newItem.id)
                        if (updated != null) {
                            firestoreSyncManager.saveInventoryItem(updated)
                            if (context != null) {
                                checkAndNotifyLowStock(context, oldNewQty, updated)
                            }
                        }
                    }
                }
                else -> { /* No op */ }
            }
            return
        }

        // Multi-line update logic: restore old, deduct new
        if (wasDeductible && oldRecord != null) {
            applyBookingDelete(inventoryDao, firestoreSyncManager, oldRecord, context)
        }
        if (isNowDeductible) {
            applyBookingSave(inventoryDao, firestoreSyncManager, newRecord, context)
        }
    }

    /**
     * Full consistency synchronization: recalculates currentQuantity for all items
     * based on initialQuantity and confirmed bookings.
     */
    suspend fun recalculateAllStock(
        database: AppDatabase,
        firestoreSyncManager: FirestoreSyncManager = FirestoreSyncManager(),
        context: Context? = null
    ) {
        try {
            val inventoryDao = database.inventoryDao()
            val cropDao = database.cropRecordDao()
            val allItems = inventoryDao.getAllItemsSync()
            if (allItems.isEmpty()) return

            val allBookings = cropDao.getAllRecordsList()
            val deductibleBookings = allBookings.filter { isStockDeductible(it) }

            // Pre-calculate total booked quantity for each inventory item in memory
            val bookedQtyMap = mutableMapOf<Long, Int>()
            for (booking in deductibleBookings) {
                val matched = findMatchingInventoryItem(inventoryDao, booking, preloadedItems = allItems)
                if (matched != null) {
                    bookedQtyMap[matched.id] = (bookedQtyMap[matched.id] ?: 0) + booking.quantity
                }
            }

            for (item in allItems) {
                val totalBookedQty = bookedQtyMap[item.id] ?: 0
                val calculatedCurrent = (item.initialQuantity - totalBookedQty).coerceAtLeast(0)
                if (item.currentQuantity != calculatedCurrent) {
                    val oldQty = item.currentQuantity
                    inventoryDao.updateCurrentQuantity(item.id, calculatedCurrent)
                    val updated = item.copy(currentQuantity = calculatedCurrent)
                    firestoreSyncManager.saveInventoryItem(updated)
                    if (context != null) {
                        checkAndNotifyLowStock(context, oldQty, updated)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in recalculateAllStock: ${e.message}", e)
        }
    }

    /**
     * Computes live booked demand across active CropRecords and GardenPlanningEntries
     * for each inventory item, returning net units remaining after demand and any shortage.
     */
    suspend fun computeDemandByItemId(
        db: AppDatabase,
        items: List<InventoryItem>
    ): Map<Long, InventoryDemandSummary> = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext emptyMap()
        try {
            val inventoryDao = db.inventoryDao()
            val allRecords = db.cropRecordDao().getAllRecordsList()
            val deductibleRecords = allRecords.filter { isStockDeductible(it) }

            val allGardenEntries = db.gardenPlanningDao().getAllEntriesList()
            val activeGardenEntries = allGardenEntries.filter { entry ->
                !entry.paymentStatus.contains("cancel", ignoreCase = true) &&
                    !entry.paymentStatus.contains("draft", ignoreCase = true)
            }

            val bookedUnitsByItemId = mutableMapOf<Long, Int>()
            val activeBookingCountByItemId = mutableMapOf<Long, Int>()

            for (record in deductibleRecords) {
                val matched = findMatchingInventoryItem(inventoryDao, record, preloadedItems = items)
                if (matched != null) {
                    val qty = record.quantity.coerceAtLeast(0)
                    bookedUnitsByItemId[matched.id] = (bookedUnitsByItemId[matched.id] ?: 0) + qty
                    activeBookingCountByItemId[matched.id] = (activeBookingCountByItemId[matched.id] ?: 0) + 1
                }
            }

            for (entry in activeGardenEntries) {
                if (entry.plantVariety.isBlank() && entry.rootStock.isBlank()) continue
                val matched = findMatchingInventoryItem(
                    inventoryDao = inventoryDao,
                    serviceType = normalizeCategory("Garden Planning"),
                    plantVariety = entry.plantVariety,
                    rootstock = entry.rootStock,
                    notes = entry.notes,
                    preloadedItems = items
                )
                if (matched != null) {
                    val demandUnits = (entry.totalKanalArea * entry.plantsPerKanal).toInt().coerceAtLeast(0)
                    if (demandUnits > 0) {
                        bookedUnitsByItemId[matched.id] = (bookedUnitsByItemId[matched.id] ?: 0) + demandUnits
                        activeBookingCountByItemId[matched.id] = (activeBookingCountByItemId[matched.id] ?: 0) + 1
                    }
                }
            }

            items.associate { item ->
                val booked = bookedUnitsByItemId[item.id] ?: 0
                val count = activeBookingCountByItemId[item.id] ?: 0
                val netAfterDemand = item.initialQuantity - booked
                val shortageUnits = (booked - item.initialQuantity).coerceAtLeast(0)
                item.id to InventoryDemandSummary(
                    bookedUnits = booked,
                    activeBookingCount = count,
                    netAfterDemand = netAfterDemand,
                    shortageUnits = shortageUnits
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in computeDemandByItemId: ${e.message}", e)
            emptyMap()
        }
    }
}
