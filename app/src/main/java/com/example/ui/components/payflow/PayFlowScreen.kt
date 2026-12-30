package com.example.ui.components.payflow

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.BusinessInfoRepository
import com.example.data.PAYFLOW_CATEGORIES
import com.example.data.PayFlowParty
import com.example.data.PayFlowPartySummary
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.ui.PayFlowViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.IosMotion
import com.example.ui.animation.RollingCurrencyText
import com.example.ui.animation.SquishyOverscrollRole
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.iosPressable
import com.example.ui.animation.iosSwipeBack
import com.example.ui.animation.rememberIosElasticOverscrollState
import com.example.ui.animation.scrollCardEntrance
import com.example.ui.animation.squishyOverscrollItem
import com.example.ui.animation.waterDropRipple
import com.example.ui.components.AgriSegmentedControl
import com.example.ui.components.AppFormatter
import com.example.ui.components.BrandedPullToRefreshBox
import com.example.ui.components.FloatingLeafRefreshIndicator
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.rememberIosOverscrollTitleState
import com.example.ui.haptics.scrollEndHaptic
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.ThemedIcon
import com.example.ui.components.adaptiveGlassPillAccent
import com.example.ui.components.glassEdge
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isGlassSupported
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.pressScale
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.components.shareTextPlain
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.util.WhatsAppHelper
import com.example.util.rememberScrollHapticFeedback
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private enum class PayFlowStatusFilter(val label: String) {
    ALL("All"),
    TO_RECEIVE("To Receive"),
    TO_PAY("To Pay"),
    SETTLED("Settled")
}

private enum class PayFlowSortOrder(val label: String) {
    RECENT("Recent"),
    HIGHEST_RECEIVABLE("Highest Get"),
    HIGHEST_PAYABLE("Highest Give"),
    NAME_AZ("Name A–Z");

    fun next(): PayFlowSortOrder = entries[(ordinal + 1) % entries.size]
}

@Composable
internal fun payFlowEmerald(isDarkOrAmoled: Boolean): Color =
    if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF10B981)

@Composable
internal fun payFlowRose(isDarkOrAmoled: Boolean): Color =
    if (isDarkOrAmoled) Color(0xFFFB7185) else Color(0xFFF43F5E)

@Composable
internal fun payFlowSlate(isDarkOrAmoled: Boolean): Color =
    if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

@Composable
internal fun Modifier.payFlowFloatingHeaderSurface(
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean
): Modifier {
    val headerShape = RoundedCornerShape(percent = 50)
    return this
        .clip(headerShape)
        .then(
            when {
                LiquidGlassPreference.enabled &&
                    !MaterialLookPreference.enabled &&
                    isGlassSupported() &&
                    LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
                    backdrop != null -> {
                    Modifier
                        .liquidGlassNav(
                            shape = headerShape,
                            backdrop = backdrop,
                            area = LiquidGlassArea.NAV_AND_HEADER
                        )
                        .glassEdge(headerShape, LiquidGlassArea.NAV_AND_HEADER)
                }
                MaterialLookPreference.enabled -> {
                    Modifier.material3SoftBlurSurface(
                        backdrop = backdrop,
                        shape = headerShape
                    )
                }
                else -> {
                    Modifier
                        .background(
                            color = when {
                                isAmoled -> MaterialTheme.colorScheme.surfaceContainer
                                isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                                else -> MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            shape = headerShape
                        )
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.36f else 0.55f),
                            shape = headerShape
                        )
                }
            }
        )
}

internal fun formatPayFlowShortDate(millis: Long): String =
    PAYFLOW_DD_MMM_FMT.get()!!.format(Date(millis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayFlowScreen(
    viewModel: PayFlowViewModel,
    onBack: () -> Unit,
    initialPartyId: String? = null,
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !isDarkOrAmoled
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val fontVis = LocalFontVisibilityLevel.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled }

    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    val allParties by viewModel.allParties.collectAsState()
    val summaries by viewModel.partySummaries.collectAsState()
    val udhaarSummaries by viewModel.udhaarPartySummariesFlow.collectAsState()
    val paidTransactions by viewModel.paidTransactionsFlow.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val totalRecoverableUdhaar by viewModel.totalRecoverableUdhaarFlow.collectAsState()
    val totalGaveAll by viewModel.totalUdhaarGaveFlow.collectAsState()
    val totalGotAll by viewModel.totalUdhaarGotFlow.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Payments, 1 = Receivables
    var selectedPartyId by rememberSaveable { mutableStateOf<String?>(initialPartyId) }
    var selectedDetailMode by rememberSaveable { mutableStateOf(PayFlowLedgerMode.RECEIVABLES) }
    LaunchedEffect(initialPartyId) {
        if (!initialPartyId.isNullOrBlank()) {
            selectedDetailMode = PayFlowLedgerMode.RECEIVABLES
            selectedPartyId = initialPartyId
            activeTab = 1
        }
    }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // Tab 0 (Payments) isolated state
    var paymentsPeriod by rememberSaveable { mutableStateOf(PaymentsPeriodFilter.ALL) }
    var paymentsCategory by rememberSaveable { mutableStateOf("All") }
    var showRecordPaymentSheet by remember { mutableStateOf(false) }
    var editingPaymentTx by remember { mutableStateOf<PayFlowTransaction?>(null) }
    var quickPayLockedParty by remember { mutableStateOf<PayFlowParty?>(null) }
    var paymentToDelete by remember { mutableStateOf<PayFlowTransaction?>(null) }

    // Tab 1 (Receivables) isolated state
    var receivablesPeriod by rememberSaveable { mutableStateOf(PaymentsPeriodFilter.ALL) }
    var udhaarStatusFilter by rememberSaveable { mutableStateOf(UdhaarStatusFilter.ALL) }
    var showGiveUdhaarSheet by remember { mutableStateOf(false) }
    var markReceivedTarget by remember { mutableStateOf<PayFlowPartySummary?>(null) }
    var showAddPartyDialog by remember { mutableStateOf(false) }

    val selectedSummary = remember(udhaarSummaries, summaries, allParties, selectedPartyId) {
        selectedPartyId?.let { id ->
            udhaarSummaries.firstOrNull { it.party.id == id }
                ?: summaries.firstOrNull { it.party.id == id }
                ?: allParties.firstOrNull { it.id == id }?.let { party ->
                    PayFlowPartySummary(
                        party = party,
                        totalGave = 0.0,
                        totalGot = 0.0,
                        netBalance = 0.0,
                        transactionCount = 0,
                        lastTransactionAt = party.updatedAt,
                        lastReason = "",
                        totalPaidOut = 0.0
                    )
                }
        }
    }

    BackHandler(enabled = selectedSummary == null) {
        if (searchExpanded) {
            searchExpanded = false
            searchQuery = ""
        } else {
            onBack()
        }
    }

    val accentColor = if (MaterialLookPreference.enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        customPaletteColor ?: MaterialTheme.colorScheme.primary
    }

    val pfContext = LocalContext.current
    val pfReduceMotion = remember(pfContext) {
        IosMotion.isReducedMotion(pfContext) || !DisplayPreferences.animationsEnabled || !DisplayPreferences.pageAnimationsEnabled
    }
    val listState = rememberLazyListState()
    listState.rememberScrollHapticFeedback()
    AnimatedContent(
        targetState = selectedSummary != null,
        transitionSpec = {
            if (pfReduceMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                val parallaxSpring = spring<IntOffset>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 322f
                )
                val fadeSpring = spring<Float>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 322f
                )
                if (targetState) {
                    (slideInHorizontally(parallaxSpring) { it } + fadeIn(fadeSpring, initialAlpha = 0.9f)) togetherWith
                        (slideOutHorizontally(parallaxSpring) { -it / 5 } + fadeOut(fadeSpring, targetAlpha = 0.85f))
                } else {
                    (slideInHorizontally(parallaxSpring) { -it / 5 } + fadeIn(fadeSpring, initialAlpha = 0.85f)) togetherWith
                        (slideOutHorizontally(parallaxSpring) { it } + fadeOut(fadeSpring))
                }
            }
        },
        label = "payflow_screen_switch",
        modifier = modifier.fillMaxSize()
    ) { showingDetail ->
        val activeSummary = selectedSummary
        if (showingDetail && activeSummary != null) {
            PayFlowPartyDetailScreen(
                summary = activeSummary,
                viewModel = viewModel,
                onBack = { selectedPartyId = null },
                onPartyDeleted = { selectedPartyId = null },
                initialMode = selectedDetailMode,
                customPaletteColor = accentColor
            )
        } else {
            val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
            val themeBgBrush = remember(accentColor, isDark, isAmoled) {
                getAppDimBackgroundBrush(accentColor, isDark = isDark, isAmoled = isAmoled)
            }
            val emerald = payFlowEmerald(isDarkOrAmoled)
            val rose = payFlowRose(isDarkOrAmoled)
            val amber = payFlowAmber(isDarkOrAmoled)
            val blueSlate = accentColor
            val slate = payFlowSlate(isDarkOrAmoled)
            val isMaterialLook = MaterialLookPreference.enabled
            val useRealGlass = !isMaterialLook &&
                LiquidGlassPreference.enabled &&
                isGlassSupported() &&
                LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)

            val partyById = remember(allParties) { allParties.associateBy { it.id } }

            // TAB 0 — Strictly PAID transactions only
            val periodPaidTransactions = remember(paidTransactions, paymentsPeriod) {
                filterPaymentsByPeriod(paidTransactions, paymentsPeriod)
            }
            val periodPaidTotal = remember(periodPaidTransactions) {
                periodPaidTransactions.sumOf { it.amount }
            }
            val periodModeTotals = remember(periodPaidTransactions) {
                val totals = LinkedHashMap<String, Double>()
                PAYFLOW_DUAL_MODES.forEach { totals[it] = 0.0 }
                periodPaidTransactions.forEach { tx ->
                    val mode = normalizePayFlowDualMode(tx.paymentMode)
                    val key = totals.keys.firstOrNull { it.equals(mode, ignoreCase = true) } ?: mode
                    totals[key] = (totals[key] ?: 0.0) + tx.amount
                }
                totals
            }
            val periodCategoryBreakdown = remember(periodPaidTransactions) {
                computePaymentsCategoryBreakdown(periodPaidTransactions)
            }
            val filteredPaidTransactions = remember(periodPaidTransactions, paymentsCategory, searchQuery, partyById) {
                val q = searchQuery.trim().lowercase(Locale.ROOT)
                periodPaidTransactions.filter { tx ->
                    val catOk = paymentMatchesCategoryFilter(tx.reason, paymentsCategory)
                    val party = partyById[tx.partyId]
                    val partyName = party?.name.orEmpty().lowercase(Locale.ROOT)
                    val partyPhone = party?.phone.orEmpty().lowercase(Locale.ROOT)
                    val queryOk = if (q.isEmpty()) true else {
                        partyName.contains(q) ||
                            partyPhone.contains(q) ||
                            tx.reason.lowercase(Locale.ROOT).contains(q) ||
                            tx.paymentMode.lowercase(Locale.ROOT).contains(q)
                    }
                    catOk && queryOk
                }
            }
            val paymentThreads = remember(allParties, filteredPaidTransactions) {
                buildPaymentThreadSummaries(allParties, filteredPaidTransactions)
            }

            // TAB 1 — Strictly GAVE & GOT Receivables parties only
            val udhaarTransactionsAll = remember(allTransactions) {
                allTransactions.filter { !it.type.equals(PayFlowTxType.PAID, ignoreCase = true) }
            }
            val periodUdhaarTransactions = remember(udhaarTransactionsAll, receivablesPeriod) {
                filterPaymentsByPeriod(udhaarTransactionsAll, receivablesPeriod)
            }
            val receivablesDisplayLent = remember(receivablesPeriod, totalGaveAll, periodUdhaarTransactions) {
                if (receivablesPeriod == PaymentsPeriodFilter.ALL) totalGaveAll
                else periodUdhaarTransactions
                    .filter { it.type.equals(PayFlowTxType.GAVE, ignoreCase = true) }
                    .sumOf { it.amount }
            }
            val receivablesDisplayRecovered = remember(receivablesPeriod, totalGotAll, periodUdhaarTransactions) {
                if (receivablesPeriod == PaymentsPeriodFilter.ALL) totalGotAll
                else periodUdhaarTransactions
                    .filter { it.type.equals(PayFlowTxType.GOT, ignoreCase = true) }
                    .sumOf { it.amount }
            }
            val receivablesDisplayToReceive = remember(receivablesPeriod, totalRecoverableUdhaar, receivablesDisplayLent, receivablesDisplayRecovered) {
                if (receivablesPeriod == PaymentsPeriodFilter.ALL) totalRecoverableUdhaar
                else (receivablesDisplayLent - receivablesDisplayRecovered).coerceAtLeast(0.0)
            }
            val udhaarTxSearchTextByParty = remember(udhaarTransactionsAll) {
                udhaarTransactionsAll
                    .groupBy { it.partyId }
                    .mapValues { (_, list) ->
                        list.joinToString(" ") { "${it.reason} ${it.paymentMode}" }.lowercase(Locale.ROOT)
                    }
            }
            val oldestPendingReceivable = remember(udhaarSummaries, allTransactions) {
                computeOldestPendingReceivable(udhaarSummaries, allTransactions)
            }
            val udhaarCounts = remember(udhaarSummaries) {
                var pending = 0
                var settled = 0
                udhaarSummaries.forEach { s ->
                    if (s.netBalance > 0.01) pending++ else settled++
                }
                pending to settled
            }
            val filteredUdhaarSummaries = remember(udhaarSummaries, udhaarStatusFilter, searchQuery, udhaarTxSearchTextByParty) {
                val q = searchQuery.trim().lowercase(Locale.ROOT)
                udhaarSummaries.filter { s ->
                    val statusOk = when (udhaarStatusFilter) {
                        UdhaarStatusFilter.ALL -> true
                        UdhaarStatusFilter.PENDING -> s.netBalance > 0.01
                        UdhaarStatusFilter.SETTLED -> s.netBalance <= 0.01
                    }
                    val queryOk = if (q.isEmpty()) true else {
                        s.party.name.lowercase(Locale.ROOT).contains(q) ||
                            s.party.phone.lowercase(Locale.ROOT).contains(q) ||
                            s.party.address.lowercase(Locale.ROOT).contains(q) ||
                            udhaarTxSearchTextByParty[s.party.id].orEmpty().contains(q)
                    }
                    statusOk && queryOk
                }
            }

            val paintBackdrop: ContentDrawScope.() -> Unit = remember(themeBgBrush, isAmoled) {
                {
                    if (isAmoled) {
                        drawRect(Color.Black)
                    } else {
                        drawRect(brush = themeBgBrush)
                    }
                    drawContent()
                }
            }
            val headerHazeState = remember { HazeState() }
            val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
            val ambientBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
            val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)

            val shareSummaryText = {
                val biz = businessInfo.businessName.ifBlank { "BaagBaan Boi" }
                val text = if (activeTab == 0) {
                    buildString {
                        appendLine("$biz — Payments Summary (${paymentsPeriod.label})")
                        appendLine("━━━━━━━━━━━━━━━━━━━━")
                        appendLine("Total Paid Out (Non-Returnable): ${AppFormatter.formatMoneyWhole(periodPaidTotal)}")
                        appendLine("Transactions: ${periodPaidTransactions.size}")
                        periodPaidTransactions.take(30).forEachIndexed { idx, tx ->
                            val payee = partyById[tx.partyId]?.name ?: "Payee"
                            val (cat, _) = decodeCategoryAndNote(tx.reason)
                            appendLine("${idx + 1}. $payee — ${AppFormatter.formatMoneyWhole(tx.amount)} ($cat • ${normalizePayFlowDualMode(tx.paymentMode)})")
                        }
                    }.trim()
                } else {
                    buildString {
                        appendLine("$biz — Receivables Summary (To Receive)")
                        appendLine("━━━━━━━━━━━━━━━━━━━━")
                        appendLine("Total To Receive: ${AppFormatter.formatMoneyWhole(totalRecoverableUdhaar)}")
                        appendLine("Total Lent: ${AppFormatter.formatMoneyWhole(totalGaveAll)}")
                        appendLine("Recovered: ${AppFormatter.formatMoneyWhole(totalGotAll)}")
                        if (udhaarSummaries.isNotEmpty()) {
                            appendLine()
                            udhaarSummaries.take(30).forEachIndexed { idx, s ->
                                val status = if (s.netBalance > 0.01) {
                                    "To Receive ${AppFormatter.formatMoneyWhole(s.netBalance)}"
                                } else {
                                    "Settled ✓"
                                }
                                appendLine("${idx + 1}. ${s.party.name} · $status")
                            }
                        }
                    }.trim()
                }
                shareTextPlain(context, if (activeTab == 0) "PayFlow Payments Summary" else "PayFlow Receivables Summary", text)
            }

            val searchFocusRequester = remember { FocusRequester() }
            LaunchedEffect(searchExpanded) {
                if (searchExpanded) {
                    try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                }
            }

            val payflowWallpaperActive = com.example.ui.components.isWallpaperActiveFor(
                screen = com.example.ui.theme.WallpaperScreen.PAYFLOW,
                isDark = isDark,
                isAmoled = isAmoled
            )
            val payFlowPullToRefreshState = rememberPullToRefreshState()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (payflowWallpaperActive) Modifier.background(Color.Transparent)
                        else Modifier.background(themeBgBrush)
                    )
                    .iosSwipeBack(enabled = !searchExpanded, onBack = onBack)
                    .testTag("payflow_home_screen")
            ) {
                // Composite capture: Layer A (closed background-only) + Layer B (scrolling content)
                // so floating Top Bar (Back/Share), Bottom Scrim, FAB & Search refract live wallpaper + cards.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = headerHazeState)
                        .layerBackdrop(headerBackdrop)
                ) {
                    // Layer A: STRICTLY CLOSED background-only sibling Box (never wraps LazyColumn)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(ambientBackdrop)
                    ) {
                        if (payflowWallpaperActive) {
                            com.example.ui.components.PremiumGlassAmbientBackdrop(
                                accentColor = accentColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                screen = com.example.ui.theme.WallpaperScreen.PAYFLOW
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(themeBgBrush)
                            )
                        }
                    }

                    // Layer B: Scrollable content (cards/pills sample ONLY ambientBackdrop)
                    BrandedPullToRefreshBox(
                        isRefreshing = isSyncing,
                        onRefresh = { viewModel.refreshFromCloud() },
                        state = payFlowPullToRefreshState,
                        showInternalIndicator = false,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val overscrollTitleState = rememberIosOverscrollTitleState()
                        val payflowOverscrollState = rememberIosElasticOverscrollState()
                        DisablePlatformOverscroll {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 680.dp)
                                    .align(Alignment.TopCenter)
                                    .scrollEndHaptic()
                                    .nestedScroll(overscrollTitleState.nestedScrollConnection)
                                    .iosElasticOverscroll(
                                        allowTopPull = false,
                                        state = payflowOverscrollState,
                                        containerEffect = !com.example.ui.theme.DisplayPreferences.squishyCardOverscrollEnabled
                                    ),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = rememberIosLargeTitleContentTopPadding().coerceAtLeast(0.dp),
                                    bottom = (navBarBottom + 150.dp).coerceAtLeast(0.dp)
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // iOS 27 Collapsing Large Title
                                item(key = "payflow_large_title", contentType = "large_title") {
                                    IosLargeTitleBlock(
                                        title = "PayFlow",
                                        subtitle = if (activeTab == 0) "Paid Out • Non-Returnable" else "Money To Receive • Recoverable",
                                        isCollapsed = isLargeTitleCollapsed,
                                        titleTestTag = "payflow_large_title",
                                        overscrollState = overscrollTitleState,
                                        modifier = Modifier
                                            .squishyOverscrollItem(
                                                state = payflowOverscrollState,
                                                index = 0,
                                                role = SquishyOverscrollRole.HEADER
                                            )
                                            .iosListEntrance(index = 0, key = "payflow_title")
                                    )
                                }

                                // Top 2-Tab System Switcher (100% isolated Payments vs Receivables)
                                item(key = "payflow_dual_tab_switcher", contentType = "dual_tab_switcher") {
                                    Column(
                                        modifier = Modifier
                                            .squishyOverscrollItem(
                                                state = payflowOverscrollState,
                                                index = 0,
                                                role = SquishyOverscrollRole.HEADER
                                            )
                                            .iosListEntrance(index = 1, key = "payflow_tabs"),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AgriSegmentedControl(
                                            selectedMode = activeTab,
                                            onModeSelected = { next ->
                                                if (next != activeTab) {
                                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                    activeTab = next
                                                }
                                            },
                                            hazeState = headerHazeState,
                                            newEntryLabel = "Payments",
                                            recordsLabel = "Receivables",
                                            accentColor = adaptiveGlassPillAccent(accentColor, isDarkOrAmoled),
                                            backdrop = ambientBackdrop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("payflow_dual_tab_control")
                                        )
                                        Text(
                                            text = if (activeTab == 0) {
                                                "Non-returnable payments grouped by person"
                                            } else {
                                                "Recoverable receivables tracked strictly apart from Payments"
                                            },
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                if (activeTab == 0) {
                                    // ==================== TAB 0: PAYMENTS (PAID ONLY) ====================
                                    item(key = "payments_hero_card", contentType = "hero_card") {
                                        Box(
                                            modifier = Modifier
                                                .squishyOverscrollItem(
                                                    state = payflowOverscrollState,
                                                    index = 0,
                                                    role = SquishyOverscrollRole.HEADER
                                                )
                                                .iosListEntrance(index = 2, key = "payments_hero")
                                        ) {
                                            PaymentsTabHeroCard(
                                                selectedPeriod = paymentsPeriod,
                                                onPeriodSelect = { next ->
                                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                    paymentsPeriod = next
                                                },
                                                totalPaidOut = periodPaidTotal,
                                                paymentCount = periodPaidTransactions.size,
                                                modeTotals = periodModeTotals,
                                                backdrop = ambientBackdrop,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                blueSlate = accentColor,
                                                hazeState = headerHazeState
                                            )
                                        }
                                    }

                                    if (periodPaidTransactions.isNotEmpty()) {
                                        item(key = "payments_spending_breakdown", contentType = "breakdown_card") {
                                            Box(
                                                modifier = Modifier
                                                    .squishyOverscrollItem(
                                                        state = payflowOverscrollState,
                                                        index = 0,
                                                        role = SquishyOverscrollRole.CARD
                                                    )
                                                    .iosListEntrance(index = 3, key = "payments_breakdown")
                                            ) {
                                                PaymentsSpendingBreakdownCard(
                                                    categories = periodCategoryBreakdown,
                                                    modeTotals = periodModeTotals,
                                                    grandTotal = periodPaidTotal,
                                                    backdrop = ambientBackdrop,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    themeAccent = accentColor
                                                )
                                            }
                                        }
                                    }

                                    item(key = "payments_category_chips", contentType = "filter_chips") {
                                        val chipRippleShape = remember { RoundedCornerShape(percent = 50) }
                                        LazyRow(
                                            modifier = Modifier
                                                .squishyOverscrollItem(
                                                    state = payflowOverscrollState,
                                                    index = 0,
                                                    role = SquishyOverscrollRole.HEADER
                                                )
                                                .iosListEntrance(index = 4, key = "payments_chips"),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            items(
                                                items = PAYMENTS_FILTER_CATEGORIES,
                                                key = { "pay_cat_$it" },
                                                contentType = { "payflow_category_chip" }
                                            ) { cat ->
                                                val isSelected = paymentsCategory == cat
                                                Box(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .payFlowGlassFilterChip(
                                                            selected = isSelected,
                                                            selectedColor = accentColor,
                                                            backdrop = ambientBackdrop,
                                                            isDark = isDark,
                                                            isAmoled = isAmoled
                                                        )
                                                        .waterDropRipple(shape = chipRippleShape)
                                                        .iosPressable {
                                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                            paymentsCategory = cat
                                                        }
                                                        .testTag("payments_cat_${cat.lowercase(Locale.ROOT).replace(" ", "_")}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = cat,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = boostTextWeight(
                                                            if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            fontVis
                                                        ),
                                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (paymentThreads.isEmpty()) {
                                        item(key = "payments_empty_state", contentType = "empty_state") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .payFlowWalletCardSurface(
                                                        backdrop = ambientBackdrop,
                                                        cornerRadius = 22.dp,
                                                        isDark = isDark,
                                                        isAmoled = isAmoled,
                                                        elevateSpecular = false
                                                    )
                                                    .padding(horizontal = 24.dp, vertical = 34.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(52.dp)
                                                            .clip(CircleShape)
                                                            .background(blueSlate.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        ThemedIcon(
                                                            imageVector = Icons.Rounded.Payments,
                                                            contentDescription = null,
                                                            tint = blueSlate,
                                                            modifier = Modifier.size(26.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = if (paidTransactions.isEmpty()) "No payments recorded yet" else "No matching payees",
                                                        fontSize = 15.sp,
                                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Tap + New Payment to start a person thread for salary, purchases, or bills.",
                                                        fontSize = 12.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        itemsIndexed(
                                            items = paymentThreads,
                                            key = { _, it -> "pay_thread_${it.party.id}" },
                                            contentType = { _, _ -> "payment_thread_card" }
                                        ) { index, thread ->
                                            Box(
                                                modifier = Modifier
                                                    .animateItem(
                                                        fadeInSpec = tween(150),
                                                        placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                                    )
                                                    .scrollCardEntrance(itemKey = thread.party.id)
                                                    .squishyOverscrollItem(
                                                        state = payflowOverscrollState,
                                                        index = index + 1,
                                                        role = SquishyOverscrollRole.CARD
                                                    )
                                            ) {
                                                PaymentPersonThreadCard(
                                                    thread = thread,
                                                    backdrop = ambientBackdrop,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    blueSlate = blueSlate,
                                                    onClick = {
                                                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                                                        selectedDetailMode = PayFlowLedgerMode.PAYMENTS
                                                        selectedPartyId = thread.party.id
                                                    },
                                                    onQuickPay = {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        editingPaymentTx = null
                                                        quickPayLockedParty = thread.party
                                                        showRecordPaymentSheet = true
                                                    }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // ==================== TAB 1: RECEIVABLES (GAVE & GOT ONLY) ====================
                                    item(key = "udhaar_hero_card", contentType = "hero_card") {
                                        Box(
                                            modifier = Modifier
                                                .squishyOverscrollItem(
                                                    state = payflowOverscrollState,
                                                    index = 0,
                                                    role = SquishyOverscrollRole.HEADER
                                                )
                                                .iosListEntrance(index = 2, key = "udhaar_hero")
                                        ) {
                                            UdhaarTabHeroCard(
                                                totalWapasLena = receivablesDisplayToReceive,
                                                totalUdhaarDiya = receivablesDisplayLent,
                                                totalWapasMila = receivablesDisplayRecovered,
                                                pendingCount = udhaarCounts.first,
                                                settledCount = udhaarCounts.second,
                                                backdrop = ambientBackdrop,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                emerald = emerald,
                                                amber = amber,
                                                selectedPeriod = receivablesPeriod,
                                                onPeriodSelect = { next ->
                                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                    receivablesPeriod = next
                                                },
                                                accentColor = accentColor,
                                                hazeState = headerHazeState
                                            )
                                        }
                                    }

                                    if (udhaarSummaries.isNotEmpty()) {
                                        item(key = "receivables_recovery_progress", contentType = "breakdown_card") {
                                            Box(
                                                modifier = Modifier
                                                    .squishyOverscrollItem(
                                                        state = payflowOverscrollState,
                                                        index = 0,
                                                        role = SquishyOverscrollRole.CARD
                                                    )
                                                    .iosListEntrance(index = 3, key = "udhaar_progress")
                                            ) {
                                                ReceivablesRecoveryProgressCard(
                                                    totalLent = receivablesDisplayLent,
                                                    totalRecovered = receivablesDisplayRecovered,
                                                    pendingCount = udhaarCounts.first,
                                                    settledCount = udhaarCounts.second,
                                                    oldestPending = oldestPendingReceivable,
                                                    backdrop = ambientBackdrop,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    emerald = emerald,
                                                    rose = rose,
                                                    themeAccent = accentColor,
                                                    onOldestPendingClick = { targetSummary ->
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        selectedDetailMode = PayFlowLedgerMode.RECEIVABLES
                                                        selectedPartyId = targetSummary.party.id
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    item(key = "udhaar_filter_chips", contentType = "filter_chips") {
                                        val filterChipRippleShape = remember { RoundedCornerShape(percent = 50) }
                                        val filterItems = remember(udhaarSummaries.size, udhaarCounts, accentColor, rose, emerald) {
                                            listOf(
                                                Triple(UdhaarStatusFilter.ALL, "All (${udhaarSummaries.size})", accentColor),
                                                Triple(UdhaarStatusFilter.PENDING, "Pending (To Receive) (${udhaarCounts.first})", rose),
                                                Triple(UdhaarStatusFilter.SETTLED, "Settled ✓ (${udhaarCounts.second})", emerald)
                                            )
                                        }
                                        LazyRow(
                                            modifier = Modifier
                                                .squishyOverscrollItem(
                                                    state = payflowOverscrollState,
                                                    index = 0,
                                                    role = SquishyOverscrollRole.HEADER
                                                )
                                                .iosListEntrance(index = 4, key = "udhaar_chips"),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            items(
                                                items = filterItems,
                                                key = { "udhaar_flt_${it.first.name}" },
                                                contentType = { "udhaar_filter_chip" }
                                            ) { (filter, label, color) ->
                                                val isSelected = udhaarStatusFilter == filter
                                                Box(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .payFlowGlassFilterChip(
                                                            selected = isSelected,
                                                            selectedColor = color,
                                                            backdrop = ambientBackdrop,
                                                            isDark = isDark,
                                                            isAmoled = isAmoled
                                                        )
                                                        .waterDropRipple(shape = filterChipRippleShape)
                                                        .iosPressable {
                                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                            udhaarStatusFilter = filter
                                                        }
                                                        .testTag("udhaar_filter_${filter.name.lowercase(Locale.ROOT)}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = boostTextWeight(
                                                            if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            fontVis
                                                        ),
                                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (filteredUdhaarSummaries.isEmpty()) {
                                        item(key = "udhaar_empty_state", contentType = "empty_state") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .payFlowWalletCardSurface(
                                                        backdrop = ambientBackdrop,
                                                        cornerRadius = 22.dp,
                                                        isDark = isDark,
                                                        isAmoled = isAmoled,
                                                        elevateSpecular = false
                                                    )
                                                    .padding(horizontal = 24.dp, vertical = 34.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(52.dp)
                                                            .clip(CircleShape)
                                                            .background(amber.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        ThemedIcon(
                                                            imageVector = Icons.Default.AccountBalanceWallet,
                                                            contentDescription = null,
                                                            tint = amber,
                                                            modifier = Modifier.size(26.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = if (udhaarSummaries.isEmpty()) "No receivable accounts yet" else "No matching receivables",
                                                        fontSize = 15.sp,
                                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Tap + Add Lending to track recoverable money separately from Payments.",
                                                        fontSize = 12.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        itemsIndexed(
                                            items = filteredUdhaarSummaries,
                                            key = { _, it -> "udhaar_${it.party.id}" },
                                            contentType = { _, _ -> "udhaar_party_card" }
                                        ) { index, summary ->
                                            Box(
                                                modifier = Modifier
                                                    .animateItem(
                                                        fadeInSpec = tween(150),
                                                        placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                                    )
                                                    .scrollCardEntrance(itemKey = summary.party.id)
                                                    .squishyOverscrollItem(
                                                        state = payflowOverscrollState,
                                                        index = index + 1,
                                                        role = SquishyOverscrollRole.CARD
                                                    )
                                            ) {
                                                UdhaarPartyCard(
                                                    summary = summary,
                                                    backdrop = ambientBackdrop,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    emerald = emerald,
                                                    amber = amber,
                                                    onClick = {
                                                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                                                        selectedDetailMode = PayFlowLedgerMode.RECEIVABLES
                                                        selectedPartyId = summary.party.id
                                                    },
                                                    onMarkReceived = {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        markReceivedTarget = summary
                                                    },
                                                    onWhatsAppRemind = {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        val biz = businessInfo.businessName.ifBlank { "BaagBaan Boi" }
                                                        val msg = "Asalamualaikum ${summary.party.name}, polite payment reminder from $biz. Remaining To Receive balance is ${AppFormatter.formatMoneyWhole(summary.netBalance)}."
                                                        WhatsAppHelper.openWhatsAppChat(
                                                            context = context,
                                                            rawPhone = summary.party.phone,
                                                            messageText = msg
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // iOS 27 lineless floating compact top bar (top-left Back arrow, Share summary trailing)
                IosCompactFloatingTopBar(
                    title = "PayFlow",
                    isCollapsed = isLargeTitleCollapsed,
                    onBack = onBack,
                    hazeState = headerHazeState,
                    backdrop = headerBackdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backButtonTestTag = "payflow_back_button",
                    titleTestTag = "payflow_title",
                    backIconTint = accentColor,
                    modifier = Modifier.align(Alignment.TopCenter),
                    trailingContent = {
                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                shareSummaryText()
                            },
                            modifier = Modifier.testTag("payflow_share_summary_button")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share ledger summary",
                                tint = accentColor,
                                keepTint = true,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                FloatingLeafRefreshIndicator(
                    state = payFlowPullToRefreshState,
                    isRefreshing = isSyncing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(100f)
                )

                // Bottom-Right Scroll-Collapsing Liquid Glass FAB (54.dp) & 52.dp Circular Liquid Glass Search Button
                val isFabCollapsed by remember(listState) {
                    derivedStateOf {
                        listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36
                    }
                }
                val fabHeight = 54.dp
                val searchButtonSize = 52.dp
                val fabInteraction = remember { MutableInteractionSource() }
                val searchInteraction = remember { MutableInteractionSource() }
                val unifiedControlSurface: @Composable (androidx.compose.foundation.shape.CornerBasedShape) -> Modifier = { shape ->
                    when {
                        isMaterialLook -> Modifier.material3SoftBlurSurface(
                            backdrop = headerBackdrop,
                            shape = shape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.68f,
                            lightAlpha = 0.80f
                        )
                        useRealGlass -> Modifier
                            .liquidGlassNav(
                                shape = shape,
                                backdrop = headerBackdrop,
                                area = LiquidGlassArea.NAV_AND_HEADER
                            )
                            .glassEdge(shape, LiquidGlassArea.NAV_AND_HEADER)
                        else -> Modifier
                            .background(
                                color = if (isAmoled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = shape
                            )
                            .border(
                                width = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                shape = shape
                            )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(bottom = 20.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Contextual Scroll-Collapsing Liquid Glass FAB: "+ New Payment" / "+ Add Lending" -> 54.dp circular "+"
                    val fabAccent = accentColor
                    val fabLabel = if (activeTab == 0) "New Payment" else "Add Lending"
                    val fabPillShape = RoundedCornerShape(percent = 50)
                    val fabHorizPadding by animateDpAsState(
                        targetValue = if (isFabCollapsed) 0.dp else 18.dp,
                        animationSpec = if (reduceMotion) snap() else spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 440f
                        ),
                        label = "PayFlowFabPadding"
                    )
                    val fabGap by animateDpAsState(
                        targetValue = if (isFabCollapsed) 0.dp else 6.dp,
                        animationSpec = if (reduceMotion) snap() else spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 440f
                        ),
                        label = "PayFlowFabGap"
                    )
                    val fabWidthMod = if (isFabCollapsed) {
                        Modifier.size(fabHeight)
                    } else {
                        Modifier.height(fabHeight)
                    }
                    Row(
                        modifier = Modifier
                            .iosPressScale(fabInteraction)
                            .then(fabWidthMod)
                            .clip(fabPillShape)
                            .then(unifiedControlSurface(fabPillShape))
                            .waterDropRipple(color = fabAccent, shape = fabPillShape)
                            .border(0.9.dp, fabAccent.copy(alpha = 0.45f), fabPillShape)
                            .clickable(
                                interactionSource = fabInteraction,
                                indication = LocalIndication.current,
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    if (activeTab == 0) {
                                        editingPaymentTx = null
                                        quickPayLockedParty = null
                                        showRecordPaymentSheet = true
                                    } else {
                                        showGiveUdhaarSheet = true
                                    }
                                }
                            )
                            .padding(horizontal = fabHorizPadding.coerceAtLeast(0.dp))
                            .testTag(if (activeTab == 0) "payflow_record_payment_fab" else "payflow_give_udhaar_fab"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Add,
                            contentDescription = fabLabel,
                            tint = fabAccent,
                            keepTint = true,
                            modifier = Modifier.size(23.dp)
                        )
                        AnimatedVisibility(
                            visible = !isFabCollapsed,
                            enter = fadeIn(tween(180)) + expandHorizontally(
                                animationSpec = if (reduceMotion) snap() else spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = 440f
                                )
                            ),
                            exit = fadeOut(tween(140)) + shrinkHorizontally(
                                animationSpec = if (reduceMotion) snap() else spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = 460f
                                )
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(fabGap.coerceAtLeast(0.dp)))
                                Text(
                                    text = fabLabel,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = fabAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Bottom-expanding 52.dp Circular Liquid Glass Search Button (aligned neatly beneath FAB)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = if (searchExpanded) 0.dp else 1.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        val expandedWidth = maxWidth
                        val targetWidth = if (searchExpanded) expandedWidth else searchButtonSize
                        val animatedWidth by animateDpAsState(
                            targetValue = targetWidth,
                            animationSpec = if (reduceMotion) snap() else spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 440f
                            ),
                            label = "PayFlowBottomSearchWidth"
                        )
                        val pillShape = RoundedCornerShape(percent = 50)

                        Box(
                            modifier = Modifier
                                .width(animatedWidth.coerceAtLeast(0.dp))
                                .height(searchButtonSize)
                                .clip(pillShape)
                                .then(unifiedControlSurface(pillShape))
                                .then(
                                    if (!searchExpanded) {
                                        Modifier
                                            .pressScale(searchInteraction)
                                            .clickable(
                                                interactionSource = searchInteraction,
                                                indication = LocalIndication.current,
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    searchExpanded = true
                                                }
                                            )
                                    } else Modifier
                                )
                                .testTag(if (searchExpanded) "payflow_search_pill" else "payflow_search_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!searchExpanded) {
                                Box(contentAlignment = Alignment.Center) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search ledger",
                                        tint = accentColor,
                                        keepTint = true,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    if (searchQuery.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(accentColor)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 16.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = accentColor,
                                        keepTint = true,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Search party, phone, reason…",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            cursorBrush = SolidColor(accentColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(searchFocusRequester)
                                                .testTag("payflow_search_input")
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            if (searchQuery.isNotEmpty()) {
                                                searchQuery = ""
                                            } else {
                                                searchExpanded = false
                                            }
                                        }
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = if (searchQuery.isNotEmpty()) "Clear search" else "Close search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAddPartyDialog) {
                    AddEditPayFlowPartyDialog(
                        existingParty = null,
                        onDismiss = { showAddPartyDialog = false },
                        onSave = { name, phone, address, category, notes ->
                            viewModel.saveParty(
                                name = name,
                                phone = phone,
                                address = address,
                                category = category,
                                notes = notes
                            )
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            Toast.makeText(context, "Added $name to PayFlow", Toast.LENGTH_SHORT).show()
                            showAddPartyDialog = false
                        }
                    )
                }

                if (showRecordPaymentSheet) {
                    RecordPaymentBottomSheet(
                        parties = allParties,
                        existingTransaction = editingPaymentTx,
                        lockedParty = quickPayLockedParty,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onDismiss = {
                            showRecordPaymentSheet = false
                            editingPaymentTx = null
                            quickPayLockedParty = null
                        },
                        onDelete = { tx ->
                            showRecordPaymentSheet = false
                            editingPaymentTx = null
                            quickPayLockedParty = null
                            paymentToDelete = tx
                        },
                        onSave = { existingId, existingPartyId, payeeName, payeePhone, amount, reason, paymentMode, dateMillis ->
                            viewModel.saveTransactionWithPayeeName(
                                existingTxId = existingId,
                                existingPartyId = existingPartyId,
                                payeeName = payeeName,
                                payeePhone = payeePhone,
                                defaultCategory = "Other",
                                type = PayFlowTxType.PAID,
                                amount = amount,
                                reason = reason,
                                paymentMode = paymentMode,
                                dateMillis = dateMillis
                            )
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            Toast.makeText(
                                context,
                                if (existingId == null) {
                                    "Paid ${AppFormatter.formatMoneyWhole(amount)} to $payeeName"
                                } else {
                                    "Updated payment to $payeeName"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                            showRecordPaymentSheet = false
                            editingPaymentTx = null
                            quickPayLockedParty = null
                        }
                    )
                }

                paymentToDelete?.let { tx ->
                    val payee = partyById[tx.partyId]?.name ?: "Payee"
                    MorphAlertDialog(
                        onDismissRequest = { paymentToDelete = null },
                        title = { Text("Delete payment?", fontWeight = FontWeight.Bold) },
                        text = {
                            Text(
                                "Remove payment of ${AppFormatter.formatMoneyWhole(tx.amount)} to $payee?",
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        dismissButton = {
                            TextButton(onClick = { paymentToDelete = null }) {
                                Text("Cancel")
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.deleteTransaction(tx.id)
                                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                    Toast.makeText(context, "Payment deleted", Toast.LENGTH_SHORT).show()
                                    paymentToDelete = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFDC2626),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(percent = 50),
                                modifier = Modifier.testTag("confirm_delete_payment_button")
                            ) {
                                Text("Delete", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                if (showGiveUdhaarSheet) {
                    GiveUdhaarBottomSheet(
                        parties = allParties,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onDismiss = { showGiveUdhaarSheet = false },
                        onSave = { existingPartyId, personName, phone, amount, reason, paymentMode, dateMillis ->
                            viewModel.saveTransactionWithPayeeName(
                                existingPartyId = existingPartyId,
                                payeeName = personName,
                                payeePhone = phone,
                                defaultCategory = "Customer",
                                type = PayFlowTxType.GAVE,
                                amount = amount,
                                reason = reason,
                                paymentMode = paymentMode,
                                dateMillis = dateMillis
                            )
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            Toast.makeText(
                                context,
                                "Lent ${AppFormatter.formatMoneyWhole(amount)} saved · $personName",
                                Toast.LENGTH_SHORT
                            ).show()
                            showGiveUdhaarSheet = false
                        }
                    )
                }

                markReceivedTarget?.let { target ->
                    MarkReceivedBottomSheet(
                        partyName = target.party.name,
                        remainingBalance = target.netBalance,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onDismiss = { markReceivedTarget = null },
                        onConfirm = { amount, dateMillis, paymentMode, note ->
                            viewModel.saveTransaction(
                                partyId = target.party.id,
                                type = PayFlowTxType.GOT,
                                amount = amount,
                                reason = note,
                                paymentMode = paymentMode,
                                dateMillis = dateMillis
                            )
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            val settledNow = (target.netBalance - amount) <= 0.01
                            Toast.makeText(
                                context,
                                if (settledNow) {
                                    "${target.party.name} marked Settled ✓"
                                } else {
                                    "Received ${AppFormatter.formatMoneyWhole(amount)} · ${target.party.name}"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                            markReceivedTarget = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentsSpendingBreakdownCard(
    categories: List<PayFlowCategoryTotal>,
    modeTotals: Map<String, Double>,
    grandTotal: Double,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    themeAccent: Color
) {
    val fontVisibility = LocalFontVisibilityLevel.current
    val primaryText = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color.White.copy(alpha = 0.66f) else Color(0xFF475569)
    val trackColor = themeAccent.copy(alpha = if (isDark || isAmoled) 0.16f else 0.11f)
    val topCategories = remember(categories) { categories.take(5) }
    val nonZeroModes = remember(modeTotals) {
        modeTotals.entries
            .filter { it.value > 0.01 }
            .sortedByDescending { it.value }
    }
    val safeGrandTotal = grandTotal.coerceAtLeast(1.0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                tintAccent = themeAccent,
                elevateSpecular = false
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("payments_spending_breakdown_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(themeAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = themeAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "SPENDING BREAKDOWN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility),
                        letterSpacing = 0.7.sp
                    ),
                    color = secondaryText
                )
            }
            Text(
                text = if (categories.size > 5) "Top 5 of ${categories.size}" else "${categories.size} ${if (categories.size == 1) "category" else "categories"}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility)
                ),
                color = themeAccent
            )
        }

        if (topCategories.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                topCategories.forEachIndexed { index, item ->
                    val ratio = (item.total / safeGrandTotal).toFloat().coerceIn(0f, 1f)
                    val animatedRatio by animateFloatAsState(
                        targetValue = ratio,
                        animationSpec = tween(durationMillis = 420),
                        label = "cat_bar_$index"
                    )
                    val pct = (ratio * 100f).toInt()
                    val barAlpha = (1f - index * 0.14f).coerceAtLeast(0.45f)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility)
                                ),
                                color = primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${AppFormatter.formatMoneyWhole(item.total)} · $pct%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility)
                                ),
                                color = secondaryText,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(trackColor)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedRatio.coerceAtLeast(if (item.total > 0.0) 0.03f else 0f))
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(themeAccent.copy(alpha = barAlpha))
                            )
                        }
                    }
                }
            }
        }

        if (nonZeroModes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "BY PAYMENT MODE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility),
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp
                ),
                color = secondaryText.copy(alpha = 0.88f)
            )
            val modeChipShape = remember { RoundedCornerShape(999.dp) }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(
                    items = nonZeroModes,
                    key = { "mode_brk_${it.key}" },
                    contentType = { "mode_breakdown_row" }
                ) { (mode, total) ->
                    val modePct = ((total / safeGrandTotal) * 100.0).toInt()
                    Row(
                        modifier = Modifier
                            .clip(modeChipShape)
                            .background(
                                themeAccent.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f)
                            )
                            .border(
                                width = 0.8.dp,
                                color = themeAccent.copy(alpha = if (isDark || isAmoled) 0.28f else 0.22f),
                                shape = modeChipShape
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(themeAccent)
                        )
                        Text(
                            text = mode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility)
                            ),
                            color = primaryText,
                            maxLines = 1
                        )
                        Text(
                            text = "${AppFormatter.formatMoneyWhole(total)} ($modePct%)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility)
                            ),
                            color = themeAccent,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceivablesRecoveryProgressCard(
    totalLent: Double,
    totalRecovered: Double,
    pendingCount: Int,
    settledCount: Int,
    oldestPending: OldestPendingReceivable?,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    rose: Color,
    themeAccent: Color,
    onOldestPendingClick: (PayFlowPartySummary) -> Unit
) {
    val fontVisibility = LocalFontVisibilityLevel.current
    val primaryText = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color.White.copy(alpha = 0.66f) else Color(0xFF475569)
    val ratio = if (totalLent > 0.01) (totalRecovered / totalLent).toFloat().coerceIn(0f, 1f) else if (pendingCount == 0 && settledCount > 0) 1f else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(durationMillis = 480),
        label = "receivables_recovery_bar"
    )
    val recoveredPct = (ratio * 100f).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                tintAccent = themeAccent,
                elevateSpecular = false
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("receivables_recovery_progress_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = emerald,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "RECOVERY PROGRESS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility),
                        letterSpacing = 0.7.sp
                    ),
                    color = secondaryText
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(emerald.copy(alpha = if (isDark || isAmoled) 0.20f else 0.13f))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "$recoveredPct% recovered",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility)
                    ),
                    color = emerald,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (pendingCount > 0) rose.copy(alpha = if (isDark || isAmoled) 0.26f else 0.16f)
                    else emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedRatio)
                    .clip(RoundedCornerShape(999.dp))
                    .background(emerald)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(rose)
                    )
                    Text(
                        text = "$pendingCount Pending",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility)
                        ),
                        color = primaryText
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(emerald)
                    )
                    Text(
                        text = "$settledCount Settled ✓",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility)
                        ),
                        color = primaryText
                    )
                }
            }
            Text(
                text = "${AppFormatter.formatMoneyWhole(totalRecovered)} / ${AppFormatter.formatMoneyWhole(totalLent)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = boostTextWeight(FontWeight.Medium, fontVisibility)
                ),
                color = secondaryText,
                maxLines = 1
            )
        }

        if (oldestPending != null) {
            val waitLabel = when (oldestPending.daysWaiting) {
                0 -> "Today"
                1 -> "1 day waiting"
                else -> "${oldestPending.daysWaiting} days waiting"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(rose.copy(alpha = if (isDark || isAmoled) 0.14f else 0.08f))
                    .border(
                        width = 0.8.dp,
                        color = rose.copy(alpha = if (isDark || isAmoled) 0.34f else 0.24f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onOldestPendingClick(oldestPending.summary) }
                    .padding(horizontal = 12.dp, vertical = 9.dp)
                    .testTag("oldest_pending_receivable_chip"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(rose.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Oldest pending receivable",
                            tint = rose,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "OLDEST PENDING",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility),
                                fontSize = 9.5.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = rose
                        )
                        Text(
                            text = "${oldestPending.summary.party.name} • $waitLabel",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility)
                            ),
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = AppFormatter.formatMoneyWhole(oldestPending.summary.netBalance),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility)
                        ),
                        color = rose,
                        maxLines = 1
                    )
                    ThemedIcon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = rose.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PayFlowHeroBalanceCard(
    selectedPeriod: PayFlowPeriodFilter,
    onPeriodSelect: (PayFlowPeriodFilter) -> Unit,
    netBalance: Double,
    totalToReceive: Double,
    totalToPay: Double,
    receiveCount: Int,
    payCount: Int,
    periodGave: Double,
    periodGot: Double,
    periodPaidOut: Double,
    totalGaveAll: Double,
    totalGotAll: Double,
    totalPaidOutAll: Double,
    isGeneratingPdf: Boolean,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    rose: Color,
    amber: Color,
    blueSlate: Color,
    slate: Color,
    onQuickEntry: () -> Unit,
    onAddParty: () -> Unit,
    onExportPdf: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val accent = blueSlate

    // Main hero figure is strictly Total To Receive (recoverable), NEVER including PAID expenses
    val displayHeroNet = totalToReceive.coerceAtLeast(0.0)
    val isSettled = abs(displayHeroNet) <= 0.01
    val heroAccent = if (isSettled) emerald else amber
    val statusPillLabel = if (isSettled) "All Receivables Settled ✓" else "To Receive ($receiveCount)"

    val statGave = if (selectedPeriod == PayFlowPeriodFilter.ALL) totalGaveAll else periodGave
    val statGot = if (selectedPeriod == PayFlowPeriodFilter.ALL) totalGotAll else periodGot
    val statPaidOut = if (selectedPeriod == PayFlowPeriodFilter.ALL) totalPaidOutAll else periodPaidOut

    val ratioTarget = if (statGave + statGot > 0.0) {
        (statGot / (statGave + statGot)).toFloat().coerceIn(0.04f, 0.96f)
    } else 0.5f
    val animatedRatio by animateFloatAsState(
        targetValue = ratioTarget,
        animationSpec = tween(420),
        label = "payflow_wallet_ratio"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 28.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                tintAccent = if (isSettled) Color.Transparent else heroAccent
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top row: Period pill switcher ("All | Month | Week | Today")
            val activePillText = adaptiveGlassPillAccent(accent, isDarkOrAmoled)
            val isPureFlat = !MaterialLookPreference.enabled && !LiquidGlassPreference.enabled
            val isGlassMode = !MaterialLookPreference.enabled && !isPureFlat
            val glassConfig = LocalLiquidGlassConfig.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(percent = 50))
                    .background(
                        if (isDarkOrAmoled) Color.White.copy(alpha = 0.07f)
                        else Color.Black.copy(alpha = 0.045f)
                    )
                    .border(
                        width = 0.75.dp,
                        color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(percent = 50)
                    )
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                PayFlowPeriodFilter.entries.forEach { period ->
                    val isSelected = selectedPeriod == period
                    val pillBg by animateColorAsState(
                        targetValue = when {
                            isSelected && isGlassMode -> glassConfig.selectionPillColor.copy(
                                alpha = glassConfig.selectionPillOpacity.coerceIn(0f, 1f)
                            )
                            isSelected && isDarkOrAmoled -> activePillText.copy(alpha = 0.22f)
                            isSelected -> Color.White.copy(alpha = 0.68f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(160),
                        label = "pf_period_bg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(pillBg)
                            .then(
                                if (isSelected) Modifier.border(
                                    width = 0.75.dp,
                                    color = if (isGlassMode) {
                                        if (isDarkOrAmoled) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f)
                                    } else {
                                        activePillText.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.28f)
                                    },
                                    shape = RoundedCornerShape(percent = 50)
                                ) else Modifier
                            )
                            .clickable { onPeriodSelect(period) }
                            .testTag("payflow_period_${period.name.lowercase(Locale.ROOT)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.label,
                            fontSize = 11.5.sp,
                            fontWeight = boostTextWeight(
                                if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontVis
                            ),
                            color = if (isSelected) activePillText else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            // Center hero Total To Receive figure + crisp status pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "TOTAL TO RECEIVE",
                    fontSize = 10.5.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    letterSpacing = 1.05.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                RollingCurrencyText(
                    formattedAmount = if (isSettled) "₹0" else AppFormatter.formatMoneyWhole(displayHeroNet),
                    numericValue = displayHeroNet,
                    style = TextStyle(
                        fontSize = 31.sp,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-0.6).sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = heroAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                    border = BorderStroke(0.75.dp, heroAccent.copy(alpha = 0.36f))
                ) {
                    Text(
                        text = statusPillLabel,
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = heroAccent,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }

            // Recovery Ratio Bar + 3 Glass Stat Pills (Total Lent | Recovered | Paid Out)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            if (statGave + statGot > 0.0) amber.copy(alpha = if (isDarkOrAmoled) 0.65f else 0.72f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                ) {
                    if (statGave + statGot > 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedRatio)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 1. Total Lent (Amber)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = amber.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                        border = BorderStroke(0.75.dp, amber.copy(alpha = 0.30f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Total Lent",
                                fontSize = 10.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = amber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppFormatter.formatMoneyWhole(statGave),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = amber,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Returnable",
                                fontSize = 8.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    // 2. Recovered (Emerald)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = emerald.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                        border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.30f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Recovered",
                                fontSize = 10.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = emerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppFormatter.formatMoneyWhole(statGot),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = emerald,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Recovered",
                                fontSize = 8.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    // 3. Paid Out (Blue/Slate — Non-returnable)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                        border = BorderStroke(0.75.dp, blueSlate.copy(alpha = 0.28f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Paid Out",
                                fontSize = 10.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = blueSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppFormatter.formatMoneyWhole(statPaidOut),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = blueSlate,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Non-returnable",
                                fontSize = 8.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 3 crisp fintech quick-action pills inside Hero Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroActionPill(
                    label = "Quick Entry",
                    icon = Icons.Rounded.Bolt,
                    tint = emerald,
                    isDarkOrAmoled = isDarkOrAmoled,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("payflow_hero_quick_entry"),
                    onClick = onQuickEntry
                )
                HeroActionPill(
                    label = "Add Party",
                    icon = Icons.Rounded.PersonAdd,
                    tint = accent,
                    isDarkOrAmoled = isDarkOrAmoled,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("payflow_hero_add_party"),
                    onClick = onAddParty
                )
                HeroActionPill(
                    label = if (isGeneratingPdf) "PDF…" else "PDF Report",
                    icon = Icons.Rounded.PictureAsPdf,
                    tint = rose,
                    isDarkOrAmoled = isDarkOrAmoled,
                    loading = isGeneratingPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("payflow_hero_pdf_report"),
                    onClick = onExportPdf
                )
            }

            Text(
                text = "Paid Out is excluded from recoverable Receivables • Payable: ${AppFormatter.formatMoneyWhole(totalToPay)}",
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HeroActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    isDarkOrAmoled: Boolean,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    val fontVis = LocalFontVisibilityLevel.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.30f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .iosPressable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(15.dp),
                    strokeWidth = 2.dp,
                    color = tint
                )
            } else {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PayFlowCashflowInsightsCard(
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    selectedPeriod: PayFlowPeriodFilter,
    dayBars: List<PayFlowDayBar>,
    modeBreakdown: List<PayFlowModeTotal>,
    isExportingMonthlyPdf: Boolean,
    onExportMonthlyPdf: () -> Unit,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    rose: Color,
    slate: Color
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val accent = MaterialTheme.colorScheme.primary
    val maxDayValue = remember(dayBars) {
        dayBars.maxOfOrNull { maxOf(it.gotAmount, it.gaveAmount) }?.coerceAtLeast(1.0) ?: 1.0
    }
    val hasAny7dData = remember(dayBars) {
        dayBars.any { it.gotAmount > 0.0 || it.gaveAmount > 0.0 || it.paidAmount > 0.0 }
    }
    val activeModes = remember(modeBreakdown) {
        modeBreakdown.filter { it.totalVolume > 0.0 }.ifEmpty { modeBreakdown.take(5) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 22.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                elevateSpecular = false
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
                    .testTag("payflow_insights_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Cashflow Insights",
                            fontSize = 14.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "7-Day flow & ${selectedPeriod.label} modes",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = onExportMonthlyPdf,
                    shape = RoundedCornerShape(percent = 50),
                    color = rose.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f),
                    border = BorderStroke(0.75.dp, rose.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("payflow_monthly_pdf_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isExportingMonthlyPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.5.dp,
                                color = rose
                            )
                        } else {
                            ThemedIcon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = "Export Monthly PDF",
                                tint = rose,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "Monthly PDF",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = rose,
                            maxLines = 1
                        )
                    }
                }
                ThemedIcon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse insights" else "Expand insights",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(emerald))
                            Text("GOT (In)", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = emerald)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(rose))
                            Text("GAVE (Out)", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = rose)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        if (!hasAny7dData) {
                            Text("No 7d activity", fontSize = 10.5.sp, color = slate)
                        }
                    }

                    // Pure Compose Canvas 7-day rounded dual bar chart
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                        ) {
                            val n = dayBars.size.coerceAtLeast(1)
                            val groupW = size.width / n
                            val barW = (groupW * 0.28f).coerceIn(6.dp.toPx(), 14.dp.toPx())
                            val gap = 3.dp.toPx()
                            val baselineY = size.height - 2.dp.toPx()
                            val usableH = size.height - 8.dp.toPx()

                            // Soft horizontal baseline
                            drawLine(
                                color = slate.copy(alpha = 0.24f),
                                start = Offset(0f, baselineY),
                                end = Offset(size.width, baselineY),
                                strokeWidth = 1.dp.toPx()
                            )

                            dayBars.forEachIndexed { idx, day ->
                                val centerX = groupW * idx + groupW / 2f
                                val gotH = if (day.gotAmount > 0.0) {
                                    ((day.gotAmount / maxDayValue).toFloat() * usableH).coerceAtLeast(5.dp.toPx())
                                } else 3.dp.toPx()
                                val gaveH = if (day.gaveAmount > 0.0) {
                                    ((day.gaveAmount / maxDayValue).toFloat() * usableH).coerceAtLeast(5.dp.toPx())
                                } else 3.dp.toPx()

                                // GOT bar (emerald, left of pair)
                                drawRoundRect(
                                    color = if (day.gotAmount > 0.0) emerald else emerald.copy(alpha = 0.16f),
                                    topLeft = Offset(centerX - barW - gap / 2f, baselineY - gotH),
                                    size = Size(barW, gotH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                                // GAVE bar (rose, right of pair)
                                drawRoundRect(
                                    color = if (day.gaveAmount > 0.0) rose else rose.copy(alpha = 0.16f),
                                    topLeft = Offset(centerX + gap / 2f, baselineY - gaveH),
                                    size = Size(barW, gaveH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            dayBars.forEach { day ->
                                Text(
                                    text = day.dayLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (day.dayLabel == "Today") FontWeight.Bold else FontWeight.Medium,
                                    color = if (day.dayLabel == "Today") MaterialTheme.colorScheme.onSurface else slate,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Payment Mode Breakdown Pills
                    val modePillShape = remember { RoundedCornerShape(14.dp) }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(
                            items = activeModes,
                            key = { "mode_${it.mode}" },
                            contentType = { "mode_pill" }
                        ) { item ->
                            Surface(
                                shape = modePillShape,
                                color = if (isAmoled) Color(0xFF1A1B21) else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.55f else 0.78f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = item.mode,
                                        fontSize = 10.5.sp,
                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = AppFormatter.formatMoneyWhole(item.totalVolume),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (item.totalVolume > 0.0) MaterialTheme.colorScheme.onSurface else slate,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PayFlowPartyCard(
    summary: PayFlowPartySummary,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    rose: Color,
    amber: Color,
    blueSlate: Color,
    slate: Color,
    onClick: () -> Unit,
    onQuickGot: () -> Unit,
    onWhatsAppRemind: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val catStyle = remember(summary.party.category, isDarkOrAmoled) {
        payFlowCategoryStyle(summary.party.category, isDarkOrAmoled)
    }
    val statusColor = when {
        summary.netBalance > 0.01 -> amber
        summary.netBalance < -0.01 -> rose
        else -> emerald
    }
    val initial = summary.party.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val lastLine = if (summary.transactionCount > 0) {
        val rel = formatRelativePayFlowDate(summary.lastTransactionAt)
        val rsn = summary.lastReason.ifBlank { "Entry" }
        if (rel.isNotBlank()) "$rsn · $rel" else rsn
    } else {
        "No entries yet"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .payFlowWalletCardSurface(
                backdrop = backdrop,
                cornerRadius = 20.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                elevateSpecular = false
            )
            .waterDropRipple(shape = RoundedCornerShape(20.dp))
            .iosPressable(onClick = onClick)
            .testTag("payflow_party_card_${summary.party.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = if (summary.netBalance > 0.01) 6.dp else 14.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Circular category-tinted gradient monogram avatar with micro category icon badge
                val avatarBrush = remember(catStyle.primaryColor, catStyle.secondaryColor, isDarkOrAmoled) {
                    Brush.linearGradient(
                        colors = listOf(
                            catStyle.primaryColor.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.22f),
                            catStyle.secondaryColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                        )
                    )
                }
                Box(modifier = Modifier.size(46.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(avatarBrush)
                            .border(1.dp, catStyle.primaryColor.copy(alpha = 0.38f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = catStyle.primaryColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (isAmoled) Color.Black else MaterialTheme.colorScheme.surface)
                            .padding(1.5.dp)
                            .clip(CircleShape)
                            .background(catStyle.primaryColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = catStyle.icon,
                            contentDescription = null,
                            tint = catStyle.primaryColor,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = summary.party.name,
                            fontSize = 15.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = appSmallShape(),
                            color = catStyle.primaryColor.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f)
                        ) {
                            Text(
                                text = summary.party.category,
                                fontSize = 9.5.sp,
                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                color = catStyle.primaryColor,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = lastLine,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.totalPaidOut > 0.01) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.09f)
                        ) {
                            Text(
                                text = "Paid Out: ${AppFormatter.formatMoneyWhole(summary.totalPaidOut)}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = blueSlate,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = when {
                            summary.netBalance > 0.01 -> AppFormatter.formatMoneyWhole(summary.netBalance)
                            summary.netBalance < -0.01 -> AppFormatter.formatMoneyWhole(abs(summary.netBalance))
                            else -> "₹0"
                        },
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                    Text(
                        text = when {
                            summary.netBalance > 0.01 -> "To Receive"
                            summary.netBalance < -0.01 -> "Overpaid"
                            else -> "Settled ✓"
                        },
                        fontSize = 10.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = statusColor,
                        maxLines = 1
                    )
                }

                // Subtle 1-tap WhatsApp reminder on pending receivables (48dp touch target)
                if (summary.netBalance > 0.01) {
                    IconButton(
                        onClick = onWhatsAppRemind,
                        modifier = Modifier.testTag("payflow_party_remind_${summary.party.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = "Send WhatsApp reminder to ${summary.party.name}",
                                tint = emerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Compact 1-tap "+₹ Got" emerald quick-recovery pill on cards with pending To Receive
            if (summary.netBalance > 0.01) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onQuickGot,
                        shape = RoundedCornerShape(percent = 50),
                        color = emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.12f),
                        border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("payflow_party_quick_got_${summary.party.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "+₹ Got",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = emerald,
                                maxLines = 1
                            )
                            Text(
                                text = "· Quick Recover",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = emerald.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolvePickedContact(context: Context, contactUri: Uri): Pair<String, String>? {
    return try {
        var displayName = ""
        var contactId: String? = null
        context.contentResolver.query(
            contactUri,
            arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                if (idIdx >= 0) contactId = cursor.getString(idIdx)
                if (nameIdx >= 0) displayName = cursor.getString(nameIdx).orEmpty()
            }
        }
        var phone = ""
        if (!contactId.isNullOrBlank()) {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                arrayOf(contactId),
                null
            )?.use { pCursor ->
                if (pCursor.moveToFirst()) {
                    val numIdx = pCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    if (numIdx >= 0) phone = pCursor.getString(numIdx).orEmpty()
                }
            }
        }
        if (phone.isBlank()) {
            context.contentResolver.query(contactUri, null, null, null, null)?.use { fb ->
                if (fb.moveToFirst()) {
                    val numIdx = fb.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val nameIdx = fb.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    if (numIdx >= 0) phone = fb.getString(numIdx).orEmpty()
                    if (displayName.isBlank() && nameIdx >= 0) displayName = fb.getString(nameIdx).orEmpty()
                }
            }
        }
        displayName.trim() to phone.replace(Regex("[^0-9+]"), "")
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddEditPayFlowPartyDialog(
    existingParty: PayFlowParty?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, address: String, category: String, notes: String) -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val accentColor = MaterialTheme.colorScheme.primary
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()

    var name by remember(existingParty?.id) { mutableStateOf(existingParty?.name.orEmpty()) }
    var phone by remember(existingParty?.id) { mutableStateOf(existingParty?.phone.orEmpty()) }
    var address by remember(existingParty?.id) { mutableStateOf(existingParty?.address.orEmpty()) }
    var category by remember(existingParty?.id) { mutableStateOf(existingParty?.category ?: "Customer") }
    var notes by remember(existingParty?.id) { mutableStateOf(existingParty?.notes.orEmpty()) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val result = resolvePickedContact(context, uri)
            if (result != null) {
                if (result.first.isNotBlank()) name = result.first
                if (result.second.isNotBlank()) phone = result.second
                Toast.makeText(context, "Contact details filled", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not read contact details", Toast.LENGTH_SHORT).show()
            }
        }
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingParty == null) "Add Person to PayFlow" else "Edit Person",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            contactPickerLauncher.launch(null)
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, "No contacts app available", Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) {
                            Toast.makeText(context, "Unable to open contacts picker", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = appInputShape(),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_pick_contact_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.ContactPhone,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pick from Phone Contacts",
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name *") },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_party_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' } },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_party_phone_input")
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Village / Address") },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_party_address_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PAYFLOW_CATEGORIES.forEach { cat ->
                            val isSelected = category.equals(cat, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = if (isSelected) {
                                    accentColor.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.65f)
                                },
                                border = BorderStroke(
                                    if (isSelected) 1.2.dp else 0.75.dp,
                                    if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        category = cat
                                    }
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    maxLines = 3,
                    shape = appInputShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_party_notes_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, address, category, notes) },
                enabled = name.trim().isNotEmpty(),
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("payflow_party_save_button")
            ) {
                Text(if (existingParty == null) "Save Person" else "Update", fontWeight = FontWeight.Bold)
            }
        }
    )
}
