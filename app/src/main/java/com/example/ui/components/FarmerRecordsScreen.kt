package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.ui.animation.iosPressable
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.util.rememberScrollHapticFeedback
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import com.example.util.MapHelper
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appSmallShape
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.HazeMaterials
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.example.ui.components.BrandedPullToRefreshBox
import com.example.data.CropRecord
import com.example.data.calculateRemainingBalance
import com.example.data.calculateTotalAmount
import com.example.data.calculateTotalAmountMultiVariety
import com.example.data.isPaymentCleared
import com.example.data.parseVarietyLines
import com.example.ui.CropViewModel
import com.example.util.RootstockFilter
import com.example.util.countedQuantity
import com.example.util.varietyQuantityRowsForRecords
import androidx.compose.runtime.saveable.rememberSaveable
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FarmerRecordsScreen(
    viewModel: CropViewModel,
    modifier: Modifier = Modifier,
    pageCategory: String = "",
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    backdrop: Backdrop? = null,
    contentBackdrop: LayerBackdrop? = null,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
) {
    android.util.Log.d("RECORDS_DEBUG", "FarmerRecordsScreen started - consuming recordsBackdrop: ${backdrop != null}, contentBackdrop: ${contentBackdrop != null}")
    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current
    val density = LocalDensity.current
    var floatingControlsHeightPx by remember { mutableStateOf(0) }
    val floatingControlsHeightDp = with(density) { floatingControlsHeightPx.toDp() }
    val recordsBackdrop = backdrop
    val fabEffectiveBackdrop = contentBackdrop ?: recordsBackdrop
    val records by viewModel.filteredRecords.collectAsState()
    val searchQuery by viewModel.recordsSearchQuery.collectAsState()
    val selectedPaymentFilter by viewModel.selectedPaymentFilter.collectAsState()
    val selectedService by viewModel.selectedService.collectAsState()
    val effectiveCategory = pageCategory.ifBlank { selectedService }
    val selectedRootstockFilter by viewModel.selectedRootstockFilter.collectAsState()
    val showRootstockFilter = effectiveCategory.equals("Local Plants", ignoreCase = true) ||
        effectiveCategory.equals("Imported", ignoreCase = true)
    val rootstockFilterOptions by viewModel.rootstockFilterOptions.collectAsState()
    val selectedPruningSubTab by viewModel.selectedPruningSubTab.collectAsState()
    val selectedRootstockSubTab by viewModel.selectedRootstockSubTab.collectAsState()
    val selectedGenevaOption by viewModel.selectedGenevaOption.collectAsState()
    var recordToDelete by remember { mutableStateOf<CropRecord?>(null) }

    listState.rememberScrollHapticFeedback()

    LaunchedEffect(selectedService, selectedPruningSubTab, selectedRootstockSubTab, selectedGenevaOption, selectedPaymentFilter, selectedRootstockFilter) {
        listState.scrollToItem(0)
    }

    val context = LocalContext.current

    val bookTitleName = when {
        effectiveCategory.equals("Pruning", ignoreCase = true) -> selectedPruningSubTab
        effectiveCategory.equals("Rootstocks", ignoreCase = true) -> {
            if (selectedRootstockSubTab.startsWith("Geneva") && selectedGenevaOption != null) {
                "Geneva ($selectedGenevaOption)"
            } else {
                selectedRootstockSubTab
            }
        }
        effectiveCategory.equals("Imported", ignoreCase = true) -> "Imported Plants"
        else -> effectiveCategory
    }

    val bookTitle = if (effectiveCategory.equals("Imported", ignoreCase = true)) "Imported Plants" else "$bookTitleName Recording Book"

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val searchShape = appInputShape()
    val isPruning = effectiveCategory.equals("Pruning", ignoreCase = true)
    val isSiteVisit = effectiveCategory.equals("Site Visit", ignoreCase = true)

    val accentColorHex by viewModel.accentColorHex.collectAsState()
    val isMaterialLookRecords = com.example.ui.theme.MaterialLookPreference.enabled
    val materialRecordsPrimary = MaterialTheme.colorScheme.primary
    val paletteColor = materialRecordsPrimary

    val animatedItemIds = remember(bookTitle, selectedPaymentFilter, searchQuery, selectedRootstockFilter) { mutableSetOf<Any>() }

    // Dynamic Computation of 4 Summary Metrics across records (respecting active filters/search)
    val totalPayment = remember(records) {
        records.sumOf { it.calculateTotalAmountMultiVariety() }
    }
    val receivedPayment = remember(records) {
        records.sumOf { it.amountPaid }
    }
    val pendingPayment = remember(records) {
        records.sumOf { if (it.isCancelled || it.paymentStatus.equals("Cancelled", ignoreCase = true)) 0.0 else it.calculateRemainingBalance() }
    }
    val totalQuantity = remember(records) {
        records.sumOf { it.countedQuantity() }
    }
    val quantityUnitLabel = remember(effectiveCategory) {
        when {
            effectiveCategory.equals("Site Visit", ignoreCase = true) -> "Visits"
            effectiveCategory.equals("Rootstocks", ignoreCase = true) || effectiveCategory.contains("Rootstock", ignoreCase = true) -> "Roots"
            else -> "Plants"
        }
    }
    var showVarietyQuantity by rememberSaveable { mutableStateOf(false) }
    val varietyRows = remember(records) { varietyQuantityRowsForRecords(records) }

    var isInitialLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    androidx.compose.runtime.LaunchedEffect(records) {
        if (records.isNotEmpty()) {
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

    LaunchedEffect(records, isInitialLoading) {
        withFrameNanos { }
        contentVersion++
    }

    BrandedPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (isRefreshing) return@BrandedPullToRefreshBox
            isRefreshing = true
            coroutineScope.launch {
                try {
                    delay(500)
                } catch (_: Exception) {
                } finally {
                    isRefreshing = false
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) {
        // Unified container with hazeSource so list items dynamically blur under sticky top bar and bottom nav
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (effectiveHazeState != null) {
                        Modifier.hazeSource(state = effectiveHazeState)
                    } else Modifier
                )
        ) {
            val isRootstocks = effectiveCategory.equals("Rootstocks", ignoreCase = true)
            val subTabTransitionKey = when {
                isPruning -> "pruning:$selectedPruningSubTab"
                isRootstocks -> "rootstock:$selectedRootstockSubTab:${selectedGenevaOption.orEmpty()}"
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

            android.util.Log.d("RECORDS_DEBUG", "Creating Records LazyColumn")
            // Scrollable content (Entire screen in unified scroll flow).
            // Backdrop capture and scrollGlassSource stay on the outer Box so the pinned pill bars never jitter during sub-tab transitions.
            Box(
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
                    label = "recordsSubTabContent"
                ) { targetKey ->
                    val exitingListState = remember(targetKey) {
                        androidx.compose.foundation.lazy.LazyListState(
                            firstVisibleItemIndex = listState.firstVisibleItemIndex,
                            firstVisibleItemScrollOffset = listState.firstVisibleItemScrollOffset
                        )
                    }
                    val effectiveListState = if (targetKey == subTabTransitionKey) listState else exitingListState

                    LazyColumn(
                        state = effectiveListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            top = rememberScrollUnderHeaderTopPadding() + floatingControlsHeightDp,
                            bottom = 110.dp
                        )
                    ) {
                    // Unified Controls Header: Sub-Tabs, Switcher, Header Pill, Search Bar, and 4 Summary Metric Cards
                    // Sits directly on the single continuous background canvas and scrolls together with records
                    item(key = "records_header_controls") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 3. Sub-Header Recording Book Pill
                        android.util.Log.d("RECORDS_DEBUG", "Rendering Records RecordingBookHeader")
                        RecordingBookHeader(
                            title = bookTitle,
                            count = records.size,
                            hazeState = effectiveHazeState,
                            backdrop = recordsBackdrop
                        )
                        android.util.Log.d("RECORDS_DEBUG", "Rendering Records SearchBarWithStatusFilter")
                        SearchBarWithStatusFilter(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setRecordsSearchQuery(it) },
                            selectedFilter = selectedPaymentFilter,
                            onFilterSelected = { viewModel.setPaymentFilter(it) },
                            placeholderText = "Search by farmer name, phone, serial no...",
                            isDark = isDark,
                            testTagPrefix = "crop_search",
                            hazeState = effectiveHazeState,
                            backdrop = recordsBackdrop,
                            leadingFilterContent = if (showRootstockFilter) {
                                {
                                    RootstockFilterDropdown(
                                        selectedFilter = selectedRootstockFilter,
                                        options = rootstockFilterOptions,
                                        onFilterSelected = { viewModel.setRootstockFilter(it) },
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        testTagPrefix = "crop_rootstock_filter",
                                        hazeState = effectiveHazeState,
                                        backdrop = recordsBackdrop
                                    )
                                }
                            } else null
                        )
                        // 2x2 Metric Grid Component placed directly below Search Bar
                        android.util.Log.d("RECORDS_DEBUG", "Rendering Records SummaryMetricCards")
                        RecordsSummaryMetricCards(
                            totalPayment = totalPayment,
                            receivedPayment = receivedPayment,
                            pendingPayment = pendingPayment,
                            totalQuantity = totalQuantity,
                            quantityLabel = quantityUnitLabel,
                            isDark = isDark,
                            paletteAccent = paletteColor,
                            hazeState = effectiveHazeState,
                            backdrop = recordsBackdrop,
                            onTotalQuantityClick = { showVarietyQuantity = true }
                        )
                    }
                }

                // Records List, Shimmer Skeleton Loading, or Empty State
                if (records.isEmpty()) {
                    if (isInitialLoading) {
                        items(4) {
                            SkeletonCard(isDark = isDark, lineCount = 4, hasActionRow = true)
                        }
                    } else {
                        item {
                            StaggeredEntranceWrapper(
                                itemId = "empty_records_${bookTitle}",
                                index = 0,
                                animatedItemIds = animatedItemIds
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = if (effectiveCategory.equals("Rootstocks", ignoreCase = true)) Icons.Default.Spa else Icons.Default.Park,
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
                                                showRootstockFilter && selectedRootstockFilter != RootstockFilter.All ->
                                                    "No records in $bookTitleName match the selected rootstock (${selectedRootstockFilter.displayName(rootstockFilterOptions)})."
                                                searchQuery.isNotBlank() || selectedPaymentFilter != "All Records" ->
                                                    "No records in $bookTitleName match your search/filter criteria."
                                                else ->
                                                    "No entries saved in the $bookTitleName Recording Book yet. Create a new entry under $bookTitleName to add it here."
                                            },
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(
                                            onClick = { viewModel.setViewMode(0) },
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Text("Add New Entry to $bookTitleName")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(records, key = { _, record -> record.id }) { index, record ->
                        StaggeredEntranceWrapper(
                            itemId = record.id,
                            index = index,
                            animatedItemIds = animatedItemIds,
                            modifier = Modifier.animateItem()
                        ) {
                            SwipeableRecordItem(
                                record = record,
                                onDelete = { recordToDelete = record }
                            ) {
                                android.util.Log.d("RECORDS_DEBUG", "Rendering FarmerRecordCard id=${record.id}, farmer=${record.farmerName}")
                                FarmerRecordCard(
                                    record = record,
                                    searchQuery = searchQuery,
                                    onCallFarmer = {
                                        if (record.contactNumber.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:${record.contactNumber}")
                                            }
                                            context.startActivity(intent)
                                        }
                                    },
                                    onEdit = { viewModel.loadRecordForEditing(record) },
                                    onDelete = { recordToDelete = record },
                                    onOpenDetail = { viewModel.openCropRecordDetail(record) },
                                    hazeState = effectiveHazeState,
                                    backdrop = recordsBackdrop,
                                    paletteColor = paletteColor
                                )
                            }
                        }
                    }
                }
            }
                }
            }

            val viewMode by viewModel.viewMode.collectAsState()
            val isEditing = viewModel.editingRecordId.collectAsState().value != null
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = rememberScrollUnderHeaderTopPadding())
                    .onSizeChanged { floatingControlsHeightPx = it.height },
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Liquid Glass Switcher (New Entry / Records)
                if (effectiveHazeState != null) {
                    android.util.Log.d("RECORDS_DEBUG", "Rendering Records AgriSegmentedControl")
                    AgriSegmentedControl(
                        selectedMode = viewMode,
                        onModeSelected = { viewModel.setViewMode(it) },
                        hazeState = effectiveHazeState,
                        newEntryLabel = if (isEditing) "Edit Entry" else "New Entry",
                        recordsLabel = "Records (${records.size})",
                        accentColor = paletteColor,
                        backdrop = recordsBackdrop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 2. Dedicated Sub-Tabs for Pruning & Rootstocks (baked directly into this page so they glide in lockstep)
                if (effectiveCategory.equals("Pruning", ignoreCase = true)) {
                    android.util.Log.d("RECORDS_DEBUG", "Rendering Records SubTabs (Pruning)")
                    PruningSubTabs(
                        selectedSubTab = selectedPruningSubTab,
                        onSelectSubTab = { viewModel.selectPruningSubTab(it) },
                        accentColor = paletteColor,
                        hazeState = effectiveHazeState,
                        backdrop = recordsBackdrop,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (effectiveCategory.equals("Rootstocks", ignoreCase = true)) {
                    android.util.Log.d("RECORDS_DEBUG", "Rendering Records SubTabs (Rootstocks)")
                    RootstockSubTabs(
                        selectedSubTab = selectedRootstockSubTab,
                        selectedGenevaOption = selectedGenevaOption,
                        onSelectSubTab = { subTab, genevaOpt ->
                            viewModel.selectRootstockSubTab(subTab, genevaOpt)
                        },
                        accentColor = paletteColor,
                        hazeState = effectiveHazeState,
                        backdrop = recordsBackdrop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Target Component 4: Floating Action Button (FAB)
            android.util.Log.d("RECORDS_DEBUG", "Rendering Records FAB")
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
                            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                        }
                    }
                    Surface(
                        onClick = { viewModel.setViewMode(0) },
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
                                            spotColor = paletteColor.copy(alpha = 0.3f)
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
                            .testTag("fab_add_crop_record")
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
                                tint = paletteColor,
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
            android.util.Log.d("RECORDS_DEBUG", "Rendering Records Scroll-to-Top button")
            AnimatedVisibility(
                visible = listState.firstVisibleItemIndex > 2,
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
                            coroutineScope.launch {
                                listState.animateScrollToItem(0)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Scroll to top",
                        tint = paletteColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (showVarietyQuantity) {
                VarietyQuantityScreen(
                    title = quantityUnitLabel + " by Variety",
                    rows = varietyRows,
                    totalQuantity = totalQuantity,
                    unitLabel = quantityUnitLabel,
                    isDark = isDark,
                    paletteAccent = paletteColor,
                    backdrop = recordsBackdrop,
                    hazeState = effectiveHazeState,
                    onBack = { showVarietyQuantity = false }
                )
            }
        }
    }

    recordToDelete?.let { rec ->
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = rec.farmerName,
            identifier = if (rec.serialNumber.isNotBlank()) rec.serialNumber else rec.serviceType,
            onConfirm = {
                viewModel.deleteRecord(rec)
                recordToDelete = null
            },
            onDismiss = { recordToDelete = null }
        )
    }
}

private fun openWhatsApp(context: Context, phoneNumber: String) {
    if (phoneNumber.isNotBlank()) {
        com.example.util.WhatsAppHelper.openWhatsAppChat(
            context = context,
            rawPhone = phoneNumber,
            onInvalidNumber = {
                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
                try {
                    context.startActivity(dialIntent)
                } catch (_: Exception) {
                    Toast.makeText(context, "Cannot open dialer or WhatsApp", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FarmerRecordCard(
    record: CropRecord,
    searchQuery: String = "",
    onCallFarmer: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenDetail: () -> Unit,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null,
    paletteColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current
    val haptics = com.example.ui.haptics.rememberHaptics()
    val isDark = isAppInDarkMode()
    var showCardWhatsAppConfirm by remember { mutableStateOf(false) }

    val totalAmount = record.calculateTotalAmount()
    val remBalance = record.calculateRemainingBalance()

    val initial = record.farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    val avatarBgColor = MaterialTheme.colorScheme.primary
    val cardShape = appCardShape()

    // Liquid Frosted Glass Cards (List Items)
    // Refraction Fill: 0.25 opacity tinted with active palette
    val cardFillBrush = Brush.verticalGradient(
        if (isDark) listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            Color(0xFF0F172A).copy(alpha = 0.55f),
            Color(0xFF0F172A).copy(alpha = 0.45f)
        )
        else listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.18f)
        )
    )

    // Specular Edge Highlight: 1px solid rgba(255, 255, 255, 0.3) tinted border
    val cardBorderBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.35f else 0.45f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.15f)
        )
    )

    val statusLabel = when {
        record.isCancelled -> "Cancelled"
        record.isReceived -> "Received"
        record.isPaymentCleared() -> "Fully Paid"
        record.amountPaid > 0 -> "Advance Paid"
        else -> "Pending"
    }

    // Status badges: Semi-transparent frosted pills with vibrant accent text
    val (statusBadgeBg, statusBadgeBorder, statusBadgeText) = when {
        record.isCancelled -> Triple(
            if (isDark) Color(0xFF64748B).copy(alpha = 0.22f) else Color(0xFF64748B).copy(alpha = 0.16f),
            if (isDark) Color(0xFF64748B).copy(alpha = 0.45f) else Color(0xFF64748B).copy(alpha = 0.35f),
            if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
        )
        record.isReceived -> Triple(
            if (isDark) Color(0xFF06B6D4).copy(alpha = 0.22f) else Color(0xFF06B6D4).copy(alpha = 0.16f),
            if (isDark) Color(0xFF06B6D4).copy(alpha = 0.45f) else Color(0xFF06B6D4).copy(alpha = 0.35f),
            if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)
        )
        record.isPaymentCleared() -> Triple(
            if (isDark) Color(0xFF10B981).copy(alpha = 0.22f) else Color(0xFF10B981).copy(alpha = 0.16f),
            if (isDark) Color(0xFF10B981).copy(alpha = 0.45f) else Color(0xFF10B981).copy(alpha = 0.35f),
            if (isDark) Color(0xFF34D399) else Color(0xFF059669)
        )
        record.amountPaid > 0 -> Triple(
            if (isDark) Color(0xFFF59E0B).copy(alpha = 0.22f) else Color(0xFFF59E0B).copy(alpha = 0.16f),
            if (isDark) Color(0xFFF59E0B).copy(alpha = 0.45f) else Color(0xFFF59E0B).copy(alpha = 0.35f),
            if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        )
        else -> Triple(
            if (isDark) Color(0xFFEF4444).copy(alpha = 0.22f) else Color(0xFFEF4444).copy(alpha = 0.16f),
            if (isDark) Color(0xFFEF4444).copy(alpha = 0.45f) else Color(0xFFEF4444).copy(alpha = 0.35f),
            if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
        )
    }

    /* CSS glassmorphism:
     * background: rgba(255, 255, 255, 0.25);
     * -webkit-backdrop-filter: blur(12px);
     * backdrop-filter: blur(12px);
     * border: 1px solid rgba(255, 255, 255, 0.3);
     * box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.05);
     */
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (com.example.ui.theme.MaterialLookPreference.enabled) {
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
                                            HazeTint(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.08f))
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
            .testTag("farmer_record_card_${record.id}")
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
                        text = initial,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Farmer Name & Serial No
                Column(modifier = Modifier.weight(1f)) {
                    HighlightedText(
                        text = record.farmerName.ifBlank { "Farmer Name Not Specified" },
                        query = searchQuery,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        isDark = isDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (record.serialNumber.isNotBlank()) {
                            Surface(
                                shape = appSmallShape(),
                                color = paletteColor.copy(alpha = if (isDark) 0.18f else 0.12f),
                                border = BorderStroke(
                                    1.dp,
                                    paletteColor.copy(alpha = if (isDark) 0.35f else 0.25f)
                                )
                            ) {
                                Text(
                                    text = "#${record.serialNumber}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else paletteColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (record.bookingDate.isNotBlank()) {
                            Text(
                                text = "• ${AppFormatter.formatDisplayDateString(record.bookingDate)}",
                                fontSize = 10.5.sp,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                            )
                        }
                    }
                }

                // Payment Status Badge: Semi-transparent frosted pill with vibrant accent text
                val badgeShape = appSmallShape()
                Box(
                    modifier = Modifier
                        .clip(badgeShape)
                        .background(statusBadgeBg, shape = badgeShape)
                        .border(BorderStroke(1.dp, statusBadgeBorder), shape = badgeShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusBadgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.45f)
            )

            // Address & Contact Info
            val isSiteVisit = record.serviceType.equals("Site Visit", ignoreCase = true) ||
                record.serviceType.equals("Site Visits", ignoreCase = true) ||
                record.serviceType.equals("SiteVisit", ignoreCase = true)
            val isRootstock = record.serviceType.equals("Rootstocks", ignoreCase = true) ||
                record.serviceType.contains("Rootstock", ignoreCase = true)
            val showBookedChip = !isSiteVisit
            val parsedVarietyLines = remember(record.varietyLinesJson) {
                parseVarietyLines(record.varietyLinesJson)
            }
            val bookedCount = if (parsedVarietyLines.isNotEmpty()) {
                parsedVarietyLines.sumOf { it.effectiveQuantity }
            } else {
                record.quantity
            }
            val groupingPref = com.example.ui.theme.DisplayPreferences.numberGrouping
            val formattedBookedCount = remember(bookedCount, groupingPref) {
                AppFormatter.formatNumber(bookedCount)
            }
            val bookedUnit = if (isRootstock) {
                if (bookedCount == 1) "rootstock" else "rootstocks"
            } else {
                "plants"
            }
            val isZeroBooked = bookedCount <= 0
            val bookedChipBg = if (isZeroBooked) {
                if (isDark) Color(0xFF64748B).copy(alpha = 0.20f) else Color(0xFF64748B).copy(alpha = 0.12f)
            } else {
                paletteColor.copy(alpha = if (isDark) 0.20f else 0.12f)
            }
            val bookedChipBorder = if (isZeroBooked) {
                Color(0xFF64748B).copy(alpha = 0.30f)
            } else {
                paletteColor.copy(alpha = 0.30f)
            }
            val bookedChipTextColor = if (isZeroBooked) {
                if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
            } else {
                if (isDark) Color.White else paletteColor
            }

            if (record.farmerAddress.isNotBlank() || showBookedChip) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val fullBookedText = "Booked: $formattedBookedCount $bookedUnit"
                    val useShortBookedLabel = maxWidth < 240.dp || (fullBookedText.length > 22 && maxWidth < 280.dp)
                    val bookedChipText = if (useShortBookedLabel) {
                        "Booked: $formattedBookedCount"
                    } else {
                        fullBookedText
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (record.farmerAddress.isNotBlank()) {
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
                                HighlightedText(
                                    text = record.farmerAddress,
                                    query = searchQuery,
                                    fontSize = 12.sp,
                                    color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    isDark = isDark
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (showBookedChip) {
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
                }
            }

            if (record.location.isNotBlank()) {
                if (MapHelper.isGoogleMapsUrl(record.location)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(appSmallShape())
                            .clickable {
                                MapHelper.openGoogleMaps(context, record.location)
                            }
                            .padding(vertical = 1.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Open in Google Maps",
                            tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "📍 Open Location in Google Maps",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (isSiteVisit) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        HighlightedText(
                            text = "Location: ${record.location}",
                            query = searchQuery,
                            fontSize = 12.sp,
                            color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            isDark = isDark
                        )
                    }
                }
            }

            if (record.contactNumber.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable { onCallFarmer() }
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    HighlightedText(
                        text = record.contactNumber,
                        query = searchQuery,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        isDark = isDark
                    )
                }
            }

            // Specs / Quantity & Price Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val specDetail = buildString {
                    if (record.plantVariety.isNotBlank()) append(record.plantVariety)
                    if (record.rootstock.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(record.rootstock)
                    }
                    val unitLabel = if (record.serviceType.equals("Rootstocks", ignoreCase = true) || record.serviceType.contains("Rootstock", ignoreCase = true)) "Roots" else if (record.serviceType.equals("Site Visit", ignoreCase = true)) "Visits" else "Plants"
                    if (isNotEmpty()) append(" • ")
                    append("${record.quantity} $unitLabel")
                }
                Text(
                    text = specDetail.ifBlank { "${record.quantity} Units" },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (remBalance > 0 && !record.isCancelled) {
                        Surface(
                            shape = appSmallShape(),
                            color = if (isDark) Color(0xFFEF4444).copy(alpha = 0.20f) else Color(0xFFEF4444).copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.30f))
                        ) {
                            Text(
                                text = "Due: ${AppFormatter.formatMoneyWhole(remBalance)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = AppFormatter.formatMoneyWhole(totalAmount),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(
                color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.45f),
                thickness = 1.dp
            )

            // Target Component 4: Uniform Bottom Action Row with Frosted Liquid Glass Buttons
            // 1. WhatsApp, 2. "View Details", 3. Edit, 4. Delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. WhatsApp Action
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
                        .iosPressable {
                            if (record.contactNumber.isNotBlank()) {
                                showCardWhatsAppConfirm = true
                            } else {
                                Toast.makeText(context, "No contact number available", Toast.LENGTH_SHORT).show()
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

                // 2. "View Details" Frosted Pill with Right Arrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), Color(0xFF0F172A).copy(alpha = 0.50f))
                                else listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), Color.White.copy(alpha = 0.25f))
                            ),
                            RoundedCornerShape(percent = 50)
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.35f else 0.45f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                                        Color.White.copy(alpha = 0.15f)
                                    )
                                )
                            ),
                            RoundedCornerShape(percent = 50)
                        )
                        .iosPressable {
                            haptics.play(com.example.ui.haptics.Haptic.Expand, com.example.ui.theme.HapticArea.CARDS_AND_GESTURES)
                            onOpenDetail()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "View Details",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Default.KeyboardArrowRight,
                        contentDescription = "View Details",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // 3. Edit Action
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
                        .iosPressable {
                            haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                            onEdit()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Record",
                        tint = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                        modifier = Modifier.size(17.dp)
                    )
                }

                // 4. Delete Action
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
                        .iosPressable {
                            haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                            onDelete()
                        },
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

    if (showCardWhatsAppConfirm) {
        val extScion = Regex("Scion:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extDiameter = Regex("Root Diameter:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extRootstock = if (record.rootstock.isNotBlank()) record.rootstock else (Regex("Rootstock:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: "")

        WhatsAppTemplateDialog(
            farmerName = record.farmerName.ifBlank { "Farmer" },
            contactNumber = record.contactNumber,
            serviceType = record.serviceType,
            amountPaid = record.amountPaid,
            totalAmount = totalAmount,
            remainingBalance = remBalance,
            paymentStatus = statusLabel,
            serialNumber = if (record.serialNumber.isBlank()) "N/A" else record.serialNumber,
            plantVariety = record.plantVariety,
            scionVariety = extScion.ifBlank { record.plantVariety.ifBlank { "" } },
            rootstock = extRootstock,
            rootDiameter = extDiameter,
            quantity = "${record.quantity}",
            notes = record.notes,
            varietyLinesJson = record.varietyLinesJson,
            expectedDelivery = record.expectedDelivery,
            onDismiss = { showCardWhatsAppConfirm = false }
        )
    }
}

@Composable
private fun DetailChip(label: String, value: String) {
    val isDark = isAppInDarkMode()
    Surface(
        shape = appSmallShape(),
        color = if (isDark) Color(0xFF1E293B) else Color(0xFFF0F4F8)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color(0xFF94A3B8) else Color.Gray
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color.White else Color(0xFF1E293B)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableRecordItem(
    record: CropRecord,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    var showWhatsAppDialog by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    // Swipe right -> Send via WhatsApp
                    if (record.contactNumber.isNotBlank()) {
                        showWhatsAppDialog = true
                    } else {
                        Toast.makeText(
                            context,
                            "No contact number available for ${record.farmerName.ifBlank { "Farmer" }}",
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
                val alignment = if (isStartToEnd) Alignment.CenterStart else Alignment.CenterEnd
                val icon = if (isStartToEnd) Icons.Default.Chat else Icons.Default.DeleteOutline
                val text = if (isStartToEnd) "WhatsApp" else "Delete"
                val trayShape = appCardShape()
                val isDark = isAppInDarkMode()

                /* CSS glassmorphism:
                 * background: rgba(..., 0.25);
                 * -webkit-backdrop-filter: blur(12px);
                 * backdrop-filter: blur(12px);
                 * border: 1px solid rgba(255, 255, 255, 0.3);
                 * box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.05);
                 */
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
                val trayBorderBrush = Brush.horizontalGradient(
                    if (isStartToEnd) {
                        listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color(0xFF86EFAC).copy(alpha = 0.30f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color.Transparent,
                            Color(0xFFFECDD3).copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.35f)
                        )
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = 4.dp,
                            shape = trayShape,
                            spotColor = Color.Black.copy(alpha = 0.05f),
                            ambientColor = Color.Black.copy(alpha = 0.02f)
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
        val totalAmount = record.calculateTotalAmount()
        val remBalance = record.calculateRemainingBalance()
        val statusLabel = when {
            record.isPaymentCleared() -> "Fully Paid"
            record.amountPaid > 0 -> "Advance Paid"
            else -> "Pending"
        }
        val extScion = Regex("Scion:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extDiameter = Regex("Root Diameter:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: ""
        val extRootstock = if (record.rootstock.isNotBlank()) record.rootstock else (Regex("Rootstock:\\s*([^|\\]\n]+)").find(record.notes)?.groupValues?.get(1)?.trim() ?: "")

        WhatsAppTemplateDialog(
            farmerName = record.farmerName.ifBlank { "Farmer" },
            contactNumber = record.contactNumber,
            serviceType = record.serviceType,
            amountPaid = record.amountPaid,
            totalAmount = totalAmount,
            remainingBalance = remBalance,
            paymentStatus = statusLabel,
            serialNumber = if (record.serialNumber.isBlank()) "N/A" else record.serialNumber,
            plantVariety = record.plantVariety,
            scionVariety = extScion.ifBlank { record.plantVariety.ifBlank { "" } },
            rootstock = extRootstock,
            rootDiameter = extDiameter,
            quantity = "${record.quantity}",
            notes = record.notes,
            varietyLinesJson = record.varietyLinesJson,
            expectedDelivery = record.expectedDelivery,
            onDismiss = { showWhatsAppDialog = false }
        )
    }
}
