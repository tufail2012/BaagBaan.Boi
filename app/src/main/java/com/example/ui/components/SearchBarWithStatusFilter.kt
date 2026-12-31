package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.BaagBaanMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import kotlinx.coroutines.delay
import com.example.util.RootstockFilter
import com.example.util.RootstockFilterOption
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.HazeMaterials

val PAYMENT_STATUS_FILTER_OPTIONS = listOf(
    "All Records",
    "Payments Cleared",
    "Payments Pending",
    "Advance Paid"
)

/**
 * Shared SearchBar with Frosted Liquid Glass floating capsule search field
 * and active/inactive frosted glass filter chips.
 */
@Composable
fun SearchBarWithStatusFilter(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String = "Search by farmer name, phone, serial...",
    isDark: Boolean = isAppInDarkMode(),
    testTagPrefix: String = "record_search",
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    showInlineSearchBox: Boolean = true,
    leadingFilterContent: (@Composable RowScope.() -> Unit)? = null
) {
    val haptics = rememberHaptics()
    var dropdownExpanded by remember { mutableStateOf(false) }
    var filterAnchorBounds by remember { mutableStateOf(Rect.Zero) }
    val isFilterActive = selectedFilter != "All Records"
    val isMaterialLook = MaterialLookPreference.enabled
    val capsuleShape = RoundedCornerShape(percent = 50)

    // Specification: Search field floating capsule with rgba(255, 255, 255, 0.25) tinted background and 0.3 rim
    val searchBgBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                Color(0xFF0F172A).copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    }
    val searchRimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.35f else 0.45f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.15f)
        )
    )

    val isRecordsLiquidGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS) &&
        isGlassSupported()

    val searchFilterCluster: @Composable () -> Unit = {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Full-width, roomier Search Field Floating Capsule
        /* CSS glassmorphism:
         * background: rgba(255, 255, 255, 0.25);
         * -webkit-backdrop-filter: blur(12px);
         * backdrop-filter: blur(12px);
         * border: 1px solid rgba(255, 255, 255, 0.3);
         * box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.05);
         */
        if (showInlineSearchBox) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .then(
                    if (isMaterialLook) {
                        Modifier
                            .clip(capsuleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer, shape = capsuleShape)
                            .border(BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant), shape = capsuleShape)
                    } else if (!com.example.ui.theme.LiquidGlassPreference.enabled ||
                        !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                            com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
                        )
                    ) {
                        val flatSearchBg = if (isAppInAmoledMode()) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
                        Modifier
                            .clip(capsuleShape)
                            .background(flatSearchBg, shape = capsuleShape)
                            .border(BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)), shape = capsuleShape)
                    } else if (isGlassSupported()) {
                        Modifier.recordsLiquidGlass(
                            shape = capsuleShape
                        )
                    } else {
                        Modifier
                            .shadow(
                                elevation = 4.dp,
                                shape = capsuleShape,
                                spotColor = Color.Black.copy(alpha = 0.05f),
                                ambientColor = Color.Black.copy(alpha = 0.02f)
                            )
                            .clip(capsuleShape)
                            .then(
                                if (com.example.ui.theme.isRealGlassActive()) {
                                    if (hazeState != null) {
                                        Modifier.hazeEffect(
                                            state = hazeState,
                                            style = dev.chrisbanes.haze.HazeStyle(
                                                blurRadius = 12.dp,
                                                tints = listOf(
                                                    dev.chrisbanes.haze.HazeTint(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.08f)
                                                    )
                                                ),
                                                backgroundColor = Color.Transparent
                                            )
                                        )
                                    } else {
                                        logMissingHazeSource("SearchBarWithStatusFilter.inline")
                                        Modifier
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .background(searchBgBrush, shape = capsuleShape)
                            .border(BorderStroke(1.dp, searchRimBrush), shape = capsuleShape)
                    }
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = placeholderText,
                            fontSize = 14.sp,
                            color = if (isMaterialLook) MaterialTheme.colorScheme.onSurfaceVariant else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMaterialLook) MaterialTheme.colorScheme.onSurface else if (isDark) Color.White else Color(0xFF0F172A)
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassTextMagnifier()
                            .testTag("${testTagPrefix}_input")
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Tick)
                            onSearchQueryChange("")
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear Search",
                            tint = if (isMaterialLook) MaterialTheme.colorScheme.onSurfaceVariant else if (isDark) Color(0xFFCBD5E1) else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                VoiceSearchIconButton(
                    onQueryChange = onSearchQueryChange,
                    accentColor = MaterialTheme.colorScheme.primary,
                    isDark = isDark,
                    buttonSize = 30.dp,
                    iconSize = 16.dp,
                    testTag = "${testTagPrefix}_voice_search_btn"
                )
            }
        }
        }

        // Row 2: Equal 50/50 full-width filter pills row (or full-width Status pill when no leading filter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leadingFilterContent != null) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leadingFilterContent()
                }
            }

            // Filter Dropdown Anchor Button - Exclusive access to payment status filters
            Box(
                modifier = if (leadingFilterContent != null) Modifier.weight(1f) else Modifier.fillMaxWidth()
            ) {
                val filterButtonShape = RoundedCornerShape(percent = 50)
                val filterRecoil = rememberMorphTriggerRecoilController()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .onGloballyPositioned { filterAnchorBounds = it.boundsInWindow() }
                        .morphMenuTriggerRecoil(controller = filterRecoil)
                        .filterPillSurface(
                            isFilterActive = isFilterActive,
                            shape = filterButtonShape,
                            isDark = isDark,
                            hazeState = hazeState,
                            )
                        .clickable {
                            haptics.play(Haptic.Select)
                            dropdownExpanded = true
                        }
                        .padding(horizontal = 14.dp)
                        .testTag("${testTagPrefix}_filter_dropdown_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    val statusFilterLabel = when (selectedFilter) {
                        "All Records" -> "Status: All"
                        "Payments Cleared" -> "Cleared"
                        "Payments Pending" -> "Pending"
                        "Advance Paid" -> "Advance Paid"
                        else -> selectedFilter
                    }
                    val filterContentTint = if (isMaterialLook) {
                        if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    } else if (isFilterActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
                    }
                    val arrowTint = if (isMaterialLook) {
                        if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    } else if (isFilterActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter Records",
                            tint = filterContentTint,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = statusFilterLabel,
                            fontSize = 12.sp,
                            fontWeight = if (isFilterActive) FontWeight.Bold else FontWeight.SemiBold,
                            color = filterContentTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ThemedIcon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = arrowTint,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                MorphPopupMenu(
                    expanded = dropdownExpanded,
                    anchorBounds = filterAnchorBounds,
                    onDismissRequest = { dropdownExpanded = false },
                    width = 235.dp,
                    hazeState = hazeState,
                    triggerRecoil = filterRecoil,
                    modifier = Modifier.testTag("${testTagPrefix}_filter_menu")
                ) {
                    // Header Section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Filter Records",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White.copy(alpha = 0.95f) else Color(0xFF0F172A)
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = if (isDark) 0.10f else 0.20f),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )

                    PAYMENT_STATUS_FILTER_OPTIONS.forEach { option ->
                        val isSelected = selectedFilter == option
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            if (isDark) Color.White.copy(alpha = 0.90f) else Color(0xFF0F172A)
                                        }
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.25f else 0.18f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            },
                            onClick = {
                                onFilterSelected(option)
                                dropdownExpanded = false
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (isSelected) {
                                        Modifier.background(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.10f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    } else Modifier
                                )
                                .testTag("${testTagPrefix}_filter_option_${option.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }
    }
    }

    searchFilterCluster()
}

/**
 * Shared dual-mode pill surface used identically by both the Rootstock and Status filter pills:
 * - Material 3 Soft Blur mode: vendored blur-only frosted surface + soft translucent tint + crisp border.
 * - Liquid Glass mode: recordsLiquidGlass with specular highlights, or translucent Haze/gradient fallback.
 */
@Composable
private fun Modifier.filterPillSurface(
    isFilterActive: Boolean,
    shape: Shape,
    isDark: Boolean,
    hazeState: HazeState?,
): Modifier {
    val isMaterialLook = MaterialLookPreference.enabled
    val fallbackBgBrush = if (isFilterActive) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.25f),
                MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.15f)
            )
        )
    } else if (isDark) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                Color(0xFF0F172A).copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    }
    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.35f else 0.45f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.15f)
        )
    )

    return when {
        isMaterialLook -> this
            .material3SoftBlurSurface(
                    shape = shape,
                blurRadius = 20.dp,
                darkAlpha = if (isFilterActive) 0.28f else 0.56f,
                lightAlpha = if (isFilterActive) 0.32f else 0.68f
            )
            .then(
                if (isFilterActive) {
                    Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.16f),
                            shape = shape
                        )
                        .border(
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.78f else 0.65f)),
                            shape = shape
                        )
                } else Modifier
            )

        !com.example.ui.theme.LiquidGlassPreference.enabled ||
            !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
            ) -> {
            val flatPillBg = if (isFilterActive) {
                MaterialTheme.colorScheme.primaryContainer
            } else if (isAppInAmoledMode()) {
                Color(0xFF141416)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val flatPillBorder = if (isFilterActive) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.70f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
            this
                .clip(shape)
                .background(flatPillBg, shape = shape)
                .border(BorderStroke(0.75.dp, flatPillBorder), shape = shape)
        }

        isGlassSupported() -> this
            .recordsLiquidGlass(
                shape = shape,
                customSurfaceTint = if (isFilterActive) {
                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.30f else 0.20f)
                } else null
            )
            .then(
                if (isFilterActive) {
                    Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f),
                            shape = shape
                        )
                        .border(
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.70f)),
                            shape = shape
                        )
                } else {
                    Modifier.border(
                        BorderStroke(
                            0.9.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.42f else 0.58f),
                                    Color.White.copy(alpha = if (isDark) 0.14f else 0.24f),
                                    Color.White.copy(alpha = if (isDark) 0.06f else 0.12f)
                                )
                            )
                        ),
                        shape = shape
                    )
                }
            )

        else -> this
            .shadow(
                elevation = 4.dp,
                shape = shape,
                spotColor = Color.Black.copy(alpha = 0.05f),
                ambientColor = Color.Black.copy(alpha = 0.02f)
            )
            .clip(shape)
            .then(
                if (com.example.ui.theme.isRealGlassActive()) {
                    if (hazeState != null) {
                        Modifier.hazeEffect(
                            state = hazeState,
                            style = dev.chrisbanes.haze.HazeStyle(
                                blurRadius = 12.dp,
                                tints = listOf(
                                    dev.chrisbanes.haze.HazeTint(
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.08f)
                                    )
                                ),
                                backgroundColor = Color.Transparent
                            )
                        )
                    } else {
                        logMissingHazeSource("SearchBarWithStatusFilter.filterChip")
                        Modifier
                    }
                } else {
                    Modifier
                }
            )
            .background(fallbackBgBrush, shape = shape)
            .border(
                if (isFilterActive) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                } else {
                    BorderStroke(1.dp, rimBrush)
                },
                shape = shape
            )
    }
}

/**
 * Full-width-capable capsule dropdown filter for Rootstock families (M9, MM, Other, Not Specified).
 * Uses the exact same dual-mode Liquid Glass / Material 3 Soft Blur surface and MorphPopupMenu
 * expand animation as the Status filter pill in SearchBarWithStatusFilter.
 */
@Composable
fun RootstockFilterDropdown(
    selectedFilter: RootstockFilter,
    options: List<RootstockFilterOption>,
    onFilterSelected: (RootstockFilter) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    testTagPrefix: String = "rootstock_filter",
    hazeState: HazeState? = LocalAppGlassHazeState.current,
) {
    val haptics = rememberHaptics()
    var dropdownExpanded by remember { mutableStateOf(false) }
    var filterAnchorBounds by remember { mutableStateOf(Rect.Zero) }
    val effectiveDark = isDark || isAmoled
    val isMaterialLook = MaterialLookPreference.enabled
    val isFilterActive = selectedFilter != RootstockFilter.All
    val filterButtonShape = RoundedCornerShape(percent = 50)

    val filterContentTint = if (isMaterialLook) {
        if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    } else if (isFilterActive) {
        MaterialTheme.colorScheme.primary
    } else {
        if (effectiveDark) Color(0xFFCBD5E1) else Color(0xFF334155)
    }
    val arrowTint = if (isMaterialLook) {
        if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    } else if (isFilterActive) {
        MaterialTheme.colorScheme.primary
    } else {
        if (effectiveDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    }

    val rootstockFilterRecoil = rememberMorphTriggerRecoilController()
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .onGloballyPositioned { filterAnchorBounds = it.boundsInWindow() }
                .morphMenuTriggerRecoil(controller = rootstockFilterRecoil)
                .filterPillSurface(
                    isFilterActive = isFilterActive,
                    shape = filterButtonShape,
                    isDark = effectiveDark,
                    hazeState = hazeState,
                    )
                .clickable {
                    haptics.play(Haptic.Select)
                    dropdownExpanded = true
                }
                .padding(horizontal = 14.dp)
                .testTag("${testTagPrefix}_dropdown_btn"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter by Rootstock",
                    tint = filterContentTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = selectedFilter.buttonLabel(options),
                    fontSize = 12.sp,
                    fontWeight = if (isFilterActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = filterContentTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                ThemedIcon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = arrowTint,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        MorphPopupMenu(
            expanded = dropdownExpanded,
            anchorBounds = filterAnchorBounds,
            onDismissRequest = { dropdownExpanded = false },
            width = 235.dp,
            hazeState = hazeState,
            triggerRecoil = rootstockFilterRecoil,
            modifier = Modifier.testTag("${testTagPrefix}_menu")
        ) {
            // Header Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = if (effectiveDark) 0.22f else 0.14f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = null,
                            tint = if (effectiveDark) Color.White else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "Filter by Rootstock",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (effectiveDark) Color.White.copy(alpha = 0.95f) else Color(0xFF0F172A)
                    )
                }
            }

            HorizontalDivider(
                color = Color.White.copy(alpha = if (effectiveDark) 0.10f else 0.20f),
                thickness = 0.8.dp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )

            options.forEach { option ->
                val isSelected = selectedFilter == option.filter
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = option.dropdownLabel,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    if (effectiveDark) Color.White.copy(alpha = 0.90f) else Color(0xFF0F172A)
                                }
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = if (effectiveDark) 0.25f else 0.18f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    },
                    onClick = {
                        onFilterSelected(option.filter)
                        dropdownExpanded = false
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (isSelected) {
                                Modifier.background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (effectiveDark) 0.18f else 0.10f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else Modifier
                        )
                        .testTag("${testTagPrefix}_option_${option.shortLabel.lowercase().replace(" ", "_")}")
                )
            }
        }
    }
}

/**
 * Floating bottom-right Add ("+") FAB stacked directly above a 52.dp circular Liquid Glass Search
 * button. Tapping the Search button smoothly expands it into a full-width floating Liquid Glass
 * search pill docked above the bottom navigation bar (and above the keyboard via imePadding).
 */
@Composable
fun FloatingRecordsAddAndSearchControls(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isSearchExpanded: Boolean,
    onExpandSearch: () -> Unit,
    onCollapseSearch: () -> Unit,
    onAddClick: () -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    hazeState: HazeState?,
    fabTestTag: String,
    testTagPrefix: String,
    placeholderText: String = "Search name, phone, village, serial...",
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val softwareKeyboard = LocalSoftwareKeyboardController.current
    var isSearchFocused by remember { mutableStateOf(false) }

    val isMaterialLook = MaterialLookPreference.enabled
    val navGlassEnabled = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
        isGlassSupported()

    val collapseAction: () -> Unit = {
        focusManager.clearFocus()
        softwareKeyboard?.hide()
        onCollapseSearch()
    }

    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(80)
            try {
                focusRequester.requestFocus()
                softwareKeyboard?.show()
            } catch (_: Exception) {
            }
        }
    }

    if (isSearchExpanded) {
        BackHandler {
            collapseAction()
        }
    }

    val surfaceModifier: @Composable (CornerBasedShape) -> Modifier = { shape ->
        when {
            navGlassEnabled -> Modifier
                .liquidGlassNav(
                    shape = shape,
                    area = LiquidGlassArea.NAV_AND_HEADER
                )
                .glassEdge(shape, LiquidGlassArea.NAV_AND_HEADER)
            isMaterialLook -> Modifier.material3SoftBlurCard(
                shape = shape
            )
            else -> Modifier
                .clip(shape)
                .background(
                    if (isAmoled) Color(0xFF1A1A1E)
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape
                )
                .border(
                    0.75.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    shape
                )
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomEnd
    ) {
        AnimatedContent(
            targetState = isSearchExpanded,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(spring(dampingRatio = 0.85f, stiffness = 360f)) +
                        expandHorizontally(
                            expandFrom = Alignment.End,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
                        )) togetherWith
                        (fadeOut(spring(dampingRatio = 0.9f, stiffness = 420f)) +
                            scaleOut(targetScale = 0.8f))
                } else {
                    (fadeIn(spring(dampingRatio = 0.85f, stiffness = 360f)) +
                        scaleIn(
                            initialScale = 0.82f,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
                        )) togetherWith
                        (fadeOut(spring(dampingRatio = 0.9f, stiffness = 420f)) +
                            shrinkHorizontally(
                                shrinkTowards = Alignment.End,
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
                            ))
                }
            },
            label = "${testTagPrefix}_floating_search_morph"
        ) { expanded ->
            if (!expanded) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // "+" Add Entry FAB on top
                    val fabInteractionSource = remember { MutableInteractionSource() }
                    val isFabPressed by fabInteractionSource.collectIsPressedAsState()
                    val fabPressScale by animateFloatAsState(
                        targetValue = if (isFabPressed) 0.94f else 1f,
                        animationSpec = BaagBaanMotion.spatialFast(),
                        label = "${testTagPrefix}_fab_press_scale"
                    )
                    val fabIconTint = when {
                        navGlassEnabled -> if (isDark || isAmoled) Color.White else accentColor
                        isMaterialLook -> accentColor
                        else -> if (accentColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
                    }
                    val fabSurfaceModifier = when {
                        navGlassEnabled -> Modifier.liquidGlassNav(
                            shape = CircleShape,
                                                        area = LiquidGlassArea.NAV_AND_HEADER
                        )
                        isMaterialLook -> Modifier.material3SoftBlurCard(
                                                        shape = CircleShape
                        )
                        else -> Modifier
                            .clip(CircleShape)
                            .background(accentColor, CircleShape)
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .then(
                                if (navGlassEnabled) {
                                    Modifier.interactiveLiquidPress(shape = CircleShape)
                                } else {
                                    Modifier.graphicsLayer {
                                        scaleX = fabPressScale
                                        scaleY = fabPressScale
                                    }
                                }
                            )
                            .then(fabSurfaceModifier)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = fabInteractionSource,
                                indication = null
                            ) {
                                haptics.play(Haptic.ToggleOn)
                                onAddClick()
                            }
                            .testTag(fabTestTag),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Entry",
                            tint = fabIconTint,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // 52.dp Circular Liquid Glass Search button directly below "+"
                    val searchBtnInteractionSource = remember { MutableInteractionSource() }
                    val isSearchPressed by searchBtnInteractionSource.collectIsPressedAsState()
                    val searchPressScale by animateFloatAsState(
                        targetValue = if (isSearchPressed) 0.93f else 1f,
                        animationSpec = BaagBaanMotion.spatialFast(),
                        label = "${testTagPrefix}_search_btn_press_scale"
                    )
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .then(
                                if (navGlassEnabled) {
                                    Modifier.interactiveLiquidPress(shape = CircleShape)
                                } else {
                                    Modifier.graphicsLayer {
                                        scaleX = searchPressScale
                                        scaleY = searchPressScale
                                    }
                                }
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(surfaceModifier(CircleShape))
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = searchBtnInteractionSource,
                                    indication = null
                                ) {
                                    haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                    onExpandSearch()
                                }
                                .testTag("${testTagPrefix}_floating_search_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search records",
                                tint = if (navGlassEnabled && (isDark || isAmoled)) Color.White else accentColor,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        if (searchQuery.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 5.dp, end = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isDark || isAmoled) Color(0xFF0F172A) else Color.White,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            } else {
                // Expanded Full-Width Floating Liquid Glass Search Pill + Close Circle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val pillShape = RoundedCornerShape(percent = 50)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .then(surfaceModifier(pillShape))
                            .then(
                                if (isSearchFocused) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = accentColor.copy(alpha = 0.70f),
                                        shape = pillShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (isSearchFocused) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = placeholderText,
                                        color = if (isMaterialLook) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else if (isDark || isAmoled) {
                                            Color(0xFFCBD5E1).copy(alpha = 0.78f)
                                        } else {
                                            Color(0xFF64748B)
                                        },
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = if (isDark || isAmoled) Color.White else Color(0xFF0F172A),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    cursorBrush = SolidColor(accentColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassTextMagnifier()
                                        .focusRequester(focusRequester)
                                        .onFocusChanged { isSearchFocused = it.isFocused }
                                        .testTag("${testTagPrefix}_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Tick)
                                        onSearchQueryChange("")
                                    },
                                    modifier = Modifier.testTag("${testTagPrefix}_clear_btn")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            VoiceSearchIconButton(
                                onQueryChange = onSearchQueryChange,
                                accentColor = accentColor,
                                isDark = isDark || isAmoled,
                                buttonSize = 30.dp,
                                iconSize = 16.dp,
                                testTag = "${testTagPrefix}_voice_search_btn"
                            )
                        }
                    }

                    // Circular Collapse/Close button (52.dp)
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .then(surfaceModifier(CircleShape))
                            .clip(CircleShape)
                            .clickable {
                                haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                collapseAction()
                            }
                            .testTag("${testTagPrefix}_close_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close search",
                            tint = if (navGlassEnabled && (isDark || isAmoled)) Color.White else accentColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Centered floating Scroll-to-Top pill button styled consistently across Liquid Glass,
 * Material 3 Soft Blur, and Pure Flat modes with a 48.dp accessible touch target.
 */
@Composable
fun FloatingRecordsScrollToTopButton(
    onClick: () -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    hazeState: HazeState?,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val isMaterialLook = MaterialLookPreference.enabled
    val navGlassEnabled = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
        isGlassSupported()

    val surfaceModifier = when {
        navGlassEnabled -> Modifier
            .liquidGlassNav(
                shape = CircleShape,
                area = LiquidGlassArea.NAV_AND_HEADER
            )
            .glassEdge(CircleShape, LiquidGlassArea.NAV_AND_HEADER)
        isMaterialLook -> Modifier.material3SoftBlurCard(
            shape = CircleShape
        )
        else -> Modifier
            .clip(CircleShape)
            .then(
                if (com.example.ui.theme.isRealGlassActive()) {
                    if (hazeState != null) {
                        Modifier.hazeEffect(state = hazeState, style = HazeMaterials.thin())
                    } else {
                        logMissingHazeSource("SearchBarWithStatusFilter.actionCircle")
                        Modifier
                    }
                } else {
                    Modifier
                }
            )
            .background(
                if (isAmoled) Color(0xFF1A1A1E)
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                CircleShape
            )
            .border(
                0.75.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                CircleShape
            )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .then(surfaceModifier)
            .clip(CircleShape)
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                onClick()
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = "Scroll to top",
            tint = if (navGlassEnabled && (isDark || isAmoled)) Color.White else accentColor,
            modifier = Modifier.size(22.dp)
        )
    }
}

