package com.example.ui.components

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppDatabase
import com.example.data.FirestoreSyncManager
import com.example.data.InventoryStockManager
import com.example.data.RecycleBinConverter
import com.example.data.RecycleBinEntity
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.settingsLiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BinEmerald = Color(0xFF30D158)
private val BinTeal = Color(0xFF32ADE6)
private val BinIndigo = Color(0xFF5E5CE6)
private val BinAmber = Color(0xFFFF9F0A)
private val BinRed = Color(0xFFFF453A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecycleBinDialog(
    onDismissRequest: () -> Unit,
    db: AppDatabase,
    isDark: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val firestoreSyncManager = remember { FirestoreSyncManager() }

    val effectiveDark = isDark || isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val isMaterialLook = MaterialLookPreference.enabled
    val navGlassEnabled = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

    val pageBg = when {
        isAmoled -> Color(0xFF000000)
        effectiveDark -> Color(0xFF0B0E13)
        else -> Color(0xFFF4F5F8)
    }
    val cardBg = when {
        isAmoled -> Color(0xFF121418)
        effectiveDark -> Color(0xFF151820)
        else -> Color(0xFFFFFFFF)
    }
    val cardBorder = if (effectiveDark || isAmoled) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }
    val searchBg = if (effectiveDark || isAmoled) {
        Color.White.copy(alpha = 0.07f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.05f)
    }
    val primaryText = if (effectiveDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryText = if (effectiveDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    val deletedItems by db.recycleBinDao().getAllDeletedItems().collectAsState(initial = emptyList())
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    var itemPendingDelete by remember { mutableStateOf<RecycleBinEntity?>(null) }
    var showEmptyConfirmDialog by remember { mutableStateOf(false) }
    var showRestoreAllConfirmDialog by remember { mutableStateOf(false) }

    val availableCategories by remember(deletedItems) {
        derivedStateOf {
            val present = deletedItems.map { binCategoryLabel(it.itemType) }.distinct().sorted()
            listOf("All") + present
        }
    }

    val filteredItems by remember(deletedItems, searchQuery, selectedCategory) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            deletedItems.filter { item ->
                val catMatches = selectedCategory == "All" || binCategoryLabel(item.itemType) == selectedCategory
                val queryMatches = q.isEmpty() ||
                    item.title.lowercase(Locale.getDefault()).contains(q) ||
                    item.subtitle.lowercase(Locale.getDefault()).contains(q) ||
                    binCategoryLabel(item.itemType).lowercase(Locale.getDefault()).contains(q)
                catMatches && queryMatches
            }
        }
    }

    suspend fun restoreSingleItem(item: RecycleBinEntity) {
        when (item.itemType) {
            "BOOKING" -> {
                val restoredRecord = RecycleBinConverter.jsonToCropRecord(item.jsonPayload)
                db.cropRecordDao().insertRecord(restoredRecord)
                runCatching { firestoreSyncManager.saveCropRecord(restoredRecord) }
                runCatching {
                    InventoryStockManager.applyBookingSave(db.inventoryDao(), firestoreSyncManager, restoredRecord, context)
                }
            }
            "CONTACT" -> {
                val restoredContact = RecycleBinConverter.jsonToContact(item.jsonPayload)
                db.farmerContactDao().insertContact(restoredContact)
            }
            "GARDEN_PLANNING" -> {
                val restoredEntry = RecycleBinConverter.jsonToGardenPlanning(item.jsonPayload)
                db.gardenPlanningDao().insertEntry(restoredEntry)
                runCatching { firestoreSyncManager.saveGardenPlanningEntry(restoredEntry) }
            }
        }
        db.recycleBinDao().deleteById(item.id)
        runCatching { firestoreSyncManager.deleteRecycleBinItem(item.id) }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler { onDismissRequest() }

        val wpActive = isWallpaperActiveFor(WallpaperScreen.BACKUP_AND_RECYCLE_BIN, isDark = effectiveDark, isAmoled = isAmoled)
        val paintBgColor = if (wpActive) Color.Transparent else pageBg
        val binListState = rememberLazyListState()
        val binHazeState = remember { HazeState() }
        val isBinCollapsed by rememberIsLargeTitleCollapsed(binListState)

        androidx.compose.runtime.CompositionLocalProvider(
            com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) binHazeState else null)
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(paintBgColor)
        ) {
            // Scrollable Recovery Content (recorded into separate zIndex=0f background and zIndex=1f content layers for floating header)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(paintBgColor)
                        .then(
                            if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                Modifier.hazeSource(state = binHazeState, zIndex = 0f)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (wpActive) {
                        PremiumGlassAmbientBackdrop(
                            accentColor = accentColor,
                            isDark = effectiveDark,
                            isAmoled = isAmoled,
                            screen = WallpaperScreen.BACKUP_AND_RECYCLE_BIN
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(paintBgColor))
                    }
                }
                CompositionLocalProvider(
                    LocalWallpaperScreen provides WallpaperScreen.BACKUP_AND_RECYCLE_BIN
                ) {
                if (deletedItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                    Modifier.hazeSource(state = binHazeState, zIndex = 1f)
                                } else {
                                    Modifier
                                }
                            )
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = if (effectiveDark || isAmoled) 0.16f else 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.RestoreFromTrash,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Recycle Bin is Empty",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryText
                            )
                            Text(
                                text = "Deleted bookings, garden plans, and contacts will appear here so you can restore them anytime.",
                                fontSize = 13.5.sp,
                                color = secondaryText,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = binListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                    Modifier.hazeSource(state = binHazeState, zIndex = 1f)
                                } else {
                                    Modifier
                                }
                            ),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberIosLargeTitleContentTopPadding(),
                            bottom = 32.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "large_title") {
                            IosLargeTitleBlock(
                                title = "Recycle Bin",
                                subtitle = "${deletedItems.size} ${if (deletedItems.size == 1) "item" else "items"}",
                                isCollapsed = isBinCollapsed
                            )
                        }

                        // Inline Search Pill + Category Filter Chips + Optional Bulk Bar
                        item(key = "bin_controls") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Search Bar Pill
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .clip(CircleShape)
                                        .background(searchBg, CircleShape)
                                        .border(0.5.dp, cardBorder, CircleShape)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = secondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Search deleted farmer, serial, or note...",
                                                fontSize = 13.5.sp,
                                                color = secondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(fontSize = 13.5.sp, color = primaryText),
                                            cursorBrush = SolidColor(accentColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("recycle_bin_search_input")
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(secondaryText.copy(alpha = 0.2f))
                                                .clickable { searchQuery = "" },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear search",
                                                tint = primaryText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                // Filter Chips + Restore All Bulk Action
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LazyRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(availableCategories, key = { it }) { cat ->
                                            val isSelected = selectedCategory == cat
                                            val chipBg = if (isSelected) accentColor else searchBg
                                            val chipFg = if (isSelected) Color.White else primaryText
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(CircleShape)
                                                    .background(chipBg, CircleShape)
                                                    .clickable {
                                                        haptics.play(Haptic.Tick)
                                                        selectedCategory = cat
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = cat,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = chipFg
                                                )
                                            }
                                        }
                                    }

                                    if (filteredItems.size > 1) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(CircleShape)
                                                .background(BinEmerald.copy(alpha = 0.14f), CircleShape)
                                                .clickable {
                                                    haptics.play(Haptic.Tap)
                                                    showRestoreAllConfirmDialog = true
                                                }
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                                .testTag("restore_all_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Restore All",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BinEmerald
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredItems.isEmpty()) {
                            item(key = "no_matches") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = secondaryText.copy(alpha = 0.5f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "No matching deleted items",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = secondaryText
                                    )
                                }
                            }
                        } else {
                            items(filteredItems, key = { it.id }) { item ->
                                val (catLabel, catColor, catIcon) = binCategoryVisuals(item.itemType)
                                val cardShape = RoundedCornerShape(20.dp)

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem()
                                        .settingsLiquidGlassSurface(
                                            shape = cardShape,
                                            isDark = effectiveDark,
                                            isAmoled = isAmoled,
                                            area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                        )
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Top Row: Multi-color iOS badge + Title + Tag + Timestamp
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(catColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ThemedIcon(
                                                imageVector = catIcon,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = primaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(catColor.copy(alpha = 0.14f), CircleShape)
                                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = catLabel,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = catColor
                                                    )
                                                }
                                            }
                                            if (item.subtitle.isNotBlank()) {
                                                Text(
                                                    text = item.subtitle,
                                                    fontSize = 13.sp,
                                                    color = secondaryText,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "Deleted ${dateFormat.format(Date(item.deletedAt))}",
                                                fontSize = 11.5.sp,
                                                color = secondaryText.copy(alpha = 0.8f)
                                            )
                                        }
                                    }

                                    // Bottom Action Strip: Restore | Delete Forever
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(CircleShape)
                                                .background(BinEmerald.copy(alpha = if (effectiveDark || isAmoled) 0.15f else 0.13f), CircleShape)
                                                .clickable {
                                                    haptics.play(Haptic.Tap)
                                                    scope.launch(Dispatchers.IO) {
                                                        try {
                                                            restoreSingleItem(item)
                                                            withContext(Dispatchers.Main) {
                                                                haptics.play(Haptic.Success)
                                                                Toast.makeText(context, "Item restored successfully", Toast.LENGTH_SHORT).show()
                                                            }
                                                        } catch (e: Exception) {
                                                            withContext(Dispatchers.Main) {
                                                                haptics.play(Haptic.Error)
                                                                Toast.makeText(context, "Error restoring item: ${e.message}", Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                }
                                                .testTag("restore_item_button_${item.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Restore,
                                                    contentDescription = null,
                                                    tint = BinEmerald,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Text(
                                                    text = "Restore",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BinEmerald
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(CircleShape)
                                                .background(BinRed.copy(alpha = if (effectiveDark || isAmoled) 0.14f else 0.11f), CircleShape)
                                                .clickable {
                                                    haptics.play(Haptic.Tap)
                                                    itemPendingDelete = item
                                                }
                                                .testTag("delete_permanently_button_${item.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.DeleteForever,
                                                    contentDescription = null,
                                                    tint = BinRed,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Text(
                                                    text = "Delete Forever",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BinRed,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "nav_spacer") {
                            Spacer(modifier = Modifier.navigationBarsPadding())
                        }
                    }
                }
                }
            }

            // ── iOS 27 lineless floating compact top bar with progressive blur scrim ──
            IosCompactFloatingTopBar(
                title = "Recycle Bin",
                isCollapsed = isBinCollapsed || deletedItems.isEmpty(),
                onBack = onDismissRequest,
                hazeState = binHazeState,
                                isDark = effectiveDark,
                isAmoled = isAmoled,
                backButtonTestTag = "recycle_bin_back_button",
                modifier = Modifier.align(Alignment.TopCenter),
                trailingContent = if (deletedItems.isNotEmpty()) {
                    {
                        TextButton(
                            onClick = {
                                haptics.play(Haptic.Tap)
                                showEmptyConfirmDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("empty_recycle_bin_button")
                        ) {
                            Text(
                                text = "Empty Bin",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = BinRed,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    null
                }
            )

            // Confirmation Dialog: Delete Single Item Forever
            itemPendingDelete?.let { pending ->
                MorphAlertDialog(
                    onDismissRequest = { itemPendingDelete = null },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BinRed.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                tint = BinRed,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    title = { Text("Delete Forever?", fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            "\"${pending.title}\" will be permanently removed and cannot be recovered.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                itemPendingDelete = null
                                scope.launch(Dispatchers.IO) {
                                    try {
                                        db.recycleBinDao().deleteById(pending.id)
                                        runCatching { firestoreSyncManager.deleteRecycleBinItem(pending.id) }
                                        withContext(Dispatchers.Main) {
                                            haptics.play(Haptic.Success)
                                            Toast.makeText(context, "Permanently deleted", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            haptics.play(Haptic.Error)
                                            Toast.makeText(context, "Failed to delete: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BinRed)
                        ) {
                            Text("Delete Forever", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { itemPendingDelete = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Confirmation Dialog: Empty Entire Bin
            if (showEmptyConfirmDialog) {
                MorphAlertDialog(
                    onDismissRequest = { showEmptyConfirmDialog = false },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BinRed.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = BinRed,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    title = { Text("Empty Recycle Bin?", fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            "All ${deletedItems.size} deleted item(s) will be permanently erased from local storage and cloud sync. This cannot be undone.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val snapshot = deletedItems.toList()
                                showEmptyConfirmDialog = false
                                itemPendingDelete = null
                                showRestoreAllConfirmDialog = false
                                scope.launch(Dispatchers.IO) {
                                    try {
                                        db.recycleBinDao().deleteAll()
                                        snapshot.forEach { item ->
                                            runCatching { firestoreSyncManager.deleteRecycleBinItem(item.id) }
                                        }
                                        withContext(Dispatchers.Main) {
                                            haptics.play(Haptic.Success)
                                            Toast.makeText(context, "Recycle Bin emptied", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            haptics.play(Haptic.Error)
                                            Toast.makeText(context, "Failed to empty bin: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BinRed)
                        ) {
                            Text("Empty Bin", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEmptyConfirmDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Confirmation Dialog: Restore All
            if (showRestoreAllConfirmDialog) {
                MorphAlertDialog(
                    onDismissRequest = { showRestoreAllConfirmDialog = false },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BinEmerald.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.RestoreFromTrash,
                                contentDescription = null,
                                tint = BinEmerald,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    title = { Text("Restore All Items?", fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            "Restore all ${filteredItems.size} visible item(s) back to your active records?",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val toRestore = filteredItems.toList()
                                showRestoreAllConfirmDialog = false
                                scope.launch(Dispatchers.IO) {
                                    var restoredCount = 0
                                    toRestore.forEach { item ->
                                        runCatching { restoreSingleItem(item) }
                                            .onSuccess { restoredCount++ }
                                    }
                                    withContext(Dispatchers.Main) {
                                        haptics.play(Haptic.Success)
                                        Toast.makeText(context, "Restored $restoredCount item(s)", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BinEmerald)
                        ) {
                            Text("Restore All", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRestoreAllConfirmDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
        }
    }
}

private fun binCategoryLabel(itemType: String): String = when (itemType.uppercase(Locale.getDefault())) {
    "BOOKING" -> "Bookings"
    "GARDEN_PLANNING" -> "Garden Planning"
    "ATTENDANCE" -> "Attendance"
    "CONTACT" -> "Contacts"
    else -> "Other"
}

private fun binCategoryVisuals(itemType: String): Triple<String, Color, ImageVector> =
    when (itemType.uppercase(Locale.getDefault())) {
        "BOOKING" -> Triple("Booking", BinEmerald, Icons.Default.ReceiptLong)
        "GARDEN_PLANNING" -> Triple("Garden Plan", BinTeal, Icons.Default.Park)
        "ATTENDANCE" -> Triple("Attendance", BinIndigo, Icons.Default.EventNote)
        "CONTACT" -> Triple("Contact", BinAmber, Icons.Default.Person)
        else -> Triple("Item", BinAmber, Icons.Default.RestoreFromTrash)
    }
