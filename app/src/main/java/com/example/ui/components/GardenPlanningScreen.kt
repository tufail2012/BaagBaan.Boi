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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridOn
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import com.example.util.countedQuantity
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
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val totalCostFormatted = currencyFormat.format(calculatedCost)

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
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Hero Live Booking Pass Card (GP Serial + Progress + Summary Strip)
        item(key = "section_serial_number") {
            LiveBookingPassCard(
                serviceName = "Garden Planning",
                serviceIcon = Icons.Default.Park,
                serialNumber = serialNumber,
                onSerialNumberChange = { viewModel.updateSerialNumber(it) },
                isSerialLocked = isSerialLocked,
                onSaveSerial = { viewModel.lockSerialNumber() },
                onNewSerial = { viewModel.resetSerialNumber() },
                isEditing = isEditingGarden,
                completedSections = completedRequiredCount,
                totalSections = totalRequiredCount,
                farmerName = farmerName,
                scaleText = scaleDisplayText,
                totalAmount = calculatedCost,
                accentColor = gardenAccent,
                isDark = isDark,
                isAmoled = isAmoled,
                backdrop = backdrop,
                serialInputTestTag = "garden_serial_number_input",
                placeholderText = "Type serial (e.g. GP-1001)"
            )
        }

    // Section 2: FARMER DETAILS
    item(key = "section_farmer_details") {
        ModernFormSectionCard(
            title = "Farmer Details",
            icon = Icons.Default.Person,
            badgeState = if (farmerComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            iconTileColor = iconTileColor(Icons.Default.Person, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
        ) {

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
        ModernFormSectionCard(
            title = "Orchard Specifications",
            icon = Icons.Default.Yard,
            badgeState = if (specsComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            iconTileColor = iconTileColor(Icons.Default.Yard, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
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
        ModernFormSectionCard(
            title = "Orchard Scale & Cost",
            icon = Icons.Default.CurrencyRupee,
            badgeState = if (orchardComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            iconTileColor = iconTileColor(Icons.Default.CurrencyRupee, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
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
                    val formattedTotalPlants = NumberFormat.getIntegerInstance(Locale("en", "IN")).format(calculatedTotalPlants)
                    val formattedTotalCost = currencyFormat.format(calcTotalCost)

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
        }
    }

    // Section 5: PAYMENT & BILLING
    item(key = "section_payment_status") {
        ModernFormSectionCard(
            title = "Payment & Billing",
            icon = Icons.Default.Payments,
            badgeState = if (paymentComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            iconTileColor = iconTileColor(Icons.Default.Payments, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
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
                    text = "₹${java.text.NumberFormat.getNumberInstance(Locale("en", "IN")).format(calculatedCost.toLong())}",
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
        ModernFormSectionCard(
            title = "Schedule & Dates",
            icon = Icons.Default.CalendarMonth,
            badgeState = if (datesComplete) SectionBadgeState.COMPLETE else SectionBadgeState.REQUIRED,
            iconTileColor = iconTileColor(Icons.Default.CalendarMonth, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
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
        }
    }

    // Section 7: NOTES & PREVIEW
    item(key = "section_special_instructions_notes") {
        ModernFormSectionCard(
            title = "Notes & Preview",
            icon = Icons.Default.Description,
            badgeState = if (notesComplete) SectionBadgeState.COMPLETE else SectionBadgeState.OPTIONAL,
            iconTileColor = iconTileColor(Icons.Default.Description, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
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
        ModernFormSectionCard(
            title = "Share & Actions",
            icon = Icons.Default.Share,
            badgeState = SectionBadgeState.OPTIONAL,
            iconTileColor = iconTileColor(Icons.Default.Share, formAccent, isDark),
            accentColor = gardenAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            hazeState = effectiveHaze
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
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedPaymentFilter by viewModel.selectedPaymentFilter.collectAsState()
    val selectedRootstockFilter by viewModel.selectedRootstockFilter.collectAsState()
    val rootstockFilterOptions by viewModel.rootstockFilterOptions.collectAsState()
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    val fallbackHazeState = remember { HazeState() }
    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current ?: fallbackHazeState
    val density = LocalDensity.current
    var floatingControlsHeightPx by remember { mutableStateOf(0) }
    val floatingControlsHeightDp = with(density) { floatingControlsHeightPx.toDp() }

    // Dynamic Computation of 4 Summary Metrics across garden planning records
    val totalPayment = remember(entries) { entries.sumOf { it.totalCost } }
    val receivedPayment = remember(entries) { entries.sumOf { it.amountPaid } }
    val pendingPayment = remember(entries) {
        entries.sumOf { if (it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0 else maxOf(0.0, it.totalCost - it.amountPaid) }
    }
    val totalQuantity = remember(entries) {
        calculateGardenTotalPlants(entries)
    }
    val totalKanal = remember(entries) {
        calculateGardenTotalKanal(entries)
    }
    val totalKanalSubtitle = remember(totalKanal) {
        formatGardenTotalKanal(totalKanal)
    }
    var showVarietyQuantity by rememberSaveable { mutableStateOf(false) }
    val varietyRows = remember(entries) { varietyQuantityRowsForGarden(entries) }

    lazyListState.rememberScrollHapticFeedback()

    var entryToDelete by remember { mutableStateOf<GardenPlanningEntry?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var isInitialLoading by remember { mutableStateOf(true) }
    androidx.compose.runtime.LaunchedEffect(entries) {
        if (entries.isNotEmpty()) {
            isInitialLoading = false
        } else {
            kotlinx.coroutines.delay(300)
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

    LaunchedEffect(entries, isInitialLoading) {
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
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }

    val animatedItemIds = remember(selectedPaymentFilter, searchQuery, selectedRootstockFilter) { mutableSetOf<Any>() }
    val isAmoled = isAppInAmoledMode()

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
                    .then(
                        if (effectiveHazeState != null) {
                            Modifier.hazeSource(state = effectiveHazeState)
                        } else Modifier
                    )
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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(
                        top = (if (!showHeader) rememberScrollUnderHeaderTopPadding() else 10.dp) + floatingControlsHeightDp,
                        bottom = 110.dp
                    )
                ) {
                    // Unified Controls Header: Switcher, Header Pill, Search Bar, and 4 Summary Metric Cards
                    // Sits directly on the single continuous background canvas and scrolls together with records
                    item(key = "garden_records_header_controls") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 2. Sub-Header Recording Book Pill
                        RecordingBookHeader(
                            title = "Garden Planning Recording Book",
                            count = entries.size,
                            hazeState = effectiveHazeState,
                            backdrop = backdrop
                        )
                        SearchBarWithStatusFilter(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            selectedFilter = selectedPaymentFilter,
                            onFilterSelected = { viewModel.setPaymentFilter(it) },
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
                        // 2x2 Metric Grid Component placed directly below Search Bar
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
                            onTotalQuantityClick = { showVarietyQuantity = true }
                        )
                    }
                }

                if (entries.isEmpty()) {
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
                                            searchQuery.isNotBlank() || selectedPaymentFilter != "All Records" ->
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
                    itemsIndexed(entries, key = { _, entry -> entry.id }) { index, entry ->
                        StaggeredEntranceWrapper(
                            itemId = entry.id,
                            index = index,
                            animatedItemIds = animatedItemIds,
                            modifier = Modifier.animateItem()
                        ) {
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

            val isEditing = viewModel.editingEntryId.collectAsState().value != null
            val allEntriesList by viewModel.allEntries.collectAsState(initial = emptyList())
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
                    recordsLabel = "Records (${entries.size})",
                    accentColor = paletteAccent,
                    backdrop = backdrop,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

            // Floating Action Button (New Entry)
            Box(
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
                                if (com.example.ui.theme.MaterialLookPreference.enabled) {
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
                                        .then(
                                            if (effectiveHazeState != null) {
                                                Modifier.hazeEffect(state = effectiveHazeState, style = HazeMaterials.thin())
                                            } else Modifier
                                        )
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
                                    color = if (com.example.ui.theme.MaterialLookPreference.enabled) MaterialTheme.colorScheme.onSurface else if (isDark) Color.White else Color(0xFF0F172A),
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
                visible = lazyListState.firstVisibleItemIndex > 2,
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
                            if (com.example.ui.theme.MaterialLookPreference.enabled) {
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
                                    .then(
                                        if (effectiveHazeState != null) {
                                            Modifier.hazeEffect(state = effectiveHazeState, style = HazeMaterials.thin())
                                        } else Modifier
                                    )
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

@Composable
private fun GardenPlanningRecordCard(
    entry: GardenPlanningEntry,
    currencyFormat: NumberFormat,
    onViewDetails: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    context: Context,
    isDark: Boolean = isAppInDarkMode(),
    paletteAccent: Color = MaterialTheme.colorScheme.primary,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null
) {
    val initialLetter = entry.farmerName.trim().take(1).uppercase().ifBlank { "F" }
    val avatarBgColor = paletteAccent

    val (statusBadgeBg, statusBadgeText) = when (entry.paymentStatus) {
        "Cancelled" -> Pair(if (isDark) Color(0xFF450A0A) else Color(0xFFFEE2E2), if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626))
        "Fully Paid" -> Pair(
            paletteAccent.copy(alpha = if (isDark) 0.30f else 0.15f),
            if (isDark) paletteAccent.copy(alpha = 0.95f) else paletteAccent
        )
        "Advance Paid" -> Pair(if (isDark) Color(0xFF7C2D12) else Color(0xFFFFEDD5), if (isDark) Color(0xFFFDBA74) else Color(0xFFC2410C))
        else -> Pair(paletteAccent.copy(alpha = if (isDark) 0.25f else 0.12f), paletteAccent)
    }

    val cardShape = appCardShape()

    val cardFillBrush = Brush.verticalGradient(
        if (isDark) listOf(
            paletteAccent.copy(alpha = 0.16f),
            Color(0xFF0F172A).copy(alpha = 0.55f),
            Color(0xFF0F172A).copy(alpha = 0.45f)
        )
        else listOf(
            paletteAccent.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.18f)
        )
    )

    val cardBorderBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.35f else 0.45f),
            paletteAccent.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.15f)
        )
    )

    val isMaterialLookCard = com.example.ui.theme.MaterialLookPreference.enabled
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isMaterialLookCard) {
                    Modifier.material3SoftBlurCard(
                        backdrop = backdrop,
                        shape = cardShape
                    )
                } else if (backdrop != null && isGlassSupported()) {
                    Modifier.recordsLiquidGlass(
                        backdrop = backdrop,
                        shape = cardShape
                    )
                } else {
                    Modifier
                        .shadow(
                            elevation = 4.dp,
                            shape = cardShape,
                            spotColor = Color.Black.copy(alpha = 0.05f),
                            ambientColor = Color.Black.copy(alpha = 0.02f)
                        )
                        .clip(cardShape)
                        .then(
                            if (hazeState != null) {
                                Modifier.hazeEffect(
                                    state = hazeState,
                                    style = HazeStyle(
                                        blurRadius = 12.dp,
                                        tints = listOf(
                                            HazeTint(paletteAccent.copy(alpha = if (isDark) 0.12f else 0.08f))
                                        ),
                                        backgroundColor = Color.Transparent
                                    )
                                )
                            } else Modifier
                        )
                        .background(cardFillBrush, shape = cardShape)
                        .border(BorderStroke(1.dp, cardBorderBrush), shape = cardShape)
                }
            )
            .testTag("garden_record_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Profile Initial Avatar + Farmer Name + Serial Number & Payment Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Profile Avatar with Initial
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(avatarBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initialLetter,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Farmer Name & Serial No
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.farmerName.ifBlank { "Farmer Name Not Specified" },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isMaterialLookCard) MaterialTheme.colorScheme.onSurface else if (isDark) Color.White else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = appSmallShape(),
                            color = if (isMaterialLookCard) MaterialTheme.colorScheme.surfaceContainerHighest else if (isDark) Color(0xFF334155) else Color(0xFFF1F5F9),
                            border = BorderStroke(
                                1.dp,
                                if (isMaterialLookCard) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f) else if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)
                            )
                        ) {
                            Text(
                                text = "#${entry.serialNumber}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMaterialLookCard) MaterialTheme.colorScheme.onSurface else if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (entry.bookingDate.isNotBlank()) {
                            Text(
                                text = "• ${entry.bookingDate}",
                                fontSize = 10.5.sp,
                                color = if (isMaterialLookCard) MaterialTheme.colorScheme.onSurfaceVariant else if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                            )
                        }
                    }
                }

                // Payment Status Badge
                Surface(
                    color = statusBadgeBg,
                    shape = appSmallShape()
                ) {
                    Text(
                        text = entry.paymentStatus.ifBlank { "Pending" },
                        color = statusBadgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            val parsedLines = if (entry.varietyLinesJson.isNotBlank()) com.example.data.parseVarietyLines(entry.varietyLinesJson) else emptyList()
            val isMultiVariety = parsedLines.isNotEmpty()
            val aggregateKanalArea = if (isMultiVariety) parsedLines.sumOf { it.kanalArea } else entry.totalKanalArea
            val aggregateTotalPlants = if (isMultiVariety) parsedLines.sumOf { it.effectiveQuantity } else (entry.totalKanalArea * entry.plantsPerKanal).toInt()
            val formattedBookedPlants = remember(aggregateTotalPlants) {
                NumberFormat.getNumberInstance(Locale("en", "IN")).format(aggregateTotalPlants)
            }
            val isZeroBooked = aggregateTotalPlants <= 0
            val bookedChipBg = if (isZeroBooked) {
                if (isDark) Color(0xFF64748B).copy(alpha = 0.20f) else Color(0xFF64748B).copy(alpha = 0.12f)
            } else {
                paletteAccent.copy(alpha = if (isDark) 0.20f else 0.12f)
            }
            val bookedChipBorder = if (isZeroBooked) {
                Color(0xFF64748B).copy(alpha = 0.30f)
            } else {
                paletteAccent.copy(alpha = 0.30f)
            }
            val bookedChipTextColor = if (isMaterialLookCard) {
                if (isZeroBooked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            } else if (isZeroBooked) {
                if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
            } else {
                if (isDark) Color.White else paletteAccent
            }

            // Address & Contact Info
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val fullBookedText = "Booked: $formattedBookedPlants plants"
                val useShortBookedLabel = maxWidth < 240.dp || (fullBookedText.length > 22 && maxWidth < 280.dp)
                val bookedChipText = if (useShortBookedLabel) {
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = entry.farmerAddress,
                                fontSize = 12.sp,
                                color = if (isMaterialLookCard) MaterialTheme.colorScheme.onSurfaceVariant else if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Surface(
                        shape = appSmallShape(),
                        color = bookedChipBg,
                        border = BorderStroke(1.dp, bookedChipBorder)
                    ) {
                        Text(
                            text = bookedChipText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = bookedChipTextColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (entry.contactNumber.isNotBlank() || entry.trellisCompleted) {
                val isAmoledCard = isAppInAmoledMode()
                val trellisEmerald = if (isDark || isAmoledCard) Color(0xFF34D399) else Color(0xFF047857)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry.contactNumber.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clickable {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${entry.contactNumber}"))
                                    try { context.startActivity(dialIntent) } catch (e: Exception) {}
                                }
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Call,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = entry.contactNumber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (entry.trellisCompleted) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF10B981).copy(alpha = if (isDark || isAmoledCard) 0.18f else 0.14f),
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
                                    fontSize = 11.5.sp,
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

            // Area & Price Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayPlantsPerKanal = if (isMultiVariety && aggregateKanalArea > 0) {
                    Math.round(aggregateTotalPlants / aggregateKanalArea).toInt()
                } else {
                    entry.plantsPerKanal
                }

                val areaAndPlantsText = if (isMultiVariety && aggregateKanalArea <= 0) {
                    "$aggregateTotalPlants Plants"
                } else {
                    "$aggregateKanalArea Kanals • $displayPlantsPerKanal Plants/Kanal"
                }

                Text(
                    text = areaAndPlantsText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isMaterialLookCard) MaterialTheme.colorScheme.onSurface else if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                )

                Text(
                    text = currencyFormat.format(entry.totalCost),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            // Uniform Bottom Action Row: 1. WhatsApp, 2. "View Details", 3. Edit, 4. Delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. WhatsApp Icon (Frosted Glass button)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color(0xFF14532D).copy(alpha = 0.45f), Color(0xFF14532D).copy(alpha = 0.25f))
                                else listOf(Color(0xFF16A34A).copy(alpha = 0.25f), Color(0xFF16A34A).copy(alpha = 0.15f))
                            ),
                            CircleShape
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(Color(0xFF86EFAC).copy(alpha = 0.6f), Color(0xFF16A34A).copy(alpha = 0.25f))
                                )
                            ),
                            CircleShape
                        )
                        .clickable {
                            val cleanPhone = entry.contactNumber.replace("[^0-9]".toRegex(), "")
                            val msg = com.example.data.MessageTemplateRepository.renderTemplate(
                                templateId = "garden_booking_note",
                                data = mapOf(
                                    "farmerName" to entry.farmerName.ifBlank { "Farmer" },
                                    "serialNumber" to entry.serialNumber,
                                    "totalCost" to currencyFormat.format(entry.totalCost),
                                    "paymentStatus" to entry.paymentStatus
                                )
                            )
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(msg)}")
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp",
                        tint = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A),
                        modifier = Modifier.size(17.dp)
                    )
                }

                // 2. 'View Details' pill button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(paletteAccent.copy(alpha = 0.25f), Color(0xFF0F172A).copy(alpha = 0.50f))
                                else listOf(paletteAccent.copy(alpha = 0.15f), Color.White.copy(alpha = 0.25f))
                            ),
                            RoundedCornerShape(percent = 50)
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.35f else 0.45f),
                                        paletteAccent.copy(alpha = 0.20f),
                                        Color.White.copy(alpha = 0.15f)
                                    )
                                )
                            ),
                            RoundedCornerShape(percent = 50)
                        )
                        .clickable { onViewDetails() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "View Details",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = paletteAccent
                    )
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Default.KeyboardArrowRight,
                        contentDescription = "View Details",
                        tint = paletteAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // 3. Edit Icon (Frosted Glass button)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.08f))
                                else listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.15f))
                            ),
                            CircleShape
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.15f))
                                )
                            ),
                            CircleShape
                        )
                        .clickable { onEdit() },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Record",
                        tint = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                        modifier = Modifier.size(17.dp)
                    )
                }

                // 4. Delete Icon (Frosted Glass button)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color(0xFF451A1A).copy(alpha = 0.45f), Color(0xFF451A1A).copy(alpha = 0.25f))
                                else listOf(Color(0xFFDC2626).copy(alpha = 0.25f), Color(0xFFDC2626).copy(alpha = 0.15f))
                            ),
                            CircleShape
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFECDD3).copy(alpha = 0.6f), Color(0xFFDC2626).copy(alpha = 0.25f))
                                )
                            ),
                            CircleShape
                        )
                        .clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Record",
                        tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                        modifier = Modifier.size(17.dp)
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

                // 2. Farmer Header Card (Profile Avatar in Theme Color + Category + Name in bold + Phone + Address)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bookingDetailLiquidGlass(
                            backdrop = detailAmbientBackdrop,
                            shape = appCardShape()
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Profile Avatar
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(paletteAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentEntry.farmerName.trim().take(1).uppercase().ifBlank { "F" },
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
                                color = paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.26f else 0.16f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, paletteAccent.copy(alpha = 0.40f))
                            ) {
                                Text(
                                    text = "Garden Planning",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionTitleColor,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = currentEntry.farmerName.ifBlank { "Farmer Name" },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = detailValueColor
                            )
                            if (currentEntry.contactNumber.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.clickable {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${currentEntry.contactNumber}"))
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
                                        text = currentEntry.contactNumber,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = detailValueColor
                                    )
                                }
                            }
                            Text(
                                text = "Address: ${currentEntry.farmerAddress.ifBlank { "Not specified" }}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = detailLabelColor
                            )
                        }
                    }
                }

                // 3. Specifications List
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
                        DetailRowItem(label = "Category", value = "Garden Planning", isDark = isDark)
                        if (aggregateKanalArea > 0) {
                            DetailRowItem(label = "Total Area", value = "$aggregateKanalArea Kanals", isDark = isDark)
                        }
                        if (!isMultiVariety && currentEntry.plantsPerKanal > 0) {
                            DetailRowItem(label = "Plants per Kanal", value = "${currentEntry.plantsPerKanal} Plants/Kanal", isDark = isDark)
                        }
                        DetailRowItem(label = "Total Calculated Plants", value = "$totalPlants Plants", isDark = isDark)
                        if (currentEntry.costPerPlant > 0) {
                            DetailRowItem(label = "Rate / Unit Price", value = "₹${currentEntry.costPerPlant.toInt()}", isDark = isDark)
                        }
                        DetailRowItem(label = "Plant Origin", value = currentEntry.plantOrigin.ifBlank { "Local Plants" }, isDark = isDark)

                        val entryVarietyLines = parseVarietyLines(currentEntry.varietyLinesJson)
                        if (entryVarietyLines.isNotEmpty()) {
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
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Booked Varieties Breakdown (${entryVarietyLines.size})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = sectionTitleColor
                                    )
                                    entryVarietyLines.forEachIndexed { idx, vl ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${idx + 1}. ${vl.variety.ifBlank { "Variety" }}${if (vl.rootstock.isNotBlank()) " (${vl.rootstock})" else ""}${if (vl.feathers.isNotBlank()) " [${vl.feathers}]" else ""}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = detailValueColor
                                                )
                                                Text(
                                                    text = "${vl.quantity} Plants @ ₹${vl.unitPrice.toInt()}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = detailLabelColor
                                                )
                                            }
                                            Text(
                                                text = "₹${(vl.quantity * vl.unitPrice).toInt()}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = sectionTitleColor
                                            )
                                        }
                                        if (idx < entryVarietyLines.size - 1) {
                                            HorizontalDivider(color = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0), thickness = 0.5.dp)
                                        }
                                    }
                                }
                            }
                        } else {
                            if (currentEntry.plantVariety.isNotBlank()) {
                                DetailRowItem(label = "Plant Variety", value = currentEntry.plantVariety, isDark = isDark)
                            }
                            if (currentEntry.rootStock.isNotBlank()) {
                                DetailRowItem(label = "Rootstock Variety", value = currentEntry.rootStock, isDark = isDark)
                            }
                            if (currentEntry.feathers.isNotBlank()) {
                                DetailRowItem(label = "Feathers", value = if (currentEntry.feathers.all { it.isDigit() }) "${currentEntry.feathers} branches" else currentEntry.feathers, isDark = isDark)
                            }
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
                        DetailRowItem(label = "Booking Date", value = currentEntry.bookingDate.ifBlank { todayStr }, isDark = isDark)
                        DetailRowItem(label = "Expected Delivery", value = currentEntry.expectedDelivery.ifBlank { "Not set" }, isDark = isDark)
                        if (currentEntry.notes.isNotBlank()) {
                            DetailRowItem(label = "Orchard / Notes", value = currentEntry.notes, isDark = isDark)
                        }
                    }
                }

                // 3B. Site Trellis Work Status Card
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
                            text = "Site Trellis Work",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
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

                // 4. Installment Payment Tracking Section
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
                                    tint = paletteAccent,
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
                                remainingBalance <= 0.01 -> "Fully Paid" to paletteAccent
                                totalPaidSoFar > 0 -> "Advance Paid" to Color(0xFFE65100)
                                else -> "Pending" to paletteAccent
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

                        // Summary Box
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
                                HorizontalDivider(color = if (isDarkOrAmoled) Color(0xFF334155) else Color(0xFFCBD5E1), thickness = 0.5.dp)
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
                                color = MaterialTheme.colorScheme.primary
                            )

                            OutlinedTextField(
                                value = newAmountText,
                                onValueChange = { newAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("New Payment Amount (₹)") },
                                placeholder = { Text("e.g. 1000") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = appInputShape(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                    unfocusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                    focusedTextColor = if (isDark) Color.White else Color.Black,
                                    unfocusedTextColor = if (isDark) Color.White else Color.Black,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                    cursorColor = MaterialTheme.colorScheme.primary
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = dateTFV,
                                    onValueChange = { dateTFV = it },
                                    label = { Text("Payment Date") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = appInputShape(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                        unfocusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                        focusedTextColor = if (isDark) Color.White else Color.Black,
                                        unfocusedTextColor = if (isDark) Color.White else Color.Black,
                                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                                        unfocusedLabelColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                        cursorColor = MaterialTheme.colorScheme.primary
                                    )
                                )

                                OutlinedTextField(
                                    value = modeNoteText,
                                    onValueChange = { modeNoteText = capitalizeWordsNaturally(it) },
                                    label = { Text("Mode / Note") },
                                    singleLine = true,
                                    keyboardOptions = AppDefaultWordKeyboardOptions,
                                    modifier = Modifier.weight(1f),
                                    shape = appInputShape(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                        unfocusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                        focusedTextColor = if (isDark) Color.White else Color.Black,
                                        unfocusedTextColor = if (isDark) Color.White else Color.Black,
                                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                                        unfocusedLabelColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                        cursorColor = MaterialTheme.colorScheme.primary
                                    )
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
                                    .height(48.dp),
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
                                                            text = if (inst.note.isNotBlank()) inst.note else inst.paymentMode,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDarkOrAmoled) Color(0xFF86EFAC) else Color(0xFF15803D),
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "Date: ${inst.date.ifBlank { todayStr }} • ${inst.paymentMode}",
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

                Spacer(modifier = Modifier.height(8.dp))

                // 5. Bottom Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val generatedRecordMsg = generateGardenMessageForEntry(currentEntry, selectedTemplate)

                    // Message Preview Section with Select Template Dropdown
                    MessagePreviewComponent(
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
                            OutlinedButton(
                                onClick = {
                                    showTrackingWaConfirm = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(26.dp),
                                border = BorderStroke(1.5.dp, Color(0xFF25D366)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xFF25D366).copy(alpha = 0.14f),
                                    contentColor = Color(0xFF25D366)
                                )
                            ) {
                                ThemedIcon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF25D366))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Send Tracking Details on WhatsApp", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF25D366))
                            }

                            // Button 5: Cancel Booking (Visible only when booking is not cancelled)
                            if (!currentEntry.paymentStatus.equals("Cancelled", ignoreCase = true)) {
                                OutlinedButton(
                                    onClick = {
                                        showCancelConfirm = true
                                    },
                                    enabled = !isCancelling,
                                    modifier = Modifier
                                        .fillMaxWidth()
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
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Cancelling...", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    } else {
                                        ThemedIcon(imageVector = Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Cancel Booking", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val totalPlants = (entry.totalKanalArea * entry.plantsPerKanal).toInt()
    val farmer = entry.farmerName.ifBlank { "Valued Farmer" }

    return when (template) {
        "Booking Confirmation" -> {
            "Dear $farmer,\nThank you for booking Garden Planning with The Streets of Kashmir.\n\n" +
                    "📋 Booking Serial: #${entry.serialNumber}\n" +
                    "📅 Date: ${entry.bookingDate}\n" +
                    "📐 Garden Area: ${entry.totalKanalArea} Kanals ($totalPlants Plants)\n" +
                    "💰 Total Cost: ${currencyFormat.format(entry.totalCost)}\n" +
                    "💳 Status: ${entry.paymentStatus}\n" +
                    "🚚 Expected Delivery: ${entry.expectedDelivery}\n\n" +
                    "For queries, contact us at +91 9876543210."
        }
        "Payment Received Receipt" -> {
            "OFFICIAL PAYMENT RECEIPT\n\n" +
                    "Received from: $farmer\n" +
                    "Serial No: #${entry.serialNumber}\n" +
                    "Service: Garden Planning (${entry.totalKanalArea} Kanals)\n" +
                    "Total Cost: ${currencyFormat.format(entry.totalCost)}\n" +
                    "Amount Paid: ${currencyFormat.format(entry.amountPaid)}\n" +
                    "Remaining Balance: ${currencyFormat.format(entry.remainingBalance)}\n" +
                    "Status: ${entry.paymentStatus}\n\n" +
                    "Bank Account: 0018010100007537 (IFSC: JAKA0SHOPAN)\n" +
                    "UPI ID: streetsofkashmir@upi\n" +
                    "The Streets of Kashmir"
        }
        "Delivery Schedule Reminder" -> {
            "Dear $farmer,\nYour Garden Planning delivery (#${entry.serialNumber}) is scheduled for ${entry.expectedDelivery}.\n" +
                    "Total Plants: $totalPlants (${entry.totalKanalArea} Kanals)\n" +
                    "Remaining Balance: ${currencyFormat.format(entry.remainingBalance)}\n\n" +
                    "Please ensure site readiness. - The Streets of Kashmir"
        }
        "Balance Due Notice" -> {
            "PAYMENT REMINDER\n\n" +
                    "Dear $farmer,\nRegarding your Garden Planning booking (#${entry.serialNumber}):\n" +
                    "Total Cost: ${currencyFormat.format(entry.totalCost)}\n" +
                    "Amount Paid: ${currencyFormat.format(entry.amountPaid)}\n" +
                    "Outstanding Balance: ${currencyFormat.format(entry.remainingBalance)}\n\n" +
                    "Pay via UPI: streetsofkashmir@upi or Bank Account: 0018010100007537 (IFSC: JAKA0SHOPAN).\n" +
                    "The Streets of Kashmir"
        }
        else -> "Dear $farmer, your Garden Planning booking details: Serial #${entry.serialNumber}, Total: ${currencyFormat.format(entry.totalCost)}, Paid: ${currencyFormat.format(entry.amountPaid)}."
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
    val kanalFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "${kanalFormat.format(totalKanal)} Kanal"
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
    val numberFmt = NumberFormat.getNumberInstance(Locale("en", "IN"))
    val kanalSubtitle = remember(totalKanal) { formatGardenTotalKanal(totalKanal) }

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
                value = "₹${numberFmt.format(totalPayment.toLong())}",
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
                value = "₹${numberFmt.format(receivedPayment.toLong())}",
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
                value = "₹${numberFmt.format(pendingPayment.toLong())}",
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
                value = "${numberFmt.format(totalQuantity)} Plants",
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
