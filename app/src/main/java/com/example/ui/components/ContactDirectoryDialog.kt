@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.example.ui.components

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.ui.components.BrandedPullToRefreshBox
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
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import com.example.ui.animation.iosPressable
import com.example.ui.components.pressScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppDatabase
import com.example.data.CropRecord
import com.example.data.FarmerContact
import com.example.data.GardenPlanningEntry
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.util.SerialNumberUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
    val paymentStatus: String = "Pending"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDirectoryDialog(
    onDismiss: () -> Unit,
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context, scope) }

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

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

    // Aggregated list
    val allContactsList = remember(dbContacts, cropRecords, gardenPlanningEntries, searchQuery, deletedContactKeys) {
        val list = mutableListOf<ContactDisplayItem>()
        val phoneSet = mutableSetOf<String>()
        val nameWithoutPhoneSet = mutableSetOf<String>()

        // 1. First add saved contacts from DB
        dbContacts.forEach { fc ->
            val cleanPhone = fc.phone.filter { it.isDigit() }.takeLast(10)
            val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${fc.name.trim().lowercase()}"
            if (!deletedContactKeys.contains(key)) {
                // Find matching cropRecord by phone when present, or by name if both lack phone
                val matchingRecord = cropRecords.firstOrNull { cr ->
                    val crClean = cr.contactNumber.filter { it.isDigit() }.takeLast(10)
                    if (cleanPhone.isNotEmpty() && crClean.isNotEmpty()) {
                        crClean == cleanPhone
                    } else if (cleanPhone.isEmpty() && crClean.isEmpty() && fc.name.isNotBlank()) {
                        cr.farmerName.trim().equals(fc.name.trim(), ignoreCase = true)
                    } else {
                        false
                    }
                }
                // Find matching gardenPlanningEntry by phone when present, or by name if both lack phone
                val matchingGardenEntry = gardenPlanningEntries.firstOrNull { ge ->
                    val geClean = ge.contactNumber.filter { it.isDigit() }.takeLast(10)
                    if (cleanPhone.isNotEmpty() && geClean.isNotEmpty()) {
                        geClean == cleanPhone
                    } else if (cleanPhone.isEmpty() && geClean.isEmpty() && fc.name.isNotBlank()) {
                        ge.farmerName.trim().equals(fc.name.trim(), ignoreCase = true)
                    } else {
                        false
                    }
                }

                val matchedSerial = when {
                    fc.category.contains("Garden", ignoreCase = true) && !matchingGardenEntry?.serialNumber.isNullOrBlank() ->
                        matchingGardenEntry!!.serialNumber
                    !matchingRecord?.serialNumber.isNullOrBlank() ->
                        matchingRecord!!.serialNumber
                    !matchingGardenEntry?.serialNumber.isNullOrBlank() ->
                        matchingGardenEntry!!.serialNumber
                    else -> ""
                }

                list.add(
                    ContactDisplayItem(
                        id = fc.id,
                        name = fc.name,
                        phone = fc.phone,
                        address = fc.address,
                        category = fc.category,
                        serialNumber = matchedSerial
                    )
                )
                if (cleanPhone.isNotEmpty()) {
                    phoneSet.add(cleanPhone)
                } else if (fc.name.isNotBlank()) {
                    nameWithoutPhoneSet.add(fc.name.trim().lowercase())
                }
            }
        }

        // 2. Add contacts from Crop / Booking Records if not already present
        cropRecords.forEach { record ->
            val cleanPhone = record.contactNumber.filter { it.isDigit() }.takeLast(10)
            val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${record.farmerName.trim().lowercase()}"
            val isAlreadyPresent = if (cleanPhone.isNotEmpty()) {
                phoneSet.contains(cleanPhone)
            } else {
                nameWithoutPhoneSet.contains(record.farmerName.trim().lowercase())
            }

            if (!deletedContactKeys.contains(key) && !isAlreadyPresent && (cleanPhone.isNotEmpty() || record.farmerName.isNotBlank())) {
                if (cleanPhone.isNotEmpty()) {
                    phoneSet.add(cleanPhone)
                } else {
                    nameWithoutPhoneSet.add(record.farmerName.trim().lowercase())
                }
                list.add(
                    ContactDisplayItem(
                        id = record.id,
                        name = record.farmerName,
                        phone = record.contactNumber,
                        address = record.farmerAddress,
                        category = "Farmer (${record.serviceType})",
                        serialNumber = record.serialNumber,
                        isFromCropRecords = true,
                        associatedService = record.serviceType,
                        totalAmount = record.quantity * record.landAreaAcres,
                        amountPaid = record.amountPaid,
                        paymentStatus = record.paymentStatus
                    )
                )
            }
        }

        // 3. Add contacts from Garden Planning entries if not already present
        gardenPlanningEntries.forEach { entry ->
            val cleanPhone = entry.contactNumber.filter { it.isDigit() }.takeLast(10)
            val key = if (cleanPhone.isNotEmpty()) cleanPhone else "name_${entry.farmerName.trim().lowercase()}"
            val isAlreadyPresent = if (cleanPhone.isNotEmpty()) {
                phoneSet.contains(cleanPhone)
            } else {
                nameWithoutPhoneSet.contains(entry.farmerName.trim().lowercase())
            }

            if (!deletedContactKeys.contains(key) && !isAlreadyPresent && (cleanPhone.isNotEmpty() || entry.farmerName.isNotBlank())) {
                if (cleanPhone.isNotEmpty()) {
                    phoneSet.add(cleanPhone)
                } else {
                    nameWithoutPhoneSet.add(entry.farmerName.trim().lowercase())
                }
                list.add(
                    ContactDisplayItem(
                        id = entry.id,
                        name = entry.farmerName,
                        phone = entry.contactNumber,
                        address = entry.farmerAddress,
                        category = "Farmer (Garden Planning)",
                        serialNumber = entry.serialNumber,
                        isFromCropRecords = false,
                        associatedService = "Garden Planning",
                        totalAmount = entry.totalCost,
                        amountPaid = entry.amountPaid,
                        paymentStatus = entry.paymentStatus
                    )
                )
            }
        }

        // Filter search
        if (searchQuery.trim().isEmpty()) {
            list
        } else {
            val q = searchQuery.trim().lowercase()
            list.filter {
                it.name.lowercase().contains(q) ||
                        it.phone.contains(q) ||
                        it.address.lowercase().contains(q) ||
                        it.category.lowercase().contains(q) ||
                        it.serialNumber.lowercase().contains(q)
            }
        }
    }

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
    val materialContactsBg = if (contactsIsAmoled) Color.Black else MaterialTheme.colorScheme.background
    val contactsBgBrush = remember(isDark, contactsIsAmoled, contactAccent, isMaterialLookContacts, materialContactsBg) {
        if (isMaterialLookContacts) {
            androidx.compose.ui.graphics.SolidColor(materialContactsBg)
        } else {
            getAppDimBackgroundBrush(contactAccent, isDark = isDark)
        }
    }
    val fallbackCardColor = if (contactsIsAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val secondaryTextColor = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)

    val contactsHazeState = remember { HazeState() }
    val contactsWindowBackground = if (contactsIsAmoled) Color.Black else MaterialTheme.colorScheme.surface
    val contactsPaintBackdrop: ContentDrawScope.() -> Unit =
        remember(contactsWindowBackground) {
            {
                drawRect(contactsWindowBackground)
                drawContent()
            }
        }
    val contactsBackdrop = rememberLayerBackdrop(onDraw = contactsPaintBackdrop)
    val contactsOverlayBackdrop = rememberLayerBackdrop(onDraw = contactsPaintBackdrop)
    val contactListState = rememberLazyListState()
    contactListState.rememberScrollHapticFeedback()
    val contactScrollOffset by remember {
        derivedStateOf {
            contactListState.firstVisibleItemIndex * 200f + contactListState.firstVisibleItemScrollOffset
        }
    }

    BackHandler(onBack = onDismiss)

    Box(modifier = modifier.fillMaxSize().background(contactsBgBrush)) {
        // Single parent Box capturing ambient background + scrolling content for floating pill header, FAB, and top scroll scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = contactsHazeState)
                .layerBackdrop(contactsOverlayBackdrop)
        ) {
            // 1. Ambient background captured ONLY into contactsBackdrop (zero cycle for in-page search bar & contact cards).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(contactsBackdrop)
            ) {
                PremiumGlassAmbientBackdrop(accentColor = contactAccent, isDark = isDark, isAmoled = contactsIsAmoled)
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
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        state = contactListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp, end = 16.dp,
                            top = rememberScrollUnderHeaderTopPadding(),
                            bottom = 120.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "contact_search") {
                            val searchShape = RoundedCornerShape(percent = 50)
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = capitalizeWordsNaturally(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .height(54.dp)
                                    .clip(searchShape)
                                    .then(
                                        when {
                                            isMaterialLookContacts -> Modifier.material3SoftBlurSurface(
                                                backdrop = contactsBackdrop,
                                                shape = searchShape,
                                                blurRadius = 20.dp,
                                                darkAlpha = 0.58f,
                                                lightAlpha = 0.70f
                                            )
                                            useRealGlassContacts -> Modifier
                                                .recordsLiquidGlass(
                                                    backdrop = contactsBackdrop,
                                                    shape = searchShape,
                                                    area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                                                )
                                                .glassEdge(searchShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                                            else -> Modifier
                                                .background(color = fallbackCardColor, shape = searchShape)
                                                .border(width = 0.75.dp, color = fallbackBorderColor, shape = searchShape)
                                        }
                                    ),
                                colors = elevatedInputFieldColors(isDark = isDarkOrAmoled, accentColor = contactAccent),
                                placeholder = {
                                    Text(
                                        text = "Search farmer name, phone, or address...",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = { ThemedIcon(imageVector = Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                                    ) {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                ThemedIcon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                            }
                                        }
                                        VoiceSearchIconButton(
                                            onQueryChange = { searchQuery = capitalizeWordsNaturally(it) },
                                            accentColor = MaterialTheme.colorScheme.primary,
                                            isDark = isDarkOrAmoled,
                                            buttonSize = 34.dp,
                                            iconSize = 18.dp,
                                            testTag = "contact_directory_voice_btn"
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                },
                                shape = searchShape,
                                singleLine = true,
                                maxLines = 1,
                                keyboardOptions = AppDefaultWordKeyboardOptions
                            )
                        }
                        if (allContactsList.isEmpty()) {
                            item(key = "contact_empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 80.dp),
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
                                            text = if (searchQuery.isNotEmpty()) "No matching contacts found" else "No contacts added yet",
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Tap '+' to create a new entry manually.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        } else {
                            items(allContactsList, key = { "${it.id}_${it.phone}_${it.name}" }) { item ->
                                val isSavedInPhone = remember(item.name, item.phone, item.serialNumber, savedPhoneKeys) {
                                    getContactKeys(item.name, item.phone, item.serialNumber).any { savedPhoneKeys.contains(it) }
                                }
                                val contactCardShape = RoundedCornerShape(18.dp)

                                Card(
                                    modifier = Modifier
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
                                                    fontWeight = FontWeight.Bold,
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
                                            }
                                        }

                                        // Action buttons: Call, Save (if not saved in phone), Delete
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { makePhoneCall(item.phone) }
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Call,
                                                    contentDescription = "Call",
                                                    tint = MaterialTheme.colorScheme.primary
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
                                                        tint = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = {
                                                    contactToDelete = item
                                                }
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Contact",
                                                    tint = MaterialTheme.colorScheme.error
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

        TopHeaderScrollScrim(
            scrollOffset = contactScrollOffset,
            hazeState = contactsHazeState,
            isDark = isDark,
            isAmoled = contactsIsAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header sitting outside the overlay backdrop Box so cards refract/blur live behind it.
        val headerShape = RoundedCornerShape(percent = 50)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        isMaterialLookContacts -> Modifier.material3SoftBlurSurface(
                            backdrop = contactsOverlayBackdrop,
                            shape = headerShape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.64f,
                            lightAlpha = 0.72f
                        )
                        useRealGlassContacts -> Modifier
                            .liquidGlassNav(
                                shape = headerShape,
                                backdrop = contactsOverlayBackdrop,
                                area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                            )
                            .glassEdge(headerShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                        else -> Modifier
                            .background(color = fallbackCardColor, shape = headerShape)
                            .border(width = 0.75.dp, color = fallbackBorderColor, shape = headerShape)
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("contact_directory_back_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = contactAccent
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .then(
                                if (isMaterialLookContacts) {
                                    Modifier.background(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDarkOrAmoled) 0.82f else 0.90f),
                                        CircleShape
                                    )
                                } else {
                                    Modifier
                                        .background(contactAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.16f), CircleShape)
                                        .border(
                                            1.dp,
                                            Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.70f), contactAccent.copy(alpha = 0.40f))
                                            ),
                                            CircleShape
                                        )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Contacts,
                            contentDescription = "Contacts Icon",
                            tint = if (isMaterialLookContacts) MaterialTheme.colorScheme.onPrimaryContainer else contactAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.padding(end = 12.dp)) {
                        Text(
                            text = "Contact Directory",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${allContactsList.size} Saved Contacts",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Refractive Liquid Glass / Material 3 Soft Blur floating '+' button reading contactsOverlayBackdrop.
        val fabShape = CircleShape
        val fabInteractionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, end = 16.dp)
                .pressScale(fabInteractionSource)
                .size(56.dp)
                .clip(fabShape)
                .then(
                    when {
                        isMaterialLookContacts -> Modifier.material3SoftBlurSurface(
                            backdrop = contactsOverlayBackdrop,
                            shape = fabShape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.68f,
                            lightAlpha = 0.78f
                        )
                        useRealGlassContacts -> Modifier
                            .liquidGlassNav(
                                shape = fabShape,
                                backdrop = contactsOverlayBackdrop,
                                area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                            )
                            .glassEdge(fabShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                        else -> Modifier
                            .background(
                                color = if (contactsIsAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = fabShape
                            )
                            .border(
                                width = 0.75.dp,
                                color = fallbackBorderColor,
                                shape = fabShape
                            )
                    }
                )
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
                tint = if (isMaterialLookContacts) MaterialTheme.colorScheme.primary else contactAccent,
                modifier = Modifier.size(28.dp)
            )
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
                val deleteModalShape = RoundedCornerShape(28.dp)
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
                                    shape = RoundedCornerShape(14.dp)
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

    // Expanded Contact Details Dialog on Tap
    selectedContactForDetails?.let { contactItem ->
        val isContactSavedInPhone = getContactKeys(contactItem.name, contactItem.phone, contactItem.serialNumber).any { savedPhoneKeys.contains(it) }
        ContactDetailsDialog(
            contact = contactItem,
            cropRecords = cropRecords,
            gardenPlanningEntries = gardenPlanningEntries,
            isSavedInPhone = isContactSavedInPhone,
            onDismiss = { selectedContactForDetails = null },
            onMakeCall = { makePhoneCall(contactItem.phone) },
            onSaveToPhone = { saveToSystemPhoneContacts(contactItem.name, contactItem.phone, contactItem.address, contactItem.serialNumber) },
            onDeleteContact = {
                contactToDelete = contactItem
                selectedContactForDetails = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsDialog(
    contact: ContactDisplayItem,
    cropRecords: List<CropRecord>,
    gardenPlanningEntries: List<GardenPlanningEntry> = emptyList(),
    isSavedInPhone: Boolean,
    onDismiss: () -> Unit,
    onMakeCall: () -> Unit,
    onSaveToPhone: () -> Unit,
    onDeleteContact: () -> Unit
) {
    // Filter related crop records for this farmer
    val relatedRecords = remember(contact, cropRecords) {
        val cleanContactPhone = contact.phone.filter { it.isDigit() }.takeLast(10)
        val contactNameLower = contact.name.trim().lowercase()
        cropRecords.filter { record ->
            val cleanRecordPhone = record.contactNumber.filter { it.isDigit() }.takeLast(10)
            if (cleanContactPhone.isNotEmpty() && cleanRecordPhone.isNotEmpty()) {
                cleanRecordPhone == cleanContactPhone
            } else if (cleanContactPhone.isEmpty() && cleanRecordPhone.isEmpty() && contactNameLower.isNotEmpty()) {
                record.farmerName.trim().lowercase() == contactNameLower
            } else {
                false
            }
        }.sortedWith(SerialNumberUtils.cropRecordComparator)
    }

    // Filter related garden planning entries for this farmer
    val relatedGardenEntries = remember(contact, gardenPlanningEntries) {
        val cleanContactPhone = contact.phone.filter { it.isDigit() }.takeLast(10)
        val contactNameLower = contact.name.trim().lowercase()
        gardenPlanningEntries.filter { entry ->
            val cleanEntryPhone = entry.contactNumber.filter { it.isDigit() }.takeLast(10)
            if (cleanContactPhone.isNotEmpty() && cleanEntryPhone.isNotEmpty()) {
                cleanEntryPhone == cleanContactPhone
            } else if (cleanContactPhone.isEmpty() && cleanEntryPhone.isEmpty() && contactNameLower.isNotEmpty()) {
                entry.farmerName.trim().lowercase() == contactNameLower
            } else {
                false
            }
        }.sortedByDescending { it.timestamp }
    }

    val totalBookings = relatedRecords.size + relatedGardenEntries.size
    val totalAmount = relatedRecords.sumOf { record ->
        val amt = record.quantity * record.landAreaAcres
        if (amt > 0) amt else record.amountPaid
    } + relatedGardenEntries.sumOf { it.totalCost }
    val totalPaid = relatedRecords.sumOf { it.amountPaid } + relatedGardenEntries.sumOf { it.amountPaid }
    val balanceDue = maxOf(0.0, totalAmount - totalPaid)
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
    val detailBgBrush = remember(isDark, isAmoled, detailAccent, isMaterialLook) {
        if (isMaterialLook) {
            androidx.compose.ui.graphics.SolidColor(if (isAmoled) Color.Black else Color.Transparent)
        } else {
            getAppDimBackgroundBrush(detailAccent, isDark = isDark)
        }
    }
    val detailFallbackCardColor = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val detailFallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val detailWindowBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.surface
    val detailPaintBackdrop: ContentDrawScope.() -> Unit = remember(detailWindowBg) {
        {
            drawRect(detailWindowBg)
            drawContent()
        }
    }
    val detailAmbientBackdrop = rememberLayerBackdrop(onDraw = detailPaintBackdrop)
    val detailOverlayBackdrop = rememberLayerBackdrop(onDraw = detailPaintBackdrop)
    val detailHazeState = remember { HazeState() }
    val detailListState = rememberLazyListState()
    detailListState.rememberScrollHapticFeedback()
    val detailScrollOffset by remember {
        derivedStateOf {
            detailListState.firstVisibleItemIndex * 200f + detailListState.firstVisibleItemScrollOffset
        }
    }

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

    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isAmoled) Color.Black else MaterialTheme.colorScheme.background)
                .then(if (!isMaterialLook) Modifier.background(detailBgBrush) else Modifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = detailHazeState)
                    .layerBackdrop(detailOverlayBackdrop)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(detailAmbientBackdrop)
                ) {
                    PremiumGlassAmbientBackdrop(accentColor = detailAccent, isDark = isDark, isAmoled = isAmoled)
                }

                LazyColumn(
                    state = detailListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberScrollUnderHeaderTopPadding() + 4.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        // Header Profile Card
                        Card(
                            modifier = cardModifier(RoundedCornerShape(22.dp)),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            border = null
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(detailAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = contact.name.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 32.sp,
                                        color = detailAccent
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = contact.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = detailAccent.copy(alpha = 0.15f),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = contact.category.ifEmpty { "Farmer" },
                                        color = detailAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Contact Info
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = contact.phone.ifEmpty { "No phone number" },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (contact.address.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = contact.address,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Action Buttons Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    // Call
                                    IconButton(
                                        onClick = onMakeCall,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDarkOrAmoled) 0.85f else 0.92f))
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Call",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }

                                    // Save Phone (only if not yet saved)
                                    if (!isSavedInPhone) {
                                        Spacer(modifier = Modifier.width(24.dp))
                                        IconButton(
                                            onClick = onSaveToPhone,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isDarkOrAmoled) 0.85f else 0.92f))
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.PersonAdd,
                                                contentDescription = "Save to Phone",
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Booking Summary Stats
                    item {
                        Card(
                            modifier = cardModifier(RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            border = null
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Booking Overview",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Total Bookings", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("$totalBookings", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }

                                    Column {
                                        Text("Amount Paid", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "₹${String.format("%.0f", totalPaid)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = if (isDarkOrAmoled) Color(0xFF81C784) else Color(0xFF2E7D32)
                                        )
                                    }

                                    Column {
                                        Text("Balance Due", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = if (balanceDue > 0) "₹${String.format("%.0f", balanceDue)}" else "Cleared",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = if (balanceDue > 0) detailAccent else if (isDarkOrAmoled) Color(0xFF81C784) else Color(0xFF2E7D32)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Related Bookings Title
                    item {
                        Text(
                            text = "Related Bookings & History ($totalBookings)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    if (relatedRecords.isEmpty() && relatedGardenEntries.isEmpty()) {
                        item {
                            Card(
                                modifier = cardModifier(RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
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
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No booking records found",
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Bookings saved for ${contact.name} will automatically appear here.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    } else {
                        items(relatedRecords, key = { "detail_booking_${it.id}" }) { record ->
                            val isCleared = record.paymentStatus == "Cleared"
                            Card(
                                modifier = cardModifier(RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                border = null
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = detailAccent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = record.serialNumber.ifEmpty { "SL-#${record.id}" },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = detailAccent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isCleared) {
                                                Color(0xFF2E7D32).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
                                            } else {
                                                Color(0xFFE65100).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
                                            }
                                        ) {
                                            Text(
                                                text = record.paymentStatus,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isCleared) {
                                                    if (isDarkOrAmoled) Color(0xFF81C784) else Color(0xFF2E7D32)
                                                } else {
                                                    if (isDarkOrAmoled) Color(0xFFFFB74D) else Color(0xFFE65100)
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "${record.serviceType} • ${record.plantVariety}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Qty: ${record.quantity.toInt()} | Area: ${record.landAreaAcres} Acres",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Text(
                                            text = "Paid: ₹${String.format("%.0f", record.amountPaid)}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = detailAccent
                                        )
                                    }

                                    if (record.bookingDate.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Booking Date: ${record.bookingDate}",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }

                        items(relatedGardenEntries, key = { "detail_garden_${it.id}" }) { entry ->
                            val isCleared = entry.paymentStatus == "Cleared" || entry.paymentStatus == "Fully Paid"
                            Card(
                                modifier = cardModifier(RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                border = null
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = entry.serialNumber.ifEmpty { "GP-#${entry.id}" },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isCleared) {
                                                Color(0xFF2E7D32).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
                                            } else {
                                                Color(0xFFE65100).copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f)
                                            }
                                        ) {
                                            Text(
                                                text = entry.paymentStatus,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isCleared) {
                                                    if (isDarkOrAmoled) Color(0xFF81C784) else Color(0xFF2E7D32)
                                                } else {
                                                    if (isDarkOrAmoled) Color(0xFFFFB74D) else Color(0xFFE65100)
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Garden Planning • ${entry.plantVariety.ifBlank { entry.plantOrigin }}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Area: ${entry.totalKanalArea} Kanals | ${entry.plantsPerKanal} Pl/K",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Text(
                                            text = "Paid: ₹${String.format("%.0f", entry.amountPaid)}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = detailAccent
                                        )
                                    }

                                    if (entry.bookingDate.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Booking Date: ${entry.bookingDate}",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            TopHeaderScrollScrim(
                scrollOffset = detailScrollOffset,
                hazeState = detailHazeState,
                isDark = isDark,
                isAmoled = isAmoled,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            val detailHeaderShape = RoundedCornerShape(percent = 50)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .align(Alignment.TopCenter)
                    .clip(detailHeaderShape)
                    .then(
                        when {
                            isMaterialLook -> Modifier.material3SoftBlurSurface(
                                backdrop = detailOverlayBackdrop,
                                shape = detailHeaderShape,
                                blurRadius = 22.dp,
                                darkAlpha = 0.64f,
                                lightAlpha = 0.72f
                            )
                            useRealGlass -> Modifier
                                .liquidGlassNav(
                                    shape = detailHeaderShape,
                                    backdrop = detailOverlayBackdrop,
                                    area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                                )
                                .glassEdge(detailHeaderShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                            else -> Modifier
                                .background(color = detailFallbackCardColor, shape = detailHeaderShape)
                                .border(width = 0.75.dp, color = detailFallbackBorderColor, shape = detailHeaderShape)
                        }
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onDismiss) {
                            ThemedIcon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Close",
                                tint = detailAccent
                            )
                        }
                        Text(
                            text = "Contact Profile & Bookings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDeleteContact) {
                        ThemedIcon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Contact",
                            tint = MaterialTheme.colorScheme.error
                        )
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
    val modalShape = RoundedCornerShape(28.dp)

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
                    shape = RoundedCornerShape(14.dp),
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
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = capitalizeWordsNaturally(it) },
                    label = { Text("Address / Village / Location") },
                    singleLine = true,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = capitalizeWordsNaturally(it) },
                    label = { Text("Category (e.g. Farmer, Supplier, Buyer)") },
                    singleLine = true,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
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
                    shape = RoundedCornerShape(14.dp),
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
