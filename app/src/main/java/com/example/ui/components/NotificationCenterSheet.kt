package com.example.ui.components

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ui.animation.iosSheetUpwardRubberBand
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppNotification
import com.example.notifications.NotificationHelper
import com.example.ui.animation.SwipeRevealActionRow
import com.example.ui.animation.expressiveExpand
import com.example.ui.animation.statePulse
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val FILTER_ALL = 0
private const val FILTER_UNREAD = 1
private const val FILTER_BOOKINGS = 2
private const val FILTER_REMINDERS = 3
private const val FILTER_SYSTEM = 4

private data class OrchardReminderPreset(
    val label: String,
    val title: String,
    val message: String
)

private val ORCHARD_REMINDER_PRESETS = listOf(
    OrchardReminderPreset(
        label = "Payment Follow-up",
        title = "Payment Follow-up",
        message = "Follow up on pending balance payment with the farmer."
    ),
    OrchardReminderPreset(
        label = "Plant Delivery",
        title = "Plant Delivery Check",
        message = "Confirm variety count, rootstock quality, and delivery vehicle."
    ),
    OrchardReminderPreset(
        label = "Site Visit",
        title = "Orchard Site Visit",
        message = "Inspect spacing, soil moisture, and layout marking at the site."
    ),
    OrchardReminderPreset(
        label = "Spray / Trellis",
        title = "Spray / Trellis Schedule",
        message = "Review spray schedule, wires, and trellis anchor maintenance."
    )
)

private val EmeraldAccent = Color(0xFF10B981)
private val AmberAccent = Color(0xFFF59E0B)
private val SlateAccent = Color(0xFF64748B)
private val DangerAccent = Color(0xFFEF4444)

private fun isBookingType(type: String): Boolean {
    val t = type.uppercase(Locale.ROOT)
    return t == "BOOKING" || t == "GARDEN"
}

private fun isReminderType(type: String): Boolean {
    val t = type.uppercase(Locale.ROOT)
    return t == "REMINDER" || t == "TASK"
}

private fun isSystemType(type: String): Boolean = !isBookingType(type) && !isReminderType(type)

private fun dateBucketLabel(timestamp: Long, nowMillis: Long): String {
    val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val calItem = Calendar.getInstance().apply { timeInMillis = timestamp }

    val startOfToday = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val startOfYesterday = startOfToday - 86_400_000L
    val startOfWeek = startOfToday - 6 * 86_400_000L

    return when {
        calItem.get(Calendar.YEAR) == calNow.get(Calendar.YEAR) &&
            calItem.get(Calendar.DAY_OF_YEAR) == calNow.get(Calendar.DAY_OF_YEAR) -> "TODAY"
        timestamp >= startOfYesterday && timestamp < startOfToday -> "YESTERDAY"
        timestamp >= startOfWeek && timestamp < startOfYesterday -> "THIS WEEK"
        else -> "EARLIER"
    }
}

private val TIME_FMT_LOCAL: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("h:mm a", Locale.getDefault())
}
private val DAY_FMT_LOCAL: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("d MMM · h:mm a", Locale.getDefault())
}

private fun formatRelativeTime(timestamp: Long, nowMillis: Long): String {
    val diffMs = (nowMillis - timestamp).coerceAtLeast(0L)
    val diffMin = diffMs / 60_000L
    val diffHr = diffMin / 60L

    val startOfToday = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val startOfYesterday = startOfToday - 86_400_000L

    val timeFmt = TIME_FMT_LOCAL.get()!!
    val dayFmt = DAY_FMT_LOCAL.get()!!

    return when {
        timestamp > nowMillis -> "Scheduled · ${dayFmt.format(Date(timestamp))}"
        diffMin < 1L -> "Just now"
        diffMin < 60L -> "${diffMin}m ago"
        diffHr < 24L && timestamp >= startOfToday -> "${diffHr}h ago"
        timestamp >= startOfYesterday && timestamp < startOfToday -> "Yesterday · ${timeFmt.format(Date(timestamp))}"
        else -> dayFmt.format(Date(timestamp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterSheet(
    notifications: List<AppNotification>,
    unreadCount: Int,
    onDismiss: () -> Unit,
    onMarkAsRead: (Long) -> Unit,
    onMarkAllAsRead: () -> Unit,
    onDeleteNotification: (Long) -> Unit,
    onClearAll: () -> Unit,
    onScheduleReminder: (title: String, message: String, triggerAtMillis: Long) -> Unit,
    onClearRead: () -> Unit = {},
    onUndoDelete: (AppNotification) -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
    }

    var selectedFilterTab by remember { mutableIntStateOf(FILTER_ALL) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedIds by remember { mutableStateOf(setOf<Long>()) }
    var showCreateReminderDialog by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }
    var pendingUndoNotification by remember { mutableStateOf<AppNotification?>(null) }

    LaunchedEffect(pendingUndoNotification?.id) {
        if (pendingUndoNotification != null) {
            delay(4000L)
            pendingUndoNotification = null
        }
    }

    val bookingCount = remember(notifications) { notifications.count { isBookingType(it.type) } }
    val reminderCount = remember(notifications) { notifications.count { isReminderType(it.type) } }
    val systemCount = remember(notifications) { notifications.count { isSystemType(it.type) } }
    val readCount = remember(notifications) { notifications.count { it.isRead } }

    val filterTabs = remember(notifications.size, unreadCount, bookingCount, reminderCount, systemCount) {
        listOf(
            "All (${notifications.size})",
            "Unread ($unreadCount)",
            "Bookings ($bookingCount)",
            "Reminders ($reminderCount)",
            "System ($systemCount)"
        )
    }

    val filteredNotifications = remember(notifications, selectedFilterTab, searchQuery) {
        val byTab = when (selectedFilterTab) {
            FILTER_UNREAD -> notifications.filter { !it.isRead }
            FILTER_BOOKINGS -> notifications.filter { isBookingType(it.type) }
            FILTER_REMINDERS -> notifications.filter { isReminderType(it.type) }
            FILTER_SYSTEM -> notifications.filter { isSystemType(it.type) }
            else -> notifications
        }
        val q = searchQuery.trim()
        val bySearch = if (q.isEmpty()) {
            byTab
        } else {
            byTab.filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                    item.message.contains(q, ignoreCase = true) ||
                    item.type.contains(q, ignoreCase = true)
            }
        }
        bySearch.sortedByDescending { it.timestamp }
    }

    val groupedNotifications = remember(filteredNotifications) {
        val nowMillis = System.currentTimeMillis()
        val order = listOf("TODAY", "YESTERDAY", "THIS WEEK", "EARLIER")
        val grouped = filteredNotifications.groupBy { dateBucketLabel(it.timestamp, nowMillis) }
        order.mapNotNull { label ->
            val items = grouped[label]
            if (items.isNullOrEmpty()) null else label to items
        }
    }

    val sheetShape = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val notifIsDark = isAppInDarkMode()
    val notifIsAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val isNotifGlassActive = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NOTIFICATION_CENTER) &&
        isGlassSupported()

    val sheetBaseBg = when {
        notifIsAmoled -> Color.Black
        else -> MaterialTheme.colorScheme.background
    }

    val handleDeleteWithUndo: (AppNotification) -> Unit = { item ->
        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
        pendingUndoNotification = item
        onDeleteNotification(item.id)
    }

    LiquidGlassBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = false,
        applyNavigationBarsPadding = false,
        fallbackContainerColor = sheetBaseBg,
        area = LiquidGlassArea.NOTIFICATION_CENTER
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .iosSheetUpwardRubberBand()
                .clip(sheetShape)
                .then(
                    if (!isNotifGlassActive) {
                        Modifier
                            .background(sheetBaseBg, sheetShape)
                            .border(
                                width = 1.dp,
                                color = when {
                                    notifIsAmoled -> Color.White.copy(alpha = 0.10f)
                                    notifIsDark -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                },
                                shape = sheetShape
                            )
                    } else {
                        Modifier
                    }
                )
        ) {

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Sleek Drag Handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(LocalLiquidSheetDragModifier.current)
                        .padding(top = 10.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = if (notifIsDark) 0.38f else 0.28f
                                )
                            )
                    )
                }

                // Executive Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("close_notification_center_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (notifIsDark) 0.45f else 0.7f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(modifier = Modifier.size(42.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-1).dp, y = 1.dp)
                                    .statePulse(enabled = unreadCount > 0)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(sheetBaseBg)
                                    .padding(1.5.dp)
                                    .clip(CircleShape)
                                    .background(DangerAccent)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Notification Center",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (unreadCount > 0) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "$unreadCount new",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Alerts, bookings & reminders",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Search Toggle
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                            if (isSearchOpen) {
                                searchQuery = ""
                                isSearchOpen = false
                            } else {
                                isSearchOpen = true
                            }
                        },
                        modifier = Modifier.testTag("notification_search_toggle_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSearchOpen) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (notifIsDark) 0.45f else 0.7f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = if (isSearchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = if (isSearchOpen) "Close search" else "Search notifications",
                                tint = if (isSearchOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Quick Add Reminder Pill Icon
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showCreateReminderDialog = true
                        },
                        modifier = Modifier.testTag("schedule_reminder_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.AddAlert,
                                contentDescription = "Schedule reminder",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                }

                // Inline Search Bar
                AnimatedVisibility(
                    visible = isSearchOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val searchShape = appInputShape()
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search title, message, farmer or serial...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = searchShape,
                        colors = elevatedInputFieldColors(accentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("notification_search_input")
                    )
                }

                // Permission Banner (Android 13+)
                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = if (notifIsDark) 0.45f else 0.90f),
                        shape = appMediumShape(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.NotificationsOff,
                                    contentDescription = "Notifications blocked",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Notifications paused",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "Enable alerts for reminders & booking updates.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                    lineHeight = 14.sp
                                )
                            }
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Enable", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 3-Tile Tappable Mini Stats Strip (hidden during active search)
                AnimatedVisibility(
                    visible = searchQuery.isBlank(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatTile(
                            label = "Unread",
                            count = unreadCount,
                            accent = MaterialTheme.colorScheme.primary,
                            selected = selectedFilterTab == FILTER_UNREAD,
                                                        isGlassMode = isNotifGlassActive,
                            isDark = notifIsDark,
                            isAmoled = notifIsAmoled,
                            pulseDot = unreadCount > 0,
                            onClick = {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                selectedFilterTab = if (selectedFilterTab == FILTER_UNREAD) FILTER_ALL else FILTER_UNREAD
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_stat_unread")
                        )
                        SummaryStatTile(
                            label = "Bookings",
                            count = bookingCount,
                            accent = EmeraldAccent,
                            selected = selectedFilterTab == FILTER_BOOKINGS,
                                                        isGlassMode = isNotifGlassActive,
                            isDark = notifIsDark,
                            isAmoled = notifIsAmoled,
                            onClick = {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                selectedFilterTab = if (selectedFilterTab == FILTER_BOOKINGS) FILTER_ALL else FILTER_BOOKINGS
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_stat_bookings")
                        )
                        SummaryStatTile(
                            label = "Reminders",
                            count = reminderCount,
                            accent = AmberAccent,
                            selected = selectedFilterTab == FILTER_REMINDERS,
                                                        isGlassMode = isNotifGlassActive,
                            isDark = notifIsDark,
                            isAmoled = notifIsAmoled,
                            onClick = {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                selectedFilterTab = if (selectedFilterTab == FILTER_REMINDERS) FILTER_ALL else FILTER_REMINDERS
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_stat_reminders")
                        )
                    }
                }

                // Horizontally Scrollable Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filterTabs.forEachIndexed { index, label ->
                        val isSelected = selectedFilterTab == index
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else if (isNotifGlassActive) {
                                when {
                                    notifIsAmoled -> Color(0xFF14171F).copy(alpha = 0.56f)
                                    notifIsDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.52f)
                                    else -> Color.White.copy(alpha = 0.50f)
                                }
                            } else {
                                when {
                                    notifIsAmoled -> Color(0xFF18181B)
                                    notifIsDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                }
                            },
                            shape = CircleShape,
                            border = if (isSelected) null else BorderStroke(
                                width = if (isNotifGlassActive) 0.85.dp else 1.dp,
                                color = if (isNotifGlassActive) {
                                    Color.White.copy(alpha = if (notifIsDark || notifIsAmoled) 0.18f else 0.70f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (notifIsDark) 0.35f else 0.55f)
                                }
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    selectedFilterTab = index
                                }
                                .testTag("notification_filter_chip_$index")
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Compact Bulk Action Row
                if (notifications.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (unreadCount > 0) {
                            BulkActionPill(
                                label = "Mark all read",
                                icon = Icons.Rounded.DoneAll,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (notifIsDark) 0.45f else 0.7f),
                                onClick = {
                                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                    onMarkAllAsRead()
                                },
                                modifier = Modifier.testTag("mark_all_read_button")
                            )
                        }
                        if (readCount > 0) {
                            BulkActionPill(
                                label = "Clear read",
                                icon = Icons.Rounded.DeleteSweep,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (notifIsDark) 0.45f else 0.7f),
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onClearRead()
                                },
                                modifier = Modifier.testTag("clear_read_notifications_button")
                            )
                        }
                        BulkActionPill(
                            label = "Clear all",
                            icon = Icons.Rounded.Delete,
                            tint = DangerAccent,
                            containerColor = DangerAccent.copy(alpha = if (notifIsDark) 0.18f else 0.10f),
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                showClearAllConfirm = true
                            },
                            modifier = Modifier.testTag("clear_all_notifications_button")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Main Content + Floating Undo Banner Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (filteredNotifications.isEmpty()) {
                        NotificationEmptyState(
                            selectedFilterTab = selectedFilterTab,
                            searchQuery = searchQuery,
                            onCreateReminder = { showCreateReminderDialog = true },
                            onClearSearch = { searchQuery = "" }
                        )
                    } else {
                        val nowMillis = remember(filteredNotifications.size) { System.currentTimeMillis() }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = (if (pendingUndoNotification != null) 84.dp else 20.dp) + navBarBottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            groupedNotifications.forEach { (bucket, itemsInBucket) ->
                                item(key = "header_$bucket", contentType = "date_header") {
                                    Text(
                                        text = "$bucket · ${itemsInBucket.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
                                    )
                                }
                                items(
                                    items = itemsInBucket,
                                    key = { it.id },
                                    contentType = { "notification_card" }
                                ) { notification ->
                                    val isExpanded = notification.id in expandedIds
                                    NotificationCardItem(
                                        notification = notification,
                                        nowMillis = nowMillis,
                                        isExpanded = isExpanded,
                                                                                isGlassMode = isNotifGlassActive,
                                        isDark = notifIsDark,
                                        isAmoled = notifIsAmoled,
                                        onToggleExpand = {
                                            haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                                            if (!notification.isRead) {
                                                onMarkAsRead(notification.id)
                                            }
                                            expandedIds = if (isExpanded) {
                                                expandedIds - notification.id
                                            } else {
                                                expandedIds + notification.id
                                            }
                                        },
                                        onMarkAsRead = {
                                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                            onMarkAsRead(notification.id)
                                        },
                                        onDelete = { handleDeleteWithUndo(notification) },
                                        onCopy = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText(
                                                notification.title,
                                                "${notification.title}\n${notification.message}"
                                            )
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied notification", Toast.LENGTH_SHORT).show()
                                        },
                                        onShare = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            shareTextPlain(
                                                context = context,
                                                title = notification.title,
                                                text = "${notification.title}\n${notification.message}"
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Floating Undo Banner
                    androidx.compose.animation.AnimatedVisibility(
                        visible = pendingUndoNotification != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 14.dp,
                                bottom = 14.dp + navBarBottomPadding
                            )
                    ) {
                        val undone = pendingUndoNotification
                        if (undone != null) {
                            Surface(
                                color = if (notifIsDark) Color(0xFF27272A) else Color(0xFF1F2937),
                                shape = appMediumShape(),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("undo_delete_notification_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Notification deleted",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                            onUndoDelete(undone)
                                            pendingUndoNotification = null
                                        },
                                        modifier = Modifier.testTag("undo_delete_notification_button")
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Undo,
                                            contentDescription = null,
                                            tint = EmeraldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "UNDO",
                                            color = EmeraldAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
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

    // Clear All Confirmation Dialog
    if (showClearAllConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = {
                Text(
                    text = "Clear all notifications?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "This removes all ${notifications.size} notifications from your Notification Center.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.SUCCESS_AND_ALERTS)
                        showClearAllConfirm = false
                        pendingUndoNotification = null
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerAccent,
                        contentColor = Color.White
                    ),
                    shape = CircleShape,
                    modifier = Modifier.testTag("confirm_clear_all_notifications_button")
                ) {
                    Text("Clear All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    // Upgraded Quick Reminder Scheduler Dialog
    if (showCreateReminderDialog) {
        QuickReminderSchedulerDialog(
            onDismiss = { showCreateReminderDialog = false },
            onSchedule = { title, message, triggerAtMillis ->
                onScheduleReminder(title, message, triggerAtMillis)
                showCreateReminderDialog = false
            }
        )
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    count: Int,
    accent: Color,
    selected: Boolean,
        isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pulseDot: Boolean = false,
    isGlassMode: Boolean = false
) {
    val shape = appMediumShape()
    Box(
        modifier = modifier
            .then(
                if (isGlassMode) {
                    val glassFill = when {
                        isAmoled -> Color(0xFF14171F).copy(alpha = 0.56f)
                        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.52f)
                        else -> Color.White.copy(alpha = 0.50f)
                    }
                    val glassBorder = if (selected) accent else Color.White.copy(alpha = if (isDark || isAmoled) 0.18f else 0.70f)
                    val borderWidth = if (selected) 1.6.dp else 0.85.dp
                    Modifier
                        .background(glassFill, shape)
                        .border(borderWidth, glassBorder, shape)
                } else {
                    Modifier.recordsCardSurface(
                                                shape = shape,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        activeBorderColor = if (selected) accent else null,
                        activeBorderWidthDp = 1.6f
                    )
                }
            )
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = count.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected || count > 0) accent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .statePulse(enabled = pulseDot)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (selected) 1f else if (count > 0) 0.7f else 0.25f))
            )
        }
    }
}

@Composable
private fun BulkActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = CircleShape,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationCardItem(
    notification: AppNotification,
    nowMillis: Long,
    isExpanded: Boolean,
        isDark: Boolean,
    isAmoled: Boolean,
    onToggleExpand: () -> Unit,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    isGlassMode: Boolean = false
) {
    val cardShape = appCardShape()
    val relativeTime = remember(notification.timestamp, nowMillis) {
        formatRelativeTime(notification.timestamp, nowMillis)
    }

    val typeUpper = notification.type.uppercase(Locale.ROOT)
    val icon: ImageVector
    val badgeBg: Color
    val badgeTint: Color
    val typeLabel: String

    when {
        typeUpper == "BOOKING" || typeUpper == "GARDEN" -> {
            icon = Icons.Rounded.LocalFlorist
            badgeBg = EmeraldAccent.copy(alpha = if (isDark) 0.22f else 0.14f)
            badgeTint = EmeraldAccent
            typeLabel = if (typeUpper == "GARDEN") "Garden" else "Booking"
        }
        typeUpper == "REMINDER" || typeUpper == "TASK" -> {
            icon = Icons.Rounded.Alarm
            badgeBg = AmberAccent.copy(alpha = if (isDark) 0.22f else 0.15f)
            badgeTint = if (isDark) AmberAccent else Color(0xFFD97706)
            typeLabel = "Reminder"
        }
        typeUpper == "INVENTORY" || typeUpper == "STOCK" -> {
            icon = Icons.Rounded.Layers
            badgeBg = DangerAccent.copy(alpha = if (isDark) 0.22f else 0.12f)
            badgeTint = DangerAccent
            typeLabel = "Inventory"
        }
        typeUpper == "ALERT" || typeUpper == "URGENT" || typeUpper == "OVERDUE" -> {
            icon = Icons.Rounded.NotificationsActive
            badgeBg = DangerAccent.copy(alpha = if (isDark) 0.26f else 0.15f)
            badgeTint = DangerAccent
            typeLabel = "Alert"
        }
        else -> {
            icon = Icons.Rounded.Info
            badgeBg = SlateAccent.copy(alpha = if (isDark) 0.26f else 0.14f)
            badgeTint = if (isDark) Color(0xFFCBD5E1) else SlateAccent
            typeLabel = "System"
        }
    }

    val primaryAccent = MaterialTheme.colorScheme.primary
    SwipeRevealActionRow(
        startActionColor = if (!notification.isRead) EmeraldAccent else SlateAccent,
        endActionColor = DangerAccent,
        startActionContent = { _ ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Mark read",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (!notification.isRead) "Read" else "Done",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        },
        endActionContent = { _ ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Delete",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                ThemedIcon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        onSwipeStartToEnd = {
            if (!notification.isRead) {
                onMarkAsRead()
            }
        },
        onSwipeEndToStart = onDelete
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .expressiveExpand()
                .then(
                    if (isGlassMode) {
                        val glassFill = when {
                            isAmoled -> Color(0xFF14171F).copy(alpha = 0.56f)
                            isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.52f)
                            else -> Color.White.copy(alpha = 0.50f)
                        }
                        val glassBorder = if (!notification.isRead) {
                            primaryAccent.copy(alpha = if (isDark || isAmoled) 0.46f else 0.34f)
                        } else {
                            Color.White.copy(alpha = if (isDark || isAmoled) 0.18f else 0.70f)
                        }
                        val borderWidth = if (!notification.isRead) 1.dp else 0.85.dp
                        Modifier
                            .background(glassFill, cardShape)
                            .border(borderWidth, glassBorder, cardShape)
                    } else {
                        Modifier.recordsCardSurface(
                                                        shape = cardShape,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            activeBorderColor = if (!notification.isRead) primaryAccent.copy(alpha = if (isDark) 0.35f else 0.24f) else null,
                            activeBorderWidthDp = 1f
                        )
                    }
                )
                .clip(cardShape)
                .drawBehind {
                    if (!notification.isRead) {
                        val barWidthPx = 3.5.dp.toPx()
                        drawLine(
                            color = primaryAccent,
                            start = Offset(barWidthPx / 2f, 0f),
                            end = Offset(barWidthPx / 2f, size.height),
                            strokeWidth = barWidthPx
                        )
                    }
                }
                .clickable(onClick = onToggleExpand)
                .testTag("notification_item_${notification.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Category Icon Badge
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = icon,
                            contentDescription = typeLabel,
                            tint = badgeTint,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Content Column
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = notification.title,
                                fontWeight = if (!notification.isRead) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (!notification.isRead) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                },
                                maxLines = if (isExpanded) 3 else 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            ThemedIcon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = notification.message,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Timestamp + Category Pill + Unread Dot
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!notification.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(primaryAccent)
                                )
                            }
                            Text(
                                text = relativeTime,
                                fontSize = 11.sp,
                                fontWeight = if (!notification.isRead) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (!notification.isRead) {
                                    primaryAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                },
                                maxLines = 1
                            )
                            Text(
                                text = "·",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = typeLabel,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = badgeTint,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Expandable Micro-Action Row
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.25f else 0.45f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MicroActionChip(
                                label = "Copy Text",
                                icon = Icons.Rounded.ContentCopy,
                                tint = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.7f),
                                onClick = onCopy,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("copy_notification_button_${notification.id}")
                            )
                            MicroActionChip(
                                label = "Share",
                                icon = Icons.Rounded.Share,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.65f),
                                onClick = onShare,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_notification_button_${notification.id}")
                            )
                            MicroActionChip(
                                label = "Delete",
                                icon = Icons.Rounded.Delete,
                                tint = DangerAccent,
                                containerColor = DangerAccent.copy(alpha = if (isDark) 0.18f else 0.10f),
                                onClick = onDelete,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("delete_notification_button_${notification.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MicroActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = appSmallShape()
    Surface(
        color = containerColor,
        shape = shape,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NotificationEmptyState(
    selectedFilterTab: Int,
    searchQuery: String,
    onCreateReminder: () -> Unit,
    onClearSearch: () -> Unit
) {
    val hasSearch = searchQuery.isNotBlank()
    val icon: ImageVector
    val title: String
    val subtitle: String

    when {
        hasSearch -> {
            icon = Icons.Rounded.Search
            title = "No matches for \"$searchQuery\""
            subtitle = "Try a different keyword or switch back to All."
        }
        selectedFilterTab == FILTER_UNREAD -> {
            icon = Icons.Rounded.DoneAll
            title = "You're all caught up!"
            subtitle = "No unread notifications right now."
        }
        selectedFilterTab == FILTER_BOOKINGS -> {
            icon = Icons.Rounded.LocalFlorist
            title = "No booking updates yet"
            subtitle = "New crop and garden planning bookings will appear here."
        }
        selectedFilterTab == FILTER_REMINDERS -> {
            icon = Icons.Rounded.Alarm
            title = "No reminders yet"
            subtitle = "Schedule orchard visits, payment follow-ups, or deliveries."
        }
        selectedFilterTab == FILTER_SYSTEM -> {
            icon = Icons.Rounded.Info
            title = "No system updates"
            subtitle = "Backup, inventory, and app alerts will appear here."
        }
        else -> {
            icon = Icons.Rounded.NotificationsNone
            title = "No notifications yet"
            subtitle = "Bookings, alerts, and scheduled reminders will show up here."
        }
    }

    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 32.dp, end = 32.dp, bottom = navBarBottomPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            if (hasSearch) {
                OutlinedButton(
                    onClick = onClearSearch,
                    shape = CircleShape,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text("Clear Search", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            } else if (selectedFilterTab == FILTER_REMINDERS) {
                Button(
                    onClick = onCreateReminder,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .testTag("empty_state_create_reminder_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.AddAlert,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Create Reminder", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuickReminderSchedulerDialog(
    onDismiss: () -> Unit,
    onSchedule: (title: String, message: String, triggerAtMillis: Long) -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()

    var reminderTitle by remember { mutableStateOf("") }
    var reminderMessage by remember { mutableStateOf("") }
    var selectedPresetLabel by remember { mutableStateOf<String?>(null) }
    var selectedTimePreset by remember { mutableStateOf("In 1 Hour") }
    var isSavingReminder by remember { mutableStateOf(false) }

    val calendar = remember {
        Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var scheduledTimeMillis by remember { mutableLongStateOf(calendar.timeInMillis) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val previewFormat = remember { SimpleDateFormat("EEE, MMM d, yyyy · hh:mm a", Locale.getDefault()) }

    var dateText by remember { mutableStateOf(dateFormat.format(Date(scheduledTimeMillis))) }
    var timeText by remember { mutableStateOf(timeFormat.format(Date(scheduledTimeMillis))) }

    val syncFromCalendar: () -> Unit = {
        scheduledTimeMillis = calendar.timeInMillis
        dateText = dateFormat.format(Date(scheduledTimeMillis))
        timeText = timeFormat.format(Date(scheduledTimeMillis))
    }

    val openDatePicker: () -> Unit = {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                selectedTimePreset = "Custom"
                syncFromCalendar()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val openTimePicker: () -> Unit = {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                selectedTimePreset = "Custom"
                syncFromCalendar()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    val timePresetOptions = listOf("In 1 Hour", "Today 6:00 PM", "Tomorrow 9:00 AM", "In 3 Days", "Custom")
    val inputShape = appInputShape()

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text("Quick Reminder", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Orchard Presets",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ORCHARD_REMINDER_PRESETS.forEach { preset ->
                        val isSelected = selectedPresetLabel == preset.label
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = CircleShape,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    selectedPresetLabel = preset.label
                                    reminderTitle = preset.title
                                    reminderMessage = preset.message
                                }
                                .testTag("reminder_preset_${preset.label.lowercase(Locale.ROOT).replace(" ", "_").replace("/", "_")}")
                        ) {
                            Text(
                                text = preset.label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reminderTitle,
                    onValueChange = {
                        reminderTitle = capitalizeWordsNaturally(it)
                        selectedPresetLabel = null
                    },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. Visit Farmer Orchard") },
                    singleLine = true,
                    shape = inputShape,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    colors = elevatedInputFieldColors(accentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input")
                )

                OutlinedTextField(
                    value = reminderMessage,
                    onValueChange = {
                        reminderMessage = capitalizeWordsNaturally(it)
                        selectedPresetLabel = null
                    },
                    label = { Text("Message") },
                    placeholder = { Text("e.g. Confirm rootstock count & delivery") },
                    minLines = 2,
                    maxLines = 3,
                    shape = inputShape,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    colors = elevatedInputFieldColors(accentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_message_input")
                )

                Text(
                    text = "When to Remind",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    timePresetOptions.forEach { preset ->
                        val isSelected = selectedTimePreset == preset
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            shape = CircleShape,
                            border = if (isSelected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else null,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    val now = System.currentTimeMillis()
                                    selectedTimePreset = preset
                                    when (preset) {
                                        "In 1 Hour" -> {
                                            calendar.timeInMillis = now
                                            calendar.add(Calendar.HOUR_OF_DAY, 1)
                                            calendar.set(Calendar.SECOND, 0)
                                            calendar.set(Calendar.MILLISECOND, 0)
                                            syncFromCalendar()
                                        }
                                        "Today 6:00 PM" -> {
                                            calendar.timeInMillis = now
                                            calendar.set(Calendar.HOUR_OF_DAY, 18)
                                            calendar.set(Calendar.MINUTE, 0)
                                            calendar.set(Calendar.SECOND, 0)
                                            calendar.set(Calendar.MILLISECOND, 0)
                                            if (calendar.timeInMillis <= now) {
                                                calendar.add(Calendar.DAY_OF_YEAR, 1)
                                            }
                                            syncFromCalendar()
                                        }
                                        "Tomorrow 9:00 AM" -> {
                                            calendar.timeInMillis = now
                                            calendar.add(Calendar.DAY_OF_YEAR, 1)
                                            calendar.set(Calendar.HOUR_OF_DAY, 9)
                                            calendar.set(Calendar.MINUTE, 0)
                                            calendar.set(Calendar.SECOND, 0)
                                            calendar.set(Calendar.MILLISECOND, 0)
                                            syncFromCalendar()
                                        }
                                        "In 3 Days" -> {
                                            calendar.timeInMillis = now
                                            calendar.add(Calendar.DAY_OF_YEAR, 3)
                                            calendar.set(Calendar.HOUR_OF_DAY, 9)
                                            calendar.set(Calendar.MINUTE, 0)
                                            calendar.set(Calendar.SECOND, 0)
                                            calendar.set(Calendar.MILLISECOND, 0)
                                            syncFromCalendar()
                                        }
                                        "Custom" -> {
                                            openDatePicker()
                                        }
                                    }
                                }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Custom Date & Time Picker Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = openDatePicker,
                        shape = inputShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reminder_date_picker_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Select Date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = dateText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = openTimePicker,
                        shape = inputShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reminder_time_picker_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = "Select Time",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = timeText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Resolved Trigger Preview Card
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = appMediumShape(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Scheduled Alert",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = previewFormat.format(Date(scheduledTimeMillis)),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isSavingReminder) {
                        isSavingReminder = true
                        coroutineScope.launch {
                            try {
                                val titleToUse = reminderTitle.trim().ifBlank { "Scheduled Task Reminder" }
                                val messageToUse = reminderMessage.trim().ifBlank { "You have an upcoming orchard reminder scheduled." }
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                onSchedule(titleToUse, messageToUse, scheduledTimeMillis)
                            } catch (t: Throwable) {
                                android.util.Log.e("CreateReminder", "Error scheduling reminder", t)
                            } finally {
                                isSavingReminder = false
                            }
                        }
                    }
                },
                enabled = !isSavingReminder,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("save_reminder_button")
            ) {
                if (isSavingReminder) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Schedule Reminder", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    )
}
