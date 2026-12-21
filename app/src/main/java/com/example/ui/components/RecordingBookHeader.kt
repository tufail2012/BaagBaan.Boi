package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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
 * Shared Recording Book Header Banner with 3-mode styling (Liquid Glass, Material 3 Soft Blur,
 * Pure Flat / AMOLED), live record counter badge, optional KPI collapse/expand toggle,
 * and optional share book summary action.
 */
@Composable
fun RecordingBookHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    backdrop: Backdrop? = null,
    isSummaryCollapsed: Boolean = false,
    onToggleSummaryCollapse: (() -> Unit)? = null,
    onShareBookSummary: (() -> Unit)? = null
) {
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val isPureFlat = !isMaterialLook && (
        !LiquidGlassPreference.enabled ||
            !LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
        )
    val haptics = rememberHaptics()
    val headerShape = RoundedCornerShape(18.dp)

    // Keep hazeState parameter accepted for backward compatibility with existing callers
    @Suppress("UNUSED_EXPRESSION")
    hazeState

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp)
            .recordsCardSurface(
                backdrop = backdrop,
                shape = headerShape,
                isDark = isDark,
                isAmoled = isAmoled
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = if (onToggleSummaryCollapse != null || onShareBookSummary != null) 4.dp else 12.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book Icon & Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            iconTileColor(
                                Icons.Default.MenuBook,
                                MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f),
                                isDark
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isMaterialLook || isPureFlat) MaterialTheme.colorScheme.onSurface else if (isDark) Color.White else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Live record counter badge
            val badgeShape = RoundedCornerShape(percent = 50)
            val badgeBg = when {
                isPureFlat || isAmoled -> MaterialTheme.colorScheme.primary.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)
                else -> Color.Transparent
            }
            val badgeFillBrush = Brush.verticalGradient(
                if (isDark) listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))
                else listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.35f))
            )
            val badgeBorderBrush = Brush.verticalGradient(
                listOf(
                    if (isPureFlat) MaterialTheme.colorScheme.primary.copy(alpha = 0.30f) else Color.White.copy(alpha = if (isDark) 0.60f else 0.85f),
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                )
            )

            Box(
                modifier = Modifier
                    .clip(badgeShape)
                    .then(
                        if (isPureFlat || isAmoled) Modifier.background(badgeBg, shape = badgeShape)
                        else Modifier.background(badgeFillBrush, shape = badgeShape)
                    )
                    .border(BorderStroke(0.75.dp, badgeBorderBrush), shape = badgeShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = "$count",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }

            if (onShareBookSummary != null) {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onShareBookSummary()
                    },
                    modifier = Modifier.testTag("recording_book_share_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share book summary",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (onToggleSummaryCollapse != null) {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                        onToggleSummaryCollapse()
                    },
                    modifier = Modifier.testTag("recording_book_collapse_toggle")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = if (isSummaryCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                            contentDescription = if (isSummaryCollapsed) "Expand summary" else "Collapse summary",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

