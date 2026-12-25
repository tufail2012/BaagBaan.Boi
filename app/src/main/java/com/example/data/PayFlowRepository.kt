package com.example.data

import android.util.Log
import com.example.util.SafeFirebase
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class PayFlowRepository(
    private val dao: PayFlowDao
) {
    companion object {
        private const val TAG = "PayFlowRepository"
        const val COLLECTION_USERS = "users"
        const val COLLECTION_PARTIES = "payflow_parties"
        const val COLLECTION_TRANSACTIONS = "payflow_transactions"
    }

    val allParties: Flow<List<PayFlowParty>> = dao.getAllParties()
    val allTransactions: Flow<List<PayFlowTransaction>> = dao.getAllTransactions()

    fun getTransactionsForParty(partyId: String): Flow<List<PayFlowTransaction>> =
        dao.getTransactionsForParty(partyId)

    private fun userCollection(name: String): CollectionReference? {
        return try {
            val uid = SafeFirebase.auth?.currentUser?.uid
            val db = SafeFirebase.db
            if (uid.isNullOrBlank() || db == null) null
            else db.collection(COLLECTION_USERS).document(uid).collection(name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firestore unavailable for $name: ${e.message}")
            null
        }
    }

    suspend fun upsertParty(party: PayFlowParty) {
        dao.upsertParty(party)
        try {
            val col = userCollection(COLLECTION_PARTIES) ?: return
            val map = hashMapOf(
                "id" to party.id,
                "name" to party.name,
                "phone" to party.phone,
                "address" to party.address,
                "category" to party.category,
                "notes" to party.notes,
                "createdAt" to party.createdAt,
                "updatedAt" to party.updatedAt
            )
            col.document(party.id).set(map, SetOptions.merge()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Offline or failed syncing party ${party.id}: ${e.message}")
        }
    }

    suspend fun deleteParty(partyId: String, transactionIds: List<String>) {
        dao.deleteTransactionsForParty(partyId)
        dao.deletePartyById(partyId)
        try {
            val txCol = userCollection(COLLECTION_TRANSACTIONS)
            val partyCol = userCollection(COLLECTION_PARTIES)
            if (txCol != null) {
                transactionIds.forEach { txId ->
                    try {
                        txCol.document(txId).delete().await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                    }
                }
                // Best-effort cleanup of any extra cloud transactions for this partyId
                try {
                    val snap = txCol.whereEqualTo("partyId", partyId).get().await()
                    snap.documents.forEach { doc ->
                        try {
                            doc.reference.delete().await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
            partyCol?.document(partyId)?.delete()?.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Offline or failed deleting party $partyId from cloud: ${e.message}")
        }
    }

    suspend fun upsertTransaction(tx: PayFlowTransaction) {
        dao.upsertTransaction(tx)
        try {
            val col = userCollection(COLLECTION_TRANSACTIONS) ?: return
            val map = hashMapOf(
                "id" to tx.id,
                "partyId" to tx.partyId,
                "type" to tx.type,
                "amount" to tx.amount,
                "reason" to tx.reason,
                "paymentMode" to tx.paymentMode,
                "dateMillis" to tx.dateMillis,
                "createdAt" to tx.createdAt
            )
            col.document(tx.id).set(map, SetOptions.merge()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Offline or failed syncing transaction ${tx.id}: ${e.message}")
        }
    }

    suspend fun deleteTransaction(txId: String) {
        dao.deleteTransactionById(txId)
        try {
            userCollection(COLLECTION_TRANSACTIONS)?.document(txId)?.delete()?.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Offline or failed deleting transaction $txId from cloud: ${e.message}")
        }
    }

    suspend fun syncFromCloud() {
        try {
            val partyCol = userCollection(COLLECTION_PARTIES) ?: return
            val txCol = userCollection(COLLECTION_TRANSACTIONS) ?: return

            val partyDocs = partyCol.get().await()
            for (doc in partyDocs.documents) {
                val data = doc.data ?: continue
                val id = (data["id"] as? String)?.takeIf { it.isNotBlank() } ?: doc.id
                val party = PayFlowParty(
                    id = id,
                    name = data["name"] as? String ?: "",
                    phone = data["phone"] as? String ?: "",
                    address = data["address"] as? String ?: "",
                    category = (data["category"] as? String)?.takeIf { it.isNotBlank() } ?: "Customer",
                    notes = data["notes"] as? String ?: "",
                    createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                    updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                )
                dao.upsertParty(party)
            }

            val txDocs = txCol.get().await()
            for (doc in txDocs.documents) {
                val data = doc.data ?: continue
                val id = (data["id"] as? String)?.takeIf { it.isNotBlank() } ?: doc.id
                val tx = PayFlowTransaction(
                    id = id,
                    partyId = data["partyId"] as? String ?: "",
                    type = when ((data["type"] as? String)?.uppercase()) {
                        PayFlowTxType.GOT -> PayFlowTxType.GOT
                        PayFlowTxType.PAID -> PayFlowTxType.PAID
                        else -> PayFlowTxType.GAVE
                    },
                    amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
                    reason = data["reason"] as? String ?: "",
                    paymentMode = (data["paymentMode"] as? String)?.takeIf { it.isNotBlank() } ?: "Cash",
                    dateMillis = (data["dateMillis"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                    createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                )
                if (tx.partyId.isNotBlank()) {
                    dao.upsertTransaction(tx)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Offline or failed pulling PayFlow from cloud: ${e.message}")
        }
    }
}
