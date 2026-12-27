package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosSwipeBack
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import com.example.util.MapHelper
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.data.BusinessInfoRepository
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import com.example.ui.components.backdrop.backdrops.layerBackdrop as navGlassLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberNavGlassBackdrop
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.SideEffect
import android.view.ViewGroup
import androidx.compose.foundation.layout.PaddingValues
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlin.math.roundToInt
import kotlinx.coroutines.withContext
import com.example.ui.theme.getSectionAccentColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.CropRecord
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmount
import com.example.data.isPaymentCleared
import com.example.util.ReceiptData
import com.example.util.ReceiptGenerator
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val DETAIL_ISO_LOCAL_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
}
private val DETAIL_DDMMYYYY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
}

data class PaymentInstallment(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val date: String,
    val modeNote: String = "Cash",
    val typeLabel: String = "Payment Addition"
)

fun parsePaymentHistory(json: String, currentPaid: Double, bookingDate: String): List<PaymentInstallment> {
    if (json.isBlank()) {
        if (currentPaid > 0) {
            return listOf(
                PaymentInstallment(
                    id = "init_1",
                    amount = currentPaid,
                    date = bookingDate.ifBlank { DETAIL_ISO_LOCAL_FMT.get()!!.format(Date()) },
                    modeNote = "Cash",
                    typeLabel = "Initial Advance Payment"
                )
            )
        }
        return emptyList()
    }
    return try {
        val array = JSONArray(json)
        val list = mutableListOf<PaymentInstallment>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                PaymentInstallment(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    amount = obj.optDouble("amount", 0.0),
                    date = obj.optString("date", ""),
                    modeNote = obj.optString("modeNote", "Cash"),
                    typeLabel = obj.optString("typeLabel", "Payment Addition")
                )
            )
        }
        list
    } catch (e: Exception) {
        if (currentPaid > 0) {
            listOf(
                PaymentInstallment(
                    id = "init_1",
                    amount = currentPaid,
                    date = bookingDate.ifBlank { "2026-08-03" },
                    modeNote = "Cash",
                    typeLabel = "Initial Advance Payment"
                )
            )
        } else emptyList()
    }
}

fun serializePaymentHistory(list: List<PaymentInstallment>): String {
    val array = JSONArray()
    for (item in list) {
        val obj = JSONObject()
        obj.put("id", item.id)
        obj.put("amount", item.amount)
        obj.put("date", item.date)
        obj.put("modeNote", item.modeNote)
        obj.put("typeLabel", item.typeLabel)
        array.put(obj)
    }
    return array.toString()
}

/**
 * Liquid Glass modifier for Booking Record Detail cards reading from [LocalLiquidGlassConfig].
 */
@Composable
fun Modifier.bookingDetailLiquidGlass(
    backdrop: Backdrop?,
    shape: Shape = appCardShape()
): Modifier {
    val isMaterialLook = com.example.ui.theme.MaterialLookPreference.enabled
    val isLiquidGlass = com.example.ui.theme.LiquidGlassPreference.enabled
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()

    if (isMaterialLook) {
        return this.material3SoftBlurCard(
            backdrop = backdrop,
            shape = shape
        )
    }

    val isRecordsGlassOn = isLiquidGlass &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
        )
    if (isRecordsGlassOn && backdrop != null && isGlassSupported()) {
        val rimBrush = remember(isDark, isAmoled) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark || isAmoled) 0.28f else 0.55f),
                    Color.White.copy(alpha = if (isDark || isAmoled) 0.10f else 0.22f),
                    Color.White.copy(alpha = if (isDark || isAmoled) 0.03f else 0.08f)
                )
            )
        }
        val cornerShape = shape as? CornerBasedShape ?: appCardShape()

        return this
            .liquidGlassNav(
                shape = cornerShape,
                backdrop = backdrop,
                area = com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
            )
            .border(0.75.dp, rimBrush, shape)
    }

    val fallbackBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    return this
        .clip(shape)
        .background(fallbackBg, shape)
        .border(0.75.dp, fallbackBorder, shape)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingRecordDetailDialog(
    record: CropRecord,
    onDismiss: () -> Unit,
    onEdit: (CropRecord) -> Unit,
    onDelete: (CropRecord) -> Unit,
    onUpdateRecord: suspend (CropRecord) -> Unit,
    customPaletteColor: Color? = null,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    backdrop: Backdrop? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSavingInstallment by remember { mutableStateOf(false) }
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    com.example.ui.theme.EnsureLegibleStatusBarIcons(isDark = isDark, isAmoled = isAmoled)
    BackHandler(onBack = onDismiss)
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    var showCancelDatePicker by remember { mutableStateOf(false) }
    var pendingCancelDate by remember { mutableStateOf("") }
    var isCancelling by remember { mutableStateOf(false) }
    var showReceivedConfirm by remember { mutableStateOf(false) }
    var showReceivedDatePicker by remember { mutableStateOf(false) }
    var pendingReceivedDate by remember { mutableStateOf("") }
    var isMarkingReceived by remember { mutableStateOf(false) }
    var receiptPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showWhatsAppConfirm by remember { mutableStateOf(false) }
    var showWhatsAppQuickSheet by remember { mutableStateOf(false) }
    var showQuickPayDialog by remember { mutableStateOf(false) }
    var showSmsConfirm by remember { mutableStateOf(false) }
    var showTrackingWaConfirm by remember { mutableStateOf(false) }
    var showShareReceiptConfirm by remember { mutableStateOf(false) }
    var pendingUnsavedReceipt by remember { mutableStateOf<Pair<android.net.Uri, String>?>(null) }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var installmentToDeleteIndex by remember { mutableStateOf<Int?>(null) }
    var selectedTemplate by remember { mutableStateOf("Booking Confirmation") }
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    val todayStr = remember { DETAIL_DDMMYYYY_FMT.get()!!.format(Date()) }
    val detailHaptics = com.example.ui.haptics.rememberHaptics()

    var installments by remember(record.id, record.paymentHistoryJson, record.amountPaid, record.bookingDate) {
        mutableStateOf(parsePaymentHistory(record.paymentHistoryJson, record.amountPaid, record.bookingDate))
    }

    LaunchedEffect(record.id, record.paymentHistoryJson, record.amountPaid, record.bookingDate) {
        installments = parsePaymentHistory(record.paymentHistoryJson, record.amountPaid, record.bookingDate)
    }

    var newAmountText by remember { mutableStateOf("") }
    var dateTFV by remember { mutableStateOf(TextFieldValue(text = todayStr, selection = TextRange(todayStr.length))) }
    var modeNoteText by remember { mutableStateOf("Cash") }

    val totalRecordValue = remember(
        record.id,
        record.quantity,
        record.varietyLinesJson,
        record.serviceType,
        record.notes,
        record.landAreaAcres
    ) {
        record.calculateTotalAmount()
    }
    val totalPaidSoFar = remember(installments) { installments.sumOf { it.amount } }
    val remainingBalance = maxOf(0.0, totalRecordValue - totalPaidSoFar)
    val visLevel = com.example.ui.theme.LocalFontVisibilityLevel.current
    val sectionAccentColor = customPaletteColor ?: MaterialTheme.colorScheme.primary
    val sectionTitleColor = if (isDarkOrAmoled) {
        sectionAccentColor
    } else {
        androidx.compose.ui.graphics.lerp(sectionAccentColor, Color(0xFF0F172A), if (visLevel == com.example.ui.theme.FontVisibilityLevel.HIGH_CONTRAST) 0.34f else 0.22f)
    }
    val detailLabelColor = when (visLevel) {
        com.example.ui.theme.FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color.White else Color.Black
        com.example.ui.theme.FontVisibilityLevel.CRISP -> if (isDarkOrAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
        com.example.ui.theme.FontVisibilityLevel.NORMAL -> if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    }
    val detailValueColor = when (visLevel) {
        com.example.ui.theme.FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color.White else Color.Black
        else -> if (isDarkOrAmoled) Color.White else Color(0xFF020617)
    }

    val effectiveBackdrop: Backdrop? = null
    val detailHazeState = remember { HazeState() }
    val detailSurfaceColor = MaterialTheme.colorScheme.surface
    val detailPaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(detailSurfaceColor) {
            {
                drawRect(detailSurfaceColor)
                drawContent()
            }
        }
    val detailGlassBackdrop = rememberNavGlassBackdrop(onDraw = detailPaintBackdrop)
    val detailBackdropCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val detailBackdropCoordsProvider = remember { { detailBackdropCoords.value } }
    val detailPopupVendoredBackdrop = rememberPopupBackdrop(
        backdrop = detailGlassBackdrop,
        sourceCoordinatesProvider = detailBackdropCoordsProvider
    )
    val detailKyantBackdrop = remember(detailGlassBackdrop) { detailGlassBackdrop.asKyantBackdrop() }
    val detailPopupKyantBackdrop = rememberPopupBackdrop(
        backdrop = detailKyantBackdrop,
        sourceCoordinatesProvider = detailBackdropCoordsProvider
    )

    val receiptCardBg = if (isDark) Color(0xFF1E293B) else Color.White
    val receiptPaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(receiptCardBg) {
            {
                drawRect(receiptCardBg)
                drawContent()
            }
        }
    val receiptGlassBackdrop = rememberNavGlassBackdrop(onDraw = receiptPaintBackdrop)
    val receiptBackdropCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val receiptBackdropCoordsProvider = remember { { receiptBackdropCoords.value } }
    val receiptPopupVendoredBackdrop = rememberPopupBackdrop(
        backdrop = receiptGlassBackdrop,
        sourceCoordinatesProvider = receiptBackdropCoordsProvider
    )
    val receiptPopupKyantBackdrop = rememberPopupBackdrop(
        backdrop = remember(receiptGlassBackdrop) { receiptGlassBackdrop.asKyantBackdrop() },
        sourceCoordinatesProvider = receiptBackdropCoordsProvider
    )

    val isMaterialLookDialog = com.example.ui.theme.MaterialLookPreference.enabled
    val useRealGlassHeader = !isMaterialLookDialog &&
        com.example.ui.theme.LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
        )
    val sheetColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val detailAmbientPaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(sheetColor) {
            {
                drawRect(sheetColor)
                drawContent()
            }
        }
    val detailAmbientBackdrop = rememberLayerBackdrop(onDraw = detailAmbientPaintBackdrop)

    val listState = rememberLazyListState()
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)
    val scrollUnderTop = rememberIosLargeTitleContentTopPadding()

    // Derived Executive Dossier state & shared receipt preview action
    val isImportedRootstocks = record.serviceType.equals("Rootstocks", ignoreCase = true) ||
            record.serviceType.contains("Rootstock", ignoreCase = true) ||
            record.serviceType.equals("Imported Rootstocks", ignoreCase = true) ||
            record.serviceType.equals("Imported Rootstock", ignoreCase = true)
    val isSiteVisit = record.serviceType.equals("Site Visit", ignoreCase = true)
    val parsedVarietyLines = remember(record.id, record.varietyLinesJson) {
        if (record.varietyLinesJson.isNotBlank()) com.example.data.parseVarietyLines(record.varietyLinesJson) else emptyList()
    }
    val isSettledPayment = remainingBalance <= 0.01 && (totalRecordValue > 0.0 || totalPaidSoFar > 0.0)
    val heroStatusLabel = when {
        record.isCancelled -> "Cancelled"
        record.isReceived -> "Received"
        isSettledPayment -> "Paid"
        totalPaidSoFar > 0.0 -> "Partial"
        else -> "Booked"
    }
    val paymentPct = if (totalRecordValue > 0.0) {
        ((totalPaidSoFar / totalRecordValue) * 100.0).toInt().coerceIn(0, 100)
    } else 0
    val qtyUnitLabel = if (isImportedRootstocks) "Roots" else "Trees"
    val copySummaryAction: () -> Unit = {
        val summary = buildBookingSummaryText(
            serialNumber = record.serialNumber,
            farmerName = record.farmerName,
            contactNumber = record.contactNumber,
            address = record.farmerAddress,
            serviceCategory = record.serviceType.ifBlank { "Local Plants" },
            statusLabel = heroStatusLabel,
            totalQuantityLabel = "${AppFormatter.formatNumber(record.quantity)} $qtyUnitLabel",
            totalAmount = totalRecordValue,
            amountPaid = totalPaidSoFar,
            remainingBalance = remainingBalance,
            bookingDate = record.bookingDate.ifBlank { todayStr },
            expectedDelivery = record.expectedDelivery.ifBlank { "Not set" },
            notes = record.notes,
            extraLines = buildList {
                if (parsedVarietyLines.isEmpty() && record.plantVariety.isNotBlank()) {
                    add("Variety" to record.plantVariety)
                }
                if (parsedVarietyLines.isEmpty() && record.rootstock.isNotBlank()) {
                    add("Rootstock" to record.rootstock)
                }
            }
        )
        copyTextToClipboard(context, "Booking Summary", summary, "Booking summary copied")
    }
    val openReceiptPreview: () -> Unit = {
        val isRootstockRec = isImportedRootstocks
        val extDiameter = Regex("Root Diameter:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extScion = Regex("Scion:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extRootstock = if (record.rootstock.isNotBlank()) record.rootstock else (Regex("Rootstock:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: "")

        val actualRs = if (isRootstockRec) extRootstock.ifBlank { "M9-T337" } else extRootstock
        val actualDiam = extDiameter.ifBlank { "9 to 12 mm" }
        val actualScion = extScion.ifBlank { record.plantVariety.ifBlank { "" } }

        val rData = ReceiptData(
            serialNumber = record.serialNumber,
            bookingDate = record.bookingDate.ifBlank { todayStr },
            farmerName = record.farmerName,
            contactNumber = record.contactNumber,
            address = record.farmerAddress,
            orchardLocation = record.location,
            serviceCategory = if (isRootstockRec) "Imported Rootstocks" else record.serviceType,
            plantVariety = if (isRootstockRec) actualScion else record.plantVariety,
            quantity = "${record.quantity}",
            totalAmount = totalRecordValue,
            amountPaid = totalPaidSoFar,
            remainingBalance = remainingBalance,
            paymentStatus = record.paymentStatus,
            expectedDelivery = record.expectedDelivery.ifBlank { "Not set" },
            rootstock = actualRs,
            feathers = record.feathers,
            saplingAge = com.example.util.resolveCropSaplingAge(record.serviceType, record.healthStage),
            rootDiameter = actualDiam,
            scionVariety = actualScion,
            recordType = "croprecord",
            recordId = record.id,
            varietyLinesJson = record.varietyLinesJson,
            isReceived = record.isReceived,
            receivedDate = record.receivedDate,
            isCancelled = record.isCancelled
        )
        coroutineScope.launch {
            val bmp = withContext(kotlinx.coroutines.Dispatchers.Default) {
                ReceiptGenerator.generateReceiptBitmap(rData, context)
            }
            receiptPreviewBitmap = bmp
        }
    }

    CompositionLocalProvider(
        LocalAppGlassHazeState provides detailHazeState,
        LocalMorphMenuBackdrop provides detailPopupVendoredBackdrop,
        LocalDropdownGlassBackdrop provides detailPopupKyantBackdrop
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .iosSwipeBack(onBack = onDismiss)
                .background(sheetColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .onGloballyPositioned { detailBackdropCoords.value = it }
        ) {
            CompositionLocalProvider(LocalAppGlassHazeState provides detailHazeState) {
                Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .navGlassLayerBackdrop(detailGlassBackdrop)
                        .then(if (!isMaterialLookDialog) Modifier.hazeSource(state = detailHazeState) else Modifier)
                ) {
                    // Dedicated background sibling captured into detailAmbientBackdrop for in-page cards.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(detailAmbientBackdrop)
                    ) {
                        PremiumGlassAmbientBackdrop(
                            accentColor = sectionAccentColor,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            screen = com.example.ui.theme.WallpaperScreen.VIEW_DETAILS,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (record.isCancelled) {
                            CancelledWatermark(isDark = isDark)
                        } else if (record.isReceived) {
                            ReceivedWatermark(isDark = isDark)
                        }
                    }

                DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .iosElasticOverscroll()
                        .imePadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = scrollUnderTop,
                        bottom = 124.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "large_title", contentType = "large_title") {
                        IosLargeTitleBlock(
                            title = "Serial No. ${record.serialNumber.ifBlank { "01" }}",
                            subtitle = buildString {
                                append(record.serviceType.ifBlank { "Local Plants" })
                                if (record.isCancelled) append(" • CANCELLED")
                                else if (record.isReceived) append(" • RECEIVED")
                            },
                            isCollapsed = isLargeTitleCollapsed,
                            modifier = Modifier.iosListEntrance(index = 0, key = "detail_title")
                        )
                    }

                    // 1. Apple Wallet-Style Booking Hero Pass Card
                    item(key = "wallet_hero_pass", contentType = "wallet_hero_pass") {
                        Box(modifier = Modifier.iosListEntrance(index = 1, key = "detail_hero")) {
                        WalletBookingHeroPassCard(
                            serviceCategory = record.serviceType.ifBlank { "Local Plants" },
                            serialNumber = record.serialNumber,
                            statusLabel = heroStatusLabel,
                            farmerName = record.farmerName,
                            address = record.farmerAddress.ifBlank {
                                if (!MapHelper.isGoogleMapsUrl(record.location)) record.location else ""
                            },
                            bookingDate = record.bookingDate.ifBlank { todayStr },
                            contactNumber = record.contactNumber,
                            totalAmount = totalRecordValue,
                            amountPaid = totalPaidSoFar,
                            remainingBalance = remainingBalance,
                            isCancelled = record.isCancelled,
                            accentColor = sectionAccentColor,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            backdrop = detailAmbientBackdrop,
                            context = context,
                            onWhatsAppClick = { showWhatsAppQuickSheet = true },
                            onReceiptClick = openReceiptPreview,
                            onQuickPayClick = { showQuickPayDialog = true },
                            onCopyClick = copySummaryAction
                        )
                        }
                    }

                    // 2. Visual Order Journey Stepper Card + 1-tap toggle Delivery/Received pill
                    item(key = "journey_stepper_card", contentType = "journey_stepper") {
                        val cropLifecycleSteps = listOf(
                            OrderLifecycleStep(
                                title = "Booked",
                                subtitle = record.bookingDate.takeIf { it.isNotBlank() }?.let { AppFormatter.formatDisplayDateString(it) } ?: "Confirmed",
                                state = LifecycleStepState.COMPLETED
                            ),
                            OrderLifecycleStep(
                                title = "Payment",
                                subtitle = when {
                                    isSettledPayment -> "Paid"
                                    totalPaidSoFar > 0.0 -> "$paymentPct% Paid"
                                    else -> "Pending"
                                },
                                state = when {
                                    isSettledPayment -> LifecycleStepState.COMPLETED
                                    totalPaidSoFar > 0.0 -> LifecycleStepState.ACTIVE
                                    else -> LifecycleStepState.PENDING
                                }
                            ),
                            OrderLifecycleStep(
                                title = "Delivered",
                                subtitle = when {
                                    record.isReceived && record.receivedDate.isNotBlank() -> AppFormatter.formatDisplayDateString(record.receivedDate)
                                    record.isReceived -> "Received"
                                    else -> "Pending"
                                },
                                state = if (record.isReceived) LifecycleStepState.COMPLETED else LifecycleStepState.PENDING
                            )
                        )
                        DossierJourneyStepperCard(
                            steps = cropLifecycleSteps,
                            isCancelled = record.isCancelled,
                            isDelivered = record.isReceived,
                            deliveredLabel = "Mark Received",
                            completedDeliveredLabel = "Received",
                            accentColor = sectionAccentColor,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop,
                            showTogglePill = true,
                            onToggleDelivered = {
                                if (!record.isReceived) {
                                    showReceivedDatePicker = true
                                } else {
                                    coroutineScope.launch {
                                        isMarkingReceived = true
                                        try {
                                            val updatedRecord = record.copy(
                                                isReceived = false,
                                                receivedDate = "",
                                                timestamp = System.currentTimeMillis()
                                            )
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                onUpdateRecord(updatedRecord)
                                            }
                                            detailHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                                            Toast.makeText(context, "Delivery status set back to pending", Toast.LENGTH_SHORT).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Error updating status: ${e.message}", Toast.LENGTH_LONG).show()
                                        } finally {
                                            isMarkingReceived = false
                                        }
                                    }
                                }
                            }
                        )
                    }

                    // 3. Grouped iOS Order & Varieties Breakdown Card
                    item(key = "order_varieties_card", contentType = "order_varieties") {
                        val isRootstockBooking = record.serviceType.equals("Rootstocks", ignoreCase = true) ||
                            record.serviceType.contains("Rootstock", ignoreCase = true)
                        val graftTotalAmount = if (isRootstockBooking) {
                            Regex("Grafting Charges:\\s*₹?\\s*([0-9,]+(?:\\.[0-9]+)?)")
                                .find(record.notes)
                                ?.groupValues
                                ?.getOrNull(1)
                                ?.replace(",", "")
                                ?.toDoubleOrNull() ?: 0.0
                        } else {
                            0.0
                        }
                        val effectiveQty = if (parsedVarietyLines.isNotEmpty()) {
                            parsedVarietyLines.sumOf { it.effectiveQuantity }
                        } else {
                            record.quantity
                        }
                        val graftChargePerUnit = if (graftTotalAmount > 0.0 && effectiveQty > 0) {
                            graftTotalAmount / effectiveQty.toDouble()
                        } else {
                            0.0
                        }
                        val roundedGraftChargePerUnit = kotlin.math.round(graftChargePerUnit * 100.0) / 100.0
                        val graftChargePerUnitFormatted = if (roundedGraftChargePerUnit % 1.0 == 0.0) {
                            AppFormatter.formatMoneyWhole(roundedGraftChargePerUnit)
                        } else {
                            "₹${AppFormatter.formatNumber(roundedGraftChargePerUnit, minFractionDigits = 0, maxFractionDigits = 2)}"
                        }

                        val detailRows = buildList {
                            add(
                                DossierDetailRowItem(
                                    icon = Icons.Rounded.Park,
                                    iconTint = sectionAccentColor,
                                    label = "Total Quantity",
                                    value = "${AppFormatter.formatNumber(effectiveQty)} $qtyUnitLabel",
                                    valueColor = sectionTitleColor
                                )
                            )
                            if (parsedVarietyLines.isEmpty()) {
                                if (record.plantVariety.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Eco,
                                            iconTint = Color(0xFF10B981),
                                            label = if (isImportedRootstocks) "Scion Variety" else "Variety",
                                            value = record.plantVariety
                                        )
                                    )
                                }
                                if (record.rootstock.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Grass,
                                            iconTint = Color(0xFF84CC16),
                                            label = "Rootstock",
                                            value = record.rootstock
                                        )
                                    )
                                }
                                if (record.landAreaAcres > 0.0) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Payments,
                                            iconTint = Color(0xFFF59E0B),
                                            label = "Rate / Unit",
                                            value = AppFormatter.formatMoneyWhole(record.landAreaAcres)
                                        )
                                    )
                                }
                                if (record.feathers.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Spa,
                                            iconTint = Color(0xFF14B8A6),
                                            label = "Feathers",
                                            value = if (record.feathers.all { it.isDigit() }) "${record.feathers} branches" else record.feathers
                                        )
                                    )
                                }
                                if (!isImportedRootstocks && record.healthStage.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Straighten,
                                            iconTint = Color(0xFF6366F1),
                                            label = "Sapling Age",
                                            value = record.healthStage
                                        )
                                    )
                                }
                            }
                            if (isRootstockBooking && graftChargePerUnit > 0.0) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Payments,
                                        iconTint = Color(0xFFF59E0B),
                                        label = "Graft Charge / Unit",
                                        value = graftChargePerUnitFormatted
                                    )
                                )
                            }
                            if (record.expectedDelivery.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Schedule,
                                        iconTint = Color(0xFF0EA5E9),
                                        label = if (isSiteVisit) "Visit Schedule" else "Expected Delivery",
                                        value = AppFormatter.formatDisplayDateString(record.expectedDelivery)
                                    )
                                )
                            }
                            if (record.contactNumber.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Call,
                                        iconTint = Color(0xFF22C55E),
                                        label = "Contact",
                                        value = record.contactNumber,
                                        valueColor = Color(0xFF059669),
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${record.contactNumber.trim()}")))
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "Could not open phone dialer", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                )
                            }
                            if (record.farmerAddress.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.LocationOn,
                                        iconTint = Color(0xFFEF4444),
                                        label = "Village / Address",
                                        value = record.farmerAddress
                                    )
                                )
                            }
                            if (record.location.isNotBlank()) {
                                val isMapsLink = MapHelper.isGoogleMapsUrl(record.location)
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.LocalShipping,
                                        iconTint = Color(0xFF8B5CF6),
                                        label = if (isSiteVisit) "Site Location" else "Orchard / Tracking",
                                        value = if (isMapsLink) "Open in Google Maps" else record.location,
                                        valueColor = if (isMapsLink) sectionTitleColor else null,
                                        onClick = if (isMapsLink) {
                                            { MapHelper.openGoogleMaps(context, record.location) }
                                        } else null
                                    )
                                )
                            }
                        }

                        DossierGroupedDetailCard(
                            headerTitle = "Order & Varieties",
                            rows = detailRows,
                            accentColor = sectionAccentColor,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop,
                            extraContent = if (parsedVarietyLines.isNotEmpty() || record.notes.isNotBlank()) {
                                {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (parsedVarietyLines.isNotEmpty()) {
                                            ItemizedVarietyTable(
                                                lines = parsedVarietyLines,
                                                totalFallback = totalRecordValue,
                                                accentColor = sectionAccentColor,
                                                isDarkOrAmoled = isDarkOrAmoled,
                                                unitLabel = qtyUnitLabel.lowercase()
                                            )
                                        }
                                        if (record.notes.isNotBlank()) {
                                            BookingNotesCallout(
                                                notes = record.notes,
                                                accentColor = sectionAccentColor,
                                                isDarkOrAmoled = isDarkOrAmoled
                                            )
                                        }
                                    }
                                }
                            } else null
                        )
                    }

                    // 4. Vertical Payment Installment Timeline Card
                    item(key = "payment_timeline_card", contentType = "payment_timeline") {
                        val timelineItems = remember(installments, todayStr) {
                            installments.map { inst ->
                                DossierTimelineInstallment(
                                    amount = inst.amount,
                                    date = inst.date.ifBlank { todayStr },
                                    modeLabel = inst.modeNote,
                                    typeLabel = inst.typeLabel
                                )
                            }
                        }
                        DossierPaymentTimelineCard(
                            installments = timelineItems,
                            totalPaid = totalPaidSoFar,
                            remainingBalance = remainingBalance,
                            isCancelled = record.isCancelled,
                            accentColor = sectionAccentColor,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop,
                            onAddPaymentClick = { showQuickPayDialog = true },
                            onDeleteInstallment = { idx -> installmentToDeleteIndex = idx }
                        )
                    }

                    // 5. Collapsible Message Templates Hub (Collapsed by default)
                    item(key = "messaging_hub_card", contentType = "messaging_hub") {
                        val generatedRecordMsg = com.example.util.MessageTemplateHelper.generateMessage(
                            template = selectedTemplate,
                            farmerName = record.farmerName,
                            contactNumber = record.contactNumber,
                            address = record.farmerAddress,
                            location = record.location,
                            serviceCategory = record.serviceType,
                            plantVariety = record.plantVariety,
                            quantity = "${record.quantity}",
                            totalAmount = totalRecordValue,
                            amountPaid = totalPaidSoFar,
                            remainingBalance = remainingBalance,
                            paymentStatus = record.paymentStatus,
                            bookingDate = record.bookingDate,
                            expectedDelivery = record.expectedDelivery,
                            serialNumber = record.serialNumber
                        )
                        CollapsibleMessagingHub(
                            selectedTemplate = selectedTemplate,
                            onSelectTemplate = { selectedTemplate = it },
                            generatedMessage = generatedRecordMsg,
                            accentColor = sectionAccentColor,
                            isDark = isDark,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop
                        )
                    }
                }
                }
                }

                // iOS 27 lineless floating compact top bar keeping wallpaper & Liquid Glass
                IosCompactFloatingTopBar(
                    title = "Serial No. ${record.serialNumber.ifBlank { "01" }}",
                    isCollapsed = isLargeTitleCollapsed,
                    onBack = onDismiss,
                    hazeState = if (isMaterialLookDialog) null else detailHazeState,
                    backdrop = detailPopupKyantBackdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backButtonTestTag = "close_detail_dialog",
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Farmer initials avatar pulling into front-camera cutout on scroll
                val detailAvatarInitials = remember(record.farmerName) {
                    extractFarmerInitials(record.farmerName)
                }
                val detailAvatarScrollProgress = remember(listState) {
                    {
                        if (listState.firstVisibleItemIndex > 0) 1f
                        else (listState.firstVisibleItemScrollOffset / 180f).coerceIn(0f, 1f)
                    }
                }
                CameraCutoutAvatarMetaball(
                    initials = detailAvatarInitials,
                    scrollProgressProvider = detailAvatarScrollProgress,
                    accentColor = sectionAccentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    testTag = "booking_detail_avatar_metaball",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(12f)
                )

                // Floating Bottom Glass Action Dock above navigationBarsPadding()
                DossierFloatingBottomDock(
                    hasDue = remainingBalance > 0.01,
                    isCancelled = record.isCancelled,
                    accentColor = sectionAccentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    hazeState = if (isMaterialLookDialog) null else detailHazeState,
                    backdrop = detailPopupKyantBackdrop,
                    onPrimaryClick = {
                        if (remainingBalance > 0.01 && !record.isCancelled) {
                            showQuickPayDialog = true
                        } else {
                            openReceiptPreview()
                        }
                    },
                    onEditClick = {
                        onDismiss()
                        onEdit(record)
                    },
                    onReceiptPdfClick = openReceiptPreview,
                    onSmsClick = { showSmsConfirm = true },
                    onTrackingClick = { showTrackingWaConfirm = true },
                    onCopySummaryClick = copySummaryAction,
                    onToggleCancelClick = {
                        if (record.isCancelled) showRestoreConfirm = true else showCancelDatePicker = true
                    },
                    onDeleteClick = { showDeleteConfirm = true },
                    isReceived = record.isReceived,
                    receivedMenuLabel = if (record.isReceived) "Unmark Received" else "Mark as Received",
                    onToggleReceivedClick = {
                        if (!record.isReceived) {
                            showReceivedDatePicker = true
                        } else {
                            coroutineScope.launch {
                                isMarkingReceived = true
                                try {
                                    val updatedRecord = record.copy(
                                        isReceived = false,
                                        receivedDate = "",
                                        timestamp = System.currentTimeMillis()
                                    )
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        onUpdateRecord(updatedRecord)
                                    }
                                    detailHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                                    Toast.makeText(context, "Delivery status set back to pending", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error updating status: ${e.message}", Toast.LENGTH_LONG).show()
                                } finally {
                                    isMarkingReceived = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                }
            }
        }

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = record.farmerName,
            identifier = if (record.serialNumber.isNotBlank()) record.serialNumber else record.serviceType,
            onConfirm = {
                showDeleteConfirm = false
                onDismiss()
                onDelete(record)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    // Date Picker FIRST: Cancel Booking Date
    if (showCancelDatePicker) {
        AppDatePickerDialog(
            initialDateStr = todayStr,
            onDateSelected = { pickedDate ->
                pendingCancelDate = pickedDate
                showCancelDatePicker = false
                showCancelConfirm = true
            },
            onDismissRequest = {
                showCancelDatePicker = false
            }
        )
    }

    // Cancel Booking Confirmation Dialog
    if (showCancelConfirm) {
        val displayCancelDate = AppFormatter.formatDisplayDateString(pendingCancelDate.ifBlank { todayStr })
        MorphAlertDialog(
            onDismissRequest = { 
                if (!isCancelling) showCancelConfirm = false 
            },
            title = { 
                Text(
                    text = "Confirm Cancel?", 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                ) 
            },
            text = { 
                Text("Are you sure you want to cancel this booking on $displayCancelDate? This will restore allocated stock back to inventory and mark the booking as cancelled.") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirm = false
                        val dateToSave = pendingCancelDate.ifBlank { todayStr }
                        coroutineScope.launch {
                            isCancelling = true
                            try {
                                val db = com.example.data.AppDatabase.getDatabase(context)
                                val inventoryDao = db.inventoryDao()
                                val firestoreSyncManager = com.example.data.FirestoreSyncManager()

                                // 1. Restore stock to inventory directly using applyBookingDelete without deleting Room row
                                com.example.data.InventoryStockManager.applyBookingDelete(
                                    inventoryDao = inventoryDao,
                                    firestoreSyncManager = firestoreSyncManager,
                                    record = record,
                                    context = context
                                )

                                // 2. Update booking record status to isCancelled = true
                                val updatedRecord = record.copy(
                                    isCancelled = true,
                                    cancelledDate = dateToSave,
                                    timestamp = System.currentTimeMillis()
                                )

                                onUpdateRecord(updatedRecord)
                                Toast.makeText(context, "Booking cancelled and stock restored to inventory", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error cancelling booking: ${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                isCancelling = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelConfirm = false },
                    enabled = !isCancelling
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Date Picker FIRST: Mark as Received Date
    if (showReceivedDatePicker) {
        AppDatePickerDialog(
            initialDateStr = todayStr,
            onDateSelected = { pickedDate ->
                pendingReceivedDate = pickedDate
                showReceivedDatePicker = false
                showReceivedConfirm = true
            },
            onDismissRequest = {
                showReceivedDatePicker = false
            }
        )
    }

    // Mark Booking as Received Confirmation Dialog
    if (showReceivedConfirm) {
        val displayReceivedDate = AppFormatter.formatDisplayDateString(pendingReceivedDate.ifBlank { todayStr })
        MorphAlertDialog(
            onDismissRequest = { 
                if (!isMarkingReceived) showReceivedConfirm = false 
            },
            title = { 
                Text(
                    text = "Mark Booking as Received?", 
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
                ) 
            },
            text = { 
                Text("Are you sure you want to mark this booking as Received on $displayReceivedDate?") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReceivedConfirm = false
                        val dateToSave = pendingReceivedDate.ifBlank { todayStr }
                        coroutineScope.launch {
                            isMarkingReceived = true
                            try {
                                val updatedRecord = record.copy(
                                    isReceived = true,
                                    receivedDate = dateToSave,
                                    timestamp = System.currentTimeMillis()
                                )

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    onUpdateRecord(updatedRecord)
                                }
                                detailHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                                Toast.makeText(context, "Booking marked as Received", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error updating booking: ${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                isMarkingReceived = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color(0xFF16A34A) else Color(0xFF22C55E)
                    ),
                    modifier = Modifier.testTag("confirm_received_button")
                ) {
                    Text("Confirm", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showReceivedConfirm = false },
                    enabled = !isMarkingReceived,
                    modifier = Modifier.testTag("cancel_received_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Restore Cancelled Booking Confirmation Dialog
    if (showRestoreConfirm) {
        MorphAlertDialog(
            onDismissRequest = { if (!isCancelling) showRestoreConfirm = false },
            title = { Text("Restore Booking?", fontWeight = FontWeight.Bold) },
            text = { Text("Restore Booking #${record.serialNumber.ifBlank { "01" }} back to active status?") },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirm = false
                        coroutineScope.launch {
                            isCancelling = true
                            try {
                                onUpdateRecord(
                                    record.copy(
                                        isCancelled = false,
                                        cancelledDate = "",
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                                Toast.makeText(context, "Booking restored", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error restoring booking: ${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                isCancelling = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) {
                    Text("Restore", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Quick-Pay Modal Sheet
    if (showQuickPayDialog) {
        DossierQuickPayDialog(
            farmerName = record.farmerName,
            remainingBalance = remainingBalance,
            defaultDate = todayStr,
            accentColor = sectionAccentColor,
            isDarkOrAmoled = isDarkOrAmoled,
            isSaving = isSavingInstallment,
            onDismiss = { showQuickPayDialog = false },
            onSavePayment = { amtVal, dateVal, modeVal ->
                coroutineScope.launch {
                    isSavingInstallment = true
                    try {
                        val newInst = PaymentInstallment(
                            amount = amtVal,
                            date = dateVal.ifBlank { todayStr },
                            modeNote = modeVal.ifBlank { "Cash" },
                            typeLabel = if (installments.isEmpty()) "Initial Advance Payment" else "Payment Addition"
                        )
                        val updatedList = installments + newInst
                        val newPaidSum = updatedList.sumOf { it.amount }
                        val newStatus = when {
                            newPaidSum >= totalRecordValue - 0.01 -> "Fully Paid"
                            newPaidSum > 0 -> "Advance Paid"
                            else -> "Pending"
                        }
                        val jsonStr = serializePaymentHistory(updatedList)
                        val updatedRecord = record.copy(
                            amountPaid = newPaidSum,
                            paymentStatus = newStatus,
                            paymentHistoryJson = jsonStr,
                            timestamp = System.currentTimeMillis()
                        )
                        withTimeout(15000) {
                            onUpdateRecord(updatedRecord)
                        }
                        installments = updatedList
                        showQuickPayDialog = false
                        Toast.makeText(context, "Payment recorded successfully!", Toast.LENGTH_SHORT).show()
                    } catch (e: TimeoutCancellationException) {
                        Toast.makeText(context, "Save timed out - check connection", Toast.LENGTH_LONG).show()
                    } catch (e: Throwable) {
                        Toast.makeText(context, "Failed to save payment: ${e.message ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
                    } finally {
                        isSavingInstallment = false
                    }
                }
            }
        )
    }

    // Quick WhatsApp Action Sheet (Confirmation, Tracking, polite Asalamualaikum Reminder)
    if (showWhatsAppQuickSheet) {
        DossierWhatsAppQuickSheet(
            farmerName = record.farmerName,
            contactNumber = record.contactNumber,
            serialNumber = record.serialNumber,
            businessName = businessInfo.businessName,
            remainingBalance = remainingBalance,
            isDarkOrAmoled = isDarkOrAmoled,
            context = context,
            onDismiss = { showWhatsAppQuickSheet = false },
            onBookingConfirmation = { showWhatsAppConfirm = true },
            onTrackingUpdate = { showTrackingWaConfirm = true }
        )
    }

    // WhatsApp Confirmation Dialog with Templates
    if (showWhatsAppConfirm) {
        val extScion = Regex("Scion:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extDiameter = Regex("Root Diameter:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extRootstock = if (record.rootstock.isNotBlank()) record.rootstock else (Regex("Rootstock:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: "")

        WhatsAppTemplateDialog(
            farmerName = record.farmerName.ifBlank { "Farmer" },
            contactNumber = record.contactNumber,
            serviceType = record.serviceType,
            amountPaid = totalPaidSoFar,
            totalAmount = totalRecordValue,
            remainingBalance = remainingBalance,
            paymentStatus = record.paymentStatus,
            serialNumber = if (record.serialNumber.isBlank()) "N/A" else record.serialNumber,
            plantVariety = record.plantVariety,
            scionVariety = extScion.ifBlank { record.plantVariety.ifBlank { "" } },
            rootstock = extRootstock,
            rootDiameter = extDiameter,
            quantity = "${record.quantity}",
            notes = record.notes,
            varietyLinesJson = record.varietyLinesJson,
            expectedDelivery = record.expectedDelivery,
            saplingAge = com.example.util.resolveCropSaplingAge(record.serviceType, record.healthStage),
            onDismiss = { showWhatsAppConfirm = false }
        )
    }

    // SMS Confirmation Dialog
    if (showSmsConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showSmsConfirm = false },
            title = { Text("Send SMS Confirmation", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to send the booking confirmation SMS to ${record.farmerName} (${record.contactNumber})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSmsConfirm = false
                        sendSmsBookingConfirmation(context, record, totalRecordValue, totalPaidSoFar, remainingBalance)
                    }
                ) {
                    Text("Send", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSmsConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Tracking Details WhatsApp Confirmation Dialog
    if (showTrackingWaConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showTrackingWaConfirm = false },
            title = { Text("Send Tracking Details", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to send the payment installment history and tracking details to ${record.farmerName} (${record.contactNumber}) on WhatsApp?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTrackingWaConfirm = false
                        sendWhatsAppTrackingDetails(context, record, installments, totalRecordValue, totalPaidSoFar, remainingBalance)
                    }
                ) {
                    Text("Send", color = Color(0xFF22C55E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTrackingWaConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Installment Delete Confirmation Dialog
    installmentToDeleteIndex?.let { idx ->
        val inst = installments.getOrNull(idx)
        if (inst != null) {
            MorphAlertDialog(
                onDismissRequest = { installmentToDeleteIndex = null },
                title = { Text("Delete Payment Installment", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to delete this payment installment of ₹${inst.amount.toInt()} paid on ${inst.date.ifBlank { todayStr }}?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val idxToDelete = idx
                            installmentToDeleteIndex = null
                            coroutineScope.launch {
                                val updatedList = installments.filterIndexed { i, _ -> i != idxToDelete }

                                val newPaidSum = updatedList.sumOf { it.amount }
                                val newStatus = when {
                                    newPaidSum >= totalRecordValue - 0.01 -> "Fully Paid"
                                    newPaidSum > 0 -> "Advance Paid"
                                    else -> "Pending"
                                }
                                val jsonStr = serializePaymentHistory(updatedList)

                                val updatedRecord = record.copy(
                                    amountPaid = newPaidSum,
                                    paymentStatus = newStatus,
                                    paymentHistoryJson = jsonStr,
                                    timestamp = System.currentTimeMillis()
                                )
                                onUpdateRecord(updatedRecord)
                                installments = updatedList
                            }
                        }
                    ) {
                        Text("Delete", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { installmentToDeleteIndex = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }

    // Receipt Image Preview Dialog
    receiptPreviewBitmap?.let { bmp ->
        val popupShape = appDialogShape()
        val isMaterialLookReceipt = com.example.ui.theme.MaterialLookPreference.enabled
        val receiptGlassEnabled = !isMaterialLookReceipt && isGlassSupported()
        val receiptBaseColor = if (isDark) Color(0xFF1E293B) else Color.White
        val receiptFallbackFill = receiptBaseColor.copy(alpha = if (isDark) 0.86f else 0.88f)
        val receiptImageBorderColor = if (isDark) {
            Color.White.copy(alpha = 0.16f)
        } else {
            Color.Black.copy(alpha = 0.10f)
        }
        val receiptCloseBg = if (isMaterialLookReceipt) {
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.58f else 0.72f)
        } else {
            (if (isDark) Color.White else Color.Black).copy(alpha = if (isDark) 0.10f else 0.06f)
        }
        val receiptCloseBorderColor = if (isMaterialLookReceipt) {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        } else {
            (if (isDark) Color.White else Color.Black).copy(alpha = if (isDark) 0.22f else 0.14f)
        }

        CompositionLocalProvider(
            LocalMorphMenuBackdrop provides detailPopupVendoredBackdrop,
            LocalDropdownGlassBackdrop provides detailPopupKyantBackdrop,
            LocalAppGlassHazeState provides detailHazeState
        ) {
            MorphDialog(onDismissRequest = { receiptPreviewBitmap = null }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(popupShape)
                        .then(
                            when {
                                isMaterialLookReceipt -> Modifier.material3SoftBlurSurface(
                                    backdrop = detailPopupKyantBackdrop,
                                    shape = popupShape,
                                    blurRadius = 26.dp,
                                    darkAlpha = 0.72f,
                                    lightAlpha = 0.80f
                                )
                                receiptGlassEnabled &&
                                    com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                                        com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                                    ) -> Modifier
                                    .liquidGlassNav(
                                        shape = popupShape,
                                        backdrop = detailPopupKyantBackdrop,
                                        isMenu = true,
                                        area = com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                                    )
                                    .glassEdge(popupShape, com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS)
                                com.example.ui.theme.LiquidGlassPreference.enabled &&
                                    !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                                        com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                                    ) -> Modifier
                                    .background(
                                        color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = popupShape
                                    )
                                    .border(
                                        0.75.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                        popupShape
                                    )
                                else -> Modifier
                                    .hazeEffect(
                                        state = detailHazeState,
                                        style = HazeStyle(
                                            backgroundColor = Color.Transparent,
                                            blurRadius = 20.dp,
                                            tints = listOf(HazeTint(receiptBaseColor.copy(alpha = 0.25f))),
                                            noiseFactor = 0.04f
                                        )
                                    )
                                    .background(receiptFallbackFill, popupShape)
                                    .border(
                                        0.75.dp,
                                        if (isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.10f),
                                        popupShape
                                    )
                            }
                        )
                        .onGloballyPositioned { receiptBackdropCoords.value = it }
                        .navGlassLayerBackdrop(receiptGlassBackdrop)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Digital Receipt Preview",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                        )

                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Receipt Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, receiptImageBorderColor, RoundedCornerShape(14.dp))
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        ReceiptGenerator.printReceiptBitmap(context, bmp, record.serialNumber)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("print_receipt_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    ThemedIcon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Print Receipt",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }

                                Button(
                                    onClick = {
                                        val caption = "Asalamualaikum${if (record.farmerName.isNotBlank()) " ${record.farmerName}" else ""}, here is your official digital receipt from ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} (Serial #${record.serialNumber})."
                                        val uri = com.example.util.ReceiptGenerator.saveReceiptImageAndGetUri(context, bmp, record.serialNumber)
                                        if (uri == null) {
                                            com.example.util.WhatsAppHelper.openWhatsAppChat(
                                                context = context,
                                                rawPhone = record.contactNumber,
                                                messageText = caption
                                            )
                                        } else {
                                            val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, record.contactNumber)
                                            if (isSaved == true) {
                                                com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                                    context = context,
                                                    rawPhone = record.contactNumber,
                                                    mediaUri = uri,
                                                    messageText = caption
                                                )
                                            } else {
                                                pendingUnsavedReceipt = uri to caption
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("share_whatsapp_receipt_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF25D366),
                                        contentColor = Color.White
                                    )
                                ) {
                                    ThemedIcon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Send WhatsApp",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = { receiptPreviewBitmap = null },
                                shape = RoundedCornerShape(16.dp),
                                color = receiptCloseBg,
                                border = BorderStroke(0.75.dp, receiptCloseBorderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("close_receipt_preview_button")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Close",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = if (isDark) Color.White else Color(0xFF0F172A)
                                    )
                                }
                            }

                            PrintDiagnosticTraceCard(
                                isDark = isDark,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Share Receipt Confirmation Dialog
    val shareReceiptVendoredBackdrop = if (receiptPreviewBitmap != null) receiptPopupVendoredBackdrop else detailPopupVendoredBackdrop
    val shareReceiptKyantBackdrop = if (receiptPreviewBitmap != null) receiptPopupKyantBackdrop else detailPopupKyantBackdrop
    CompositionLocalProvider(
        LocalMorphMenuBackdrop provides shareReceiptVendoredBackdrop,
        LocalDropdownGlassBackdrop provides shareReceiptKyantBackdrop,
        LocalAppGlassHazeState provides detailHazeState
    ) {
        if (showShareReceiptConfirm) {
            MorphAlertDialog(
                onDismissRequest = { showShareReceiptConfirm = false },
                title = { Text("Share Digital Receipt", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to share the digital receipt to ${record.farmerName} (${record.contactNumber.ifBlank { "N/A" }}) on WhatsApp?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showShareReceiptConfirm = false
                            val caption = "Asalamualaikum${if (record.farmerName.isNotBlank()) " ${record.farmerName}" else ""}, here is your official digital receipt from ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} (Serial #${record.serialNumber})."
                            val previewBmp = receiptPreviewBitmap
                            if (previewBmp != null) {
                                val uri = com.example.util.ReceiptGenerator.saveReceiptImageAndGetUri(context, previewBmp, record.serialNumber)
                                if (uri != null) {
                                    val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, record.contactNumber)
                                    if (isSaved == true) {
                                        com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                            context = context,
                                            rawPhone = record.contactNumber,
                                            mediaUri = uri,
                                            messageText = caption
                                        )
                                    } else {
                                        pendingUnsavedReceipt = uri to caption
                                    }
                                } else {
                                    com.example.util.WhatsAppHelper.openWhatsAppChat(
                                        context = context,
                                        rawPhone = record.contactNumber,
                                        messageText = caption
                                    )
                                }
                            } else {
                                com.example.util.WhatsAppHelper.openWhatsAppChat(
                                    context = context,
                                    rawPhone = record.contactNumber,
                                    messageText = caption
                                )
                            }
                        }
                    ) {
                        Text("Send", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showShareReceiptConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        pendingUnsavedReceipt?.let { (uri, caption) ->
            WhatsAppUnsavedReceiptDialog(
                farmerName = record.farmerName,
                phoneNumber = record.contactNumber,
                isPdf = false,
                onOpenChatPasteReceipt = {
                    pendingUnsavedReceipt = null
                    com.example.util.WhatsAppHelper.openUnsavedWhatsAppChatWithReceiptReady(
                        context = context,
                        rawPhone = record.contactNumber,
                        mediaUri = uri,
                        messageText = caption,
                        fileName = "BaagBaan_Receipt_${record.serialNumber.ifBlank { "Booking" }}_${System.currentTimeMillis()}.png"
                    )
                },
                onTryDirectSend = {
                    pendingUnsavedReceipt = null
                    com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                        context = context,
                        rawPhone = record.contactNumber,
                        mediaUri = uri,
                        messageText = caption
                    )
                },
                onSaveContactFirst = {
                    com.example.util.WhatsAppHelper.openAddContactIntent(
                        context = context,
                        farmerName = record.farmerName,
                        rawPhone = record.contactNumber
                    )
                },
                onDismiss = { pendingUnsavedReceipt = null }
            )
        }
        }
    }
}

@Composable
private fun DetailRowItem(
    label: String,
    value: String,
    valueColor: Color = Color.Unspecified,
    isBold: Boolean = false,
    valueFontWeight: FontWeight? = null,
    isDark: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isDark) FontWeight.Medium else FontWeight.SemiBold,
            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
        )
        Text(
            text = value.ifBlank { "N/A" },
            fontSize = 14.sp,
            fontWeight = valueFontWeight ?: FontWeight.Bold,
            color = if (valueColor != Color.Unspecified) valueColor else (if (isDark) Color.White else Color(0xFF020617)),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color,
    isBold: Boolean = false,
    valueFontWeight: FontWeight? = null,
    isDark: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isBold) FontWeight.Bold else if (isDark) FontWeight.Medium else FontWeight.SemiBold,
            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
        )
        val isDateField = label.contains("Date", ignoreCase = true) || label.contains("Delivery", ignoreCase = true)
        Text(
            text = value,
            fontSize = if (isDateField) 12.5.sp else 15.sp,
            fontWeight = valueFontWeight ?: FontWeight.Bold,
            color = valueColor
        )
    }
}

private fun sendWhatsAppBookingConfirmation(
    context: Context,
    record: CropRecord,
    totalVal: Double,
    paidVal: Double,
    remVal: Double
) {
    val phone = record.contactNumber
    if (phone.isNotBlank()) {
        val cleanNumber = phone.replace("[^0-9]".toRegex(), "")
        val formattedNumber = if (cleanNumber.length == 10) "91$cleanNumber" else cleanNumber
        val msg = com.example.data.MessageTemplateRepository.renderTemplate(
            templateId = "whatsapp_booking_short",
            data = mapOf(
                "serialNumber" to record.serialNumber,
                "farmerName" to record.farmerName,
                "serviceType" to record.serviceType,
                "plantVariety" to record.plantVariety,
                "quantity" to record.quantity.toString(),
                "totalAmount" to "₹${totalVal.toInt()}",
                "amountPaid" to "₹${paidVal.toInt()}",
                "remainingBalance" to "₹${remVal.toInt()}",
                "paymentStatus" to record.paymentStatus,
                "bookingDate" to record.bookingDate
            )
        )

        val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=${Uri.encode(msg)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "WhatsApp is not installed on this device", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "Contact number is not available", Toast.LENGTH_SHORT).show()
    }
}

private fun sendSmsBookingConfirmation(
    context: Context,
    record: CropRecord,
    totalVal: Double,
    paidVal: Double,
    remVal: Double
) {
    val phone = record.contactNumber
    if (phone.isNotBlank()) {
        val msg = com.example.data.MessageTemplateRepository.renderTemplate(
            templateId = "sms_booking_confirmation",
            data = mapOf(
                "serialNumber" to record.serialNumber,
                "farmerName" to record.farmerName,
                "serviceType" to record.serviceType,
                "plantVariety" to record.plantVariety,
                "totalAmount" to "₹${totalVal.toInt()}",
                "amountPaid" to "₹${paidVal.toInt()}",
                "remainingBalance" to "₹${remVal.toInt()}",
                "paymentStatus" to record.paymentStatus
            )
        )

        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).apply {
            putExtra("sms_body", msg)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "SMS app not available", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "Contact number is not available", Toast.LENGTH_SHORT).show()
    }
}

private fun sendWhatsAppTrackingDetails(
    context: Context,
    record: CropRecord,
    installments: List<PaymentInstallment>,
    totalVal: Double,
    paidVal: Double,
    remVal: Double
) {
    val phone = record.contactNumber
    if (phone.isNotBlank()) {
        val instText = if (installments.isEmpty()) "None" else installments.mapIndexed { idx, item ->
            "${idx + 1}. ${item.date}: ₹${item.amount.toInt()} (${item.modeNote})"
        }.joinToString("\n")

        val msg = com.example.data.MessageTemplateRepository.renderTemplate(
            templateId = "whatsapp_tracking_details",
            data = mapOf(
                "serialNumber" to record.serialNumber,
                "farmerName" to record.farmerName,
                "serviceType" to record.serviceType,
                "plantVariety" to record.plantVariety,
                "quantity" to record.quantity.toString(),
                "location" to record.location.ifBlank { record.farmerAddress },
                "expectedDelivery" to record.expectedDelivery.ifBlank { "To be scheduled" },
                "totalAmount" to "₹${totalVal.toInt()}",
                "amountPaid" to "₹${paidVal.toInt()}",
                "remainingBalance" to "₹${remVal.toInt()}",
                "paymentStatus" to record.paymentStatus,
                "paymentHistory" to instText
            )
        )

        com.example.util.WhatsAppHelper.openWhatsAppChat(
            context = context,
            rawPhone = phone,
            messageText = msg
        )
    } else {
        Toast.makeText(context, "Contact number is not available", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun CancelledWatermark(
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    val watermarkColor = if (isDark) {
        Color(0xFFEF4444).copy(alpha = 0.16f)
    } else {
        Color(0xFFDC2626).copy(alpha = 0.10f)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .rotate(-30f)
                .border(
                    width = 4.dp,
                    color = watermarkColor,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 28.dp, vertical = 10.dp)
        ) {
            Text(
                text = "CANCELLED",
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp,
                color = watermarkColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ReceivedWatermark(
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    val watermarkColor = if (isDark) {
        Color(0xFF22C55E).copy(alpha = 0.16f)
    } else {
        Color(0xFF16A34A).copy(alpha = 0.10f)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .rotate(-30f)
                .border(
                    width = 4.dp,
                    color = watermarkColor,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 28.dp, vertical = 10.dp)
        ) {
            Text(
                text = "RECEIVED",
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp,
                color = watermarkColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

