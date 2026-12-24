package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.MaterialLookPreference
import com.example.util.RootstockFilter
import com.example.util.RootstockFilterOption
import com.kyant.backdrop.Backdrop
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
    backdrop: Backdrop? = null,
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
                    } else if (backdrop != null && isGlassSupported()) {
                        Modifier.recordsLiquidGlass(
                            backdrop = backdrop,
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
                                } else Modifier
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
                            backdrop = backdrop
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
    backdrop: Backdrop?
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
                backdrop = backdrop,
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

        backdrop != null && isGlassSupported() -> this
            .recordsLiquidGlass(
                backdrop = backdrop,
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
                } else Modifier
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
    backdrop: Backdrop? = null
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
                    backdrop = backdrop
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
