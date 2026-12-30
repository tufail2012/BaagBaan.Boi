package com.example.ui.components
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.waterDropRipple
import com.example.ui.theme.expressivePressMorph
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.CornerBasedShape
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.HazeMaterials

import android.content.Context
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import com.example.util.rememberScrollHapticFeedback
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import com.example.data.VarietyLine
import com.example.data.calculateTotalAmountMultiVariety
import com.example.data.serializeVarietyLines
import com.example.data.parseVarietyLines
import androidx.compose.material.icons.filled.Nature
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.ui.text.input.ImeAction
import com.example.util.MapHelper
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.window.Dialog
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import com.example.util.ReceiptData
import com.example.util.ReceiptGenerator
import com.example.ui.CropViewModel
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.ui.theme.getAppDimBackgroundColor
import com.example.ui.theme.getSectionAccentColor
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.rememberCombinedBackdrop
import androidx.compose.runtime.rememberCoroutineScope
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "agri_crop_preferences")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FarmerFormScreen(
    viewModel: CropViewModel,
    modifier: Modifier = Modifier,
    pageCategory: String = "",
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    backdrop: LayerBackdrop? = null,
    lazyListState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
) {
    val density = LocalDensity.current
    var floatingControlsHeightPx by remember { mutableStateOf(0) }
    val floatingControlsHeightDp = with(density) { floatingControlsHeightPx.toDp() }

    val context = LocalContext.current
    val haptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()
    lazyListState.rememberScrollHapticFeedback(offsetStepPx = 120)

    var multiplePhoneNumbers by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    var selectedContactNameForDialog by remember { mutableStateOf<String?>(null) }
    var expandedFieldKey by rememberSaveable { mutableStateOf<String?>(null) }
    val toggleField: (String) -> Unit = { key ->
        expandedFieldKey = if (expandedFieldKey == key) "" else key
    }

    val formatPhoneNumber = { rawInput: String ->
        val pfx = "+91 "
        var digits = rawInput.replace("[^0-9]".toRegex(), "")
        if (digits.startsWith("91") && digits.length > 10) {
            digits = digits.substring(digits.length - 10)
        }
        if (digits.length > 10) {
            digits = digits.takeLast(10)
        }
        if (digits.isNotEmpty()) {
            pfx + digits
        } else {
            pfx
        }
    }

    val processSelectedContact: (Uri) -> Unit = { contactUri ->
        Log.d("FarmerFormScreen", "Processing contact URI: $contactUri")
        var contactId: String? = null
        var displayName: String? = null
        val phoneNumbers = mutableListOf<Pair<String, String>>()

        try {
            // Query 1: Query Contact details (ID and Display Name)
            context.contentResolver.query(
                contactUri,
                arrayOf(
                    ContactsContract.Contacts._ID,
                    ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY).let {
                        if (it < 0) cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME) else it
                    }
                    if (idIdx >= 0) contactId = cursor.getString(idIdx)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx)
                }
            }

            if (contactId.isNullOrEmpty()) {
                contactId = try {
                    ContentUris.parseId(contactUri).toString()
                } catch (e: Exception) {
                    contactUri.lastPathSegment
                }
            }

            Log.d("FarmerFormScreen", "Resolved Contact ID: $contactId, Display Name: $displayName")

            // Query 2: Fetch phone numbers associated with this Contact ID
            if (!contactId.isNullOrEmpty()) {
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.NUMBER,
                        ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.LABEL,
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                    ),
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(contactId),
                    null
                )?.use { phoneCursor ->
                    val numIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val typeIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                    val labelIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LABEL)
                    val nameIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)

                    while (phoneCursor.moveToNext()) {
                        if (numIdx >= 0) {
                            val num = phoneCursor.getString(numIdx)
                            if (!num.isNullOrBlank()) {
                                val type = if (typeIdx >= 0) phoneCursor.getInt(typeIdx) else ContactsContract.CommonDataKinds.Phone.TYPE_OTHER
                                val customLabel = if (labelIdx >= 0) phoneCursor.getString(labelIdx) else null
                                val typeLabel = ContactsContract.CommonDataKinds.Phone.getTypeLabel(
                                    context.resources,
                                    type,
                                    customLabel ?: ""
                                ).toString()

                                if (displayName.isNullOrBlank() && nameIdx >= 0) {
                                    val fetchedName = phoneCursor.getString(nameIdx)
                                    if (!fetchedName.isNullOrBlank()) displayName = fetchedName
                                }

                                val cleanNum = num.replace("[^0-9+]".toRegex(), "")
                                if (phoneNumbers.none { it.first.replace("[^0-9+]".toRegex(), "") == cleanNum }) {
                                    phoneNumbers.add(Pair(num, typeLabel))
                                }
                            }
                        }
                    }
                }
            }

            // Query 3: Fallback query directly on contactUri if no phone numbers retrieved yet
            if (phoneNumbers.isEmpty()) {
                context.contentResolver.query(
                    contactUri,
                    null,
                    null,
                    null,
                    null
                )?.use { fallbackCursor ->
                    if (fallbackCursor.moveToFirst()) {
                        val numIdx = fallbackCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val nameIdx = fallbackCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        if (numIdx >= 0) {
                            val num = fallbackCursor.getString(numIdx)
                            if (!num.isNullOrBlank()) {
                                phoneNumbers.add(Pair(num, "Phone"))
                            }
                        }
                        if (displayName.isNullOrBlank() && nameIdx >= 0) {
                            val fetchedName = fallbackCursor.getString(nameIdx)
                            if (!fetchedName.isNullOrBlank()) displayName = fetchedName
                        }
                    }
                }
            }

            displayName?.takeIf { it.isNotBlank() }?.let { safeName ->
                viewModel.farmerName.value = safeName
            }

            // Handle Phone Numbers
            if (phoneNumbers.isEmpty()) {
                Toast.makeText(context, "Selected contact has no phone number", Toast.LENGTH_SHORT).show()
            } else if (phoneNumbers.size == 1) {
                val formatted = formatPhoneNumber(phoneNumbers.first().first)
                viewModel.contactNumber.value = formatted
                Toast.makeText(context, "Contact number added", Toast.LENGTH_SHORT).show()
            } else {
                selectedContactNameForDialog = displayName
                multiplePhoneNumbers = phoneNumbers
            }

        } catch (e: Exception) {
            Log.e("FarmerFormScreen", "Error resolving contact details", e)
            Toast.makeText(context, "Failed to read contact details", Toast.LENGTH_SHORT).show()
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { contactUri: Uri? ->
        if (contactUri != null) {
            Log.d("FarmerFormScreen", "Selected contact URI: $contactUri")
            processSelectedContact(contactUri)
        } else {
            Log.d("FarmerFormScreen", "Contact picker cancelled or no contact selected")
        }
    }

    val launchContactPicker = {
        try {
            contactPickerLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            Log.e("FarmerFormScreen", "No contact picker activity found", e)
            Toast.makeText(context, "No contact picker app found on device", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("FarmerFormScreen", "Failed to launch contact picker", e)
            Toast.makeText(context, "Unable to open contacts picker", Toast.LENGTH_SHORT).show()
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchContactPicker()
        } else {
            Toast.makeText(context, "Contacts permission is required to select a contact", Toast.LENGTH_SHORT).show()
        }
    }

    val speechToTextLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                val current = viewModel.notes.value
                val updated = if (current.isBlank()) spokenText else "$current $spokenText"
                viewModel.notes.value = updated
            }
        }
    }

    val launchSpeechToText = {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak notes or inspection remarks...")
            }
            speechToTextLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Log.e("FarmerFormScreen", "Speech recognizer not found", e)
            Toast.makeText(context, "Voice input not available on this device", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("FarmerFormScreen", "Failed to launch speech recognizer", e)
            Toast.makeText(context, "Unable to open voice input", Toast.LENGTH_SHORT).show()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchSpeechToText()
        } else {
            Toast.makeText(context, "Microphone permission is required for voice input", Toast.LENGTH_SHORT).show()
        }
    }
    val serialNumber by viewModel.serialNumber.collectAsState()
    val farmerName by viewModel.farmerName.collectAsState()
    val farmerAddress by viewModel.farmerAddress.collectAsState()
    val contactNumber by viewModel.contactNumber.collectAsState()
    val serviceType by viewModel.serviceType.collectAsState()
    val plantVariety by viewModel.plantVariety.collectAsState()
    val rootstock by viewModel.rootstock.collectAsState()
    val feathers by viewModel.feathers.collectAsState()
    val importCountry by viewModel.importCountry.collectAsState()
    val rootDiameter by viewModel.rootDiameter.collectAsState()
    val quantity by viewModel.quantity.collectAsState()
    val landAreaAcres by viewModel.landAreaAcres.collectAsState()
    val soilType by viewModel.soilType.collectAsState()
    val healthStage by viewModel.healthStage.collectAsState()
    val location by viewModel.location.collectAsState()
    val visitDate by viewModel.visitDate.collectAsState()
    val soilHealthObservations by viewModel.soilHealthObservations.collectAsState()
    val plantHealthObservations by viewModel.plantHealthObservations.collectAsState()
    val graftType by viewModel.graftType.collectAsState()
    val scionVariety by viewModel.scionVariety.collectAsState()
    val perUnitGraftingCharge by viewModel.perUnitGraftingCharge.collectAsState()
    val graftingCharges by viewModel.graftingCharges.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val amountPaid by viewModel.amountPaid.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val bookingDate by viewModel.bookingDate.collectAsState()
    val expectedDelivery by viewModel.expectedDelivery.collectAsState()
    val paymentProofUri by viewModel.paymentProofUri.collectAsState()
    val paymentProofName by viewModel.paymentProofName.collectAsState()
    val editingId by viewModel.editingRecordId.collectAsState()
    val currentViewMode by viewModel.viewMode.collectAsState()
    val selectedService by viewModel.selectedService.collectAsState()
    val effectiveCategory = pageCategory.ifBlank { selectedService }
    val selectedPruningSubTab by viewModel.selectedPruningSubTab.collectAsState()
    val selectedRootstockSubTab by viewModel.selectedRootstockSubTab.collectAsState()
    val selectedGenevaOption by viewModel.selectedGenevaOption.collectAsState()
    val varietyLines by viewModel.varietyLines.collectAsState()
    val allRecords by viewModel.allRecords.collectAsState()
    val gardenPlanningEntries by remember { com.example.data.AppDatabase.getDatabase(context).gardenPlanningDao().getAllEntries() }.collectAsState(initial = emptyList())
    val savedFarmerContacts by remember { com.example.data.AppDatabase.getDatabase(context).farmerContactDao().getAllContacts() }.collectAsState(initial = emptyList())
    var showSavedFarmersSheet by remember { mutableStateOf(false) }
    var isSavingBooking by remember { mutableStateOf(false) }
    var pendingDuplicateMatch by remember { mutableStateOf<DuplicateBookingMatch?>(null) }

    val inlinePhoneMatch by remember(contactNumber, farmerName, farmerAddress, savedFarmerContacts, allRecords, gardenPlanningEntries) {
        derivedStateOf {
            if (farmerName.isNotBlank() && farmerAddress.isNotBlank()) null
            else SavedFarmerLookupHelper.findPhoneMatch(
                rawPhone = contactNumber,
                contacts = savedFarmerContacts,
                cropRecords = allRecords,
                gardenEntries = gardenPlanningEntries
            )
        }
    }

    val matchingPreviousBookings by remember(contactNumber, allRecords, gardenPlanningEntries, editingId) {
        derivedStateOf {
            BookingLookupHelper.findMatchingBookings(
                rawInputPhone = contactNumber,
                cropRecords = allRecords,
                gardenEntries = gardenPlanningEntries,
                excludeCropId = editingId
            )
        }
    }

    val inventoryItems by remember { com.example.data.AppDatabase.getDatabase(context).inventoryDao().getAllItems() }.collectAsState(initial = emptyList())
    val isStockApplicable = !serviceType.contains("Site Visit", ignoreCase = true) && !serviceType.contains("Pruning", ignoreCase = true)

    val matchedInventoryItem by remember(serviceType, plantVariety, rootstock, inventoryItems) {
        androidx.compose.runtime.derivedStateOf {
            if (!isStockApplicable) null
            else {
                val cat = com.example.data.InventoryStockManager.normalizeCategory(serviceType)
                val cVar = plantVariety.trim()
                val cRoot = rootstock.trim()
                val pool = inventoryItems.filter {
                    com.example.data.InventoryStockManager.normalizeCategory(it.category).equals(cat, ignoreCase = true) ||
                    it.category.equals(serviceType, ignoreCase = true)
                }.ifEmpty { inventoryItems }

                when {
                    cVar.isNotBlank() && cRoot.isNotBlank() -> {
                        pool.firstOrNull {
                            (it.variety.equals(cVar, ignoreCase = true) || it.itemName.contains(cVar, ignoreCase = true)) &&
                            (it.itemName.contains(cRoot, ignoreCase = true) || it.variety.contains(cRoot, ignoreCase = true))
                        } ?: pool.firstOrNull { it.variety.equals(cVar, ignoreCase = true) }
                    }
                    cat.equals("Imported Rootstock", ignoreCase = true) && cRoot.isNotBlank() -> {
                        pool.firstOrNull {
                            it.variety.equals(cRoot, ignoreCase = true) ||
                            it.itemName.contains(cRoot, ignoreCase = true)
                        }
                    }
                    cVar.isNotBlank() -> {
                        pool.firstOrNull { it.variety.equals(cVar, ignoreCase = true) }
                            ?: pool.firstOrNull { it.itemName.equals(cVar, ignoreCase = true) }
                            ?: pool.firstOrNull { it.itemName.contains(cVar, ignoreCase = true) }
                    }
                    cRoot.isNotBlank() -> {
                        pool.firstOrNull { it.variety.equals(cRoot, ignoreCase = true) || it.itemName.contains(cRoot, ignoreCase = true) }
                    }
                    pool.size == 1 -> pool.first()
                    else -> null
                }
            }
        }
    }

    val effectiveAvailableStock = remember(matchedInventoryItem, editingId) {
        val baseStock = matchedInventoryItem?.currentQuantity ?: 0
        val oldQty = if (editingId != null && viewModel.editingOldRecord != null) viewModel.editingOldRecord?.quantity ?: 0 else 0
        baseStock + oldQty
    }

    val requestedQtyInt = quantity.toIntOrNull() ?: 0
    val isInsufficientStock = isStockApplicable && matchedInventoryItem != null && requestedQtyInt > effectiveAvailableStock

    var selectedTemplate by remember { mutableStateOf("Booking Confirmation") }
    var templateMenuExpanded by remember { mutableStateOf(false) }
    var messagePreviewExpanded by remember { mutableStateOf(false) }
    val templateOptions = com.example.util.MessageTemplateHelper.TEMPLATE_OPTIONS
    val clipboardManager = LocalClipboardManager.current

    var generatedReceiptUri by remember { mutableStateOf<Uri?>(null) }
    var generatedReceiptBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var showReceiptDialog by remember { mutableStateOf(false) }

    var showWaFormConfirmDialog by remember { mutableStateOf(false) }
    var showSmsFormConfirmDialog by remember { mutableStateOf(false) }
    var showShareFormReceiptConfirmDialog by remember { mutableStateOf(false) }
    var showWaFormReceiptConfirmDialog by remember { mutableStateOf(false) }
    var pendingUnsavedFormReceipt by remember { mutableStateOf<Pair<Uri, String>?>(null) }

    val proofPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.paymentProofUri.value = uri.toString()
            viewModel.paymentProofName.value = uri.lastPathSegment ?: "UPI_Payment_Proof.jpg"
            Toast.makeText(context, "Payment proof attached successfully", Toast.LENGTH_SHORT).show()
        }
    }

    val storagePermissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            proofPickerLauncher.launch("image/*")
        } else {
            Toast.makeText(context, "Storage permission denied. Upload operation cancelled.", Toast.LENGTH_SHORT).show()
        }
    }

    val requestStoragePermissionAndUpload = {
        if (ContextCompat.checkSelfPermission(context, storagePermissionToRequest) == PackageManager.PERMISSION_GRANTED) {
            proofPickerLauncher.launch("image/*")
        } else {
            storagePermissionLauncher.launch(storagePermissionToRequest)
        }
    }

    var showDatePickerDialog by remember { mutableStateOf(false) }
    var datePickerInitialStr by remember { mutableStateOf("") }
    var datePickerOnSelected by remember { mutableStateOf<(String) -> Unit>({}) }

    val showDatePicker: (String, (String) -> Unit) -> Unit = { initialDateStr, onDateSelected ->
        datePickerInitialStr = initialDateStr
        datePickerOnSelected = onDateSelected
        showDatePickerDialog = true
    }

    var showManualDateDialog by remember { mutableStateOf(false) }
    var manualDateLabel by remember { mutableStateOf("") }
    var manualDateText by remember { mutableStateOf("") }
    var onManualDateSaved by remember { mutableStateOf<(String) -> Unit>({}) }

    val openManualDateDialog: (String, String, (String) -> Unit) -> Unit = { label, currentValue, onSave ->
        manualDateLabel = label
        manualDateText = currentValue
        onManualDateSaved = onSave
        showManualDateDialog = true
    }

    val prefix = "+91 "

    var contactTextFieldValue by remember {
        val initialText = if (contactNumber.isBlank()) prefix else contactNumber
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(if (initialText.startsWith(prefix)) maxOf(prefix.length, initialText.length) else initialText.length)
            )
        )
    }

    LaunchedEffect(contactNumber) {
        val targetText = if (contactNumber.isBlank()) prefix else contactNumber
        if (targetText != contactTextFieldValue.text) {
            val cursorIndex = if (targetText.startsWith(prefix)) maxOf(prefix.length, targetText.length) else targetText.length
            contactTextFieldValue = TextFieldValue(
                text = targetText,
                selection = TextRange(cursorIndex)
            )
        }
    }

    var visitDateTFV by remember {
        mutableStateOf(TextFieldValue(text = visitDate, selection = TextRange(visitDate.length)))
    }
    LaunchedEffect(visitDate) {
        if (visitDate != visitDateTFV.text) {
            visitDateTFV = TextFieldValue(text = visitDate, selection = TextRange(visitDate.length))
        }
    }

    var bookingDateTFV by remember {
        mutableStateOf(TextFieldValue(text = bookingDate, selection = TextRange(bookingDate.length)))
    }
    LaunchedEffect(bookingDate) {
        if (bookingDate != bookingDateTFV.text) {
            bookingDateTFV = TextFieldValue(text = bookingDate, selection = TextRange(bookingDate.length))
        }
    }

    var expectedDeliveryTFV by remember {
        mutableStateOf(TextFieldValue(text = expectedDelivery, selection = TextRange(expectedDelivery.length)))
    }
    LaunchedEffect(expectedDelivery) {
        if (expectedDelivery != expectedDeliveryTFV.text) {
            expectedDeliveryTFV = TextFieldValue(text = expectedDelivery, selection = TextRange(expectedDelivery.length))
        }
    }

    // Scroll haptic feedback explicitly disabled for FarmerFormScreen per performance and haptic directives

    LaunchedEffect(selectedService, selectedPruningSubTab, selectedRootstockSubTab, selectedGenevaOption) {
        lazyListState.scrollToItem(0)
        expandedFieldKey = null
    }
    LaunchedEffect(editingId) {
        expandedFieldKey = null
    }
    LaunchedEffect(currentViewMode) {
        if (currentViewMode != 0) {
            expandedFieldKey = null
        }
    }

    // Read DataStore saved serial number per service type on screen load / service switch
    LaunchedEffect(serviceType, editingId) {
        if (editingId == null) {
            val key = stringPreferencesKey("saved_serial_number_$serviceType")
            val savedSerial = context.dataStore.data.map { preferences ->
                preferences[key]
            }.firstOrNull()
            if (!savedSerial.isNullOrBlank() && viewModel.serialNumber.value.isBlank()) {
                viewModel.updateSerialNumber(savedSerial)
            }
        }
    }

    var soilMenuExpanded by remember { mutableStateOf(false) }
    var saplingAgeMenuExpanded by remember { mutableStateOf(false) }

    val soilOptions = listOf("Clay Loam", "Sandy Loam", "Rich Alluvial", "Peaty", "Chalky / Rocky")
    val saplingAgeOptions = listOf("1 Year", "2 Years", "3 Years", "4 Years", "5 Years")

    val textFieldShape = appInputShape()
    val isDark = isAppInDarkMode()

    val isImportedPlants = serviceType.equals("Imported", ignoreCase = true)
    val isImportedRootstocks = serviceType.equals("Rootstocks", ignoreCase = true)
    val isSiteVisit = serviceType.equals("Site Visit", ignoreCase = true)
    val isPruning = serviceType.equals("Pruning", ignoreCase = true)
    val isGardenPlanning = serviceType.equals("Garden Planning", ignoreCase = true) || serviceType.equals("Garden", ignoreCase = true)
    val isMultiVarietyApplicable = !isPruning && !isSiteVisit && !isGardenPlanning

    val isMultiVariety = isMultiVarietyApplicable && varietyLines.isNotEmpty()
    val multiVarietySum = if (isMultiVariety) calculateTotalAmountMultiVariety(varietyLines) else 0.0
    val qtyNum = if (isMultiVariety) varietyLines.sumOf { if (it.quantity > 0) it.quantity else it.totalPlants } else (quantity.toIntOrNull() ?: quantity.toDoubleOrNull()?.toInt() ?: 0)
    val priceNum = landAreaAcres.toDoubleOrNull() ?: 0.0
    val graftingChargesNum = if (isImportedRootstocks && graftingCharges.isNotBlank()) (graftingCharges.toDoubleOrNull() ?: 0.0) else 0.0
    val totalPayment = if (isMultiVariety) multiVarietySum + graftingChargesNum else (qtyNum * priceNum) + graftingChargesNum
    val paidAmountNum = amountPaid.toDoubleOrNull() ?: 0.0
    val remainingBalance = maxOf(0.0, totalPayment - paidAmountNum)

    val farmerNameStr = if (farmerName.isBlank()) "Valued Farmer" else farmerName
    val contactNumberStr = if (contactNumber.isBlank()) "N/A" else contactNumber
    val serialStr = if (serialNumber.isBlank()) "N/A" else serialNumber
    val varietyStr = if (isMultiVariety) "${varietyLines.size} Varieties" else if (plantVariety.isNotBlank()) plantVariety else if (rootstock.isNotBlank()) rootstock else selectedService
    val qtyStr = if (isMultiVariety) qtyNum.toString() else quantity
    val totalAmtFormatted = AppFormatter.formatMoneyWhole(totalPayment)
    val paidAmtFormatted = AppFormatter.formatMoneyWhole(paidAmountNum)
    val remBalFormatted = AppFormatter.formatMoneyWhole(remainingBalance)
    val bookingDateStr = if (bookingDate.isBlank()) "N/A" else bookingDate
    val deliveryDateStr = if (expectedDelivery.isBlank()) "To be scheduled" else expectedDelivery

    val generatedMessage = when (selectedTemplate) {
        "Payment Reminder" -> """
            Dear $farmerNameStr,

            This is a friendly payment reminder for your $selectedService booking ($serialStr - $varietyStr).

            • Total Amount: $totalAmtFormatted
            • Amount Paid: $paidAmtFormatted
            • Remaining Balance: $remBalFormatted
            • Payment Status: $paymentStatus

            Please clear the balance of $remBalFormatted at your earliest convenience. Thank you!
        """.trimIndent()

        "Delivery Scheduled" -> """
            Dear $farmerNameStr,

            Your $selectedService order ($serialStr - $varietyStr, Qty: $qtyStr) is scheduled for delivery/fulfillment.

            • Expected Delivery: $deliveryDateStr
            • Remaining Balance: $remBalFormatted
            • Address: ${if (farmerAddress.isNotBlank()) farmerAddress else "Registered Address"}

            Thank you for choosing our agricultural service!
        """.trimIndent()

        "Thank You Note" -> """
            Dear $farmerNameStr,

            Thank you for booking $selectedService ($varietyStr) with us!

            Ref #: $serialStr | Quantity: $qtyStr plants
            Booking Date: $bookingDateStr

            We appreciate your trust in our nursery and wish you a fruitful harvest season!
        """.trimIndent()

        "Live" -> """
            📱 LIVE BOOKING PREVIEW ($selectedService)
            ----------------------------------
            Serial #: $serialStr
            Farmer: $farmerNameStr ($contactNumberStr)
            Address: ${if (farmerAddress.isNotBlank()) farmerAddress else "N/A"}
            Category/Variety: $varietyStr (Qty: $qtyStr)
            Total: $totalAmtFormatted | Paid: $paidAmtFormatted
            Balance: $remBalFormatted | Status: $paymentStatus
            Booking Date: $bookingDateStr | Delivery: $deliveryDateStr
        """.trimIndent()

        else -> """
            🧾 BAAGBAAN BOI
            Ramnagri 192303
            Contacts: +916006143037, +917006996169, +917051826858, +916005096439

            OFFICIAL DIGITAL RECEIPT
            ----------------------------------
            FARMER / CUSTOMER DETAILS:
            • Receipt / Serial #: $serialStr
            • Booking Date: $bookingDateStr
            • Customer Name: $farmerNameStr
            • Contact Phone: $contactNumberStr
            • Address: ${if (farmerAddress.isNotBlank()) farmerAddress else "N/A"}
            • Orchard / Location: ${if (location.isNotBlank()) location else "N/A"}

            ORDER & SERVICE DETAILS:
            • Category: $selectedService
            • Variety / Item: $varietyStr
            • Quantity: $qtyStr plants
            • Expected Delivery: $deliveryDateStr

            PAYMENT BREAKDOWN:
            • Total Amount: $totalAmtFormatted
            • Advance Paid: $paidAmtFormatted
            • Balance Due: $remBalFormatted
            • Payment Status: $paymentStatus
            ----------------------------------
            Thank you for choosing Baagbaan Boi!
        """.trimIndent()
    }

    val screenBgColor = MaterialTheme.colorScheme.background
    val safeScreenBg = remember(isDark, screenBgColor) {
        if (screenBgColor != Color.Unspecified && screenBgColor.alpha > 0.05f) {
            screenBgColor
        } else if (isDark) {
            Color(0xFF202532)
        } else {
            Color(0xFFF8FAFC)
        }
    }
    val accentColorHex by viewModel.accentColorHex.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isMaterialLookForm = com.example.ui.theme.MaterialLookPreference.enabled
    val materialFormPrimary = MaterialTheme.colorScheme.primary
    val parsedPaletteColor = materialFormPrimary
    val formAccent = getSectionAccentColor(effectiveCategory, customPaletteColor = parsedPaletteColor)
    val isAmoled = themeMode == com.example.ui.AppThemeMode.AMOLED
    val kineticAccent = com.example.ui.theme.LocalAppPalette.current.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val kineticTextColor = matteStudioPrimaryText(isDark)
    val materialFormBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val backgroundBrush = remember(isDark, isAmoled, formAccent, isMaterialLookForm, materialFormBg) {
        if (isMaterialLookForm) {
            androidx.compose.ui.graphics.SolidColor(materialFormBg)
        } else {
            getAppDimBackgroundBrush(formAccent, isDark = isDark, isAmoled = isAmoled)
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Form States & Specifications Hoisted for LazyColumn
        // Liquid Glass Switcher (New Entry / Records)
            val viewMode by viewModel.viewMode.collectAsState()
            val isEditing = editingId != null
            val allCropRecords by viewModel.allRecords.collectAsState(initial = emptyList())
            val cropRecordsCount = remember(allCropRecords, effectiveCategory, selectedPruningSubTab, selectedRootstockSubTab, selectedGenevaOption) {
                allCropRecords.count { record ->
                    if (!record.serviceType.equals(effectiveCategory, ignoreCase = true)) return@count false
                    when {
                        effectiveCategory.equals("Pruning", ignoreCase = true) ->
                            record.plantVariety.equals(selectedPruningSubTab, ignoreCase = true)
                        effectiveCategory.equals("Rootstocks", ignoreCase = true) -> {
                            val genevaOption = selectedGenevaOption
                            if (selectedRootstockSubTab.startsWith("Geneva") && genevaOption != null) {
                                record.rootstock.contains(genevaOption, ignoreCase = true)
                            } else {
                                record.rootstock.contains(selectedRootstockSubTab, ignoreCase = true)
                            }
                        }
                        else -> true
                    }
                }
            }

        // Serial Number Manual Field with inner Save Icon & Full Width
        val isSerialLocked by viewModel.isSerialLocked.collectAsState()

        val isLocalPlants = serviceType.equals("Local Plants", ignoreCase = true)
        val isImportedPlants = serviceType.equals("Imported", ignoreCase = true)
        val isImportedRootstocks = serviceType.equals("Rootstocks", ignoreCase = true)
        val isSiteVisit = serviceType.equals("Site Visit", ignoreCase = true)
        val isPruning = serviceType.equals("Pruning", ignoreCase = true)
        val isGardenPlanning = serviceType.equals("Garden Planning", ignoreCase = true) || serviceType.equals("Garden", ignoreCase = true)
        val isMultiVarietyApplicable = !isPruning && !isSiteVisit && !isGardenPlanning

        val specTitle = when {
            isImportedPlants -> "IMPORTED PLANTS SPECIFICATION"
            isImportedRootstocks -> "IMPORTED ROOTSTOCKS SPECIFICATION"
            isSiteVisit -> "SITE VISIT SPECIFICATION"
            isPruning -> "PRUNING SPECIFICATION"
            else -> "$serviceType SPECIFICATION".uppercase()
        }

        // Automatic Calculation: Total Payment = (Quantity * Unit Price) + Grafting Charges (if entered)
        val isMultiVariety = isMultiVarietyApplicable && varietyLines.isNotEmpty()
        val multiVarietySum = if (isMultiVariety) calculateTotalAmountMultiVariety(varietyLines) else 0.0
        val qtyNum = if (isMultiVariety) varietyLines.sumOf { if (it.quantity > 0) it.quantity else it.totalPlants } else (quantity.toIntOrNull() ?: quantity.toDoubleOrNull()?.toInt() ?: 0)
        val priceNum = landAreaAcres.toDoubleOrNull() ?: 0.0
        val graftingChargesNum = if (isImportedRootstocks && graftingCharges.isNotBlank()) (graftingCharges.toDoubleOrNull() ?: 0.0) else 0.0
        val totalPayment = if (isMultiVariety) multiVarietySum + graftingChargesNum else (qtyNum * priceNum) + graftingChargesNum
        val paidAmountNum = amountPaid.toDoubleOrNull() ?: 0.0
        val remainingBalance = maxOf(0.0, totalPayment - paidAmountNum)

        val pillShape = textFieldShape
        val isPureFlatForm = !LiquidGlassPreference.enabled && !MaterialLookPreference.enabled

        val serviceTabIcon = when {
            isImportedPlants -> Icons.Default.Public
            isImportedRootstocks -> Icons.Default.Spa
            isSiteVisit -> Icons.Default.LocationOn
            isPruning -> Icons.Default.ContentCut
            else -> Icons.Outlined.LocalFlorist
        }
        val scaleSummaryText = when {
            isSiteVisit -> if (qtyNum > 0) "$qtyNum Visits" else "—"
            isPruning -> selectedPruningSubTab.ifBlank { "Pruning" }
            qtyNum > 0 -> "$qtyNum Plants"
            else -> "—"
        }
        val farmerComplete = farmerName.isNotBlank() && contactNumber.replace("[^0-9]".toRegex(), "").length >= 10
        val specsComplete = when {
            isMultiVariety -> varietyLines.any { it.variety.isNotBlank() || it.quantity > 0 }
            isImportedRootstocks -> rootstock.isNotBlank() || selectedRootstockSubTab.isNotBlank()
            isSiteVisit -> location.isNotBlank() || plantVariety.isNotBlank()
            isPruning -> selectedPruningSubTab.isNotBlank() || plantVariety.isNotBlank()
            else -> plantVariety.isNotBlank()
        }
        val pricingComplete = totalPayment > 0.0
        val paymentComplete = paymentStatus.isNotBlank()
        val datesComplete = bookingDate.isNotBlank()
        val notesComplete = notes.isNotBlank()
        val graftingComplete = scionVariety.isNotBlank() || graftType.isNotBlank()

        val completedRequiredCount = listOf(farmerComplete, specsComplete, pricingComplete, datesComplete).count { it }
        val totalRequiredCount = 4

        val repeatFarmers = remember(allRecords, gardenPlanningEntries) {
            extractRecentRepeatFarmers(allRecords, gardenPlanningEntries)
        }
        val frequentVillages = remember(allRecords, gardenPlanningEntries) {
            extractFrequentVillages(allRecords, gardenPlanningEntries)
        }
        val selectedPaymentMode = remember(notes) { extractPaymentModeFromNotes(notes) }
        val hasAnyInput = farmerName.isNotBlank() ||
            contactNumber.any { it.isDigit() } && contactNumber.filter { it.isDigit() }.removePrefix("91").isNotEmpty() ||
            farmerAddress.isNotBlank() ||
            plantVariety.isNotBlank() ||
            quantity.isNotBlank() ||
            landAreaAcres.isNotBlank() ||
            notes.isNotBlank() ||
            paymentProofUri.isNotBlank() ||
            varietyLines.isNotEmpty()

        var upiProofExpanded by remember(editingId) {
            mutableStateOf(isEditing || paymentProofUri.isNotBlank())
        }
        LaunchedEffect(paymentProofUri) {
            if (paymentProofUri.isNotBlank()) upiProofExpanded = true
        }
        var notesExpanded by remember(editingId) {
            mutableStateOf(isEditing || notes.isNotBlank())
        }
        LaunchedEffect(isEditing) {
            if (isEditing && notes.isNotBlank()) notesExpanded = true
        }
        var additionalDetailsExpanded by remember(editingId) {
            mutableStateOf(false)
        }
        LaunchedEffect(paymentProofUri) {
            if (paymentProofUri.isNotBlank()) additionalDetailsExpanded = true
        }


        val jumpSections = remember(
            isImportedRootstocks,
            farmerComplete,
            specsComplete,
            graftingComplete,
            pricingComplete,
            paymentComplete,
            datesComplete
        ) {
            buildList {
                add(StudioJumpSection("farmer", "01", "Farmer", farmerComplete, "section_farmer_details"))
                add(StudioJumpSection("specs", "02", "Specs", specsComplete, "section_crop_specification"))
                if (isImportedRootstocks) {
                    add(StudioJumpSection("grafting", "03", "Grafting", graftingComplete, "section_grafting_details"))
                    add(StudioJumpSection("pricing", "04", "Pricing", pricingComplete, "section_pricing_details"))
                    add(StudioJumpSection("payment", "05", "Payment", paymentComplete, "section_payment_status"))
                    add(StudioJumpSection("dates", "06", "Dates", datesComplete, "section_schedule_dates"))
                } else {
                    add(StudioJumpSection("pricing", "03", "Pricing", pricingComplete, "section_pricing_details"))
                    add(StudioJumpSection("payment", "04", "Payment", paymentComplete, "section_payment_status"))
                    add(StudioJumpSection("dates", "05", "Dates", datesComplete, "section_schedule_dates"))
                }
            }
        }
        val hasExistingLookup = matchingPreviousBookings.isNotEmpty()
        val scrollToSectionKey: (String) -> Unit = { targetKey ->
            val emittedKeys = buildList {
                add("serial_number_field")
                add("section_jump_stepper")
                add("section_farmer_details")
                if (hasExistingLookup) add("existing_bookings_lookup")
                add("section_crop_specification")
                if (isImportedRootstocks) add("section_grafting_details")
                add("section_pricing_details")
                add("section_payment_status")
                add("section_schedule_dates")
                add("section_upi_payment_proof")
                add("section_special_instructions_notes")
                add("action_buttons_section")
                add("bottom_spacer")
            }
            val idx = emittedKeys.indexOf(targetKey)
            if (idx >= 0) {
                coroutineScope.launch {
                    lazyListState.animateScrollToItem(idx)
                }
            }
        }
        val qtyChipOptions = remember(isSiteVisit) {
            if (isSiteVisit) listOf(1, 2, 3, 5) else listOf(50, 100, 200, 500, 1000)
        }

        val generateReceipt = {
            val isRootstockForm = selectedService.equals("Rootstocks", ignoreCase = true) || selectedService.contains("Rootstock", ignoreCase = true)
            val actualRootstockVal = if (rootstock.isNotBlank()) rootstock else if (isRootstockForm) selectedRootstockSubTab else ""
            val actualScionVal = if (scionVariety.isNotBlank()) scionVariety else plantVariety
            val actualDiamVal = if (rootDiameter.isNotBlank()) rootDiameter else "9 to 12 mm"

            val rData = ReceiptData(
                serialNumber = if (serialNumber.isBlank()) "N/A" else serialNumber,
                bookingDate = if (bookingDate.isBlank()) "N/A" else bookingDate,
                farmerName = if (farmerName.isBlank()) "N/A" else farmerName,
                contactNumber = if (contactNumber.isBlank()) "N/A" else contactNumber,
                address = if (farmerAddress.isBlank()) "N/A" else farmerAddress,
                orchardLocation = if (location.isBlank()) "N/A" else location,
                serviceCategory = if (isRootstockForm) "Imported Rootstocks" else selectedService,
                plantVariety = if (isRootstockForm) actualScionVal.ifBlank { "N/A" } else if (varietyLines.isNotEmpty()) "${varietyLines.size} Varieties" else if (plantVariety.isBlank()) selectedService else plantVariety,
                quantity = if (varietyLines.isNotEmpty()) "${varietyLines.sumOf { it.quantity }}" else (if (quantity.isBlank()) "0" else quantity),
                totalAmount = totalPayment,
                amountPaid = paidAmountNum,
                remainingBalance = remainingBalance,
                paymentStatus = paymentStatus,
                expectedDelivery = if (expectedDelivery.isBlank()) "TBD" else expectedDelivery,
                rootstock = actualRootstockVal,
                feathers = feathers.trim(),
                saplingAge = com.example.util.resolveCropSaplingAge(selectedService, healthStage),
                rootDiameter = actualDiamVal,
                scionVariety = actualScionVal,
                recordType = "croprecord",
                recordId = editingId ?: 0L,
                varietyLinesJson = if (varietyLines.isNotEmpty()) serializeVarietyLines(varietyLines.filter { it.variety.isNotBlank() || it.quantity > 0 }) else ""
            )
            val bmp = ReceiptGenerator.generateReceiptBitmap(rData, context)
            val uri = ReceiptGenerator.saveReceiptImageAndGetUri(context, bmp, serialNumber)
            generatedReceiptBitmap = bmp
            generatedReceiptUri = uri
            showReceiptDialog = true
        }

        val matteFieldSpec = remember(isDark, isAmoled, formAccent) {
            FieldGlassSpec(
                backdrop = null,
                hazeState = null,
                isDark = isDark,
                flat = true,
                accent = formAccent,
                isAmoled = isAmoled,
                matteStudio = true
            )
        }

        val sanitizeCurrencyInput: (String) -> String = { input ->
            val filtered = input.filter { it.isDigit() || it == '.' }
            val clean = if (filtered.count { it == '.' } <= 1) {
                filtered
            } else {
                val firstDotIndex = filtered.indexOf('.')
                val sb = StringBuilder()
                filtered.forEachIndexed { index, c ->
                    if (c.isDigit() || index == firstDotIndex) sb.append(c)
                }
                sb.toString()
            }
            val parts = clean.split('.')
            if (parts.size == 2 && parts[1].length > 2) {
                parts[0] + "." + parts[1].take(2)
            } else {
                clean
            }
        }

        val scrollGlass = LocalScrollGlassSource.current
        val useFormPageGlassBackdrop =
            LiquidGlassPreference.enabled && !MaterialLookPreference.enabled && isGlassSupported()
        val newEntryPageBackdrop = rememberLayerBackdrop()
        val floatingControlsBackdrop: Backdrop? = when {
            !useFormPageGlassBackdrop -> null
            scrollGlass != null -> scrollGlass.combined
            backdrop != null -> rememberCombinedBackdrop(backdrop, newEntryPageBackdrop)
            else -> newEntryPageBackdrop
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (useFormPageGlassBackdrop && scrollGlass == null) {
                            Modifier.layerBackdrop(newEntryPageBackdrop)
                        } else {
                            Modifier
                        }
                    )
            ) {
            CompositionLocalProvider(
                LocalMatteStudioForm provides true,
                LocalNewEntryGlassBackdrop provides null,
                LocalFieldGlassSpec provides matteFieldSpec
            ) {
            val isPruningForm = effectiveCategory.equals("Pruning", ignoreCase = true)
            val isRootstocksForm = effectiveCategory.equals("Rootstocks", ignoreCase = true)
            val subTabTransitionKey = when {
                isPruningForm -> "pruning:$selectedPruningSubTab"
                isRootstocksForm -> "rootstock:$selectedRootstockSubTab:${selectedGenevaOption.orEmpty()}"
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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scrollGlassSource()
            ) {
                AnimatedContent(
                    targetState = subTabTransitionKey,
                    transitionSpec = {
                        if (isSubTabReducedMotion) {
                            fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                        } else {
                            val forward = subTabRank(targetState) >= subTabRank(initialState)
                            val slideSpring = spring<IntOffset>(
                                dampingRatio = IosMotion.MorphSpring.dampingRatio,
                                stiffness = IosMotion.MorphSpring.stiffness
                            )
                            val fadeSpring = IosMotion.MorphSpring
                            (slideInHorizontally(animationSpec = slideSpring) { width ->
                                if (forward) width / 8 else -width / 8
                            } + fadeIn(animationSpec = fadeSpring) + scaleIn(
                                initialScale = 0.97f,
                                animationSpec = fadeSpring
                            )) togetherWith (slideOutHorizontally(animationSpec = slideSpring) { width ->
                                if (forward) -width / 8 else width / 8
                            } + fadeOut(animationSpec = fadeSpring))
                        }
                    },
                    label = "formSubTabContent"
                ) { targetKey ->
                    val exitingListState = remember(targetKey) {
                        val (initialIndex, initialOffset) = androidx.compose.runtime.snapshots.Snapshot.withoutReadObservation {
                            val offset = if (lazyListState.canScrollBackward) {
                                lazyListState.layoutInfo.visibleItemsInfo.firstOrNull()?.offset?.let { -it }?.coerceAtLeast(0) ?: 0
                            } else {
                                0
                            }
                            lazyListState.firstVisibleItemIndex to offset
                        }
                        androidx.compose.foundation.lazy.LazyListState(
                            firstVisibleItemIndex = initialIndex,
                            firstVisibleItemScrollOffset = initialOffset
                        )
                    }
                    val effectiveListState = if (targetKey == subTabTransitionKey) lazyListState else exitingListState
                    val innerShape = RoundedCornerShape(14.dp)
                    val innerBg = accordionInputBackgroundColor(isDark = isDark, isAmoled = isAmoled)
                    val innerBorder = accordionInnerBorderColor(isDark = isDark, isAmoled = isAmoled)

                    DisablePlatformOverscroll {
                    LazyColumn(
                        state = effectiveListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .iosElasticOverscroll()
                            .imePadding(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberScrollUnderHeaderTopPadding() + floatingControlsHeightDp + 10.dp,
                            bottom = 116.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

            // Slim Edit Mode Banner (shown only when editing an existing booking)
            if (isEditing) {
                item(key = "edit_mode_banner") {
                    InsetEditModeBanner(
                        serialNumber = serialNumber,
                        accentColor = formAccent,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onCancelEdit = {
                            viewModel.resetForm()
                            expandedFieldKey = null
                        }
                    )
                }
            }

            val orderRowTitle = when {
                isImportedRootstocks -> "Rootstock & Grafting"
                isPruning -> "Pruning Details"
                isSiteVisit -> "Site Visit Details"
                isImportedPlants -> "Order & Imported Varieties"
                else -> "Order & Varieties"
            }
            val farmerSummary = buildList {
                if (farmerName.isNotBlank()) add(farmerName.trim())
                val cleanPhone = contactNumber.trim()
                if (cleanPhone.any { it.isDigit() } && cleanPhone.filter { it.isDigit() }.removePrefix("91").isNotEmpty()) {
                    add(cleanPhone)
                }
                if (farmerAddress.isNotBlank()) add(farmerAddress.trim())
                if (serialNumber.isNotBlank()) add("#${serialNumber.trim()}")
            }.joinToString(" • ")

            val orderSummary = buildList {
                if (isMultiVarietyApplicable && varietyLines.isNotEmpty()) {
                    val totalMultiQty = varietyLines.sumOf { if (it.quantity > 0) it.quantity else it.totalPlants }
                    add("${varietyLines.size} ${if (varietyLines.size == 1) "Variety" else "Varieties"}")
                    if (totalMultiQty > 0) add("$totalMultiQty units")
                } else {
                    if (isSiteVisit) {
                        if (visitDate.isNotBlank()) add(visitDate.trim())
                        if (location.isNotBlank()) add(location.trim())
                    } else if (isPruning) {
                        if (location.isNotBlank()) add(location.trim())
                    } else {
                        if (plantVariety.isNotBlank() && !isImportedRootstocks) add(plantVariety.trim())
                        if (rootstock.isNotBlank()) add(rootstock.trim())
                        if (isImportedRootstocks && rootDiameter.isNotBlank()) add(rootDiameter.trim())
                    }
                    if (quantity.isNotBlank() && (quantity.toIntOrNull() ?: 0) > 0) {
                        add("${quantity.trim()} ${if (isSiteVisit) "visit(s)" else "units"}")
                    }
                }
                if (totalPayment > 0.0) {
                    add(AppFormatter.formatMoneyWhole(totalPayment))
                }
            }.joinToString(" • ")

            val paymentSummary = buildList {
                if (totalPayment > 0.0 || paidAmountNum > 0.0) {
                    add("Paid ${AppFormatter.formatMoneyWhole(paidAmountNum)}")
                    add("Due ${AppFormatter.formatMoneyWhole(remainingBalance)}")
                } else if (paymentStatus.isNotBlank() && !paymentStatus.equals("Pending", ignoreCase = true)) {
                    add(paymentStatus.trim())
                }
                if (selectedPaymentMode.isNotBlank()) add(selectedPaymentMode.trim())
            }.joinToString(" • ")

            val datesSummary = buildList {
                if (bookingDate.isNotBlank()) add("Booked: ${bookingDate.trim()}")
                if (expectedDelivery.isNotBlank()) add("Delivery: ${expectedDelivery.trim()}")
            }.joinToString(" • ")

            val cleanNotesText = notes.replace(Regex("""\[Payment Mode:\s*[^\]]+\]"""), "").trim()
            val detailsSummary = buildList {
                if (cleanNotesText.isNotBlank()) add(cleanNotesText)
                if (paymentProofUri.isNotBlank()) add("Proof attached")
                if (isSiteVisit && (soilHealthObservations.isNotBlank() || plantHealthObservations.isNotBlank())) {
                    add("Observations added")
                }
            }.joinToString(" • ")
            val detailsFilled = detailsSummary.isNotBlank()

            val orderSectionHeading = when {
                isImportedRootstocks -> "Rootstock & Grafting"
                isPruning -> "Pruning Details"
                isSiteVisit -> "Site Visit Details"
                isImportedPlants -> "Order & Imported Varieties"
                else -> "Order & Varieties"
            }

            // ── BOOKING ──────────────────────────────────────────────────────────
            item(key = "heading_booking") {
                NewEntrySectionHeading(title = "Booking", isDark = isDark, isAmoled = isAmoled)
            }
            item(key = "section_booking") {
                NewEntryGlassSectionBox(
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    GroupedFieldAccordionRow(
                        title = "Serial Number",
                        summary = serialNumber.trim(),
                        placeholder = "",
                        icon = Icons.Default.Tag,
                        iconBgColor = NewEntryFieldAccordionColors.Serial,
                        isExpanded = expandedFieldKey == "serial",
                        isFilled = serialNumber.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("serial") },
                        testTag = "field_accordion_serial"
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetSerialRow(
                            serialNumber = serialNumber,
                            onSerialNumberChange = { viewModel.updateSerialNumber(it) },
                            isSerialLocked = isSerialLocked,
                            onSaveSerial = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                val currentSerial = serialNumber
                                if (currentSerial.isNotBlank()) {
                                    coroutineScope.launch {
                                        val key = stringPreferencesKey("saved_serial_number_$serviceType")
                                        context.dataStore.edit { preferences ->
                                            preferences[key] = currentSerial
                                        }
                                    }
                                }
                                viewModel.lockSerialNumber()
                            },
                            onNewSerial = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                viewModel.generateNewSerialNumber()
                            },
                            accentColor = NewEntryFieldAccordionColors.Serial,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            placeholderText = "e.g. LP-1001",
                            inputTestTag = "serial_number_input"
                        )
                    }
                    }
                }
            }

            // ── FARMER DETAILS ───────────────────────────────────────────────────
            item(key = "heading_farmer") {
                NewEntrySectionHeading(title = "Farmer Details", isDark = isDark, isAmoled = isAmoled)
            }
            item(key = "section_farmer") {
                NewEntryGlassSectionBox(
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    GroupedFieldAccordionRow(
                        title = "Farmer Name",
                        summary = farmerName.trim(),
                        placeholder = "",
                        icon = Icons.Default.Person,
                        iconBgColor = NewEntryFieldAccordionColors.FarmerName,
                        isExpanded = expandedFieldKey == "farmer_name",
                        isFilled = farmerName.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("farmer_name") },
                        testTag = "field_accordion_farmer_name"
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetTextInputRow(
                            label = "Farmer Name *",
                            value = farmerName,
                            onValueChange = { viewModel.farmerName.value = capitalizeWordsNaturally(it) },
                            placeholder = "e.g. Mohammad Abdullah",
                            icon = Icons.Default.Person,
                            accentColor = NewEntryFieldAccordionColors.FarmerName,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = AppDefaultWordKeyboardOptions,
                            inputTestTag = "farmer_name_input"
                        )
                    }
                    if (matchingPreviousBookings.isNotEmpty()) {
                        ExistingBookingsLookupSection(
                            matchingBookings = matchingPreviousBookings,
                            isDark = isDark
                        )
                    }
                }
                GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                val phoneDigits = contactNumber.filter { it.isDigit() }.removePrefix("91")
                GroupedFieldAccordionRow(
                    title = "Phone Number",
                    summary = if (phoneDigits.isNotEmpty()) contactNumber.trim() else "",
                    placeholder = "",
                    icon = Icons.Default.Phone,
                    iconBgColor = NewEntryFieldAccordionColors.Phone,
                    isExpanded = expandedFieldKey == "phone",
                    isFilled = phoneDigits.length >= 10,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("phone") },
                    testTag = "field_accordion_phone"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetTextInputRow(
                            label = "Phone Number *",
                            value = contactTextFieldValue,
                            onValueChange = { newValue ->
                                val rawText = newValue.text
                                var cleanDigits = if (rawText.startsWith(prefix)) {
                                    rawText.substring(prefix.length).filter { it.isDigit() }
                                } else {
                                    rawText.removePrefix("+91").removePrefix("+").filter { it.isDigit() }
                                }
                                if (cleanDigits.length > 10) cleanDigits = cleanDigits.take(10)
                                val formattedText = prefix + cleanDigits
                                val targetSelStart = maxOf(prefix.length, minOf(newValue.selection.start, formattedText.length))
                                val targetSelEnd = maxOf(prefix.length, minOf(newValue.selection.end, formattedText.length))
                                val updatedValue = TextFieldValue(
                                    text = formattedText,
                                    selection = TextRange(targetSelStart, targetSelEnd)
                                )
                                contactTextFieldValue = updatedValue
                                viewModel.contactNumber.value = formattedText
                            },
                            placeholder = "+91 9876543210",
                            icon = Icons.Default.Phone,
                            accentColor = NewEntryFieldAccordionColors.Phone,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            tabularNumerals = true,
                            inputTestTag = "contact_number_input",
                            onFocusChangedExtra = { isFocused ->
                                if (isFocused) {
                                    if (contactNumber.isEmpty() || !contactNumber.startsWith(prefix)) {
                                        val initialText = prefix
                                        viewModel.contactNumber.value = initialText
                                        contactTextFieldValue = TextFieldValue(
                                            text = initialText,
                                            selection = TextRange(initialText.length)
                                        )
                                    } else {
                                        val selStart = maxOf(prefix.length, contactTextFieldValue.selection.start)
                                        val selEnd = maxOf(prefix.length, contactTextFieldValue.selection.end)
                                        contactTextFieldValue = contactTextFieldValue.copy(
                                            selection = TextRange(selStart, selEnd)
                                        )
                                    }
                                }
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            showSavedFarmersSheet = true
                                        },
                                        modifier = Modifier.testTag("saved_farmers_picker_button")
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.People,
                                            contentDescription = "Saved Farmers",
                                            tint = NewEntryFieldAccordionColors.Phone,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                                                launchContactPicker()
                                            } else {
                                                contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                            }
                                        },
                                        modifier = Modifier.testTag("contacts_picker_button")
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.ContactPhone,
                                            contentDescription = "Pick from Contacts",
                                            tint = NewEntryFieldAccordionColors.Phone,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        )
                        inlinePhoneMatch?.let { match ->
                            InlinePhoneMatchPill(
                                match = match,
                                accentColor = NewEntryFieldAccordionColors.Phone,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onAutoFill = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    if (farmerName.isBlank() && match.name.isNotBlank()) {
                                        viewModel.farmerName.value = match.name
                                    }
                                    if (farmerAddress.isBlank() && match.village.isNotBlank()) {
                                        viewModel.farmerAddress.value = match.village
                                    }
                                }
                            )
                        }
                    }
                }
                GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                GroupedFieldAccordionRow(
                    title = "Village / Address",
                    summary = farmerAddress.trim(),
                    placeholder = "",
                    icon = Icons.Default.LocationOn,
                    iconBgColor = NewEntryFieldAccordionColors.Address,
                    isExpanded = expandedFieldKey == "address",
                    isFilled = farmerAddress.isNotBlank(),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("address") },
                    testTag = "field_accordion_address"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetTextInputRow(
                            label = "Village / Address *",
                            value = farmerAddress,
                            onValueChange = { viewModel.farmerAddress.value = capitalizeWordsNaturally(it) },
                            placeholder = "e.g. Ramnagri, Shopian",
                            icon = Icons.Default.LocationOn,
                            accentColor = NewEntryFieldAccordionColors.Address,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = AppDefaultWordKeyboardOptions,
                            inputTestTag = "farmer_address_input"
                        )
                    }
                    }
                }
            }

            // ── ORDER / TAB-SPECIFIC DETAILS ─────────────────────────────────────
            item(key = "heading_order") {
                NewEntrySectionHeading(title = orderSectionHeading, isDark = isDark, isAmoled = isAmoled)
            }

            item(key = "section_order") {
                NewEntryGlassSectionBox(
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    var hasOrderRow = false
                    if (isMultiVarietyApplicable && varietyLines.isNotEmpty()) {
                        hasOrderRow = true
                        val totalMultiQty = varietyLines.sumOf { if (it.quantity > 0) it.quantity else it.totalPlants }
                        val multiSummary = buildList {
                            add("${varietyLines.size} ${if (varietyLines.size == 1) "Variety" else "Varieties"}")
                            if (totalMultiQty > 0) add("$totalMultiQty units")
                            if (totalPayment > 0.0) add(AppFormatter.formatMoneyWhole(totalPayment))
                        }.joinToString(" • ")
                        GroupedFieldAccordionRow(
                            title = "Varieties (${varietyLines.size})",
                            summary = multiSummary,
                            placeholder = "",
                            icon = Icons.Default.Eco,
                            iconBgColor = NewEntryFieldAccordionColors.Variety,
                            isExpanded = expandedFieldKey == "variety",
                            isFilled = varietyLines.any { it.variety.isNotBlank() && (it.quantity > 0 || it.totalPlants > 0) },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("variety") },
                            testTag = "field_accordion_varieties"
                        ) {
                        val orderAccent = NewEntryFieldAccordionColors.Variety
                        val varietyCardAccent = MaterialTheme.colorScheme.primary
                        val isDarkOrAmoled = isDark || isAmoled
                        val errorTint = if (isDarkOrAmoled) InsetDueDark else InsetDueLight
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${varietyLines.size} ${if (varietyLines.size == 1) "Variety" else "Varieties"}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = varietyCardAccent
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(errorTint.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.09f))
                                        .border(
                                            0.75.dp,
                                            errorTint.copy(alpha = if (isDarkOrAmoled) 0.30f else 0.20f),
                                            CircleShape
                                        )
                                        .clickable {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            viewModel.clearVarietyLines()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Switch to Single",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = errorTint
                                    )
                                }
                            }

                            varietyLines.forEachIndexed { index, line ->
                                val lineQty = if (line.quantity > 0) line.quantity else line.totalPlants
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    VarietyLineHeaderBar(
                                        index = index,
                                        subtotal = lineQty * line.unitPrice,
                                        accentColor = varietyCardAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        showRemove = varietyLines.size > 1,
                                        onRemove = { viewModel.removeVarietyLine(index) }
                                    )
                                    InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)

                                    InsetTextInputRow(
                                        label = if (isImportedRootstocks) "Rootstock *" else "Variety Name *",
                                        value = line.variety,
                                        onValueChange = { newName ->
                                            viewModel.updateVarietyLine(index, line.copy(variety = capitalizeWordsNaturally(newName)))
                                        },
                                        placeholder = if (isImportedRootstocks) "e.g. M9, MM106" else "e.g. Gala Apple",
                                        icon = if (isImportedRootstocks) Icons.Default.Spa else Icons.Outlined.LocalFlorist,
                                        accentColor = orderAccent,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        inputTestTag = "variety_line_name_${index}"
                                    )

                                    if (!isImportedRootstocks) {
                                        InsetRowDivider(isDark = isDark, isAmoled = isAmoled)
                                        InsetTextInputRow(
                                            label = "Rootstock",
                                            value = line.rootstock,
                                            onValueChange = { newRoot ->
                                                viewModel.updateVarietyLine(index, line.copy(rootstock = capitalizeWordsNaturally(newRoot)))
                                            },
                                            placeholder = "e.g. M9, MM106",
                                            icon = Icons.Default.Spa,
                                            accentColor = NewEntryFieldAccordionColors.Rootstock,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            keyboardOptions = AppDefaultWordKeyboardOptions,
                                            inputTestTag = "variety_line_rootstock_${index}"
                                        )
                                        InsetRowDivider(isDark = isDark, isAmoled = isAmoled)
                                        VarietySaplingAgeSelectorRow(
                                            value = line.saplingAge,
                                            presets = saplingAgeOptions,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            testTag = "variety_line_sapling_age_${index}",
                                            onValueSelected = { selectedAge ->
                                                viewModel.updateVarietyLine(index, line.copy(saplingAge = selectedAge))
                                            }
                                        )
                                        InsetRowDivider(isDark = isDark, isAmoled = isAmoled)
                                        InsetTextInputRow(
                                            label = "Feathers",
                                            value = line.feathers,
                                            onValueChange = { newF ->
                                                viewModel.updateVarietyLine(index, line.copy(feathers = newF))
                                            },
                                            placeholder = "e.g. 3, 3F, 5A",
                                            icon = Icons.Default.Nature,
                                            accentColor = NewEntryFieldAccordionColors.Feathers,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Text,
                                                capitalization = KeyboardCapitalization.Characters
                                            ),
                                            inputTestTag = "variety_line_feathers_${index}"
                                        )
                                    }

                                    val lineQtyText = if (line.quantity == 0) "" else line.quantity.toString()
                                    val linePriceText = if (line.unitPrice == 0.0) "" else (if (line.unitPrice % 1.0 == 0.0) line.unitPrice.toInt().toString() else line.unitPrice.toString())
                                    InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CompactInsetNumericCell(
                                            label = "QUANTITY *",
                                            value = lineQtyText,
                                            onValueChange = { newQ ->
                                                val q = newQ.filter { it.isDigit() }.toIntOrNull() ?: 0
                                                viewModel.updateVarietyLine(
                                                    index,
                                                    line.copy(
                                                        quantity = q,
                                                        totalPlants = q,
                                                        totalPlantsStr = if (q > 0) q.toString() else ""
                                                    )
                                                )
                                            },
                                            placeholder = "0",
                                            accentColor = NewEntryFieldAccordionColors.Quantity,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            inputTestTag = "variety_line_qty_${index}",
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(1.dp)
                                                .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
                                        )
                                        CompactInsetNumericCell(
                                            label = "RATE / UNIT *",
                                            value = linePriceText,
                                            onValueChange = { newP ->
                                                val p = newP.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
                                                viewModel.updateVarietyLine(
                                                    index,
                                                    line.copy(
                                                        unitPrice = p,
                                                        unitPriceStr = if (p > 0.0) p.toString() else ""
                                                    )
                                                )
                                            },
                                            placeholder = "0",
                                            unitPrefix = "₹",
                                            accentColor = NewEntryFieldAccordionColors.Rate,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            inputTestTag = "variety_line_price_${index}",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(varietyCardAccent.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f))
                                    .border(
                                        0.75.dp,
                                        varietyCardAccent.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.18f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${varietyLines.size} ${if (varietyLines.size == 1) "variety" else "varieties"} • $totalMultiQty units",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = insetPrimaryTextColor(isDark),
                                    style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                                )
                                Text(
                                    text = AppFormatter.formatMoneyWhole(totalPayment),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = varietyCardAccent,
                                    style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(innerShape)
                                    .background(varietyCardAccent.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f), innerShape)
                                    .border(
                                        1.dp,
                                        varietyCardAccent.copy(alpha = if (isDarkOrAmoled) 0.32f else 0.22f),
                                        innerShape
                                    )
                                    .clickable {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        val lastAge = varietyLines.lastOrNull()?.saplingAge?.trim()
                                            ?.takeIf { it.isNotBlank() }
                                            ?: com.example.util.resolveCropSaplingAge(serviceType, healthStage)
                                        viewModel.addVarietyLine(
                                            VarietyLine(
                                                variety = "",
                                                rootstock = "",
                                                feathers = "",
                                                saplingAge = if (isImportedRootstocks) "" else lastAge,
                                                quantity = 0,
                                                unitPrice = 0.0
                                            )
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("add_another_variety_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = varietyCardAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Another Variety",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = varietyCardAccent
                                )
                            }
                        }
                    }
                if (isImportedRootstocks) {
                    if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                    hasOrderRow = true
                    val isGraftChargeError = perUnitGraftingCharge.isNotBlank() && (perUnitGraftingCharge.toDoubleOrNull() ?: -1.0) < 0.0
                    GroupedFieldAccordionRow(
                        title = "Graft Charge / Unit",
                        summary = if (perUnitGraftingCharge.isNotBlank()) "₹${perUnitGraftingCharge.trim()}" else "",
                        placeholder = "",
                        icon = Icons.Default.ContentCut,
                        iconBgColor = NewEntryFieldAccordionColors.GraftCharge,
                        isExpanded = expandedFieldKey == "graft_charge",
                        isFilled = perUnitGraftingCharge.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("graft_charge") },
                        testTag = "field_accordion_graft_charge"
                    ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetNumericValueRow(
                                    label = "Graft Charge / Unit",
                                    value = perUnitGraftingCharge,
                                    onValueChange = {
                                        viewModel.perUnitGraftingCharge.value = sanitizeCurrencyInput(it)
                                        viewModel.updateQuantityOrPrice()
                                    },
                                    unitPrefix = "₹",
                                    placeholder = "0",
                                    icon = Icons.Default.ContentCut,
                                    accentColor = NewEntryFieldAccordionColors.GraftCharge,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    isError = isGraftChargeError,
                                    supportingError = if (isGraftChargeError) "Must be ≥ 0" else null,
                                    inputTestTag = "grafting_charges_input"
                                )
                            }
                        }
                }
            } else {
                if (isSiteVisit) {
                    hasOrderRow = true
                    GroupedFieldAccordionRow(
                        title = "Visit Date",
                        summary = visitDate.trim(),
                        placeholder = "",
                        icon = Icons.Default.CalendarToday,
                        iconBgColor = NewEntryFieldAccordionColors.VisitDate,
                        isExpanded = expandedFieldKey == "visit_date",
                        isFilled = visitDate.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("visit_date") },
                        testTag = "field_accordion_visit_date"
                    ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetTextInputRow(
                                    label = "Visit Date *",
                                    value = visitDateTFV,
                                    onValueChange = { newVal ->
                                        val formatted = formatAutoSlashDate(visitDateTFV.text, newVal.text)
                                        val newPos = if (formatted.length > visitDateTFV.text.length && formatted.endsWith("/")) {
                                            formatted.length
                                        } else if (newVal.selection.end <= formatted.length) {
                                            newVal.selection.end
                                        } else {
                                            formatted.length
                                        }
                                        visitDateTFV = TextFieldValue(text = formatted, selection = TextRange(newPos))
                                        viewModel.visitDate.value = formatted
                                    },
                                    placeholder = "DD/MM/YYYY",
                                    icon = Icons.Default.CalendarToday,
                                    accentColor = NewEntryFieldAccordionColors.VisitDate,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    tabularNumerals = true,
                                    inputTestTag = "visit_date_input",
                                    trailingContent = {
                                        IconButton(
                                            onClick = {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                showDatePicker(visitDate) {
                                                    viewModel.visitDate.value = it
                                                    visitDateTFV = TextFieldValue(text = it, selection = TextRange(it.length))
                                                }
                                            },
                                            modifier = Modifier.testTag("visit_date_picker_button")
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = "Select Visit Date",
                                                tint = NewEntryFieldAccordionColors.VisitDate,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                    hasOrderRow = true
                    GroupedFieldAccordionRow(
                        title = "Orchard / Site Location",
                        summary = location.trim(),
                        placeholder = "",
                        icon = Icons.Default.Place,
                        iconBgColor = NewEntryFieldAccordionColors.SiteLocation,
                        isExpanded = expandedFieldKey == "site_location",
                        isFilled = location.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("site_location") },
                        testTag = "field_accordion_site_location"
                    ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetTextInputRow(
                                    label = "Orchard / Site Location *",
                                    value = location,
                                    onValueChange = { input ->
                                        viewModel.location.value = if (MapHelper.isGoogleMapsUrl(input) ||
                                            input.startsWith("http://", ignoreCase = true) ||
                                            input.startsWith("https://", ignoreCase = true) ||
                                            input.startsWith("maps.", ignoreCase = true) ||
                                            input.startsWith("www.google.", ignoreCase = true) ||
                                            input.startsWith("goo.gl/", ignoreCase = true)) {
                                            input
                                        } else {
                                            capitalizeWordsNaturally(input)
                                        }
                                    },
                                    placeholder = "e.g. Block A or Maps link",
                                    icon = Icons.Default.Place,
                                    accentColor = NewEntryFieldAccordionColors.SiteLocation,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.None,
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Next
                                    ),
                                    inputTestTag = "orchard_site_location_input",
                                    trailingContent = if (MapHelper.isGoogleMapsUrl(location)) {
                                        {
                                            IconButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    MapHelper.openGoogleMaps(context, location)
                                                }
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.OpenInNew,
                                                    contentDescription = "Open in Google Maps",
                                                    tint = NewEntryFieldAccordionColors.SiteLocation
                                                )
                                            }
                                        }
                                    } else null
                                )
                            }
                        }
                } else if (isPruning) {
                    hasOrderRow = true
                    GroupedFieldAccordionRow(
                        title = "Orchard Location",
                        summary = location.trim(),
                        placeholder = "",
                        icon = Icons.Default.Place,
                        iconBgColor = NewEntryFieldAccordionColors.SiteLocation,
                        isExpanded = expandedFieldKey == "site_location",
                        isFilled = location.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("site_location") },
                        testTag = "field_accordion_orchard_location"
                    ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetTextInputRow(
                                    label = "Orchard Location *",
                                    value = location,
                                    onValueChange = { input ->
                                        viewModel.location.value = if (MapHelper.isGoogleMapsUrl(input) ||
                                            input.startsWith("http://", ignoreCase = true) ||
                                            input.startsWith("https://", ignoreCase = true) ||
                                            input.startsWith("maps.", ignoreCase = true) ||
                                            input.startsWith("www.google.", ignoreCase = true) ||
                                            input.startsWith("goo.gl/", ignoreCase = true)) {
                                            input
                                        } else {
                                            capitalizeWordsNaturally(input)
                                        }
                                    },
                                    placeholder = "e.g. Block A or Maps link",
                                    icon = Icons.Default.Place,
                                    accentColor = NewEntryFieldAccordionColors.SiteLocation,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.None,
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Next
                                    ),
                                    inputTestTag = "orchard_location_input",
                                    trailingContent = if (MapHelper.isGoogleMapsUrl(location)) {
                                        {
                                            IconButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    MapHelper.openGoogleMaps(context, location)
                                                }
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.OpenInNew,
                                                    contentDescription = "Open in Google Maps",
                                                    tint = NewEntryFieldAccordionColors.SiteLocation
                                                )
                                            }
                                        }
                                    } else null
                                )
                            }
                        }
                } else {
                    if (!isImportedRootstocks) {
                        hasOrderRow = true
                        GroupedFieldAccordionRow(
                            title = "Plant Variety",
                            summary = plantVariety.trim(),
                            placeholder = "",
                            icon = Icons.Default.Eco,
                            iconBgColor = NewEntryFieldAccordionColors.Variety,
                            isExpanded = expandedFieldKey == "variety",
                            isFilled = plantVariety.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("variety") },
                            testTag = "field_accordion_variety"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    val safeInventoryItem = matchedInventoryItem
                                    if (isStockApplicable && safeInventoryItem != null) {
                                        val stockBg = if (isInsufficientStock) {
                                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                        } else {
                                            NewEntryFieldAccordionColors.Variety.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f)
                                        }
                                        val stockFg = if (isInsufficientStock) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            if (isDark) Color(0xFFE2E8F0) else NewEntryFieldAccordionColors.Variety
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(stockBg)
                                                .padding(horizontal = 14.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Inventory,
                                                    contentDescription = null,
                                                    tint = stockFg,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "Stock: ${safeInventoryItem.currentQuantity} avail (Init ${safeInventoryItem.initialQuantity})",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = stockFg,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (safeInventoryItem.sku.isNotBlank()) {
                                                Text(
                                                    text = "SKU ${safeInventoryItem.sku}",
                                                    fontSize = 11.sp,
                                                    color = insetSecondaryTextColor(isDark)
                                                )
                                            }
                                        }
                                        InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 0.dp)
                                    }
                                    InsetTextInputRow(
                                        label = "Plant Variety *",
                                        value = plantVariety,
                                        onValueChange = { viewModel.plantVariety.value = capitalizeWordsNaturally(it) },
                                        placeholder = "e.g. Gala Apple, Cherry",
                                        icon = Icons.Outlined.LocalFlorist,
                                        accentColor = NewEntryFieldAccordionColors.Variety,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        inputTestTag = "plant_variety_input"
                                    )
                                    if (isMultiVarietyApplicable) {
                                        InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clickable {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    viewModel.enableMultiVarietyForCurrentTab()
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                                .testTag("add_multiple_varieties_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Layers,
                                                contentDescription = null,
                                                tint = NewEntryFieldAccordionColors.Variety,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Add Multiple Varieties",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NewEntryFieldAccordionColors.Variety
                                            )
                                        }
                                    }
                                }
                            }
                    }

                    if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                    hasOrderRow = true
                    GroupedFieldAccordionRow(
                        title = "Rootstock",
                        summary = rootstock.trim(),
                        placeholder = "",
                        icon = Icons.Default.Spa,
                        iconBgColor = NewEntryFieldAccordionColors.Rootstock,
                        isExpanded = expandedFieldKey == "rootstock",
                        isFilled = rootstock.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("rootstock") },
                        testTag = "field_accordion_rootstock"
                    ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetTextInputRow(
                                    label = "Rootstock *",
                                    value = rootstock,
                                    onValueChange = {
                                        viewModel.rootstock.value = if (isImportedPlants || isImportedRootstocks) it else capitalizeWordsNaturally(it)
                                    },
                                    placeholder = if (isImportedRootstocks) "e.g. M9, MM106, Seedling" else "e.g. M9, MM106",
                                    icon = Icons.Default.Spa,
                                    accentColor = NewEntryFieldAccordionColors.Rootstock,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = if (isImportedPlants || isImportedRootstocks) KeyboardOptions(capitalization = KeyboardCapitalization.Words) else AppDefaultWordKeyboardOptions,
                                    inputTestTag = "rootstock_input"
                                )
                                if (isImportedRootstocks && isMultiVarietyApplicable) {
                                    InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable {
                                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                viewModel.enableMultiVarietyForCurrentTab()
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("add_multiple_varieties_button"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Layers,
                                            contentDescription = null,
                                            tint = NewEntryFieldAccordionColors.Rootstock,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Add Multiple Varieties",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = NewEntryFieldAccordionColors.Rootstock
                                        )
                                    }
                                }
                            }
                        }

                    if (!isImportedRootstocks) {
                        if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        hasOrderRow = true
                        GroupedFieldAccordionRow(
                            title = "Feathers",
                            summary = feathers.trim(),
                            placeholder = "",
                            icon = Icons.Default.Nature,
                            iconBgColor = NewEntryFieldAccordionColors.Feathers,
                            isExpanded = expandedFieldKey == "feathers",
                            isFilled = feathers.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("feathers") },
                            testTag = "field_accordion_feathers"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetTextInputRow(
                                        label = "Feathers",
                                        value = feathers,
                                        onValueChange = { viewModel.feathers.value = it },
                                        placeholder = "e.g. 3, 3F, 5A, 2-3",
                                        icon = Icons.Default.Nature,
                                        accentColor = NewEntryFieldAccordionColors.Feathers,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            capitalization = KeyboardCapitalization.Characters
                                        ),
                                        inputTestTag = "feathers_input"
                                    )
                                }
                            }
                    }

                    if (isImportedPlants || isImportedRootstocks) {
                        if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        hasOrderRow = true
                        GroupedFieldAccordionRow(
                            title = "Country / Source",
                            summary = importCountry.trim(),
                            placeholder = "",
                            icon = Icons.Default.Public,
                            iconBgColor = NewEntryFieldAccordionColors.Country,
                            isExpanded = expandedFieldKey == "country",
                            isFilled = importCountry.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("country") },
                            testTag = "field_accordion_country"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetTextInputRow(
                                        label = "Country / Source *",
                                        value = importCountry,
                                        onValueChange = { viewModel.importCountry.value = it },
                                        placeholder = "e.g. Italy, Netherlands",
                                        icon = Icons.Default.Public,
                                        accentColor = NewEntryFieldAccordionColors.Country,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        inputTestTag = "import_country_input"
                                    )
                                }
                            }
                    }

                    if (isImportedRootstocks) {
                        if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        hasOrderRow = true
                        GroupedFieldAccordionRow(
                            title = "Rootstock & Diameter",
                            summary = rootDiameter.trim(),
                            placeholder = "",
                            icon = Icons.Default.Straighten,
                            iconBgColor = NewEntryFieldAccordionColors.Diameter,
                            isExpanded = expandedFieldKey == "root_diameter",
                            isFilled = rootDiameter.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("root_diameter") },
                            testTag = "field_accordion_root_diameter"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetTextInputRow(
                                        label = "Root Dia (mm) *",
                                        value = rootDiameter,
                                        onValueChange = { viewModel.rootDiameter.value = it },
                                        placeholder = "e.g. 9-12 mm",
                                        icon = Icons.Default.Straighten,
                                        accentColor = NewEntryFieldAccordionColors.Diameter,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        inputTestTag = "root_diameter_input"
                                    )
                                }
                            }
                        if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        hasOrderRow = true
                        GroupedFieldAccordionRow(
                            title = "Scion Variety",
                            summary = scionVariety.trim(),
                            placeholder = "",
                            icon = Icons.Default.Nature,
                            iconBgColor = NewEntryFieldAccordionColors.Scion,
                            isExpanded = expandedFieldKey == "scion",
                            isFilled = scionVariety.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("scion") },
                            testTag = "field_accordion_scion"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetTextInputRow(
                                        label = "Scion Variety",
                                        value = scionVariety,
                                        onValueChange = { viewModel.scionVariety.value = capitalizeWordsNaturally(it) },
                                        placeholder = "e.g. Honeycrisp, Gala",
                                        icon = Icons.Default.Nature,
                                        accentColor = NewEntryFieldAccordionColors.Scion,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        inputTestTag = "scion_variety_input"
                                    )
                                }
                            }
                        if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        hasOrderRow = true
                        GroupedFieldAccordionRow(
                            title = "Graft Type",
                            summary = graftType.trim(),
                            placeholder = "",
                            icon = Icons.Default.ContentCut,
                            iconBgColor = NewEntryFieldAccordionColors.GraftType,
                            isExpanded = expandedFieldKey == "graft_type",
                            isFilled = graftType.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("graft_type") },
                            testTag = "field_accordion_graft_type"
                        ) {
                                var graftTypeMenuExpanded by remember { mutableStateOf(false) }
                                var graftTypeAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                                val graftTypeRecoil = rememberMorphTriggerRecoilController()
                                val graftTypeOptions = listOf("Bench Grafting", "Tongue Grafting", "T-Budding", "Chip Budding", "Cleft Grafting", "Whip & Tongue", "Bark Grafting")
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { graftTypeAnchorBounds = it.boundsInWindow() }
                                    ) {
                                        InsetTextInputRow(
                                            label = "Graft Type",
                                            value = graftType,
                                            onValueChange = { viewModel.graftType.value = capitalizeWordsNaturally(it) },
                                            placeholder = "e.g. Bench Grafting",
                                            icon = Icons.Default.ContentCut,
                                            accentColor = NewEntryFieldAccordionColors.GraftType,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            keyboardOptions = AppDefaultWordKeyboardOptions,
                                            inputTestTag = "graft_type_input",
                                            trailingContent = {
                                                IconButton(
                                                    onClick = {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        graftTypeMenuExpanded = true
                                                    },
                                                    modifier = Modifier.morphMenuTriggerRecoil(controller = graftTypeRecoil)
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.ArrowDropDown,
                                                        contentDescription = "Select Graft Type",
                                                        tint = insetSecondaryTextColor(isDark)
                                                    )
                                                }
                                            }
                                        )
                                        MorphPopupMenu(
                                            expanded = graftTypeMenuExpanded,
                                            anchorBounds = graftTypeAnchorBounds,
                                            onDismissRequest = { graftTypeMenuExpanded = false },
                                            triggerRecoil = graftTypeRecoil
                                        ) {
                                            graftTypeOptions.forEach { typeOption ->
                                                DropdownMenuItem(
                                                    text = { Text(typeOption) },
                                                    onClick = {
                                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                        viewModel.graftType.value = typeOption
                                                        graftTypeMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                    }
                }

                // Individual Quantity Accordion
                if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                hasOrderRow = true
                run {
                    val qtyLabel = when {
                        isSiteVisit -> "No. of Visits"
                        isImportedRootstocks -> "Quantity (Roots)"
                        else -> "Quantity"
                    }
                    val qtySummary = if (quantity.isNotBlank() && (quantity.toIntOrNull() ?: 0) > 0) {
                        "${quantity.trim()} ${if (isSiteVisit) "visit(s)" else "units"}"
                    } else ""
                    val qtyChips = remember(isSiteVisit, quantity) {
                        if (isSiteVisit) {
                            listOf(1, 2, 3, 5).map { v ->
                                v.toString() to {
                                    viewModel.quantity.value = v.toString()
                                    viewModel.updateQuantityOrPrice()
                                }
                            }
                        } else {
                            listOf(50, 100, 500).map { delta ->
                                "+$delta" to {
                                    val current = quantity.filter { it.isDigit() }.toIntOrNull() ?: 0
                                    viewModel.quantity.value = (current + delta).toString()
                                    viewModel.updateQuantityOrPrice()
                                }
                            }
                        }
                    }
                    GroupedFieldAccordionRow(
                        title = qtyLabel,
                        summary = qtySummary,
                        placeholder = "",
                        icon = Icons.Default.Inventory2,
                        iconBgColor = NewEntryFieldAccordionColors.Quantity,
                        isExpanded = expandedFieldKey == "quantity",
                        isFilled = (quantity.toIntOrNull() ?: 0) > 0,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("quantity") },
                        testTag = "field_accordion_quantity"
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(innerShape)
                                .background(innerBg, innerShape)
                                .border(1.5.dp, innerBorder, innerShape)
                        ) {
                            InsetNumericValueRow(
                                label = "$qtyLabel *",
                                value = quantity,
                                onValueChange = {
                                    viewModel.quantity.value = it
                                    viewModel.updateQuantityOrPrice()
                                },
                                placeholder = "0",
                                icon = Icons.Default.FormatListNumbered,
                                accentColor = NewEntryFieldAccordionColors.Quantity,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = isInsufficientStock,
                                supportingError = if (isInsufficientStock) {
                                    "Only $effectiveAvailableStock units in stock."
                                } else null,
                                inputTestTag = "quantity_input",
                                quickChips = qtyChips,
                                selectedChipLabel = if (isSiteVisit) quantity.trim() else null,
                                chipHaptic = Haptic.Select
                            )
                        }
                    }
                }

                // Individual Rate per Unit Accordion
                if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                hasOrderRow = true
                run {
                    val rateLabel = if (isSiteVisit) "Visit Fee" else "Rate per Unit"
                    val isUnitPriceError = isImportedRootstocks && landAreaAcres.isNotBlank() && (landAreaAcres.toDoubleOrNull() ?: 0.0) <= 0.0
                    GroupedFieldAccordionRow(
                        title = rateLabel,
                        summary = if (landAreaAcres.isNotBlank()) "₹${landAreaAcres.trim()}" else "",
                        placeholder = "",
                        icon = Icons.Default.CurrencyRupee,
                        iconBgColor = NewEntryFieldAccordionColors.Rate,
                        isExpanded = expandedFieldKey == "rate",
                        isFilled = (landAreaAcres.toDoubleOrNull() ?: 0.0) > 0.0,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("rate") },
                        testTag = "field_accordion_rate"
                    ) {
                        val rateVarietyKey = if (isImportedRootstocks) scionVariety.ifBlank { plantVariety } else plantVariety
                        val rememberedRate = remember(effectiveCategory, rateVarietyKey, landAreaAcres) {
                            val saved = com.example.data.VarietyRateMemory.getLastRate(context, effectiveCategory, rateVarietyKey)
                            val cur = landAreaAcres.toDoubleOrNull()
                            if (saved != null && (landAreaAcres.isBlank() || cur == null || kotlin.math.abs(cur - saved) > 0.001)) saved else null
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(innerShape)
                                .background(innerBg, innerShape)
                                .border(1.5.dp, innerBorder, innerShape)
                        ) {
                            InsetNumericValueRow(
                                label = if (isSiteVisit) "Visit Fee *" else "Rate / Unit *",
                                value = landAreaAcres,
                                onValueChange = {
                                    viewModel.landAreaAcres.value = if (isImportedRootstocks) sanitizeCurrencyInput(it) else it
                                    viewModel.updateQuantityOrPrice()
                                },
                                unitPrefix = "₹",
                                placeholder = "0",
                                icon = Icons.Default.CurrencyRupee,
                                accentColor = NewEntryFieldAccordionColors.Rate,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                keyboardOptions = KeyboardOptions(keyboardType = if (isImportedRootstocks) KeyboardType.Decimal else KeyboardType.Number),
                                isError = isUnitPriceError,
                                supportingError = if (isUnitPriceError) "Must be > 0" else null,
                                inputTestTag = "unit_price_input",
                                belowRowContent = rememberedRate?.let { savedRate ->
                                    val formatted = com.example.data.VarietyRateMemory.formatRate(savedRate)
                                    val content: @Composable ColumnScope.() -> Unit = {
                                        LastRateQuickFillPill(
                                            formattedRate = formatted,
                                            accentColor = NewEntryFieldAccordionColors.Rate,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            onApply = {
                                                viewModel.landAreaAcres.value = formatted
                                                viewModel.updateQuantityOrPrice()
                                            }
                                        )
                                    }
                                    content
                                }
                            )
                        }
                    }
                }

                if (isImportedRootstocks) {
                    if (hasOrderRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                    hasOrderRow = true
                    val isGraftChargeError = perUnitGraftingCharge.isNotBlank() && (perUnitGraftingCharge.toDoubleOrNull() ?: -1.0) < 0.0
                    GroupedFieldAccordionRow(
                        title = "Graft Charge / Unit",
                        summary = if (perUnitGraftingCharge.isNotBlank()) "₹${perUnitGraftingCharge.trim()}" else "",
                        placeholder = "",
                        icon = Icons.Default.ContentCut,
                        iconBgColor = NewEntryFieldAccordionColors.GraftCharge,
                        isExpanded = expandedFieldKey == "graft_charge",
                        isFilled = perUnitGraftingCharge.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("graft_charge") },
                        testTag = "field_accordion_graft_charge"
                    ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetNumericValueRow(
                                    label = "Graft Charge / Unit",
                                    value = perUnitGraftingCharge,
                                    onValueChange = {
                                        viewModel.perUnitGraftingCharge.value = sanitizeCurrencyInput(it)
                                        viewModel.updateQuantityOrPrice()
                                    },
                                    unitPrefix = "₹",
                                    placeholder = "0",
                                    icon = Icons.Default.ContentCut,
                                    accentColor = NewEntryFieldAccordionColors.GraftCharge,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    isError = isGraftChargeError,
                                    supportingError = if (isGraftChargeError) "Must be ≥ 0" else null,
                                    inputTestTag = "grafting_charges_input"
                                )
                            }
                    }
                }
            }
                }
            }

            // ── PAYMENT & BILLING ────────────────────────────────────────────────
            item(key = "heading_payment") {
                NewEntrySectionHeading(title = "Payment & Billing", isDark = isDark, isAmoled = isAmoled)
            }
            item(key = "section_payment") {
                NewEntryGlassSectionBox(
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                val paidSummary = when {
                    paidAmountNum > 0.0 -> "Paid ${AppFormatter.formatMoneyWhole(paidAmountNum)}" +
                        if (remainingBalance > 0.0) " • Due ${AppFormatter.formatMoneyWhole(remainingBalance)}" else ""
                    else -> ""
                }
                val paidChips = remember(totalPayment, paidAmountNum) {
                    if (totalPayment > 0.0) {
                        listOf(
                            "0%" to 0.0,
                            "25%" to totalPayment * 0.25,
                            "50%" to totalPayment * 0.50,
                            "Full" to totalPayment
                        ).map { (label, target) ->
                            val status = when (label) {
                                "0%" -> "Pending"
                                "Full" -> "Fully Paid"
                                else -> "Advance Paid"
                            }
                            label to {
                                viewModel.updateAmountPaid(formatRoundedRupeeInput(target))
                                viewModel.paymentStatus.value = status
                            }
                        }
                    } else emptyList()
                }
                val activeSplitLabel = remember(totalPayment, paidAmountNum) {
                    when {
                        totalPayment <= 0.0 -> null
                        kotlin.math.abs(paidAmountNum - totalPayment) < 1.0 -> "Full"
                        kotlin.math.abs(paidAmountNum - totalPayment * 0.50) < 1.0 -> "50%"
                        kotlin.math.abs(paidAmountNum - totalPayment * 0.25) < 1.0 -> "25%"
                        paidAmountNum <= 0.5 -> "0%"
                        else -> null
                    }
                }
                GroupedFieldAccordionRow(
                    title = "Advance / Paid",
                    summary = paidSummary,
                    placeholder = "",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconBgColor = NewEntryFieldAccordionColors.Paid,
                    isExpanded = expandedFieldKey == "paid",
                    isFilled = paidAmountNum > 0.0,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("paid") },
                    testTag = "field_accordion_paid"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetNumericValueRow(
                            label = "Advance / Paid",
                            value = amountPaid,
                            onValueChange = { viewModel.updateAmountPaid(it) },
                            unitPrefix = "₹",
                            placeholder = "0",
                            icon = Icons.Default.AccountBalanceWallet,
                            accentColor = NewEntryFieldAccordionColors.Paid,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            inputTestTag = "amount_paid_input",
                            quickChips = paidChips,
                            selectedChipLabel = activeSplitLabel,
                            chipHaptic = com.example.ui.haptics.Haptic.Select,
                            belowRowContent = if (totalPayment > 0.0) {
                                {
                                    AdvanceSummaryPill(
                                        paidAmount = paidAmountNum,
                                        dueAmount = remainingBalance,
                                        isDark = isDark,
                                        isAmoled = isAmoled
                                    )
                                }
                            } else null
                        )
                    }
                }
                GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                val modeOptions = remember { listOf("Cash", "mPay", "GPay", "Bank", "Cheque") }
                GroupedFieldAccordionRow(
                    title = "Payment Mode",
                    summary = selectedPaymentMode.trim(),
                    placeholder = "",
                    icon = Icons.Default.Payments,
                    iconBgColor = NewEntryFieldAccordionColors.PaymentMode,
                    isExpanded = expandedFieldKey == "payment_mode",
                    isFilled = selectedPaymentMode.isNotBlank(),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("payment_mode") },
                    testTag = "field_accordion_payment_mode"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.testTag("payment_mode_chips_row")
                        ) {
                            items(
                                count = modeOptions.size,
                                key = { i -> modeOptions[i] },
                                contentType = { "payment_mode_chip" }
                            ) { i ->
                                val mode = modeOptions[i]
                                val selected = selectedPaymentMode.equals(mode, ignoreCase = true)
                                val chipBg = if (selected) NewEntryFieldAccordionColors.PaymentMode else NewEntryFieldAccordionColors.PaymentMode.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)
                                val chipFg = if (selected) Color.White else insetPrimaryTextColor(isDark)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(chipBg, CircleShape)
                                        .clickable {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            viewModel.notes.value = applyPaymentModeToNotes(notes, mode)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = chipFg,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }

            // ── DELIVERY & DATES ─────────────────────────────────────────────────
            item(key = "heading_delivery") {
                NewEntrySectionHeading(title = "Delivery & Dates", isDark = isDark, isAmoled = isAmoled)
            }
            item(key = "section_delivery") {
                NewEntryGlassSectionBox(
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    GroupedFieldAccordionRow(
                        title = "Booking Date",
                        summary = bookingDate.trim(),
                        placeholder = "",
                        icon = Icons.Default.Event,
                        iconBgColor = NewEntryFieldAccordionColors.BookingDate,
                        isExpanded = expandedFieldKey == "booking_date",
                        isFilled = bookingDate.isNotBlank(),
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onToggle = { toggleField("booking_date") },
                        testTag = "field_accordion_booking_date"
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetTextInputRow(
                            label = "Booking Date",
                            value = bookingDateTFV,
                            onValueChange = { newVal ->
                                val formatted = formatAutoSlashDate(bookingDateTFV.text, newVal.text)
                                val newPos = if (formatted.length > bookingDateTFV.text.length && formatted.endsWith("/")) {
                                    formatted.length
                                } else if (newVal.selection.end <= formatted.length) {
                                    newVal.selection.end
                                } else {
                                    formatted.length
                                }
                                bookingDateTFV = TextFieldValue(text = formatted, selection = TextRange(newPos))
                                viewModel.bookingDate.value = formatted
                            },
                            placeholder = "DD/MM/YYYY",
                            icon = Icons.Default.Event,
                            accentColor = NewEntryFieldAccordionColors.BookingDate,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            tabularNumerals = true,
                            inputTestTag = "booking_date_input",
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        showDatePicker(bookingDate) {
                                            viewModel.bookingDate.value = it
                                            bookingDateTFV = TextFieldValue(text = it, selection = TextRange(it.length))
                                        }
                                    },
                                    modifier = Modifier.testTag("booking_date_picker_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "Select Booking Date",
                                        tint = NewEntryFieldAccordionColors.BookingDate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        )
                    }
                }
                GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                GroupedFieldAccordionRow(
                    title = "Expected Delivery",
                    summary = expectedDelivery.trim(),
                    placeholder = "",
                    icon = Icons.Default.LocalShipping,
                    iconBgColor = NewEntryFieldAccordionColors.DeliveryDate,
                    isExpanded = expandedFieldKey == "delivery_date",
                    isFilled = expectedDelivery.isNotBlank(),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("delivery_date") },
                    testTag = "field_accordion_delivery_date"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetTextInputRow(
                            label = "Expected Delivery",
                            value = expectedDeliveryTFV,
                            onValueChange = { newVal ->
                                val formatted = formatAutoSlashDate(expectedDeliveryTFV.text, newVal.text)
                                val newPos = if (formatted.length > expectedDeliveryTFV.text.length && formatted.endsWith("/")) {
                                    formatted.length
                                } else if (newVal.selection.end <= formatted.length) {
                                    newVal.selection.end
                                } else {
                                    formatted.length
                                }
                                expectedDeliveryTFV = TextFieldValue(text = formatted, selection = TextRange(newPos))
                                viewModel.expectedDelivery.value = formatted
                            },
                            placeholder = "DD/MM/YYYY",
                            icon = Icons.Default.LocalShipping,
                            accentColor = NewEntryFieldAccordionColors.DeliveryDate,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            tabularNumerals = true,
                            inputTestTag = "expected_delivery_input",
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        showDatePicker(if (expectedDelivery.isBlank()) bookingDate else expectedDelivery) {
                                            viewModel.expectedDelivery.value = it
                                            expectedDeliveryTFV = TextFieldValue(text = it, selection = TextRange(it.length))
                                        }
                                    },
                                    modifier = Modifier.testTag("expected_delivery_picker_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = "Select Expected Delivery Date",
                                        tint = NewEntryFieldAccordionColors.DeliveryDate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            belowRowContent = {
                                DeliveryQuickDateChipsRow(
                                    currentDate = expectedDelivery,
                                    accentColor = NewEntryFieldAccordionColors.DeliveryDate,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onSelectDate = { formatted ->
                                        viewModel.expectedDelivery.value = formatted
                                        expectedDeliveryTFV = TextFieldValue(text = formatted, selection = TextRange(formatted.length))
                                    }
                                )
                            }
                        )
                    }
                    }
                }
            }

            // ── ADDITIONAL DETAILS ───────────────────────────────────────────────
            item(key = "heading_additional") {
                NewEntrySectionHeading(title = "Additional Details", isDark = isDark, isAmoled = isAmoled)
            }
            item(key = "section_additional") {
                NewEntryGlassSectionBox(
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    var hasAdditionalRow = false
                    if (!isSiteVisit && !isPruning && !isImportedRootstocks && !(isMultiVarietyApplicable && varietyLines.isNotEmpty())) {
                        hasAdditionalRow = true
                        GroupedFieldAccordionRow(
                            title = "Sapling Age",
                            summary = healthStage.ifBlank { "1 Year" },
                            placeholder = "",
                            icon = Icons.Default.Grass,
                            iconBgColor = NewEntryFieldAccordionColors.SaplingAge,
                            isExpanded = expandedFieldKey == "sapling_age",
                            isFilled = healthStage.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { toggleField("sapling_age") },
                            testTag = "field_accordion_sapling_age"
                        ) {
                        var saplingAgeAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                        val saplingAgeRecoil = rememberMorphTriggerRecoilController(intensity = 0.40f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(innerShape)
                                .background(innerBg, innerShape)
                                .border(1.5.dp, innerBorder, innerShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { saplingAgeAnchorBounds = it.boundsInWindow() }
                                    .morphMenuTriggerRecoil(controller = saplingAgeRecoil)
                            ) {
                                InsetSelectorRow(
                                    label = "Sapling Age *",
                                    value = healthStage.ifBlank { "1 Year" },
                                    placeholder = "Select age",
                                    icon = Icons.Default.HourglassTop,
                                    accentColor = NewEntryFieldAccordionColors.SaplingAge,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onClick = {
                                        saplingAgeMenuExpanded = true
                                    },
                                    testTag = "sapling_age_dropdown"
                                )
                                MorphPopupMenu(
                                    expanded = saplingAgeMenuExpanded,
                                    anchorBounds = saplingAgeAnchorBounds,
                                    onDismissRequest = { saplingAgeMenuExpanded = false },
                                    triggerRecoil = saplingAgeRecoil
                                ) {
                                    saplingAgeOptions.forEach { age ->
                                        DropdownMenuItem(
                                            text = { Text(age) },
                                            onClick = {
                                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                viewModel.healthStage.value = age
                                                saplingAgeMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
            }
            if (isSiteVisit) {
                if (hasAdditionalRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                hasAdditionalRow = true
                GroupedFieldAccordionRow(
                    title = "Soil Health Observations",
                    summary = soilHealthObservations.trim(),
                    placeholder = "",
                    icon = Icons.Default.Landscape,
                    iconBgColor = NewEntryFieldAccordionColors.SoilObs,
                    isExpanded = expandedFieldKey == "soil_obs",
                    isFilled = soilHealthObservations.isNotBlank(),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("soil_obs") },
                    testTag = "field_accordion_soil_obs"
                ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(innerShape)
                                .background(innerBg, innerShape)
                                .border(1.5.dp, innerBorder, innerShape)
                        ) {
                            InsetTextInputRow(
                                label = "Soil Health Observations",
                                value = soilHealthObservations,
                                onValueChange = { viewModel.soilHealthObservations.value = it },
                                placeholder = "Moisture, pH, texture...",
                                icon = Icons.Default.Landscape,
                                accentColor = NewEntryFieldAccordionColors.SoilObs,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                singleLine = false,
                                maxLines = 3,
                                inputTestTag = "soil_health_observations_input"
                            )
                        }
                    }
                if (hasAdditionalRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                hasAdditionalRow = true
                GroupedFieldAccordionRow(
                    title = "Plant Health Observations",
                    summary = plantHealthObservations.trim(),
                    placeholder = "",
                    icon = Icons.Default.HealthAndSafety,
                    iconBgColor = NewEntryFieldAccordionColors.PlantObs,
                    isExpanded = expandedFieldKey == "plant_obs",
                    isFilled = plantHealthObservations.isNotBlank(),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onToggle = { toggleField("plant_obs") },
                    testTag = "field_accordion_plant_obs"
                ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(innerShape)
                                .background(innerBg, innerShape)
                                .border(1.5.dp, innerBorder, innerShape)
                        ) {
                            InsetTextInputRow(
                                label = "Plant Health Observations",
                                value = plantHealthObservations,
                                onValueChange = { viewModel.plantHealthObservations.value = it },
                                placeholder = "Pests, diseases, growth...",
                                icon = Icons.Default.HealthAndSafety,
                                accentColor = NewEntryFieldAccordionColors.PlantObs,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                singleLine = false,
                                maxLines = 3,
                                inputTestTag = "plant_health_observations_input"
                            )
                        }
                    }
            }
            if (hasAdditionalRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
            hasAdditionalRow = true
            GroupedFieldAccordionRow(
                title = "Notes / Remarks",
                summary = cleanNotesText,
                placeholder = "",
                icon = Icons.Default.Description,
                iconBgColor = NewEntryFieldAccordionColors.Notes,
                isExpanded = expandedFieldKey == "notes",
                isFilled = cleanNotesText.isNotBlank(),
                isDark = isDark,
                isAmoled = isAmoled,
                onToggle = { toggleField("notes") },
                testTag = "field_accordion_notes"
            ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                    ) {
                        InsetTextInputRow(
                            label = "Notes / Remarks",
                            value = notes,
                            onValueChange = { viewModel.notes.value = capitalizeWordsNaturally(it) },
                            placeholder = "Pruning history, soil treatment, requests...",
                            icon = Icons.Default.Description,
                            accentColor = NewEntryFieldAccordionColors.Notes,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            keyboardOptions = AppDefaultWordKeyboardOptions,
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4,
                            inputTestTag = "farmer_notes_input",
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            launchSpeechToText()
                                        } else {
                                            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    modifier = Modifier.testTag("notes_voice_input_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice Input",
                                        tint = NewEntryFieldAccordionColors.Notes
                                    )
                                }
                            }
                        )
                    }
                }
            if (hasAdditionalRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
            hasAdditionalRow = true
            GroupedFieldAccordionRow(
                title = "Payment Proof",
                summary = if (paymentProofUri.isNotBlank()) "Attached: ${paymentProofName.ifBlank { "UPI_Proof.jpg" }}" else "",
                placeholder = "Optional screenshot / PDF",
                icon = Icons.Default.FileUpload,
                iconBgColor = NewEntryFieldAccordionColors.Proof,
                isExpanded = expandedFieldKey == "proof",
                isFilled = paymentProofUri.isNotBlank(),
                isDark = isDark,
                isAmoled = isAmoled,
                onToggle = { toggleField("proof") },
                testTag = "field_accordion_proof"
            ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Payment Proof / Screenshot",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = insetPrimaryTextColor(isDark)
                            )
                            Text(
                                text = if (paymentProofUri.isNotBlank()) "Attached: ${paymentProofName.ifBlank { "UPI_Proof.jpg" }}" else "Images / PDF (optional)",
                                fontSize = 11.5.sp,
                                color = if (paymentProofUri.isNotBlank()) (if (isDark) Color(0xFF34D399) else Color(0xFF047857)) else insetSecondaryTextColor(isDark)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                requestStoragePermissionAndUpload()
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NewEntryFieldAccordionColors.Proof.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f),
                                contentColor = if (isDark || isAmoled) Color.White else NewEntryFieldAccordionColors.Proof
                            ),
                            modifier = Modifier.testTag("upload_proof_button")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = null,
                                tint = if (isDark || isAmoled) Color.White else NewEntryFieldAccordionColors.Proof,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (paymentProofUri.isNotBlank()) "Change" else "Upload",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            if (hasAdditionalRow) GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
            hasAdditionalRow = true
            GroupedFieldAccordionRow(
                title = "Message Preview",
                summary = selectedTemplate,
                placeholder = "",
                icon = Icons.Default.Message,
                iconBgColor = NewEntryFieldAccordionColors.MessagePreview,
                isExpanded = expandedFieldKey == "message_preview",
                isFilled = false,
                isDark = isDark,
                isAmoled = isAmoled,
                onToggle = { toggleField("message_preview") },
                testTag = "new_entry_message_preview_card"
            ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(innerBg, innerShape)
                            .border(1.5.dp, innerBorder, innerShape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        var templateAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                        val templateRecoil = rememberMorphTriggerRecoilController(intensity = 0.40f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { templateAnchorBounds = it.boundsInWindow() }
                                .morphMenuTriggerRecoil(controller = templateRecoil)
                        ) {
                            InsetSelectorRow(
                                label = "Template",
                                value = selectedTemplate,
                                placeholder = "Choose template",
                                icon = Icons.Default.Message,
                                accentColor = NewEntryFieldAccordionColors.MessagePreview,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onClick = {
                                    templateMenuExpanded = true
                                },
                                testTag = "select_template_dropdown"
                            )
                            MorphPopupMenu(
                                expanded = templateMenuExpanded,
                                anchorBounds = templateAnchorBounds,
                                onDismissRequest = { templateMenuExpanded = false },
                                triggerRecoil = templateRecoil
                            ) {
                                templateOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option,
                                                fontWeight = if (option == selectedTemplate) FontWeight.Bold else FontWeight.Normal,
                                                color = if (option == selectedTemplate) NewEntryFieldAccordionColors.MessagePreview else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            selectedTemplate = option
                                            templateMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark || isAmoled) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Preview",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NewEntryFieldAccordionColors.MessagePreview
                                    )
                                    IconButton(
                                        onClick = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            clipboardManager.setText(AnnotatedString(generatedMessage))
                                            Toast.makeText(context, "Preview text copied!", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Preview",
                                            tint = NewEntryFieldAccordionColors.MessagePreview,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = generatedMessage,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = insetPrimaryTextColor(isDark),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("preview_message_text")
                                )
                            }
                        }
                    }
                    }
                }
            }

            // INLINE SUMMARY & PRIMARY 54.dp PILL SAVE ACTION (not a sticky dock!)
            item(key = "action_buttons_section") {
                val saveButtonInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                val saveLabel = when {
                    editingId != null && totalPayment > 0.0 -> "Update Booking • ${AppFormatter.formatMoneyWhole(totalPayment)}"
                    editingId != null -> "Update Booking"
                    totalPayment > 0.0 -> "Save Booking • ${AppFormatter.formatMoneyWhole(totalPayment)}"
                    else -> "Save Booking"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NewEntrySettingsSummaryCard(
                        totalAmount = totalPayment,
                        paidAmount = paidAmountNum,
                        dueAmount = remainingBalance,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        backdrop = backdrop
                    )

                    val commitFormSave: () -> Unit = {
                        if (!isSavingBooking) {
                            isSavingBooking = true
                            val wasNew = editingId == null
                            val confirmMsgSnapshot = generatedMessage.ifBlank {
                                "Asalamualaikum${if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""}, your booking #$serialNumber for $effectiveCategory has been confirmed with BaagBaan Boi."
                            }
                            viewModel.saveRecord(
                                onSuccess = { saved ->
                                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                    if (saved.landAreaAcres > 0.0 && saved.plantVariety.isNotBlank()) {
                                        com.example.data.VarietyRateMemory.saveRate(
                                            context = context,
                                            serviceType = saved.serviceType,
                                            variety = saved.plantVariety,
                                            rate = saved.landAreaAcres
                                        )
                                    }
                                    if (wasNew) {
                                        val isRootstockForm = saved.serviceType.contains("Rootstock", ignoreCase = true)
                                        val rData = ReceiptData(
                                            serialNumber = saved.serialNumber.ifBlank { "N/A" },
                                            bookingDate = saved.bookingDate.ifBlank { "N/A" },
                                            farmerName = saved.farmerName.ifBlank { "N/A" },
                                            contactNumber = saved.contactNumber.ifBlank { "N/A" },
                                            address = saved.farmerAddress.ifBlank { "N/A" },
                                            orchardLocation = saved.location.ifBlank { saved.farmerAddress.ifBlank { "N/A" } },
                                            serviceCategory = if (isRootstockForm) "Imported Rootstocks" else saved.serviceType,
                                            plantVariety = saved.plantVariety.ifBlank { saved.serviceType },
                                            quantity = saved.quantity.toString(),
                                            totalAmount = saved.quantity * saved.landAreaAcres,
                                            amountPaid = saved.amountPaid,
                                            remainingBalance = (saved.quantity * saved.landAreaAcres - saved.amountPaid).coerceAtLeast(0.0),
                                            paymentStatus = saved.paymentStatus,
                                            expectedDelivery = saved.expectedDelivery.ifBlank { "TBD" },
                                            rootstock = saved.rootstock,
                                            feathers = saved.feathers,
                                            saplingAge = com.example.util.resolveCropSaplingAge(saved.serviceType, saved.healthStage),
                                            recordType = "croprecord",
                                            recordId = saved.id,
                                            varietyLinesJson = saved.varietyLinesJson
                                        )
                                        PostSaveBookingActionState.show(
                                            PostSaveBookingSnapshot(
                                                serialNumber = saved.serialNumber,
                                                farmerName = saved.farmerName,
                                                contactNumber = saved.contactNumber,
                                                serviceCategory = rData.serviceCategory,
                                                recordType = "croprecord",
                                                receiptData = rData,
                                                confirmationMessage = if (confirmMsgSnapshot.startsWith("Asalamualaikum", ignoreCase = true)) {
                                                    confirmMsgSnapshot
                                                } else {
                                                    "Asalamualaikum ${saved.farmerName.trim()}, $confirmMsgSnapshot"
                                                }
                                            )
                                        )
                                    }
                                },
                                onComplete = {
                                    isSavingBooking = false
                                }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isSavingBooking) return@Button
                            val hasValidationError = serialNumber.isBlank() ||
                                farmerName.isBlank() ||
                                farmerAddress.isBlank() ||
                                contactNumber.isBlank() ||
                                contactNumber.length < 7
                            if (hasValidationError) {
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                commitFormSave()
                                return@Button
                            }
                            if (editingId == null) {
                                val checkDate = if (isSiteVisit && visitDate.isNotBlank()) visitDate else bookingDate
                                val dup = SavedFarmerLookupHelper.findDuplicateCropBooking(
                                    existingRecords = allRecords,
                                    phone = contactNumber,
                                    farmerName = farmerName,
                                    serviceType = serviceType,
                                    bookingDate = checkDate
                                )
                                if (dup != null) {
                                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                    pendingDuplicateMatch = dup
                                } else {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    commitFormSave()
                                }
                            } else {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                commitFormSave()
                            }
                        },
                        enabled = !isSavingBooking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .then(
                                if (com.example.ui.theme.MaterialLookPreference.enabled) {
                                    Modifier.expressivePressMorph(
                                        interactionSource = saveButtonInteractionSource,
                                        restingCornerDp = 28.dp,
                                        pressedCornerDp = 14.dp
                                    )
                                } else {
                                    Modifier.iosPressScale(saveButtonInteractionSource)
                                }
                            )
                            .waterDropRipple(color = Color.White.copy(alpha = 0.28f), shape = CircleShape)
                            .testTag("save_booking_entry_button"),
                        interactionSource = saveButtonInteractionSource,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = formAccent,
                            contentColor = Color.White
                        )
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            keepTint = true,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = saveLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    // Compact secondary Share & Receipt row
                    val isDarkAction = isDark || isAmoled
                    val waActionColor = if (isDarkAction) Color(0xFF34D399) else Color(0xFF15803D)
                    val smsActionColor = if (isDarkAction) Color(0xFF38BDF8) else Color(0xFF0369A1)
                    val receiptActionColor = if (isDarkAction) Color(0xFFFB7185) else Color(0xFFBE123C)
                    val actionBgAlpha = if (isDarkAction) 0.18f else 0.12f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val waButtonInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Button(
                            onClick = {
                                if (contactNumber.isBlank()) {
                                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                    Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                                } else {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    showWaFormConfirmDialog = true
                                }
                            },
                            interactionSource = waButtonInteractionSource,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .pressScale(waButtonInteractionSource)
                                .testTag("send_text_via_whatsapp_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = waActionColor.copy(alpha = actionBgAlpha),
                                contentColor = waActionColor
                            )
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = waActionColor,
                                keepTint = true,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        val smsButtonInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Button(
                            onClick = {
                                if (contactNumber.isBlank()) {
                                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                    Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                                } else {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    showSmsFormConfirmDialog = true
                                }
                            },
                            interactionSource = smsButtonInteractionSource,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .pressScale(smsButtonInteractionSource)
                                .testTag("send_text_via_sms_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = smsActionColor.copy(alpha = actionBgAlpha),
                                contentColor = smsActionColor
                            )
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Message,
                                contentDescription = null,
                                tint = smsActionColor,
                                keepTint = true,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SMS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                generateReceipt()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("send_digital_receipt_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = receiptActionColor.copy(alpha = actionBgAlpha),
                                contentColor = receiptActionColor
                            )
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = receiptActionColor,
                                keepTint = true,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Receipt", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            viewModel.resetForm()
                            expandedFieldKey = null
                        },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Clear Form",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = insetSecondaryTextColor(isDark)
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        }
                }
            }
            }
            }

    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = rememberScrollUnderHeaderTopPadding())
            .onSizeChanged { floatingControlsHeightPx = it.height },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (hazeState != null) {
            AgriSegmentedControl(
                selectedMode = viewMode,
                onModeSelected = {
                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    viewModel.setViewMode(it)
                },
                hazeState = hazeState,
                newEntryLabel = if (isEditing) "Edit Entry" else "New Entry",
                recordsLabel = "Records ($cropRecordsCount)",
                accentColor = formAccent,
                backdrop = floatingControlsBackdrop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (effectiveCategory.equals("Pruning", ignoreCase = true)) {
            PruningSubTabs(
                selectedSubTab = selectedPruningSubTab,
                onSelectSubTab = {
                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    viewModel.selectPruningSubTab(it)
                },
                accentColor = formAccent,
                hazeState = hazeState,
                backdrop = floatingControlsBackdrop,
                modifier = Modifier.fillMaxWidth()
            )
        } else if (effectiveCategory.equals("Rootstocks", ignoreCase = true)) {
            RootstockSubTabs(
                selectedSubTab = selectedRootstockSubTab,
                selectedGenevaOption = selectedGenevaOption,
                onSelectSubTab = { subTab, genevaOpt ->
                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    viewModel.selectRootstockSubTab(subTab, genevaOpt)
                },
                accentColor = formAccent,
                hazeState = hazeState,
                backdrop = floatingControlsBackdrop,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}



    // Multiple Phone Numbers Selection Dialog
    if (multiplePhoneNumbers != null) {
        MorphAlertDialog(
            onDismissRequest = { multiplePhoneNumbers = null },
            title = {
                Column {
                    Text(
                        text = "Select Phone Number",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    selectedContactNameForDialog?.takeIf { it.isNotBlank() }?.let { safeContactName ->
                        Text(
                            text = safeContactName,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    multiplePhoneNumbers?.forEach { (number, typeLabel) ->
                            val phoneOptionShape = appInputShape()
                            Surface(
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    val formatted = formatPhoneNumber(number)
                                    viewModel.contactNumber.value = formatted
                                    multiplePhoneNumbers = null
                                },
                                shape = phoneOptionShape,
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF373A45).copy(alpha = 0.6f) else Color(0xFFE0E0E0).copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(phoneOptionShape)
                                    .background(if (isDark) Color(0xFF22242B).copy(alpha = 0.50f) else Color(0xFFF5F5F5).copy(alpha = 0.75f))
                            ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = number,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color.White else Color(0xFF222222)
                                    )
                                    Text(
                                        text = typeLabel,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ThemedIcon(
                                    imageVector = Icons.Default.ContactPhone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        multiplePhoneNumbers = null
                    }
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            shape = appDialogShape()
        )
    }

    // Receipt Image Dialog
    val formReceiptSurfaceBg = if (isDark) Color(0xFF1E293B).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.85f)
    val formReceiptWindowBg = MaterialTheme.colorScheme.surface
    val formReceiptPaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(formReceiptWindowBg) {
            {
                drawRect(formReceiptWindowBg)
                drawContent()
            }
        }
    val formReceiptGlassBackdrop = rememberLayerBackdrop(onDraw = formReceiptPaintBackdrop)
    val formReceiptBackdropCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val formReceiptBackdropCoordsProvider = remember { { formReceiptBackdropCoords.value } }
    val formReceiptPopupVendoredBackdrop = rememberPopupBackdrop(
        backdrop = formReceiptGlassBackdrop,
        sourceCoordinatesProvider = formReceiptBackdropCoordsProvider
    )
    val formReceiptPopupKyantBackdrop = rememberPopupBackdrop(
        backdrop = formReceiptGlassBackdrop,
        sourceCoordinatesProvider = formReceiptBackdropCoordsProvider
    )

    if (showReceiptDialog && generatedReceiptBitmap != null) {
        MorphDialog(onDismissRequest = { showReceiptDialog = false }) {
            val receiptDialogShape = appDialogShape()
            Surface(
                shape = receiptDialogShape,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .onGloballyPositioned { formReceiptBackdropCoords.value = it }
                    .layerBackdrop(formReceiptGlassBackdrop)
                    .clip(receiptDialogShape)
                    .background(formReceiptSurfaceBg)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Generated Digital Receipt",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                showReceiptDialog = false
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    val receiptPreviewShape = appMediumShape()
                    Surface(
                        shape = receiptPreviewShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF334155).copy(alpha = 0.6f) else Color(0xFFE0E0E0).copy(alpha = 0.8f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .clip(receiptPreviewShape)
                            .background(if (isDark) Color(0xFF0F172A).copy(alpha = 0.40f) else Color.White.copy(alpha = 0.60f))
                    ) {
                        generatedReceiptBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Official Receipt Image",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Print and WhatsApp Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val bmp = generatedReceiptBitmap
                                if (bmp != null) {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    ReceiptGenerator.printReceiptBitmap(context, bmp, serialNumber)
                                } else {
                                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                    Toast.makeText(context, "Receipt image not ready", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("print_receipt_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            ThemedIcon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Print Receipt", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = {
                                val safeUri = generatedReceiptUri
                                if (safeUri != null) {
                                    if (contactNumber.isBlank()) {
                                        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                        Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                                    } else {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        val greetingName = if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""
                                        val caption = "Asalamualaikum$greetingName, here is your official digital receipt from BaagBaan Boi${if (serialNumber.isNotBlank()) " (Serial #$serialNumber)" else ""}."
                                        val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, contactNumber)
                                        if (isSaved == true) {
                                            com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                                context = context,
                                                rawPhone = contactNumber,
                                                mediaUri = safeUri,
                                                messageText = caption
                                            )
                                        } else {
                                            pendingUnsavedFormReceipt = safeUri to caption
                                        }
                                    }
                                } else {
                                    Toast.makeText(context, "Failed to load receipt image file", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("share_receipt_whatsapp_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF25D366),
                                contentColor = Color.White
                            )
                        ) {
                            ThemedIcon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send via WhatsApp", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (generatedReceiptUri != null) {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                showShareFormReceiptConfirmDialog = true
                            } else {
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                Toast.makeText(context, "Failed to load receipt file", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("share_receipt_image_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        ThemedIcon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Receipt Image", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showReceiptDialog = false
                        }
                    ) {
                        Text("Done / Close", color = Color.Gray)
                    }

                    PrintDiagnosticTraceCard(
                        isDark = isDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }

    // Confirmation Modal 1: WhatsApp Notification Dialog
    if (showWaFormConfirmDialog) {
        MorphAlertDialog(
            onDismissRequest = { showWaFormConfirmDialog = false },
            title = { Text("Send WhatsApp Notification", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to send this booking notification message to ${farmerName.ifBlank { "the farmer" }} (${contactNumber}) on WhatsApp?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showWaFormConfirmDialog = false
                        com.example.util.WhatsAppHelper.openWhatsAppChat(
                            context = context,
                            rawPhone = contactNumber,
                            messageText = generatedMessage
                        )
                    }
                ) {
                    Text("Send", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showWaFormConfirmDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirmation Modal 2: SMS Notification Dialog
    if (showSmsFormConfirmDialog) {
        MorphAlertDialog(
            onDismissRequest = { showSmsFormConfirmDialog = false },
            title = { Text("Send SMS Notification", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to send this booking notification message to ${farmerName.ifBlank { "the farmer" }} (${contactNumber}) via SMS?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showSmsFormConfirmDialog = false
                        var smsPhone = contactNumber.replace("[^0-9+]".toRegex(), "")
                        if (!smsPhone.startsWith("+") && !smsPhone.startsWith("91")) {
                            val digitsOnly = smsPhone.replace("[^0-9]".toRegex(), "")
                            if (digitsOnly.length == 10) {
                                smsPhone = "+91$digitsOnly"
                            }
                        } else if (!smsPhone.startsWith("+")) {
                            smsPhone = "+$smsPhone"
                        }

                        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("smsto:$smsPhone")
                            putExtra("sms_body", generatedMessage)
                            putExtra("address", smsPhone)
                        }
                        try {
                            context.startActivity(smsIntent)
                        } catch (e: Exception) {
                            try {
                                val fallbackSms = Intent(Intent.ACTION_VIEW).apply {
                                    data = Uri.parse("sms:$smsPhone")
                                    putExtra("sms_body", generatedMessage)
                                }
                                context.startActivity(fallbackSms)
                            } catch (ex: Exception) {
                                Toast.makeText(context, "SMS app not available on device", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Send", color = Color(0xFF0288D1), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showSmsFormConfirmDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    val parentMorphBackdrop = LocalMorphMenuBackdrop.current
    val parentDropdownBackdrop = LocalDropdownGlassBackdrop.current
    val receiptDialogVendoredBackdrop = if (showReceiptDialog && generatedReceiptBitmap != null) formReceiptPopupVendoredBackdrop else parentMorphBackdrop
    val receiptDialogKyantBackdrop = if (showReceiptDialog && generatedReceiptBitmap != null) formReceiptPopupKyantBackdrop else parentDropdownBackdrop

    CompositionLocalProvider(
        LocalMorphMenuBackdrop provides receiptDialogVendoredBackdrop,
        LocalDropdownGlassBackdrop provides receiptDialogKyantBackdrop
    ) {
        // Confirmation Modal 3: Share Receipt Image Dialog
        if (showShareFormReceiptConfirmDialog) {
            MorphAlertDialog(
                onDismissRequest = { showShareFormReceiptConfirmDialog = false },
                title = { Text("Share Digital Receipt", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to share the digital receipt image to ${farmerName.ifBlank { "the farmer" }} (${contactNumber.ifBlank { "N/A" }})?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showShareFormReceiptConfirmDialog = false
                            if (generatedReceiptUri != null) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, generatedReceiptUri)
                                    putExtra(Intent.EXTRA_TEXT, "Asalamualaikum${if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""}, here is your official digital receipt from BaagBaan Boi${if (serialNumber.isNotBlank()) " (Serial #$serialNumber)" else ""}.")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Digital Receipt"))
                            } else {
                                Toast.makeText(context, "Failed to load receipt file", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("Share", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showShareFormReceiptConfirmDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Confirmation Modal 4: Send Receipt via WhatsApp Dialog
        if (showWaFormReceiptConfirmDialog) {
            MorphAlertDialog(
                onDismissRequest = { showWaFormReceiptConfirmDialog = false },
                title = { Text("Send Receipt via WhatsApp", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to send the digital receipt to ${farmerName.ifBlank { "the farmer" }} (${contactNumber}) on WhatsApp?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showWaFormReceiptConfirmDialog = false
                            val greetingName = if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""
                            val caption = "Asalamualaikum$greetingName, here is your official digital receipt from BaagBaan Boi${if (serialNumber.isNotBlank()) " (Serial #$serialNumber)" else ""}."
                            val safeUri = generatedReceiptUri
                            if (safeUri != null) {
                                val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, contactNumber)
                                if (isSaved == true) {
                                    com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                        context = context,
                                        rawPhone = contactNumber,
                                        mediaUri = safeUri,
                                        messageText = caption
                                    )
                                } else {
                                    pendingUnsavedFormReceipt = safeUri to caption
                                }
                            } else {
                                com.example.util.WhatsAppHelper.openWhatsAppChat(
                                    context = context,
                                    rawPhone = contactNumber,
                                    messageText = caption
                                )
                            }
                        }
                    ) {
                        Text("Send", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showWaFormReceiptConfirmDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        pendingUnsavedFormReceipt?.let { (uri, caption) ->
            WhatsAppUnsavedReceiptDialog(
                farmerName = farmerName,
                phoneNumber = contactNumber,
                isPdf = false,
                onOpenChatPasteReceipt = {
                    pendingUnsavedFormReceipt = null
                    com.example.util.WhatsAppHelper.openUnsavedWhatsAppChatWithReceiptReady(
                        context = context,
                        rawPhone = contactNumber,
                        mediaUri = uri,
                        messageText = caption,
                        fileName = "BaagBaan_Receipt_${serialNumber.ifBlank { "Form" }}_${System.currentTimeMillis()}.png"
                    )
                },
                onTryDirectSend = {
                    pendingUnsavedFormReceipt = null
                    com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                        context = context,
                        rawPhone = contactNumber,
                        mediaUri = uri,
                        messageText = caption
                    )
                },
                onSaveContactFirst = {
                    com.example.util.WhatsAppHelper.openAddContactIntent(
                        context = context,
                        farmerName = farmerName,
                        rawPhone = contactNumber
                    )
                },
                onDismiss = { pendingUnsavedFormReceipt = null }
            )
        }

        if (showSavedFarmersSheet) {
            SavedFarmersPickerSheet(
                contacts = savedFarmerContacts,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = formAccent,
                onSelectFarmer = { selected ->
                    if (selected.name.isNotBlank()) viewModel.farmerName.value = selected.name
                    if (selected.phone.isNotBlank()) {
                        viewModel.contactNumber.value = selected.phone
                        contactTextFieldValue = TextFieldValue(
                            text = selected.phone,
                            selection = TextRange(selected.phone.length)
                        )
                    }
                    if (selected.village.isNotBlank()) viewModel.farmerAddress.value = selected.village
                },
                onDismiss = { showSavedFarmersSheet = false }
            )
        }

        pendingDuplicateMatch?.let { dup ->
            DuplicateBookingGuardDialog(
                match = dup,
                onCancel = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    pendingDuplicateMatch = null
                },
                onSaveAnyway = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    pendingDuplicateMatch = null
                    if (!isSavingBooking) {
                        isSavingBooking = true
                        val confirmMsgSnapshot = generatedMessage.ifBlank {
                            "Asalamualaikum${if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""}, your booking #$serialNumber for $effectiveCategory has been confirmed with BaagBaan Boi."
                        }
                        viewModel.saveRecord(
                            onSuccess = { saved ->
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                if (saved.landAreaAcres > 0.0 && saved.plantVariety.isNotBlank()) {
                                    com.example.data.VarietyRateMemory.saveRate(
                                        context = context,
                                        serviceType = saved.serviceType,
                                        variety = saved.plantVariety,
                                        rate = saved.landAreaAcres
                                    )
                                }
                                val isRootstockForm = saved.serviceType.contains("Rootstock", ignoreCase = true)
                                val rData = ReceiptData(
                                    serialNumber = saved.serialNumber.ifBlank { "N/A" },
                                    bookingDate = saved.bookingDate.ifBlank { "N/A" },
                                    farmerName = saved.farmerName.ifBlank { "N/A" },
                                    contactNumber = saved.contactNumber.ifBlank { "N/A" },
                                    address = saved.farmerAddress.ifBlank { "N/A" },
                                    orchardLocation = saved.location.ifBlank { saved.farmerAddress.ifBlank { "N/A" } },
                                    serviceCategory = if (isRootstockForm) "Imported Rootstocks" else saved.serviceType,
                                    plantVariety = saved.plantVariety.ifBlank { saved.serviceType },
                                    quantity = saved.quantity.toString(),
                                    totalAmount = saved.quantity * saved.landAreaAcres,
                                    amountPaid = saved.amountPaid,
                                    remainingBalance = (saved.quantity * saved.landAreaAcres - saved.amountPaid).coerceAtLeast(0.0),
                                    paymentStatus = saved.paymentStatus,
                                    expectedDelivery = saved.expectedDelivery.ifBlank { "TBD" },
                                    rootstock = saved.rootstock,
                                    feathers = saved.feathers,
                                    saplingAge = com.example.util.resolveCropSaplingAge(saved.serviceType, saved.healthStage),
                                    recordType = "croprecord",
                                    recordId = saved.id,
                                    varietyLinesJson = saved.varietyLinesJson
                                )
                                PostSaveBookingActionState.show(
                                    PostSaveBookingSnapshot(
                                        serialNumber = saved.serialNumber,
                                        farmerName = saved.farmerName,
                                        contactNumber = saved.contactNumber,
                                        serviceCategory = rData.serviceCategory,
                                        recordType = "croprecord",
                                        receiptData = rData,
                                        confirmationMessage = if (confirmMsgSnapshot.startsWith("Asalamualaikum", ignoreCase = true)) {
                                            confirmMsgSnapshot
                                        } else {
                                            "Asalamualaikum ${saved.farmerName.trim()}, $confirmMsgSnapshot"
                                        }
                                    )
                                )
                            },
                            onComplete = { isSavingBooking = false }
                        )
                    }
                }
            )
        }
    }

    if (showManualDateDialog) {
        var manualDateTFV by remember(manualDateText) {
            mutableStateOf(TextFieldValue(text = manualDateText, selection = TextRange(manualDateText.length)))
        }
        MorphAlertDialog(
            onDismissRequest = { showManualDateDialog = false },
            title = { Text(text = "Enter $manualDateLabel", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Type the date directly (e.g. DD/MM/YYYY):", fontSize = 13.sp)
                    TextField(
                        value = manualDateTFV,
                        onValueChange = { newVal ->
                            val formatted = formatAutoSlashDate(manualDateTFV.text, newVal.text)
                            val newPos = if (formatted.length > manualDateTFV.text.length && formatted.endsWith("/")) {
                                formatted.length
                            } else if (newVal.selection.end <= formatted.length) {
                                newVal.selection.end
                            } else {
                                formatted.length
                            }
                            manualDateTFV = TextFieldValue(text = formatted, selection = TextRange(newPos))
                            manualDateText = formatted
                        },
                        label = { Text(manualDateLabel) },
                        placeholder = { Text("DD/MM/YYYY") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = CLAY_FIELD_SHAPE,
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent),
                    modifier = Modifier.fillMaxWidth()
                            .fieldGlass(shape = CLAY_FIELD_SHAPE).testTag("manual_date_entry_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onManualDateSaved(manualDateText.trim())
                        showManualDateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("manual_date_save_button")
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showManualDateDialog = false
                    },
                    modifier = Modifier.testTag("manual_date_cancel_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

        if (showDatePickerDialog) {
            AppDatePickerDialog(
                initialDateStr = datePickerInitialStr,
                onDateSelected = { selectedDate ->
                    datePickerOnSelected(selectedDate)
                    showDatePickerDialog = false
                },
                onDismissRequest = { showDatePickerDialog = false }
            )
        }
    }
}

@Composable
fun AppDatePickerDialog(
    initialDateStr: String,
    onDateSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val haptics = rememberHaptics()
    val calendar = remember { Calendar.getInstance() }

    val (initYear, initMonth, initDay) = remember(initialDateStr) {
        if (initialDateStr.contains("-")) {
            val parts = initialDateStr.split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull() ?: calendar.get(Calendar.YEAR)
                val m = (parts[1].toIntOrNull()?.minus(1)) ?: calendar.get(Calendar.MONTH)
                val d = parts[2].toIntOrNull() ?: calendar.get(Calendar.DAY_OF_MONTH)
                Triple(y, m, d)
            } else Triple(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        } else if (initialDateStr.contains("/")) {
            val parts = initialDateStr.split("/")
            if (parts.size == 3) {
                val d = parts[0].toIntOrNull() ?: calendar.get(Calendar.DAY_OF_MONTH)
                val m = (parts[1].toIntOrNull()?.minus(1)) ?: calendar.get(Calendar.MONTH)
                val y = parts[2].toIntOrNull() ?: calendar.get(Calendar.YEAR)
                Triple(y, m, d)
            } else Triple(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        } else {
            Triple(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        }
    }

    var selectedYear by remember { mutableStateOf(initYear) }
    var selectedMonth by remember { mutableStateOf(initMonth) } // 0-indexed
    var selectedDay by remember { mutableStateOf(initDay) }
    var viewMonthCalendar by remember { mutableStateOf(Calendar.getInstance().apply { set(initYear, initMonth, 1) }) }

    var isManualMode by remember { mutableStateOf(false) }
    var manualInputTFV by remember {
        val initialStr = String.format(Locale.getDefault(), "%02d/%02d/%04d", initDay, initMonth + 1, initYear)
        mutableStateOf(TextFieldValue(text = initialStr, selection = TextRange(initialStr.length)))
    }

    val dialogShape = RoundedCornerShape(24.dp)
    val dialogIsDark = isAppInDarkMode()

    MorphDialog(onDismissRequest = onDismissRequest) {
        val isAmoled = isAppInAmoledMode()
        val isGlassMode = isMorphDialogGlassActive()

        val dialogFieldSpec = FieldGlassSpec(null, null, dialogIsDark)
        CompositionLocalProvider(LocalFieldGlassSpec provides dialogFieldSpec) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .morphDialogGlassSurface(
                        shape = dialogShape,
                        solidFallbackColor = if (isAmoled) Color(0xFF121214) else MaterialTheme.colorScheme.surface
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Banner with Selected Date & Pencil Icon
                    Surface(
                        color = if (isGlassMode) {
                            MaterialTheme.colorScheme.primary.copy(alpha = if (dialogIsDark || isAmoled) 0.36f else 0.52f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "SELECT DATE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val headerDateFormat = remember {
                                SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
                            }
                            val displayHeader = if (isManualMode) {
                                if (manualInputTFV.text.isNotBlank()) manualInputTFV.text else "DD/MM/YYYY"
                            } else {
                                remember(selectedYear, selectedMonth, selectedDay, headerDateFormat) {
                                    val cal = Calendar.getInstance().apply { set(selectedYear, selectedMonth, selectedDay) }
                                    headerDateFormat.format(cal.time)
                                }
                            }

                            Text(
                                text = displayHeader,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )

                            // Pencil Icon right next to the selected date header
                            IconButton(
                                onClick = {
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    if (!isManualMode) {
                                        val formatted = String.format(Locale.getDefault(), "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                                        manualInputTFV = TextFieldValue(text = formatted, selection = TextRange(formatted.length))
                                    } else {
                                        val parts = manualInputTFV.text.split("/")
                                        if (parts.size == 3) {
                                            val d = parts[0].toIntOrNull()
                                            val m = parts[1].toIntOrNull()
                                            val y = parts[2].toIntOrNull()
                                            if (d != null && m != null && m in 1..12 && y != null && y > 1900) {
                                                selectedDay = d
                                                selectedMonth = m - 1
                                                selectedYear = y
                                                viewMonthCalendar = Calendar.getInstance().apply { set(y, m - 1, 1) }
                                            }
                                        }
                                    }
                                    isManualMode = !isManualMode
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("dialog_date_header_pencil")
                            ) {
                                ThemedIcon(
                                    imageVector = if (isManualMode) Icons.Default.DateRange else Icons.Default.Edit,
                                    contentDescription = if (isManualMode) "Switch to Calendar View" else "Edit Date Manually",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Body Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isManualMode) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = "Manual Date Entry (DD/MM/YYYY)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Slashes (/) are automatically added as you type.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val dialogEditIcon = Icons.Default.Edit
                            val dialogEditFieldAccent = iconTileColor(dialogEditIcon, MaterialTheme.colorScheme.primary, dialogIsDark)
                            TextField(
                                value = manualInputTFV,
                                onValueChange = { newVal ->
                                    val formatted = formatAutoSlashDate(manualInputTFV.text, newVal.text)
                                    val newPos = if (formatted.length > manualInputTFV.text.length && formatted.endsWith("/")) {
                                        formatted.length
                                    } else if (newVal.selection.end <= formatted.length) {
                                        newVal.selection.end
                                    } else {
                                        formatted.length
                                    }
                                    manualInputTFV = TextFieldValue(text = formatted, selection = TextRange(newPos))
                                },
                                label = { Text("Date (DD/MM/YYYY)") },
                                placeholder = { Text("e.g. 03/08/2026") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = {
                                    ClayFieldIcon(accentColor = MaterialTheme.colorScheme.primary, icon = dialogEditIcon) {
                                        Icon(
                                            imageVector = dialogEditIcon,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }
                                },
                                colors = elevatedInputFieldColors(isDark = dialogIsDark, accentColor = MaterialTheme.colorScheme.primary),
                                shape = CLAY_FIELD_SHAPE,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = dialogEditFieldAccent)
                                    .testTag("dialog_manual_date_input")
                            )
                        }
                    } else {
                        // Month Navigation
                        val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    val newCal = viewMonthCalendar.clone() as Calendar
                                    newCal.add(Calendar.MONTH, -1)
                                    viewMonthCalendar = newCal
                                }
                            ) {
                                ThemedIcon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month")
                            }

                            Text(
                                text = monthYearFormat.format(viewMonthCalendar.time),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            IconButton(
                                onClick = {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    val newCal = viewMonthCalendar.clone() as Calendar
                                    newCal.add(Calendar.MONTH, 1)
                                    viewMonthCalendar = newCal
                                }
                            ) {
                                ThemedIcon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month")
                            }
                        }

                        // Days of Week Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            val daysOfWeek = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
                            daysOfWeek.forEach { day ->
                                Text(
                                    text = day,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Grid of days
                        val currentCal = viewMonthCalendar.clone() as Calendar
                        currentCal.set(Calendar.DAY_OF_MONTH, 1)
                        val firstDayOfWeek = currentCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 for Sunday
                        val daysInMonth = currentCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                        val viewYear = currentCal.get(Calendar.YEAR)
                        val viewMonth = currentCal.get(Calendar.MONTH)

                        val totalCells = firstDayOfWeek + daysInMonth
                        val rows = (totalCells + 6) / 7

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            var dayCounter = 1
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    for (c in 0 until 7) {
                                        val cellIndex = r * 7 + c
                                        if (cellIndex < firstDayOfWeek || dayCounter > daysInMonth) {
                                            Spacer(modifier = Modifier.size(36.dp))
                                        } else {
                                            val thisDay = dayCounter
                                            val isSelected = (selectedYear == viewYear && selectedMonth == viewMonth && selectedDay == thisDay)

                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .boundedFormFieldRipple(
                                                        shape = CircleShape,
                                                        rippleColor = if (isSelected) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                    ) {
                                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                                        selectedYear = viewYear
                                                        selectedMonth = viewMonth
                                                        selectedDay = thisDay
                                                    }
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$thisDay",
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            dayCounter++
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onDismissRequest()
                            },
                            modifier = Modifier.testTag("date_dialog_cancel_button")
                        ) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                val result = if (isManualMode) {
                                    val parts = manualInputTFV.text.split("/")
                                    if (parts.size == 3) {
                                        val d = parts[0].toIntOrNull()
                                        val m = parts[1].toIntOrNull()
                                        val y = parts[2].toIntOrNull()
                                        if (d != null && m != null && y != null) {
                                            String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m, y)
                                        } else manualInputTFV.text
                                    } else manualInputTFV.text
                                } else {
                                    String.format(Locale.getDefault(), "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                                }
                                onDateSelected(result)
                                onDismissRequest()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("date_dialog_confirm_button")
                        ) {
                            Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        }
    }
}

fun formatAutoSlashDate(oldVal: String, newVal: String): String {
    val isDeleting = newVal.length < oldVal.length
    val oldDigits = oldVal.filter { it.isDigit() }
    val newDigitsRaw = newVal.filter { it.isDigit() }

    if (isDeleting) {
        var digits = newDigitsRaw
        if (oldVal.endsWith("/") && !newVal.endsWith("/") && oldDigits == newDigitsRaw && oldDigits.isNotEmpty()) {
            digits = oldDigits.dropLast(1)
        }
        return buildDDMMYYYYFormattedFromDigits(digits)
    }

    var userTypedSlash = newVal.endsWith("/") && !oldVal.endsWith("/")
    val digits = newDigitsRaw.take(8)

    // Day Part
    var dayStr = ""
    var restDigits = ""

    if (digits.isNotEmpty()) {
        if (digits.length == 1) {
            val firstChar = digits[0]
            if (userTypedSlash) {
                dayStr = "0$firstChar"
                userTypedSlash = false
            } else if (firstChar in '4'..'9') {
                dayStr = "0$firstChar"
            } else {
                dayStr = digits
            }
        } else {
            val d = digits.substring(0, 2).toIntOrNull() ?: 0
            val validDay = when {
                d == 0 -> "01"
                d > 31 -> "31"
                else -> String.format(Locale.getDefault(), "%02d", d)
            }
            dayStr = validDay
            restDigits = digits.substring(2)
        }
    }

    // Month Part
    var monthStr = ""
    var yearStr = ""

    if (restDigits.isNotEmpty()) {
        if (restDigits.length == 1) {
            val firstMonthChar = restDigits[0]
            if (userTypedSlash) {
                monthStr = "0$firstMonthChar"
            } else if (firstMonthChar in '2'..'9') {
                monthStr = "0$firstMonthChar"
            } else {
                monthStr = restDigits
            }
        } else {
            val m = restDigits.substring(0, 2).toIntOrNull() ?: 0
            val validMonth = when {
                m == 0 -> "01"
                m > 12 -> "12"
                else -> String.format(Locale.getDefault(), "%02d", m)
            }
            monthStr = validMonth
            yearStr = restDigits.substring(2)
        }
    }

    return buildDDMMYYYYFormatted(dayStr, monthStr, yearStr)
}

fun buildDDMMYYYYFormattedFromDigits(digits: String): String {
    var day = ""
    var month = ""
    var year = ""
    if (digits.isNotEmpty()) {
        if (digits.length == 1) {
            day = digits
        } else {
            day = digits.substring(0, 2)
            if (digits.length > 2) {
                val rest = digits.substring(2)
                if (rest.length == 1) {
                    month = rest
                } else {
                    month = rest.substring(0, 2)
                    if (rest.length > 2) {
                        year = rest.substring(2)
                    }
                }
            }
        }
    }
    return buildDDMMYYYYFormatted(day, month, year)
}

fun buildDDMMYYYYFormatted(day: String, month: String, year: String): String {
    val sb = StringBuilder()
    if (day.length == 2) {
        sb.append(day)
        sb.append('/')
        if (month.isNotEmpty()) {
            sb.append(month)
            if (month.length == 2) {
                sb.append('/')
                if (year.isNotEmpty()) {
                    sb.append(year)
                }
            }
        }
    } else {
        sb.append(day)
    }
    return sb.toString()
}

@Composable
private fun FormAmbientBackdrop(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false,
    scrollOffset: Float = 0f,
    scrollOffsetProvider: (() -> Float)? = null,
    modifier: Modifier = Modifier
) {
    // Restrained, blended orchard color palette configured for subtle depth behind Liquid Glass
    val appleRed = remember(isDark, isAmoled) {
        val alpha = if (isAmoled) 0.15f else if (isDark) 0.17f else 0.15f
        Color(0xFFD94A4A).copy(alpha = alpha)
    }
    val deepAppleRed = remember(isDark, isAmoled) {
        val alpha = if (isAmoled) 0.09f else if (isDark) 0.11f else 0.09f
        Color(0xFFA83232).copy(alpha = alpha)
    }
    val leafGreen = remember(isDark, isAmoled) {
        val alpha = if (isAmoled) 0.13f else if (isDark) 0.15f else 0.13f
        Color(0xFF5C8F62).copy(alpha = alpha)
    }
    val deepGreen = remember(isDark, isAmoled) {
        val alpha = if (isAmoled) 0.08f else if (isDark) 0.09f else 0.08f
        Color(0xFF315C42).copy(alpha = alpha)
    }
    val warmAmber = remember(isDark, isAmoled, accentColor) {
        val alpha = if (isAmoled) 0.10f else if (isDark) 0.12f else 0.10f
        val base = Color(0xFFC58A3A)
        Color(
            red = (base.red * 0.85f + accentColor.red * 0.15f).coerceIn(0f, 1f),
            green = (base.green * 0.85f + accentColor.green * 0.15f).coerceIn(0f, 1f),
            blue = (base.blue * 0.85f + accentColor.blue * 0.15f).coerceIn(0f, 1f),
            alpha = alpha
        )
    }
    val softCream = remember(isDark, isAmoled) {
        val alpha = if (isAmoled) 0.05f else if (isDark) 0.07f else 0.06f
        Color(0xFFE8D8B8).copy(alpha = alpha)
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height

                // Sizes configured in 24dp–90dp range
                val apple1Size = 56.dp.toPx()
                val apple2Size = 64.dp.toPx()
                val apple3Size = 36.dp.toPx()
                val leaf1Size = 42.dp.toPx()
                val leaf2Size = 30.dp.toPx()
                val leaf3Size = 46.dp.toPx()
                val leaf4Size = 28.dp.toPx()
                val leaf5Size = 34.dp.toPx()
                val branchStroke = 3.8.dp.toPx()
                val subBranchLen = 32.dp.toPx()
                val treeHeight = 72.dp.toPx()
                val treeCrown = 48.dp.toPx()

                onDrawBehind {
                    // Fixed Orchard Canvas: Stable screen coordinate system, unaffected by form scrolling

                    // 1. Upper-Right Canopy: subtle overhanging bough, apple, and overlapping leaves
                    drawBranch(
                        start = Offset(w * 1.04f, h * 0.04f),
                        controlPoint = Offset(w * 0.82f, h * 0.07f),
                        end = Offset(w * 0.68f, h * 0.12f),
                        strokeWidth = branchStroke,
                        color = warmAmber,
                        subBranchAngleDeg = 65f,
                        subBranchLength = subBranchLen
                    )
                    drawLeaf(
                        center = Offset(w * 0.71f, h * 0.11f),
                        size = leaf1Size,
                        color = leafGreen,
                        rotation = -34f
                    )
                    drawApple(
                        center = Offset(w * 0.83f, h * 0.17f),
                        size = apple1Size,
                        color = appleRed,
                        rotation = 12f
                    )
                    drawLeaf(
                        center = Offset(w * 0.88f, h * 0.14f),
                        size = leaf2Size,
                        color = deepGreen,
                        rotation = 40f
                    )

                    // 2. Mid-Left Orchard Silhouette: gentle orchard tree and foliage
                    drawTree(
                        base = Offset(w * 0.08f, h * 0.54f),
                        height = treeHeight,
                        crownWidth = treeCrown,
                        color = deepGreen,
                        rotation = 6f
                    )
                    drawLeaf(
                        center = Offset(w * 0.18f, h * 0.46f),
                        size = leaf3Size,
                        color = leafGreen,
                        rotation = 52f
                    )

                    // 3. Lower-Left Harvest Depth: deep apple with subtle overlapping cream leaf
                    drawApple(
                        center = Offset(w * 0.16f, h * 0.67f),
                        size = apple2Size,
                        color = deepAppleRed,
                        rotation = -16f
                    )
                    drawLeaf(
                        center = Offset(w * 0.22f, h * 0.69f),
                        size = leaf4Size,
                        color = softCream,
                        rotation = -60f
                    )

                    // 4. Lower-Right Harvest Accent: small apple with warm amber leaf
                    drawApple(
                        center = Offset(w * 0.86f, h * 0.81f),
                        size = apple3Size,
                        color = appleRed,
                        rotation = 10f
                    )
                    drawLeaf(
                        center = Offset(w * 0.81f, h * 0.83f),
                        size = leaf5Size,
                        color = warmAmber,
                        rotation = -24f
                    )
                }
            }
    )
}

/**
 * Reusable organic apple silhouette drawing helper with dual-cheek lobes, tapered base, and curved stem.
 */
private fun DrawScope.drawApple(
    center: Offset,
    size: Float,
    color: Color,
    rotation: Float = 0f
) {
    rotate(rotation, center) {
        val r = size * 0.42f

        // Two soft overlapping cheek lobes for the organic apple shape
        drawCircle(
            color = color,
            radius = r,
            center = center + Offset(-r * 0.35f, 0f)
        )
        drawCircle(
            color = color,
            radius = r,
            center = center + Offset(r * 0.35f, 0f)
        )

        // Lower body oval to form the gently tapered apple base
        drawOval(
            color = color,
            topLeft = Offset(center.x - r * 0.92f, center.y - r * 0.10f),
            size = Size(r * 1.84f, r * 1.32f)
        )

        // Subtle curved stem at the top cleft
        val stemPath = Path().apply {
            moveTo(center.x, center.y - r * 0.72f)
            quadraticBezierTo(
                center.x + r * 0.22f, center.y - r * 1.15f,
                center.x + r * 0.38f, center.y - r * 1.30f
            )
        }
        drawPath(
            path = stemPath,
            color = color.copy(alpha = (color.alpha * 0.90f).coerceAtMost(1f)),
            style = Stroke(width = (size * 0.045f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Reusable organic leaf silhouette drawing helper with curved contours and central vein.
 */
private fun DrawScope.drawLeaf(
    center: Offset,
    size: Float,
    color: Color,
    rotation: Float = 0f
) {
    rotate(rotation, center) {
        val path = Path().apply {
            moveTo(center.x, center.y - size * 0.5f)
            quadraticBezierTo(
                center.x + size * 0.52f,
                center.y - size * 0.08f,
                center.x,
                center.y + size * 0.5f
            )
            quadraticBezierTo(
                center.x - size * 0.52f,
                center.y - size * 0.08f,
                center.x,
                center.y - size * 0.5f
            )
            close()
        }
        drawPath(path, color)

        // Delicate organic center vein line
        val veinPath = Path().apply {
            moveTo(center.x, center.y - size * 0.40f)
            quadraticBezierTo(
                center.x + size * 0.03f, center.y,
                center.x, center.y + size * 0.40f
            )
        }
        drawPath(
            path = veinPath,
            color = color.copy(alpha = (color.alpha * 0.65f).coerceAtMost(1f)),
            style = Stroke(width = (size * 0.032f).coerceAtLeast(1f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Reusable organic branch silhouette drawing helper with optional secondary offshoot.
 */
private fun DrawScope.drawBranch(
    start: Offset,
    controlPoint: Offset,
    end: Offset,
    strokeWidth: Float,
    color: Color,
    subBranchAngleDeg: Float = 0f,
    subBranchLength: Float = 0f
) {
    val branchPath = Path().apply {
        moveTo(start.x, start.y)
        quadraticBezierTo(controlPoint.x, controlPoint.y, end.x, end.y)
    }
    drawPath(
        path = branchPath,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )

    if (subBranchLength > 0f) {
        val midX = 0.25f * start.x + 0.5f * controlPoint.x + 0.25f * end.x
        val midY = 0.25f * start.y + 0.5f * controlPoint.y + 0.25f * end.y
        val rad = Math.toRadians(subBranchAngleDeg.toDouble())
        val subEnd = Offset(
            midX + (Math.cos(rad) * subBranchLength).toFloat(),
            midY + (Math.sin(rad) * subBranchLength).toFloat()
        )
        val subControl = Offset(
            midX + (Math.cos(rad - 0.25) * subBranchLength * 0.55f).toFloat(),
            midY + (Math.sin(rad - 0.25) * subBranchLength * 0.55f).toFloat()
        )
        val subPath = Path().apply {
            moveTo(midX, midY)
            quadraticBezierTo(subControl.x, subControl.y, subEnd.x, subEnd.y)
        }
        drawPath(
            path = subPath,
            color = color.copy(alpha = (color.alpha * 0.85f).coerceAtMost(1f)),
            style = Stroke(width = (strokeWidth * 0.65f).coerceAtLeast(1f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Reusable organic orchard tree silhouette drawing helper with trunk and soft canopy lobes.
 */
private fun DrawScope.drawTree(
    base: Offset,
    height: Float,
    crownWidth: Float,
    color: Color,
    rotation: Float = 0f
) {
    rotate(rotation, base) {
        // Slender organic orchard trunk
        val trunkPath = Path().apply {
            moveTo(base.x - crownWidth * 0.06f, base.y)
            quadraticBezierTo(
                base.x - crownWidth * 0.03f, base.y - height * 0.45f,
                base.x, base.y - height * 0.85f
            )
            lineTo(base.x + crownWidth * 0.03f, base.y - height * 0.85f)
            quadraticBezierTo(
                base.x + crownWidth * 0.05f, base.y - height * 0.45f,
                base.x + crownWidth * 0.06f, base.y
            )
            close()
        }
        drawPath(trunkPath, color.copy(alpha = (color.alpha * 0.90f).coerceAtMost(1f)))

        // Organic orchard canopy lobes
        val crownCenter = Offset(base.x, base.y - height * 0.72f)
        val crownR = crownWidth * 0.38f
        drawOval(
            color = color,
            topLeft = Offset(crownCenter.x - crownR * 1.05f, crownCenter.y - crownR * 0.75f),
            size = Size(crownR * 2.1f, crownR * 1.5f)
        )
        drawCircle(
            color = color.copy(alpha = (color.alpha * 0.85f).coerceAtMost(1f)),
            radius = crownR * 0.72f,
            center = crownCenter + Offset(-crownR * 0.42f, -crownR * 0.22f)
        )
        drawCircle(
            color = color.copy(alpha = (color.alpha * 0.85f).coerceAtMost(1f)),
            radius = crownR * 0.68f,
            center = crownCenter + Offset(crownR * 0.42f, -crownR * 0.18f)
        )
    }
}


@Composable
private fun Modifier.formLiquidGlassContainer(
    shape: CornerBasedShape = appCardShape(),
    backdrop: LayerBackdrop?,
    hazeState: HazeState?,
    isDark: Boolean
): Modifier {
    val container = MaterialTheme.colorScheme.surface
    return this
        .clip(shape)
        .liquidGlassNav(shape = shape, backdrop = backdrop)
        .then(
            if (backdrop == null || !isGlassSupported()) {
                if (hazeState != null) {
                    Modifier.hazeEffect(state = hazeState, style = HazeMaterials.regular(container))
                } else {
                    Modifier.background(
                        if (isDark) Color(0xFF16181D).copy(alpha = 0.70f) else Color(0xFFF8FAFC).copy(alpha = 0.85f),
                        shape
                    )
                }
            } else {
                Modifier
            }
        )
        .border(
            width = 0.8.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (!isDark) 0.45f else 0.28f),
                    Color.White.copy(alpha = if (!isDark) 0.20f else 0.10f)
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            ),
            shape = shape
        )
        .drawWithContent {
            drawContent()
            val w = size.width
            val h = size.height
            val cornerRadiusPx = shape.topStart.toPx(size, this)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.35f else 0.55f),
                        Color.White.copy(alpha = if (isDark) 0.08f else 0.16f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = minOf(h * 0.25f, 100.dp.toPx())
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = 1.dp.toPx())
            )
        }
}

@Composable
private fun FormSectionGlassCard (
    backdrop: LayerBackdrop?,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = appCardShape(),
    hazeState: HazeState? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .formLiquidGlassContainer(
                shape = shape,
                backdrop = backdrop,
                hazeState = hazeState,
                isDark = isDark
            )
            .iosPressScale(scaleDown = 0.992f)
            .waterDropRipple(shape = shape)
    ) {
        val sectionFieldSpec = FieldGlassSpec(backdrop, hazeState, isDark)
        CompositionLocalProvider(
            LocalFieldGlassSpec provides sectionFieldSpec
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
private fun FormFieldDivider(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
}
