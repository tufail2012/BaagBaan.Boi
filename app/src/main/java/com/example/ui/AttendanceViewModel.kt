package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdvancePayment
import com.example.data.AttendanceRecord
import com.example.data.AttendanceRepository
import com.example.data.AttendanceStatus
import com.example.data.Worker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AttendanceViewModel(private val repository: AttendanceRepository) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)

    // Active workers list
    val activeWorkers: StateFlow<List<Worker>> = repository.activeWorkers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Today's date string
    fun getTodayString(): String = dateFormat.format(Date())
    fun getCurrentMonthString(): String = monthFormat.format(Date())

    private val _todayDate = MutableStateFlow(getTodayString())

    // Selected Date for Daily Marking (Default: Today)
    private val _selectedDailyDate = MutableStateFlow(getTodayString())
    val selectedDailyDate: StateFlow<String> = _selectedDailyDate.asStateFlow()

    // Selected Month-Year for Home/Calendar View (Default: Current YYYY-MM)
    private val _selectedMonthYear = MutableStateFlow(monthFormat.format(Date()))
    val selectedMonthYear: StateFlow<String> = _selectedMonthYear.asStateFlow()

    // Selected Worker for Detail/Calendar View
    private val _selectedWorker = MutableStateFlow<Worker?>(null)
    val selectedWorker: StateFlow<Worker?> = _selectedWorker.asStateFlow()

    // User feedback message
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // Attendance records for the selected daily date
    @OptIn(ExperimentalCoroutinesApi::class)
    val attendanceForSelectedDate: StateFlow<List<AttendanceRecord>> = _selectedDailyDate
        .flatMapLatest { date -> repository.getAttendanceForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live attendance records for today (used for Home KPIs and quick status badges)
    @OptIn(ExperimentalCoroutinesApi::class)
    val todayAttendanceRecords: StateFlow<List<AttendanceRecord>> = _todayDate
        .flatMapLatest { date -> repository.getAttendanceForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Attendance records for the selected month (start date: YYYY-MM-01, end date: YYYY-MM-31)
    @OptIn(ExperimentalCoroutinesApi::class)
    val attendanceForSelectedMonth: StateFlow<List<AttendanceRecord>> = _selectedMonthYear
        .flatMapLatest { yearMonth ->
            val startDate = "$yearMonth-01"
            val endDate = "$yearMonth-31"
            repository.getAttendanceInRange(startDate, endDate)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Attendance records for the last 7 days ending today (for 7-day quick strip status dots)
    @OptIn(ExperimentalCoroutinesApi::class)
    val recent7DaysAttendance: StateFlow<List<AttendanceRecord>> = _todayDate
        .flatMapLatest { today ->
            val start = try {
                val cal = Calendar.getInstance()
                cal.time = dateFormat.parse(today) ?: Date()
                cal.add(Calendar.DAY_OF_MONTH, -6)
                dateFormat.format(cal.time)
            } catch (_: Exception) {
                today
            }
            repository.getAttendanceInRange(start, today)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Individual advance payments for the selected worker
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedWorkerAdvancePayments: StateFlow<List<AdvancePayment>> = _selectedWorker
        .flatMapLatest { worker ->
            if (worker != null) {
                repository.getAdvancePaymentsForWorker(worker.workerId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All advance payment records (used for monthly payroll auto-deduction and matrix PDF)
    val allAdvancePayments: StateFlow<List<AdvancePayment>> = repository.getAllAdvancePayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun setSelectedDailyDate(dateStr: String) {
        val today = getTodayString()
        if (dateStr > today) {
            _userMessage.value = "Cannot mark attendance for future dates"
            return
        }
        _selectedDailyDate.value = dateStr
    }

    fun setSelectedMonthYear(monthYearStr: String) {
        _selectedMonthYear.value = monthYearStr
    }

    fun jumpToToday() {
        val today = getTodayString()
        _todayDate.value = today
        _selectedDailyDate.value = today
        _selectedMonthYear.value = getCurrentMonthString()
    }

    fun setSelectedWorker(worker: Worker?) {
        _selectedWorker.value = worker
    }

    fun addWorker(name: String, phoneNumber: String, dailyRate: Double = 0.0, advancePaid: Double = 0.0) {
        if (name.isBlank()) {
            _userMessage.value = "Worker name cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.insertWorker(
                Worker(
                    name = name.trim(),
                    phoneNumber = phoneNumber.trim(),
                    dailyRate = dailyRate,
                    advancePaid = advancePaid,
                    isActive = true
                )
            )
            _userMessage.value = "Worker '${name.trim()}' added successfully"
        }
    }

    fun updateWorker(worker: Worker) {
        viewModelScope.launch {
            repository.updateWorker(worker)
            if (_selectedWorker.value?.workerId == worker.workerId) {
                _selectedWorker.value = worker
            }
            _userMessage.value = "Worker updated"
        }
    }

    fun updateWorkerAdvance(worker: Worker, totalAdvance: Double) {
        viewModelScope.launch {
            val updated = worker.copy(advancePaid = totalAdvance)
            repository.updateWorker(updated)
            if (_selectedWorker.value?.workerId == worker.workerId) {
                _selectedWorker.value = updated
            }
            _userMessage.value = "Advance payment updated for ${worker.name}"
        }
    }

    fun recordAdvancePayment(
        worker: Worker,
        amount: Double,
        date: String,
        note: String = "",
        confirmationMessage: String? = null
    ) {
        if (amount <= 0) {
            _userMessage.value = "Please enter a valid advance amount"
            return
        }
        viewModelScope.launch {
            val effectiveDate = date.ifBlank { getTodayString() }
            repository.insertAdvancePayment(
                AdvancePayment(
                    workerId = worker.workerId,
                    amount = amount,
                    date = effectiveDate,
                    note = note
                )
            )
            val updatedTotal = worker.advancePaid + amount
            val updatedWorker = worker.copy(advancePaid = updatedTotal)
            repository.updateWorker(updatedWorker)
            if (_selectedWorker.value?.workerId == worker.workerId) {
                _selectedWorker.value = updatedWorker
            }
            _userMessage.value = confirmationMessage
                ?: "Advance of ₹${amount.toInt()} recorded for ${worker.name} ($effectiveDate)"
        }
    }

    fun settleWorkerMonthSalary(worker: Worker, netPayable: Double, monthYear: String) {
        if (netPayable <= 0.01) return
        val settlementDate = if (monthYear == getCurrentMonthString()) {
            getTodayString()
        } else {
            val lastDay = try {
                val parts = monthYear.split("-")
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.YEAR, parts[0].toInt())
                cal.set(Calendar.MONTH, parts[1].toInt() - 1)
                cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            } catch (_: Exception) {
                28
            }
            "$monthYear-${lastDay.toString().padStart(2, '0')}"
        }
        val monthLabel = try {
            val parsed = SimpleDateFormat("yyyy-MM", Locale.US).parse(monthYear)
            if (parsed != null) SimpleDateFormat("MMMM yyyy", Locale.US).format(parsed) else monthYear
        } catch (_: Exception) {
            monthYear
        }
        val roundedAmount = String.format(Locale.US, "%.0f", netPayable)
        recordAdvancePayment(
            worker = worker,
            amount = netPayable,
            date = settlementDate,
            note = "Final Salary Settlement — $monthLabel",
            confirmationMessage = "Salary settled (₹$roundedAmount) for ${worker.name} • $monthLabel"
        )
    }

    fun deleteAdvancePayment(payment: AdvancePayment) {
        val worker = _selectedWorker.value
        if (worker != null) {
            deleteAdvancePayment(worker, payment)
        } else {
            viewModelScope.launch {
                repository.deleteAdvancePayment(payment.paymentId)
            }
        }
    }

    fun deleteAdvancePayment(worker: Worker, payment: AdvancePayment) {
        viewModelScope.launch {
            repository.deleteAdvancePayment(payment.paymentId)
            val newTotal = (worker.advancePaid - payment.amount).coerceAtLeast(0.0)
            val updatedWorker = worker.copy(advancePaid = newTotal)
            repository.updateWorker(updatedWorker)
            if (_selectedWorker.value?.workerId == worker.workerId) {
                _selectedWorker.value = updatedWorker
            }
            _userMessage.value = "Advance record removed"
        }
    }

    fun updateWorkerRate(worker: Worker, newRate: Double) {
        viewModelScope.launch {
            val updated = worker.copy(dailyRate = newRate)
            repository.updateWorker(updated)
            if (_selectedWorker.value?.workerId == worker.workerId) {
                _selectedWorker.value = updated
            }
            _userMessage.value = "Daily rate updated for ${worker.name}"
        }
    }

    fun deactivateWorker(workerId: Long, workerName: String) {
        viewModelScope.launch {
            repository.deactivateWorker(workerId)
            if (_selectedWorker.value?.workerId == workerId) {
                _selectedWorker.value = null
            }
            _userMessage.value = "Worker '$workerName' deactivated"
        }
    }

    fun setAttendanceStatus(workerId: Long, date: String, status: AttendanceStatus) {
        if (date > getTodayString()) {
            _userMessage.value = "Cannot mark attendance for future dates"
            return
        }
        viewModelScope.launch {
            repository.insertOrUpdateAttendance(
                AttendanceRecord(
                    workerId = workerId,
                    date = date,
                    status = status,
                    markedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleAttendance(workerId: Long, date: String, currentStatus: AttendanceStatus?) {
        val nextStatus = when (currentStatus) {
            AttendanceStatus.PRESENT -> AttendanceStatus.HALF_DAY
            AttendanceStatus.HALF_DAY -> AttendanceStatus.ABSENT
            AttendanceStatus.ABSENT -> AttendanceStatus.PRESENT
            null -> AttendanceStatus.PRESENT
        }
        setAttendanceStatus(workerId, date, nextStatus)
    }

    fun effectiveDays(presentCount: Int, halfDayCount: Int): Double =
        presentCount + (halfDayCount * 0.5)

    fun markAllPresent(date: String, workers: List<Worker>) {
        if (date > getTodayString()) {
            _userMessage.value = "Cannot mark attendance for future dates"
            return
        }
        if (workers.isEmpty()) return
        viewModelScope.launch {
            val records = workers.map { worker ->
                AttendanceRecord(
                    workerId = worker.workerId,
                    date = date,
                    status = AttendanceStatus.PRESENT,
                    markedAt = System.currentTimeMillis()
                )
            }
            repository.insertOrUpdateAttendanceList(records)
            _userMessage.value = "All active workers marked Present for $date"
        }
    }

    fun clearAllForDate(date: String, workers: List<Worker>) {
        if (workers.isEmpty()) return
        viewModelScope.launch {
            workers.forEach { worker ->
                repository.deleteAttendanceForWorkerAndDate(worker.workerId, date)
            }
            _userMessage.value = "Cleared attendance for $date"
        }
    }

    fun copyPreviousDayAttendance(
        targetDate: String,
        activeWorkers: List<Worker>,
        onCopied: (Int) -> Unit = {}
    ) {
        if (targetDate > getTodayString()) {
            _userMessage.value = "Cannot mark attendance for future dates"
            return
        }
        if (activeWorkers.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val previousDate = try {
                val cal = Calendar.getInstance()
                cal.time = isoFormat.parse(targetDate) ?: Date()
                cal.add(Calendar.DAY_OF_MONTH, -1)
                isoFormat.format(cal.time)
            } catch (_: Exception) {
                _userMessage.value = "Could not determine previous day."
                return@launch
            }
            val prevRecords = repository.getAttendanceForDate(previousDate).first()
            if (prevRecords.isEmpty()) {
                _userMessage.value = "No attendance found for previous day to copy."
                return@launch
            }
            val prevByWorker = prevRecords.associateBy { it.workerId }
            val now = System.currentTimeMillis()
            val copied = activeWorkers.mapNotNull { worker ->
                val prev = prevByWorker[worker.workerId] ?: return@mapNotNull null
                AttendanceRecord(
                    workerId = worker.workerId,
                    date = targetDate,
                    status = prev.status,
                    markedAt = now
                )
            }
            if (copied.isEmpty()) {
                _userMessage.value = "No matching worker attendance found for previous day."
                return@launch
            }
            repository.insertOrUpdateAttendanceList(copied)
            _userMessage.value = "Copied ${copied.size} statuses from previous day"
            onCopied(copied.size)
        }
    }

    fun restoreAttendanceForDate(
        date: String,
        previousRecords: List<AttendanceRecord>,
        workers: List<Worker>
    ) {
        viewModelScope.launch {
            val prevByWorker = previousRecords.associateBy { it.workerId }
            val toUpsert = mutableListOf<AttendanceRecord>()
            workers.forEach { worker ->
                val prev = prevByWorker[worker.workerId]
                if (prev != null) {
                    toUpsert.add(prev)
                } else {
                    repository.deleteAttendanceForWorkerAndDate(worker.workerId, date)
                }
            }
            if (toUpsert.isNotEmpty()) {
                repository.insertOrUpdateAttendanceList(toUpsert)
            }
        }
    }

    fun deleteAttendanceRecord(workerId: Long, date: String) {
        viewModelScope.launch {
            repository.deleteAttendanceForWorkerAndDate(workerId, date)
        }
    }
}

class AttendanceViewModelFactory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
