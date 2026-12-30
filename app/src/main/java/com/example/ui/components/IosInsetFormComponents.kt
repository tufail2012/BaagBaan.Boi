package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.animation.iosSheetUpwardRubberBand
import com.example.ui.animation.rememberTypingGlyphEffectState
import com.example.ui.animation.typingGlyphOverlay
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.boostMutedAlpha
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.legibilityTextShadow
import com.example.ui.components.backdrop.Backdrop

private val InsetEmeraldDark = Color(0xFF34D399)
private val InsetEmeraldLight = Color(0xFF047857)
internal val InsetDueDark = Color(0xFFF87171)
internal val InsetDueLight = Color(0xFFB91C1C)

/**
 * Pure Aurora Mist base canvas color (zero custom wallpaper, locked 120Hz).
 */
fun auroraMistBaseColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF000000)
    isDark -> Color(0xFF0B0E13)
    else -> Color(0xFFF4F5F8)
}

fun insetGroupBackgroundColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF121418)
    isDark -> Color(0xFF151820)
    else -> Color(0xFFFFFFFF)
}

fun insetGroupBorderColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.White.copy(alpha = 0.08f)
    isDark -> Color.White.copy(alpha = 0.08f)
    else -> Color.Black.copy(alpha = 0.06f)
}

fun insetPrimaryTextColor(isDark: Boolean): Color =
    if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)

fun insetSecondaryTextColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

fun insetPlaceholderTextColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)

fun insetDividerColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.White.copy(alpha = 0.09f)
    isDark -> Color.White.copy(alpha = 0.08f)
    else -> Color.Black.copy(alpha = 0.07f)
}

/**
 * Multi-color Apple iOS Settings icon badge palette for New Entry accordion cards.
 */
object NewEntryAccordionColors {
    val Farmer = Color(0xFF0A84FF)    // iOS Blue
    val Order = Color(0xFF30D158)     // iOS Green
    val Payment = Color(0xFFFF9F0A)   // iOS Amber
    val Delivery = Color(0xFF5E5CE6)  // iOS Purple/Indigo
    val Notes = Color(0xFF32ADE6)     // iOS Teal/Cyan
}

/**
 * Distinct vibrant Apple iOS icon badge colors for individual per-field accordion cards.
 */
object NewEntryFieldAccordionColors {
    val Serial = Color(0xFF0A84FF)         // Blue
    val FarmerName = Color(0xFF5856D6)     // Indigo
    val Phone = Color(0xFF30D158)          // Emerald
    val Address = Color(0xFF32ADE6)        // Teal
    val Variety = Color(0xFF34C759)        // Green
    val Rootstock = Color(0xFF10B981)      // Rich Green
    val Feathers = Color(0xFF84CC16)       // Lime
    val Country = Color(0xFF06B6D4)        // Cyan Blue
    val Diameter = Color(0xFF14B8A6)       // Teal
    val Scion = Color(0xFF22C55E)          // Leaf
    val GraftType = Color(0xFFF59E0B)      // Amber
    val GraftCharge = Color(0xFFEAB308)    // Gold
    val SaplingAge = Color(0xFFAC8E68)     // Brown/Olive
    val PlantOrigin = Color(0xFF6366F1)    // Indigo
    val Area = Color(0xFF0EA5E9)           // Sky
    val Density = Color(0xFF14B8A6)        // Teal
    val Quantity = Color(0xFF00C7BE)       // Cyan
    val Rate = Color(0xFF00A86B)           // Mint
    val VisitDate = Color(0xFFAF52DE)      // Purple
    val SiteLocation = Color(0xFF0EA5E9)   // Sky
    val Paid = Color(0xFFFF9F0A)           // Amber
    val PaymentMode = Color(0xFFFF6B00)    // Orange
    val BookingDate = Color(0xFFAF52DE)    // Purple
    val DeliveryDate = Color(0xFFFF2D55)   // Pink/Rose
    val SoilObs = Color(0xFFAC8E68)        // Brown/Olive
    val PlantObs = Color(0xFF34C759)       // Green
    val Notes = Color(0xFF5AC8FA)          // Sky Blue
    val Proof = Color(0xFF8E8E93)          // Slate
    val MessagePreview = Color(0xFF0A84FF) // Blue
}

/**
 * Compact uppercase iOS Settings section heading rendered above individual field accordions.
 */
@Composable
fun NewEntrySectionHeading(
    title: String,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val headingColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.56f) else Color(0xFF64748B)
    Text(
        text = title.uppercase(),
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.85.sp,
        color = headingColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 4.dp)
    )
}

/**
 * Unified iOS Settings-style Liquid Glass section box housing one or more
 * [GroupedFieldAccordionRow] items separated by [GroupedSectionRowDivider].
 *
 * Strictly obeys all 3 visual modes (Liquid Glass over sibling backdrop, Material 3 Soft Blur,
 * Pure Flat + AMOLED Pure Black) with zero cyclic layerBackdrop and smooth 120Hz height spring.
 */
@Composable
fun NewEntryGlassSectionBox(
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val isDarkOrAmoled = isDark || isAmoled
    val cardShape = remember { RoundedCornerShape(22.dp) }
    val isLiquidGlass = isNewEntryLiquidGlassActive(backdrop = backdrop)
    val isMaterialBlur = MaterialLookPreference.enabled
    val useLightDarkEdge = isLightDarkGlassEdgeActive(isDark = isDark, isAmoled = isAmoled)
    val containerColor = accordionCardBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = when {
        useLightDarkEdge -> Color.Black.copy(alpha = 0.16f)
        isLiquidGlass || isMaterialBlur -> {
            if (isDarkOrAmoled) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.65f)
        }
        isDarkOrAmoled -> Color.White.copy(alpha = 0.08f)
        else -> Color.Black.copy(alpha = 0.06f)
    }
    val borderWidth = if (useLightDarkEdge) 0.85.dp else 0.75.dp

    val groupState = remember { VerticalMeniscusGroupState() }
    val cutoutEnabled = DisplayPreferences.fieldLiquidCutoutEnabled
    val cutoutActive = cutoutEnabled && groupState.hasAnyExpanded
    val liquidConfig = com.example.ui.theme.LocalLiquidGlassConfig.current
    val meniscusRenderer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { VerticalMeniscusRenderer() }
    } else {
        null
    }

    val cutoutFillColor = when {
        isLiquidGlass -> {
            val baseTint = if (liquidConfig.surfaceTintColor != Color.Unspecified && liquidConfig.surfaceTintColor.alpha > 0f) {
                liquidConfig.surfaceTintColor.copy(alpha = 1f)
            } else if (isAmoled) {
                Color(0xFF101216)
            } else if (isDark) {
                Color(0xFF161820)
            } else {
                Color.White
            }
            baseTint.copy(alpha = liquidConfig.surfaceOpacity.coerceIn(0.22f, 0.85f))
        }
        isMaterialBlur -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> containerColor
    }
    val cutoutBorderColor = when {
        useLightDarkEdge -> Color.Black.copy(alpha = 0.16f)
        isLiquidGlass -> {
            val hl = if (liquidConfig.highlightColor != Color.Unspecified && liquidConfig.highlightColor.alpha > 0f) {
                liquidConfig.highlightColor.copy(alpha = 1f)
            } else {
                Color.White
            }
            hl.copy(alpha = (liquidConfig.highlightOpacity * 0.72f).coerceIn(0.14f, 0.72f))
        }
        else -> borderColor
    }

    val surfaceModifier = when {
        isLiquidGlass -> Modifier.recordsLiquidGlass(
            backdrop = backdrop,
            shape = cardShape,
            area = LiquidGlassArea.NEW_ENTRY_FORMS
        )
        isMaterialBlur -> Modifier.material3SoftBlurCard(
            backdrop = backdrop,
            shape = cardShape
        )
        else -> Modifier
            .clip(cardShape)
            .background(containerColor, cardShape)
    }

    val density = LocalDensity.current
    var boxHeightPx by remember { mutableIntStateOf(0) }
    val useGlassCutoutBoxes = cutoutActive && isLiquidGlass && backdrop != null

    CompositionLocalProvider(LocalVerticalMeniscusGroupState provides groupState) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .onSizeChanged { size -> boxHeightPx = size.height }
        ) {
            if (useGlassCutoutBoxes && boxHeightPx > 0) {
                val segLayout = groupState.computeSegments(boxHeightPx.toFloat())
                val activeAccent = if (segLayout.accentColor != Color.Transparent) {
                    segLayout.accentColor
                } else {
                    Color(0xFF0A84FF)
                }
                val activeAccentBorder = activeAccent.copy(alpha = if (isDarkOrAmoled) 0.45f else 0.35f)
                segLayout.segments.forEach { segment ->
                    val segTopDp = with(density) { segment.top.toDp() }.coerceAtLeast(0.dp)
                    val segHeightDp = with(density) { (segment.bottom - segment.top).toDp() }.coerceAtLeast(0.dp)
                    if (segHeightDp > 0.dp) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = segTopDp)
                                .height(segHeightDp)
                                .recordsLiquidGlass(
                                    backdrop = backdrop,
                                    shape = cardShape,
                                    area = LiquidGlassArea.NEW_ENTRY_FORMS
                                )
                                .then(
                                    when {
                                        segment.isAccent -> Modifier.border(
                                            width = 1.dp,
                                            color = activeAccentBorder,
                                            shape = cardShape
                                        )
                                        useLightDarkEdge -> Modifier.border(
                                            width = 0.85.dp,
                                            brush = lightDarkGlassEdgeBrush(),
                                            shape = cardShape
                                        )
                                        else -> Modifier.border(
                                            width = borderWidth,
                                            color = cutoutBorderColor,
                                            shape = cardShape
                                        )
                                    }
                                )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        groupState.rootCoordinates = coords
                    }
                    .then(
                        if (cutoutActive) {
                            Modifier.drawBehind {
                                val layout = groupState.computeSegments(size.height)
                                val accent = if (layout.accentColor != Color.Transparent) {
                                    layout.accentColor
                                } else {
                                    Color(0xFF0A84FF)
                                }
                                val accentTintFill = if (useGlassCutoutBoxes) {
                                    containerColor
                                } else if (isDarkOrAmoled) {
                                    Color(
                                        red = (cutoutFillColor.red * 0.86f + accent.red * 0.14f).coerceIn(0f, 1f),
                                        green = (cutoutFillColor.green * 0.86f + accent.green * 0.14f).coerceIn(0f, 1f),
                                        blue = (cutoutFillColor.blue * 0.86f + accent.blue * 0.14f).coerceIn(0f, 1f),
                                        alpha = (cutoutFillColor.alpha + 0.04f).coerceIn(0f, 1f)
                                    )
                                } else {
                                    Color(
                                        red = (cutoutFillColor.red * 0.92f + accent.red * 0.08f).coerceIn(0f, 1f),
                                        green = (cutoutFillColor.green * 0.92f + accent.green * 0.08f).coerceIn(0f, 1f),
                                        blue = (cutoutFillColor.blue * 0.92f + accent.blue * 0.08f).coerceIn(0f, 1f),
                                        alpha = cutoutFillColor.alpha
                                    )
                                }
                                val accentBorder = accent.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.34f)
                                val radiusPx = 22.dp.toPx()
                                val strokePx = borderWidth.toPx().coerceAtLeast(1f)
                                val maxGapPx = 10.dp.toPx()

                                if (useGlassCutoutBoxes) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && meniscusRenderer != null) {
                                        meniscusRenderer.draw(
                                            scope = this,
                                            layout = layout,
                                            cornerRadiusPx = radiusPx,
                                            borderWidthPx = strokePx,
                                            maxGapPx = maxGapPx,
                                            fillColor = cutoutFillColor,
                                            accentFillColor = accentTintFill,
                                            borderColor = cutoutBorderColor,
                                            accentBorderColor = accentBorder,
                                            drawBridgesOnly = true
                                        )
                                    }
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && meniscusRenderer != null) {
                                    meniscusRenderer.draw(
                                        scope = this,
                                        layout = layout,
                                        cornerRadiusPx = radiusPx,
                                        borderWidthPx = strokePx,
                                        maxGapPx = maxGapPx,
                                        fillColor = cutoutFillColor,
                                        accentFillColor = accentTintFill,
                                        borderColor = cutoutBorderColor,
                                        accentBorderColor = accentBorder
                                    )
                                } else {
                                    drawVerticalCutoutFallback(
                                        layout = layout,
                                        cornerRadiusPx = radiusPx,
                                        borderWidthPx = strokePx,
                                        fillColor = cutoutFillColor,
                                        accentFillColor = accentTintFill,
                                        borderColor = cutoutBorderColor,
                                        accentBorderColor = accentBorder
                                    )
                                }
                            }
                        } else {
                            when {
                                useLightDarkEdge && isLiquidGlass -> surfaceModifier
                                useLightDarkEdge -> surfaceModifier.border(0.85.dp, lightDarkGlassEdgeBrush(), cardShape)
                                else -> surfaceModifier.border(borderWidth, borderColor, cardShape)
                            }
                        }
                    )
                    .animateContentSize(
                        animationSpec = if (reduceMotion) tween(0) else spring(
                            dampingRatio = 0.86f,
                            stiffness = 380f
                        )
                    ),
                content = content
            )
        }
    }
}

/**
 * 0.5.dp inset hairline divider aligned with [GroupedFieldAccordionRow] text column
 * (Apple iOS Settings row rhythm).
 */
@Composable
fun GroupedSectionRowDivider(
    isDark: Boolean,
    isAmoled: Boolean,
    startInset: Dp = 66.dp,
    endInset: Dp = 16.dp
) {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val isDarkOrAmoled = isDark || isAmoled
    val groupState = LocalVerticalMeniscusGroupState.current
    val hideForCutout = DisplayPreferences.fieldLiquidCutoutEnabled && groupState?.hasAnyExpanded == true
    val dividerAlpha by animateFloatAsState(
        targetValue = if (hideForCutout) 0f else 1f,
        animationSpec = if (reduceMotion) tween(0) else tween(120),
        label = "GroupedDividerCutoutAlpha"
    )
    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = dividerAlpha }
            .padding(start = startInset, end = endInset),
        thickness = 0.5.dp,
        color = if (isDarkOrAmoled) {
            Color.White.copy(alpha = 0.12f)
        } else {
            Color.Black.copy(alpha = 0.08f)
        }
    )
}

/**
 * Individual in-place 1-by-1 field accordion row designed to live inside
 * [NewEntryGlassSectionBox] (no separate outer card or outer shadow).
 *
 * - 36.dp vibrant multi-color iOS rounded-square badge with subtle micro-pop on expand.
 * - Larger 16.5.sp Field Heading vertically centered when empty (zero "Tap to enter").
 * - 13.sp live value subtitle shown only when [summary] is non-blank and collapsed.
 * - Rotating `>` -> `v` chevron + filled emerald check dot when collapsed & filled.
 */
@Composable
fun GroupedFieldAccordionRow(
    title: String,
    summary: String,
    icon: ImageVector,
    iconBgColor: Color,
    isExpanded: Boolean,
    isFilled: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val vis = LocalFontVisibilityLevel.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val groupState = LocalVerticalMeniscusGroupState.current
    val slotKey = remember(title, testTag) { testTag ?: title }
    val cutoutEnabled = DisplayPreferences.fieldLiquidCutoutEnabled && groupState != null
    val cutoutActive = cutoutEnabled && (groupState?.hasAnyExpanded == true)
    val isFirstInGroup = groupState?.isFirstSlot(slotKey) ?: true
    val isLastInGroup = groupState?.isLastSlot(slotKey) ?: true

    LaunchedEffect(groupState, slotKey, isExpanded, iconBgColor) {
        val state = groupState ?: return@LaunchedEffect
        val existing = state.slots[slotKey]
        if (existing != null) {
            state.updateSlot(
                key = slotKey,
                topPx = existing.topPx,
                bottomPx = existing.bottomPx,
                isExpanded = isExpanded,
                accentColor = iconBgColor
            )
        }
    }

    DisposableEffect(groupState, slotKey) {
        onDispose {
            groupState?.removeSlot(slotKey)
        }
    }

    val topGapDp by animateDpAsState(
        targetValue = if (isExpanded && cutoutEnabled && !isFirstInGroup) 10.dp else 0.dp,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = 0.78f,
            stiffness = 380f
        ),
        label = "GroupedRowTopCutoutGap"
    )
    val bottomGapDp by animateDpAsState(
        targetValue = if (isExpanded && cutoutEnabled && !isLastInGroup) 10.dp else 0.dp,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = 0.78f,
            stiffness = 380f
        ),
        label = "GroupedRowBottomCutoutGap"
    )
    val safeTopGap = topGapDp.coerceAtLeast(0.dp)
    val safeBottomGap = bottomGapDp.coerceAtLeast(0.dp)

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.99f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 540f),
        label = "GroupedRowPressScale"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isExpanded && !reduceMotion) 1.07f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "GroupedRowBadgeScale"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 400f),
        label = "GroupedRowChevronRotation"
    )
    val glowRingAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 0.36f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(200),
        label = "GroupedRowBadgeGlow"
    )
    val innerAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 180, delayMillis = if (isExpanded) 30 else 0),
        label = "GroupedRowInnerAlpha"
    )
    val expandedTintBg by animateColorAsState(
        targetValue = if (isExpanded && !cutoutActive) {
            iconBgColor.copy(alpha = if (isDarkOrAmoled) 0.08f else 0.05f)
        } else {
            Color.Transparent
        },
        animationSpec = if (reduceMotion) tween(0) else tween(200),
        label = "GroupedRowTintBg"
    )

    val checkColor = if (isDarkOrAmoled) InsetEmeraldDark else Color(0xFF059669)
    val hasLiveSummary = summary.isNotBlank()
    val subtitleColor = when (vis) {
        FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
        FontVisibilityLevel.CRISP -> insetSecondaryTextColor(isDarkOrAmoled).copy(alpha = 0.94f)
        FontVisibilityLevel.NORMAL -> insetSecondaryTextColor(isDarkOrAmoled)
    }
    val iconShape = remember { RoundedCornerShape(10.dp) }
    val capsuleShape = remember { RoundedCornerShape(22.dp) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        if (safeTopGap > 0.dp) {
            Spacer(modifier = Modifier.height(safeTopGap))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { rowCoords ->
                    val state = groupState ?: return@onGloballyPositioned
                    val rootCoords = state.rootCoordinates ?: return@onGloballyPositioned
                    if (rootCoords.isAttached && rowCoords.isAttached) {
                        val topLeft = rootCoords.localPositionOf(rowCoords, Offset.Zero)
                        state.updateSlot(
                            key = slotKey,
                            topPx = topLeft.y,
                            bottomPx = topLeft.y + rowCoords.size.height.toFloat(),
                            isExpanded = isExpanded,
                            accentColor = iconBgColor
                        )
                    }
                }
                .borderBeam(
                    active = isExpanded,
                    cornerRadius = if (cutoutActive) 22.dp else 18.dp,
                    colors = rememberAccentBeamColors(iconBgColor),
                    strokeWidth = 1.75.dp,
                    intensity = if (isDarkOrAmoled) 0.90f else 0.72f
                )
                .then(if (cutoutActive) Modifier.clip(capsuleShape) else Modifier)
                .background(expandedTintBg)
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current
                ) {
                    if (isExpanded) {
                        haptics.play(Haptic.ToggleOff, HapticArea.CARDS_AND_GESTURES)
                    } else {
                        haptics.play(Haptic.ToggleOn, HapticArea.CARDS_AND_GESTURES)
                    }
                    onToggle()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 36.dp Multi-color iOS rounded-square icon badge with subtle micro-pop on expand
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .drawBehind {
                        if (glowRingAlpha > 0.01f) {
                            val pad = 3.dp.toPx()
                            val r = 13.dp.toPx()
                            drawRoundRect(
                                color = iconBgColor.copy(alpha = glowRingAlpha * 0.42f),
                                topLeft = Offset(-pad, -pad),
                                size = Size(size.width + pad * 2f, size.height + pad * 2f),
                                cornerRadius = CornerRadius(r, r)
                            )
                        }
                    }
                    .clip(iconShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 16.5.sp,
                    fontWeight = boostTextWeight(FontWeight.SemiBold, vis),
                    color = when (vis) {
                        FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color.White else Color.Black
                        else -> insetPrimaryTextColor(isDarkOrAmoled)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = legibilityTextShadow(vis, isDarkOrAmoled))
                )
                AnimatedVisibility(
                    visible = !isExpanded && hasLiveSummary,
                    enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(180)) + expandVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f)
                    ),
                    exit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(110)) + shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 450f)
                    )
                ) {
                    Text(
                        text = summary,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = boostTextWeight(FontWeight.Normal, vis),
                        color = subtitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isFilled && !isExpanded) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Filled",
                        tint = checkColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = if (isExpanded) "Collapse $title" else "Expand $title",
                    tint = if (isExpanded) {
                        iconBgColor
                    } else {
                        insetSecondaryTextColor(isDarkOrAmoled).copy(
                            alpha = boostMutedAlpha(0.72f, vis)
                        )
                    },
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            rotationZ = chevronRotation
                        }
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = if (reduceMotion) {
                fadeIn(tween(0))
            } else {
                expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
                ) + fadeIn(tween(180, delayMillis = 30))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(0))
            } else {
                shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 440f)
                ) + fadeOut(tween(120))
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = if (reduceMotion) 1f else innerAlpha
                    }
                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp, top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
        }
        if (safeBottomGap > 0.dp) {
            Spacer(modifier = Modifier.height(safeBottomGap))
        }
    }
}

/**
 * Solid Settings canvas for New Entry (zero custom wallpaper, zero gradient, locked 120Hz).
 */
@Composable
fun newEntrySettingsPageBg(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF000000)
    isDark -> Color(0xFF0B0E13)
    else -> Color(0xFFF4F5F8)
}

/**
 * Solid card surface color for New Entry accordion cards and summary bar.
 */
fun accordionCardBackgroundColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF121418)
    isDark -> Color(0xFF151820)
    else -> Color(0xFFFFFFFF)
}

/**
 * Helper: true when New Entry cards should render real optical Liquid Glass.
 */
@Composable
private fun isNewEntryLiquidGlassActive(backdrop: Backdrop?): Boolean =
    LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NEW_ENTRY_FORMS) &&
        backdrop != null &&
        isGlassSupported()

/**
 * Helper: true when New Entry inputs should use translucent frosted wells.
 */
@Composable
fun isNewEntryTranslucentSurfaceActive(): Boolean =
    MaterialLookPreference.enabled ||
        (LiquidGlassPreference.enabled &&
            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NEW_ENTRY_FORMS) &&
            isGlassSupported())

/**
 * Solid, high-contrast inner input box surface color for AccordionInputField and inner
 * accordion input wells. Stays crisp and opaque across all 3 visual modes (Liquid Glass,
 * Material 3 Soft Blur, Pure Flat + AMOLED) so typing boxes never wash out over wallpaper.
 */
@Composable
fun accordionInputBackgroundColor(
    isDark: Boolean,
    isAmoled: Boolean,
    useTranslucentWell: Boolean = isNewEntryTranslucentSurfaceActive()
): Color = when {
    isAmoled -> Color(0xE80C0D11)
    isDark -> Color(0xE8161922)
    else -> Color(0xF5FFFFFF)
}

/**
 * Deep, clearly visible resting border color (1.5.dp) for inner input containers inside accordion cards.
 */
@Composable
fun accordionInnerBorderColor(
    isDark: Boolean,
    isAmoled: Boolean,
    useTranslucentWell: Boolean = isNewEntryTranslucentSurfaceActive()
): Color = when {
    isAmoled -> Color.White.copy(alpha = 0.42f)
    isDark -> Color.White.copy(alpha = 0.44f)
    else -> Color(0xFF475569).copy(alpha = 0.62f)
}

/**
 * Horizontal kinetic beam sweep progress (0f -> 1f in 220ms) triggered on every keystroke while focused.
 */
@Composable
private fun rememberTypingRippleProgress(isFocused: Boolean, triggerKey: Any, reduceMotion: Boolean): Float {
    val progress = remember { Animatable(0f) }
    var hasSeenInitial by remember { mutableStateOf(false) }
    LaunchedEffect(triggerKey) {
        if (!hasSeenInitial) {
            hasSeenInitial = true
            return@LaunchedEffect
        }
        if (isFocused && !reduceMotion) {
            progress.snapTo(0.02f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 220, easing = LinearEasing))
            progress.snapTo(0f)
        }
    }
    return progress.value
}

/**
 * Gentle micro-settle scale (0.985f -> 1f) applied ONLY to the typed value container — never headings.
 */
@Composable
private fun rememberTypingInputSettle(isFocused: Boolean, triggerKey: Any, reduceMotion: Boolean): Float {
    val scale = remember { Animatable(1f) }
    var hasSeenInitial by remember { mutableStateOf(false) }
    LaunchedEffect(triggerKey) {
        if (!hasSeenInitial) {
            hasSeenInitial = true
            return@LaunchedEffect
        }
        if (isFocused && !reduceMotion) {
            scale.snapTo(0.985f)
            scale.animateTo(1f, animationSpec = tween(durationMillis = 120))
        }
    }
    return scale.value
}

/**
 * Smooth breathing alpha for the active input cursor brush.
 */
@Composable
private fun rememberCursorBreathAlpha(isFocused: Boolean, reduceMotion: Boolean): Float {
    if (!isFocused || reduceMotion) return 1f
    val transition = rememberInfiniteTransition(label = "CursorBreath")
    val alpha by transition.animateFloat(
        initialValue = 0.68f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CursorBreathAlpha"
    )
    return alpha
}

/**
 * Draws a sleek 2.dp glowing bottom accent beam sweeping horizontally on every keystroke,
 * plus a soft active resting edge glow while focused.
 */
private fun Modifier.typingKineticBeam(
    progress: Float,
    accentColor: Color,
    isFocused: Boolean,
    isError: Boolean = false
): Modifier = drawBehind {
    val barColor = if (isError) Color(0xFFEF4444) else accentColor
    val barH = 2.dp.toPx()
    val y = size.height - barH
    if (isFocused || isError) {
        drawRect(
            color = barColor.copy(alpha = if (isError) 0.55f else 0.24f),
            topLeft = Offset(0f, y),
            size = Size(size.width, barH)
        )
    }
    if (progress > 0.005f && progress < 0.999f) {
        val beamWidth = (size.width * 0.42f).coerceAtLeast(36.dp.toPx())
        val travelStart = -beamWidth
        val travelEnd = size.width
        val left = travelStart + (travelEnd - travelStart) * progress
        val fade = kotlin.math.sin(progress * Math.PI).toFloat().coerceIn(0f, 1f)
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    barColor.copy(alpha = 0.92f * fade),
                    Color.White.copy(alpha = 0.72f * fade),
                    barColor.copy(alpha = 0.92f * fade),
                    Color.Transparent
                ),
                startX = left,
                endX = left + beamWidth
            ),
            topLeft = Offset(left, y),
            size = Size(beamWidth, barH)
        )
    }
}

/**
 * Convenience wrapper for individual per-field accordion boxes (one box per field).
 * Shares the exact 3-mode Liquid Glass / Material 3 Soft Blur / Pure Flat + AMOLED pipeline.
 */
@Composable
fun FieldAccordionCard(
    title: String,
    summary: String,
    icon: ImageVector,
    iconBgColor: Color,
    isExpanded: Boolean,
    isFilled: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    backdrop: Backdrop? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    NewEntryAccordionCard(
        title = title,
        summary = summary,
        placeholder = placeholder,
        icon = icon,
        iconBgColor = iconBgColor,
        isExpanded = isExpanded,
        isFilled = isFilled,
        isDark = isDark,
        isAmoled = isAmoled,
        onToggle = onToggle,
        modifier = modifier,
        backdrop = backdrop,
        testTag = testTag,
        cornerRadiusDp = 18.dp,
        minHeaderHeight = 58.dp,
        badgeSizeDp = 32.dp,
        content = content
    )
}

/**
 * In-place Apple iOS Settings-style accordion card with multi-color icon badge,
 * GPU draw-phase press scale, badge micro-pop + glow ring, chevron rotation,
 * collapsed subtitle cross-fade, downward unfold / upward fold choreography, and haptics.
 */
@Composable
fun NewEntryAccordionCard(
    title: String,
    summary: String,
    placeholder: String,
    icon: ImageVector,
    iconBgColor: Color,
    isExpanded: Boolean,
    isFilled: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    testTag: String? = null,
    cornerRadiusDp: Dp = 20.dp,
    minHeaderHeight: Dp = 68.dp,
    badgeSizeDp: Dp = 36.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val cardShape = remember(cornerRadiusDp) { RoundedCornerShape(cornerRadiusDp) }
    val isLiquidGlass = isNewEntryLiquidGlassActive(backdrop = backdrop)
    val isMaterialBlur = MaterialLookPreference.enabled
    val useLightDarkEdge = isLightDarkGlassEdgeActive(isDark = isDark, isAmoled = isAmoled)
    val containerColor = accordionCardBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val borderTarget = when {
        isExpanded -> iconBgColor.copy(alpha = if (isLiquidGlass) 0.42f else 0.34f)
        useLightDarkEdge -> Color.Black.copy(alpha = 0.16f)
        isLiquidGlass || isMaterialBlur -> {
            if (isDarkOrAmoled) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.65f)
        }
        isDarkOrAmoled -> Color.White.copy(alpha = 0.08f)
        else -> Color.Black.copy(alpha = 0.06f)
    }
    val borderColor by animateColorAsState(
        targetValue = borderTarget,
        animationSpec = if (reduceMotion) tween(0) else tween(220),
        label = "AccordionBorderColor"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.985f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.75f, stiffness = 520f),
        label = "AccordionPressScale"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isExpanded && !reduceMotion) 1.08f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "AccordionBadgeScale"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 400f),
        label = "AccordionChevronRotation"
    )
    val innerAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 200, delayMillis = if (isExpanded) 45 else 0),
        label = "AccordionInnerAlpha"
    )
    val innerTranslationY by animateFloatAsState(
        targetValue = if (isExpanded) 0f else -10f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.85f, stiffness = 380f),
        label = "AccordionInnerOffset"
    )
    val glowRingAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 0.36f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(220),
        label = "AccordionBadgeGlow"
    )

    val vis = LocalFontVisibilityLevel.current
    val checkColor = if (isDarkOrAmoled) InsetEmeraldDark else Color(0xFF059669)
    val hasLiveSummary = summary.isNotBlank()
    val subtitleColor = when (vis) {
        FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
        FontVisibilityLevel.CRISP -> insetSecondaryTextColor(isDarkOrAmoled).copy(alpha = 0.94f)
        FontVisibilityLevel.NORMAL -> insetSecondaryTextColor(isDarkOrAmoled)
    }

    val surfaceModifier = when {
        isLiquidGlass -> Modifier.recordsLiquidGlass(
            backdrop = backdrop,
            shape = cardShape,
            area = LiquidGlassArea.NEW_ENTRY_FORMS
        )
        isMaterialBlur -> Modifier.material3SoftBlurCard(
            backdrop = backdrop,
            shape = cardShape
        )
        else -> Modifier
            .clip(cardShape)
            .background(containerColor, cardShape)
    }
    val borderWidth = if (isExpanded) 1.dp else if (useLightDarkEdge) 0.85.dp else if (isLiquidGlass || isMaterialBlur) 0.75.dp else 0.5.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(surfaceModifier)
            .then(
                when {
                    useLightDarkEdge && !isExpanded && isLiquidGlass -> Modifier
                    useLightDarkEdge && !isExpanded -> Modifier.border(0.85.dp, lightDarkGlassEdgeBrush(), cardShape)
                    else -> Modifier.border(borderWidth, borderColor, cardShape)
                }
            )
            .animateContentSize(
                animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.84f, stiffness = 360f)
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeaderHeight)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current
                ) {
                    if (isExpanded) {
                        haptics.play(Haptic.ToggleOff)
                    } else {
                        haptics.play(Haptic.ToggleOn)
                    }
                    onToggle()
                }
                .padding(horizontal = 14.dp, vertical = if (minHeaderHeight <= 60.dp) 11.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Multi-color iOS Settings icon badge with micro-pop & subtle glow ring when expanded
            val iconShape = remember(badgeSizeDp) { RoundedCornerShape(if (badgeSizeDp <= 33.dp) 9.dp else 10.dp) }
            Box(
                modifier = Modifier
                    .size(badgeSizeDp)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .drawBehind {
                        if (glowRingAlpha > 0.01f) {
                            val pad = 3.dp.toPx()
                            val r = (if (badgeSizeDp <= 33.dp) 12.dp else 13.dp).toPx()
                            drawRoundRect(
                                color = iconBgColor.copy(alpha = glowRingAlpha * 0.45f),
                                topLeft = Offset(-pad, -pad),
                                size = Size(size.width + pad * 2f, size.height + pad * 2f),
                                cornerRadius = CornerRadius(r, r)
                            )
                        }
                    }
                    .clip(iconShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (badgeSizeDp <= 33.dp) 18.dp else 20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = boostTextWeight(FontWeight.SemiBold, vis),
                    color = when (vis) {
                        FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color.White else Color.Black
                        else -> insetPrimaryTextColor(isDarkOrAmoled)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = legibilityTextShadow(vis, isDarkOrAmoled))
                )
                AnimatedVisibility(
                    visible = !isExpanded && hasLiveSummary,
                    enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(180)) + expandVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f)
                    ),
                    exit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(110)) + shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 450f)
                    )
                ) {
                    Text(
                        text = summary,
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = boostTextWeight(FontWeight.Normal, vis),
                        color = subtitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isFilled) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Filled",
                        tint = checkColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = if (isExpanded) "Collapse $title" else "Expand $title",
                    tint = if (isExpanded) {
                        iconBgColor
                    } else {
                        insetSecondaryTextColor(isDarkOrAmoled).copy(
                            alpha = boostMutedAlpha(0.72f, vis)
                        )
                    },
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            rotationZ = chevronRotation
                        }
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = if (reduceMotion) {
                fadeIn(tween(0))
            } else {
                expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
                ) + fadeIn(tween(220, delayMillis = 40)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f)
                ) { -it / 10 }
            },
            exit = if (reduceMotion) {
                fadeOut(tween(0))
            } else {
                shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 440f)
                ) + fadeOut(tween(130)) + slideOutVertically(
                    animationSpec = tween(140)
                ) { -it / 14 }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = if (reduceMotion) 1f else innerAlpha
                        translationY = if (reduceMotion) 0f else innerTranslationY
                    }
            ) {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    thickness = 0.5.dp,
                    color = insetDividerColor(isDark = isDark, isAmoled = isAmoled)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }
        }
    }
}

/**
 * Recessed 14.dp BasicTextField input with animated focus glow border, subtle outer glow,
 * active dot indicator, and 140ms typing scale micro-pulse on the top micro-label.
 */
@Composable
fun AccordionInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    sectionAccentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    isError: Boolean = false,
    supportingError: String? = null,
    inputTestTag: String? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val isDarkOrAmoled = isDark || isAmoled
    var isFocused by remember { mutableStateOf(false) }
    val rippleProgress = rememberTypingRippleProgress(isFocused = isFocused, triggerKey = value, reduceMotion = reduceMotion)
    val inputSettle = rememberTypingInputSettle(isFocused = isFocused, triggerKey = value, reduceMotion = reduceMotion)
    val cursorAlpha = rememberCursorBreathAlpha(isFocused = isFocused, reduceMotion = reduceMotion)
    val boxShape = remember { RoundedCornerShape(14.dp) }
    val solidInputBg = accordionInputBackgroundColor(
        isDark = isDark,
        isAmoled = isAmoled
    )
    val vis = LocalFontVisibilityLevel.current
    val inputTextColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val inputTextStyle = TextStyle(
        fontSize = 15.5.sp,
        fontWeight = boostTextWeight(FontWeight.Medium, vis),
        color = inputTextColor
    )
    val glyphState = rememberTypingGlyphEffectState(
        text = value,
        textStyle = inputTextStyle,
        textColor = inputTextColor,
        accentColor = sectionAccentColor
    )
    val placeholderTextColor = if (isDarkOrAmoled) {
        Color(0xFF94A3B8).copy(alpha = boostMutedAlpha(0.85f, vis))
    } else {
        Color(0xFF64748B).copy(alpha = boostMutedAlpha(0.85f, vis))
    }
    val unfocusedBorder = accordionInnerBorderColor(
        isDark = isDark,
        isAmoled = isAmoled
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> if (isDarkOrAmoled) InsetDueDark else InsetDueLight
            isFocused -> sectionAccentColor
            else -> unfocusedBorder
        },
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "AccordionInputBorder"
    )
    val outerGlowAlpha by animateFloatAsState(
        targetValue = if (isFocused && !isError) 0.10f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "AccordionInputGlow"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> if (isDarkOrAmoled) InsetDueDark else InsetDueLight
            isFocused -> sectionAccentColor
            isDarkOrAmoled -> Color(0xFFCBD5E1)
            else -> Color(0xFF475569)
        },
        animationSpec = if (reduceMotion) tween(0) else tween(160),
        label = "AccordionInputLabel"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .drawBehind {
                    if (outerGlowAlpha > 0.005f) {
                        val spread = 2.5.dp.toPx()
                        val r = 16.dp.toPx()
                        drawRoundRect(
                            color = sectionAccentColor.copy(alpha = outerGlowAlpha),
                            topLeft = Offset(-spread, -spread),
                            size = Size(size.width + spread * 2f, size.height + spread * 2f),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                }
                .clip(boxShape)
                .background(solidInputBg, boxShape)
                .border(if (isFocused || isError) 1.75.dp else 1.dp, borderColor, boxShape)
                .typingKineticBeam(
                    progress = rippleProgress,
                    accentColor = sectionAccentColor,
                    isFocused = isFocused,
                    isError = isError
                )
                .padding(
                    start = 14.dp,
                    end = if (trailingContent != null) 4.dp else 14.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (isFocused) sectionAccentColor else insetSecondaryTextColor(isDarkOrAmoled),
                    modifier = Modifier
                        .padding(top = if (singleLine) 0.dp else 2.dp)
                        .size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = boostTextWeight(FontWeight.SemiBold, vis),
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = inputSettle
                            scaleY = inputSettle
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        keyboardOptions = keyboardOptions,
                        textStyle = inputTextStyle,
                        onTextLayout = { glyphState.onTextLayout(it) },
                        cursorBrush = SolidColor(sectionAccentColor.copy(alpha = cursorAlpha)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassTextMagnifier()
                            .typingGlyphOverlay(glyphState)
                            .onFocusChanged { isFocused = it.isFocused }
                            .bringIntoViewOnFocus()
                            .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.TopStart) {
                                if (value.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        fontSize = 15.sp,
                                        color = placeholderTextColor,
                                        maxLines = if (singleLine) 1 else 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
            }
            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }
        if (!supportingError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = supportingError,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkOrAmoled) InsetDueDark else InsetDueLight,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

/**
 * Settings-style inset grouped card matching SettingsScreen.kt surface, shape, and 0.5.dp border.
 */
@Composable
fun NewEntrySettingsGroupCard(
    title: String,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val cardShape = if (isMaterialLook) RoundedCornerShape(22.dp) else appCardShape()
    val containerColor = if (isMaterialLook) {
        if (isDark || isAmoled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    }
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isAmoled) 0.34f else 0.28f
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, bottom = 7.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(containerColor, cardShape)
                .then(
                    if (!isMaterialLook) Modifier.border(0.5.dp, borderColor, cardShape) else Modifier
                ),
            content = content
        )
    }
}

/**
 * 0.5.dp inset hairline divider aligned with NewEntrySettingsRow text column.
 */
@Composable
fun NewEntrySettingsDivider(
    isAmoled: Boolean,
    startInset: Dp = 64.dp
) {
    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startInset),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = if (isAmoled) 0.34f else 0.28f
        )
    )
}

/**
 * Settings-style tap-to-edit row with 34.dp soft-tinted icon container, title,
 * live preview subtitle (up to 2 lines), green check indicator when filled, and ">" chevron.
 */
@Composable
fun NewEntrySettingsRow(
    title: String,
    summary: String,
    placeholder: String,
    icon: ImageVector,
    iconTint: Color,
    isFilled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    testTag: String? = null
) {
    val vis = LocalFontVisibilityLevel.current
    val haptics = rememberHaptics()
    val checkColor = if (isDark || isAmoled) InsetEmeraldDark else Color(0xFF059669)
    val iconBg = iconTint.copy(alpha = if (isDark || isAmoled) 0.18f else 0.14f)
    val hasLiveSummary = summary.isNotBlank()
    val subtitleColor = when (vis) {
        FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable {
                haptics.play(Haptic.Tick)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = boostTextWeight(FontWeight.SemiBold, vis),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (hasLiveSummary) {
                Text(
                    text = summary,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = boostTextWeight(FontWeight.Normal, vis),
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isFilled) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Filled",
                    tint = checkColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Edit $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Settings-style live summary card showing Total | Paid | Due in bold tabular numerals.
 */
@Composable
fun NewEntrySettingsSummaryCard(
    totalAmount: Double,
    paidAmount: Double,
    dueAmount: Double,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null
) {
    val isDarkOrAmoled = isDark || isAmoled
    val isMaterialBlur = MaterialLookPreference.enabled
    val cardShape = remember(isMaterialBlur) { RoundedCornerShape(if (isMaterialBlur) 22.dp else 18.dp) }
    val isLiquidGlass = isNewEntryLiquidGlassActive(backdrop = backdrop)
    val useLightDarkEdge = isLightDarkGlassEdgeActive(isDark = isDark, isAmoled = isAmoled)
    val containerColor = if (isMaterialBlur) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        accordionCardBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    }
    val borderColor = when {
        useLightDarkEdge -> Color.Black.copy(alpha = 0.16f)
        isLiquidGlass -> {
            if (isDarkOrAmoled) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.65f)
        }
        isDarkOrAmoled -> Color.White.copy(alpha = 0.08f)
        else -> Color.Black.copy(alpha = 0.06f)
    }
    val dividerColor = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    val totalColor = if (isMaterialBlur) {
        MaterialTheme.colorScheme.onSurface
    } else if (isDarkOrAmoled) {
        Color.White
    } else {
        Color(0xFF0F172A)
    }
    val paidAccent = if (isMaterialBlur) {
        com.example.ui.theme.LocalExpressiveExtendedColors.current.positive
    } else if (isDarkOrAmoled) {
        Color(0xFF34D399)
    } else {
        Color(0xFF15803D)
    }
    val paidColor = if (paidAmount > 0.0) paidAccent else paidAccent.copy(alpha = 0.72f)
    val dueColor = if (dueAmount > 0.0) {
        if (isMaterialBlur) {
            MaterialTheme.colorScheme.error
        } else if (isDarkOrAmoled) {
            Color(0xFFF87171)
        } else {
            Color(0xFFDC2626)
        }
    } else {
        insetSecondaryTextColor(isDarkOrAmoled)
    }
    val surfaceModifier = when {
        isLiquidGlass -> Modifier.recordsLiquidGlass(
            backdrop = backdrop,
            shape = cardShape,
            area = LiquidGlassArea.NEW_ENTRY_FORMS
        )
        isMaterialBlur && backdrop != null -> Modifier.material3SoftBlurCard(
            backdrop = backdrop,
            shape = cardShape
        )
        else -> Modifier
            .clip(cardShape)
            .background(containerColor, cardShape)
    }
    val borderWidth = if (isLiquidGlass) 0.75.dp else 0.5.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(surfaceModifier)
            .then(
                when {
                    isMaterialBlur -> Modifier
                    useLightDarkEdge && isLiquidGlass -> Modifier
                    useLightDarkEdge -> Modifier.border(0.85.dp, lightDarkGlassEdgeBrush(), cardShape)
                    else -> Modifier.border(borderWidth, borderColor, cardShape)
                }
            )
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("new_entry_summary_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryColumn(
            label = "TOTAL",
            amount = totalAmount,
            valueColor = totalColor,
            isDark = isDarkOrAmoled,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(26.dp)
                .background(dividerColor)
        )
        SummaryColumn(
            label = "PAID",
            amount = paidAmount,
            valueColor = paidColor,
            isDark = isDarkOrAmoled,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(26.dp)
                .background(dividerColor)
        )
        SummaryColumn(
            label = "DUE",
            amount = dueAmount,
            valueColor = dueColor,
            isDark = isDarkOrAmoled,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Flush ModalBottomSheet editor container opened when tapping any NewEntrySettingsRow.
 * Includes a crisp header with Title, optional Next button, and accent Done pill button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEntryEditorSheet(
    title: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    nextLabel: String? = null,
    onNext: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetBg = if (isAmoled) Color(0xFF101012) else MaterialTheme.colorScheme.surface
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isAmoled) 0.34f else 0.28f
    )
    val haptics = rememberHaptics()
    val useGlassSheet = isGlassSupported() &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.MENUS_AND_DIALOGS)

    LiquidGlassBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = true,
        applyNavigationBarsPadding = false,
        fallbackContainerColor = sheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .iosSheetUpwardRubberBand()
                .then(if (useGlassSheet) Modifier else Modifier.background(sheetBg))
                .imePadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 14.dp, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onNext != null && !nextLabel.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.11f))
                                .clickable {
                                    haptics.play(Haptic.Tick)
                                    onNext()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("sheet_next_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = nextLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(accentColor)
                            .clickable {
                                haptics.play(Haptic.Select)
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("sheet_done_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Done",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 0.5.dp,
                color = dividerColor
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

/**
 * Apple iOS-style Inset Grouped card section with an uppercase tracked header outside above.
 */
@Composable
fun InsetFormGroup(
    title: String,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingBadge: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(20.dp)
    val bgColor = insetGroupBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = insetGroupBorderColor(isDark = isDark, isAmoled = isAmoled)
    val headerColor = insetSecondaryTextColor(isDark)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 10.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = headerColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = title.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = headerColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingBadge != null) {
                trailingBadge()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(bgColor, cardShape)
                .border(0.5.dp, borderColor, cardShape),
            content = content
        )
    }
}

/**
 * 0.5.dp hairline inset row divider matching Apple iOS inset grouped lists.
 */
@Composable
fun InsetRowDivider(
    isDark: Boolean,
    isAmoled: Boolean,
    startInset: Dp = 52.dp
) {
    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startInset),
        thickness = 0.5.dp,
        color = insetDividerColor(isDark = isDark, isAmoled = isAmoled)
    )
}

@Composable
private fun InsetIconBadge(
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun Modifier.insetFocusBar(
    isFocused: Boolean,
    accentColor: Color,
    errorState: Boolean = false
): Modifier = drawBehind {
    if (isFocused || errorState) {
        val barColor = if (errorState) Color(0xFFEF4444) else accentColor
        val barW = 2.5.dp.toPx()
        val insetY = 8.dp.toPx()
        val barH = (size.height - insetY * 2f).coerceAtLeast(0f)
        drawRoundRect(
            color = barColor,
            topLeft = Offset(0f, insetY),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW, barW)
        )
    }
}

/**
 * Slim single-line edit banner displayed only when editing an existing booking.
 */
@Composable
fun InsetEditModeBanner(
    serialNumber: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(14.dp)
    val bg = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f)
    val border = accentColor.copy(alpha = if (isDark || isAmoled) 0.35f else 0.25f)
    val haptics = rememberHaptics()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .background(bg, pillShape)
            .border(0.75.dp, border, pillShape)
            .clickable {
                haptics.play(Haptic.Tick)
                onCancelEdit()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("editing_mode_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Editing #${serialNumber.ifBlank { "Booking" }}  •  Tap to cancel",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = insetPrimaryTextColor(isDark),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Cancel editing",
            tint = insetSecondaryTextColor(isDark),
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * Compact inline Serial Number row for Group 1 (FARMER DETAILS).
 * Keeps full edit, lock/save, and regenerate behavior with zero bulky card chrome.
 */
@Composable
fun InsetSerialRow(
    serialNumber: String,
    onSerialNumberChange: (String) -> Unit,
    isSerialLocked: Boolean,
    onSaveSerial: () -> Unit,
    onNewSerial: () -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    placeholderText: String = "e.g. LP-1001",
    inputTestTag: String = "serial_number_input"
) {
    val haptics = rememberHaptics()
    var isFocused by remember { mutableStateOf(false) }

    val isDarkOrAmoled = isDark || isAmoled
    val focusShape = remember { RoundedCornerShape(14.dp) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(
                if (isFocused) Modifier.border(1.75.dp, accentColor, focusShape) else Modifier
            )
            .insetFocusBar(isFocused = isFocused, accentColor = accentColor)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InsetIconBadge(
            icon = Icons.Rounded.Tag,
            accentColor = accentColor,
            isDark = isDark,
            isAmoled = isAmoled
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Serial Number",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isFocused) accentColor else insetSecondaryTextColor(isDark),
                maxLines = 1
            )
            val serialTextColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
            val serialTextStyle = TextStyle(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = serialTextColor,
                fontFeatureSettings = "tnum"
            )
            val glyphState = rememberTypingGlyphEffectState(
                text = serialNumber,
                textStyle = serialTextStyle,
                textColor = serialTextColor,
                accentColor = accentColor
            )
            BasicTextField(
                value = serialNumber,
                onValueChange = { if (!isSerialLocked) onSerialNumberChange(it) },
                enabled = !isSerialLocked,
                singleLine = true,
                textStyle = serialTextStyle,
                onTextLayout = { glyphState.onTextLayout(it) },
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .glassTextMagnifier(enabled = !isSerialLocked)
                    .typingGlyphOverlay(glyphState)
                    .onFocusChanged { isFocused = it.isFocused }
                    .testTag(inputTestTag),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (serialNumber.isEmpty()) {
                            Text(
                                text = placeholderText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = insetPlaceholderTextColor(isDark)
                            )
                        }
                        inner()
                    }
                }
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isSerialLocked) {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Select)
                        onSaveSerial()
                    },
                    modifier = Modifier.testTag("save_serial_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = "Lock serial number",
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Serial number locked",
                    tint = insetSecondaryTextColor(isDark),
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(16.dp)
                )
            }
            IconButton(
                onClick = {
                    haptics.play(Haptic.Tick)
                    onNewSerial()
                },
                modifier = Modifier.testTag("new_serial_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Generate new serial",
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Borderless iOS Inset text input row backed by BasicTextField (String overload).
 */
@Composable
fun InsetTextInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    inputTestTag: String? = null,
    isError: Boolean = false,
    supportingError: String? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    belowRowContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val haptics = rememberHaptics()
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val rippleProgress = rememberTypingRippleProgress(isFocused = isFocused, triggerKey = value, reduceMotion = reduceMotion)
    val inputSettle = rememberTypingInputSettle(isFocused = isFocused, triggerKey = value, reduceMotion = reduceMotion)
    val cursorAlpha = rememberCursorBreathAlpha(isFocused = isFocused, reduceMotion = reduceMotion)
    val focusBgAlpha by animateFloatAsState(
        targetValue = if (isFocused && !isError) 0.055f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "InsetStrFocusTint"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> if (isDark) InsetDueDark else InsetDueLight
            isFocused -> accentColor
            else -> insetSecondaryTextColor(isDark)
        },
        animationSpec = if (reduceMotion) tween(0) else tween(160),
        label = "InsetStrLabelColor"
    )

    val isDarkOrAmoled = isDark || isAmoled
    val focusShape = remember { RoundedCornerShape(14.dp) }
    val errorColor = if (isDarkOrAmoled) InsetDueDark else InsetDueLight
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    isError -> Modifier.border(1.75.dp, errorColor, focusShape)
                    isFocused -> Modifier.border(1.75.dp, accentColor, focusShape)
                    else -> Modifier
                }
            )
            .drawBehind {
                if (focusBgAlpha > 0.002f) {
                    drawRect(accentColor.copy(alpha = focusBgAlpha))
                }
            }
            .typingKineticBeam(
                progress = rippleProgress,
                accentColor = accentColor,
                isFocused = isFocused,
                isError = isError
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(
                    start = 14.dp,
                    end = if (trailingContent != null) 4.dp else 14.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = if (!singleLine) Modifier.padding(top = 2.dp) else Modifier) {
                InsetIconBadge(
                    icon = icon,
                    accentColor = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = inputSettle
                            scaleY = inputSettle
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                ) {
                    val inputTextColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
                    val inputTextStyle = TextStyle(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = inputTextColor
                    )
                    val glyphState = rememberTypingGlyphEffectState(
                        text = value,
                        textStyle = inputTextStyle,
                        textColor = inputTextColor,
                        accentColor = accentColor
                    )
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        keyboardOptions = keyboardOptions,
                        textStyle = inputTextStyle,
                        onTextLayout = { glyphState.onTextLayout(it) },
                        cursorBrush = SolidColor(accentColor.copy(alpha = cursorAlpha)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassTextMagnifier()
                            .typingGlyphOverlay(glyphState)
                            .onFocusChanged { focusState ->
                                if (!isFocused && focusState.isFocused) {
                                    haptics.play(Haptic.Tick, HapticArea.TYPING_AND_INPUTS)
                                }
                                isFocused = focusState.isFocused
                            }
                            .bringIntoViewOnFocus()
                            .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.TopStart) {
                                if (value.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = insetPlaceholderTextColor(isDark),
                                        maxLines = if (singleLine) 1 else 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
                if (!supportingError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = supportingError,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) InsetDueDark else InsetDueLight
                    )
                }
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }

        if (belowRowContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                content = belowRowContent
            )
        }
    }
}

/**
 * Borderless iOS Inset text input row backed by BasicTextField (TextFieldValue overload).
 * Used for "+91 " cursor-locked phone numbers and auto-slash DD/MM/YYYY date fields.
 */
@Composable
fun InsetTextInputRow(
    label: String,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    tabularNumerals: Boolean = false,
    inputTestTag: String? = null,
    onFocusChangedExtra: ((Boolean) -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    belowRowContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val haptics = rememberHaptics()
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val rippleProgress = rememberTypingRippleProgress(isFocused = isFocused, triggerKey = value.text, reduceMotion = reduceMotion)
    val inputSettle = rememberTypingInputSettle(isFocused = isFocused, triggerKey = value.text, reduceMotion = reduceMotion)
    val cursorAlpha = rememberCursorBreathAlpha(isFocused = isFocused, reduceMotion = reduceMotion)
    val focusBgAlpha by animateFloatAsState(
        targetValue = if (isFocused) 0.055f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "InsetTfvFocusTint"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else insetSecondaryTextColor(isDark),
        animationSpec = if (reduceMotion) tween(0) else tween(160),
        label = "InsetTfvLabelColor"
    )

    val isDarkOrAmoled = isDark || isAmoled
    val focusShape = remember { RoundedCornerShape(14.dp) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isFocused) Modifier.border(1.75.dp, accentColor, focusShape) else Modifier
            )
            .drawBehind {
                if (focusBgAlpha > 0.002f) {
                    drawRect(accentColor.copy(alpha = focusBgAlpha))
                }
            }
            .typingKineticBeam(
                progress = rippleProgress,
                accentColor = accentColor,
                isFocused = isFocused
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(
                    start = 14.dp,
                    end = if (trailingContent != null) 4.dp else 14.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsetIconBadge(
                icon = icon,
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = inputSettle
                            scaleY = inputSettle
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                ) {
                    val inputTextColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
                    val inputTextStyle = TextStyle(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = inputTextColor,
                        fontFeatureSettings = if (tabularNumerals) "tnum" else null
                    )
                    val glyphState = rememberTypingGlyphEffectState(
                        text = value.text,
                        textStyle = inputTextStyle,
                        textColor = inputTextColor,
                        accentColor = accentColor
                    )
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        keyboardOptions = keyboardOptions,
                        textStyle = inputTextStyle,
                        onTextLayout = { glyphState.onTextLayout(it) },
                        cursorBrush = SolidColor(accentColor.copy(alpha = cursorAlpha)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassTextMagnifier()
                            .typingGlyphOverlay(glyphState)
                            .onFocusChanged { focusState ->
                                if (!isFocused && focusState.isFocused) {
                                    haptics.play(Haptic.Tick, HapticArea.TYPING_AND_INPUTS)
                                }
                                isFocused = focusState.isFocused
                                onFocusChangedExtra?.invoke(focusState.isFocused)
                            }
                            .bringIntoViewOnFocus()
                            .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (value.text.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = insetPlaceholderTextColor(isDark)
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }

        if (belowRowContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                content = belowRowContent
            )
        }
    }
}

/**
 * Split iOS numeric value row: Left icon + label, Right bold right-aligned BasicTextField
 * with optional unit prefix/suffix and tabular numerals, plus optional quick-chip strip below.
 */
@Composable
fun InsetNumericValueRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    unitPrefix: String = "",
    unitSuffix: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    supportingError: String? = null,
    inputTestTag: String? = null,
    quickChips: List<Pair<String, () -> Unit>> = emptyList(),
    selectedChipLabel: String? = null,
    chipHaptic: Haptic = Haptic.Tick,
    belowRowContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val haptics = rememberHaptics()
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val rippleProgress = rememberTypingRippleProgress(isFocused = isFocused, triggerKey = value, reduceMotion = reduceMotion)
    val inputSettle = rememberTypingInputSettle(isFocused = isFocused, triggerKey = value, reduceMotion = reduceMotion)
    val cursorAlpha = rememberCursorBreathAlpha(isFocused = isFocused, reduceMotion = reduceMotion)
    val focusBgAlpha by animateFloatAsState(
        targetValue = if (isFocused && !isError) 0.055f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "InsetNumFocusTint"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> if (isDark) InsetDueDark else InsetDueLight
            isFocused -> accentColor
            else -> insetPrimaryTextColor(isDark)
        },
        animationSpec = if (reduceMotion) tween(0) else tween(160),
        label = "InsetNumLabelColor"
    )

    val isDarkOrAmoled = isDark || isAmoled
    val focusShape = remember { RoundedCornerShape(14.dp) }
    val errorColor = if (isDarkOrAmoled) InsetDueDark else InsetDueLight
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    isError -> Modifier.border(1.75.dp, errorColor, focusShape)
                    isFocused -> Modifier.border(1.75.dp, accentColor, focusShape)
                    else -> Modifier
                }
            )
            .drawBehind {
                if (focusBgAlpha > 0.002f) {
                    drawRect(accentColor.copy(alpha = focusBgAlpha))
                }
            }
            .typingKineticBeam(
                progress = rippleProgress,
                accentColor = accentColor,
                isFocused = isFocused,
                isError = isError
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsetIconBadge(
                icon = icon,
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!supportingError.isNullOrBlank()) {
                    Text(
                        text = supportingError,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) InsetDueDark else InsetDueLight,
                        maxLines = 2
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .widthIn(min = 96.dp, max = 160.dp)
                    .graphicsLayer {
                        scaleX = inputSettle
                        scaleY = inputSettle
                        transformOrigin = TransformOrigin(1f, 0.5f)
                    }
            ) {
                if (unitPrefix.isNotEmpty()) {
                    Text(
                        text = unitPrefix,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (value.isNotEmpty()) accentColor else insetPlaceholderTextColor(isDark),
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
                val inputTextColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
                val inputTextStyle = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = inputTextColor,
                    textAlign = TextAlign.End,
                    fontFeatureSettings = "tnum"
                )
                val glyphState = rememberTypingGlyphEffectState(
                    text = value,
                    textStyle = inputTextStyle,
                    textColor = inputTextColor,
                    accentColor = accentColor
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = keyboardOptions,
                    textStyle = inputTextStyle,
                    onTextLayout = { glyphState.onTextLayout(it) },
                    cursorBrush = SolidColor(accentColor.copy(alpha = cursorAlpha)),
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .glassTextMagnifier()
                        .typingGlyphOverlay(glyphState)
                        .onFocusChanged { isFocused = it.isFocused }
                        .bringIntoViewOnFocus()
                        .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterEnd) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = insetPlaceholderTextColor(isDark),
                                    textAlign = TextAlign.End
                                )
                            }
                            inner()
                        }
                    }
                )
                if (unitSuffix.isNotEmpty()) {
                    Text(
                        text = unitSuffix,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = insetSecondaryTextColor(isDark),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }

        if (quickChips.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(quickChips, key = { it.first }) { (chipLabel, onChipClick) ->
                    val isSelected = selectedChipLabel != null && selectedChipLabel == chipLabel
                    val chipBg = if (isSelected) {
                        accentColor
                    } else {
                        accentColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f)
                    }
                    val chipFg = if (isSelected) {
                        Color.White
                    } else {
                        if (isDark) Color(0xFFE2E8F0) else accentColor
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(chipBg, CircleShape)
                            .clickable {
                                haptics.play(chipHaptic)
                                onChipClick()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chipLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = chipFg,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }

        if (belowRowContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                content = belowRowContent
            )
        }
    }
}

/**
 * Tappable selector row: Left icon badge + label, Right bold value / muted placeholder + chevron.
 */
@Composable
fun InsetSelectorRow(
    label: String,
    value: String,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector = Icons.Rounded.UnfoldMore,
    testTag: String? = null
) {
    val haptics = rememberHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable {
                haptics.play(Haptic.Tick)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InsetIconBadge(
            icon = icon,
            accentColor = accentColor,
            isDark = isDark,
            isAmoled = isAmoled
        )
        Text(
            text = label,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = insetPrimaryTextColor(isDark),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value.ifBlank { placeholder },
                fontSize = 14.5.sp,
                fontWeight = if (value.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                color = if (value.isNotBlank()) insetPrimaryTextColor(isDark) else insetPlaceholderTextColor(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
            )
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = insetSecondaryTextColor(isDark),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Collapsible inset section header + animated group container for Additional Details.
 */
@Composable
fun InsetCollapsibleSectionHeader(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeLabel: String? = null,
    headerTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptics = rememberHaptics()
    val cardShape = RoundedCornerShape(20.dp)
    val bgColor = insetGroupBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = insetGroupBorderColor(isDark = isDark, isAmoled = isAmoled)
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "InsetCollapseChevron"
    )
    val badgeColor by animateColorAsState(
        targetValue = if (badgeLabel != null) accentColor else insetSecondaryTextColor(isDark),
        animationSpec = tween(200),
        label = "InsetCollapseBadgeColor"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor, cardShape)
            .border(0.5.dp, borderColor, cardShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable {
                    haptics.play(Haptic.Tick)
                    onToggle()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .then(if (headerTestTag != null) Modifier.testTag(headerTestTag) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsetIconBadge(
                icon = icon,
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = insetPrimaryTextColor(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!expanded && !subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = insetSecondaryTextColor(isDark),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!badgeLabel.isNullOrBlank()) {
                Text(
                    text = badgeLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = insetSecondaryTextColor(isDark),
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = 0.5.dp,
                        color = insetDividerColor(isDark = isDark, isAmoled = isAmoled)
                    )
                    content()
                }
            )
        }
    }
}

/**
 * Crisp 1-row inline summary bar placed cleanly above the primary Save pill button:
 * Total ₹...  |  Paid ₹...  |  Due ₹...
 */
@Composable
fun InsetInlineSummaryBar(
    totalAmount: Double,
    paidAmount: Double,
    dueAmount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    val bgColor = insetGroupBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = insetGroupBorderColor(isDark = isDark, isAmoled = isAmoled)
    val dueColor = when {
        dueAmount > 0.0 -> if (isDark) InsetDueDark else InsetDueLight
        totalAmount > 0.0 -> if (isDark) InsetEmeraldDark else InsetEmeraldLight
        else -> insetSecondaryTextColor(isDark)
    }
    val paidColor = when {
        paidAmount > 0.0 -> if (isDark) InsetEmeraldDark else InsetEmeraldLight
        else -> insetSecondaryTextColor(isDark)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor, cardShape)
            .border(0.5.dp, borderColor, cardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("inset_inline_summary_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryColumn(
            label = "TOTAL",
            amount = totalAmount,
            valueColor = if (totalAmount > 0.0) insetPrimaryTextColor(isDark) else insetSecondaryTextColor(isDark),
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height(28.dp)
                .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
        )
        SummaryColumn(
            label = "PAID",
            amount = paidAmount,
            valueColor = paidColor,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height(28.dp)
                .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
        )
        SummaryColumn(
            label = "DUE",
            amount = dueAmount,
            valueColor = dueColor,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    amount: Double,
    valueColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            color = insetSecondaryTextColor(isDark),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        com.example.ui.theme.ExpressiveDigitRoll(
            text = AppFormatter.formatMoneyWhole(amount),
            style = TextStyle(
                fontSize = 17.5.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact header bar rendered inside each single-layer iOS inset variety card.
 */
@Composable
fun VarietyLineHeaderBar(
    index: Int,
    subtotal: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    showRemove: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val isDarkOrAmoled = isDark || isAmoled
    val errorTint = if (isDarkOrAmoled) InsetDueDark else InsetDueLight
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = if (showRemove) 8.dp else 14.dp, top = 10.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(accentColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Variety ${index + 1}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
                color = accentColor
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = AppFormatter.formatMoneyWhole(subtotal),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = insetPrimaryTextColor(isDark),
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            if (showRemove) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(errorTint.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f))
                        .clickable {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onRemove()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove Variety ${index + 1}",
                        tint = errorTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Native iOS inset selector row for per-variety Sapling Age with preset MorphPopupMenu + custom entry dialog.
 */
@Composable
fun VarietySaplingAgeSelectorRow(
    value: String,
    presets: List<String>,
    isDark: Boolean,
    isAmoled: Boolean,
    testTag: String,
    onValueSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    var menuExpanded by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var customAgeText by remember(value) { mutableStateOf(value) }
    var anchorBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val recoil = rememberMorphTriggerRecoilController(intensity = 0.40f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { anchorBounds = it.boundsInWindow() }
            .morphMenuTriggerRecoil(controller = recoil)
    ) {
        InsetSelectorRow(
            label = "Sapling Age",
            value = value,
            placeholder = "Select Age",
            icon = Icons.Default.HourglassTop,
            accentColor = NewEntryFieldAccordionColors.SaplingAge,
            isDark = isDark,
            isAmoled = isAmoled,
            onClick = {
                menuExpanded = true
            },
            testTag = testTag
        )
        MorphPopupMenu(
            expanded = menuExpanded,
            anchorBounds = anchorBounds,
            onDismissRequest = { menuExpanded = false },
            triggerRecoil = recoil
        ) {
            presets.forEach { age ->
                androidx.compose.material3.DropdownMenuItem(
                    text = {
                        Text(
                            text = age,
                            fontWeight = if (value.equals(age, ignoreCase = true)) FontWeight.Bold else FontWeight.Normal,
                            color = if (value.equals(age, ignoreCase = true)) NewEntryFieldAccordionColors.SaplingAge else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        onValueSelected(age)
                        menuExpanded = false
                    }
                )
            }
            androidx.compose.material3.DropdownMenuItem(
                text = {
                    Text(
                        text = "Custom…",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {
                    menuExpanded = false
                    customAgeText = value
                    showCustomDialog = true
                }
            )
            if (value.isNotBlank()) {
                androidx.compose.material3.DropdownMenuItem(
                    text = {
                        Text(
                            text = "Clear",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onValueSelected("")
                        menuExpanded = false
                    }
                )
            }
        }
    }

    if (showCustomDialog) {
        MorphAlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Custom Sapling Age", fontWeight = FontWeight.Bold) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = customAgeText,
                    onValueChange = { customAgeText = it },
                    label = { Text("Sapling Age") },
                    placeholder = { Text("e.g. 1.5 Years, Knip Tree") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassTextMagnifier()
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        onValueSelected(customAgeText.trim())
                        showCustomDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showCustomDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Compact single-cell numeric input designed for crisp 2-column side-by-side rows inside iOS inset variety cards.
 */
@Composable
fun CompactInsetNumericCell(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    unitPrefix: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    inputTestTag: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusBgAlpha by animateFloatAsState(
        targetValue = if (isFocused) 0.06f else 0f,
        animationSpec = tween(160),
        label = "CompactInsetNumFocus"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else insetSecondaryTextColor(isDark),
        animationSpec = tween(150),
        label = "CompactInsetLabelColor"
    )
    Column(
        modifier = modifier
            .drawBehind {
                if (focusBgAlpha > 0.002f) {
                    drawRect(accentColor.copy(alpha = focusBgAlpha))
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (unitPrefix.isNotEmpty()) {
                Text(
                    text = unitPrefix,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (value.isNotBlank()) insetPrimaryTextColor(isDark) else insetSecondaryTextColor(isDark),
                    modifier = Modifier.padding(end = 2.dp)
                )
            }
            val inputTextColor = insetPrimaryTextColor(isDark)
            val inputTextStyle = TextStyle(
                color = inputTextColor,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            )
            val glyphState = rememberTypingGlyphEffectState(
                text = value,
                textStyle = inputTextStyle,
                textColor = inputTextColor,
                accentColor = accentColor
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                textStyle = inputTextStyle,
                onTextLayout = { glyphState.onTextLayout(it) },
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .glassTextMagnifier()
                    .typingGlyphOverlay(glyphState)
                    .onFocusChanged { isFocused = it.isFocused }
                    .bringIntoViewOnFocus()
                    .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Normal,
                                color = insetSecondaryTextColor(isDark).copy(alpha = 0.65f),
                                maxLines = 1
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

