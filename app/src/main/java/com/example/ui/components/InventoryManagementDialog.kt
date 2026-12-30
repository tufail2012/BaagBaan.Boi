package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.data.BusinessInfoRepository
import com.example.data.FirestoreSyncManager
import com.example.data.InventoryDemandSummary
import com.example.data.InventoryItem
import com.example.data.InventoryStockManager
import com.example.ui.CropViewModel
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.IosMotion
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosSwipeBack
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.haptics.scrollEndHaptic
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.zIndex
import java.util.Locale

private val LocalInventoryBackdrop = staticCompositionLocalOf<Backdrop?> { null }

private val InvEmerald = Color(0xFF10B981)
private val InvAmber = Color(0xFFF59E0B)
private val InvRose = Color(0xFFF43F5E)

private enum class StockStatusFilter(val label: String) {
    ALL("All"),
    LOW("Low Stock"),
    OUT("Out of Stock"),
    SHORTAGE("Shortage"),
    IN_STOCK("In Stock")
}

private enum class InventorySortOption(val label: String) {
    NAME("Name"),
    LOWEST_STOCK("Lowest Stock"),
    HIGHEST_VALUE("Highest Value");

    fun next(): InventorySortOption = entries[(ordinal + 1) % entries.size]
}

private val INVENTORY_CATEGORIES = listOf("All", "Local Plants", "Imported Plants", "Imported Rootstock")

@Composable
private fun Modifier.inventoryGlass(
    cornerRadius: Dp = 16.dp,
    accentColor: Color,
    isDark: Boolean,
    shape: CornerBasedShape = appCardShape()
): Modifier {
    val backdrop = LocalInventoryBackdrop.current
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)
    return when {
        isMaterialLook -> this.material3SoftBlurCard(backdrop = backdrop, shape = shape)
        isLiquidGlass && backdrop != null && isGlassSupported() -> this
            .clip(shape)
            .liquidGlassNav(
                shape = shape,
                backdrop = backdrop,
                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
            )
            .glassEdge(shape, LiquidGlassArea.DASHBOARD_AND_TOOLS)
        isLiquidGlass -> this.glassCardBackground(
            shape = shape,
            accentColor = accentColor,
            isDark = isDarkOrAmoled
        )
        else -> this
            .clip(shape)
            .background(
                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = shape
            )
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = shape
            )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryManagementDialog(
    onDismissRequest: () -> Unit,
    db: AppDatabase,
    isDark: Boolean = false,
    viewModel: CropViewModel? = null,
    selectedColorHex: String = "#D32F2F",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val firestoreSyncManager = remember { FirestoreSyncManager() }
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    val vmAccentHex by (viewModel?.accentColorHex ?: remember { MutableStateFlow(selectedColorHex) }).collectAsState()
    val effectiveColorHex = vmAccentHex ?: selectedColorHex

    val isMaterialLookInv = MaterialLookPreference.enabled
    val isLiquidGlassInv = LiquidGlassPreference.enabled
    val useRealGlassInv = !isMaterialLookInv &&
        isLiquidGlassInv &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)
    val navGlassEnabled = isLiquidGlassInv &&
        !isMaterialLookInv &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

    val materialInvPrimary = MaterialTheme.colorScheme.primary
    val parsedPaletteColor = remember(effectiveColorHex, isMaterialLookInv, materialInvPrimary) {
        if (isMaterialLookInv) {
            materialInvPrimary
        } else {
            try {
                Color(android.graphics.Color.parseColor(effectiveColorHex))
            } catch (_: Exception) {
                null
            }
        }
    }

    val allItemsState by if (viewModel != null) {
        viewModel.inventoryItems.collectAsState()
    } else {
        remember(db) { db.inventoryDao().getAllItems() }.collectAsState(initial = null)
    }

    val isVmLoaded by if (viewModel != null) {
        viewModel.isInventoryLoaded.collectAsState()
    } else {
        remember { mutableStateOf(false) }
    }

    var isLocalLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(allItemsState) {
        if (allItemsState != null) isLocalLoaded = true
    }

    val isDataReady = (viewModel != null && isVmLoaded) || isLocalLoaded || (allItemsState != null)
    val allItems = allItemsState ?: emptyList()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedStatusName by rememberSaveable { mutableStateOf(StockStatusFilter.ALL.name) }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var sortOptionName by rememberSaveable { mutableStateOf(InventorySortOption.NAME.name) }

    val selectedStatus = remember(selectedStatusName) {
        StockStatusFilter.entries.firstOrNull { it.name == selectedStatusName } ?: StockStatusFilter.ALL
    }
    val sortOption = remember(sortOptionName) {
        InventorySortOption.entries.firstOrNull { it.name == sortOptionName } ?: InventorySortOption.NAME
    }

    var showAddEditModal by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<InventoryItem?>(null) }
    var itemToDelete by remember { mutableStateOf<InventoryItem?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isExportingPdf by remember { mutableStateOf(false) }
    var isExportingCsv by remember { mutableStateOf(false) }

    var showRecalculateConfirmDialog by remember { mutableStateOf(false) }
    var isRecalculating by remember { mutableStateOf(false) }

    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(80)
            try {
                searchFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    BackHandler {
        if (isSearchExpanded) {
            searchQuery = ""
            isSearchExpanded = false
        } else {
            onDismissRequest()
        }
    }

    var demandMap by remember { mutableStateOf<Map<Long, InventoryDemandSummary>>(emptyMap()) }
    var demandRefreshTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(allItems, demandRefreshTick) {
        demandMap = InventoryStockManager.computeDemandByItemId(db, allItems)
    }

    // Live status counts
    val outCount = remember(allItems) { allItems.count { it.isOutOfStock() } }
    val lowCount = remember(allItems) { allItems.count { !it.isOutOfStock() && it.isLowStock() } }
    val healthyCount = remember(allItems) { allItems.count { !it.isOutOfStock() && !it.isLowStock() } }
    val shortageCount = remember(allItems, demandMap) {
        allItems.count { (demandMap[it.id]?.shortageUnits ?: 0) > 0 }
    }
    val totalBookedDemand = remember(demandMap) {
        demandMap.values.sumOf { it.bookedUnits }
    }

    val totalStockValue = remember(allItems) {
        allItems.sumOf { it.currentQuantity.coerceAtLeast(0) * it.unitPrice.coerceAtLeast(0.0) }
    }
    val totalAvailableUnits = remember(allItems) { allItems.sumOf { it.currentQuantity.coerceAtLeast(0) } }
    val totalSoldUnits = remember(allItems) { allItems.sumOf { it.getItemsSold() } }

    val filteredItems = remember(allItems, demandMap, searchQuery, selectedStatus, selectedCategory, sortOption) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        val filtered = allItems.filter { item ->
            val matchesStatus = when (selectedStatus) {
                StockStatusFilter.ALL -> true
                StockStatusFilter.LOW -> !item.isOutOfStock() && item.isLowStock()
                StockStatusFilter.OUT -> item.isOutOfStock()
                StockStatusFilter.SHORTAGE -> (demandMap[item.id]?.shortageUnits ?: 0) > 0
                StockStatusFilter.IN_STOCK -> !item.isOutOfStock() && !item.isLowStock()
            }
            val matchesCategory = selectedCategory == "All" ||
                item.category.equals(selectedCategory, ignoreCase = true)
            val matchesSearch = query.isEmpty() ||
                item.itemName.lowercase(Locale.ROOT).contains(query) ||
                item.variety.lowercase(Locale.ROOT).contains(query) ||
                item.sku.lowercase(Locale.ROOT).contains(query) ||
                item.category.lowercase(Locale.ROOT).contains(query) ||
                item.supplierName.lowercase(Locale.ROOT).contains(query)
            matchesStatus && matchesCategory && matchesSearch
        }
        when (sortOption) {
            InventorySortOption.NAME -> filtered.sortedBy { it.itemName.lowercase(Locale.ROOT) }
            InventorySortOption.LOWEST_STOCK -> filtered.sortedWith(
                compareBy<InventoryItem> { it.currentQuantity }.thenBy { it.itemName.lowercase(Locale.ROOT) }
            )
            InventorySortOption.HIGHEST_VALUE -> filtered.sortedWith(
                compareByDescending<InventoryItem> { it.currentQuantity.coerceAtLeast(0) * it.unitPrice.coerceAtLeast(0.0) }
                    .thenBy { it.itemName.lowercase(Locale.ROOT) }
            )
        }
    }

    val inventoryIsAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || inventoryIsAmoled
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val fallbackCardColor = when {
        inventoryIsAmoled -> MaterialTheme.colorScheme.surfaceContainer
        isDark -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val fallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    val inventoryAccent = parsedPaletteColor ?: MaterialTheme.colorScheme.primary
    val materialInvBg = if (inventoryIsAmoled) Color.Black else MaterialTheme.colorScheme.background

    val inventoryBgBrush = remember(isDark, inventoryIsAmoled, inventoryAccent, isMaterialLookInv, materialInvBg) {
        if (isMaterialLookInv) SolidColor(materialInvBg)
        else getAppDimBackgroundBrush(inventoryAccent, isDark = isDark, isAmoled = inventoryIsAmoled)
    }

    val wpActive = isWallpaperActiveFor(WallpaperScreen.INVENTORY, isDark = isDark, isAmoled = inventoryIsAmoled)
    val inventoryHazeState = remember { HazeState() }
    val inventoryWindowBackground = if (wpActive) Color.Transparent else materialInvBg
    val inventoryPaintBackdrop: ContentDrawScope.() -> Unit =
        remember(inventoryWindowBackground) {
            {
                drawRect(inventoryWindowBackground)
                drawContent()
            }
        }
    val inventoryBackdrop = rememberLayerBackdrop(onDraw = inventoryPaintBackdrop)
    val inventoryHeaderBackdrop = rememberLayerBackdrop(onDraw = inventoryPaintBackdrop)
    val inventoryListState = rememberLazyListState()
    val isInventoryCollapsed by rememberIsLargeTitleCollapsed(inventoryListState)
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled }

    val triggerPdfExport: () -> Unit = {
        if (!isExportingPdf) {
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            isExportingPdf = true
            scope.launch {
                try {
                    val label = buildString {
                        append(selectedStatus.label)
                        if (selectedCategory != "All") append(" • $selectedCategory")
                    }
                    generateAndShareInventoryPdf(
                        context = context,
                        items = filteredItems.ifEmpty { allItems },
                        businessInfo = businessInfo,
                        filterSummary = label
                    )
                } finally {
                    isExportingPdf = false
                }
            }
        }
    }

    val triggerCsvExport: () -> Unit = {
        if (!isExportingCsv) {
            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
            isExportingCsv = true
            scope.launch {
                try {
                    generateAndShareInventoryCsv(
                        context = context,
                        items = filteredItems.ifEmpty { allItems }
                    )
                } finally {
                    isExportingCsv = false
                }
            }
        }
    }

    val pullToRefreshState = rememberPullToRefreshState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .iosSwipeBack(enabled = !isSearchExpanded, onBack = onDismissRequest)
            .then(if (wpActive) Modifier else Modifier.background(inventoryBgBrush))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = inventoryHazeState)
                .layerBackdrop(inventoryHeaderBackdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(inventoryBackdrop)
            ) {
                PremiumGlassAmbientBackdrop(
                    accentColor = inventoryAccent,
                    isDark = isDark,
                    isAmoled = inventoryIsAmoled,
                    screen = WallpaperScreen.INVENTORY
                )
            }

            CompositionLocalProvider(
                LocalInventoryBackdrop provides inventoryBackdrop,
                LocalFieldGlassSpec provides FieldGlassSpec(
                    backdrop = inventoryBackdrop,
                    hazeState = inventoryHazeState,
                    isDark = isDarkOrAmoled,
                    accent = inventoryAccent,
                    isAmoled = inventoryIsAmoled
                )
            ) {
                BrandedPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        if (isRefreshing) return@BrandedPullToRefreshBox
                        isRefreshing = true
                        scope.launch {
                            try {
                                delay(400)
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
                            state = inventoryListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .scrollEndHaptic()
                                .iosElasticOverscroll(allowTopPull = false, allowBottomPull = true),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = rememberIosLargeTitleContentTopPadding(),
                                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 156.dp
                            )
                        ) {
                            item(key = "large_title", contentType = "large_title") {
                                IosLargeTitleBlock(
                                    title = "Inventory",
                                    subtitle = if (!isDataReady) "Loading catalog..." else "${allItems.size} varieties • $totalAvailableUnits units ready",
                                    isCollapsed = isInventoryCollapsed
                                )
                            }

                            // 1. Flagship iOS 27 Stock Health & Value Hero Card (28.dp rounded)
                            item(key = "hero_stock_card", contentType = "hero_stock_card") {
                                StockHealthHeroCard(
                                    isDataReady = isDataReady,
                                    totalStockValue = totalStockValue,
                                    availableUnits = totalAvailableUnits,
                                    soldUnits = totalSoldUnits,
                                    totalBookedDemand = totalBookedDemand,
                                    shortageCount = shortageCount,
                                    healthyCount = healthyCount,
                                    lowCount = lowCount,
                                    outCount = outCount,
                                    accent = inventoryAccent,
                                    isDark = isDark,
                                    isAmoled = inventoryIsAmoled,
                                    isExportingPdf = isExportingPdf,
                                    isExportingCsv = isExportingCsv,
                                    onAddStock = {
                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                        itemToEdit = null
                                        showAddEditModal = true
                                    },
                                    onExportPdf = triggerPdfExport,
                                    onExportCsv = triggerCsvExport
                                )
                            }

                            // 2. Smart Status & Category Filter Pills + Sort Cycle
                            item(key = "filter_chips", contentType = "filter_chips") {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Row 1: Status Filter Pills with live counts
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(horizontal = 2.dp)
                                    ) {
                                        items(
                                            StockStatusFilter.entries,
                                            key = { "st_${it.name}" },
                                            contentType = { "status_filter_chip" }
                                        ) { status ->
                                            val count = when (status) {
                                                StockStatusFilter.ALL -> allItems.size
                                                StockStatusFilter.LOW -> lowCount
                                                StockStatusFilter.OUT -> outCount
                                                StockStatusFilter.SHORTAGE -> shortageCount
                                                StockStatusFilter.IN_STOCK -> healthyCount
                                            }
                                            val isSelected = selectedStatus == status
                                            val statusAccent = when (status) {
                                                StockStatusFilter.ALL -> inventoryAccent
                                                StockStatusFilter.LOW -> InvAmber
                                                StockStatusFilter.OUT -> InvRose
                                                StockStatusFilter.SHORTAGE -> MaterialTheme.colorScheme.error
                                                StockStatusFilter.IN_STOCK -> InvEmerald
                                            }
                                            val chipLabel = if (status == StockStatusFilter.SHORTAGE && shortageCount == 0) {
                                                status.label
                                            } else {
                                                "${status.label} ($count)"
                                            }
                                            InventoryPillChip(
                                                label = chipLabel,
                                                selected = isSelected,
                                                accent = statusAccent,
                                                isDark = isDarkOrAmoled,
                                                isAmoled = inventoryIsAmoled,
                                                isMaterialLook = isMaterialLookInv,
                                                useRealGlass = useRealGlassInv,
                                                isLiquidGlass = isLiquidGlassInv,
                                                backdrop = inventoryBackdrop,
                                                fallbackBg = fallbackCardColor,
                                                fallbackBorder = fallbackBorderColor,
                                                onClick = {
                                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                    selectedStatusName = if (isSelected && status != StockStatusFilter.ALL) {
                                                        StockStatusFilter.ALL.name
                                                    } else {
                                                        status.name
                                                    }
                                                },
                                                modifier = Modifier.testTag("inventory_status_chip_${status.name.lowercase(Locale.ROOT)}")
                                            )
                                        }
                                    }

                                    // Row 2: Sort Cycle Pill + Category Filter Pills
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(horizontal = 2.dp)
                                    ) {
                                        item(key = "sort_cycle", contentType = "sort_cycle") {
                                            InventoryPillChip(
                                                label = sortOption.label,
                                                icon = Icons.Rounded.SwapVert,
                                                selected = true,
                                                accent = inventoryAccent,
                                                isDark = isDarkOrAmoled,
                                                isAmoled = inventoryIsAmoled,
                                                isMaterialLook = isMaterialLookInv,
                                                useRealGlass = useRealGlassInv,
                                                isLiquidGlass = isLiquidGlassInv,
                                                backdrop = inventoryBackdrop,
                                                fallbackBg = fallbackCardColor,
                                                fallbackBorder = fallbackBorderColor,
                                                onClick = {
                                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                    sortOptionName = sortOption.next().name
                                                },
                                                modifier = Modifier.testTag("inventory_sort_pill")
                                            )
                                        }
                                        items(
                                            INVENTORY_CATEGORIES,
                                            key = { "cat_$it" },
                                            contentType = { "category_filter_chip" }
                                        ) { cat ->
                                            val isSelected = selectedCategory == cat
                                            InventoryPillChip(
                                                label = cat,
                                                selected = isSelected,
                                                accent = inventoryAccent,
                                                isDark = isDarkOrAmoled,
                                                isAmoled = inventoryIsAmoled,
                                                isMaterialLook = isMaterialLookInv,
                                                useRealGlass = useRealGlassInv,
                                                isLiquidGlass = isLiquidGlassInv,
                                                backdrop = inventoryBackdrop,
                                                fallbackBg = fallbackCardColor,
                                                fallbackBorder = fallbackBorderColor,
                                                onClick = {
                                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                                    selectedCategory = cat
                                                },
                                                modifier = Modifier.testTag("inventory_filter_chip_${cat.lowercase(Locale.ROOT).replace(" ", "_")}")
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Items, Loading, or Empty State
                            if (!isDataReady) {
                                items(4, key = { "sk_$it" }, contentType = { "skeleton_card" }) {
                                    SkeletonCard(isDark = isDark, lineCount = 3, hasActionRow = true)
                                }
                            } else if (filteredItems.isEmpty()) {
                                item(key = "empty_state", contentType = "empty_state") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 44.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Inventory,
                                                contentDescription = null,
                                                modifier = Modifier.size(56.dp),
                                                tint = if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)
                                            )
                                            Text(
                                                text = if (allItems.isEmpty()) "No inventory items yet" else "No matching items found",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = textSecondary
                                            )
                                            Text(
                                                text = if (allItems.isEmpty()) "Tap 'Add Stock' or '+' to build your nursery catalog." else "Try adjusting your search or filter chips.",
                                                fontSize = 13.sp,
                                                color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(
                                    filteredItems,
                                    key = { it.id },
                                    contentType = { "inventory_item_card" }
                                ) { item ->
                                    InventoryItemCard(
                                        item = item,
                                        demandSummary = demandMap[item.id],
                                        isDark = isDark,
                                        onEdit = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            itemToEdit = item
                                            showAddEditModal = true
                                        },
                                        onDelete = {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            itemToDelete = item
                                        },
                                        onCallSupplier = { phone ->
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "Cannot open phone dialer", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onQuantityAdjust = { delta ->
                                            haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                                            scope.launch(Dispatchers.IO) {
                                                val oldQty = item.currentQuantity
                                                val newQty = (item.currentQuantity + delta).coerceAtLeast(0)
                                                if (newQty == oldQty) return@launch
                                                val updated = item.copy(currentQuantity = newQty)
                                                db.inventoryDao().updateItem(updated)
                                                firestoreSyncManager.saveInventoryItem(updated)
                                                InventoryStockManager.checkAndNotifyLowStock(context, oldQty, updated)
                                            }
                                        },
                                        inventoryAccent = inventoryAccent,
                                        parsedPaletteColor = parsedPaletteColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // iOS 27 lineless floating compact top bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Inventory",
            isCollapsed = isInventoryCollapsed,
            onBack = onDismissRequest,
            hazeState = inventoryHazeState,
            backdrop = inventoryHeaderBackdrop,
            isDark = isDark,
            isAmoled = inventoryIsAmoled,
            backButtonTestTag = "close_inventory_dialog_button",
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        showRecalculateConfirmDialog = true
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("recalculate_stock_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Recalculate Stock",
                        tint = textPrimary,
                        modifier = Modifier.size(20.dp)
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

        // Bottom-right floating '+' Add Stock FAB stacked above expanding circular Search pill
        val controlSize = 56.dp
        val controlTint = if (isMaterialLookInv) MaterialTheme.colorScheme.primary else inventoryAccent
        val unifiedControlSurface: @Composable (RoundedCornerShape) -> Modifier = { shape ->
            when {
                navGlassEnabled -> Modifier
                    .liquidGlassNav(
                        shape = shape,
                        backdrop = inventoryHeaderBackdrop,
                        area = LiquidGlassArea.NAV_AND_HEADER
                    )
                    .glassEdge(shape, LiquidGlassArea.NAV_AND_HEADER)
                isMaterialLookInv -> Modifier.material3SoftBlurSurface(
                    backdrop = inventoryHeaderBackdrop,
                    shape = shape,
                    blurRadius = 22.dp,
                    darkAlpha = 0.68f,
                    lightAlpha = 0.78f
                )
                else -> Modifier
                    .background(color = fallbackCardColor, shape = shape)
                    .border(width = 0.75.dp, color = fallbackBorderColor, shape = shape)
            }
        }
        val addInteraction = remember { MutableInteractionSource() }
        val searchInteraction = remember { MutableInteractionSource() }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top: Circular '+' Add Stock FAB
            Box(
                modifier = Modifier
                    .pressScale(addInteraction)
                    .size(controlSize)
                    .clip(CircleShape)
                    .then(unifiedControlSurface(CircleShape))
                    .clickable(
                        interactionSource = addInteraction,
                        indication = LocalIndication.current,
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            itemToEdit = null
                            showAddEditModal = true
                        }
                    )
                    .testTag("add_new_inventory_item_button"),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Stock Item",
                    tint = controlTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Bottom: Circular Search button expanding horizontally into bottom search pill
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                val expandedWidth = maxWidth
                val targetPillWidth = if (isSearchExpanded) expandedWidth else controlSize
                val animatedPillWidth by animateDpAsState(
                    targetValue = targetPillWidth,
                    animationSpec = if (reduceMotion) snap() else spring(
                        dampingRatio = 0.82f,
                        stiffness = 380f
                    ),
                    label = "InventoryBottomSearchWidth"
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
                                    .pressScale(searchInteraction)
                                    .clickable(
                                        interactionSource = searchInteraction,
                                        indication = LocalIndication.current,
                                        onClick = {
                                            haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                            isSearchExpanded = true
                                        }
                                    )
                            } else {
                                Modifier
                            }
                        )
                        .testTag(if (isSearchExpanded) "inventory_search_pill" else "inventory_search_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isSearchExpanded) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search Inventory",
                                tint = controlTint,
                                modifier = Modifier.size(24.dp)
                            )
                            if (searchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(inventoryAccent)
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
                                imageVector = Icons.Rounded.Search,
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
                                        text = "Search item, variety, SKU, supplier...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp
                                    ),
                                    cursorBrush = SolidColor(controlTint),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(searchFocusRequester)
                                        .testTag("inventory_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("inventory_search_clear_btn")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                VoiceSearchIconButton(
                                    onQueryChange = { searchQuery = capitalizeWordsNaturally(it) },
                                    accentColor = inventoryAccent,
                                    isDark = isDarkOrAmoled,
                                    buttonSize = 36.dp,
                                    iconSize = 18.dp,
                                    testTag = "inventory_voice_btn"
                                )
                            }
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    isSearchExpanded = false
                                },
                                modifier = Modifier.testTag("inventory_search_collapse_btn")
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
    }

    if (showAddEditModal) {
        AddEditInventoryItemModal(
            itemToEdit = itemToEdit,
            onDismissRequest = { showAddEditModal = false },
            onSaveSuccess = { showAddEditModal = false },
            db = db,
            isDark = isDark
        )
    }

    itemToDelete?.let { target ->
        MorphAlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = {
                Text(
                    text = "Delete Inventory Item",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text("Are you sure you want to delete '${target.itemName}'? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        itemToDelete = null
                        scope.launch(Dispatchers.IO) {
                            db.inventoryDao().deleteItem(target)
                            firestoreSyncManager.deleteInventoryItem(target.id)
                            withContext(Dispatchers.Main) {
                                LiquidGlassToastController.showSuccess("Item deleted from inventory")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete Permanently", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRecalculateConfirmDialog) {
        MorphAlertDialog(
            onDismissRequest = { if (!isRecalculating) showRecalculateConfirmDialog = false },
            icon = {
                ThemedIcon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Recalculate All Stock",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "This will recalculate all stock levels based on total bookings, overwriting any manual adjustments. Continue?",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isRecalculating = true
                        scope.launch(Dispatchers.IO) {
                            try {
                                InventoryStockManager.recalculateAllStock(
                                    database = db,
                                    firestoreSyncManager = firestoreSyncManager,
                                    context = context
                                )
                                withContext(Dispatchers.Main) {
                                    demandRefreshTick++
                                    LiquidGlassToastController.showSuccess("Stock recalculation completed")
                                    isRecalculating = false
                                    showRecalculateConfirmDialog = false
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "Error recalculating stock: ${e.message}", Toast.LENGTH_LONG).show()
                                    isRecalculating = false
                                }
                            }
                        }
                    },
                    enabled = !isRecalculating,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isRecalculating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Recalculating...")
                    } else {
                        Text("Recalculate Now", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRecalculateConfirmDialog = false },
                    enabled = !isRecalculating
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StockHealthHeroCard(
    isDataReady: Boolean,
    totalStockValue: Double,
    availableUnits: Int,
    soldUnits: Int,
    totalBookedDemand: Int,
    shortageCount: Int,
    healthyCount: Int,
    lowCount: Int,
    outCount: Int,
    accent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    isExportingPdf: Boolean,
    isExportingCsv: Boolean,
    onAddStock: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit
) {
    val heroShape = RoundedCornerShape(28.dp)
    val isDarkOrAmoled = isDark || isAmoled
    val textPrimary = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)

    val totalItems = (healthyCount + lowCount + outCount).coerceAtLeast(1)
    val healthyFrac by animateFloatAsState(
        targetValue = if (healthyCount + lowCount + outCount == 0) 0f else healthyCount.toFloat() / totalItems,
        animationSpec = tween(550, easing = EaseOutCubic),
        label = "healthyStockRatio"
    )
    val lowFrac by animateFloatAsState(
        targetValue = if (healthyCount + lowCount + outCount == 0) 0f else lowCount.toFloat() / totalItems,
        animationSpec = tween(550, easing = EaseOutCubic),
        label = "lowStockRatio"
    )
    val outFrac by animateFloatAsState(
        targetValue = if (healthyCount + lowCount + outCount == 0) 0f else outCount.toFloat() / totalItems,
        animationSpec = tween(550, easing = EaseOutCubic),
        label = "outStockRatio"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .inventoryGlass(accentColor = accent, isDark = isDark, shape = heroShape)
            .border(
                width = 0.8.dp,
                color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.65f),
                shape = heroShape
            )
            .testTag("inventory_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top label + status alert pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val fontVis = LocalFontVisibilityLevel.current
                Text(
                    text = "TOTAL STOCK VALUE",
                    fontSize = 11.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    letterSpacing = 0.6.sp,
                    color = textSecondary
                )
                if (isDataReady && (shortageCount > 0 || outCount > 0 || lowCount > 0)) {
                    val alertColor = when {
                        shortageCount > 0 -> MaterialTheme.colorScheme.error
                        outCount > 0 -> InvRose
                        else -> InvAmber
                    }
                    val alertLabel = buildString {
                        if (shortageCount > 0) append("$shortageCount shortage")
                        if (outCount > 0) {
                            if (isNotEmpty()) append(" • ")
                            append("$outCount out")
                        }
                        if (lowCount > 0) {
                            if (isNotEmpty()) append(" • ")
                            append("$lowCount low")
                        }
                    }
                    Surface(
                        color = alertColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.13f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = alertLabel,
                            fontSize = 11.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = alertColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Hero value figure (tabular numerals)
            Text(
                text = if (!isDataReady) "—" else AppFormatter.formatMoneyWhole(totalStockValue),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = boostTextWeight(FontWeight.ExtraBold, LocalFontVisibilityLevel.current),
                    color = textPrimary,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Available vs. Booked Demand vs. Sold stat row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = InvEmerald.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.09f),
                    shape = appMediumShape(),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "Available",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (!isDataReady) "—" else "$availableUnits",
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InvEmerald,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                    }
                }
                val demandAccent = if (shortageCount > 0) MaterialTheme.colorScheme.error else InvAmber
                Surface(
                    color = demandAccent.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                    shape = appMediumShape(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_booked_demand_stat")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "Booked Demand",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (!isDataReady) "—" else "$totalBookedDemand",
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = demandAccent,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    color = accent.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.09f),
                    shape = appMediumShape(),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "Sold",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (!isDataReady) "—" else "$soldUnits",
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Smooth animated 3-segment Stock Health Ratio Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(if (isDarkOrAmoled) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (healthyFrac > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(healthyFrac)
                                .fillMaxHeight()
                                .background(InvEmerald)
                        )
                    }
                    if (lowFrac > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(lowFrac)
                                .fillMaxHeight()
                                .background(InvAmber)
                        )
                    }
                    if (outFrac > 0.001f) {
                        Box(
                            modifier = Modifier
                                .weight(outFrac)
                                .fillMaxHeight()
                                .background(InvRose)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HealthLegendDot("Healthy $healthyCount", InvEmerald, textSecondary)
                    HealthLegendDot("Low $lowCount", InvAmber, textSecondary)
                    HealthLegendDot("Out $outCount", InvRose, textSecondary)
                }
            }

            // 3 crisp 1-tap action pills inside bottom of Hero Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroActionPill(
                    label = "Add Stock",
                    icon = Icons.Default.Add,
                    accent = accent,
                    filled = true,
                    isLoading = false,
                    onClick = onAddStock,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inventory_hero_add_stock")
                )
                HeroActionPill(
                    label = "Stock PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    accent = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A),
                    filled = false,
                    isLoading = isExportingPdf,
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inventory_hero_export_pdf")
                )
                HeroActionPill(
                    label = "Export CSV",
                    icon = Icons.Rounded.FileDownload,
                    accent = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A),
                    filled = false,
                    isLoading = isExportingCsv,
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inventory_hero_export_csv")
                )
            }
        }
    }
}

@Composable
private fun HealthLegendDot(label: String, color: Color, textColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
private fun HeroActionPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    filled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (filled) accent else accent.copy(alpha = 0.09f)
    val fg = if (filled) Color.White else accent
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(enabled = !isLoading, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = fg
                )
            } else {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InventoryPillChip(
    label: String,
    selected: Boolean,
    accent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    isMaterialLook: Boolean,
    useRealGlass: Boolean,
    isLiquidGlass: Boolean,
    backdrop: Backdrop?,
    fallbackBg: Color,
    fallbackBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val shape = CircleShape
    val fg = when {
        selected && isMaterialLook -> MaterialTheme.colorScheme.onPrimary
        selected -> Color.White
        isDark -> Color.White
        else -> Color(0xFF334155)
    }
    Surface(
        color = if (selected) accent else Color.Transparent,
        shape = shape,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .then(
                if (!selected) {
                    when {
                        isMaterialLook -> Modifier.material3SoftBlurSurface(
                            backdrop = backdrop,
                            shape = shape,
                            blurRadius = 18.dp,
                            darkAlpha = 0.54f,
                            lightAlpha = 0.68f
                        )
                        useRealGlass && backdrop != null -> Modifier
                            .recordsLiquidGlass(backdrop = backdrop, shape = shape)
                            .glassEdge(shape)
                        isLiquidGlass -> Modifier.glassCardBackground(
                            shape = shape,
                            accentColor = accent,
                            isDark = isDark
                        )
                        else -> Modifier
                            .background(color = if (isAmoled) Color(0xFF161618) else fallbackBg, shape = shape)
                            .border(width = 0.75.dp, color = fallbackBorder, shape = shape)
                    }
                } else Modifier
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = fg,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    isDark: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onQuantityAdjust: (delta: Int) -> Unit,
    onCallSupplier: (String) -> Unit = {},
    inventoryAccent: Color = MaterialTheme.colorScheme.primary,
    parsedPaletteColor: Color? = null,
    demandSummary: InventoryDemandSummary? = null
) {
    val isOut = item.isOutOfStock()
    val isLow = !isOut && item.isLowStock()

    val statusColor = when {
        isOut -> InvRose
        isLow -> InvAmber
        else -> InvEmerald
    }
    val statusLabel = when {
        isOut -> "OUT OF STOCK"
        isLow -> "LOW STOCK"
        else -> "HEALTHY"
    }

    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    val textPrimary = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)

    val denom = maxOf(item.initialQuantity, item.currentQuantity, 1)
    val remainingTarget = (item.currentQuantity.toFloat() / denom.toFloat()).coerceIn(0f, 1f)
    val animatedRemaining by animateFloatAsState(
        targetValue = remainingTarget,
        animationSpec = tween(450, easing = EaseOutCubic),
        label = "stockRemainingProgress"
    )
    val soldCount = item.getItemsSold()
    val itemValue = item.currentQuantity.coerceAtLeast(0) * item.unitPrice.coerceAtLeast(0.0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .inventoryGlass(
                accentColor = if (isOut || isLow) statusColor else (parsedPaletteColor ?: inventoryAccent),
                isDark = isDark,
                shape = appCardShape()
            )
            .testTag("inventory_card_${item.id}"),
        shape = appCardShape(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = null
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Pills: Category + Variety + Stock Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.category.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = inventoryAccent.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f)
                        ) {
                            Text(
                                text = item.category,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = inventoryAccent,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (item.variety.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
                        ) {
                            Text(
                                text = item.variety,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.13f)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Item Name & SKU
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.itemName.ifBlank { "Unnamed Item" },
                    fontSize = 16.5.sp,
                    fontWeight = boostTextWeight(FontWeight.ExtraBold, LocalFontVisibilityLevel.current),
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (item.sku.isNotBlank()) {
                    Text(
                        text = "SKU ${item.sku}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                        maxLines = 1
                    )
                }
            }

            // Quantity & Value Panel + sleek 4.dp remaining-stock bar
            Surface(
                color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.055f) else Color(0xFFF1F5F9).copy(alpha = 0.85f),
                shape = appMediumShape(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Available / Initial",
                                fontSize = 10.5.sp,
                                color = textSecondary
                            )
                            Text(
                                text = "${item.currentQuantity} / ${item.initialQuantity} units",
                                style = TextStyle(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = statusColor,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Sold",
                                fontSize = 10.5.sp,
                                color = textSecondary
                            )
                            Text(
                                text = "$soldCount",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (item.unitPrice > 0) "Rate / Value" else "Unit Price",
                                fontSize = 10.5.sp,
                                color = textSecondary
                            )
                            Text(
                                text = if (item.unitPrice > 0) {
                                    "${AppFormatter.formatMoneyWhole(item.unitPrice)} • ${AppFormatter.formatMoneyWhole(itemValue)}"
                                } else "—",
                                style = TextStyle(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    // Live Booked Demand & Shortage Warning Pills
                    if (demandSummary != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = inventoryAccent.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                                modifier = Modifier.testTag("inventory_booked_chip_${item.id}")
                            ) {
                                Text(
                                    text = "Booked: ${demandSummary.bookedUnits} units",
                                    style = TextStyle(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = inventoryAccent,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (demandSummary.shortageUnits > 0) {
                                val errColor = MaterialTheme.colorScheme.error
                                Surface(
                                    shape = CircleShape,
                                    color = errColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f),
                                    modifier = Modifier.testTag("inventory_shortage_pill_${item.id}")
                                ) {
                                    Text(
                                        text = "Shortage: ${demandSummary.shortageUnits}",
                                        style = TextStyle(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = errColor,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 4.dp remaining-stock progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedRemaining)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                    }
                }
            }

            // Supplier row with quick Call button if contact is present
            if (item.supplierName.isNotBlank() || item.supplierContact.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buildString {
                            append("Supplier: ")
                            append(item.supplierName.ifBlank { item.supplierContact })
                            if (item.supplierName.isNotBlank() && item.supplierContact.isNotBlank()) {
                                append(" • ${item.supplierContact}")
                            }
                        },
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.supplierContact.isNotBlank()) {
                        Surface(
                            color = inventoryAccent.copy(alpha = 0.12f),
                            shape = CircleShape,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onCallSupplier(item.supplierContact) }
                                .testTag("call_supplier_button_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Call supplier",
                                    tint = inventoryAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Call",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = inventoryAccent
                                )
                            }
                        }
                    }
                }
            }

            // Quick Stock Adjuster Strip (-10, +10, +50) + Edit/Delete (48.dp targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickAdjustPill(
                        label = "-10",
                        tint = InvRose,
                        isDark = isDarkOrAmoled,
                        enabled = item.currentQuantity > 0,
                        onClick = { onQuantityAdjust(-10) },
                        modifier = Modifier.testTag("decrease_stock_10_button_${item.id}")
                    )
                    QuickAdjustPill(
                        label = "+10",
                        tint = InvEmerald,
                        isDark = isDarkOrAmoled,
                        enabled = true,
                        onClick = { onQuantityAdjust(10) },
                        modifier = Modifier.testTag("increase_stock_10_button_${item.id}")
                    )
                    QuickAdjustPill(
                        label = "+50",
                        tint = inventoryAccent,
                        isDark = isDarkOrAmoled,
                        enabled = true,
                        onClick = { onQuantityAdjust(50) },
                        modifier = Modifier.testTag("increase_stock_50_button_${item.id}")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_inventory_button_${item.id}")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Item",
                            tint = inventoryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_inventory_button_${item.id}")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Item",
                            tint = InvRose,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAdjustPill(
    label: String,
    tint: Color,
    isDark: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = tint.copy(alpha = if (!enabled) 0.05f else if (isDark) 0.18f else 0.12f),
        shape = CircleShape,
        border = BorderStroke(
            width = 0.75.dp,
            color = tint.copy(alpha = if (!enabled) 0.12f else 0.30f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) tint else tint.copy(alpha = 0.4f),
                fontFeatureSettings = "tnum"
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
