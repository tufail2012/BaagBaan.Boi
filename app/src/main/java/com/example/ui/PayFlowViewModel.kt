package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PayFlowParty
import com.example.data.PayFlowPartySummary
import com.example.data.PayFlowRepository
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTransactionWithRunningBalance
import com.example.data.PayFlowTxType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class PayFlowViewModel(
    private val repository: PayFlowRepository
) : ViewModel() {

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val allParties: StateFlow<List<PayFlowParty>> = repository.allParties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<PayFlowTransaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val partySummaries: StateFlow<List<PayFlowPartySummary>> = combine(
        repository.allParties,
        repository.allTransactions
    ) { parties, transactions ->
        val txByParty = transactions.groupBy { it.partyId }
        parties.map { party ->
            val partyTxs = txByParty[party.id].orEmpty()
            var totalPaidOut = 0.0
            var totalGave = 0.0
            var totalGot = 0.0
            for (tx in partyTxs) {
                when (tx.type.uppercase()) {
                    PayFlowTxType.GOT -> totalGot += tx.amount
                    PayFlowTxType.PAID -> totalPaidOut += tx.amount
                    else -> totalGave += tx.amount
                }
            }
            val latestTx = partyTxs.maxWithOrNull(
                compareBy<PayFlowTransaction> { it.dateMillis }.thenBy { it.createdAt }
            )
            PayFlowPartySummary(
                party = party,
                totalGave = totalGave,
                totalGot = totalGot,
                netBalance = totalGave - totalGot,
                transactionCount = partyTxs.size,
                lastTransactionAt = latestTx?.dateMillis ?: party.updatedAt,
                lastReason = latestTx?.reason?.takeIf { it.isNotBlank() }
                    ?: when {
                        latestTx == null -> ""
                        latestTx.type.equals(PayFlowTxType.GOT, ignoreCase = true) -> "Received"
                        latestTx.type.equals(PayFlowTxType.PAID, ignoreCase = true) -> "Paid Out"
                        else -> "Lent"
                    },
                totalPaidOut = totalPaidOut
            )
        }.sortedByDescending { it.lastTransactionAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paidTransactionsFlow: StateFlow<List<PayFlowTransaction>> = repository.allTransactions
        .map { list ->
            list.filter { it.type.equals(PayFlowTxType.PAID, ignoreCase = true) }
                .sortedWith(
                    compareByDescending<PayFlowTransaction> { it.dateMillis }
                        .thenByDescending { it.createdAt }
                )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val udhaarPartySummariesFlow: StateFlow<List<PayFlowPartySummary>> = combine(
        repository.allParties,
        repository.allTransactions
    ) { parties, transactions ->
        val udhaarTxByParty = transactions
            .filter { !it.type.equals(PayFlowTxType.PAID, ignoreCase = true) }
            .groupBy { it.partyId }
        parties.mapNotNull { party ->
            val partyTxs = udhaarTxByParty[party.id].orEmpty()
            if (partyTxs.isEmpty()) return@mapNotNull null
            var totalGave = 0.0
            var totalGot = 0.0
            for (tx in partyTxs) {
                if (tx.type.equals(PayFlowTxType.GOT, ignoreCase = true)) {
                    totalGot += tx.amount
                } else {
                    totalGave += tx.amount
                }
            }
            val latestTx = partyTxs.maxWithOrNull(
                compareBy<PayFlowTransaction> { it.dateMillis }.thenBy { it.createdAt }
            )
            PayFlowPartySummary(
                party = party,
                totalGave = totalGave,
                totalGot = totalGot,
                netBalance = totalGave - totalGot,
                transactionCount = partyTxs.size,
                lastTransactionAt = latestTx?.dateMillis ?: party.updatedAt,
                lastReason = latestTx?.reason?.takeIf { it.isNotBlank() }
                    ?: if (latestTx?.type.equals(PayFlowTxType.GOT, ignoreCase = true) == true) {
                        "Received"
                    } else {
                        "Lent"
                    },
                totalPaidOut = 0.0
            )
        }.sortedByDescending { it.lastTransactionAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalToReceive: StateFlow<Double> = udhaarPartySummariesFlow
        .map { list -> list.filter { it.netBalance > 0.01 }.sumOf { it.netBalance } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalRecoverableUdhaarFlow: StateFlow<Double> = totalToReceive

    val totalToPay: StateFlow<Double> = udhaarPartySummariesFlow
        .map { list -> list.filter { it.netBalance < -0.01 }.sumOf { -it.netBalance } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalGaveAll: StateFlow<Double> = allTransactions
        .map { list -> list.filter { it.type.equals(PayFlowTxType.GAVE, ignoreCase = true) }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalUdhaarGaveFlow: StateFlow<Double> = totalGaveAll

    val totalGotAll: StateFlow<Double> = allTransactions
        .map { list -> list.filter { it.type.equals(PayFlowTxType.GOT, ignoreCase = true) }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalUdhaarGotFlow: StateFlow<Double> = totalGotAll

    val totalPaidOutFlow: StateFlow<Double> = paidTransactionsFlow
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        refreshFromCloud()
    }

    fun refreshFromCloud() {
        viewModelScope.launch(Dispatchers.IO) {
            _isSyncing.value = true
            try {
                repository.syncFromCloud()
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun transactionsWithRunningBalance(partyId: String): Flow<List<PayFlowTransactionWithRunningBalance>> {
        return repository.getTransactionsForParty(partyId).map { txs ->
            val ascending = txs.sortedWith(
                compareBy<PayFlowTransaction> { it.dateMillis }.thenBy { it.createdAt }
            )
            var running = 0.0
            val withBalance = ascending.map { tx ->
                running += when (tx.type.uppercase()) {
                    PayFlowTxType.GOT -> -tx.amount
                    PayFlowTxType.PAID -> 0.0
                    else -> tx.amount
                }
                PayFlowTransactionWithRunningBalance(
                    transaction = tx,
                    runningBalance = running
                )
            }
            withBalance.asReversed()
        }
    }

    fun saveParty(
        existingId: String? = null,
        name: String,
        phone: String,
        address: String,
        category: String,
        notes: String
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return
        val now = System.currentTimeMillis()
        val existingParty = existingId?.let { id -> allParties.value.firstOrNull { it.id == id } }
        val party = PayFlowParty(
            id = existingParty?.id ?: UUID.randomUUID().toString(),
            name = trimmedName,
            phone = phone.trim(),
            address = address.trim(),
            category = category.trim().ifBlank { "Customer" },
            notes = notes.trim(),
            createdAt = existingParty?.createdAt ?: now,
            updatedAt = now
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertParty(party)
        }
    }

    fun deleteParty(partyId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val txIds = allTransactions.value
                .filter { it.partyId == partyId }
                .map { it.id }
            repository.deleteParty(partyId, txIds)
        }
    }

    fun saveTransaction(
        existingId: String? = null,
        partyId: String,
        type: String,
        amount: Double,
        reason: String,
        paymentMode: String,
        dateMillis: Long
    ) {
        if (partyId.isBlank() || amount <= 0.0) return
        val now = System.currentTimeMillis()
        val existingTx = existingId?.let { id -> allTransactions.value.firstOrNull { it.id == id } }
        val normalizedType = when (type.uppercase()) {
            PayFlowTxType.GOT -> PayFlowTxType.GOT
            PayFlowTxType.PAID -> PayFlowTxType.PAID
            else -> PayFlowTxType.GAVE
        }
        val tx = PayFlowTransaction(
            id = existingTx?.id ?: UUID.randomUUID().toString(),
            partyId = partyId,
            type = normalizedType,
            amount = amount,
            reason = reason.trim(),
            paymentMode = paymentMode.trim().ifBlank { "Cash" },
            dateMillis = dateMillis,
            createdAt = existingTx?.createdAt ?: now
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertTransaction(tx)
            // Touch party updatedAt so recent ordering stays accurate
            allParties.value.firstOrNull { it.id == partyId }?.let { party ->
                repository.upsertParty(party.copy(updatedAt = maxOf(party.updatedAt, dateMillis, now)))
            }
        }
    }

    fun saveTransactionWithPayeeName(
        existingTxId: String? = null,
        existingPartyId: String? = null,
        payeeName: String,
        payeePhone: String = "",
        defaultCategory: String = "Other",
        type: String,
        amount: Double,
        reason: String,
        paymentMode: String,
        dateMillis: Long
    ) {
        val trimmedName = payeeName.trim()
        if (trimmedName.isBlank() || amount <= 0.0) return
        val now = System.currentTimeMillis()
        val normalizedType = when (type.uppercase()) {
            PayFlowTxType.GOT -> PayFlowTxType.GOT
            PayFlowTxType.PAID -> PayFlowTxType.PAID
            else -> PayFlowTxType.GAVE
        }
        val normalizedPhoneKey = payeePhone.filter { it.isDigit() }.takeLast(10)
        viewModelScope.launch(Dispatchers.IO) {
            val resolvedParty = existingPartyId
                ?.takeIf { it.isNotBlank() }
                ?.let { id -> allParties.value.firstOrNull { it.id == id } }
                ?: allParties.value.firstOrNull { party ->
                    party.name.trim().equals(trimmedName, ignoreCase = true) ||
                        (normalizedPhoneKey.length >= 7 &&
                            party.phone.filter { it.isDigit() }.takeLast(10) == normalizedPhoneKey)
                }

            val partyToUse = if (resolvedParty != null) {
                resolvedParty.copy(
                    phone = resolvedParty.phone.ifBlank { payeePhone.trim() },
                    updatedAt = maxOf(resolvedParty.updatedAt, dateMillis, now)
                )
            } else {
                PayFlowParty(
                    id = UUID.randomUUID().toString(),
                    name = trimmedName,
                    phone = payeePhone.trim(),
                    address = "",
                    category = defaultCategory.trim().ifBlank { "Other" },
                    notes = "",
                    createdAt = now,
                    updatedAt = maxOf(dateMillis, now)
                )
            }
            repository.upsertParty(partyToUse)

            val existingTx = existingTxId?.let { id -> allTransactions.value.firstOrNull { it.id == id } }
            val tx = PayFlowTransaction(
                id = existingTx?.id ?: UUID.randomUUID().toString(),
                partyId = partyToUse.id,
                type = normalizedType,
                amount = amount,
                reason = reason.trim(),
                paymentMode = paymentMode.trim().ifBlank { "Cash" },
                dateMillis = dateMillis,
                createdAt = existingTx?.createdAt ?: now
            )
            repository.upsertTransaction(tx)
        }
    }

    fun deleteTransaction(txId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(txId)
        }
    }
}

class PayFlowViewModelFactory(
    private val repository: PayFlowRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PayFlowViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PayFlowViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
