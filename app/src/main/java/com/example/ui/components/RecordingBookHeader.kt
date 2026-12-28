package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.components.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState

/**
 * Slim containerless Recording Book utility row placed above the KPI summary cards.
 * Keeps the exact original parameter signature so all callers remain source-compatible.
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
    val haptics = rememberHaptics()

    // Keep legacy parameters accepted for source compatibility with all callers
    @Suppress("UNUSED_EXPRESSION")
    title
    @Suppress("UNUSED_EXPRESSION")
    hazeState
    @Suppress("UNUSED_EXPRESSION")
    backdrop

    val mutedLabelColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.62f) else Color(0xFF64748B)
    val calmPillBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val calmPillBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)
    val calmPillFg = if (isDark || isAmoled) Color.White.copy(alpha = 0.84f) else Color(0xFF334155)
    val badgeShape = RoundedCornerShape(percent = 50)
    val countLabel = if (count == 1) "1 record" else "$count records"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .heightIn(min = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: subtle SUMMARY section label + compact tonal count pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "SUMMARY",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = mutedLabelColor,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .clip(badgeShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f))
                    .border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark || isAmoled) 0.30f else 0.22f),
                        shape = badgeShape
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = countLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }

        // Right: compact inline Share & Hide/Summary utility actions
        if (onShareBookSummary != null || onToggleSummaryCollapse != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onShareBookSummary != null) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(calmPillBg, CircleShape)
                            .border(0.75.dp, calmPillBorder, CircleShape)
                            .clickable {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onShareBookSummary()
                            }
                            .testTag("recording_book_share_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share book summary",
                            tint = calmPillFg,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (onToggleSummaryCollapse != null) {
                    Row(
                        modifier = Modifier
                            .height(30.dp)
                            .clip(badgeShape)
                            .background(calmPillBg, badgeShape)
                            .border(0.75.dp, calmPillBorder, badgeShape)
                            .clickable {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onToggleSummaryCollapse()
                            }
                            .padding(horizontal = 10.dp)
                            .testTag("recording_book_collapse_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isSummaryCollapsed) "Summary" else "Hide",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = calmPillFg,
                            maxLines = 1
                        )
                        ThemedIcon(
                            imageVector = if (isSummaryCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                            contentDescription = if (isSummaryCollapsed) "Expand summary" else "Collapse summary",
                            tint = calmPillFg,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
