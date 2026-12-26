package com.example.data

import com.example.util.SerialNumberUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class CropRecordRepository(
    private val dao: CropRecordDao,
    private val farmerContactDao: FarmerContactDao? = null,
    private val recycleBinDao: RecycleBinDao? = null,
    private val inventoryDao: InventoryDao? = null,
    private val firestoreSyncManager: FirestoreSyncManager = FirestoreSyncManager(),
    private val context: android.content.Context? = null
) {
    val allRecords: Flow<List<CropRecord>> = dao.getAllRecords().map { list ->
        list.sortedWith(SerialNumberUtils.cropRecordComparator)
    }
    val recordCount: Flow<Int> = dao.getRecordCount()
    val allInventoryItems: Flow<List<InventoryItem>> = inventoryDao?.getAllItems() ?: kotlinx.coroutines.flow.flowOf(emptyList())

    fun getRecordsByService(serviceType: String): Flow<List<CropRecord>> {
        return dao.getRecordsByService(serviceType).map { list ->
            list.sortedWith(SerialNumberUtils.cropRecordComparator)
        }
    }

    fun searchRecords(query: String): Flow<List<CropRecord>> {
        return dao.searchRecords(query).map { list ->
            list.sortedWith(SerialNumberUtils.cropRecordComparator)
        }
    }

    fun getRecordById(id: Long): Flow<CropRecord?> {
        return dao.getRecordById(id)
    }

    suspend fun getAllRecordsList(): List<CropRecord> {
        return dao.getAllRecordsList().sortedWith(SerialNumberUtils.cropRecordComparator)
    }

    suspend fun validateStockAvailability(record: CropRecord, oldRecord: CropRecord? = null): StockValidationResult {
        if (inventoryDao == null) return StockValidationResult.Success(null, null)
        return InventoryStockManager.validateStock(inventoryDao, record, oldRecord)
    }

    suspend fun insert(record: CropRecord): Long {
        if (inventoryDao != null) {
            val validation = InventoryStockManager.validateStock(inventoryDao, record)
            if (validation is StockValidationResult.InsufficientStock) {
                throw IllegalStateException(validation.errorMessage)
            }
        }

        val insertedId = dao.insertRecord(record)
        val recordToSync = if (record.id == 0L) record.copy(id = insertedId) else record
        firestoreSyncManager.saveCropRecord(recordToSync)
        syncFarmerContactOnSave(recordToSync)
        
        if (inventoryDao != null) {
            InventoryStockManager.applyBookingSave(inventoryDao, firestoreSyncManager, recordToSync, context)
        }
        com.example.widget.PendingPaymentsWidgetUpdater.triggerUpdate()
        return insertedId
    }

    suspend fun update(record: CropRecord, oldRecord: CropRecord? = null) {
        val previousRecord = oldRecord ?: kotlinx.coroutines.withTimeoutOrNull(1000) {
            dao.getRecordById(record.id).firstOrNull()
        }

        if (inventoryDao != null) {
            val validation = InventoryStockManager.validateStock(inventoryDao, record, oldRecord = previousRecord)
            if (validation is StockValidationResult.InsufficientStock) {
                throw IllegalStateException(validation.errorMessage)
            }
        }

        dao.updateRecord(record)
        firestoreSyncManager.saveCropRecord(record)
        syncFarmerContactOnSave(record)

        if (inventoryDao != null) {
            InventoryStockManager.applyBookingUpdate(inventoryDao, firestoreSyncManager, record, previousRecord, context)
        }
        com.example.widget.PendingPaymentsWidgetUpdater.triggerUpdate()
    }

    suspend fun delete(record: CropRecord) {
        deleteReturningBinId(record)
    }

    suspend fun deleteReturningBinId(record: CropRecord): Long? {
        dao.deleteRecord(record)
        firestoreSyncManager.deleteCropRecord(record.id)
        syncFarmerContactOnDelete(record)

        if (inventoryDao != null) {
            InventoryStockManager.applyBookingDelete(inventoryDao, firestoreSyncManager, record, context)
        }
        com.example.widget.PendingPaymentsWidgetUpdater.triggerUpdate()

        return if (recycleBinDao != null) {
            val jsonPayload = RecycleBinConverter.cropRecordToJson(record)
            val binItem = RecycleBinEntity(
                itemType = "BOOKING",
                title = "Booking #${record.serialNumber} - ${record.farmerName.ifBlank { "Farmer" }}",
                subtitle = "${record.serviceType} • Qty: ${record.quantity} • ${record.plantVariety.ifBlank { "Standard" }}",
                jsonPayload = jsonPayload,
                deletedAt = System.currentTimeMillis()
            )
            val insertedId = recycleBinDao.insert(binItem)
            firestoreSyncManager.saveRecycleBinItem(binItem.copy(id = insertedId))
            insertedId
        } else {
            null
        }
    }

    suspend fun restoreDeleted(record: CropRecord, binId: Long?) {
        val restoredId = dao.insertRecord(record)
        val recordToSync = if (record.id == 0L) record.copy(id = restoredId) else record
        firestoreSyncManager.saveCropRecord(recordToSync)
        syncFarmerContactOnSave(recordToSync)
        if (inventoryDao != null) {
            InventoryStockManager.applyBookingSave(inventoryDao, firestoreSyncManager, recordToSync, context)
        }
        if (binId != null && binId > 0L && recycleBinDao != null) {
            recycleBinDao.deleteById(binId)
            firestoreSyncManager.deleteRecycleBinItem(binId)
        }
        com.example.widget.PendingPaymentsWidgetUpdater.triggerUpdate()
    }

    private suspend fun findContact(phone: String, name: String): FarmerContact? {
        if (farmerContactDao == null) return null
        val cleanPhone = phone.filter { it.isDigit() }.takeLast(10)
        if (cleanPhone.isNotEmpty()) {
            val direct = farmerContactDao.getContactByPhone(phone)
            if (direct != null) return direct

            val all = farmerContactDao.getAllContactsSync()
            val match = all.firstOrNull { it.phone.filter { c -> c.isDigit() }.takeLast(10) == cleanPhone }
            if (match != null) return match

            // When phone is present, do NOT fall back to matching by name.
            // Different bookings with identical names but different contact numbers must be separate directory entries.
            return null
        } else if (name.isNotBlank()) {
            return farmerContactDao.getContactByNameWithoutPhone(name.trim())
        }
        return null
    }

    private suspend fun syncFarmerContactOnSave(record: CropRecord) {
        if (farmerContactDao != null && (record.farmerName.isNotBlank() || record.contactNumber.isNotBlank())) {
            val existing = findContact(record.contactNumber, record.farmerName)
            if (existing == null) {
                farmerContactDao.insertContact(
                    FarmerContact(
                        name = record.farmerName.ifBlank { "Farmer" },
                        phone = record.contactNumber,
                        address = record.farmerAddress,
                        category = "Farmer"
                    )
                )
            } else {
                val updated = existing.copy(
                    name = if (record.farmerName.isNotBlank()) record.farmerName else existing.name,
                    phone = if (existing.phone.isBlank() && record.contactNumber.isNotBlank()) record.contactNumber else existing.phone,
                    address = if (record.farmerAddress.isNotBlank()) record.farmerAddress else existing.address
                )
                farmerContactDao.updateContact(updated)
            }
        }
    }

    private suspend fun syncFarmerContactOnDelete(record: CropRecord) {
        if (farmerContactDao != null && (record.contactNumber.isNotBlank() || record.farmerName.isNotBlank())) {
            val cleanPhone = record.contactNumber.filter { it.isDigit() }.takeLast(10)
            val remainingCount = if (cleanPhone.isNotEmpty()) {
                val allRecords = dao.getAllRecordsList()
                allRecords.count { it.contactNumber.filter { c -> c.isDigit() }.takeLast(10) == cleanPhone }
            } else {
                dao.countRecordsByFarmer("", record.farmerName)
            }
            if (remainingCount == 0) {
                val existing = findContact(record.contactNumber, record.farmerName)
                if (existing != null) {
                    farmerContactDao.deleteContactById(existing.id)
                }
            }
        }
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}
