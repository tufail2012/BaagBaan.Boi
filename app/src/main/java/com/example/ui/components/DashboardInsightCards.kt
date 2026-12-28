package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.components.backdrop.Backdrop
import kotlin.math.roundToInt

/**
 * 4. Garden Planning & Trellis Progress Card:
 *    Total Garden Sites, Total Kanal Area, Trellis Installation Progress with emerald bar.
 */
@Composable
internal fun GardenPlanningProgressCard(
    gardenSitesCount: Int,
    totalKanalArea: Double,
    trellisDoneCount: Int,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onOpenGardenPlanning: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val tileShape = appMediumShape()
    val teal = if (isDark || isAmoled) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant

    val rawProgress = if (gardenSitesCount > 0) (trellisDoneCount.toFloat() / gardenSitesCount.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(
            dampingRatio = IosMotion.MorphSpring.dampingRatio,
            stiffness = IosMotion.MorphSpring.stiffness
        ),
        label = "TrellisProgress"
    )
    val formattedKanal = "${AppFormatter.formatNumber(totalKanalArea, minFractionDigits = 0, maxFractionDigits = 2)} Kanal"
    val trackColor = when {
        isAmoled -> Color.White.copy(alpha = 0.12f)
        isDark -> Color.White.copy(alpha = 0.14f)
        else -> onSurface.copy(alpha = 0.08f)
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
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onOpenGardenPlanning()
            }
            .padding(16.dp)
            .testTag("dashboard_garden_progress_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(appSmallShape())
                            .background(teal.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Park,
                            contentDescription = null,
                            tint = teal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Garden Planning & Trellis",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tap to manage orchard layouts",
                            fontSize = 11.sp,
                            color = secondaryInk
                        )
                    }
                }
                ThemedIcon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Garden Planning",
                    tint = secondaryInk,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = tileShape,
                    color = teal.copy(alpha = if (isDark || isAmoled) 0.12f else 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = "Garden Sites",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryInk
                        )
                        Text(
                            text = AppFormatter.formatNumber(gardenSitesCount),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = teal
                        )
                    }
                }
                Surface(
                    shape = tileShape,
                    color = emerald.copy(alpha = if (isDark || isAmoled) 0.12f else 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = "Total Kanal Area",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryInk
                        )
                        Text(
                            text = formattedKanal,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = emerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Trellis Installation Progress",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = onSurface
                    )
                    Text(
                        text = "$trellisDoneCount / $gardenSitesCount Trellis Comp.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = emerald
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(trackColor)
                ) {
                    if (animatedProgress > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(8.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(emerald)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 5. Top Pending Dues — Quick Follow-Up Card:
 *    Lists top 5 farmers with highest remaining balance > 0, with 1-tap Call & WhatsApp buttons.
 */
@Composable
internal fun TopPendingDuesCard(
    topDues: List<TopDueItem>,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val badgeShape = appSmallShape()
    val crimson = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)
    val whatsAppGreen = if (isDark || isAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant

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
            .testTag("dashboard_top_dues_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(badgeShape)
                            .background(crimson.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = crimson,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = "Top Pending Dues",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = crimson.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onViewAll()
                        }
                        .testTag("dashboard_top_dues_view_all")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "View All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = crimson
                        )
                        ThemedIcon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View all pending dues",
                            tint = crimson,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            if (topDues.isEmpty()) {
                Text(
                    text = "All bookings in this period are fully settled.",
                    fontSize = 13.sp,
                    color = secondaryInk,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                topDues.forEachIndexed { idx, due ->
                    if (idx > 0) {
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.25f else 0.4f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = due.farmerName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${due.serviceType} · #${due.serialNumber.removePrefix("#")}",
                                    fontSize = 11.sp,
                                    color = secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = AppFormatter.formatMoneyWhole(due.amountDue),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = crimson
                            )
                        }

                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                dialFarmer(context, due.contactNumber)
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)
                            ),
                            modifier = Modifier.testTag("dashboard_due_call_$idx")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call ${due.farmerName}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                sendDashboardWhatsAppReminder(context, due)
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = whatsAppGreen.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f)
                            ),
                            modifier = Modifier.testTag("dashboard_due_whatsapp_$idx")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "WhatsApp ${due.farmerName}",
                                tint = whatsAppGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 6. Top Varieties & Rootstocks Leaderboard Card:
 *    Ranks top 5 most-booked varieties/rootstocks with animated proportional accent bars.
 */
@Composable
internal fun TopVarietiesLeaderboardCard(
    varieties: List<VarietyStat>,
    backdrop: Backdrop?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val cardShape = appCardShape()
    val badgeShape = appSmallShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val maxPlants = varieties.maxOfOrNull { it.totalPlants }?.coerceAtLeast(1) ?: 1
    val trackColor = when {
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
            .testTag("dashboard_varieties_leaderboard_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(badgeShape)
                        .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = "Top Varieties & Rootstocks",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
            }

            if (varieties.isEmpty()) {
                Text(
                    text = "No variety bookings recorded in this period.",
                    fontSize = 13.sp,
                    color = secondaryInk,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                varieties.forEachIndexed { idx, stat ->
                    val fraction = (stat.totalPlants.toFloat() / maxPlants.toFloat()).coerceIn(0.05f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = spring(
                            dampingRatio = IosMotion.MorphSpring.dampingRatio,
                            stiffness = IosMotion.MorphSpring.stiffness
                        ),
                        label = "VarietyBar_$idx"
                    )
                    val rankColor = when (idx) {
                        0 -> Color(0xFFD97706)
                        1 -> if (isDark || isAmoled) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        2 -> Color(0xFFB45309)
                        else -> accentColor
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(badgeShape)
                                    .background(rankColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = rankColor
                                )
                            }
                            Text(
                                text = stat.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${AppFormatter.formatNumber(stat.totalPlants)} plants",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = secondaryInk
                            )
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
                                    .fillMaxWidth(animatedFraction)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(rankColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 7. Recent Bookings Feed Card:
 *    Shows the 5 most recent entries across both CropRecord and GardenPlanningEntry
 *    sorted by timestamp descending, with colored category badge & status pill.
 */
@Composable
internal fun RecentBookingsFeedCard(
    feedItems: List<RecentFeedItem>,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val badgeShape = appSmallShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val crimson = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)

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
            .testTag("dashboard_recent_feed_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(badgeShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = "Recent Bookings",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
            }

            if (feedItems.isEmpty()) {
                Text(
                    text = "No recent bookings found in this time range.",
                    fontSize = 13.sp,
                    color = secondaryInk,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                feedItems.forEachIndexed { idx, item ->
                    if (idx > 0) {
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.25f else 0.4f)
                        )
                    }
                    val catColor = serviceAccentColor(item.serviceType)
                    val statusColor = when {
                        item.isPaid -> emerald
                        item.isAdvance -> amber
                        else -> crimson
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(badgeShape)
                            .clickable {
                                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                                onOpenCategory(item.serviceType)
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("dashboard_recent_item_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(badgeShape)
                                .background(catColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                .border(0.75.dp, catColor.copy(alpha = 0.3f), badgeShape),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = item.serviceType,
                                tint = catColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.farmerName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(serviceShortLabel(item.serviceType))
                                    if (item.plants > 0) {
                                        append(" · ${AppFormatter.formatNumber(item.plants)} plants")
                                    }
                                    append(" · ${AppFormatter.formatDisplayDate(item.timestamp)}")
                                },
                                fontSize = 11.sp,
                                color = secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = AppFormatter.formatMoneyWhole(item.totalAmount),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .clip(badgeShape)
                                    .background(statusColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.statusLabel,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 8. Delivery Readiness & Fulfillment Tracker Card:
 *    Shows animated "% Delivered" progress bar, 3 compact KPI pills
 *    ("Delivered", "Pending Delivery", "Plants Left"), and 1-tap action to open records.
 */
@Composable
internal fun DeliveryReadinessCard(
    snapshot: DashboardSnapshot,
    accent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    onOpenRecords: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val cardShape = appCardShape()
    val tileShape = appMediumShape()
    val badgeShape = appSmallShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val trackColor = when {
        isAmoled -> Color.White.copy(alpha = 0.12f)
        isDark -> Color.White.copy(alpha = 0.14f)
        else -> onSurface.copy(alpha = 0.08f)
    }

    val totalTrackedPlants = snapshot.deliveredPlantsCount + snapshot.pendingDeliveryPlantsCount
    val rawRatio = when {
        totalTrackedPlants > 0 -> snapshot.deliveredPlantsCount.toFloat() / totalTrackedPlants.toFloat()
        snapshot.totalActiveBookingsCount > 0 -> snapshot.deliveredBookingsCount.toFloat() / snapshot.totalActiveBookingsCount.toFloat()
        else -> 0f
    }.coerceIn(0f, 1f)

    val animatedRatio by animateFloatAsState(
        targetValue = rawRatio,
        animationSpec = spring(
            dampingRatio = IosMotion.MorphSpring.dampingRatio,
            stiffness = IosMotion.MorphSpring.stiffness
        ),
        label = "DeliveryReadinessProgress"
    )
    val pctDelivered = (animatedRatio * 100f).roundToInt()
    val progressColor = when {
        pctDelivered >= 80 -> emerald
        pctDelivered >= 35 -> accent
        else -> amber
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
            .clickable {
                haptics.play(Haptic.Tap, HapticArea.CARDS_AND_GESTURES)
                onOpenRecords()
            }
            .padding(16.dp)
            .testTag("dashboard_delivery_readiness_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(badgeShape)
                            .background(progressColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = progressColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Delivery Readiness",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (snapshot.totalActiveBookingsCount > 0) {
                                "${snapshot.deliveredBookingsCount} of ${snapshot.totalActiveBookingsCount} active bookings delivered"
                            } else {
                                "No active bookings in this period"
                            },
                            fontSize = 11.sp,
                            color = secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = progressColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onOpenRecords()
                        }
                        .testTag("dashboard_delivery_open_records")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Records",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = progressColor
                        )
                        ThemedIcon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open records",
                            tint = progressColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            // Animated "% Delivered" progress bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$pctDelivered% Delivered",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = progressColor
                    )
                    Text(
                        text = "${AppFormatter.formatNumber(snapshot.deliveredPlantsCount)} / ${AppFormatter.formatNumber(totalTrackedPlants)} plants",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = secondaryInk
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(trackColor)
                ) {
                    if (animatedRatio > 0.004f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedRatio)
                                .height(8.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(progressColor)
                        )
                    }
                }
            }

            // 3 Compact KPI Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeliveryKpiPill(
                    label = "Delivered",
                    value = AppFormatter.formatNumber(snapshot.deliveredBookingsCount),
                    subLabel = "${AppFormatter.formatNumber(snapshot.deliveredPlantsCount)} plants",
                    tint = emerald,
                    shape = tileShape,
                    isDarkOrAmoled = isDark || isAmoled,
                    modifier = Modifier.weight(1f)
                )
                DeliveryKpiPill(
                    label = "Pending Delivery",
                    value = AppFormatter.formatNumber(snapshot.pendingDeliveryBookingsCount),
                    subLabel = "active",
                    tint = amber,
                    shape = tileShape,
                    isDarkOrAmoled = isDark || isAmoled,
                    modifier = Modifier.weight(1f)
                )
                DeliveryKpiPill(
                    label = "Plants Left",
                    value = AppFormatter.formatNumber(snapshot.pendingDeliveryPlantsCount),
                    subLabel = "to dispatch",
                    tint = accent,
                    shape = tileShape,
                    isDarkOrAmoled = isDark || isAmoled,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DeliveryKpiPill(
    label: String,
    value: String,
    subLabel: String,
    tint: Color,
    shape: CornerBasedShape,
    isDarkOrAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = tint.copy(alpha = if (isDarkOrAmoled) 0.13f else 0.08f),
        border = androidx.compose.foundation.BorderStroke(
            0.7.dp,
            tint.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.20f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 9. Top Villages Leaderboard Card:
 *    Displays the top 5 villages across non-cancelled CropRecord and GardenPlanningEntry
 *    bookings with rank badge, plant count, revenue, pending due chip, and proportional bar.
 */
@Composable
internal fun TopVillagesLeaderboardCard(
    villages: List<VillageStat>,
    accent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier
) {
    val cardShape = appCardShape()
    val badgeShape = appSmallShape()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val emerald = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val crimson = if (isDark || isAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)
    val maxMetric = villages.maxOfOrNull { it.totalPlants }?.takeIf { it > 0 }
        ?: villages.maxOfOrNull { it.totalRevenue }?.toInt()?.coerceAtLeast(1)
        ?: 1
    val usePlantBar = villages.any { it.totalPlants > 0 }
    val trackColor = when {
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
            .testTag("dashboard_villages_leaderboard_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(badgeShape)
                        .background(accent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Column {
                    Text(
                        text = "Top Villages",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurface
                    )
                    Text(
                        text = "Demand & pending dues by route",
                        fontSize = 10.5.sp,
                        color = secondaryInk
                    )
                }
            }

            if (villages.isEmpty()) {
                Text(
                    text = "No village addresses recorded in this period.",
                    fontSize = 13.sp,
                    color = secondaryInk,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                villages.forEachIndexed { idx, stat ->
                    val rawVal = if (usePlantBar) stat.totalPlants.toFloat() else stat.totalRevenue.toFloat()
                    val fraction = (rawVal / maxMetric.toFloat()).coerceIn(0.05f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = spring(
                            dampingRatio = IosMotion.MorphSpring.dampingRatio,
                            stiffness = IosMotion.MorphSpring.stiffness
                        ),
                        label = "VillageBar_$idx"
                    )
                    val rankColor = when (idx) {
                        0 -> Color(0xFFD97706)
                        1 -> if (isDark || isAmoled) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        2 -> Color(0xFFB45309)
                        else -> accent
                    }
                    val hasDue = stat.pendingDue > 0.01

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(badgeShape)
                                    .background(rankColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = rankColor
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stat.village,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${AppFormatter.formatNumber(stat.totalPlants)} plants · ${stat.bookingsCount} ${if (stat.bookingsCount == 1) "booking" else "bookings"} · ${AppFormatter.formatMoneyWhole(stat.totalRevenue)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 10.5.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(badgeShape)
                                    .background(
                                        (if (hasDue) crimson else emerald)
                                            .copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f)
                                    )
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (hasDue) "Due ${AppFormatter.formatMoneyWhole(stat.pendingDue)}" else "Settled",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (hasDue) crimson else emerald,
                                    maxLines = 1
                                )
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
                                    .fillMaxWidth(animatedFraction)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(rankColor)
                            )
                        }
                    }
                }
            }
        }
    }
}
