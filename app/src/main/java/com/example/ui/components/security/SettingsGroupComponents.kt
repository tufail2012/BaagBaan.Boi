package com.example.ui.components.security

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.iosPressScale
import com.example.ui.animation.waterDropRipple
import com.example.ui.components.isGlassSupported
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.navLiquidGlass
import com.example.ui.components.wallpaperLegibleCardColor
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.LocalUiDensityScale
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.cardShadowElevationDp
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isWallpaperActiveFor
import com.example.ui.theme.LocalExpressiveExtendedColors
import com.example.ui.theme.expressivePressMorph

val LocalWallpaperScreen = compositionLocalOf<WallpaperScreen?> { null }
val LocalSettingsGlassBackdrop = compositionLocalOf<com.example.ui.components.backdrop.Backdrop?> { null }

/**
 * Shared optical glass / frosted blur / flat surface modifier for Settings cards and sub-pages.
 * Samples [LocalSettingsGlassBackdrop] (which MUST be attached only to a strictly closed sibling
 * background Box holding PremiumGlassAmbientBackdrop — never an ancestor of the card itself).
 */
@Composable
fun Modifier.settingsLiquidGlassSurface(
    shape: CornerBasedShape,
    isDark: Boolean,
    isAmoled: Boolean,
    area: LiquidGlassArea = LiquidGlassArea.DASHBOARD_AND_TOOLS
): Modifier {
    val backdrop = LocalSettingsGlassBackdrop.current
    val isMaterialLook = MaterialLookPreference.enabled
    val useRealLiquidGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(area) &&
        backdrop != null

    if (useRealLiquidGlass && backdrop != null) {
        val rimBrush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark || isAmoled) 0.28f else 0.72f),
                Color.White.copy(alpha = if (isDark || isAmoled) 0.08f else 0.28f),
                Color.White.copy(alpha = if (isDark || isAmoled) 0.03f else 0.14f)
            )
        )
        return this
            .clip(shape)
            .navLiquidGlass(
                shape = shape,
                backdrop = backdrop,
                area = area
            )
            .border(width = 0.65.dp, brush = rimBrush, shape = shape)
    }

    if (isMaterialLook) {
        val wpScreen = LocalWallpaperScreen.current
        val wpActive = wpScreen != null && isWallpaperActiveFor(wpScreen, isDark = isDark, isAmoled = isAmoled)
        if (wpActive && backdrop != null) {
            val kyantBackdrop = backdrop
            return this.material3SoftBlurSurface(
                backdrop = kyantBackdrop,
                shape = shape,
                blurRadius = 22.dp,
                darkAlpha = 0.66f,
                lightAlpha = 0.76f
            )
        }
        val m3Container = if (isDark || isAmoled) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
        return this
            .clip(shape)
            .background(m3Container, shape)
    }

    val containerColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val shadowDp = cardShadowElevationDp(softDefault = 0.dp, strongFallback = 4.dp)
    val shadowMod = if (shadowDp > 0.dp) {
        Modifier.shadow(elevation = shadowDp, shape = shape)
    } else {
        Modifier
    }
    val borderMod = if (DisplayPreferences.cardBorderEnabled) {
        Modifier.border(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = when {
                    isAmoled -> 0.34f
                    isDark -> 0.28f
                    else -> 0.26f
                }
            ),
            shape = shape
        )
    } else {
        Modifier
    }

    return this
        .then(shadowMod)
        .clip(shape)
        .background(containerColor, shape)
        .then(borderMod)
}

/**
 * Shared flat grouped page background aligned with the active Material 3 color palette.
 */
@Composable
fun settingsPageBackgroundColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.Black
    else -> MaterialTheme.colorScheme.background
}

/**
 * Shared flat inset-grouped card surface color aligned with active palette tonal roles.
 */
@Composable
fun settingsGroupSurfaceColor(isDark: Boolean, isAmoled: Boolean): Color {
    val solid = when {
        isAmoled -> MaterialTheme.colorScheme.surfaceContainer
        isDark -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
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
 * iOS 27 inset-grouped container supporting real optical Liquid Glass, Material 3 Soft Blur,
 * and Pure Flat / AMOLED modes automatically via [settingsLiquidGlassSurface].
 */
@Composable
fun SettingsInsetGroup(
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    isDark: Boolean = isAmoled,
    area: LiquidGlassArea = LiquidGlassArea.DASHBOARD_AND_TOOLS,
    content: @Composable ColumnScope.() -> Unit
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val shape = if (isMaterialLook) RoundedCornerShape(24.dp) else appCardShape()
    val densityScale = LocalUiDensityScale.current
    val fontVis = LocalFontVisibilityLevel.current
    val wpScreen = LocalWallpaperScreen.current
    val wpActive = wpScreen != null && isWallpaperActiveFor(wpScreen, isDark = isDark, isAmoled = isAmoled)

    val headerColor = when {
        fontVis == FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color.White else Color.Black
        wpActive && (isDark || isAmoled) -> Color.White.copy(alpha = 0.86f)
        wpActive -> Color(0xFF0F172A).copy(alpha = 0.82f)
        isMaterialLook -> LocalExpressiveExtendedColors.current.mutedEyebrow
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = if (isMaterialLook) title.uppercase() else title,
                fontSize = if (isMaterialLook) 11.5.sp else 13.sp,
                letterSpacing = if (isMaterialLook) 0.8.sp else 0.sp,
                fontWeight = boostTextWeight(
                    if (isMaterialLook || wpActive) FontWeight.SemiBold else FontWeight.Medium,
                    fontVis
                ),
                color = headerColor,
                modifier = Modifier.padding(
                    start = 18.dp,
                    top = 12.dp * densityScale,
                    bottom = 8.dp * densityScale
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .settingsLiquidGlassSurface(
                    shape = shape,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    area = area
                ),
            content = content
        )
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
    if (MaterialLookPreference.enabled) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(start = startPadding)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.55f))
        )
        return
    }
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
    val isMaterialLook = MaterialLookPreference.enabled
    val tileShape = if (isMaterialLook) RoundedCornerShape(12.dp) else appSmallShape()
    val (bgColor, iconTint) = if (isMaterialLook) {
        val cs = MaterialTheme.colorScheme
        val ext = LocalExpressiveExtendedColors.current
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(tileColor.toArgb(), hsv)
        val hue = hsv[0]
        val sat = hsv[1]
        when {
            sat < 0.12f -> cs.secondaryContainer to cs.onSecondaryContainer
            hue < 18f || hue >= 340f -> cs.errorContainer to cs.onErrorContainer
            hue in 18f..55f -> ext.warningContainer to ext.onWarningContainer
            hue in 75f..165f -> ext.positiveContainer to ext.onPositiveContainer
            hue in 265f..339f -> cs.tertiaryContainer to cs.onTertiaryContainer
            else -> cs.primaryContainer to cs.onPrimaryContainer
        }
    } else {
        tileColor to Color.White
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(tileShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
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
    val titleColor = if (isDestructive) {
        Color(0xFFFF3B30)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val densityScale = LocalUiDensityScale.current
    val isMaterialLook = MaterialLookPreference.enabled
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp * densityScale)
            .then(
                if (isMaterialLook && onClick != null) {
                    Modifier.expressivePressMorph(
                        interactionSource = interactionSource,
                        restingCornerDp = 16.dp,
                        pressedCornerDp = 10.dp
                    )
                } else {
                    Modifier.iosPressScale(
                        interactionSource = interactionSource,
                        scaleDown = 0.978f,
                        enabled = onClick != null
                    )
                }
            )
            .then(
                if (onClick != null) {
                    Modifier
                        .waterDropRipple(
                            color = if (isDestructive) Color(0xFFFF3B30) else MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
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
