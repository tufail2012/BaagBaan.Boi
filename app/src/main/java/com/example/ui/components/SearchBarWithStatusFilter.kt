package com.example.ui.components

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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    var dropdownExpanded by remember { mutableStateOf(false) }
    var filterAnchorBounds by remember { mutableStateOf(Rect.Zero) }
    val isFilterActive = selectedFilter != "All Records"
    val isMaterialLook = MaterialLookPreference.enabled
    val capsuleShape = RoundedCornerShape(percent = 50)
    val filterScrollState = rememberScrollState()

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
                        onClick = { onSearchQueryChange("") },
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

        // Row 2: Unified horizontally scrollable filter pills row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(filterScrollState),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            leadingFilterContent?.invoke(this)

            // Filter Dropdown Anchor Button - Exclusive access to payment status filters
            Box {
                val filterButtonShape = RoundedCornerShape(percent = 50)
                val filterButtonBgBrush = if (isFilterActive) {
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.25f),
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.15f)
                        )
                    )
                } else {
                    searchBgBrush
                }

                /* CSS equivalent:
                 * -webkit-backdrop-filter: blur(12px);
                 * backdrop-filter: blur(12px);
                 * border: 1px solid rgba(255, 255, 255, 0.3);
                 * box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.05);
                 */
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .then(
                            if (isMaterialLook) {
                                Modifier
                                    .clip(filterButtonShape)
                                    .background(
                                        if (isFilterActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                        shape = filterButtonShape
                                    )
                                    .border(
                                        BorderStroke(
                                            if (isFilterActive) 1.dp else 0.5.dp,
                                            if (isFilterActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        shape = filterButtonShape
                                    )
                            } else if (backdrop != null && isGlassSupported()) {
                                Modifier.recordsLiquidGlass(
                                    backdrop = backdrop,
                                    shape = filterButtonShape,
                                    customSurfaceTint = if (isFilterActive) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.30f else 0.20f)
                                    } else null
                                )
                            } else {
                                Modifier
                                    .shadow(
                                        elevation = 4.dp,
                                        shape = filterButtonShape,
                                        spotColor = Color.Black.copy(alpha = 0.05f),
                                        ambientColor = Color.Black.copy(alpha = 0.02f)
                                    )
                                    .clip(filterButtonShape)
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
                                    .background(filterButtonBgBrush, shape = filterButtonShape)
                                    .border(
                                        if (isFilterActive) {
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                        } else {
                                            BorderStroke(1.dp, searchRimBrush)
                                        },
                                        shape = filterButtonShape
                                    )
                            }
                        )
                        .onGloballyPositioned { filterAnchorBounds = it.boundsInWindow() }
                        .clickable { dropdownExpanded = true }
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
 * Compact capsule dropdown filter for Rootstock families (M9, MM, Other, Not Specified).
 * Matches the shape, colours, and dark/light/AMOLED handling of the filter button in SearchBarWithStatusFilter
 * without adding any Haze, blur, backdrop, or glass effect.
 */
@Composable
fun RootstockFilterDropdown(
    selectedFilter: RootstockFilter,
    options: List<RootstockFilterOption>,
    onFilterSelected: (RootstockFilter) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    testTagPrefix: String = "rootstock_filter"
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val effectiveDark = isDark || isAmoled
    val isFilterActive = selectedFilter != RootstockFilter.All
    val filterButtonShape = RoundedCornerShape(percent = 50)

    val inactiveBgBrush = when {
        isAmoled -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                Color(0xFF000000).copy(alpha = 0.85f)
            )
        )
        effectiveDark -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                Color(0xFF0F172A).copy(alpha = 0.55f)
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    }

    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (effectiveDark) 0.35f else 0.45f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.15f)
        )
    )

    val filterButtonBgBrush = if (com.example.ui.theme.MaterialLookPreference.enabled) {
        if (isFilterActive) {
            SolidColor(MaterialTheme.colorScheme.primaryContainer)
        } else {
            SolidColor(MaterialTheme.colorScheme.surfaceContainerHigh)
        }
    } else if (isFilterActive) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = if (effectiveDark) 0.35f else 0.25f),
                MaterialTheme.colorScheme.primary.copy(alpha = if (effectiveDark) 0.22f else 0.15f)
            )
        )
    } else {
        inactiveBgBrush
    }

    val menuContainerColor = if (com.example.ui.theme.MaterialLookPreference.enabled) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else when {
        isAmoled -> Color(0xFF050505)
        effectiveDark -> Color(0xFF0F172A)
        else -> Color(0xFFF8FAFC)
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .height(40.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = filterButtonShape,
                    spotColor = Color.Black.copy(alpha = 0.05f),
                    ambientColor = Color.Black.copy(alpha = 0.02f)
                )
                .clip(filterButtonShape)
                .background(filterButtonBgBrush, shape = filterButtonShape)
                .border(
                    if (isFilterActive) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                    } else if (com.example.ui.theme.MaterialLookPreference.enabled) {
                        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    } else {
                        BorderStroke(1.dp, rimBrush)
                    },
                    shape = filterButtonShape
                )
                .clickable { dropdownExpanded = true }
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
                        tint = if (com.example.ui.theme.MaterialLookPreference.enabled) {
                            if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        } else if (isFilterActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            if (effectiveDark) Color(0xFFCBD5E1) else Color(0xFF334155)
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = selectedFilter.buttonLabel(options),
                        fontSize = 12.sp,
                        fontWeight = if (isFilterActive) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (com.example.ui.theme.MaterialLookPreference.enabled) {
                            if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        } else if (isFilterActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            if (effectiveDark) Color(0xFFCBD5E1) else Color(0xFF334155)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ThemedIcon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (com.example.ui.theme.MaterialLookPreference.enabled) {
                            if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        } else if (isFilterActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            if (effectiveDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        },
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = menuContainerColor,
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(
                    1.dp,
                    if (effectiveDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
                ),
                modifier = Modifier
                    .width(235.dp)
                    .testTag("${testTagPrefix}_menu")
            ) {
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
                    color = if (effectiveDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.10f),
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

