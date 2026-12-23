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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PAYFLOW_CATEGORIES
import com.example.data.PayFlowParty
import com.example.data.PayFlowPartySummary
import com.example.ui.PayFlowViewModel
import com.example.ui.components.AppFormatter
import com.example.ui.components.BrandedPullToRefreshBox
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.ThemedIcon
import com.example.ui.components.TopHeaderScrollScrim
import com.example.ui.components.glassEdge
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isGlassSupported
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.recordsCardSurface
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.example.ui.components.shareTextPlain
import com.example.ui.animation.RollingCurrencyText
import com.example.ui.animation.scrollScaleReveal
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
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
    HIGHEST_RECEIVABLE("Highest Receivable"),
    HIGHEST_PAYABLE("Highest Payable"),
    NAME_AZ("Name A–Z");

    fun next(): PayFlowSortOrder = entries[(ordinal + 1) % entries.size]
}

@Composable
internal fun payFlowEmerald(isDarkOrAmoled: Boolean): Color =
    if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)

@Composable
internal fun payFlowRose(isDarkOrAmoled: Boolean): Color =
    if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFDC2626)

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
                            color = if (isAmoled) Color(0xFF141416)
                            else if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh
                            else Color.White,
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
    SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))

@Composable
fun PayFlowScreen(
    viewModel: PayFlowViewModel,
    onBack: () -> Unit,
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
    val haptics = rememberHaptics()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val summaries by viewModel.partySummaries.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val totalToReceive by viewModel.totalToReceive.collectAsState()
    val totalToPay by viewModel.totalToPay.collectAsState()
    val totalGaveAll by viewModel.totalGaveAll.collectAsState()
    val totalGotAll by viewModel.totalGotAll.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    var selectedPartyId by rememberSaveable { mutableStateOf<String?>(null) }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf(PayFlowStatusFilter.ALL) }
    var categoryFilter by rememberSaveable { mutableStateOf("All") }
    var sortOrder by rememberSaveable { mutableStateOf(PayFlowSortOrder.RECENT) }
    var showAddPartyDialog by remember { mutableStateOf(false) }

    val selectedSummary = remember(summaries, selectedPartyId) {
        selectedPartyId?.let { id -> summaries.firstOrNull { it.party.id == id } }
    }

    BackHandler(enabled = selectedSummary == null) {
        if (searchExpanded) {
            searchExpanded = false
            searchQuery = ""
        } else {
            onBack()
        }
    }

    AnimatedContent(
        targetState = selectedSummary != null,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(260)) { -it / 6 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(180)))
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
                onPartyDeleted = { selectedPartyId = null }
            )
        } else {
            val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
            val accentColor = MaterialTheme.colorScheme.primary
            val emerald = payFlowEmerald(isDarkOrAmoled)
            val rose = payFlowRose(isDarkOrAmoled)
            val slate = payFlowSlate(isDarkOrAmoled)

            val txReasonsByParty = remember(allTransactions) {
                allTransactions.groupBy { it.partyId }
                    .mapValues { (_, list) -> list.joinToString(" ") { it.reason }.lowercase(Locale.ROOT) }
            }

            val statusCounts = remember(summaries) {
                var receiveCount = 0
                var payCount = 0
                var settledCount = 0
                summaries.forEach { s ->
                    when {
                        s.netBalance > 0.01 -> receiveCount++
                        s.netBalance < -0.01 -> payCount++
                        else -> settledCount++
                    }
                }
                Triple(receiveCount, payCount, settledCount)
            }

            val filteredSummaries = remember(summaries, searchQuery, statusFilter, categoryFilter, sortOrder, txReasonsByParty) {
                val q = searchQuery.trim().lowercase(Locale.ROOT)
                val base = summaries.filter { s ->
                    val statusMatch = when (statusFilter) {
                        PayFlowStatusFilter.ALL -> true
                        PayFlowStatusFilter.TO_RECEIVE -> s.netBalance > 0.01
                        PayFlowStatusFilter.TO_PAY -> s.netBalance < -0.01
                        PayFlowStatusFilter.SETTLED -> abs(s.netBalance) <= 0.01
                    }
                    val categoryMatch = categoryFilter == "All" ||
                        s.party.category.equals(categoryFilter, ignoreCase = true)
                    val queryMatch = if (q.isEmpty()) true else {
                        s.party.name.lowercase(Locale.ROOT).contains(q) ||
                            s.party.phone.lowercase(Locale.ROOT).contains(q) ||
                            s.party.address.lowercase(Locale.ROOT).contains(q) ||
                            s.party.notes.lowercase(Locale.ROOT).contains(q) ||
                            txReasonsByParty[s.party.id].orEmpty().contains(q)
                    }
                    statusMatch && categoryMatch && queryMatch
                }
                when (sortOrder) {
                    PayFlowSortOrder.RECENT -> base.sortedByDescending { it.lastTransactionAt }
                    PayFlowSortOrder.HIGHEST_RECEIVABLE -> base.sortedByDescending { it.netBalance }
                    PayFlowSortOrder.HIGHEST_PAYABLE -> base.sortedBy { it.netBalance }
                    PayFlowSortOrder.NAME_AZ -> base.sortedBy { it.party.name.lowercase(Locale.ROOT) }
                }
            }

            val paintBackdrop: ContentDrawScope.() -> Unit = remember(canvasBg) {
                {
                    drawRect(canvasBg)
                    drawContent()
                }
            }
            val headerHazeState = remember { HazeState() }
            val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
            val ambientBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
            val listState = rememberLazyListState()
            val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)

            val netOverall = totalToReceive - totalToPay
            val shareSummaryText = {
                val text = buildString {
                    appendLine("PayFlow Ledger Summary")
                    appendLine("━━━━━━━━━━━━━━━━━━━━")
                    appendLine("People: ${summaries.size}")
                    appendLine("You'll Get (To Receive): ${AppFormatter.formatMoneyWhole(totalToReceive)}")
                    appendLine("You'll Give (To Pay): ${AppFormatter.formatMoneyWhole(totalToPay)}")
                    val netLabel = when {
                        netOverall > 0.01 -> "Net You'll Get: ${AppFormatter.formatMoneyWhole(netOverall)}"
                        netOverall < -0.01 -> "Net You'll Give: ${AppFormatter.formatMoneyWhole(abs(netOverall))}"
                        else -> "Net Balance: All Settled"
                    }
                    appendLine(netLabel)
                    appendLine("Total Gave: ${AppFormatter.formatMoneyWhole(totalGaveAll)}")
                    appendLine("Total Got: ${AppFormatter.formatMoneyWhole(totalGotAll)}")
                    if (summaries.isNotEmpty()) {
                        appendLine()
                        appendLine("Balances:")
                        summaries.take(30).forEachIndexed { idx, s ->
                            val status = when {
                                s.netBalance > 0.01 -> "You'll Get ${AppFormatter.formatMoneyWhole(s.netBalance)}"
                                s.netBalance < -0.01 -> "You'll Give ${AppFormatter.formatMoneyWhole(abs(s.netBalance))}"
                                else -> "Settled"
                            }
                            appendLine("${idx + 1}. ${s.party.name} (${s.party.category}) · $status")
                        }
                    }
                }.trim()
                shareTextPlain(context, "PayFlow Ledger Summary", text)
            }

            val searchFocusRequester = remember { FocusRequester() }
            LaunchedEffect(searchExpanded) {
                if (searchExpanded) {
                    try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(canvasBg)
                    .testTag("payflow_home_screen")
            ) {
                // Dedicated solid matte sibling for non-cyclic card backdrop sampling
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(ambientBackdrop)
                        .background(canvasBg)
                )

                // Scrollable content captured for floating header blur/glass
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = headerHazeState)
                        .layerBackdrop(headerBackdrop)
                ) {
                    BrandedPullToRefreshBox(
                        isRefreshing = isSyncing,
                        onRefresh = { viewModel.refreshFromCloud() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp)
                                .align(Alignment.TopCenter),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = rememberIosLargeTitleContentTopPadding(),
                                bottom = navBarBottom + 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // iOS 27 Collapsing Large Title
                            item(key = "payflow_large_title") {
                                IosLargeTitleBlock(
                                    title = "PayFlow",
                                    subtitle = "Credit & Debit Ledger",
                                    isCollapsed = isLargeTitleCollapsed,
                                    titleTestTag = "payflow_large_title"
                                )
                            }

                            // 1. Hero Net Balance Card
                            item(key = "payflow_hero_card") {
                                PayFlowHeroBalanceCard(
                                    netBalance = netOverall,
                                    totalToReceive = totalToReceive,
                                    totalToPay = totalToPay,
                                    totalGaveAll = totalGaveAll,
                                    totalGotAll = totalGotAll,
                                    backdrop = ambientBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    emerald = emerald,
                                    rose = rose
                                )
                            }

                            // 2. Status Filter Pills + Sort Cycle Pill
                            item(key = "payflow_filter_strip") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        item(key = "sort_pill") {
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = accentColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f),
                                                border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.42f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .clickable {
                                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                        sortOrder = sortOrder.next()
                                                    }
                                                    .testTag("payflow_sort_pill")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Rounded.SwapVert,
                                                        contentDescription = "Cycle sort order",
                                                        tint = accentColor,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = sortOrder.label,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = accentColor,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        val statusItems = listOf(
                                            Triple(PayFlowStatusFilter.ALL, "All (${summaries.size})", accentColor),
                                            Triple(PayFlowStatusFilter.TO_RECEIVE, "To Receive (${statusCounts.first})", emerald),
                                            Triple(PayFlowStatusFilter.TO_PAY, "To Pay (${statusCounts.second})", rose),
                                            Triple(PayFlowStatusFilter.SETTLED, "Settled (${statusCounts.third})", slate)
                                        )
                                        items(statusItems, key = { it.first.name }) { (filter, label, color) ->
                                            val isSelected = statusFilter == filter
                                            val bg by animateColorAsState(
                                                targetValue = when {
                                                    isSelected -> color
                                                    isAmoled -> Color(0xFF1A1A1E)
                                                    isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                                                    else -> Color.White
                                                },
                                                animationSpec = tween(140),
                                                label = "pf_status_bg"
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = bg,
                                                border = BorderStroke(
                                                    0.75.dp,
                                                    if (isSelected) color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .clickable {
                                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                        statusFilter = filter
                                                    }
                                                    .testTag("payflow_status_${filter.name.lowercase(Locale.ROOT)}")
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Category filter chips
                                    val categoryOptions = listOf("All") + PAYFLOW_CATEGORIES
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        items(categoryOptions, key = { "cat_$it" }) { cat ->
                                            val isSelected = categoryFilter == cat
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = if (isSelected) {
                                                    accentColor.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.65f)
                                                },
                                                border = BorderStroke(
                                                    if (isSelected) 1.dp else 0.75.dp,
                                                    if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .clickable {
                                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                        categoryFilter = cat
                                                    }
                                                    .testTag("payflow_category_${cat.lowercase(Locale.ROOT)}")
                                            ) {
                                                Text(
                                                    text = cat,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Party Ledger List or Empty State
                            if (filteredSummaries.isEmpty()) {
                                item(key = "payflow_empty_state") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .recordsCardSurface(
                                                backdrop = ambientBackdrop,
                                                shape = appCardShape(),
                                                isDark = isDark,
                                                isAmoled = isAmoled
                                            )
                                            .padding(horizontal = 24.dp, vertical = 36.dp),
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
                                                    .background(accentColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.AccountBalanceWallet,
                                                    contentDescription = null,
                                                    tint = accentColor,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Text(
                                                text = if (summaries.isEmpty()) "No ledger entries yet" else "No matching people",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (summaries.isEmpty()) {
                                                    "Tap + Add Person to track credit given, payments received, and instant balances."
                                                } else {
                                                    "Try clearing your search or switching status and category filters."
                                                },
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(filteredSummaries, key = { it.party.id }) { summary ->
                                    PayFlowPartyCard(
                                        summary = summary,
                                        backdrop = ambientBackdrop,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        emerald = emerald,
                                        rose = rose,
                                        slate = slate,
                                        onClick = {
                                            haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                                            selectedPartyId = summary.party.id
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // iOS 27 Compact Floating Top Bar (or expanded search pill when searching)
                if (searchExpanded) {
                    TopHeaderScrollScrim(
                        isScrolling = isLargeTitleCollapsed,
                        scrollOffset = 0f,
                        hazeState = headerHazeState,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .align(Alignment.TopCenter)
                            .payFlowFloatingHeaderSurface(
                                backdrop = headerBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    searchExpanded = false
                                    searchQuery = ""
                                },
                                modifier = Modifier.testTag("payflow_back_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search name, phone, village, reason...",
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
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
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
                        modifier = Modifier.align(Alignment.TopCenter),
                        trailingContent = {
                            IconButton(
                                onClick = { searchExpanded = true },
                                modifier = Modifier.testTag("payflow_search_toggle")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search ledger",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            IconButton(
                                onClick = shareSummaryText,
                                modifier = Modifier.testTag("payflow_share_summary_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share ledger summary",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )
                }

                // Floating + Add Person FAB
                ExtendedFloatingActionButton(
                    onClick = {
                        haptics.play(Haptic.Tick)
                        showAddPartyDialog = true
                    },
                    icon = {
                        ThemedIcon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = "Add Person",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    containerColor = accentColor,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 18.dp, bottom = 18.dp)
                        .testTag("payflow_add_person_fab")
                )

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
            }
        }
    }
}

@Composable
private fun PayFlowHeroBalanceCard(
    netBalance: Double,
    totalToReceive: Double,
    totalToPay: Double,
    totalGaveAll: Double,
    totalGotAll: Double,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    rose: Color
) {
    val isDarkOrAmoled = isDark || isAmoled
    val isSettled = abs(netBalance) <= 0.01
    val heroAccent = when {
        netBalance > 0.01 -> emerald
        netBalance < -0.01 -> rose
        else -> MaterialTheme.colorScheme.primary
    }
    val ratioTarget = if (totalToReceive + totalToPay > 0.0) {
        (totalToReceive / (totalToReceive + totalToPay)).toFloat().coerceIn(0f, 1f)
    } else 0.5f
    val animatedRatio by animateFloatAsState(
        targetValue = ratioTarget,
        animationSpec = tween(420),
        label = "payflow_ratio"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = appCardShape(),
                isDark = isDark,
                isAmoled = isAmoled
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "NET BALANCE",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSettled) {
                        Text(
                            text = "All Settled ✓",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = if (netBalance > 0.01) "You'll Get " else "You'll Give ",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = heroAccent,
                            maxLines = 1
                        )
                        RollingCurrencyText(
                            formattedAmount = AppFormatter.formatMoneyWhole(abs(netBalance)),
                            numericValue = abs(netBalance),
                            style = TextStyle(fontSize = 24.sp, fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = heroAccent
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = appMediumShape(),
                    color = emerald.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                    border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "You'll Get",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = emerald
                        )
                        RollingCurrencyText(
                            formattedAmount = AppFormatter.formatMoneyWhole(totalToReceive),
                            numericValue = totalToReceive,
                            style = TextStyle(fontSize = 16.sp, fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald
                        )
                    }
                }

                Surface(
                    shape = appMediumShape(),
                    color = rose.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                    border = BorderStroke(0.75.dp, rose.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "You'll Give",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = rose
                        )
                        RollingCurrencyText(
                            formattedAmount = AppFormatter.formatMoneyWhole(totalToPay),
                            numericValue = totalToPay,
                            style = TextStyle(fontSize = 16.sp, fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = rose
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (totalToReceive + totalToPay > 0.0) rose.copy(alpha = 0.75f) else emerald.copy(alpha = 0.25f))
                ) {
                    if (totalToReceive + totalToPay > 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedRatio)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald)
                        )
                    }
                }
                Text(
                    text = "Total Gave ${AppFormatter.formatMoneyWhole(totalGaveAll)} · Total Got ${AppFormatter.formatMoneyWhole(totalGotAll)}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
    slate: Color,
    onClick: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val statusColor = when {
        summary.netBalance > 0.01 -> emerald
        summary.netBalance < -0.01 -> rose
        else -> slate
    }
    val initial = summary.party.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val subLocation = listOf(summary.party.phone, summary.party.address)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    val lastLine = if (summary.transactionCount > 0) {
        "${formatPayFlowShortDate(summary.lastTransactionAt)} · ${summary.lastReason}"
    } else {
        "No entries yet"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scrollScaleReveal(key = summary.party.id)
            .recordsCardSurface(
                backdrop = backdrop,
                shape = appCardShape(),
                isDark = isDark,
                isAmoled = isAmoled
            )
            .clip(appCardShape())
            .clickable(onClick = onClick)
            .drawBehind {
                val barWidthPx = 3.5.dp.toPx()
                val insetPx = 12.dp.toPx()
                drawRoundRect(
                    color = statusColor,
                    topLeft = Offset(0f, insetPx),
                    size = Size(barWidthPx, (size.height - insetPx * 2f).coerceAtLeast(8f)),
                    cornerRadius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)
                )
            }
            .testTag("payflow_party_card_${summary.party.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 14.dp, top = 13.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                statusColor.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.18f),
                                statusColor.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f)
                            )
                        )
                    )
                    .border(1.dp, statusColor.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = statusColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = summary.party.name,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = appSmallShape(),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.6f else 0.85f)
                    ) {
                        Text(
                            text = summary.party.category,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (subLocation.isNotBlank()) {
                    Text(
                        text = subLocation,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = lastLine,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = AppFormatter.formatMoneyWhole(abs(summary.netBalance)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = statusColor,
                    maxLines = 1
                )
                Text(
                    text = when {
                        summary.netBalance > 0.01 -> "You'll Get"
                        summary.netBalance < -0.01 -> "You'll Give"
                        else -> "Settled"
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    maxLines = 1
                )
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
