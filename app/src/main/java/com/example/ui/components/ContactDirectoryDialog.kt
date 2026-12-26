@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.example.ui.components

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.ui.components.BrandedPullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.zIndex
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.util.rememberScrollHapticFeedback
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosPressable
import com.example.ui.animation.iosSwipeBack
import com.example.ui.components.pressScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.boostTextWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppDatabase
import com.example.data.BusinessInfoRepository
import com.example.data.CropRecord
import com.example.data.FarmerContact
import com.example.data.GardenPlanningEntry
import com.example.data.PAYFLOW_REASON_CHIPS
import com.example.data.PayFlowParty
import com.example.data.PayFlowRepository
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.data.calculateTotalAmount
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.util.SerialNumberUtils
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private const val CONTACT_DIALOG_REAL_GLASS = true
private const val PREFS_SAVED_PHONE_CONTACTS = "agri_saved_phone_contacts"
private const val KEY_SAVED_PHONE_SET = "saved_contacts_keys"

fun loadSavedPhoneKeys(context: Context): Set<String> {
    val prefs = context.getSharedPreferences(PREFS_SAVED_PHONE_CONTACTS, Context.MODE_PRIVATE)
    return prefs.getStringSet(KEY_SAVED_PHONE_SET, emptySet())?.toSet() ?: emptySet()
}

fun persistSavedPhoneKey(context: Context, key: String) {
    if (key.isBlank()) return
    val prefs = context.getSharedPreferences(PREFS_SAVED_PHONE_CONTACTS, Context.MODE_PRIVATE)
    val current = prefs.getStringSet(KEY_SAVED_PHONE_SET, emptySet())?.toMutableSet() ?: mutableSetOf()
    current.add(key)
    prefs.edit().putStringSet(KEY_SAVED_PHONE_SET, current).apply()
}

fun getContactKeys(name: String, phone: String, serialNumber: String = ""): List<String> {
    val keys = mutableListOf<String>()
    val cleanDigits = phone.filter { it.isDigit() }.takeLast(10)
    if (cleanDigits.isNotEmpty()) {
        keys.add(cleanDigits)
    }
    val nameTrimmed = name.trim().lowercase()
    if (nameTrimmed.isNotEmpty()) {
        keys.add(nameTrimmed)
        if (serialNumber.isNotBlank()) {
            keys.add("${serialNumber.trim().lowercase()} $nameTrimmed")
        }
    }
    return keys
}

fun queryDeviceContactsKeys(context: Context): Set<String> {
    val foundKeys = mutableSetOf<String>()
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
        try {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            )
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null
            )
            cursor?.use {
                val numberIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                while (it.moveToNext()) {
                    if (numberIdx >= 0) {
                        val num = it.getString(numberIdx) ?: ""
                        val clean = num.filter { c -> c.isDigit() }.takeLast(10)
                        if (clean.isNotEmpty()) {
                            foundKeys.add(clean)
                        }
                    }
                    if (nameIdx >= 0) {
                        val n = it.getString(nameIdx) ?: ""
                        val trimmed = n.trim().lowercase()
                        if (trimmed.isNotEmpty()) {
                            foundKeys.add(trimmed)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore permission or cursor failure
        }
    }
    return foundKeys
}

data class ContactDisplayItem(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String,
    val category: String,
    val serialNumber: String = "",
    val isFromCropRecords: Boolean = false,
    val associatedService: String = "",
    val totalAmount: Double = 0.0,
    val amountPaid: Double = 0.0,
    val paymentStatus: String = "Pending",
    val orderCount: Int = 0,
    val totalBookedAmount: Double = 0.0,
    val totalPaidAmount: Double = 0.0,
    val netPendingAmount: Double = 0.0,
    val payFlowNetBalance: Double = 0.0,
    val lastActivityTimestamp: Long = 0L,
    val notes: String = "",
    val isDbBacked: Boolean = false
)

private val CRM_WHITESPACE_REGEX = Regex("\\s+")

private data class ContactsCrmBaseData(
    val baseContacts: List<ContactDisplayItem> = emptyList(),
    val availableVillages: List<Pair<String, Int>> = emptyList()
)

private data class ContactsCrmFilteredData(
    val filterCounts: Map<ContactCrmFilter, Int> = emptyMap(),
    val displayedContacts: List<ContactDisplayItem> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDirectoryDialog(
    onDismiss: () -> Unit,
    customPaletteColor: Color? = null,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context, scope) }

    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }

    val haptics = rememberHaptics()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(ContactCrmFilter.ALL) }
    var selectedVillage by remember { mutableStateOf<String?>(null) }
    var showVillageDropdown by remember { mutableStateOf(false) }
    var selectedSortOrder by remember { mutableStateOf(ContactSortOrder.HIGHEST_DUE) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val contactsReduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(140)
            try {
                searchFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        } else {
            focusManager.clearFocus()
        }
    }

    // Expanded Contact Detail State
    var selectedContactForDetails by remember { mutableStateOf<ContactDisplayItem?>(null) }
    // Delete Contact State
    var contactToDelete by remember { mutableStateOf<ContactDisplayItem?>(null) }

    // Saved to Phone Keys State
    var savedPhoneKeys by remember { mutableStateOf(loadSavedPhoneKeys(context)) }

    // Refresh device contacts on start and when resuming lifecycle
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val deviceKeys = queryDeviceContactsKeys(context)
                if (deviceKeys.isNotEmpty()) {
                    val updated = savedPhoneKeys + deviceKeys
                    savedPhoneKeys = updated
                    val prefs = context.getSharedPreferences(PREFS_SAVED_PHONE_CONTACTS, Context.MODE_PRIVATE)
                    prefs.edit().putStringSet(KEY_SAVED_PHONE_SET, updated).apply()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Load custom contacts from DB
    val dbContacts by db.farmerContactDao().getAllContacts().collectAsState(initial = emptyList())

    // Load Crop Records to aggregate farmer contacts automatically
    val cropRecords by db.cropRecordDao().getAllRecords().collectAsState(initial = emptyList())

    // Load Garden Planning entries to aggregate farmer contacts and serial numbers
    val gardenPlanningEntries by db.gardenPlanningDao().getAllEntries().collectAsState(initial = emptyList())

    // Load PayFlow parties & transactions for 360-degree CRM khata aggregation
    val payFlowParties by db.payFlowDao().getAllParties().collectAsState(initial = emptyList())
    val payFlowTransactions by db.payFlowDao().getAllTransactions().collectAsState(initial = emptyList())

    var deletedContactKeys by remember { mutableStateOf(setOf<String>()) }

    // Auto-sync crop booking & garden planning farmer contacts to DB contacts table
    LaunchedEffect(cropRecords, gardenPlanningEntries, deletedContactKeys) {
        if (cropRecords.isNotEmpty() || gardenPlanningEntries.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                val allContacts = db.farmerContactDao().getAllContactsSync()
                val existingPhones = allContacts.mapNotNull { 
                    val clean = it.phone.filter { c -> c.isDigit() }.takeLast(10)
                    if (clean.isNotEmpty()) clean else null
                }.toMutableSet()
                val existingNamesWithoutPhone = allContacts.filter { 
                    it.phone.isBlank() 
                }.map { it.name.trim().lowercase() }.toMutableSet()

                cropRecords.forEach { record ->
                    val cleanPhone = record.contactNumber.filter { it.isDigit() }.takeLast(10)
                    val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${record.farmerName.trim().lowercase()}"
                    if ((record.farmerName.isNotBlank() || record.contactNumber.isNotBlank()) && !deletedContactKeys.contains(key)) {
                        val alreadyExists = if (cleanPhone.isNotEmpty()) {
                            existingPhones.contains(cleanPhone)
                        } else {
                            existingNamesWithoutPhone.contains(record.farmerName.trim().lowercase())
                        }

                        if (!alreadyExists) {
                            if (cleanPhone.isNotEmpty()) existingPhones.add(cleanPhone)
                            else existingNamesWithoutPhone.add(record.farmerName.trim().lowercase())

                            db.farmerContactDao().insertContact(
                                FarmerContact(
                                    name = record.farmerName.ifBlank { "Farmer" },
                                    phone = record.contactNumber,
                                    address = record.farmerAddress,
                                    category = "Farmer"
                                )
                            )
                        }
                    }
                }
                gardenPlanningEntries.forEach { entry ->
                    val cleanPhone = entry.contactNumber.filter { it.isDigit() }.takeLast(10)
                    val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${entry.farmerName.trim().lowercase()}"
                    if ((entry.farmerName.isNotBlank() || entry.contactNumber.isNotBlank()) && !deletedContactKeys.contains(key)) {
                        val alreadyExists = if (cleanPhone.isNotEmpty()) {
                            existingPhones.contains(cleanPhone)
                        } else {
                            existingNamesWithoutPhone.contains(entry.farmerName.trim().lowercase())
                        }

                        if (!alreadyExists) {
                            if (cleanPhone.isNotEmpty()) existingPhones.add(cleanPhone)
                            else existingNamesWithoutPhone.add(entry.farmerName.trim().lowercase())

                            db.farmerContactDao().insertContact(
                                FarmerContact(
                                    name = entry.farmerName.ifBlank { "Farmer" },
                                    phone = entry.contactNumber,
                                    address = entry.farmerAddress,
                                    category = "Farmer"
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    // Enriched 360-degree CRM contact join computed off the main thread (keeps prior list cached while updating)
    val crmBaseData by produceState(
        initialValue = ContactsCrmBaseData(),
        keys = arrayOf(
            dbContacts,
            cropRecords,
            gardenPlanningEntries,
            payFlowParties,
            payFlowTransactions,
            deletedContactKeys
        )
    ) {
        value = withContext(Dispatchers.Default) {
            val list = mutableListOf<ContactDisplayItem>()
            val phoneSet = mutableSetOf<String>()
            val nameWithoutPhoneSet = mutableSetOf<String>()

            fun enrichItem(
                id: Long,
                name: String,
                phone: String,
                address: String,
                category: String,
                serialNumber: String,
                isFromCropRecords: Boolean,
                associatedService: String,
                notes: String,
                fallbackTimestamp: Long,
                isDbBacked: Boolean
            ): ContactDisplayItem {
                val matchedCrops = cropRecords.filter {
                    matchesFarmerIdentity(phone, name, it.contactNumber, it.farmerName)
                }
                val matchedGardens = gardenPlanningEntries.filter {
                    matchesFarmerIdentity(phone, name, it.contactNumber, it.farmerName)
                }
                val (_, matchedPfTx) = findMatchedPayFlowPartiesAndTx(
                    contactPhone = phone,
                    contactName = name,
                    parties = payFlowParties,
                    transactions = payFlowTransactions
                )
                val totals = computeFarmerStatementTotals(matchedCrops, matchedGardens, matchedPfTx)
                val orderCount = matchedCrops.count { !it.isCancelled } + matchedGardens.size
                val lastCropTs = matchedCrops.maxOfOrNull { it.timestamp } ?: 0L
                val lastGardenTs = matchedGardens.maxOfOrNull { it.timestamp } ?: 0L
                val lastPfTs = matchedPfTx.maxOfOrNull { maxOf(it.dateMillis, it.createdAt) } ?: 0L
                val lastActivity = maxOf(fallbackTimestamp, lastCropTs, lastGardenTs, lastPfTs)

                val resolvedSerial = when {
                    serialNumber.isNotBlank() -> serialNumber
                    category.contains("Garden", ignoreCase = true) ->
                        matchedGardens.firstOrNull { it.serialNumber.isNotBlank() }?.serialNumber
                            ?: matchedCrops.firstOrNull { it.serialNumber.isNotBlank() }?.serialNumber.orEmpty()
                    else ->
                        matchedCrops.firstOrNull { it.serialNumber.isNotBlank() }?.serialNumber
                            ?: matchedGardens.firstOrNull { it.serialNumber.isNotBlank() }?.serialNumber.orEmpty()
                }

                val resolvedStatus = when {
                    totals.netPending > 0.01 -> "Pending"
                    orderCount > 0 || matchedPfTx.isNotEmpty() -> "Cleared"
                    else -> "Settled"
                }

                return ContactDisplayItem(
                    id = id,
                    name = name,
                    phone = phone,
                    address = address,
                    category = category,
                    serialNumber = resolvedSerial,
                    isFromCropRecords = isFromCropRecords,
                    associatedService = associatedService,
                    totalAmount = totals.bookingsTotal,
                    amountPaid = totals.bookingsPaid,
                    paymentStatus = resolvedStatus,
                    orderCount = orderCount,
                    totalBookedAmount = totals.bookingsTotal,
                    totalPaidAmount = totals.bookingsPaid + totals.payFlowGot,
                    netPendingAmount = totals.netPending,
                    payFlowNetBalance = totals.payFlowNet,
                    lastActivityTimestamp = lastActivity,
                    notes = notes,
                    isDbBacked = isDbBacked
                )
            }

            // 1. Saved DB contacts
            dbContacts.forEach { fc ->
                val cleanPhone = normalizeLast10Digits(fc.phone)
                val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${fc.name.trim().lowercase()}"
                if (!deletedContactKeys.contains(key)) {
                    list.add(
                        enrichItem(
                            id = fc.id,
                            name = fc.name,
                            phone = fc.phone,
                            address = fc.address,
                            category = fc.category,
                            serialNumber = "",
                            isFromCropRecords = false,
                            associatedService = "",
                            notes = fc.notes,
                            fallbackTimestamp = fc.timestamp,
                            isDbBacked = true
                        )
                    )
                    if (cleanPhone.isNotEmpty()) phoneSet.add(cleanPhone)
                    else if (fc.name.isNotBlank()) nameWithoutPhoneSet.add(fc.name.trim().lowercase())
                }
            }

            // 2. Auto-discovered Crop / Booking Records not yet in list
            cropRecords.forEach { record ->
                val cleanPhone = normalizeLast10Digits(record.contactNumber)
                val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${record.farmerName.trim().lowercase()}"
                val isAlreadyPresent = if (cleanPhone.isNotEmpty()) {
                    phoneSet.contains(cleanPhone)
                } else {
                    nameWithoutPhoneSet.contains(record.farmerName.trim().lowercase())
                }
                if (!deletedContactKeys.contains(key) && !isAlreadyPresent && (cleanPhone.isNotEmpty() || record.farmerName.isNotBlank())) {
                    if (cleanPhone.isNotEmpty()) phoneSet.add(cleanPhone)
                    else nameWithoutPhoneSet.add(record.farmerName.trim().lowercase())
                    list.add(
                        enrichItem(
                            id = record.id,
                            name = record.farmerName,
                            phone = record.contactNumber,
                            address = record.farmerAddress,
                            category = "Farmer (${record.serviceType})",
                            serialNumber = record.serialNumber,
                            isFromCropRecords = true,
                            associatedService = record.serviceType,
                            notes = "",
                            fallbackTimestamp = record.timestamp,
                            isDbBacked = false
                        )
                    )
                }
            }

            // 3. Auto-discovered Garden Planning entries not yet in list
            gardenPlanningEntries.forEach { entry ->
                val cleanPhone = normalizeLast10Digits(entry.contactNumber)
                val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${entry.farmerName.trim().lowercase()}"
                val isAlreadyPresent = if (cleanPhone.isNotEmpty()) {
                    phoneSet.contains(cleanPhone)
                } else {
                    nameWithoutPhoneSet.contains(entry.farmerName.trim().lowercase())
                }
                if (!deletedContactKeys.contains(key) && !isAlreadyPresent && (cleanPhone.isNotEmpty() || entry.farmerName.isNotBlank())) {
                    if (cleanPhone.isNotEmpty()) phoneSet.add(cleanPhone)
                    else nameWithoutPhoneSet.add(entry.farmerName.trim().lowercase())
                    list.add(
                        enrichItem(
                            id = entry.id,
                            name = entry.farmerName,
                            phone = entry.contactNumber,
                            address = entry.farmerAddress,
                            category = "Farmer (Garden Planning)",
                            serialNumber = entry.serialNumber,
                            isFromCropRecords = false,
                            associatedService = "Garden Planning",
                            notes = "",
                            fallbackTimestamp = entry.timestamp,
                            isDbBacked = false
                        )
                    )
                }
            }

            // 4. Auto-discovered PayFlow parties not yet in list
            payFlowParties.forEach { party ->
                val cleanPhone = normalizeLast10Digits(party.phone)
                val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${party.name.trim().lowercase()}"
                val isAlreadyPresent = if (cleanPhone.isNotEmpty()) {
                    phoneSet.contains(cleanPhone)
                } else {
                    nameWithoutPhoneSet.contains(party.name.trim().lowercase())
                }
                if (!deletedContactKeys.contains(key) && !isAlreadyPresent && (cleanPhone.isNotEmpty() || party.name.isNotBlank())) {
                    if (cleanPhone.isNotEmpty()) phoneSet.add(cleanPhone)
                    else nameWithoutPhoneSet.add(party.name.trim().lowercase())
                    list.add(
                        enrichItem(
                            id = 0L,
                            name = party.name,
                            phone = party.phone,
                            address = party.address,
                            category = party.category.ifBlank { "PayFlow Party" },
                            serialNumber = "",
                            isFromCropRecords = false,
                            associatedService = "PayFlow",
                            notes = party.notes,
                            fallbackTimestamp = party.updatedAt,
                            isDbBacked = false
                        )
                    )
                }
            }

            val villageCounts = LinkedHashMap<String, Pair<String, Int>>()
            list.forEach { item ->
                val cleaned = item.address.trim().replace(CRM_WHITESPACE_REGEX, " ")
                if (cleaned.isNotEmpty()) {
                    val vKey = cleaned.lowercase(Locale.ROOT)
                    val existing = villageCounts[vKey]
                    villageCounts[vKey] = if (existing == null) cleaned to 1 else existing.first to (existing.second + 1)
                }
            }
            val villages = villageCounts.values
                .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase(Locale.ROOT) })

            ContactsCrmBaseData(
                baseContacts = list,
                availableVillages = villages
            )
        }
    }

    val baseContactsList = crmBaseData.baseContacts
    val availableVillages = crmBaseData.availableVillages

    // Off-main-thread search, village filter, counts, and sorting (keeps previous list cached during typing/filter changes)
    val crmFilteredData by produceState(
        initialValue = ContactsCrmFilteredData(),
        keys = arrayOf(baseContactsList, searchQuery, selectedVillage, selectedFilter, selectedSortOrder)
    ) {
        value = withContext(Dispatchers.Default) {
            val q = searchQuery.trim().lowercase()
            val searchMatched = if (q.isEmpty()) baseContactsList
            else baseContactsList.filter {
                it.name.lowercase().contains(q) ||
                    it.phone.contains(q) ||
                    it.address.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.serialNumber.lowercase().contains(q) ||
                    it.notes.lowercase().contains(q)
            }

            val targetVillage = selectedVillage?.trim()?.lowercase(Locale.ROOT)
            val villageFiltered = if (targetVillage.isNullOrEmpty()) {
                searchMatched
            } else {
                searchMatched.filter {
                    it.address.trim().replace(CRM_WHITESPACE_REGEX, " ").lowercase(Locale.ROOT) == targetVillage
                }
            }

            val counts = mapOf(
                ContactCrmFilter.ALL to villageFiltered.size,
                ContactCrmFilter.PENDING_DUE to villageFiltered.count { it.netPendingAmount > 0.01 },
                ContactCrmFilter.REPEAT_BUYERS to villageFiltered.count { it.orderCount >= 2 },
                ContactCrmFilter.RECENT to villageFiltered.size
            )

            val filtered = when (selectedFilter) {
                ContactCrmFilter.ALL -> villageFiltered
                ContactCrmFilter.PENDING_DUE -> villageFiltered.filter { it.netPendingAmount > 0.01 }
                ContactCrmFilter.REPEAT_BUYERS -> villageFiltered.filter { it.orderCount >= 2 }
                ContactCrmFilter.RECENT -> villageFiltered
            }
            val sorted = when (selectedSortOrder) {
                ContactSortOrder.HIGHEST_DUE -> filtered.sortedWith(
                    compareByDescending<ContactDisplayItem> { it.netPendingAmount }
                        .thenBy { it.name.lowercase(Locale.ROOT) }
                )
                ContactSortOrder.MOST_ORDERS -> filtered.sortedWith(
                    compareByDescending<ContactDisplayItem> { it.orderCount }
                        .thenByDescending { it.totalBookedAmount }
                        .thenBy { it.name.lowercase(Locale.ROOT) }
                )
                ContactSortOrder.ALPHA -> filtered.sortedBy { it.name.lowercase(Locale.ROOT) }
            }

            ContactsCrmFilteredData(
                filterCounts = counts,
                displayedContacts = sorted
            )
        }
    }

    val filterCounts = crmFilteredData.filterCounts
    val allContactsList = crmFilteredData.displayedContacts

    fun saveToSystemPhoneContacts(name: String, phone: String, address: String, serialNumber: String = "") {
        val keys = getContactKeys(name, phone, serialNumber)
        keys.forEach { persistSavedPhoneKey(context, it) }
        savedPhoneKeys = savedPhoneKeys + keys

        val formattedName = if (serialNumber.isNotBlank()) {
            "${serialNumber.trim()} ${name.trim()}".trim()
        } else {
            name.trim()
        }

        try {
            val intent = Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI).apply {
                putExtra(ContactsContract.Intents.Insert.NAME, formattedName)
                putExtra(ContactsContract.Intents.Insert.PHONE, phone)
                putExtra(ContactsContract.Intents.Insert.POSTAL, address)
                putExtra(ContactsContract.Intents.Insert.NOTES, "AgriCrop Farmer Contact")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to open contacts app: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun makePhoneCall(phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot make phone call", Toast.LENGTH_SHORT).show()
        }
    }

    val isDark = isAppInDarkMode()
    val contactsIsAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || contactsIsAmoled
    val isMaterialLookContacts = MaterialLookPreference.enabled
    val isLiquidGlassContacts = LiquidGlassPreference.enabled
    val useRealGlassContacts = !isMaterialLookContacts &&
        isLiquidGlassContacts &&
        isGlassSupported() &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        )
    val useRealGlassContactsMenu = !isMaterialLookContacts &&
        isLiquidGlassContacts &&
        isGlassSupported() &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
        )
    val contactAccent = if (isMaterialLookContacts) MaterialTheme.colorScheme.primary else getSectionAccentColor("Contact Directory", customPaletteColor = customPaletteColor)
    val contactsSurfaceBg = if (contactsIsAmoled) Color.Black else MaterialTheme.colorScheme.background
    val fallbackCardColor = if (contactsIsAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val secondaryTextColor = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)
    val fontVis = LocalFontVisibilityLevel.current
    val pendingDueTint = if (isDarkOrAmoled) Color(0xFFFF8A80) else Color(0xFFC62828)
    val pendingDueBg = if (isDarkOrAmoled) Color(0xFFC62828).copy(alpha = 0.24f) else Color(0xFFFFEBEE)

    val contactsHazeState = remember { HazeState() }
    val contactsWindowBackground = contactsSurfaceBg
    val contactsPaintBackdrop: ContentDrawScope.() -> Unit =
        remember(contactsWindowBackground) {
            {
                drawRect(contactsWindowBackground)
                drawContent()
            }
        }
    val contactsBackdrop = rememberLayerBackdrop(onDraw = contactsPaintBackdrop)
    val contactsOverlayBackdrop = rememberLayerBackdrop(onDraw = contactsPaintBackdrop)
    val contactListState = listState
    contactListState.rememberScrollHapticFeedback()
    val isContactsCollapsed by rememberIsLargeTitleCollapsed(contactListState)

    BackHandler(enabled = selectedContactForDetails == null) {
        if (isSearchExpanded) {
            isSearchExpanded = false
        } else {
            onDismiss()
        }
    }

    AnimatedContent(
        targetState = selectedContactForDetails,
        contentKey = { it?.let { c -> "${c.isDbBacked}_${c.id}_${c.phone}_${c.name}" } ?: "contacts_list" },
        transitionSpec = {
            if (targetState != null) {
                IosMotion.forwardTransition(contactsReduceMotion)
            } else {
                IosMotion.backTransition(contactsReduceMotion)
            }
        },
        label = "ContactDirectoryDetailTransition",
        modifier = modifier.fillMaxSize().background(contactsSurfaceBg)
    ) { activeContact ->
        if (activeContact == null) {
        val contactsWallpaperActive = isWallpaperActiveFor(
            screen = com.example.ui.theme.WallpaperScreen.CONTACTS,
            isDark = isDark,
            isAmoled = contactsIsAmoled
        )
        val pullToRefreshState = rememberPullToRefreshState()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (contactsWallpaperActive) Color.Transparent else contactsSurfaceBg)
        ) {
        // Single parent Box capturing wallpaper/utility surface + scrolling content for floating header, FAB, and scroll scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (contactsWallpaperActive) Color.Transparent else contactsSurfaceBg)
                .hazeSource(state = contactsHazeState)
                .layerBackdrop(contactsOverlayBackdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (contactsWallpaperActive) Color.Transparent else contactsSurfaceBg)
                    .layerBackdrop(contactsBackdrop)
            ) {
                if (contactsWallpaperActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = contactAccent,
                        isDark = isDark,
                        isAmoled = contactsIsAmoled,
                        screen = com.example.ui.theme.WallpaperScreen.CONTACTS
                    )
                }
            }

            // 2. Scrollable content layer
            CompositionLocalProvider(
                LocalFieldGlassSpec provides FieldGlassSpec(
                    backdrop = contactsBackdrop,
                    hazeState = contactsHazeState,
                    isDark = isDarkOrAmoled,
                    accent = contactAccent,
                    isAmoled = contactsIsAmoled
                )
            ) {
                BrandedPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        if (isRefreshing) return@BrandedPullToRefreshBox
                        isRefreshing = true
                        scope.launch {
                            try {
                                val deviceKeys = withContext(Dispatchers.IO) {
                                    queryDeviceContactsKeys(context)
                                }
                                if (deviceKeys.isNotEmpty()) {
                                    val updated = savedPhoneKeys + deviceKeys
                                    savedPhoneKeys = updated
                                    withContext(Dispatchers.IO) {
                                        val prefs = context.getSharedPreferences(PREFS_SAVED_PHONE_CONTACTS, Context.MODE_PRIVATE)
                                        prefs.edit().putStringSet(KEY_SAVED_PHONE_SET, updated).apply()
                                    }
                                }
                                delay(400)
                            } catch (_: Exception) {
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
                        state = contactListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .iosElasticOverscroll(allowTopPull = false),
                        contentPadding = PaddingValues(
                            start = 16.dp, end = 16.dp,
                            top = rememberIosLargeTitleContentTopPadding(),
                            bottom = 168.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "large_title") {
                            val totalDueCount = allContactsList.count { it.netPendingAmount > 0.01 }
                            val villageSuffix = selectedVillage?.let { " • $it" }.orEmpty()
                            val subtitleText = if (totalDueCount > 0) {
                                "${allContactsList.size} Farmers$villageSuffix • $totalDueCount Pending Due"
                            } else {
                                "${allContactsList.size} Farmers$villageSuffix"
                            }
                            IosLargeTitleBlock(
                                title = "Contacts",
                                subtitle = subtitleText,
                                isCollapsed = isContactsCollapsed,
                                modifier = Modifier.iosListEntrance(index = 0, key = "contacts_title")
                            )
                        }

                        // Smart CRM filter chips row + Village Filter Dropdown + Sort Toggle Chip
                        item(key = "crm_filter_chips") {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .iosListEntrance(index = 1, key = "contacts_filters")
                                    .padding(bottom = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(
                                    ContactCrmFilter.entries,
                                    key = { it.name },
                                    contentType = { "crm_filter_chip" }
                                ) { filter ->
                                    val isSelected = selectedFilter == filter
                                    val count = filterCounts[filter] ?: 0
                                    val chipBg = when {
                                        isSelected -> contactAccent
                                        contactsIsAmoled -> Color(0xFF141416)
                                        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                    val chipContentColor = when {
                                        isSelected -> if (contactAccent.red * 0.299f + contactAccent.green * 0.587f + contactAccent.blue * 0.114f > 0.6f) Color.Black else Color.White
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    val chipBorder = if (isSelected) Color.Transparent else fallbackBorderColor
                                    Surface(
                                        onClick = {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            selectedFilter = filter
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        color = chipBg,
                                        border = androidx.compose.foundation.BorderStroke(0.75.dp, chipBorder),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .padding(vertical = 6.dp)
                                            .testTag("contact_filter_${filter.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = filter.label,
                                                fontSize = 13.sp,
                                                fontWeight = boostTextWeight(
                                                    if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontVis
                                                ),
                                                color = chipContentColor,
                                                maxLines = 1
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) chipContentColor.copy(alpha = 0.22f)
                                                        else contactAccent.copy(alpha = 0.12f)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    fontSize = 11.sp,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    color = if (isSelected) chipContentColor else contactAccent
                                                )
                                            }
                                        }
                                    }
                                }

                                // Village Filter Pill ("Village: All ▾")
                                item(key = "village_filter_pill") {
                                    val isVillageActive = !selectedVillage.isNullOrBlank()
                                    val vBg = when {
                                        isVillageActive -> contactAccent.copy(alpha = if (isDark || contactsIsAmoled) 0.24f else 0.14f)
                                        contactsIsAmoled -> Color(0xFF141416)
                                        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                    val vBorder = if (isVillageActive) contactAccent else fallbackBorderColor
                                    val vTint = if (isVillageActive) contactAccent else MaterialTheme.colorScheme.onSurface
                                    Box {
                                        var villageAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                                        val villageRecoil = rememberMorphTriggerRecoilController()
                                        Surface(
                                            onClick = {
                                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                showVillageDropdown = true
                                            },
                                            shape = RoundedCornerShape(percent = 50),
                                            color = vBg,
                                            border = androidx.compose.foundation.BorderStroke(0.75.dp, vBorder),
                                            modifier = Modifier
                                                .onGloballyPositioned { villageAnchorBounds = it.boundsInWindow() }
                                                .morphMenuTriggerRecoil(controller = villageRecoil)
                                                .height(48.dp)
                                                .padding(vertical = 6.dp)
                                                .testTag("contact_village_filter_pill")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.LocationOn,
                                                    contentDescription = null,
                                                    tint = vTint,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Village: ${selectedVillage ?: "All"}",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = boostTextWeight(
                                                        if (isVillageActive) FontWeight.Bold else FontWeight.Medium,
                                                        fontVis
                                                    ),
                                                    color = vTint,
                                                    maxLines = 1
                                                )
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.ArrowDropDown,
                                                    contentDescription = "Choose village",
                                                    tint = vTint,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        MorphPopupMenu(
                                            expanded = showVillageDropdown,
                                            anchorBounds = villageAnchorBounds,
                                            onDismissRequest = { showVillageDropdown = false },
                                            width = 230.dp,
                                            triggerRecoil = villageRecoil
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "All Villages",
                                                            fontWeight = if (selectedVillage == null) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                        Spacer(modifier = Modifier.width(12.dp))
                                                        Text(
                                                            text = "${baseContactsList.size}",
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = contactAccent
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                    selectedVillage = null
                                                    showVillageDropdown = false
                                                }
                                            )
                                            availableVillages.forEach { (village, count) ->
                                                val isChosen = selectedVillage?.equals(village, ignoreCase = true) == true
                                                DropdownMenuItem(
                                                    text = {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = village,
                                                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            Spacer(modifier = Modifier.width(12.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(CircleShape)
                                                                    .background(contactAccent.copy(alpha = 0.14f))
                                                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                                                            ) {
                                                                Text(
                                                                    text = "$count",
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = contactAccent
                                                                )
                                                            }
                                                        }
                                                    },
                                                    onClick = {
                                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                        selectedVillage = village
                                                        showVillageDropdown = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Smart Sort Cycle Chip ("Highest Due" -> "Most Orders" -> "A–Z")
                                item(key = "sort_order_pill") {
                                    val sBg = when {
                                        contactsIsAmoled -> Color(0xFF141416)
                                        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                    Surface(
                                        onClick = {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            selectedSortOrder = selectedSortOrder.next()
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        color = sBg,
                                        border = androidx.compose.foundation.BorderStroke(0.75.dp, fallbackBorderColor),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .padding(vertical = 6.dp)
                                            .testTag("contact_sort_order_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.SwapVert,
                                                contentDescription = "Cycle sort order",
                                                tint = contactAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = selectedSortOrder.label,
                                                fontSize = 12.5.sp,
                                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (allContactsList.isEmpty()) {
                            item(key = "contact_empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 72.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Contacts,
                                            contentDescription = null,
                                            modifier = Modifier.size(64.dp),
                                            tint = MaterialTheme.colorScheme.outline
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = when {
                                                searchQuery.isNotEmpty() -> "No matching contacts found"
                                                selectedFilter == ContactCrmFilter.PENDING_DUE -> "No pending balances"
                                                selectedFilter == ContactCrmFilter.REPEAT_BUYERS -> "No repeat buyers yet"
                                                else -> "No contacts added yet"
                                            },
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (selectedFilter != ContactCrmFilter.ALL) "Try switching the filter chip above."
                                            else "Tap '+' to create a new entry manually.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        } else {
                            items(
                                allContactsList,
                                key = { "${if (it.isDbBacked) "db" else "auto"}_${it.id}_${it.phone}_${it.name}" },
                                contentType = { "contact_directory_card" }
                            ) { item ->
                                val isSavedInPhone = remember(item.name, item.phone, item.serialNumber, savedPhoneKeys) {
                                    getContactKeys(item.name, item.phone, item.serialNumber).any { savedPhoneKeys.contains(it) }
                                }
                                val contactCardShape = appCardShape()

                                Card(
                                    modifier = Modifier
                                        .animateItem(
                                            fadeInSpec = tween(150),
                                            placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                        )
                                        .fillMaxWidth()
                                        .clip(contactCardShape)
                                        .then(
                                            when {
                                                isMaterialLookContacts -> Modifier.material3SoftBlurCard(
                                                    backdrop = contactsBackdrop,
                                                    shape = contactCardShape
                                                )
                                                useRealGlassContacts -> Modifier
                                                    .liquidGlassNav(
                                                        shape = contactCardShape,
                                                        backdrop = contactsBackdrop,
                                                        area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                                                    )
                                                    .glassEdge(contactCardShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                                                else -> Modifier
                                                    .background(
                                                        color = fallbackCardColor,
                                                        shape = contactCardShape
                                                    )
                                                    .border(
                                                        width = 0.75.dp,
                                                        color = fallbackBorderColor,
                                                        shape = contactCardShape
                                                    )
                                            }
                                        )
                                        .iosPressable { selectedContactForDetails = item },
                                    shape = contactCardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.Transparent
                                    ),
                                    border = null
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Avatar badge
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = item.name.take(1).uppercase(),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column {
                                                HighlightedText(
                                                    text = item.name,
                                                    query = searchQuery,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    fontSize = 16.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    isDark = isDarkOrAmoled
                                                )

                                                Spacer(modifier = Modifier.height(2.dp))

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.Phone,
                                                        contentDescription = null,
                                                        tint = secondaryTextColor,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    HighlightedText(
                                                        text = item.phone.ifEmpty { "No phone number" },
                                                        query = searchQuery,
                                                        fontSize = 13.sp,
                                                        color = secondaryTextColor,
                                                        isDark = isDarkOrAmoled
                                                    )
                                                }

                                                if (item.address.isNotEmpty()) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        ThemedIcon(
                                                            imageVector = Icons.Default.LocationOn,
                                                            contentDescription = null,
                                                            tint = secondaryTextColor,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        HighlightedText(
                                                            text = item.address,
                                                            query = searchQuery,
                                                            fontSize = 12.sp,
                                                            color = secondaryTextColor,
                                                            isDark = isDarkOrAmoled
                                                        )
                                                    }
                                                }

                                                // Compact CRM badges: Pending Due + Repeat/VIP
                                                if (item.netPendingAmount > 0.01 || item.orderCount >= 2) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        if (item.netPendingAmount > 0.01) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(percent = 50))
                                                                    .background(pendingDueBg)
                                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Due ${formatRupeesCompact(item.netPendingAmount)}",
                                                                    fontSize = 11.sp,
                                                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                                    color = pendingDueTint,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                        if (item.orderCount >= 2) {
                                                            val isVip = item.orderCount >= 4
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(percent = 50))
                                                                    .background(contactAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f))
                                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = if (isVip) "VIP • ${item.orderCount}" else "Repeat • ${item.orderCount}",
                                                                    fontSize = 11.sp,
                                                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                                    color = contactAccent,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Quick actions: Call, WhatsApp, Delete
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { makePhoneCall(item.phone) }
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Call,
                                                    contentDescription = "Call",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    val greeting = "Asalamualaikum ${item.name.ifBlank { "Farmer" }}," +
                                                        if (item.netPendingAmount > 0.01) " your current pending balance is ${formatRupeesCompact(item.netPendingAmount)}."
                                                        else " greetings from ${BusinessInfoRepository.currentBusinessInfo.businessName.ifBlank { "BaagBaan Boi" }}."
                                                    shareStatementOnWhatsApp(context, item.phone, greeting)
                                                }
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.Chat,
                                                    contentDescription = "WhatsApp",
                                                    tint = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D),
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }

                                            if (!isSavedInPhone) {
                                                IconButton(
                                                    onClick = {
                                                        saveToSystemPhoneContacts(item.name, item.phone, item.address, item.serialNumber)
                                                    }
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.PersonAdd,
                                                        contentDescription = "Save to device contacts",
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.size(19.dp)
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
        }

        // iOS 27 lineless floating compact top bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Contacts",
            isCollapsed = isContactsCollapsed,
            onBack = onDismiss,
            hazeState = contactsHazeState,
            backdrop = contactsOverlayBackdrop,
            isDark = isDark,
            isAmoled = contactsIsAmoled,
            backButtonTestTag = "contact_directory_back_button",
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = {
                        val activeLabel = buildString {
                            append(selectedFilter.label)
                            if (!selectedVillage.isNullOrBlank()) append("_$selectedVillage")
                        }
                        val ok = exportFarmerContactsCsv(context, allContactsList, activeLabel)
                        haptics.play(
                            if (ok) Haptic.Success else Haptic.Error,
                            HapticArea.SUCCESS_AND_ALERTS
                        )
                    },
                    modifier = Modifier.testTag("contact_export_csv_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = "Export CSV",
                        tint = contactAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        )

        FloatingLeafRefreshIndicator(
            state = pullToRefreshState,
            isRefreshing = isRefreshing,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(100f)
        )

        // Bottom-right vertical stack: + Add Contact FAB on top, expanding Search circle directly below it.
        val fabShape = CircleShape
        val fabInteractionSource = remember { MutableInteractionSource() }
        val searchBtnInteractionSource = remember { MutableInteractionSource() }
        val controlSize = 56.dp
        val controlTint = if (isMaterialLookContacts) MaterialTheme.colorScheme.primary else contactAccent

        val unifiedControlSurface: @Composable (androidx.compose.foundation.shape.CornerBasedShape) -> Modifier = { shape ->
            when {
                isMaterialLookContacts -> Modifier.material3SoftBlurSurface(
                    backdrop = contactsOverlayBackdrop,
                    shape = shape,
                    blurRadius = 22.dp,
                    darkAlpha = 0.68f,
                    lightAlpha = 0.78f
                )
                useRealGlassContacts -> Modifier
                    .liquidGlassNav(
                        shape = shape,
                        backdrop = contactsOverlayBackdrop,
                        area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                    )
                    .glassEdge(shape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                else -> Modifier
                    .background(
                        color = if (contactsIsAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = shape
                    )
                    .border(
                        width = 0.75.dp,
                        color = fallbackBorderColor,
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
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top: circular + Add Contact FAB
            Box(
                modifier = Modifier
                    .pressScale(fabInteractionSource)
                    .size(controlSize)
                    .clip(fabShape)
                    .then(unifiedControlSurface(fabShape))
                    .clickable(
                        interactionSource = fabInteractionSource,
                        indication = LocalIndication.current,
                        onClick = { showAddDialog = true }
                    )
                    .testTag("add_contact_fab"),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Contact",
                    tint = controlTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Bottom: circular Search button that expands horizontally right-to-left in place
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                val expandedWidth = maxWidth
                val targetPillWidth = if (isSearchExpanded) expandedWidth else controlSize
                val animatedPillWidth by animateDpAsState(
                    targetValue = targetPillWidth,
                    animationSpec = if (contactsReduceMotion) snap() else spring(
                        dampingRatio = 0.82f,
                        stiffness = 380f
                    ),
                    label = "ContactsBottomSearchWidth"
                )
                val pillShape = RoundedCornerShape(percent = 50)

                Box(
                    modifier = Modifier
                        .width(animatedPillWidth)
                        .height(controlSize)
                        .clip(pillShape)
                        .then(unifiedControlSurface(pillShape))
                        .then(
                            if (!isSearchExpanded) {
                                Modifier
                                    .pressScale(searchBtnInteractionSource)
                                    .clickable(
                                        interactionSource = searchBtnInteractionSource,
                                        indication = LocalIndication.current,
                                        onClick = { isSearchExpanded = true }
                                    )
                            } else {
                                Modifier
                            }
                        )
                        .testTag(if (isSearchExpanded) "contact_search_pill" else "contact_search_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isSearchExpanded) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemedIcon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Contacts",
                                tint = controlTint,
                                modifier = Modifier.size(24.dp)
                            )
                            if (searchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(contactAccent)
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
                                tint = controlTint,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search farmer, phone, address...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = capitalizeWordsNaturally(it) },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp
                                    ),
                                    cursorBrush = SolidColor(controlTint),
                                    keyboardOptions = AppDefaultWordKeyboardOptions,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(searchFocusRequester)
                                        .testTag("contact_directory_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("contact_search_clear_btn")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    isSearchExpanded = false
                                },
                                modifier = Modifier.testTag("contact_search_collapse_btn")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        // In-window ManualAddContactModal overlay sampling contactsOverlayBackdrop (never separate-window transparent).
        BackHandler(enabled = showAddDialog) { showAddDialog = false }
        AnimatedVisibility(
            visible = showAddDialog,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(160)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showAddDialog = false }
                    ),
                contentAlignment = Alignment.Center
            ) {
                ManualAddContactModal(
                    backdrop = contactsOverlayBackdrop,
                    modifier = Modifier.animateEnterExit(
                        enter = scaleIn(initialScale = 0.94f, animationSpec = tween(220)),
                        exit = scaleOut(targetScale = 0.95f, animationSpec = tween(160))
                    ),
                    onDismiss = { showAddDialog = false },
                    onSave = { name, phone, address, category, autoSavePhone ->
                        scope.launch(Dispatchers.IO) {
                            val newContact = FarmerContact(
                                name = name,
                                phone = phone,
                                address = address,
                                category = category
                            )
                            db.farmerContactDao().insertContact(newContact)

                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Contact '$name' saved to directory!", Toast.LENGTH_SHORT).show()
                                if (autoSavePhone) {
                                    saveToSystemPhoneContacts(name, phone, address)
                                }
                                showAddDialog = false
                            }
                        }
                    }
                )
            }
        }

        // In-window Delete Confirmation overlay sampling contactsOverlayBackdrop (never transparent).
        var lastDeleteTarget by remember { mutableStateOf<ContactDisplayItem?>(null) }
        if (contactToDelete != null) {
            lastDeleteTarget = contactToDelete
        }
        BackHandler(enabled = contactToDelete != null) { contactToDelete = null }
        AnimatedVisibility(
            visible = contactToDelete != null,
            enter = fadeIn(animationSpec = tween(180)),
            exit = fadeOut(animationSpec = tween(150)),
            modifier = Modifier.fillMaxSize()
        ) {
            val target = contactToDelete ?: lastDeleteTarget
            if (target != null) {
                val deleteModalShape = appDialogShape()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { contactToDelete = null }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .animateEnterExit(
                                enter = scaleIn(initialScale = 0.94f, animationSpec = tween(200)),
                                exit = scaleOut(targetScale = 0.95f, animationSpec = tween(150))
                            )
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .widthIn(max = 420.dp)
                            .clip(deleteModalShape)
                            .then(
                                when {
                                    isMaterialLookContacts -> Modifier
                                        .material3SoftBlurSurface(
                                            backdrop = contactsOverlayBackdrop,
                                            shape = deleteModalShape,
                                            blurRadius = 26.dp,
                                            darkAlpha = 0.72f,
                                            lightAlpha = 0.78f
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            shape = deleteModalShape
                                        )
                                    useRealGlassContactsMenu -> Modifier
                                        .liquidGlassNav(
                                            shape = deleteModalShape,
                                            backdrop = contactsOverlayBackdrop,
                                            isMenu = true,
                                            area = com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                                        )
                                        .background(
                                            color = if (isDarkOrAmoled) Color(0xFF0F172A).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.55f),
                                            shape = deleteModalShape
                                        )
                                        .glassEdge(deleteModalShape, com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS)
                                    else -> Modifier
                                        .background(
                                            color = if (contactsIsAmoled) Color(0xFF141418) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = deleteModalShape
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            shape = deleteModalShape
                                        )
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .padding(24.dp)
                            .testTag("delete_contact_modal_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Delete Contact",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "Are you sure you want to remove '${target.name}' from your contacts directory?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { contactToDelete = null },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    Text(text = "Cancel", fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        val cleanPhone = target.phone.replace(Regex("[^0-9]"), "")
                                        val key = if (cleanPhone.isNotEmpty()) cleanPhone else target.name.trim().lowercase()
                                        deletedContactKeys = deletedContactKeys + key

                                        scope.launch(Dispatchers.IO) {
                                            if (target.id != 0L && !target.isFromCropRecords) {
                                                db.farmerContactDao().deleteContactById(target.id)
                                                com.example.data.FirestoreSyncManager().deleteFarmerContact(target.id)
                                            }
                                            db.farmerContactDao().deleteContactByPhoneOrName(target.phone, target.name)

                                            val binItem = com.example.data.RecycleBinEntity(
                                                itemType = "CONTACT",
                                                title = "Contact: ${target.name}",
                                                subtitle = "Phone: ${target.phone} • ${target.category}",
                                                jsonPayload = com.example.data.RecycleBinConverter.contactToJson(
                                                    com.example.data.FarmerContact(
                                                        id = target.id,
                                                        name = target.name,
                                                        phone = target.phone,
                                                        address = target.address,
                                                        category = target.category
                                                    )
                                                ),
                                                deletedAt = System.currentTimeMillis()
                                            )
                                            val insertedId = db.recycleBinDao().insert(binItem)
                                            com.example.data.FirestoreSyncManager().saveRecycleBinItem(binItem.copy(id = insertedId))

                                            withContext(Dispatchers.Main) {
                                                Toast.makeText(context, "Contact '${target.name}' deleted", Toast.LENGTH_SHORT).show()
                                                contactToDelete = null
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    shape = appInputShape()
                                ) {
                                    Text(text = "Delete", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
        } else {
            val liveContact = remember(activeContact, baseContactsList) {
                baseContactsList.firstOrNull { candidate ->
                    (activeContact.isDbBacked && candidate.isDbBacked && candidate.id == activeContact.id) ||
                        matchesFarmerIdentity(activeContact.phone, activeContact.name, candidate.phone, candidate.name)
                } ?: activeContact
            }
            val isContactSavedInPhone = getContactKeys(liveContact.name, liveContact.phone, liveContact.serialNumber).any { savedPhoneKeys.contains(it) }
            ContactDetailsDialog(
                contact = liveContact,
                cropRecords = cropRecords,
                gardenPlanningEntries = gardenPlanningEntries,
                payFlowParties = payFlowParties,
                payFlowTransactions = payFlowTransactions,
                db = db,
                isSavedInPhone = isContactSavedInPhone,
                onDismiss = { selectedContactForDetails = null },
                onMakeCall = { makePhoneCall(liveContact.phone) },
                onSaveToPhone = { saveToSystemPhoneContacts(liveContact.name, liveContact.phone, liveContact.address, liveContact.serialNumber) },
                onDeleteContact = {
                    contactToDelete = liveContact
                    selectedContactForDetails = null
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsDialog(
    contact: ContactDisplayItem,
    cropRecords: List<CropRecord>,
    gardenPlanningEntries: List<GardenPlanningEntry> = emptyList(),
    payFlowParties: List<PayFlowParty> = emptyList(),
    payFlowTransactions: List<PayFlowTransaction> = emptyList(),
    db: AppDatabase? = null,
    isSavedInPhone: Boolean,
    onDismiss: () -> Unit,
    onMakeCall: () -> Unit,
    onSaveToPhone: () -> Unit,
    onDeleteContact: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val haptic = LocalHapticFeedback.current
    val fontVis = LocalFontVisibilityLevel.current
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }

    val resolvedDb = remember(context, scope, db) {
        db ?: AppDatabase.getDatabase(context, scope)
    }

    // Match all CropRecords, GardenPlanningEntries, and PayFlow records for this farmer
    val relatedRecords = remember(contact.phone, contact.name, cropRecords) {
        cropRecords.filter { record ->
            matchesFarmerIdentity(contact.phone, contact.name, record.contactNumber, record.farmerName)
        }.sortedByDescending { it.timestamp }
    }

    val relatedGardenEntries = remember(contact.phone, contact.name, gardenPlanningEntries) {
        gardenPlanningEntries.filter { entry ->
            matchesFarmerIdentity(contact.phone, contact.name, entry.contactNumber, entry.farmerName)
        }.sortedByDescending { it.timestamp }
    }

    val relatedPayFlowPair = remember(contact.phone, contact.name, payFlowParties, payFlowTransactions) {
        findMatchedPayFlowPartiesAndTx(contact.phone, contact.name, payFlowParties, payFlowTransactions)
    }
    val relatedPayFlowTx = relatedPayFlowPair.second

    val fullTimeline = remember(relatedRecords, relatedGardenEntries, relatedPayFlowTx) {
        buildFarmerTimeline(relatedRecords, relatedGardenEntries, relatedPayFlowTx)
    }

    val totals = remember(relatedRecords, relatedGardenEntries, relatedPayFlowTx) {
        computeFarmerStatementTotals(relatedRecords, relatedGardenEntries, relatedPayFlowTx)
    }

    val bookingEntryCount = remember(fullTimeline) {
        fullTimeline.count { it is FarmerTimelineEntry.BookingEntry }
    }
    val payFlowEntryCount = remember(fullTimeline) {
        fullTimeline.count { it is FarmerTimelineEntry.PayFlowEntry }
    }

    var selectedTimelineFilter by remember { mutableStateOf(ProfileTimelineFilter.ALL) }
    val filteredTimeline = remember(fullTimeline, selectedTimelineFilter) {
        when (selectedTimelineFilter) {
            ProfileTimelineFilter.ALL -> fullTimeline
            ProfileTimelineFilter.BOOKINGS -> fullTimeline.filterIsInstance<FarmerTimelineEntry.BookingEntry>()
            ProfileTimelineFilter.PAYFLOW -> fullTimeline.filterIsInstance<FarmerTimelineEntry.PayFlowEntry>()
        }
    }

    // Orchard & Notes state (persisted in existing FarmerContact.notes, zero migration)
    val parsedInitialNotes = remember(contact.notes) { parseOrchardNotes(contact.notes) }
    var orchardInput by remember(contact.id, contact.phone, contact.name, contact.notes) {
        mutableStateOf(parsedInitialNotes.orchardInfo)
    }
    var notesInput by remember(contact.id, contact.phone, contact.name, contact.notes) {
        mutableStateOf(parsedInitialNotes.personalNotes)
    }
    var isSavingNotes by remember { mutableStateOf(false) }
    var notesSavedJustNow by remember { mutableStateOf(false) }

    val hasNotesChanges = remember(orchardInput, notesInput, contact.notes) {
        formatOrchardNotes(orchardInput, notesInput) != contact.notes.trim()
    }

    LaunchedEffect(notesSavedJustNow) {
        if (notesSavedJustNow) {
            delay(2200)
            notesSavedJustNow = false
        }
    }

    var showStatementSheet by remember { mutableStateOf(false) }
    var showQuickPayFlowDialog by remember { mutableStateOf(false) }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled
    val useRealGlass = !isMaterialLook &&
        isLiquidGlass &&
        isGlassSupported() &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        )
    val detailAccent = if (isMaterialLook) MaterialTheme.colorScheme.primary else getSectionAccentColor("Contact Directory")
    val detailSurfaceBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val detailFallbackCardColor = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val detailFallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val positiveGreen = if (isDarkOrAmoled) Color(0xFF81C784) else Color(0xFF2E7D32)
    val positiveGreenBg = Color(0xFF2E7D32).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
    val dueRed = if (isDarkOrAmoled) Color(0xFFFF8A80) else Color(0xFFC62828)
    val dueRedBg = Color(0xFFC62828).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
    val amberTint = if (isDarkOrAmoled) Color(0xFFFFB74D) else Color(0xFFE65100)
    val amberBg = Color(0xFFE65100).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
    val detailSecondaryText = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)

    val detailPaintBackdrop: ContentDrawScope.() -> Unit = remember(detailSurfaceBg) {
        {
            drawRect(detailSurfaceBg)
            drawContent()
        }
    }
    val detailAmbientBackdrop = rememberLayerBackdrop(onDraw = detailPaintBackdrop)
    val detailOverlayBackdrop = rememberLayerBackdrop(onDraw = detailPaintBackdrop)
    val detailHazeState = remember { HazeState() }
    val detailListState = rememberLazyListState()
    detailListState.rememberScrollHapticFeedback()
    val isDetailCollapsed by rememberIsLargeTitleCollapsed(detailListState)

    val cardModifier: @Composable (RoundedCornerShape) -> Modifier = { shape ->
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                when {
                    isMaterialLook -> Modifier.material3SoftBlurCard(
                        backdrop = detailAmbientBackdrop,
                        shape = shape
                    )
                    useRealGlass -> Modifier
                        .liquidGlassNav(
                            shape = shape,
                            backdrop = detailAmbientBackdrop,
                            area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                        )
                        .glassEdge(shape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                    else -> Modifier
                        .background(
                            color = detailFallbackCardColor,
                            shape = shape
                        )
                        .border(
                            width = 0.75.dp,
                            color = detailFallbackBorderColor,
                            shape = shape
                        )
                }
            )
    }

    val totalExpectedVolume = totals.bookingsTotal + totals.payFlowGave
    val totalCollected = totals.bookingsPaid + totals.payFlowGot
    val collectionProgress = if (totalExpectedVolume > 0.01) {
        (totalCollected / totalExpectedVolume).toFloat().coerceIn(0f, 1f)
    } else if (totalCollected > 0.01) {
        1f
    } else {
        0f
    }

    val totalOrderCount = relatedRecords.count { !it.isCancelled } + relatedGardenEntries.size
    val isVipFarmer = totalOrderCount >= 3 || totals.bookingsTotal >= 25000.0
    val isRepeatFarmer = !isVipFarmer && totalOrderCount >= 2

    fun openWhatsAppGreeting() {
        val msg = if (totals.netPending > 0.01) {
            "Asalamualaikum${if (contact.name.isNotBlank()) " ${contact.name}" else ""}, reminder from ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}. Your current pending balance is ${formatRupeesCompact(totals.netPending)}."
        } else {
            "Asalamualaikum${if (contact.name.isNotBlank()) " ${contact.name}" else ""}, greetings from ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }}!"
        }
        shareStatementOnWhatsApp(context, contact.phone, msg)
    }

    fun saveOrchardNotes() {
        if (isSavingNotes) return
        val formatted = formatOrchardNotes(orchardInput, notesInput)
        isSavingNotes = true
        scope.launch {
            val savedOk = withContext(Dispatchers.IO) {
                try {
                    val dao = resolvedDb.farmerContactDao()
                    val existing = when {
                        contact.isDbBacked && contact.id > 0L -> dao.getContactById(contact.id)
                        else -> dao.getContactByPhoneOrName(contact.phone, contact.name)
                    }
                    if (existing != null) {
                        dao.updateContact(existing.copy(notes = formatted))
                    } else {
                        dao.insertContact(
                            FarmerContact(
                                name = contact.name.ifBlank { "Farmer" },
                                phone = contact.phone,
                                address = contact.address,
                                category = contact.category.ifBlank { "Farmer" },
                                notes = formatted,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                    true
                } catch (_: Exception) {
                    false
                }
            }
            isSavingNotes = false
            if (savedOk) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                notesSavedJustNow = true
                Toast.makeText(context, "Orchard & notes saved", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not save notes", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val detailNavBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(enabled = !showStatementSheet && !showQuickPayFlowDialog) {
        onDismiss()
    }

    val contactDetailWallpaperActive = isWallpaperActiveFor(
        screen = com.example.ui.theme.WallpaperScreen.CONTACTS,
        isDark = isDark,
        isAmoled = isAmoled
    )
    // Rendered in-window as a true edge-to-edge full-screen page (zero Dialog clipping)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (contactDetailWallpaperActive) Color.Transparent else detailSurfaceBg)
            .iosSwipeBack(enabled = !showStatementSheet && !showQuickPayFlowDialog, onBack = onDismiss)
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (contactDetailWallpaperActive) Color.Transparent else detailSurfaceBg)
                .hazeSource(state = detailHazeState)
                .layerBackdrop(detailOverlayBackdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (contactDetailWallpaperActive) Color.Transparent else detailSurfaceBg)
                    .layerBackdrop(detailAmbientBackdrop)
            ) {
                if (contactDetailWallpaperActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = MaterialTheme.colorScheme.primary,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = com.example.ui.theme.WallpaperScreen.CONTACTS
                    )
                }
            }

            DisablePlatformOverscroll {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .iosElasticOverscroll(allowTopPull = false),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = 36.dp + detailNavBarBottom
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                        item(key = "detail_large_title") {
                            IosLargeTitleBlock(
                                title = contact.name.ifBlank { "Contact Profile" },
                                subtitle = "360° Farmer CRM & Khata",
                                isCollapsed = isDetailCollapsed
                            )
                        }

                        // 1. Top 360° Financial Summary Card
                        item(key = "detail_financial_summary") {
                            Card(
                                modifier = cardModifier(appCardShape()),
                                shape = appCardShape(),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                border = null
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp)
                                ) {
                                    // Farmer identity header row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(CircleShape)
                                                .background(detailAccent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = contact.name.trim().take(1).uppercase().ifEmpty { "F" },
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                fontSize = 24.sp,
                                                color = detailAccent
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = contact.name.ifBlank { "Farmer" },
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                fontSize = 19.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = appSmallShape(),
                                                    color = detailAccent.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = contact.category.ifEmpty { "Farmer" },
                                                        color = detailAccent,
                                                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                        fontSize = 11.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }

                                                if (isVipFarmer || isRepeatFarmer) {
                                                    Surface(
                                                        shape = appSmallShape(),
                                                        color = if (isVipFarmer) amberBg else positiveGreenBg
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            ThemedIcon(
                                                                imageVector = Icons.Rounded.Star,
                                                                contentDescription = null,
                                                                tint = if (isVipFarmer) amberTint else positiveGreen,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text(
                                                                text = if (isVipFarmer) "VIP • $totalOrderCount" else "Repeat • $totalOrderCount",
                                                                color = if (isVipFarmer) amberTint else positiveGreen,
                                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = detailSecondaryText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = contact.phone.ifEmpty { "No phone number" },
                                            fontSize = 14.sp,
                                            fontWeight = boostTextWeight(FontWeight.Medium, fontVis),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (contact.address.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = detailSecondaryText,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = contact.address,
                                                fontSize = 13.sp,
                                                color = detailSecondaryText
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 14.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )

                                    // 3 KPI Financial Columns
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Total Booked",
                                                fontSize = 11.5.sp,
                                                color = detailSecondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = formatRupeesCompact(totals.bookingsTotal),
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Received / Paid",
                                                fontSize = 11.5.sp,
                                                color = detailSecondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = formatRupeesCompact(totalCollected),
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                fontSize = 16.sp,
                                                color = positiveGreen
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            val balanceLabel = when {
                                                totals.netPending > 0.01 -> "Pending Due"
                                                totals.netPending < -0.01 -> "Net Advance"
                                                else -> "Settled"
                                            }
                                            Text(
                                                text = balanceLabel,
                                                fontSize = 11.5.sp,
                                                color = detailSecondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (abs(totals.netPending) <= 0.01) "₹0" else formatRupeesCompact(abs(totals.netPending)),
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                fontSize = 16.sp,
                                                color = if (totals.netPending > 0.01) dueRed else positiveGreen
                                            )
                                        }
                                    }

                                    // Collection progress bar
                                    Spacer(modifier = Modifier.height(12.dp))
                                    val pct = (collectionProgress * 100f).toInt()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Collection Progress",
                                            fontSize = 11.5.sp,
                                            color = detailSecondaryText
                                        )
                                        Text(
                                            text = "$pct%",
                                            fontSize = 11.5.sp,
                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                            color = if (totals.netPending > 0.01) detailAccent else positiveGreen
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { collectionProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape),
                                        color = if (totals.netPending > 0.01) detailAccent else positiveGreen,
                                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )

                                    if (relatedPayFlowTx.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        val pfNote = buildString {
                                            append("PayFlow: Lent ${formatRupeesCompact(totals.payFlowGave)} • Received ${formatRupeesCompact(totals.payFlowGot)}")
                                            if (totals.payFlowPaidOut > 0.01) {
                                                append(" • Paid Out ${formatRupeesCompact(totals.payFlowPaidOut)}")
                                            }
                                        }
                                        Text(
                                            text = pfNote,
                                            fontSize = 11.5.sp,
                                            color = detailSecondaryText
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Action Buttons: Call / WhatsApp / + PayFlow / Statement
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    onMakeCall()
                                                },
                                                enabled = contact.phone.isNotBlank(),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("detail_call_button"),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                shape = appMediumShape()
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Call,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "Call",
                                                    fontSize = 13.sp,
                                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                    maxLines = 1
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    openWhatsAppGreeting()
                                                },
                                                enabled = contact.phone.isNotBlank(),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("detail_whatsapp_button"),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                shape = appMediumShape()
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.Chat,
                                                    contentDescription = null,
                                                    tint = positiveGreen,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "WhatsApp",
                                                    fontSize = 13.sp,
                                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    showQuickPayFlowDialog = true
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("detail_quick_payflow_button"),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                shape = appMediumShape(),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    Color(0xFF6366F1).copy(alpha = if (isDarkOrAmoled) 0.55f else 0.45f)
                                                )
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.Payments,
                                                    contentDescription = null,
                                                    tint = if (isDarkOrAmoled) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "+ PayFlow",
                                                    fontSize = 13.sp,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    color = if (isDarkOrAmoled) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                                    maxLines = 1
                                                )
                                            }

                                            Button(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    showStatementSheet = true
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("detail_statement_button"),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                shape = appMediumShape(),
                                                colors = ButtonDefaults.buttonColors(containerColor = detailAccent)
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "Statement",
                                                    fontSize = 13.sp,
                                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    if (!isSavedInPhone) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        OutlinedButton(
                                            onClick = onSaveToPhone,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("detail_save_phone_button"),
                                            shape = appMediumShape()
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.PersonAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Save to Phone Contacts",
                                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Orchard & Quick Notes Card (zero Room migration)
                        item(key = "detail_orchard_notes") {
                            Card(
                                modifier = cardModifier(appCardShape()),
                                shape = appCardShape(),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                border = null
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.Agriculture,
                                                contentDescription = null,
                                                tint = detailAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Orchard & Notes",
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        AnimatedVisibility(visible = notesSavedJustNow) {
                                            Surface(
                                                shape = appSmallShape(),
                                                color = positiveGreenBg
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = positiveGreen,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Saved",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                        color = positiveGreen
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = orchardInput,
                                        onValueChange = { orchardInput = it },
                                        label = { Text("Orchard Info") },
                                        placeholder = { Text("e.g., 12 Kanal Apple Orchard, Sopore") },
                                        leadingIcon = {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.Agriculture,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        maxLines = 2,
                                        shape = appInputShape(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("detail_orchard_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = detailAccent,
                                            cursorColor = detailAccent
                                        )
                                    )

                                    OutlinedTextField(
                                        value = notesInput,
                                        onValueChange = { notesInput = it },
                                        label = { Text("Quick Notes") },
                                        placeholder = { Text("Credit terms, preferred varieties, delivery reminders…") },
                                        leadingIcon = {
                                            ThemedIcon(
                                                imageVector = Icons.Rounded.EditNote,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        minLines = 2,
                                        maxLines = 5,
                                        shape = appInputShape(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("detail_notes_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = detailAccent,
                                            cursorColor = detailAccent
                                        )
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = { saveOrchardNotes() },
                                            enabled = hasNotesChanges && !isSavingNotes,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("detail_save_notes_button"),
                                            shape = appMediumShape(),
                                            colors = ButtonDefaults.buttonColors(containerColor = detailAccent)
                                        ) {
                                            if (isSavingNotes) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color.White
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Saving…", color = Color.White)
                                            } else {
                                                Text(
                                                    text = "Save Notes",
                                                    fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Unified 360° Activity Timeline Header & Filter Pills
                        item(key = "detail_timeline_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Activity Timeline (${fullTimeline.size})",
                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(
                                        ProfileTimelineFilter.entries,
                                        key = { it.name },
                                        contentType = { "timeline_filter_chip" }
                                    ) { filter ->
                                        val isSelected = selectedTimelineFilter == filter
                                        val count = when (filter) {
                                            ProfileTimelineFilter.ALL -> fullTimeline.size
                                            ProfileTimelineFilter.BOOKINGS -> bookingEntryCount
                                            ProfileTimelineFilter.PAYFLOW -> payFlowEntryCount
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { selectedTimelineFilter = filter }
                                                .padding(vertical = 6.dp)
                                                .testTag("timeline_filter_${filter.name.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isSelected) detailAccent else detailFallbackCardColor,
                                                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(
                                                    0.75.dp,
                                                    detailFallbackBorderColor
                                                )
                                            ) {
                                                Text(
                                                    text = "${filter.label} ($count)",
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = boostTextWeight(
                                                        if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontVis
                                                    ),
                                                    fontSize = 12.5.sp,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredTimeline.isEmpty()) {
                            item(key = "detail_timeline_empty") {
                                Card(
                                    modifier = cardModifier(appMediumShape()),
                                    shape = appMediumShape(),
                                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                    border = null
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        ThemedIcon(
                                            imageVector = if (selectedTimelineFilter == ProfileTimelineFilter.PAYFLOW) {
                                                Icons.Rounded.AccountBalanceWallet
                                            } else {
                                                Icons.Default.ReceiptLong
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = when (selectedTimelineFilter) {
                                                ProfileTimelineFilter.ALL -> "No activity recorded yet"
                                                ProfileTimelineFilter.BOOKINGS -> "No booking records found"
                                                ProfileTimelineFilter.PAYFLOW -> "No PayFlow entries matched"
                                            },
                                            fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Records matched by phone or name appear here automatically.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        } else {
                            items(
                                filteredTimeline,
                                key = { it.key },
                                contentType = { entry ->
                                    if (entry is FarmerTimelineEntry.BookingEntry) "timeline_booking" else "timeline_payflow"
                                }
                            ) { entry ->
                                when (entry) {
                                    is FarmerTimelineEntry.BookingEntry -> {
                                        val badgeBg = when {
                                            entry.isCancelled -> dueRedBg
                                            entry.dueAmount <= 0.01 && entry.totalAmount > 0.0 -> positiveGreenBg
                                            else -> amberBg
                                        }
                                        val badgeTint = when {
                                            entry.isCancelled -> dueRed
                                            entry.dueAmount <= 0.01 && entry.totalAmount > 0.0 -> positiveGreen
                                            else -> amberTint
                                        }
                                        Card(
                                            modifier = cardModifier(appMediumShape()).animateItem(
                                                fadeInSpec = tween(150),
                                                placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                            ),
                                            shape = appMediumShape(),
                                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                            border = null
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(
                                                            shape = appSmallShape(),
                                                            color = detailAccent.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = entry.serialNumber,
                                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                                fontSize = 11.5.sp,
                                                                color = detailAccent,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        if (entry.dateLabel.isNotBlank()) {
                                                            Text(
                                                                text = entry.dateLabel,
                                                                fontSize = 11.5.sp,
                                                                color = detailSecondaryText
                                                            )
                                                        }
                                                    }

                                                    Surface(
                                                        shape = appSmallShape(),
                                                        color = badgeBg
                                                    ) {
                                                        Text(
                                                            text = entry.paymentStatus,
                                                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                            fontSize = 11.5.sp,
                                                            color = badgeTint,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(8.dp))

                                                Text(
                                                    text = entry.serviceType,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = entry.summary,
                                                    fontSize = 13.sp,
                                                    color = detailSecondaryText,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "Total: ${formatRupeesCompact(entry.totalAmount)}",
                                                        fontSize = 12.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = "Paid: ${formatRupeesCompact(entry.paidAmount)}",
                                                        fontSize = 12.5.sp,
                                                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                        color = positiveGreen
                                                    )
                                                    Text(
                                                        text = if (entry.isCancelled) "Cancelled" else "Due: ${formatRupeesCompact(entry.dueAmount)}",
                                                        fontSize = 12.5.sp,
                                                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                        color = if (entry.dueAmount > 0.01 && !entry.isCancelled) dueRed else positiveGreen
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    is FarmerTimelineEntry.PayFlowEntry -> {
                                        val txType = entry.type.trim().uppercase(Locale.ROOT)
                                        val isPaid = txType == PayFlowTxType.PAID
                                        val isGave = txType == PayFlowTxType.GAVE
                                        val blueSlate = if (isDarkOrAmoled) Color(0xFF93C5FD) else Color(0xFF2563EB)
                                        val blueSlateBg = blueSlate.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f)
                                        val amber = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
                                        val amberBg = amber.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f)
                                        val resolvedTint = when {
                                            isPaid -> blueSlate
                                            isGave -> amber
                                            else -> positiveGreen
                                        }
                                        val resolvedBg = when {
                                            isPaid -> blueSlateBg
                                            isGave -> amberBg
                                            else -> positiveGreenBg
                                        }
                                        val resolvedBadge = when {
                                            isPaid -> "Paid Out"
                                            isGave -> "Lent"
                                            else -> "Received"
                                        }
                                        val resolvedPrefix = when {
                                            isPaid -> ""
                                            isGave -> "-"
                                            else -> "+"
                                        }
                                        Card(
                                            modifier = cardModifier(appMediumShape()).animateItem(
                                                fadeInSpec = tween(150),
                                                placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                            ),
                                            shape = appMediumShape(),
                                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                            border = null
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(resolvedBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = if (isPaid) Icons.Rounded.Payments else Icons.Rounded.AccountBalanceWallet,
                                                        contentDescription = null,
                                                        tint = resolvedTint,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(
                                                            shape = appSmallShape(),
                                                            color = resolvedBg
                                                        ) {
                                                            Text(
                                                                text = resolvedBadge,
                                                                fontSize = 10.5.sp,
                                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                                color = resolvedTint,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        if (entry.dateLabel.isNotBlank()) {
                                                            Text(
                                                                text = entry.dateLabel,
                                                                fontSize = 11.5.sp,
                                                                color = detailSecondaryText
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = entry.reason,
                                                        fontSize = 14.sp,
                                                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "PayFlow • ${entry.paymentMode}" + if (isPaid) " • Non-returnable" else "",
                                                        fontSize = 12.sp,
                                                        color = detailSecondaryText
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Text(
                                                    text = "$resolvedPrefix${formatRupeesCompact(entry.amount)}",
                                                    fontSize = 15.sp,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    color = resolvedTint
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "detail_bottom_spacer") {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }

            // iOS 27 lineless floating compact top bar with progressive blur scrim
            IosCompactFloatingTopBar(
                title = contact.name.ifBlank { "Contact Profile" },
                isCollapsed = isDetailCollapsed,
                onBack = onDismiss,
                hazeState = detailHazeState,
                backdrop = detailOverlayBackdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                modifier = Modifier.align(Alignment.TopCenter),
                trailingContent = {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            WhatsAppHelper.openAddContactIntent(context, contact.name, contact.phone)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_header_save_phone_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Save to Phone Contacts",
                            tint = detailAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onDeleteContact()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_delete_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Contact",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
    }

    // 1-Tap Combined Farmer Statement Bottom Sheet (WhatsApp + PDF)
    if (showStatementSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { if (!isGeneratingPdf) showStatementSheet = false },
            sheetState = sheetState,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            containerColor = if (isAmoled) Color(0xFF121214) else MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Share Combined Statement",
                    fontSize = 19.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${contact.name.ifBlank { "Farmer" }} • " + when {
                        totals.netPending > 0.01 -> "Pending ${formatRupeesCompact(totals.netPending)}"
                        totals.netPending < -0.01 -> "Advance ${formatRupeesCompact(abs(totals.netPending))}"
                        else -> "Settled (₹0)"
                    },
                    fontSize = 13.sp,
                    color = detailSecondaryText
                )

                Surface(
                    shape = appMediumShape(),
                    color = detailFallbackCardColor,
                    border = androidx.compose.foundation.BorderStroke(0.75.dp, detailFallbackBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(appMediumShape())
                        .clickable(enabled = !isGeneratingPdf) {
                            val message = buildFarmerStatementWhatsAppText(
                                businessInfo = businessInfo,
                                farmerName = contact.name,
                                farmerPhone = contact.phone,
                                farmerAddress = contact.address,
                                orchardInfo = orchardInput.trim(),
                                timeline = fullTimeline,
                                totals = totals
                            )
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            showStatementSheet = false
                            shareStatementOnWhatsApp(context, contact.phone, message)
                        }
                        .testTag("statement_share_whatsapp")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(positiveGreenBg),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = null,
                                tint = positiveGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Share on WhatsApp",
                                fontSize = 15.5.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Formatted plain-text statement across Bookings & PayFlow",
                                fontSize = 12.sp,
                                color = detailSecondaryText
                            )
                        }
                    }
                }

                Surface(
                    shape = appMediumShape(),
                    color = detailFallbackCardColor,
                    border = androidx.compose.foundation.BorderStroke(0.75.dp, detailFallbackBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(appMediumShape())
                        .clickable(enabled = !isGeneratingPdf) {
                            isGeneratingPdf = true
                            scope.launch {
                                generateAndShareFarmerStatementPdf(
                                    context = context,
                                    businessInfo = businessInfo,
                                    farmerName = contact.name,
                                    farmerPhone = contact.phone,
                                    farmerAddress = contact.address,
                                    farmerCategory = contact.category,
                                    orchardInfo = orchardInput.trim(),
                                    timeline = fullTimeline,
                                    totals = totals
                                )
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                isGeneratingPdf = false
                                showStatementSheet = false
                            }
                        }
                        .testTag("statement_share_pdf")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(dueRedBg),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = dueRed
                                )
                            } else {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    tint = dueRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isGeneratingPdf) "Generating PDF Statement…" else "Share PDF Statement",
                                fontSize = 15.5.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Multi-page A4 PDF with Business header, ledger tables & net balance",
                                fontSize = 12.sp,
                                color = detailSecondaryText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    // 1-Tap In-Place Quick PayFlow Entry Dialog linked to this farmer
    if (showQuickPayFlowDialog) {
        ContactQuickPayFlowDialog(
            farmerName = contact.name.ifBlank { "Farmer" },
            farmerPhone = contact.phone,
            farmerAddress = contact.address,
            existingParty = relatedPayFlowPair.first.firstOrNull(),
            pendingUdhaarBalance = totals.payFlowNet.coerceAtLeast(0.0),
            isDarkOrAmoled = isDarkOrAmoled,
            isAmoled = isAmoled,
            onDismiss = { showQuickPayFlowDialog = false },
            onSave = { txType, amount, paymentMode, reason, dateMillis ->
                scope.launch {
                    val repo = PayFlowRepository(resolvedDb.payFlowDao())
                    val ok = withContext(Dispatchers.IO) {
                        try {
                            val now = System.currentTimeMillis()
                            val matchedParty = relatedPayFlowPair.first.firstOrNull()
                            val party = if (matchedParty != null) {
                                matchedParty.copy(updatedAt = now)
                            } else {
                                PayFlowParty(
                                    name = contact.name.ifBlank { "Farmer" },
                                    phone = contact.phone.trim(),
                                    address = contact.address.trim(),
                                    category = "Customer",
                                    createdAt = now,
                                    updatedAt = now
                                )
                            }
                            repo.upsertParty(party)
                            val fallbackReason = when (txType) {
                                PayFlowTxType.PAID -> "Paid Out"
                                PayFlowTxType.GOT -> "Received"
                                else -> "Lent"
                            }
                            val tx = PayFlowTransaction(
                                partyId = party.id,
                                type = txType,
                                amount = amount,
                                reason = reason.trim().ifBlank { fallbackReason },
                                paymentMode = paymentMode,
                                dateMillis = dateMillis,
                                createdAt = now
                            )
                            repo.upsertTransaction(tx)
                            true
                        } catch (_: Exception) {
                            false
                        }
                    }
                    if (ok) {
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(context, "PayFlow entry saved for ${contact.name.ifBlank { "Farmer" }}", Toast.LENGTH_SHORT).show()
                        showQuickPayFlowDialog = false
                    } else {
                        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(context, "Failed to save PayFlow entry", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContactQuickPayFlowDialog(
    farmerName: String,
    farmerPhone: String,
    farmerAddress: String,
    existingParty: PayFlowParty?,
    pendingUdhaarBalance: Double,
    isDarkOrAmoled: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    onSave: (txType: String, amount: Double, paymentMode: String, reason: String, dateMillis: Long) -> Unit
) {
    val haptics = rememberHaptics()
    val blueSlate = if (isDarkOrAmoled) Color(0xFF93C5FD) else Color(0xFF2563EB)
    val amber = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val surfaceBg = if (isAmoled) Color(0xFF141519) else MaterialTheme.colorScheme.surfaceContainerHigh

    var selectedType by remember {
        mutableStateOf(if (pendingUdhaarBalance > 0.01) PayFlowTxType.GOT else PayFlowTxType.GAVE)
    }
    var amountText by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("Cash") }
    var reasonText by remember { mutableStateOf("") }
    var selectedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val modes = remember { listOf("Cash", "GPay", "mPay", "Bank", "Cheque") }
    val activeColor = when (selectedType) {
        PayFlowTxType.PAID -> blueSlate
        PayFlowTxType.GAVE -> amber
        else -> emerald
    }

    val amountVal = amountText.trim().toDoubleOrNull()
    val canSave = amountVal != null && amountVal > 0.0 && !isSaving

    val dateDisplay = remember(selectedDateMillis) { formatCrmDate(selectedDateMillis) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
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
                                set(
                                    utcCal.get(Calendar.YEAR),
                                    utcCal.get(Calendar.MONTH),
                                    utcCal.get(Calendar.DAY_OF_MONTH),
                                    12, 0, 0
                                )
                            }
                            selectedDateMillis = localCal.timeInMillis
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

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = appDialogShape(),
            color = surfaceBg,
            border = androidx.compose.foundation.BorderStroke(
                0.75.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDarkOrAmoled) 0.35f else 0.55f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 18.dp)
                .testTag("contact_quick_payflow_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quick PayFlow Entry",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = buildString {
                                append(farmerName)
                                if (existingParty == null) append(" • New PayFlow Party")
                                if (farmerPhone.isNotBlank()) append(" • $farmerPhone")
                            },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { if (!isSaving) onDismiss() }) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 3-way Type Selector Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple(PayFlowTxType.PAID, "Paid Out", blueSlate),
                        Triple(PayFlowTxType.GAVE, "Lent", amber),
                        Triple(PayFlowTxType.GOT, "Received", emerald)
                    ).forEach { (typeKey, label, color) ->
                        val isSel = selectedType == typeKey
                        Surface(
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                selectedType = typeKey
                            },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isSel) color else color.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .padding(vertical = 4.dp)
                                .testTag("quick_pf_type_${typeKey.lowercase(Locale.ROOT)}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else color,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Amount Input
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = raw.filter { it.isDigit() || it == '.' }
                    },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = appInputShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_pf_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeColor,
                        cursorColor = activeColor
                    )
                )

                // Quick Half / Full Settle buttons when receivable balance exists and GOT is selected
                if (selectedType == PayFlowTxType.GOT && pendingUdhaarBalance > 0.01) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Half (${formatRupeesCompact(pendingUdhaarBalance / 2.0)})" to (pendingUdhaarBalance / 2.0),
                            "Full (${formatRupeesCompact(pendingUdhaarBalance)})" to pendingUdhaarBalance
                        ).forEach { (lbl, amt) ->
                            Surface(
                                onClick = {
                                    haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                    amountText = if (amt % 1.0 == 0.0) amt.toInt().toString() else String.format(Locale.US, "%.2f", amt)
                                },
                                shape = RoundedCornerShape(percent = 50),
                                color = emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = lbl,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Payment Mode Pills
                Text(
                    text = "Mode",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(modes, key = { it }, contentType = { "payflow_mode_chip" }) { mode ->
                        val isSel = selectedMode == mode
                        Surface(
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                selectedMode = mode
                            },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isSel) activeColor else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = mode,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Reason Chips + Input
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PAYFLOW_REASON_CHIPS, key = { it }, contentType = { "payflow_reason_chip" }) { chip ->
                        val isSel = reasonText.equals(chip, ignoreCase = true)
                        Surface(
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                reasonText = chip
                            },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isSel) activeColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                0.7.dp,
                                if (isSel) activeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = chip,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) activeColor else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = { Text("Reason / Note") },
                    singleLine = true,
                    shape = appInputShape(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date: $dateDisplay",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showDatePicker = true
                        }
                    ) {
                        Text("Pick Date", color = activeColor, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (!isSaving) onDismiss() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = appMediumShape()
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val amt = amountVal ?: return@Button
                            isSaving = true
                            onSave(selectedType, amt, selectedMode, reasonText, selectedDateMillis)
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("quick_pf_save_button"),
                        shape = appMediumShape(),
                        colors = ButtonDefaults.buttonColors(containerColor = activeColor)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = when (selectedType) {
                                    PayFlowTxType.PAID -> "Save Paid Out"
                                    PayFlowTxType.GAVE -> "Save Lending"
                                    else -> "Save Received"
                                },
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManualAddContactModal(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, address: String, category: String, autoSavePhone: Boolean) -> Unit,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {
    val prefix = "+91 "
    var name by remember { mutableStateOf("") }
    var phoneTextFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = prefix,
                selection = TextRange(prefix.length)
            )
        )
    }
    var phone by remember { mutableStateOf(prefix) }
    var address by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Farmer") }
    var autoSavePhoneContacts by remember { mutableStateOf(true) }
    var isSavingContact by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled
    val useRealGlass = !isMaterialLook &&
        isLiquidGlass &&
        isGlassSupported() &&
        backdrop != null &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
        )
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    val modalShape = appDialogShape()

    val fieldContainerFocused = MaterialTheme.colorScheme.surfaceContainerHighest.copy(
        alpha = if (isDarkOrAmoled) 0.52f else 0.72f
    )
    val fieldContainerUnfocused = MaterialTheme.colorScheme.surfaceContainerHighest.copy(
        alpha = if (isDarkOrAmoled) 0.45f else 0.65f
    )
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fieldContainerFocused,
        unfocusedContainerColor = fieldContainerUnfocused,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = if (isMaterialLook) {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
        } else {
            (if (isDarkOrAmoled) Color.White else Color.Black).copy(alpha = if (isDarkOrAmoled) 0.28f else 0.18f)
        },
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
    )

    val phoneDigits = phone.removePrefix("+91").filter { it.isDigit() }
    val isSaveEnabled = !isSavingContact && name.trim().isNotEmpty() && phoneDigits.isNotEmpty()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .widthIn(max = 520.dp)
            .imePadding()
            .clip(modalShape)
            .then(
                when {
                    isMaterialLook -> Modifier
                        .material3SoftBlurSurface(
                            backdrop = backdrop,
                            shape = modalShape,
                            blurRadius = 26.dp,
                            darkAlpha = 0.72f,
                            lightAlpha = 0.78f
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            shape = modalShape
                        )
                    useRealGlass -> Modifier
                        .liquidGlassNav(
                            shape = modalShape,
                            backdrop = backdrop,
                            isMenu = true,
                            area = com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                        )
                        .background(
                            color = if (isDarkOrAmoled) Color(0xFF0F172A).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.55f),
                            shape = modalShape
                        )
                        .glassEdge(modalShape, com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS)
                    else -> Modifier
                        .background(
                            color = if (isAmoled) Color(0xFF141418) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = modalShape
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            shape = modalShape
                        )
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(22.dp)
            .testTag("add_contact_modal_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "New Contact Details",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = capitalizeWordsNaturally(it) },
                    label = { Text("Farmer / Contact Name *") },
                    singleLine = true,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus(),
                    shape = appInputShape(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = phoneTextFieldValue,
                    onValueChange = { newValue ->
                        val rawText = newValue.text
                        var cleanDigits = if (rawText.startsWith(prefix)) {
                            rawText.substring(prefix.length).filter { it.isDigit() }
                        } else {
                            rawText.removePrefix("+91").removePrefix("+").filter { it.isDigit() }
                        }
                        if (cleanDigits.length > 10) {
                            cleanDigits = cleanDigits.take(10)
                        }
                        val formattedText = prefix + cleanDigits
                        val targetSelStart = maxOf(prefix.length, minOf(newValue.selection.start, formattedText.length))
                        val targetSelEnd = maxOf(prefix.length, minOf(newValue.selection.end, formattedText.length))
                        phoneTextFieldValue = TextFieldValue(
                            text = formattedText,
                            selection = TextRange(targetSelStart, targetSelEnd)
                        )
                        phone = formattedText
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("e.g. 9876543210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus(),
                    shape = appInputShape(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = capitalizeWordsNaturally(it) },
                    label = { Text("Address / Village / Location") },
                    singleLine = true,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus(),
                    shape = appInputShape(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = capitalizeWordsNaturally(it) },
                    label = { Text("Category (e.g. Farmer, Supplier, Buyer)") },
                    singleLine = true,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus(),
                    shape = appInputShape(),
                    colors = fieldColors
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(appSmallShape())
                        .clickable { autoSavePhoneContacts = !autoSavePhoneContacts }
                        .padding(vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = autoSavePhoneContacts,
                        onCheckedChange = { autoSavePhoneContacts = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Automatically add to device Phone Contacts",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("cancel_contact_button")
                ) {
                    Text(text = "Cancel", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (isSaveEnabled) {
                            isSavingContact = true
                            coroutineScope.launch {
                                try {
                                    onSave(name.trim(), phone.trim(), address.trim(), category.trim(), autoSavePhoneContacts)
                                } catch (t: Throwable) {
                                    android.util.Log.e("ManualAddContact", "Error saving contact", t)
                                } finally {
                                    isSavingContact = false
                                }
                            }
                        }
                    },
                    enabled = isSaveEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.12f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDarkOrAmoled) 0.55f else 0.45f)
                    ),
                    shape = appInputShape(),
                    modifier = Modifier.testTag("save_contact_button")
                ) {
                    if (isSavingContact) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(text = "Save Contact", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
