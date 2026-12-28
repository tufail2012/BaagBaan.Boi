package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.data.AppDatabase
import com.example.data.GlobalSearchResult
import com.example.ui.CropViewModel
import com.example.ui.GardenPlanningViewModel
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.util.WhatsAppHelper
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.flowOf
import java.util.Locale

/**
 * Universal Spotlight Search screen.
 * Zero custom wallpaper, floating pill search header with voice mic, multi-dimensional
 * category/status/sort controls, smart discovery state, aggregated totals summary bar,
 * live keyword highlighting, and tactile quick-action result cards.
 */
@Composable
fun GlobalSearchResultsScreen(
    viewModel: CropViewModel,
    gardenPlanningViewModel: GardenPlanningViewModel? = null,
    onBack: () -> Unit,
    onOpenContactDirectory: (() -> Unit)? = null,
    onOpenPayFlowParty: ((String) -> Unit)? = null,
    onOpenInventory: (() -> Unit)? = null,
    onOpenWorkers: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context, scope) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val morphController = com.example.ui.animation.LocalRecordCardMorphController.current

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val searchQuery by viewModel.searchQuery.collectAsState()
    val allCropRecords by viewModel.allRecords.collectAsState()
    val allGardenEntries by remember(gardenPlanningViewModel) {
        gardenPlanningViewModel?.allEntries ?: flowOf(emptyList())
    }.collectAsState(initial = emptyList())
    val allContacts by remember(db) { db.farmerContactDao().getAllContacts() }.collectAsState(initial = emptyList())
    val allPayFlowParties by remember(db) { db.payFlowDao().getAllParties() }.collectAsState(initial = emptyList())
    val allPayFlowTransactions by remember(db) { db.payFlowDao().getAllTransactions() }.collectAsState(initial = emptyList())
    val allInventoryItems by viewModel.inventoryItems.collectAsState()
    val allWorkers by remember(db) { db.attendanceDao().getAllWorkers() }.collectAsState(initial = emptyList())

    val payFlowSnapshot = remember(allPayFlowParties, allPayFlowTransactions) {
        computePayFlowUdhaarSnapshot(allPayFlowParties, allPayFlowTransactions)
    }

    var selectedModule by remember { mutableStateOf(SpotlightModuleFilter.ALL) }
    var selectedCategory by remember { mutableStateOf(SpotlightCategoryFilter.ALL) }
    var selectedStatus by remember { mutableStateOf(SpotlightStatusFilter.ALL) }
    var sortOrder by remember { mutableStateOf(SpotlightSortOrder.NEWEST) }
    var todayOnly by remember { mutableStateOf(false) }
    var highValueOnly by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<GlobalSearchResult?>(null) }
    var recentQueries by remember { mutableStateOf(SearchHistoryStore.load(context)) }

    BackHandler {
        when {
            itemToDelete != null -> itemToDelete = null
            else -> onBack()
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    // Voice search launcher (hands-free)
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                viewModel.setSearchQuery(spoken)
                recentQueries = SearchHistoryStore.add(context, spoken)
                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
            }
        }
    }

    // Full searchable universe (memoized)
    val allItems = remember(allCropRecords, allGardenEntries) {
        buildList {
            for (rec in allCropRecords) {
                if (rec.serialNumber !in SPOTLIGHT_AUTO_SERIALS) {
                    add(GlobalSearchResult.Crop(rec))
                }
            }
            for (entry in allGardenEntries) {
                add(GlobalSearchResult.Garden(entry))
            }
        }
    }

    // Discovery chips (top 6 villages & varieties)
    val discoveryData = remember(allItems) {
        computeSpotlightDiscovery(allItems)
    }

    val isActiveTextSearch = searchQuery.isNotBlank()
    val hasExtraFilter = selectedCategory != SpotlightCategoryFilter.ALL ||
        selectedStatus != SpotlightStatusFilter.ALL ||
        todayOnly ||
        highValueOnly

    // Items matching status + smart shortcut flags, then exact-first ranked by searchQuery
    val queryAndStatusMatched = remember(allItems, searchQuery, selectedStatus, todayOnly, highValueOnly, sortOrder) {
        val statusFiltered = allItems.filter { item ->
            matchesSpotlightStatus(item, selectedStatus) &&
                (!todayOnly || isTimestampToday(item.timestamp)) &&
                (!highValueOnly || item.totalAmount >= 50_000.0)
        }
        filterAndRankSpotlightResults(statusFiltered, searchQuery, sortOrder)
    }

    // Live match count per category pill (reflects exact-match exclusivity)
    val categoryCounts = remember(queryAndStatusMatched) {
        val counts = HashMap<SpotlightCategoryFilter, Int>()
        counts[SpotlightCategoryFilter.ALL] = queryAndStatusMatched.size
        for (item in queryAndStatusMatched) {
            val bucket = spotlightBucket(item)
            counts[bucket] = (counts[bucket] ?: 0) + 1
        }
        counts
    }

    // Final filtered & relevance-ranked list (preserves exact-first ordering)
    val finalResults = remember(queryAndStatusMatched, selectedCategory) {
        if (selectedCategory == SpotlightCategoryFilter.ALL) {
            queryAndStatusMatched
        } else {
            queryAndStatusMatched.filter { matchesSpotlightCategory(it, selectedCategory) }
        }
    }

    // Cross-category / cross-status match count when extra filters narrow an active text search
    val unfilteredQueryMatchCount = remember(allItems, searchQuery, sortOrder, isActiveTextSearch, hasExtraFilter) {
        if (isActiveTextSearch && hasExtraFilter) {
            filterAndRankSpotlightResults(allItems, searchQuery, sortOrder).size
        } else {
            0
        }
    }

    val matchedContacts = remember(allContacts, searchQuery) {
        filterContactsForSearch(allContacts, searchQuery)
    }
    val matchedPayFlow = remember(payFlowSnapshot, searchQuery) {
        filterPayFlowForSearch(payFlowSnapshot.computedParties, searchQuery)
    }
    val matchedInventory = remember(allInventoryItems, searchQuery) {
        filterInventoryForSearch(allInventoryItems, searchQuery)
    }
    val matchedWorkers = remember(allWorkers, searchQuery) {
        filterWorkersForSearch(allWorkers, searchQuery)
    }

    val cropMatches = remember(finalResults) { finalResults.filterIsInstance<GlobalSearchResult.Crop>() }
    val gardenMatches = remember(finalResults) { finalResults.filterIsInstance<GlobalSearchResult.Garden>() }

    val showBookings = selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.BOOKINGS
    val showGarden = selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.GARDEN
    val showPayFlow = selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.PAYFLOW
    val showContacts = selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.CONTACTS
    val showInventory = selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.INVENTORY
    val showWorkers = selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.WORKERS

    val moduleCounts = remember(cropMatches, gardenMatches, matchedPayFlow, matchedContacts, matchedInventory, matchedWorkers) {
        mapOf(
            SpotlightModuleFilter.ALL to (cropMatches.size + gardenMatches.size + matchedPayFlow.size + matchedContacts.size + matchedInventory.size + matchedWorkers.size),
            SpotlightModuleFilter.BOOKINGS to cropMatches.size,
            SpotlightModuleFilter.GARDEN to gardenMatches.size,
            SpotlightModuleFilter.PAYFLOW to matchedPayFlow.size,
            SpotlightModuleFilter.CONTACTS to matchedContacts.size,
            SpotlightModuleFilter.INVENTORY to matchedInventory.size,
            SpotlightModuleFilter.WORKERS to matchedWorkers.size
        )
    }

    val totalVisibleAcrossModules = (if (showBookings) cropMatches.size else 0) +
        (if (showGarden) gardenMatches.size else 0) +
        (if (showPayFlow) matchedPayFlow.size else 0) +
        (if (showContacts) matchedContacts.size else 0) +
        (if (showInventory) matchedInventory.size else 0) +
        (if (showWorkers) matchedWorkers.size else 0)

    val isDefaultDiscoveryState = !isActiveTextSearch && !hasExtraFilter && selectedModule == SpotlightModuleFilter.ALL

    val summary = remember(finalResults) {
        computeSpotlightSummary(finalResults)
    }

    // Edge-to-edge wallpaper or matte/AMOLED background
    val wpActive = isWallpaperActiveFor(WallpaperScreen.GLOBAL_SEARCH, isDark = isDark, isAmoled = isAmoled)
    val flatBgColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val searchHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val cardsBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    val listState = rememberLazyListState()
    LaunchedEffect(searchQuery, selectedCategory, selectedStatus, todayOnly, highValueOnly) {
        listState.scrollToItem(0)
    }
    val isHeaderScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerShape = RoundedCornerShape(percent = 50)

    val resetExtraFiltersKeepQuery: () -> Unit = {
        selectedCategory = SpotlightCategoryFilter.ALL
        selectedStatus = SpotlightStatusFilter.ALL
        todayOnly = false
        highValueOnly = false
    }

    val resetAllFilters: () -> Unit = {
        viewModel.setSearchQuery("")
        selectedModule = SpotlightModuleFilter.ALL
        selectedCategory = SpotlightCategoryFilter.ALL
        selectedStatus = SpotlightStatusFilter.ALL
        sortOrder = SpotlightSortOrder.NEWEST
        todayOnly = false
        highValueOnly = false
    }

    val activeFilterLabels = remember(selectedCategory, selectedStatus, todayOnly, highValueOnly) {
        buildList {
            if (selectedCategory != SpotlightCategoryFilter.ALL) add(selectedCategory.shortLabel)
            if (selectedStatus != SpotlightStatusFilter.ALL) add(selectedStatus.label)
            if (todayOnly) add("Today")
            if (highValueOnly) add("₹50k+")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("universal_spotlight_search_screen")
    ) {
        // Scrolling LazyColumn recorded into hazeSource & headerBackdrop for floating search pill
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = searchHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background sibling strictly for cards (never reads headerBackdrop)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .layerBackdrop(cardsBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = accentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.GLOBAL_SEARCH
                    )
                }
            }
            DisablePlatformOverscroll {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
                    .iosElasticOverscroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = statusBarTop + 86.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val emitModuleFilterStrip: LazyListScope.() -> Unit = {
                    item(key = "module_filter_strip") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(SpotlightModuleFilter.entries, key = { "mod_${it.name}" }) { mod ->
                                val isSelected = selectedModule == mod
                                val count = moduleCounts[mod] ?: 0
                                val pillColor = if (mod == SpotlightModuleFilter.ALL) accentColor else mod.accent
                                FilterPillChip(
                                    label = "${mod.label} ($count)",
                                    selected = isSelected,
                                    accentColor = pillColor,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onClick = {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedModule = mod
                                    },
                                    testTag = "spotlight_module_${mod.name.lowercase(Locale.ROOT)}"
                                )
                            }
                        }
                    }
                }

                val emitCrossModuleResults: LazyListScope.() -> Unit = {
                    if (showPayFlow && matchedPayFlow.isNotEmpty()) {
                        item(key = "header_payflow") {
                            SpotlightSectionHeader("PayFlow Parties", matchedPayFlow.size, SpotlightModuleFilter.PAYFLOW.accent)
                        }
                        items(matchedPayFlow, key = { "pf_${it.party.id}" }) { cp ->
                            SpotlightPayFlowResultCard(
                                item = cp,
                                searchQuery = searchQuery,
                                accentColor = accentColor,
                                backdrop = cardsBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onCall = { dialFarmer(context, cp.party.phone) },
                                onWhatsApp = {
                                    val msg = buildString {
                                        append("Asalamualaikum")
                                        if (cp.party.name.isNotBlank()) append(" ${cp.party.name}")
                                        append(",")
                                        if (cp.netBalance > 0.01) {
                                            append(" gentle reminder regarding your pending balance of ${AppFormatter.formatMoneyWhole(cp.netBalance)}.")
                                        }
                                    }
                                    WhatsAppHelper.openWhatsAppChat(context, cp.party.phone, msg) {
                                        Toast.makeText(context, "No valid phone number", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onClick = {
                                    if (searchQuery.trim().length >= 2) {
                                        recentQueries = SearchHistoryStore.add(context, searchQuery)
                                    }
                                    onOpenPayFlowParty?.invoke(cp.party.id)
                                }
                            )
                        }
                    }

                    if (showContacts && matchedContacts.isNotEmpty()) {
                        item(key = "header_contacts") {
                            SpotlightSectionHeader("Contacts", matchedContacts.size, SpotlightModuleFilter.CONTACTS.accent)
                        }
                        items(matchedContacts, key = { "ct_${it.id}" }) { contact ->
                            SpotlightContactResultCard(
                                contact = contact,
                                searchQuery = searchQuery,
                                accentColor = accentColor,
                                backdrop = cardsBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onCall = { dialFarmer(context, contact.phone) },
                                onWhatsApp = {
                                    val msg = "Asalamualaikum${if (contact.name.isNotBlank()) " ${contact.name}" else ""}"
                                    WhatsAppHelper.openWhatsAppChat(context, contact.phone, msg) {
                                        Toast.makeText(context, "No valid phone number", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onClick = {
                                    if (searchQuery.trim().length >= 2) {
                                        recentQueries = SearchHistoryStore.add(context, searchQuery)
                                    }
                                    onOpenContactDirectory?.invoke()
                                }
                            )
                        }
                    }

                    if (showInventory && matchedInventory.isNotEmpty()) {
                        item(key = "header_inventory") {
                            SpotlightSectionHeader("Inventory", matchedInventory.size, SpotlightModuleFilter.INVENTORY.accent)
                        }
                        items(matchedInventory, key = { "inv_${it.id}" }) { inv ->
                            SpotlightInventoryResultCard(
                                item = inv,
                                searchQuery = searchQuery,
                                accentColor = accentColor,
                                backdrop = cardsBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onClick = {
                                    if (searchQuery.trim().length >= 2) {
                                        recentQueries = SearchHistoryStore.add(context, searchQuery)
                                    }
                                    onOpenInventory?.invoke()
                                }
                            )
                        }
                    }

                    if (showWorkers && matchedWorkers.isNotEmpty()) {
                        item(key = "header_workers") {
                            SpotlightSectionHeader("Workers", matchedWorkers.size, SpotlightModuleFilter.WORKERS.accent)
                        }
                        items(matchedWorkers, key = { "wk_${it.workerId}" }) { worker ->
                            SpotlightWorkerResultCard(
                                worker = worker,
                                searchQuery = searchQuery,
                                accentColor = accentColor,
                                backdrop = cardsBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onCall = { dialFarmer(context, worker.phoneNumber) },
                                onClick = {
                                    if (searchQuery.trim().length >= 2) {
                                        recentQueries = SearchHistoryStore.add(context, searchQuery)
                                    }
                                    onOpenWorkers?.invoke()
                                }
                            )
                        }
                    }
                }

                val emitCategoryFilterStrip: LazyListScope.() -> Unit = {
                    item(key = "category_filter_strip") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(SpotlightCategoryFilter.entries, key = { it.name }) { cat ->
                                val isSelected = selectedCategory == cat
                                val count = categoryCounts[cat] ?: 0
                                val pillColor = if (cat == SpotlightCategoryFilter.ALL) accentColor else spotlightCategoryColor(cat)
                                FilterPillChip(
                                    label = "${cat.shortLabel} ($count)",
                                    selected = isSelected,
                                    accentColor = pillColor,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onClick = {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedCategory = cat
                                    },
                                    testTag = "spotlight_cat_${cat.name.lowercase()}"
                                )
                            }
                        }
                    }
                }

                val emitStatusAndSortStrip: LazyListScope.() -> Unit = {
                    item(key = "status_and_sort_strip") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            item(key = "sort_cycle_pill") {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                                    border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.40f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            sortOrder = sortOrder.next()
                                        }
                                        .testTag("spotlight_sort_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.SwapVert,
                                            contentDescription = "Sort order",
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

                            items(SpotlightStatusFilter.entries, key = { it.name }) { status ->
                                val isSelected = selectedStatus == status
                                val chipAccent = when (status) {
                                    SpotlightStatusFilter.PENDING -> Color(0xFFDC2626)
                                    SpotlightStatusFilter.ADVANCE -> Color(0xFFD97706)
                                    SpotlightStatusFilter.PAID,
                                    SpotlightStatusFilter.TRELLIS_DONE -> Color(0xFF059669)
                                    SpotlightStatusFilter.ALL -> accentColor
                                }
                                FilterPillChip(
                                    label = status.label,
                                    selected = isSelected,
                                    accentColor = chipAccent,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onClick = {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        selectedStatus = status
                                    },
                                    testTag = "spotlight_status_${status.name.lowercase()}"
                                )
                            }

                            if (todayOnly) {
                                item(key = "active_today_chip") {
                                    FilterPillChip(
                                        label = "Today ✕",
                                        selected = true,
                                        accentColor = Color(0xFF2563EB),
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onClick = {
                                            haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                            todayOnly = false
                                        },
                                        testTag = "spotlight_clear_today_chip"
                                    )
                                }
                            }

                            if (highValueOnly) {
                                item(key = "active_high_value_chip") {
                                    FilterPillChip(
                                        label = "₹50k+ ✕",
                                        selected = true,
                                        accentColor = Color(0xFFD97706),
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onClick = {
                                            haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                            highValueOnly = false
                                        },
                                        testTag = "spotlight_clear_high_value_chip"
                                    )
                                }
                            }
                        }
                    }
                }

                val emitResultCards: LazyListScope.() -> Unit = {
                    items(
                        items = finalResults,
                        key = { "${it::class.simpleName}_${it.id}_${it.serialNumber}" }
                    ) { item ->
                        SpotlightResultCard(
                            item = item,
                            searchQuery = searchQuery,
                            accentColor = accentColor,
                            backdrop = cardsBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onCall = { dialFarmer(context, item.contactNumber) },
                            onWhatsApp = { sendSpotlightWhatsApp(context, item) },
                            onOpenDetail = {
                                if (searchQuery.trim().length >= 2) {
                                    recentQueries = SearchHistoryStore.add(context, searchQuery)
                                }
                                when (item) {
                                    is GlobalSearchResult.Crop -> {
                                        morphController?.clearCropBounds()
                                        viewModel.openCropRecordDetail(item.record)
                                    }
                                    is GlobalSearchResult.Garden -> {
                                        morphController?.clearGardenBounds()
                                        viewModel.openGardenEntryDetail(item.entry)
                                    }
                                }
                            },
                            onEdit = {
                                if (searchQuery.trim().length >= 2) {
                                    recentQueries = SearchHistoryStore.add(context, searchQuery)
                                }
                                when (item) {
                                    is GlobalSearchResult.Crop -> {
                                        viewModel.loadRecordForEditing(item.record)
                                        onBack()
                                    }
                                    is GlobalSearchResult.Garden -> {
                                        gardenPlanningViewModel?.loadEntryForEdit(item.entry)
                                        viewModel.selectServiceCategory("Garden Planning")
                                        onBack()
                                    }
                                }
                            },
                            onDelete = { itemToDelete = item }
                        )
                    }
                }

                val emitEmptyState: LazyListScope.() -> Unit = {
                    item(key = "empty_no_match") {
                        val parts = buildList {
                            if (searchQuery.isNotBlank()) add("\"$searchQuery\"")
                            if (selectedCategory != SpotlightCategoryFilter.ALL) add(selectedCategory.label)
                            if (selectedStatus != SpotlightStatusFilter.ALL) add(selectedStatus.label)
                            if (todayOnly) add("Today")
                            if (highValueOnly) add("₹50k+")
                        }
                        SpotlightEmptyState(
                            activeSummary = if (parts.isEmpty()) {
                                "Try a different keyword or adjust filters."
                            } else {
                                "No matches for ${parts.joinToString(" · ")}."
                            },
                            accentColor = accentColor,
                            onReset = resetAllFilters
                        )
                    }
                    if (isActiveTextSearch && unfilteredQueryMatchCount > 0) {
                        item(key = "show_all_categories_match_button") {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = {
                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                        resetExtraFiltersKeepQuery()
                                    },
                                    shape = RoundedCornerShape(percent = 50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accentColor,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("spotlight_show_all_categories_button")
                                ) {
                                    Text(
                                        text = "Show $unfilteredQueryMatchCount match${if (unfilteredQueryMatchCount == 1) "" else "es"} in All Categories",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (isActiveTextSearch) {
                    emitModuleFilterStrip()
                    if (hasExtraFilter) {
                        item(key = "active_filter_inline_row") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterPillChip(
                                    label = "Active filter: ${activeFilterLabels.joinToString(", ")} · Clear",
                                    selected = true,
                                    accentColor = accentColor,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onClick = {
                                        haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                        resetExtraFiltersKeepQuery()
                                    },
                                    testTag = "spotlight_clear_active_filter_chip"
                                )
                            }
                        }
                    }

                    if (totalVisibleAcrossModules == 0) {
                        emitEmptyState()
                    } else {
                        if (showBookings && cropMatches.isNotEmpty()) {
                            item(key = "header_bookings") {
                                SpotlightSectionHeader("Bookings", cropMatches.size, SpotlightModuleFilter.BOOKINGS.accent)
                            }
                            items(
                                items = cropMatches,
                                key = { "crop_${it.id}_${it.serialNumber}" }
                            ) { item ->
                                SpotlightResultCard(
                                    item = item,
                                    searchQuery = searchQuery,
                                    accentColor = accentColor,
                                    backdrop = cardsBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onCall = { dialFarmer(context, item.contactNumber) },
                                    onWhatsApp = { sendSpotlightWhatsApp(context, item) },
                                    onOpenDetail = {
                                        if (searchQuery.trim().length >= 2) {
                                            recentQueries = SearchHistoryStore.add(context, searchQuery)
                                        }
                                        morphController?.clearCropBounds()
                                        viewModel.openCropRecordDetail(item.record)
                                    },
                                    onEdit = {
                                        if (searchQuery.trim().length >= 2) {
                                            recentQueries = SearchHistoryStore.add(context, searchQuery)
                                        }
                                        viewModel.loadRecordForEditing(item.record)
                                        onBack()
                                    },
                                    onDelete = { itemToDelete = item }
                                )
                            }
                        }
                        if (showGarden && gardenMatches.isNotEmpty()) {
                            item(key = "header_garden") {
                                SpotlightSectionHeader("Garden Planning", gardenMatches.size, SpotlightModuleFilter.GARDEN.accent)
                            }
                            items(
                                items = gardenMatches,
                                key = { "garden_${it.id}_${it.serialNumber}" }
                            ) { item ->
                                SpotlightResultCard(
                                    item = item,
                                    searchQuery = searchQuery,
                                    accentColor = accentColor,
                                    backdrop = cardsBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    onCall = { dialFarmer(context, item.contactNumber) },
                                    onWhatsApp = { sendSpotlightWhatsApp(context, item) },
                                    onOpenDetail = {
                                        if (searchQuery.trim().length >= 2) {
                                            recentQueries = SearchHistoryStore.add(context, searchQuery)
                                        }
                                        morphController?.clearGardenBounds()
                                        viewModel.openGardenEntryDetail(item.entry)
                                    },
                                    onEdit = {
                                        if (searchQuery.trim().length >= 2) {
                                            recentQueries = SearchHistoryStore.add(context, searchQuery)
                                        }
                                        gardenPlanningViewModel?.loadEntryForEdit(item.entry)
                                        viewModel.selectServiceCategory("Garden Planning")
                                        onBack()
                                    },
                                    onDelete = { itemToDelete = item }
                                )
                            }
                        }
                        emitCrossModuleResults()
                        if ((showBookings || showGarden) && finalResults.size > 1) {
                            item(key = "summary_bar") {
                                SpotlightSummaryBar(
                                    summary = summary,
                                    accentColor = accentColor,
                                    backdrop = cardsBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled
                                )
                            }
                            emitCategoryFilterStrip()
                            emitStatusAndSortStrip()
                        }
                    }
                } else {
                    // Discovery / browsing mode (blank query)
                    emitModuleFilterStrip()
                    if (selectedModule == SpotlightModuleFilter.ALL || selectedModule == SpotlightModuleFilter.BOOKINGS || selectedModule == SpotlightModuleFilter.GARDEN) {
                        emitCategoryFilterStrip()
                        emitStatusAndSortStrip()
                    }

                    if (isDefaultDiscoveryState) {
                        item(key = "discovery_section") {
                            SpotlightDiscoverySection(
                                recentQueries = recentQueries,
                                discoveryData = discoveryData,
                                accentColor = accentColor,
                                backdrop = cardsBackdrop,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                onSelectQuery = { q ->
                                    viewModel.setSearchQuery(q)
                                    recentQueries = SearchHistoryStore.add(context, q)
                                },
                                onClearHistory = {
                                    recentQueries = SearchHistoryStore.clear(context)
                                },
                                onSelectShortcut = { shortcut ->
                                    when (shortcut) {
                                        SpotlightShortcut.PENDING_DUES -> {
                                            selectedStatus = SpotlightStatusFilter.PENDING
                                        }
                                        SpotlightShortcut.TRELLIS_COMPLETED -> {
                                            selectedCategory = SpotlightCategoryFilter.GARDEN
                                            selectedStatus = SpotlightStatusFilter.TRELLIS_DONE
                                        }
                                        SpotlightShortcut.TODAY_BOOKINGS -> {
                                            todayOnly = true
                                        }
                                        SpotlightShortcut.HIGH_VALUE -> {
                                            highValueOnly = true
                                        }
                                    }
                                }
                            )
                        }
                    } else if (totalVisibleAcrossModules == 0) {
                        emitEmptyState()
                    } else {
                        if ((showBookings || showGarden) && finalResults.isNotEmpty()) {
                            item(key = "summary_bar") {
                                SpotlightSummaryBar(
                                    summary = summary,
                                    accentColor = accentColor,
                                    backdrop = cardsBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled
                                )
                            }
                            if (showBookings && showGarden) {
                                emitResultCards()
                            } else if (showBookings) {
                                items(cropMatches, key = { "bc_${it.id}_${it.serialNumber}" }) { item ->
                                    SpotlightResultCard(
                                        item = item,
                                        searchQuery = searchQuery,
                                        accentColor = accentColor,
                                        backdrop = cardsBackdrop,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onCall = { dialFarmer(context, item.contactNumber) },
                                        onWhatsApp = { sendSpotlightWhatsApp(context, item) },
                                        onOpenDetail = {
                                            morphController?.clearCropBounds()
                                            viewModel.openCropRecordDetail(item.record)
                                        },
                                        onEdit = {
                                            viewModel.loadRecordForEditing(item.record)
                                            onBack()
                                        },
                                        onDelete = { itemToDelete = item }
                                    )
                                }
                            } else if (showGarden) {
                                items(gardenMatches, key = { "bg_${it.id}_${it.serialNumber}" }) { item ->
                                    SpotlightResultCard(
                                        item = item,
                                        searchQuery = searchQuery,
                                        accentColor = accentColor,
                                        backdrop = cardsBackdrop,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        onCall = { dialFarmer(context, item.contactNumber) },
                                        onWhatsApp = { sendSpotlightWhatsApp(context, item) },
                                        onOpenDetail = {
                                            morphController?.clearGardenBounds()
                                            viewModel.openGardenEntryDetail(item.entry)
                                        },
                                        onEdit = {
                                            gardenPlanningViewModel?.loadEntryForEdit(item.entry)
                                            viewModel.selectServiceCategory("Garden Planning")
                                            onBack()
                                        },
                                        onDelete = { itemToDelete = item }
                                    )
                                }
                            }
                        }
                        emitCrossModuleResults()
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            }
        }

        // Scroll blur scrim beneath the floating search pill
        TopHeaderScrollScrim(
            isScrolling = isHeaderScrolled,
            scrollOffset = 0f,
            hazeState = searchHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating Pill Search Bar (3-mode: Liquid Glass / Material 3 Soft Blur / Pure Flat)
        val useLiquidGlassHeader = !MaterialLookPreference.enabled &&
            LiquidGlassPreference.enabled &&
            isGlassSupported() &&
            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        useLiquidGlassHeader -> Modifier
                            .liquidGlassNav(
                                shape = headerShape,
                                backdrop = headerBackdrop,
                                area = LiquidGlassArea.NAV_AND_HEADER
                            )
                            .glassEdge(headerShape, LiquidGlassArea.NAV_AND_HEADER)
                        MaterialLookPreference.enabled -> Modifier.material3SoftBlurSurface(
                            backdrop = headerBackdrop,
                            shape = headerShape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.64f,
                            lightAlpha = 0.72f
                        )
                        else -> Modifier
                            .background(
                                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = headerShape
                            )
                            .border(
                                width = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                shape = headerShape
                            )
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                        onBack()
                    },
                    modifier = Modifier.testTag("spotlight_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search bookings, PayFlow, contacts, stock, workers...",
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(accentColor),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (searchQuery.trim().length >= 2) {
                                    recentQueries = SearchHistoryStore.add(context, searchQuery)
                                }
                                keyboardController?.hide()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("spotlight_search_input")
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            viewModel.setSearchQuery("")
                        },
                        modifier = Modifier.testTag("spotlight_clear_query_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        try {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak name, phone, village, or variety...")
                                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                            }
                            voiceLauncher.launch(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Voice search unavailable on this device", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("spotlight_voice_search_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice search",
                        tint = accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }

    itemToDelete?.let { target ->
        DeleteBookingConfirmationDialog(
            title = "Delete this booking?",
            farmerName = target.farmerName,
            identifier = if (target.serialNumber.isNotBlank()) target.serialNumber else target.serviceType,
            onConfirm = {
                when (target) {
                    is GlobalSearchResult.Crop -> viewModel.deleteRecord(target.record)
                    is GlobalSearchResult.Garden -> gardenPlanningViewModel?.deleteEntry(target.entry)
                }
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null }
        )
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val isPureFlat = !MaterialLookPreference.enabled && !LiquidGlassPreference.enabled
    val isGlassMode = !MaterialLookPreference.enabled && !isPureFlat
    val glassConfig = LocalLiquidGlassConfig.current
    val bgColor = when {
        selected && isGlassMode -> glassConfig.selectionPillColor.copy(
            alpha = glassConfig.selectionPillOpacity.coerceIn(0f, 1f)
        )
        selected -> accentColor
        isAmoled -> Color(0xFF1A1A1E)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.White
    }
    val fgColor = when {
        selected && isGlassMode -> accentColor
        selected -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderColor = when {
        selected && isGlassMode -> if (isDark || isAmoled) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.12f)
        selected -> accentColor
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.35f else 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = bgColor,
        border = BorderStroke(0.75.dp, borderColor),
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
