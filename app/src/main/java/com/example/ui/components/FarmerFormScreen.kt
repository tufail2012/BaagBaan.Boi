package com.example.ui.components
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.CornerBasedShape
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.HazeMaterials

import android.content.Context
import androidx.compose.material3.LocalTextStyle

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
import com.kyant.backdrop.backdrops.LayerBackdrop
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import com.example.ui.components.backdrop.backdrops.layerBackdrop as navGlassLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberNavGlassBackdrop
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
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.window.Dialog
import com.example.util.ReceiptData
import com.example.util.ReceiptGenerator
import com.example.ui.CropViewModel
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.ui.theme.getAppDimBackgroundColor
import com.example.ui.theme.getSectionAccentColor
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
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
    val coroutineScope = rememberCoroutineScope()

    var multiplePhoneNumbers by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    var selectedContactNameForDialog by remember { mutableStateOf<String?>(null) }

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

            // Populate Farmer Name into ViewModel
            if (!displayName.isNullOrBlank()) {
                viewModel.farmerName.value = displayName!!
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
    val selectedService by viewModel.selectedService.collectAsState()
    val effectiveCategory = pageCategory.ifBlank { selectedService }
    val selectedPruningSubTab by viewModel.selectedPruningSubTab.collectAsState()
    val selectedRootstockSubTab by viewModel.selectedRootstockSubTab.collectAsState()
    val selectedGenevaOption by viewModel.selectedGenevaOption.collectAsState()
    val varietyLines by viewModel.varietyLines.collectAsState()
    val allRecords by viewModel.allRecords.collectAsState()
    val gardenPlanningEntries by remember { com.example.data.AppDatabase.getDatabase(context).gardenPlanningDao().getAllEntries() }.collectAsState(initial = emptyList())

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

    var ambientScrollOffset by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (!lazyListState.isScrollInProgress) {
            ambientScrollOffset = lazyListState.firstVisibleItemIndex * 260f + lazyListState.firstVisibleItemScrollOffset
        }
    }
    // Scroll haptic feedback explicitly disabled for FarmerFormScreen per performance and haptic directives

    LaunchedEffect(selectedService, selectedPruningSubTab, selectedRootstockSubTab, selectedGenevaOption) {
        lazyListState.scrollToItem(0)
        ambientScrollOffset = 0f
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
                            if (selectedRootstockSubTab.startsWith("Geneva") && selectedGenevaOption != null) {
                                record.rootstock.contains(selectedGenevaOption!!, ignoreCase = true)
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
        val isImeVisible = WindowInsets.ime.getBottom(density) > 0
        val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val handleStickySave: () -> Unit = {
            val cleanDigits = contactNumber.replace("[^0-9]".toRegex(), "")
            when {
                serialNumber.isBlank() -> {
                    Toast.makeText(context, "Please enter and save a Serial Number", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("serial_number_field")
                }
                farmerName.isBlank() -> {
                    Toast.makeText(context, "Please enter Farmer Name", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("section_farmer_details")
                }
                farmerAddress.isBlank() -> {
                    Toast.makeText(context, "Please enter Farmer Address", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("section_farmer_details")
                }
                cleanDigits.length < 10 -> {
                    Toast.makeText(context, "Please enter a valid Contact Number", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("section_farmer_details")
                }
                !specsComplete -> {
                    Toast.makeText(context, "Please complete specification details", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("section_crop_specification")
                }
                !pricingComplete -> {
                    Toast.makeText(context, "Please enter quantity and unit price", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("section_pricing_details")
                }
                !datesComplete -> {
                    Toast.makeText(context, "Please enter Booking Date", Toast.LENGTH_SHORT).show()
                    scrollToSectionKey("section_schedule_dates")
                }
                else -> viewModel.saveRecord()
            }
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

        val matteCanvasBg = matteStudioCanvasColor(isDark = isDark, isAmoled = isAmoled)
        val newEntryGlassEnabled = isNewEntryLiquidGlassEnabled()
        val newEntryAmbientBackdrop = rememberLayerBackdrop(
            onDraw = {
                drawRect(matteCanvasBg)
                drawContent()
            }
        )
        val newEntryPageBackdrop = rememberLayerBackdrop(
            onDraw = {
                drawRect(matteCanvasBg)
                drawContent()
            }
        )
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(matteCanvasBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(matteCanvasBg)
                    .layerBackdrop(newEntryPageBackdrop)
            ) {
                if (newEntryGlassEnabled) {
                    val secondaryTint = com.example.ui.theme.LocalAppPalette.current.getSecondary(isDark = isDark, isAmoled = isAmoled)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(newEntryAmbientBackdrop)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        formAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f),
                                        secondaryTint.copy(alpha = if (isDark || isAmoled) 0.12f else 0.08f),
                                        matteCanvasBg
                                    )
                                )
                            )
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = formAccent.copy(alpha = if (isDark || isAmoled) 0.26f else 0.18f),
                                radius = size.minDimension * 0.48f,
                                center = Offset(size.width * 0.18f, size.height * 0.16f)
                            )
                            drawCircle(
                                color = secondaryTint.copy(alpha = if (isDark || isAmoled) 0.22f else 0.15f),
                                radius = size.minDimension * 0.44f,
                                center = Offset(size.width * 0.86f, size.height * 0.48f)
                            )
                            drawCircle(
                                color = formAccent.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f),
                                radius = size.minDimension * 0.40f,
                                center = Offset(size.width * 0.30f, size.height * 0.84f)
                            )
                        }
                    }
                }
            CompositionLocalProvider(
                LocalMatteStudioForm provides true,
                LocalNewEntryGlassBackdrop provides (if (newEntryGlassEnabled) newEntryAmbientBackdrop else null),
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
                        androidx.compose.foundation.lazy.LazyListState(
                            firstVisibleItemIndex = lazyListState.firstVisibleItemIndex,
                            firstVisibleItemScrollOffset = lazyListState.firstVisibleItemScrollOffset
                        )
                    }
                    val effectiveListState = if (targetKey == subTabTransitionKey) lazyListState else exitingListState

                    LazyColumn(
                        state = effectiveListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .imePadding(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberScrollUnderHeaderTopPadding() + floatingControlsHeightDp + 6.dp,
                            bottom = 186.dp + navBarBottomPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

            // Hero Live Booking Pass Card (Serial Number + Progress + Summary Strip + Clear)
            item(key = "serial_number_field") {
                Studio2LiveBookingPassCard(
                    serviceName = serviceType.ifBlank { selectedService },
                    serviceIcon = serviceTabIcon,
                    serialNumber = serialNumber,
                    onSerialNumberChange = { viewModel.updateSerialNumber(it) },
                    isSerialLocked = isSerialLocked,
                    onSaveSerial = {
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
                    onNewSerial = { viewModel.generateNewSerialNumber() },
                    isEditing = isEditing,
                    hasAnyInput = hasAnyInput,
                    onClearConfirmed = { viewModel.resetForm() },
                    completedSections = completedRequiredCount,
                    totalSections = totalRequiredCount,
                    totalAmount = totalPayment,
                    paidAmount = paidAmountNum,
                    dueAmount = remainingBalance,
                    qtyDisplayText = if (qtyNum > 0) qtyNum.toString() else "—",
                    accentColor = formAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop,
                    serialInputTestTag = "serial_number_input",
                    placeholderText = "Type serial (e.g. LP-1001)"
                )
            }

            // Interactive Section Jump Stepper
            item(key = "section_jump_stepper") {
                StudioSectionJumpStepper(
                    sections = jumpSections,
                    accentColor = formAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onJumpTo = { section -> scrollToSectionKey(section.itemKey) }
                )
            }

            // Section 1: FARMER DETAILS
            item(key = "section_farmer_details") {
                Studio2SectionCard(
                    sectionNumber = "01",
                    title = "Farmer Details",
                    badgeState = if (farmerComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

                    // Farmer Name
                    val farmerNameField = @Composable {
                        val farmerNameIcon = Icons.Default.Person
                        val farmerNameFieldAccent = iconTileColor(farmerNameIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = farmerNameIcon,
                            keystrokeTick = farmerName.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = farmerName,
                                onValueChange = { viewModel.farmerName.value = capitalizeWordsNaturally(it) },
                                label = { Text("Farmer Name *") },
                                placeholder = { Text("e.g. Mohammad Abdullah") },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = AppDefaultWordKeyboardOptions,
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = farmerName,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = farmerNameFieldAccent)
                                    .kineticKeystrokePulse(textLength = farmerName.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("farmer_name_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }
                    }

                    // Farmer Address
                    val farmerAddressField = @Composable {
                        val farmerAddressIcon = Icons.Default.LocationOn
                        val farmerAddressFieldAccent = iconTileColor(farmerAddressIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = farmerAddressIcon,
                            keystrokeTick = farmerAddress.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = farmerAddress,
                                onValueChange = { viewModel.farmerAddress.value = capitalizeWordsNaturally(it) },
                                label = { Text("Farmer Address *") },
                                placeholder = { Text("e.g. Village Green Valley, Sector 4") },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = AppDefaultWordKeyboardOptions,
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = farmerAddress,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = farmerAddressFieldAccent)
                                    .kineticKeystrokePulse(textLength = farmerAddress.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("farmer_address_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }
                    }

                    // Contact Number
                    val contactNumberField = @Composable {
                        val contactIcon = Icons.Default.Phone
                        val contactFieldAccent = iconTileColor(contactIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = contactIcon,
                            keystrokeTick = contactTextFieldValue.text.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = contactTextFieldValue,
                                onValueChange = { newValue ->
                                    val rawText = newValue.text

                                    // Extract digits typed after "+91 " prefix or from user input
                                    var cleanDigits = if (rawText.startsWith(prefix)) {
                                        rawText.substring(prefix.length).filter { it.isDigit() }
                                    } else {
                                        // If user tried to delete or backspace into "+91 "
                                        rawText.removePrefix("+91").removePrefix("+").filter { it.isDigit() }
                                    }

                                    if (cleanDigits.length > 10) {
                                        cleanDigits = cleanDigits.take(10)
                                    }

                                    val formattedText = prefix + cleanDigits

                                    // Prevent cursor from going before "+91 "
                                    val targetSelStart = maxOf(prefix.length, minOf(newValue.selection.start, formattedText.length))
                                    val targetSelEnd = maxOf(prefix.length, minOf(newValue.selection.end, formattedText.length))

                                    val updatedValue = TextFieldValue(
                                        text = formattedText,
                                        selection = TextRange(targetSelStart, targetSelEnd)
                                    )

                                    contactTextFieldValue = updatedValue
                                    viewModel.contactNumber.value = formattedText
                                },
                                label = { Text("Contact Number *") },
                                placeholder = { Text("e.g. 9876543210") },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = contactTextFieldValue.text,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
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
                                            contentDescription = "Contact Picker",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = contactFieldAccent)
                                    .kineticKeystrokePulse(textLength = contactTextFieldValue.text.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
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
                                    }
                                    .testTag("contact_number_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }
                    }

                    if (farmerName.isBlank() && !isEditing && repeatFarmers.isNotEmpty()) {
                        RepeatFarmerQuickFillRow(
                            farmers = repeatFarmers,
                            accentColor = formAccent,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onSelect = { farmer ->
                                viewModel.farmerName.value = farmer.name
                                if (farmer.phone.isNotBlank()) {
                                    viewModel.contactNumber.value = formatPhoneNumber(farmer.phone)
                                }
                                if (farmer.address.isNotBlank()) {
                                    viewModel.farmerAddress.value = farmer.address
                                }
                                if (farmer.location.isNotBlank()) {
                                    viewModel.location.value = farmer.location
                                }
                            }
                        )
                    }

                    if (isLocalPlants) {
                        // fieldGlass() already draws the rim border on each field,
                        // so no extra outline wrapper here (it caused a double line).
                        farmerNameField()
                        farmerAddressField()
                        if (farmerAddress.isBlank() && frequentVillages.isNotEmpty()) {
                            FrequentVillageQuickChipsRow(
                                villages = frequentVillages,
                                accentColor = formAccent,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onSelect = { village -> viewModel.farmerAddress.value = village }
                            )
                        }
                        contactNumberField()
                    } else {
                        farmerNameField()
                        FormFieldDivider(isDark = isDark)
                        farmerAddressField()
                        if (farmerAddress.isBlank() && frequentVillages.isNotEmpty()) {
                            FrequentVillageQuickChipsRow(
                                villages = frequentVillages,
                                accentColor = formAccent,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onSelect = { village -> viewModel.farmerAddress.value = village }
                            )
                        }
                        FormFieldDivider(isDark = isDark)
                        contactNumberField()
                    }
        }
            }

            // Existing Bookings Lookup Section
            if (matchingPreviousBookings.isNotEmpty()) {
                item(key = "existing_bookings_lookup") {
                    // Existing Booking(s) Lookup Result Section (Shared Component)
        ExistingBookingsLookupSection(
            matchingBookings = matchingPreviousBookings,
            isDark = isDark
        )
                }
            }

            // Section 2: CROP / PLANT / SITE VISIT SPECIFICATION
            item(key = "section_crop_specification") {
                val specSectionTitle = when {
                    isImportedPlants -> "Imported Plants Specs"
                    isImportedRootstocks -> "Rootstock Specifications"
                    isSiteVisit -> "Site Visit Specifications"
                    isPruning -> "Pruning Specifications"
                    else -> "Plant Specifications"
                }
                Studio2SectionCard(
                    sectionNumber = "02",
                    title = specSectionTitle,
                    badgeState = if (specsComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

                    if (isMultiVarietyApplicable && varietyLines.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Booking Varieties (${varietyLines.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(
                        onClick = { viewModel.clearVarietyLines() },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Switch to Single", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }

                varietyLines.forEachIndexed { index, line ->
                    if (index > 0) {
                        FormFieldDivider(isDark = isDark)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f))
                            .border(0.5.dp, if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Item #${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (varietyLines.size > 1) {
                                    IconButton(
                                        onClick = { viewModel.removeVarietyLine(index) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Remove Item",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // Variety Name
                            val varietyLineIcon = if (isImportedRootstocks) Icons.Default.Spa else Icons.Outlined.LocalFlorist
                            val varietyLineFieldAccent = iconTileColor(varietyLineIcon, formAccent, isDark)
                            StudioIconInputRow(
                                icon = varietyLineIcon,
                                keystrokeTick = line.variety.length,
                                isDark = isDark,
                                isAmoled = isAmoled
                            ) {
                                TextField(
                                    value = line.variety,
                                    onValueChange = { newName ->
                                        viewModel.updateVarietyLine(
                                            index,
                                            line.copy(variety = capitalizeWordsNaturally(newName))
                                        )
                                    },
                                    label = { Text(if (isImportedRootstocks) "Rootstock *" else "Variety Name *") },
                                    placeholder = { Text(if (isImportedRootstocks) "e.g. M9, MM106" else "e.g. Gala Apple, Red Delicious") },
                                    shape = CLAY_FIELD_SHAPE,
                                    singleLine = true,
                                    keyboardOptions = AppDefaultWordKeyboardOptions,
                                    visualTransformation = rememberKineticTypingTransformation(
                                        text = line.variety,
                                        accentColor = kineticAccent,
                                        baseTextColor = kineticTextColor
                                    ),
                                    leadingIcon = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = varietyLineFieldAccent)
                                        .kineticKeystrokePulse(textLength = line.variety.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                        .bringIntoViewOnFocus()
                                        .testTag("variety_line_name_${index}"),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                )
                            }

                            // Rootstock & Feathers (Full-Width Stacked)
                            if (!isImportedRootstocks) {
                                val lineRootstockIcon = Icons.Default.Spa
                                val lineRootstockFieldAccent = iconTileColor(lineRootstockIcon, formAccent, isDark)
                                StudioIconInputRow(
                                    icon = lineRootstockIcon,
                                    isCompact = false,
                                    keystrokeTick = line.rootstock.length,
                                    isDark = isDark,
                                    isAmoled = isAmoled
                                ) {
                                    TextField(
                                        value = line.rootstock,
                                        onValueChange = { newRoot ->
                                            viewModel.updateVarietyLine(
                                                index,
                                                line.copy(rootstock = capitalizeWordsNaturally(newRoot))
                                            )
                                        },
                                        label = { Text("Rootstock", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                        placeholder = { Text("e.g. M9, MM106", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                        shape = CLAY_FIELD_SHAPE,
                                        singleLine = true,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        visualTransformation = rememberKineticTypingTransformation(
                                            text = line.rootstock,
                                            accentColor = kineticAccent,
                                            baseTextColor = kineticTextColor
                                        ),
                                        leadingIcon = null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = lineRootstockFieldAccent)
                                            .kineticKeystrokePulse(textLength = line.rootstock.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                            .bringIntoViewOnFocus()
                                            .testTag("variety_line_rootstock_${index}"),
                                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                    )
                                }

                                val lineFeathersIcon = Icons.Default.Nature
                                val lineFeathersFieldAccent = iconTileColor(lineFeathersIcon, formAccent, isDark)
                                StudioIconInputRow(
                                    icon = lineFeathersIcon,
                                    isCompact = false,
                                    keystrokeTick = line.feathers.length,
                                    isDark = isDark,
                                    isAmoled = isAmoled
                                ) {
                                    TextField(
                                        value = line.feathers,
                                        onValueChange = { newF ->
                                            viewModel.updateVarietyLine(index, line.copy(feathers = newF))
                                        },
                                        label = { Text("Feathers", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                        placeholder = { Text("e.g. 3, 3F, 5A, 2-3", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                        shape = CLAY_FIELD_SHAPE,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            capitalization = KeyboardCapitalization.Characters
                                        ),
                                        visualTransformation = rememberKineticTypingTransformation(
                                            text = line.feathers,
                                            accentColor = kineticAccent,
                                            baseTextColor = kineticTextColor
                                        ),
                                        leadingIcon = null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = lineFeathersFieldAccent)
                                            .kineticKeystrokePulse(textLength = line.feathers.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                            .bringIntoViewOnFocus()
                                            .testTag("variety_line_feathers_${index}"),
                                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                    )
                                }
                            }

                            // Quantity (Full-Width)
                            val lineQtyIcon = Icons.Default.FormatListNumbered
                            val lineQtyFieldAccent = iconTileColor(lineQtyIcon, formAccent, isDark)
                            val lineQtyText = if (line.quantity == 0) "" else line.quantity.toString()
                            StudioIconInputRow(
                                icon = lineQtyIcon,
                                isCompact = false,
                                keystrokeTick = lineQtyText.length,
                                isDark = isDark,
                                isAmoled = isAmoled
                            ) {
                                TextField(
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
                                    label = { Text("Quantity *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    placeholder = { Text("Enter quantity", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    shape = CLAY_FIELD_SHAPE,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    visualTransformation = rememberKineticTypingTransformation(
                                        text = lineQtyText,
                                        accentColor = kineticAccent,
                                        baseTextColor = kineticTextColor
                                    ),
                                    leadingIcon = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = lineQtyFieldAccent)
                                        .kineticKeystrokePulse(textLength = lineQtyText.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                        .bringIntoViewOnFocus()
                                        .testTag("variety_line_qty_${index}"),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                )
                            }

                            // Unit Price / Rate (Full-Width)
                            val linePriceIcon = Icons.Default.CurrencyRupee
                            val linePriceFieldAccent = iconTileColor(linePriceIcon, formAccent, isDark)
                            val linePriceText = if (line.unitPrice == 0.0) "" else (if (line.unitPrice % 1.0 == 0.0) line.unitPrice.toInt().toString() else line.unitPrice.toString())
                            StudioIconInputRow(
                                icon = linePriceIcon,
                                isCompact = false,
                                keystrokeTick = linePriceText.length,
                                isDark = isDark,
                                isAmoled = isAmoled
                            ) {
                                TextField(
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
                                    label = { Text("Rate (₹) *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    placeholder = { Text("Enter price", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    shape = CLAY_FIELD_SHAPE,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    visualTransformation = rememberKineticTypingTransformation(
                                        text = linePriceText,
                                        accentColor = kineticAccent,
                                        baseTextColor = kineticTextColor
                                    ),
                                    leadingIcon = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = linePriceFieldAccent)
                                        .kineticKeystrokePulse(textLength = linePriceText.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                        .bringIntoViewOnFocus()
                                        .testTag("variety_line_price_${index}"),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                )
                            }

                            // Subtotal
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                val lineQty = if (line.quantity > 0) line.quantity else line.totalPlants
                                Text(
                                    text = "Subtotal: ₹${(lineQty * line.unitPrice).toInt()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                FormFieldDivider(isDark = isDark)

                Button(
                    onClick = { viewModel.addVarietyLine() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("add_another_variety_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ Add Another Variety",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            } else {
                if (isSiteVisit) {
                    // 1. Visit Date
                    val visitDateIcon = Icons.Default.CalendarToday
                    val visitDateFieldAccent = iconTileColor(visitDateIcon, formAccent, isDark)
                    StudioIconInputRow(
                        icon = visitDateIcon,
                        keystrokeTick = visitDateTFV.text.length,
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        TextField(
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
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            label = { Text("Visit Date *") },
                            placeholder = { Text("DD/MM/YYYY") },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = rememberKineticTypingTransformation(
                                text = visitDateTFV.text,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor,
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                            ),
                            leadingIcon = null,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        showDatePicker(visitDate) {
                                            viewModel.visitDate.value = it
                                            visitDateTFV = TextFieldValue(text = it, selection = TextRange(it.length))
                                        }
                                    },
                                    modifier = Modifier.testTag("visit_date_picker_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = visitDateIcon,
                                        contentDescription = "Select Visit Date",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = visitDateFieldAccent)
                                .kineticKeystrokePulse(textLength = visitDateTFV.text.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("visit_date_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )
                    }

                    FormFieldDivider(isDark = isDark)

                    // 2. Soil Health Observations
                    val soilHealthIcon = Icons.Default.Landscape
                    val soilHealthFieldAccent = iconTileColor(soilHealthIcon, formAccent, isDark)
                    StudioIconInputRow(
                        icon = soilHealthIcon,
                        keystrokeTick = soilHealthObservations.length,
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        TextField(
                            value = soilHealthObservations,
                            onValueChange = { viewModel.soilHealthObservations.value = it },
                            label = { Text("Soil Health Observations") },
                            placeholder = { Text("e.g. Moisture, pH, texture") },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = false,
                            maxLines = 3,
                            visualTransformation = rememberKineticTypingTransformation(
                                text = soilHealthObservations,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor
                            ),
                            leadingIcon = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = soilHealthFieldAccent)
                                .kineticKeystrokePulse(textLength = soilHealthObservations.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("soil_health_observations_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )
                    }

                    FormFieldDivider(isDark = isDark)

                    // 3. Plant Health Observations
                    val plantHealthIcon = Icons.Default.HealthAndSafety
                    val plantHealthFieldAccent = iconTileColor(plantHealthIcon, formAccent, isDark)
                    StudioIconInputRow(
                        icon = plantHealthIcon,
                        keystrokeTick = plantHealthObservations.length,
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        TextField(
                            value = plantHealthObservations,
                            onValueChange = { viewModel.plantHealthObservations.value = it },
                            label = { Text("Plant Health Observations") },
                            placeholder = { Text("e.g. Pests, diseases, growth") },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = false,
                            maxLines = 3,
                            visualTransformation = rememberKineticTypingTransformation(
                                text = plantHealthObservations,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor
                            ),
                            leadingIcon = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = plantHealthFieldAccent)
                                .kineticKeystrokePulse(textLength = plantHealthObservations.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("plant_health_observations_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )
                    }

                    FormFieldDivider(isDark = isDark)

                    // 4. Orchard/Site Location
                    val siteLocationIcon = Icons.Default.Place
                    val siteLocationFieldAccent = iconTileColor(siteLocationIcon, formAccent, isDark)
                    StudioIconInputRow(
                        icon = siteLocationIcon,
                        keystrokeTick = location.length,
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        TextField(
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
                            label = { Text("Orchard/Site Location *") },
                            placeholder = { Text("e.g. Block A, North Field or Maps link") },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.None,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            visualTransformation = rememberKineticTypingTransformation(
                                text = location,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor
                            ),
                            leadingIcon = null,
                            trailingIcon = if (MapHelper.isGoogleMapsUrl(location)) {
                                {
                                    IconButton(
                                        onClick = {
                                            MapHelper.openGoogleMaps(context, location)
                                        }
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.OpenInNew,
                                            contentDescription = "Open in Google Maps",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = siteLocationFieldAccent)
                                .kineticKeystrokePulse(textLength = location.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("orchard_site_location_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )
                    }
                } else if (isPruning) {
                    // Orchard Location (Single field for Pruning Specification)
                    val orchardLocationIcon = Icons.Default.Place
                    val orchardLocationFieldAccent = iconTileColor(orchardLocationIcon, formAccent, isDark)
                    StudioIconInputRow(
                        icon = orchardLocationIcon,
                        keystrokeTick = location.length,
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        TextField(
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
                            label = { Text("Orchard Location *") },
                            placeholder = { Text("e.g. Block A, North Field or Maps link") },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.None,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            visualTransformation = rememberKineticTypingTransformation(
                                text = location,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor
                            ),
                            leadingIcon = null,
                            trailingIcon = if (MapHelper.isGoogleMapsUrl(location)) {
                                {
                                    IconButton(
                                        onClick = {
                                            MapHelper.openGoogleMaps(context, location)
                                        }
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.OpenInNew,
                                            contentDescription = "Open in Google Maps",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = orchardLocationFieldAccent)
                                .kineticKeystrokePulse(textLength = location.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("orchard_location_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )
                    }
                } else {
                    // 1. Plant Variety (Removed for Imported Rootstocks)
                    if (!isImportedRootstocks) {
                        val plantVarietyIcon = Icons.Outlined.LocalFlorist
                        val plantVarietyFieldAccent = iconTileColor(plantVarietyIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = plantVarietyIcon,
                            keystrokeTick = plantVariety.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = plantVariety,
                                onValueChange = { viewModel.plantVariety.value = capitalizeWordsNaturally(it) },
                                label = { Text("Plant Variety *") },
                                placeholder = { Text("Type plant variety (e.g. Gala Apple, Cherry, Wheat)") },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = AppDefaultWordKeyboardOptions,
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = plantVariety,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = plantVarietyFieldAccent)
                                    .kineticKeystrokePulse(textLength = plantVariety.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("plant_variety_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }
                    }

                    // 2. Local Plants: Rootstock, Feathers, Sapling Age (Full-Width Stacked)
                    if (!isImportedPlants && !isImportedRootstocks) {
                        FormFieldDivider(isDark = isDark)

                        val localRootstockIcon = Icons.Default.Spa
                        val localRootstockFieldAccent = iconTileColor(localRootstockIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = localRootstockIcon,
                            isCompact = false,
                            keystrokeTick = rootstock.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = rootstock,
                                onValueChange = { viewModel.rootstock.value = capitalizeWordsNaturally(it) },
                                label = { Text("Rootstock *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. M9, MM106", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = AppDefaultWordKeyboardOptions,
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = rootstock,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = localRootstockFieldAccent)
                                    .kineticKeystrokePulse(textLength = rootstock.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("rootstock_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        val localFeathersIcon = Icons.Default.Nature
                        val localFeathersFieldAccent = iconTileColor(localFeathersIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = localFeathersIcon,
                            isCompact = false,
                            keystrokeTick = feathers.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = feathers,
                                onValueChange = { viewModel.feathers.value = it },
                                label = { Text("Feathers", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. 3, 3F, 5A, 2-3", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    capitalization = KeyboardCapitalization.Characters
                                ),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = feathers,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = localFeathersFieldAccent)
                                    .kineticKeystrokePulse(textLength = feathers.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("feathers_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        // Sapling Age
                        var saplingAgeAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                        val localSaplingAgeIcon = Icons.Default.HourglassTop
                        val localSaplingAgeFieldAccent = iconTileColor(localSaplingAgeIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = localSaplingAgeIcon,
                            isCompact = false,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { saplingAgeMenuExpanded = true }
                            ) {
                                TextField(
                                    value = healthStage.ifBlank { "1 Year" },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Sapling Age *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    shape = CLAY_FIELD_SHAPE,
                                    singleLine = true,
                                    leadingIcon = null,
                                    trailingIcon = {
                                        IconButton(onClick = { saplingAgeMenuExpanded = true }) {
                                            ThemedIcon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .onGloballyPositioned { saplingAgeAnchorBounds = it.boundsInWindow() }
                                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = localSaplingAgeFieldAccent)
                                        .clickable { saplingAgeMenuExpanded = true }
                                        .testTag("sapling_age_dropdown"),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                )

                                MorphPopupMenu(
                                    expanded = saplingAgeMenuExpanded,
                                    anchorBounds = saplingAgeAnchorBounds,
                                    onDismissRequest = { saplingAgeMenuExpanded = false }
                                ) {
                                    saplingAgeOptions.forEach { age ->
                                        DropdownMenuItem(
                                            text = { Text(age) },
                                            onClick = {
                                                viewModel.healthStage.value = age
                                                saplingAgeMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else if (isImportedPlants) {
                        FormFieldDivider(isDark = isDark)

                        // Imported Plants: Rootstock (Full-Width)
                        val importedRootstockIcon = Icons.Default.Spa
                        val importedRootstockFieldAccent = iconTileColor(importedRootstockIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = importedRootstockIcon,
                            isCompact = false,
                            keystrokeTick = rootstock.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = rootstock,
                                onValueChange = { viewModel.rootstock.value = it },
                                label = { Text("Rootstock *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. M9, MM106", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = rootstock,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = importedRootstockFieldAccent)
                                    .kineticKeystrokePulse(textLength = rootstock.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("rootstock_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        // Imported Plants: Feathers (Full-Width)
                        val importedFeathersIcon = Icons.Default.Nature
                        val importedFeathersFieldAccent = iconTileColor(importedFeathersIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = importedFeathersIcon,
                            isCompact = false,
                            keystrokeTick = feathers.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = feathers,
                                onValueChange = { viewModel.feathers.value = it },
                                label = { Text("Feathers", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. 3, 3F, 5A, 2-3", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    capitalization = KeyboardCapitalization.Characters
                                ),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = feathers,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = importedFeathersFieldAccent)
                                    .kineticKeystrokePulse(textLength = feathers.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("feathers_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        // Country / Source of Import (Full-Width)
                        val importedCountryIcon = Icons.Default.Public
                        val importedCountryFieldAccent = iconTileColor(importedCountryIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = importedCountryIcon,
                            isCompact = false,
                            keystrokeTick = importCountry.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = importCountry,
                                onValueChange = { viewModel.importCountry.value = it },
                                label = { Text("Country / Source *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. Italy", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = importCountry,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = importedCountryFieldAccent)
                                    .kineticKeystrokePulse(textLength = importCountry.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("import_country_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        // Sapling Age (Full-Width)
                        var saplingAgeAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                        val importedSaplingAgeIcon = Icons.Default.HourglassTop
                        val importedSaplingAgeFieldAccent = iconTileColor(importedSaplingAgeIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = importedSaplingAgeIcon,
                            isCompact = false,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { saplingAgeAnchorBounds = it.boundsInWindow() }
                                    .clickable { saplingAgeMenuExpanded = true }
                            ) {
                                TextField(
                                    value = healthStage.ifBlank { "1 Year" },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Sapling Age *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    shape = CLAY_FIELD_SHAPE,
                                    singleLine = true,
                                    leadingIcon = null,
                                    trailingIcon = {
                                        IconButton(onClick = { saplingAgeMenuExpanded = true }) {
                                            ThemedIcon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = importedSaplingAgeFieldAccent)
                                        .clickable { saplingAgeMenuExpanded = true }
                                        .testTag("sapling_age_dropdown"),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                )

                                MorphPopupMenu(
                                    expanded = saplingAgeMenuExpanded,
                                    anchorBounds = saplingAgeAnchorBounds,
                                    onDismissRequest = { saplingAgeMenuExpanded = false }
                                ) {
                                    saplingAgeOptions.forEach { age ->
                                        DropdownMenuItem(
                                            text = { Text(age) },
                                            onClick = {
                                                viewModel.healthStage.value = age
                                                saplingAgeMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else if (isImportedRootstocks) {
                        // Imported Rootstocks: Rootstock (Full Width)
                        val rootstockOnlyIcon = Icons.Default.Spa
                        val rootstockOnlyFieldAccent = iconTileColor(rootstockOnlyIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = rootstockOnlyIcon,
                            isCompact = false,
                            keystrokeTick = rootstock.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = rootstock,
                                onValueChange = { viewModel.rootstock.value = it },
                                label = { Text("Rootstock *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("Type rootstock (e.g. M9, MM106, Seedling)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = rootstock,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootstockOnlyFieldAccent)
                                    .kineticKeystrokePulse(textLength = rootstock.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("rootstock_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        // Country / Source of Import (Full-Width)
                        val rootstockCountryIcon = Icons.Default.Public
                        val rootstockCountryFieldAccent = iconTileColor(rootstockCountryIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = rootstockCountryIcon,
                            isCompact = false,
                            keystrokeTick = importCountry.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = importCountry,
                                onValueChange = { viewModel.importCountry.value = it },
                                label = { Text("Country / Source *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. Italy", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = importCountry,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootstockCountryFieldAccent)
                                    .kineticKeystrokePulse(textLength = importCountry.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("import_country_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }

                        FormFieldDivider(isDark = isDark)

                        // Root Diameter (mm) (Full-Width)
                        val rootDiaIcon = Icons.Default.Straighten
                        val rootDiaFieldAccent = iconTileColor(rootDiaIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = rootDiaIcon,
                            isCompact = false,
                            keystrokeTick = rootDiameter.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = rootDiameter,
                                onValueChange = { viewModel.rootDiameter.value = it },
                                label = { Text("Root Dia (mm) *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                placeholder = { Text("e.g. 9-12 mm", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = rootDiameter,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootDiaFieldAccent)
                                    .kineticKeystrokePulse(textLength = rootDiameter.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("root_diameter_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }
                    }
                }

                if (isMultiVarietyApplicable) {
                    FormFieldDivider(isDark = isDark)

                    // Switch to Multi-Variety Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .flatSurface(textFieldShape, isDark)
                            .clickable {
                                viewModel.enableMultiVarietyForCurrentTab()
                            }
                            .testTag("add_multiple_varieties_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+ Add Multiple Varieties to this Booking",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
            }

            // Section 3: GRAFTING DETAILS (Only for Imported Rootstocks)
            if (isImportedRootstocks) {
                item(key = "section_grafting_details") {
                    Studio2SectionCard(
                        sectionNumber = "03",
                        title = "Grafting Details",
                        badgeState = if (graftingComplete) SectionBadgeState.COMPLETE else SectionBadgeState.OPTIONAL,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        backdrop = backdrop
                    ) {

                        // Scion Variety (Manual Text Field)
                val scionIcon = Icons.Default.Nature
                val scionFieldAccent = iconTileColor(scionIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = scionIcon,
                    keystrokeTick = scionVariety.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = scionVariety,
                        onValueChange = { viewModel.scionVariety.value = capitalizeWordsNaturally(it) },
                        label = { Text("Scion Variety") },
                        placeholder = { Text("Enter scion variety (e.g. Honeycrisp, Gala)") },
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        visualTransformation = rememberKineticTypingTransformation(
                            text = scionVariety,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = scionFieldAccent)
                            .kineticKeystrokePulse(textLength = scionVariety.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("scion_variety_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                    )
                }

                FormFieldDivider(isDark = isDark)

                var graftTypeMenuExpanded by remember { mutableStateOf(false) }
                var graftTypeAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                val graftTypeOptions = listOf("Bench Grafting", "Tongue Grafting", "T-Budding", "Chip Budding", "Cleft Grafting", "Whip & Tongue", "Bark Grafting")

                val graftTypeIcon = Icons.Default.ContentCut
                val graftTypeFieldAccent = iconTileColor(graftTypeIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = graftTypeIcon,
                    keystrokeTick = graftType.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { graftTypeAnchorBounds = it.boundsInWindow() }
                    ) {
                        TextField(
                            value = graftType,
                            onValueChange = { viewModel.graftType.value = capitalizeWordsNaturally(it) },
                            label = { Text("Graft Type") },
                            placeholder = { Text("Type or select graft type (e.g. Bench Grafting)") },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = true,
                            keyboardOptions = AppDefaultWordKeyboardOptions,
                            visualTransformation = rememberKineticTypingTransformation(
                                text = graftType,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor
                            ),
                            leadingIcon = null,
                            trailingIcon = {
                                IconButton(onClick = { graftTypeMenuExpanded = true }) {
                                    ThemedIcon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select Graft Type")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = graftTypeFieldAccent)
                                .kineticKeystrokePulse(textLength = graftType.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("graft_type_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )

                        MorphPopupMenu(
                            expanded = graftTypeMenuExpanded,
                            anchorBounds = graftTypeAnchorBounds,
                            onDismissRequest = { graftTypeMenuExpanded = false }
                        ) {
                            graftTypeOptions.forEach { typeOption ->
                                DropdownMenuItem(
                                    text = { Text(typeOption) },
                                    onClick = {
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

    // Section 4: PRICING & QUANTITY / PRICING & VISIT DETAILS
            item(key = "section_pricing_details") {
                val pillShape = textFieldShape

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

                Studio2SectionCard(
                    sectionNumber = if (isImportedRootstocks) "04" else "03",
                    title = if (isSiteVisit) "Pricing & Visit Details" else "Pricing & Quantity",
                    badgeState = if (pricingComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

                    if (isStockApplicable && matchedInventoryItem != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isInsufficientStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Inventory,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isInsufficientStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Current Stock: ${matchedInventoryItem!!.currentQuantity} units (Initial: ${matchedInventoryItem!!.initialQuantity})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isInsufficientStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        if (matchedInventoryItem!!.sku.isNotBlank()) {
                            Text(
                                text = "SKU: ${matchedInventoryItem!!.sku}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                FormFieldDivider(isDark = isDark)
            }

            if (isMultiVarietyApplicable && varietyLines.isNotEmpty()) {
                val totalMultiQty = varietyLines.sumOf { it.quantity }
                val totalMultiPrice = calculateTotalAmountMultiVariety(varietyLines)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Varieties:", fontSize = 13.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                        Text("${varietyLines.size} items", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color(0xFF0F172A))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Quantity:", fontSize = 13.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                        Text("$totalMultiQty units", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color(0xFF0F172A))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Items Subtotal:", fontSize = 13.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                        Text("₹${totalMultiPrice.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    if (isImportedRootstocks) {
                        FormFieldDivider(isDark = isDark)

                        val multiGraftChargeIcon = Icons.Default.CurrencyRupee
                        val multiGraftChargeFieldAccent = iconTileColor(multiGraftChargeIcon, formAccent, isDark)
                        StudioIconInputRow(
                            icon = multiGraftChargeIcon,
                            keystrokeTick = perUnitGraftingCharge.length,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            TextField(
                                value = perUnitGraftingCharge,
                                onValueChange = { 
                                    viewModel.perUnitGraftingCharge.value = sanitizeCurrencyInput(it)
                                    viewModel.updateQuantityOrPrice()
                                },
                                label = { Text("Graft Charge / Unit (₹)") },
                                placeholder = { Text("Per unit charge") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                visualTransformation = rememberKineticTypingTransformation(
                                    text = perUnitGraftingCharge,
                                    accentColor = kineticAccent,
                                    baseTextColor = kineticTextColor
                                ),
                                shape = CLAY_FIELD_SHAPE,
                                singleLine = true,
                                leadingIcon = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = multiGraftChargeFieldAccent)
                                    .kineticKeystrokePulse(textLength = perUnitGraftingCharge.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                    .bringIntoViewOnFocus()
                                    .testTag("grafting_charges_input"),
                                colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                            )
                        }
                    }
                }
            } else if (isImportedRootstocks) {
                val isUnitPriceError = landAreaAcres.isNotBlank() && (landAreaAcres.toDoubleOrNull() ?: 0.0) <= 0.0
                val isGraftChargeError = perUnitGraftingCharge.isNotBlank() && (perUnitGraftingCharge.toDoubleOrNull() ?: -1.0) < 0.0

                // 1. Quantity (Roots)
                val rootQtyIcon = Icons.Default.FormatListNumbered
                val rootQtyFieldAccent = iconTileColor(rootQtyIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = rootQtyIcon,
                    keystrokeTick = quantity.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = quantity,
                        onValueChange = { 
                            viewModel.quantity.value = it 
                            viewModel.updateQuantityOrPrice()
                        },
                        label = { Text("Quantity (Roots) *") },
                        placeholder = { Text("Enter quantity") },
                        isError = isInsufficientStock,
                        supportingText = if (isInsufficientStock) {
                            { Text("Insufficient stock. Only $effectiveAvailableStock units are available.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = quantity,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootQtyFieldAccent)
                            .kineticKeystrokePulse(textLength = quantity.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("quantity_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                    )
                }

                QuantityQuickChipsRow(
                    quantities = qtyChipOptions,
                    currentQuantity = quantity,
                    accentColor = formAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onSelect = { qty ->
                        viewModel.quantity.value = qty.toString()
                        viewModel.updateQuantityOrPrice()
                    }
                )

                FormFieldDivider(isDark = isDark)

                // 2. Unit Price (Full-Width)
                val rootUnitPriceIcon = Icons.Default.CurrencyRupee
                val rootUnitPriceFieldAccent = iconTileColor(rootUnitPriceIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = rootUnitPriceIcon,
                    isCompact = false,
                    keystrokeTick = landAreaAcres.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = landAreaAcres,
                        onValueChange = {
                            viewModel.landAreaAcres.value = sanitizeCurrencyInput(it)
                            viewModel.updateQuantityOrPrice()
                        },
                        label = { Text("Unit Price (₹) *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("Enter price", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        isError = isUnitPriceError,
                        supportingText = if (isUnitPriceError) {
                            { Text("Must be > 0", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = landAreaAcres,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootUnitPriceFieldAccent)
                            .kineticKeystrokePulse(textLength = landAreaAcres.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("unit_price_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                    )
                }

                FormFieldDivider(isDark = isDark)

                // 3. Graft Charge / Unit (Full-Width)
                val rootGraftChargeIcon = Icons.Default.CurrencyRupee
                val rootGraftChargeFieldAccent = iconTileColor(rootGraftChargeIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = rootGraftChargeIcon,
                    isCompact = false,
                    keystrokeTick = perUnitGraftingCharge.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = perUnitGraftingCharge,
                        onValueChange = {
                            viewModel.perUnitGraftingCharge.value = sanitizeCurrencyInput(it)
                            viewModel.updateQuantityOrPrice()
                        },
                        label = { Text("Graft Charge / Unit (₹)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("Per unit charge", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        isError = isGraftChargeError,
                        supportingText = if (isGraftChargeError) {
                            { Text("Must be ≥ 0", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = perUnitGraftingCharge,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootGraftChargeFieldAccent)
                            .kineticKeystrokePulse(textLength = perUnitGraftingCharge.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("grafting_charges_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                    )
                }

                if (graftingCharges.isNotBlank() && (graftingCharges.toDoubleOrNull() ?: 0.0) > 0.0) {
                    Text(
                        text = "Total Grafting Charges: ₹$graftingCharges",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                    )
                }
            } else {
                // Full-Width Stacked: Quantity & Unit Price for other categories
                val stdQtyIcon = Icons.Default.FormatListNumbered
                val stdQtyFieldAccent = iconTileColor(stdQtyIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = stdQtyIcon,
                    isCompact = false,
                    keystrokeTick = quantity.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = quantity,
                        onValueChange = {
                            viewModel.quantity.value = it
                            viewModel.updateQuantityOrPrice()
                        },
                        label = { Text(if (isSiteVisit) "No. of Visits *" else "Quantity *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text(if (isSiteVisit) "e.g. 1" else "Enter quantity", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        isError = isInsufficientStock,
                        supportingText = if (isInsufficientStock) {
                            { Text("Insufficient stock. Only $effectiveAvailableStock units available.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = quantity,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = stdQtyFieldAccent)
                            .kineticKeystrokePulse(textLength = quantity.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("quantity_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                    )
                }

                QuantityQuickChipsRow(
                    quantities = qtyChipOptions,
                    currentQuantity = quantity,
                    accentColor = formAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onSelect = { qty ->
                        viewModel.quantity.value = qty.toString()
                        viewModel.updateQuantityOrPrice()
                    }
                )

                FormFieldDivider(isDark = isDark)

                // 2. Unit Price / Visit Charge (Full-Width)
                val stdUnitPriceIcon = Icons.Default.CurrencyRupee
                val stdUnitPriceFieldAccent = iconTileColor(stdUnitPriceIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = stdUnitPriceIcon,
                    isCompact = false,
                    keystrokeTick = landAreaAcres.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = landAreaAcres,
                        onValueChange = {
                            viewModel.landAreaAcres.value = it
                            viewModel.updateQuantityOrPrice()
                        },
                        label = { Text(if (isSiteVisit) "Visit Fee (₹) *" else "Unit Price (₹) *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("Enter price", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = landAreaAcres,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = stdUnitPriceFieldAccent)
                            .kineticKeystrokePulse(textLength = landAreaAcres.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("unit_price_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                    )
                }
            }

            LivePricingFormulaPill(
                qty = qtyNum,
                unitRate = priceNum,
                graftingTotal = graftingChargesNum,
                totalAmount = totalPayment,
                accentColor = formAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                isMultiVariety = isMultiVariety,
                varietyCount = varietyLines.size
            )
        }
            }

            // Section 5: PAYMENT & BILLING
            item(key = "section_payment_status") {
                Studio2SectionCard(
                    sectionNumber = if (isImportedRootstocks) "05" else "04",
                    title = "Payment & Billing",
                    badgeState = if (paymentComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

                    PaymentStatusSelector(
                        selectedStatus = paymentStatus,
                        onStatusSelected = { viewModel.onPaymentStatusSelected(it) },
                        accentColor = formAccent,
                        isDark = isDark,
                        testTagPrefix = "payment_status",
                        backdrop = backdrop,
                        hazeState = hazeState
                    )

                    PaymentSplitChipsRow(
                        totalAmount = totalPayment,
                        currentPaidAmount = paidAmountNum,
                        accentColor = formAccent,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onSelectSplit = { roundedAmount, targetStatus ->
                            viewModel.updateAmountPaid(formatRoundedRupeeInput(roundedAmount))
                            viewModel.paymentStatus.value = targetStatus
                        }
                    )

            // Full-Width Stacked: Amount Paid + Remaining Balance pod
            val amountPaidIcon = Icons.Default.Payments
            val amountPaidFieldAccent = iconTileColor(amountPaidIcon, formAccent, isDark)
            StudioIconInputRow(
                icon = amountPaidIcon,
                isCompact = false,
                keystrokeTick = amountPaid.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                TextField(
                    value = amountPaid,
                    onValueChange = { viewModel.updateAmountPaid(it) },
                    label = { Text("Amount Paid (₹)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = amountPaid,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor
                    ),
                    shape = CLAY_FIELD_SHAPE,
                    singleLine = true,
                    leadingIcon = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = amountPaidFieldAccent)
                        .kineticKeystrokePulse(textLength = amountPaid.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                        .bringIntoViewOnFocus()
                        .testTag("amount_paid_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                )
            }

            PaymentModeChipsRow(
                selectedMode = selectedPaymentMode,
                accentColor = formAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                onSelectMode = { mode ->
                    viewModel.notes.value = applyPaymentModeToNotes(notes, mode)
                }
            )

            ModernReadonlyBalancePod(
                label = "Remaining Balance",
                amount = remainingBalance,
                accentColor = formAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                modifier = Modifier.fillMaxWidth()
            )

            // Compact Total Amount Summary Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(formAccent.copy(alpha = if (isDark) 0.14f else 0.08f))
                    .border(
                        width = 0.75.dp,
                        color = formAccent.copy(alpha = if (isDark) 0.35f else 0.22f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Payable Amount",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                )
                Text(
                    text = AppFormatter.formatMoneyWhole(totalPayment),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else formAccent,
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                )
            }
        }
            }

            // Section 6: SCHEDULE & DATES
            item(key = "section_schedule_dates") {
                Studio2SectionCard(
                    sectionNumber = if (isImportedRootstocks) "06" else "05",
                    title = "Schedule & Dates",
                    badgeState = if (datesComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

            // 1. Booking Date (Full-Width)
            val bookingDateIcon = Icons.Default.CalendarMonth
            val bookingDateFieldAccent = iconTileColor(bookingDateIcon, formAccent, isDark)
            StudioIconInputRow(
                icon = bookingDateIcon,
                isCompact = false,
                keystrokeTick = bookingDateTFV.text.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                TextField(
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
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.5.sp),
                    label = { Text("Booking Date", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("DD/MM/YYYY") },
                    shape = CLAY_FIELD_SHAPE,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = bookingDateTFV.text,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.5.sp)
                    ),
                    leadingIcon = null,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                showDatePicker(bookingDate) {
                                    viewModel.bookingDate.value = it
                                    bookingDateTFV = TextFieldValue(text = it, selection = TextRange(it.length))
                                }
                            },
                            modifier = Modifier.testTag("booking_date_picker_button")
                        ) {
                            ThemedIcon(
                                imageVector = bookingDateIcon,
                                contentDescription = "Select Booking Date",
                                tint = formAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = bookingDateFieldAccent)
                        .kineticKeystrokePulse(textLength = bookingDateTFV.text.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                        .bringIntoViewOnFocus()
                        .testTag("booking_date_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                )
            }

            FormFieldDivider(isDark = isDark)

            // 2. Expected Delivery (Full-Width)
            val expectedDeliveryIcon = Icons.Default.LocalShipping
            val expectedDeliveryFieldAccent = iconTileColor(expectedDeliveryIcon, formAccent, isDark)
            StudioIconInputRow(
                icon = expectedDeliveryIcon,
                isCompact = false,
                keystrokeTick = expectedDeliveryTFV.text.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                TextField(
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
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.5.sp),
                    label = { Text("Expected Delivery", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("DD/MM/YYYY") },
                    shape = CLAY_FIELD_SHAPE,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = expectedDeliveryTFV.text,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.5.sp)
                    ),
                    leadingIcon = null,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                showDatePicker(if (expectedDelivery.isBlank()) bookingDate else expectedDelivery) {
                                    viewModel.expectedDelivery.value = it
                                    expectedDeliveryTFV = TextFieldValue(text = it, selection = TextRange(it.length))
                                }
                            },
                            modifier = Modifier.testTag("expected_delivery_picker_button")
                        ) {
                            ThemedIcon(
                                imageVector = expectedDeliveryIcon,
                                contentDescription = "Select Expected Delivery Date",
                                tint = formAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = expectedDeliveryFieldAccent)
                        .kineticKeystrokePulse(textLength = expectedDeliveryTFV.text.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                        .bringIntoViewOnFocus()
                        .testTag("expected_delivery_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                )
            }

            DeliveryQuickDateChipsRow(
                currentDate = expectedDelivery,
                accentColor = formAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                onSelectDate = { formatted ->
                    viewModel.expectedDelivery.value = formatted
                    expectedDeliveryTFV = TextFieldValue(text = formatted, selection = TextRange(formatted.length))
                }
            )
        }
            }

            // Section: ATTACH UPI PAYMENT PROOF (Collapsible)
            item(key = "section_upi_payment_proof") {
                Studio2SectionCard(
                    sectionNumber = if (isImportedRootstocks) "07" else "06",
                    title = "Payment Proof",
                    badgeState = if (paymentProofUri.isNotBlank()) SectionBadgeState.COMPLETE else SectionBadgeState.OPTIONAL,
                    statusOverrideLabel = if (paymentProofUri.isNotBlank()) "Attached ✓" else null,
                    collapsible = true,
                    expanded = upiProofExpanded,
                    onToggleExpanded = { upiProofExpanded = !upiProofExpanded },
                    collapsedPreview = if (paymentProofUri.isNotBlank()) paymentProofName.ifBlank { "UPI proof attached" } else null,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .matteStudioInputSurface(shape = appInputShape(), isDark = isDark, isAmoled = isAmoled, accentColor = formAccent)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "UPI Payment Proof / Screenshot",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (paymentProofUri.isNotBlank()) "Attached: ${paymentProofName.ifBlank { "UPI_Proof.jpg" }}" else "No file attached (Images / PDF)",
                                fontSize = 11.sp,
                                color = if (paymentProofUri.isNotBlank()) (if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (paymentProofUri.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { requestStoragePermissionAndUpload() },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("upload_proof_button")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (paymentProofUri.isNotBlank()) "Change" else "Upload Proof",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section 8: SCHEDULE & NOTES
            item(key = "section_special_instructions_notes") {
                val notesCollapsedPreview = remember(notes) {
                    notes.replace(Regex("""\[Payment Mode:\s*[^\]]+\]"""), "").trim().takeIf { it.isNotBlank() }
                }
                Studio2SectionCard(
                    sectionNumber = if (isImportedRootstocks) "08" else "07",
                    title = "Notes & Preview",
                    badgeState = if (notesComplete) SectionBadgeState.COMPLETE else SectionBadgeState.OPTIONAL,
                    collapsible = true,
                    expanded = notesExpanded,
                    onToggleExpanded = { notesExpanded = !notesExpanded },
                    collapsedPreview = notesCollapsedPreview,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = backdrop
                ) {

                    // Notes & Special Observations
                    val notesIcon = Icons.Default.Description
                    val notesFieldAccent = iconTileColor(notesIcon, formAccent, isDark)
                    StudioIconInputRow(
                        icon = notesIcon,
                        keystrokeTick = notes.length,
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        TextField(
                            value = notes,
                            onValueChange = { viewModel.notes.value = capitalizeWordsNaturally(it) },
                            label = { Text("Notes / Inspection Remarks") },
                            placeholder = { Text("Enter pruning history, soil treatment, disease status, or special requests...") },
                            shape = CLAY_FIELD_SHAPE,
                            minLines = 2,
                            maxLines = 4,
                            keyboardOptions = AppDefaultWordKeyboardOptions,
                            visualTransformation = rememberKineticTypingTransformation(
                                text = notes,
                                accentColor = kineticAccent,
                                baseTextColor = kineticTextColor
                            ),
                            leadingIcon = null,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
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
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = notesFieldAccent)
                                .kineticKeystrokePulse(textLength = notes.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                                .bringIntoViewOnFocus()
                                .testTag("farmer_notes_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                        )
                    }

                    // Collapsible Message Preview Section (Collapsed by default)
                    val messageCardShape = appMediumShape()

                    Surface(
                        shape = messageCardShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .flatSurface(messageCardShape, isDark)
                            .testTag("new_entry_message_preview_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Tappable Header Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { messagePreviewExpanded = !messagePreviewExpanded }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("new_entry_message_preview_header"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Message,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    GlassSectionHeaderLabel(
                                        text = "MESSAGE PREVIEW",
                                        backdrop = backdrop,
                                        hazeState = hazeState,
                                        isDark = isDark,
                                        accentColor = MaterialTheme.colorScheme.primary
                                    )
                                }

                                ThemedIcon(
                                    imageVector = if (messagePreviewExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (messagePreviewExpanded) "Collapse Message Preview" else "Expand Message Preview",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Expandable Section Content
                            AnimatedVisibility(
                                visible = messagePreviewExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    androidx.compose.material3.HorizontalDivider(
                                        color = if (isDark) Color(0xFF333540) else Color(0xFFE2E8F0),
                                        thickness = 1.dp
                                    )

                                    // Select Template Dropdown
                                    var templateAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { templateAnchorBounds = it.boundsInWindow() }
                                    ) {
                                        TextField(
                                            value = selectedTemplate,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Select Template") },
                                            shape = CLAY_FIELD_SHAPE,
                                            trailingIcon = {
                                                IconButton(onClick = { templateMenuExpanded = true }) {
                                                    ThemedIcon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fieldGlass(shape = CLAY_FIELD_SHAPE)
                                                .elevated3dShadow(shape = CLAY_FIELD_SHAPE, isDark = isDark)
                                                .testTag("select_template_dropdown"),
                                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = formAccent)
                                        )

                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .clickable { templateMenuExpanded = true }
                                        )

                                        MorphPopupMenu(
                                            expanded = templateMenuExpanded,
                                            anchorBounds = templateAnchorBounds,
                                            onDismissRequest = { templateMenuExpanded = false }
                                        ) {
                                            templateOptions.forEach { option ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = option,
                                                            fontWeight = if (option == selectedTemplate) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (option == selectedTemplate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedTemplate = option
                                                        templateMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Preview Box Display
                                    val previewBoxShape = appMediumShape()
                                    Surface(
                                        shape = previewBoxShape,
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .flatSurface(previewBoxShape, isDark)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Template Preview ($selectedTemplate)",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )

                                                IconButton(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(generatedMessage))
                                                        Toast.makeText(context, "Preview text copied!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.ContentCopy,
                                                        contentDescription = "Copy Text",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }

                                            Text(
                                                text = generatedMessage,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp,
                                                color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp)
                                                    .testTag("preview_message_text")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons (Secondary Actions: WhatsApp, SMS, Digital Receipt, Clear)
            item(key = "action_buttons_section") {
        Studio2SectionCard(
            sectionNumber = if (isImportedRootstocks) "09" else "08",
            title = "Share & Actions",
            badgeState = SectionBadgeState.OPTIONAL,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop
        ) {

            // 1. Save Booking Entry
            val saveHaptics = com.example.ui.haptics.rememberHaptics()
            val saveButtonInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            Button(
                onClick = {
                    saveHaptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                    viewModel.saveRecord()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .pressScale(saveButtonInteractionSource)
                    .testTag("save_booking_entry_button"),
                interactionSource = saveButtonInteractionSource,
                shape = appInputShape(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = formAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingId == null) "Save Booking" else "Update Entry",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // 2 & 3. Send Text via WhatsApp & Send Text via SMS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Send Text via WhatsApp
                val waButtonInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                Button(
                    onClick = {
                        if (contactNumber.isBlank()) {
                            Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                        } else {
                            showWaFormConfirmDialog = true
                        }
                    },
                    interactionSource = waButtonInteractionSource,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressScale(waButtonInteractionSource)
                        .testTag("send_text_via_whatsapp_button"),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    shape = appInputShape(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    )
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Share via WhatsApp",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Send Text via SMS
                val smsButtonInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                Button(
                    onClick = {
                        if (contactNumber.isBlank()) {
                            Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                        } else {
                            showSmsFormConfirmDialog = true
                        }
                    },
                    interactionSource = smsButtonInteractionSource,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressScale(smsButtonInteractionSource)
                        .testTag("send_text_via_sms_button"),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    shape = appInputShape(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0288D1),
                        contentColor = Color.White
                    )
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Message,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Share via SMS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 4. Send Digital Receipt
            OutlinedButton(
                onClick = {
                    generateReceipt()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("send_digital_receipt_button"),
                shape = appInputShape(),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Send Digital Receipt Image",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Clear Form Button
            OutlinedButton(
                onClick = { viewModel.resetForm() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = appInputShape(),
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.75.dp,
                    color = matteStudioCardBorderColor(isDark = isDark, isAmoled = isAmoled)
                )
            ) {
                Text(
                    text = "Clear Form",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = matteStudioSecondaryText(isDark)
                )
            }
        }
    }

        // Bottom Spacer for navigation bar clearance
        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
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
                onModeSelected = { viewModel.setViewMode(it) },
                hazeState = hazeState,
                newEntryLabel = if (isEditing) "Edit Entry" else "New Entry",
                recordsLabel = "Records ($cropRecordsCount)",
                accentColor = formAccent,
                backdrop = newEntryPageBackdrop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (effectiveCategory.equals("Pruning", ignoreCase = true)) {
            PruningSubTabs(
                selectedSubTab = selectedPruningSubTab,
                onSelectSubTab = { viewModel.selectPruningSubTab(it) },
                accentColor = formAccent,
                hazeState = hazeState,
                backdrop = newEntryPageBackdrop,
                modifier = Modifier.fillMaxWidth()
            )
        } else if (effectiveCategory.equals("Rootstocks", ignoreCase = true)) {
            RootstockSubTabs(
                selectedSubTab = selectedRootstockSubTab,
                selectedGenevaOption = selectedGenevaOption,
                onSelectSubTab = { subTab, genevaOpt ->
                    viewModel.selectRootstockSubTab(subTab, genevaOpt)
                },
                accentColor = formAccent,
                hazeState = hazeState,
                backdrop = newEntryPageBackdrop,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Sticky Floating Bottom Live Save Dock (hidden when IME keyboard is open)
    AnimatedVisibility(
        visible = !isImeVisible,
        enter = fadeIn(tween(180)) + androidx.compose.animation.slideInVertically(tween(220)) { it / 2 },
        exit = fadeOut(tween(120)) + androidx.compose.animation.slideOutVertically(tween(150)) { it / 2 },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp)
            .padding(bottom = 80.dp)
    ) {
        StudioStickySaveDock(
            totalAmount = totalPayment,
            dueAmount = remainingBalance,
            completedCount = completedRequiredCount,
            totalCount = totalRequiredCount,
            isEditing = isEditing,
            isSaving = false,
            accentColor = formAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            onSaveClick = handleStickySave,
            saveButtonTestTag = "sticky_save_booking_button"
        )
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
                    if (!selectedContactNameForDialog.isNullOrBlank()) {
                        Text(
                            text = selectedContactNameForDialog!!,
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
                    multiplePhoneNumbers!!.forEach { (number, typeLabel) ->
                            val phoneOptionShape = appInputShape()
                            Surface(
                                onClick = {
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
                TextButton(onClick = { multiplePhoneNumbers = null }) {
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
    val formReceiptGlassBackdrop = rememberNavGlassBackdrop(onDraw = formReceiptPaintBackdrop)
    val formReceiptBackdropCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val formReceiptBackdropCoordsProvider = remember { { formReceiptBackdropCoords.value } }
    val formReceiptPopupVendoredBackdrop = rememberPopupBackdrop(
        backdrop = formReceiptGlassBackdrop,
        sourceCoordinatesProvider = formReceiptBackdropCoordsProvider
    )
    val formReceiptPopupKyantBackdrop = rememberPopupBackdrop(
        backdrop = remember(formReceiptGlassBackdrop) { formReceiptGlassBackdrop.asKyantBackdrop() },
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
                    .navGlassLayerBackdrop(formReceiptGlassBackdrop)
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
                            onClick = { showReceiptDialog = false },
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
                        Image(
                            bitmap = generatedReceiptBitmap!!.asImageBitmap(),
                            contentDescription = "Official Receipt Image",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Print and WhatsApp Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (generatedReceiptBitmap != null) {
                                    ReceiptGenerator.printReceiptBitmap(context, generatedReceiptBitmap!!, serialNumber)
                                } else {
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
                                if (generatedReceiptUri != null) {
                                    if (contactNumber.isBlank()) {
                                        Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                                    } else {
                                        showWaFormReceiptConfirmDialog = true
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
                                showShareFormReceiptConfirmDialog = true
                            } else {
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

                    TextButton(onClick = { showReceiptDialog = false }) {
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
                TextButton(onClick = { showWaFormConfirmDialog = false }) {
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
                TextButton(onClick = { showSmsFormConfirmDialog = false }) {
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
                            showShareFormReceiptConfirmDialog = false
                            if (generatedReceiptUri != null) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, generatedReceiptUri)
                                    putExtra(Intent.EXTRA_TEXT, "Dear ${if (farmerName.isBlank()) "Farmer" else farmerName}, here is your official digital receipt from Baagbaan Boi${if (serialNumber.isNotBlank()) " (Serial #$serialNumber)" else ""}.")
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
                    TextButton(onClick = { showShareFormReceiptConfirmDialog = false }) {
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
                            showWaFormReceiptConfirmDialog = false
                            val caption = "Dear ${if (farmerName.isBlank()) "Farmer" else farmerName}, here is your official digital receipt from Baagbaan Boi${if (serialNumber.isNotBlank()) " (Serial #$serialNumber)" else ""}."
                            if (generatedReceiptUri != null) {
                                com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                    context = context,
                                    rawPhone = contactNumber,
                                    mediaUri = generatedReceiptUri!!,
                                    messageText = caption
                                )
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
                    TextButton(onClick = { showWaFormReceiptConfirmDialog = false }) {
                        Text("Cancel")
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
                    onClick = { showManualDateDialog = false },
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
    val popupBackdrop = LocalDropdownGlassBackdrop.current
    val glassActive = DROPDOWN_REAL_GLASS_ENABLED && popupBackdrop != null && isGlassSupported()

    MorphDialog(onDismissRequest = onDismissRequest) {
        val dialogFieldSpec = FieldGlassSpec(null, null, dialogIsDark)
        CompositionLocalProvider(LocalFieldGlassSpec provides dialogFieldSpec) {
            Surface(
                shape = dialogShape,
                color = if (glassActive) Color.Transparent else MaterialTheme.colorScheme.surface,
                tonalElevation = if (glassActive) 0.dp else 6.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .then(if (glassActive) Modifier.dropdownLiquidGlass(hazeState = null, shape = dialogShape) else Modifier)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Banner with Selected Date & Pencil Icon
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (glassActive) 0.78f else 1f),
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
                            val displayHeader = if (isManualMode) {
                                if (manualInputTFV.text.isNotBlank()) manualInputTFV.text else "DD/MM/YYYY"
                            } else {
                                val cal = Calendar.getInstance().apply { set(selectedYear, selectedMonth, selectedDay) }
                                SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(cal.time)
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
                        val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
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
                            onClick = onDismissRequest,
                            modifier = Modifier.testTag("date_dialog_cancel_button")
                        ) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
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
