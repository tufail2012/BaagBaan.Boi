package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CropRecord
import com.example.data.FarmerContact
import com.example.data.GardenPlanningEntry
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.util.ReceiptData
import com.example.util.ReceiptGenerator
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SavedFarmerMatch(
    val name: String,
    val phone: String,
    val village: String
)

data class DuplicateBookingMatch(
    val serialNumber: String,
    val farmerName: String,
    val summary: String,
    val bookingDate: String
)

data class PostSaveBookingSnapshot(
    val serialNumber: String,
    val farmerName: String,
    val contactNumber: String,
    val serviceCategory: String,
    val recordType: String,
    val receiptData: ReceiptData,
    val confirmationMessage: String
)

/**
 * Shared top-level state for the dismissible post-save confirmation bar/sheet
 * shown immediately after a new booking is saved (survives tab switches).
 */
object PostSaveBookingActionState {
    var activeSnapshot by mutableStateOf<PostSaveBookingSnapshot?>(null)
        private set

    fun show(snapshot: PostSaveBookingSnapshot) {
        activeSnapshot = snapshot
    }

    fun dismiss() {
        activeSnapshot = null
    }
}

object SavedFarmerLookupHelper {
    fun last10Digits(raw: String?): String {
        val digits = raw.orEmpty().filter { it.isDigit() }
        return if (digits.length >= 10) digits.takeLast(10) else ""
    }

    fun formatIndianPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        val local = if (digits.length >= 10) digits.takeLast(10) else digits
        return "+91 $local"
    }

    fun findPhoneMatch(
        rawPhone: String,
        contacts: List<FarmerContact>,
        cropRecords: List<CropRecord>,
        gardenEntries: List<GardenPlanningEntry>
    ): SavedFarmerMatch? {
        val target = last10Digits(rawPhone)
        if (target.length < 10) return null

        contacts
            .sortedByDescending { it.timestamp }
            .firstOrNull { last10Digits(it.phone) == target && (it.name.isNotBlank() || it.address.isNotBlank()) }
            ?.let {
                return SavedFarmerMatch(
                    name = it.name.trim(),
                    phone = formatIndianPhone(it.phone),
                    village = it.address.trim()
                )
            }

        cropRecords
            .sortedByDescending { it.timestamp }
            .firstOrNull { last10Digits(it.contactNumber) == target && (it.farmerName.isNotBlank() || it.farmerAddress.isNotBlank()) }
            ?.let {
                return SavedFarmerMatch(
                    name = it.farmerName.trim(),
                    phone = formatIndianPhone(it.contactNumber),
                    village = it.farmerAddress.trim()
                )
            }

        gardenEntries
            .sortedByDescending { it.timestamp }
            .firstOrNull { last10Digits(it.contactNumber) == target && (it.farmerName.isNotBlank() || it.farmerAddress.isNotBlank()) }
            ?.let {
                return SavedFarmerMatch(
                    name = it.farmerName.trim(),
                    phone = formatIndianPhone(it.contactNumber),
                    village = it.farmerAddress.trim()
                )
            }

        return null
    }

    fun findDuplicateCropBooking(
        existingRecords: List<CropRecord>,
        phone: String,
        farmerName: String,
        serviceType: String,
        bookingDate: String
    ): DuplicateBookingMatch? {
        val normPhone = last10Digits(phone)
        val normName = farmerName.trim().lowercase()
        val normService = serviceType.trim().lowercase()
        val normDate = bookingDate.trim()
        if (normDate.isEmpty() || (normPhone.isEmpty() && normName.isEmpty())) return null

        val match = existingRecords.firstOrNull { rec ->
            if (rec.paymentStatus.contains("cancel", ignoreCase = true)) return@firstOrNull false
            if (!rec.serviceType.trim().equals(normService, ignoreCase = true)) return@firstOrNull false
            if (rec.bookingDate.trim() != normDate) return@firstOrNull false

            val recPhone = last10Digits(rec.contactNumber)
            if (normPhone.isNotEmpty()) {
                recPhone == normPhone
            } else {
                rec.farmerName.trim().lowercase() == normName
            }
        } ?: return null

        val varietyLabel = match.plantVariety.ifBlank { match.serviceType }
        val qtyLabel = if (match.quantity > 0) "${match.quantity} units" else ""
        val summary = if (qtyLabel.isNotEmpty()) "$varietyLabel • $qtyLabel" else varietyLabel
        return DuplicateBookingMatch(
            serialNumber = match.serialNumber.ifBlank { "N/A" },
            farmerName = match.farmerName.ifBlank { "Unnamed Farmer" },
            summary = summary,
            bookingDate = match.bookingDate
        )
    }

    fun findDuplicateGardenBooking(
        existingEntries: List<GardenPlanningEntry>,
        phone: String,
        farmerName: String,
        bookingDate: String
    ): DuplicateBookingMatch? {
        val normPhone = last10Digits(phone)
        val normName = farmerName.trim().lowercase()
        val normDate = bookingDate.trim()
        if (normDate.isEmpty() || (normPhone.isEmpty() && normName.isEmpty())) return null

        val match = existingEntries.firstOrNull { entry ->
            if (entry.paymentStatus.contains("cancel", ignoreCase = true)) return@firstOrNull false
            if (entry.bookingDate.trim() != normDate) return@firstOrNull false

            val entryPhone = last10Digits(entry.contactNumber)
            if (normPhone.isNotEmpty()) {
                entryPhone == normPhone
            } else {
                entry.farmerName.trim().lowercase() == normName
            }
        } ?: return null

        val plantTotal = Math.round(match.totalKanalArea * match.plantsPerKanal).toInt()
        val varietyLabel = match.plantVariety.ifBlank { "Garden Planning" }
        val summary = if (plantTotal > 0) "$varietyLabel • $plantTotal plants" else varietyLabel
        return DuplicateBookingMatch(
            serialNumber = match.serialNumber.ifBlank { "N/A" },
            farmerName = match.farmerName.ifBlank { "Unnamed Farmer" },
            summary = summary,
            bookingDate = match.bookingDate
        )
    }
}

/**
 * Clean ModalBottomSheet listing saved [FarmerContact] records with instant search
 * by name, phone, or village. Strictly uses WindowInsets(0,0,0,0) and zero cyclic backdrops.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedFarmersPickerSheet(
    contacts: List<FarmerContact>,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    onSelectFarmer: (SavedFarmerMatch) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = rememberHaptics()
    var query by remember { mutableStateOf("") }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isLiquidGlass = LiquidGlassPreference.enabled
    val isMaterialLook = MaterialLookPreference.enabled

    val sheetBg = when {
        isAmoled -> Color(0xFF0C0C0E)
        isDark -> if (isLiquidGlass) Color(0xFF141820) else Color(0xFF1C2028)
        isMaterialLook -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> Color.White
    }
    val cardBg = when {
        isAmoled -> Color(0xFF16161A)
        isDark -> Color.White.copy(alpha = 0.06f)
        else -> Color(0xFFF4F6FA)
    }
    val primaryText = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    val filtered = remember(contacts, query) {
        val trimmed = query.trim().lowercase()
        val sorted = contacts.sortedByDescending { it.timestamp }
        if (trimmed.isEmpty()) sorted
        else sorted.filter { c ->
            c.name.lowercase().contains(trimmed) ||
                c.phone.lowercase().contains(trimmed) ||
                c.address.lowercase().contains(trimmed)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        modifier = Modifier.testTag("saved_farmers_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = navBarBottom + 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Saved Farmers",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText
                        )
                        Text(
                            text = "${contacts.size} saved contacts • 1-tap auto-fill",
                            fontSize = 12.sp,
                            color = secondaryText
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = secondaryText
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search name, phone, or village", fontSize = 13.5.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = secondaryText,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = secondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else null,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = secondaryText.copy(alpha = 0.25f),
                    focusedContainerColor = cardBg,
                    unfocusedContainerColor = cardBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("saved_farmers_search_input")
            )

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (contacts.isEmpty()) "No saved farmers yet" else "No matching farmers found",
                        fontSize = 14.sp,
                        color = secondaryText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filtered, key = { it.id }) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                    onSelectFarmer(
                                        SavedFarmerMatch(
                                            name = contact.name.trim(),
                                            phone = SavedFarmerLookupHelper.formatIndianPhone(contact.phone),
                                            village = contact.address.trim()
                                        )
                                    )
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("saved_farmer_item_${contact.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = contact.name.ifBlank { "Unnamed Contact" },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (contact.phone.isNotBlank()) {
                                        Text(
                                            text = contact.phone,
                                            fontSize = 12.5.sp,
                                            color = secondaryText,
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                            maxLines = 1
                                        )
                                    }
                                    if (contact.address.isNotBlank()) {
                                        Text(
                                            text = "• ${contact.address}",
                                            fontSize = 12.5.sp,
                                            color = secondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(
                            color = secondaryText.copy(alpha = 0.12f),
                            modifier = Modifier.padding(start = 64.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Subtle single-row inline 1-tap auto-fill pill shown inside the Phone accordion
 * when a 10-digit phone number matches an existing farmer while Name or Village is blank.
 */
@Composable
fun InlinePhoneMatchPill(
    match: SavedFarmerMatch,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onAutoFill: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val detail = buildString {
        append("Found: ")
        append(match.name.ifBlank { "Farmer" })
        if (match.village.isNotBlank()) {
            append(" • ")
            append(match.village)
        }
        append(" — Auto-fill")
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f))
            .border(
                width = 0.75.dp,
                color = accentColor.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable {
                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                onAutoFill()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("inline_phone_match_autofill_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = detail,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark || isAmoled) Color.White else accentColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Compact 1-tap pill for filling the remembered unit rate for a selected variety.
 */
@Composable
fun LastRateQuickFillPill(
    formattedRate: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    Row(
        modifier = modifier
            .padding(top = 6.dp)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f))
            .border(0.6.dp, accentColor.copy(alpha = 0.35f), CircleShape)
            .clickable {
                haptics.play(Haptic.Select, HapticArea.SWITCHES_AND_SLIDERS)
                onApply()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("last_rate_quick_fill_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "Last rate: ₹$formattedRate",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark || isAmoled) Color.White else accentColor,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
    }
}

/**
 * Live summary pill inside the Advance / Paid accordion showing Paid ₹X • Due ₹Y.
 */
@Composable
fun AdvanceSummaryPill(
    paidAmount: Double,
    dueAmount: Double,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val paidText = AppFormatter.formatMoneyWhole(paidAmount)
    val dueText = AppFormatter.formatMoneyWhole(dueAmount.coerceAtLeast(0.0))
    val isFullyPaid = dueAmount <= 0.5 && paidAmount > 0.0
    val tint = when {
        isFullyPaid -> if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
        else -> if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFB45309)
    }
    Row(
        modifier = modifier
            .padding(top = 6.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f))
            .border(0.6.dp, tint.copy(alpha = 0.28f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("advance_summary_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AccountBalanceWallet,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "Paid $paidText • Due $dueText",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Smart duplicate booking confirmation dialog shown before committing a NEW booking.
 */
@Composable
fun DuplicateBookingGuardDialog(
    match: DuplicateBookingMatch,
    onCancel: () -> Unit,
    onSaveAnyway: () -> Unit
) {
    val haptics = rememberHaptics()
    LaunchedEffect(match) {
        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
    }
    MorphAlertDialog(
        onDismissRequest = onCancel,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Possible Duplicate Booking",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "A similar active booking already exists for this date:",
                    fontSize = 13.5.sp
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Serial #${match.serialNumber}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(text = match.farmerName, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        Text(text = match.summary, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "Date: ${match.bookingDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        dismissButton = {
            val requestClose = LocalMorphDialogRequestClose.current
            TextButton(
                onClick = { requestClose { onCancel() } },
                modifier = Modifier.testTag("duplicate_booking_cancel_button")
            ) {
                Text("Cancel")
            }
        },
        confirmButton = {
            val requestClose = LocalMorphDialogRequestClose.current
            TextButton(
                onClick = {
                    haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                    requestClose { onSaveAnyway() }
                },
                modifier = Modifier.testTag("duplicate_booking_save_anyway_button")
            ) {
                Text("Save Anyway", color = Color(0xFFD97706), fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Dismissible sleek confirmation banner/sheet shown at the root right after saving
 * a new booking, offering 3 instant 1-tap actions while respecting all 3 visual modes.
 */
@Composable
fun PostSaveBookingActionSheet(
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color,
    onDoneNewEntry: (PostSaveBookingSnapshot) -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = PostSaveBookingActionState.activeSnapshot
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var pendingUnsavedReceipt by remember { mutableStateOf<Pair<android.net.Uri, String>?>(null) }
    var isGeneratingReceipt by remember { mutableStateOf(false) }

    val isLiquidGlass = LiquidGlassPreference.enabled
    val isMaterialLook = MaterialLookPreference.enabled
    val surfaceBg = when {
        isAmoled -> Color(0xFF0E1014)
        isDark -> if (isLiquidGlass) Color(0xE8161B24) else Color(0xFF1C212A)
        isMaterialLook -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.White
    }
    val borderColor = when {
        isAmoled -> Color.White.copy(alpha = 0.22f)
        isDark -> Color.White.copy(alpha = 0.16f)
        else -> Color.Black.copy(alpha = 0.08f)
    }
    val primaryText = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val emerald = Color(0xFF25D366)

    // Wait until the full-screen confirmation checkmark overlay lifts before showing this sheet.
    val visible = snapshot != null && !BookingConfirmationState.visible

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 2 },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = navBarBottom + 86.dp)
    ) {
        snapshot?.let { data ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = surfaceBg,
                shadowElevation = if (isDark || isAmoled) 10.dp else 14.dp,
                border = BorderStroke(0.75.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_save_action_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = emerald,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Saved • Serial #${data.serialNumber}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryText,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${data.farmerName.ifBlank { "Farmer" }} • ${data.serviceCategory}",
                                fontSize = 12.5.sp,
                                color = secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { PostSaveBookingActionState.dismiss() },
                            modifier = Modifier.testTag("post_save_dismiss_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = secondaryText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isGeneratingReceipt) return@Button
                                if (data.contactNumber.isBlank()) {
                                    Toast.makeText(context, "No phone number on this booking", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                isGeneratingReceipt = true
                                scope.launch {
                                    val uri = withContext(Dispatchers.IO) {
                                        try {
                                            val bmp = ReceiptGenerator.generateReceiptBitmap(data.receiptData, context)
                                            ReceiptGenerator.saveReceiptImageAndGetUri(context, bmp, data.serialNumber)
                                        } catch (_: Exception) {
                                            null
                                        }
                                    }
                                    isGeneratingReceipt = false
                                    if (uri != null) {
                                        val greetingName = if (data.farmerName.isNotBlank()) " ${data.farmerName.trim()}" else ""
                                        val caption = "Asalamualaikum$greetingName, here is your official digital receipt from BaagBaan Boi (Serial #${data.serialNumber})."
                                        val isSaved = WhatsAppHelper.isPhoneSavedInContacts(context, data.contactNumber)
                                        if (isSaved == true) {
                                            WhatsAppHelper.sendWhatsAppMedia(
                                                context = context,
                                                rawPhone = data.contactNumber,
                                                mediaUri = uri,
                                                messageText = caption
                                            )
                                        } else {
                                            pendingUnsavedReceipt = uri to caption
                                        }
                                    } else {
                                        Toast.makeText(context, "Unable to generate receipt image", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            enabled = !isGeneratingReceipt,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = emerald,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("post_save_whatsapp_receipt_button")
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "WhatsApp Receipt",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                if (data.contactNumber.isBlank()) {
                                    Toast.makeText(context, "No phone number on this booking", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                WhatsAppHelper.openWhatsAppChat(
                                    context = context,
                                    rawPhone = data.contactNumber,
                                    messageText = data.confirmationMessage
                                )
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = emerald.copy(alpha = if (isDark || isAmoled) 0.20f else 0.13f),
                                contentColor = if (isDark || isAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("post_save_whatsapp_confirm_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "WhatsApp Confirm",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            PostSaveBookingActionState.dismiss()
                            onDoneNewEntry(data)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f),
                            contentColor = accentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("post_save_done_new_entry_button")
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Done / New Entry",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    val activeSnapshot = snapshot
    pendingUnsavedReceipt?.let { (uri, caption) ->
        if (activeSnapshot != null) {
            WhatsAppUnsavedReceiptDialog(
                farmerName = activeSnapshot.farmerName,
                phoneNumber = activeSnapshot.contactNumber,
                isPdf = false,
                onOpenChatPasteReceipt = {
                    pendingUnsavedReceipt = null
                    WhatsAppHelper.openUnsavedWhatsAppChatWithReceiptReady(
                        context = context,
                        rawPhone = activeSnapshot.contactNumber,
                        mediaUri = uri,
                        messageText = caption,
                        fileName = "BaagBaan_Receipt_${activeSnapshot.serialNumber.ifBlank { "Form" }}_${System.currentTimeMillis()}.png"
                    )
                },
                onTryDirectSend = {
                    pendingUnsavedReceipt = null
                    WhatsAppHelper.sendWhatsAppMedia(
                        context = context,
                        rawPhone = activeSnapshot.contactNumber,
                        mediaUri = uri,
                        messageText = caption
                    )
                },
                onSaveContactFirst = {
                    WhatsAppHelper.openAddContactIntent(
                        context = context,
                        farmerName = activeSnapshot.farmerName,
                        rawPhone = activeSnapshot.contactNumber
                    )
                },
                onDismiss = { pendingUnsavedReceipt = null }
            )
        }
    }
}
