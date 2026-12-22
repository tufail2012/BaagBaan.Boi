package com.example.ui.components.payflow

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PAYFLOW_REASON_CHIPS
import com.example.data.PayFlowPartySummary
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTransactionWithRunningBalance
import com.example.data.PayFlowTxType
import com.example.ui.PayFlowViewModel
import com.example.ui.components.AppFormatter
import com.example.ui.components.MorphAlertDialog
import com.example.ui.components.PaymentModeInputSection
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.recordsCardSurface
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.example.ui.components.shareTextPlain
import com.example.ui.animation.OrchardConfettiBurst
import com.example.ui.animation.RollingCurrencyText
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appSmallShape
import com.example.util.WhatsAppHelper
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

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
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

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

    val entriesFlow = remember(summary.party.id) {
        viewModel.transactionsWithRunningBalance(summary.party.id)
    }
    val entries by entriesFlow.collectAsState(initial = emptyList())

    var showEditPartyDialog by remember { mutableStateOf(false) }
    var showDeletePartyConfirm by remember { mutableStateOf(false) }
    var txDialogState by remember { mutableStateOf<PayFlowTxDialogState?>(null) }
    var txToDelete by remember { mutableStateOf<PayFlowTransaction?>(null) }
    var settleBurstCount by remember { mutableIntStateOf(0) }

    val canvasBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val emerald = payFlowEmerald(isDarkOrAmoled)
    val rose = payFlowRose(isDarkOrAmoled)
    val slate = payFlowSlate(isDarkOrAmoled)
    val accentColor = MaterialTheme.colorScheme.primary

    val paintBackdrop: ContentDrawScope.() -> Unit = remember(canvasBg) {
        {
            drawRect(canvasBg)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val ambientBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    val balanceText = when {
        summary.netBalance > 0.01 -> "You'll Get ${AppFormatter.formatMoneyWhole(summary.netBalance)}"
        summary.netBalance < -0.01 -> "You'll Give ${AppFormatter.formatMoneyWhole(abs(summary.netBalance))}"
        else -> "Settled ✓"
    }
    val balanceColor = when {
        summary.netBalance > 0.01 -> emerald
        summary.netBalance < -0.01 -> rose
        else -> emerald
    }

    val buildStatementText: (Boolean) -> String = { includeAll ->
        val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val selectedEntries = if (includeAll) entries else entries.take(5)
        buildString {
            appendLine("PayFlow Statement — ${summary.party.name}")
            appendLine("Category: ${summary.party.category}")
            if (summary.party.phone.isNotBlank()) appendLine("Phone: ${summary.party.phone}")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("Net Balance: $balanceText")
            appendLine("You Gave: ${AppFormatter.formatMoneyWhole(summary.totalGave)}")
            appendLine("You Got: ${AppFormatter.formatMoneyWhole(summary.totalGot)}")
            appendLine("Total Entries: ${summary.transactionCount}")
            if (selectedEntries.isNotEmpty()) {
                appendLine()
                appendLine(if (includeAll) "Full Passbook:" else "Recent Entries:")
                selectedEntries.forEach { item ->
                    val tx = item.transaction
                    val sign = if (tx.type == PayFlowTxType.GOT) "Got" else "Gave"
                    val reason = tx.reason.ifBlank { if (tx.type == PayFlowTxType.GOT) "Payment received" else "Amount given" }
                    appendLine("• ${dateFmt.format(Date(tx.dateMillis))} | $sign ${AppFormatter.formatMoneyWhole(tx.amount)} (${tx.paymentMode}) — $reason")
                }
            }
        }.trim()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBg)
            .testTag("payflow_party_detail_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(ambientBackdrop)
                .background(canvasBg)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = rememberScrollUnderHeaderTopPadding() + 10.dp,
                    bottom = navBarBottom + 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Person Balance Hero Card
                item(key = "party_hero_card") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .recordsCardSurface(
                                backdrop = ambientBackdrop,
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
                                    text = "PERSON BALANCE",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (abs(summary.netBalance) <= 0.01) {
                                        Text(
                                            text = "Settled ✓",
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = balanceColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Text(
                                            text = if (summary.netBalance > 0.01) "You'll Get " else "You'll Give ",
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = balanceColor,
                                            maxLines = 1
                                        )
                                        RollingCurrencyText(
                                            formattedAmount = AppFormatter.formatMoneyWhole(abs(summary.netBalance)),
                                            numericValue = abs(summary.netBalance),
                                            style = androidx.compose.ui.text.TextStyle(
                                                fontSize = 23.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = balanceColor
                                        )
                                    }
                                }
                                if (summary.party.address.isNotBlank() || summary.party.phone.isNotBlank()) {
                                    Text(
                                        text = listOf(summary.party.phone, summary.party.address)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // 3-column summary strip
                            Surface(
                                shape = appSmallShape(),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.50f else 0.72f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text("You Gave", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        RollingCurrencyText(
                                            formattedAmount = AppFormatter.formatMoneyWhole(summary.totalGave),
                                            numericValue = summary.totalGave,
                                            style = androidx.compose.ui.text.TextStyle(
                                                fontSize = 14.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = rose
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("You Got", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        RollingCurrencyText(
                                            formattedAmount = AppFormatter.formatMoneyWhole(summary.totalGot),
                                            numericValue = summary.totalGot,
                                            style = androidx.compose.ui.text.TextStyle(
                                                fontSize = 14.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = emerald
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Entries", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "${summary.transactionCount}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Quick Action Row: WhatsApp, Share Statement, Settle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        WhatsAppHelper.openWhatsAppChat(
                                            context = context,
                                            rawPhone = summary.party.phone,
                                            messageText = buildStatementText(false)
                                        )
                                    },
                                    shape = RoundedCornerShape(percent = 50),
                                    border = BorderStroke(1.dp, emerald.copy(alpha = 0.55f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("payflow_whatsapp_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Chat,
                                        contentDescription = null,
                                        tint = emerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "WhatsApp",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = emerald,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        shareTextPlain(
                                            context = context,
                                            title = "${summary.party.name} Statement",
                                            text = buildStatementText(true)
                                        )
                                    },
                                    shape = RoundedCornerShape(percent = 50),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.50f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("payflow_statement_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Statement",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        maxLines = 1
                                    )
                                }

                                if (abs(summary.netBalance) > 0.01) {
                                    val settleType = if (summary.netBalance > 0.0) PayFlowTxType.GOT else PayFlowTxType.GAVE
                                    val settleColor = if (settleType == PayFlowTxType.GOT) emerald else rose
                                    Button(
                                        onClick = {
                                            haptics.play(Haptic.Tick)
                                            txDialogState = PayFlowTxDialogState(
                                                existing = null,
                                                initialType = settleType,
                                                initialAmount = abs(summary.netBalance),
                                                initialReason = "Full Settlement"
                                            )
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = settleColor,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("payflow_settle_button")
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Settle",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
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

                // 2. Passbook Header Label
                item(key = "passbook_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PASSBOOK TIMELINE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tap entry to edit",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                        )
                    }
                }

                // 3. Running-balance entries
                if (entries.isEmpty()) {
                    item(key = "passbook_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .recordsCardSurface(
                                    backdrop = ambientBackdrop,
                                    shape = appCardShape(),
                                    isDark = isDark,
                                    isAmoled = isAmoled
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
                                    text = "No transactions recorded yet",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Use YOU GAVE ₹ or YOU GOT ₹ below to add the first entry.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(entries, key = { it.transaction.id }) { item ->
                        PayFlowTransactionEntryCard(
                            item = item,
                            backdrop = ambientBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            emerald = emerald,
                            rose = rose,
                            slate = slate,
                            onClick = {
                                haptics.play(Haptic.Tick)
                                txDialogState = PayFlowTxDialogState(
                                    existing = item.transaction,
                                    initialType = item.transaction.type
                                )
                            }
                        )
                    }
                }
            }
        }

        // Floating Pill Header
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
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("payflow_detail_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.party.name,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summary.party.category,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                if (summary.party.phone.isNotBlank()) {
                    IconButton(
                        onClick = {
                            try {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${summary.party.phone}"))
                                context.startActivity(dialIntent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("payflow_detail_call_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call person",
                            tint = emerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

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
        }

        // Sticky Dual Bottom Action Bar (YOU GAVE ₹ / YOU GOT ₹)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(canvasBg.copy(alpha = 0.94f))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        haptics.play(Haptic.Tick)
                        txDialogState = PayFlowTxDialogState(
                            existing = null,
                            initialType = PayFlowTxType.GAVE
                        )
                    },
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("payflow_you_gave_button")
                ) {
                    Text(
                        text = "YOU GAVE ₹",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )
                }

                Button(
                    onClick = {
                        haptics.play(Haptic.Tick)
                        txDialogState = PayFlowTxDialogState(
                            existing = null,
                            initialType = PayFlowTxType.GOT
                        )
                    },
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF059669),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("payflow_you_got_button")
                ) {
                    Text(
                        text = "YOU GOT ₹",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )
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

        txDialogState?.let { state ->
            AddEditPayFlowTransactionDialog(
                state = state,
                currentNetBalance = summary.netBalance,
                isDark = isDark,
                isAmoled = isAmoled,
                onDismiss = { txDialogState = null },
                onRequestDelete = state.existing?.let { existingTx ->
                    {
                        txDialogState = null
                        txToDelete = existingTx
                    }
                },
                onSave = { type, amount, reason, paymentMode, dateMillis ->
                    val projectedNet = if (state.existing == null) {
                        if (type == PayFlowTxType.GOT) summary.netBalance - amount else summary.netBalance + amount
                    } else {
                        summary.netBalance
                    }
                    val settledNow = (state.existing == null && abs(summary.netBalance) > 0.01 && abs(projectedNet) <= 0.01) ||
                        (state.initialReason.equals("Full Settlement", ignoreCase = true) && abs(projectedNet) <= 0.01)
                    viewModel.saveTransaction(
                        existingId = state.existing?.id,
                        partyId = summary.party.id,
                        type = type,
                        amount = amount,
                        reason = reason,
                        paymentMode = paymentMode,
                        dateMillis = dateMillis
                    )
                    if (settledNow) {
                        settleBurstCount++
                    }
                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                    val verb = if (type == PayFlowTxType.GOT) "Got" else "Gave"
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
                    val verb = if (tx.type == PayFlowTxType.GOT) "You Got" else "You Gave"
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
        // Non-blocking Orchard Confetti Burst when Settle Balance succeeds
        OrchardConfettiBurst(
            triggerKey = settleBurstCount,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun PayFlowTransactionEntryCard(
    item: PayFlowTransactionWithRunningBalance,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    emerald: Color,
    rose: Color,
    slate: Color,
    onClick: () -> Unit
) {
    val tx = item.transaction
    val isGot = tx.type == PayFlowTxType.GOT
    val entryColor = if (isGot) emerald else rose
    val isDarkOrAmoled = isDark || isAmoled
    val dateTimeStr = remember(tx.dateMillis) {
        SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.getDefault()).format(Date(tx.dateMillis))
    }
    val balText = when {
        item.runningBalance > 0.01 -> "Bal: ${AppFormatter.formatMoneyWhole(item.runningBalance)} (Get)"
        item.runningBalance < -0.01 -> "Bal: ${AppFormatter.formatMoneyWhole(abs(item.runningBalance))} (Give)"
        else -> "Bal: Settled"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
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
                    color = entryColor,
                    topLeft = Offset(0f, insetPx),
                    size = Size(barWidthPx, (size.height - insetPx * 2f).coerceAtLeast(8f)),
                    cornerRadius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)
                )
            }
            .testTag("payflow_tx_card_${tx.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tx.reason.ifBlank { if (isGot) "Payment received" else "Amount given" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateTimeStr,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = entryColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f),
                        border = BorderStroke(0.5.dp, entryColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = tx.paymentMode.ifBlank { "Cash" },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = entryColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = balText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = slate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isGot) "You Got" else "You Gave",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = entryColor
                )
                Text(
                    text = AppFormatter.formatMoneyWhole(tx.amount),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = entryColor,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditPayFlowTransactionDialog(
    state: PayFlowTxDialogState,
    currentNetBalance: Double,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    onRequestDelete: (() -> Unit)?,
    onSave: (type: String, amount: Double, reason: String, paymentMode: String, dateMillis: Long) -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val emerald = payFlowEmerald(isDarkOrAmoled)
    val rose = payFlowRose(isDarkOrAmoled)

    var txType by remember(state) { mutableStateOf(state.existing?.type ?: state.initialType) }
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
    var paymentMode by remember(state) { mutableStateOf(state.existing?.paymentMode ?: "Cash") }
    var dateMillis by remember(state) { mutableLongStateOf(state.existing?.dateMillis ?: System.currentTimeMillis()) }

    val activeColor = if (txType == PayFlowTxType.GOT) emerald else rose
    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0

    val quickAmounts = remember(currentNetBalance) {
        buildList {
            add("₹500" to 500.0)
            add("₹1,000" to 1_000.0)
            add("₹5,000" to 5_000.0)
            add("₹10,000" to 10_000.0)
            if (abs(currentNetBalance) > 0.01) {
                add("Exact Due ${AppFormatter.formatMoneyWhole(abs(currentNetBalance))}" to abs(currentNetBalance))
            }
        }
    }

    val dateDisplay = remember(dateMillis) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dateMillis))
    }

    val openDatePicker = {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        DatePickerDialog(
            context,
            { _, y, m, d ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = dateMillis
                    set(Calendar.YEAR, y)
                    set(Calendar.MONTH, m)
                    set(Calendar.DAY_OF_MONTH, d)
                }
                dateMillis = updated.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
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
                // Type toggle pill: You Gave vs You Got
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val gaveSelected = txType == PayFlowTxType.GAVE
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = if (gaveSelected) rose else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.7f),
                        border = BorderStroke(1.dp, if (gaveSelected) rose else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                txType = PayFlowTxType.GAVE
                            }
                            .testTag("payflow_tx_type_gave")
                    ) {
                        Text(
                            text = "You Gave (₹)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (gaveSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }

                    val gotSelected = txType == PayFlowTxType.GOT
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = if (gotSelected) emerald else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.7f),
                        border = BorderStroke(1.dp, if (gotSelected) emerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                txType = PayFlowTxType.GOT
                            }
                            .testTag("payflow_tx_type_got")
                    ) {
                        Text(
                            text = "You Got (₹)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (gotSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }

                // Amount Input + quick chips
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

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAmounts.forEach { (label, amt) ->
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = activeColor.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f),
                            border = BorderStroke(0.75.dp, activeColor.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    amountInput = if (amt % 1.0 == 0.0) amt.toLong().toString()
                                    else String.format(Locale.US, "%.2f", amt)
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

                // Shared Payment Mode input + 1-tap shortcut chips
                PaymentModeInputSection(
                    paymentModeInput = paymentMode,
                    onPaymentModeChange = { paymentMode = it },
                    accentColor = activeColor,
                    isDark = isDarkOrAmoled,
                    fieldTestTag = "payflow_tx_mode_input"
                )

                // Date Selector: Today / Yesterday / Pick Date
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
                            "Pick Date" to openDatePicker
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
                    val finalMode = paymentMode.trim().ifBlank { "Cash" }
                    onSave(txType, parsedAmount, reason, finalMode, dateMillis)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (txType == PayFlowTxType.GOT) Color(0xFF059669) else Color(0xFFDC2626),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("payflow_tx_save_button")
            ) {
                Text(if (state.existing == null) "Save Entry" else "Update Entry", fontWeight = FontWeight.Bold)
            }
        }
    )
}
