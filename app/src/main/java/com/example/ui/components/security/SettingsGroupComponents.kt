package com.example.ui.components.security

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.wallpaperLegibleCardColor
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LocalUiDensityScale
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.cardShadowElevationDp

val LocalWallpaperScreen = compositionLocalOf<WallpaperScreen?> { null }

/**
 * Shared flat grouped page background matching iOS 26 inset-grouped aesthetic.
 */
@Composable
fun settingsPageBackgroundColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.Black
    isDark -> Color.Black
    else -> Color(0xFFF2F2F7)
}

/**
 * Shared flat inset-grouped card surface color.
 */
@Composable
fun settingsGroupSurfaceColor(isDark: Boolean, isAmoled: Boolean): Color {
    val solid = when {
        isAmoled -> Color(0xFF141416)
        isDark -> Color(0xFF1C1C1E)
        else -> Color.White
    }
    val screen = LocalWallpaperScreen.current ?: return solid
    return wallpaperLegibleCardColor(
        screen = screen,
        solidFallback = solid,
        isDark = isDark,
        isAmoled = isAmoled
    )
}

/**
 * iOS 26 inset-grouped container with optional sentence-case section header.
 */
@Composable
fun SettingsInsetGroup(
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    isDark: Boolean = isAmoled,
    content: @Composable ColumnScope.() -> Unit
) {
    val containerColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val shape = appCardShape()
    val densityScale = LocalUiDensityScale.current
    val shadowDp = cardShadowElevationDp(softDefault = 0.dp, strongFallback = 4.dp)
    val borderStroke = if (DisplayPreferences.cardBorderEnabled) {
        BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = when {
                    isAmoled -> 0.34f
                    isDark -> 0.28f
                    else -> 0.26f
                }
            )
        )
    } else {
        null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = 18.dp,
                    top = 12.dp * densityScale,
                    bottom = 8.dp * densityScale
                )
            )
        }

        Surface(
            shape = shape,
            color = containerColor,
            border = borderStroke,
            tonalElevation = 0.dp,
            shadowElevation = shadowDp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

/**
 * Inset hairline divider aligned to the row text column (clears the 30.dp icon tile).
 */
@Composable
fun SettingsInsetDivider(
    modifier: Modifier = Modifier,
    startPadding: Dp = 60.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(0.6.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    )
}

/**
 * Crisp 30.dp rounded-square icon tile filled with a solid vibrant color and centered white icon.
 */
@Composable
fun SettingsIconTile(
    icon: ImageVector,
    tileColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    iconSize: Dp = 18.dp,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(appSmallShape())
            .background(tileColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Standardized inset-grouped settings row supporting navigation chevrons, trailing values,
 * destructive styling, and custom trailing controls (e.g., Switch).
 */
@Composable
fun SettingsInsetRow(
    icon: ImageVector,
    tileColor: Color,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingValue: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    isDestructive: Boolean = false,
    testTag: String? = null,
    enableClickHaptic: Boolean = true
) {
    val haptics = com.example.ui.haptics.rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "SettingsRowPress"
    )
    val titleColor = if (isDestructive) {
        Color(0xFFFF3B30)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val densityScale = LocalUiDensityScale.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp * densityScale)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = {
                            if (enableClickHaptic) {
                                haptics.play(
                                    com.example.ui.haptics.Haptic.Tap,
                                    com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS
                                )
                            }
                            onClick()
                        }
                    )
                } else {
                    Modifier
                }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 11.dp * densityScale),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconTile(
            icon = icon,
            tileColor = tileColor
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(10.dp))
            trailingContent()
        } else if (onClick != null || !trailingValue.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!trailingValue.isNullOrBlank()) {
                    Text(
                        text = trailingValue,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
