package com.example.ui.components

import dev.chrisbanes.haze.HazeState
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
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.ui.components.backdrop.backdrops.layerBackdrop as navGlassLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberNavGlassBackdrop
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.ui.components.BrandedPullToRefreshBox

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.getAppDimBackgroundColor
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewHeadline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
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
import androidx.compose.material.icons.filled.Print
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextField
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
import com.example.ui.theme.HapticArea
import com.example.util.countedQuantity
import com.example.util.matchesRootstockFilter
import com.example.util.varietyQuantityRowsForGarden
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onGloballyPositioned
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
import androidx.compose.material.icons.filled.Chat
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
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

// Data model for installment payment records
data class GardenInstallment(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val paymentMode: String = "Cash",
    val date: String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()),
    val note: String = ""
)

fun parseGardenInstallments(jsonStr: String, currentPaid: Double = 0.0, bookingDate: String = ""): List<GardenInstallment> {
    if (jsonStr.isBlank()) {
        if (currentPaid > 0) {
            return listOf(
                GardenInstallment(
                    id = "init_1",
                    amount = currentPaid,
                    date = bookingDate.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) },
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
                    date = bookingDate.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) },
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

    CompositionLocalProvider(LocalAppGlassHazeState provides effectiveHazeState) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = if (showHeader && backdrop == null) MaterialTheme.colorScheme.background else Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = effectiveHazeState)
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
                            if (gardenReducedMotion || !DisplayPreferences.animationsEnabled) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else if (targetState > initialState) {
                                (slideInHorizontally(IosMotion.navSlideSpec()) { it / 6 } +
                                    fadeIn(IosMotion.navFadeSpec()) +
                                    scaleIn(animationSpec = IosMotion.navFadeSpec(), initialScale = 0.96f)) togetherWith
                                    (slideOutHorizontally(IosMotion.navSlideSpec()) { -it / 6 } +
                                        fadeOut(IosMotion.navFadeSpec()) +
                                        scaleOut(animationSpec = IosMotion.navFadeSpec(), targetScale = 0.96f))
                            } else {
                                (slideInHorizontally(IosMotion.navSlideSpec()) { -it / 6 } +
                                    fadeIn(IosMotion.navFadeSpec()) +
                                    scaleIn(animationSpec = IosMotion.navFadeSpec(), initialScale = 0.96f)) togetherWith
                                    (slideOutHorizontally(IosMotion.navSlideSpec()) { it / 6 } +
                                        fadeOut(IosMotion.navFadeSpec()) +
                                        scaleOut(animationSpec = IosMotion.navFadeSpec(), targetScale = 0.96f))
                            }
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

            if (!displayName.isNullOrBlank()) {
                viewModel.farmerName.value = displayName!!
            }
            if (!phoneNum.isNullOrBlank()) {
                val cleanDigits = phoneNum!!.replace("[^0-9]".toRegex(), "")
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
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gardenDockHaptics = com.example.ui.haptics.rememberHaptics()
    val handleStickyGardenSave: () -> Unit = {
        val cleanDigits = contactNumber.replace("[^0-9]".toRegex(), "")
        when {
            farmerName.isBlank() -> {
                Toast.makeText(context, "Please enter Farmer Name", Toast.LENGTH_SHORT).show()
                scrollToSectionKey("section_farmer_details")
            }
            cleanDigits.length < 10 -> {
                Toast.makeText(context, "Please enter a valid Contact Number", Toast.LENGTH_SHORT).show()
                scrollToSectionKey("section_farmer_details")
            }
            !specsComplete -> {
                Toast.makeText(context, "Please complete orchard specifications", Toast.LENGTH_SHORT).show()
                scrollToSectionKey("section_garden_planning_specification")
            }
            !orchardComplete -> {
                Toast.makeText(context, "Please enter orchard scale and cost per plant", Toast.LENGTH_SHORT).show()
                scrollToSectionKey("section_cost_quantity_details")
            }
            !datesComplete -> {
                Toast.makeText(context, "Please enter Booking Date", Toast.LENGTH_SHORT).show()
                scrollToSectionKey("section_schedule_dates")
            }
            !isSaving -> {
                gardenDockHaptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                isSaving = true
                scope.launch {
                    val success = viewModel.saveEntrySync()
                    isSaving = false
                    if (success) {
                        gardenDockHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                        onSaved()
                    } else {
                        gardenDockHaptics.play(com.example.ui.haptics.Haptic.Error, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                    }
                }
            }
        }
    }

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
    val matteFieldSpec = remember(isDark, isAmoled, gardenAccent) {
        FieldGlassSpec(
            backdrop = null,
            hazeState = null,
            isDark = isDark,
            flat = true,
            accent = gardenAccent,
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
                                    gardenAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f),
                                    secondaryTint.copy(alpha = if (isDark || isAmoled) 0.12f else 0.08f),
                                    matteCanvasBg
                                )
                            )
                        )
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = gardenAccent.copy(alpha = if (isDark || isAmoled) 0.26f else 0.18f),
                            radius = size.minDimension * 0.48f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.16f)
                        )
                        drawCircle(
                            color = secondaryTint.copy(alpha = if (isDark || isAmoled) 0.22f else 0.15f),
                            radius = size.minDimension * 0.44f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height * 0.48f)
                        )
                        drawCircle(
                            color = gardenAccent.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f),
                            radius = size.minDimension * 0.40f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.30f, size.height * 0.84f)
                        )
                    }
                }
            }
        CompositionLocalProvider(
            LocalMatteStudioForm provides true,
            LocalNewEntryGlassBackdrop provides (if (newEntryGlassEnabled) newEntryAmbientBackdrop else null),
            LocalFieldGlassSpec provides matteFieldSpec
        ) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .scrollGlassSource()
                .imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = (if (!showHeader) rememberScrollUnderHeaderTopPadding() else 12.dp) + floatingControlsHeightDp + 6.dp,
                bottom = 186.dp + navBarBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Hero Live Booking Pass Card (GP Serial + Progress + Summary Strip + Clear)
        item(key = "section_serial_number") {
            Studio2LiveBookingPassCard(
                serviceName = "Garden Planning",
                serviceIcon = Icons.Default.Park,
                serialNumber = serialNumber,
                onSerialNumberChange = { viewModel.updateSerialNumber(it) },
                isSerialLocked = isSerialLocked,
                onSaveSerial = { viewModel.lockSerialNumber() },
                onNewSerial = { viewModel.resetSerialNumber() },
                isEditing = isEditingGarden,
                hasAnyInput = hasAnyInput,
                onClearConfirmed = { viewModel.clearForm() },
                completedSections = completedRequiredCount,
                totalSections = totalRequiredCount,
                totalAmount = calculatedCost,
                paidAmount = amountPaidDouble,
                dueAmount = remainingBalance,
                qtyDisplayText = if (displayQtyInt > 0) displayQtyInt.toString() else "—",
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                backdrop = backdrop,
                serialInputTestTag = "garden_serial_number_input",
                placeholderText = "Type serial (e.g. GP-1001)"
            )
        }

        // Interactive Section Jump Stepper
        item(key = "section_jump_stepper") {
            StudioSectionJumpStepper(
                sections = jumpSections,
                accentColor = gardenAccent,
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

            if (farmerName.isBlank() && !isEditingGarden && repeatFarmers.isNotEmpty()) {
                RepeatFarmerQuickFillRow(
                    farmers = repeatFarmers,
                    accentColor = gardenAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onSelect = { farmer ->
                        viewModel.farmerName.value = farmer.name
                        if (farmer.phone.isNotBlank()) {
                            val cleanDigits = farmer.phone.replace("[^0-9]".toRegex(), "")
                            val tenDigits = if (cleanDigits.length > 10) cleanDigits.takeLast(10) else cleanDigits
                            viewModel.contactNumber.value = prefix + tenDigits
                        }
                        if (farmer.address.isNotBlank()) {
                            viewModel.farmerAddress.value = farmer.address
                        }
                    }
                )
            }

            // Farmer Name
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
                        .testTag("garden_farmer_name_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                )
            }

            FormFieldDivider(isDark = isDark)

            // Farmer Address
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
                        .testTag("garden_farmer_address_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                )
            }

            if (farmerAddress.isBlank() && frequentVillages.isNotEmpty()) {
                FrequentVillageQuickChipsRow(
                    villages = frequentVillages,
                    accentColor = gardenAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onSelect = { village -> viewModel.farmerAddress.value = village }
                )
            }

            FormFieldDivider(isDark = isDark)

            // Contact Number Field Pattern (+91 Prefix + Contact Picker)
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
                            onClick = { launchContactPicker() },
                            modifier = Modifier.testTag("contacts_picker_button")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = "Contact Picker",
                                tint = gardenAccent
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
                                        selection = TextRange(prefix.length)
                                    )
                                }
                            }
                        }
                        .testTag("garden_contact_number_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                )
            }

            // Existing Booking(s) Lookup Result Section (Shared Component)
            ExistingBookingsLookupSection(
                matchingBookings = matchingPreviousBookings,
                isDark = isDark
            )
        }
    }

    // Section 3: GARDEN PLANNING SPECIFICATION
    item(key = "section_garden_planning_specification") {
        Studio2SectionCard(
            sectionNumber = "02",
            title = "Orchard Specifications",
            badgeState = if (specsComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop
        ) {

            if (isMultiVarietyEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garden_multi_variety_section"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                                tint = gardenAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Booking Varieties (${varietyLines.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = gardenAccent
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

                    Button(
                        onClick = {
                            val defaultPrice = varietyLines.lastOrNull()?.unitPrice ?: viewModel.costPerPlant.value.toDoubleOrNull() ?: 0.0
                            val defaultRs = varietyLines.lastOrNull()?.rootstock ?: viewModel.rootStock.value
                            val defaultDensity = varietyLines.lastOrNull()?.plantsPerKanal ?: viewModel.plantsPerKanal.value.toIntOrNull() ?: 0
                            viewModel.addVarietyLine(
                                VarietyLine(
                                    variety = "",
                                    rootstock = defaultRs,
                                    feathers = "",
                                    kanalArea = 0.0,
                                    plantsPerKanal = defaultDensity,
                                    totalPlants = 0,
                                    unitPrice = defaultPrice,
                                    quantity = 0
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("garden_add_another_variety_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gardenAccent.copy(alpha = 0.15f),
                            contentColor = gardenAccent
                        )
                    ) {
                        ThemedIcon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Add Another Variety", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            } else {
                // Plant Variety (Full-Width)
                val plantVarietyIcon = Icons.Outlined.LocalFlorist
                val plantVarietyFieldAccent = iconTileColor(plantVarietyIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = plantVarietyIcon,
                    isCompact = false,
                    keystrokeTick = plantVariety.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = plantVariety,
                        onValueChange = { viewModel.plantVariety.value = capitalizeWordsNaturally(it) },
                        label = { Text("Plant Variety", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("e.g. Gala") },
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
                            .testTag("garden_plant_variety_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                // Rootstock (Full-Width)
                val rootStockIcon = Icons.Default.Spa
                val rootStockFieldAccent = iconTileColor(rootStockIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = rootStockIcon,
                    isCompact = false,
                    keystrokeTick = rootStock.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = rootStock,
                        onValueChange = { viewModel.rootStock.value = capitalizeWordsNaturally(it) },
                        label = { Text("Rootstock", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("e.g. M9") },
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        visualTransformation = rememberKineticTypingTransformation(
                            text = rootStock,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = rootStockFieldAccent)
                            .kineticKeystrokePulse(textLength = rootStock.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("garden_root_stock_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                var ageDropdownExpanded by remember { mutableStateOf(false) }
                val saplingAgeOptions = listOf("1 Year", "2 Years", "3 Years", "4 Years", "Grafted / Budded")

                var originDropdownExpanded by remember { mutableStateOf(false) }
                val plantOriginOptions = listOf("Local Plants", "Imported Plants")

                // Sapling Age Dropdown (Full-Width)
                var ageAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                val saplingAgeIcon = Icons.Default.HourglassTop
                val saplingAgeFieldAccent = iconTileColor(saplingAgeIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = saplingAgeIcon,
                    isCompact = false,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { ageAnchorBounds = it.boundsInWindow() }
                    ) {
                        TextField(
                            value = saplingAge,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sapling Age", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            placeholder = { Text("Select Age") },
                            leadingIcon = null,
                            trailingIcon = {
                                IconButton(onClick = { ageDropdownExpanded = !ageDropdownExpanded }) {
                                    ThemedIcon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select Sapling Age")
                                }
                            },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { ageDropdownExpanded = true }
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = saplingAgeFieldAccent)
                                .bringIntoViewOnFocus()
                                .testTag("garden_sapling_age_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                        )
                        MorphPopupMenu(
                            expanded = ageDropdownExpanded,
                            anchorBounds = ageAnchorBounds,
                            onDismissRequest = { ageDropdownExpanded = false }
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

                // Plant Origin Dropdown (Full-Width)
                var originAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                val plantOriginIcon = Icons.Default.Yard
                val plantOriginFieldAccent = iconTileColor(plantOriginIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = plantOriginIcon,
                    isCompact = false,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { originAnchorBounds = it.boundsInWindow() }
                    ) {
                        TextField(
                            value = plantOrigin,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Plant Origin", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            placeholder = { Text("Select Origin") },
                            leadingIcon = null,
                            trailingIcon = {
                                IconButton(onClick = { originDropdownExpanded = !originDropdownExpanded }) {
                                    ThemedIcon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select Plant Origin")
                                }
                            },
                            shape = CLAY_FIELD_SHAPE,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { originDropdownExpanded = true }
                                .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = plantOriginFieldAccent)
                                .bringIntoViewOnFocus()
                                .testTag("garden_plant_origin_input"),
                            colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                        )
                        MorphPopupMenu(
                            expanded = originDropdownExpanded,
                            anchorBounds = originAnchorBounds,
                            onDismissRequest = { originDropdownExpanded = false }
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

                // Feathers (Full-Width Standard Text Specification Field)
                val feathersIcon = Icons.Default.Nature
                val feathersFieldAccent = iconTileColor(feathersIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = feathersIcon,
                    isCompact = false,
                    keystrokeTick = feathers.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = feathers,
                        onValueChange = { viewModel.feathers.value = it },
                        label = { Text("Feathers", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("Branches / shoots (e.g. 3, 3F, 5A, 2-3, 3+)") },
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
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = feathersFieldAccent)
                            .kineticKeystrokePulse(textLength = feathers.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("garden_feathers_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                // Switch to Multi-Variety Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .flatSurface(textFieldShape, isDark)
                        .clickable {
                            viewModel.enableMultiVariety()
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
                            tint = gardenAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+ Add Multiple Varieties to this Booking",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = gardenAccent
                        )
                    }
                }
            }
        }
    }

    // Section 4: COST & QUANTITY DETAILS (Liquid Glass Card)
    item(key = "section_cost_quantity_details") {
        Studio2SectionCard(
            sectionNumber = "03",
            title = "Orchard Scale & Cost",
            badgeState = if (orchardComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop
        ) {

            if (isMultiVarietyEnabled && varietyLines.isNotEmpty()) {
                val totalMultiPlants = varietyLines.sumOf { if (it.totalPlants > 0) it.totalPlants else it.quantity }
                val totalMultiPrice = calculateTotalAmountMultiVariety(varietyLines)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            gardenAccent.copy(alpha = if (isDark) 0.10f else 0.06f),
                            RoundedCornerShape(14.dp)
                        )
                        .border(
                            width = 0.8.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    gardenAccent.copy(alpha = if (!isDark) 0.40f else 0.25f),
                                    gardenAccent.copy(alpha = if (!isDark) 0.15f else 0.08f)
                                )
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("garden_multi_variety_pricing_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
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
                            Text("Total Plants:", fontSize = 13.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                            Text("$totalMultiPlants Plants", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color(0xFF0F172A))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Items Subtotal:", fontSize = 13.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                            Text("₹${totalMultiPrice.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = gardenAccent)
                        }
                    }
                }
            } else {
                // Field 1: Total Kanal Area (Full-Width)
                val kanalAreaIcon = Icons.Default.Straighten
                val kanalAreaFieldAccent = iconTileColor(kanalAreaIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = kanalAreaIcon,
                    isCompact = false,
                    keystrokeTick = totalKanalArea.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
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
                        label = { Text("Total Kanal Area *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("e.g. 1.2") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = totalKanalArea,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = kanalAreaFieldAccent)
                            .kineticKeystrokePulse(textLength = totalKanalArea.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("garden_kanal_area_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                // Field 2: Plants per Kanal (Full-Width)
                val plantsPerKanalIcon = Icons.Default.GridView
                val plantsPerKanalFieldAccent = iconTileColor(plantsPerKanalIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = plantsPerKanalIcon,
                    isCompact = false,
                    keystrokeTick = plantsPerKanal.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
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
                        label = { Text("Plants / Kanal *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("e.g. 100") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = plantsPerKanal,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = plantsPerKanalFieldAccent)
                            .kineticKeystrokePulse(textLength = plantsPerKanal.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("garden_plants_per_kanal_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                // Field 3: Total Plants (Full-Width)
                val totalPlantsIcon = Icons.Default.Park
                val totalPlantsFieldAccent = iconTileColor(totalPlantsIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = totalPlantsIcon,
                    isCompact = false,
                    keystrokeTick = totalPlants.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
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
                        label = { Text("Total Plants *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("e.g. 120") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = totalPlants,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = totalPlantsFieldAccent)
                            .kineticKeystrokePulse(textLength = totalPlants.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("garden_total_plants_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                QuantityQuickChipsRow(
                    quantities = listOf(50, 100, 200, 500, 1000),
                    currentQuantity = totalPlants,
                    accentColor = gardenAccent,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onSelect = { qty ->
                        val qtyStr = qty.toString()
                        viewModel.totalPlants.value = qtyStr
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
                )

                // Field 4: Cost per Plant (Full-Width)
                val costPerPlantIcon = Icons.Default.CurrencyRupee
                val costPerPlantFieldAccent = iconTileColor(costPerPlantIcon, formAccent, isDark)
                StudioIconInputRow(
                    icon = costPerPlantIcon,
                    isCompact = false,
                    keystrokeTick = costPerPlant.length,
                    isDark = isDark,
                    isAmoled = isAmoled
                ) {
                    TextField(
                        value = costPerPlant,
                        onValueChange = {
                            viewModel.costPerPlant.value = it
                            viewModel.recalculatePaymentStatus()
                        },
                        label = { Text("Cost / Plant (₹) *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text("e.g. 150") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        visualTransformation = rememberKineticTypingTransformation(
                            text = costPerPlant,
                            accentColor = kineticAccent,
                            baseTextColor = kineticTextColor
                        ),
                        shape = CLAY_FIELD_SHAPE,
                        singleLine = true,
                        leadingIcon = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = costPerPlantFieldAccent)
                            .kineticKeystrokePulse(textLength = costPerPlant.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                            .bringIntoViewOnFocus()
                            .testTag("garden_cost_per_plant_input"),
                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                    )
                }

                // Computed Total Cost & Summary Box
                val areaVal = totalKanalArea.toDoubleOrNull()
                val plantsVal = plantsPerKanal.toDoubleOrNull()
                val totalPVal = totalPlants.toDoubleOrNull() ?: (if (areaVal != null && plantsVal != null) areaVal * plantsVal else null)
                val costVal = costPerPlant.toDoubleOrNull()
                val isAllCostFieldsFilled = totalPVal != null && totalPVal > 0 && costVal != null && costVal > 0

                if (isAllCostFieldsFilled) {
                    val calcTotalCost = totalPVal!! * costVal!!
                    val calculatedTotalPlants = Math.round(totalPVal).toInt()
                    val formattedTotalPlants = AppFormatter.formatNumber(calculatedTotalPlants)
                    val formattedTotalCost = AppFormatter.formatMoney(calcTotalCost)

                    val areaDisplay = areaVal?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "N/A"
                    val plantsDisplay = plantsVal?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "N/A"

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                gardenAccent.copy(alpha = if (isDark) 0.10f else 0.06f),
                                RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 0.8.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        gardenAccent.copy(alpha = if (!isDark) 0.40f else 0.25f),
                                        gardenAccent.copy(alpha = if (!isDark) 0.15f else 0.08f)
                                    )
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("garden_total_cost_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            ) {
                                Text(
                                    text = "TOTAL COST",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = gardenAccent,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$areaDisplay Kanals × $plantsDisplay/Kanal = $formattedTotalPlants Total Plants",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = formattedTotalCost,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = gardenAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            LivePricingFormulaPill(
                qty = displayQtyInt,
                unitRate = displayUnitRate,
                totalAmount = calculatedCost,
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                isMultiVariety = isMultiVarietyEnabled && varietyLines.isNotEmpty(),
                varietyCount = varietyLines.size
            )
        }
    }

    // Section 4: PAYMENT & BILLING
    item(key = "section_payment_status") {
        Studio2SectionCard(
            sectionNumber = "04",
            title = "Payment & Billing",
            badgeState = if (paymentComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop
        ) {

            PaymentStatusSelector(
                selectedStatus = paymentStatus,
                onStatusSelected = { viewModel.onPaymentStatusSelected(it) },
                accentColor = gardenAccent,
                isDark = isDark,
                testTagPrefix = "garden_payment_status",
                backdrop = backdrop,
                hazeState = effectiveHaze
            )

            PaymentSplitChipsRow(
                totalAmount = calculatedCost,
                currentPaidAmount = amountPaidDouble,
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                onSelectSplit = { roundedAmount, targetStatus ->
                    viewModel.onAmountPaidChanged(formatRoundedRupeeInput(roundedAmount))
                    viewModel.paymentStatus.value = targetStatus
                }
            )

            // Full-Width Stacked: Amount Paid + Remaining Balance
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
                    onValueChange = { viewModel.onAmountPaidChanged(it) },
                    label = { Text("Amount Paid (₹) *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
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
                        .testTag("garden_amount_paid_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                )
            }

            PaymentModeChipsRow(
                selectedMode = selectedPaymentMode,
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                onSelectMode = { mode ->
                    viewModel.notes.value = applyPaymentModeToNotes(notes, mode)
                }
            )

            ModernReadonlyBalancePod(
                label = "Remaining Balance",
                amount = remainingBalance,
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                modifier = Modifier.fillMaxWidth()
            )

            // Compact Total Payable Summary Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(gardenAccent.copy(alpha = if (isDark) 0.14f else 0.08f))
                    .border(
                        width = 0.75.dp,
                        color = gardenAccent.copy(alpha = if (isDark) 0.35f else 0.22f),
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
                    text = AppFormatter.formatMoneyWhole(calculatedCost),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else gardenAccent,
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                )
            }
        }
    }

    // Section 6: SCHEDULE & DATES
    item(key = "section_schedule_dates") {
        Studio2SectionCard(
            sectionNumber = "05",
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
                            onClick = { openDatePicker(true) },
                            modifier = Modifier.testTag("garden_booking_date_picker_button")
                        ) {
                            ThemedIcon(
                                imageVector = bookingDateIcon,
                                contentDescription = "Select Booking Date",
                                tint = gardenAccent,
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
                        .testTag("garden_booking_date_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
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
                            onClick = { openDatePicker(false) },
                            modifier = Modifier.testTag("garden_expected_delivery_picker_button")
                        ) {
                            ThemedIcon(
                                imageVector = expectedDeliveryIcon,
                                contentDescription = "Select Expected Delivery Date",
                                tint = gardenAccent,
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
                        .testTag("garden_expected_delivery_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                )
            }

            DeliveryQuickDateChipsRow(
                currentDate = expectedDelivery,
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                onSelectDate = { formatted ->
                    viewModel.expectedDelivery.value = formatted
                    expectedDeliveryTFV = TextFieldValue(text = formatted, selection = TextRange(formatted.length))
                }
            )
        }
    }

    // Section 6: NOTES & PREVIEW (Collapsible)
    item(key = "section_special_instructions_notes") {
        val notesCollapsedPreview = remember(notes) {
            notes.replace(Regex("""\[Payment Mode:\s*[^\]]+\]"""), "").trim().takeIf { it.isNotBlank() }
        }
        Studio2SectionCard(
            sectionNumber = "06",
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

            // Notes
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
                    placeholder = { Text("Enter any special instructions or land conditions...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = CLAY_FIELD_SHAPE,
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
                            modifier = Modifier.testTag("garden_notes_voice_input_button")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input",
                                tint = gardenAccent
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .fieldGlass(shape = CLAY_FIELD_SHAPE, accent = notesFieldAccent)
                        .kineticKeystrokePulse(textLength = notes.length, accentColor = kineticAccent, shape = CLAY_FIELD_SHAPE)
                        .bringIntoViewOnFocus()
                        .testTag("garden_notes_input"),
                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = gardenAccent)
                )
            }

            // Message Preview Component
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

    // Section 8: SHARE & ACTIONS
    item(key = "section_actions") {
        Studio2SectionCard(
            sectionNumber = "07",
            title = "Share & Actions",
            badgeState = SectionBadgeState.OPTIONAL,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop
        ) {

            // 1. Save Booking / Update Entry
            val gardenSaveHaptics = com.example.ui.haptics.rememberHaptics()
            Button(
                onClick = {
                    if (!isSaving) {
                        gardenSaveHaptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                        isSaving = true
                        scope.launch {
                            val success = viewModel.saveEntrySync()
                            isSaving = false
                            if (success) {
                                gardenSaveHaptics.play(com.example.ui.haptics.Haptic.Success, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                                onSaved()
                            } else {
                                gardenSaveHaptics.play(com.example.ui.haptics.Haptic.Error, com.example.ui.theme.HapticArea.SUCCESS_AND_ALERTS)
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = gardenAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("garden_save_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingEntryId != null) "Update Entry" else "Save Booking",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // 2 & 3. Share via WhatsApp & Share via SMS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("send_text_via_whatsapp_button")
                ) {
                    ThemedIcon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share via WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0288D1),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("send_text_via_sms_button")
                ) {
                    ThemedIcon(imageVector = Icons.Default.Message, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share via SMS", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // 4. Send Digital Receipt Image
            OutlinedButton(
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
                        com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                            context = context,
                            rawPhone = contactNumber,
                            mediaUri = uri,
                            messageText = "Dear ${farmerName.ifBlank { "Farmer" }}, here is your official digital receipt for Garden Planning ($serialNumber)."
                        )
                    } else {
                        Toast.makeText(
                            context,
                            "Unable to generate the digital receipt. Please try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("send_digital_receipt_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, gardenAccent)
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = gardenAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Send Digital Receipt Image",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = gardenAccent
                )
            }

            // 5. Clear Form Button
            OutlinedButton(
                onClick = { viewModel.clearForm() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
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

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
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
            backdrop = newEntryPageBackdrop,
            modifier = Modifier.fillMaxWidth()
        )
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
            totalAmount = calculatedCost,
            dueAmount = remainingBalance,
            completedCount = completedRequiredCount,
            totalCount = totalRequiredCount,
            isEditing = isEditingGarden,
            isSaving = isSaving,
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            onSaveClick = handleStickyGardenSave,
            saveButtonTestTag = "garden_sticky_save_button"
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
    customPaletteColor: Color? = null,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null,
    contentBackdrop: LayerBackdrop? = null,
    lazyListState: LazyListState = rememberLazyListState(),
    showHeader: Boolean = true
) {
    val fabEffectiveBackdrop = contentBackdrop ?: backdrop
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

    // Ledger UI state
    var isSummaryCollapsed by rememberSaveable { mutableStateOf(false) }
    var sortOrderName by rememberSaveable { mutableStateOf(RecordsSortOrder.NEWEST.name) }
    val sortOrder = remember(sortOrderName) {
        RecordsSortOrder.entries.firstOrNull { it.name == sortOrderName } ?: RecordsSortOrder.NEWEST
    }
    var isCompactView by rememberSaveable { mutableStateOf(false) }
    var extraStatusChip by rememberSaveable { mutableStateOf<String?>(null) }

    // Selection & Quick Pay state
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var quickPayEntry by remember { mutableStateOf<GardenPlanningEntry?>(null) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }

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
    val statusCounts = remember(gardenBaseEntries) {
        computeGardenStatusCounts(gardenBaseEntries)
    }

    // Apply client-side extra status chip + exact-first ranking + sort order
    val displayedEntries = remember(entries, extraStatusChip, searchQuery, sortOrder) {
        val statusFiltered = when (extraStatusChip) {
            "Received" -> entries.filter { gardenStatusKey(it) == "Received" }
            "Cancelled" -> entries.filter { gardenStatusKey(it) == "Cancelled" }
            "Trellis Comp." -> entries.filter { it.trellisCompleted }
            else -> entries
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

    // Scroll to top when search/filter/sort changes
    LaunchedEffect(searchQuery, selectedPaymentFilter, selectedRootstockFilter, extraStatusChip, sortOrder) {
        if (lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0) {
            lazyListState.scrollToItem(0)
        }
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
    var showVarietyQuantity by rememberSaveable { mutableStateOf(false) }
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

    var isBackdropReady by remember { mutableStateOf(false) }
    var contentVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        if (!isBackdropReady) {
            isBackdropReady = true
        }
    }

    LaunchedEffect(displayedEntries, isInitialLoading) {
        withFrameNanos { }
        contentVersion++
    }

    entryToDelete?.let { entry ->
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = entry.farmerName,
            identifier = entry.serialNumber,
            onConfirm = {
                viewModel.deleteEntry(entry)
                selectedIds = selectedIds - entry.id
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }

    quickPayEntry?.let { entry ->
        QuickPayGardenDialog(
            entry = entry,
            onDismiss = { quickPayEntry = null },
            onConfirmPayment = { addedAmount ->
                val totalAmount = entry.totalCost
                val newPaid = (entry.amountPaid + addedAmount).coerceAtMost(totalAmount)
                val newRemaining = (totalAmount - newPaid).coerceAtLeast(0.0)
                val newStatus = when {
                    newRemaining <= 0.01 -> "Fully Paid"
                    newPaid > 0.0 -> "Advance Paid"
                    else -> "Pending"
                }
                val updated = entry.copy(
                    amountPaid = newPaid,
                    remainingBalance = newRemaining,
                    paymentStatus = newStatus
                )
                viewModel.updateEntrySync(updated)
                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                Toast.makeText(
                    context,
                    "Recorded ${AppFormatter.formatMoneyWhole(addedAmount)} · $newStatus",
                    Toast.LENGTH_SHORT
                ).show()
                quickPayEntry = null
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

    val animatedItemIds = remember(selectedPaymentFilter, searchQuery, selectedRootstockFilter, extraStatusChip) { mutableSetOf<Any>() }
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
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Scrollable Content (Unified scroll flow on single seamless canvas)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = effectiveHazeState)
            ) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (contentBackdrop != null) {
                                Modifier.layerBackdrop(contentBackdrop)
                            } else Modifier
                        )
                        .scrollGlassSource()
                        .onGloballyPositioned {
                            if (!isBackdropReady) {
                                isBackdropReady = true
                            }
                        }
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactView) 8.dp else 12.dp),
                    contentPadding = PaddingValues(
                        top = (if (!showHeader) rememberScrollUnderHeaderTopPadding() else 10.dp) + floatingControlsHeightDp,
                        bottom = if (inSelectionMode) 176.dp else 110.dp
                    )
                ) {
                    // Unified Controls Header: Header Pill, Search Bar, Controls Strip, and KPI Summary
                    item(key = "garden_records_header_controls") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RecordingBookHeader(
                                title = "Garden Planning Recording Book",
                                count = displayedEntries.size,
                                hazeState = effectiveHazeState,
                                backdrop = backdrop,
                                isSummaryCollapsed = isSummaryCollapsed,
                                onToggleSummaryCollapse = { isSummaryCollapsed = !isSummaryCollapsed },
                                onShareBookSummary = {
                                    val shareText = buildGardenLedgerShareText(
                                        title = "Garden Planning Recording Book",
                                        entries = displayedEntries
                                    )
                                    shareTextPlain(context, "Garden Planning Summary", shareText)
                                }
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

                            GardenLedgerControlsStrip(
                                sortOrder = sortOrder,
                                onCycleSort = { sortOrderName = sortOrder.next().name },
                                isCompactView = isCompactView,
                                onToggleViewDensity = { isCompactView = !isCompactView },
                                activeStatusChip = activeStatusChip,
                                statusCounts = statusCounts,
                                onSelectStatusChip = applyStatusChip,
                                accentColor = paletteAccent,
                                isDark = isDark,
                                isAmoled = isAmoled
                            )

                            if (isSummaryCollapsed) {
                                CompactRecordsSummaryBar(
                                    totalPayment = totalPayment,
                                    pendingPayment = pendingPayment,
                                    totalQuantity = totalQuantity,
                                    quantityLabel = "Plants",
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
                                    paidCount = statusCounts.paid,
                                    advanceCount = statusCounts.advance,
                                    pendingCount = statusCounts.pending,
                                    onTotalPaymentClick = { applyStatusChip("All Records") },
                                    onReceivedPaymentClick = { applyStatusChip("Fully Paid") },
                                    onPendingPaymentClick = { applyStatusChip("Pending") },
                                    onTotalQuantityClick = { showVarietyQuantity = true }
                                )
                            }
                        }
                    }

                    if (displayedEntries.isEmpty()) {
                        if (isInitialLoading) {
                            items(4) {
                                SkeletonCard(isDark = isDark, lineCount = 4, hasActionRow = true)
                            }
                        } else {
                            item {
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
                        itemsIndexed(displayedEntries, key = { _, entry -> entry.id }) { index, entry ->
                            val isSelected = entry.id in selectedIds
                            StaggeredEntranceWrapper(
                                itemId = entry.id,
                                index = index,
                                animatedItemIds = animatedItemIds,
                                modifier = Modifier.animateItem()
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
                                    SwipeableGardenPlanningItem(
                                        entry = entry,
                                        onDelete = { entryToDelete = entry },
                                        context = context
                                    ) {
                                        GardenPlanningRecordCard(
                                            entry = entry,
                                            currencyFormat = currencyFormat,
                                            onViewDetails = { onOpenDetail(entry) },
                                            onEdit = { onEdit(entry) },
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

                val isEditing = viewModel.editingEntryId.collectAsState().value != null
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = if (!showHeader) rememberScrollUnderHeaderTopPadding() else 10.dp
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
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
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

            // Floating Action Button (New Entry) — hidden while multi-selecting
            AnimatedVisibility(
                visible = !inSelectionMode,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 96.dp, end = 16.dp)
                    .zIndex(8f)
            ) {
                key(isBackdropReady, contentVersion) {
                    val fabShape = RoundedCornerShape(percent = 50)
                    val isFabCollapsed by remember {
                        derivedStateOf {
                            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0
                        }
                    }
                    Surface(
                        onClick = { onAddNewEntry() },
                        shape = fabShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .then(
                                if (MaterialLookPreference.enabled) {
                                    Modifier
                                        .shadow(6.dp, fabShape, spotColor = Color.Black.copy(alpha = 0.2f))
                                        .material3SoftBlurCard(
                                            backdrop = fabEffectiveBackdrop,
                                            shape = fabShape
                                        )
                                } else if (fabEffectiveBackdrop != null && isGlassSupported()) {
                                    Modifier.recordsLiquidGlass(
                                        backdrop = fabEffectiveBackdrop,
                                        shape = fabShape,
                                        customSurfaceTint = null
                                    )
                                } else {
                                    Modifier
                                        .shadow(
                                            elevation = 6.dp,
                                            shape = fabShape,
                                            spotColor = paletteAccent.copy(alpha = 0.3f)
                                        )
                                        .clip(fabShape)
                                        .hazeEffect(state = effectiveHazeState, style = HazeMaterials.thin())
                                        .background(
                                            brush = Brush.verticalGradient(
                                                listOf(
                                                    if (isDark) Color(0xFF1E293B).copy(alpha = 0.70f) else Color.White.copy(alpha = 0.75f),
                                                    if (isDark) Color(0xFF0F172A).copy(alpha = 0.50f) else Color.White.copy(alpha = 0.55f)
                                                )
                                            ),
                                            shape = fabShape
                                        )
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = if (isDark) 0.40f else 0.70f),
                                                        Color.White.copy(alpha = if (isDark) 0.10f else 0.25f)
                                                    )
                                                )
                                            ),
                                            shape = fabShape
                                        )
                                }
                            )
                            .testTag("fab_add_garden_record")
                            .animateContentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isFabCollapsed) 13.dp else 16.dp,
                                vertical = 11.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Entry",
                                tint = paletteAccent,
                                modifier = Modifier.size(19.dp)
                            )
                            AnimatedVisibility(
                                visible = !isFabCollapsed,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally()
                            ) {
                                Text(
                                    text = "New Entry",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (MaterialLookPreference.enabled) MaterialTheme.colorScheme.onSurface else if (isDark) Color.White else Color(0xFF0F172A),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Scroll to Top quick action button
            AnimatedVisibility(
                visible = !inSelectionMode && lazyListState.firstVisibleItemIndex > 2,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 152.dp, end = 20.dp)
                    .zIndex(8f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .then(
                            if (MaterialLookPreference.enabled) {
                                Modifier.material3SoftBlurCard(
                                    backdrop = fabEffectiveBackdrop,
                                    shape = CircleShape
                                )
                            } else if (fabEffectiveBackdrop != null && isGlassSupported()) {
                                Modifier.recordsLiquidGlass(
                                    backdrop = fabEffectiveBackdrop,
                                    shape = CircleShape
                                )
                            } else {
                                Modifier
                                    .clip(CircleShape)
                                    .hazeEffect(state = effectiveHazeState, style = HazeMaterials.thin())
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isDark) 0.22f else 0.50f),
                                                Color.White.copy(alpha = if (isDark) 0.08f else 0.20f)
                                            )
                                        ),
                                        CircleShape
                                    )
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.70f), Color.White.copy(alpha = 0.20f))
                                            )
                                        ),
                                        CircleShape
                                    )
                            }
                        )
                        .clip(CircleShape)
                        .clickable {
                            scope.launch {
                                lazyListState.animateScrollToItem(0)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Scroll to top",
                        tint = paletteAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (showVarietyQuantity) {
                VarietyQuantityScreen(
                    title = "Plants by Variety",
                    rows = varietyRows,
                    totalQuantity = totalQuantity,
                    unitLabel = "Plants",
                    isDark = isDark,
                    paletteAccent = paletteAccent,
                    backdrop = backdrop,
                    hazeState = effectiveHazeState,
                    onBack = { showVarietyQuantity = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableGardenPlanningItem(
    entry: GardenPlanningEntry,
    onDelete: () -> Unit,
    context: Context,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var showWhatsAppDialog by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    // Swipe right -> Send via WhatsApp
                    if (entry.contactNumber.isNotBlank()) {
                        showWhatsAppDialog = true
                    } else {
                        Toast.makeText(
                            context,
                            "No contact number available for ${entry.farmerName.ifBlank { "Farmer" }}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    // Swipe left -> Delete
                    onDelete()
                    false
                }
                else -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        modifier = modifier,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            if (direction != SwipeToDismissBoxValue.Settled) {
                val isStartToEnd = direction == SwipeToDismissBoxValue.StartToEnd
                val trayShape = appCardShape()
                val alignment = if (isStartToEnd) Alignment.CenterStart else Alignment.CenterEnd
                val icon = if (isStartToEnd) Icons.Default.Chat else Icons.Default.DeleteOutline
                val text = if (isStartToEnd) "WhatsApp" else "Delete"

                val isDark = isAppInDarkMode()

                val trayBrush = if (isStartToEnd) {
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF16A34A).copy(alpha = if (isDark) 0.35f else 0.25f),
                            Color(0xFF16A34A).copy(alpha = if (isDark) 0.20f else 0.14f),
                            Color.Transparent
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFFDC2626).copy(alpha = if (isDark) 0.20f else 0.14f),
                            Color(0xFFDC2626).copy(alpha = if (isDark) 0.35f else 0.25f)
                        )
                    )
                }

                val trayBorderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.45f),
                        (if (isStartToEnd) Color(0xFF86EFAC) else Color(0xFFFECDD3)).copy(alpha = 0.30f),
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
                                contentDescription = "Swipe to Send WhatsApp",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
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
                                contentDescription = "Swipe to Delete",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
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

    if (showWhatsAppDialog) {
        val totalCost = entry.totalCost
        val amountPaid = entry.amountPaid
        val remBalance = if (entry.remainingBalance > 0) entry.remainingBalance else maxOf(0.0, totalCost - amountPaid)

        val parsedLines = if (entry.varietyLinesJson.isNotBlank()) parseVarietyLines(entry.varietyLinesJson) else emptyList()
        val isMultiVariety = parsedLines.isNotEmpty()
        val aggregateKanalArea = if (isMultiVariety) parsedLines.sumOf { it.kanalArea } else entry.totalKanalArea
        val aggregateTotalPlants = if (isMultiVariety) parsedLines.sumOf { it.effectiveQuantity } else (entry.totalKanalArea * entry.plantsPerKanal).toInt()
        val totalPlantsCalculated = aggregateTotalPlants

        WhatsAppTemplateDialog(
            farmerName = entry.farmerName.ifBlank { "Farmer" },
            contactNumber = entry.contactNumber,
            serviceType = "Garden Planning",
            amountPaid = amountPaid,
            totalAmount = totalCost,
            remainingBalance = remBalance,
            paymentStatus = entry.paymentStatus,
            serialNumber = if (entry.serialNumber.isBlank()) "N/A" else entry.serialNumber,
            plantVariety = entry.plantVariety,
            scionVariety = "",
            rootstock = entry.rootStock,
            quantity = if (totalPlantsCalculated > 0) "$totalPlantsCalculated" else "1",
            notes = entry.notes,
            varietyLinesJson = entry.varietyLinesJson,
            expectedDelivery = entry.expectedDelivery,
            onDismiss = { showWhatsAppDialog = false }
        )
    }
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
    val chips = remember(statusCounts, isDark, accentColor) {
        buildList {
            add(Triple("All Records", "All (${statusCounts.all})", accentColor))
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

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        // 1. Sort Cycle Pill
        item(key = "garden_sort_cycle_pill") {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.42f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                        onCycleSort()
                    }
                    .testTag("garden_records_sort_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Sort records",
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = sortOrder.label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1
                    )
                }
            }
        }

        // 2. View Density Toggle Pill
        item(key = "garden_density_toggle_pill") {
            val pillBg = when {
                isCompactView -> accentColor
                isAmoled -> Color(0xFF1A1A1E)
                isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> Color.White
            }
            val pillFg = if (isCompactView) Color.White else MaterialTheme.colorScheme.onSurface
            val pillBorder = if (isCompactView) {
                accentColor
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.35f else 0.55f)
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(0.75.dp, pillBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        onToggleViewDensity()
                    }
                    .testTag("garden_records_density_toggle_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = if (isCompactView) Icons.Rounded.ViewHeadline else Icons.Rounded.ViewAgenda,
                        contentDescription = if (isCompactView) "Compact Row View" else "Detailed Card View",
                        tint = pillFg,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isCompactView) "Compact" else "Cards",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillFg,
                        maxLines = 1
                    )
                }
            }
        }

        // 3. Status & Trellis Filter Chips with Live Counts
        items(chips, key = { it.first }) { (key, label, chipColor) ->
            val isSelected = activeStatusChip == key
            val bgColor by animateColorAsState(
                targetValue = when {
                    isSelected -> chipColor
                    isAmoled -> Color(0xFF1A1A1E)
                    isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                    else -> Color.White
                },
                animationSpec = tween(140),
                label = "garden_status_bg_$key"
            )
            val fgColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
            val borderColor = if (isSelected) {
                chipColor
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.35f else 0.55f)
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = bgColor,
                border = BorderStroke(0.75.dp, borderColor),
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
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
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
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val rowShape = appSmallShape()
    val statusColor = gardenStatusColor(entry, isDark)
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF047857)
    val isCancelled = entry.paymentStatus.equals("Cancelled", ignoreCase = true)
    val totalAmount = entry.totalCost
    val remBalance = if (isCancelled) 0.0 else maxOf(0.0, totalAmount - entry.amountPaid)
    val initial = entry.farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    val village = entry.farmerAddress.trim().split(",").firstOrNull()?.trim().orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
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
                    .background(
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
                    )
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
                            color = paletteAccent,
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
                    text = AppFormatter.formatMoneyWhole(totalAmount),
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
                            text = "Due ${AppFormatter.formatMoneyWhole(remBalance)}",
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
    onConfirmPayment: (Double) -> Unit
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

    val parsedAmount = amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0
    val halfDue = kotlin.math.round(remainingDue / 2.0)

    val quickChips = remember(remainingDue) {
        buildList {
            if (remainingDue > 0.0) {
                add("Full Due (${AppFormatter.formatMoneyWhole(remainingDue)})" to remainingDue)
            }
            if (halfDue > 0.0 && halfDue < remainingDue) {
                add("50%" to halfDue)
            }
            if (remainingDue >= 5_000.0) add("₹5,000" to 5_000.0)
            if (remainingDue >= 10_000.0) add("₹10,000" to 10_000.0)
        }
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
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Already Paid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(alreadyPaid),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Remaining Due", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                AppFormatter.formatMoneyWhole(remainingDue),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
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
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garden_quick_pay_amount_input")
                )

                if (quickChips.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickChips.forEach { (label, chipAmount) ->
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = emerald.copy(alpha = if (isDark) 0.18f else 0.11f),
                                border = BorderStroke(0.75.dp, emerald.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        amountInput = if (chipAmount % 1.0 == 0.0) {
                                            chipAmount.toLong().toString()
                                        } else {
                                            String.format(Locale.US, "%.2f", chipAmount)
                                        }
                                    }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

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
                        color = if (newDue <= 0.01) emerald else MaterialTheme.colorScheme.onSurfaceVariant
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
                onClick = { onConfirmPayment(parsedAmount) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.testTag("garden_quick_pay_save_button")
            ) {
                Text("Save Payment", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun FloatingGardenMultiSelectBar(
    selectedEntries: List<GardenPlanningEntry>,
    totalVisibleCount: Int,
    onSelectAllOrClear: () -> Unit,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Due ${AppFormatter.formatMoneyWhole(selectedDue)} · ${AppFormatter.formatNumber(selectedPlants)} plants",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedDue > 0.01) {
                        if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                    } else {
                        if (isDark) Color(0xFF34D399) else Color(0xFF059669)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onSelectAllOrClear,
                modifier = Modifier.testTag("garden_multi_select_all_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = if (allSelected) "Clear selection" else "Select all",
                    tint = if (allSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onShareSelected,
                modifier = Modifier.testTag("garden_multi_select_share_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share selected",
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onDeleteSelected,
                modifier = Modifier.testTag("garden_multi_select_delete_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete selected",
                    tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                    modifier = Modifier.size(20.dp)
                )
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
    onEdit: () -> Unit,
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
    val statusLabel = gardenStatusKey(entry)
    val statusAccent = gardenStatusColor(entry, isDark)
    val isCancelled = statusLabel == "Cancelled"
    val totalAmount = entry.totalCost
    val remBalance = if (isCancelled) 0.0 else maxOf(0.0, totalAmount - entry.amountPaid)
    val rawPaidRatio = if (totalAmount > 0.01) {
        (entry.amountPaid / totalAmount).toFloat().coerceIn(0f, 1f)
    } else 0f
    val animatedPaidRatio by animateFloatAsState(
        targetValue = rawPaidRatio,
        animationSpec = tween(durationMillis = 420),
        label = "gardenCardPaidRatio_${entry.id}"
    )

    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val red = if (isDark || isAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    val initialLetter = entry.farmerName.trim().take(1).uppercase().ifBlank { "F" }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = if (isSelected) paletteAccent else null,
                activeBorderWidthDp = 1.8f
            )
            .clip(cardShape)
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                        onToggleSelect()
                    } else {
                        haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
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
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(paletteAccent, paletteAccent.copy(alpha = 0.85f)))
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        paletteAccent.copy(alpha = if (isDark || isAmoled) 0.34f else 0.22f),
                                        statusAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)
                                    )
                                )
                            }
                        )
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
                                color = paletteAccent.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                                border = BorderStroke(
                                    0.75.dp,
                                    paletteAccent.copy(alpha = if (isDark || isAmoled) 0.36f else 0.26f)
                                )
                            ) {
                                HighlightedText(
                                    text = "#${entry.serialNumber}",
                                    query = searchQuery,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark || isAmoled) Color.White else paletteAccent,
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

            val parsedLines = remember(entry.varietyLinesJson) {
                if (entry.varietyLinesJson.isNotBlank()) com.example.data.parseVarietyLines(entry.varietyLinesJson) else emptyList()
            }
            val isMultiVariety = parsedLines.isNotEmpty()
            val aggregateKanalArea = if (isMultiVariety) parsedLines.sumOf { it.kanalArea } else entry.totalKanalArea
            val aggregateTotalPlants = if (isMultiVariety) parsedLines.sumOf { it.effectiveQuantity } else (entry.totalKanalArea * entry.plantsPerKanal).toInt()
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clickable {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${entry.contactNumber}"))
                                    try { context.startActivity(dialIntent) } catch (_: Exception) {}
                                }
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call farmer",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            HighlightedText(
                                text = entry.contactNumber,
                                query = searchQuery,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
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
                            maxLines = 1
                        )
                    }
                }

                if (!isCancelled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(
                                if (isDark || isAmoled) Color.White.copy(alpha = 0.12f)
                                else Color.Black.copy(alpha = 0.08f)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedPaidRatio)
                                .height(4.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald)
                        )
                    }
                }
            }

            // Bottom Action Dock: WhatsApp, +₹ Pay (when due > 0), Details, Edit, Delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. WhatsApp
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16A34A).copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                        .border(0.75.dp, Color(0xFF16A34A).copy(alpha = 0.36f), CircleShape)
                        .clickable {
                            val cleanPhone = entry.contactNumber.replace("[^0-9]".toRegex(), "")
                            val msg = com.example.data.MessageTemplateRepository.renderTemplate(
                                templateId = "garden_booking_note",
                                data = mapOf(
                                    "farmerName" to entry.farmerName.ifBlank { "Farmer" },
                                    "serialNumber" to entry.serialNumber,
                                    "totalCost" to AppFormatter.formatMoney(entry.totalCost),
                                    "paymentStatus" to entry.paymentStatus
                                )
                            )
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(msg)}")
                            }
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp",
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
                            .clip(RoundedCornerShape(percent = 50))
                            .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                            .border(0.75.dp, emerald.copy(alpha = 0.45f), RoundedCornerShape(percent = 50))
                            .clickable {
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
                        .clip(RoundedCornerShape(percent = 50))
                        .background(paletteAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.10f))
                        .border(0.75.dp, paletteAccent.copy(alpha = 0.34f), RoundedCornerShape(percent = 50))
                        .clickable {
                            haptics.play(Haptic.Expand, HapticArea.CARDS_AND_GESTURES)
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

                // 4. Edit
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f))
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), CircleShape)
                        .clickable {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onEdit()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Record",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // 5. Delete
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDC2626).copy(alpha = if (isDark || isAmoled) 0.22f else 0.10f))
                        .border(0.75.dp, Color(0xFFDC2626).copy(alpha = 0.32f), CircleShape)
                        .clickable {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onDelete()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Record",
                        tint = red,
                        modifier = Modifier.size(16.dp)
                    )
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
    var receiptPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showShareReceiptConfirm by remember { mutableStateOf(false) }
    var showWhatsAppConfirm by remember { mutableStateOf(false) }
    var showSmsConfirm by remember { mutableStateOf(false) }
    var showTrackingWaConfirm by remember { mutableStateOf(false) }
    var installmentToDeleteIndex by remember { mutableStateOf<Int?>(null) }
    var selectedTemplate by remember { mutableStateOf("Booking Confirmation") }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    val trellisHaptics = com.example.ui.haptics.rememberHaptics()
    var currentEntry by remember { mutableStateOf(entry) }
    val allEntriesForDetailSync by viewModel.allEntries.collectAsState()
    LaunchedEffect(allEntriesForDetailSync, currentEntry.id) {
        val latest = allEntriesForDetailSync.firstOrNull { it.id == currentEntry.id }
        if (latest != null && latest.timestamp > currentEntry.timestamp) {
            currentEntry = latest
        }
    }
    var installments by remember(currentEntry.installmentHistoryJson, currentEntry.amountPaid) {
        mutableStateOf(parseGardenInstallments(currentEntry.installmentHistoryJson, currentEntry.amountPaid, currentEntry.bookingDate))
    }

    LaunchedEffect(currentEntry.id, currentEntry.installmentHistoryJson, currentEntry.amountPaid) {
        installments = parseGardenInstallments(currentEntry.installmentHistoryJson, currentEntry.amountPaid, currentEntry.bookingDate)
    }

    var newAmountText by remember { mutableStateOf("") }
    var dateTFV by remember { mutableStateOf(TextFieldValue(text = todayStr, selection = TextRange(todayStr.length))) }
    var modeNoteText by remember { mutableStateOf("Cash") }

    val parsedLines = if (currentEntry.varietyLinesJson.isNotBlank()) parseVarietyLines(currentEntry.varietyLinesJson) else emptyList()
    val isMultiVariety = parsedLines.isNotEmpty()
    val aggregateKanalArea = if (isMultiVariety) parsedLines.sumOf { it.kanalArea } else currentEntry.totalKanalArea
    val aggregateTotalPlants = if (isMultiVariety) parsedLines.sumOf { it.effectiveQuantity } else (currentEntry.totalKanalArea * currentEntry.plantsPerKanal).toInt()
    val totalPlants = aggregateTotalPlants
    val totalRecordValue = currentEntry.totalCost
    val totalPaidSoFar = installments.sumOf { it.amount }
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

    val gardenScrollState = rememberScrollState()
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
                            accentColor = paletteAccent,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)) {
                            CancelledWatermark(isDark = isDark)
                        }
                    }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(gardenScrollState)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                        .padding(top = scrollUnderTop),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                // Derived Executive Dossier state & shared receipt preview action
                val isEntryCancelled = currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)
                val isEntryReceived = currentEntry.paymentStatus.equals("Received", ignoreCase = true)
                val isSettledPayment = remainingBalance <= 0.01 && (totalRecordValue > 0.0 || totalPaidSoFar > 0.0)
                val heroStatusLabel = when {
                    isEntryCancelled -> "Cancelled"
                    isEntryReceived -> "Received"
                    isSettledPayment -> "Fully Paid"
                    totalPaidSoFar > 0.0 -> "Advance Paid"
                    else -> "Pending"
                }
                val paymentPct = if (totalRecordValue > 0.0) {
                    ((totalPaidSoFar / totalRecordValue) * 100.0).toInt().coerceIn(0, 100)
                } else 0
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
                        rootstock = currentEntry.rootStock,
                        recordType = "gardenplanning",
                        recordId = currentEntry.id,
                        totalKanalArea = currentEntry.totalKanalArea,
                        costPerPlant = currentEntry.costPerPlant,
                        varietyLinesJson = currentEntry.varietyLinesJson
                    )
                    val bmp = ReceiptGenerator.generateReceiptBitmap(rData, context)
                    receiptPreviewBitmap = bmp
                }

                // 1. Hero Farmer Profile Card + 4-Button Quick Action Dock
                ExecutiveHeroFarmerCard(
                    farmerName = currentEntry.farmerName,
                    serviceCategory = "Garden Planning",
                    bookingDate = currentEntry.bookingDate.ifBlank { todayStr },
                    statusLabel = heroStatusLabel,
                    contactNumber = currentEntry.contactNumber,
                    address = currentEntry.farmerAddress,
                    location = "",
                    accentColor = paletteAccent,
                    isDarkOrAmoled = isDarkOrAmoled,
                    backdrop = detailAmbientBackdrop,
                    context = context,
                    onWhatsAppClick = { showWhatsAppConfirm = true },
                    onReceiptClick = openReceiptPreview,
                    onCopySummary = {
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
                )

                // 2. Visual Order Lifecycle Timeline Stepper (4-step: Booked -> Payment -> Trellis -> Received; NO date on Trellis)
                val gardenLifecycleSteps = listOf(
                    OrderLifecycleStep(
                        title = "Booked",
                        subtitle = currentEntry.bookingDate.takeIf { it.isNotBlank() }?.let { AppFormatter.formatDisplayDateString(it) } ?: "Confirmed",
                        state = LifecycleStepState.COMPLETED
                    ),
                    OrderLifecycleStep(
                        title = "Payment",
                        subtitle = when {
                            isSettledPayment -> "Cleared"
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
                        title = "Received",
                        subtitle = if (isEntryReceived) "Delivered" else "Pending",
                        state = if (isEntryReceived) LifecycleStepState.COMPLETED else LifecycleStepState.PENDING
                    )
                )
                OrderLifecycleStepperCard(
                    steps = gardenLifecycleSteps,
                    isCancelled = isEntryCancelled,
                    accentColor = paletteAccent,
                    isDarkOrAmoled = isDarkOrAmoled,
                    backdrop = detailAmbientBackdrop
                )

                // 3. Modern 2-Column Spec Grid + Itemized Variety Table + Notes Callout
                val gardenSpecTiles = buildList {
                    add(SpecGridTile("Service", "Garden Planning"))
                    add(SpecGridTile("Plant Origin", currentEntry.plantOrigin.ifBlank { "Local Plants" }))
                    if (aggregateKanalArea > 0.0) {
                        add(SpecGridTile("Total Area", "${AppFormatter.formatNumber(aggregateKanalArea)} Kanals"))
                    }
                    add(
                        SpecGridTile(
                            "Total Plants",
                            "${AppFormatter.formatNumber(totalPlants)} Plants",
                            accentValueColor = sectionTitleColor
                        )
                    )
                    if (!isMultiVariety && currentEntry.plantsPerKanal > 0) {
                        add(SpecGridTile("Plants / Kanal", "${AppFormatter.formatNumber(currentEntry.plantsPerKanal)}"))
                    }
                    if (currentEntry.costPerPlant > 0.0) {
                        add(SpecGridTile("Rate / Plant", AppFormatter.formatMoneyWhole(currentEntry.costPerPlant)))
                    }
                    if (currentEntry.saplingAge.isNotBlank()) {
                        add(SpecGridTile("Sapling Age", currentEntry.saplingAge))
                    }
                    if (!isMultiVariety) {
                        if (currentEntry.plantVariety.isNotBlank()) {
                            add(SpecGridTile("Plant Variety", currentEntry.plantVariety))
                        }
                        if (currentEntry.rootStock.isNotBlank()) {
                            add(SpecGridTile("Rootstock", currentEntry.rootStock))
                        }
                        if (currentEntry.feathers.isNotBlank()) {
                            add(
                                SpecGridTile(
                                    "Feathers",
                                    if (currentEntry.feathers.all { it.isDigit() }) "${currentEntry.feathers} branches" else currentEntry.feathers
                                )
                            )
                        }
                    }
                    add(
                        SpecGridTile(
                            "Booking Date",
                            currentEntry.bookingDate.takeIf { it.isNotBlank() }?.let { AppFormatter.formatDisplayDateString(it) }
                                ?: AppFormatter.formatDisplayDateString(todayStr)
                        )
                    )
                    add(
                        SpecGridTile(
                            "Expected Delivery",
                            currentEntry.expectedDelivery.takeIf { it.isNotBlank() }?.let { AppFormatter.formatDisplayDateString(it) } ?: "Not set"
                        )
                    )
                }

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
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = paletteAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Specifications & Varieties",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = sectionTitleColor
                            )
                        }

                        ExecutiveSpecGrid(
                            tiles = gardenSpecTiles,
                            isDarkOrAmoled = isDarkOrAmoled
                        )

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

                // 3B. Site Trellis Work Status Card (strictly NO date shown)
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
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = appCardShape()
                        )
                        .testTag("site_trellis_work_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "SITE TRELLIS WORK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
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

                // 4. Payment Command Center + Quick Chips + Visual Timeline
                var showInstallmentForm by remember(currentEntry.id, isSettledPayment, isEntryCancelled) {
                    mutableStateOf(remainingBalance > 0.01 && !isEntryCancelled)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = appCardShape()
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PaymentCommandHeader(
                            totalAmount = totalRecordValue,
                            totalPaid = totalPaidSoFar,
                            remainingBalance = remainingBalance,
                            isCancelled = isEntryCancelled,
                            farmerName = currentEntry.farmerName,
                            serialNumber = currentEntry.serialNumber,
                            contactNumber = currentEntry.contactNumber,
                            accentColor = paletteAccent,
                            isDarkOrAmoled = isDarkOrAmoled,
                            context = context
                        )

                        // Smart Collapsible "Record New Installment" Section
                        if (!showInstallmentForm) {
                            OutlinedButton(
                                onClick = { showInstallmentForm = true },
                                shape = RoundedCornerShape(percent = 50),
                                border = BorderStroke(1.dp, paletteAccent.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f),
                                    contentColor = sectionTitleColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("toggle_installment_form_button")
                            ) {
                                ThemedIcon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = sectionTitleColor)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSettledPayment) "Record Additional Payment" else "Record New Installment",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = sectionTitleColor
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showInstallmentForm,
                            enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(
                                    color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFFCBD5E1),
                                    thickness = 0.75.dp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "RECORD NEW INSTALLMENT",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                        color = sectionTitleColor
                                    )
                                    if (isSettledPayment || isEntryCancelled) {
                                        TextButton(onClick = { showInstallmentForm = false }) {
                                            Text("Hide", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = detailLabelColor)
                                        }
                                    }
                                }

                                QuickPaymentChips(
                                    remainingBalance = remainingBalance,
                                    selectedMode = modeNoteText,
                                    accentColor = paletteAccent,
                                    isDarkOrAmoled = isDarkOrAmoled,
                                    onSelectAmount = { amount ->
                                        newAmountText = if (amount % 1.0 == 0.0) {
                                            amount.toLong().toString()
                                        } else {
                                            String.format(Locale.US, "%.2f", amount)
                                        }
                                    },
                                    onSelectMode = { mode ->
                                        modeNoteText = mode
                                    }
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
                                        .boundedFormFieldRipple(shape = appInputShape(), accentColor = paletteAccent),
                                    shape = appInputShape(),
                                    colors = elevatedInputFieldColors(isDark = isDark, accentColor = paletteAccent)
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
                                            .boundedFormFieldRipple(shape = appInputShape(), accentColor = paletteAccent),
                                        shape = appInputShape(),
                                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = paletteAccent)
                                    )

                                    OutlinedTextField(
                                        value = modeNoteText,
                                        onValueChange = { modeNoteText = capitalizeWordsNaturally(it) },
                                        label = { Text("Mode / Note") },
                                        singleLine = true,
                                        keyboardOptions = AppDefaultWordKeyboardOptions,
                                        modifier = Modifier
                                            .weight(1f)
                                            .boundedFormFieldRipple(shape = appInputShape(), accentColor = paletteAccent),
                                        shape = appInputShape(),
                                        colors = elevatedInputFieldColors(isDark = isDark, accentColor = paletteAccent)
                                    )
                                }

                                val amtVal = newAmountText.toDoubleOrNull() ?: 0.0
                                val canSave = amtVal > 0

                                Button(
                                    onClick = {
                                        if (canSave && !isSavingInstallment) {
                                            isSavingInstallment = true
                                            val newInst = GardenInstallment(
                                                amount = amtVal,
                                                date = dateTFV.text.ifBlank { todayStr },
                                                paymentMode = modeNoteText.ifBlank { "Cash" },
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
                                                installmentHistoryJson = jsonStr
                                            )

                                            currentEntry = updatedEntry
                                            viewModel.updateEntrySync(updatedEntry)
                                            installments = updatedList
                                            Toast.makeText(context, "Installment recorded successfully!", Toast.LENGTH_SHORT).show()
                                            newAmountText = ""
                                            isSavingInstallment = false
                                        }
                                    },
                                    enabled = canSave && !isSavingInstallment,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("save_installment_button"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (canSave && !isSavingInstallment) paletteAccent else (if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)),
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
                        }

                        // Vertical Payment History Timeline
                        HorizontalDivider(
                            color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFFCBD5E1),
                            thickness = 0.75.dp
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PAYMENT TIMELINE (${installments.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = detailLabelColor
                                )
                                Text(
                                    text = "Total: ${AppFormatter.formatMoneyWhole(totalPaidSoFar)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionTitleColor
                                )
                            }

                            if (installments.isEmpty()) {
                                Text(
                                    text = "No payment installments recorded yet.",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = detailLabelColor,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    installments.forEachIndexed { index, inst ->
                                        PaymentHistoryTimelineRow(
                                            amount = inst.amount,
                                            date = inst.date.ifBlank { todayStr },
                                            modeLabel = inst.paymentMode,
                                            typeLabel = if (inst.note.isNotBlank()) inst.note else "Payment Addition",
                                            isFirst = index == 0,
                                            isLast = index == installments.lastIndex,
                                            isDarkOrAmoled = isDarkOrAmoled,
                                            onDelete = { installmentToDeleteIndex = index }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5A. Collapsible Messaging Hub (Collapsed by default)
                val generatedRecordMsg = generateGardenMessageForEntry(currentEntry, selectedTemplate)
                CollapsibleMessagingHub(
                    selectedTemplate = selectedTemplate,
                    onSelectTemplate = { selectedTemplate = it },
                    generatedMessage = generatedRecordMsg,
                    accentColor = paletteAccent,
                    isDark = isDark,
                    isDarkOrAmoled = isDarkOrAmoled,
                    backdrop = detailAmbientBackdrop
                )

                // 5B. Streamlined 2x2 Action Grid + Cancel Booking Row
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = paletteAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "QUICK ACTIONS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = sectionTitleColor
                            )
                        }

                        ExecutiveActionGrid2x2(
                            accentColor = paletteAccent,
                            isDarkOrAmoled = isDarkOrAmoled,
                            onReceiptClick = openReceiptPreview,
                            onWhatsAppClick = { showWhatsAppConfirm = true },
                            onSmsClick = { showSmsConfirm = true },
                            onTrackingClick = { showTrackingWaConfirm = true }
                        )

                        // Cancel Booking (Visible only when booking is not cancelled)
                        if (!isEntryCancelled) {
                            HorizontalDivider(
                                color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFFCBD5E1),
                                thickness = 0.75.dp
                            )
                            OutlinedButton(
                                onClick = { showCancelConfirm = true },
                                enabled = !isCancelling,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("cancel_booking_button"),
                                shape = appMediumShape(),
                                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.error),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                if (isCancelling) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.error,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cancelling...", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                } else {
                                    ThemedIcon(imageVector = Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cancel Booking", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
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
                        isScrolling = gardenScrollState.canScrollBackward,
                        hazeState = detailHazeState,
                        scrollOffset = gardenScrollState.value.toFloat(),
                        scrollOffsetProvider = { gardenScrollState.value.toFloat() }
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
                        // 1. Header Bar: Serial No. Pill on Left | Edit, Delete, Close Icons on Right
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
                                                color = (if (isAmoled) Color(0xFF121215) else if (isDark) Color(0xFF1E293B) else Color.White)
                                                    .copy(alpha = if (isDark || isAmoled) 0.78f else 0.80f),
                                                shape = headerShape
                                            )
                                            .border(
                                                width = 0.75.dp,
                                                color = (if (isDark || isAmoled) Color.White else Color.Black)
                                                    .copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f),
                                                shape = headerShape
                                            )
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = paletteAccent
                            ) {
                                Text(
                                    text = "Serial No. ${currentEntry.serialNumber.ifBlank { "01" }}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            if (currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isDark) Color(0xFF450A0A) else Color(0xFFFEE2E2),
                                    border = BorderStroke(1.dp, if (isDark) Color(0xFF991B1B) else Color(0xFFFCA5A5))
                                ) {
                                    Text(
                                        text = "CANCELLED",
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
                                    onEdit(currentEntry)
                                },
                                modifier = Modifier.testTag("edit_record_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Record",
                                    tint = paletteAccent,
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
    if (installmentToDeleteIndex != null) {
        val idx = installmentToDeleteIndex!!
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
                Text("Are you sure you want to cancel this booking? This will mark the booking as cancelled.") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirm = false
                        coroutineScope.launch {
                            isCancelling = true
                            try {
                                val updatedEntry = currentEntry.copy(
                                    paymentStatus = "Cancelled",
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
                            val caption = "Dear ${if (currentEntry.farmerName.isBlank()) "Farmer" else currentEntry.farmerName}, here is your official digital receipt from Baagbaan Boi (Serial #${currentEntry.serialNumber})."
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
                                    rootstock = currentEntry.rootStock,
                                    recordType = "gardenplanning",
                                    recordId = currentEntry.id,
                                    totalKanalArea = currentEntry.totalKanalArea,
                                    costPerPlant = currentEntry.costPerPlant,
                                    varietyLinesJson = currentEntry.varietyLinesJson
                                )
                                val bmp = ReceiptGenerator.generateReceiptBitmap(rData, context)
                                receiptPreviewBitmap = bmp
                                bmp
                            }

                            val uri = bitmapToSend?.let {
                                com.example.util.ReceiptGenerator.saveReceiptImageAndGetUri(context, it, currentEntry.serialNumber)
                            }

                            if (uri != null) {
                                com.example.util.WhatsAppHelper.sendWhatsAppMedia(
                                    context = context,
                                    rawPhone = currentEntry.contactNumber,
                                    mediaUri = uri,
                                    messageText = caption
                                )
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
            modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier.weight(1f)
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
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier.weight(1f)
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
                modifier = Modifier.weight(1f)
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
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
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
                if (hasSubtitle) {
                    Text(
                        text = subtitle!!,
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
    val cardShape = appMediumShape()
    val effectiveHaze = LocalAppGlassHazeState.current
    val isAmoled = isAppInAmoledMode()
    val kineticAccent = com.example.ui.theme.LocalAppPalette.current.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val kineticTextColor = matteStudioPrimaryText(isDark)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                if (isDark) Color(0xFF1B1D22).copy(alpha = 0.50f) else Color.White.copy(alpha = 0.60f),
                cardShape
            )
            .border(
                width = 0.7.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (!isDark) 0.40f else 0.20f),
                        Color.White.copy(alpha = if (!isDark) 0.15f else 0.08f)
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite
                ),
                shape = cardShape
            )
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (totalLinesCount > 1) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(24.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Remove Variety Line",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Variety Name
            StudioIconInputRow(
                icon = Icons.Outlined.LocalFlorist,
                keystrokeTick = line.variety.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
                    value = line.variety,
                    onValueChange = { newVar ->
                        onUpdate(line.copy(variety = capitalizeWordsNaturally(newVar)))
                    },
                    label = { Text("Variety Name *") },
                    placeholder = { Text("e.g. Gala, Red Delicious, Fuji") },
                    shape = textFieldShape,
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
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.variety.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_name_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Rootstock (Full-Width)
            StudioIconInputRow(
                icon = Icons.Default.Spa,
                isCompact = false,
                keystrokeTick = line.rootstock.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
                    value = line.rootstock,
                    onValueChange = { newRs ->
                        onUpdate(line.copy(rootstock = capitalizeWordsNaturally(newRs)))
                    },
                    label = { Text("Rootstock", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("e.g. M9, MM106", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    shape = textFieldShape,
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
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.rootstock.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_rootstock_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Feathers (Full-Width)
            StudioIconInputRow(
                icon = Icons.Default.Nature,
                isCompact = false,
                keystrokeTick = line.feathers.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
                    value = line.feathers,
                    onValueChange = { newF ->
                        onUpdate(line.copy(feathers = newF))
                    },
                    label = { Text("Feathers", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("e.g. 3, 3F, 5A, 2-3", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    shape = textFieldShape,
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
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.feathers.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_feathers_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Kanal Area (Full-Width, Bidirectional Calculation)
            StudioIconInputRow(
                icon = Icons.Default.Straighten,
                isCompact = false,
                keystrokeTick = line.kanalAreaStr.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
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
                    label = { Text("Kanal Area *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("e.g. 1.2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = line.kanalAreaStr,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor
                    ),
                    shape = textFieldShape,
                    singleLine = true,
                    leadingIcon = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.kanalAreaStr.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_kanal_area_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Plants/Kanal (Full-Width, Bidirectional Calculation)
            StudioIconInputRow(
                icon = Icons.Default.GridView,
                isCompact = false,
                keystrokeTick = line.plantsPerKanalStr.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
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
                    label = { Text("Plants / Kanal *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("e.g. 100") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = line.plantsPerKanalStr,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor
                    ),
                    shape = textFieldShape,
                    singleLine = true,
                    leadingIcon = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.plantsPerKanalStr.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_plants_per_kanal_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Total Plants (Full-Width, Bidirectional Calculation)
            StudioIconInputRow(
                icon = Icons.Default.Park,
                isCompact = false,
                keystrokeTick = line.totalPlantsStr.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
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
                    label = { Text("Total Plants *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("e.g. 120") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = line.totalPlantsStr,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor
                    ),
                    shape = textFieldShape,
                    singleLine = true,
                    leadingIcon = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.totalPlantsStr.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_total_plants_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Unit Price per Plant Field (Full-Width)
            StudioIconInputRow(
                icon = Icons.Default.CurrencyRupee,
                isCompact = false,
                keystrokeTick = line.unitPriceStr.length,
                isDark = isDark,
                isAmoled = isAmoled
            ) {
                OutlinedTextField(
                    value = line.unitPriceStr,
                    onValueChange = { newPStr ->
                        val p = newPStr.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
                        onUpdate(line.copy(unitPrice = p, unitPriceStr = newPStr))
                    },
                    label = { Text("Unit Price per Plant *", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("e.g. 150") },
                    shape = textFieldShape,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = rememberKineticTypingTransformation(
                        text = line.unitPriceStr,
                        accentColor = kineticAccent,
                        baseTextColor = kineticTextColor
                    ),
                    leadingIcon = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .fieldGlass()
                        .kineticKeystrokePulse(textLength = line.unitPriceStr.length, accentColor = kineticAccent, shape = textFieldShape)
                        .bringIntoViewOnFocus()
                        .testTag("garden_variety_line_price_${index}"),
                    colors = elevatedInputFieldColors(isDark = isDark)
                )
            }

            // Subtotal
            val effectiveLinePlants = if (line.totalPlants > 0) line.totalPlants else line.quantity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Subtotal: ₹${(effectiveLinePlants * line.unitPrice).toInt()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
