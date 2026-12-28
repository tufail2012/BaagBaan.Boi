package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.animation.iosPressable
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.ExpressiveDigitRoll
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalExpressiveExtendedColors
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.expressivePressMorph
import com.example.ui.components.backdrop.Backdrop
import kotlin.math.roundToInt

/**
 * 1. Hero Financial & Collection Health Card:
 *    - Total Business Value in bold tabular ₹ format
 *    - Animated Collection Rate Arc Ring (Canvas + IosMotion.MorphSpring)
 *    - 3-column inner metric strip (Received | Pending Dues | Total Plants)
 *    - Animated horizontal progress bar + cleared-bookings count
 */
@Composable
internal fun HeroFinancialHealthCard(
    snapshot: DashboardSnapshot,
    backdrop: Backdrop?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onTapPendingDues: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val expressiveColors = LocalExpressiveExtendedColors.current
    val cardShape = if (isMaterialLook) RoundedCornerShape(24.dp) else appCardShape()
    val tileShape = if (isMaterialLook) RoundedCornerShape(18.dp) else appMediumShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val emerald = if (isMaterialLook) expressiveColors.positive else if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val crimson = if (isMaterialLook) MaterialTheme.colorScheme.error else if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)

    val animatedRatio by animateFloatAsState(
        targetValue = snapshot.paidRatio.coerceIn(0f, 1f),
        animationSpec = IosMotion.MorphSpring,
        label = "HeroCollectionRatio"
    )
    val pctText = "${(animatedRatio * 100f).roundToInt()}%"
    val innerTileBg = when {
        isMaterialLook -> MaterialTheme.colorScheme.surfaceContainerHigh
        isAmoled -> Color.White.copy(alpha = 0.055f)
        isDark -> Color.White.copy(alpha = 0.06f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f)
    }
    val trackColor = when {
        isAmoled -> Color.White.copy(alpha = 0.12f)
        isDark -> Color.White.copy(alpha = 0.14f)
        else -> onSurface.copy(alpha = 0.09f)
    }
    val heroSurfaceMod = if (isMaterialLook) {
        Modifier
            .clip(cardShape)
            .background(
                if (isDark || isAmoled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                cardShape
            )
    } else {
        Modifier.dashboardCardSurface(
            backdrop = backdrop,
            shape = cardShape,
            isDark = isDark,
            isAmoled = isAmoled
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(heroSurfaceMod)
            .padding(18.dp)
            .testTag("dashboard_hero_financial_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Top Row: Total Business Value + Animated Arc Ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TOTAL BUSINESS VALUE",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = secondaryInk
                    )
                    if (isMaterialLook) {
                        ExpressiveDigitRoll(
                            text = AppFormatter.formatMoneyWhole(snapshot.totalRevenue),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                                letterSpacing = (-0.8).sp
                            ),
                            color = onSurface
                        )
                    } else {
                        com.example.ui.animation.RollingCurrencyText(
                            formattedAmount = AppFormatter.formatMoneyWhole(snapshot.totalRevenue),
                            numericValue = snapshot.totalRevenue,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                                letterSpacing = (-0.8).sp
                            ),
                            color = onSurface
                        )
                    }
                    Text(
                        text = "${snapshot.fullyPaidCount} of ${snapshot.totalRecordsCount} bookings fully paid",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryInk
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Collection Rate Arc Ring
                Box(
                    modifier = Modifier.size(76.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(76.dp)) {
                        val strokePx = 7.5.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        if (animatedRatio > 0.002f) {
                            drawArc(
                                color = emerald,
                                startAngle = -90f,
                                sweepAngle = animatedRatio * 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = pctText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = onSurface
                        )
                        Text(
                            text = "Collected",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryInk
                        )
                    }
                }
            }

            // 3-Column Inner Metric Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tileShape)
                    .background(innerTileBg, tileShape)
                    .then(
                        if (!isMaterialLook) {
                            Modifier.border(
                                0.75.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.25f else 0.35f),
                                tileShape
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroMiniMetric(
                    label = "Received",
                    value = AppFormatter.formatMoneyWhole(snapshot.totalPaid),
                    numericValue = snapshot.totalPaid,
                    valueColor = emerald,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                )
                HeroMiniMetric(
                    label = "Pending Dues",
                    value = AppFormatter.formatMoneyWhole(snapshot.totalPending),
                    numericValue = snapshot.totalPending,
                    valueColor = crimson,
                    modifier = Modifier
                        .weight(1f)
                        .clip(appSmallShape())
                        .clickable { onTapPendingDues() }
                        .padding(vertical = 2.dp)
                        .testTag("dashboard_hero_pending_dues")
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                )
                HeroMiniMetric(
                    label = "Total Plants",
                    value = AppFormatter.formatNumber(snapshot.totalPlants),
                    numericValue = snapshot.totalPlants.toDouble(),
                    valueColor = accentColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // Animated Horizontal Collection Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(trackColor)
                ) {
                    if (animatedRatio > 0.002f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedRatio)
                                .height(7.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Collection progress",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryInk
                    )
                    if (isMaterialLook) {
                        val pillBg = if (snapshot.pendingBookingsCount > 0) expressiveColors.warningContainer else expressiveColors.positiveContainer
                        val pillFg = if (snapshot.pendingBookingsCount > 0) expressiveColors.onWarningContainer else expressiveColors.onPositiveContainer
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(pillBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${snapshot.pendingBookingsCount} pending",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = pillFg
                            )
                        }
                    } else {
                        Text(
                            text = "${snapshot.pendingBookingsCount} pending",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (snapshot.pendingBookingsCount > 0) crimson else emerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMiniMetric(
    label: String,
    value: String,
    numericValue: Double,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (MaterialLookPreference.enabled) {
            ExpressiveDigitRoll(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor
            )
        } else {
            com.example.ui.animation.RollingCurrencyText(
                formattedAmount = value,
                numericValue = numericValue,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor
            )
        }
    }
}

/**
 * 2. Interactive Service Performance Chart Card:
 *    - Compact 3-chip metric switcher (Revenue | Plants | Bookings)
 *    - Animated capsule bars comparing all 6 services with accent colors
 *    - Tapping a service bar shows live detail strip + "Open →" button
 */
@Composable
internal fun ServicePerformanceChartCard(
    summaries: List<ServiceSummary>,
    selectedMetric: ServiceChartMetric,
    onSelectMetric: (ServiceChartMetric) -> Unit,
    selectedServiceName: String?,
    onSelectService: (String) -> Unit,
    onOpenService: (String) -> Unit,
    backdrop: Backdrop?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val badgeShape = appSmallShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val maxVal = summaries.maxOfOrNull {
        when (selectedMetric) {
            ServiceChartMetric.REVENUE -> it.totalRevenue
            ServiceChartMetric.PLANTS -> it.totalPlants.toDouble()
            ServiceChartMetric.BOOKINGS -> it.bookingsCount.toDouble()
        }
    }?.coerceAtLeast(1.0) ?: 1.0

    val selectedSummary = summaries.firstOrNull { it.serviceName == selectedServiceName }
    val barTrackColor = when {
        isAmoled -> Color.White.copy(alpha = 0.09f)
        isDark -> Color.White.copy(alpha = 0.10f)
        else -> onSurface.copy(alpha = 0.07f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .dashboardCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .padding(16.dp)
            .testTag("dashboard_service_chart_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header + 3-chip metric switcher
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Service Breakdown",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ServiceChartMetric.entries.forEach { metric ->
                        val isSelected = metric == selectedMetric
                        Surface(
                            shape = badgeShape,
                            color = if (isSelected) accentColor else barTrackColor,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(badgeShape)
                                .clickable {
                                    if (!isSelected) {
                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                        onSelectMetric(metric)
                                    }
                                }
                                .testTag("dashboard_chart_metric_${metric.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = metric.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else secondaryInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Animated horizontal capsule bars for all 6 services
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                summaries.forEach { summary ->
                    val rawValue = when (selectedMetric) {
                        ServiceChartMetric.REVENUE -> summary.totalRevenue
                        ServiceChartMetric.PLANTS -> summary.totalPlants.toDouble()
                        ServiceChartMetric.BOOKINGS -> summary.bookingsCount.toDouble()
                    }
                    val targetFraction = if (rawValue > 0.0) (rawValue / maxVal).toFloat().coerceIn(0.04f, 1f) else 0f
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = spring(
                            dampingRatio = IosMotion.MorphSpring.dampingRatio,
                            stiffness = IosMotion.MorphSpring.stiffness
                        ),
                        label = "Bar_${summary.serviceName}"
                    )
                    val isSelected = summary.serviceName == selectedServiceName
                    val formattedVal = when (selectedMetric) {
                        ServiceChartMetric.REVENUE -> AppFormatter.formatMoneyWhole(summary.totalRevenue)
                        ServiceChartMetric.PLANTS -> AppFormatter.formatNumber(summary.totalPlants)
                        ServiceChartMetric.BOOKINGS -> "${summary.bookingsCount}"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(badgeShape)
                            .background(
                                if (isSelected) summary.accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)
                                else Color.Transparent,
                                badgeShape
                            )
                            .clickable {
                                haptics.play(Haptic.Select, HapticArea.CARDS_AND_GESTURES)
                                onSelectService(summary.serviceName)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("dashboard_service_bar_${summary.shortLabel.lowercase().replace(" ", "_")}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.width(74.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(summary.accentColor)
                            )
                            Text(
                                text = summary.shortLabel,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) onSurface else secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(barTrackColor)
                        ) {
                            if (animatedFraction > 0.005f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedFraction)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(percent = 50))
                                        .background(summary.accentColor)
                                )
                            }
                        }

                        Text(
                            text = formattedVal,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isSelected) summary.accentColor else onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            // Live Selected Service Detail Strip
            AnimatedVisibility(
                visible = selectedSummary != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                selectedSummary?.let { summary ->
                    AnimatedContent(
                        targetState = summary,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "SelectedServiceStrip"
                    ) { item ->
                        val stripShape = appMediumShape()
                        Surface(
                            shape = stripShape,
                            color = item.accentColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.08f),
                            border = BorderStroke(
                                0.75.dp,
                                item.accentColor.copy(alpha = if (isDark || isAmoled) 0.35f else 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = item.serviceName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurface
                                    )
                                    Text(
                                        text = "${item.bookingsCount} bookings · ${AppFormatter.formatNumber(item.totalPlants)} plants · ${AppFormatter.formatMoneyWhole(item.totalRevenue)} · Due ${AppFormatter.formatMoneyWhole(item.totalPending)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = secondaryInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = item.accentColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                            onOpenService(item.serviceName)
                                        }
                                        .testTag("dashboard_open_selected_service")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Open",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        ThemedIcon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Open ${item.serviceName}",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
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
}

private data class QuickActionSpec(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val badgeCount: Int = 0,
    val alertDot: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * 3. Quick Command Hub (2×4 Tactile Action Grid):
 *    Payments (red badge), Inventory (amber dot), Attendance, Seasonal,
 *    Contacts, QR Scan, Garden Plan, New Entry.
 */
@Composable
internal fun QuickCommandHubCard(
    pendingPaymentsCount: Int,
    hasLowStock: Boolean,
    onOpenPayments: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenSeasonal: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenQrScan: () -> Unit,
    onOpenGardenPlan: () -> Unit,
    onOpenNewEntry: () -> Unit,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onExportPnlPdf: (() -> Unit)? = null,
    isExportingPnlPdf: Boolean = false,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)

    val actions = listOf(
        QuickActionSpec("Payments", Icons.Default.Payments, Color(0xFFDC2626), badgeCount = pendingPaymentsCount, testTag = "quick_action_payments", onClick = onOpenPayments),
        QuickActionSpec("Inventory", Icons.Default.Inventory2, Color(0xFFD97706), alertDot = hasLowStock, testTag = "quick_action_inventory", onClick = onOpenInventory),
        QuickActionSpec("Attendance", Icons.Default.HowToReg, Color(0xFF2563EB), testTag = "quick_action_attendance", onClick = onOpenAttendance),
        QuickActionSpec("Seasonal", Icons.Default.NotificationsActive, Color(0xFF7C3AED), testTag = "quick_action_seasonal", onClick = onOpenSeasonal),
        QuickActionSpec("Contacts", Icons.Default.Contacts, Color(0xFF0D9488), testTag = "quick_action_contacts", onClick = onOpenContacts),
        QuickActionSpec("QR Scan", Icons.Default.QrCodeScanner, Color(0xFF0A84FF), testTag = "quick_action_qr", onClick = onOpenQrScan),
        QuickActionSpec("Garden Plan", Icons.Default.CalendarMonth, Color(0xFF059669), testTag = "quick_action_garden", onClick = onOpenGardenPlan),
        QuickActionSpec("New Entry", Icons.Default.AddCircleOutline, Color(0xFF16A34A), testTag = "quick_action_new_entry", onClick = onOpenNewEntry)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .dashboardCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .padding(16.dp)
            .testTag("dashboard_quick_command_hub")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Command Hub",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (onExportPnlPdf != null) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = emerald.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                        border = BorderStroke(
                            0.75.dp,
                            emerald.copy(alpha = if (isDark || isAmoled) 0.42f else 0.28f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable(enabled = !isExportingPnlPdf) {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onExportPnlPdf()
                            }
                            .testTag("dashboard_export_pnl_pdf_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isExportingPnlPdf) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 1.8.dp,
                                    color = emerald
                                )
                            } else {
                                ThemedIcon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "Export P&L Report PDF",
                                    tint = emerald,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (isExportingPnlPdf) "Generating…" else "P&L Report PDF",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = emerald,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            actions.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { action ->
                        QuickCommandTile(
                            spec = action,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            onTap = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                action.onClick()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCommandTile(
    spec: QuickActionSpec,
    isDark: Boolean,
    isAmoled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val squircleShape = appMediumShape()
    val tileBg = spec.color.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f)
    val borderColor = spec.color.copy(alpha = if (isDark || isAmoled) 0.30f else 0.18f)

    Column(
        modifier = modifier
            .iosPressable(onClick = onTap)
            .testTag(spec.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(squircleShape)
                    .background(tileBg, squircleShape)
                    .border(0.75.dp, borderColor, squircleShape),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = spec.icon,
                    contentDescription = spec.label,
                    tint = spec.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            if (spec.badgeCount > 0) {
                val badgeText = if (spec.badgeCount > 99) "99+" else spec.badgeCount.toString()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-4).dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color(0xFFDC2626))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            } else if (spec.alertDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(if (isAmoled) Color.Black else MaterialTheme.colorScheme.surface)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B))
                )
            }
        }

        Text(
            text = spec.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact glass-aware PayFlow Cash & Receivables snapshot card for the Dashboard.
 * Shows recoverable Receivables ("To Receive") strictly excluding `PAID` transactions
 * alongside total non-returnable paid out (`type == "PAID"`).
 */
@Composable
internal fun PayFlowUdhaarSnapshotCard(
    snapshot: PayFlowUdhaarSnapshot,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onOpenPayFlow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val isMaterialLook = MaterialLookPreference.enabled
    val expressiveColors = LocalExpressiveExtendedColors.current
    val cardShape = if (isMaterialLook) RoundedCornerShape(24.dp) else appCardShape()
    val tileShape = if (isMaterialLook) RoundedCornerShape(18.dp) else appMediumShape()
    val indigo = if (isMaterialLook) MaterialTheme.colorScheme.primary else Color(0xFF6366F1)
    val rose = if (isMaterialLook) MaterialTheme.colorScheme.error else if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)
    val emerald = if (isMaterialLook) expressiveColors.positive else if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val slateInk = if (isMaterialLook) MaterialTheme.colorScheme.onSecondaryContainer else if (isDark || isAmoled) Color(0xFFC7D2FE) else Color(0xFF4338CA)
    val innerBg = when {
        isMaterialLook -> MaterialTheme.colorScheme.surfaceContainerHigh
        isAmoled -> Color.White.copy(alpha = 0.055f)
        isDark -> Color.White.copy(alpha = 0.06f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f)
    }
    val hasPending = snapshot.pendingUdhaarPartyCount > 0
    val cardInteraction = remember { MutableInteractionSource() }
    val cardSurfaceMod = if (isMaterialLook) {
        Modifier
            .expressivePressMorph(
                interactionSource = cardInteraction,
                restingCornerDp = 24.dp,
                pressedCornerDp = 14.dp
            )
            .background(
                if (isDark || isAmoled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                cardShape
            )
            .clickable(
                interactionSource = cardInteraction,
                indication = androidx.compose.material3.ripple()
            ) {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onOpenPayFlow()
            }
    } else {
        Modifier
            .dashboardCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled
            )
            .iosPressable(onClick = {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onOpenPayFlow()
            })
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(cardSurfaceMod)
            .padding(16.dp)
            .testTag("dashboard_payflow_udhaar_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(if (isMaterialLook) RoundedCornerShape(12.dp) else appSmallShape())
                            .background(
                                if (isMaterialLook) MaterialTheme.colorScheme.primaryContainer
                                else indigo.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "PayFlow",
                            tint = if (isMaterialLook) MaterialTheme.colorScheme.onPrimaryContainer else indigo,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "PayFlow Cash & Receivables",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isMaterialLook) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (hasPending) MaterialTheme.colorScheme.errorContainer else expressiveColors.positiveContainer)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (hasPending) {
                                        "${snapshot.pendingUdhaarPartyCount} ${if (snapshot.pendingUdhaarPartyCount == 1) "party" else "parties"} to receive"
                                    } else {
                                        "All receivables settled"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (hasPending) MaterialTheme.colorScheme.onErrorContainer else expressiveColors.onPositiveContainer
                                )
                            }
                        } else {
                            Text(
                                text = if (hasPending) {
                                    "${snapshot.pendingUdhaarPartyCount} ${if (snapshot.pendingUdhaarPartyCount == 1) "party" else "parties"} to receive"
                                } else {
                                    "All receivables settled"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (hasPending) rose else emerald
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Open",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = indigo
                    )
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open PayFlow",
                        tint = indigo,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(tileShape)
                        .background(
                            when {
                                isMaterialLook && hasPending -> MaterialTheme.colorScheme.errorContainer
                                isMaterialLook -> expressiveColors.positiveContainer
                                else -> innerBg
                            },
                            tileShape
                        )
                        .then(
                            if (!isMaterialLook) {
                                Modifier.border(
                                    0.75.dp,
                                    rose.copy(alpha = if (hasPending) 0.30f else 0.14f),
                                    tileShape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "To Receive",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = when {
                            isMaterialLook && hasPending -> MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.80f)
                            isMaterialLook -> expressiveColors.onPositiveContainer.copy(alpha = 0.80f)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    ExpressiveDigitRoll(
                        text = AppFormatter.formatMoneyWhole(snapshot.recoverableUdhaarTotal),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = when {
                            isMaterialLook && hasPending -> MaterialTheme.colorScheme.onErrorContainer
                            isMaterialLook -> expressiveColors.onPositiveContainer
                            hasPending -> rose
                            else -> emerald
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(tileShape)
                        .background(
                            if (isMaterialLook) MaterialTheme.colorScheme.secondaryContainer else innerBg,
                            tileShape
                        )
                        .then(
                            if (!isMaterialLook) {
                                Modifier.border(
                                    0.75.dp,
                                    indigo.copy(alpha = if (isDark || isAmoled) 0.28f else 0.20f),
                                    tileShape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Paid Out",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isMaterialLook) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ExpressiveDigitRoll(
                        text = AppFormatter.formatMoneyWhole(snapshot.totalNormalPaidOut),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = slateInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

