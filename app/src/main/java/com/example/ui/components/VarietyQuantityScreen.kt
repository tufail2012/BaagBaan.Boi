package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosPressable
import com.example.ui.animation.iosSwipeBack
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.appInputShape
import com.example.ui.theme.boostTextWeight
import com.example.util.VarietyQuantityRow
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

@Composable
fun VarietyQuantityScreen(
    title: String,
    rows: List<VarietyQuantityRow>,
    totalQuantity: Int,
    unitLabel: String,
    isDark: Boolean,
    paletteAccent: Color,
    backdrop: Backdrop? = null,
    hazeState: HazeState? = null,
    totalBookings: Int? = null,
    wallpaperScreen: WallpaperScreen = WallpaperScreen.RECORDS,
    onRenameOrMergeVariety: (suspend (oldVariety: String, newVariety: String) -> Int)? = null,
    onSelectVarietyFilter: ((varietyName: String) -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val fontVis = LocalFontVisibilityLevel.current
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    val isMaterialLook = MaterialLookPreference.enabled
    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val pageBackgroundBrush = remember(flatBgColor) { SolidColor(flatBgColor) }
    val wpActive = isWallpaperActiveFor(wallpaperScreen, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val primaryTextColor = if (isMaterialLook) MaterialTheme.colorScheme.onSurface else if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isMaterialLook) MaterialTheme.colorScheme.onSurfaceVariant else if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF475569)
    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(listState)
    val localHazeState = remember { HazeState() }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor, wpActive) {
        {
            if (!wpActive) {
                drawRect(paintBgColor)
            }
            drawContent()
        }
    }
    // Strictly non-cyclic 2-layer composite backdrop:
    //   - Layer A (closed sibling Box): records ONLY wallpaper / pageBackgroundBrush into ambientBackdrop.
    //   - Layer B (LazyColumn cards): sample ONLY ambientBackdrop (NEVER headerBackdrop).
    //   - Outer composite Box: records Layer A + Layer B into headerBackdrop for floating Top Bar & scrim.
    val ambientBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var editingRow by remember { mutableStateOf<VarietyQuantityRow?>(null) }

    val resolvedTotalBookings = remember(totalBookings, rows) {
        totalBookings ?: rows.sumOf { it.bookingCount }
    }

    val indexedFilteredRows = remember(rows, searchQuery) {
        val ranked = rows.mapIndexed { idx, row -> (idx + 1) to row }
        val q = searchQuery.trim()
        if (q.isEmpty()) ranked
        else ranked.filter { (_, row) -> row.variety.contains(q, ignoreCase = true) }
    }

    val shareTallyText: () -> Unit = {
        val message = buildString {
            appendLine("Asalamualaikum,")
            appendLine("$title — Stock & Dispatch Tally")
            appendLine("Grand Total: ${numberFmt.format(totalQuantity)} $unitLabel (${rows.size} ${if (rows.size == 1) "variety" else "varieties"})")
            if (resolvedTotalBookings > 0) {
                appendLine("Active Bookings: ${numberFmt.format(resolvedTotalBookings)}")
            }
            appendLine()
            rows.forEachIndexed { idx, row ->
                val pct = if (totalQuantity > 0) ((row.quantity.toFloat() / totalQuantity.toFloat()) * 100f).toInt() else 0
                val bookingPart = if (row.bookingCount > 0) " (${row.bookingCount} ${if (row.bookingCount == 1) "booking" else "bookings"})" else ""
                appendLine("${idx + 1}. ${row.variety}: ${numberFmt.format(row.quantity)} $unitLabel · $pct%$bookingPart")
            }
            appendLine()
            append("JazakAllah Khair.")
        }
        shareTextPlain(context, "$title Tally", message)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .iosSwipeBack(enabled = true, onBack = onBack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("variety_quantity_screen")
    ) {
        // Composite capture Box wrapping BOTH Layer A (background) and Layer B (LazyColumn)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = localHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Layer A: Closed background-only sibling Box (NEVER wraps LazyColumn!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(ambientBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = paletteAccent,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = wallpaperScreen
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(pageBackgroundBrush)
                    )
                }
            }

            // Layer B: Scrolling content (cards sample ONLY ambientBackdrop)
            CompositionLocalProvider(
                LocalDropdownGlassBackdrop provides ambientBackdrop,
                LocalAppGlassHazeState provides localHazeState
            ) {
                DisablePlatformOverscroll {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .align(Alignment.TopCenter)
                            .iosElasticOverscroll(allowTopPull = false),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberIosLargeTitleContentTopPadding(),
                            bottom = navBarBottom + 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // iOS 27 Collapsing Large Title
                        item(key = "variety_large_title") {
                            IosLargeTitleBlock(
                                title = title,
                                subtitle = "${rows.size} ${if (rows.size == 1) "variety" else "varieties"} • ${numberFmt.format(totalQuantity)} $unitLabel",
                                isCollapsed = isLargeTitleCollapsed,
                                titleTestTag = "variety_quantity_large_title"
                            )
                        }

                        // Sleek Liquid Glass Hero Summary Card
                        item(key = "variety_hero_card") {
                            VarietyQuantityGlassCard(
                                isDark = isDark,
                                isAmoled = isAmoled,
                                paletteAccent = paletteAccent,
                                backdrop = ambientBackdrop,
                                cornerRadius = 24.dp,
                                tintStrength = if (isDarkOrAmoled) 0.12f else 0.07f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("variety_quantity_total")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "GRAND TOTAL",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    letterSpacing = 0.85.sp
                                                ),
                                                color = secondaryTextColor
                                            )
                                            Text(
                                                text = "${numberFmt.format(totalQuantity)} $unitLabel",
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = paletteAccent,
                                                style = TextStyle(fontFeatureSettings = "tnum"),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        // 1-tap Share Tally pill button
                                        Row(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(percent = 50))
                                                .background(
                                                    paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f)
                                                )
                                                .border(
                                                    width = 0.85.dp,
                                                    color = paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.30f),
                                                    shape = RoundedCornerShape(percent = 50)
                                                )
                                                .iosPressable {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    shareTallyText()
                                                }
                                                .padding(horizontal = 13.dp, vertical = 9.dp)
                                                .testTag("variety_quantity_share_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Share variety tally",
                                                tint = paletteAccent,
                                                keepTint = true,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Share Tally",
                                                fontSize = 12.sp,
                                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                color = paletteAccent,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    // Distinct Varieties & Active Bookings pills
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        VarietyHeroStatPill(
                                            text = "${rows.size} ${if (rows.size == 1) "Variety" else "Varieties"}",
                                            accent = paletteAccent,
                                            isDarkOrAmoled = isDarkOrAmoled,
                                            textColor = primaryTextColor
                                        )
                                        if (resolvedTotalBookings > 0) {
                                            VarietyHeroStatPill(
                                                text = "${numberFmt.format(resolvedTotalBookings)} ${if (resolvedTotalBookings == 1) "Booking" else "Bookings"}",
                                                accent = emerald,
                                                isDarkOrAmoled = isDarkOrAmoled,
                                                textColor = primaryTextColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Quick Search / Filter Bar
                        if (rows.isNotEmpty()) {
                            item(key = "variety_search_bar") {
                                VarietyQuantityGlassCard(
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    paletteAccent = paletteAccent,
                                    backdrop = ambientBackdrop,
                                    cornerRadius = 25.dp,
                                    tintStrength = 0f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("variety_quantity_search_bar")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(start = 15.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search variety",
                                            tint = paletteAccent,
                                            keepTint = true,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "Search variety spelling…",
                                                    fontSize = 13.5.sp,
                                                    color = secondaryTextColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            BasicTextField(
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                singleLine = true,
                                                textStyle = TextStyle(
                                                    color = primaryTextColor,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                cursorBrush = SolidColor(paletteAccent),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("variety_quantity_search_input")
                                            )
                                        }
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = {
                                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                    searchQuery = ""
                                                },
                                                modifier = Modifier.testTag("variety_quantity_search_clear")
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Clear search",
                                                    tint = secondaryTextColor,
                                                    keepTint = true,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (rows.isEmpty()) {
                            item(key = "variety_empty_all") {
                                VarietyQuantityGlassCard(
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    paletteAccent = paletteAccent,
                                    backdrop = ambientBackdrop,
                                    cornerRadius = 20.dp,
                                    tintStrength = 0f,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No varieties entered yet",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = secondaryTextColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 32.dp)
                                    )
                                }
                            }
                        } else if (indexedFilteredRows.isEmpty()) {
                            item(key = "variety_empty_search") {
                                VarietyQuantityGlassCard(
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    paletteAccent = paletteAccent,
                                    backdrop = ambientBackdrop,
                                    cornerRadius = 20.dp,
                                    tintStrength = 0f,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No varieties match \"$searchQuery\"",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = secondaryTextColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 28.dp)
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = indexedFilteredRows,
                                key = { idx, (rank, row) -> "var_${rank}_${row.variety}_$idx" },
                                contentType = { _, _ -> "variety_row" }
                            ) { displayIndex, (rank, row) ->
                                val ratio = if (totalQuantity > 0) {
                                    (row.quantity.toFloat() / totalQuantity.toFloat()).coerceIn(0f, 1f)
                                } else 0f
                                val animatedRatio by animateFloatAsState(
                                    targetValue = ratio,
                                    animationSpec = tween(durationMillis = 380),
                                    label = "variety_bar_$rank"
                                )
                                val pct = (ratio * 100f).toInt()

                                VarietyQuantityGlassCard(
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    paletteAccent = paletteAccent,
                                    backdrop = ambientBackdrop,
                                    cornerRadius = 20.dp,
                                    tintStrength = 0f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (onSelectVarietyFilter != null) {
                                                Modifier.clickable {
                                                    haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                                                    onSelectVarietyFilter(row.variety)
                                                    onBack()
                                                }
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .testTag("variety_quantity_row_$displayIndex")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                start = 14.dp,
                                                end = if (onRenameOrMergeVariety != null) 4.dp else 14.dp,
                                                top = 12.dp,
                                                bottom = 13.dp
                                            ),
                                        verticalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            // Rank badge circle
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        paletteAccent.copy(
                                                            alpha = if (rank == 1) {
                                                                if (isDarkOrAmoled) 0.28f else 0.16f
                                                            } else {
                                                                if (isDarkOrAmoled) 0.16f else 0.10f
                                                            }
                                                        )
                                                    )
                                                    .border(
                                                        width = 0.75.dp,
                                                        color = paletteAccent.copy(alpha = if (rank == 1) 0.45f else 0.22f),
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "#$rank",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = paletteAccent,
                                                    maxLines = 1
                                                )
                                            }

                                            // Variety name & booking count
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = row.variety,
                                                    fontSize = 14.5.sp,
                                                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                                    color = primaryTextColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (row.bookingCount > 0) {
                                                    Text(
                                                        text = "${row.bookingCount} ${if (row.bookingCount == 1) "booking" else "bookings"}",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = secondaryTextColor,
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            // Quantity pill in paletteAccent
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.11f),
                                                border = BorderStroke(0.75.dp, paletteAccent.copy(alpha = 0.34f))
                                            ) {
                                                Text(
                                                    text = "${numberFmt.format(row.quantity)} $unitLabel",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = paletteAccent,
                                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }

                                            if (onRenameOrMergeVariety != null) {
                                                IconButton(
                                                    onClick = {
                                                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                                        editingRow = row
                                                    },
                                                    modifier = Modifier.testTag("variety_edit_button_$displayIndex")
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Rename or merge ${row.variety}",
                                                        tint = paletteAccent,
                                                        keepTint = true,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // "% of total" proportional horizontal bar
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(end = if (onRenameOrMergeVariety != null) 10.dp else 0.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .background(
                                                        paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f)
                                                    )
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .fillMaxWidth(
                                                            animatedRatio.coerceAtLeast(if (row.quantity > 0) 0.03f else 0f)
                                                        )
                                                        .clip(RoundedCornerShape(percent = 50))
                                                        .background(paletteAccent)
                                                )
                                            }
                                            Text(
                                                text = "$pct% of total",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = secondaryTextColor,
                                                style = TextStyle(fontFeatureSettings = "tnum"),
                                                maxLines = 1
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

        // Top Progressive Scroll Scrim + Lineless iOS 27 Floating Top Bar (OUTSIDE headerBackdrop Box)
        TopHeaderScrollScrim(
            isScrolling = isLargeTitleCollapsed,
            hazeState = localHazeState,
            accentColor = paletteAccent,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        IosCompactFloatingTopBar(
            title = title,
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = localHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "variety_quantity_back_button",
            titleTestTag = "variety_quantity_title",
            backIconTint = paletteAccent,
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        shareTallyText()
                    },
                    modifier = Modifier.testTag("variety_quantity_topbar_share_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share variety tally",
                        tint = paletteAccent,
                        keepTint = true,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )

        // Bulk Rename / Merge Variety Liquid Glass MorphAlertDialog
        editingRow?.let { targetRow ->
            if (onRenameOrMergeVariety != null) {
                CompositionLocalProvider(
                    LocalDropdownGlassBackdrop provides null,
                    LocalAppGlassHazeState provides null
                ) {
                    RenameOrMergeVarietyDialog(
                        targetRow = targetRow,
                        allRows = rows,
                        unitLabel = unitLabel,
                        paletteAccent = paletteAccent,
                        emerald = emerald,
                        isDarkOrAmoled = isDarkOrAmoled,
                        numberFmt = numberFmt,
                        onDismiss = { editingRow = null },
                        onConfirm = { newSpelling, onComplete ->
                            scope.launch {
                                val updatedCount = withContext(Dispatchers.IO) {
                                    onRenameOrMergeVariety(targetRow.variety, newSpelling)
                                }
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                onComplete()
                                editingRow = null
                                val label = if (updatedCount == 1) "booking" else "bookings"
                                Toast.makeText(
                                    context,
                                    "Updated $updatedCount $label to '$newSpelling'",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Updates an in-memory variety breakdown list immediately after a bulk rename or merge
 * succeeds in Room/Firestore so the standalone overlay reflects the change without closing.
 */
internal fun mergeVarietyRowsAfterRename(
    rows: List<VarietyQuantityRow>,
    oldName: String,
    newName: String
): List<VarietyQuantityRow> {
    val cleanOld = oldName.trim()
    val cleanNew = newName.trim()
    if (cleanOld.isEmpty() || cleanNew.isEmpty()) return rows
    val mergedByKey = linkedMapOf<String, VarietyQuantityRow>()
    rows.forEach { row ->
        val renamed = if (row.variety.trim().equals(cleanOld, ignoreCase = true)) cleanNew else row.variety
        val key = renamed.trim().lowercase(Locale.ROOT)
        val existing = mergedByKey[key]
        if (existing == null) {
            mergedByKey[key] = row.copy(variety = renamed)
        } else {
            mergedByKey[key] = existing.copy(
                quantity = existing.quantity + row.quantity,
                bookingCount = existing.bookingCount + row.bookingCount
            )
        }
    }
    return mergedByKey.values.sortedWith(
        compareByDescending<VarietyQuantityRow> { it.quantity }.thenBy { it.variety }
    )
}

@Composable
private fun VarietyHeroStatPill(
    text: String,
    accent: Color,
    isDarkOrAmoled: Boolean,
    textColor: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(accent.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f))
            .border(
                width = 0.75.dp,
                color = accent.copy(alpha = if (isDarkOrAmoled) 0.30f else 0.22f),
                shape = RoundedCornerShape(percent = 50)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun RenameOrMergeVarietyDialog(
    targetRow: VarietyQuantityRow,
    allRows: List<VarietyQuantityRow>,
    unitLabel: String,
    paletteAccent: Color,
    emerald: Color,
    isDarkOrAmoled: Boolean,
    numberFmt: NumberFormat,
    onDismiss: () -> Unit,
    onConfirm: (newSpelling: String, onComplete: () -> Unit) -> Unit
) {
    val haptics = rememberHaptics()
    var newName by remember(targetRow.variety) { mutableStateOf(targetRow.variety) }
    var isUpdating by remember { mutableStateOf(false) }

    val otherVarieties = remember(allRows, targetRow.variety) {
        allRows
            .filter { !it.variety.equals(targetRow.variety, ignoreCase = true) }
            .sortedByDescending { it.quantity }
    }
    val trimmed = newName.trim()
    val mergeTarget = remember(trimmed, otherVarieties) {
        if (trimmed.isEmpty()) null
        else otherVarieties.firstOrNull { it.variety.equals(trimmed, ignoreCase = true) }
    }
    val canConfirm = !isUpdating && trimmed.isNotEmpty() && trimmed != targetRow.variety

    MorphAlertDialog(
        onDismissRequest = { if (!isUpdating) onDismiss() },
        title = {
            Text(
                text = "Rename or Merge Variety",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Renaming '${targetRow.variety}' will update all matching bookings in this book.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = newName,
                    onValueChange = { if (!isUpdating) newName = it },
                    label = { Text("Canonical Variety Spelling") },
                    singleLine = true,
                    enabled = !isUpdating,
                    shape = appInputShape(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_variety_input")
                )

                // Live Merge Preview badge
                if (mergeTarget != null) {
                    val combinedTotal = targetRow.quantity + mergeTarget.quantity
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(emerald.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f))
                            .border(
                                width = 0.85.dp,
                                color = emerald.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.34f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("rename_variety_merge_preview"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.MergeType,
                            contentDescription = null,
                            tint = emerald,
                            keepTint = true,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Will merge into '${mergeTarget.variety}' • Combined total: ${numberFmt.format(combinedTotal)} $unitLabel",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = emerald
                        )
                    }
                }

                if (otherVarieties.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Quick Merge with Existing Variety",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(otherVarieties, key = { "merge_chip_${it.variety}" }) { candidate ->
                                val isChosen = trimmed.equals(candidate.variety, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = if (isChosen) emerald else paletteAccent.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (isChosen) emerald else paletteAccent.copy(alpha = 0.32f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable(enabled = !isUpdating) {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            newName = candidate.variety
                                        }
                                        .testTag("merge_chip_${candidate.variety.lowercase(Locale.ROOT).replace(' ', '_')}")
                                ) {
                                    Text(
                                        text = "${candidate.variety} (${numberFmt.format(candidate.quantity)})",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    onDismiss()
                },
                enabled = !isUpdating
            ) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    isUpdating = true
                    onConfirm(trimmed) { isUpdating = false }
                },
                enabled = canConfirm,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mergeTarget != null) emerald else paletteAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("rename_variety_confirm_button")
            ) {
                if (isUpdating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isUpdating) "Updating…" else "Update All Bookings",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    )
}

@Composable
private fun VarietyQuantityGlassCard(
    isDark: Boolean,
    isAmoled: Boolean,
    paletteAccent: Color,
    backdrop: Backdrop?,
    cornerRadius: androidx.compose.ui.unit.Dp = 20.dp,
    tintStrength: Float = 0f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(cornerRadius)
    val isMaterialLook = MaterialLookPreference.enabled
    val glassOn = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS) &&
        backdrop != null

    val baseSurface = when {
        isAmoled -> Color(0xFF141416)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.White
    }
    val flatBorder = when {
        isAmoled -> Color.White.copy(alpha = 0.10f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
    }

    Box(
        modifier = modifier
            .clip(cardShape)
            .then(
                when {
                    glassOn -> Modifier
                        .recordsLiquidGlass(
                            backdrop = backdrop,
                            shape = cardShape,
                            area = LiquidGlassArea.RECORDS_AND_CARDS
                        )
                        .then(
                            if (tintStrength > 0f) {
                                Modifier.background(
                                    Brush.verticalGradient(
                                        listOf(
                                            paletteAccent.copy(alpha = tintStrength),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = cardShape
                                )
                            } else Modifier
                        )
                    isMaterialLook -> Modifier
                        .material3SoftBlurSurface(
                            backdrop = backdrop,
                            shape = cardShape,
                            blurRadius = 20.dp,
                            darkAlpha = if (isAmoled) 0.84f else 0.72f,
                            lightAlpha = 0.88f
                        )
                        .border(BorderStroke(0.75.dp, flatBorder), shape = cardShape)
                    else -> Modifier
                        .background(baseSurface, shape = cardShape)
                        .border(BorderStroke(0.75.dp, flatBorder), shape = cardShape)
                }
            )
    ) {
        content()
    }
}
