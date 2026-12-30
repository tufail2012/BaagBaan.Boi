package com.example.ui.components

import dev.chrisbanes.haze.HazeState
import com.example.ui.theme.expressivePressMorph
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.HazeMaterials
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.ui.animation.LocalRecordCardMorphController
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.example.data.BusinessInfoRepository
import androidx.compose.ui.text.TextStyle
import com.example.ui.components.BrandedPullToRefreshBox
import com.example.ui.animation.BaagBaanMotion
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.SpringMorphFab
import com.example.ui.animation.SquishyOverscrollRole
import com.example.ui.animation.expressiveExpand
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosListEntrance
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.iosPressable
import com.example.ui.animation.iosSwipeBack
import com.example.ui.animation.rememberIosElasticOverscrollState
import com.example.ui.animation.scrollCardEntrance
import com.example.ui.animation.squishyOverscrollItem
import com.example.ui.animation.waterDropRipple
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.getAppDimBackgroundColor
import com.example.ui.components.backdrop.backdrops.rememberCombinedBackdrop

import kotlin.math.roundToInt
import android.graphics.Bitmap
import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.util.rememberScrollHapticFeedback
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewHeadline
import com.example.util.WhatsAppHelper
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.TextButton
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Nature
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextField
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.haptics.scrollEndHaptic
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.ui.theme.HapticArea
import com.example.ui.theme.WallpaperScreen
import com.example.util.countedQuantity
import com.example.util.isCancelledBooking
import com.example.util.matchesRootstockFilter
import com.example.util.replaceVarietySpellingInGardenEntry
import com.example.util.varietyQuantityRowsForGarden
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.SideEffect
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.example.data.GardenPlanningEntry
import com.example.data.VarietyLine
import com.example.data.calculateTotalAmountMultiVariety
import com.example.data.parseVarietyLines
import com.example.data.serializeVarietyLines
import com.example.ui.GardenPlanningViewModel
import com.example.util.MessagePreviewComponent
import com.example.util.ReceiptData
import com.example.util.ReceiptGenerator
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private val GARDEN_DDMMYYYY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
}
private val GARDEN_ISO_LOCAL_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
}
private fun gardenFormatDdMmYyyy(date: Date = Date()): String = GARDEN_DDMMYYYY_FMT.get()!!.format(date)
private fun gardenFormatIsoLocal(date: Date = Date()): String = GARDEN_ISO_LOCAL_FMT.get()!!.format(date)

// Data model for installment payment records
data class GardenInstallment(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val paymentMode: String = "Cash",
    val date: String = gardenFormatDdMmYyyy(),
    val note: String = ""
)

fun parseGardenInstallments(jsonStr: String, currentPaid: Double = 0.0, bookingDate: String = ""): List<GardenInstallment> {
    if (jsonStr.isBlank()) {
        if (currentPaid > 0) {
            return listOf(
                GardenInstallment(
                    id = "init_1",
                    amount = currentPaid,
                    date = bookingDate.ifBlank { gardenFormatIsoLocal() },
                    paymentMode = "Cash",
                    note = "Initial Advance Payment"
                )
            )
        }
        return emptyList()
    }
    return try {
        val array = JSONArray(jsonStr)
        val list = mutableListOf<GardenInstallment>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                GardenInstallment(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    amount = obj.optDouble("amount", 0.0),
                    paymentMode = obj.optString("paymentMode", "Cash"),
                    date = obj.optString("date", ""),
                    note = obj.optString("note", "")
                )
            )
        }
        list
    } catch (e: Exception) {
        if (currentPaid > 0) {
            listOf(
                GardenInstallment(
                    id = "init_1",
                    amount = currentPaid,
                    date = bookingDate.ifBlank { gardenFormatIsoLocal() },
                    paymentMode = "Cash",
                    note = "Initial Advance Payment"
                )
            )
        } else emptyList()
    }
}

fun serializeGardenInstallments(list: List<GardenInstallment>): String {
    val array = JSONArray()
    for (item in list) {
        val obj = JSONObject()
        obj.put("id", item.id)
        obj.put("amount", item.amount)
        obj.put("paymentMode", item.paymentMode)
        obj.put("date", item.date)
        obj.put("note", item.note)
        array.put(obj)
    }
    return array.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GardenPlanningScreen(
    viewModel: GardenPlanningViewModel,
    onBack: (() -> Unit)? = null,
    isDark: Boolean = isAppInDarkMode(),
    showHeader: Boolean = true,
    themeMode: com.example.ui.AppThemeMode = com.example.ui.AppThemeMode.SYSTEM,
    selectedColorHex: String = "#D32F2F",
    onSelectThemeMode: (com.example.ui.AppThemeMode) -> Unit = {},
    onSelectColorHex: (String) -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    isSearchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onToggleSearch: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToBookings: () -> Unit = {},
    onNavigateToBackupRestore: () -> Unit = {},
    onNavigateToContactDirectory: () -> Unit = {},
    onNavigateToPaymentReminders: () -> Unit = {},
    onNavigateToSeasonalReminders: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onOpenRecycleBin: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToGardenPlanning: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    currentUserEmail: String? = null,
    currentUserPhotoUrl: String? = null,
    onLogout: () -> Unit = {},
    onManualSync: (() -> Unit)? = null,
    onNavigateToSettings: (() -> Unit)? = null,
    onOpenDetail: (GardenPlanningEntry) -> Unit = {},
    onOpenVarietyQuantity: (com.example.ui.VarietyQuantityOverlayRequest) -> Unit = {},
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null,
    contentBackdrop: LayerBackdrop? = null,
    formListState: LazyListState = rememberLazyListState(),
    recordsListState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTabIndex by viewModel.selectedTabIndex.collectAsState()

    val userMessage by viewModel.userMessage.collectAsState()
    val allEntries by viewModel.allEntries.collectAsState()
    val filteredEntries by viewModel.filteredEntries.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.userMessage.value = null
        }
    }

    if (showProfileDialog) {
        MorphAlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemedIcon(imageVector = Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("User Profile")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Baagbaan Horticulturist Profile", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Garden Planning Module Active", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Status: Connected & Verified", fontSize = 12.sp, color = Color(0xFF2E7D32))
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showNotificationDialog) {
        MorphAlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemedIcon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Notifications")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Garden Planning System Alerts", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("• All garden planning entries are saved locally & backed up.", fontSize = 12.sp)
                    Text("• Generate digital receipts & share via WhatsApp or SMS anytime.", fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    val fallbackHazeState = remember { HazeState() }
    val effectiveHazeState = hazeState ?: fallbackHazeState
    val hasParentHazeSource = LocalAppGlassHazeState.current != null
    val useLiquidGlassGarden = LiquidGlassPreference.enabled && !MaterialLookPreference.enabled && isGlassSupported()

    CompositionLocalProvider(LocalAppGlassHazeState provides effectiveHazeState) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = if (showHeader && backdrop == null) MaterialTheme.colorScheme.background else Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (showHeader && !useLiquidGlassGarden && !hasParentHazeSource) {
                            Modifier.hazeSource(state = effectiveHazeState)
                        } else {
                            Modifier
                        }
                    )
            ) {
                // Consistent Main App Header
                if (showHeader) {
                    AgriHeader(
                    title = "Garden Planning",
                    themeMode = themeMode,
                    onSelectThemeMode = onSelectThemeMode,
                    selectedColorHex = selectedColorHex,
                    onSelectColorHex = onSelectColorHex,
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    isSearchActive = isSearchActive,
                    onSearchActiveChange = onSearchActiveChange,
                    onToggleSearch = onToggleSearch,
                    onNavigateToAttendance = onNavigateToAttendance,
                    onNavigateToBookings = onNavigateToBookings,
                    onNavigateToBackupRestore = onNavigateToBackupRestore,
                    onNavigateToContactDirectory = onNavigateToContactDirectory,
                    onNavigateToPaymentReminders = onNavigateToPaymentReminders,
                    onNavigateToSeasonalReminders = onNavigateToSeasonalReminders,
                    onNavigateToDashboard = onNavigateToDashboard,
                    onNavigateToInventory = onNavigateToInventory,
                    onOpenRecycleBin = onOpenRecycleBin,
                    onNavigateToLogin = onNavigateToLogin,
                    onNavigateToGardenPlanning = onNavigateToGardenPlanning,
                    unreadNotificationCount = unreadNotificationCount,
                    onOpenNotifications = onOpenNotifications,
                    currentUserEmail = currentUserEmail,
                    currentUserPhotoUrl = currentUserPhotoUrl,
                    onLogout = onLogout,
                    onManualSync = onManualSync,
                    onNavigateToSettings = onNavigateToSettings,
                    onBack = null,
                    hazeState = effectiveHazeState,
                    backdrop = backdrop,
                    isScrolling = formListState.canScrollBackward || recordsListState.canScrollBackward
                )
                }

                val isMaterialLookGarden = com.example.ui.theme.MaterialLookPreference.enabled
                val materialGardenPrimary = MaterialTheme.colorScheme.primary
                val gardenAccent = materialGardenPrimary

                val gardenReducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
                // Integrated container without cutout borders
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    AnimatedContent(
                        targetState = selectedTabIndex,
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1
                            IosMotion.segmentedGlide(gardenReducedMotion, direction)
                        },
                        modifier = Modifier.fillMaxSize(),
                        label = "GardenFormRecordsSwitch"
                    ) { activeTab ->
                        when (activeTab) {
                            0 -> {
                                GardenPlanningFormTab(
                                    viewModel = viewModel,
                                    isDark = isDark,
                                    onSaved = { viewModel.selectedTabIndex.value = 1 },
                                    customPaletteColor = gardenAccent,
                                    hazeState = effectiveHazeState,
                                    backdrop = backdrop,
                                    lazyListState = formListState,
                                    showHeader = showHeader,
                                    themeMode = themeMode
                                )
                            }
                            else -> {
                                GardenPlanningRecordsTab(
                                    viewModel = viewModel,
                                    entries = filteredEntries,
                                    isDark = isDark,
                                    onEdit = { entry ->
                                        viewModel.loadEntryForEdit(entry)
                                        viewModel.selectedTabIndex.value = 0
                                    },
                                    onAddNewEntry = {
                                        viewModel.clearForm()
                                        viewModel.selectedTabIndex.value = 0
                                    },
                                    onOpenDetail = onOpenDetail,
                                    onOpenVarietyQuantity = onOpenVarietyQuantity,
                                    customPaletteColor = gardenAccent,
                                    hazeState = effectiveHazeState,
                                    backdrop = backdrop,
                                    contentBackdrop = contentBackdrop,
                                    lazyListState = recordsListState,
                                    showHeader = showHeader
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class LastEditedField { AREA, TOTAL_PLANTS, NONE }

@Composable
private fun FormSectionHeader(
    title: String,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    hazeState: HazeState? = null
) {
    GlassSectionHeaderLabel(
        text = title,
        backdrop = backdrop,
        hazeState = hazeState,
        isDark = isDark,
        accentColor = accentColor,
        modifier = modifier
    )
}

@Composable
private fun Modifier.formLiquidGlassContainer(
    shape: CornerBasedShape = appCardShape(),
    backdrop: Backdrop?,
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
private fun FormFieldDivider(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
}

@Composable
private fun NestedLiquidGlassSection(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = appCardShape(),
    backdrop: Backdrop?,
    hazeState: HazeState?,
    isDark: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .flatSurface(shape, isDark)
    ) {
        val sectionFieldSpec = FieldGlassSpec(backdrop, hazeState, isDark, flat = true)
        CompositionLocalProvider(
            LocalFieldGlassSpec provides sectionFieldSpec
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
fun GardenPlanningFormTab(
    viewModel: GardenPlanningViewModel,
    isDark: Boolean,
    onSaved: () -> Unit,
    customPaletteColor: Color? = null,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null,
    lazyListState: LazyListState = rememberLazyListState(),
    showHeader: Boolean = true,
    themeMode: com.example.ui.AppThemeMode = com.example.ui.AppThemeMode.SYSTEM
) {
    val density = LocalDensity.current
    var floatingControlsHeightPx by remember { mutableStateOf(0) }
    val floatingControlsHeightDp = with(density) { floatingControlsHeightPx.toDp() }

    val gardenAccent = customPaletteColor ?: MaterialTheme.colorScheme.primary
    val formAccent = gardenAccent
    val isAmoled = themeMode == com.example.ui.AppThemeMode.AMOLED
    val kineticAccent = com.example.ui.theme.LocalAppPalette.current.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val kineticTextColor = matteStudioPrimaryText(isDark)
    val fallbackHaze = remember { HazeState() }
    val effectiveHaze = hazeState ?: LocalAppGlassHazeState.current ?: fallbackHaze
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val textFieldShape = appInputShape()
    val pillShape = textFieldShape

    var lastEdited by remember { mutableStateOf(LastEditedField.NONE) }
    var pendingUnsavedFormReceipt by remember { mutableStateOf<Pair<Uri, String>?>(null) }

    val serialNumber by viewModel.serialNumber.collectAsState()
    val isSerialLocked by viewModel.isSerialLocked.collectAsState()
    val farmerName by viewModel.farmerName.collectAsState()
    val farmerAddress by viewModel.farmerAddress.collectAsState()
    val contactNumber by viewModel.contactNumber.collectAsState()
    val totalKanalArea by viewModel.totalKanalArea.collectAsState()
    val plantsPerKanal by viewModel.plantsPerKanal.collectAsState()
    val totalPlants by viewModel.totalPlants.collectAsState()
    val costPerPlant by viewModel.costPerPlant.collectAsState()
    val plantVariety by viewModel.plantVariety.collectAsState()
    val rootStock by viewModel.rootStock.collectAsState()
    val saplingAge by viewModel.saplingAge.collectAsState()
    val feathers by viewModel.feathers.collectAsState()
    val plantOrigin by viewModel.plantOrigin.collectAsState()
    val amountPaid by viewModel.amountPaid.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val bookingDate by viewModel.bookingDate.collectAsState()
    val expectedDelivery by viewModel.expectedDelivery.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val selectedTemplate by viewModel.selectedTemplate.collectAsState()
    val editingEntryId by viewModel.editingEntryId.collectAsState()
    val varietyLines by viewModel.varietyLines.collectAsState()
    val isMultiVarietyEnabled by viewModel.isMultiVarietyEnabled.collectAsState()
    val allGardenEntries by viewModel.allEntries.collectAsState()
    val allCropRecords by remember { com.example.data.AppDatabase.getDatabase(context).cropRecordDao().getAllRecords() }.collectAsState(initial = emptyList())
    val savedFarmerContacts by remember { com.example.data.AppDatabase.getDatabase(context).farmerContactDao().getAllContacts() }.collectAsState(initial = emptyList())
    var showSavedFarmersSheet by remember { mutableStateOf(false) }
    var pendingDuplicateMatch by remember { mutableStateOf<DuplicateBookingMatch?>(null) }

    val inlinePhoneMatch by remember(contactNumber, farmerName, farmerAddress, savedFarmerContacts, allCropRecords, allGardenEntries) {
        derivedStateOf {
            if (farmerName.isNotBlank() && farmerAddress.isNotBlank()) null
            else SavedFarmerLookupHelper.findPhoneMatch(
                rawPhone = contactNumber,
                contacts = savedFarmerContacts,
                cropRecords = allCropRecords,
                gardenEntries = allGardenEntries
            )
        }
    }

    val matchingPreviousBookings by remember(contactNumber, allCropRecords, allGardenEntries, editingEntryId) {
        derivedStateOf {
            BookingLookupHelper.findMatchingBookings(
                rawInputPhone = contactNumber,
                cropRecords = allCropRecords,
                gardenEntries = allGardenEntries,
                excludeGardenId = editingEntryId
            )
        }
    }

    var isSaving by remember { mutableStateOf(false) }

    // Contact Number +91 Prefix Formatting & Selection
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

    // Contact Picker logic
    val processSelectedContact: (Uri) -> Unit = { contactUri ->
        try {
            var contactId: String? = null
            var displayName: String? = null

            context.contentResolver.query(
                contactUri,
                arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
                null, null, null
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
                contactId = try { ContentUris.parseId(contactUri).toString() } catch (e: Exception) { contactUri.lastPathSegment }
            }

            var phoneNum: String? = null
            if (!contactId.isNullOrEmpty()) {
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(contactId),
                    null
                )?.use { phoneCursor ->
                    val numIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    if (phoneCursor.moveToNext() && numIdx >= 0) {
                        phoneNum = phoneCursor.getString(numIdx)
                    }
                }
            }

            displayName?.takeIf { it.isNotBlank() }?.let { safeName ->
                viewModel.farmerName.value = safeName
            }
            phoneNum?.takeIf { it.isNotBlank() }?.let { safePhone ->
                val cleanDigits = safePhone.replace("[^0-9]".toRegex(), "")
                val tenDigits = if (cleanDigits.length > 10) cleanDigits.takeLast(10) else cleanDigits
                val formatted = prefix + tenDigits
                viewModel.contactNumber.value = formatted
            }
        } catch (e: Exception) {
            Log.e("GardenPlanning", "Error picking contact", e)
            Toast.makeText(context, "Failed to read contact details", Toast.LENGTH_SHORT).show()
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri -> if (uri != null) processSelectedContact(uri) }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try { contactPickerLauncher.launch(null) } catch (e: Exception) {
                Toast.makeText(context, "Unable to open contacts picker", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Contacts permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    val launchContactPicker = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            try { contactPickerLauncher.launch(null) } catch (e: Exception) {
                Toast.makeText(context, "Unable to open contacts", Toast.LENGTH_SHORT).show()
            }
        } else {
            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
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
            Log.e("GardenPlanning", "Speech recognizer not found", e)
            Toast.makeText(context, "Voice input not available on this device", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("GardenPlanning", "Failed to launch speech recognizer", e)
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

    // Date Pickers state & handler
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var datePickerInitialStr by remember { mutableStateOf("") }
    var datePickerOnSelected by remember { mutableStateOf<(String) -> Unit>({}) }

    val openDatePicker = { isBookingDate: Boolean ->
        datePickerInitialStr = if (isBookingDate) bookingDate else expectedDelivery
        datePickerOnSelected = { selected ->
            if (isBookingDate) {
                bookingDateTFV = TextFieldValue(text = selected, selection = TextRange(selected.length))
                viewModel.bookingDate.value = selected
            } else {
                expectedDeliveryTFV = TextFieldValue(text = selected, selection = TextRange(selected.length))
                viewModel.expectedDelivery.value = selected
            }
        }
        showDatePickerDialog = true
    }

    // Computed total cost
    val calculatedCost = viewModel.calculateTotalCost()
    val totalCostFormatted = AppFormatter.formatMoney(calculatedCost)

    val amountPaidDouble = viewModel.calculateAmountPaid()
    val remainingBalance = viewModel.calculateRemainingBalance()
    val previewMsg = viewModel.getGeneratedPreviewMessage()

    val isPureFlatForm = !LiquidGlassPreference.enabled && !MaterialLookPreference.enabled
    val isEditingGarden = editingEntryId != null
    val farmerComplete = farmerName.isNotBlank() && contactNumber.replace("[^0-9]".toRegex(), "").length >= 10
    val specsComplete = if (isMultiVarietyEnabled) {
        varietyLines.any { it.variety.isNotBlank() || it.totalPlants > 0 || it.quantity > 0 }
    } else {
        plantVariety.isNotBlank() || rootStock.isNotBlank()
    }
    val orchardComplete = calculatedCost > 0.0
    val paymentComplete = paymentStatus.isNotBlank()
    val datesComplete = bookingDate.isNotBlank()
    val notesComplete = notes.isNotBlank()
    val completedRequiredCount = listOf(farmerComplete, specsComplete, orchardComplete, datesComplete).count { it }
    val totalRequiredCount = 4

    val repeatFarmers = remember(allCropRecords, allGardenEntries) {
        extractRecentRepeatFarmers(allCropRecords, allGardenEntries)
    }
    val frequentVillages = remember(allCropRecords, allGardenEntries) {
        extractFrequentVillages(allCropRecords, allGardenEntries)
    }
    val selectedPaymentMode = remember(notes) { extractPaymentModeFromNotes(notes) }
    val hasAnyInput = farmerName.isNotBlank() ||
        (contactNumber.any { it.isDigit() } && contactNumber.filter { it.isDigit() }.removePrefix("91").isNotEmpty()) ||
        farmerAddress.isNotBlank() ||
        plantVariety.isNotBlank() ||
        totalKanalArea.isNotBlank() ||
        totalPlants.isNotBlank() ||
        costPerPlant.isNotBlank() ||
        notes.isNotBlank() ||
        varietyLines.isNotEmpty()

    var notesExpanded by remember(editingEntryId) {
        mutableStateOf(isEditingGarden || notes.isNotBlank())
    }
    LaunchedEffect(isEditingGarden) {
        if (isEditingGarden && notes.isNotBlank()) notesExpanded = true
    }

    val jumpSections = remember(
        farmerComplete,
        specsComplete,
        orchardComplete,
        paymentComplete,
        datesComplete
    ) {
        listOf(
            StudioJumpSection("farmer", "01", "Farmer", farmerComplete, "section_farmer_details"),
            StudioJumpSection("specs", "02", "Orchard", specsComplete, "section_garden_planning_specification"),
            StudioJumpSection("pricing", "03", "Scale & Cost", orchardComplete, "section_cost_quantity_details"),
            StudioJumpSection("payment", "04", "Payment", paymentComplete, "section_payment_status"),
            StudioJumpSection("dates", "05", "Dates", datesComplete, "section_schedule_dates")
        )
    }
    val scrollToSectionKey: (String) -> Unit = { targetKey ->
        val emittedKeys = listOf(
            "section_serial_number",
            "section_jump_stepper",
            "section_farmer_details",
            "section_garden_planning_specification",
            "section_cost_quantity_details",
            "section_payment_status",
            "section_schedule_dates",
            "section_special_instructions_notes",
            "section_actions",
            "bottom_spacer"
        )
        val idx = emittedKeys.indexOf(targetKey)
        if (idx >= 0) {
            scope.launch {
                lazyListState.animateScrollToItem(idx)
            }
        }
    }
    val displayQtyInt = remember(isMultiVarietyEnabled, varietyLines, totalPlants, totalKanalArea, plantsPerKanal) {
        if (isMultiVarietyEnabled && varietyLines.isNotEmpty()) {
            varietyLines.sumOf { if (it.totalPlants > 0) it.totalPlants else it.quantity }
        } else {
            totalPlants.toIntOrNull()
                ?: totalPlants.toDoubleOrNull()?.roundToInt()
                ?: run {
                    val area = totalKanalArea.toDoubleOrNull()
                    val densityVal = plantsPerKanal.toDoubleOrNull()
                    if (area != null && densityVal != null) Math.round(area * densityVal).toInt() else 0
                }
        }
    }
    val displayUnitRate = costPerPlant.toDoubleOrNull() ?: 0.0

    val scaleDisplayText = remember(isMultiVarietyEnabled, varietyLines, totalKanalArea, totalPlants) {
        val multiPlants = varietyLines.sumOf { if (it.totalPlants > 0) it.totalPlants else it.quantity }
        val areaLabel = totalKanalArea.trim().takeIf { it.isNotBlank() && it != "—" }?.let { "$it Kanal" }
        val plantsLabel = when {
            isMultiVarietyEnabled && multiPlants > 0 -> "$multiPlants Plants"
            totalPlants.trim().isNotBlank() && totalPlants.trim() != "—" -> "${totalPlants.trim()} Plants"
            else -> null
        }
        when {
            areaLabel != null && plantsLabel != null -> "$areaLabel · $plantsLabel"
            areaLabel != null -> areaLabel
            plantsLabel != null -> plantsLabel
            else -> "—"
        }
    }

    lazyListState.rememberScrollHapticFeedback()

    val newEntryPageBackdrop = rememberLayerBackdrop()
    val floatingControlsBackdrop: Backdrop? = if (backdrop != null) {
        rememberCombinedBackdrop(backdrop, newEntryPageBackdrop)
    } else {
        newEntryPageBackdrop
    }
    var additionalDetailsExpanded by remember(editingEntryId) {
        mutableStateOf(false)
    }
    var expandedFieldKey by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    LaunchedEffect(editingEntryId) {
        expandedFieldKey = null
        if (editingEntryId != null) {
            lazyListState.scrollToItem(0)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(newEntryPageBackdrop)
        ) {
            CompositionLocalProvider(
                LocalMatteStudioForm provides true,
                LocalNewEntryGlassBackdrop provides null
            ) {
                val innerShape = RoundedCornerShape(14.dp)
                val innerBg = accordionInputBackgroundColor(isDark = isDark, isAmoled = isAmoled)
                val innerBorder = accordionInnerBorderColor(isDark = isDark, isAmoled = isAmoled)

                val formOverscrollState = rememberIosElasticOverscrollState()
                DisablePlatformOverscroll {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .iosElasticOverscroll(
                            state = formOverscrollState,
                            containerEffect = !com.example.ui.theme.DisplayPreferences.squishyCardOverscrollEnabled
                        )
                        .scrollGlassSource()
                        .imePadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = (if (!showHeader) rememberScrollUnderHeaderTopPadding() else 12.dp) + floatingControlsHeightDp + 10.dp,
                        bottom = 116.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isEditingGarden) {
                        item(key = "section_edit_banner", contentType = "edit_banner") {
                            Box(
                                modifier = Modifier.squishyOverscrollItem(
                                    state = formOverscrollState,
                                    index = 0,
                                    role = SquishyOverscrollRole.HEADER
                                )
                            ) {
                                InsetEditModeBanner(
                                    serialNumber = serialNumber,
                                    accentColor = gardenAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onCancelEdit = {
                                        viewModel.clearForm()
                                        expandedFieldKey = null
                                    }
                                )
                            }
                        }
                    }

                    val cleanPhoneText = contactNumber.trim()
                    val cleanPhoneDigits = cleanPhoneText.filter { it.isDigit() }.removePrefix("91")
                    val phoneSummary = if (cleanPhoneDigits.isNotEmpty()) cleanPhoneText else ""
                    val gardenCleanNotes = notes.replace(Regex("""\[Payment Mode:\s*[^\]]+\]"""), "").trim()
                    val orderAccent = NewEntryFieldAccordionColors.Variety
                    val payAccent = NewEntryFieldAccordionColors.Paid
                    val payModeAccent = NewEntryFieldAccordionColors.PaymentMode
                    val bookingDateAccent = NewEntryFieldAccordionColors.BookingDate
                    val deliveryDateAccent = NewEntryFieldAccordionColors.DeliveryDate
                    val notesAccent = NewEntryFieldAccordionColors.Notes
                    val msgPreviewAccent = NewEntryFieldAccordionColors.MessagePreview

                    // ── BOOKING ──────────────────────────────────────────────
                    item(key = "heading_booking", contentType = "section_heading") {
                        Box(modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 0, role = SquishyOverscrollRole.CARD)) {
                            NewEntrySectionHeading(title = "Booking", isDark = isDark, isAmoled = isAmoled)
                        }
                    }

                    item(key = "section_booking", contentType = "form_section") {
                        NewEntryGlassSectionBox(
                            modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 0, role = SquishyOverscrollRole.CARD),
                            backdrop = backdrop,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            GroupedFieldAccordionRow(
                                title = "Serial Number",
                                summary = if (serialNumber.isNotBlank()) "#${serialNumber.trim()}" else "",
                                placeholder = "Auto or custom serial",
                                icon = Icons.Default.Tag,
                                iconBgColor = NewEntryFieldAccordionColors.Serial,
                                isExpanded = expandedFieldKey == "serial",
                                isFilled = serialNumber.isNotBlank(),
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onToggle = { expandedFieldKey = if (expandedFieldKey == "serial") "" else "serial" },
                                testTag = "garden_row_serial_number"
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
                                    onSaveSerial = { viewModel.lockSerialNumber() },
                                    onNewSerial = { viewModel.resetSerialNumber() },
                                    accentColor = NewEntryFieldAccordionColors.Serial,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    placeholderText = "e.g. GP-1001",
                                    inputTestTag = "garden_serial_number_input"
                                )
                            }
                        }
                        }
                    }

                    // ── FARMER DETAILS ───────────────────────────────────────
                    item(key = "heading_farmer", contentType = "section_heading") {
                        Box(modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 1, role = SquishyOverscrollRole.CARD)) {
                            NewEntrySectionHeading(title = "Farmer Details", isDark = isDark, isAmoled = isAmoled)
                        }
                    }

                    item(key = "section_farmer", contentType = "form_section") {
                        NewEntryGlassSectionBox(
                            modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 1, role = SquishyOverscrollRole.CARD),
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
                                onToggle = { expandedFieldKey = if (expandedFieldKey == "farmer_name") "" else "farmer_name" },
                                testTag = "garden_row_farmer_name"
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
                                    inputTestTag = "garden_farmer_name_input"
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
                        GroupedFieldAccordionRow(
                            title = "Phone Number",
                            summary = phoneSummary,
                            placeholder = "",
                            icon = Icons.Default.Phone,
                            iconBgColor = NewEntryFieldAccordionColors.Phone,
                            isExpanded = expandedFieldKey == "phone",
                            isFilled = cleanPhoneDigits.length >= 10,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "phone") "" else "phone" },
                            testTag = "garden_row_phone"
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
                                        if (cleanDigits.length > 10) {
                                            cleanDigits = cleanDigits.take(10)
                                        }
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
                                    placeholder = "9876543210",
                                    icon = Icons.Default.Phone,
                                    accentColor = NewEntryFieldAccordionColors.Phone,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    tabularNumerals = true,
                                    inputTestTag = "garden_contact_number_input",
                                    onFocusChangedExtra = { isFocused ->
                                        if (isFocused && (contactNumber.isEmpty() || !contactNumber.startsWith(prefix))) {
                                            viewModel.contactNumber.value = prefix
                                            contactTextFieldValue = TextFieldValue(
                                                text = prefix,
                                                selection = TextRange(prefix.length)
                                            )
                                        }
                                    },
                                    trailingContent = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { showSavedFarmersSheet = true },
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
                                                onClick = { launchContactPicker() },
                                                modifier = Modifier.testTag("contacts_picker_button")
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.ContactPhone,
                                                    contentDescription = "Pick from contacts",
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
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "address") "" else "address" },
                            testTag = "garden_row_address"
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
                                    placeholder = "e.g. Village Green Valley, Sector 4",
                                    icon = Icons.Default.LocationOn,
                                    accentColor = NewEntryFieldAccordionColors.Address,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = AppDefaultWordKeyboardOptions,
                                    inputTestTag = "garden_farmer_address_input"
                                )
                            }
                        }
                        }
                    }

                    // ── GARDEN SPECS & VARIETIES ─────────────────────────────
                    item(key = "heading_garden_specs", contentType = "section_heading") {
                        Box(modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 2, role = SquishyOverscrollRole.CARD)) {
                            NewEntrySectionHeading(title = "Garden Specs & Varieties", isDark = isDark, isAmoled = isAmoled)
                        }
                    }

                    item(key = "section_garden_specs", contentType = "form_section") {
                        NewEntryGlassSectionBox(
                            modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 2, role = SquishyOverscrollRole.CARD),
                            backdrop = backdrop,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            if (isMultiVarietyEnabled) {
                                val totalMultiPlants = varietyLines.sumOf { if (it.totalPlants > 0) it.totalPlants else it.quantity }
                                val multiSummary = buildList {
                                    add("${varietyLines.size} ${if (varietyLines.size == 1) "Variety" else "Varieties"}")
                                    if (totalMultiPlants > 0) add("$totalMultiPlants plants")
                                    if (calculatedCost > 0.0) add(AppFormatter.formatMoneyWhole(calculatedCost))
                                }.joinToString(" • ")

                                GroupedFieldAccordionRow(
                                    title = "Varieties (${varietyLines.size})",
                                    summary = multiSummary,
                                    placeholder = "Add plant varieties",
                                    icon = Icons.Default.Eco,
                                    iconBgColor = orderAccent,
                                    isExpanded = expandedFieldKey == "variety",
                                    isFilled = varietyLines.isNotEmpty(),
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onToggle = { expandedFieldKey = if (expandedFieldKey == "variety") "" else "variety" },
                                    testTag = "garden_row_multi_variety"
                                ) {
                                val varietyHaptics = rememberHaptics()
                                val varietyCardAccent = MaterialTheme.colorScheme.primary
                                val isDarkOrAmoled = isDark || isAmoled
                                val errorTint = if (isDarkOrAmoled) InsetDueDark else InsetDueLight
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("garden_multi_variety_section"),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp),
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
                                                tint = varietyCardAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Booking Varieties (${varietyLines.size})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = varietyCardAccent
                                            )
                                        }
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
                                                    varietyHaptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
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
                                        GardenPlanningVarietyLineCard(
                                            index = index,
                                            line = line,
                                            totalLinesCount = varietyLines.size,
                                            isDark = isDark,
                                            textFieldShape = textFieldShape,
                                            onUpdate = { updatedLine ->
                                                viewModel.updateVarietyLine(index, updatedLine)
                                            },
                                            onRemove = {
                                                viewModel.removeVarietyLine(index)
                                            },
                                            backdrop = backdrop
                                        )
                                    }

                                    if (varietyLines.isNotEmpty()) {
                                        val totalMultiPrice = calculateTotalAmountMultiVariety(varietyLines)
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
                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                                .testTag("garden_multi_variety_pricing_card"),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${varietyLines.size} ${if (varietyLines.size == 1) "variety" else "varieties"} • $totalMultiPlants plants",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = insetPrimaryTextColor(isDark),
                                                style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                                            )
                                            Text(
                                                text = AppFormatter.formatMoneyWhole(totalMultiPrice),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = varietyCardAccent,
                                                style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                                            )
                                        }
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
                                                varietyHaptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                val defaultPrice = varietyLines.lastOrNull()?.unitPrice
                                                    ?: viewModel.costPerPlant.value.toDoubleOrNull() ?: 0.0
                                                val defaultRs = varietyLines.lastOrNull()?.rootstock ?: viewModel.rootStock.value
                                                val defaultAge = varietyLines.lastOrNull()?.saplingAge?.trim()
                                                    ?.takeIf { it.isNotBlank() }
                                                    ?: viewModel.saplingAge.value.trim()
                                                val defaultDensity = varietyLines.lastOrNull()?.plantsPerKanal
                                                    ?: viewModel.plantsPerKanal.value.toIntOrNull() ?: 0
                                                viewModel.addVarietyLine(
                                                    VarietyLine(
                                                        variety = "",
                                                        rootstock = defaultRs,
                                                        feathers = "",
                                                        saplingAge = defaultAge,
                                                        kanalArea = 0.0,
                                                        plantsPerKanal = defaultDensity,
                                                        totalPlants = 0,
                                                        unitPrice = defaultPrice,
                                                        quantity = 0
                                                    )
                                                )
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("garden_add_another_variety_button"),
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
                    } else {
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
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "variety") "" else "variety" },
                            testTag = "garden_row_plant_variety"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetTextInputRow(
                                        label = "Plant Variety",
                                        value = plantVariety,
                                        onValueChange = { viewModel.plantVariety.value = capitalizeWordsNaturally(it) },
                                        placeholder = "e.g. Gala",
                                        icon = Icons.Outlined.LocalFlorist,
                                        accentColor = NewEntryFieldAccordionColors.Variety,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        inputTestTag = "garden_plant_variety_input"
                                    )

                                    InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .clickable { viewModel.enableMultiVariety() }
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
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Rootstock",
                            summary = rootStock.trim(),
                            placeholder = "",
                            icon = Icons.Default.Spa,
                            iconBgColor = NewEntryFieldAccordionColors.Rootstock,
                            isExpanded = expandedFieldKey == "rootstock",
                            isFilled = rootStock.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "rootstock") "" else "rootstock" },
                            testTag = "garden_row_rootstock"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetTextInputRow(
                                        label = "Rootstock",
                                        value = rootStock,
                                        onValueChange = { viewModel.rootStock.value = capitalizeWordsNaturally(it) },
                                        placeholder = "e.g. M9",
                                        icon = Icons.Default.Spa,
                                        accentColor = NewEntryFieldAccordionColors.Rootstock,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        inputTestTag = "garden_root_stock_input"
                                    )
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Sapling Age",
                            summary = saplingAge.trim(),
                            placeholder = "",
                            icon = Icons.Default.HourglassTop,
                            iconBgColor = NewEntryFieldAccordionColors.SaplingAge,
                            isExpanded = expandedFieldKey == "sapling_age",
                            isFilled = saplingAge.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "sapling_age") "" else "sapling_age" },
                            testTag = "garden_row_sapling_age"
                        ) {
                                var ageDropdownExpanded by remember { mutableStateOf(false) }
                                val saplingAgeOptions = listOf("1 Year", "2 Years", "3 Years", "4 Years", "Grafted / Budded")
                                var ageAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                                val ageRecoil = rememberMorphTriggerRecoilController(intensity = 0.40f)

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
                                            .onGloballyPositioned { ageAnchorBounds = it.boundsInWindow() }
                                            .morphMenuTriggerRecoil(controller = ageRecoil)
                                    ) {
                                        InsetSelectorRow(
                                            label = "Sapling Age",
                                            value = saplingAge,
                                            placeholder = "Select Age",
                                            icon = Icons.Default.HourglassTop,
                                            accentColor = NewEntryFieldAccordionColors.SaplingAge,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            onClick = { ageDropdownExpanded = true },
                                            testTag = "garden_sapling_age_input"
                                        )
                                        MorphPopupMenu(
                                            expanded = ageDropdownExpanded,
                                            anchorBounds = ageAnchorBounds,
                                            onDismissRequest = { ageDropdownExpanded = false },
                                            triggerRecoil = ageRecoil
                                        ) {
                                            saplingAgeOptions.forEach { age ->
                                                DropdownMenuItem(
                                                    text = { Text(age) },
                                                    onClick = {
                                                        viewModel.saplingAge.value = age
                                                        ageDropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Plant Origin",
                            summary = plantOrigin.trim(),
                            placeholder = "",
                            icon = Icons.Default.Yard,
                            iconBgColor = NewEntryFieldAccordionColors.PlantOrigin,
                            isExpanded = expandedFieldKey == "plant_origin",
                            isFilled = plantOrigin.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "plant_origin") "" else "plant_origin" },
                            testTag = "garden_row_plant_origin"
                        ) {
                                var originDropdownExpanded by remember { mutableStateOf(false) }
                                val plantOriginOptions = listOf("Local Plants", "Imported Plants")
                                var originAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                                val originRecoil = rememberMorphTriggerRecoilController(intensity = 0.40f)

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
                                            .onGloballyPositioned { originAnchorBounds = it.boundsInWindow() }
                                            .morphMenuTriggerRecoil(controller = originRecoil)
                                    ) {
                                        InsetSelectorRow(
                                            label = "Plant Origin",
                                            value = plantOrigin,
                                            placeholder = "Select Origin",
                                            icon = Icons.Default.Yard,
                                            accentColor = NewEntryFieldAccordionColors.PlantOrigin,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            onClick = { originDropdownExpanded = true },
                                            testTag = "garden_plant_origin_input"
                                        )
                                        MorphPopupMenu(
                                            expanded = originDropdownExpanded,
                                            anchorBounds = originAnchorBounds,
                                            onDismissRequest = { originDropdownExpanded = false },
                                            triggerRecoil = originRecoil
                                        ) {
                                            plantOriginOptions.forEach { originOption ->
                                                DropdownMenuItem(
                                                    text = { Text(originOption) },
                                                    onClick = {
                                                        viewModel.plantOrigin.value = originOption
                                                        originDropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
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
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "feathers") "" else "feathers" },
                            testTag = "garden_row_feathers"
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
                                        placeholder = "e.g. 3, 3F, 5A, 2-3, 3+",
                                        icon = Icons.Default.Nature,
                                        accentColor = NewEntryFieldAccordionColors.Feathers,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            capitalization = KeyboardCapitalization.Characters
                                        ),
                                        inputTestTag = "garden_feathers_input"
                                    )
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Kanal Area",
                            summary = if (totalKanalArea.isNotBlank() && totalKanalArea != "—") "${totalKanalArea.trim()} Kanal" else "",
                            placeholder = "",
                            icon = Icons.Default.Straighten,
                            iconBgColor = NewEntryFieldAccordionColors.Area,
                            isExpanded = expandedFieldKey == "kanal_area",
                            isFilled = totalKanalArea.toDoubleOrNull()?.let { it > 0.0 } == true,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "kanal_area") "" else "kanal_area" },
                            testTag = "garden_row_kanal_area"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetNumericValueRow(
                                        label = "Kanal Area *",
                                        value = totalKanalArea,
                                        onValueChange = { newArea ->
                                            viewModel.totalKanalArea.value = newArea
                                            lastEdited = LastEditedField.AREA
                                            val area = newArea.toDoubleOrNull()
                                            val density = plantsPerKanal.toDoubleOrNull()
                                            if (newArea.isBlank()) {
                                                viewModel.totalPlants.value = ""
                                            } else if (density == null || density <= 0) {
                                                viewModel.totalPlants.value = "—"
                                            } else if (area != null) {
                                                val calcPlants = Math.round(area * density).toInt()
                                                viewModel.totalPlants.value = if (calcPlants > 0) calcPlants.toString() else "0"
                                            } else {
                                                viewModel.totalPlants.value = "—"
                                            }
                                            viewModel.recalculatePaymentStatus()
                                        },
                                        placeholder = "0.0",
                                        unitSuffix = "Kanal",
                                        icon = Icons.Default.Straighten,
                                        accentColor = NewEntryFieldAccordionColors.Area,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        inputTestTag = "garden_kanal_area_input"
                                    )
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Plants / Kanal",
                            summary = if (plantsPerKanal.isNotBlank()) "${plantsPerKanal.trim()} / Kanal" else "",
                            placeholder = "",
                            icon = Icons.Default.GridView,
                            iconBgColor = NewEntryFieldAccordionColors.Density,
                            isExpanded = expandedFieldKey == "density",
                            isFilled = plantsPerKanal.toDoubleOrNull()?.let { it > 0.0 } == true,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "density") "" else "density" },
                            testTag = "garden_row_plants_per_kanal"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetNumericValueRow(
                                        label = "Plants / Kanal *",
                                        value = plantsPerKanal,
                                        onValueChange = { newDensityStr ->
                                            viewModel.plantsPerKanal.value = newDensityStr
                                            val density = newDensityStr.toDoubleOrNull()
                                            if (lastEdited == LastEditedField.TOTAL_PLANTS) {
                                                val plants = totalPlants.toDoubleOrNull()
                                                if (totalPlants.isBlank()) {
                                                    viewModel.totalKanalArea.value = ""
                                                } else if (density == null || density <= 0) {
                                                    viewModel.totalKanalArea.value = "—"
                                                } else if (plants != null) {
                                                    val calcArea = plants / density
                                                    val formattedKanal = if (calcArea % 1.0 == 0.0) {
                                                        calcArea.toInt().toString()
                                                    } else {
                                                        String.format(java.util.Locale.US, "%.2f", calcArea)
                                                    }
                                                    viewModel.totalKanalArea.value = formattedKanal
                                                } else {
                                                    viewModel.totalKanalArea.value = "—"
                                                }
                                            } else {
                                                val area = totalKanalArea.toDoubleOrNull()
                                                if (totalKanalArea.isBlank()) {
                                                    viewModel.totalPlants.value = ""
                                                } else if (density == null || density <= 0) {
                                                    viewModel.totalPlants.value = "—"
                                                } else if (area != null) {
                                                    val calcPlants = Math.round(area * density).toInt()
                                                    viewModel.totalPlants.value = if (calcPlants > 0) calcPlants.toString() else "0"
                                                } else {
                                                    viewModel.totalPlants.value = "—"
                                                }
                                            }
                                            viewModel.recalculatePaymentStatus()
                                        },
                                        placeholder = "100",
                                        icon = Icons.Default.GridView,
                                        accentColor = NewEntryFieldAccordionColors.Density,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        inputTestTag = "garden_plants_per_kanal_input"
                                    )
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        val plantChipValues = listOf(50, 100, 200, 500, 1000)
                        GroupedFieldAccordionRow(
                            title = "Total Plants",
                            summary = if (totalPlants.isNotBlank() && totalPlants != "—") "${totalPlants.trim()} plants" else "",
                            placeholder = "",
                            icon = Icons.Default.Inventory2,
                            iconBgColor = NewEntryFieldAccordionColors.Quantity,
                            isExpanded = expandedFieldKey == "total_plants",
                            isFilled = totalPlants.toDoubleOrNull()?.let { it > 0.0 } == true,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "total_plants") "" else "total_plants" },
                            testTag = "garden_row_total_plants"
                        ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetNumericValueRow(
                                        label = "Total Plants *",
                                        value = totalPlants,
                                        onValueChange = { newPlantsStr ->
                                            viewModel.totalPlants.value = newPlantsStr
                                            lastEdited = LastEditedField.TOTAL_PLANTS
                                            val plants = newPlantsStr.toDoubleOrNull()
                                            val density = plantsPerKanal.toDoubleOrNull()
                                            if (newPlantsStr.isBlank()) {
                                                viewModel.totalKanalArea.value = ""
                                            } else if (density == null || density <= 0) {
                                                viewModel.totalKanalArea.value = "—"
                                            } else if (plants != null) {
                                                val calcArea = plants / density
                                                val formattedKanal = if (calcArea % 1.0 == 0.0) {
                                                    calcArea.toInt().toString()
                                                } else {
                                                    String.format(java.util.Locale.US, "%.2f", calcArea)
                                                }
                                                viewModel.totalKanalArea.value = formattedKanal
                                            } else {
                                                viewModel.totalKanalArea.value = "—"
                                            }
                                            viewModel.recalculatePaymentStatus()
                                        },
                                        placeholder = "0",
                                        icon = Icons.Default.Inventory2,
                                        accentColor = NewEntryFieldAccordionColors.Quantity,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        inputTestTag = "garden_total_plants_input",
                                        selectedChipLabel = totalPlants.trim().takeIf { v -> plantChipValues.any { it.toString() == v } },
                                        quickChips = plantChipValues.map { qty ->
                                            qty.toString() to {
                                                viewModel.totalPlants.value = qty.toString()
                                                lastEdited = LastEditedField.TOTAL_PLANTS
                                                val densityVal = plantsPerKanal.toDoubleOrNull()
                                                if (densityVal != null && densityVal > 0) {
                                                    val calcArea = qty / densityVal
                                                    val formattedKanal = if (calcArea % 1.0 == 0.0) {
                                                        calcArea.toInt().toString()
                                                    } else {
                                                        String.format(java.util.Locale.US, "%.2f", calcArea)
                                                    }
                                                    viewModel.totalKanalArea.value = formattedKanal
                                                }
                                                viewModel.recalculatePaymentStatus()
                                            }
                                        }
                                    )
                                }
                            }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        val areaVal = totalKanalArea.toDoubleOrNull()
                        val plantsVal = plantsPerKanal.toDoubleOrNull()
                        val totalPVal = totalPlants.toDoubleOrNull()
                            ?: (if (areaVal != null && plantsVal != null) areaVal * plantsVal else null)
                        val costVal = costPerPlant.toDoubleOrNull()
                        val isAllCostFieldsFilled = totalPVal != null && totalPVal > 0 && costVal != null && costVal > 0

                        GroupedFieldAccordionRow(
                            title = "Cost / Plant",
                            summary = if (costPerPlant.isNotBlank()) "₹${costPerPlant.trim()} / plant" else "",
                            placeholder = "",
                            icon = Icons.Default.CurrencyRupee,
                            iconBgColor = NewEntryFieldAccordionColors.Rate,
                            isExpanded = expandedFieldKey == "rate",
                            isFilled = costVal?.let { it > 0.0 } == true,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "rate") "" else "rate" },
                            testTag = "garden_row_cost_per_plant"
                        ) {
                                val rememberedRate = remember(plantVariety, costPerPlant) {
                                    val saved = com.example.data.VarietyRateMemory.getLastRate(context, "Garden Planning", plantVariety)
                                    val cur = costPerPlant.toDoubleOrNull()
                                    if (saved != null && (costPerPlant.isBlank() || cur == null || kotlin.math.abs(cur - saved) > 0.001)) saved else null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(innerShape)
                                        .background(innerBg, innerShape)
                                        .border(1.5.dp, innerBorder, innerShape)
                                ) {
                                    InsetNumericValueRow(
                                        label = "Cost / Plant *",
                                        value = costPerPlant,
                                        onValueChange = {
                                            viewModel.costPerPlant.value = it
                                            viewModel.recalculatePaymentStatus()
                                        },
                                        placeholder = "0",
                                        unitPrefix = "₹",
                                        icon = Icons.Default.CurrencyRupee,
                                        accentColor = NewEntryFieldAccordionColors.Rate,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        inputTestTag = "garden_cost_per_plant_input",
                                        belowRowContent = if (rememberedRate != null || (isAllCostFieldsFilled && totalPVal != null && costVal != null)) {
                                            {
                                                if (rememberedRate != null) {
                                                    val formatted = com.example.data.VarietyRateMemory.formatRate(rememberedRate)
                                                    LastRateQuickFillPill(
                                                        formattedRate = formatted,
                                                        accentColor = NewEntryFieldAccordionColors.Rate,
                                                        isDark = isDark,
                                                        isAmoled = isAmoled,
                                                        onApply = {
                                                            viewModel.costPerPlant.value = formatted
                                                            viewModel.recalculatePaymentStatus()
                                                        }
                                                    )
                                                }
                                                if (isAllCostFieldsFilled && totalPVal != null && costVal != null) {
                                                    val calcTotalCost = totalPVal * costVal
                                                    val calculatedTotalPlants = Math.round(totalPVal).toInt()
                                                    val areaDisplay = areaVal?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "—"
                                                    val plantsDisplay = plantsVal?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "—"
                                                    Text(
                                                        text = "$areaDisplay Kanal × $plantsDisplay/Kanal = ${AppFormatter.formatNumber(calculatedTotalPlants)} plants • ${AppFormatter.formatMoneyWhole(calcTotalCost)}",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = NewEntryFieldAccordionColors.Rate,
                                                        style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                                                        modifier = Modifier.testTag("garden_total_cost_card")
                                                    )
                                                }
                                            }
                                        } else {
                                            null
                                        }
                                    )
                                }
                            }
                        }
                        }
                    }

                    // ── PAYMENT & BILLING ────────────────────────────────────
                    item(key = "heading_payment", contentType = "section_heading") {
                        Box(modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 3, role = SquishyOverscrollRole.CARD)) {
                            NewEntrySectionHeading(title = "Payment & Billing", isDark = isDark, isAmoled = isAmoled)
                        }
                    }

                    item(key = "section_payment", contentType = "form_section") {
                        NewEntryGlassSectionBox(
                            modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 3, role = SquishyOverscrollRole.CARD),
                            backdrop = backdrop,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            val paidSummary = when {
                                calculatedCost > 0.0 -> "Paid ${AppFormatter.formatMoneyWhole(amountPaidDouble)} • Due ${AppFormatter.formatMoneyWhole(remainingBalance)}"
                                amountPaidDouble > 0.0 -> AppFormatter.formatMoneyWhole(amountPaidDouble)
                                else -> ""
                            }
                            GroupedFieldAccordionRow(
                                title = "Advance / Paid",
                                summary = paidSummary,
                                placeholder = "",
                                icon = Icons.Default.AccountBalanceWallet,
                                iconBgColor = payAccent,
                                isExpanded = expandedFieldKey == "paid",
                                isFilled = amountPaidDouble > 0.0,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onToggle = { expandedFieldKey = if (expandedFieldKey == "paid") "" else "paid" },
                                testTag = "garden_row_amount_paid"
                            ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                val selectedSplitLabel = when {
                                    calculatedCost <= 0.0 -> null
                                    amountPaidDouble <= 0.0 -> "0%"
                                    kotlin.math.abs(amountPaidDouble - calculatedCost) < 1.0 -> "Full"
                                    kotlin.math.abs(amountPaidDouble - (calculatedCost * 0.5)) < 2.0 -> "50%"
                                    kotlin.math.abs(amountPaidDouble - (calculatedCost * 0.25)) < 2.0 -> "25%"
                                    else -> null
                                }
                                InsetNumericValueRow(
                                    label = "Advance / Paid",
                                    value = amountPaid,
                                    onValueChange = { viewModel.onAmountPaidChanged(it) },
                                    placeholder = "0",
                                    unitPrefix = "₹",
                                    icon = Icons.Default.AccountBalanceWallet,
                                    accentColor = payAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    inputTestTag = "garden_amount_paid_input",
                                    selectedChipLabel = selectedSplitLabel,
                                    chipHaptic = com.example.ui.haptics.Haptic.Select,
                                    belowRowContent = if (calculatedCost > 0.0) {
                                        {
                                            AdvanceSummaryPill(
                                                paidAmount = amountPaidDouble,
                                                dueAmount = remainingBalance,
                                                isDark = isDark,
                                                isAmoled = isAmoled
                                            )
                                        }
                                    } else null,
                                    quickChips = listOf(
                                        "0%" to {
                                            viewModel.onAmountPaidChanged("0")
                                            viewModel.paymentStatus.value = "Unpaid"
                                        },
                                        "25%" to {
                                            val target = if (calculatedCost > 0.0) calculatedCost * 0.25 else 0.0
                                            viewModel.onAmountPaidChanged(formatRoundedRupeeInput(target))
                                            viewModel.paymentStatus.value = if (target > 0.0) "Advance Paid" else "Unpaid"
                                        },
                                        "50%" to {
                                            val target = if (calculatedCost > 0.0) calculatedCost * 0.5 else 0.0
                                            viewModel.onAmountPaidChanged(formatRoundedRupeeInput(target))
                                            viewModel.paymentStatus.value = if (target > 0.0) "Advance Paid" else "Unpaid"
                                        },
                                        "Full" to {
                                            viewModel.onAmountPaidChanged(formatRoundedRupeeInput(calculatedCost))
                                            viewModel.paymentStatus.value = if (calculatedCost > 0.0) "Paid" else "Unpaid"
                                        }
                                    )
                                )
                            }
                        }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Payment Mode",
                            summary = selectedPaymentMode.trim(),
                            placeholder = "Cash, mPay, GPay, Bank or Cheque",
                            icon = Icons.Default.Payments,
                            iconBgColor = payModeAccent,
                            isExpanded = expandedFieldKey == "payment_mode",
                            isFilled = selectedPaymentMode.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "payment_mode") "" else "payment_mode" },
                            testTag = "garden_row_payment_mode"
                        ) {
                            val paymentModes = listOf("Cash", "mPay", "GPay", "Bank", "Cheque")
                            val modeHaptics = com.example.ui.haptics.rememberHaptics()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                                    .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Select Payment Mode",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = insetSecondaryTextColor(isDark)
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    items(
                                        items = paymentModes,
                                        key = { it },
                                        contentType = { "payment_mode_chip" }
                                    ) { mode ->
                                        val isModeSelected = selectedPaymentMode.equals(mode, ignoreCase = true)
                                        val chipBg = if (isModeSelected) {
                                            payModeAccent
                                        } else {
                                            payModeAccent.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f)
                                        }
                                        val chipFg = if (isModeSelected) {
                                            Color.White
                                        } else {
                                            if (isDark) Color(0xFFE2E8F0) else payModeAccent
                                        }
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(CircleShape)
                                                .background(chipBg, CircleShape)
                                                .clickable {
                                                    modeHaptics.play(com.example.ui.haptics.Haptic.Tick)
                                                    viewModel.notes.value = applyPaymentModeToNotes(notes, mode)
                                                }
                                                .padding(horizontal = 13.dp, vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = chipFg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }

                    // ── DELIVERY & DATES ─────────────────────────────────────
                    item(key = "heading_dates", contentType = "section_heading") {
                        Box(modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 4, role = SquishyOverscrollRole.CARD)) {
                            NewEntrySectionHeading(title = "Delivery & Dates", isDark = isDark, isAmoled = isAmoled)
                        }
                    }

                    item(key = "section_dates", contentType = "form_section") {
                        NewEntryGlassSectionBox(
                            modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 4, role = SquishyOverscrollRole.CARD),
                            backdrop = backdrop,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            GroupedFieldAccordionRow(
                                title = "Booking Date",
                                summary = bookingDate.trim(),
                                placeholder = "DD/MM/YYYY",
                                icon = Icons.Default.Event,
                                iconBgColor = bookingDateAccent,
                                isExpanded = expandedFieldKey == "booking_date",
                                isFilled = bookingDate.isNotBlank(),
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onToggle = { expandedFieldKey = if (expandedFieldKey == "booking_date") "" else "booking_date" },
                                testTag = "garden_row_booking_date"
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
                                    icon = Icons.Default.CalendarMonth,
                                    accentColor = bookingDateAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    tabularNumerals = true,
                                    inputTestTag = "garden_booking_date_input",
                                    trailingContent = {
                                        IconButton(
                                            onClick = { openDatePicker(true) },
                                            modifier = Modifier.testTag("garden_booking_date_picker_button")
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = "Select Booking Date",
                                                tint = bookingDateAccent,
                                                modifier = Modifier.size(19.dp)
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
                            placeholder = "DD/MM/YYYY",
                            icon = Icons.Default.LocalShipping,
                            iconBgColor = deliveryDateAccent,
                            isExpanded = expandedFieldKey == "delivery_date",
                            isFilled = expectedDelivery.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "delivery_date") "" else "delivery_date" },
                            testTag = "garden_row_delivery_date"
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
                                    accentColor = deliveryDateAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    tabularNumerals = true,
                                    inputTestTag = "garden_expected_delivery_input",
                                    trailingContent = {
                                        IconButton(
                                            onClick = { openDatePicker(false) },
                                            modifier = Modifier.testTag("garden_expected_delivery_picker_button")
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.LocalShipping,
                                                contentDescription = "Select Expected Delivery Date",
                                                tint = deliveryDateAccent,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    },
                                    belowRowContent = {
                                        DeliveryQuickDateChipsRow(
                                            currentDate = expectedDelivery,
                                            accentColor = deliveryDateAccent,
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

                    // ── ADDITIONAL DETAILS ───────────────────────────────────
                    item(key = "heading_additional", contentType = "section_heading") {
                        Box(modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 5, role = SquishyOverscrollRole.CARD)) {
                            NewEntrySectionHeading(title = "Additional Details", isDark = isDark, isAmoled = isAmoled)
                        }
                    }

                    item(key = "section_additional", contentType = "form_section") {
                        NewEntryGlassSectionBox(
                            modifier = Modifier.squishyOverscrollItem(formOverscrollState, index = 5, role = SquishyOverscrollRole.CARD),
                            backdrop = backdrop,
                            isDark = isDark,
                            isAmoled = isAmoled
                        ) {
                            GroupedFieldAccordionRow(
                                title = "Notes / Inspection Remarks",
                                summary = gardenCleanNotes,
                                placeholder = "Special instructions or land conditions",
                                icon = Icons.Default.Description,
                                iconBgColor = notesAccent,
                                isExpanded = expandedFieldKey == "notes",
                                isFilled = gardenCleanNotes.isNotBlank(),
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onToggle = { expandedFieldKey = if (expandedFieldKey == "notes") "" else "notes" },
                                testTag = "garden_row_additional_notes"
                            ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                            ) {
                                InsetTextInputRow(
                                    label = "Notes / Inspection Remarks",
                                    value = notes,
                                    onValueChange = { viewModel.notes.value = capitalizeWordsNaturally(it) },
                                    placeholder = "Special instructions or land conditions...",
                                    icon = Icons.Default.Description,
                                    accentColor = notesAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    singleLine = false,
                                    minLines = 2,
                                    maxLines = 4,
                                    keyboardOptions = AppDefaultWordKeyboardOptions,
                                    inputTestTag = "garden_notes_input",
                                    trailingContent = {
                                        IconButton(
                                            onClick = {
                                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                                    launchSpeechToText()
                                                } else {
                                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            },
                                            modifier = Modifier.testTag("garden_notes_voice_input_button")
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Mic,
                                                contentDescription = "Voice Input",
                                                tint = notesAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                )
                            }
                        }
                        GroupedSectionRowDivider(isDark = isDark, isAmoled = isAmoled)
                        GroupedFieldAccordionRow(
                            title = "Message Preview",
                            summary = selectedTemplate.trim(),
                            placeholder = "Preview & share booking message",
                            icon = Icons.Default.Message,
                            iconBgColor = msgPreviewAccent,
                            isExpanded = expandedFieldKey == "message_preview",
                            isFilled = previewMsg.isNotBlank(),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onToggle = { expandedFieldKey = if (expandedFieldKey == "message_preview") "" else "message_preview" },
                            testTag = "garden_row_message_preview"
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(innerBg, innerShape)
                                    .border(1.5.dp, innerBorder, innerShape)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                MessagePreviewComponent(
                                    selectedTemplate = selectedTemplate,
                                    onSelectTemplate = { viewModel.selectedTemplate.value = it },
                                    generatedMessage = previewMsg,
                                    isDark = isDark,
                                    backdrop = backdrop,
                                    hazeState = effectiveHaze
                                )
                            }
                        }
                        }
                    }

                    // Inline Summary + Primary 54.dp Pill Save Button + Secondary Actions
                    item(key = "section_actions", contentType = "actions") {
                        val gardenSaveHaptics = com.example.ui.haptics.rememberHaptics()
                        val saveLabel = remember(editingEntryId, calculatedCost) {
                            val prefixText = if (editingEntryId != null) "Update Booking" else "Save Booking"
                            if (calculatedCost > 0.0) {
                                "$prefixText • ${AppFormatter.formatMoneyWhole(calculatedCost)}"
                            } else {
                                prefixText
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squishyOverscrollItem(
                                    state = formOverscrollState,
                                    index = 6,
                                    role = SquishyOverscrollRole.CARD
                                )
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NewEntrySettingsSummaryCard(
                                totalAmount = calculatedCost,
                                paidAmount = amountPaidDouble,
                                dueAmount = remainingBalance,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                backdrop = backdrop
                            )

                            val commitGardenSave: () -> Unit = {
                                if (!isSaving) {
                                    isSaving = true
                                    val wasNew = editingEntryId == null
                                    val confirmMsgSnapshot = previewMsg.ifBlank {
                                        "Asalamualaikum${if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""}, your Garden Planning booking #$serialNumber has been confirmed with BaagBaan Boi."
                                    }
                                    scope.launch {
                                        val success = viewModel.saveEntrySync(
                                            onSuccess = { saved ->
                                                if (saved.costPerPlant > 0.0 && saved.plantVariety.isNotBlank()) {
                                                    com.example.data.VarietyRateMemory.saveRate(
                                                        context = context,
                                                        serviceType = "Garden Planning",
                                                        variety = saved.plantVariety,
                                                        rate = saved.costPerPlant
                                                    )
                                                }
                                                if (wasNew) {
                                                    val totalPlantsCount = Math.round(saved.totalKanalArea * saved.plantsPerKanal).toInt()
                                                    val rData = ReceiptData(
                                                        serialNumber = saved.serialNumber.ifBlank { "N/A" },
                                                        bookingDate = saved.bookingDate.ifBlank { "N/A" },
                                                        farmerName = saved.farmerName.ifBlank { "N/A" },
                                                        contactNumber = saved.contactNumber.ifBlank { "N/A" },
                                                        address = saved.farmerAddress.ifBlank { "N/A" },
                                                        orchardLocation = saved.farmerAddress.ifBlank { "N/A" },
                                                        serviceCategory = "Garden Planning",
                                                        plantVariety = saved.plantVariety.ifBlank { "Apple Plants" },
                                                        quantity = totalPlantsCount.toString(),
                                                        totalAmount = saved.totalCost,
                                                        amountPaid = saved.amountPaid,
                                                        remainingBalance = saved.remainingBalance,
                                                        paymentStatus = saved.paymentStatus,
                                                        expectedDelivery = saved.expectedDelivery.ifBlank { "TBD" },
                                                        plantOrigin = saved.plantOrigin.ifBlank { "Local Plants" },
                                                        feathers = saved.feathers,
                                                        saplingAge = saved.saplingAge.trim(),
                                                        rootstock = saved.rootStock,
                                                        recordType = "gardenplanning",
                                                        recordId = saved.id,
                                                        totalKanalArea = saved.totalKanalArea,
                                                        costPerPlant = saved.costPerPlant,
                                                        varietyLinesJson = saved.varietyLinesJson
                                                    )
                                                    PostSaveBookingActionState.show(
                                                        PostSaveBookingSnapshot(
                                                            serialNumber = saved.serialNumber,
                                                            farmerName = saved.farmerName,
                                                            contactNumber = saved.contactNumber,
                                                            serviceCategory = "Garden Planning",
                                                            recordType = "gardenplanning",
                                                            receiptData = rData,
                                                            confirmationMessage = if (confirmMsgSnapshot.startsWith("Asalamualaikum", ignoreCase = true)) {
                                                                confirmMsgSnapshot
                                                            } else {
                                                                "Asalamualaikum ${saved.farmerName.trim()}, $confirmMsgSnapshot"
                                                            }
                                                        )
                                                    )
                                                }
                                            }
                                        )
                                        isSaving = false
                                        if (success) {
                                            expandedFieldKey = null
                                            gardenSaveHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                                            onSaved()
                                        } else {
                                            gardenSaveHaptics.play(com.example.ui.haptics.Haptic.Error, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                                        }
                                    }
                                }
                            }

                            val gardenSaveInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            Button(
                                onClick = {
                                    if (isSaving) return@Button
                                    gardenSaveHaptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                    if (editingEntryId == null) {
                                        val dup = SavedFarmerLookupHelper.findDuplicateGardenBooking(
                                            existingEntries = allGardenEntries,
                                            phone = contactNumber,
                                            farmerName = farmerName,
                                            bookingDate = bookingDate
                                        )
                                        if (dup != null) {
                                            pendingDuplicateMatch = dup
                                        } else {
                                            commitGardenSave()
                                        }
                                    } else {
                                        commitGardenSave()
                                    }
                                },
                                interactionSource = gardenSaveInteractionSource,
                                shape = CircleShape,
                                enabled = !isSaving,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = gardenAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .expressivePressMorph(
                                        interactionSource = gardenSaveInteractionSource,
                                        restingCornerDp = 28.dp,
                                        pressedCornerDp = 14.dp
                                    )
                                    .testTag("garden_save_button")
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
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = Color.White,
                                    style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            val isDarkAction = isDark || isAmoled
                            val waActionColor = if (isDarkAction) Color(0xFF34D399) else Color(0xFF15803D)
                            val smsActionColor = if (isDarkAction) Color(0xFF38BDF8) else Color(0xFF0369A1)
                            val receiptActionColor = if (isDarkAction) Color(0xFFFB7185) else Color(0xFFBE123C)
                            val actionBgAlpha = if (isDarkAction) 0.18f else 0.12f
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (contactNumber.isBlank()) {
                                            Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val cleanPhone = contactNumber.replace("[^0-9]".toRegex(), "")
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                data = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(previewMsg)}")
                                            }
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = waActionColor.copy(alpha = actionBgAlpha),
                                        contentColor = waActionColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("send_text_via_whatsapp_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = null,
                                        tint = waActionColor,
                                        keepTint = true,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                Button(
                                    onClick = {
                                        if (contactNumber.isBlank()) {
                                            Toast.makeText(context, "Please enter farmer's contact phone number first", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                data = Uri.parse("smsto:${contactNumber}")
                                                putExtra("sms_body", previewMsg)
                                            }
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Messaging app not found", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = smsActionColor.copy(alpha = actionBgAlpha),
                                        contentColor = smsActionColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("send_text_via_sms_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Message,
                                        contentDescription = null,
                                        tint = smsActionColor,
                                        keepTint = true,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("SMS", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                Button(
                                    onClick = {
                                        val area = totalKanalArea.toDoubleOrNull() ?: 0.0
                                        val plants = plantsPerKanal.toDoubleOrNull()?.toInt() ?: plantsPerKanal.toIntOrNull() ?: 0
                                        val isMulti = isMultiVarietyEnabled && varietyLines.isNotEmpty()
                                        val totalPlantsCount = if (isMulti) varietyLines.sumOf { it.quantity } else Math.round(area * plants).toInt()
                                        val totalAmount = calculatedCost
                                        val vLinesJson = if (isMulti) serializeVarietyLines(varietyLines.filter { it.variety.isNotBlank() || it.quantity > 0 }) else ""
                                        val cost = costPerPlant.toDoubleOrNull() ?: 0.0
                                        val receiptData = ReceiptData(
                                            serialNumber = serialNumber,
                                            bookingDate = bookingDate,
                                            farmerName = farmerName,
                                            contactNumber = contactNumber,
                                            address = farmerAddress,
                                            orchardLocation = farmerAddress,
                                            serviceCategory = "Garden Planning",
                                            plantVariety = plantVariety.ifBlank { "Apple Plants" },
                                            quantity = totalPlantsCount.toString(),
                                            totalAmount = totalAmount,
                                            amountPaid = amountPaidDouble,
                                            remainingBalance = remainingBalance,
                                            paymentStatus = paymentStatus,
                                            expectedDelivery = expectedDelivery,
                                            plantOrigin = plantOrigin.ifBlank { "Local Plants" },
                                            feathers = feathers,
                                            saplingAge = saplingAge.trim(),
                                            rootstock = rootStock,
                                            recordType = "gardenplanning",
                                            totalKanalArea = area,
                                            costPerPlant = cost,
                                            varietyLinesJson = vLinesJson
                                        )
                                        val uri = try {
                                            val bmp = ReceiptGenerator.generateReceiptBitmap(receiptData, context)
                                            ReceiptGenerator.saveReceiptImageAndGetUri(context, bmp, serialNumber)
                                        } catch (_: Exception) {
                                            null
                                        }
                                        if (uri != null) {
                                            val greetingName = if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""
                                            val caption = "Asalamualaikum$greetingName, here is your official digital receipt for Garden Planning ($serialNumber)."
                                            val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, contactNumber)
                                            if (isSaved == true) {
                                                com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                                    context = context,
                                                    rawPhone = contactNumber,
                                                    mediaUri = uri,
                                                    messageText = caption
                                                )
                                            } else {
                                                pendingUnsavedFormReceipt = uri to caption
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Unable to generate the digital receipt. Please try again.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = receiptActionColor.copy(alpha = actionBgAlpha),
                                        contentColor = receiptActionColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("send_digital_receipt_button")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = receiptActionColor,
                                        keepTint = true,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Receipt", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                TextButton(
                                    onClick = {
                                        viewModel.clearForm()
                                        expandedFieldKey = null
                                    },
                                    modifier = Modifier.testTag("garden_clear_form_button")
                                ) {
                                    Text(
                                        text = "Clear Form",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = insetSecondaryTextColor(isDark)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "bottom_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                }
            }
        }

    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = if (!showHeader) rememberScrollUnderHeaderTopPadding() else 12.dp
            )
            .onSizeChanged { floatingControlsHeightPx = it.height }
    ) {
        val isEditing = editingEntryId != null
        val allEntriesList by viewModel.allEntries.collectAsState(initial = emptyList())
        AgriSegmentedControl(
            selectedMode = 0,
            onModeSelected = { viewModel.selectedTabIndex.value = it },
            hazeState = effectiveHaze,
            newEntryLabel = if (isEditing) "Edit Entry" else "New Entry",
            recordsLabel = "Records (${allEntriesList.size})",
            accentColor = gardenAccent,
            backdrop = floatingControlsBackdrop,
            modifier = Modifier.fillMaxWidth()
        )
    }
}



    if (showDatePickerDialog) {
        AppDatePickerDialog(
            initialDateStr = datePickerInitialStr,
            onDateSelected = { selected ->
                datePickerOnSelected(selected)
                showDatePickerDialog = false
            },
            onDismissRequest = { showDatePickerDialog = false }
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
                    fileName = "BaagBaan_Receipt_${serialNumber.ifBlank { "Garden" }}_${System.currentTimeMillis()}.png"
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
            accentColor = gardenAccent,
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
            onCancel = { pendingDuplicateMatch = null },
            onSaveAnyway = {
                pendingDuplicateMatch = null
                if (!isSaving) {
                    isSaving = true
                    val confirmMsgSnapshot = previewMsg.ifBlank {
                        "Asalamualaikum${if (farmerName.isNotBlank()) " ${farmerName.trim()}" else ""}, your Garden Planning booking #$serialNumber has been confirmed with BaagBaan Boi."
                    }
                    scope.launch {
                        val success = viewModel.saveEntrySync(
                            onSuccess = { saved ->
                                if (saved.costPerPlant > 0.0 && saved.plantVariety.isNotBlank()) {
                                    com.example.data.VarietyRateMemory.saveRate(
                                        context = context,
                                        serviceType = "Garden Planning",
                                        variety = saved.plantVariety,
                                        rate = saved.costPerPlant
                                    )
                                }
                                val totalPlantsCount = Math.round(saved.totalKanalArea * saved.plantsPerKanal).toInt()
                                val rData = ReceiptData(
                                    serialNumber = saved.serialNumber.ifBlank { "N/A" },
                                    bookingDate = saved.bookingDate.ifBlank { "N/A" },
                                    farmerName = saved.farmerName.ifBlank { "N/A" },
                                    contactNumber = saved.contactNumber.ifBlank { "N/A" },
                                    address = saved.farmerAddress.ifBlank { "N/A" },
                                    orchardLocation = saved.farmerAddress.ifBlank { "N/A" },
                                    serviceCategory = "Garden Planning",
                                    plantVariety = saved.plantVariety.ifBlank { "Apple Plants" },
                                    quantity = totalPlantsCount.toString(),
                                    totalAmount = saved.totalCost,
                                    amountPaid = saved.amountPaid,
                                    remainingBalance = saved.remainingBalance,
                                    paymentStatus = saved.paymentStatus,
                                    expectedDelivery = saved.expectedDelivery.ifBlank { "TBD" },
                                    plantOrigin = saved.plantOrigin.ifBlank { "Local Plants" },
                                    feathers = saved.feathers,
                                    saplingAge = saved.saplingAge.trim(),
                                    rootstock = saved.rootStock,
                                    recordType = "gardenplanning",
                                    recordId = saved.id,
                                    totalKanalArea = saved.totalKanalArea,
                                    costPerPlant = saved.costPerPlant,
                                    varietyLinesJson = saved.varietyLinesJson
                                )
                                PostSaveBookingActionState.show(
                                    PostSaveBookingSnapshot(
                                        serialNumber = saved.serialNumber,
                                        farmerName = saved.farmerName,
                                        contactNumber = saved.contactNumber,
                                        serviceCategory = "Garden Planning",
                                        recordType = "gardenplanning",
                                        receiptData = rData,
                                        confirmationMessage = if (confirmMsgSnapshot.startsWith("Asalamualaikum", ignoreCase = true)) {
                                            confirmMsgSnapshot
                                        } else {
                                            "Asalamualaikum ${saved.farmerName.trim()}, $confirmMsgSnapshot"
                                        }
                                    )
                                )
                            }
                        )
                        isSaving = false
                        if (success) {
                            expandedFieldKey = null
                            onSaved()
                        }
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GardenPlanningRecordsTab(
    viewModel: GardenPlanningViewModel,
    entries: List<GardenPlanningEntry>,
    isDark: Boolean,
    onEdit: (GardenPlanningEntry) -> Unit,
    onAddNewEntry: () -> Unit = {},
    onOpenDetail: (GardenPlanningEntry) -> Unit = {},
    onOpenVarietyQuantity: (com.example.ui.VarietyQuantityOverlayRequest) -> Unit = {},
    customPaletteColor: Color? = null,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null,
    contentBackdrop: LayerBackdrop? = null,
    lazyListState: LazyListState = rememberLazyListState(),
    showHeader: Boolean = true
) {
    val localGardenScrollBackdrop = rememberLayerBackdrop()
    val floatingControlsBackdrop: Backdrop? = if (backdrop != null) {
        rememberCombinedBackdrop(backdrop, localGardenScrollBackdrop)
    } else {
        localGardenScrollBackdrop
    }
    val fabEffectiveBackdrop = floatingControlsBackdrop
    val paletteAccent = customPaletteColor ?: com.example.ui.theme.getSectionAccentColor("Garden Planning", customPaletteColor = customPaletteColor)
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedPaymentFilter by viewModel.selectedPaymentFilter.collectAsState()
    val selectedRootstockFilter by viewModel.selectedRootstockFilter.collectAsState()
    val rootstockFilterOptions by viewModel.rootstockFilterOptions.collectAsState()
    val allEntriesList by viewModel.allEntries.collectAsState(initial = emptyList())
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    val fallbackHazeState = remember { HazeState() }
    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current ?: fallbackHazeState
    val density = LocalDensity.current
    var floatingControlsHeightPx by remember { mutableStateOf(0) }
    val floatingControlsHeightDp = with(density) { floatingControlsHeightPx.toDp() }
    val isAmoled = isAppInAmoledMode()

    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()
    LaunchedEffect(Unit) {
        BusinessInfoRepository.startListening(context)
    }

    // Ledger UI state
    var isSummaryCollapsed by rememberSaveable { mutableStateOf(false) }
    var sortOrderName by rememberSaveable { mutableStateOf(RecordsSortOrder.SERIAL_DESC.name) }
    val sortOrder = remember(sortOrderName) {
        RecordsSortOrder.entries.firstOrNull { it.name == sortOrderName } ?: RecordsSortOrder.SERIAL_DESC
    }
    var dateRangeFilterName by rememberSaveable { mutableStateOf(RecordsDateRangeFilter.ALL_TIME.name) }
    val dateRangeFilter = remember(dateRangeFilterName) {
        RecordsDateRangeFilter.entries.firstOrNull { it.name == dateRangeFilterName } ?: RecordsDateRangeFilter.ALL_TIME
    }
    var isCompactView by rememberSaveable { mutableStateOf(false) }
    var extraStatusChip by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedVillage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedVarietyFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val undoSnackbarHostState = remember { SnackbarHostState() }

    // Selection, Export & Quick Pay state
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var quickPayEntry by remember { mutableStateOf<GardenPlanningEntry?>(null) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }
    var showBulkMarkPaidDialog by remember { mutableStateOf(false) }
    var showBulkMarkReceivedDialog by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showVillageDispatchSheet by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var isRecordsSearchExpanded by remember { mutableStateOf(false) }

    val activeStatusChip = extraStatusChip ?: when (selectedPaymentFilter) {
        "Pending", "Advance Paid", "Fully Paid" -> selectedPaymentFilter
        "Payments Cleared" -> "Fully Paid"
        "Payments Pending" -> "Pending"
        else -> "All Records"
    }

    // Live book-wide base entries (filtered by search + rootstock, unfiltered by status chip)
    val gardenBaseEntries = remember(allEntriesList, searchQuery, selectedRootstockFilter) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        allEntriesList.filter { entry ->
            val matchesQuery = if (q.isEmpty()) true else {
                entry.farmerName.lowercase(Locale.getDefault()).contains(q) ||
                    entry.serialNumber.lowercase(Locale.getDefault()).contains(q) ||
                    entry.contactNumber.lowercase(Locale.getDefault()).contains(q) ||
                    entry.farmerAddress.lowercase(Locale.getDefault()).contains(q)
            }
            matchesQuery && matchesRootstockFilter(entry, selectedRootstockFilter)
        }
    }
    val availableVillages = remember(gardenBaseEntries) {
        gardenBaseEntries
            .mapNotNull { entry -> entry.farmerAddress.trim().takeIf { it.isNotBlank() } }
            .groupBy { it.lowercase(Locale.ROOT) }
            .map { (_, items) -> items.first() to items.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase(Locale.ROOT) })
    }
    LaunchedEffect(availableVillages, selectedVillage) {
        val cur = selectedVillage
        if (!cur.isNullOrBlank() && availableVillages.none { it.first.equals(cur, ignoreCase = true) }) {
            selectedVillage = null
        }
    }
    val villageFilteredBase = remember(gardenBaseEntries, selectedVillage) {
        val target = selectedVillage?.trim()
        if (target.isNullOrBlank()) gardenBaseEntries
        else gardenBaseEntries.filter { it.farmerAddress.trim().equals(target, ignoreCase = true) }
    }
    val statusCounts = remember(villageFilteredBase) {
        computeGardenStatusCounts(villageFilteredBase)
    }
    val quickStatusCounts = remember(villageFilteredBase, dateRangeFilter) {
        val dateFiltered = if (dateRangeFilter == RecordsDateRangeFilter.ALL_TIME) {
            villageFilteredBase
        } else {
            villageFilteredBase.filter { matchesRecordsDateRange(it.bookingDate, it.timestamp, dateRangeFilter) }
        }
        var pendingDue = 0
        var partial = 0
        var paid = 0
        var received = 0
        var notReceived = 0
        var deliveryDue = 0
        var trellis = 0
        var cancelled = 0
        for (entry in dateFiltered) {
            val isCanc = entry.paymentStatus.equals("Cancelled", ignoreCase = true)
            if (isCanc) {
                cancelled++
                continue
            }
            if (entry.trellisCompleted) trellis++
            val isRec = gardenStatusKey(entry) == "Received"
            if (isRec) received++ else notReceived++
            if (computeDeliveryUrgency(entry.expectedDelivery, isCancelled = false, isReceived = isRec) != DeliveryUrgency.NONE) {
                deliveryDue++
            }
            val due = (entry.totalCost - entry.amountPaid).coerceAtLeast(0.0)
            when (classifyQuickPayStatus(isCancelled = false, paidAmount = entry.amountPaid, dueAmount = due)) {
                RecordsQuickPayStatusFilter.PENDING_DUE -> pendingDue++
                RecordsQuickPayStatusFilter.PARTIAL -> partial++
                RecordsQuickPayStatusFilter.PAID -> paid++
                else -> {}
            }
        }
        RecordsQuickStatusCounts(
            all = dateFiltered.size,
            pendingDue = pendingDue,
            partial = partial,
            paid = paid,
            received = received,
            notReceived = notReceived,
            deliveryDue = deliveryDue,
            trellisCompleted = trellis,
            cancelled = cancelled
        )
    }

    // Apply village + variety + date range + client-side status chip + exact-first ranking + sort order
    val displayedEntries = remember(entries, villageFilteredBase, extraStatusChip, activeStatusChip, searchQuery, sortOrder, dateRangeFilter, selectedVillage, selectedVarietyFilter) {
        val targetVillage = selectedVillage?.trim()
        val sourceList = if (
            activeStatusChip == "Pending" ||
            activeStatusChip == "Advance Paid" ||
            activeStatusChip == "Fully Paid" ||
            extraStatusChip == "Not Received" ||
            extraStatusChip == "Delivery Due"
        ) {
            villageFilteredBase
        } else {
            if (targetVillage.isNullOrBlank()) entries
            else entries.filter { it.farmerAddress.trim().equals(targetVillage, ignoreCase = true) }
        }
        val dateFiltered = if (dateRangeFilter == RecordsDateRangeFilter.ALL_TIME) {
            sourceList
        } else {
            sourceList.filter { matchesRecordsDateRange(it.bookingDate, it.timestamp, dateRangeFilter) }
        }
        val varietyFiltered = if (selectedVarietyFilter.isNullOrBlank()) {
            dateFiltered
        } else {
            dateFiltered.filter { matchesVarietyFilter(it.plantVariety, it.varietyLinesJson, selectedVarietyFilter) }
        }
        val statusFiltered = when {
            extraStatusChip == "Received" -> varietyFiltered.filter { gardenStatusKey(it) == "Received" }
            extraStatusChip == "Not Received" -> varietyFiltered.filter { e ->
                val sk = gardenStatusKey(e)
                sk != "Cancelled" && sk != "Received"
            }
            extraStatusChip == "Delivery Due" -> varietyFiltered.filter { e ->
                val sk = gardenStatusKey(e)
                computeDeliveryUrgency(e.expectedDelivery, sk == "Cancelled", sk == "Received") != DeliveryUrgency.NONE
            }
            extraStatusChip == "Cancelled" -> varietyFiltered.filter { gardenStatusKey(it) == "Cancelled" }
            extraStatusChip == "Trellis Comp." -> varietyFiltered.filter { it.trellisCompleted }
            activeStatusChip == "Pending" -> varietyFiltered.filter { e ->
                !e.paymentStatus.equals("Cancelled", ignoreCase = true) &&
                    (e.totalCost - e.amountPaid) > 0.01 && e.amountPaid <= 0.01
            }
            activeStatusChip == "Advance Paid" -> varietyFiltered.filter { e ->
                !e.paymentStatus.equals("Cancelled", ignoreCase = true) &&
                    (e.totalCost - e.amountPaid) > 0.01 && e.amountPaid > 0.01
            }
            activeStatusChip == "Fully Paid" -> varietyFiltered.filter { e ->
                !e.paymentStatus.equals("Cancelled", ignoreCase = true) &&
                    (e.totalCost - e.amountPaid) <= 0.01
            }
            else -> varietyFiltered
        }
        rankAndSortGardenEntries(
            entries = statusFiltered,
            searchQuery = searchQuery,
            sortOrder = sortOrder
        )
    }

    // Prune stale selections when displayed entries change
    LaunchedEffect(displayedEntries) {
        if (selectedIds.isNotEmpty()) {
            val validIds = displayedEntries.map { it.id }.toSet()
            val pruned = selectedIds.intersect(validIds)
            if (pruned.size != selectedIds.size) {
                selectedIds = pruned
            }
        }
    }

    BackHandler(enabled = selectedIds.isNotEmpty()) {
        selectedIds = emptySet()
    }

    // Scroll to top only when user actively changes search/filter/sort values (never on initial composition / back navigation)
    val filterScrollKey = remember(
        searchQuery,
        selectedPaymentFilter,
        selectedRootstockFilter,
        extraStatusChip,
        sortOrder,
        dateRangeFilter,
        selectedVillage,
        selectedVarietyFilter
    ) {
        listOf(
            searchQuery,
            selectedPaymentFilter,
            selectedRootstockFilter,
            extraStatusChip,
            sortOrder.name,
            dateRangeFilter.name,
            selectedVillage,
            selectedVarietyFilter
        ).joinToString("|") { it?.toString().orEmpty() }
    }
    var lastAppliedFilterKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(filterScrollKey) {
        if (lastAppliedFilterKey != null && lastAppliedFilterKey != filterScrollKey) {
            if (lazyListState.canScrollBackward) {
                lazyListState.scrollToItem(0)
            }
        }
        lastAppliedFilterKey = filterScrollKey
    }

    // Dynamic Computation of 4 Summary Metrics across displayed garden planning records
    val totalPayment = remember(displayedEntries) { displayedEntries.sumOf { it.totalCost } }
    val receivedPayment = remember(displayedEntries) { displayedEntries.sumOf { it.amountPaid } }
    val pendingPayment = remember(displayedEntries) {
        displayedEntries.sumOf {
            if (it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
            else maxOf(0.0, it.totalCost - it.amountPaid)
        }
    }
    val totalQuantity = remember(displayedEntries) {
        calculateGardenTotalPlants(displayedEntries)
    }
    val totalKanal = remember(displayedEntries) {
        calculateGardenTotalKanal(displayedEntries)
    }
    val totalKanalSubtitle = remember(totalKanal) {
        formatGardenTotalKanal(totalKanal)
    }
    val varietyRows = remember(displayedEntries) { varietyQuantityRowsForGarden(displayedEntries) }

    lazyListState.rememberScrollHapticFeedback()

    var entryToDelete by remember { mutableStateOf<GardenPlanningEntry?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var isInitialLoading by remember { mutableStateOf(true) }
    LaunchedEffect(entries) {
        if (entries.isNotEmpty()) {
            isInitialLoading = false
        } else {
            delay(300)
            isInitialLoading = false
        }
    }

    // Single scroll backdrop layer records LazyColumn once; no contentVersion RenderNode churn.

    entryToDelete?.let { entry ->
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = entry.farmerName,
            identifier = entry.serialNumber,
            onConfirm = {
                entryToDelete = null
                selectedIds = selectedIds - entry.id
                val deletedSerial = entry.serialNumber.ifBlank { "GP" }
                scope.launch {
                    val binId = viewModel.deleteEntryReturningBinId(entry)
                    undoSnackbarHostState.currentSnackbarData?.dismiss()
                    val result = kotlinx.coroutines.withTimeoutOrNull(4000L) {
                        undoSnackbarHostState.showSnackbar(
                            message = "Booking #$deletedSerial deleted",
                            actionLabel = "UNDO",
                            duration = SnackbarDuration.Indefinite
                        )
                    }
                    if (result == SnackbarResult.ActionPerformed) {
                        val restored = viewModel.restoreDeletedEntry(entry, binId)
                        if (restored) {
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        }
                    } else {
                        undoSnackbarHostState.currentSnackbarData?.dismiss()
                    }
                }
            },
            onDismiss = { entryToDelete = null }
        )
    }

    quickPayEntry?.let { entry ->
        QuickPayGardenDialog(
            entry = entry,
            onDismiss = { quickPayEntry = null },
            onConfirmPayment = { addedAmount, paymentModeNote, paymentDate ->
                val totalAmount = entry.totalCost
                val newPaid = (entry.amountPaid + addedAmount).coerceAtMost(totalAmount)
                val newRemaining = (totalAmount - newPaid).coerceAtLeast(0.0)
                val newStatus = when {
                    newRemaining <= 0.01 -> "Fully Paid"
                    newPaid > 0.0 -> "Advance Paid"
                    else -> "Pending"
                }
                val existingHistory = parseGardenInstallments(
                    entry.installmentHistoryJson,
                    entry.amountPaid,
                    entry.bookingDate
                )
                val newInstallment = GardenInstallment(
                    amount = addedAmount,
                    paymentMode = paymentModeNote,
                    date = paymentDate.ifBlank { gardenFormatDdMmYyyy() },
                    note = if (newRemaining <= 0.01) "Final Payment" else "Quick Payment"
                )
                val updatedHistoryJson = serializeGardenInstallments(existingHistory + newInstallment)
                val updated = entry.copy(
                    amountPaid = newPaid,
                    remainingBalance = newRemaining,
                    paymentStatus = newStatus,
                    installmentHistoryJson = updatedHistoryJson
                )
                viewModel.updateEntrySync(updated)
                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                Toast.makeText(
                    context,
                    "${AppFormatter.formatMoneyWhole(addedAmount)} recorded via $paymentModeNote",
                    Toast.LENGTH_SHORT
                ).show()
                quickPayEntry = null
            }
        )
    }

    if (showExportSheet) {
        val activeFilterLabel = buildString {
            append(
                when (activeStatusChip) {
                    "Pending" -> "Pending Due"
                    "Advance Paid" -> "Partial"
                    "Fully Paid" -> "Paid"
                    else -> activeStatusChip
                }
            )
            if (dateRangeFilter != RecordsDateRangeFilter.ALL_TIME) {
                append(" · ${dateRangeFilter.label}")
            }
        }
        RecordsExportActionSheet(
            bookTitle = "Garden Planning Recording Book",
            recordCount = displayedEntries.size,
            activeFilterLabel = activeFilterLabel,
            isExporting = isExporting,
            onDismiss = { showExportSheet = false },
            onShareTextSummary = {
                showExportSheet = false
                if (displayedEntries.isEmpty()) {
                    Toast.makeText(context, "No records to share", Toast.LENGTH_SHORT).show()
                } else {
                    val shareText = buildGardenLedgerShareText(
                        title = "Garden Planning Recording Book",
                        entries = displayedEntries
                    )
                    shareTextPlain(context, "Garden Planning Summary", shareText)
                }
            },
            onExportPdf = {
                val snapshot = displayedEntries.toList()
                isExporting = true
                scope.launch {
                    try {
                        val rows = snapshot.map { gardenEntryToExportRow(it) }
                        generateAndShareRegisterPdf(
                            context = context,
                            businessInfo = businessInfo,
                            bookTitle = "Garden Planning Recording Book",
                            filterLabel = activeFilterLabel,
                            rows = rows,
                            filePrefix = "garden_planning_register"
                        )
                    } finally {
                        isExporting = false
                        showExportSheet = false
                    }
                }
            },
            onExportCsv = {
                val snapshot = displayedEntries.toList()
                isExporting = true
                scope.launch {
                    try {
                        val rows = snapshot.map { gardenEntryToExportRow(it) }
                        generateAndShareRegisterCsv(
                            context = context,
                            bookTitle = "Garden Planning Recording Book",
                            rows = rows,
                            filePrefix = "garden_planning_register"
                        )
                    } finally {
                        isExporting = false
                        showExportSheet = false
                    }
                }
            },
            onOpenVillageDispatch = {
                showExportSheet = false
                showVillageDispatchSheet = true
            }
        )
    }

    if (showVillageDispatchSheet) {
        val dispatchRecords = remember(gardenBaseEntries) {
            gardenBaseEntries.map { gardenEntryToDispatchCropRecord(it) }
        }
        VillageDispatchFilterSheet(
            records = dispatchRecords,
            bookTitle = "Garden Planning Recording Book",
            isDark = isDark,
            isAmoled = isAmoled,
            accentColor = paletteAccent,
            onDismiss = { showVillageDispatchSheet = false }
        )
    }

    if (showBulkMarkReceivedDialog && selectedIds.isNotEmpty()) {
        val eligibleToReceive = remember(displayedEntries, selectedIds) {
            displayedEntries.filter { e ->
                e.id in selectedIds &&
                    gardenStatusKey(e) != "Cancelled" &&
                    gardenStatusKey(e) != "Received"
            }
        }
        MorphAlertDialog(
            onDismissRequest = { showBulkMarkReceivedDialog = false },
            icon = {
                ThemedIcon(
                    imageVector = Icons.Rounded.Inventory2,
                    contentDescription = null,
                    tint = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
                )
            },
            title = {
                Text(
                    text = "Mark ${eligibleToReceive.size} booking${if (eligibleToReceive.size == 1) "" else "s"} as Received?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Selected bookings will be updated to Received status.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showBulkMarkReceivedDialog = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBulkMarkReceivedDialog = false
                        selectedIds = emptySet()
                        scope.launch(Dispatchers.IO) {
                            eligibleToReceive.forEach { entry ->
                                viewModel.updateEntrySync(
                                    entry.copy(paymentStatus = "Received")
                                )
                            }
                            withContext(Dispatchers.Main) {
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                Toast.makeText(
                                    context,
                                    "Marked ${eligibleToReceive.size} booking${if (eligibleToReceive.size == 1) "" else "s"} Received",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    enabled = eligibleToReceive.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark || isAmoled) Color(0xFF059669) else Color(0xFF047857),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 50)
                ) {
                    Text("Mark Received", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showBulkMarkPaidDialog && selectedIds.isNotEmpty()) {
        val pendingSelectedTotal = remember(displayedEntries, selectedIds) {
            displayedEntries
                .filter { it.id in selectedIds && !it.paymentStatus.equals("Cancelled", ignoreCase = true) }
                .sumOf { (it.totalCost - it.amountPaid).coerceAtLeast(0.0) }
        }
        BulkMarkPaidConfirmationDialog(
            selectedCount = selectedIds.size,
            pendingAmount = pendingSelectedTotal,
            testTagPrefix = "garden_multi_select",
            onDismiss = { showBulkMarkPaidDialog = false },
            onConfirm = {
                val toSettle = displayedEntries.filter { e ->
                    e.id in selectedIds &&
                        !e.paymentStatus.equals("Cancelled", ignoreCase = true) &&
                        (e.totalCost - e.amountPaid) > 0.01
                }
                showBulkMarkPaidDialog = false
                selectedIds = emptySet()
                scope.launch(Dispatchers.IO) {
                    val todayStr = gardenFormatIsoLocal()
                    toSettle.forEach { entry ->
                        val added = (entry.totalCost - entry.amountPaid).coerceAtLeast(0.0)
                        val existingHistory = parseGardenInstallments(
                            entry.installmentHistoryJson,
                            entry.amountPaid,
                            entry.bookingDate
                        )
                        val finalInstallment = GardenInstallment(
                            amount = added,
                            paymentMode = "Bulk Settled",
                            date = todayStr,
                            note = "Final Payment"
                        )
                        viewModel.updateEntrySync(
                            entry.copy(
                                amountPaid = entry.totalCost,
                                remainingBalance = 0.0,
                                paymentStatus = "Fully Paid",
                                installmentHistoryJson = serializeGardenInstallments(existingHistory + finalInstallment)
                            )
                        )
                    }
                    withContext(Dispatchers.Main) {
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(
                            context,
                            "Marked ${toSettle.size} booking${if (toSettle.size == 1) "" else "s"} Fully Paid",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    if (showBulkDeleteDialog && selectedIds.isNotEmpty()) {
        val countToDelete = selectedIds.size
        MorphAlertDialog(
            onDismissRequest = { showBulkDeleteDialog = false },
            title = {
                Text(
                    text = "Delete $countToDelete booking${if (countToDelete == 1) "" else "s"}?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Selected garden planning entries will be permanently removed from this ledger.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = displayedEntries.filter { it.id in selectedIds }
                        toDelete.forEach { viewModel.deleteEntry(it) }
                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(
                            context,
                            "Deleted ${toDelete.size} booking${if (toDelete.size == 1) "" else "s"}",
                            Toast.LENGTH_SHORT
                        ).show()
                        selectedIds = emptySet()
                        showBulkDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 50)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val selectedEntries = remember(displayedEntries, selectedIds) {
        if (selectedIds.isEmpty()) emptyList() else displayedEntries.filter { it.id in selectedIds }
    }
    val inSelectionMode = selectedIds.isNotEmpty()

    val toggleSelectEntry: (Long) -> Unit = { id ->
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }

    val applyStatusChip: (String) -> Unit = { chipKey ->
        when (chipKey) {
            "All Records" -> {
                extraStatusChip = null
                viewModel.setPaymentFilter("All Records")
            }
            "Pending", "Advance Paid", "Fully Paid" -> {
                extraStatusChip = null
                viewModel.setPaymentFilter(chipKey)
            }
            else -> {
                extraStatusChip = chipKey
                viewModel.setPaymentFilter("All Records")
            }
        }
    }

    val pullToRefreshState = rememberPullToRefreshState()
    val hasParentRefreshOverlay = RegisterFloatingRefreshOverlay(
        state = pullToRefreshState,
        isRefreshing = isRefreshing
    )

    BrandedPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (isRefreshing) return@BrandedPullToRefreshBox
            isRefreshing = true
            scope.launch {
                try {
                    delay(500)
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
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val headerTopPadding = if (!showHeader) rememberScrollUnderHeaderTopPadding() else 10.dp
            // Scrollable Content (single local scroll backdrop, zero nested hazeSource)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(localGardenScrollBackdrop)
            ) {
                val gardenRecordsOverscrollState = rememberIosElasticOverscrollState()
                DisablePlatformOverscroll {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .scrollEndHaptic()
                        .iosElasticOverscroll(
                            allowTopPull = false,
                            state = gardenRecordsOverscrollState,
                            containerEffect = !com.example.ui.theme.DisplayPreferences.squishyCardOverscrollEnabled
                        )
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactView) 8.dp else 12.dp),
                    contentPadding = PaddingValues(
                        top = headerTopPadding + floatingControlsHeightDp,
                        bottom = if (inSelectionMode) 176.dp else 110.dp
                    )
                ) {
                    // Unified Controls Header: Header Pill, Search Bar, Controls Strip, and KPI Summary
                    item(key = "garden_records_header_controls", contentType = "header_controls") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squishyOverscrollItem(
                                    state = gardenRecordsOverscrollState,
                                    index = 0,
                                    role = SquishyOverscrollRole.HEADER
                                )
                                .iosListEntrance(index = 0, key = "garden_records_header_controls")
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecordingBookHeader(
                                title = "Garden Planning Recording Book",
                                count = displayedEntries.size,
                                hazeState = effectiveHazeState,
                                backdrop = backdrop,
                                isSummaryCollapsed = isSummaryCollapsed,
                                onToggleSummaryCollapse = { isSummaryCollapsed = !isSummaryCollapsed },
                                onShareBookSummary = { showExportSheet = true }
                            )

                            SearchBarWithStatusFilter(
                                searchQuery = searchQuery,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                selectedFilter = selectedPaymentFilter,
                                onFilterSelected = {
                                    extraStatusChip = null
                                    viewModel.setPaymentFilter(it)
                                },
                                placeholderText = "Search by farmer name, phone, serial or address...",
                                isDark = isDark,
                                testTagPrefix = "garden_search",
                                hazeState = effectiveHazeState,
                                backdrop = backdrop,
                                showInlineSearchBox = false,
                                leadingFilterContent = {
                                    RootstockFilterDropdown(
                                        selectedFilter = selectedRootstockFilter,
                                        options = rootstockFilterOptions,
                                        onFilterSelected = { viewModel.setRootstockFilter(it) },
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        testTagPrefix = "garden_rootstock_filter",
                                        hazeState = effectiveHazeState,
                                        backdrop = backdrop
                                    )
                                }
                            )

                            if (isSummaryCollapsed) {
                                CompactRecordsSummaryBar(
                                    totalPayment = totalPayment,
                                    pendingPayment = pendingPayment,
                                    totalQuantity = totalQuantity,
                                    quantityLabel = "Plants",
                                    receivedPayment = receivedPayment,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    accentColor = paletteAccent,
                                    backdrop = backdrop,
                                    onExpandClick = { isSummaryCollapsed = false }
                                )
                            } else {
                                RecordsSummaryMetricCards(
                                    totalPayment = totalPayment,
                                    receivedPayment = receivedPayment,
                                    pendingPayment = pendingPayment,
                                    totalQuantity = totalQuantity,
                                    quantityLabel = "Plants",
                                    quantitySubtitle = totalKanalSubtitle,
                                    isDark = isDark,
                                    paletteAccent = paletteAccent,
                                    hazeState = effectiveHazeState,
                                    backdrop = backdrop,
                                    activeFilterKey = activeStatusChip,
                                    paidCount = quickStatusCounts.paid,
                                    advanceCount = quickStatusCounts.partial,
                                    pendingCount = quickStatusCounts.pendingDue,
                                    onTotalPaymentClick = { applyStatusChip("All Records") },
                                    onReceivedPaymentClick = { applyStatusChip("Fully Paid") },
                                    onPendingPaymentClick = { applyStatusChip("Pending") },
                                    onTotalQuantityClick = {
                                        val entriesSnapshot = displayedEntries
                                        val activeBookingCount = entriesSnapshot.count { !it.isCancelledBooking() }
                                        onOpenVarietyQuantity(
                                            com.example.ui.VarietyQuantityOverlayRequest(
                                                bookTitle = "Plants by Variety",
                                                rows = varietyRows,
                                                totalQuantity = totalQuantity,
                                                unitLabel = "Plants",
                                                accentColor = paletteAccent,
                                                isGardenPlanning = true,
                                                totalBookings = activeBookingCount,
                                                onSelectVariety = { varietyName ->
                                                    selectedVarietyFilter = varietyName
                                                },
                                                onRenameVariety = { oldName, newName ->
                                                    var updatedCount = 0
                                                    entriesSnapshot.forEach { entry ->
                                                        val updated = replaceVarietySpellingInGardenEntry(entry, oldName, newName)
                                                        if (updated != null && viewModel.updateEntryAwait(updated)) {
                                                            updatedCount++
                                                        }
                                                    }
                                                    updatedCount
                                                }
                                            )
                                        )
                                    },
                                    onCollapseClick = { isSummaryCollapsed = true }
                                )
                            }

                            // Smart iOS 27 Payment Status Pills + Village + Date Range + Sort + Density Strip
                            RecordsSmartFilterStrip(
                                activeStatusKey = activeStatusChip,
                                counts = quickStatusCounts,
                                onSelectStatusKey = applyStatusChip,
                                dateRangeFilter = dateRangeFilter,
                                onCycleDateRange = { dateRangeFilterName = dateRangeFilter.next().name },
                                onPreviousDateRange = { dateRangeFilterName = dateRangeFilter.prev().name },
                                sortOrder = sortOrder,
                                onCycleSort = { sortOrderName = sortOrder.next().name },
                                onPreviousSort = { sortOrderName = sortOrder.prev().name },
                                isCompactView = isCompactView,
                                onToggleViewDensity = { isCompactView = !isCompactView },
                                accentColor = paletteAccent,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                includeTrellisChip = true,
                                availableVillages = availableVillages,
                                selectedVillage = selectedVillage,
                                onSelectVillage = { selectedVillage = it },
                                testTagPrefix = "garden"
                            )

                            val activeChips = buildList {
                                selectedVillage?.takeIf { it.isNotBlank() }?.let { v ->
                                    add(ActiveFilterChipItem("village", v) { selectedVillage = null })
                                }
                                selectedVarietyFilter?.takeIf { it.isNotBlank() }?.let { variety ->
                                    add(ActiveFilterChipItem("variety", "Variety: $variety") { selectedVarietyFilter = null })
                                }
                                if (dateRangeFilter != RecordsDateRangeFilter.ALL_TIME) {
                                    add(ActiveFilterChipItem("date", dateRangeFilter.label) {
                                        dateRangeFilterName = RecordsDateRangeFilter.ALL_TIME.name
                                    })
                                }
                                if (activeStatusChip != "All Records") {
                                    add(ActiveFilterChipItem("status", activeStatusChip) { applyStatusChip("All Records") })
                                }
                                if (searchQuery.isNotBlank()) {
                                    add(ActiveFilterChipItem("search", "\"${searchQuery.trim()}\"") {
                                        viewModel.setSearchQuery("")
                                    })
                                }
                            }
                            if (activeChips.isNotEmpty()) {
                                ActiveFilterSummaryStrip(
                                    chips = activeChips,
                                    resultCount = displayedEntries.size,
                                    onClearAll = {
                                        selectedVillage = null
                                        selectedVarietyFilter = null
                                        dateRangeFilterName = RecordsDateRangeFilter.ALL_TIME.name
                                        sortOrderName = RecordsSortOrder.SERIAL_DESC.name
                                        applyStatusChip("All Records")
                                        viewModel.setSearchQuery("")
                                    },
                                    accentColor = paletteAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    backdrop = backdrop,
                                    testTagPrefix = "garden"
                                )
                            }
                        }
                    }

                    if (displayedEntries.isEmpty()) {
                        if (isInitialLoading) {
                            items(4, key = { "garden_skeleton_$it" }, contentType = { "skeleton" }) {
                                SkeletonCard(isDark = isDark, lineCount = 4, hasActionRow = true)
                            }
                        } else {
                            item(key = "garden_empty_state", contentType = "empty_state") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Park,
                                            contentDescription = null,
                                            modifier = Modifier.size(64.dp),
                                            tint = Color.Gray
                                        )
                                        Text(
                                            text = "No Records Found",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = when {
                                                selectedRootstockFilter != com.example.util.RootstockFilter.All ->
                                                    "No garden planning records match the selected rootstock (${selectedRootstockFilter.displayName(rootstockFilterOptions)})."
                                                searchQuery.isNotBlank() || activeStatusChip != "All Records" ->
                                                    "No garden planning records match your search or filter criteria."
                                                else ->
                                                    "No entries saved in the Garden Planning Recording Book yet. Create a new entry under Garden Planning to add it here."
                                            },
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        OutlinedButton(
                                            onClick = { onAddNewEntry() },
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Text("Add New Entry to Garden Planning")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = displayedEntries,
                            key = { _, entry -> entry.id },
                            contentType = { _, _ -> if (isCompactView) "compact_garden_row" else "garden_record_card" }
                        ) { index, entry ->
                            val isSelected = entry.id in selectedIds
                            Box(
                                modifier = Modifier
                                    .animateItem(
                                        fadeInSpec = tween(160),
                                        placementSpec = spring(stiffness = 420f, dampingRatio = 0.92f)
                                    )
                                    .scrollCardEntrance(itemKey = entry.id)
                                    .squishyOverscrollItem(
                                        state = gardenRecordsOverscrollState,
                                        index = index,
                                        role = SquishyOverscrollRole.CARD
                                    )
                            ) {
                                if (isCompactView) {
                                    CompactGardenRecordRow(
                                        entry = entry,
                                        searchQuery = searchQuery,
                                        isSelected = isSelected,
                                        inSelectionMode = inSelectionMode,
                                        onToggleSelect = { toggleSelectEntry(entry.id) },
                                        onOpenDetail = { onOpenDetail(entry) },
                                        backdrop = backdrop,
                                        paletteAccent = paletteAccent
                                    )
                                } else {
                                    val toggleEntryReceived: () -> Unit = {
                                        val isCurrentlyRec = gardenStatusKey(entry) == "Received"
                                        val nextStatus = when {
                                            !isCurrentlyRec -> "Received"
                                            (entry.totalCost - entry.amountPaid) <= 0.01 -> "Fully Paid"
                                            entry.amountPaid > 0.01 -> "Advance Paid"
                                            else -> "Pending"
                                        }
                                        viewModel.updateEntrySync(entry.copy(paymentStatus = nextStatus))
                                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                        Toast.makeText(
                                            context,
                                            if (!isCurrentlyRec) "Marked Received" else "Unmarked Received",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    SwipeableGardenPlanningItem(
                                        entry = entry,
                                        onQuickPay = { quickPayEntry = entry },
                                        onToggleReceived = toggleEntryReceived,
                                        context = context
                                    ) {
                                        GardenPlanningRecordCard(
                                            entry = entry,
                                            currencyFormat = currencyFormat,
                                            onViewDetails = { onOpenDetail(entry) },
                                            onToggleReceived = toggleEntryReceived,
                                            onEdit = { onEdit(entry) },
                                            onRepeatBooking = {
                                                viewModel.prefillRepeatEntry(entry)
                                                viewModel.selectedTabIndex.value = 0
                                                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                            },
                                            onDelete = { entryToDelete = entry },
                                            onQuickPay = { quickPayEntry = entry },
                                            onToggleSelect = { toggleSelectEntry(entry.id) },
                                            isSelected = isSelected,
                                            inSelectionMode = inSelectionMode,
                                            searchQuery = searchQuery,
                                            context = context,
                                            isDark = isDark,
                                            paletteAccent = paletteAccent,
                                            hazeState = effectiveHazeState,
                                            backdrop = backdrop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }

            // Floating segmented control sibling OUTSIDE localGardenScrollBackdrop (zero cycle)
            val isEditing = viewModel.editingEntryId.collectAsState().value != null
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(10f)
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = headerTopPadding
                    )
                    .onSizeChanged { floatingControlsHeightPx = it.height }
            ) {
                AgriSegmentedControl(
                    selectedMode = 1,
                    onModeSelected = { viewModel.selectedTabIndex.value = it },
                    hazeState = effectiveHazeState,
                    newEntryLabel = if (isEditing) "Edit Entry" else "New Entry",
                    recordsLabel = "Records (${displayedEntries.size})",
                    accentColor = paletteAccent,
                    backdrop = floatingControlsBackdrop,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Floating Multi-Select Bulk Action Bar (above bottom nav)
            AnimatedVisibility(
                visible = inSelectionMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 14.dp, end = 14.dp, bottom = 92.dp)
                    .zIndex(12f)
            ) {
                FloatingGardenMultiSelectBar(
                    selectedEntries = selectedEntries,
                    totalVisibleCount = displayedEntries.size,
                    onSelectAllOrClear = {
                        selectedIds = if (selectedIds.size >= displayedEntries.size) {
                            emptySet()
                        } else {
                            displayedEntries.map { it.id }.toSet()
                        }
                    },
                    onMarkPaidSelected = { showBulkMarkPaidDialog = true },
                    onMarkReceivedSelected = { showBulkMarkReceivedDialog = true },
                    onExportPdfSelected = {
                        val toExport = selectedEntries.toList()
                        scope.launch {
                            val rows = toExport.map { gardenEntryToExportRow(it) }
                            generateAndShareRegisterPdf(
                                context = context,
                                businessInfo = businessInfo,
                                bookTitle = "Garden Planning (${toExport.size} Selected)",
                                filterLabel = "Selected Records",
                                rows = rows,
                                filePrefix = "garden_planning_selected"
                            )
                        }
                    },
                    onShareSelected = {
                        val shareText = buildGardenLedgerShareText(
                            title = "Selected Garden Bookings (${selectedEntries.size})",
                            entries = selectedEntries
                        )
                        shareTextPlain(context, "Garden Planning Selection", shareText)
                    },
                    onDeleteSelected = { showBulkDeleteDialog = true },
                    onExitSelection = { selectedIds = emptySet() },
                    backdrop = fabEffectiveBackdrop,
                    accentColor = paletteAccent,
                    isDark = isDark,
                    isAmoled = isAmoled
                )
            }

            // Floating Action Button ("+") + Expandable Circular Search Button — hidden while multi-selecting
            AnimatedVisibility(
                visible = !inSelectionMode,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxWidth()
                    .imePadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 96.dp)
                    .zIndex(8f)
            ) {
                FloatingRecordsAddAndSearchControls(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    isSearchExpanded = isRecordsSearchExpanded,
                    onExpandSearch = { isRecordsSearchExpanded = true },
                    onCollapseSearch = { isRecordsSearchExpanded = false },
                    onAddClick = onAddNewEntry,
                    accentColor = paletteAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = fabEffectiveBackdrop,
                    hazeState = effectiveHazeState,
                    fabTestTag = "fab_add_garden_record",
                    testTagPrefix = "garden_search",
                    placeholderText = "Search name, phone, village, serial..."
                )
            }

            // Scroll to Top quick action button (centered above bottom nav bar)
            val showScrollToTop by remember {
                derivedStateOf { lazyListState.firstVisibleItemIndex > 2 }
            }
            AnimatedVisibility(
                visible = !inSelectionMode && !isRecordsSearchExpanded && showScrollToTop,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp)
                    .zIndex(8f)
            ) {
                FloatingRecordsScrollToTopButton(
                    onClick = {
                        scope.launch {
                            lazyListState.animateScrollToItem(0)
                        }
                    },
                    accentColor = paletteAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backdrop = fabEffectiveBackdrop,
                    hazeState = effectiveHazeState,
                    testTag = "garden_scroll_to_top_btn"
                )
            }

            // Floating 4-second Undo Delete Snackbar
            SnackbarHost(
                hostState = undoSnackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = if (inSelectionMode) 172.dp else 104.dp)
                    .zIndex(20f)
            ) { data ->
                Snackbar(
                    modifier = Modifier.testTag("garden_undo_delete_snackbar"),
                    shape = RoundedCornerShape(16.dp),
                    containerColor = if (isDark || isAmoled) Color(0xFF1F2937) else Color(0xFF0F172A),
                    contentColor = Color.White,
                    action = {
                        data.visuals.actionLabel?.let { label ->
                            TextButton(
                                onClick = { data.performAction() },
                                modifier = Modifier.testTag("garden_undo_delete_button")
                            ) {
                                Text(
                                    text = label,
                                    color = Color(0xFF34D399),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = data.visuals.message,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!hasParentRefreshOverlay) {
                FloatingLeafRefreshIndicator(
                    state = pullToRefreshState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(100f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableGardenPlanningItem(
    entry: GardenPlanningEntry,
    onQuickPay: () -> Unit = {},
    onToggleReceived: () -> Unit = {},
    context: Context,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val haptics = rememberHaptics()
    val statusKey = remember(entry.paymentStatus, entry.totalCost, entry.amountPaid) { gardenStatusKey(entry) }
    val isCancelled = statusKey == "Cancelled"
    val isReceived = statusKey == "Received"
    val remBalance = remember(entry.totalCost, entry.amountPaid, isCancelled) {
        if (isCancelled) 0.0 else maxOf(0.0, entry.totalCost - entry.amountPaid)
    }
    val swipeRightIsPay = !isCancelled && remBalance > 0.01
    val swipeRightLabel = if (swipeRightIsPay) "+₹ Pay" else if (!isCancelled && !isReceived) "Mark Received" else "Received ✓"

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    if (swipeRightIsPay) {
                        onQuickPay()
                    } else if (!isCancelled && !isReceived) {
                        onToggleReceived()
                    }
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    if (entry.contactNumber.isNotBlank()) {
                        val msg = buildDirectWhatsAppReminderMessage(
                            farmerName = entry.farmerName,
                            serialNumber = entry.serialNumber,
                            totalAmount = entry.totalCost,
                            amountPaid = entry.amountPaid,
                            dueAmount = remBalance,
                            varietySummary = entry.plantVariety,
                            expectedDelivery = entry.expectedDelivery
                        )
                        WhatsAppHelper.openWhatsAppChat(context, entry.contactNumber, msg)
                    } else {
                        Toast.makeText(
                            context,
                            "No contact number available for ${entry.farmerName.ifBlank { "Farmer" }}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    false
                }
                else -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = !isCancelled && (swipeRightIsPay || !isReceived),
        enableDismissFromEndToStart = true,
        modifier = modifier,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            if (direction != SwipeToDismissBoxValue.Settled) {
                val isStartToEnd = direction == SwipeToDismissBoxValue.StartToEnd
                val trayShape = appCardShape()
                val alignment = if (isStartToEnd) Alignment.CenterStart else Alignment.CenterEnd
                val icon = if (isStartToEnd) Icons.Rounded.CheckCircle else Icons.Default.Chat
                val text = if (isStartToEnd) swipeRightLabel else "WhatsApp"

                val isDark = isAppInDarkMode()

                val trayBrush = if (isStartToEnd) {
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF059669).copy(alpha = if (isDark) 0.42f else 0.30f),
                            Color(0xFF059669).copy(alpha = if (isDark) 0.22f else 0.14f),
                            Color.Transparent
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF16A34A).copy(alpha = if (isDark) 0.22f else 0.14f),
                            Color(0xFF16A34A).copy(alpha = if (isDark) 0.42f else 0.30f)
                        )
                    )
                }

                val trayBorderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.45f),
                        (if (isStartToEnd) Color(0xFF6EE7B7) else Color(0xFF86EFAC)).copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.20f)
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = 4.dp,
                            shape = trayShape,
                            spotColor = Color.Black.copy(alpha = 0.08f)
                        )
                        .clip(trayShape)
                        .background(trayBrush, shape = trayShape)
                        .border(BorderStroke(1.dp, trayBorderBrush), shape = trayShape)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    contentAlignment = alignment
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isStartToEnd) {
                            ThemedIcon(
                                imageVector = icon,
                                contentDescription = swipeRightLabel,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = text,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        } else {
                            Text(
                                text = text,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            ThemedIcon(
                                imageVector = icon,
                                contentDescription = "Swipe to Send WhatsApp Reminder",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        content = {
            content()
        }
    )
}

private data class GardenStatusCounts(
    val all: Int = 0,
    val pending: Int = 0,
    val advance: Int = 0,
    val paid: Int = 0,
    val received: Int = 0,
    val trellisCompleted: Int = 0,
    val cancelled: Int = 0
)

private fun gardenStatusKey(entry: GardenPlanningEntry): String = when {
    entry.paymentStatus.equals("Cancelled", ignoreCase = true) -> "Cancelled"
    entry.paymentStatus.equals("Received", ignoreCase = true) -> "Received"
    entry.paymentStatus.equals("Fully Paid", ignoreCase = true) ||
        (entry.totalCost > 0.0 && maxOf(0.0, entry.totalCost - entry.amountPaid) <= 0.01) -> "Fully Paid"
    entry.paymentStatus.equals("Advance Paid", ignoreCase = true) || entry.amountPaid > 0.0 -> "Advance Paid"
    else -> "Pending"
}

private fun gardenStatusColor(entry: GardenPlanningEntry, isDark: Boolean): Color = when (gardenStatusKey(entry)) {
    "Cancelled" -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    "Received" -> if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)
    "Fully Paid" -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    "Advance Paid" -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    else -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
}

private fun computeGardenStatusCounts(entries: List<GardenPlanningEntry>): GardenStatusCounts {
    var pending = 0
    var advance = 0
    var paid = 0
    var received = 0
    var trellisCompleted = 0
    var cancelled = 0
    for (entry in entries) {
        if (entry.trellisCompleted) trellisCompleted++
        when (gardenStatusKey(entry)) {
            "Cancelled" -> cancelled++
            "Received" -> received++
            "Fully Paid" -> paid++
            "Advance Paid" -> advance++
            else -> pending++
        }
    }
    return GardenStatusCounts(
        all = entries.size,
        pending = pending,
        advance = advance,
        paid = paid,
        received = received,
        trellisCompleted = trellisCompleted,
        cancelled = cancelled
    )
}

private fun normalizeGardenPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length > 10 && digits.startsWith("91")) digits.removePrefix("91") else digits
}

private fun gardenEntryMatchScore(entry: GardenPlanningEntry, rawQuery: String): Int {
    if (rawQuery.isBlank()) return 1
    val q = normalizeSearchText(rawQuery)
    val qSerial = normalizeSerialKey(rawQuery)
    val qIsPureDigits = qSerial.isNotEmpty() && qSerial.all { it.isDigit() }
    val qPhone = normalizeGardenPhone(rawQuery)

    val serialNorm = normalizeSerialKey(entry.serialNumber)
    val serialDigits = extractSerialTrailingDigits(entry.serialNumber)
    val nameNorm = normalizeSearchText(entry.farmerName)
    val addrNorm = normalizeSearchText(entry.farmerAddress)
    val phoneDigits = entry.contactNumber.filter { it.isDigit() }
    val phoneNoCountry = normalizeGardenPhone(entry.contactNumber)

    return when {
        serialNorm.isNotEmpty() && (serialNorm == qSerial || (qIsPureDigits && serialDigits == qSerial)) -> 1000
        nameNorm.isNotEmpty() && nameNorm == q -> 950
        addrNorm.isNotEmpty() && addrNorm == q -> 920
        qPhone.length >= 10 && (phoneNoCountry == qPhone || phoneDigits == qPhone) -> 900
        serialNorm.isNotEmpty() && qSerial.isNotEmpty() && serialNorm.startsWith(qSerial) -> 850
        nameNorm.startsWith(q) -> 800
        addrNorm.startsWith(q) -> 750
        nameNorm.contains(q) -> 700
        addrNorm.contains(q) -> 650
        qPhone.length >= 4 && (phoneNoCountry.contains(qPhone) || phoneDigits.contains(qPhone)) -> 500
        serialNorm.isNotEmpty() && qSerial.length >= 2 && serialNorm.contains(qSerial) -> 480
        else -> 300
    }
}

private fun gardenSerialSortKey(serial: String): Pair<Int, String> {
    val trailing = extractSerialTrailingDigits(serial).toIntOrNull() ?: Int.MIN_VALUE
    return trailing to serial.lowercase(Locale.ROOT)
}

private fun rankAndSortGardenEntries(
    entries: List<GardenPlanningEntry>,
    searchQuery: String,
    sortOrder: RecordsSortOrder
): List<GardenPlanningEntry> {
    if (entries.isEmpty()) return entries
    val hasQuery = searchQuery.isNotBlank()
    val scored = if (hasQuery) {
        entries.map { it to gardenEntryMatchScore(it, searchQuery) }
    } else {
        entries.map { it to 0 }
    }

    val comparator: Comparator<Pair<GardenPlanningEntry, Int>> = when (sortOrder) {
        RecordsSortOrder.NEWEST ->
            compareByDescending<Pair<GardenPlanningEntry, Int>> { it.second }
                .thenByDescending { it.first.timestamp }
                .thenByDescending { gardenSerialSortKey(it.first.serialNumber).first }
        RecordsSortOrder.HIGHEST_TOTAL ->
            compareByDescending<Pair<GardenPlanningEntry, Int>> { it.second }
                .thenByDescending { it.first.totalCost }
        RecordsSortOrder.HIGHEST_DUE ->
            compareByDescending<Pair<GardenPlanningEntry, Int>> { it.second }
                .thenByDescending {
                    if (it.first.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
                    else maxOf(0.0, it.first.totalCost - it.first.amountPaid)
                }
        RecordsSortOrder.SERIAL_DESC ->
            compareByDescending<Pair<GardenPlanningEntry, Int>> { it.second }
                .thenByDescending { gardenSerialSortKey(it.first.serialNumber).first }
                .thenByDescending { gardenSerialSortKey(it.first.serialNumber).second }
        RecordsSortOrder.NAME_AZ ->
            compareByDescending<Pair<GardenPlanningEntry, Int>> { it.second }
                .thenBy { it.first.farmerName.lowercase(Locale.ROOT) }
    }

    return scored.sortedWith(comparator).map { it.first }
}

private fun buildGardenLedgerShareText(
    title: String,
    entries: List<GardenPlanningEntry>
): String {
    val totalAmount = entries.sumOf { it.totalCost }
    val receivedAmount = entries.sumOf { it.amountPaid }
    val pendingAmount = entries.sumOf {
        if (it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
        else maxOf(0.0, it.totalCost - it.amountPaid)
    }
    val totalPlants = calculateGardenTotalPlants(entries)
    val totalKanal = calculateGardenTotalKanal(entries)

    return buildString {
        appendLine("📒 $title")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("Bookings: ${entries.size}")
        appendLine("Total Plants: ${AppFormatter.formatNumber(totalPlants)}")
        if (totalKanal > 0.0) {
            appendLine("Total Area: ${formatGardenTotalKanal(totalKanal)}")
        }
        appendLine("Total Amount: ${AppFormatter.formatMoneyWhole(totalAmount)}")
        appendLine("Received: ${AppFormatter.formatMoneyWhole(receivedAmount)}")
        appendLine("Pending Due: ${AppFormatter.formatMoneyWhole(pendingAmount)}")
        if (entries.size <= 25 && entries.isNotEmpty()) {
            appendLine()
            appendLine("Entries:")
            entries.forEachIndexed { idx, entry ->
                val serial = if (entry.serialNumber.isNotBlank()) "#${entry.serialNumber}" else "—"
                val name = entry.farmerName.ifBlank { "Farmer" }
                val amt = AppFormatter.formatMoneyWhole(entry.totalCost)
                val status = if (entry.paymentStatus.equals("Cancelled", ignoreCase = true)) "Cancelled" else {
                    val rem = maxOf(0.0, entry.totalCost - entry.amountPaid)
                    if (rem <= 0.01) "Paid" else "Due ${AppFormatter.formatMoneyWhole(rem)}"
                }
                val trellis = if (entry.trellisCompleted) " · Trellis ✓" else ""
                appendLine("${idx + 1}. $name ($serial) · $amt · $status$trellis")
            }
        }
    }.trim()
}

@Composable
private fun GardenLedgerControlsStrip(
    sortOrder: RecordsSortOrder,
    onCycleSort: () -> Unit,
    isCompactView: Boolean,
    onToggleViewDensity: () -> Unit,
    activeStatusChip: String,
    statusCounts: GardenStatusCounts,
    onSelectStatusChip: (String) -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val secondaryChipColor = MaterialTheme.colorScheme.secondary
    val chips = remember(statusCounts, isDark, secondaryChipColor) {
        buildList {
            add(Triple("All Records", "All (${statusCounts.all})", secondaryChipColor))
            add(Triple("Pending", "Pending (${statusCounts.pending})", if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)))
            add(Triple("Advance Paid", "Advance (${statusCounts.advance})", if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)))
            add(Triple("Fully Paid", "Paid (${statusCounts.paid})", emerald))
            add(Triple("Received", "Received (${statusCounts.received})", if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)))
            add(Triple("Trellis Comp.", "Trellis Comp. (${statusCounts.trellisCompleted})", emerald))
            if (statusCounts.cancelled > 0) {
                add(Triple("Cancelled", "Cancelled (${statusCounts.cancelled})", if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)))
            }
        }
    }

    val calmInactiveBg = MaterialTheme.colorScheme.surfaceContainer
    val calmInactiveBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.55f else 0.70f)
    val calmInactiveFg = MaterialTheme.colorScheme.onSurfaceVariant
    val calmInactiveIconTint = MaterialTheme.colorScheme.onSurfaceVariant

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        // 1. Sort Cycle Pill (calm when at default SERIAL_DESC, highlighted with Secondary when changed)
        item(key = "garden_sort_cycle_pill", contentType = "filter_pill") {
            val isSortActive = sortOrder != RecordsSortOrder.SERIAL_DESC
            val sortBg = if (isSortActive) MaterialTheme.colorScheme.secondaryContainer else calmInactiveBg
            val sortBorder = if (isSortActive) MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f) else calmInactiveBorder
            val sortFg = if (isSortActive) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveFg
            val sortIconTint = if (isSortActive) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveIconTint
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = sortBg,
                border = BorderStroke(if (isSortActive) 1.dp else 0.75.dp, sortBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onCycleSort()
                    }
                    .testTag("garden_records_sort_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Sort records",
                        tint = sortIconTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = sortOrder.label,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSortActive) FontWeight.Bold else FontWeight.Medium,
                        color = sortFg,
                        maxLines = 1
                    )
                }
            }
        }

        // 2. View Density Toggle Pill
        item(key = "garden_density_toggle_pill", contentType = "filter_pill") {
            val pillBg = if (isCompactView) MaterialTheme.colorScheme.secondaryContainer else calmInactiveBg
            val pillFg = if (isCompactView) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveFg
            val pillIconTint = if (isCompactView) MaterialTheme.colorScheme.onSecondaryContainer else calmInactiveIconTint
            val pillBorder = if (isCompactView) MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f) else calmInactiveBorder
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(if (isCompactView) 1.dp else 0.75.dp, pillBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        onToggleViewDensity()
                    }
                    .testTag("garden_records_density_toggle_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = if (isCompactView) Icons.Rounded.ViewHeadline else Icons.Rounded.ViewAgenda,
                        contentDescription = if (isCompactView) "Compact Row View" else "Detailed Card View",
                        tint = pillIconTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isCompactView) "Compact" else "Cards",
                        fontSize = 11.5.sp,
                        fontWeight = if (isCompactView) FontWeight.Bold else FontWeight.Medium,
                        color = pillFg,
                        maxLines = 1
                    )
                }
            }
        }

        // 3. Status & Trellis Filter Chips with Live Counts
        items(
            items = chips,
            key = { it.first },
            contentType = { "garden_status_chip" }
        ) { (key, label, chipColor) ->
            val isSelected = activeStatusChip == key
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) chipColor else calmInactiveBg,
                animationSpec = tween(140),
                label = "garden_status_bg_$key"
            )
            val activeFg = if (chipColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
            val fgColor = if (isSelected) activeFg else calmInactiveFg
            val borderColor = if (isSelected) chipColor else calmInactiveBorder
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = bgColor,
                border = BorderStroke(if (isSelected) 1.dp else 0.75.dp, borderColor),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onSelectStatusChip(key)
                    }
                    .testTag("garden_status_chip_${key.lowercase().replace(" ", "_").replace(".", "")}")
            ) {
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = fgColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactGardenRecordRow(
    entry: GardenPlanningEntry,
    searchQuery: String,
    isSelected: Boolean,
    inSelectionMode: Boolean,
    onToggleSelect: () -> Unit,
    onOpenDetail: () -> Unit,
    backdrop: Backdrop? = null,
    paletteAccent: Color = MaterialTheme.colorScheme.primary
) {
    val haptics = rememberHaptics()
    val morphController = LocalRecordCardMorphController.current
    var cardBounds by remember { mutableStateOf<Rect?>(null) }
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val rowShape = appSmallShape()
    val statusColor = remember(entry, isDark) {
        gardenStatusColor(entry, isDark)
    }
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF047857)
    val isCancelled = entry.paymentStatus.equals("Cancelled", ignoreCase = true)
    val totalAmount = entry.totalCost
    val remBalance = remember(totalAmount, entry.amountPaid, isCancelled) {
        if (isCancelled) 0.0 else maxOf(0.0, totalAmount - entry.amountPaid)
    }
    val initial = remember(entry.farmerName) {
        entry.farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    }
    val village = remember(entry.farmerAddress) {
        entry.farmerAddress.trim().split(",").firstOrNull()?.trim().orEmpty()
    }
    val formattedTotal = remember(totalAmount) { AppFormatter.formatMoneyWhole(totalAmount) }
    val formattedDue = remember(remBalance) { AppFormatter.formatMoneyWhole(remBalance) }
    val avatarBrush = remember(isSelected, paletteAccent, statusColor, isDark) {
        if (isSelected) {
            Brush.linearGradient(listOf(paletteAccent, paletteAccent.copy(alpha = 0.85f)))
        } else {
            Brush.linearGradient(
                listOf(
                    paletteAccent.copy(alpha = if (isDark) 0.30f else 0.18f),
                    statusColor.copy(alpha = if (isDark) 0.18f else 0.11f)
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    cardBounds = coords.boundsInRoot()
                }
            }
            .recordsCardSurface(
                backdrop = backdrop,
                shape = rowShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = if (isSelected) paletteAccent else null,
                activeBorderWidthDp = 1.75f
            )
            .clip(rowShape)
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                        onToggleSelect()
                    } else {
                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                        cardBounds?.let { morphController?.captureGardenBounds(it) }
                        onOpenDetail()
                    }
                },
                onLongClick = {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    onToggleSelect()
                }
            )
            .testTag("garden_record_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(avatarBrush)
                    .border(
                        1.dp,
                        paletteAccent.copy(alpha = if (isSelected) 0.9f else 0.32f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    ThemedIcon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = initial,
                        color = if (isDark) Color.White else paletteAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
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
                    HighlightedText(
                        text = entry.farmerName.ifBlank { "Farmer" },
                        query = searchQuery,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        isDark = isDark,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (entry.serialNumber.isNotBlank()) {
                        Text(
                            text = "#${entry.serialNumber}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary,
                            maxLines = 1
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.5.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = village.ifBlank { gardenStatusKey(entry) },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (entry.trellisCompleted) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = Color(0xFF10B981).copy(alpha = if (isDark || isAmoled) 0.18f else 0.13f),
                            border = BorderStroke(0.5.dp, Color(0xFF10B981).copy(alpha = 0.50f))
                        ) {
                            Text(
                                text = "✓ Trellis",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = formattedTotal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (remBalance > 0.01) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFFEF4444).copy(alpha = if (isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = "Due $formattedDue",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                } else {
                    Text(
                        text = if (isCancelled) "Cancelled" else "Settled",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickPayGardenDialog(
    entry: GardenPlanningEntry,
    onDismiss: () -> Unit,
    onConfirmPayment: (addedAmount: Double, paymentModeNote: String, paymentDate: String) -> Unit
) {
    val totalAmount = entry.totalCost
    val alreadyPaid = entry.amountPaid
    val remainingDue = maxOf(0.0, totalAmount - alreadyPaid)
    val isDark = isAppInDarkMode()
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var amountInput by remember(entry.id) {
        mutableStateOf(
            if (remainingDue > 0.0) {
                if (remainingDue % 1.0 == 0.0) remainingDue.toLong().toString()
                else String.format(Locale.US, "%.2f", remainingDue)
            } else ""
        )
    }
    var paymentModeInput by remember(entry.id) { mutableStateOf("Cash") }
    var selectedDateMillis by remember(entry.id) { mutableStateOf(System.currentTimeMillis()) }

    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }
    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0

    val addQuickAmount: (Double) -> Unit = { delta ->
        val base = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
        val next = (base + delta).let { if (remainingDue > 0.0) it.coerceAtMost(remainingDue) else it }
        amountInput = if (next % 1.0 == 0.0) {
            next.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", next)
        }
    }

    val quickChips = remember {
        listOf(
            "+₹500" to 500.0,
            "+₹1,000" to 1_000.0,
            "+₹5,000" to 5_000.0
        )
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Record Payment",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${entry.farmerName.ifBlank { "Farmer" }}${if (entry.serialNumber.isNotBlank()) " · #${entry.serialNumber}" else ""}",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = appSmallShape(),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.5f else 0.7f),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("Total", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(totalAmount),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = tnumStyle
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Already Paid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(alreadyPaid),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                style = tnumStyle
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Remaining Due", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(remainingDue),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                style = tnumStyle
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) amountInput = cleaned
                    },
                    label = { Text("Amount Received (₹)") },
                    singleLine = true,
                    textStyle = tnumStyle,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garden_quick_pay_amount_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickChips.forEach { (label, deltaAmount) ->
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = emerald.copy(alpha = if (isDark) 0.16f else 0.10f),
                            border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { addQuickAmount(deltaAmount) }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                style = tnumStyle,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                    if (remainingDue > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = emerald,
                            border = BorderStroke(0.75.dp, emerald),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    amountInput = if (remainingDue % 1.0 == 0.0) {
                                        remainingDue.toLong().toString()
                                    } else {
                                        String.format(Locale.US, "%.2f", remainingDue)
                                    }
                                }
                        ) {
                            Text(
                                text = "Full Due (${AppFormatter.formatMoneyWhole(remainingDue)})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                style = tnumStyle,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                QuickPayDatePickerSection(
                    selectedDateMillis = selectedDateMillis,
                    onDateSelectedMillis = { selectedDateMillis = it },
                    accentColor = emerald,
                    isDark = isDark,
                    testTagPrefix = "garden_quick_pay"
                )

                PaymentModeInputSection(
                    paymentModeInput = paymentModeInput,
                    onPaymentModeChange = { paymentModeInput = it },
                    accentColor = emerald,
                    isDark = isDark,
                    fieldTestTag = "garden_quick_pay_mode_input"
                )

                if (isValid) {
                    val newPaid = (alreadyPaid + parsedAmount).coerceAtMost(totalAmount)
                    val newDue = (totalAmount - newPaid).coerceAtLeast(0.0)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Text(
                        text = if (newDue <= 0.01) {
                            "This payment will mark the booking Fully Paid."
                        } else {
                            "Remaining due after payment: ${AppFormatter.formatMoneyWhole(newDue)}"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (newDue <= 0.01) emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = tnumStyle
                    )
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
                    val finalModeNote = paymentModeInput.trim().ifBlank { "Cash" }
                    onConfirmPayment(parsedAmount, finalModeNote, formatDateMillisDdMmYyyy(selectedDateMillis))
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("garden_quick_pay_save_button")
            ) {
                Text("Record Payment", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun FloatingGardenMultiSelectBar(
    selectedEntries: List<GardenPlanningEntry>,
    totalVisibleCount: Int,
    onSelectAllOrClear: () -> Unit,
    onMarkPaidSelected: () -> Unit,
    onMarkReceivedSelected: () -> Unit = {},
    onExportPdfSelected: () -> Unit,
    onShareSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onExitSelection: () -> Unit,
    backdrop: Backdrop?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val allSelected = selectedEntries.size >= totalVisibleCount && totalVisibleCount > 0
    val selectedTotal = remember(selectedEntries) { selectedEntries.sumOf { it.totalCost } }
    val selectedDue = remember(selectedEntries) {
        selectedEntries.sumOf {
            if (it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0
            else maxOf(0.0, it.totalCost - it.amountPaid)
        }
    }
    val selectedPlants = remember(selectedEntries) { calculateGardenTotalPlants(selectedEntries) }
    val barShape = RoundedCornerShape(22.dp)
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val red = if (isDark || isAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = barShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = accentColor.copy(alpha = 0.45f),
                activeBorderWidthDp = 1f,
                area = com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
            )
            .testTag("garden_multi_select_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onExitSelection,
                    modifier = Modifier.testTag("garden_multi_select_close_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit selection",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${selectedEntries.size} selected · ${AppFormatter.formatMoneyWhole(selectedTotal)}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = tnumStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Due ${AppFormatter.formatMoneyWhole(selectedDue)} · ${AppFormatter.formatNumber(selectedPlants)} plants",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedDue > 0.01) red else emerald,
                        style = tnumStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = onSelectAllOrClear,
                    modifier = Modifier.testTag("garden_multi_select_all_button")
                ) {
                    Text(
                        text = if (allSelected) "Deselect" else "Select All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                IconButton(
                    onClick = onShareSelected,
                    modifier = Modifier.testTag("garden_multi_select_share_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share selected summary",
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onMarkPaidSelected,
                    enabled = selectedDue > 0.01,
                    shape = RoundedCornerShape(percent = 50),
                    color = emerald.copy(alpha = if (selectedDue > 0.01) 0.16f else 0.07f),
                    border = BorderStroke(0.75.dp, emerald.copy(alpha = if (selectedDue > 0.01) 0.45f else 0.2f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("garden_multi_select_mark_paid_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Mark selected paid",
                            tint = if (selectedDue > 0.01) emerald else emerald.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Mark Paid",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedDue > 0.01) emerald else emerald.copy(alpha = 0.5f),
                            maxLines = 1
                        )
                    }
                }

                val hasUnreceived = remember(selectedEntries) {
                    selectedEntries.any {
                        val sk = gardenStatusKey(it)
                        sk != "Cancelled" && sk != "Received"
                    }
                }
                val cyan = if (isDark || isAmoled) Color(0xFF22D3EE) else Color(0xFF0891B2)
                Surface(
                    onClick = onMarkReceivedSelected,
                    enabled = hasUnreceived,
                    shape = RoundedCornerShape(percent = 50),
                    color = cyan.copy(alpha = if (hasUnreceived) 0.16f else 0.07f),
                    border = BorderStroke(0.75.dp, cyan.copy(alpha = if (hasUnreceived) 0.45f else 0.2f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("garden_multi_select_mark_received_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = "Mark selected received",
                            tint = if (hasUnreceived) cyan else cyan.copy(alpha = 0.5f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Received",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasUnreceived) cyan else cyan.copy(alpha = 0.5f),
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onExportPdfSelected,
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("garden_multi_select_export_pdf_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Export selected PDF",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Export PDF",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onDeleteSelected,
                    shape = RoundedCornerShape(percent = 50),
                    color = red.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, red.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("garden_multi_select_delete_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete selected",
                            tint = red,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Delete",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = red,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun GardenPlanningRecordCard(
    entry: GardenPlanningEntry,
    currencyFormat: NumberFormat,
    onViewDetails: () -> Unit,
    onToggleReceived: () -> Unit = {},
    onEdit: () -> Unit,
    onRepeatBooking: () -> Unit = {},
    onDelete: () -> Unit,
    onQuickPay: () -> Unit = {},
    onToggleSelect: () -> Unit = {},
    isSelected: Boolean = false,
    inSelectionMode: Boolean = false,
    searchQuery: String = "",
    context: Context,
    isDark: Boolean = isAppInDarkMode(),
    paletteAccent: Color = MaterialTheme.colorScheme.primary,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null
) {
    @Suppress("UNUSED_EXPRESSION")
    currencyFormat
    @Suppress("UNUSED_EXPRESSION")
    hazeState

    val haptics = rememberHaptics()
    val isAmoled = isAppInAmoledMode()
    val cardShape = appCardShape()
    val isDarkOrAmoled = isDark || isAmoled
    var showMoreMenu by remember { mutableStateOf(false) }
    var moreAnchorBounds by remember { mutableStateOf<Rect?>(null) }
    val moreRecoil = rememberMorphTriggerRecoilController()
    val morphController = LocalRecordCardMorphController.current
    var cardBounds by remember { mutableStateOf<Rect?>(null) }
    val statusLabel = remember(entry) {
        gardenStatusKey(entry)
    }
    val statusAccent = remember(entry, isDark) {
        gardenStatusColor(entry, isDark)
    }
    val isCancelled = statusLabel == "Cancelled"
    val isReceived = statusLabel == "Received"
    val totalAmount = entry.totalCost
    val remBalance = remember(totalAmount, entry.amountPaid, isCancelled) {
        if (isCancelled) 0.0 else maxOf(0.0, totalAmount - entry.amountPaid)
    }
    val rawPaidRatio = remember(totalAmount, entry.amountPaid) {
        if (totalAmount > 0.01) {
            (entry.amountPaid / totalAmount).toFloat().coerceIn(0f, 1f)
        } else 0f
    }

    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val red = if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    val initialLetter = remember(entry.farmerName) {
        entry.farmerName.trim().take(1).uppercase().ifBlank { "F" }
    }
    val avatarBrush = remember(isSelected, paletteAccent, statusAccent, isDarkOrAmoled) {
        if (isSelected) {
            Brush.linearGradient(listOf(paletteAccent, paletteAccent.copy(alpha = 0.85f)))
        } else {
            Brush.linearGradient(
                listOf(
                    paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.22f),
                    statusAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f)
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    cardBounds = coords.boundsInRoot()
                }
            }
            .expressiveExpand()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = if (isSelected) paletteAccent else null,
                activeBorderWidthDp = 1.8f
            )
            .iosPressScale(scaleDown = 0.978f)
            .waterDropRipple(shape = cardShape)
            .clip(cardShape)
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                        onToggleSelect()
                    } else {
                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                        cardBounds?.let { morphController?.captureGardenBounds(it) }
                        onViewDetails()
                    }
                },
                onLongClick = {
                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                    onToggleSelect()
                }
            )
            .testTag("garden_record_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val barWidthPx = 3.5.dp.toPx()
                    val insetPx = 12.dp.toPx()
                    val barHeight = (size.height - insetPx * 2f).coerceAtLeast(0f)
                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = statusAccent,
                            topLeft = Offset(0f, insetPx),
                            size = Size(barWidthPx, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Tonal Gradient Initial Avatar + Farmer Name + #Serial + Date + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(avatarBrush)
                        .border(
                            1.25.dp,
                            if (isSelected) paletteAccent else paletteAccent.copy(alpha = if (isDark || isAmoled) 0.55f else 0.35f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        ThemedIcon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    } else {
                        Text(
                            text = initialLetter,
                            color = if (isDark || isAmoled) Color.White else paletteAccent,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    HighlightedText(
                        text = entry.farmerName.ifBlank { "Farmer Name Not Specified" },
                        query = searchQuery,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark || isAmoled) Color.White else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        isDark = isDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (entry.serialNumber.isNotBlank()) {
                            Surface(
                                shape = appSmallShape(),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(
                                    0.75.dp,
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark || isAmoled) 0.42f else 0.30f)
                                )
                            ) {
                                HighlightedText(
                                    text = "#${entry.serialNumber}",
                                    query = searchQuery,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    isDark = isDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }

                        if (entry.bookingDate.isNotBlank()) {
                            Text(
                                text = "• ${AppFormatter.formatDisplayDateString(entry.bookingDate)}",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                val badgeShape = appSmallShape()
                val deliveryUrgency = remember(entry.id, entry.expectedDelivery, isCancelled, isReceived) {
                    computeDeliveryUrgency(entry.expectedDelivery, isCancelled, isReceived)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (deliveryUrgency == DeliveryUrgency.OVERDUE) {
                        Box(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(red.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f), shape = badgeShape)
                                .border(BorderStroke(0.75.dp, red.copy(alpha = 0.44f)), shape = badgeShape)
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                .testTag("garden_delivery_overdue_${entry.id}")
                        ) {
                            Text(
                                text = "Delivery Overdue",
                                color = red,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else if (deliveryUrgency == DeliveryUrgency.SOON) {
                        Box(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(paletteAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.11f), shape = badgeShape)
                                .border(BorderStroke(0.75.dp, paletteAccent.copy(alpha = 0.36f)), shape = badgeShape)
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                .testTag("garden_delivery_soon_${entry.id}")
                        ) {
                            Text(
                                text = "Delivering Soon",
                                color = paletteAccent,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(badgeShape)
                            .background(statusAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.13f), shape = badgeShape)
                            .border(BorderStroke(0.75.dp, statusAccent.copy(alpha = 0.40f)), shape = badgeShape)
                            .padding(horizontal = 8.dp, vertical = 3.5.dp)
                    ) {
                        Text(
                            text = entry.paymentStatus.ifBlank { statusLabel },
                            color = statusAccent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            val parsedLines = remember(entry.id, entry.varietyLinesJson) {
                if (entry.varietyLinesJson.isNotBlank()) com.example.data.parseVarietyLines(entry.varietyLinesJson) else emptyList()
            }
            val isMultiVariety = parsedLines.isNotEmpty()
            val aggregateKanalArea = remember(parsedLines, entry.totalKanalArea) {
                if (parsedLines.isNotEmpty()) parsedLines.sumOf { it.kanalArea } else entry.totalKanalArea
            }
            val aggregateTotalPlants = remember(parsedLines, entry.totalKanalArea, entry.plantsPerKanal) {
                if (parsedLines.isNotEmpty()) parsedLines.sumOf { it.effectiveQuantity } else (entry.totalKanalArea * entry.plantsPerKanal).toInt()
            }
            val groupingPref = DisplayPreferences.numberGrouping
            val formattedBookedPlants = remember(aggregateTotalPlants, groupingPref) {
                AppFormatter.formatNumber(aggregateTotalPlants)
            }
            val isZeroBooked = aggregateTotalPlants <= 0
            val chipAccent = if (isZeroBooked) Color(0xFF64748B) else paletteAccent

            // Address & Booked chip row (BoxWithConstraints safely inside Column, no IntrinsicSize)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val fullBookedText = "Booked: $formattedBookedPlants plants"
                val bookedChipText = if (maxWidth < 240.dp || (fullBookedText.length > 22 && maxWidth < 280.dp)) {
                    "Booked: $formattedBookedPlants"
                } else {
                    fullBookedText
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (entry.farmerAddress.isNotBlank()) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            HighlightedText(
                                text = entry.farmerAddress,
                                query = searchQuery,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                isDark = isDark
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Surface(
                        shape = appSmallShape(),
                        color = chipAccent.copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f),
                        border = BorderStroke(0.75.dp, chipAccent.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = bookedChipText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark || isAmoled) (if (isZeroBooked) Color(0xFF94A3B8) else Color.White) else chipAccent,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Contact & emerald Trellis Comp. badge (NO completion date shown)
            if (entry.contactNumber.isNotBlank() || entry.trellisCompleted) {
                val trellisEmerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF047857)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry.contactNumber.isNotBlank()) {
                        val callTint = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clip(appSmallShape())
                                .clickable {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${entry.contactNumber}"))
                                    try { context.startActivity(dialIntent) } catch (_: Exception) {}
                                }
                                .padding(vertical = 2.dp)
                                .testTag("garden_call_phone_${entry.id}")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call farmer",
                                tint = callTint,
                                modifier = Modifier.size(14.dp)
                            )
                            HighlightedText(
                                text = entry.contactNumber,
                                query = searchQuery,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = callTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                isDark = isDark
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (entry.trellisCompleted) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF10B981).copy(alpha = if (isDark || isAmoled) 0.18f else 0.14f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("trellis_completed_badge_${entry.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Trellis Completed",
                                    tint = trellisEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Trellis Comp.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = trellisEmerald,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Multi-Variety Pill Row (FlowRow up to 3 pills + "+N more")
            if (parsedLines.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    parsedLines.take(3).forEach { line ->
                        val label = line.variety.trim().ifBlank { line.rootstock.trim() }.ifBlank { "Item" }
                        val qty = line.effectiveQuantity
                        Surface(
                            shape = appSmallShape(),
                            color = paletteAccent.copy(alpha = if (isDark || isAmoled) 0.14f else 0.08f),
                            border = BorderStroke(0.5.dp, paletteAccent.copy(alpha = 0.24f))
                        ) {
                            Text(
                                text = if (qty > 0) "$label · $qty" else label,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark || isAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                    if (parsedLines.size > 3) {
                        Surface(
                            shape = appSmallShape(),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = "+${parsedLines.size - 3} more",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }
            } else if (entry.plantVariety.isNotBlank() || entry.rootStock.isNotBlank()) {
                val specDetail = buildString {
                    if (entry.plantVariety.isNotBlank()) append(entry.plantVariety)
                    if (entry.rootStock.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(entry.rootStock)
                    }
                }
                Text(
                    text = specDetail,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Kanal & Orchard Area info line
            val displayPlantsPerKanal = if (isMultiVariety && aggregateKanalArea > 0) {
                Math.round(aggregateTotalPlants / aggregateKanalArea).toInt()
            } else {
                entry.plantsPerKanal
            }
            val areaAndPlantsText = if (isMultiVariety && aggregateKanalArea <= 0) {
                "$formattedBookedPlants Plants"
            } else {
                "$aggregateKanalArea Kanals • $displayPlantsPerKanal Plants/Kanal"
            }
            Text(
                text = areaAndPlantsText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // 3-Column Financial Strip (Total | Paid | Due) + Animated Mini Progress Bar
            val finShape = appSmallShape()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(finShape)
                    .background(
                        if (isAmoled) Color.White.copy(alpha = 0.05f)
                        else if (isDark) Color.White.copy(alpha = 0.06f)
                        else Color.Black.copy(alpha = 0.035f)
                    )
                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), finShape)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val finTnum = remember { TextStyle(fontFeatureSettings = "tnum") }
                    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = AppFormatter.formatMoneyWhole(totalAmount),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark || isAmoled) Color.White else Color(0xFF0F172A),
                            style = finTnum,
                            maxLines = 1
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Paid",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = AppFormatter.formatMoneyWhole(entry.amountPaid),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = emerald,
                            style = finTnum,
                            maxLines = 1
                        )
                    }

                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Due",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = when {
                                isCancelled -> "Cancelled"
                                remBalance > 0.01 -> AppFormatter.formatMoneyWhole(remBalance)
                                else -> "Settled"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                isCancelled -> MaterialTheme.colorScheme.onSurfaceVariant
                                remBalance > 0.01 -> red
                                else -> emerald
                            },
                            style = finTnum,
                            maxLines = 1
                        )
                    }
                }

                    if (!isCancelled) {
                        LiquidMercuryPaymentBar(
                            targetProgress = rawPaidRatio,
                            fillColor = emerald,
                            barHeight = 4.dp,
                            animationKey = entry.id,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (remBalance > 0.01 && entry.amountPaid > 0.01) {
                            val lastPaymentHint = remember(entry.id, entry.installmentHistoryJson, entry.amountPaid, entry.bookingDate) {
                                formatLastPaymentHint(entry.installmentHistoryJson, entry.amountPaid, entry.bookingDate)
                            }
                            if (!lastPaymentHint.isNullOrBlank()) {
                                Text(
                                    text = lastPaymentHint,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("garden_last_payment_hint_${entry.id}")
                                )
                            }
                        }
                    }
                }

                // Clean 4-Action Card Dock: WhatsApp, +₹ Pay (when due > 0), Details, More (⋯)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Direct 1-Tap WhatsApp Reminder
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF16A34A).copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                            .border(0.75.dp, Color(0xFF16A34A).copy(alpha = 0.36f), CircleShape)
                            .waterDropRipple(color = Color(0xFF16A34A), shape = CircleShape)
                            .iosPressable {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                if (entry.contactNumber.isNotBlank()) {
                                    val summary = if (parsedLines.isNotEmpty()) {
                                        parsedLines.take(2).joinToString(", ") {
                                            it.variety.trim().ifBlank { it.rootstock.trim() }.ifBlank { "Item" }
                                        }
                                    } else entry.plantVariety
                                    val msg = buildDirectWhatsAppReminderMessage(
                                        farmerName = entry.farmerName,
                                        serialNumber = entry.serialNumber,
                                        totalAmount = totalAmount,
                                        amountPaid = entry.amountPaid,
                                        dueAmount = remBalance,
                                        varietySummary = summary,
                                        expectedDelivery = entry.expectedDelivery
                                    )
                                    WhatsAppHelper.openWhatsAppChat(context, entry.contactNumber, msg)
                                } else {
                                    Toast.makeText(context, "No contact number available", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .testTag("garden_whatsapp_${entry.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Send WhatsApp Reminder",
                            tint = if (isDark || isAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // 2. 1-Tap Quick Receive Payment (+₹ Pay)
                    if (!isCancelled && remBalance > 0.01) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .interactiveLiquidPress(
                                    shape = RoundedCornerShape(percent = 50),
                                    isWidePill = true
                                )
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                                .border(0.75.dp, emerald.copy(alpha = 0.45f), RoundedCornerShape(percent = 50))
                                .waterDropRipple(color = emerald, shape = RoundedCornerShape(percent = 50))
                                .iosPressable {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onQuickPay()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("garden_quick_pay_${entry.id}")
                        ) {
                            Text(
                                text = "+₹ Pay",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = emerald,
                                maxLines = 1
                            )
                        }
                    }

                    // 3. View Details pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .interactiveLiquidPress(
                                shape = RoundedCornerShape(percent = 50),
                                isWidePill = true
                            )
                            .clip(RoundedCornerShape(percent = 50))
                            .background(paletteAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.10f))
                            .border(0.75.dp, paletteAccent.copy(alpha = 0.34f), RoundedCornerShape(percent = 50))
                            .waterDropRipple(color = paletteAccent, shape = RoundedCornerShape(percent = 50))
                            .iosPressable {
                                haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
                                cardBounds?.let { morphController?.captureGardenBounds(it) }
                                onViewDetails()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Details",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = paletteAccent,
                            maxLines = 1
                        )
                        ThemedIcon(
                            imageVector = Icons.AutoMirrored.Default.KeyboardArrowRight,
                            contentDescription = "View Details",
                            tint = paletteAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // 4. More (⋯) Liquid Glass MorphPopupMenu
                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .morphMenuTriggerRecoil(moreRecoil)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.localToWindow(Offset.Zero)
                                    val sz = coords.size
                                    moreAnchorBounds = Rect(pos.x, pos.y, pos.x + sz.width, pos.y + sz.height)
                                }
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f))
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    showMoreMenu = true
                                }
                                .testTag("garden_more_menu_${entry.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "More actions",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        MorphPopupMenu(
                            expanded = showMoreMenu,
                            anchorBounds = moreAnchorBounds ?: Rect.Zero,
                            onDismissRequest = { showMoreMenu = false },
                            width = 200.dp,
                            triggerRecoil = moreRecoil
                        ) {
                            if (!isCancelled) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isReceived) "Unmark Received" else "Mark Received",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    leadingIcon = {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = emerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onToggleReceived()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Edit Booking", fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = paletteAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Repeat Booking", fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = paletteAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onRepeatBooking()
                                }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Delete",
                                        fontWeight = FontWeight.Bold,
                                        color = red
                                    )
                                },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = red,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onDelete()
                                }
                            )
                        }
                    }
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
        val isDateField = label.contains("Date", ignoreCase = true) || label.contains("Delivery", ignoreCase = true)
        Text(
            text = value.ifBlank { "N/A" },
            fontSize = if (isDateField) 12.5.sp else 14.sp,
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
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = valueFontWeight ?: FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
fun GardenBookingRecordDetailDialog(
    entry: GardenPlanningEntry,
    viewModel: GardenPlanningViewModel,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onEdit: (GardenPlanningEntry) -> Unit,
    paletteAccent: Color = MaterialTheme.colorScheme.primary,
    hazeState: HazeState? = LocalAppGlassHazeState.current
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    com.example.ui.theme.EnsureLegibleStatusBarIcons(isDark = isDark, isAmoled = isAmoled)
    val sectionTitleColor = if (isDarkOrAmoled) {
        paletteAccent
    } else {
        androidx.compose.ui.graphics.lerp(paletteAccent, Color(0xFF0F172A), 0.22f)
    }
    val detailLabelColor = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    val detailValueColor = if (isDarkOrAmoled) Color.White else Color(0xFF020617)
    BackHandler(onBack = onDismiss)
    var isSavingInstallment by remember { mutableStateOf(false) }
    var isCancelling by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    var showCancelDatePicker by remember { mutableStateOf(false) }
    var pendingCancelDate by remember { mutableStateOf("") }
    var showReceivedConfirm by remember { mutableStateOf(false) }
    var showReceivedDatePicker by remember { mutableStateOf(false) }
    var pendingReceivedDate by remember { mutableStateOf("") }
    var receiptPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showShareReceiptConfirm by remember { mutableStateOf(false) }
    var pendingUnsavedReceipt by remember { mutableStateOf<Pair<Uri, String>?>(null) }
    var showWhatsAppConfirm by remember { mutableStateOf(false) }
    var showWhatsAppQuickSheet by remember { mutableStateOf(false) }
    var showQuickPayDialog by remember { mutableStateOf(false) }
    var showSmsConfirm by remember { mutableStateOf(false) }
    var showTrackingWaConfirm by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var installmentToDeleteIndex by remember { mutableStateOf<Int?>(null) }
    var selectedTemplate by remember { mutableStateOf("Booking Confirmation") }
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    val todayStr = remember { gardenFormatIsoLocal() }
    val trellisHaptics = com.example.ui.haptics.rememberHaptics()
    var currentEntry by remember { mutableStateOf(entry) }
    val allEntriesForDetailSync by viewModel.allEntries.collectAsState()
    LaunchedEffect(allEntriesForDetailSync, currentEntry.id) {
        val latest = allEntriesForDetailSync.firstOrNull { it.id == currentEntry.id }
        if (latest != null && latest.timestamp > currentEntry.timestamp) {
            currentEntry = latest
        }
    }
    var installments by remember(currentEntry.id, currentEntry.installmentHistoryJson, currentEntry.amountPaid, currentEntry.bookingDate) {
        mutableStateOf(parseGardenInstallments(currentEntry.installmentHistoryJson, currentEntry.amountPaid, currentEntry.bookingDate))
    }

    LaunchedEffect(currentEntry.id, currentEntry.installmentHistoryJson, currentEntry.amountPaid, currentEntry.bookingDate) {
        installments = parseGardenInstallments(currentEntry.installmentHistoryJson, currentEntry.amountPaid, currentEntry.bookingDate)
    }

    var newAmountText by remember { mutableStateOf("") }
    var dateTFV by remember { mutableStateOf(TextFieldValue(text = todayStr, selection = TextRange(todayStr.length))) }
    var modeNoteText by remember { mutableStateOf("Cash") }

    val parsedLines = remember(currentEntry.id, currentEntry.varietyLinesJson) {
        if (currentEntry.varietyLinesJson.isNotBlank()) parseVarietyLines(currentEntry.varietyLinesJson) else emptyList()
    }
    val isMultiVariety = parsedLines.isNotEmpty()
    val aggregateKanalArea = remember(parsedLines, currentEntry.totalKanalArea) {
        if (parsedLines.isNotEmpty()) parsedLines.sumOf { it.kanalArea } else currentEntry.totalKanalArea
    }
    val aggregateTotalPlants = remember(parsedLines, currentEntry.totalKanalArea, currentEntry.plantsPerKanal) {
        if (parsedLines.isNotEmpty()) parsedLines.sumOf { it.effectiveQuantity } else (currentEntry.totalKanalArea * currentEntry.plantsPerKanal).toInt()
    }
    val totalPlants = aggregateTotalPlants
    val totalRecordValue = currentEntry.totalCost
    val totalPaidSoFar = remember(installments) { installments.sumOf { it.amount } }
    val remainingBalance = maxOf(0.0, totalRecordValue - totalPaidSoFar)

    val detailHazeState = remember { HazeState() }
    val detailSurfaceColor = MaterialTheme.colorScheme.surface
    val detailPaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit =
        remember(detailSurfaceColor) {
            {
                drawRect(detailSurfaceColor)
                drawContent()
            }
        }
    val detailGlassBackdrop = rememberLayerBackdrop(onDraw = detailPaintBackdrop)
    val detailBackdropCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val detailBackdropCoordsProvider = remember { { detailBackdropCoords.value } }
    val detailPopupVendoredBackdrop = rememberPopupBackdrop(
        backdrop = detailGlassBackdrop,
        sourceCoordinatesProvider = detailBackdropCoordsProvider
    )
    val detailKyantBackdrop = detailGlassBackdrop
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
    val receiptGlassBackdrop = rememberLayerBackdrop(onDraw = receiptPaintBackdrop)
    val receiptBackdropCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val receiptBackdropCoordsProvider = remember { { receiptBackdropCoords.value } }
    val receiptPopupVendoredBackdrop = rememberPopupBackdrop(
        backdrop = receiptGlassBackdrop,
        sourceCoordinatesProvider = receiptBackdropCoordsProvider
    )
    val receiptPopupKyantBackdrop = rememberPopupBackdrop(
        backdrop = receiptGlassBackdrop,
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

    // Derived Executive Dossier state hoisted above LazyColumn so item recycling never resets form state
    val isEntryCancelled = currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)
    val isEntryReceived = currentEntry.paymentStatus.equals("Received", ignoreCase = true)
    val storedReceivedDate = remember(currentEntry.notes) {
        Regex("""\[Received Date:\s*([^\]]+)\]""").find(currentEntry.notes)?.groupValues?.getOrNull(1)?.trim().orEmpty()
    }
    val storedCancelledDate = remember(currentEntry.notes) {
        Regex("""\[Cancelled Date:\s*([^\]]+)\]""").find(currentEntry.notes)?.groupValues?.getOrNull(1)?.trim().orEmpty()
    }
    val stripReceivedTag: (String) -> String = { raw ->
        raw.replace(Regex("""\s*\[Received Date:\s*[^\]]+\]"""), "").trim()
    }
    val stripCancelledTag: (String) -> String = { raw ->
        raw.replace(Regex("""\s*\[Cancelled Date:\s*[^\]]+\]"""), "").trim()
    }
    val isSettledPayment = remainingBalance <= 0.01 && (totalRecordValue > 0.0 || totalPaidSoFar > 0.0)
    val heroStatusLabel = when {
        isEntryCancelled -> "Cancelled"
        isEntryReceived -> "Delivered"
        isSettledPayment -> "Paid"
        totalPaidSoFar > 0.0 -> "Partial"
        else -> "Booked"
    }
    val paymentPct = if (totalRecordValue > 0.0) {
        ((totalPaidSoFar / totalRecordValue) * 100.0).toInt().coerceIn(0, 100)
    } else 0
    val copyGardenSummaryAction: () -> Unit = {
        val summary = buildBookingSummaryText(
            serialNumber = currentEntry.serialNumber,
            farmerName = currentEntry.farmerName,
            contactNumber = currentEntry.contactNumber,
            address = currentEntry.farmerAddress,
            serviceCategory = "Garden Planning",
            statusLabel = heroStatusLabel,
            totalQuantityLabel = "${AppFormatter.formatNumber(totalPlants)} Plants",
            totalAmount = totalRecordValue,
            amountPaid = totalPaidSoFar,
            remainingBalance = remainingBalance,
            bookingDate = currentEntry.bookingDate.ifBlank { todayStr },
            expectedDelivery = currentEntry.expectedDelivery.ifBlank { "Not set" },
            notes = currentEntry.notes,
            extraLines = buildList {
                if (aggregateKanalArea > 0.0) {
                    add("Total Area" to "${AppFormatter.formatNumber(aggregateKanalArea)} Kanals")
                }
                add("Plant Origin" to currentEntry.plantOrigin.ifBlank { "Local Plants" })
                add("Trellis" to if (currentEntry.trellisCompleted) "Completed on site" else "Pending")
            }
        )
        copyTextToClipboard(context, "Booking Summary", summary, "Booking summary copied")
    }
    val openReceiptPreview: () -> Unit = {
        val rData = ReceiptData(
            serialNumber = currentEntry.serialNumber,
            bookingDate = currentEntry.bookingDate.ifBlank { todayStr },
            farmerName = currentEntry.farmerName,
            contactNumber = currentEntry.contactNumber,
            address = currentEntry.farmerAddress,
            orchardLocation = currentEntry.farmerAddress,
            serviceCategory = "Garden Planning",
            plantVariety = currentEntry.plantVariety.ifBlank { "Apple Plants" },
            quantity = "$totalPlants",
            totalAmount = totalRecordValue,
            amountPaid = totalPaidSoFar,
            remainingBalance = remainingBalance,
            paymentStatus = currentEntry.paymentStatus,
            expectedDelivery = currentEntry.expectedDelivery.ifBlank { "Not set" },
            plantOrigin = currentEntry.plantOrigin.ifBlank { "Local Plants" },
            feathers = currentEntry.feathers,
            saplingAge = currentEntry.saplingAge.trim(),
            rootstock = currentEntry.rootStock,
            recordType = "gardenplanning",
            recordId = currentEntry.id,
            totalKanalArea = currentEntry.totalKanalArea,
            costPerPlant = currentEntry.costPerPlant,
            varietyLinesJson = currentEntry.varietyLinesJson,
            isReceived = isEntryReceived,
            receivedDate = if (isEntryReceived) storedReceivedDate else "",
            isCancelled = isEntryCancelled
        )
        val bmp = ReceiptGenerator.generateReceiptBitmap(rData, context)
        receiptPreviewBitmap = bmp
    }

    val toggleGardenReceivedAction: () -> Unit = {
        if (!isEntryReceived) {
            showReceivedDatePicker = true
        } else {
            val nextStatus = when {
                totalPaidSoFar >= totalRecordValue - 0.01 && totalRecordValue > 0.0 -> "Fully Paid"
                totalPaidSoFar > 0.0 -> "Advance Paid"
                else -> "Pending"
            }
            val updatedEntry = currentEntry.copy(
                paymentStatus = nextStatus,
                notes = stripReceivedTag(currentEntry.notes),
                timestamp = System.currentTimeMillis()
            )
            currentEntry = updatedEntry
            viewModel.updateEntrySync(updatedEntry)
            trellisHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
            Toast.makeText(context, "Delivery status set back to pending", Toast.LENGTH_SHORT).show()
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
                        .layerBackdrop(detailGlassBackdrop)
                        .then(if (!isMaterialLookDialog) Modifier.hazeSource(state = detailHazeState) else Modifier)
                ) {
                    // Dedicated background sibling captured into detailAmbientBackdrop for in-page cards.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(detailAmbientBackdrop)
                    ) {
                        PremiumGlassAmbientBackdrop(
                            accentColor = paletteAccent,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            screen = com.example.ui.theme.WallpaperScreen.VIEW_DETAILS,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)) {
                            CancelledWatermark(isDark = isDark)
                        }
                    }

                val detailOverscrollTitleState = rememberIosOverscrollTitleState()
                val dossierOverscrollState = rememberIosElasticOverscrollState()
                DisablePlatformOverscroll {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .scrollEndHaptic()
                        .nestedScroll(detailOverscrollTitleState.nestedScrollConnection)
                        .iosElasticOverscroll(
                            state = dossierOverscrollState,
                            containerEffect = !com.example.ui.theme.DisplayPreferences.squishyCardOverscrollEnabled
                        )
                        .imePadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = scrollUnderTop,
                        bottom = 124.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "garden_large_title", contentType = "garden_large_title") {
                        IosLargeTitleBlock(
                            title = "Serial No. ${currentEntry.serialNumber.ifBlank { "01" }}",
                            subtitle = buildString {
                                append("Garden Planning")
                                if (currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)) {
                                    append(" • CANCELLED")
                                }
                            },
                            isCollapsed = isLargeTitleCollapsed,
                            overscrollState = detailOverscrollTitleState,
                            modifier = Modifier.squishyOverscrollItem(
                                state = dossierOverscrollState,
                                index = 0,
                                role = SquishyOverscrollRole.HEADER
                            )
                        )
                    }

                    // 1. Apple Wallet-Style Booking Hero Pass Card
                    item(key = "garden_wallet_hero_pass", contentType = "garden_wallet_hero_pass") {
                        Box(modifier = Modifier.squishyOverscrollItem(dossierOverscrollState, index = 0, role = SquishyOverscrollRole.CARD)) {
                        WalletBookingHeroPassCard(
                            serviceCategory = "Garden Planning",
                            serialNumber = currentEntry.serialNumber,
                            statusLabel = heroStatusLabel,
                            farmerName = currentEntry.farmerName,
                            address = currentEntry.farmerAddress,
                            bookingDate = currentEntry.bookingDate.ifBlank { todayStr },
                            contactNumber = currentEntry.contactNumber,
                            totalAmount = totalRecordValue,
                            amountPaid = totalPaidSoFar,
                            remainingBalance = remainingBalance,
                            isCancelled = isEntryCancelled,
                            accentColor = paletteAccent,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            backdrop = detailAmbientBackdrop,
                            context = context,
                            onWhatsAppClick = { showWhatsAppQuickSheet = true },
                            onReceiptClick = openReceiptPreview,
                            onQuickPayClick = { showQuickPayDialog = true },
                            onCopyClick = copyGardenSummaryAction
                        )
                        }
                    }

                    // 2. Visual Order Journey Stepper Card (4-stage: Booked -> Payment -> Trellis -> Delivered)
                    item(key = "garden_journey_stepper_card", contentType = "garden_journey_stepper_card") {
                        val gardenLifecycleSteps = remember(
                            currentEntry.bookingDate,
                            currentEntry.trellisCompleted,
                            isSettledPayment,
                            totalPaidSoFar,
                            paymentPct,
                            isEntryReceived,
                            storedReceivedDate
                        ) {
                            listOf(
                            OrderLifecycleStep(
                                title = "Booked",
                                subtitle = currentEntry.bookingDate.takeIf { it.isNotBlank() }?.let { AppFormatter.formatDisplayDateString(it) } ?: "Confirmed",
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
                                title = "Trellis",
                                subtitle = if (currentEntry.trellisCompleted) "On Site" else "Pending",
                                state = if (currentEntry.trellisCompleted) LifecycleStepState.COMPLETED else LifecycleStepState.PENDING
                            ),
                            OrderLifecycleStep(
                                title = "Delivered",
                                subtitle = when {
                                    isEntryReceived && storedReceivedDate.isNotBlank() -> AppFormatter.formatDisplayDateString(storedReceivedDate)
                                    isEntryReceived -> "Completed"
                                    else -> "Pending"
                                },
                                state = if (isEntryReceived) LifecycleStepState.COMPLETED else LifecycleStepState.PENDING
                            )
                            )
                        }
                        Box(modifier = Modifier.squishyOverscrollItem(dossierOverscrollState, index = 1, role = SquishyOverscrollRole.CARD)) {
                        DossierJourneyStepperCard(
                            steps = gardenLifecycleSteps,
                            isCancelled = isEntryCancelled,
                            isDelivered = isEntryReceived,
                            deliveredLabel = "Mark Received",
                            completedDeliveredLabel = "Received",
                            accentColor = paletteAccent,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop,
                            showTogglePill = true,
                            cancelledDate = if (isEntryCancelled) storedCancelledDate else "",
                            onToggleDelivered = toggleGardenReceivedAction
                        )
                        }
                    }

                    // 3. Grouped iOS Garden Plan & Varieties Breakdown Card
                    item(key = "garden_order_varieties_card", contentType = "garden_order_varieties_card") {
                        val gardenDetailRows = remember(
                            currentEntry,
                            totalPlants,
                            aggregateKanalArea,
                            isMultiVariety,
                            paletteAccent,
                            sectionTitleColor,
                            context
                        ) {
                            buildList {
                            add(
                                DossierDetailRowItem(
                                    icon = Icons.Rounded.Park,
                                    iconTint = paletteAccent,
                                    label = "Total Plants",
                                    value = "${AppFormatter.formatNumber(totalPlants)} Plants",
                                    valueColor = sectionTitleColor
                                )
                            )
                            if (aggregateKanalArea > 0.0) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.SquareFoot,
                                        iconTint = Color(0xFF0EA5E9),
                                        label = "Orchard Area",
                                        value = "${AppFormatter.formatNumber(aggregateKanalArea)} Kanals"
                                    )
                                )
                            }
                            if (!isMultiVariety && currentEntry.plantsPerKanal > 0) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.GridOn,
                                        iconTint = Color(0xFF6366F1),
                                        label = "Plants / Kanal",
                                        value = AppFormatter.formatNumber(currentEntry.plantsPerKanal)
                                    )
                                )
                            }
                            add(
                                DossierDetailRowItem(
                                    icon = Icons.Rounded.Eco,
                                    iconTint = Color(0xFF10B981),
                                    label = "Plant Origin",
                                    value = currentEntry.plantOrigin.ifBlank { "Local Plants" }
                                )
                            )
                            if (currentEntry.costPerPlant > 0.0) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Payments,
                                        iconTint = Color(0xFFF59E0B),
                                        label = "Rate / Plant",
                                        value = AppFormatter.formatMoneyWhole(currentEntry.costPerPlant)
                                    )
                                )
                            }
                            if (currentEntry.saplingAge.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Straighten,
                                        iconTint = Color(0xFF8B5CF6),
                                        label = "Sapling Age",
                                        value = currentEntry.saplingAge
                                    )
                                )
                            }
                            if (!isMultiVariety) {
                                if (currentEntry.plantVariety.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Eco,
                                            iconTint = Color(0xFF10B981),
                                            label = "Plant Variety",
                                            value = currentEntry.plantVariety
                                        )
                                    )
                                }
                                if (currentEntry.rootStock.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Grass,
                                            iconTint = Color(0xFF84CC16),
                                            label = "Rootstock",
                                            value = currentEntry.rootStock
                                        )
                                    )
                                }
                                if (currentEntry.feathers.isNotBlank()) {
                                    add(
                                        DossierDetailRowItem(
                                            icon = Icons.Rounded.Spa,
                                            iconTint = Color(0xFF14B8A6),
                                            label = "Feathers",
                                            value = if (currentEntry.feathers.all { it.isDigit() }) "${currentEntry.feathers} branches" else currentEntry.feathers
                                        )
                                    )
                                }
                            }
                            if (currentEntry.expectedDelivery.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Schedule,
                                        iconTint = Color(0xFF0EA5E9),
                                        label = "Expected Delivery",
                                        value = AppFormatter.formatDisplayDateString(currentEntry.expectedDelivery)
                                    )
                                )
                            }
                            if (currentEntry.contactNumber.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.Call,
                                        iconTint = Color(0xFF22C55E),
                                        label = "Contact",
                                        value = currentEntry.contactNumber,
                                        valueColor = Color(0xFF059669),
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${currentEntry.contactNumber.trim()}")))
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "Could not open phone dialer", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                )
                            }
                            if (currentEntry.farmerAddress.isNotBlank()) {
                                add(
                                    DossierDetailRowItem(
                                        icon = Icons.Rounded.LocationOn,
                                        iconTint = Color(0xFFEF4444),
                                        label = "Village / Address",
                                        value = currentEntry.farmerAddress
                                    )
                                )
                            }
                            }
                        }

                        Box(modifier = Modifier.squishyOverscrollItem(dossierOverscrollState, index = 2, role = SquishyOverscrollRole.CARD)) {
                        DossierGroupedDetailCard(
                            headerTitle = "Garden Plan & Varieties",
                            rows = gardenDetailRows,
                            accentColor = paletteAccent,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop,
                            extraContent = if (parsedLines.isNotEmpty() || currentEntry.notes.isNotBlank()) {
                                {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (parsedLines.isNotEmpty()) {
                                            ItemizedVarietyTable(
                                                lines = parsedLines,
                                                totalFallback = totalRecordValue,
                                                accentColor = paletteAccent,
                                                isDarkOrAmoled = isDarkOrAmoled,
                                                unitLabel = "plants"
                                            )
                                        }
                                        if (currentEntry.notes.isNotBlank()) {
                                            BookingNotesCallout(
                                                notes = currentEntry.notes,
                                                accentColor = paletteAccent,
                                                isDarkOrAmoled = isDarkOrAmoled
                                            )
                                        }
                                    }
                                }
                            } else null
                        )
                        }
                    }

                    // 3B. Site Trellis Work Status Card (strictly NO date shown)
                    item(key = "garden_trellis_work_card", contentType = "garden_trellis_work_card") {
                        val trellisEmeraldColor = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF047857)
                        val trellisTintBg = Color(0xFF10B981).copy(
                            alpha = when {
                                currentEntry.trellisCompleted && isDarkOrAmoled -> 0.22f
                                currentEntry.trellisCompleted -> 0.16f
                                isDarkOrAmoled -> 0.12f
                                else -> 0.10f
                            }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squishyOverscrollItem(
                                    state = dossierOverscrollState,
                                    index = 3,
                                    role = SquishyOverscrollRole.CARD
                                )
                                .bookingDetailLiquidGlass(
                                    backdrop = detailAmbientBackdrop,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .testTag("site_trellis_work_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "SITE TRELLIS WORK",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = sectionTitleColor
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val trellisIconShape = appInputShape()
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(trellisIconShape)
                                            .background(trellisTintBg)
                                            .border(
                                                width = 1.dp,
                                                color = Color(0xFF10B981).copy(alpha = if (currentEntry.trellisCompleted) 0.55f else 0.28f),
                                                shape = trellisIconShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (currentEntry.trellisCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.GridOn,
                                            contentDescription = if (currentEntry.trellisCompleted) "Trellis Completed" else "Trellis Pending",
                                            tint = trellisEmeraldColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Trellis Completed",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = detailValueColor
                                        )
                                        Text(
                                            text = if (currentEntry.trellisCompleted) {
                                                "Trellis completed on site"
                                            } else {
                                                "Mark when trellis is installed on site"
                                            },
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (currentEntry.trellisCompleted) trellisEmeraldColor else detailLabelColor
                                        )
                                    }
                                    GlassRefractToggle(
                                        checked = currentEntry.trellisCompleted,
                                        onCheckedChange = { newValue ->
                                            viewModel.setTrellisCompleted(currentEntry, newValue)
                                            currentEntry = currentEntry.copy(
                                                trellisCompleted = newValue,
                                                trellisCompletedDate = "",
                                                timestamp = System.currentTimeMillis()
                                            )
                                            trellisHaptics.play(
                                                if (newValue) com.example.ui.haptics.Haptic.Success else com.example.ui.haptics.Haptic.ToggleOff,
                                                com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS
                                            )
                                        },
                                        description = "Toggle Trellis Completed",
                                        activeColor = Color(0xFF10B981),
                                        backdrop = detailAmbientBackdrop,
                                        modifier = Modifier.testTag("trellis_completed_toggle")
                                    )
                                }
                            }
                        }
                    }

                    // 4. Vertical Payment Installment Timeline Card
                    item(key = "garden_payment_timeline_card", contentType = "garden_payment_timeline_card") {
                        val timelineItems = remember(installments, todayStr) {
                            installments.map { inst ->
                                DossierTimelineInstallment(
                                    amount = inst.amount,
                                    date = inst.date.ifBlank { todayStr },
                                    modeLabel = inst.paymentMode,
                                    typeLabel = if (inst.note.isNotBlank()) inst.note else "Payment Addition"
                                )
                            }
                        }
                        Box(modifier = Modifier.squishyOverscrollItem(dossierOverscrollState, index = 4, role = SquishyOverscrollRole.CARD)) {
                        DossierPaymentTimelineCard(
                            installments = timelineItems,
                            totalPaid = totalPaidSoFar,
                            remainingBalance = remainingBalance,
                            isCancelled = isEntryCancelled,
                            accentColor = paletteAccent,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop,
                            onAddPaymentClick = { showQuickPayDialog = true },
                            onDeleteInstallment = { idx -> installmentToDeleteIndex = idx }
                        )
                        }
                    }

                    // 5. Collapsible Messaging Hub (Collapsed by default)
                    item(key = "garden_messaging_hub_card", contentType = "garden_messaging_hub_card") {
                        val generatedRecordMsg = remember(currentEntry, selectedTemplate) {
                            generateGardenMessageForEntry(currentEntry, selectedTemplate)
                        }
                        Box(modifier = Modifier.squishyOverscrollItem(dossierOverscrollState, index = 5, role = SquishyOverscrollRole.CARD)) {
                        CollapsibleMessagingHub(
                            selectedTemplate = selectedTemplate,
                            onSelectTemplate = { selectedTemplate = it },
                            generatedMessage = generatedRecordMsg,
                            accentColor = paletteAccent,
                            isDark = isDark,
                            isDarkOrAmoled = isDarkOrAmoled,
                            backdrop = detailAmbientBackdrop
                        )
                        }
                    }
                }
                }
                }

                // iOS 27 lineless floating compact top bar keeping wallpaper & Liquid Glass
                IosCompactFloatingTopBar(
                    title = "Serial No. ${currentEntry.serialNumber.ifBlank { "01" }}",
                    isCollapsed = isLargeTitleCollapsed,
                    onBack = onDismiss,
                    hazeState = if (isMaterialLookDialog) null else detailHazeState,
                    backdrop = detailPopupKyantBackdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    backButtonTestTag = "close_detail_dialog",
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Floating Bottom Glass Action Dock above navigationBarsPadding()
                DossierFloatingBottomDock(
                    hasDue = remainingBalance > 0.01,
                    isCancelled = isEntryCancelled,
                    accentColor = paletteAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    hazeState = if (isMaterialLookDialog) null else detailHazeState,
                    backdrop = detailPopupKyantBackdrop,
                    onPrimaryClick = {
                        if (remainingBalance > 0.01 && !isEntryCancelled) {
                            showQuickPayDialog = true
                        } else {
                            openReceiptPreview()
                        }
                    },
                    onEditClick = {
                        onEdit(currentEntry)
                    },
                    onReceiptPdfClick = openReceiptPreview,
                    onSmsClick = { showSmsConfirm = true },
                    onTrackingClick = { showTrackingWaConfirm = true },
                    onCopySummaryClick = copyGardenSummaryAction,
                    onToggleCancelClick = {
                        if (isEntryCancelled) showRestoreConfirm = true else showCancelDatePicker = true
                    },
                    onDeleteClick = { showDeleteConfirm = true },
                    isReceived = isEntryReceived,
                    receivedMenuLabel = if (isEntryReceived) "Unmark Received" else "Mark as Received",
                    onToggleReceivedClick = toggleGardenReceivedAction,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                }
            }
        }

    // Delete Record Confirmation Dialog
    if (showDeleteConfirm) {
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = currentEntry.farmerName,
            identifier = currentEntry.serialNumber,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteEntry(currentEntry)
                onDismiss()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    // Delete Installment Confirmation Dialog
    installmentToDeleteIndex?.let { idx ->
        MorphAlertDialog(
            onDismissRequest = { installmentToDeleteIndex = null },
            title = { Text("Delete Installment") },
            text = { Text("Are you sure you want to delete Installment #${idx + 1}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updatedList = installments.toMutableList().apply { removeAt(idx) }
                        val newPaidSum = updatedList.sumOf { it.amount }
                        val newStatus = when {
                            newPaidSum >= totalRecordValue - 0.01 -> "Fully Paid"
                            newPaidSum > 0 -> "Advance Paid"
                            else -> "Pending"
                        }
                        val jsonStr = serializeGardenInstallments(updatedList)
                        val updatedEntry = currentEntry.copy(
                            amountPaid = newPaidSum,
                            remainingBalance = (totalRecordValue - newPaidSum).coerceAtLeast(0.0),
                            paymentStatus = newStatus,
                            installmentHistoryJson = jsonStr
                        )
                        currentEntry = updatedEntry
                        viewModel.updateEntrySync(updatedEntry)
                        installments = updatedList
                        installmentToDeleteIndex = null
                        Toast.makeText(context, "Installment removed", Toast.LENGTH_SHORT).show()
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

    // Restore Cancelled Booking Confirmation Dialog
    if (showRestoreConfirm) {
        MorphAlertDialog(
            onDismissRequest = { if (!isCancelling) showRestoreConfirm = false },
            title = { Text("Restore Booking?", fontWeight = FontWeight.Bold) },
            text = { Text("Restore Garden Planning Booking #${currentEntry.serialNumber.ifBlank { "01" }} back to active status?") },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirm = false
                        val restoredStatus = when {
                            totalPaidSoFar >= totalRecordValue - 0.01 && totalRecordValue > 0.0 -> "Fully Paid"
                            totalPaidSoFar > 0.0 -> "Advance Paid"
                            else -> "Pending"
                        }
                        val updatedEntry = currentEntry.copy(
                            paymentStatus = restoredStatus,
                            notes = stripCancelledTag(currentEntry.notes),
                            timestamp = System.currentTimeMillis()
                        )
                        currentEntry = updatedEntry
                        viewModel.updateEntrySync(updatedEntry)
                        Toast.makeText(context, "Booking restored", Toast.LENGTH_SHORT).show()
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
            farmerName = currentEntry.farmerName,
            remainingBalance = remainingBalance,
            defaultDate = todayStr,
            accentColor = paletteAccent,
            isDarkOrAmoled = isDarkOrAmoled,
            isSaving = isSavingInstallment,
            onDismiss = { showQuickPayDialog = false },
            onSavePayment = { amtVal, dateVal, modeVal ->
                isSavingInstallment = true
                val newInst = GardenInstallment(
                    amount = amtVal,
                    date = dateVal.ifBlank { todayStr },
                    paymentMode = modeVal.ifBlank { "Cash" },
                    note = if (installments.isEmpty()) "Initial Advance Payment" else "Payment Addition"
                )
                val updatedList = installments + newInst
                val newPaidSum = updatedList.sumOf { it.amount }
                val newStatus = when {
                    newPaidSum >= totalRecordValue - 0.01 -> "Fully Paid"
                    newPaidSum > 0 -> "Advance Paid"
                    else -> "Pending"
                }
                val jsonStr = serializeGardenInstallments(updatedList)
                val updatedEntry = currentEntry.copy(
                    amountPaid = newPaidSum,
                    remainingBalance = (totalRecordValue - newPaidSum).coerceAtLeast(0.0),
                    paymentStatus = newStatus,
                    installmentHistoryJson = jsonStr,
                    timestamp = System.currentTimeMillis()
                )
                currentEntry = updatedEntry
                viewModel.updateEntrySync(updatedEntry)
                installments = updatedList
                isSavingInstallment = false
                showQuickPayDialog = false
                Toast.makeText(context, "Payment recorded successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Quick WhatsApp Action Sheet (Confirmation, Tracking, polite Asalamualaikum Reminder)
    if (showWhatsAppQuickSheet) {
        DossierWhatsAppQuickSheet(
            farmerName = currentEntry.farmerName,
            contactNumber = currentEntry.contactNumber,
            serialNumber = currentEntry.serialNumber,
            businessName = businessInfo.businessName,
            remainingBalance = remainingBalance,
            isDarkOrAmoled = isDarkOrAmoled,
            context = context,
            onDismiss = { showWhatsAppQuickSheet = false },
            onBookingConfirmation = { showWhatsAppConfirm = true },
            onTrackingUpdate = { showTrackingWaConfirm = true }
        )
    }

    // Confirmation dialog for WhatsApp message
    if (showWhatsAppConfirm) {
        val cleanPhone = currentEntry.contactNumber.replace("[^0-9]".toRegex(), "")
        val msg = generateGardenMessageForEntry(currentEntry, selectedTemplate)
        MorphAlertDialog(
            onDismissRequest = { showWhatsAppConfirm = false },
            title = { Text("Confirm WhatsApp Delivery") },
            text = { Text("Send record details to ${currentEntry.farmerName} ($cleanPhone) via WhatsApp?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWhatsAppConfirm = false
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(msg)}")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Send WhatsApp", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWhatsAppConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirmation dialog for SMS message
    if (showSmsConfirm) {
        val msg = generateGardenMessageForEntry(currentEntry, selectedTemplate)
        MorphAlertDialog(
            onDismissRequest = { showSmsConfirm = false },
            title = { Text("Confirm SMS Delivery") },
            text = { Text("Send record details to ${currentEntry.farmerName} (${currentEntry.contactNumber}) via SMS?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSmsConfirm = false
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("smsto:${currentEntry.contactNumber}")
                            putExtra("sms_body", msg)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Messaging app not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Send SMS", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSmsConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Date Picker FIRST: Mark Garden Planning Booking as Received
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

    // Mark Garden Planning Booking as Received Confirmation Dialog
    if (showReceivedConfirm) {
        val displayReceivedDate = AppFormatter.formatDisplayDateString(pendingReceivedDate.ifBlank { todayStr })
        MorphAlertDialog(
            onDismissRequest = { showReceivedConfirm = false },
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
                        val cleaned = stripReceivedTag(currentEntry.notes)
                        val updatedNotes = if (cleaned.isNotEmpty()) "$cleaned\n[Received Date: $dateToSave]" else "[Received Date: $dateToSave]"
                        val updatedEntry = currentEntry.copy(
                            paymentStatus = "Received",
                            notes = updatedNotes,
                            timestamp = System.currentTimeMillis()
                        )
                        currentEntry = updatedEntry
                        viewModel.updateEntrySync(updatedEntry)
                        trellisHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                        Toast.makeText(context, "Marked as Received", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color(0xFF16A34A) else Color(0xFF22C55E)
                    )
                ) {
                    Text("Confirm", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReceivedConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Date Picker FIRST: Cancel Garden Planning Booking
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
                Text("Are you sure you want to cancel this booking on $displayCancelDate? This will mark the booking as cancelled.") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirm = false
                        val dateToSave = pendingCancelDate.ifBlank { todayStr }
                        coroutineScope.launch {
                            isCancelling = true
                            try {
                                val cleaned = stripCancelledTag(currentEntry.notes)
                                val updatedNotes = if (cleaned.isNotEmpty()) "$cleaned\n[Cancelled Date: $dateToSave]" else "[Cancelled Date: $dateToSave]"
                                val updatedEntry = currentEntry.copy(
                                    paymentStatus = "Cancelled",
                                    notes = updatedNotes,
                                    timestamp = System.currentTimeMillis()
                                )
                                currentEntry = updatedEntry
                                viewModel.updateEntrySync(updatedEntry)
                                Toast.makeText(context, "Booking marked as cancelled", Toast.LENGTH_SHORT).show()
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

    // Confirmation dialog for Tracking Details WhatsApp message
    if (showTrackingWaConfirm) {
        val cleanPhone = currentEntry.contactNumber.replace("[^0-9]".toRegex(), "")
        val trackingMsg = com.example.data.MessageTemplateRepository.renderTemplate(
            templateId = "garden_tracking_note",
            data = mapOf(
                "farmerName" to currentEntry.farmerName,
                "serialNumber" to currentEntry.serialNumber,
                "paymentStatus" to currentEntry.paymentStatus,
                "expectedDelivery" to currentEntry.expectedDelivery.ifBlank { "TBD" }
            )
        )
        MorphAlertDialog(
            onDismissRequest = { showTrackingWaConfirm = false },
            title = { Text("Confirm Tracking Delivery") },
            text = { Text("Send tracking details to ${currentEntry.farmerName} ($cleanPhone) via WhatsApp?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTrackingWaConfirm = false
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(trackingMsg)}")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Send Tracking", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTrackingWaConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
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
                        .layerBackdrop(receiptGlassBackdrop)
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
                                        ReceiptGenerator.printReceiptBitmap(context, bmp, currentEntry.serialNumber)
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
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Button(
                                    onClick = {
                                        val caption = "Asalamualaikum${if (currentEntry.farmerName.isNotBlank()) " ${currentEntry.farmerName}" else ""}, here is your official digital receipt from ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} (Serial #${currentEntry.serialNumber})."
                                        val uri = com.example.util.ReceiptGenerator.saveReceiptImageAndGetUri(context, bmp, currentEntry.serialNumber)
                                        if (uri != null) {
                                            val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, currentEntry.contactNumber)
                                            if (isSaved == true) {
                                                com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                                    context = context,
                                                    rawPhone = currentEntry.contactNumber,
                                                    mediaUri = uri,
                                                    messageText = caption
                                                )
                                            } else {
                                                pendingUnsavedReceipt = uri to caption
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Unable to generate the digital receipt. Please try again.",
                                                Toast.LENGTH_SHORT
                                            ).show()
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
                                        overflow = TextOverflow.Ellipsis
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
                text = { Text("Are you sure you want to share the digital receipt image to ${currentEntry.farmerName} (${currentEntry.contactNumber.ifBlank { "N/A" }}) on WhatsApp?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showShareReceiptConfirm = false
                            val caption = "Asalamualaikum${if (currentEntry.farmerName.isNotBlank()) " ${currentEntry.farmerName}" else ""}, here is your official digital receipt from ${businessInfo.businessName.ifBlank { "BaagBaan Boi" }} (Serial #${currentEntry.serialNumber})."
                            val bitmapToSend = receiptPreviewBitmap ?: run {
                                val rData = ReceiptData(
                                    serialNumber = currentEntry.serialNumber,
                                    bookingDate = currentEntry.bookingDate.ifBlank { todayStr },
                                    farmerName = currentEntry.farmerName,
                                    contactNumber = currentEntry.contactNumber,
                                    address = currentEntry.farmerAddress,
                                    orchardLocation = currentEntry.farmerAddress,
                                    serviceCategory = "Garden Planning",
                                    plantVariety = currentEntry.plantVariety.ifBlank { "Apple Plants" },
                                    quantity = "$totalPlants",
                                    totalAmount = totalRecordValue,
                                    amountPaid = totalPaidSoFar,
                                    remainingBalance = remainingBalance,
                                    paymentStatus = currentEntry.paymentStatus,
                                    expectedDelivery = currentEntry.expectedDelivery.ifBlank { "Not set" },
                                    plantOrigin = currentEntry.plantOrigin.ifBlank { "Local Plants" },
                                    feathers = currentEntry.feathers,
                                    saplingAge = currentEntry.saplingAge.trim(),
                                    rootstock = currentEntry.rootStock,
                                    recordType = "gardenplanning",
                                    recordId = currentEntry.id,
                                    totalKanalArea = currentEntry.totalKanalArea,
                                    costPerPlant = currentEntry.costPerPlant,
                                    varietyLinesJson = currentEntry.varietyLinesJson,
                                    isReceived = isEntryReceived,
                                    receivedDate = if (isEntryReceived) storedReceivedDate else "",
                                    isCancelled = isEntryCancelled
                                )
                                val bmp = ReceiptGenerator.generateReceiptBitmap(rData, context)
                                receiptPreviewBitmap = bmp
                                bmp
                            }

                            val uri = bitmapToSend?.let {
                                com.example.util.ReceiptGenerator.saveReceiptImageAndGetUri(context, it, currentEntry.serialNumber)
                            }

                            if (uri != null) {
                                val isSaved = com.example.util.WhatsAppHelper.isPhoneSavedInContacts(context, currentEntry.contactNumber)
                                if (isSaved == true) {
                                    com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                        context = context,
                                        rawPhone = currentEntry.contactNumber,
                                        mediaUri = uri,
                                        messageText = caption
                                    )
                                } else {
                                    pendingUnsavedReceipt = uri to caption
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "Unable to generate the digital receipt. Please try again.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text("Share", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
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
                farmerName = currentEntry.farmerName,
                phoneNumber = currentEntry.contactNumber,
                isPdf = false,
                onOpenChatPasteReceipt = {
                    pendingUnsavedReceipt = null
                    com.example.util.WhatsAppHelper.openUnsavedWhatsAppChatWithReceiptReady(
                        context = context,
                        rawPhone = currentEntry.contactNumber,
                        mediaUri = uri,
                        messageText = caption,
                        fileName = "BaagBaan_Receipt_${currentEntry.serialNumber.ifBlank { "Garden" }}_${System.currentTimeMillis()}.png"
                    )
                },
                onTryDirectSend = {
                    pendingUnsavedReceipt = null
                    com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                        context = context,
                        rawPhone = currentEntry.contactNumber,
                        mediaUri = uri,
                        messageText = caption
                    )
                },
                onSaveContactFirst = {
                    com.example.util.WhatsAppHelper.openAddContactIntent(
                        context = context,
                        farmerName = currentEntry.farmerName,
                        rawPhone = currentEntry.contactNumber
                    )
                },
                onDismiss = { pendingUnsavedReceipt = null }
            )
        }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    icon: ImageVector,
    isDark: Boolean = isAppInDarkMode(),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF1E2430) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF333A48) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 0.5.sp)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            content()
        }
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val isDateField = label.contains("Date", ignoreCase = true) || label.contains("Delivery", ignoreCase = true)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = value,
                fontSize = if (isDateField) 11.sp else (if (highlight) 14.sp else 12.sp),
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            action?.invoke()
        }
    }
}

private fun generateGardenMessageForEntry(entry: GardenPlanningEntry, template: String): String {
    val totalPlants = (entry.totalKanalArea * entry.plantsPerKanal).toInt()
    val farmer = entry.farmerName.ifBlank { "Valued Farmer" }

    return when (template) {
        "Booking Confirmation" -> {
            "Dear $farmer,\nThank you for booking Garden Planning with The Streets of Kashmir.\n\n" +
                    "📋 Booking Serial: #${entry.serialNumber}\n" +
                    "📅 Date: ${AppFormatter.formatDisplayDateString(entry.bookingDate)}\n" +
                    "📐 Garden Area: ${entry.totalKanalArea} Kanals ($totalPlants Plants)\n" +
                    "💰 Total Cost: ${AppFormatter.formatMoney(entry.totalCost)}\n" +
                    "💳 Status: ${entry.paymentStatus}\n" +
                    "🚚 Expected Delivery: ${AppFormatter.formatDisplayDateString(entry.expectedDelivery)}\n\n" +
                    "For queries, contact us at +91 9876543210."
        }
        "Payment Received Receipt" -> {
            "OFFICIAL PAYMENT RECEIPT\n\n" +
                    "Received from: $farmer\n" +
                    "Serial No: #${entry.serialNumber}\n" +
                    "Service: Garden Planning (${entry.totalKanalArea} Kanals)\n" +
                    "Total Cost: ${AppFormatter.formatMoney(entry.totalCost)}\n" +
                    "Amount Paid: ${AppFormatter.formatMoney(entry.amountPaid)}\n" +
                    "Remaining Balance: ${AppFormatter.formatMoney(entry.remainingBalance)}\n" +
                    "Status: ${entry.paymentStatus}\n\n" +
                    "Bank Account: 0018010100007537 (IFSC: JAKA0SHOPAN)\n" +
                    "UPI ID: streetsofkashmir@upi\n" +
                    "The Streets of Kashmir"
        }
        "Delivery Schedule Reminder" -> {
            "Dear $farmer,\nYour Garden Planning delivery (#${entry.serialNumber}) is scheduled for ${AppFormatter.formatDisplayDateString(entry.expectedDelivery)}.\n" +
                    "Total Plants: $totalPlants (${entry.totalKanalArea} Kanals)\n" +
                    "Remaining Balance: ${AppFormatter.formatMoney(entry.remainingBalance)}\n\n" +
                    "Please ensure site readiness. - The Streets of Kashmir"
        }
        "Balance Due Notice" -> {
            "PAYMENT REMINDER\n\n" +
                    "Dear $farmer,\nRegarding your Garden Planning booking (#${entry.serialNumber}):\n" +
                    "Total Cost: ${AppFormatter.formatMoney(entry.totalCost)}\n" +
                    "Amount Paid: ${AppFormatter.formatMoney(entry.amountPaid)}\n" +
                    "Outstanding Balance: ${AppFormatter.formatMoney(entry.remainingBalance)}\n\n" +
                    "Pay via UPI: streetsofkashmir@upi or Bank Account: 0018010100007537 (IFSC: JAKA0SHOPAN).\n" +
                    "The Streets of Kashmir"
        }
        else -> "Dear $farmer, your Garden Planning booking details: Serial #${entry.serialNumber}, Total: ${AppFormatter.formatMoney(entry.totalCost)}, Paid: ${AppFormatter.formatMoney(entry.amountPaid)}."
    }
}

fun calculateGardenRecordPlants(entry: GardenPlanningEntry): Int {
    val kanal = entry.totalKanalArea
    val rate = entry.plantsPerKanal
    if (kanal <= 0.0 || kanal.isNaN() || kanal.isInfinite() || rate <= 0) return 0
    return (kanal * rate).roundToInt()
}

fun calculateGardenRecordKanal(entry: GardenPlanningEntry): Double {
    val kanal = entry.totalKanalArea
    val rate = entry.plantsPerKanal
    if (kanal <= 0.0 || kanal.isNaN() || kanal.isInfinite() || rate <= 0) return 0.0
    return kanal
}

fun calculateGardenTotalPlants(entries: List<GardenPlanningEntry>): Int {
    return entries.sumOf { calculateGardenRecordPlants(it) }
}

fun calculateGardenTotalKanal(entries: List<GardenPlanningEntry>): Double {
    return entries.sumOf { calculateGardenRecordKanal(it) }
}

fun formatGardenTotalKanal(totalKanal: Double): String {
    return "${AppFormatter.formatNumber(totalKanal, minFractionDigits = 2, maxFractionDigits = 2)} Kanal"
}

@Composable
private fun GardenRecordSummaryCards(
    totalPayment: Double,
    receivedPayment: Double,
    pendingPayment: Double,
    totalQuantity: Int,
    totalKanal: Double = 0.0,
    isDark: Boolean,
    paletteAccent: Color = MaterialTheme.colorScheme.primary,
    backdrop: Backdrop? = null,
    hazeState: HazeState? = null
) {
    val groupingPref = com.example.ui.theme.DisplayPreferences.numberGrouping
    val kanalSubtitle = remember(totalKanal, groupingPref) { formatGardenTotalKanal(totalKanal) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Card 1: Total Payment
            GardenSummaryCardItem(
                title = "Total Payment",
                value = AppFormatter.formatMoneyWhole(totalPayment),
                icon = Icons.Default.AccountBalanceWallet,
                accentColor = paletteAccent,
                isDark = isDark,
                backdrop = backdrop,
                hazeState = hazeState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // Card 2: Received Payment
            GardenSummaryCardItem(
                title = "Received Payment",
                value = AppFormatter.formatMoneyWhole(receivedPayment),
                icon = Icons.Default.CheckCircle,
                accentColor = paletteAccent,
                isDark = isDark,
                backdrop = backdrop,
                hazeState = hazeState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Card 3: Pending Payment
            GardenSummaryCardItem(
                title = "Pending Payment",
                value = AppFormatter.formatMoneyWhole(pendingPayment),
                icon = Icons.Default.HourglassTop,
                accentColor = if (isDark) Color(0xFFE57373) else Color(0xFFC62828),
                isDark = isDark,
                backdrop = backdrop,
                hazeState = hazeState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // Card 4: Total Quantity
            GardenSummaryCardItem(
                title = "Total Quantity",
                value = "${AppFormatter.formatNumber(totalQuantity)} Plants",
                subtitle = kanalSubtitle,
                icon = Icons.Default.Inventory2,
                accentColor = if (isDark) Color(0xFF64B5F6) else Color(0xFF0288D1),
                isDark = isDark,
                backdrop = backdrop,
                hazeState = hazeState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun GardenSummaryCardItem(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backdrop: Backdrop? = null,
    hazeState: HazeState? = null
) {
    val cardShape = appMediumShape()
    Box(
        modifier = modifier
            .heightIn(min = 82.dp)
            .then(
                if (backdrop != null && isGlassSupported()) {
                    Modifier.recordsLiquidGlass(
                        backdrop = backdrop,
                        shape = cardShape
                    )
                } else {
                    Modifier.glassCardBackground(
                        isDark = isDark,
                        accentColor = accentColor,
                        shape = cardShape,
                        hazeState = hazeState
                    )
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            val hasSubtitle = !subtitle.isNullOrBlank()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    lineHeight = if (hasSubtitle) 12.sp else 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    fontSize = if (hasSubtitle) 12.sp else 13.sp,
                    lineHeight = if (hasSubtitle) 14.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasSubtitle && subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GardenPlanningVarietyLineCard(
    index: Int,
    line: VarietyLine,
    totalLinesCount: Int,
    isDark: Boolean,
    textFieldShape: RoundedCornerShape,
    onUpdate: (VarietyLine) -> Unit,
    onRemove: () -> Unit,
    backdrop: Backdrop? = null
) {
    var lastEdited by remember { mutableStateOf(LastEditedField.NONE) }
    val isAmoled = isAppInAmoledMode()
    val cardShape = remember { RoundedCornerShape(14.dp) }
    val cardBg = accordionInputBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val cardBorder = accordionInnerBorderColor(isDark = isDark, isAmoled = isAmoled)
    val paletteAccent = MaterialTheme.colorScheme.primary
    val effectiveLinePlants = if (line.totalPlants > 0) line.totalPlants else line.quantity
    val saplingAgeOptions = remember {
        listOf("1 Year", "2 Years", "3 Years", "4 Years", "Grafted / Budded")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg, cardShape)
            .border(1.dp, cardBorder, cardShape)
    ) {
        VarietyLineHeaderBar(
            index = index,
            subtotal = effectiveLinePlants * line.unitPrice,
            accentColor = paletteAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            showRemove = totalLinesCount > 1,
            onRemove = onRemove
        )
        InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)

        // 1. Variety Name *
        InsetTextInputRow(
            label = "Variety Name *",
            value = line.variety,
            onValueChange = { newVar ->
                onUpdate(line.copy(variety = capitalizeWordsNaturally(newVar)))
            },
            placeholder = "e.g. Gala, Red Delicious, Fuji",
            icon = Icons.Outlined.LocalFlorist,
            accentColor = NewEntryFieldAccordionColors.Variety,
            isDark = isDark,
            isAmoled = isAmoled,
            keyboardOptions = AppDefaultWordKeyboardOptions,
            inputTestTag = "garden_variety_line_name_${index}"
        )

        // 2. Rootstock
        InsetRowDivider(isDark = isDark, isAmoled = isAmoled)
        InsetTextInputRow(
            label = "Rootstock",
            value = line.rootstock,
            onValueChange = { newRs ->
                onUpdate(line.copy(rootstock = capitalizeWordsNaturally(newRs)))
            },
            placeholder = "e.g. M9, MM106",
            icon = Icons.Default.Spa,
            accentColor = NewEntryFieldAccordionColors.Rootstock,
            isDark = isDark,
            isAmoled = isAmoled,
            keyboardOptions = AppDefaultWordKeyboardOptions,
            inputTestTag = "garden_variety_line_rootstock_${index}"
        )

        // 3. Sapling Age
        InsetRowDivider(isDark = isDark, isAmoled = isAmoled)
        VarietySaplingAgeSelectorRow(
            value = line.saplingAge,
            presets = saplingAgeOptions,
            isDark = isDark,
            isAmoled = isAmoled,
            testTag = "garden_variety_line_sapling_age_${index}",
            onValueSelected = { selectedAge ->
                onUpdate(line.copy(saplingAge = selectedAge))
            }
        )

        // 4. Feathers
        InsetRowDivider(isDark = isDark, isAmoled = isAmoled)
        InsetTextInputRow(
            label = "Feathers",
            value = line.feathers,
            onValueChange = { newF ->
                onUpdate(line.copy(feathers = newF))
            },
            placeholder = "e.g. 3, 3F, 5A, 2-3",
            icon = Icons.Default.Nature,
            accentColor = NewEntryFieldAccordionColors.Feathers,
            isDark = isDark,
            isAmoled = isAmoled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Characters
            ),
            inputTestTag = "garden_variety_line_feathers_${index}"
        )

        // 5A. Compact 2-Column Row: Kanal Area & Plants / Kanal (Bidirectional Auto-Sync)
        InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactInsetNumericCell(
                label = "KANAL AREA *",
                value = line.kanalAreaStr,
                onValueChange = { newArea ->
                    lastEdited = LastEditedField.AREA
                    val area = newArea.toDoubleOrNull()
                    val density = line.plantsPerKanalStr.toDoubleOrNull()
                    val newTotalPlantsStr = if (newArea.isBlank()) {
                        ""
                    } else if (density == null || density <= 0) {
                        "—"
                    } else if (area != null) {
                        val calcPlants = Math.round(area * density).toInt()
                        if (calcPlants > 0) calcPlants.toString() else "0"
                    } else {
                        "—"
                    }
                    val calcPlantsInt = newTotalPlantsStr.toIntOrNull() ?: 0
                    onUpdate(
                        line.copy(
                            kanalArea = area ?: 0.0,
                            kanalAreaStr = newArea,
                            totalPlants = calcPlantsInt,
                            totalPlantsStr = newTotalPlantsStr,
                            quantity = calcPlantsInt
                        )
                    )
                },
                placeholder = "e.g. 1.2",
                accentColor = NewEntryFieldAccordionColors.Area,
                isDark = isDark,
                isAmoled = isAmoled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                inputTestTag = "garden_variety_line_kanal_area_${index}",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
            )
            CompactInsetNumericCell(
                label = "PLANTS / KANAL *",
                value = line.plantsPerKanalStr,
                onValueChange = { newDensityStr ->
                    val density = newDensityStr.toDoubleOrNull()
                    if (lastEdited == LastEditedField.TOTAL_PLANTS) {
                        val plants = line.totalPlantsStr.toDoubleOrNull()
                        val newAreaStr = if (line.totalPlantsStr.isBlank()) {
                            ""
                        } else if (density == null || density <= 0) {
                            "—"
                        } else if (plants != null) {
                            val calcArea = plants / density
                            if (calcArea % 1.0 == 0.0) {
                                calcArea.toInt().toString()
                            } else {
                                String.format(java.util.Locale.US, "%.2f", calcArea)
                            }
                        } else {
                            "—"
                        }
                        val calcAreaDouble = newAreaStr.toDoubleOrNull() ?: 0.0
                        val totalP = line.totalPlantsStr.toIntOrNull() ?: line.totalPlants
                        onUpdate(
                            line.copy(
                                plantsPerKanal = density?.toInt() ?: 0,
                                plantsPerKanalStr = newDensityStr,
                                kanalArea = calcAreaDouble,
                                kanalAreaStr = newAreaStr,
                                totalPlants = totalP,
                                quantity = totalP
                            )
                        )
                    } else {
                        val area = line.kanalAreaStr.toDoubleOrNull()
                        val newTotalPlantsStr = if (line.kanalAreaStr.isBlank()) {
                            ""
                        } else if (density == null || density <= 0) {
                            "—"
                        } else if (area != null) {
                            val calcPlants = Math.round(area * density).toInt()
                            if (calcPlants > 0) calcPlants.toString() else "0"
                        } else {
                            "—"
                        }
                        val calcPlantsInt = newTotalPlantsStr.toIntOrNull() ?: 0
                        val currentAreaVal = line.kanalAreaStr.toDoubleOrNull() ?: line.kanalArea
                        onUpdate(
                            line.copy(
                                plantsPerKanal = density?.toInt() ?: 0,
                                plantsPerKanalStr = newDensityStr,
                                totalPlants = calcPlantsInt,
                                totalPlantsStr = newTotalPlantsStr,
                                quantity = calcPlantsInt,
                                kanalArea = currentAreaVal
                            )
                        )
                    }
                },
                placeholder = "e.g. 100",
                accentColor = NewEntryFieldAccordionColors.Density,
                isDark = isDark,
                isAmoled = isAmoled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                inputTestTag = "garden_variety_line_plants_per_kanal_${index}",
                modifier = Modifier.weight(1f)
            )
        }

        // 5B. Compact 2-Column Row: Total Plants & Cost / Plant
        InsetRowDivider(isDark = isDark, isAmoled = isAmoled, startInset = 14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactInsetNumericCell(
                label = "TOTAL PLANTS *",
                value = line.totalPlantsStr,
                onValueChange = { newPlantsStr ->
                    lastEdited = LastEditedField.TOTAL_PLANTS
                    val plants = newPlantsStr.toDoubleOrNull()
                    val density = line.plantsPerKanalStr.toDoubleOrNull()
                    val newAreaStr = if (newPlantsStr.isBlank()) {
                        ""
                    } else if (density == null || density <= 0) {
                        "—"
                    } else if (plants != null) {
                        val calcArea = plants / density
                        if (calcArea % 1.0 == 0.0) {
                            calcArea.toInt().toString()
                        } else {
                            String.format(java.util.Locale.US, "%.2f", calcArea)
                        }
                    } else {
                        "—"
                    }
                    val calcPlantsInt = newPlantsStr.toIntOrNull() ?: 0
                    val calcAreaDouble = newAreaStr.toDoubleOrNull() ?: 0.0
                    onUpdate(
                        line.copy(
                            totalPlants = calcPlantsInt,
                            totalPlantsStr = newPlantsStr,
                            quantity = calcPlantsInt,
                            kanalArea = calcAreaDouble,
                            kanalAreaStr = newAreaStr
                        )
                    )
                },
                placeholder = "e.g. 120",
                accentColor = NewEntryFieldAccordionColors.Quantity,
                isDark = isDark,
                isAmoled = isAmoled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                inputTestTag = "garden_variety_line_total_plants_${index}",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
            )
            CompactInsetNumericCell(
                label = "COST / PLANT *",
                value = line.unitPriceStr,
                onValueChange = { newPStr ->
                    val p = newPStr.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
                    onUpdate(line.copy(unitPrice = p, unitPriceStr = newPStr))
                },
                placeholder = "e.g. 150",
                unitPrefix = "₹",
                accentColor = NewEntryFieldAccordionColors.Rate,
                isDark = isDark,
                isAmoled = isAmoled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                inputTestTag = "garden_variety_line_price_${index}",
                modifier = Modifier.weight(1f)
            )
        }
    }
}
