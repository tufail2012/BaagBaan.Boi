package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.RollingOdometerText
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalExpressiveExtendedColors
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.expressivePressMorph
import com.example.ui.components.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

/**
 * 2x2 Interactive KPI Metric Grid + animated Collection Progress Strip rendered across Records views.
 * Fully compliant with Liquid Glass (RECORDS_AND_CARDS), Material 3 Soft Blur, and Pure Flat / AMOLED.
 */
@Composable
fun RecordsSummaryMetricCards(
    totalPayment: Double,
    receivedPayment: Double,
    pendingPayment: Double,
    totalQuantity: Int,
    quantityLabel: String = "Plants",
    quantitySubtitle: String? = null,
    isDark: Boolean,
    paletteAccent: Color = MaterialTheme.colorScheme.primary,
    hazeState: HazeState? = null,
    backdrop: Backdrop? = null,
    activeFilterKey: String? = null,
    paidCount: Int? = null,
    advanceCount: Int? = null,
    pendingCount: Int? = null,
    showCollectionProgress: Boolean = true,
    onTotalPaymentClick: (() -> Unit)? = null,
    onReceivedPaymentClick: (() -> Unit)? = null,
    onPendingPaymentClick: (() -> Unit)? = null,
    onTotalQuantityClick: (() -> Unit)? = null,
    onCollapseClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val expressiveColors = LocalExpressiveExtendedColors.current
    val receivedColor = if (isMaterialLook) expressiveColors.positive else if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
    val pendingColor = if (isMaterialLook) MaterialTheme.colorScheme.error else if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C)
    val quantityColor = if (isMaterialLook) expressiveColors.highlight else if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val totalColor = if (isMaterialLook) MaterialTheme.colorScheme.primary else paletteAccent

    @Suppress("UNUSED_EXPRESSION")
    hazeState

    val rawProgress = if (totalPayment > 0.01) {
        (receivedPayment / totalPayment).toFloat().coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 480),
        label = "recordsCollectionProgress"
    )
    val percentLabel = "${(rawProgress * 100f).roundToInt()}% collected"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("records_summary_metric_grid"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Total Payment & Received Payment
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryMetricCardItem(
                title = "Total Payment",
                value = AppFormatter.formatMoneyWhole(totalPayment),
                numericValue = totalPayment,
                icon = Icons.Default.AccountBalanceWallet,
                cardAccent = totalColor,
                isDark = isDark,
                isAmoled = isAmoled,
                isActive = activeFilterKey == "All Records",
                backdrop = backdrop,
                testTag = "metric_card_total_payment",
                onClick = onTotalPaymentClick,
                badgeContainerOverride = if (isMaterialLook) MaterialTheme.colorScheme.primaryContainer else null,
                badgeContentOverride = if (isMaterialLook) MaterialTheme.colorScheme.onPrimaryContainer else null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            SummaryMetricCardItem(
                title = "Received Payment",
                value = AppFormatter.formatMoneyWhole(receivedPayment),
                numericValue = receivedPayment,
                icon = Icons.Default.CheckCircle,
                cardAccent = receivedColor,
                isDark = isDark,
                isAmoled = isAmoled,
                isActive = activeFilterKey == "Fully Paid" || activeFilterKey == "Payments Cleared",
                backdrop = backdrop,
                testTag = "metric_card_received_payment",
                onClick = onReceivedPaymentClick,
                badgeContainerOverride = if (isMaterialLook) expressiveColors.positiveContainer else null,
                badgeContentOverride = if (isMaterialLook) expressiveColors.onPositiveContainer else null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 2: Pending Payment & Total Quantity
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryMetricCardItem(
                title = "Pending Payment",
                value = AppFormatter.formatMoneyWhole(pendingPayment),
                numericValue = pendingPayment,
                icon = Icons.Default.HourglassTop,
                cardAccent = pendingColor,
                isDark = isDark,
                isAmoled = isAmoled,
                isActive = activeFilterKey == "Pending" || activeFilterKey == "Payments Pending",
                backdrop = backdrop,
                testTag = "metric_card_pending_payment",
                onClick = onPendingPaymentClick,
                badgeContainerOverride = if (isMaterialLook) MaterialTheme.colorScheme.errorContainer else null,
                badgeContentOverride = if (isMaterialLook) MaterialTheme.colorScheme.onErrorContainer else null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            val resolvedQuantitySubtitle = quantitySubtitle
                ?: if (onTotalQuantityClick != null) "By Variety ›" else null
            SummaryMetricCardItem(
                title = "Total Quantity",
                value = "${AppFormatter.formatNumber(totalQuantity)} $quantityLabel",
                numericValue = totalQuantity.toDouble(),
                subtitle = resolvedQuantitySubtitle,
                icon = Icons.Default.Inventory2,
                cardAccent = quantityColor,
                isDark = isDark,
                isAmoled = isAmoled,
                isActive = false,
                backdrop = backdrop,
                testTag = "metric_card_total_quantity",
                onClick = onTotalQuantityClick,
                badgeContainerOverride = if (isMaterialLook) expressiveColors.highlightContainer else null,
                badgeContentOverride = if (isMaterialLook) expressiveColors.onHighlightContainer else null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Animated Collection Progress Strip
        if (showCollectionProgress && (totalPayment > 0.01 || (paidCount ?: 0) + (advanceCount ?: 0) + (pendingCount ?: 0) > 0)) {
            val stripShape = if (isMaterialLook) RoundedCornerShape(18.dp) else appMediumShape()
            val emeraldFill = if (isMaterialLook) expressiveColors.positive else if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
            val trackColor = if (isMaterialLook) MaterialTheme.colorScheme.surfaceContainerHighest else if (isDark || isAmoled) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)
            val stripSurfaceMod = if (isMaterialLook) {
                Modifier
                    .clip(stripShape)
                    .background(
                        if (isDark || isAmoled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        stripShape
                    )
            } else {
                Modifier.recordsCardSurface(
                    backdrop = backdrop,
                    shape = stripShape,
                    isDark = isDark,
                    isAmoled = isAmoled
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(stripSurfaceMod)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = percentLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = emeraldFill,
                            maxLines = 1
                        )
                        if (paidCount != null && advanceCount != null && pendingCount != null) {
                            if (isMaterialLook) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(expressiveColors.positiveContainer)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$paidCount Paid",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = expressiveColors.onPositiveContainer,
                                            maxLines = 1
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(expressiveColors.warningContainer)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$advanceCount Adv",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = expressiveColors.onWarningContainer,
                                            maxLines = 1
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(MaterialTheme.colorScheme.errorContainer)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$pendingCount Due",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "· $paidCount Paid · $advanceCount Adv · $pendingCount Due",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (onCollapseClick != null) {
                        val haptics = rememberHaptics()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptics.play(Haptic.Tap)
                                    onCollapseClick()
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("collapse_records_summary_button")
                        ) {
                            Text(
                                text = "Compact",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            ThemedIcon(
                                imageVector = Icons.Default.ExpandLess,
                                contentDescription = "Collapse summary",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(trackColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(emeraldFill)
                    )
                }
            }
        }
    }
}

/**
 * Sleek single-row 3-metric bar shown when the user collapses the 2x2 KPI grid.
 */
@Composable
fun CompactRecordsSummaryBar(
    totalPayment: Double,
    pendingPayment: Double,
    totalQuantity: Int,
    quantityLabel: String = "Plants",
    receivedPayment: Double? = null,
    isDark: Boolean,
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    backdrop: Backdrop? = null,
    onExpandClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val extColors = LocalExpressiveExtendedColors.current
    val barShape = if (isMaterialLook) RoundedCornerShape(18.dp) else appMediumShape()
    val pendingColor = when {
        pendingPayment > 0.01 && isMaterialLook -> MaterialTheme.colorScheme.error
        pendingPayment > 0.01 -> if (isDark || isAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
        isMaterialLook -> extColors.positive
        else -> if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    }
    val collectedPct = if (totalPayment > 0.01) {
        val paid = receivedPayment ?: (totalPayment - pendingPayment).coerceAtLeast(0.0)
        ((paid / totalPayment) * 100.0).roundToInt().coerceIn(0, 100)
    } else 0

    val haptics = rememberHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = barShape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .clip(barShape)
            .clickable {
                haptics.play(Haptic.Tap)
                onExpandClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("compact_records_summary_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val dueLabel = if (pendingPayment > 0.01) AppFormatter.formatMoneyWhole(pendingPayment) else "₹0"
        val unitLabel = quantityLabel.lowercase(java.util.Locale.ROOT)
        Text(
            text = "Due $dueLabel  •  ${AppFormatter.formatNumber(totalQuantity)} $unitLabel  •  $collectedPct%",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (pendingPayment > 0.01) pendingColor else accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        ThemedIcon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = "Expand summary",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CompactMetricItem(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryMetricCardItem(
    title: String,
    value: String,
    numericValue: Double = 0.0,
    subtitle: String? = null,
    icon: ImageVector,
    cardAccent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    isActive: Boolean,
    backdrop: Backdrop? = null,
    testTag: String,
    onClick: (() -> Unit)? = null,
    badgeContainerOverride: Color? = null,
    badgeContentOverride: Color? = null,
    modifier: Modifier = Modifier
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val cardShape = if (isMaterialLook) RoundedCornerShape(22.dp) else appMediumShape()
    val isPureFlat = !isMaterialLook && (
        !LiquidGlassPreference.enabled ||
            !LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
        )

    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val surfaceMod = if (isMaterialLook) {
        val m3Container = when {
            isActive -> cardAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)
            isDark || isAmoled -> MaterialTheme.colorScheme.surfaceContainer
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        }
        Modifier
            .then(
                if (onClick != null) {
                    Modifier.expressivePressMorph(
                        interactionSource = interactionSource,
                        restingCornerDp = 22.dp,
                        pressedCornerDp = 12.dp
                    )
                } else {
                    Modifier.clip(cardShape)
                }
            )
            .background(m3Container, cardShape)
            .then(
                if (isActive) {
                    Modifier.border(1.dp, cardAccent.copy(alpha = 0.55f), cardShape)
                } else {
                    Modifier
                }
            )
    } else {
        Modifier
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = if (isActive) cardAccent else null,
                activeBorderWidthDp = 1.6f
            )
            .clip(cardShape)
    }
    Box(
        modifier = modifier
            .heightIn(min = 82.dp)
            .then(surfaceMod)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current
                    ) {
                        haptics.play(Haptic.Select)
                        onClick()
                    }
                } else {
                    Modifier
                }
            )
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(if (isMaterialLook) RoundedCornerShape(10.dp) else CircleShape)
                    .background(
                        if (isMaterialLook && badgeContainerOverride != null) {
                            badgeContainerOverride
                        } else {
                            iconTileColor(icon, cardAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f), isDark)
                        }
                    )
                    .then(
                        if (isMaterialLook && badgeContainerOverride != null) {
                            Modifier
                        } else {
                            Modifier.border(
                                1.dp,
                                iconTileColor(icon, cardAccent.copy(alpha = if (isDark || isAmoled) 0.45f else 0.28f), isDark),
                                CircleShape
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isMaterialLook && badgeContentOverride != null) badgeContentOverride else cardAccent,
                    modifier = Modifier.size(17.dp)
                )
            }

            val hasSubtitle = !subtitle.isNullOrBlank()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    lineHeight = if (hasSubtitle) 12.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isMaterialLook || isPureFlat) MaterialTheme.colorScheme.onSurfaceVariant else if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RollingOdometerText(
                    text = value,
                    numericValue = numericValue,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (hasSubtitle) 12.sp else 13.sp,
                        lineHeight = if (hasSubtitle) 14.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = cardAccent,
                    maxLines = 1
                )
                if (hasSubtitle) {
                    Text(
                        text = subtitle,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cardAccent.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
