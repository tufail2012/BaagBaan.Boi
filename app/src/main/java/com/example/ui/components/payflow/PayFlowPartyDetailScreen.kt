package com.example.ui.components.payflow

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessInfoRepository
import com.example.data.PAYFLOW_REASON_CHIPS
import com.example.data.PayFlowPartySummary
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTransactionWithRunningBalance
import com.example.data.PayFlowTxType
import com.example.ui.PayFlowViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.OrchardConfettiBurst
import com.example.ui.animation.RollingCurrencyText
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.iosPressable
import com.example.ui.animation.iosSwipeBack
import com.example.ui.components.AppFormatter
import com.example.ui.components.BottomEdgeProgressiveScrim
import com.example.ui.components.IosCompactFloatingTopBar
import com.example.ui.components.IosLargeTitleBlock
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.PaymentModeInputSection
import com.example.ui.components.ThemedIcon
import com.example.ui.components.glassEdge
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isGlassSupported
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.rememberIosLargeTitleContentTopPadding
import com.example.ui.components.rememberIsLargeTitleCollapsed
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.util.WhatsAppHelper
import com.example.util.rememberScrollHapticFeedback
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private enum class DetailTxTypeFilter(val label: String) {
    ALL("All Entries"),
    GAVE("Lent"),
    GOT("Received"),
    PAID("Payments (Non-Returnable)")
}

private data class PayFlowTxDialogState(
    val existing: PayFlowTransaction? = null,
    val initialType: String = PayFlowTxType.GAVE,
    val initialAmount: Double? = null,
    val initialReason: String = ""
)

@Composable
fun PayFlowPartyDetailScreen(
    summary: PayFlowPartySummary,
    viewModel: PayFlowViewModel,
    onBack: () -> Unit,
    onPartyDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    initialMode: PayFlowLedgerMode = PayFlowLedgerMode.RECEIVABLES,
    customPaletteColor: Color? = null
) {
    BackHandler(onBack = onBack)
    val isPaymentsThreadMode = initialMode == PayFlowLedgerMode.PAYMENTS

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

    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    val entriesFlow = remember(summary.party.id) {
        viewModel.transactionsWithRunningBalance(summary.party.id)
    }
    val entries by entriesFlow.collectAsState(initial = emptyList())

    var showEditPartyDialog by remember { mutableStateOf(false) }
    var showDeletePartyConfirm by remember { mutableStateOf(false) }
    var txDialogState by remember { mutableStateOf<PayFlowTxDialogState?>(null) }
    var showMarkReceivedSheet by remember { mutableStateOf(false) }
    var showRecordPaymentSheet by remember { mutableStateOf(false) }
    var editingPaidTx by remember { mutableStateOf<PayFlowTransaction?>(null) }
    var prefillPaidTx by remember { mutableStateOf<PayFlowTransaction?>(null) }
    var txToDelete by remember { mutableStateOf<PayFlowTransaction?>(null) }
    var settleBurstCount by remember { mutableIntStateOf(0) }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    var typeFilter by rememberSaveable { mutableStateOf(DetailTxTypeFilter.ALL) }
    var modeFilter by rememberSaveable { mutableStateOf("All Modes") }
    var paymentCategoryFilter by rememberSaveable { mutableStateOf("All") }

    val firstName = remember(summary.party.name) {
        summary.party.name.trim().split(Regex("\\s+")).firstOrNull().orEmpty().ifBlank { "Payee" }
    }

    // Strictly separate Receivables (GAVE/GOT) metrics from non-returnable Payments (PAID)
    val paidEntries = remember(entries) {
        entries.filter { it.transaction.type.equals(PayFlowTxType.PAID, ignoreCase = true) }
    }
    val latestPaidTx = remember(paidEntries) {
        paidEntries.maxByOrNull { if (it.transaction.dateMillis > 0L) it.transaction.dateMillis else it.transaction.createdAt }?.transaction
    }
    val totalPaidThread = remember(paidEntries) {
        paidEntries.sumOf { it.transaction.amount }
    }
    val filteredPaidEntries = remember(paidEntries, paymentCategoryFilter) {
        paidEntries.filter { paymentMatchesCategoryFilter(it.transaction.reason, paymentCategoryFilter) }
    }
    val groupedPaidEntries = remember(filteredPaidEntries) {
        val map = LinkedHashMap<String, MutableList<PayFlowTransactionWithRunningBalance>>()
        filteredPaidEntries.forEach { item ->
            val header = formatTimelineGroupHeader(item.transaction.dateMillis)
            map.getOrPut(header) { mutableListOf() }.add(item)
        }
        map.entries.toList()
    }

    val udhaarTotals = remember(entries) {
        var gave = 0.0
        var got = 0.0
        var udhaarCount = 0
        var paidCount = 0
        entries.forEach { item ->
            when (item.transaction.type.uppercase(Locale.ROOT)) {
                PayFlowTxType.GOT -> {
                    got += item.transaction.amount
                    udhaarCount++
                }
                PayFlowTxType.PAID -> paidCount++
                else -> {
                    gave += item.transaction.amount
                    udhaarCount++
                }
            }
        }
        listOf(gave, got, udhaarCount.toDouble(), paidCount.toDouble())
    }
    val liveUdhaarGave = udhaarTotals[0]
    val liveUdhaarGot = udhaarTotals[1]
    val liveUdhaarCount = udhaarTotals[2].toInt()
    val livePaidCount = udhaarTotals[3].toInt()
    val liveUdhaarNet = liveUdhaarGave - liveUdhaarGot

    val availableModes = remember(entries) {
        val extras = entries.map { it.transaction.paymentMode.trim().ifBlank { "Cash" } }
            .distinct()
            .filter { m -> PAYFLOW_KNOWN_MODES.none { it.equals(m, ignoreCase = true) } }
        listOf("All Modes") + PAYFLOW_KNOWN_MODES + extras
    }

    val filteredEntries = remember(entries, typeFilter, modeFilter) {
        entries.filter { item ->
            val tx = item.transaction
            val typeOk = when (typeFilter) {
                DetailTxTypeFilter.ALL -> !tx.type.equals(PayFlowTxType.PAID, ignoreCase = true)
                DetailTxTypeFilter.PAID -> tx.type.equals(PayFlowTxType.PAID, ignoreCase = true)
                DetailTxTypeFilter.GAVE -> tx.type.equals(PayFlowTxType.GAVE, ignoreCase = true)
                DetailTxTypeFilter.GOT -> tx.type.equals(PayFlowTxType.GOT, ignoreCase = true)
            }
            val modeOk = modeFilter == "All Modes" ||
                tx.paymentMode.trim().ifBlank { "Cash" }.equals(modeFilter, ignoreCase = true)
            typeOk && modeOk
        }
    }

    // Group entries by clean iOS date/month header preserving newest-first order
    val groupedEntries = remember(filteredEntries) {
        val map = LinkedHashMap<String, MutableList<PayFlowTransactionWithRunningBalance>>()
        filteredEntries.forEach { item ->
            val header = formatTimelineGroupHeader(item.transaction.dateMillis)
            map.getOrPut(header) { mutableListOf() }.add(item)
        }
        map.entries.toList()
    }

    val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val emerald = payFlowEmerald(isDarkOrAmoled)
    val rose = payFlowRose(isDarkOrAmoled)
    val amber = payFlowAmber(isDarkOrAmoled)
    val slate = payFlowSlate(isDarkOrAmoled)
    val accentColor = if (MaterialLookPreference.enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        customPaletteColor ?: MaterialTheme.colorScheme.primary
    }
    val blueSlate = accentColor
    val themeBgBrush = remember(accentColor, isDark, isAmoled) {
        getAppDimBackgroundBrush(accentColor, isDark = isDark, isAmoled = isAmoled)
    }
    val catStyle = remember(summary.party.category, isDarkOrAmoled) {
        payFlowCategoryStyle(summary.party.category, isDarkOrAmoled)
    }

    val balanceColor = when {
        liveUdhaarNet > 0.01 -> rose
        liveUdhaarNet < -0.01 -> amber
        else -> emerald
    }
    val statusPillText = when {
        liveUdhaarNet > 0.01 -> "To Receive: ${AppFormatter.formatMoneyWhole(liveUdhaarNet)}"
        liveUdhaarNet < -0.01 -> "Overpaid: ${AppFormatter.formatMoneyWhole(abs(liveUdhaarNet))}"
        else -> "Settled ✓"
    }

    val totalVol = liveUdhaarGave + liveUdhaarGot
    val splitRatioTarget = if (totalVol > 0.0) {
        (liveUdhaarGot / totalVol).toFloat().coerceIn(0.04f, 0.96f)
    } else 0.5f
    val animatedSplitRatio by animateFloatAsState(
        targetValue = splitRatioTarget,
        animationSpec = tween(420),
        label = "party_detail_split_ratio"
    )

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
    val listState = rememberLazyListState()
    listState.rememberScrollHapticFeedback()
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)

    val openCall: () -> Unit = {
        if (summary.party.phone.isBlank()) {
            Toast.makeText(context, "No phone number saved for ${summary.party.name}", Toast.LENGTH_SHORT).show()
        } else {
            try {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${summary.party.phone}")))
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val openReminder: () -> Unit = {
        val biz = businessInfo.businessName.ifBlank { "BaagBaan Boi" }
        val msg = when {
            liveUdhaarNet > 0.01 ->
                "Asalamualaikum ${summary.party.name}, polite payment reminder from $biz. Your remaining To Receive balance is ${AppFormatter.formatMoneyWhole(liveUdhaarNet)}. Thank you!"
            liveUdhaarNet < -0.01 ->
                "Asalamualaikum ${summary.party.name}, update from $biz. Your account shows an extra credit of ${AppFormatter.formatMoneyWhole(abs(liveUdhaarNet))}."
            else ->
                "Asalamualaikum ${summary.party.name}, greetings from $biz! Your PayFlow receivables account is currently settled (₹0)."
        }
        WhatsAppHelper.openWhatsAppChat(
            context = context,
            rawPhone = summary.party.phone,
            messageText = msg
        )
    }

    val exportLedgerPdf: () -> Unit = {
        if (!isGeneratingPdf) {
            isGeneratingPdf = true
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            scope.launch {
                try {
                    if (isPaymentsThreadMode) {
                        exportPayFlowPaymentsThreadPdf(
                            context = context,
                            businessInfo = businessInfo,
                            party = summary.party,
                            transactions = filteredPaidEntries.map { it.transaction },
                            filterLabel = paymentCategoryFilter
                        )
                    } else {
                        buildPayFlowPartyLedgerPdf(
                            context = context,
                            businessInfo = businessInfo,
                            summary = summary,
                            entries = entries
                        )
                    }
                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                } finally {
                    isGeneratingPdf = false
                }
            }
        }
    }

    val openSettleDialog: () -> Unit = {
        if (abs(liveUdhaarNet) <= 0.01) {
            Toast.makeText(context, "Receivables account is already settled ✓", Toast.LENGTH_SHORT).show()
        } else if (liveUdhaarNet > 0.01) {
            haptics.play(Haptic.Tick)
            showMarkReceivedSheet = true
        } else {
            haptics.play(Haptic.Tick)
            txDialogState = PayFlowTxDialogState(
                existing = null,
                initialType = PayFlowTxType.GAVE,
                initialAmount = abs(liveUdhaarNet),
                initialReason = "Settlement"
            )
        }
    }

    val detailWallpaperActive = com.example.ui.components.isWallpaperActiveFor(
        screen = com.example.ui.theme.WallpaperScreen.PAYFLOW,
        isDark = isDark,
        isAmoled = isAmoled
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (detailWallpaperActive) Modifier.background(Color.Transparent)
                else Modifier.background(themeBgBrush)
            )
            .iosSwipeBack(enabled = true, onBack = onBack)
            .testTag("payflow_party_detail_screen")
    ) {
        // Composite capture: Layer A (closed background-only) + Layer B (scrolling content)
        // so floating Top Bar (Back/Edit/Delete), Bottom Scrim & Dock refract live wallpaper + cards.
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
                if (detailWallpaperActive) {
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
            DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                        .iosElasticOverscroll(allowTopPull = false),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding().coerceAtLeast(0.dp),
                        bottom = (navBarBottom + if (isPaymentsThreadMode && latestPaidTx != null) 158.dp else 112.dp).coerceAtLeast(0.dp)
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "large_title") {
                        IosLargeTitleBlock(
                            title = summary.party.name,
                            subtitle = if (isPaymentsThreadMode) {
                                "Total Paid Out: ${AppFormatter.formatMoneyWhole(totalPaidThread)} • ${paidEntries.size} ${if (paidEntries.size == 1) "payment" else "payments"}"
                            } else {
                                summary.party.category
                            },
                            isCollapsed = isLargeTitleCollapsed
                        )
                    }

                    if (isPaymentsThreadMode) {
                        // ==================== PAYMENTS CHAT / THREAD MODE ====================
                        item(key = "payments_thread_hero") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .payFlowWalletCardSurface(
                                        backdrop = ambientBackdrop,
                                        cornerRadius = 26.dp,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        tintAccent = blueSlate.copy(alpha = 0.72f)
                                    )
                                    .testTag("payments_thread_hero_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        val headerAvatarBrush = remember(blueSlate, isDarkOrAmoled) {
                                            Brush.linearGradient(
                                                listOf(
                                                    blueSlate.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.22f),
                                                    blueSlate.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.09f)
                                                )
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(CircleShape)
                                                .background(headerAvatarBrush)
                                                .border(1.dp, blueSlate.copy(alpha = 0.40f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = summary.party.name.trim().take(1).uppercase().ifEmpty { "P" },
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = blueSlate
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = summary.party.name,
                                                fontSize = 16.5.sp,
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val meta = listOf(summary.party.phone, summary.party.address)
                                                .filter { it.isNotBlank() }.joinToString(" · ")
                                            Text(
                                                text = meta.ifBlank { "Payments Thread • Non-Returnable" },
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "TOTAL PAID OUT",
                                            fontSize = 10.5.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            letterSpacing = 0.9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        RollingCurrencyText(
                                            formattedAmount = if (totalPaidThread <= 0.01) "₹0" else AppFormatter.formatMoneyWhole(totalPaidThread),
                                            numericValue = totalPaidThread.coerceAtLeast(0.0),
                                            style = TextStyle(
                                                fontSize = 31.sp,
                                                fontFeatureSettings = "tnum",
                                                letterSpacing = (-0.5).sp
                                            ),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(percent = 50),
                                            color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                                            border = BorderStroke(0.75.dp, blueSlate.copy(alpha = 0.36f))
                                        ) {
                                            Text(
                                                text = "${paidEntries.size} ${if (paidEntries.size == 1) "payment" else "payments"} • Non-Returnable",
                                                fontSize = 11.sp,
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                color = blueSlate,
                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = exportLedgerPdf,
                                            enabled = !isGeneratingPdf && filteredPaidEntries.isNotEmpty(),
                                            shape = RoundedCornerShape(percent = 50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f),
                                                contentColor = blueSlate
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("payments_thread_export_pdf_button")
                                        ) {
                                            if (isGeneratingPdf) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = blueSlate
                                                )
                                            } else {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.PictureAsPdf,
                                                    contentDescription = null,
                                                    tint = blueSlate,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isGeneratingPdf) "Exporting…" else "Export Payments PDF",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }

                                        if (summary.party.phone.isNotBlank()) {
                                            IconButton(
                                                onClick = openCall,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(accentColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f))
                                                    .border(0.75.dp, accentColor.copy(alpha = 0.35f), CircleShape)
                                                    .testTag("payments_thread_call_button")
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.Call,
                                                    contentDescription = "Call ${summary.party.name}",
                                                    tint = accentColor,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "payments_thread_categories") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(
                                    items = PAYMENTS_FILTER_CATEGORIES,
                                    key = { "pay_thread_cat_$it" },
                                    contentType = { "pay_thread_cat_chip" }
                                ) { cat ->
                                    val isSelected = paymentCategoryFilter == cat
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
                                            .iosPressable {
                                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                paymentCategoryFilter = cat
                                            }
                                            .testTag("payments_thread_filter_${cat.lowercase(Locale.ROOT).replace(' ', '_')}"),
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

                        if (groupedPaidEntries.isEmpty()) {
                            item(key = "payments_thread_empty") {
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
                                        .padding(horizontal = 24.dp, vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Payments,
                                            contentDescription = null,
                                            tint = blueSlate,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Text(
                                            text = if (paidEntries.isEmpty()) "No payments recorded yet" else "No payments in $paymentCategoryFilter",
                                            fontSize = 14.5.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Tap + Pay $firstName below to add a payment to this thread.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            groupedPaidEntries.forEach { (header, groupItems) ->
                                item(key = "pay_thread_hdr_$header") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(percent = 50),
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.58f else 0.85f)
                                        ) {
                                            Text(
                                                text = header,
                                                fontSize = 11.sp,
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                items(
                                    items = groupItems,
                                    key = { "pay_bubble_${it.transaction.id}" },
                                    contentType = { "payment_bubble" }
                                ) { item ->
                                    Box(
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = tween(150),
                                            placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                        )
                                    ) {
                                        PaymentThreadBubbleCard(
                                            tx = item.transaction,
                                            backdrop = ambientBackdrop,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            blueSlate = accentColor,
                                            emerald = emerald,
                                            onClick = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                prefillPaidTx = null
                                                editingPaidTx = item.transaction
                                                showRecordPaymentSheet = true
                                            },
                                            onShareProof = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                val proofMsg = buildPayFlowPaymentProofText(
                                                    businessName = businessInfo.businessName,
                                                    partyName = summary.party.name,
                                                    tx = item.transaction
                                                )
                                                WhatsAppHelper.openWhatsAppChat(
                                                    context = context,
                                                    rawPhone = summary.party.phone,
                                                    messageText = proofMsg
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else {

                    // 1. Apple Card-style Party Hero Balance Card + 4-Column iOS Action Bar
                    item(key = "party_hero_card") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .payFlowWalletCardSurface(
                                    backdrop = ambientBackdrop,
                                    cornerRadius = 26.dp,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    tintAccent = if (abs(summary.netBalance) <= 0.01) Color.Transparent else balanceColor
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(15.dp)
                            ) {
                                // Avatar + Identity + Balance header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val detailAvatarBrush = remember(catStyle.primaryColor, catStyle.secondaryColor, isDarkOrAmoled) {
                                        Brush.linearGradient(
                                            listOf(
                                                catStyle.primaryColor.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.22f),
                                                catStyle.secondaryColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                                            )
                                        )
                                    }
                                    Box(modifier = Modifier.size(52.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(CircleShape)
                                                .background(detailAvatarBrush)
                                                .border(1.dp, catStyle.primaryColor.copy(alpha = 0.40f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = summary.party.name.trim().take(1).uppercase().ifEmpty { "P" },
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = catStyle.primaryColor
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(19.dp)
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
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = appSmallShape(),
                                                color = catStyle.primaryColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                                            ) {
                                                Text(
                                                    text = summary.party.category,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    color = catStyle.primaryColor,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = "${summary.transactionCount} entries",
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        val contactLine = listOf(summary.party.phone, summary.party.address)
                                            .filter { it.isNotBlank() }.joinToString(" · ")
                                        if (contactLine.isNotBlank()) {
                                            Text(
                                                text = contactLine,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // 1. Receivables-Only Hero Card (PAID transactions NEVER shown in balance)
                                Text(
                                    text = "$liveUdhaarCount receivable ${if (liveUdhaarCount == 1) "entry" else "entries"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = if (liveUdhaarNet > 0.01) "TOTAL TO RECEIVE" else "RECEIVABLES STATUS",
                                        fontSize = 10.5.sp,
                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                        letterSpacing = 0.9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    RollingCurrencyText(
                                        formattedAmount = if (abs(liveUdhaarNet) <= 0.01) "₹0" else AppFormatter.formatMoneyWhole(abs(liveUdhaarNet)),
                                        numericValue = abs(liveUdhaarNet),
                                        style = TextStyle(
                                            fontSize = 30.sp,
                                            fontFeatureSettings = "tnum",
                                            letterSpacing = (-0.5).sp
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = balanceColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                                        border = BorderStroke(0.75.dp, balanceColor.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = statusPillText,
                                            fontSize = 11.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            color = balanceColor,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.5.dp)
                                        )
                                    }
                                }

                                // Total Lent vs Recovered split bar
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(
                                                if (totalVol > 0.0) amber.copy(alpha = if (isDarkOrAmoled) 0.72f else 0.80f)
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)
                                            )
                                    ) {
                                        if (totalVol > 0.0) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(animatedSplitRatio)
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .background(emerald)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Recovered: ${AppFormatter.formatMoneyWhole(liveUdhaarGot)}",
                                            fontSize = 11.5.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            color = emerald,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                        Text(
                                            text = "Total Lent: ${AppFormatter.formatMoneyWhole(liveUdhaarGave)}",
                                            fontSize = 11.5.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            color = amber,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }

                                // Primary emerald Mark Received button when pending receivable exists
                                if (liveUdhaarNet > 0.01) {
                                    Button(
                                        onClick = {
                                            haptics.play(Haptic.Tick)
                                            showMarkReceivedSheet = true
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF059669),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("payflow_detail_mark_received_button")
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mark Received",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                // Clean 4-column iOS Circular Action Bar: Call | Remind | PDF | Settle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    IosCircularActionButton(
                                        label = "Call",
                                        icon = Icons.Rounded.Call,
                                        tint = accentColor,
                                        isDarkOrAmoled = isDarkOrAmoled,
                                        testTag = "payflow_detail_call_button",
                                        onClick = openCall
                                    )
                                    IosCircularActionButton(
                                        label = "Remind",
                                        icon = Icons.Rounded.Chat,
                                        tint = emerald,
                                        isDarkOrAmoled = isDarkOrAmoled,
                                        testTag = "payflow_whatsapp_button",
                                        onClick = openReminder
                                    )
                                    IosCircularActionButton(
                                        label = if (isGeneratingPdf) "PDF…" else "PDF",
                                        icon = Icons.Rounded.PictureAsPdf,
                                        tint = rose,
                                        isDarkOrAmoled = isDarkOrAmoled,
                                        loading = isGeneratingPdf,
                                        testTag = "payflow_statement_button",
                                        onClick = exportLedgerPdf
                                    )
                                    IosCircularActionButton(
                                        label = "Settle",
                                        icon = Icons.Rounded.CheckCircle,
                                        tint = if (abs(liveUdhaarNet) > 0.01) {
                                            if (liveUdhaarNet > 0.0) emerald else rose
                                        } else slate,
                                        isDarkOrAmoled = isDarkOrAmoled,
                                        testTag = "payflow_settle_button",
                                        onClick = openSettleDialog
                                    )
                                }

                                if (summary.party.notes.isNotBlank()) {
                                    Surface(
                                        shape = appSmallShape(),
                                        color = accentColor.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f)
                                    ) {
                                        Text(
                                            text = summary.party.notes,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Compact Filter Row above Timeline: Type pills + Payment Mode filter chip
                    item(key = "timeline_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TIMELINE (${filteredEntries.size})",
                                    fontSize = 11.sp,
                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Tap entry to edit",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(
                                    items = DetailTxTypeFilter.entries,
                                    key = { it.name },
                                    contentType = { "detail_tx_filter_chip" }
                                ) { filter ->
                                    val isSelected = typeFilter == filter
                                    val color = when (filter) {
                                        DetailTxTypeFilter.ALL -> accentColor
                                        DetailTxTypeFilter.PAID -> blueSlate
                                        DetailTxTypeFilter.GAVE -> amber
                                        DetailTxTypeFilter.GOT -> emerald
                                    }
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
                                            .iosPressable {
                                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                typeFilter = filter
                                            }
                                            .testTag("detail_filter_${filter.name.lowercase(Locale.ROOT)}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (filter == DetailTxTypeFilter.PAID && livePaidCount > 0) {
                                                "${filter.label} ($livePaidCount)"
                                            } else {
                                                filter.label
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = boostTextWeight(
                                                if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontVis
                                            ),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                // Payment Mode cycle filter chip
                                item(key = "mode_filter_chip") {
                                    val isModeActive = modeFilter != "All Modes"
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .payFlowGlassFilterChip(
                                                selected = isModeActive,
                                                selectedColor = accentColor,
                                                backdrop = ambientBackdrop,
                                                isDark = isDark,
                                                isAmoled = isAmoled
                                            )
                                            .iosPressable {
                                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                val idx = availableModes.indexOf(modeFilter).coerceAtLeast(0)
                                                modeFilter = availableModes[(idx + 1) % availableModes.size]
                                            }
                                            .testTag("detail_mode_filter_chip"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.FilterList,
                                                contentDescription = null,
                                                tint = if (isModeActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                keepTint = true,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = modeFilter,
                                                fontSize = 11.5.sp,
                                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                color = if (isModeActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Grouped Transaction Timeline inside smooth iOS grouped cards
                    if (groupedEntries.isEmpty()) {
                        item(key = "passbook_empty") {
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
                                    .padding(horizontal = 24.dp, vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = slate,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = if (entries.isEmpty()) "No transactions yet" else "No matching entries",
                                        fontSize = 14.5.sp,
                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (entries.isEmpty()) {
                                            "Use Add Lending or Mark Received below to record the first entry."
                                        } else {
                                            "Try switching the type or payment mode filter above."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        groupedEntries.forEach { (header, groupItems) ->
                            item(key = "group_header_$header") {
                                Text(
                                    text = header,
                                    fontSize = 12.sp,
                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                                )
                            }
                            item(key = "group_card_$header") {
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
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        groupItems.forEachIndexed { idx, item ->
                                            PayFlowGroupedTransactionRow(
                                                item = item,
                                                isDarkOrAmoled = isDarkOrAmoled,
                                                emerald = emerald,
                                                rose = rose,
                                                slate = slate,
                                                accentColor = accentColor,
                                                onClick = {
                                                    haptics.play(Haptic.Tick)
                                                    if (item.transaction.type.equals(PayFlowTxType.PAID, ignoreCase = true)) {
                                                        editingPaidTx = item.transaction
                                                        showRecordPaymentSheet = true
                                                    } else {
                                                        txDialogState = PayFlowTxDialogState(
                                                            existing = item.transaction,
                                                            initialType = item.transaction.type
                                                        )
                                                    }
                                                }
                                            )
                                            if (idx < groupItems.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 62.dp, end = 14.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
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
            }
        }

        // Bottom Progressive Edge Blur Scrim behind Floating Dual Action Dock
        BottomEdgeProgressiveScrim(
            hazeState = headerHazeState,
            height = 108.dp,
            isDark = isDark,
            isAmoled = isAmoled,
            pageColorOverride = canvasBg,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // iOS 27 lineless floating compact top bar (Back arrow left, Edit & Delete right, ZERO Cross X)
        IosCompactFloatingTopBar(
            title = summary.party.name,
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "payflow_detail_back_button",
            backIconTint = accentColor,
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = { showEditPartyDialog = true },
                    modifier = Modifier.testTag("payflow_detail_edit_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit person",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = { showDeletePartyConfirm = true },
                    modifier = Modifier.testTag("payflow_detail_delete_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete person",
                        tint = rose,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        // Floating Dual Bottom Pill Dock (You Gave ₹ / You Got ₹) with spring press physics
        val dockShape = RoundedCornerShape(percent = 50)
        val useGlassDock = !MaterialLookPreference.enabled &&
            LiquidGlassPreference.enabled &&
            isGlassSupported() &&
            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)
        val gaveInteraction = remember { MutableInteractionSource() }
        val gotInteraction = remember { MutableInteractionSource() }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1-Tap "Repeat Last Payment" Liquid Glass chip right above bottom dock (Tab 0 only)
            if (isPaymentsThreadMode && latestPaidTx != null) {
                val repeatModeLabel = normalizePayFlowDualMode(latestPaidTx.paymentMode)
                Box(
                    modifier = Modifier
                        .payFlowWalletCardSurface(
                            backdrop = headerBackdrop,
                            cornerRadius = 24.dp,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            tintAccent = accentColor,
                            elevateSpecular = false
                        )
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            editingPaidTx = null
                            prefillPaidTx = latestPaidTx
                            showRecordPaymentSheet = true
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("repeat_last_payment_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Repeat last payment",
                            tint = accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Repeat ${AppFormatter.formatMoneyWhole(latestPaidTx.amount)} • $repeatModeLabel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dockShape)
                    .then(
                        when {
                            useGlassDock -> Modifier
                                .liquidGlassNav(
                                    shape = dockShape,
                                    backdrop = headerBackdrop,
                                    area = LiquidGlassArea.NAV_AND_HEADER
                                )
                                .glassEdge(dockShape, LiquidGlassArea.NAV_AND_HEADER)
                            MaterialLookPreference.enabled -> Modifier
                                .material3SoftBlurSurface(
                                    backdrop = headerBackdrop,
                                    shape = dockShape,
                                    blurRadius = 22.dp,
                                    darkAlpha = 0.72f,
                                    lightAlpha = 0.82f
                                )
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), dockShape)
                            else -> Modifier
                                .background(
                                    color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = dockShape
                                )
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f), dockShape)
                        }
                    )
                    .padding(6.dp)
            ) {
                if (isPaymentsThreadMode) {
                    Button(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            editingPaidTx = null
                            prefillPaidTx = null
                            showRecordPaymentSheet = true
                        },
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("payments_thread_add_pay_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            keepTint = true,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pay $firstName",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                editingPaidTx = null
                                prefillPaidTx = null
                                showRecordPaymentSheet = true
                            },
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("payflow_paid_out_button")
                        ) {
                            Text(
                                text = "Pay Out",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                txDialogState = PayFlowTxDialogState(
                                    existing = null,
                                    initialType = PayFlowTxType.GAVE
                                )
                            },
                            interactionSource = gaveInteraction,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD97706),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .iosPressScale(gaveInteraction, scaleDown = 0.96f)
                                .testTag("payflow_you_gave_button")
                        ) {
                            Text(
                                text = "Add Lending",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                showMarkReceivedSheet = true
                            },
                            interactionSource = gotInteraction,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = emerald,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(48.dp)
                                .iosPressScale(gotInteraction, scaleDown = 0.96f)
                                .testTag("payflow_you_got_button")
                        ) {
                            Text(
                                text = "Mark Received",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (showEditPartyDialog) {
            AddEditPayFlowPartyDialog(
                existingParty = summary.party,
                onDismiss = { showEditPartyDialog = false },
                onSave = { name, phone, address, category, notes ->
                    viewModel.saveParty(
                        existingId = summary.party.id,
                        name = name,
                        phone = phone,
                        address = address,
                        category = category,
                        notes = notes
                    )
                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                    Toast.makeText(context, "Updated $name", Toast.LENGTH_SHORT).show()
                    showEditPartyDialog = false
                }
            )
        }

        if (showDeletePartyConfirm) {
            MorphAlertDialog(
                onDismissRequest = { showDeletePartyConfirm = false },
                title = { Text("Delete ${summary.party.name}?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "This permanently removes this person and all ${summary.transactionCount} ledger entries from PayFlow.",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showDeletePartyConfirm = false }) {
                        Text("Cancel")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteParty(summary.party.id)
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            Toast.makeText(context, "Deleted ${summary.party.name}", Toast.LENGTH_SHORT).show()
                            showDeletePartyConfirm = false
                            onPartyDeleted()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier.testTag("payflow_confirm_delete_party")
                    ) {
                        Text("Delete", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showMarkReceivedSheet) {
            MarkReceivedBottomSheet(
                partyName = summary.party.name,
                remainingBalance = liveUdhaarNet,
                isDark = isDark,
                isAmoled = isAmoled,
                onDismiss = { showMarkReceivedSheet = false },
                onConfirm = { amount, dateMillis, paymentMode, note ->
                    val settledNow = liveUdhaarNet > 0.01 && (liveUdhaarNet - amount) <= 0.01
                    viewModel.saveTransaction(
                        partyId = summary.party.id,
                        type = PayFlowTxType.GOT,
                        amount = amount,
                        reason = note,
                        paymentMode = paymentMode,
                        dateMillis = dateMillis
                    )
                    if (settledNow) settleBurstCount++
                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                    Toast.makeText(
                        context,
                        if (settledNow) "Receivables settled ✓" else "Received ${AppFormatter.formatMoneyWhole(amount)} via $paymentMode",
                        Toast.LENGTH_SHORT
                    ).show()
                    showMarkReceivedSheet = false
                }
            )
        }

        if (showRecordPaymentSheet) {
            RecordPaymentBottomSheet(
                parties = listOf(summary.party),
                existingTransaction = editingPaidTx,
                prefillTransaction = prefillPaidTx,
                lockedParty = summary.party,
                isDark = isDark,
                isAmoled = isAmoled,
                onDismiss = {
                    showRecordPaymentSheet = false
                    editingPaidTx = null
                    prefillPaidTx = null
                },
                onDelete = { tx ->
                    showRecordPaymentSheet = false
                    editingPaidTx = null
                    prefillPaidTx = null
                    txToDelete = tx
                },
                onSave = { existingId, _, _, _, amount, reason, paymentMode, dateMillis ->
                    viewModel.saveTransaction(
                        existingId = existingId,
                        partyId = summary.party.id,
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
                            "Paid Out ${AppFormatter.formatMoneyWhole(amount)} (Non-Returnable)"
                        } else {
                            "Updated payment"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    showRecordPaymentSheet = false
                    editingPaidTx = null
                    prefillPaidTx = null
                }
            )
        }

        txDialogState?.let { state ->
            AddEditPayFlowTransactionDialog(
                state = state,
                currentNetBalance = liveUdhaarNet,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor,
                onDismiss = { txDialogState = null },
                onRequestDelete = state.existing?.let { existingTx ->
                    {
                        txDialogState = null
                        txToDelete = existingTx
                    }
                },
                onSave = { type, amount, reason, paymentMode, dateMillis ->
                    val upperType = type.uppercase(Locale.ROOT)
                    val projectedNet = if (state.existing == null) {
                        when (upperType) {
                            PayFlowTxType.GOT -> liveUdhaarNet - amount
                            PayFlowTxType.PAID -> liveUdhaarNet
                            else -> liveUdhaarNet + amount
                        }
                    } else {
                        liveUdhaarNet
                    }
                    val settledNow = upperType != PayFlowTxType.PAID && (
                        (state.existing == null && abs(liveUdhaarNet) > 0.01 && abs(projectedNet) <= 0.01) ||
                            (state.initialReason.equals("Settlement", ignoreCase = true) && abs(projectedNet) <= 0.01)
                        )
                    viewModel.saveTransaction(
                        existingId = state.existing?.id,
                        partyId = summary.party.id,
                        type = upperType,
                        amount = amount,
                        reason = reason,
                        paymentMode = paymentMode,
                        dateMillis = dateMillis
                    )
                    if (settledNow) settleBurstCount++
                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                    val verb = payFlowTxTypeShortVerb(upperType)
                    Toast.makeText(
                        context,
                        if (settledNow) "Balance settled!" else "$verb ${AppFormatter.formatMoneyWhole(amount)} via $paymentMode",
                        Toast.LENGTH_SHORT
                    ).show()
                    txDialogState = null
                }
            )
        }

        txToDelete?.let { tx ->
            MorphAlertDialog(
                onDismissRequest = { txToDelete = null },
                title = { Text("Delete entry?", fontWeight = FontWeight.Bold) },
                text = {
                    val verb = payFlowTxTypeLabel(tx.type)
                    Text(
                        "Remove $verb ${AppFormatter.formatMoneyWhole(tx.amount)} (${tx.paymentMode}) from ${summary.party.name}'s passbook?",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                dismissButton = {
                    TextButton(onClick = { txToDelete = null }) {
                        Text("Cancel")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteTransaction(tx.id)
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            Toast.makeText(context, "Entry deleted", Toast.LENGTH_SHORT).show()
                            txToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier.testTag("payflow_confirm_delete_tx")
                    ) {
                        Text("Delete", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        OrchardConfettiBurst(
            triggerKey = settleBurstCount,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun IosCircularActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    isDarkOrAmoled: Boolean,
    testTag: String,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    val fontVis = LocalFontVisibilityLevel.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .iosPressable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f))
                .border(0.75.dp, tint.copy(alpha = 0.30f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = tint
                )
            } else {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun PayFlowGroupedTransactionRow(
    item: PayFlowTransactionWithRunningBalance,
    isDarkOrAmoled: Boolean,
    emerald: Color,
    rose: Color,
    slate: Color,
    accentColor: Color = payFlowBlueSlate(isDarkOrAmoled),
    onClick: () -> Unit
) {
    val fontVis = LocalFontVisibilityLevel.current
    val amber = payFlowAmber(isDarkOrAmoled)
    val blueSlate = accentColor
    val tx = item.transaction
    val upperType = tx.type.uppercase(Locale.ROOT)
    val isGot = upperType == PayFlowTxType.GOT
    val isPaid = upperType == PayFlowTxType.PAID
    val entryColor = when {
        isGot -> emerald
        isPaid -> blueSlate
        else -> amber
    }
    val typeIcon = when {
        isGot -> Icons.Rounded.ArrowDownward
        isPaid -> Icons.Rounded.Payments
        else -> Icons.Rounded.ArrowUpward
    }
    val typeLabel = payFlowTxTypeLabel(upperType)
    val timeStr = remember(tx.dateMillis) {
        PAYFLOW_DD_MMM_TIME_FMT.get()!!.format(Date(tx.dateMillis))
    }
    val balText = if (isPaid) {
        "Non-returnable"
    } else {
        when {
            item.runningBalance > 0.01 -> "To Receive: ${AppFormatter.formatMoneyWhole(item.runningBalance)}"
            item.runningBalance < -0.01 -> "Overpaid: ${AppFormatter.formatMoneyWhole(abs(item.runningBalance))}"
            else -> "Settled"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("payflow_tx_card_${tx.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Directional / Payment icon badge
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(entryColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = typeIcon,
                contentDescription = typeLabel,
                tint = entryColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = tx.reason.ifBlank { typeLabel },
                fontSize = 14.5.sp,
                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            FlowRow(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = entryColor.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f)
                ) {
                    Text(
                        text = if (isPaid) "Paid Out • Non-Returnable" else typeLabel,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = entryColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = slate.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f)
                ) {
                    Text(
                        text = tx.paymentMode.ifBlank { "Cash" },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
                Text(
                    text = timeStr,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            val prefix = when {
                isGot -> "+"
                isPaid -> ""
                else -> "-"
            }
            Text(
                text = "$prefix${AppFormatter.formatMoneyWhole(tx.amount)}",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = entryColor,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = (if (isPaid) blueSlate else slate).copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f)
            ) {
                Text(
                    text = balText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isPaid) blueSlate else slate,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AddEditPayFlowTransactionDialog(
    state: PayFlowTxDialogState,
    currentNetBalance: Double,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color = payFlowBlueSlate(isDark || isAmoled),
    onDismiss: () -> Unit,
    onRequestDelete: (() -> Unit)?,
    onSave: (type: String, amount: Double, reason: String, paymentMode: String, dateMillis: Long) -> Unit
) {
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val emerald = payFlowEmerald(isDarkOrAmoled)
    val rose = payFlowRose(isDarkOrAmoled)
    val amber = payFlowAmber(isDarkOrAmoled)
    val blueSlate = accentColor
    val accent = accentColor

    var txType by remember(state) { mutableStateOf((state.existing?.type ?: state.initialType).uppercase(Locale.ROOT)) }
    var amountInput by remember(state) {
        val initAmt = state.existing?.amount ?: state.initialAmount
        mutableStateOf(
            if (initAmt != null && initAmt > 0.0) {
                if (initAmt % 1.0 == 0.0) initAmt.toLong().toString()
                else String.format(Locale.US, "%.2f", initAmt)
            } else ""
        )
    }
    var reason by remember(state) { mutableStateOf(state.existing?.reason ?: state.initialReason) }
    val initialModePair = remember(state) {
        splitPayFlowPaymentMode(state.existing?.paymentMode, defaultPreset = "Cash")
    }
    var selectedPresetMode by remember(state) { mutableStateOf(initialModePair.first) }
    var customModeText by remember(state) { mutableStateOf(initialModePair.second) }
    var dateMillis by remember(state) { mutableLongStateOf(state.existing?.dateMillis ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val activeColor = when (txType) {
        PayFlowTxType.GOT -> emerald
        PayFlowTxType.PAID -> blueSlate
        else -> amber
    }
    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0

    val dateDisplay = remember(dateMillis) {
        PAYFLOW_DD_MMM_YYYY_FMT.get()!!.format(Date(dateMillis))
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.existing == null) "Add Entry" else "Edit Entry",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (onRequestDelete != null) {
                    IconButton(
                        onClick = onRequestDelete,
                        modifier = Modifier.testTag("payflow_tx_delete_icon")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete entry",
                            tint = rose,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clear 3-Way Pill Selector: Paid Out | Lent | Received
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val options = listOf(
                        Triple(PayFlowTxType.PAID, "Paid Out", "Non-returnable") to blueSlate,
                        Triple(PayFlowTxType.GAVE, "Lent", "To receive") to amber,
                        Triple(PayFlowTxType.GOT, "Received", "Recovery") to emerald
                    )
                    options.forEach { (meta, chipColor) ->
                        val (key, title, subtitle) = meta
                        val isSelected = txType == key
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) chipColor else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.7f),
                            border = BorderStroke(1.dp, if (isSelected) chipColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    txType = key
                                }
                                .testTag("payflow_tx_type_${key.lowercase(Locale.ROOT)}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitle,
                                    fontSize = 8.5.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Text(
                    text = when (txType) {
                        PayFlowTxType.PAID -> "Non-returnable payment • excluded from Receivables balance."
                        PayFlowTxType.GOT -> "Recovery recorded • reduces pending To Receive balance."
                        else -> "Amount lent • increases pending To Receive balance."
                    },
                    fontSize = 10.5.sp,
                    color = activeColor,
                    fontWeight = FontWeight.Medium
                )

                // Amount Input
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) amountInput = cleaned
                    },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_tx_amount_input")
                )

                // Smart 1-Tap Quick Amount chips (+₹500, +₹1,000, +₹5,000, Half, Full Settle)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("+₹500" to 500.0, "+₹1,000" to 1_000.0, "+₹5,000" to 5_000.0).forEach { (label, delta) ->
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = activeColor.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f),
                            border = BorderStroke(0.75.dp, activeColor.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    val next = (amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0) + delta
                                    amountInput = if (next % 1.0 == 0.0) next.toLong().toString()
                                    else String.format(Locale.US, "%.2f", next)
                                }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = activeColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (abs(currentNetBalance) > 0.01 && txType != PayFlowTxType.PAID) {
                        val dueAbs = abs(currentNetBalance)
                        val halfDue = dueAbs / 2.0
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f),
                            border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    amountInput = if (halfDue % 1.0 == 0.0) halfDue.toLong().toString()
                                    else String.format(Locale.US, "%.2f", halfDue)
                                }
                        ) {
                            Text(
                                text = "Half ${AppFormatter.formatMoneyWhole(halfDue)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = accent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                            border = BorderStroke(0.75.dp, accent.copy(alpha = 0.48f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    amountInput = if (dueAbs % 1.0 == 0.0) dueAbs.toLong().toString()
                                    else String.format(Locale.US, "%.2f", dueAbs)
                                    if (reason.isBlank()) reason = "Settlement"
                                }
                        ) {
                            Text(
                                text = "Full Settle ${AppFormatter.formatMoneyWhole(dueAbs)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Reason / Purpose + quick chips
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason / Purpose") },
                    placeholder = { Text("What was this for?") },
                    singleLine = true,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payflow_tx_reason_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PAYFLOW_REASON_CHIPS.forEach { chip ->
                        val isSelected = reason.trim().equals(chip, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isSelected) {
                                activeColor.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.65f)
                            },
                            border = BorderStroke(
                                if (isSelected) 1.2.dp else 0.75.dp,
                                if (isSelected) activeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    reason = chip
                                }
                        ) {
                            Text(
                                text = chip,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.5.dp)
                            )
                        }
                    }
                }

                // Shared PayFlow Payment Mode preset chips + Custom manual input
                PayFlowPaymentModeSelector(
                    selectedPresetMode = selectedPresetMode,
                    customModeText = customModeText,
                    onSelectPreset = { preset ->
                        selectedPresetMode = preset
                        customModeText = ""
                    },
                    onCustomModeChange = { customModeText = it },
                    accentColor = activeColor,
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTagPrefix = "payflow_tx_mode"
                )

                // Date Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Date: $dateDisplay",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val todayCal = Calendar.getInstance()
                        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                        listOf(
                            "Today" to { dateMillis = todayCal.timeInMillis },
                            "Yesterday" to { dateMillis = yesterdayCal.timeInMillis },
                            "Pick Date" to { showDatePicker = true }
                        ).forEach { (label, action) ->
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.55f else 0.78f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        action()
                                    }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalMode = resolvePayFlowPaymentMode(selectedPresetMode, customModeText)
                    onSave(txType, parsedAmount, reason, finalMode, dateMillis)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (txType) {
                        PayFlowTxType.GOT -> Color(0xFF10B981)
                        PayFlowTxType.PAID -> accentColor
                        else -> Color(0xFFD97706)
                    },
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("payflow_tx_save_button")
            ) {
                Text(if (state.existing == null) "Save Entry" else "Update Entry", fontWeight = FontWeight.Bold)
            }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = utcMillis
                            }
                            val localCal = Calendar.getInstance().apply {
                                timeInMillis = dateMillis
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            dateMillis = localCal.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentThreadBubbleCard(
    tx: PayFlowTransaction,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    blueSlate: Color,
    emerald: Color,
    onClick: () -> Unit,
    onShareProof: () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val (category, note) = remember(tx.reason) { decodeCategoryAndNote(tx.reason) }
    val modeLabel = remember(tx.paymentMode) { normalizePayFlowDualMode(tx.paymentMode) }
    val timeStr = remember(tx.dateMillis, tx.createdAt) {
        val ts = if (tx.dateMillis > 0L) tx.dateMillis else tx.createdAt
        PAYFLOW_DD_MMM_TIME_FMT.get()!!.format(Date(ts))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .payFlowWalletCardSurface(
                    backdrop = backdrop,
                    cornerRadius = 20.dp,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    tintAccent = blueSlate.copy(alpha = 0.20f),
                    elevateSpecular = false
                )
                .iosPressable(onClick = onClick)
                .testTag("payment_thread_bubble_${tx.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(blueSlate.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Payments,
                                contentDescription = "Payment paid out",
                                tint = blueSlate,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = AppFormatter.formatMoneyWhole(tx.amount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = blueSlate,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = timeStr,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        IconButton(
                            onClick = onShareProof,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("payment_proof_whatsapp_${tx.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f)),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = "Share payment proof on WhatsApp",
                                    tint = emerald,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = appSmallShape(),
                        color = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                    ) {
                        Text(
                            text = category,
                            fontSize = 10.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = blueSlate,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.58f else 0.85f)
                    ) {
                        Text(
                            text = modeLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.40f else 0.65f)
                    ) {
                        Text(
                            text = "Paid Out",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                        )
                    }
                }

                if (note.isNotBlank()) {
                    Text(
                        text = note,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

