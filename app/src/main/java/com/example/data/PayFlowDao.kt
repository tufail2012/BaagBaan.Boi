package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PayFlowDao {

    @Query("SELECT * FROM payflow_parties ORDER BY updatedAt DESC")
    fun getAllParties(): Flow<List<PayFlowParty>>

    @Query("SELECT * FROM payflow_transactions ORDER BY dateMillis DESC, createdAt DESC")
    fun getAllTransactions(): Flow<List<PayFlowTransaction>>

    @Query("SELECT * FROM payflow_transactions ORDER BY dateMillis DESC, createdAt DESC")
    suspend fun getAllTransactionsList(): List<PayFlowTransaction>

    @Query("SELECT * FROM payflow_transactions WHERE partyId = :partyId ORDER BY dateMillis DESC, createdAt DESC")
    fun getTransactionsForParty(partyId: String): Flow<List<PayFlowTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParty(party: PayFlowParty)

    @Query("DELETE FROM payflow_parties WHERE id = :partyId")
    suspend fun deletePartyById(partyId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: PayFlowTransaction)

    @Query("DELETE FROM payflow_transactions WHERE id = :txId")
    suspend fun deleteTransactionById(txId: String)

    @Query("DELETE FROM payflow_transactions WHERE partyId = :partyId")
    suspend fun deleteTransactionsForParty(partyId: String)

    @Query("DELETE FROM payflow_parties")
    suspend fun deleteAllParties()

    @Query("DELETE FROM payflow_transactions")
    suspend fun deleteAllTransactions()
}
