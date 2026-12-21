package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
                    date = bookingDate.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) },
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
        val rimBrush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark || isAmoled) 0.28f else 0.55f),
                Color.White.copy(alpha = if (isDark || isAmoled) 0.10f else 0.22f),
                Color.White.copy(alpha = if (isDark || isAmoled) 0.03f else 0.08f)
            )
        )
        val cornerShape = shape as? CornerBasedShape ?: appCardShape()

        val glassVeil = if (isDark || isAmoled) {
            Color(0xFF0B1120).copy(alpha = 0.28f)
        } else {
            Color.White.copy(alpha = 0.36f)
        }
        return this
            .clip(shape)
            .liquidGlassNav(
                shape = cornerShape,
                backdrop = backdrop,
                area = com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
            )
            .background(glassVeil, shape)
            .border(0.8.dp, rimBrush, shape)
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
    var isCancelling by remember { mutableStateOf(false) }
    var showReceivedConfirm by remember { mutableStateOf(false) }
    var isMarkingReceived by remember { mutableStateOf(false) }
    var receiptPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showWhatsAppConfirm by remember { mutableStateOf(false) }
    var showSmsConfirm by remember { mutableStateOf(false) }
    var showTrackingWaConfirm by remember { mutableStateOf(false) }
    var showShareReceiptConfirm by remember { mutableStateOf(false) }
    var installmentToDeleteIndex by remember { mutableStateOf<Int?>(null) }
    var selectedTemplate by remember { mutableStateOf("Booking Confirmation") }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    var installments by remember(record.paymentHistoryJson, record.amountPaid) {
        mutableStateOf(parsePaymentHistory(record.paymentHistoryJson, record.amountPaid, record.bookingDate))
    }

    LaunchedEffect(record.id, record.paymentHistoryJson, record.amountPaid) {
        installments = parsePaymentHistory(record.paymentHistoryJson, record.amountPaid, record.bookingDate)
    }

    var newAmountText by remember { mutableStateOf("") }
    var dateTFV by remember { mutableStateOf(TextFieldValue(text = todayStr, selection = TextRange(todayStr.length))) }
    var modeNoteText by remember { mutableStateOf("Cash") }

    val totalRecordValue = record.calculateTotalAmount()
    val totalPaidSoFar = installments.sumOf { it.amount }
    val remainingBalance = maxOf(0.0, totalRecordValue - totalPaidSoFar)
    val sectionAccentColor = customPaletteColor ?: MaterialTheme.colorScheme.primary
    val sectionTitleColor = if (isDarkOrAmoled) {
        sectionAccentColor
    } else {
        androidx.compose.ui.graphics.lerp(sectionAccentColor, Color(0xFF0F172A), 0.22f)
    }
    val detailLabelColor = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    val detailValueColor = if (isDarkOrAmoled) Color.White else Color(0xFF020617)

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

    val scrollState = rememberScrollState()
    var headerHeightPx by remember { mutableStateOf(0) }
    val headerHeightDp = with(LocalDensity.current) { headerHeightPx.toDp() }
    val scrollUnderTop = rememberScrollUnderHeaderTopPadding(extraPadding = 8.dp) + headerHeightDp + 12.dp

    CompositionLocalProvider(
        LocalAppGlassHazeState provides detailHazeState,
        LocalMorphMenuBackdrop provides detailPopupVendoredBackdrop,
        LocalDropdownGlassBackdrop provides detailPopupKyantBackdrop
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                        .hazeSource(state = detailHazeState)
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
                            modifier = Modifier.fillMaxSize()
                        )
                        if (record.isCancelled) {
                            CancelledWatermark(isDark = isDark)
                        } else if (record.isReceived) {
                            ReceivedWatermark(isDark = isDark)
                        }
                    }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                        .padding(top = scrollUnderTop),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                // 2. Farmer Header Card (Profile Avatar in Theme Color + Category + Name + Phone + Address)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = appCardShape()
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = sectionAccentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Farmer Details",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = sectionTitleColor
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                        // Profile Avatar in Theme Palette
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(sectionAccentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = record.farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = appSmallShape(),
                                color = sectionAccentColor.copy(alpha = if (isDarkOrAmoled) 0.26f else 0.16f),
                                border = BorderStroke(1.dp, sectionAccentColor.copy(alpha = 0.40f))
                            ) {
                                Text(
                                    text = record.serviceType.ifBlank { "Local Plants" },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionTitleColor,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = record.farmerName.ifBlank { "Farmer Name" },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = detailValueColor
                            )
                            if (record.contactNumber.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.clickable {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${record.contactNumber}"))
                                        context.startActivity(intent)
                                    }
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Call Phone",
                                        tint = sectionTitleColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = record.contactNumber,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = detailValueColor
                                    )
                                }
                            }
                            Text(
                                text = "Address: ${record.farmerAddress.ifBlank { "Not specified" }}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = detailLabelColor
                            )
                            if (MapHelper.isGoogleMapsUrl(record.location)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            MapHelper.openGoogleMaps(context, record.location)
                                        }
                                        .padding(vertical = 2.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = "Open in Google Maps",
                                        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "📍 Open Location in Google Maps",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                // 3. Specifications List
                val isImportedRootstocks = record.serviceType.equals("Rootstocks", ignoreCase = true) ||
                        record.serviceType.contains("Rootstock", ignoreCase = true) ||
                        record.serviceType.equals("Imported Rootstocks", ignoreCase = true) ||
                        record.serviceType.equals("Imported Rootstock", ignoreCase = true)
                val isSiteVisit = record.serviceType.equals("Site Visit", ignoreCase = true)

                val parsedVarietyLines = remember(record.varietyLinesJson) { com.example.data.parseVarietyLines(record.varietyLinesJson) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = appCardShape()
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = sectionAccentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Specifications",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = sectionTitleColor
                            )
                        }

                        DetailRowItem(label = "Category", value = record.serviceType, isDark = isDark)

                        if (record.location.isNotBlank()) {
                            if (MapHelper.isGoogleMapsUrl(record.location)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            MapHelper.openGoogleMaps(context, record.location)
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isSiteVisit) "Orchard/Site Location" else "Orchard Location",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = detailLabelColor
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = "Open in Google Maps",
                                            tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "📍 Open Location in Google Maps",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                                            textAlign = TextAlign.End
                                        )
                                    }
                                }
                            } else {
                                DetailRowItem(
                                    label = if (isSiteVisit) "Orchard/Site Location" else "Orchard Location",
                                    value = record.location,
                                    isDark = isDark
                                )
                            }
                        }
                    
                        if (parsedVarietyLines.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bookingDetailLiquidGlass(
                                        backdrop = detailAmbientBackdrop,
                                        shape = appMediumShape()
                                    )
                                    .padding(vertical = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Itemized Varieties (${parsedVarietyLines.size})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = sectionTitleColor
                                    )
                                    parsedVarietyLines.forEachIndexed { idx, line ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${idx + 1}. ${line.variety}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = detailValueColor
                                                )
                                                val subInfo = buildString {
                                                    if (line.rootstock.isNotBlank()) append("RS: ${line.rootstock}")
                                                    if (line.feathers.isNotBlank()) {
                                                        if (isNotEmpty()) append(" • ")
                                                        append("Feathers: ${line.feathers}")
                                                    }
                                                }
                                                if (subInfo.isNotBlank()) {
                                                    Text(
                                                        text = subInfo,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = detailLabelColor
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${line.quantity} × ₹${line.unitPrice.toInt()} = ₹${(line.quantity * line.unitPrice).toInt()}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = sectionTitleColor
                                            )
                                        }
                                        if (idx < parsedVarietyLines.size - 1) {
                                            Divider(color = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0), thickness = 0.5.dp)
                                        }
                                    }
                                }
                            }
                        } else {
                            DetailRowItem(
                                label = if (isImportedRootstocks) "Scion Variety" else "Variety / Type",
                                value = record.plantVariety,
                                isDark = isDark
                            )
                            if (!isImportedRootstocks && record.healthStage.isNotBlank()) {
                                DetailRowItem(label = "Sapling Age", value = record.healthStage, isDark = isDark)
                            }
                            if (record.rootstock.isNotBlank()) {
                                DetailRowItem(label = "Rootstock Variety", value = record.rootstock, isDark = isDark)
                            }
                            if (record.feathers.isNotBlank()) {
                                DetailRowItem(label = "Feathers", value = if (record.feathers.all { it.isDigit() }) "${record.feathers} branches" else record.feathers, isDark = isDark)
                            }
                        }
                        DetailRowItem(
                            label = if (isImportedRootstocks) "Quantity / Roots" else "Quantity / Trees",
                            value = "${record.quantity}",
                            isDark = isDark
                        )
                        if (parsedVarietyLines.isEmpty()) {
                            DetailRowItem(label = "Rate (₹)", value = "₹${record.landAreaAcres.toInt()}", isDark = isDark)
                        }
                    
                        DetailRowItem(
                            label = "Total Amount",
                            value = "₹${totalRecordValue.toInt()}",
                            valueColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A),
                            isBold = true,
                            valueFontWeight = FontWeight.ExtraBold,
                            isDark = isDarkOrAmoled
                        )
                        DetailRowItem(
                            label = "Amount Paid",
                            value = "₹${totalPaidSoFar.toInt()}",
                            valueColor = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D),
                            isBold = true,
                            isDark = isDarkOrAmoled
                        )
                        DetailRowItem(
                            label = "Remaining Balance",
                            value = "₹${remainingBalance.toInt()}",
                            valueColor = if (remainingBalance <= 0) {
                                if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
                            } else {
                                if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFB91C1C)
                            },
                            isBold = true,
                            isDark = isDarkOrAmoled
                        )
                        DetailRowItem(label = "Booking Date", value = record.bookingDate.ifBlank { todayStr }, isDark = isDark)
                        DetailRowItem(label = "Expected Delivery", value = record.expectedDelivery.ifBlank { "Not set" }, isDark = isDark)
                    }
                }

                // 4. Installment Payment Tracking Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Title + Fully Paid Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.ReceiptLong,
                                    contentDescription = null,
                                    tint = sectionAccentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Installment Payment Tracking",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionTitleColor
                                )
                            }

                            val (statusText, statusBg) = when {
                                record.isCancelled -> "Cancelled" to Color(0xFFDC2626)
                                remainingBalance <= 0.01 -> "Fully Paid" to (if (isDark) Color(0xFF15803D) else Color(0xFF16A34A))
                                totalPaidSoFar > 0 -> "Advance Paid" to Color(0xFFE65100)
                                else -> "Pending" to sectionAccentColor
                            }

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(statusBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = statusText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 12.sp
                                )
                            }
                        }

                        // Summary Box (Total Value, Total Paid, Remaining Balance Due)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bookingDetailLiquidGlass(
                                    backdrop = detailAmbientBackdrop,
                                    shape = appMediumShape()
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryLine(
                                    label = "Total Record Value:",
                                    value = "₹${totalRecordValue.toInt()}",
                                    valueColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A),
                                    valueFontWeight = FontWeight.ExtraBold,
                                    isDark = isDarkOrAmoled
                                )
                                SummaryLine(
                                    label = "Total Paid So Far:",
                                    value = "₹${totalPaidSoFar.toInt()}",
                                    valueColor = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D),
                                    isDark = isDarkOrAmoled
                                )
                                Divider(color = if (isDarkOrAmoled) Color(0xFF334155) else Color(0xFFCBD5E1), thickness = 0.5.dp)
                                SummaryLine(
                                    label = "Remaining Balance Due:",
                                    value = "₹${remainingBalance.toInt()}",
                                    valueColor = if (remainingBalance <= 0) {
                                        if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
                                    } else {
                                        if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFB91C1C)
                                    },
                                    isBold = true,
                                    isDark = isDarkOrAmoled
                                )
                            }
                        }

                        // Sub-section: RECORD NEW INSTALLMENT PAYMENT
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "RECORD NEW INSTALLMENT PAYMENT",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = sectionAccentColor
                            )

                            OutlinedTextField(
                                value = newAmountText,
                                onValueChange = { newAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("New Payment Amount (₹)") },
                                placeholder = { Text("e.g. 1000") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .boundedFormFieldRipple(shape = appInputShape(), accentColor = sectionAccentColor),
                                shape = appInputShape(),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = sectionAccentColor)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = dateTFV,
                                    onValueChange = { newVal ->
                                        val formatted = formatAutoSlashDate(dateTFV.text, newVal.text)
                                        val newPos = if (formatted.length > dateTFV.text.length && formatted.endsWith("/")) {
                                            formatted.length
                                        } else if (newVal.selection.end <= formatted.length) {
                                            newVal.selection.end
                                        } else {
                                            formatted.length
                                        }
                                        dateTFV = TextFieldValue(text = formatted, selection = TextRange(newPos))
                                    },
                                    label = { Text("Payment Date") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .boundedFormFieldRipple(shape = appInputShape(), accentColor = sectionAccentColor),
                                    shape = appInputShape(),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = sectionAccentColor)
                                )

                                OutlinedTextField(
                                    value = modeNoteText,
                                    onValueChange = { modeNoteText = capitalizeWordsNaturally(it) },
                                    label = { Text("Mode / Note") },
                                    singleLine = true,
                                    keyboardOptions = AppDefaultWordKeyboardOptions,
                                    modifier = Modifier
                                        .weight(1f)
                                        .boundedFormFieldRipple(shape = appInputShape(), accentColor = sectionAccentColor),
                                    shape = appInputShape(),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = sectionAccentColor)
                                )
                            }

                            val amtVal = newAmountText.toDoubleOrNull() ?: 0.0
                            val canSave = amtVal > 0

                            Button(
                                onClick = {
                                    if (canSave && !isSavingInstallment) {
                                        coroutineScope.launch {
                                            isSavingInstallment = true
                                            try {
                                                val newInst = PaymentInstallment(
                                                    amount = amtVal,
                                                    date = dateTFV.text.ifBlank { todayStr },
                                                    modeNote = modeNoteText.ifBlank { "Cash" },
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

                                                try {
                                                    withTimeout(15000) {
                                                        onUpdateRecord(updatedRecord)
                                                    }
                                                    installments = updatedList
                                                    Toast.makeText(context, "Installment recorded successfully!", Toast.LENGTH_SHORT).show()
                                                    newAmountText = ""
                                                } catch (e: TimeoutCancellationException) {
                                                    Toast.makeText(context, "Save timed out - check connection", Toast.LENGTH_LONG).show()
                                                } catch (e: Throwable) {
                                                    Toast.makeText(context, "Failed to save installment: ${e.javaClass.simpleName}: ${e.message ?: e.toString()}", Toast.LENGTH_LONG).show()
                                                }
                                            } catch (e: Throwable) {
                                                Toast.makeText(context, "Error: ${e.javaClass.simpleName}: ${e.message ?: e.toString()}", Toast.LENGTH_LONG).show()
                                            } finally {
                                                isSavingInstallment = false
                                            }
                                        }
                                    }
                                },
                                enabled = canSave && !isSavingInstallment,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canSave && !isSavingInstallment) sectionAccentColor else (if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)),
                                    disabledContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                                )
                            ) {
                                if (isSavingInstallment) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Saving Installment...", fontWeight = FontWeight.Bold, color = Color.White)
                                } else {
                                    ThemedIcon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (canSave) Color.White else Color(0xFF94A3B8))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Record Installment Payment", fontWeight = FontWeight.Bold, color = if (canSave) Color.White else Color(0xFF94A3B8))
                                }
                            }
                        }

                        // Sub-section: PAYMENT HISTORY LOG
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PAYMENT HISTORY LOG (${installments.size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = detailLabelColor
                                )
                                Text(
                                    text = "Total: ₹${totalPaidSoFar.toInt()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionTitleColor
                                )
                            }

                            if (installments.isEmpty()) {
                                Text(
                                    "No payment installments recorded yet.",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = detailLabelColor
                                )
                            } else {
                                installments.forEachIndexed { index, inst ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .bookingDetailLiquidGlass(
                                                backdrop = detailAmbientBackdrop,
                                                shape = appMediumShape()
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = "Installment #${index + 1}",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = detailValueColor
                                                    )
                                                    Surface(
                                                        shape = appSmallShape(),
                                                        color = if (isDarkOrAmoled) Color(0xFF14532D) else Color(0xFFDCFCE7)
                                                    ) {
                                                        Text(
                                                            text = inst.typeLabel,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDarkOrAmoled) Color(0xFF86EFAC) else Color(0xFF15803D),
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "Date: ${inst.date.ifBlank { todayStr }} • ${inst.modeNote}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = detailLabelColor
                                                )
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "+ ₹${inst.amount.toInt()}",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
                                                )
                                                IconButton(
                                                    onClick = {
                                                        installmentToDeleteIndex = index
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete Installment",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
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

                // 5. Actions Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = appCardShape()
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header Title: ACTIONS
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = sectionAccentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ACTIONS",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = sectionAccentColor
                            )
                        }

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

                        // Message Preview Section with Select Template Dropdown
                        com.example.util.MessagePreviewComponent(
                            selectedTemplate = selectedTemplate,
                            onSelectTemplate = { selectedTemplate = it },
                            generatedMessage = generatedRecordMsg,
                            isDark = isDark,
                            backdrop = detailAmbientBackdrop,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Unified Actions Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bookingDetailLiquidGlass(
                                    backdrop = detailAmbientBackdrop,
                                    shape = appCardShape()
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "ACTIONS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                                )

                                // Button 1: Preview & Send Digital Receipt Image
                                Button(
                                    onClick = {
                                        val isRootstockRec = record.serviceType.equals("Rootstocks", ignoreCase = true) ||
                                                record.serviceType.contains("Rootstock", ignoreCase = true) ||
                                                record.serviceType.equals("Imported Rootstocks", ignoreCase = true) ||
                                                record.serviceType.equals("Imported Rootstock", ignoreCase = true)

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
                                            rootDiameter = actualDiam,
                                            scionVariety = actualScion,
                                            recordType = "croprecord",
                                            recordId = record.id,
                                            varietyLinesJson = record.varietyLinesJson
                                        )
                                        val bmp = ReceiptGenerator.generateReceiptBitmap(rData, context)
                                        receiptPreviewBitmap = bmp
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(26.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF334155) else Color(0xFF1E293B))
                                ) {
                                    ThemedIcon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Preview & Send Digital Receipt Image", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                }

                                // Button 2: Send WhatsApp Confirmation
                                Button(
                                    onClick = {
                                        showWhatsAppConfirm = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(26.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF16A34A) else Color(0xFF22C55E))
                                ) {
                                    ThemedIcon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send WhatsApp Confirmation", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                }

                                // Button 3: Send SMS Confirmation
                                Button(
                                    onClick = {
                                        showSmsConfirm = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(26.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF15803D) else Color(0xFF16A34A))
                                ) {
                                    ThemedIcon(imageVector = Icons.Default.Message, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send SMS Confirmation", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                }

                                // Button 4: Send Tracking Details on WhatsApp
                                val trackingColor = if (isDark) Color(0xFF4ADE80) else Color(0xFF22C55E)
                                OutlinedButton(
                                    onClick = {
                                        showTrackingWaConfirm = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(26.dp),
                                    border = BorderStroke(1.5.dp, trackingColor),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = trackingColor.copy(alpha = 0.14f),
                                        contentColor = trackingColor
                                    )
                                ) {
                                    ThemedIcon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send Tracking Details on WhatsApp", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                // Actions: Received & Cancel Booking (Visible only when booking is not cancelled and not received)
                                if (!record.isCancelled && !record.isReceived) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Button: Received
                                        val receivedColor = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
                                        OutlinedButton(
                                            onClick = {
                                                showReceivedConfirm = true
                                            },
                                            enabled = !isCancelling && !isMarkingReceived,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(52.dp)
                                                .testTag("received_booking_button"),
                                            shape = RoundedCornerShape(26.dp),
                                            border = BorderStroke(1.5.dp, receivedColor),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = receivedColor.copy(alpha = 0.14f),
                                                contentColor = receivedColor
                                            )
                                        ) {
                                            if (isMarkingReceived) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    color = receivedColor,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Saving...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            } else {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Received", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                        }

                                        // Button: Cancel Booking
                                        OutlinedButton(
                                            onClick = {
                                                showCancelConfirm = true
                                            },
                                            enabled = !isCancelling && !isMarkingReceived,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(52.dp)
                                                .testTag("cancel_booking_button"),
                                            shape = RoundedCornerShape(26.dp),
                                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                                                contentColor = MaterialTheme.colorScheme.error
                                            )
                                        ) {
                                            if (isCancelling) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    color = MaterialTheme.colorScheme.error,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Cancelling...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            } else {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Cancel,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Cancel Booking", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Generous bottom spacer so the last button can be scrolled up clearly and comfortably
                Spacer(modifier = Modifier.height(32.dp))
                }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                ) {
                    TopHeaderScrollScrim(
                        isScrolling = scrollState.canScrollBackward,
                        hazeState = detailHazeState,
                        scrollOffset = scrollState.value.toFloat(),
                        scrollOffsetProvider = { scrollState.value.toFloat() }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = rememberScrollUnderHeaderTopPadding(extraPadding = 8.dp))
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { headerHeightPx = it.height }
                    ) {
                        // Header Bar: Serial No. Pill on Left | Edit, Delete, Close Icons on Right
                        val headerShape = RoundedCornerShape(percent = 50)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(headerShape)
                                .then(
                                    when {
                                        isMaterialLookDialog -> Modifier.material3SoftBlurSurface(
                                            backdrop = detailPopupKyantBackdrop,
                                            shape = headerShape,
                                            blurRadius = 22.dp,
                                            darkAlpha = 0.64f,
                                            lightAlpha = 0.72f
                                        )
                                        useRealGlassHeader -> Modifier
                                            .liquidGlassNav(
                                                shape = headerShape,
                                                backdrop = detailPopupKyantBackdrop,
                                                area = com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
                                            )
                                            .glassEdge(headerShape, com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS)
                                        else -> Modifier
                                            .background(
                                                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                shape = headerShape
                                            )
                                            .border(
                                                width = 0.75.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                shape = headerShape
                                            )
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = sectionAccentColor
                            ) {
                                Text(
                                    text = "Serial No. ${record.serialNumber.ifBlank { "01" }}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            if (record.isCancelled) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = if (isDark) Color(0xFF450A0A) else Color(0xFFFEE2E2),
                                    border = BorderStroke(1.dp, if (isDark) Color(0xFF991B1B) else Color(0xFFFCA5A5))
                                ) {
                                    Text(
                                        text = "CANCELLED",
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            } else if (record.isReceived) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = if (isDark) Color(0xFF064E3B) else Color(0xFFD1FAE5),
                                    border = BorderStroke(1.dp, if (isDark) Color(0xFF059669) else Color(0xFF6EE7B7))
                                ) {
                                    Text(
                                        text = "RECEIVED",
                                        color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF059669),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    onDismiss()
                                    onEdit(record)
                                },
                                modifier = Modifier.testTag("edit_record_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Record",
                                    tint = sectionAccentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.testTag("delete_record_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Record",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("close_detail_dialog")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close View",
                                    tint = if (isDark) Color(0xFFCBD5E1) else Color(0xFF64748B),
                                    modifier = Modifier.size(26.dp)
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

    // Cancel Booking Confirmation Dialog
    if (showCancelConfirm) {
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
                Text("Are you sure you want to cancel this booking? This will restore allocated stock back to inventory and mark the booking as cancelled.") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirm = false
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
                                val today = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
                                val updatedRecord = record.copy(
                                    isCancelled = true,
                                    cancelledDate = today,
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

    // Mark Booking as Received Confirmation Dialog
    if (showReceivedConfirm) {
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
                Text("Are you sure you want to mark this booking as Received?") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReceivedConfirm = false
                        coroutineScope.launch {
                            isMarkingReceived = true
                            try {
                                val today = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
                                val updatedRecord = record.copy(
                                    isReceived = true,
                                    receivedDate = today,
                                    timestamp = System.currentTimeMillis()
                                )

                                onUpdateRecord(updatedRecord)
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
                                        showShareReceiptConfirm = true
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
                            val caption = "Dear ${if (record.farmerName.isBlank()) "Farmer" else record.farmerName}, here is your official digital receipt from Baagbaan Boi (Serial #${record.serialNumber})."
                            if (receiptPreviewBitmap != null) {
                                val uri = com.example.util.ReceiptGenerator.saveReceiptImageAndGetUri(context, receiptPreviewBitmap!!, record.serialNumber)
                                if (uri != null) {
                                    com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                        context = context,
                                        rawPhone = record.contactNumber,
                                        mediaUri = uri,
                                        messageText = caption
                                    )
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

