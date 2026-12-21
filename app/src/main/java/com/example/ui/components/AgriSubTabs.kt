package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.kyant.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState

/**
 * Pruning Sub-Tabs (Summer Pruning / Winter Pruning)
 * Upgraded to real refractive Liquid Glass sliding pill physics (AgriBottomNav engine)
 * supporting BOTH tap AND pager-safe horizontal drag with 3-mode compliance.
 */
@Composable
fun PruningSubTabs(
    selectedSubTab: String,
    onSelectSubTab: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null
) {
    val subTabs = listOf("Summer Pruning", "Winter Pruning")
    val selectedIndex = if (selectedSubTab.contains("Winter", ignoreCase = true)) 1 else 0
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val isPureFlat = !isMaterialLook && (
        !LiquidGlassPreference.enabled ||
            !LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)
        )

    val activeTextColor = when {
        isMaterialLook || isPureFlat -> MaterialTheme.colorScheme.onSecondaryContainer
        isDark || isAmoled -> Color.White
        else -> accentColor
    }
    val inactiveTextColor = when {
        isMaterialLook || isPureFlat -> MaterialTheme.colorScheme.onSurfaceVariant
        isDark || isAmoled -> Color.White.copy(alpha = 0.65f)
        else -> Color.Black.copy(alpha = 0.60f)
    }

    RealGlassPillBar(
        itemCount = subTabs.size,
        selectedIndex = selectedIndex,
        onSelect = { index -> onSelectSubTab(subTabs[index]) },
        onSelectFromDrag = { index -> onSelectSubTab(subTabs[index]) },
        testTags = subTabs.map { "subtab_${it.lowercase().replace(" ", "_")}" },
        backdrop = backdrop,
        hazeState = hazeState,
        accentColor = accentColor,
        modifier = modifier.padding(vertical = 4.dp),
        barHeight = 48.dp,
        tabContent = { index, isSelected, scale ->
            val tabName = subTabs[index]
            val isSummer = tabName.contains("Summer", ignoreCase = true)
            val icon = if (isSummer) Icons.Default.WbSunny else Icons.Default.AcUnit
            val textColor by animateColorAsState(
                targetValue = if (isSelected) activeTextColor else inactiveTextColor,
                animationSpec = tween(150),
                label = "PruningSubTabColor_$index"
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tabName,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}

/**
 * Rootstock Sub-Tabs (M9-T337, MM111, Geneva dropdown)
 * Upgraded to real refractive Liquid Glass sliding pill physics (AgriBottomNav engine)
 * supporting BOTH tap AND pager-safe horizontal drag, while preserving the Geneva dropdown.
 */
@Composable
fun RootstockSubTabs(
    selectedSubTab: String,
    selectedGenevaOption: String?,
    onSelectSubTab: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null
) {
    var genevaMenuExpanded by remember { mutableStateOf(false) }
    val genevaOptions = remember { listOf("G41", "G214", "G11", "G35", "G969", "G890") }
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val isPureFlat = !isMaterialLook && (
        !LiquidGlassPreference.enabled ||
            !LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)
        )

    val isGenevaSelected = selectedSubTab.startsWith("Geneva") || genevaOptions.contains(selectedSubTab)
    val selectedIndex = when {
        selectedSubTab.equals("MM111", ignoreCase = true) -> 1
        isGenevaSelected -> 2
        else -> 0 // M9-T337
    }

    val activeGenevaLabel = if (selectedGenevaOption != null) {
        "Geneva ($selectedGenevaOption)"
    } else {
        "Geneva"
    }
    val rootstockTitles = listOf("M9-T337", "MM111", activeGenevaLabel)

    val activeTextColor = when {
        isMaterialLook || isPureFlat -> MaterialTheme.colorScheme.onSecondaryContainer
        isDark || isAmoled -> Color.White
        else -> accentColor
    }
    val inactiveTextColor = when {
        isMaterialLook || isPureFlat -> MaterialTheme.colorScheme.onSurfaceVariant
        isDark || isAmoled -> Color.White.copy(alpha = 0.65f)
        else -> Color.Black.copy(alpha = 0.60f)
    }

    RealGlassPillBar(
        itemCount = rootstockTitles.size,
        selectedIndex = selectedIndex,
        onSelect = { index ->
            when (index) {
                0 -> {
                    genevaMenuExpanded = false
                    onSelectSubTab("M9-T337", null)
                }
                1 -> {
                    genevaMenuExpanded = false
                    onSelectSubTab("MM111", null)
                }
                2 -> {
                    genevaMenuExpanded = true
                }
            }
        },
        onSelectFromDrag = { index ->
            when (index) {
                0 -> {
                    genevaMenuExpanded = false
                    onSelectSubTab("M9-T337", null)
                }
                1 -> {
                    genevaMenuExpanded = false
                    onSelectSubTab("MM111", null)
                }
                2 -> {
                    onSelectSubTab("Geneva", selectedGenevaOption)
                    genevaMenuExpanded = true
                }
            }
        },
        allowRetapIndex = 2,
        testTags = listOf("subtab_m9_t337", "subtab_mm111", "subtab_geneva"),
        backdrop = backdrop,
        hazeState = hazeState,
        accentColor = accentColor,
        modifier = modifier.padding(vertical = 4.dp),
        barHeight = 48.dp,
        tabContent = { index, isSelected, scale ->
            val textColor by animateColorAsState(
                targetValue = if (isSelected) activeTextColor else inactiveTextColor,
                animationSpec = tween(150),
                label = "RootstockSubTabColor_$index"
            )
            if (index == 2) {
                var genevaAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .onGloballyPositioned { genevaAnchorBounds = it.boundsInWindow() }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                ) {
                    Text(
                        text = activeGenevaLabel,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    ThemedIcon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Expand Geneva Menu",
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                MorphPopupMenu(
                    expanded = genevaMenuExpanded,
                    anchorBounds = genevaAnchorBounds,
                    onDismissRequest = { genevaMenuExpanded = false },
                    width = 200.dp
                ) {
                    Text(
                        text = "Geneva Rootstocks",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    genevaOptions.forEach { option ->
                        val isOptionSelected = selectedGenevaOption == option && isGenevaSelected
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option,
                                        fontWeight = if (isOptionSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isOptionSelected) accentColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isOptionSelected) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                genevaMenuExpanded = false
                                onSelectSubTab("Geneva", option)
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = rootstockTitles[index],
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                )
            }
        }
    )
}
