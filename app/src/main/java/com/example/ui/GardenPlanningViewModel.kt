package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.GardenPlanningEntry
import com.example.data.GardenPlanningRepository
import com.example.data.VarietyLine
import com.example.data.parseVarietyLines
import com.example.data.serializeVarietyLines
import com.example.data.calculateTotalAmountMultiVariety
import com.example.util.MessageTemplateHelper
import com.example.util.RootstockFilter
import com.example.util.RootstockFilterOption
import com.example.util.SerialNumberUtils
import com.example.util.buildRootstockFilterOptions
import com.example.util.classifyGardenEntry
import com.example.util.matchesRootstockFilter
import com.example.ui.components.BookingConfirmationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GardenPlanningViewModel(
    private val repository: GardenPlanningRepository
) : ViewModel() {

    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    val allEntries: StateFlow<List<GardenPlanningEntry>> = repository.allEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPaymentFilter = MutableStateFlow("All Records")
    val selectedPaymentFilter: StateFlow<String> = _selectedPaymentFilter.asStateFlow()

    private val _selectedRootstockFilter = MutableStateFlow<RootstockFilter>(RootstockFilter.All)
    val selectedRootstockFilter: StateFlow<RootstockFilter> = _selectedRootstockFilter.asStateFlow()

    fun setRootstockFilter(filter: RootstockFilter) {
        _selectedRootstockFilter.value = filter
    }

    private data class ClassifiedGardenEntry(
        val entry: GardenPlanningEntry,
        val rootstockClassifications: Set<RootstockFilter>
    )

    private val classifiedAllEntries: StateFlow<List<ClassifiedGardenEntry>> = allEntries
        .map { entries ->
            entries.map { entry ->
                ClassifiedGardenEntry(
                    entry = entry,
                    rootstockClassifications = classifyGardenEntry(entry)
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rootstockFilterOptions: StateFlow<List<RootstockFilterOption>> = classifiedAllEntries
        .map { classified ->
            buildRootstockFilterOptions(classified.map { it.rootstockClassifications })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredEntries: StateFlow<List<GardenPlanningEntry>> = combine(
        classifiedAllEntries,
        _searchQuery,
        _selectedPaymentFilter,
        _selectedRootstockFilter
    ) { classifiedEntries, query, paymentFilter, rootstockFilter ->
        var result = classifiedEntries
        if (query.isNotBlank()) {
            val q = query.lowercase(Locale.getDefault())
            result = result.filter { (it, _) ->
                it.farmerName.lowercase(Locale.getDefault()).contains(q) ||
                        it.serialNumber.lowercase(Locale.getDefault()).contains(q) ||
                        it.contactNumber.lowercase(Locale.getDefault()).contains(q) ||
                        it.farmerAddress.lowercase(Locale.getDefault()).contains(q)
            }
        }
        val paymentFiltered = when (paymentFilter) {
            "Pending" -> result.filter { (it, _) -> it.paymentStatus == "Pending" || it.paymentStatus == "Unpaid" }
            "Advance Paid" -> result.filter { (it, _) -> it.paymentStatus == "Advance Paid" }
            "Fully Paid" -> result.filter { (it, _) -> it.paymentStatus == "Fully Paid" }
            "Payments Cleared" -> result.filter { (it, _) -> it.paymentStatus == "Fully Paid" }
            "Payments Pending" -> result.filter { (it, _) -> it.paymentStatus != "Fully Paid" }
            else -> result
        }
        val rootstockFiltered = paymentFiltered.filter { (_, classifications) ->
            matchesRootstockFilter(classifications, rootstockFilter)
        }
        rootstockFiltered.map { it.entry }.sortedWith(SerialNumberUtils.gardenEntryComparator)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setPaymentFilter(filter: String) {
        _selectedPaymentFilter.value = filter
    }

    val editingEntryId = MutableStateFlow<Long?>(null)

    val serialNumber = MutableStateFlow("")
    val isSerialLocked = MutableStateFlow(false)

    fun lockSerialNumber() {
        isSerialLocked.value = true
    }

    fun updateSerialNumber(newSerial: String) {
        if (!isSerialLocked.value) {
            serialNumber.value = newSerial
        }
    }
    val farmerName = MutableStateFlow("")
    val farmerAddress = MutableStateFlow("")
    val contactNumber = MutableStateFlow("")
    val totalKanalArea = MutableStateFlow("")
    val plantsPerKanal = MutableStateFlow("")
    val totalPlants = MutableStateFlow("")
    val costPerPlant = MutableStateFlow("")
    val plantVariety = MutableStateFlow("")
    val rootStock = MutableStateFlow("")
    val feathers = MutableStateFlow("")
    val saplingAge = MutableStateFlow("1 Year")
    val plantOrigin = MutableStateFlow("Local Plants")
    val amountPaid = MutableStateFlow("0")
    val paymentStatus = MutableStateFlow("Pending")
    val bookingDate = MutableStateFlow(dateFormatter.format(Date()))
    val expectedDelivery = MutableStateFlow(dateFormatter.format(Date()))
    val notes = MutableStateFlow("")
    val selectedTemplate = MutableStateFlow("Booking Confirmation")
    val userMessage = MutableStateFlow<String?>(null)
    val selectedTabIndex = MutableStateFlow(0)

    val varietyLines = MutableStateFlow<List<VarietyLine>>(emptyList())
    val isMultiVarietyEnabled = MutableStateFlow(false)

    fun enableMultiVariety(initialLines: List<VarietyLine>? = null) {
        val lines = if (!initialLines.isNullOrEmpty()) {
            initialLines
        } else {
            val currentArea = totalKanalArea.value.toDoubleOrNull() ?: 0.0
            val currentDensity = plantsPerKanal.value.toIntOrNull() ?: 0
            val currentQty = totalPlants.value.toIntOrNull()
                ?: ((totalKanalArea.value.toDoubleOrNull() ?: 0.0) * (plantsPerKanal.value.toDoubleOrNull() ?: 0.0)).toInt().let { if (it > 0) it else 0 }
            val currentPrice = costPerPlant.value.toDoubleOrNull() ?: 0.0
            val currentVar = plantVariety.value.ifBlank { "" }
            val currentRs = rootStock.value
            val currentF = feathers.value
            val currentAge = saplingAge.value.trim()
            listOf(
                VarietyLine(
                    variety = currentVar,
                    rootstock = currentRs,
                    feathers = currentF,
                    saplingAge = currentAge,
                    kanalArea = currentArea,
                    plantsPerKanal = currentDensity,
                    totalPlants = currentQty,
                    unitPrice = currentPrice,
                    quantity = currentQty
                ),
                VarietyLine(
                    variety = "",
                    rootstock = currentRs,
                    feathers = "",
                    saplingAge = currentAge,
                    kanalArea = 0.0,
                    plantsPerKanal = currentDensity,
                    totalPlants = 0,
                    unitPrice = currentPrice,
                    quantity = 0
                )
            )
        }
        isMultiVarietyEnabled.value = true
        varietyLines.value = lines
        recalculatePaymentStatus()
    }

    fun disableMultiVariety() {
        isMultiVarietyEnabled.value = false
        varietyLines.value = emptyList()
        recalculatePaymentStatus()
    }

    fun clearVarietyLines() {
        disableMultiVariety()
    }

    fun addVarietyLine(
        line: VarietyLine = VarietyLine(
            variety = "",
            rootstock = rootStock.value,
            feathers = "",
            saplingAge = saplingAge.value.trim(),
            kanalArea = 0.0,
            plantsPerKanal = plantsPerKanal.value.toIntOrNull() ?: 0,
            totalPlants = 0,
            unitPrice = costPerPlant.value.toDoubleOrNull() ?: 0.0,
            quantity = 0
        )
    ) {
        val updated = varietyLines.value + line
        varietyLines.value = updated
        isMultiVarietyEnabled.value = true
        recalculatePaymentStatus()
    }

    fun updateVarietyLine(index: Int, line: VarietyLine) {
        if (index in varietyLines.value.indices) {
            val updated = varietyLines.value.toMutableList()
            updated[index] = line
            varietyLines.value = updated
            recalculatePaymentStatus()
        }
    }

    fun removeVarietyLine(index: Int) {
        if (index in varietyLines.value.indices) {
            val updated = varietyLines.value.toMutableList()
            updated.removeAt(index)
            varietyLines.value = updated
            if (updated.isEmpty()) {
                isMultiVarietyEnabled.value = false
            }
            recalculatePaymentStatus()
        }
    }

    fun resetToNewEntry() {
        selectedTabIndex.value = 0
    }

    init {
        // Auto-generate initial serial number
        viewModelScope.launch {
            allEntries.collect { entries ->
                if (editingEntryId.value == null && serialNumber.value.isBlank()) {
                    serialNumber.value = generateNextSerialNumber("GP-01", entries)
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun calculateTotalCost(): Double {
        if (varietyLines.value.isNotEmpty()) {
            return calculateTotalAmountMultiVariety(varietyLines.value)
        }
        val count = totalPlants.value.toDoubleOrNull() ?: ((totalKanalArea.value.toDoubleOrNull() ?: 0.0) * (plantsPerKanal.value.toDoubleOrNull() ?: 0.0))
        val cost = costPerPlant.value.toDoubleOrNull() ?: 0.0
        return count * cost
    }

    fun calculateAmountPaid(): Double {
        return amountPaid.value.toDoubleOrNull() ?: 0.0
    }

    fun calculateRemainingBalance(): Double {
        return (calculateTotalCost() - calculateAmountPaid()).coerceAtLeast(0.0)
    }

    fun recalculatePaymentStatus() {
        val paid = amountPaid.value.toDoubleOrNull() ?: 0.0
        val total = calculateTotalCost()
        if (paid <= 0.0) {
            paymentStatus.value = "Pending"
        } else if (total > 0.0 && paid >= total) {
            paymentStatus.value = "Fully Paid"
        } else if (total <= 0.0 && paid > 0.0) {
            paymentStatus.value = "Fully Paid"
        } else {
            paymentStatus.value = "Advance Paid"
        }
    }

    fun onAmountPaidChanged(newAmount: String) {
        amountPaid.value = newAmount
        recalculatePaymentStatus()
    }

    fun onPaymentStatusSelected(status: String) {
        paymentStatus.value = status
        val total = calculateTotalCost()
        when (status) {
            "Pending" -> amountPaid.value = "0"
            "Fully Paid" -> amountPaid.value = if (total > 0 && total % 1.0 == 0.0) total.toLong().toString() else if (total > 0) total.toString() else "0"
            "Advance Paid" -> {
                val currentPaid = amountPaid.value.toDoubleOrNull() ?: 0.0
                if (currentPaid <= 0.0 || (total > 0 && currentPaid >= total)) {
                    val half = total / 2.0
                    amountPaid.value = if (half > 0 && half % 1.0 == 0.0) half.toLong().toString() else if (half > 0) half.toString() else "0"
                }
            }
        }
    }

    fun generateNextSerialNumber(currentSerial: String, existingEntries: List<GardenPlanningEntry>): String {
        val rawSerial = currentSerial.trim()
        var prefix = ""
        var currentDigitsStr: String? = null

        if (rawSerial.isNotBlank()) {
            val regex = Regex("""^(.*?)(\d+)$""")
            val match = regex.find(rawSerial)
            if (match != null) {
                prefix = match.groupValues[1]
                currentDigitsStr = match.groupValues[2]
                if (!prefix.endsWith("-") && prefix.isNotBlank()) {
                    prefix = "$prefix-"
                }
            } else {
                prefix = if (rawSerial.endsWith("-")) rawSerial else "$rawSerial-"
            }
        }

        if (prefix.isBlank() || prefix == "-") {
            prefix = "GP-"
        }

        val cleanPrefix = prefix.trim()
        var maxVal = 0L
        var maxDigitLen = currentDigitsStr?.length ?: 2

        currentDigitsStr?.toLongOrNull()?.let { inputVal ->
            if (inputVal > maxVal) {
                maxVal = inputVal
            }
        }

        existingEntries.forEach { entry ->
            val recSerial = entry.serialNumber.trim()
            if (recSerial.isBlank()) return@forEach

            val recRegex = Regex("""^(${Regex.escape(cleanPrefix)})(\d+)$""", RegexOption.IGNORE_CASE)
            val recMatch = recRegex.find(recSerial)
            if (recMatch != null) {
                val digitsPart = recMatch.groupValues[2]
                val numVal = digitsPart.toLongOrNull()
                if (numVal != null) {
                    if (numVal > maxVal) maxVal = numVal
                    if (digitsPart.length > maxDigitLen) maxDigitLen = digitsPart.length
                }
            } else if (recSerial.startsWith(cleanPrefix, ignoreCase = true)) {
                val remaining = recSerial.substring(cleanPrefix.length).trim()
                val digitsOnly = remaining.takeWhile { it.isDigit() }
                if (digitsOnly.isNotEmpty()) {
                    val numVal = digitsOnly.toLongOrNull()
                    if (numVal != null) {
                        if (numVal > maxVal) maxVal = numVal
                        if (digitsOnly.length > maxDigitLen) maxDigitLen = digitsOnly.length
                    }
                }
            }
        }

        val nextVal = maxVal + 1
        val formattedDigits = "%0${maxDigitLen}d".format(nextVal)
        return "$prefix$formattedDigits"
    }

    fun resetSerialNumber() {
        isSerialLocked.value = false
        serialNumber.value = generateNextSerialNumber("GP-01", allEntries.value)
    }

    fun loadEntryForEdit(entry: GardenPlanningEntry) {
        editingEntryId.value = entry.id
        isSerialLocked.value = true
        serialNumber.value = entry.serialNumber
        farmerName.value = entry.farmerName
        farmerAddress.value = entry.farmerAddress
        contactNumber.value = entry.contactNumber
        totalKanalArea.value = if (entry.totalKanalArea > 0) entry.totalKanalArea.toString() else ""
        plantsPerKanal.value = if (entry.plantsPerKanal > 0) entry.plantsPerKanal.toString() else ""
        val parsedLines = parseVarietyLines(entry.varietyLinesJson)
        if (parsedLines.isNotEmpty()) {
            varietyLines.value = parsedLines
            isMultiVarietyEnabled.value = true
            totalPlants.value = parsedLines.sumOf { it.quantity }.toString()
        } else {
            varietyLines.value = emptyList()
            isMultiVarietyEnabled.value = false
            totalPlants.value = when {
                entry.totalKanalArea > 0 && entry.plantsPerKanal > 0 ->
                    Math.round(entry.totalKanalArea * entry.plantsPerKanal).toInt().toString()
                entry.costPerPlant > 0 && entry.totalCost > 0 ->
                    Math.round(entry.totalCost / entry.costPerPlant).toInt().toString()
                else -> ""
            }
        }
        costPerPlant.value = if (entry.costPerPlant > 0) entry.costPerPlant.toString() else ""
        plantVariety.value = entry.plantVariety
        rootStock.value = entry.rootStock
        feathers.value = entry.feathers
        saplingAge.value = entry.saplingAge.ifBlank { "1 Year" }
        plantOrigin.value = entry.plantOrigin.ifBlank { "Local Plants" }
        val paidVal = if (entry.amountPaid > 0) entry.amountPaid else if (entry.paymentStatus == "Fully Paid") entry.totalCost else 0.0
        amountPaid.value = if (paidVal > 0) {
            if (paidVal % 1.0 == 0.0) paidVal.toLong().toString() else paidVal.toString()
        } else "0"
        paymentStatus.value = entry.paymentStatus
        bookingDate.value = entry.bookingDate.ifBlank { dateFormatter.format(Date()) }
        expectedDelivery.value = entry.expectedDelivery.ifBlank { dateFormatter.format(Date()) }
        notes.value = entry.notes
        selectedTabIndex.value = 0
    }

    fun prefillRepeatEntry(entry: GardenPlanningEntry) {
        clearForm()
        farmerName.value = entry.farmerName
        farmerAddress.value = entry.farmerAddress
        contactNumber.value = entry.contactNumber
        plantVariety.value = entry.plantVariety
        rootStock.value = entry.rootStock
        feathers.value = entry.feathers
        saplingAge.value = entry.saplingAge.ifBlank { "1 Year" }
        plantOrigin.value = entry.plantOrigin.ifBlank { "Local Plants" }
        resetSerialNumber()
    }

    fun clearForm() {
        editingEntryId.value = null
        isMultiVarietyEnabled.value = false
        varietyLines.value = emptyList()
        farmerName.value = ""
        farmerAddress.value = ""
        contactNumber.value = ""
        totalKanalArea.value = ""
        plantsPerKanal.value = ""
        totalPlants.value = ""
        costPerPlant.value = ""
        plantVariety.value = ""
        rootStock.value = ""
        feathers.value = ""
        saplingAge.value = "1 Year"
        plantOrigin.value = "Local Plants"
        amountPaid.value = "0"
        paymentStatus.value = "Pending"
        bookingDate.value = dateFormatter.format(Date())
        expectedDelivery.value = dateFormatter.format(Date())
        notes.value = ""
        resetSerialNumber()
    }

    suspend fun saveEntrySync(onSuccess: ((GardenPlanningEntry) -> Unit)? = null): Boolean {
        if (farmerName.value.isBlank()) {
            userMessage.value = "Farmer Name is required"
            return false
        }

        val vLines = varietyLines.value
        val isMulti = vLines.isNotEmpty()
        val area = totalKanalArea.value.toDoubleOrNull() ?: 0.0
        val plants = plantsPerKanal.value.toDoubleOrNull()?.toInt() ?: plantsPerKanal.value.toIntOrNull() ?: 0
        val cost = costPerPlant.value.toDoubleOrNull() ?: 0.0
        val calcTotalCost = if (isMulti) {
            calculateTotalAmountMultiVariety(vLines)
        } else {
            val count = totalPlants.value.toDoubleOrNull() ?: (area * plants)
            count * cost
        }
        val paid = amountPaid.value.toDoubleOrNull() ?: 0.0
        val rem = (calcTotalCost - paid).coerceAtLeast(0.0)
        val vLinesJson = if (isMulti) serializeVarietyLines(vLines.filter { it.variety.isNotBlank() || it.quantity > 0 }) else ""
        val primaryVariety = if (isMulti) {
            val nonBlank = vLines.filter { it.variety.isNotBlank() }
            if (nonBlank.isNotEmpty()) nonBlank.joinToString(", ") { it.variety } else plantVariety.value.trim()
        } else {
            plantVariety.value.trim()
        }
        val primaryRootstock = if (isMulti) {
            val nonBlank = vLines.filter { it.rootstock.isNotBlank() }
            if (nonBlank.isNotEmpty()) nonBlank.map { it.rootstock }.distinct().joinToString(", ") else rootStock.value.trim()
        } else {
            rootStock.value.trim()
        }
        val primaryFeathers = if (isMulti) {
            val nonBlank = vLines.filter { it.feathers.isNotBlank() }
            if (nonBlank.isNotEmpty()) nonBlank.map { it.feathers }.distinct().joinToString(", ") else feathers.value.trim()
        } else {
            feathers.value.trim()
        }
        val primarySaplingAge = if (isMulti) {
            val nonBlank = vLines.map { it.saplingAge.trim() }.filter { it.isNotBlank() }.distinct()
            if (nonBlank.isNotEmpty()) nonBlank.joinToString(", ") else saplingAge.value.trim()
        } else {
            saplingAge.value.trim()
        }

        val sn = serialNumber.value.ifBlank { generateNextSerialNumber("GP-01", allEntries.value) }
        val editingId = editingEntryId.value
        val existingEntry = if (editingId != null) {
            repository.getEntryByIdSync(editingId) ?: allEntries.value.firstOrNull { it.id == editingId }
        } else null

        val entry = GardenPlanningEntry(
            id = editingId ?: 0L,
            serialNumber = sn,
            farmerName = farmerName.value.trim(),
            farmerAddress = farmerAddress.value.trim(),
            contactNumber = contactNumber.value.trim(),
            totalKanalArea = area,
            plantsPerKanal = plants,
            costPerPlant = cost,
            plantVariety = primaryVariety,
            rootStock = primaryRootstock,
            feathers = primaryFeathers,
            saplingAge = primarySaplingAge,
            plantOrigin = plantOrigin.value.trim(),
            totalCost = calcTotalCost,
            amountPaid = paid,
            remainingBalance = rem,
            paymentStatus = paymentStatus.value,
            bookingDate = bookingDate.value,
            expectedDelivery = expectedDelivery.value,
            notes = notes.value.trim(),
            installmentHistoryJson = existingEntry?.installmentHistoryJson ?: "",
            varietyLinesJson = vLinesJson,
            trellisCompleted = existingEntry?.trellisCompleted ?: false,
            trellisCompletedDate = existingEntry?.trellisCompletedDate ?: "",
            timestamp = System.currentTimeMillis()
        )

        try {
            if (entry.id == 0L) {
                repository.insert(entry)
                BookingConfirmationState.show()
            } else {
                repository.update(entry)
                userMessage.value = "Garden Planning Entry Updated Successfully!"
            }
            onSuccess?.invoke(entry)
            clearForm()
            return true
        } catch (e: Exception) {
            userMessage.value = "Error saving entry: ${e.message}"
            return false
        }
    }

    fun updateEntrySync(entry: GardenPlanningEntry) {
        viewModelScope.launch {
            try {
                repository.update(entry)
                userMessage.value = "Entry updated successfully"
            } catch (e: Exception) {
                userMessage.value = "Error updating entry: ${e.message}"
            }
        }
    }

    suspend fun updateEntryAwait(entry: GardenPlanningEntry): Boolean {
        return try {
            repository.update(entry)
            true
        } catch (e: Exception) {
            userMessage.value = "Error updating entry: ${e.message}"
            false
        }
    }

    fun setTrellisCompleted(entry: GardenPlanningEntry, completed: Boolean) {
        val updated = entry.copy(
            trellisCompleted = completed,
            trellisCompletedDate = "",
            timestamp = System.currentTimeMillis()
        )
        viewModelScope.launch {
            try {
                repository.update(updated)
            } catch (e: Exception) {
                userMessage.value = "Error updating trellis status: ${e.message}"
            }
        }
    }

    fun deleteEntry(entry: GardenPlanningEntry) {
        viewModelScope.launch {
            try {
                repository.delete(entry)
                userMessage.value = "Entry deleted"
            } catch (e: Exception) {
                userMessage.value = "Error deleting entry: ${e.message}"
            }
        }
    }

    suspend fun deleteEntryReturningBinId(entry: GardenPlanningEntry): Long? {
        return try {
            repository.deleteReturningBinId(entry)
        } catch (e: Exception) {
            userMessage.value = "Error deleting entry: ${e.message}"
            null
        }
    }

    suspend fun restoreDeletedEntry(entry: GardenPlanningEntry, binId: Long?): Boolean {
        return try {
            repository.restoreDeleted(entry, binId)
            true
        } catch (e: Exception) {
            userMessage.value = "Error restoring entry: ${e.message}"
            false
        }
    }

    fun getGeneratedPreviewMessage(): String {
        val vLines = varietyLines.value
        val isMulti = vLines.isNotEmpty()
        val area = totalKanalArea.value.toDoubleOrNull() ?: 0.0
        val plants = plantsPerKanal.value.toIntOrNull() ?: 0
        val totalPlants = if (isMulti) vLines.sumOf { it.quantity } else (area * plants).toInt().let { if (it > 0) it else (this.totalPlants.value.toIntOrNull() ?: 0) }
        val totalAmount = calculateTotalCost()
        val paid = calculateAmountPaid()
        val rem = calculateRemainingBalance()

        val varietyInfo = if (isMulti) {
            val nonBlank = vLines.filter { it.variety.isNotBlank() }
            val varSummary = if (nonBlank.isNotEmpty()) nonBlank.joinToString(", ") { "${it.variety} (${it.quantity})" } else "Multiple Varieties"
            if (area > 0) "$varSummary • $area Kanals" else varSummary
        } else {
            buildString {
                if (plantVariety.value.isNotBlank()) {
                    append(plantVariety.value.trim())
                    if (rootStock.value.isNotBlank()) {
                        append(" (${rootStock.value.trim()})")
                    }
                    if (area > 0) append(" • ")
                }
                if (area > 0) {
                    append("$area Kanals ($plants/Kanal)")
                }
            }
        }

        return MessageTemplateHelper.generateMessage(
            template = selectedTemplate.value,
            farmerName = farmerName.value,
            contactNumber = contactNumber.value,
            address = farmerAddress.value,
            location = farmerAddress.value,
            serviceCategory = "Garden Planning",
            plantVariety = varietyInfo,
            quantity = totalPlants.toString(),
            totalAmount = totalAmount,
            amountPaid = paid,
            remainingBalance = rem,
            paymentStatus = paymentStatus.value,
            bookingDate = bookingDate.value,
            expectedDelivery = expectedDelivery.value,
            serialNumber = serialNumber.value
        )
    }

    class Factory(private val repository: GardenPlanningRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GardenPlanningViewModel::class.java)) {
                return GardenPlanningViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
