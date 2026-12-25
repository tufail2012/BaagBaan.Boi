package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

val PAYFLOW_CATEGORIES = listOf("Customer", "Supplier", "Worker", "Personal")
val PAYFLOW_REASON_CHIPS = listOf("Advance", "Nursery", "Transport", "Labour", "Supplies", "Udhaar", "Personal", "Settlement")

object PayFlowTxType {
    const val PAID = "PAID" // Normal payment / expense (non-returnable)
    const val GAVE = "GAVE" // Udhaar Diya / Wapas Lena
    const val GOT = "GOT"   // Wapas Mila / Udhaar recovery
}

@Entity(tableName = "payflow_parties")
data class PayFlowParty(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val category: String = "Customer", // "Customer", "Supplier", "Worker", "Personal"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payflow_transactions",
    indices = [Index(value = ["partyId"])]
)
data class PayFlowTransaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val partyId: String = "",
    val type: String = PayFlowTxType.GAVE, // "PAID", "GAVE", or "GOT"
    val amount: Double = 0.0,
    val reason: String = "",
    val paymentMode: String = "Cash", // "Cash", "mPay", "GPay", "Bank", "Cheque", or custom
    val dateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Aggregated ledger summary for a single [PayFlowParty].
 * [netBalance] = [totalGave] - [totalGot] (PAID transactions NEVER affect netBalance or recoverable Udhaar).
 * - `> 0`: "Wapas Lena" (Recoverable Udhaar)
 * - `< 0`: "You'll Give" (Payable)
 * - `== 0`: "Settled"
 */
data class PayFlowPartySummary(
    val party: PayFlowParty,
    val totalGave: Double,
    val totalGot: Double,
    val netBalance: Double,
    val transactionCount: Int,
    val lastTransactionAt: Long,
    val lastReason: String,
    val totalPaidOut: Double = 0.0
)

data class PayFlowTransactionWithRunningBalance(
    val transaction: PayFlowTransaction,
    val runningBalance: Double
)
