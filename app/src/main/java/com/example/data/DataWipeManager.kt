package com.example.data

import android.content.Context
import android.util.Log
import com.example.util.SafeFirebase
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

enum class WipeDataCategory(
    val title: String,
    val subtitle: String
) {
    BOOKINGS(
        title = "Bookings & Records",
        subtitle = "Local, Imported, Rootstock, Site Visit & Pruning"
    ),
    GARDEN_PLANNING(
        title = "Garden Planning",
        subtitle = "Orchard layout & trellis plans"
    ),
    PAYFLOW(
        title = "PayFlow Ledger",
        subtitle = "Payments, receivables & party threads"
    ),
    ATTENDANCE_PAYROLL(
        title = "Attendance & Payroll",
        subtitle = "Workers, daily attendance & advances"
    ),
    CONTACTS(
        title = "Farmer Contacts",
        subtitle = "Saved farmer directory & CRM profiles"
    ),
    INVENTORY(
        title = "Nursery Inventory",
        subtitle = "Plants, stock levels & SKUs"
    ),
    NOTIFICATIONS_RECYCLE(
        title = "Alerts & Recycle Bin",
        subtitle = "Notifications & deleted item history"
    )
}

data class WipeResult(
    val localCategoriesWiped: Int,
    val cloudCollectionsWiped: Int,
    val cloudAttempted: Boolean = false,
    val cloudPartialFailure: Boolean = false,
    val cloudUnavailable: Boolean = false,
    val errorMessage: String? = null
)

object DataWipeManager {
    private const val TAG = "DataWipeManager"
    private const val BATCH_DELETE_LIMIT = 400L
    private const val MAX_BATCH_ITERATIONS = 250

    suspend fun loadCategoryCounts(db: AppDatabase): Map<WipeDataCategory, Int> =
        withContext(Dispatchers.IO) {
            val bookings = runCatching { db.cropRecordDao().getAllRecordsList().size }.getOrDefault(0)
            val garden = runCatching { db.gardenPlanningDao().getAllEntriesList().size }.getOrDefault(0)
            val payFlow = runCatching {
                db.payFlowDao().getAllParties().first().size +
                    db.payFlowDao().getAllTransactions().first().size
            }.getOrDefault(0)
            val attendance = runCatching {
                db.attendanceDao().getAllWorkersSync().size +
                    db.attendanceDao().getAllAttendanceRecordsSync().size +
                    db.attendanceDao().getAllAdvancePaymentsSync().size
            }.getOrDefault(0)
            val contacts = runCatching { db.farmerContactDao().getAllContactsSync().size }.getOrDefault(0)
            val inventory = runCatching { db.inventoryDao().getAllItemsSync().size }.getOrDefault(0)
            val alertsAndBin = runCatching {
                db.notificationDao().getAllNotifications().first().size +
                    db.recycleBinDao().getAllDeletedItems().first().size
            }.getOrDefault(0)

            mapOf(
                WipeDataCategory.BOOKINGS to bookings,
                WipeDataCategory.GARDEN_PLANNING to garden,
                WipeDataCategory.PAYFLOW to payFlow,
                WipeDataCategory.ATTENDANCE_PAYROLL to attendance,
                WipeDataCategory.CONTACTS to contacts,
                WipeDataCategory.INVENTORY to inventory,
                WipeDataCategory.NOTIFICATIONS_RECYCLE to alertsAndBin
            )
        }

    private suspend fun deleteFirestoreCollection(
        firestore: FirebaseFirestore,
        collectionRef: CollectionReference
    ): Boolean {
        return try {
            var iterations = 0
            while (iterations < MAX_BATCH_ITERATIONS) {
                iterations++
                val snapshot = collectionRef.limit(BATCH_DELETE_LIMIT).get().await()
                if (snapshot.isEmpty) {
                    return true
                }
                val batch = firestore.batch()
                snapshot.documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
                batch.commit().await()
                if (snapshot.size() < BATCH_DELETE_LIMIT.toInt()) {
                    return true
                }
            }
            Log.w(TAG, "Reached max batch iterations deleting ${collectionRef.path}")
            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to delete Firestore collection ${collectionRef.path}: ${e.message}")
            false
        }
    }

    suspend fun executePermanentWipe(
        context: Context,
        db: AppDatabase,
        selectedCategories: Set<WipeDataCategory>,
        alsoDeleteCloud: Boolean = true
    ): WipeResult = withContext(Dispatchers.IO) {
        if (selectedCategories.isEmpty()) {
            return@withContext WipeResult(
                localCategoriesWiped = 0,
                cloudCollectionsWiped = 0
            )
        }

        // Suppress accidental re-upload syncs while clearing records.
        val uid = SafeFirebase.auth?.currentUser?.uid
        val firestore = SafeFirebase.db
        val canWipeCloud = alsoDeleteCloud && !uid.isNullOrBlank() && firestore != null
        var cloudCollectionsWiped = 0
        var cloudPartialFailure = false
        val cloudUnavailable = alsoDeleteCloud && !canWipeCloud

        var localCategoriesWiped = 0
        val errors = mutableListOf<String>()

        for (category in selectedCategories) {
            try {
                // 1. Delete local Room data
                when (category) {
                    WipeDataCategory.BOOKINGS -> {
                        db.cropRecordDao().deleteAll()
                    }
                    WipeDataCategory.GARDEN_PLANNING -> {
                        db.gardenPlanningDao().deleteAll()
                    }
                    WipeDataCategory.PAYFLOW -> {
                        db.payFlowDao().deleteAllTransactions()
                        db.payFlowDao().deleteAllParties()
                    }
                    WipeDataCategory.ATTENDANCE_PAYROLL -> {
                        db.attendanceDao().deleteAllAdvancePayments()
                        db.attendanceDao().deleteAllAttendance()
                        db.attendanceDao().deleteAllWorkers()
                    }
                    WipeDataCategory.CONTACTS -> {
                        db.farmerContactDao().deleteAll()
                    }
                    WipeDataCategory.INVENTORY -> {
                        db.inventoryDao().deleteAll()
                    }
                    WipeDataCategory.NOTIFICATIONS_RECYCLE -> {
                        db.notificationDao().deleteAllNotifications()
                        db.recycleBinDao().deleteAll()
                    }
                }
                localCategoriesWiped++

                // 2. Delete matching owner-scoped Firestore subcollections under users/{uid}/
                if (canWipeCloud && firestore != null && !uid.isNullOrBlank()) {
                    val userDoc = firestore.collection(FirestoreSyncManager.COLLECTION_USERS).document(uid)
                    val collections = when (category) {
                        WipeDataCategory.BOOKINGS -> listOf(FirestoreSyncManager.COLLECTION_CROP_RECORDS)
                        WipeDataCategory.GARDEN_PLANNING -> listOf(FirestoreSyncManager.COLLECTION_GARDEN_PLANNING)
                        WipeDataCategory.PAYFLOW -> listOf(
                            PayFlowRepository.COLLECTION_TRANSACTIONS,
                            PayFlowRepository.COLLECTION_PARTIES
                        )
                        WipeDataCategory.ATTENDANCE_PAYROLL -> listOf(
                            FirestoreSyncManager.COLLECTION_ADVANCE,
                            FirestoreSyncManager.COLLECTION_ATTENDANCE,
                            FirestoreSyncManager.COLLECTION_WORKERS
                        )
                        WipeDataCategory.CONTACTS -> listOf(FirestoreSyncManager.COLLECTION_CONTACTS)
                        WipeDataCategory.INVENTORY -> listOf(FirestoreSyncManager.COLLECTION_INVENTORY)
                        WipeDataCategory.NOTIFICATIONS_RECYCLE -> listOf(FirestoreSyncManager.COLLECTION_RECYCLE_BIN)
                    }
                    for (colName in collections) {
                        val ok = deleteFirestoreCollection(firestore, userDoc.collection(colName))
                        if (ok) {
                            cloudCollectionsWiped++
                        } else {
                            cloudPartialFailure = true
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error wiping category ${category.name}: ${e.message}", e)
                errors.add("${category.title}: ${e.message ?: "Unknown error"}")
            }
        }

        // Clear any leftover local notification badges if alerts were wiped
        if (WipeDataCategory.NOTIFICATIONS_RECYCLE in selectedCategories) {
            runCatching {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                nm?.cancelAll()
            }
        }

        WipeResult(
            localCategoriesWiped = localCategoriesWiped,
            cloudCollectionsWiped = cloudCollectionsWiped,
            cloudAttempted = alsoDeleteCloud,
            cloudPartialFailure = cloudPartialFailure,
            cloudUnavailable = cloudUnavailable,
            errorMessage = errors.takeIf { it.isNotEmpty() }?.joinToString("\n")
        )
    }
}
