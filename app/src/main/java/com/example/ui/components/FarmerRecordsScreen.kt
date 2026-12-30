package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.SquishyOverscrollRole
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.rememberIosElasticOverscrollState
import com.example.ui.animation.squishyOverscrollItem
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import com.example.ui.animation.BaagBaanMotion
import com.example.ui.animation.SpringMorphFab
import com.example.ui.animation.expressiveExpand
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.ui.animation.LocalRecordCardMorphController
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.BusinessInfoRepository
import com.example.data.CropRecord
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmountMultiVariety
import com.example.data.isPaymentCleared
import com.example.data.parseVarietyLines
import com.example.ui.CropViewModel
import com.example.ui.animation.IosMotion
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.iosPressable
import com.example.ui.animation.scrollCardEntrance
import com.example.ui.animation.waterDropRipple
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.haptics.scrollEndHaptic
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.example.util.MapHelper
import com.example.util.RootstockFilter
import com.example.util.WhatsAppHelper
import com.example.util.countedQuantity
import com.example.util.isCancelledBooking
import com.example.util.rememberScrollHapticFeedback
import com.example.util.replaceVarietySpellingInCropRecord
import com.example.util.varietyQuantityRowsForRecords
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberCombinedBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val AUTO_SERIALS_LEDGER = setOf("LP-1001", "IMP-2042", "RS-3088", "SV-4012", "PR-5005")

private val RECORDS_DDMMYYYY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
}
private val RECORDS_ISO_LOCAL_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
}
private val RECORDS_ISO_UTC_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
}
private fun recordsFormatDdMmYyyy(date: Date = Date()): String = RECORDS_DDMMYYYY_FMT.get()!!.format(date)
private fun recordsFormatIsoLocal(date: Date = Date()): String = RECORDS_ISO_LOCAL_FMT.get()!!.format(date)
private fun recordsParseIsoUtc(text: String): Date? = RECORDS_ISO_UTC_FMT.get()!!.parse(text)
private fun recordsFormatIsoUtc(date: Date): String = RECORDS_ISO_UTC_FMT.get()!!.format(date)

private fun normalizeServiceCategory(raw: String): String = when (raw.lowercase().trim()) {
    "local", "local plants", "local plant" -> "local plants"
    "imported", "imported plants" -> "imported"
    "rootstock", "rootstocks" -> "rootstocks"
    "site visit", "site visits", "sitevisit" -> "site visit"
    "pruning", "pruning service" -> "pruning"
    else -> raw.lowercase().trim()
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FarmerRecordsScreen(
    viewModel: CropViewModel,
    modifier: Modifier = Modifier,
    pageCategory: String = "",
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    backdrop: Backdrop? = null,
    contentBackdrop: LayerBackdrop? = null,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    onOpenVarietyQuantity: (com.example.ui.VarietyQuantityOverlayRequest) -> Unit = {}
) {
    val rawHazeState = hazeState ?: LocalAppGlassHazeState.current
    val fallbackHazeState = remember { HazeState() }
    val effectiveHazeState = rawHazeState ?: fallbackHazeState
    val density = LocalDensity.current
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val bottomBarMorphController = LocalBottomBarMorphController.current
    val completionBurst = LocalCompletionBurstController.current
    val bottomBarMorphOwner = remember { Any() }
    var floatingControlsHeightPx by remember { mutableStateOf(0) }
    val floatingControlsHeightDp = with(density) { floatingControlsHeightPx.toDp() }
    val recordsBackdrop = backdrop
    val localRecordsScrollBackdrop = rememberLayerBackdrop()
    val floatingControlsBackdrop: Backdrop? = if (recordsBackdrop != null) {
        rememberCombinedBackdrop(recordsBackdrop, localRecordsScrollBackdrop)
    } else {
        localRecordsScrollBackdrop
    }
    val fabEffectiveBackdrop = floatingControlsBackdrop

    val allRecords by viewModel.allRecords.collectAsState()
    val records by viewModel.filteredRecords.collectAsState()
    val searchQuery by viewModel.recordsSearchQuery.collectAsState()
    val selectedPaymentFilter by viewModel.selectedPaymentFilter.collectAsState()
    val selectedService by viewModel.selectedService.collectAsState()
    val effectiveCategory = pageCategory.ifBlank { selectedService }
    val selectedRootstockFilter by viewModel.selectedRootstockFilter.collectAsState()
    val showRootstockFilter = effectiveCategory.equals("Local Plants", ignoreCase = true) ||
        effectiveCategory.equals("Imported", ignoreCase = true)
    val rootstockFilterOptions by viewModel.rootstockFilterOptions.collectAsState()
    val selectedPruningSubTab by viewModel.selectedPruningSubTab.collectAsState()
    val selectedRootstockSubTab by viewModel.selectedRootstockSubTab.collectAsState()
    val selectedGenevaOption by viewModel.selectedGenevaOption.collectAsState()

    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()
    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }

    var recordToDelete by remember { mutableStateOf<CropRecord?>(null) }
    var quickPayRecord by remember { mutableStateOf<CropRecord?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showBulkMarkPaidConfirm by remember { mutableStateOf(false) }
    var showBulkMarkReceivedConfirm by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showVillageDispatchSheet by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var isRecordsSearchExpanded by remember { mutableStateOf(false) }
    var selectedVillage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedVarietyFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val undoSnackbarHostState = remember { SnackbarHostState() }

    // Orchard Ledger UI Controls (persisted across tab recompositions / rotations)
    var isSummaryCollapsed by rememberSaveable { mutableStateOf(false) }
    var isCompactView by rememberSaveable { mutableStateOf(false) }
    var sortOrderName by rememberSaveable { mutableStateOf(RecordsSortOrder.SERIAL_DESC.name) }
    val sortOrder = remember(sortOrderName) {
        RecordsSortOrder.entries.firstOrNull { it.name == sortOrderName } ?: RecordsSortOrder.SERIAL_DESC
    }
    var dateRangeFilterName by rememberSaveable { mutableStateOf(RecordsDateRangeFilter.ALL_TIME.name) }
    val dateRangeFilter = remember(dateRangeFilterName) {
        RecordsDateRangeFilter.entries.firstOrNull { it.name == dateRangeFilterName } ?: RecordsDateRangeFilter.ALL_TIME
    }
    // Exact status chip refinement synced cleanly with ViewModel's payment filter
    var extraStatusChip by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    val inSelectionMode = selectedIds.isNotEmpty()
    BackHandler(enabled = inSelectionMode) {
        selectedIds = emptySet()
    }

    listState.rememberScrollHapticFeedback()

    // Scroll to top only when user actively changes search query or filter/tab values (never on initial composition / back navigation)
    val filterScrollKey = remember(
        searchQuery,
        selectedService,
        selectedPruningSubTab,
        selectedRootstockSubTab,
        selectedGenevaOption,
        selectedPaymentFilter,
        extraStatusChip,
        selectedRootstockFilter,
        dateRangeFilter,
        selectedVillage,
        selectedVarietyFilter
    ) {
        listOf(
            searchQuery,
            selectedService,
            selectedPruningSubTab,
            selectedRootstockSubTab,
            selectedGenevaOption,
            selectedPaymentFilter,
            extraStatusChip,
            selectedRootstockFilter,
            dateRangeFilter.name,
            selectedVillage,
            selectedVarietyFilter
        ).joinToString("|") { it?.toString().orEmpty() }
    }
    var lastAppliedFilterKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(filterScrollKey) {
        if (lastAppliedFilterKey != null && lastAppliedFilterKey != filterScrollKey) {
            listState.scrollToItem(0)
        }
        lastAppliedFilterKey = filterScrollKey
    }

    // Clear stale multi-select IDs when switching book/sub-tab
    LaunchedEffect(effectiveCategory, selectedPruningSubTab, selectedRootstockSubTab, selectedGenevaOption) {
        if (selectedIds.isNotEmpty()) selectedIds = emptySet()
    }

    val bookTitleName = when {
        effectiveCategory.equals("Pruning", ignoreCase = true) -> selectedPruningSubTab
        effectiveCategory.equals("Rootstocks", ignoreCase = true) -> {
            if (selectedRootstockSubTab.startsWith("Geneva") && selectedGenevaOption != null) {
                "Geneva ($selectedGenevaOption)"
            } else {
                selectedRootstockSubTab
            }
        }
        effectiveCategory.equals("Imported", ignoreCase = true) -> "Imported Plants"
        else -> effectiveCategory
    }
    val bookTitle = if (effectiveCategory.equals("Imported", ignoreCase = true)) "Imported Plants" else "$bookTitleName Recording Book"

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isPruning = effectiveCategory.equals("Pruning", ignoreCase = true)
    val isRootstocks = effectiveCategory.equals("Rootstocks", ignoreCase = true)
    val paletteColor = MaterialTheme.colorScheme.primary

    val animatedItemIds = remember(bookTitle, selectedPaymentFilter, extraStatusChip, searchQuery, selectedRootstockFilter, selectedVillage) { mutableSetOf<Any>() }

    // Unfiltered-by-status book base records for live status chip counts
    val bookBaseRecords = remember(
        allRecords,
        effectiveCategory,
        selectedPruningSubTab,
        selectedRootstockSubTab,
        selectedGenevaOption,
        searchQuery
    ) {
        val normTarget = normalizeServiceCategory(effectiveCategory)
        val trimmedQuery = searchQuery.trim()
        allRecords.filter { rec ->
            if (rec.serialNumber in AUTO_SERIALS_LEDGER) return@filter false
            if (normalizeServiceCategory(rec.serviceType) != normTarget) return@filter false
            val matchesSubTab = when {
                effectiveCategory.equals("Pruning", ignoreCase = true) -> {
                    rec.rootstock.contains(selectedPruningSubTab, ignoreCase = true) ||
                        rec.plantVariety.contains(selectedPruningSubTab, ignoreCase = true) ||
                        rec.notes.contains(selectedPruningSubTab, ignoreCase = true) ||
                        rec.serviceType.contains(selectedPruningSubTab, ignoreCase = true) ||
                        (rec.rootstock.isBlank() && rec.plantVariety.isBlank())
                }
                effectiveCategory.equals("Rootstocks", ignoreCase = true) -> {
                    val target = if (selectedRootstockSubTab.startsWith("Geneva")) selectedGenevaOption ?: "Geneva" else selectedRootstockSubTab
                    rec.rootstock.contains(target, ignoreCase = true) ||
                        rec.plantVariety.contains(target, ignoreCase = true) ||
                        rec.notes.contains(target, ignoreCase = true) ||
                        rec.serviceType.contains(target, ignoreCase = true) ||
                        (rec.rootstock.isBlank() && rec.plantVariety.isBlank())
                }
                else -> true
            }
            if (!matchesSubTab) return@filter false
            if (trimmedQuery.isBlank()) true
            else {
                rec.farmerName.contains(trimmedQuery, ignoreCase = true) ||
                    rec.farmerAddress.contains(trimmedQuery, ignoreCase = true) ||
                    rec.contactNumber.contains(trimmedQuery, ignoreCase = true) ||
                    rec.plantVariety.contains(trimmedQuery, ignoreCase = true) ||
                    rec.serviceType.contains(trimmedQuery, ignoreCase = true) ||
                    rec.rootstock.contains(trimmedQuery, ignoreCase = true) ||
                    rec.serialNumber.contains(trimmedQuery, ignoreCase = true) ||
                    rec.notes.contains(trimmedQuery, ignoreCase = true) ||
                    rec.quantity.toString() == trimmedQuery
            }
        }
    }

    // Distinct villages for the current book ordered by booking count desc, then plants desc
    val availableVillages = remember(bookBaseRecords) {
        bookBaseRecords
            .mapNotNull { rec ->
                val v = rec.farmerAddress.trim()
                if (v.isBlank()) null else v to rec
            }
            .groupBy({ it.first.lowercase(Locale.ROOT) }, { it })
            .values
            .map { group ->
                val display = group.first().first
                val count = group.size
                val plants = group.sumOf { it.second.countedQuantity() }
                Triple(display, count, plants)
            }
            .sortedWith(
                compareByDescending<Triple<String, Int, Int>> { it.second }
                    .thenByDescending { it.third }
                    .thenBy { it.first.lowercase(Locale.ROOT) }
            )
            .map { it.first to it.second }
    }

    LaunchedEffect(availableVillages, selectedVillage) {
        val current = selectedVillage
        if (!current.isNullOrBlank() && availableVillages.none { it.first.equals(current, ignoreCase = true) }) {
            selectedVillage = null
        }
    }

    val villageFilteredBase = remember(bookBaseRecords, selectedVillage) {
        val target = selectedVillage?.trim()
        if (target.isNullOrBlank()) bookBaseRecords
        else bookBaseRecords.filter { it.farmerAddress.trim().equals(target, ignoreCase = true) }
    }

    val statusCounts = remember(villageFilteredBase) {
        computeRecordsStatusCounts(villageFilteredBase)
    }

    val quickStatusCounts = remember(villageFilteredBase, dateRangeFilter) {
        val dateFiltered = if (dateRangeFilter == RecordsDateRangeFilter.ALL_TIME) {
            villageFilteredBase
        } else {
            villageFilteredBase.filter { matchesRecordsDateRange(it.bookingDate, it.timestamp, dateRangeFilter) }
        }
        var pendingDue = 0
        var partial = 0
        var paid = 0
        var received = 0
        var notReceived = 0
        var deliveryDue = 0
        var cancelled = 0
        for (rec in dateFiltered) {
            val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
            if (isCanc) {
                cancelled++
                continue
            }
            if (rec.isReceived) received++ else notReceived++
            val urgency = computeDeliveryUrgency(rec.expectedDelivery, isCancelled = false, isReceived = rec.isReceived)
            if (urgency != DeliveryUrgency.NONE) deliveryDue++
            val due = rec.calculateRemainingBalance().coerceAtLeast(0.0)
            when (classifyQuickPayStatus(isCancelled = false, paidAmount = rec.amountPaid, dueAmount = due)) {
                RecordsQuickPayStatusFilter.PENDING_DUE -> pendingDue++
                RecordsQuickPayStatusFilter.PARTIAL -> partial++
                RecordsQuickPayStatusFilter.PAID -> paid++
                else -> {}
            }
        }
        RecordsQuickStatusCounts(
            all = dateFiltered.size,
            pendingDue = pendingDue,
            partial = partial,
            paid = paid,
            received = received,
            notReceived = notReceived,
            deliveryDue = deliveryDue,
            cancelled = cancelled
        )
    }

    val activeChipKey = extraStatusChip ?: when (selectedPaymentFilter) {
        "Payments Cleared" -> "Fully Paid"
        "Payments Pending" -> "Pending"
        "Advance Paid" -> "Advance Paid"
        else -> "All Records"
    }

    // Apply village filter + variety filter + date range + exact status chip refinement + exact-first in-book ranking + client-side sort
    val displayedRecords = remember(records, villageFilteredBase, extraStatusChip, searchQuery, sortOrder, dateRangeFilter, selectedVillage, selectedVarietyFilter) {
        val targetVillage = selectedVillage?.trim()
        val sourceList = if (
            extraStatusChip == "Pending" ||
            extraStatusChip == "Advance Paid" ||
            extraStatusChip == "Fully Paid" ||
            extraStatusChip == "Not Received" ||
            extraStatusChip == "Delivery Due"
        ) {
            villageFilteredBase
        } else {
            if (targetVillage.isNullOrBlank()) records
            else records.filter { it.farmerAddress.trim().equals(targetVillage, ignoreCase = true) }
        }
        val dateFiltered = if (dateRangeFilter == RecordsDateRangeFilter.ALL_TIME) {
            sourceList
        } else {
            sourceList.filter { matchesRecordsDateRange(it.bookingDate, it.timestamp, dateRangeFilter) }
        }
        val varietyFiltered = if (selectedVarietyFilter.isNullOrBlank()) {
            dateFiltered
        } else {
            dateFiltered.filter { matchesVarietyFilter(it.plantVariety, it.varietyLinesJson, selectedVarietyFilter) }
        }
        val chipFiltered = when (extraStatusChip) {
            "Pending" -> varietyFiltered.filter { rec ->
                val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                !isCanc && rec.calculateRemainingBalance() > 0.01 && rec.amountPaid <= 0.01
            }
            "Advance Paid" -> varietyFiltered.filter { rec ->
                val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                !isCanc && rec.calculateRemainingBalance() > 0.01 && rec.amountPaid > 0.01
            }
            "Fully Paid" -> varietyFiltered.filter { rec ->
                val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                !isCanc && rec.calculateRemainingBalance() <= 0.01
            }
            "Delivery Due" -> varietyFiltered.filter { rec ->
                val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                computeDeliveryUrgency(rec.expectedDelivery, isCanc, rec.isReceived) != DeliveryUrgency.NONE
            }
            "Received" -> varietyFiltered.filter { rec ->
                val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                !isCanc && rec.isReceived
            }
            "Not Received" -> varietyFiltered.filter { rec ->
                val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                !isCanc && !rec.isReceived
            }
            "Cancelled" -> varietyFiltered.filter { it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true) }
            else -> varietyFiltered
        }
        rankAndSortBookRecords(chipFiltered, searchQuery, sortOrder)
    }

    val selectedRecordsList = remember(displayedRecords, selectedIds) {
        if (selectedIds.isEmpty()) emptyList()
        else displayedRecords.filter { it.id in selectedIds }
    }

    // Prune stale IDs if records were filtered out or deleted
    LaunchedEffect(displayedRecords, selectedIds) {
        if (selectedIds.isNotEmpty()) {
            val validIds = displayedRecords.mapTo(HashSet()) { it.id }
            val cleaned = selectedIds.filter { it in validIds }.toSet()
            if (cleaned.size != selectedIds.size) selectedIds = cleaned
        }
    }

    // Dynamic Computation of 4 Summary Metrics across currently displayed records
    val totalPayment = remember(displayedRecords) {
        displayedRecords.sumOf { it.calculateTotalAmountMultiVariety() }
    }
    val receivedPayment = remember(displayedRecords) {
        displayedRecords.sumOf { it.amountPaid }
    }
    val pendingPayment = remember(displayedRecords) {
        displayedRecords.sumOf {
            if (it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
            else it.calculateRemainingBalance()
        }
    }
    val totalQuantity = remember(displayedRecords) {
        displayedRecords.sumOf { it.countedQuantity() }
    }
    val quantityUnitLabel = remember(effectiveCategory) {
        when {
            effectiveCategory.equals("Site Visit", ignoreCase = true) -> "Visits"
            effectiveCategory.equals("Rootstocks", ignoreCase = true) || effectiveCategory.contains("Rootstock", ignoreCase = true) -> "Roots"
            else -> "Plants"
        }
    }
    val varietyRows = remember(displayedRecords) { varietyQuantityRowsForRecords(displayedRecords) }

    val selectStatusFilter: (String) -> Unit = { chipKey ->
        when (chipKey) {
            "All Records" -> {
                extraStatusChip = null
                viewModel.setPaymentFilter("All Records")
            }
            "Pending" -> {
                extraStatusChip = "Pending"
                viewModel.setPaymentFilter("Payments Pending")
            }
            "Advance Paid" -> {
                extraStatusChip = "Advance Paid"
                viewModel.setPaymentFilter("Advance Paid")
            }
            "Fully Paid" -> {
                extraStatusChip = "Fully Paid"
                viewModel.setPaymentFilter("Payments Cleared")
            }
            "Received" -> {
                extraStatusChip = "Received"
                viewModel.setPaymentFilter("All Records")
            }
            "Not Received" -> {
                extraStatusChip = "Not Received"
                viewModel.setPaymentFilter("All Records")
            }
            "Cancelled" -> {
                extraStatusChip = "Cancelled"
                viewModel.setPaymentFilter("All Records")
            }
            else -> {
                extraStatusChip = null
                viewModel.setPaymentFilter(chipKey)
            }
        }
    }

    var isInitialLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(records) {
        if (records.isNotEmpty()) {
            isInitialLoading = false
        } else {
            delay(300)
            isInitialLoading = false
        }
    }

    // Single scroll backdrop layer records LazyColumn once; no contentVersion RenderNode churn.

    val toggleSelectRecord: (Long) -> Unit = { id ->
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }

    val pullToRefreshState = rememberPullToRefreshState()
    val hasParentRefreshOverlay = RegisterFloatingRefreshOverlay(
        state = pullToRefreshState,
        isRefreshing = isRefreshing
    )

    BrandedPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (isRefreshing) return@BrandedPullToRefreshBox
            isRefreshing = true
            coroutineScope.launch {
                try {
                    delay(500)
                } catch (_: Exception) {
                } finally {
                    isRefreshing = false
                }
            }
        },
        state = pullToRefreshState,
        showInternalIndicator = false,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val subTabTransitionKey = when {
                isPruning -> "pruning:$selectedPruningSubTab"
                isRootstocks -> "rootstock:$selectedRootstockSubTab:${selectedGenevaOption.orEmpty()}"
                else -> effectiveCategory
            }
            fun subTabRank(key: String): Int = when {
                key.startsWith("pruning:") -> if (key.contains("Winter", ignoreCase = true)) 1 else 0
                key.startsWith("rootstock:MM111", ignoreCase = true) -> 1
                key.startsWith("rootstock:Geneva", ignoreCase = true) -> 2
                else -> 0
            }
            val isSubTabReducedMotion = IosMotion.isReducedMotion(context) ||
                !DisplayPreferences.animationsEnabled ||
                !DisplayPreferences.pageAnimationsEnabled
            val headerTopPadding = rememberScrollUnderHeaderTopPadding()
            val subTabDensity = LocalDensity.current
            val subTabNudgePx = remember(subTabDensity) { with(subTabDensity) { 24.dp.toPx() } }
            val subTabOffsetX = remember { androidx.compose.animation.core.Animatable(0f) }
            val subTabAlpha = remember { androidx.compose.animation.core.Animatable(1f) }
            var lastSubTabKey by remember { mutableStateOf(subTabTransitionKey) }
            LaunchedEffect(subTabTransitionKey) {
                if (lastSubTabKey != subTabTransitionKey) {
                    val forward = subTabRank(subTabTransitionKey) >= subTabRank(lastSubTabKey)
                    lastSubTabKey = subTabTransitionKey
                    if (!isSubTabReducedMotion) {
                        subTabOffsetX.snapTo(if (forward) subTabNudgePx else -subTabNudgePx)
                        subTabAlpha.snapTo(0.72f)
                        launch {
                            subTabOffsetX.animateTo(0f, tween(durationMillis = 160, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                        }
                        launch {
                            subTabAlpha.animateTo(1f, tween(durationMillis = 160, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                        }
                    } else {
                        subTabOffsetX.snapTo(0f)
                        subTabAlpha.snapTo(1f)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(localRecordsScrollBackdrop)
            ) {
                val recordsOverscrollState = rememberIosElasticOverscrollState()
                DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .scrollEndHaptic()
                        .iosElasticOverscroll(
                            allowTopPull = false,
                            state = recordsOverscrollState,
                            containerEffect = !com.example.ui.theme.DisplayPreferences.squishyCardOverscrollEnabled
                        )
                        .graphicsLayer {
                            translationX = subTabOffsetX.value
                            alpha = subTabAlpha.value
                        }
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactView) 8.dp else 12.dp),
                    contentPadding = PaddingValues(
                        top = headerTopPadding + floatingControlsHeightDp,
                        bottom = if (inSelectionMode) 168.dp else 110.dp
                    )
                ) {
                    // Unified Controls Header
                    item(key = "records_header_controls", contentType = "header_controls") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squishyOverscrollItem(
                                    state = recordsOverscrollState,
                                    index = 0,
                                    role = SquishyOverscrollRole.HEADER
                                )
                                .iosListEntrance(index = 0, key = "records_header_controls"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecordingBookHeader(
                                    title = bookTitle,
                                    count = displayedRecords.size,
                                    hazeState = effectiveHazeState,
                                    backdrop = recordsBackdrop,
                                    isSummaryCollapsed = isSummaryCollapsed,
                                    onToggleSummaryCollapse = { isSummaryCollapsed = !isSummaryCollapsed },
                                    onShareBookSummary = { showExportSheet = true }
                                )

                                SearchBarWithStatusFilter(
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { viewModel.setRecordsSearchQuery(it) },
                                    selectedFilter = selectedPaymentFilter,
                                    onFilterSelected = { filter ->
                                        extraStatusChip = null
                                        viewModel.setPaymentFilter(filter)
                                    },
                                    placeholderText = "Search by farmer name, phone, serial no...",
                                    isDark = isDark,
                                    testTagPrefix = "crop_search",
                                    hazeState = effectiveHazeState,
                                    backdrop = recordsBackdrop,
                                    showInlineSearchBox = false,
                                    leadingFilterContent = if (showRootstockFilter) {
                                        {
                                            RootstockFilterDropdown(
                                                selectedFilter = selectedRootstockFilter,
                                                options = rootstockFilterOptions,
                                                onFilterSelected = { viewModel.setRootstockFilter(it) },
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                testTagPrefix = "crop_rootstock_filter",
                                                hazeState = effectiveHazeState,
                                                backdrop = recordsBackdrop
                                            )
                                        }
                                    } else null
                                )

                                // Collapsible KPI Grid / Sleek Compact Summary Bar
                                AnimatedContent(
                                    targetState = isSummaryCollapsed,
                                    transitionSpec = {
                                        (fadeIn(tween(180)) + expandVertically()) togetherWith
                                            (fadeOut(tween(140)) + shrinkVertically())
                                    },
                                    label = "recordsSummaryCollapseTransition"
                                ) { collapsed ->
                                    if (collapsed) {
                                        CompactRecordsSummaryBar(
                                            totalPayment = totalPayment,
                                            pendingPayment = pendingPayment,
                                            totalQuantity = totalQuantity,
                                            quantityLabel = quantityUnitLabel,
                                            receivedPayment = receivedPayment,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            accentColor = paletteColor,
                                            backdrop = recordsBackdrop,
                                            onExpandClick = {
                                                haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                                                isSummaryCollapsed = false
                                            }
                                        )
                                    } else {
                                        RecordsSummaryMetricCards(
                                            totalPayment = totalPayment,
                                            receivedPayment = receivedPayment,
                                            pendingPayment = pendingPayment,
                                            totalQuantity = totalQuantity,
                                            quantityLabel = quantityUnitLabel,
                                            isDark = isDark,
                                            paletteAccent = paletteColor,
                                            hazeState = effectiveHazeState,
                                            backdrop = recordsBackdrop,
                                            activeFilterKey = activeChipKey,
                                            paidCount = quickStatusCounts.paid,
                                            advanceCount = quickStatusCounts.partial,
                                            pendingCount = quickStatusCounts.pendingDue,
                                            onTotalPaymentClick = {
                                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                selectStatusFilter("All Records")
                                            },
                                            onReceivedPaymentClick = {
                                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                selectStatusFilter("Fully Paid")
                                            },
                                            onPendingPaymentClick = {
                                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                selectStatusFilter("Pending")
                                            },
                                            onTotalQuantityClick = {
                                                val recordsSnapshot = displayedRecords
                                                val activeBookingCount = recordsSnapshot.count { !it.isCancelledBooking() }
                                                onOpenVarietyQuantity(
                                                    com.example.ui.VarietyQuantityOverlayRequest(
                                                        bookTitle = "$quantityUnitLabel by Variety",
                                                        rows = varietyRows,
                                                        totalQuantity = totalQuantity,
                                                        unitLabel = quantityUnitLabel,
                                                        accentColor = paletteColor,
                                                        isGardenPlanning = false,
                                                        totalBookings = activeBookingCount,
                                                        onSelectVariety = { varietyName ->
                                                            selectedVarietyFilter = varietyName
                                                        },
                                                        onRenameVariety = { oldName, newName ->
                                                            var updatedCount = 0
                                                            recordsSnapshot.forEach { rec ->
                                                                val updated = replaceVarietySpellingInCropRecord(rec, oldName, newName)
                                                                if (updated != null) {
                                                                    viewModel.updateRecordSync(updated)
                                                                    updatedCount++
                                                                }
                                                            }
                                                            updatedCount
                                                        }
                                                    )
                                                )
                                            },
                                            onCollapseClick = { isSummaryCollapsed = true }
                                        )
                                    }
                                }

                                // Smart iOS 27 Payment Status Pills + Date Range + Sort + Density Strip
                                RecordsSmartFilterStrip(
                                    activeStatusKey = activeChipKey,
                                    counts = quickStatusCounts,
                                    onSelectStatusKey = selectStatusFilter,
                                    dateRangeFilter = dateRangeFilter,
                                    onCycleDateRange = { dateRangeFilterName = dateRangeFilter.next().name },
                                    onPreviousDateRange = { dateRangeFilterName = dateRangeFilter.prev().name },
                                    sortOrder = sortOrder,
                                    onCycleSort = { sortOrderName = sortOrder.next().name },
                                    onPreviousSort = { sortOrderName = sortOrder.prev().name },
                                    isCompactView = isCompactView,
                                    onToggleViewDensity = { isCompactView = !isCompactView },
                                    accentColor = paletteColor,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    testTagPrefix = "records",
                                    availableVillages = availableVillages,
                                    selectedVillage = selectedVillage,
                                    onSelectVillage = { selectedVillage = it }
                                )

                                // Active Filter Summary Strip
                                val activeChips = buildList {
                                    selectedVillage?.takeIf { it.isNotBlank() }?.let { v ->
                                        add(ActiveFilterChipItem("village", v) { selectedVillage = null })
                                    }
                                    selectedVarietyFilter?.takeIf { it.isNotBlank() }?.let { variety ->
                                        add(ActiveFilterChipItem("variety", "Variety: $variety") { selectedVarietyFilter = null })
                                    }
                                    if (dateRangeFilter != RecordsDateRangeFilter.ALL_TIME) {
                                        add(ActiveFilterChipItem("date", dateRangeFilter.label) {
                                            dateRangeFilterName = RecordsDateRangeFilter.ALL_TIME.name
                                        })
                                    }
                                    if (activeChipKey != "All Records") {
                                        add(ActiveFilterChipItem("status", activeChipKey) { selectStatusFilter("All Records") })
                                    }
                                    if (searchQuery.isNotBlank()) {
                                        add(ActiveFilterChipItem("search", "\"${searchQuery.trim()}\"") {
                                            viewModel.setRecordsSearchQuery("")
                                        })
                                    }
                                }
                                if (activeChips.isNotEmpty()) {
                                    ActiveFilterSummaryStrip(
                                        chips = activeChips,
                                        resultCount = displayedRecords.size,
                                        onClearAll = {
                                            selectedVillage = null
                                            selectedVarietyFilter = null
                                            dateRangeFilterName = RecordsDateRangeFilter.ALL_TIME.name
                                            sortOrderName = RecordsSortOrder.SERIAL_DESC.name
                                            selectStatusFilter("All Records")
                                            viewModel.setRecordsSearchQuery("")
                                        },
                                        accentColor = paletteColor,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        backdrop = recordsBackdrop,
                                        testTagPrefix = "records"
                                    )
                                }
                            }
                        }

                        // Records List, Shimmer Skeleton Loading, or Empty State
                        if (displayedRecords.isEmpty()) {
                            if (isInitialLoading) {
                                items(4, key = { "skeleton_$it" }, contentType = { "skeleton" }) {
                                    SkeletonCard(isDark = isDark, lineCount = 4, hasActionRow = true)
                                }
                            } else {
                                item(key = "records_empty_state", contentType = "empty_state") {
                                    StaggeredEntranceWrapper(
                                        itemId = "empty_records_$bookTitle",
                                        index = 0,
                                        animatedItemIds = animatedItemIds
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(32.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                ThemedIcon(
                                                    imageVector = if (isRootstocks) Icons.Default.Spa else Icons.Default.Park,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(64.dp),
                                                    tint = Color.Gray
                                                )
                                                Text(
                                                    text = "No Records Found",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = when {
                                                        showRootstockFilter && selectedRootstockFilter != RootstockFilter.All ->
                                                            "No records in $bookTitleName match the selected rootstock (${selectedRootstockFilter.displayName(rootstockFilterOptions)})."
                                                        searchQuery.isNotBlank() || activeChipKey != "All Records" ->
                                                            "No records in $bookTitleName match your search/filter criteria."
                                                        else ->
                                                            "No entries saved in the $bookTitleName Recording Book yet. Create a new entry under $bookTitleName to add it here."
                                                    },
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (activeChipKey != "All Records") {
                                                    TextButton(onClick = { selectStatusFilter("All Records") }) {
                                                        Text("Reset status filter")
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = { viewModel.setViewMode(0) },
                                                    modifier = Modifier.padding(top = 4.dp)
                                                ) {
                                                    Text("Add New Entry to $bookTitleName")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = displayedRecords,
                                key = { _, record -> record.id },
                                contentType = { _, _ -> if (isCompactView) "compact_record_row" else "farmer_record_card" }
                            ) { index, record ->
                                val isSelected = record.id in selectedIds
                                Box(
                                    modifier = Modifier
                                        .animateItem(
                                            fadeInSpec = tween(160),
                                            placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                        )
                                        .scrollCardEntrance(itemKey = record.id)
                                        .squishyOverscrollItem(
                                            state = recordsOverscrollState,
                                            index = index,
                                            role = SquishyOverscrollRole.CARD
                                        )
                                ) {
                                    if (isCompactView) {
                                        CompactFarmerRecordRow(
                                            record = record,
                                            searchQuery = searchQuery,
                                            isSelected = isSelected,
                                            inSelectionMode = inSelectionMode,
                                            onToggleSelect = { toggleSelectRecord(record.id) },
                                            onOpenDetail = { viewModel.openCropRecordDetail(record) },
                                            backdrop = recordsBackdrop,
                                            paletteColor = paletteColor
                                        )
                                    } else {
                                        SwipeableRecordItem(
                                            record = record,
                                            onQuickPay = { quickPayRecord = record },
                                            onToggleReceived = {
                                                val nextReceived = !record.isReceived
                                                val nextStatus = when {
                                                    nextReceived -> "Received"
                                                    record.calculateRemainingBalance() <= 0.01 -> "Fully Paid"
                                                    record.amountPaid > 0.01 -> "Advance Paid"
                                                    else -> "Pending"
                                                }
                                                val nextDate = if (nextReceived) recordsFormatIsoUtc(Date()) else ""
                                                coroutineScope.launch(Dispatchers.IO) {
                                                    viewModel.updateRecordSync(
                                                        record.copy(
                                                            isReceived = nextReceived,
                                                            receivedDate = nextDate,
                                                            paymentStatus = nextStatus
                                                        )
                                                    )
                                                    withContext(Dispatchers.Main) {
                                                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                                        Toast.makeText(
                                                            context,
                                                            if (nextReceived) "Marked Received" else "Unmarked Received",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                            }
                                        ) {
                                            FarmerRecordCard(
                                                record = record,
                                                searchQuery = searchQuery,
                                                isSelected = isSelected,
                                                inSelectionMode = inSelectionMode,
                                                onToggleSelect = { toggleSelectRecord(record.id) },
                                                onQuickPay = { quickPayRecord = record },
                                                onCallFarmer = {
                                                    if (record.contactNumber.isNotBlank()) {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                                            data = Uri.parse("tel:${record.contactNumber}")
                                                        }
                                                        context.startActivity(intent)
                                                    }
                                                },
                                                onToggleReceived = {
                                                    val nextReceived = !record.isReceived
                                                    val nextStatus = when {
                                                        nextReceived -> "Received"
                                                        record.calculateRemainingBalance() <= 0.01 -> "Fully Paid"
                                                        record.amountPaid > 0.01 -> "Advance Paid"
                                                        else -> "Pending"
                                                    }
                                                    val nextDate = if (nextReceived) recordsFormatIsoUtc(Date()) else ""
                                                    coroutineScope.launch(Dispatchers.IO) {
                                                        viewModel.updateRecordSync(
                                                            record.copy(
                                                                isReceived = nextReceived,
                                                                receivedDate = nextDate,
                                                                paymentStatus = nextStatus
                                                            )
                                                        )
                                                        withContext(Dispatchers.Main) {
                                                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                                            Toast.makeText(
                                                                context,
                                                                if (nextReceived) "Marked Received" else "Unmarked Received",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }
                                                },
                                                onEdit = { viewModel.loadRecordForEditing(record) },
                                                onRepeatBooking = {
                                                    viewModel.prefillRepeatBooking(record)
                                                    viewModel.setViewMode(0)
                                                    haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                                },
                                                onDelete = { recordToDelete = record },
                                                onOpenDetail = { viewModel.openCropRecordDetail(record) },
                                                backdrop = recordsBackdrop,
                                                paletteColor = paletteColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                }
                }
            }

            val viewMode by viewModel.viewMode.collectAsState()
            val isEditing = viewModel.editingRecordId.collectAsState().value != null
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = headerTopPadding)
                    .onSizeChanged { floatingControlsHeightPx = it.height },
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AgriSegmentedControl(
                    selectedMode = viewMode,
                    onModeSelected = { viewModel.setViewMode(it) },
                    hazeState = effectiveHazeState,
                    newEntryLabel = if (isEditing) "Edit Entry" else "New Entry",
                    recordsLabel = "Records (${displayedRecords.size})",
                    accentColor = paletteColor,
                    backdrop = floatingControlsBackdrop,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isPruning) {
                    PruningSubTabs(
                        selectedSubTab = selectedPruningSubTab,
                        onSelectSubTab = { viewModel.selectPruningSubTab(it) },
                        accentColor = paletteColor,
                        hazeState = rawHazeState,
                        backdrop = floatingControlsBackdrop,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (isRootstocks) {
                    RootstockSubTabs(
                        selectedSubTab = selectedRootstockSubTab,
                        selectedGenevaOption = selectedGenevaOption,
                        onSelectSubTab = { subTab, genevaOpt ->
                            viewModel.selectRootstockSubTab(subTab, genevaOpt)
                        },
                        accentColor = paletteColor,
                        hazeState = rawHazeState,
                        backdrop = floatingControlsBackdrop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Publish Multi-Select Action Bar to the shared BottomBarMorphHost (morphing AgriBottomNav in-place)
            val currentSelectedRecords by rememberUpdatedState(selectedRecordsList)
            val currentDisplayedRecords by rememberUpdatedState(displayedRecords)
            val currentBookTitle by rememberUpdatedState(bookTitle)
            val currentBookTitleName by rememberUpdatedState(bookTitleName)
            val currentQuantityUnitLabel by rememberUpdatedState(quantityUnitLabel)
            val currentBusinessInfo by rememberUpdatedState(businessInfo)
            val currentFabBackdrop by rememberUpdatedState(fabEffectiveBackdrop)
            val currentPaletteColor by rememberUpdatedState(paletteColor)
            val currentIsDark by rememberUpdatedState(isDark)
            val currentIsAmoled by rememberUpdatedState(isAmoled)

            LaunchedEffect(inSelectionMode, bottomBarMorphController) {
                val controller = bottomBarMorphController ?: return@LaunchedEffect
                if (inSelectionMode) {
                    controller.setExpandedContent(
                        owner = bottomBarMorphOwner,
                        cornerRadiusDp = 22f
                    ) {
                        FloatingMultiSelectBar(
                            selectedRecords = currentSelectedRecords,
                            totalVisibleCount = currentDisplayedRecords.size,
                            onSelectAllOrClear = {
                                selectedIds = if (currentSelectedRecords.size >= currentDisplayedRecords.size && currentDisplayedRecords.isNotEmpty()) {
                                    emptySet()
                                } else {
                                    currentDisplayedRecords.mapTo(HashSet()) { it.id }
                                }
                            },
                            onMarkPaidSelected = { showBulkMarkPaidConfirm = true },
                            onMarkReceivedSelected = { showBulkMarkReceivedConfirm = true },
                            onExportPdfSelected = {
                                val toExport = currentSelectedRecords.toList()
                                coroutineScope.launch {
                                    val rows = toExport.map { cropRecordToExportRow(it, currentBookTitleName, currentQuantityUnitLabel) }
                                    generateAndShareRegisterPdf(
                                        context = context,
                                        businessInfo = currentBusinessInfo,
                                        bookTitle = "$currentBookTitle (${toExport.size} Selected)",
                                        filterLabel = "Selected Records",
                                        rows = rows,
                                        filePrefix = "${currentBookTitleName}_selected"
                                    )
                                }
                            },
                            onShareSelected = {
                                val shareText = buildRecordsLedgerShareText(
                                    title = "$currentBookTitle (${currentSelectedRecords.size} Selected)",
                                    records = currentSelectedRecords,
                                    unitLabel = currentQuantityUnitLabel
                                )
                                shareTextPlain(context, "Selected Bookings", shareText)
                            },
                            onDeleteSelected = { showBulkDeleteConfirm = true },
                            onExitSelection = { selectedIds = emptySet() },
                            backdrop = currentFabBackdrop,
                            accentColor = currentPaletteColor,
                            isDark = currentIsDark,
                            isAmoled = currentIsAmoled
                        )
                    }
                } else {
                    controller.clearExpandedContent(owner = bottomBarMorphOwner)
                }
            }

            DisposableEffect(bottomBarMorphController) {
                onDispose {
                    bottomBarMorphController?.clearExpandedContent(owner = bottomBarMorphOwner)
                }
            }

            // Fallback Floating Multi-Select Bar only when no BottomBarMorphHost is provided
            if (bottomBarMorphController == null) {
                AnimatedVisibility(
                    visible = inSelectionMode,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 96.dp)
                        .zIndex(10f)
                ) {
                    FloatingMultiSelectBar(
                        selectedRecords = selectedRecordsList,
                        totalVisibleCount = displayedRecords.size,
                        onSelectAllOrClear = {
                            selectedIds = if (selectedRecordsList.size >= displayedRecords.size && displayedRecords.isNotEmpty()) {
                                emptySet()
                            } else {
                                displayedRecords.mapTo(HashSet()) { it.id }
                            }
                        },
                        onMarkPaidSelected = { showBulkMarkPaidConfirm = true },
                        onMarkReceivedSelected = { showBulkMarkReceivedConfirm = true },
                        onExportPdfSelected = {
                            val toExport = selectedRecordsList.toList()
                            coroutineScope.launch {
                                val rows = toExport.map { cropRecordToExportRow(it, bookTitleName, quantityUnitLabel) }
                                generateAndShareRegisterPdf(
                                    context = context,
                                    businessInfo = businessInfo,
                                    bookTitle = "$bookTitle (${toExport.size} Selected)",
                                    filterLabel = "Selected Records",
                                    rows = rows,
                                    filePrefix = "${bookTitleName}_selected"
                                )
                            }
                        },
                        onShareSelected = {
                            val shareText = buildRecordsLedgerShareText(
                                title = "$bookTitle (${selectedRecordsList.size} Selected)",
                                records = selectedRecordsList,
                                unitLabel = quantityUnitLabel
                            )
                            shareTextPlain(context, "Selected Bookings", shareText)
                        },
                        onDeleteSelected = { showBulkDeleteConfirm = true },
                        onExitSelection = { selectedIds = emptySet() },
                        backdrop = fabEffectiveBackdrop,
                        accentColor = paletteColor,
                        isDark = isDark,
                        isAmoled = isAmoled
                    )
                }
            }

            // Floating Action Button ("+") + Expandable Circular Search Button (hidden while multi-selecting)
            if (!inSelectionMode) {
                FloatingRecordsAddAndSearchControls(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setRecordsSearchQuery(it) },
                    isSearchExpanded = isRecordsSearchExpanded,
                    onExpandSearch = { isRecordsSearchExpanded = true },
                    onCollapseSearch = { isRecordsSearchExpanded = false },
                    onAddClick = { viewModel.setViewMode(0) },
                    accentColor = paletteColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = fabEffectiveBackdrop,
                    hazeState = effectiveHazeState,
                    fabTestTag = "fab_add_crop_record",
                    testTagPrefix = "crop_search",
                    placeholderText = "Search name, phone, village, serial...",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth()
                        .imePadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 96.dp)
                        .zIndex(8f)
                )
            }

            // Scroll to Top quick action button (centered above bottom nav bar)
            val showScrollToTop by remember {
                derivedStateOf { listState.firstVisibleItemIndex > 2 }
            }
            AnimatedVisibility(
                visible = !inSelectionMode && !isRecordsSearchExpanded && showScrollToTop,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp)
                    .zIndex(8f)
            ) {
                FloatingRecordsScrollToTopButton(
                    onClick = {
                        coroutineScope.launch { listState.animateScrollToItem(0) }
                    },
                    accentColor = paletteColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = fabEffectiveBackdrop,
                    hazeState = effectiveHazeState,
                    testTag = "crop_scroll_to_top_btn"
                )
            }

            // Floating 4-second Undo Delete Snackbar
            SnackbarHost(
                hostState = undoSnackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = if (inSelectionMode) 172.dp else 104.dp)
                    .zIndex(20f)
            ) { data ->
                Snackbar(
                    modifier = Modifier.testTag("records_undo_delete_snackbar"),
                    shape = RoundedCornerShape(16.dp),
                    containerColor = if (isDark || isAmoled) Color(0xFF1F2937) else Color(0xFF0F172A),
                    contentColor = Color.White,
                    action = {
                        data.visuals.actionLabel?.let { label ->
                            TextButton(
                                onClick = { data.performAction() },
                                modifier = Modifier.testTag("records_undo_delete_button")
                            ) {
                                Text(
                                    text = label,
                                    color = Color(0xFF34D399),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = data.visuals.message,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!hasParentRefreshOverlay) {
                FloatingLeafRefreshIndicator(
                    state = pullToRefreshState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(100f)
                )
            }
        }
    }

    // Single Record Delete Dialog (with 4-second Undo Snackbar)
    recordToDelete?.let { rec ->
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = rec.farmerName,
            identifier = if (rec.serialNumber.isNotBlank()) rec.serialNumber else rec.serviceType,
            onConfirm = {
                recordToDelete = null
                val deletedSerial = rec.serialNumber.ifBlank { rec.serviceType }
                coroutineScope.launch {
                    val binId = viewModel.deleteRecordReturningBinId(rec)
                    undoSnackbarHostState.currentSnackbarData?.dismiss()
                    val result = kotlinx.coroutines.withTimeoutOrNull(4000L) {
                        undoSnackbarHostState.showSnackbar(
                            message = "Booking #$deletedSerial deleted",
                            actionLabel = "UNDO",
                            duration = SnackbarDuration.Indefinite
                        )
                    }
                    if (result == SnackbarResult.ActionPerformed) {
                        val restored = viewModel.restoreDeletedRecord(rec, binId)
                        if (restored) {
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        }
                    } else {
                        undoSnackbarHostState.currentSnackbarData?.dismiss()
                    }
                }
            },
            onDismiss = { recordToDelete = null }
        )
    }

    // Quick Receive Payment Dialog (+₹ Pay)
    quickPayRecord?.let { rec ->
        QuickPayRecordDialog(
            record = rec,
            onDismiss = { quickPayRecord = null },
            onConfirmPayment = { addedAmount, paymentModeNote, paymentDate ->
                val totalAmount = rec.calculateTotalAmountMultiVariety()
                val newPaid = (rec.amountPaid + addedAmount).coerceAtMost(totalAmount)
                val newStatus = when {
                    totalAmount - newPaid <= 0.01 -> "Fully Paid"
                    newPaid > 0.0 -> "Advance Paid"
                    else -> "Pending"
                }
                val existingHistory = parsePaymentHistory(
                    rec.paymentHistoryJson,
                    rec.amountPaid,
                    rec.bookingDate
                )
                val newInstallment = PaymentInstallment(
                    amount = addedAmount,
                    date = paymentDate.ifBlank { recordsFormatDdMmYyyy() },
                    modeNote = paymentModeNote,
                    typeLabel = if (totalAmount - newPaid <= 0.01) "Final Payment" else "Quick Payment"
                )
                val updatedHistoryJson = serializePaymentHistory(existingHistory + newInstallment)
                coroutineScope.launch(Dispatchers.IO) {
                    viewModel.updateRecordSync(
                        rec.copy(
                            amountPaid = newPaid,
                            paymentStatus = newStatus,
                            paymentHistoryJson = updatedHistoryJson
                        )
                    )
                    withContext(Dispatchers.Main) {
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(
                            context,
                            "${AppFormatter.formatMoneyWhole(addedAmount)} recorded via $paymentModeNote",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                quickPayRecord = null
            }
        )
    }

    // Export Register Action Sheet (Text Summary / Branded A4 PDF / Excel CSV)
    if (showExportSheet) {
        val activeFilterLabel = buildString {
            append(
                when (activeChipKey) {
                    "Pending" -> "Pending Due"
                    "Advance Paid" -> "Partial"
                    "Fully Paid" -> "Paid"
                    else -> activeChipKey
                }
            )
            if (!selectedVillage.isNullOrBlank()) {
                append(" · $selectedVillage")
            }
            if (dateRangeFilter != RecordsDateRangeFilter.ALL_TIME) {
                append(" · ${dateRangeFilter.label}")
            }
        }
        RecordsExportActionSheet(
            bookTitle = bookTitle,
            recordCount = displayedRecords.size,
            activeFilterLabel = activeFilterLabel,
            isExporting = isExporting,
            onDismiss = { showExportSheet = false },
            onShareTextSummary = {
                showExportSheet = false
                if (displayedRecords.isEmpty()) {
                    Toast.makeText(context, "No records to share", Toast.LENGTH_SHORT).show()
                } else {
                    val shareText = buildRecordsLedgerShareText(
                        title = bookTitle,
                        records = displayedRecords,
                        unitLabel = quantityUnitLabel
                    )
                    shareTextPlain(context, "$bookTitle Summary", shareText)
                }
            },
            onExportPdf = {
                val snapshot = displayedRecords.toList()
                isExporting = true
                coroutineScope.launch {
                    try {
                        val rows = snapshot.map { cropRecordToExportRow(it, bookTitleName, quantityUnitLabel) }
                        generateAndShareRegisterPdf(
                            context = context,
                            businessInfo = businessInfo,
                            bookTitle = bookTitle,
                            filterLabel = activeFilterLabel,
                            rows = rows,
                            filePrefix = bookTitleName
                        )
                    } finally {
                        isExporting = false
                        showExportSheet = false
                    }
                }
            },
            onExportCsv = {
                val snapshot = displayedRecords.toList()
                isExporting = true
                coroutineScope.launch {
                    try {
                        val rows = snapshot.map { cropRecordToExportRow(it, bookTitleName, quantityUnitLabel) }
                        generateAndShareRegisterCsv(
                            context = context,
                            bookTitle = bookTitle,
                            rows = rows,
                            filePrefix = bookTitleName
                        )
                    } finally {
                        isExporting = false
                        showExportSheet = false
                    }
                }
            },
            onOpenVillageDispatch = {
                showExportSheet = false
                showVillageDispatchSheet = true
            }
        )
    }

    // Village / Route-Wise Dispatch & Truck Loading Sheet
    if (showVillageDispatchSheet) {
        VillageDispatchFilterSheet(
            records = bookBaseRecords,
            bookTitle = bookTitle,
            isDark = isDark,
            isAmoled = isAmoled,
            accentColor = paletteColor,
            onDismiss = { showVillageDispatchSheet = false }
        )
    }

    // Bulk Mark Received Confirmation Dialog (with selectable Received Date)
    if (showBulkMarkReceivedConfirm && selectedRecordsList.isNotEmpty()) {
        val eligibleToReceive = remember(selectedRecordsList) {
            selectedRecordsList.filter {
                val isCanc = it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)
                !isCanc && !it.isReceived
            }
        }
        val todayIso = remember {
            recordsFormatIsoUtc(Date())
        }
        var selectedReceivedDate by remember { mutableStateOf(todayIso) }
        var showReceivedDatePicker by remember { mutableStateOf(false) }
        val emeraldAccent = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)

        MorphAlertDialog(
            onDismissRequest = { showBulkMarkReceivedConfirm = false },
            icon = {
                ThemedIcon(
                    imageVector = Icons.Rounded.Inventory2,
                    contentDescription = null,
                    tint = emeraldAccent
                )
            },
            title = {
                Text(
                    text = "Mark ${eligibleToReceive.size} booking${if (eligibleToReceive.size == 1) "" else "s"} as Received?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (eligibleToReceive.isEmpty()) {
                            "All selected bookings are already marked as received or cancelled."
                        } else {
                            "Confirm delivery date for ${eligibleToReceive.size} pending booking${if (eligibleToReceive.size == 1) "" else "s"}."
                        },
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (eligibleToReceive.isNotEmpty()) {
                        Surface(
                            onClick = { showReceivedDatePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            color = emeraldAccent.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f),
                            border = BorderStroke(0.75.dp, emeraldAccent.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bulk_mark_received_date_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = "Select received date",
                                    tint = emeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Received Date",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = AppFormatter.formatDisplayDateString(selectedReceivedDate),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Change",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emeraldAccent
                                )
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showBulkMarkReceivedConfirm = false },
                    modifier = Modifier.testTag("bulk_mark_received_cancel_button")
                ) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    enabled = eligibleToReceive.isNotEmpty(),
                    onClick = {
                        val toUpdate = eligibleToReceive.toList()
                        val dateToSave = selectedReceivedDate
                        showBulkMarkReceivedConfirm = false
                        selectedIds = emptySet()
                        coroutineScope.launch(Dispatchers.IO) {
                            toUpdate.forEach { rec ->
                                viewModel.updateRecordSync(
                                    rec.copy(
                                        isReceived = true,
                                        receivedDate = dateToSave
                                    )
                                )
                            }
                            withContext(Dispatchers.Main) {
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                Toast.makeText(
                                    context,
                                    "Marked ${toUpdate.size} booking${if (toUpdate.size == 1) "" else "s"} Received (${AppFormatter.formatDisplayDateString(dateToSave)})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent, contentColor = Color.White),
                    modifier = Modifier.testTag("bulk_mark_received_confirm_button")
                ) {
                    Text("Confirm Received", fontWeight = FontWeight.Bold)
                }
            }
        )

        if (showReceivedDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = runCatching {
                    recordsParseIsoUtc(selectedReceivedDate)?.time
                }.getOrNull() ?: System.currentTimeMillis()
            )
            DatePickerDialog(
                onDismissRequest = { showReceivedDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                selectedReceivedDate = recordsFormatIsoUtc(Date(millis))
                            }
                            showReceivedDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showReceivedDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }

    // Bulk Mark Paid Confirmation Dialog
    if (showBulkMarkPaidConfirm && selectedRecordsList.isNotEmpty()) {
        val pendingSelectedTotal = remember(selectedRecordsList) {
            selectedRecordsList.sumOf {
                if (it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
                else it.calculateRemainingBalance().coerceAtLeast(0.0)
            }
        }
        BulkMarkPaidConfirmationDialog(
            selectedCount = selectedRecordsList.size,
            pendingAmount = pendingSelectedTotal,
            onDismiss = { showBulkMarkPaidConfirm = false },
            onConfirm = {
                val toSettle = selectedRecordsList.filter { rec ->
                    val isCanc = rec.isCancelled || rec.paymentStatus.equals("Cancelled", ignoreCase = true)
                    !isCanc && rec.calculateRemainingBalance() > 0.01
                }
                showBulkMarkPaidConfirm = false
                selectedIds = emptySet()
                coroutineScope.launch(Dispatchers.IO) {
                    val todayStr = recordsFormatIsoLocal()
                    toSettle.forEach { rec ->
                        val total = rec.calculateTotalAmountMultiVariety()
                        val added = (total - rec.amountPaid).coerceAtLeast(0.0)
                        val existingHistory = parsePaymentHistory(
                            rec.paymentHistoryJson,
                            rec.amountPaid,
                            rec.bookingDate
                        )
                        val finalInst = PaymentInstallment(
                            amount = added,
                            date = todayStr,
                            modeNote = "Bulk Settled",
                            typeLabel = "Final Payment"
                        )
                        viewModel.updateRecordSync(
                            rec.copy(
                                amountPaid = total,
                                paymentStatus = "Fully Paid",
                                paymentHistoryJson = serializePaymentHistory(existingHistory + finalInst)
                            )
                        )
                    }
                    withContext(Dispatchers.Main) {
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        if (toSettle.isNotEmpty()) {
                            completionBurst?.trigger(
                                title = "Payments Settled",
                                subtitle = "${toSettle.size} booking${if (toSettle.size == 1) "" else "s"} marked paid"
                            )
                        }
                        Toast.makeText(
                            context,
                            "Marked ${toSettle.size} booking${if (toSettle.size == 1) "" else "s"} Fully Paid",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    // Bulk Delete Confirmation Dialog
    if (showBulkDeleteConfirm && selectedRecordsList.isNotEmpty()) {
        MorphAlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            title = {
                Text(
                    text = "Delete ${selectedRecordsList.size} booking${if (selectedRecordsList.size == 1) "" else "s"}?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will move the selected ${selectedRecordsList.size} booking${if (selectedRecordsList.size == 1) "" else "s"} to the Recycle Bin.",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteConfirm = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = selectedRecordsList.toList()
                        toDelete.forEach { viewModel.deleteRecord(it) }
                        selectedIds = emptySet()
                        showBulkDeleteConfirm = false
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(context, "Deleted ${toDelete.size} bookings", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.testTag("multi_select_confirm_delete_button")
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun FarmerRecordCard(
    record: CropRecord,
    searchQuery: String = "",
    isSelected: Boolean = false,
    inSelectionMode: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onQuickPay: () -> Unit = {},
    onCallFarmer: () -> Unit,
    onToggleReceived: () -> Unit = {},
    onEdit: () -> Unit,
    onRepeatBooking: () -> Unit = {},
    onDelete: () -> Unit,
    onOpenDetail: () -> Unit,
    backdrop: Backdrop? = null,
    paletteColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    var showMoreMenu by remember { mutableStateOf(false) }
    var moreAnchorBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val moreRecoil = rememberMorphTriggerRecoilController()
    val morphController = LocalRecordCardMorphController.current
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    val groupingPref = DisplayPreferences.numberGrouping
    val isDarkOrAmoled = isDark || isAmoled
    val isCancelled = record.isCancelled || record.paymentStatus.equals("Cancelled", ignoreCase = true)
    val totalAmount = remember(
        record.id,
        record.quantity,
        record.varietyLinesJson,
        record.serviceType,
        record.notes,
        record.landAreaAcres
    ) {
        record.calculateTotalAmountMultiVariety()
    }
    val remBalance = remember(totalAmount, record.amountPaid, isCancelled) {
        if (isCancelled) 0.0 else record.calculateRemainingBalance()
    }
    val formattedTotal = remember(totalAmount, groupingPref) {
        AppFormatter.formatMoneyWhole(totalAmount)
    }
    val formattedPaid = remember(record.amountPaid, groupingPref) {
        AppFormatter.formatMoneyWhole(record.amountPaid)
    }
    val formattedRemaining = remember(remBalance, isCancelled, groupingPref) {
        when {
            isCancelled -> "Cancelled"
            remBalance > 0.01 -> AppFormatter.formatMoneyWhole(remBalance)
            else -> "Settled"
        }
    }
    val formattedBookingDate = remember(record.id, record.bookingDate) {
        if (record.bookingDate.isNotBlank()) AppFormatter.formatDisplayDateString(record.bookingDate) else ""
    }
    val paidRatio = remember(totalAmount, record.amountPaid, record.paymentStatus, isCancelled) {
        if (totalAmount > 0.01) {
            (record.amountPaid / totalAmount).toFloat().coerceIn(0f, 1f)
        } else if (record.isPaymentCleared()) 1f else 0f
    }

    val initial = remember(record.farmerName) {
        record.farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    }
    val cardShape = appCardShape()
    val statusLabel = remember(record.isCancelled, record.paymentStatus, record.isReceived, record.amountPaid, totalAmount) {
        recordStatusKey(record)
    }
    val statusAccent = remember(record.isCancelled, record.paymentStatus, record.isReceived, record.amountPaid, totalAmount, isDarkOrAmoled) {
        recordStatusColor(record, isDarkOrAmoled)
    }
    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val red = if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    val avatarBrush = remember(isSelected, paletteColor, statusAccent, isDarkOrAmoled) {
        if (isSelected) {
            Brush.linearGradient(listOf(paletteColor, paletteColor.copy(alpha = 0.85f)))
        } else {
            Brush.linearGradient(
                listOf(
                    paletteColor.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.22f),
                    statusAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f)
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    cardBounds = coords.boundsInRoot()
                }
            }
            .expressiveExpand()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = if (isSelected) paletteColor else null,
                activeBorderWidthDp = 1.8f
            )
            .iosPressScale(scaleDown = 0.978f)
            .waterDropRipple(shape = cardShape)
            .clip(cardShape)
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                        onToggleSelect()
                    } else {
                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                        cardBounds?.let { morphController?.captureCropBounds(it) }
                        onOpenDetail()
                    }
                },
                onLongClick = {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    onToggleSelect()
                }
            )
            .testTag("farmer_record_card_${record.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val barWidthPx = 3.5.dp.toPx()
                    val insetPx = 12.dp.toPx()
                    val barHeight = (size.height - insetPx * 2f).coerceAtLeast(0f)
                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = statusAccent,
                            topLeft = Offset(0f, insetPx),
                            size = Size(barWidthPx, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
                // Row 1: Tonal Gradient Initial Avatar + Farmer Name + #Serial + Date + Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(avatarBrush)
                            .border(
                                1.25.dp,
                                if (isSelected) paletteColor else paletteColor.copy(alpha = if (isDark || isAmoled) 0.55f else 0.35f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            ThemedIcon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        } else {
                            Text(
                                text = initial,
                                color = if (isDark || isAmoled) Color.White else paletteColor,
                                fontSize = 17.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        HighlightedText(
                            text = record.farmerName.ifBlank { "Farmer Name Not Specified" },
                            query = searchQuery,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark || isAmoled) Color.White else Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            isDark = isDark
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (record.serialNumber.isNotBlank()) {
                                Surface(
                                    shape = appSmallShape(),
                                    color = paletteColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                                    border = BorderStroke(
                                        0.75.dp,
                                        paletteColor.copy(alpha = if (isDark || isAmoled) 0.36f else 0.26f)
                                    )
                                ) {
                                    HighlightedText(
                                        text = "#${record.serialNumber}",
                                        query = searchQuery,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark || isAmoled) Color.White else paletteColor,
                                        isDark = isDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                            if (formattedBookingDate.isNotBlank()) {
                                Text(
                                    text = "• $formattedBookingDate",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    val badgeShape = appSmallShape()
                    val paymentBadgeLabel = remember(isCancelled, remBalance, record.amountPaid) {
                        when {
                            isCancelled -> "Cancelled"
                            remBalance <= 0.01 -> "Paid"
                            record.amountPaid > 0.01 -> "Partial"
                            else -> "Pending"
                        }
                    }
                    val paymentBadgeColor = remember(isCancelled, remBalance, record.amountPaid, isDarkOrAmoled, emerald, red) {
                        when {
                            isCancelled -> if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
                            remBalance <= 0.01 -> emerald
                            record.amountPaid > 0.01 -> if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
                            else -> red
                        }
                    }
                    val deliveryUrgency = remember(record.id, record.expectedDelivery, isCancelled, record.isReceived) {
                        computeDeliveryUrgency(record.expectedDelivery, isCancelled, record.isReceived)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (record.isReceived && !isCancelled) {
                            Box(
                                modifier = Modifier
                                    .clip(badgeShape)
                                    .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f), shape = badgeShape)
                                    .border(BorderStroke(0.75.dp, emerald.copy(alpha = 0.48f)), shape = badgeShape)
                                    .padding(horizontal = 7.dp, vertical = 3.5.dp)
                                    .testTag("record_received_badge_${record.id}")
                            ) {
                                Text(
                                    text = "✓ Received",
                                    color = emerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        } else if (deliveryUrgency == DeliveryUrgency.OVERDUE) {
                            Box(
                                modifier = Modifier
                                    .clip(badgeShape)
                                    .background(red.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f), shape = badgeShape)
                                    .border(BorderStroke(0.75.dp, red.copy(alpha = 0.44f)), shape = badgeShape)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                    .testTag("record_delivery_overdue_${record.id}")
                            ) {
                                Text(
                                    text = "Delivery Overdue",
                                    color = red,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        } else if (deliveryUrgency == DeliveryUrgency.SOON) {
                            Box(
                                modifier = Modifier
                                    .clip(badgeShape)
                                    .background(paletteColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.11f), shape = badgeShape)
                                    .border(BorderStroke(0.75.dp, paletteColor.copy(alpha = 0.36f)), shape = badgeShape)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                    .testTag("record_delivery_soon_${record.id}")
                            ) {
                                Text(
                                    text = "Delivering Soon",
                                    color = paletteColor,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(paymentBadgeColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.13f), shape = badgeShape)
                                .border(BorderStroke(0.75.dp, paymentBadgeColor.copy(alpha = 0.40f)), shape = badgeShape)
                                .padding(horizontal = 8.dp, vertical = 3.5.dp)
                        ) {
                            Text(
                                text = paymentBadgeLabel,
                                color = paymentBadgeColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Address & Booked chip row
                val isSiteVisit = record.serviceType.equals("Site Visit", ignoreCase = true) ||
                    record.serviceType.equals("Site Visits", ignoreCase = true) ||
                    record.serviceType.equals("SiteVisit", ignoreCase = true)
                val isRootstock = record.serviceType.equals("Rootstocks", ignoreCase = true) ||
                    record.serviceType.contains("Rootstock", ignoreCase = true)
                val showBookedChip = !isSiteVisit
                val parsedVarietyLines = remember(record.id, record.varietyLinesJson) {
                    if (record.varietyLinesJson.isNotBlank()) parseVarietyLines(record.varietyLinesJson) else emptyList()
                }
                val bookedCount = remember(parsedVarietyLines, record.quantity) {
                    if (parsedVarietyLines.isNotEmpty()) {
                        parsedVarietyLines.sumOf { it.effectiveQuantity }
                    } else {
                        record.quantity
                    }
                }
                val formattedBookedCount = remember(bookedCount, groupingPref) {
                    AppFormatter.formatNumber(bookedCount)
                }
                val bookedUnit = if (isRootstock) {
                    if (bookedCount == 1) "rootstock" else "rootstocks"
                } else {
                    "plants"
                }

                if (record.farmerAddress.isNotBlank() || showBookedChip) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val fullBookedText = "Booked: $formattedBookedCount $bookedUnit"
                        val bookedChipText = if (maxWidth < 240.dp || (fullBookedText.length > 22 && maxWidth < 280.dp)) {
                            "Booked: $formattedBookedCount"
                        } else {
                            fullBookedText
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (record.farmerAddress.isNotBlank()) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    HighlightedText(
                                        text = record.farmerAddress,
                                        query = searchQuery,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        isDark = isDark
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            if (showBookedChip) {
                                val isZeroBooked = bookedCount <= 0
                                val chipAccent = if (isZeroBooked) Color(0xFF64748B) else paletteColor
                                Surface(
                                    shape = appSmallShape(),
                                    color = chipAccent.copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f),
                                    border = BorderStroke(0.75.dp, chipAccent.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = bookedChipText,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark || isAmoled) (if (isZeroBooked) Color(0xFF94A3B8) else Color.White) else chipAccent,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Location link / Site visit location
                if (record.location.isNotBlank()) {
                    if (MapHelper.isGoogleMapsUrl(record.location)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(appSmallShape())
                                .clickable { MapHelper.openGoogleMaps(context, record.location) }
                                .padding(vertical = 1.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Place,
                                contentDescription = "Open in Google Maps",
                                tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Open Location in Google Maps",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else if (isSiteVisit) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            HighlightedText(
                                text = "Location: ${record.location}",
                                query = searchQuery,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                isDark = isDark
                            )
                        }
                    }
                }

                if (record.contactNumber.isNotBlank()) {
                    val callTint = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(appSmallShape())
                            .clickable { onCallFarmer() }
                            .padding(vertical = 2.dp)
                            .testTag("record_call_phone_${record.id}")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call farmer",
                            tint = callTint,
                            modifier = Modifier.size(14.dp)
                        )
                        HighlightedText(
                            text = record.contactNumber,
                            query = searchQuery,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = callTint,
                            maxLines = 1,
                            isDark = isDark
                        )
                    }
                }

                // Multi-variety Pill Row (FlowRow up to 3 pills + "+N more"), else clean single-line fallback
                if (parsedVarietyLines.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val shown = parsedVarietyLines.take(3)
                        shown.forEach { line ->
                            val label = line.variety.trim().ifBlank { line.rootstock.trim() }.ifBlank { "Item" }
                            val qty = line.effectiveQuantity
                            Surface(
                                shape = appSmallShape(),
                                color = paletteColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.08f),
                                border = BorderStroke(0.5.dp, paletteColor.copy(alpha = 0.24f))
                            ) {
                                Text(
                                    text = if (qty > 0) "$label · $qty" else label,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark || isAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                        }
                        if (parsedVarietyLines.size > 3) {
                            Surface(
                                shape = appSmallShape(),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = "+${parsedVarietyLines.size - 3} more",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                        }
                    }
                } else {
                    val specDetail = remember(record.id, record.plantVariety, record.rootstock, record.quantity, isRootstock, isSiteVisit) {
                        buildString {
                            if (record.plantVariety.isNotBlank()) append(record.plantVariety)
                            if (record.rootstock.isNotBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append(record.rootstock)
                            }
                            val unitLabel = when {
                                isRootstock -> "Roots"
                                isSiteVisit -> "Visits"
                                else -> "Plants"
                            }
                            if (isNotEmpty()) append(" • ")
                            append("${record.quantity} $unitLabel")
                        }
                    }
                    Text(
                        text = specDetail.ifBlank { "${record.quantity} Units" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 3-Column Financial Strip + Mini Animated Payment Progress Bar
                val finShape = appSmallShape()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(finShape)
                        .background(
                            if (isAmoled) Color.White.copy(alpha = 0.05f)
                            else if (isDark) Color.White.copy(alpha = 0.06f)
                            else Color.Black.copy(alpha = 0.035f)
                        )
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), finShape)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val finTnum = remember { TextStyle(fontFeatureSettings = "tnum") }
                        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formattedTotal,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark || isAmoled) Color.White else Color(0xFF0F172A),
                                style = finTnum,
                                maxLines = 1
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Paid",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formattedPaid,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                style = finTnum,
                                maxLines = 1
                            )
                        }

                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Due",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formattedRemaining,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    record.isCancelled -> MaterialTheme.colorScheme.onSurfaceVariant
                                    remBalance > 0.01 -> red
                                    else -> emerald
                                },
                                style = finTnum,
                                maxLines = 1
                            )
                        }
                    }

                    if (!record.isCancelled) {
                        LiquidMercuryPaymentBar(
                            targetProgress = paidRatio,
                            fillColor = emerald,
                            barHeight = 4.dp,
                            animationKey = record.id,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (remBalance > 0.01 && record.amountPaid > 0.01) {
                            val lastPaymentHint = remember(record.id, record.paymentHistoryJson, record.amountPaid, record.bookingDate) {
                                formatLastPaymentHint(record.paymentHistoryJson, record.amountPaid, record.bookingDate)
                            }
                            if (!lastPaymentHint.isNullOrBlank()) {
                                Text(
                                    text = lastPaymentHint,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("record_last_payment_hint_${record.id}")
                                )
                            }
                        }
                    }
                }

                // Clean 4-Action Card Dock: WhatsApp, +₹ Pay (when due > 0), Details, More (⋯)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Direct 1-Tap WhatsApp Reminder
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF16A34A).copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                            .border(0.75.dp, Color(0xFF16A34A).copy(alpha = 0.36f), CircleShape)
                            .waterDropRipple(color = Color(0xFF16A34A), shape = CircleShape)
                            .iosPressable {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                if (record.contactNumber.isNotBlank()) {
                                    val summary = if (parsedVarietyLines.isNotEmpty()) {
                                        parsedVarietyLines.take(2).joinToString(", ") {
                                            it.variety.trim().ifBlank { it.rootstock.trim() }.ifBlank { "Item" }
                                        }
                                    } else record.plantVariety
                                    val msg = buildDirectWhatsAppReminderMessage(
                                        farmerName = record.farmerName,
                                        serialNumber = record.serialNumber,
                                        totalAmount = totalAmount,
                                        amountPaid = record.amountPaid,
                                        dueAmount = remBalance,
                                        varietySummary = summary,
                                        expectedDelivery = record.expectedDelivery
                                    )
                                    WhatsAppHelper.openWhatsAppChat(context, record.contactNumber, msg)
                                } else {
                                    Toast.makeText(context, "No contact number available", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .testTag("record_whatsapp_${record.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Send WhatsApp Reminder",
                            tint = if (isDark || isAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // 2. 1-Tap Quick Receive Payment (+₹ Pay)
                    if (!record.isCancelled && remBalance > 0.01) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .interactiveLiquidPress(
                                    shape = RoundedCornerShape(percent = 50),
                                    isWidePill = true
                                )
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                                .border(0.75.dp, emerald.copy(alpha = 0.45f), RoundedCornerShape(percent = 50))
                                .waterDropRipple(color = emerald, shape = RoundedCornerShape(percent = 50))
                                .iosPressable {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onQuickPay()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("record_quick_pay_${record.id}")
                        ) {
                            Text(
                                text = "+₹ Pay",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = emerald,
                                maxLines = 1
                            )
                        }
                    }

                    // 3. View Details pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .interactiveLiquidPress(
                                shape = RoundedCornerShape(percent = 50),
                                isWidePill = true
                            )
                            .clip(RoundedCornerShape(percent = 50))
                            .background(paletteColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.10f))
                            .border(0.75.dp, paletteColor.copy(alpha = 0.34f), RoundedCornerShape(percent = 50))
                            .waterDropRipple(color = paletteColor, shape = RoundedCornerShape(percent = 50))
                            .iosPressable {
                                haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                                cardBounds?.let { morphController?.captureCropBounds(it) }
                                onOpenDetail()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Details",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = paletteColor,
                            maxLines = 1
                        )
                        ThemedIcon(
                            imageVector = Icons.AutoMirrored.Default.KeyboardArrowRight,
                            contentDescription = "View Details",
                            tint = paletteColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // 4. More (⋯) Liquid Glass MorphPopupMenu
                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .morphMenuTriggerRecoil(moreRecoil)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.localToWindow(Offset.Zero)
                                    val sz = coords.size
                                    moreAnchorBounds = androidx.compose.ui.geometry.Rect(
                                        pos.x, pos.y, pos.x + sz.width, pos.y + sz.height
                                    )
                                }
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f))
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), CircleShape)
                                .waterDropRipple(shape = CircleShape)
                                .iosPressable {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    showMoreMenu = true
                                }
                                .testTag("record_more_menu_${record.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "More actions",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        MorphPopupMenu(
                            expanded = showMoreMenu,
                            anchorBounds = moreAnchorBounds ?: androidx.compose.ui.geometry.Rect.Zero,
                            onDismissRequest = { showMoreMenu = false },
                            width = 200.dp,
                            triggerRecoil = moreRecoil
                        ) {
                            if (!isCancelled) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (record.isReceived) "Unmark Received" else "Mark Received",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    leadingIcon = {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = emerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onToggleReceived()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Edit Booking", fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = paletteColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Repeat Booking", fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = paletteColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onRepeatBooking()
                                }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Delete",
                                        fontWeight = FontWeight.Bold,
                                        color = red
                                    )
                                },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = red,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableRecordItem(
    record: CropRecord,
    onQuickPay: () -> Unit = {},
    onToggleReceived: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val isCancelled = record.isCancelled || record.paymentStatus.equals("Cancelled", ignoreCase = true)
    val remBalance = remember(record.id, record.quantity, record.varietyLinesJson, record.serviceType, record.notes, record.landAreaAcres, record.amountPaid, isCancelled) {
        if (isCancelled) 0.0 else record.calculateRemainingBalance()
    }
    val swipeRightIsPay = !isCancelled && remBalance > 0.01
    val swipeRightLabel = if (swipeRightIsPay) "+₹ Pay" else if (!isCancelled && !record.isReceived) "Mark Received" else "Received ✓"

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    if (swipeRightIsPay) {
                        onQuickPay()
                    } else if (!isCancelled && !record.isReceived) {
                        onToggleReceived()
                    }
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    if (record.contactNumber.isNotBlank()) {
                        val totalAmt = record.calculateTotalAmountMultiVariety()
                        val msg = buildDirectWhatsAppReminderMessage(
                            farmerName = record.farmerName,
                            serialNumber = record.serialNumber,
                            totalAmount = totalAmt,
                            amountPaid = record.amountPaid,
                            dueAmount = remBalance,
                            varietySummary = record.plantVariety,
                            expectedDelivery = record.expectedDelivery
                        )
                        WhatsAppHelper.openWhatsAppChat(context, record.contactNumber, msg)
                    } else {
                        Toast.makeText(
                            context,
                            "No contact number available for ${record.farmerName.ifBlank { "Farmer" }}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    false
                }
                else -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = !isCancelled && (swipeRightIsPay || !record.isReceived),
        enableDismissFromEndToStart = true,
        modifier = modifier,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            if (direction != SwipeToDismissBoxValue.Settled) {
                val isStartToEnd = direction == SwipeToDismissBoxValue.StartToEnd
                val alignment = if (isStartToEnd) Alignment.CenterStart else Alignment.CenterEnd
                val icon = if (isStartToEnd) Icons.Rounded.CheckCircle else Icons.Default.Chat
                val text = if (isStartToEnd) swipeRightLabel else "WhatsApp"
                val trayShape = appCardShape()
                val isDark = isAppInDarkMode()

                val trayBrush = if (isStartToEnd) {
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF059669).copy(alpha = if (isDark) 0.42f else 0.30f),
                            Color(0xFF059669).copy(alpha = if (isDark) 0.22f else 0.14f),
                            Color.Transparent
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF16A34A).copy(alpha = if (isDark) 0.22f else 0.14f),
                            Color(0xFF16A34A).copy(alpha = if (isDark) 0.42f else 0.30f)
                        )
                    )
                }
                val trayBorderBrush = Brush.horizontalGradient(
                    if (isStartToEnd) {
                        listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color(0xFF6EE7B7).copy(alpha = 0.32f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color.Transparent,
                            Color(0xFF86EFAC).copy(alpha = 0.32f),
                            Color.White.copy(alpha = 0.35f)
                        )
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = 4.dp,
                            shape = trayShape,
                            spotColor = Color.Black.copy(alpha = 0.05f),
                            ambientColor = Color.Black.copy(alpha = 0.02f)
                        )
                        .clip(trayShape)
                        .background(trayBrush, shape = trayShape)
                        .border(BorderStroke(1.dp, trayBorderBrush), shape = trayShape)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    contentAlignment = alignment
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isStartToEnd) {
                            ThemedIcon(
                                imageVector = icon,
                                contentDescription = swipeRightLabel,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = text,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        } else {
                            Text(
                                text = text,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            ThemedIcon(
                                imageVector = icon,
                                contentDescription = "Swipe to Send WhatsApp Reminder",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        content = { content() }
    )
}
