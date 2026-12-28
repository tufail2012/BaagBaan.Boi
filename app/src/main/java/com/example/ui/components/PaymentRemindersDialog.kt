@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.data.BusinessInfoRepository
import com.example.data.CropRecord
import com.example.data.FirestoreSyncManager
import com.example.data.GardenPlanningEntry
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmountMultiVariety
import com.example.ui.CropViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosSwipeBack
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.util.SerialNumberUtils
import com.example.util.WhatsAppHelper
import com.example.util.rememberScrollHapticFeedback
import com.example.widget.PendingPaymentsWidgetUpdater
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

data class PendingPaymentItem(
    val id: Long,
    val serialNumber: String,
    val farmerName: String,
    val contactNumber: String,
    val amountDue: Double,
    val totalCost: Double,
    val amountPaid: Double,
    val paymentStatus: String,
    val serviceType: String,
    val source: String, // "CROP" or "GARDEN"
    val farmerAddress: String = "",
    val bookingDate: String = "",
    val cropRecord: CropRecord? = null,
    val gardenEntry: GardenPlanningEntry? = null
)

private enum class DueSortOption(val label: String) {
    HIGHEST_DUE("Highest Due"),
    LOWEST_PAID_PCT("Lowest % Paid"),
    NAME_AZ("Name A–Z"),
    HIGHEST_TOTAL("Highest Total ₹");

    fun next(): DueSortOption {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

private enum class PriorityFilter(val label: String) {
    ALL_DUE("All Due"),
    OVERDUE("Overdue"),
    TODAY("Today"),
    UPCOMING("Upcoming")
}

private enum class UrgencyFilter(val label: String) {
    ALL("All"),
    UNPAID_ZERO("Unpaid 0%"),
    PARTIAL("Partial Paid"),
    UNDER_50("Under 50%"),
    OVER_25K("₹25k+ Due")
}

private enum class ReminderTone(val label: String) {
    POLITE("Polite"),
    FIRM("Firm"),
    URGENT("Urgent");

    fun next(): ReminderTone {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

private enum class ServiceFilterChip(val label: String, val accent: Color) {
    ALL("All", Color(0xFF64748B)),
    LOCAL("Local", Color(0xFF10B981)),
    IMPORTED("Imported", Color(0xFF3B82F6)),
    ROOTSTOCKS("Rootstocks", Color(0xFF8B5CF6)),
    PRUNING("Pruning", Color(0xFFF59E0B)),
    SITE_VISIT("Site Visit", Color(0xFF06B6D4)),
    GARDEN("Garden", Color(0xFF16A34A)),
    PAYFLOW("PayFlow", Color(0xFF6366F1))
}

private val DueDangerColor = Color(0xFFEF4444)
private val DueAmberColor = Color(0xFFF59E0B)
private val DueEmeraldColor = Color(0xFF10B981)
private val DueWhatsAppColor = Color(0xFF22C55E)

private val QUICK_PAYMENT_MODES = listOf("Cash", "mPay", "GPay", "Bank", "Cheque")

private fun serviceChipMatches(item: PendingPaymentItem, chip: ServiceFilterChip): Boolean {
    if (chip == ServiceFilterChip.ALL) return true
    if (chip == ServiceFilterChip.GARDEN) {
        return item.source == "GARDEN" || item.serviceType.contains("Garden", ignoreCase = true)
    }
    val s = item.serviceType.lowercase(Locale.ROOT).trim()
    return when (chip) {
        ServiceFilterChip.LOCAL -> s.contains("local")
        ServiceFilterChip.IMPORTED -> s.contains("imported")
        ServiceFilterChip.ROOTSTOCKS -> s.contains("rootstock")
        ServiceFilterChip.PRUNING -> s.contains("pruning")
        ServiceFilterChip.SITE_VISIT -> s.contains("site visit") || s.contains("sitevisit")
        else -> true
    }
}

private fun serviceBadgeAccent(item: PendingPaymentItem): Color {
    return when {
        item.source == "GARDEN" || item.serviceType.contains("Garden", ignoreCase = true) -> ServiceFilterChip.GARDEN.accent
        item.serviceType.contains("Local", ignoreCase = true) -> ServiceFilterChip.LOCAL.accent
        item.serviceType.contains("Imported", ignoreCase = true) -> ServiceFilterChip.IMPORTED.accent
        item.serviceType.contains("Rootstock", ignoreCase = true) -> ServiceFilterChip.ROOTSTOCKS.accent
        item.serviceType.contains("Pruning", ignoreCase = true) -> ServiceFilterChip.PRUNING.accent
        item.serviceType.contains("Site Visit", ignoreCase = true) -> ServiceFilterChip.SITE_VISIT.accent
        else -> Color(0xFF64748B)
    }
}

private fun paidFraction(item: PendingPaymentItem): Float {
    if (item.totalCost <= 0.0) return 0f
    return (item.amountPaid / item.totalCost).toFloat().coerceIn(0f, 1f)
}

private fun paidPercentInt(item: PendingPaymentItem): Int {
    return (paidFraction(item) * 100f).toInt().coerceIn(0, 100)
}

private fun urgencyColor(item: PendingPaymentItem): Color {
    val pct = paidPercentInt(item)
    return when {
        item.amountPaid <= 0.01 || pct == 0 -> DueDangerColor
        pct <= 50 -> DueAmberColor
        else -> DueEmeraldColor
    }
}

private fun initialsForName(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "F"
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.ROOT)
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.ROOT)
    }
}

private fun buildToneReminderMessage(
    item: PendingPaymentItem,
    tone: ReminderTone,
    businessName: String
): String {
    val farmerName = item.farmerName.trim()
    val greeting = if (farmerName.isNotBlank()) "Asalamualaikum $farmerName," else "Asalamualaikum,"
    val biz = businessName.trim().ifBlank { "BaagBaan Boi" }
    val totalStr = AppFormatter.formatMoneyWhole(item.totalCost)
    val paidStr = AppFormatter.formatMoneyWhole(item.amountPaid)
    val dueStr = AppFormatter.formatMoneyWhole(item.amountDue)
    val serialLine = if (item.serialNumber.isNotBlank()) " (#${item.serialNumber})" else ""
    val header = "Booking$serialLine — ${item.serviceType}\nTotal: $totalStr | Paid: $paidStr | Balance Due: $dueStr"
    return when (tone) {
        ReminderTone.POLITE ->
            "$greeting\n\nThis is a polite reminder regarding your pending balance of $dueStr with $biz.\n\n$header\n\nKindly share an update at your convenience. JazakAllah / Thank you!"
        ReminderTone.FIRM ->
            "$greeting\n\nYour pending balance of $dueStr with $biz is due for payment.\n\n$header\n\nPlease arrange the remaining payment at the earliest and share confirmation once paid. Thank you."
        ReminderTone.URGENT ->
            "$greeting\n\nUrgent payment reminder from $biz: your account has an overdue balance of $dueStr awaiting immediate clearance.\n\n$header\n\nPlease clear the balance of $dueStr today or call us to confirm payment timing."
    }
}

private fun buildDuesSummaryShareText(
    items: List<PendingPaymentItem>,
    totalDue: Double,
    totalPaid: Double,
    totalValue: Double
): String {
    val sb = StringBuilder()
    sb.appendLine("BaagBaan — Pending Dues Summary")
    sb.appendLine("Accounts Due: ${items.size}")
    sb.appendLine("Total Outstanding: ${AppFormatter.formatMoneyWhole(totalDue)}")
    sb.appendLine("Collected So Far: ${AppFormatter.formatMoneyWhole(totalPaid)} / ${AppFormatter.formatMoneyWhole(totalValue)}")
    sb.appendLine()
    sb.appendLine("Top Pending Farmers:")
    items.take(15).forEachIndexed { idx, item ->
        val name = item.farmerName.ifBlank { "Unknown Farmer" }
        val serial = if (item.serialNumber.isNotBlank()) " (#${item.serialNumber})" else ""
        sb.appendLine("${idx + 1}. $name$serial — ${AppFormatter.formatMoneyWhole(item.amountDue)} due")
    }
    if (items.size > 15) {
        sb.appendLine("...and ${items.size - 15} more accounts.")
    }
    return sb.toString().trim()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentRemindersDialog(
    onDismiss: () -> Unit,
    viewModel: CropViewModel? = null,
    customPaletteColor: Color? = null,
    onOpenPayFlowParty: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context, scope) }
    val firestoreSync = remember { FirestoreSyncManager() }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val navGlassEnabled = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

    val vmAccentHex by (viewModel?.accentColorHex ?: remember { MutableStateFlow(null) }).collectAsState()
    val materialPrimary = MaterialTheme.colorScheme.primary
    val paymentAccent = remember(vmAccentHex, customPaletteColor, isMaterialLook, materialPrimary) {
        when {
            isMaterialLook -> materialPrimary
            customPaletteColor != null -> customPaletteColor
            vmAccentHex != null -> try {
                Color(android.graphics.Color.parseColor(vmAccentHex))
            } catch (_: Exception) {
                materialPrimary
            }
            else -> materialPrimary
        }
    }

    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()
    var snoozeMap by remember { mutableStateOf(ReminderSnoozePreferences.getAllActiveSnoozes(context)) }
    var showSnoozed by rememberSaveable { mutableStateOf(false) }
    var isExportingPdf by remember { mutableStateOf(false) }

    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOptionName by rememberSaveable { mutableStateOf(DueSortOption.HIGHEST_DUE.name) }
    var priorityFilterName by rememberSaveable { mutableStateOf(PriorityFilter.ALL_DUE.name) }
    var urgencyFilterName by rememberSaveable { mutableStateOf(UrgencyFilter.ALL.name) }
    var serviceFilterName by rememberSaveable { mutableStateOf(ServiceFilterChip.ALL.name) }
    var reminderToneName by rememberSaveable { mutableStateOf(ReminderTone.POLITE.name) }
    var isSummaryCollapsed by rememberSaveable { mutableStateOf(false) }

    val sortOption = remember(sortOptionName) {
        DueSortOption.entries.firstOrNull { it.name == sortOptionName } ?: DueSortOption.HIGHEST_DUE
    }
    val priorityFilter = remember(priorityFilterName) {
        PriorityFilter.entries.firstOrNull { it.name == priorityFilterName } ?: PriorityFilter.ALL_DUE
    }
    val urgencyFilter = remember(urgencyFilterName) {
        UrgencyFilter.entries.firstOrNull { it.name == urgencyFilterName } ?: UrgencyFilter.ALL
    }
    val serviceFilter = remember(serviceFilterName) {
        ServiceFilterChip.entries.firstOrNull { it.name == serviceFilterName } ?: ServiceFilterChip.ALL
    }
    val reminderTone = remember(reminderToneName) {
        ReminderTone.entries.firstOrNull { it.name == reminderToneName } ?: ReminderTone.POLITE
    }

    var isRefreshing by remember { mutableStateOf(false) }
    var selectedReceiptItem by remember { mutableStateOf<PendingPaymentItem?>(null) }
    var quickPayItem by remember { mutableStateOf<PendingPaymentItem?>(null) }

    val cropRecords by db.cropRecordDao().getAllRecords().collectAsState(initial = emptyList())
    val gardenEntries by db.gardenPlanningDao().getAllEntries().collectAsState(initial = emptyList())
    val payFlowParties by db.payFlowDao().getAllParties().collectAsState(initial = emptyList())
    val payFlowTransactions by db.payFlowDao().getAllTransactions().collectAsState(initial = emptyList())

    var isInitialLoading by remember { mutableStateOf(true) }
    LaunchedEffect(cropRecords, gardenEntries) {
        if (cropRecords.isNotEmpty() || gardenEntries.isNotEmpty()) {
            isInitialLoading = false
        } else {
            delay(300)
            isInitialLoading = false
        }
    }

    val listState = rememberLazyListState()
    listState.rememberScrollHapticFeedback()
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isSearchOpen) {
        if (isSearchOpen) {
            delay(80)
            try {
                searchFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    val isListScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    LaunchedEffect(searchQuery) {
        if (isListScrolled) {
            listState.scrollToItem(0)
        }
    }

    val numberFormat = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")) }

    val allPendingRecords = remember(cropRecords, gardenEntries) {
        val list = mutableListOf<PendingPaymentItem>()
        cropRecords.forEach { crop ->
            if (crop.isCancelled || crop.paymentStatus.equals("Cancelled", ignoreCase = true)) return@forEach
            val remDue = crop.calculateRemainingBalance()
            val isPending = !crop.paymentStatus.equals("Fully Paid", ignoreCase = true) && remDue > 0.01
            if (isPending) {
                list.add(
                    PendingPaymentItem(
                        id = crop.id,
                        serialNumber = crop.serialNumber,
                        farmerName = crop.farmerName,
                        contactNumber = crop.contactNumber,
                        amountDue = remDue,
                        totalCost = crop.calculateTotalAmountMultiVariety(),
                        amountPaid = crop.amountPaid,
                        paymentStatus = crop.paymentStatus,
                        serviceType = crop.serviceType.ifBlank { "Crop Order" },
                        source = "CROP",
                        farmerAddress = crop.farmerAddress,
                        bookingDate = crop.bookingDate,
                        cropRecord = crop
                    )
                )
            }
        }
        gardenEntries.forEach { garden ->
            val remDue = (garden.totalCost - garden.amountPaid).coerceAtLeast(0.0)
            val isPending = !garden.paymentStatus.equals("Fully Paid", ignoreCase = true) && remDue > 0.01
            if (isPending) {
                list.add(
                    PendingPaymentItem(
                        id = garden.id,
                        serialNumber = garden.serialNumber,
                        farmerName = garden.farmerName,
                        contactNumber = garden.contactNumber,
                        amountDue = remDue,
                        totalCost = garden.totalCost,
                        amountPaid = garden.amountPaid,
                        paymentStatus = garden.paymentStatus,
                        serviceType = "Garden Planning",
                        source = "GARDEN",
                        farmerAddress = garden.farmerAddress,
                        bookingDate = garden.bookingDate,
                        gardenEntry = garden
                    )
                )
            }
        }
        list
    }

    val nowMillis = System.currentTimeMillis()
    val snoozedCount = remember(allPendingRecords, snoozeMap) {
        allPendingRecords.count { item ->
            val until = snoozeMap[ReminderSnoozePreferences.keyFor(item.source, item.id)] ?: 0L
            until > nowMillis
        }
    }
    val visiblePool = remember(allPendingRecords, snoozeMap, showSnoozed) {
        if (showSnoozed) allPendingRecords
        else allPendingRecords.filter { item ->
            val until = snoozeMap[ReminderSnoozePreferences.keyFor(item.source, item.id)] ?: 0L
            until <= nowMillis
        }
    }

    val overdueCount = remember(visiblePool) {
        visiblePool.count { computeDuePriorityBucket(it.bookingDate) == DuePriorityBucket.OVERDUE }
    }
    val todayCount = remember(visiblePool) {
        visiblePool.count { computeDuePriorityBucket(it.bookingDate) == DuePriorityBucket.TODAY }
    }
    val upcomingCount = remember(visiblePool) {
        visiblePool.count { computeDuePriorityBucket(it.bookingDate) == DuePriorityBucket.UPCOMING }
    }
    val pendingFarmerCount = remember(visiblePool) {
        visiblePool.map { it.farmerName.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }.toSet().size
    }

    val totalUnpaidZeroCount = remember(visiblePool) {
        visiblePool.count { it.amountPaid <= 0.01 }
    }
    val totalPartialCount = remember(visiblePool) {
        visiblePool.count { it.amountPaid > 0.01 }
    }
    val payFlowSnapshot = remember(payFlowParties, payFlowTransactions) {
        computePayFlowUdhaarSnapshot(payFlowParties, payFlowTransactions)
    }
    val payFlowRecoverable = remember(payFlowSnapshot, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        val qDigits = q.filter { it.isDigit() }
        payFlowSnapshot.computedParties
            .filter { it.netBalance > 0.01 }
            .filter { cp ->
                if (q.isBlank()) true else {
                    cp.party.name.lowercase(Locale.ROOT).contains(q) ||
                        cp.party.notes.lowercase(Locale.ROOT).contains(q) ||
                        cp.party.address.lowercase(Locale.ROOT).contains(q) ||
                        cp.party.category.lowercase(Locale.ROOT).contains(q) ||
                        (qDigits.isNotEmpty() && cp.party.phone.filter { it.isDigit() }.contains(qDigits)) ||
                        cp.party.phone.lowercase(Locale.ROOT).contains(q)
                }
            }
            .sortedByDescending { it.netBalance }
    }

    val showPayFlowSection = (serviceFilter == ServiceFilterChip.ALL || serviceFilter == ServiceFilterChip.PAYFLOW) &&
        payFlowRecoverable.isNotEmpty()

    val serviceCounts = remember(visiblePool, payFlowRecoverable) {
        ServiceFilterChip.entries.associateWith { chip ->
            when (chip) {
                ServiceFilterChip.PAYFLOW -> payFlowRecoverable.size
                ServiceFilterChip.ALL -> visiblePool.size + payFlowRecoverable.size
                else -> visiblePool.count { serviceChipMatches(it, chip) }
            }
        }
    }

    val pendingItems = remember(visiblePool, searchQuery, priorityFilter, urgencyFilter, serviceFilter, sortOption) {
        if (serviceFilter == ServiceFilterChip.PAYFLOW) return@remember emptyList()
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        val filtered = visiblePool.filter { item ->
            val matchesSearch = if (q.isBlank()) true else {
                item.farmerName.lowercase(Locale.ROOT).contains(q) ||
                    item.serialNumber.lowercase(Locale.ROOT).contains(q) ||
                    item.contactNumber.contains(q) ||
                    item.farmerAddress.lowercase(Locale.ROOT).contains(q) ||
                    item.serviceType.lowercase(Locale.ROOT).contains(q)
            }
            val matchesPriority = when (priorityFilter) {
                PriorityFilter.ALL_DUE -> true
                PriorityFilter.OVERDUE -> computeDuePriorityBucket(item.bookingDate) == DuePriorityBucket.OVERDUE
                PriorityFilter.TODAY -> computeDuePriorityBucket(item.bookingDate) == DuePriorityBucket.TODAY
                PriorityFilter.UPCOMING -> computeDuePriorityBucket(item.bookingDate) == DuePriorityBucket.UPCOMING
            }
            val matchesService = serviceChipMatches(item, serviceFilter)
            val matchesUrgency = when (urgencyFilter) {
                UrgencyFilter.ALL -> true
                UrgencyFilter.UNPAID_ZERO -> item.amountPaid <= 0.01
                UrgencyFilter.PARTIAL -> item.amountPaid > 0.01
                UrgencyFilter.UNDER_50 -> paidPercentInt(item) < 50
                UrgencyFilter.OVER_25K -> item.amountDue >= 25_000.0
            }
            matchesSearch && matchesPriority && matchesService && matchesUrgency
        }
        when (sortOption) {
            DueSortOption.HIGHEST_DUE -> filtered.sortedWith(
                compareByDescending<PendingPaymentItem> { it.amountDue }
                    .thenComparator { a, b -> SerialNumberUtils.compareSerials(a.serialNumber, b.serialNumber) }
            )
            DueSortOption.LOWEST_PAID_PCT -> filtered.sortedWith(
                compareBy<PendingPaymentItem> { paidFraction(it) }
                    .thenByDescending { it.amountDue }
            )
            DueSortOption.NAME_AZ -> filtered.sortedWith(
                compareBy<PendingPaymentItem> { it.farmerName.lowercase(Locale.ROOT) }
                    .thenByDescending { it.amountDue }
            )
            DueSortOption.HIGHEST_TOTAL -> filtered.sortedWith(
                compareByDescending<PendingPaymentItem> { it.totalCost }
                    .thenByDescending { it.amountDue }
            )
        }
    }

    val totalOutstanding = remember(pendingItems) { pendingItems.sumOf { it.amountDue } }
    val payFlowUdhaarTotal = remember(payFlowRecoverable) { payFlowRecoverable.sumOf { it.netBalance } }
    val combinedTotalOutstanding = when (serviceFilter) {
        ServiceFilterChip.PAYFLOW -> payFlowUdhaarTotal
        ServiceFilterChip.ALL -> totalOutstanding + payFlowUdhaarTotal
        else -> totalOutstanding
    }
    val combinedDueCount = when (serviceFilter) {
        ServiceFilterChip.PAYFLOW -> payFlowRecoverable.size
        ServiceFilterChip.ALL -> visiblePool.size + payFlowRecoverable.size
        else -> visiblePool.size
    }
    val totalPaidSum = remember(pendingItems) { pendingItems.sumOf { it.amountPaid } }
    val totalValueSum = remember(pendingItems) { pendingItems.sumOf { it.totalCost } }
    val overallCollectedFraction = if (totalValueSum > 0.0) {
        (totalPaidSum / totalValueSum).toFloat().coerceIn(0f, 1f)
    } else 0f

    val hasActiveFilters = searchQuery.isNotBlank() ||
        priorityFilter != PriorityFilter.ALL_DUE ||
        urgencyFilter != UrgencyFilter.ALL ||
        serviceFilter != ServiceFilterChip.ALL

    val resetAllFilters: () -> Unit = {
        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
        searchQuery = ""
        isSearchOpen = false
        priorityFilterName = PriorityFilter.ALL_DUE.name
        urgencyFilterName = UrgencyFilter.ALL.name
        serviceFilterName = ServiceFilterChip.ALL.name
    }

    val openWhatsAppReminder: (PendingPaymentItem) -> Unit = { item ->
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
        val message = buildToneReminderMessage(item, reminderTone, businessInfo.businessName)
        WhatsAppHelper.openWhatsAppChat(
            context = context,
            rawPhone = item.contactNumber,
            messageText = message,
            onInvalidNumber = {
                Toast.makeText(context, "No valid phone number for ${item.farmerName.ifBlank { "farmer" }}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    val exportDuePdf: () -> Unit = {
        if (!isExportingPdf) {
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            isExportingPdf = true
            scope.launch {
                try {
                    generateAndSharePendingDuesPdf(
                        context = context,
                        items = pendingItems.ifEmpty { visiblePool },
                        businessInfo = businessInfo,
                        filterSummary = if (showSnoozed) "${priorityFilter.label} (incl. Snoozed)" else priorityFilter.label
                    )
                } finally {
                    isExportingPdf = false
                }
            }
        }
    }

    val makePhoneCall: (String) -> Unit = { phone ->
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
        if (phone.isBlank()) {
            Toast.makeText(context, "No phone number available", Toast.LENGTH_SHORT).show()
        } else {
            try {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            } catch (_: Exception) {
                Toast.makeText(context, "Cannot open phone dialer", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val shareDuesSummary: () -> Unit = {
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
        if (pendingItems.isEmpty()) {
            Toast.makeText(context, "No pending dues to share", Toast.LENGTH_SHORT).show()
        } else {
            val summary = buildDuesSummaryShareText(
                items = pendingItems,
                totalDue = totalOutstanding,
                totalPaid = totalPaidSum,
                totalValue = totalValueSum
            )
            shareTextPlain(context, "Pending Dues Summary", summary)
        }
    }

    val wpActive = isWallpaperActiveFor(WallpaperScreen.REMINDERS, isDark = isDark, isAmoled = isAmoled)
    val pageBgColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val paintBgColor = if (wpActive) Color.Transparent else pageBgColor
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val cardsBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val hazeState = remember { HazeState() }
    val isHeaderScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }

    BackHandler(onBack = {
        if (isSearchOpen) {
            searchQuery = ""
            isSearchOpen = false
        } else {
            onDismiss()
        }
    })

    val pullToRefreshState = rememberPullToRefreshState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .iosSwipeBack(enabled = !isSearchOpen, onBack = onDismiss)
            .background(paintBgColor)
            .testTag("payment_reminders_dialog")
    ) {
        // Non-cyclic scrolling wrapper feeding headerBackdrop + hazeState
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background layer for in-page cards (captures wallpaper or solid bg)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .layerBackdrop(cardsBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = MaterialTheme.colorScheme.primary,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.REMINDERS
                    )
                }
            }

            BrandedPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    if (isRefreshing) return@BrandedPullToRefreshBox
                    isRefreshing = true
                    scope.launch {
                        try {
                            delay(420)
                        } finally {
                            isRefreshing = false
                        }
                    }
                },
                state = pullToRefreshState,
                showInternalIndicator = false,
                modifier = Modifier.fillMaxSize()
            ) {
                DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .iosElasticOverscroll(allowTopPull = false, allowBottomPull = true)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "large_title") {
                        IosLargeTitleBlock(
                            title = "Payment Reminders",
                            subtitle = when {
                                pendingItems.isNotEmpty() && payFlowRecoverable.isNotEmpty() && serviceFilter == ServiceFilterChip.ALL ->
                                    "${pendingItems.size} due • ${payFlowRecoverable.size} PayFlow • $overdueCount overdue"
                                serviceFilter == ServiceFilterChip.PAYFLOW && payFlowRecoverable.isNotEmpty() ->
                                    "${payFlowRecoverable.size} PayFlow receivables pending"
                                pendingItems.isNotEmpty() ->
                                    "${pendingItems.size} due • $overdueCount overdue"
                                else -> "All caught up"
                            },
                            isCollapsed = isLargeTitleCollapsed || isSearchOpen,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    // 1. Flagship 28.dp Pending Recovery Hero Card
                    item(key = "recovery_hero") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            RecoveryHeroCard(
                                totalOutstanding = combinedTotalOutstanding,
                                totalPaid = totalPaidSum,
                                totalValue = totalValueSum,
                                collectedFraction = overallCollectedFraction,
                                allDueCount = combinedDueCount,
                                pendingFarmerCount = pendingFarmerCount + if (showPayFlowSection) payFlowRecoverable.size else 0,
                                overdueCount = overdueCount,
                                snoozedCount = snoozedCount,
                                showSnoozed = showSnoozed,
                                isExportingPdf = isExportingPdf,
                                unpaidZeroCount = totalUnpaidZeroCount,
                                partialCount = totalPartialCount,
                                activeUrgency = urgencyFilter,
                                isCollapsed = isSummaryCollapsed,
                                backdrop = cardsBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onToggleCollapse = {
                                    haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                                    isSummaryCollapsed = !isSummaryCollapsed
                                },
                                onSelectUrgency = { filter ->
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    urgencyFilterName = filter.name
                                },
                                onExportDuePdf = exportDuePdf,
                                onToggleShowSnoozed = {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    showSnoozed = !showSnoozed
                                }
                            )
                        }
                    }

                    // 2. Priority Bucket Strip + Sort, Tone, Urgency & Category Filter Strips
                    item(key = "filter_strips") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Row 0: Priority Bucket Pills with live counts
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(PriorityFilter.entries, key = { "pri_${it.name}" }) { bucket ->
                                    val count = when (bucket) {
                                        PriorityFilter.ALL_DUE -> visiblePool.size
                                        PriorityFilter.OVERDUE -> overdueCount
                                        PriorityFilter.TODAY -> todayCount
                                        PriorityFilter.UPCOMING -> upcomingCount
                                    }
                                    val isSelected = priorityFilter == bucket
                                    val chipAccent = when (bucket) {
                                        PriorityFilter.OVERDUE -> DueDangerColor
                                        PriorityFilter.TODAY -> DueAmberColor
                                        PriorityFilter.UPCOMING -> paymentAccent
                                        PriorityFilter.ALL_DUE -> paymentAccent
                                    }
                                    CompactFilterPill(
                                        label = "${bucket.label} ($count)",
                                        selected = isSelected,
                                        accent = chipAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onClick = {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            priorityFilterName = bucket.name
                                        },
                                        modifier = Modifier.testTag("payment_priority_${bucket.name.lowercase(Locale.ROOT)}")
                                    )
                                }
                            }

                            // Row 1: Sort Cycle + Urgency Quick Chips + Tone Cycle
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                item(key = "sort_cycle") {
                                    CompactFilterPill(
                                        label = sortOption.label,
                                        icon = Icons.Rounded.SwapVert,
                                        selected = true,
                                        accent = paymentAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onClick = {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            sortOptionName = sortOption.next().name
                                        },
                                        modifier = Modifier.testTag("payment_reminders_sort_pill")
                                    )
                                }
                                item(key = "tone_cycle") {
                                    val toneAccent = when (reminderTone) {
                                        ReminderTone.POLITE -> DueEmeraldColor
                                        ReminderTone.FIRM -> DueAmberColor
                                        ReminderTone.URGENT -> DueDangerColor
                                    }
                                    CompactFilterPill(
                                        label = "Tone: ${reminderTone.label}",
                                        icon = Icons.Rounded.Chat,
                                        selected = false,
                                        accent = toneAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        borderColor = toneAccent.copy(alpha = if (isDark) 0.50f else 0.40f),
                                        textColor = toneAccent,
                                        onClick = {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            reminderToneName = reminderTone.next().name
                                            Toast.makeText(
                                                context,
                                                "WhatsApp tone: ${reminderTone.next().label}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier.testTag("payment_reminders_tone_pill")
                                    )
                                }
                                val quickUrgencies = listOf(
                                    UrgencyFilter.ALL,
                                    UrgencyFilter.UNPAID_ZERO,
                                    UrgencyFilter.UNDER_50,
                                    UrgencyFilter.OVER_25K
                                )
                                items(quickUrgencies, key = { "urg_${it.name}" }) { urg ->
                                    val isSelected = urgencyFilter == urg
                                    val chipAccent = when (urg) {
                                        UrgencyFilter.UNPAID_ZERO -> DueDangerColor
                                        UrgencyFilter.UNDER_50 -> DueAmberColor
                                        UrgencyFilter.OVER_25K -> Color(0xFFEC4899)
                                        else -> paymentAccent
                                    }
                                    CompactFilterPill(
                                        label = urg.label,
                                        selected = isSelected,
                                        accent = chipAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onClick = {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            urgencyFilterName = if (isSelected && urg != UrgencyFilter.ALL) {
                                                UrgencyFilter.ALL.name
                                            } else {
                                                urg.name
                                            }
                                        },
                                        modifier = Modifier.testTag("payment_urgency_${urg.name.lowercase(Locale.ROOT)}")
                                    )
                                }
                            }

                            // Row 2: Service Category Chips with live counts + Reset Filters
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(ServiceFilterChip.entries, key = { "svc_${it.name}" }) { chip ->
                                    val count = serviceCounts[chip] ?: 0
                                    val isSelected = serviceFilter == chip
                                    val chipAccent = if (chip == ServiceFilterChip.ALL) paymentAccent else chip.accent
                                    CompactFilterPill(
                                        label = "${chip.label} ($count)",
                                        selected = isSelected,
                                        accent = chipAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onClick = {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            serviceFilterName = if (isSelected && chip != ServiceFilterChip.ALL) {
                                                ServiceFilterChip.ALL.name
                                            } else {
                                                chip.name
                                            }
                                        },
                                        modifier = Modifier.testTag("payment_service_${chip.name.lowercase(Locale.ROOT)}")
                                    )
                                }
                                if (hasActiveFilters) {
                                    item(key = "reset_filters") {
                                        CompactFilterPill(
                                            label = "Reset Filters",
                                            icon = Icons.Rounded.Refresh,
                                            selected = false,
                                            accent = DueDangerColor,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            borderColor = DueDangerColor.copy(alpha = 0.45f),
                                            textColor = DueDangerColor,
                                            onClick = resetAllFilters,
                                            modifier = Modifier.testTag("payment_reminders_clear_all_filters")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Loading Skeletons / Empty States / PayFlow Udhaar / Dues List
                    if (showPayFlowSection) {
                        item(key = "payflow_udhaar_header") {
                            SpotlightSectionHeader(
                                title = "PayFlow Receivables",
                                count = payFlowRecoverable.size,
                                accent = ServiceFilterChip.PAYFLOW.accent,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                            )
                        }
                        items(payFlowRecoverable, key = { "pf_${it.party.id}" }) { cp ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                PayFlowUdhaarReminderCard(
                                    item = cp,
                                    backdrop = cardsBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onCall = { makePhoneCall(cp.party.phone) },
                                    onWhatsApp = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        val partyName = cp.party.name.trim()
                                        val greeting = if (partyName.isNotBlank()) "Asalamualaikum $partyName," else "Asalamualaikum,"
                                        val biz = businessInfo.businessName.trim().ifBlank { "BaagBaan Boi" }
                                        val msg = "$greeting\n\nThis is a polite reminder regarding your remaining To Receive balance of ${AppFormatter.formatMoneyWhole(cp.netBalance)} with $biz.\n\nKindly share an update at your convenience. Thank you!"
                                        WhatsAppHelper.openWhatsAppChat(
                                            context = context,
                                            rawPhone = cp.party.phone,
                                            messageText = msg,
                                            onInvalidNumber = {
                                                Toast.makeText(context, "No valid phone number for ${cp.party.name.ifBlank { "party" }}", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    },
                                    onOpenParty = {
                                        haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                                        onOpenPayFlowParty?.invoke(cp.party.id)
                                    }
                                )
                            }
                        }
                    }

                    if (pendingItems.isEmpty()) {
                        if (isInitialLoading && !showPayFlowSection) {
                            items(4, key = { "skeleton_$it" }) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    SkeletonCard(isDark = isDark, lineCount = 3, hasActionRow = true)
                                }
                            }
                        } else if (!showPayFlowSection) {
                            item(key = "empty_state") {
                                PaymentEmptyState(
                                    allCleared = allPendingRecords.isEmpty() && payFlowSnapshot.pendingUdhaarPartyCount == 0,
                                    onResetFilters = resetAllFilters
                                )
                            }
                        }
                    } else {
                        if (showPayFlowSection) {
                            item(key = "bookings_dues_header") {
                                SpotlightSectionHeader(
                                    title = "Bookings & Garden Dues",
                                    count = pendingItems.size,
                                    accent = DueDangerColor,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                                )
                            }
                        }
                        items(pendingItems, key = { "${it.source}_${it.id}" }) { item ->
                            val itemKey = ReminderSnoozePreferences.keyFor(item.source, item.id)
                            val isItemSnoozed = (snoozeMap[itemKey] ?: 0L) > System.currentTimeMillis()
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                PendingPaymentRow(
                                    item = item,
                                    numberFormat = numberFormat,
                                    backdrop = cardsBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    accentColor = paymentAccent,
                                    isSnoozed = isItemSnoozed,
                                    onOpenDetails = {
                                        haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                                        when {
                                            item.cropRecord != null && viewModel != null ->
                                                viewModel.openCropRecordDetail(item.cropRecord)
                                            item.gardenEntry != null && viewModel != null ->
                                                viewModel.openGardenEntryDetail(item.gardenEntry)
                                            else ->
                                                selectedReceiptItem = item
                                        }
                                    },
                                    onQuickPay = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        quickPayItem = item
                                    },
                                    onOpenReceipt = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        selectedReceiptItem = item
                                    },
                                    onSendWhatsApp = { openWhatsAppReminder(item) },
                                    onCall = { makePhoneCall(item.contactNumber) },
                                    onSnoozeDays = { days ->
                                        haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                                        ReminderSnoozePreferences.snoozeForDays(context, itemKey, days)
                                        snoozeMap = ReminderSnoozePreferences.getAllActiveSnoozes(context)
                                        Toast.makeText(
                                            context,
                                            "Snoozed ${item.farmerName.ifBlank { "reminder" }} for $days days",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onUnsnooze = {
                                        haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                                        ReminderSnoozePreferences.clearSnooze(context, itemKey)
                                        snoozeMap = ReminderSnoozePreferences.getAllActiveSnoozes(context)
                                        Toast.makeText(context, "Reminder restored to active queue", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
                }
            }
        }

        // iOS 27 lineless floating compact top bar (or focused search pill when searching)
        if (!isSearchOpen) {
            IosCompactFloatingTopBar(
                title = "Payment Reminders",
                isCollapsed = isLargeTitleCollapsed,
                onBack = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    onDismiss()
                },
                hazeState = hazeState,
                backdrop = headerBackdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                backButtonTestTag = "payment_reminders_back_button",
                modifier = Modifier.align(Alignment.TopCenter),
                trailingContent = {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            isSearchOpen = true
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("payment_reminders_search_toggle")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search dues",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = shareDuesSummary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("payment_reminders_share_summary")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share dues summary",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                TopHeaderScrollScrim(
                    isScrolling = true,
                    scrollOffset = 0f,
                    hazeState = hazeState,
                    isDark = isDark,
                    isAmoled = isAmoled
                )

                val pillShape = RoundedCornerShape(percent = 50)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .then(
                            when {
                                isMaterialLook -> Modifier.material3SoftBlurSurface(
                                    backdrop = headerBackdrop,
                                    shape = pillShape,
                                    blurRadius = 20.dp,
                                    darkAlpha = 0.65f,
                                    lightAlpha = 0.74f
                                )
                                navGlassEnabled && isGlassSupported() -> Modifier
                                    .liquidGlassNav(
                                        shape = pillShape,
                                        backdrop = headerBackdrop,
                                        area = LiquidGlassArea.NAV_AND_HEADER
                                    )
                                    .glassEdge(pillShape)
                                else -> Modifier
                                    .clip(pillShape)
                                    .background(
                                        if (isAmoled) Color(0xFF141416)
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        pillShape
                                    )
                                    .border(
                                        width = 0.75.dp,
                                        color = if (isAmoled) Color.White.copy(alpha = 0.12f)
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                        shape = pillShape
                                    )
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            searchQuery = ""
                            isSearchOpen = false
                        },
                        modifier = Modifier.testTag("payment_reminders_back_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search farmer, phone, village, #serial...",
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(paymentAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                                .testTag("payment_reminders_search_input")
                        )
                    }

                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            searchQuery = ""
                            isSearchOpen = false
                        },
                        modifier = Modifier.testTag("payment_reminders_search_toggle")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close search",
                            tint = paymentAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = shareDuesSummary,
                        modifier = Modifier.testTag("payment_reminders_share_summary")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share dues summary",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        FloatingLeafRefreshIndicator(
            state = pullToRefreshState,
            isRefreshing = isRefreshing,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(100f)
        )
    }

    // PDF Receipt Preview & Print Dialog
    selectedReceiptItem?.let { item ->
        FarmerPaymentReceiptDialog(
            item = item,
            cropRecords = cropRecords,
            gardenEntries = gardenEntries,
            onDismiss = { selectedReceiptItem = null }
        )
    }

    // 1-Tap Quick Receive Payment Dialog
    quickPayItem?.let { item ->
        QuickReceiveDueDialog(
            item = item,
            onDismiss = { quickPayItem = null },
            onConfirmPayment = { addedAmount, paymentMode ->
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                if (item.source == "CROP") {
                    val rec = item.cropRecord ?: cropRecords.firstOrNull { it.id == item.id }
                    if (rec != null) {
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
                            date = todayStr,
                            modeNote = paymentMode,
                            typeLabel = if (totalAmount - newPaid <= 0.01) "Final Payment" else "Quick Payment"
                        )
                        val updated = rec.copy(
                            amountPaid = newPaid,
                            paymentStatus = newStatus,
                            paymentHistoryJson = serializePaymentHistory(existingHistory + newInstallment),
                            timestamp = System.currentTimeMillis()
                        )
                        if (viewModel != null) {
                            viewModel.updateRecord(updated)
                        } else {
                            scope.launch {
                                db.cropRecordDao().updateRecord(updated)
                                try {
                                    firestoreSync.saveCropRecord(updated)
                                } catch (_: Exception) {
                                }
                                PendingPaymentsWidgetUpdater.triggerUpdate()
                            }
                        }
                        if (totalAmount - newPaid <= 0.01) {
                            ReminderSnoozePreferences.clearSnooze(context, ReminderSnoozePreferences.keyFor(item.source, item.id))
                            snoozeMap = ReminderSnoozePreferences.getAllActiveSnoozes(context)
                        }
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(
                            context,
                            "${AppFormatter.formatMoneyWhole(addedAmount)} recorded via $paymentMode",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    val entry = item.gardenEntry ?: gardenEntries.firstOrNull { it.id == item.id }
                    if (entry != null) {
                        val totalAmount = entry.totalCost
                        val newPaid = (entry.amountPaid + addedAmount).coerceAtMost(totalAmount)
                        val newRemaining = (totalAmount - newPaid).coerceAtLeast(0.0)
                        val newStatus = when {
                            newRemaining <= 0.01 -> "Fully Paid"
                            newPaid > 0.0 -> "Advance Paid"
                            else -> "Pending"
                        }
                        val existingHistory = parseGardenInstallments(
                            entry.installmentHistoryJson,
                            entry.amountPaid,
                            entry.bookingDate
                        )
                        val newInstallment = GardenInstallment(
                            amount = addedAmount,
                            paymentMode = paymentMode,
                            date = todayStr,
                            note = if (newRemaining <= 0.01) "Final Payment" else "Quick Payment"
                        )
                        val updated = entry.copy(
                            amountPaid = newPaid,
                            remainingBalance = newRemaining,
                            paymentStatus = newStatus,
                            installmentHistoryJson = serializeGardenInstallments(existingHistory + newInstallment),
                            timestamp = System.currentTimeMillis()
                        )
                        scope.launch {
                            db.gardenPlanningDao().updateEntry(updated)
                            try {
                                firestoreSync.saveGardenPlanningEntry(updated)
                            } catch (_: Exception) {
                            }
                            PendingPaymentsWidgetUpdater.triggerUpdate()
                        }
                        if (newRemaining <= 0.01) {
                            ReminderSnoozePreferences.clearSnooze(context, ReminderSnoozePreferences.keyFor(item.source, item.id))
                            snoozeMap = ReminderSnoozePreferences.getAllActiveSnoozes(context)
                        }
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(
                            context,
                            "${AppFormatter.formatMoneyWhole(addedAmount)} recorded via $paymentMode",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                quickPayItem = null
            }
        )
    }
}

@Composable
private fun RecoveryHeroCard(
    totalOutstanding: Double,
    totalPaid: Double,
    totalValue: Double,
    collectedFraction: Float,
    allDueCount: Int,
    pendingFarmerCount: Int,
    overdueCount: Int,
    snoozedCount: Int,
    showSnoozed: Boolean,
    isExportingPdf: Boolean,
    unpaidZeroCount: Int,
    partialCount: Int,
    activeUrgency: UrgencyFilter,
    isCollapsed: Boolean,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onToggleCollapse: () -> Unit,
    onSelectUrgency: (UrgencyFilter) -> Unit,
    onExportDuePdf: () -> Unit,
    onToggleShowSnoozed: () -> Unit
) {
    val cardShape = RoundedCornerShape(28.dp)
    val animatedProgress by animateFloatAsState(
        targetValue = collectedFraction,
        animationSpec = tween(durationMillis = 550, easing = EaseOutCubic),
        label = "recoveryHeroProgress"
    )
    val collectedPct = (collectedFraction * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = DueDangerColor.copy(alpha = if (isDark) 0.28f else 0.18f),
                activeBorderWidthDp = 1f
            )
            .clip(cardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleCollapse)
                    .testTag("recovery_hero_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DueDangerColor.copy(alpha = if (isDark) 0.22f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = DueDangerColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "TOTAL PENDING COLLECTION",
                            fontSize = 10.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, LocalFontVisibilityLevel.current),
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isCollapsed) {
                            Text(
                                text = "${AppFormatter.formatMoneyWhole(totalOutstanding)} · $pendingFarmerCount farmers",
                                style = TextStyle(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DueDangerColor,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (overdueCount > 0) {
                    Surface(
                        color = DueDangerColor.copy(alpha = if (isDark) 0.22f else 0.13f),
                        shape = CircleShape,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = "$overdueCount overdue",
                            style = TextStyle(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DueDangerColor,
                                fontFeatureSettings = "tnum"
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                ThemedIcon(
                    imageVector = if (isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                    contentDescription = if (isCollapsed) "Expand summary" else "Collapse summary",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = !isCollapsed,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CountUpText(
                            targetValue = totalOutstanding,
                            formatter = { AppFormatter.formatMoneyWhole(it) },
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DueDangerColor
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.7f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "$pendingFarmerCount farmers • $allDueCount accts",
                                style = TextStyle(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Animated Recovery Progress Bar
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$collectedPct% Collected",
                                style = TextStyle(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DueEmeraldColor,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Text(
                                text = "${AppFormatter.formatMoneyWhole(totalPaid)} / ${AppFormatter.formatMoneyWhole(totalValue)}",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.10f)
                                    else Color.Black.copy(alpha = 0.08f)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(DueAmberColor, DueEmeraldColor)
                                        )
                                    )
                            )
                        }
                    }

                    // 3 Interactive Mini-Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RecoveryMiniTile(
                            label = "All Due",
                            count = allDueCount,
                            accent = MaterialTheme.colorScheme.primary,
                            selected = activeUrgency == UrgencyFilter.ALL,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onClick = { onSelectUrgency(UrgencyFilter.ALL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_tile_all_due")
                        )
                        RecoveryMiniTile(
                            label = "Unpaid (0%)",
                            count = unpaidZeroCount,
                            accent = DueDangerColor,
                            selected = activeUrgency == UrgencyFilter.UNPAID_ZERO,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onClick = { onSelectUrgency(UrgencyFilter.UNPAID_ZERO) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_tile_unpaid_zero")
                        )
                        RecoveryMiniTile(
                            label = "Partial Paid",
                            count = partialCount,
                            accent = DueAmberColor,
                            selected = activeUrgency == UrgencyFilter.PARTIAL,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onClick = { onSelectUrgency(UrgencyFilter.PARTIAL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_tile_partial_paid")
                        )
                    }

                    // Quick Action Pills: Export Due PDF + Show Snoozed toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = DueDangerColor,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(enabled = !isExportingPdf, onClick = onExportDuePdf)
                                .testTag("payment_reminders_export_pdf")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isExportingPdf) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.PictureAsPdf,
                                        contentDescription = "Export Due PDF",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Export Due PDF",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        val snoozeBg = if (showSnoozed) {
                            DueAmberColor.copy(alpha = if (isDark) 0.25f else 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.72f)
                        }
                        val snoozeFg = if (showSnoozed) DueAmberColor else MaterialTheme.colorScheme.onSurface
                        Surface(
                            color = snoozeBg,
                            shape = CircleShape,
                            border = BorderStroke(
                                width = if (showSnoozed) 1.dp else 0.75.dp,
                                color = if (showSnoozed) DueAmberColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onToggleShowSnoozed)
                                .testTag("payment_reminders_toggle_snoozed")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Snooze,
                                    contentDescription = "Toggle snoozed reminders",
                                    tint = snoozeFg,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showSnoozed) "Hide Snoozed" else if (snoozedCount > 0) "Snoozed ($snoozedCount)" else "Show Snoozed",
                                    style = TextStyle(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = snoozeFg,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecoveryMiniTile(
    label: String,
    count: Int,
    accent: Color,
    selected: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = appSmallShape()
    val bg = when {
        selected -> accent.copy(alpha = if (isDark) 0.24f else 0.14f)
        isAmoled -> Color(0xFF1A1A1E)
        isDark -> Color.White.copy(alpha = 0.05f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    Surface(
        color = bg,
        shape = shape,
        border = BorderStroke(
            width = if (selected) 1.3.dp else 0.75.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected || count > 0) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactFilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color? = null,
    textColor: Color? = null
) {
    val bg = when {
        selected -> accent
        isAmoled -> Color(0xFF18181B)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val fg = textColor ?: if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        color = bg,
        shape = CircleShape,
        border = if (selected) null else BorderStroke(
            width = 1.dp,
            color = borderColor ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.55f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PendingPaymentRow(
    item: PendingPaymentItem,
    numberFormat: NumberFormat,
    isDark: Boolean,
    accentColor: Color = DueAmberColor,
    onOpenReceipt: () -> Unit,
    onPrintReceipt: () -> Unit = {},
    onSendWhatsApp: () -> Unit,
    onCall: () -> Unit,
    backdrop: Backdrop? = null,
    isAmoled: Boolean = isAppInAmoledMode(),
    onOpenDetails: () -> Unit = onOpenReceipt,
    onQuickPay: () -> Unit = {},
    isSnoozed: Boolean = false,
    onSnoozeDays: (Int) -> Unit = {},
    onUnsnooze: () -> Unit = {}
) {
    val cardShape = appCardShape()
    val priorityBucket = remember(item.bookingDate) { computeDuePriorityBucket(item.bookingDate) }
    val daysPending = remember(item.bookingDate) { computeDaysPending(item.bookingDate) }
    val hasValidDate = remember(item.bookingDate) { parseBookingDateMillis(item.bookingDate) != null }
    val statusBarColor = when (priorityBucket) {
        DuePriorityBucket.OVERDUE -> DueDangerColor
        DuePriorityBucket.TODAY -> DueAmberColor
        DuePriorityBucket.UPCOMING -> accentColor
    }
    val svcAccent = serviceBadgeAccent(item)
    val pctInt = paidPercentInt(item)
    val targetFraction = paidFraction(item)
    val animatedPct by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 480, easing = EaseOutCubic),
        label = "cardPaidProgress"
    )
    val initials = remember(item.farmerName) { initialsForName(item.farmerName) }
    var showSnoozeMenu by remember { mutableStateOf(false) }
    val insetBg = when {
        isAmoled -> Color(0xFF1A1A1F)
        isDark -> Color.White.copy(alpha = 0.045f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = statusBarColor.copy(alpha = if (isDark) 0.28f else 0.18f),
                activeBorderWidthDp = 1f
            )
            .clip(cardShape)
            .drawBehind {
                val barW = 4.dp.toPx()
                drawLine(
                    color = statusBarColor,
                    start = Offset(barW / 2f, 0f),
                    end = Offset(barW / 2f, size.height),
                    strokeWidth = barW
                )
            }
            .clickable(onClick = onOpenDetails)
            .testTag("pending_payment_row_${item.serialNumber}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header: Avatar + Farmer Name + Receipt Shortcut + Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    statusBarColor.copy(alpha = if (isDark) 0.34f else 0.22f),
                                    svcAccent.copy(alpha = if (isDark) 0.28f else 0.18f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusBarColor
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.farmerName.ifBlank { "Unknown Farmer" },
                            fontSize = 15.5.sp,
                            fontWeight = boostTextWeight(FontWeight.ExtraBold, LocalFontVisibilityLevel.current),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onOpenReceipt,
                            modifier = Modifier.testTag("pending_receipt_button_${item.serialNumber}")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = "View PDF Receipt",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Pills: Days Pending | #Serial | Category | Paid % | Snoozed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InlineMetaPill(
                            text = formatDaysPendingLabel(daysPending, hasValidDate),
                            color = statusBarColor,
                            bg = statusBarColor.copy(alpha = if (isDark) 0.22f else 0.13f)
                        )
                        if (isSnoozed) {
                            InlineMetaPill(
                                text = "Snoozed",
                                color = DueAmberColor,
                                bg = DueAmberColor.copy(alpha = if (isDark) 0.22f else 0.14f),
                                icon = Icons.Rounded.Bedtime
                            )
                        }
                        if (item.serialNumber.isNotBlank()) {
                            InlineMetaPill(
                                text = "#${item.serialNumber}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.48f else 0.72f),
                                icon = Icons.Rounded.Tag
                            )
                        }
                        InlineMetaPill(
                            text = item.serviceType,
                            color = svcAccent,
                            bg = svcAccent.copy(alpha = if (isDark) 0.20f else 0.12f)
                        )
                        InlineMetaPill(
                            text = "$pctInt% paid",
                            color = urgencyColor(item),
                            bg = urgencyColor(item).copy(alpha = if (isDark) 0.18f else 0.11f)
                        )
                    }

                    // Address + Phone Row
                    if (item.farmerAddress.isNotBlank() || item.contactNumber.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (item.farmerAddress.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = item.farmerAddress,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (item.contactNumber.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(onClick = onCall)
                                        .padding(horizontal = 2.dp, vertical = 1.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = "Call farmer",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = item.contactNumber,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3-Column Financial Strip + Mini 4dp Animated Progress Bar
            Surface(
                color = insetBg,
                shape = appSmallShape(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FinancialStatColumn(
                            label = "Total",
                            value = AppFormatter.formatMoneyWhole(item.totalCost),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        FinancialStatColumn(
                            label = "Paid",
                            value = AppFormatter.formatMoneyWhole(item.amountPaid),
                            valueColor = DueEmeraldColor,
                            alignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        )
                        FinancialStatColumn(
                            label = "Due",
                            value = AppFormatter.formatMoneyWhole(item.amountDue),
                            valueColor = DueDangerColor,
                            valueWeight = FontWeight.ExtraBold,
                            alignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.10f)
                                else Color.Black.copy(alpha = 0.08f)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedPct)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(statusBarColor)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.22f else 0.4f)
            )

            // 4-Action Quick Dock: WhatsApp | Call | Snooze | Mark Paid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TactileActionPill(
                    label = "WhatsApp",
                    icon = Icons.Rounded.Chat,
                    tint = DueWhatsAppColor,
                    containerColor = DueWhatsAppColor.copy(alpha = if (isDark) 0.18f else 0.12f),
                    onClick = onSendWhatsApp,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("pending_whatsapp_button_${item.serialNumber}")
                )
                TactileActionPill(
                    label = "Call",
                    icon = Icons.Rounded.Phone,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.5f else 0.7f),
                    onClick = onCall,
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("pending_call_button_${item.serialNumber}")
                )
                Box(modifier = Modifier.weight(1f)) {
                    var snoozeAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                    val snoozeRecoil = rememberMorphTriggerRecoilController()
                    TactileActionPill(
                        label = if (isSnoozed) "Snoozed" else "Snooze",
                        icon = Icons.Rounded.Snooze,
                        tint = DueAmberColor,
                        containerColor = DueAmberColor.copy(alpha = if (isDark) 0.18f else 0.12f),
                        onClick = { showSnoozeMenu = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { snoozeAnchorBounds = it.boundsInWindow() }
                            .morphMenuTriggerRecoil(controller = snoozeRecoil)
                            .testTag("pending_snooze_button_${item.serialNumber}")
                    )
                    MorphPopupMenu(
                        expanded = showSnoozeMenu,
                        anchorBounds = snoozeAnchorBounds,
                        onDismissRequest = { showSnoozeMenu = false },
                        width = 190.dp,
                        triggerRecoil = snoozeRecoil
                    ) {
                        DropdownMenuItem(
                            text = { Text("Snooze +3 Days", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                showSnoozeMenu = false
                                onSnoozeDays(3)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Snooze +7 Days", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                showSnoozeMenu = false
                                onSnoozeDays(7)
                            }
                        )
                        if (isSnoozed) {
                            DropdownMenuItem(
                                text = { Text("Unsnooze Now", fontWeight = FontWeight.Bold, color = DueEmeraldColor) },
                                onClick = {
                                    showSnoozeMenu = false
                                    onUnsnooze()
                                }
                            )
                        }
                    }
                }
                TactileActionPill(
                    label = "Mark Paid",
                    icon = Icons.Rounded.CheckCircle,
                    tint = DueEmeraldColor,
                    containerColor = DueEmeraldColor.copy(alpha = if (isDark) 0.20f else 0.13f),
                    onClick = onQuickPay,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("pending_pay_button_${item.serialNumber}")
                )
            }
        }
    }
}

@Composable
private fun InlineMetaPill(
    text: String,
    color: Color,
    bg: Color,
    icon: ImageVector? = null
) {
    Surface(
        color = bg,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (icon != null) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(10.dp)
                )
            }
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FinancialStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    valueWeight: FontWeight = FontWeight.Bold,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = valueWeight,
                color = valueColor,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TactileActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = appSmallShape()
    Surface(
        color = containerColor,
        shape = shape,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PaymentEmptyState(
    allCleared: Boolean,
    onResetFilters: () -> Unit
) {
    val icon = if (allCleared) Icons.Rounded.CheckCircle else Icons.Rounded.SearchOff
    val accent = if (allCleared) DueEmeraldColor else MaterialTheme.colorScheme.primary
    val title = if (allCleared) "All Payments Settled!" else "No matching dues"
    val subtitle = if (allCleared) {
        "Every crop booking and garden plan has been fully paid."
    } else {
        "No pending accounts match your current search or filter."
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (allCleared) DueEmeraldColor else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            if (!allCleared) {
                OutlinedButton(
                    onClick = onResetFilters,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .testTag("empty_state_reset_filters_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Filters", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuickReceiveDueDialog(
    item: PendingPaymentItem,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, paymentMode: String) -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    var amountText by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("Cash") }
    val dueAmount = item.amountDue.coerceAtLeast(0.0)
    val parsedAmount = amountText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val inputShape = appInputShape()

    val quickAmounts = remember(dueAmount) {
        val list = mutableListOf<Pair<String, Double>>()
        list.add("Full (${AppFormatter.formatMoneyWhole(dueAmount)})" to dueAmount)
        val half = (dueAmount * 0.5).toInt().toDouble()
        if (half >= 1.0 && half < dueAmount) list.add("50%" to half)
        if (dueAmount >= 5000.0) list.add("₹5,000" to 5000.0)
        if (dueAmount >= 10000.0) list.add("₹10,000" to 10000.0)
        list
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(DueEmeraldColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = DueEmeraldColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text("Record Payment", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text(
                        text = "${item.farmerName.ifBlank { "Farmer" }} · Due ${AppFormatter.formatMoneyWhole(dueAmount)}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = raw.filter { it.isDigit() || it == '.' }
                    },
                    label = { Text("Amount (₹)") },
                    placeholder = { Text("Enter amount received") },
                    singleLine = true,
                    shape = inputShape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = elevatedInputFieldColors(accentColor = DueEmeraldColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_pay_amount_input")
                )

                // Quick Amount Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAmounts.forEach { (label, value) ->
                        val fmtVal = if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.2f", value)
                        val isSelected = amountText == fmtVal
                        Surface(
                            color = if (isSelected) DueEmeraldColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = CircleShape,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    amountText = fmtVal
                                }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Payment Mode Input + Shortcut Chips
                OutlinedTextField(
                    value = paymentMode,
                    onValueChange = { paymentMode = it },
                    label = { Text("Payment Mode / Method") },
                    placeholder = { Text("Cash, mPay, GPay, Bank, Cheque...") },
                    singleLine = true,
                    shape = inputShape,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    colors = elevatedInputFieldColors(accentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_pay_mode_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QUICK_PAYMENT_MODES.forEach { mode ->
                        val isSelected = paymentMode.equals(mode, ignoreCase = true)
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    paymentMode = mode
                                }
                                .testTag("quick_pay_mode_chip_${mode.lowercase(Locale.ROOT)}")
                        ) {
                            Text(
                                text = mode,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (parsedAmount > 0.0) {
                    val newRem = (dueAmount - parsedAmount).coerceAtLeast(0.0)
                    Surface(
                        color = DueEmeraldColor.copy(alpha = 0.12f),
                        shape = appMediumShape(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (newRem <= 0.01) "Will mark as Fully Paid" else "Remaining after payment",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DueEmeraldColor
                            )
                            Text(
                                text = AppFormatter.formatMoneyWhole(newRem),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (newRem <= 0.01) DueEmeraldColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedAmount <= 0.0) {
                        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(context, "Enter a valid payment amount", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val mode = paymentMode.trim().ifBlank { "Cash" }
                    onConfirmPayment(parsedAmount, mode)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DueEmeraldColor,
                    contentColor = Color.White
                ),
                shape = CircleShape,
                modifier = Modifier.testTag("quick_pay_confirm_button")
            ) {
                Text("Save Payment", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    )
}

@Composable
private fun PayFlowUdhaarReminderCard(
    item: PayFlowComputedParty,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onOpenParty: () -> Unit
) {
    val cardShape = appCardShape()
    val accent = ServiceFilterChip.PAYFLOW.accent
    val rose = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = accent.copy(alpha = if (isDark) 0.30f else 0.22f),
                activeBorderWidthDp = 0.9f
            )
            .clip(cardShape)
            .clickable(onClick = onOpenParty)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("payment_reminder_payflow_${item.party.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initialsForName(item.party.name),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.party.name.ifBlank { "PayFlow Party" },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = listOf(item.party.category, item.party.phone, item.party.notes)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = AppFormatter.formatMoneyWhole(item.netBalance),
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = rose,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Text(
                        text = "To Receive",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = DueWhatsAppColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.13f),
                    border = BorderStroke(0.6.dp, DueWhatsAppColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onWhatsApp)
                        .testTag("payment_reminder_payflow_wa_${item.party.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = "Send WhatsApp reminder",
                            tint = DueWhatsAppColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Remind",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DueWhatsAppColor
                        )
                    }
                }
                if (item.party.phone.isNotBlank()) {
                    IconButton(
                        onClick = onCall,
                        modifier = Modifier.testTag("payment_reminder_payflow_call_${item.party.id}")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = "Call party",
                            tint = DueEmeraldColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenParty)
                        .testTag("payment_reminder_payflow_open_${item.party.id}")
                ) {
                    Text(
                        text = "Open →",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

