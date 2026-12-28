package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GlobalSearchResult
import com.example.ui.animation.iosPressable
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.components.backdrop.Backdrop

/**
 * Smart Pre-Search Discovery layout shown when query is empty & filters are default.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpotlightDiscoverySection(
    recentQueries: List<String>,
    discoveryData: SpotlightDiscoveryData,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelectQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSelectShortcut: (SpotlightShortcut) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val smallShape = appSmallShape()
    val mediumShape = appMediumShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Recent Searches
        if (recentQueries.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = secondaryInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Recent Searches",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    }
                    TextButton(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onClearHistory()
                        },
                        modifier = Modifier.testTag("spotlight_clear_history_btn")
                    ) {
                        Text(
                            text = "Clear",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentQueries.forEachIndexed { idx, q ->
                        Surface(
                            shape = smallShape,
                            color = if (isAmoled) Color(0xFF1A1A1E) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                0.75.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.35f else 0.55f)
                            ),
                            modifier = Modifier
                                .clip(smallShape)
                                .clickable {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    onSelectQuery(q)
                                }
                                .testTag("spotlight_recent_chip_$idx")
                        ) {
                            Text(
                                text = q,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. 1-Tap Smart Shortcuts (2×2 tactile grid)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Smart Shortcuts",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = onSurface
            )

            val shortcuts = listOf(
                Triple(SpotlightShortcut.PENDING_DUES, Icons.Rounded.Payments, Color(0xFFDC2626)),
                Triple(SpotlightShortcut.TRELLIS_COMPLETED, Icons.Rounded.Park, Color(0xFF059669)),
                Triple(SpotlightShortcut.TODAY_BOOKINGS, Icons.Rounded.Today, Color(0xFF2563EB)),
                Triple(SpotlightShortcut.HIGH_VALUE, Icons.Rounded.TrendingUp, Color(0xFFD97706))
            )

            shortcuts.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { (shortcut, icon, color) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .spotlightCardSurface(
                                    backdrop = backdrop,
                                    shape = mediumShape,
                                    isDark = isDark,
                                    isAmoled = isAmoled
                                )
                                .iosPressable(onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onSelectShortcut(shortcut)
                                })
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("spotlight_shortcut_${shortcut.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(smallShape)
                                        .background(color.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = icon,
                                        contentDescription = shortcut.title,
                                        tint = color,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shortcut.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = shortcut.subtitle,
                                        fontSize = 10.5.sp,
                                        color = secondaryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Village & Address Chips
        if (discoveryData.topVillages.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Top Villages & Areas",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    discoveryData.topVillages.forEachIndexed { idx, village ->
                        DiscoveryTokenChip(
                            label = village,
                            icon = Icons.Rounded.LocationOn,
                            tint = Color(0xFF0D9488),
                            isDark = isDark,
                            isAmoled = isAmoled,
                            shape = smallShape,
                            onClick = {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                onSelectQuery(village)
                            },
                            testTag = "spotlight_village_chip_$idx"
                        )
                    }
                }
            }
        }

        // 4. Quick Variety Chips
        if (discoveryData.topVarieties.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Popular Varieties & Rootstocks",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    discoveryData.topVarieties.forEachIndexed { idx, variety ->
                        DiscoveryTokenChip(
                            label = variety,
                            icon = Icons.Rounded.Spa,
                            tint = accentColor,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            shape = smallShape,
                            onClick = {
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                onSelectQuery(variety)
                            },
                            testTag = "spotlight_variety_chip_$idx"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveryTokenChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    shape: CornerBasedShape,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = shape,
        color = tint.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = if (isDark || isAmoled) 0.30f else 0.22f)),
        modifier = Modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact Live Aggregated Search Summary Bar shown when searching or filtering.
 */
@Composable
internal fun SpotlightSummaryBar(
    summary: SpotlightSummary,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = appMediumShape()
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val crimson = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .spotlightCardSurface(
                backdrop = backdrop,
                shape = shape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("spotlight_summary_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryMetricCell(
                label = if (summary.count == 1) "Result" else "Results",
                value = AppFormatter.formatNumber(summary.count),
                valueColor = accentColor,
                modifier = Modifier.weight(0.75f)
            )
            SummaryMetricCell(
                label = "Plants",
                value = AppFormatter.formatNumber(summary.totalPlants),
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.85f)
            )
            SummaryMetricCell(
                label = "Total",
                value = AppFormatter.formatMoneyWhole(summary.totalAmount),
                valueColor = emerald,
                modifier = Modifier.weight(1.2f)
            )
            SummaryMetricCell(
                label = "Due",
                value = AppFormatter.formatMoneyWhole(summary.totalPending),
                valueColor = if (summary.totalPending > 0.01) crimson else emerald,
                modifier = Modifier.weight(1.2f)
            )
        }
    }
}

@Composable
private fun SummaryMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Rich Search Result Card with live keyword highlighting, Garden Planning trellis badge,
 * tabular ₹ figures, and tactile Call / WhatsApp / View Details / Edit / Delete bar.
 */
@Composable
internal fun SpotlightResultCard(
    item: GlobalSearchResult,
    searchQuery: String,
    accentColor: Color,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val smallShape = appSmallShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant

    val bucket = spotlightBucket(item)
    val categoryColor = spotlightCategoryColor(bucket)
    val remaining = spotlightResultRemaining(item)
    val plants = spotlightResultPlants(item)
    val varietyLabel = spotlightResultVarietyLabel(item)
    val isTrellisCompleted = item is GlobalSearchResult.Garden && item.entry.trellisCompleted

    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val crimson = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)

    val (statusLabel, statusColor) = when {
        item.isPaymentCleared -> "Fully Paid" to emerald
        item.amountPaid > 0.0 -> "Advance Paid" to amber
        else -> "Pending" to crimson
    }

    val highlightBg = accentColor.copy(alpha = if (isDark || isAmoled) 0.34f else 0.20f)
    val highlightFg = if (isDark || isAmoled) Color.White else onSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .spotlightCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onOpenDetail()
            }
            .padding(14.dp)
            .testTag("spotlight_result_card_${item.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Header Row: Category pill, Serial badge, Date, Payment Status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(smallShape)
                        .background(categoryColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = bucket.shortLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = categoryColor,
                        maxLines = 1
                    )
                }

                if (item.serialNumber.isNotBlank()) {
                    val serialText = "#${item.serialNumber.removePrefix("#")}"
                    Box(
                        modifier = Modifier
                            .clip(smallShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark || isAmoled) 0.55f else 0.7f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = highlightSearchMatch(serialText, searchQuery, highlightBg, highlightFg),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = onSurface,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = AppFormatter.formatDisplayDate(item.timestamp),
                    fontSize = 10.5.sp,
                    color = secondaryInk,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .clip(smallShape)
                        .background(statusColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        maxLines = 1
                    )
                }
            }

            // Farmer Name
            Text(
                text = highlightSearchMatch(
                    item.farmerName.ifBlank { "Unnamed Farmer" },
                    searchQuery,
                    highlightBg,
                    highlightFg
                ),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Location / Village Row
            if (item.farmerAddress.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = secondaryInk,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = highlightSearchMatch(item.farmerAddress, searchQuery, highlightBg, highlightFg),
                        fontSize = 12.sp,
                        color = secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Contact Row + Trellis Completed pill badge opposite phone number for Garden Planning
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = secondaryInk,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = highlightSearchMatch(
                            item.contactNumber.ifBlank { "No phone number" },
                            searchQuery,
                            highlightBg,
                            highlightFg
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (item.contactNumber.isNotBlank()) onSurface else secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isTrellisCompleted) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(emerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f))
                            .border(0.75.dp, emerald.copy(alpha = 0.45f), RoundedCornerShape(percent = 50))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("spotlight_trellis_badge_${item.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Trellis Completed",
                                tint = emerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Trellis Comp.",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Variety / Rootstock / Plants + Due & Total Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (varietyLabel.isNotBlank()) {
                        Text(
                            text = highlightSearchMatch(varietyLabel, searchQuery, highlightBg, highlightFg),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (plants > 0) {
                        Text(
                            text = "${AppFormatter.formatNumber(plants)} plants",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = categoryColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (remaining > 0.01) {
                        Box(
                            modifier = Modifier
                                .clip(smallShape)
                                .background(crimson.copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Due ${AppFormatter.formatMoneyWhole(remaining)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = crimson,
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = AppFormatter.formatMoneyWhole(item.totalAmount),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = onSurface,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.25f else 0.4f)
            )

            // Tactile Quick Action Bar (Call, WhatsApp, View Details, Edit, Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickCardActionBtn(
                    label = "Call",
                    icon = Icons.Rounded.Call,
                    tint = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onCall()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCardActionBtn(
                    label = "Chat",
                    icon = Icons.Rounded.Chat,
                    tint = if (isDark || isAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onWhatsApp()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCardActionBtn(
                    label = "View",
                    icon = Icons.Rounded.Visibility,
                    tint = if (isDark || isAmoled) Color(0xFF93C5FD) else Color(0xFF2563EB),
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onOpenDetail()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCardActionBtn(
                    label = "Edit",
                    icon = Icons.Rounded.Edit,
                    tint = amber,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onEdit()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCardActionBtn(
                    label = "Delete",
                    icon = Icons.Rounded.DeleteOutline,
                    tint = crimson,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onDelete()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickCardActionBtn(
    label: String,
    icon: ImageVector,
    tint: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = appSmallShape()
    Row(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(tint.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f), shape)
            .iosPressable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
internal fun SpotlightEmptyState(
    activeSummary: String,
    accentColor: Color,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp)
            .testTag("spotlight_empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(30.dp)
            )
        }
        Text(
            text = "No matching records found",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = activeSummary,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = {
                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                onReset()
            },
            shape = RoundedCornerShape(percent = 50),
            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
            modifier = Modifier
                .height(48.dp)
                .testTag("spotlight_reset_filters_btn")
        ) {
            ThemedIcon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Reset Filters & Search",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
