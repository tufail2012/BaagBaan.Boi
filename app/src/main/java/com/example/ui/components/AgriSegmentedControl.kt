package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.ExpressiveSprings
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.wexpa.liquidglass.GlassTabBar
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import kotlin.math.roundToInt

data class SegmentedTabEntry(
    val title: String,
    val testTag: String
)

/**
 * Floating Pill Segmented Control (New Entry / Records toggle).
 * Powered by the exact AgriBottomNav real refractive Liquid Glass sliding pill engine
 * supporting BOTH tap AND pager-safe horizontal drag with stretch/squash physics.
 */
@Composable
fun AgriSegmentedControl(
    selectedMode: Int, // 0 = New Entry, 1 = Records, 2 = Analytics etc.
    onModeSelected: (Int) -> Unit,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    modifier: Modifier = Modifier,
    newEntryLabel: String = "New Entry",
    recordsLabel: String = "Records",
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val items = listOf(
        SegmentedTabEntry(title = newEntryLabel, testTag = "tab_new_entry"),
        SegmentedTabEntry(title = recordsLabel, testTag = "tab_records")
    )

    LiquidGlassSegmentedSwitcher(
        items = items,
        selectedIndex = selectedMode.coerceIn(0, items.size - 1),
        onItemSelected = onModeSelected,
        hazeState = hazeState,
        accentColor = accentColor,
        modifier = modifier
    )
}

/**
 * Multi-option Floating Pill Segmented Control (e.g. Auto | 60Hz | 90Hz | 120Hz).
 * Powered by the exact [LiquidGlassSegmentedSwitcher] / [RealGlassPillBar] real refractive
 * Liquid Glass sliding pill engine supporting both tap and pager-safe horizontal drag scrubbing.
 */
@Composable
fun AgriSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    optionTestTags: List<String> = options.map { "segment_${it.lowercase().replace(' ', '_')}" },
    barHeight: Dp = 42.dp,
    fontSize: TextUnit = 13.sp,
    softWrap: Boolean = false
) {
    if (options.isEmpty()) return
    val items = options.mapIndexed { idx, title ->
        SegmentedTabEntry(
            title = title,
            testTag = optionTestTags.getOrElse(idx) { "segment_$idx" }
        )
    }

    LiquidGlassSegmentedSwitcher(
        items = items,
        selectedIndex = selectedIndex.coerceIn(0, items.lastIndex),
        onItemSelected = onOptionSelected,
        hazeState = hazeState,
        accentColor = accentColor,
        barHeight = barHeight,
        fontSize = fontSize,
        softWrap = softWrap,
        modifier = modifier
    )
}

@Composable
fun LiquidGlassSegmentedSwitcher(
    items: List<SegmentedTabEntry>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    barHeight: Dp = 42.dp,
    fontSize: TextUnit = 13.5.sp,
    softWrap: Boolean = true
) {
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()

    val isMaterialLook = MaterialLookPreference.enabled
    val useGlassLabels = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
        isGlassSupported()
    val glassLabelColors = if (useGlassLabels) {
        val styleForLabels = remember(isDark, isAmoled, barHeight, accentColor) {
            navGlassTabBarStyle(
                isDark = isDark,
                isAmoled = isAmoled,
                accent = accentColor,
                height = barHeight,
                contentPadding = 4.dp,
                pillInset = 2.dp,
            )
        }
        rememberNavGlassLabelColors(
            accent = accentColor,
            style = styleForLabels,
            isDark = isDark,
            isAmoled = isAmoled,
        )
    } else {
        null
    }
    val visLevel = com.example.ui.theme.LocalFontVisibilityLevel.current
    val activeTextColor = when {
        isMaterialLook -> MaterialTheme.colorScheme.onPrimaryContainer
        glassLabelColors != null -> glassLabelColors.selected
        else -> adaptiveGlassPillAccent(
            accent = accentColor,
            isDarkOrAmoled = isDark || isAmoled
        )
    }
    val inactiveTextColor = when {
        isMaterialLook -> MaterialTheme.colorScheme.onSurfaceVariant
        glassLabelColors != null -> glassLabelColors.unselected
        isDark || isAmoled -> Color(0xFFF8FAFC).copy(alpha = com.example.ui.theme.boostMutedAlpha(0.78f, visLevel))
        else -> Color(0xFF0F172A).copy(alpha = com.example.ui.theme.boostMutedAlpha(0.82f, visLevel))
    }

    RealGlassPillBar(
        itemCount = items.size,
        selectedIndex = selectedIndex,
        onSelect = onItemSelected,
        onSelectFromDrag = onItemSelected,
        testTags = items.map { it.testTag },
        hazeState = hazeState,
        accentColor = accentColor,
        modifier = modifier.padding(vertical = 2.dp),
        barHeight = barHeight,
        tabContent = { index, isSelected, scale ->
            val targetColor = if (isSelected) activeTextColor else inactiveTextColor
            val textColor by animateColorAsState(
                targetValue = targetColor,
                animationSpec = if (isMaterialLook) ExpressiveSprings.effects() else tween(150),
                label = "SegTextColor_$index"
            )
            Text(
                text = items[index].title,
                fontSize = fontSize,
                fontWeight = com.example.ui.theme.boostTextWeight(
                    if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    visLevel
                ),
                color = textColor,
                maxLines = 1,
                softWrap = softWrap,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            )
        }
    )
}

/**
 * Shared real refractive Liquid Glass sliding pill bar (exact AgriBottomNav.kt architecture).
 *
 * - Outer unclipped Box lets the lifted GlassSelectionPill stretch/bounce slightly past track edges.
 * - Inner clipped capsule track obeys all 3 modes:
 *   1. Liquid Glass (NAV_AND_HEADER enabled) rendering via Haze 2.2.0 hazeGlass.
 *   2. Material 3 Soft Blur via material3SoftBlurSurface.
 *   3. Pure Flat solid opaque (#141416 AMOLED / surfaceContainerHigh) + hairline border.
 * - Sibling [tabRow] renders above the track so GlassSelectionPill scales/highlights labels while travelling, while FlatSelectionPill stays razor-sharp at rest.
 * - Horizontal drag consumes every delta (change.consume()) so parent HorizontalPager never steals it.
 */
@Composable
internal fun RealGlassPillBar(
    itemCount: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onSelectFromDrag: (Int) -> Unit = onSelect,
    testTags: List<String>,
    hazeState: HazeState?,
    accentColor: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 48.dp,
    allowRetapIndex: Int? = null,
    onPreviewIndex: ((Int) -> Unit)? = null,
    suppressDefaultHaptics: Boolean = false,
    tabContent: @Composable (index: Int, isSelected: Boolean, scale: Float) -> Unit
) {
    if (itemCount <= 0) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }

    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    if (isMaterialLook) {
        val outerShape = remember { RoundedCornerShape(percent = 50) }
        val activeCornerTarget = (barHeight / 2f).coerceAtLeast(18.dp)
        val clampedSelected = selectedIndex.coerceIn(0, itemCount - 1)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(outerShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, outerShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in 0 until itemCount) {
                val isSelected = index == clampedSelected
                val tag = testTags.getOrElse(index) { "pill_tab_$index" }
                val segInteraction = remember { MutableInteractionSource() }
                val isPressed by segInteraction.collectIsPressedAsState()
                val isFirst = index == 0
                val isLast = index == itemCount - 1
                val pressDelta = if (isPressed) 4.dp else 0.dp
                val targetStart = when {
                    isSelected -> activeCornerTarget
                    isFirst -> (22.dp - pressDelta).coerceAtLeast(6.dp)
                    else -> (10.dp - pressDelta).coerceAtLeast(6.dp)
                }
                val targetEnd = when {
                    isSelected -> activeCornerTarget
                    isLast -> (22.dp - pressDelta).coerceAtLeast(6.dp)
                    else -> (10.dp - pressDelta).coerceAtLeast(6.dp)
                }
                val startCorner by animateDpAsState(
                    targetValue = targetStart,
                    animationSpec = if (reduceMotion) snap() else ExpressiveSprings.fastSpatial(),
                    label = "m3_seg_start_$index"
                )
                val endCorner by animateDpAsState(
                    targetValue = targetEnd,
                    animationSpec = if (reduceMotion) snap() else ExpressiveSprings.fastSpatial(),
                    label = "m3_seg_end_$index"
                )
                val segBg by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.0f)
                    },
                    animationSpec = if (reduceMotion) snap() else ExpressiveSprings.effects(),
                    label = "m3_seg_bg_$index"
                )
                val segShape = RoundedCornerShape(
                    topStart = startCorner.coerceAtLeast(0.dp),
                    bottomStart = startCorner.coerceAtLeast(0.dp),
                    topEnd = endCorner.coerceAtLeast(0.dp),
                    bottomEnd = endCorner.coerceAtLeast(0.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(segShape)
                        .background(segBg, segShape)
                        .clickable(
                            interactionSource = segInteraction,
                            indication = LocalIndication.current
                        ) {
                            if (index != clampedSelected) {
                                if (!suppressDefaultHaptics) {
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                }
                                onSelect(index)
                            } else if (allowRetapIndex == index) {
                                if (!suppressDefaultHaptics) {
                                    haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                }
                                onSelect(index)
                            }
                        }
                        .testTag(tag),
                    contentAlignment = Alignment.Center
                ) {
                    tabContent(index, isSelected, if (isSelected) 1f else 0.97f)
                }
            }
        }
        return
    }
    val navGlassEnabled = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)
    val useGlass = navGlassEnabled && isGlassSupported()

    if (useGlass) {
        val isDark = isAppInDarkMode()
        val clampedSelected = selectedIndex.coerceIn(0, itemCount - 1)
        val pillShape = remember { RoundedCornerShape(percent = 50) }
        val currentSelectedIndex by rememberUpdatedState(clampedSelected)
        val currentOnSelect by rememberUpdatedState(onSelect)
        val currentAllowRetapIndex by rememberUpdatedState(allowRetapIndex)
        var lastRetapHandledMs by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
        val tabBarStyle = remember(isDark, isAmoled, barHeight, accentColor) {
            navGlassTabBarStyle(
                isDark = isDark,
                isAmoled = isAmoled,
                accent = accentColor,
                height = barHeight,
                contentPadding = 4.dp,
                pillInset = 2.dp,
            )
        }
        val labelColors = rememberNavGlassLabelColors(
            accent = accentColor,
            style = tabBarStyle,
            isDark = isDark,
            isAmoled = isAmoled,
        )
        val retapModifier = if (allowRetapIndex != null) {
            Modifier.pointerInput(itemCount, isRtl, allowRetapIndex) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial
                    )
                    val targetRetap = currentAllowRetapIndex ?: return@awaitEachGesture
                    val widthPx = size.width.toFloat()
                    if (widthPx <= 0f) return@awaitEachGesture
                    val logicalDownX = if (isRtl) widthPx - down.position.x else down.position.x
                    val downSlot = ((logicalDownX / widthPx) * itemCount).toInt().coerceIn(0, itemCount - 1)
                    if (downSlot != targetRetap || currentSelectedIndex != targetRetap) {
                        return@awaitEachGesture
                    }
                    val pointerId = down.id
                    var isQuickTap = true
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            if (change.uptimeMillis - down.uptimeMillis > 250L) {
                                isQuickTap = false
                            }
                            break
                        }
                        if (abs(change.position.x - down.position.x) > touchSlop ||
                            abs(change.position.y - down.position.y) > touchSlop
                        ) {
                            isQuickTap = false
                            break
                        }
                    }
                    if (isQuickTap) {
                        scope.launch {
                            delay(32L)
                            val now = android.os.SystemClock.uptimeMillis()
                            if (now - lastRetapHandledMs > 200L && currentSelectedIndex == targetRetap) {
                                lastRetapHandledMs = now
                                if (!suppressDefaultHaptics) {
                                    haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                }
                                currentOnSelect(targetRetap)
                            }
                        }
                    }
                }
            }
        } else {
            Modifier
        }

        Box(modifier = modifier.fillMaxWidth().then(retapModifier)) {
            GlassTabBar(
                itemCount = itemCount,
                selectedIndex = clampedSelected,
                onSelected = { idx ->
                    val safeIdx = idx.coerceIn(0, itemCount - 1)
                    if (safeIdx != currentSelectedIndex) {
                        if (!suppressDefaultHaptics) {
                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        }
                        currentOnSelect(safeIdx)
                    } else if (currentAllowRetapIndex == safeIdx) {
                        lastRetapHandledMs = android.os.SystemClock.uptimeMillis()
                        if (!suppressDefaultHaptics) {
                            haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                        }
                        currentOnSelect(safeIdx)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .shadow(10.dp, pillShape, clip = false),
                style = tabBarStyle,
                motionEnabled = !reduceMotion
            ) { index, isSelected ->
                val tag = testTags.getOrElse(index) { "pill_tab_$index" }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics(mergeDescendants = true) {
                            role = Role.Tab
                            selected = index == currentSelectedIndex
                        }
                        .testTag(tag),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides (
                            if (isSelected) labelColors.selected else labelColors.unselected
                        )
                    ) {
                        tabContent(index, isSelected, 1f)
                    }
                }
            }
        }
        return
    }
    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current
    if (useGlass && effectiveHazeState == null) {
        logMissingHazeSource("RealGlassPillBar")
    }

    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val padDp = 4.dp

    val motion = remember { GlassPillMotion(scope, selectedIndex.coerceIn(0, itemCount - 1)) }
    motion.reduceMotion = reduceMotion
    val animSpeed = DisplayPreferences.animationSpeed.coerceIn(
        DisplayPreferences.MIN_ANIMATION_SPEED,
        DisplayPreferences.MAX_ANIMATION_SPEED
    )
    motion.stiffnessScale = (DisplayPreferences.motionStyle.stiffnessMultiplier * animSpeed * animSpeed).coerceAtLeast(0.4f)

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticSegment by remember { mutableIntStateOf(selectedIndex.coerceIn(0, itemCount - 1)) }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex.coerceIn(0, itemCount - 1))
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnSelectFromDrag by rememberUpdatedState(onSelectFromDrag)
    val currentOnPreviewIndex by rememberUpdatedState(onPreviewIndex)

    val hoveredIndex by remember(itemCount, selectedIndex) {
        derivedStateOf {
            if (motion.isDraggingNow) {
                motion.position.coerceIn(0f, (itemCount - 1).toFloat()).roundToInt()
            } else {
                selectedIndex.coerceIn(0, itemCount - 1)
            }
        }
    }
    val platterScale = if (reduceMotion) 1f else 1f + 0.015f * motion.lift.coerceIn(0f, 1f)
    val pillLiftScale = if (reduceMotion) 0f else motion.lift.coerceIn(0f, 1f)

    val segWidthPx = if (rowSize.width > 0) rowSize.width.toFloat() / itemCount else 0f
    motion.stepDp = if (density.density > 0f) segWidthPx / density.density else 0f

    val rowHeightPx = rowSize.height.toFloat()
    val restSize = Size(segWidthPx, rowHeightPx)
    val pillGrowPx = with(density) { 6.dp.toPx() }
    val glassLiftedSize = Size(
        width = restSize.width * 1.06f,
        height = restSize.height + pillGrowPx
    )
    val segLiftedSize = Size(restSize.width * 1.03f, restSize.height * 1.03f)
    val pillCenterInRow: (Float) -> Offset = { pos ->
        val x = pos * segWidthPx + segWidthPx / 2f
        Offset(if (isRtl) rowSize.width - x else x, rowHeightPx / 2f)
    }
    val showPill = segWidthPx > 0f

    LaunchedEffect(selectedIndex) {
        val clamped = selectedIndex.coerceIn(0, itemCount - 1)
        if (!motion.isFlat && motion.index == clamped) return@LaunchedEffect
        motion.animateTo(clamped)
        lastHapticSegment = clamped
    }

    val flatTrackBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val flatTrackBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    // Outer unclipped Box allows lifted GlassSelectionPill to stretch past track edges.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .graphicsLayer {
                scaleX = platterScale
                scaleY = platterScale
            }
    ) {
        CompositionLocalProvider(LocalAppGlassHazeState provides effectiveHazeState) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        when {
                            useGlass -> Modifier
                                .clip(pillShape)
                                .liquidGlassNav(shape = pillShape, allowOverlayGlass = true)
                            else -> Modifier
                                .clip(pillShape)
                                .background(flatTrackBg, pillShape)
                                .border(0.75.dp, flatTrackBorder, pillShape)
                        }
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padDp)
            ) {
                if (showPill) {
                    if (useGlass) {
                        GlassSelectionPill(
                            motion = motion,
                            fillColor = accentColor,
                            modifier = Modifier
                                .matchParentSize()
                                .pillPlacement(
                                    center = { pillCenterInRow(motion.position) },
                                    size = { motion.liveSize(restSize, glassLiftedSize) },
                                ),
                        )
                    } else {
                    FlatSelectionPill(
                        color = accentColor,
                        isGlassMode = false,
                        modifier = Modifier
                            .matchParentSize()
                            .pillPlacement(
                                center = { pillCenterInRow(motion.position) },
                                size = { motion.liveSize(restSize, segLiftedSize) },
                            ),
                    )
                }
            }

            val handleSegmentTap: (Int) -> Unit = { index ->
                if (index != currentSelectedIndex) {
                    if (!suppressDefaultHaptics) {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    }
                    motion.animateTo(index)
                    lastHapticSegment = index
                    currentOnSelect(index)
                } else if (allowRetapIndex == index) {
                    if (!suppressDefaultHaptics) {
                        haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                    }
                    currentOnSelect(index)
                }
            }

            Row(
                modifier = Modifier
                    .selectableGroup()
                    .fillMaxSize()
                    .onSizeChanged { rowSize = it }
                    .pointerInput(itemCount, segWidthPx, isRtl) {
                        if (itemCount <= 1 || segWidthPx <= 0f) return@pointerInput
                        detectScrollSafePillDrag(
                            count = itemCount,
                            segWidthPx = segWidthPx,
                            selectedIndexProvider = { currentSelectedIndex },
                            isRtl = isRtl,
                            onPressActiveDown = { motion.beginPress() },
                            onPressActiveUp = { motion.endPress() },
                            onTapSegment = handleSegmentTap,
                            onDragStart = {
                                motion.startDrag()
                                if (!suppressDefaultHaptics) {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                }
                            },
                            onDragCancel = {
                                motion.release(currentSelectedIndex)
                            },
                            onDragEnd = {},
                            onDragUpdate = {},
                            onPositionUpdate = { pos ->
                                motion.dragTo(pos)
                                val approx = pos.coerceIn(0f, (itemCount - 1).toFloat()).roundToInt()
                                if (approx != lastHapticSegment) {
                                    if (!suppressDefaultHaptics) {
                                        haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                    }
                                    currentOnPreviewIndex?.invoke(approx)
                                    lastHapticSegment = approx
                                }
                            },
                            onPositionEnd = { pos ->
                                val newIndex = pos.coerceIn(0f, (itemCount - 1).toFloat()).roundToInt()
                                motion.release(newIndex)
                                if (newIndex != currentSelectedIndex) {
                                    if (!suppressDefaultHaptics) {
                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    }
                                    currentOnSelectFromDrag(newIndex)
                                }
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0 until itemCount) {
                    val isHovered = index == hoveredIndex
                    val itemScale = if (isHovered && pillLiftScale > 0.01f) {
                        1f + 0.08f * pillLiftScale
                    } else if (isHovered) {
                        1f
                    } else {
                        0.97f
                    }
                    val tag = testTags.getOrElse(index) { "pill_tab_$index" }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                selected = index == currentSelectedIndex
                                onClick {
                                    handleSegmentTap(index)
                                    true
                                }
                            }
                            .testTag(tag),
                        contentAlignment = Alignment.Center
                    ) {
                        tabContent(index, isHovered, itemScale)
                    }
                }
            }
        }
        }
    }
}

/**
 * 3D Dimensional "Bubbly Glass" Capsule (Liquid Capsule) Modifier.
 * Kept for compatibility with any existing callers.
 */
@Composable
fun Modifier.bubblyGlassCapsuleIndicator(
    hazeState: HazeState? = null,
    shape: Shape = RoundedCornerShape(percent = 50),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier {
    if (!com.example.ui.theme.isRealGlassActive()) {
        val isDarkOrAmoled = isDark || isAmoled
        val bg = if (MaterialLookPreference.enabled) {
            MaterialTheme.colorScheme.secondaryContainer.copy(
                alpha = if (isDarkOrAmoled) 0.84f else 0.90f
            )
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
        return this
            .clip(shape)
            .background(bg, shape)
            .border(
                0.5.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                shape
            )
    }
    val surfaceGradient = if (isDark || isAmoled) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.22f),
                0.50f to Color.White.copy(alpha = 0.08f),
                1.0f to accentColor.copy(alpha = 0.20f)
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.50f),
                0.50f to Color.White.copy(alpha = 0.22f),
                1.0f to accentColor.copy(alpha = 0.20f)
            )
        )
    }

    val bubblyBorderBrush = if (isDark || isAmoled) {
        SolidColor(Color.White.copy(alpha = 0.30f))
    } else {
        SolidColor(Color.White.copy(alpha = 0.65f))
    }

    return this
        .shadow(
            elevation = 4.dp,
            shape = shape,
            spotColor = accentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.16f),
            ambientColor = accentColor.copy(alpha = if (isDark || isAmoled) 0.12f else 0.08f)
        )
        .clip(shape)
        .then(
            run {
                val effectiveHaze = hazeState ?: LocalAppGlassHazeState.current
                if (effectiveHaze != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(effectiveHaze),
                        style = HazeBlurStyle {
                            backgroundColor(Color.Transparent)
                            blurRadius(14.dp)
                            colorEffects(
                                listOf(HazeColorEffect.tint(accentColor.copy(alpha = if (isDark) 0.08f else 0.05f)))
                            )
                        }
                    )
                } else {
                    logMissingHazeSource("bubblyGlassCapsuleIndicator")
                    Modifier
                }
            }
        )
        .background(brush = surfaceGradient, shape = shape)
        .drawWithContent {
            drawContent()
            val w = size.width
            val h = size.height
            val cornerRadius = CornerRadius(h / 2f, h / 2f)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.40f else 0.70f),
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.15f else 0.25f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = 2.dp.toPx()
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = cornerRadius,
                style = Stroke(width = 1.5.dp.toPx())
            )

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = if (isDark || isAmoled) 0.25f else 0.10f)
                    ),
                    startY = (h - 3.dp.toPx()).coerceAtLeast(0f),
                    endY = h
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = cornerRadius,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        .border(width = 1.dp, brush = bubblyBorderBrush, shape = shape)
}

/**
 * Clean "Water Glass / Liquid" aesthetic modifier pointing to bubbly capsule.
 */
@Composable
fun Modifier.waterGlassPillIndicator(
    hazeState: HazeState? = null,
    shape: Shape = RoundedCornerShape(percent = 50),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier = this.bubblyGlassCapsuleIndicator(
    hazeState = hazeState,
    shape = shape,
    accentColor = accentColor,
    isDark = isDark,
    isAmoled = isAmoled
)

private const val PILL_HOLD_ENGAGE_MS = 130L

/**
 * Scroll-safe segmented pill gesture recognizer:
 * - Fires instant 0ms tap via [onTapSegment] on quick release without dragging or vertical scroll.
 * - Immediately yields without consuming when vertical scrolling wins first.
 * - Engages liquid glass drag after either a 130ms hold on ANY option or a deliberate horizontal swipe.
 * - Consumes horizontal drag events once engaged so HorizontalPager never steals the drag.
 */
internal suspend fun PointerInputScope.detectScrollSafePillDrag(
    count: Int,
    segWidthPx: Float,
    selectedIndexProvider: () -> Int,
    isRtl: Boolean,
    onDragStart: () -> Unit,
    onDragUpdate: (totalDrag: Float) -> Unit,
    onDragEnd: (totalDrag: Float) -> Unit,
    onDragCancel: () -> Unit,
    onPressActiveDown: () -> Unit = {},
    onPressActiveUp: () -> Unit = {},
    onPositionUpdate: ((pos: Float) -> Unit)? = null,
    onPositionEnd: ((pos: Float) -> Unit)? = null,
    onTapSegment: ((index: Int) -> Unit)? = null
) {
    if (count <= 1 || segWidthPx <= 0f) return
    val direction = if (isRtl) -1f else 1f
    val touchSlop = viewConfiguration.touchSlop
    val totalWidthPx = segWidthPx * count
    val maxPos = (count - 1).toFloat()

    fun fingerToPos(xPx: Float): Float {
        val localFingerX = if (isRtl) (totalWidthPx - xPx) else xPx
        val rawPos = (localFingerX / segWidthPx) - 0.5f
        return when {
            rawPos < 0f -> (rawPos * 0.25f).coerceAtLeast(-0.20f)
            rawPos > maxPos -> (maxPos + (rawPos - maxPos) * 0.25f).coerceAtMost(maxPos + 0.20f)
            else -> rawPos
        }
    }

    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val pointerId = down.id
        val startSelectedIndex = selectedIndexProvider().coerceIn(0, count - 1)
        val localX = if (isRtl) (totalWidthPx - down.position.x) else down.position.x
        val downSeg = (localX / segWidthPx).toInt().coerceIn(0, count - 1)
        val isOnActiveThumb = (downSeg == startSelectedIndex)
        if (isOnActiveThumb) {
            onPressActiveDown()
        }

        var dragLocked = false
        var yieldedToScroll = false
        var totalDrag = 0f
        var latestPos = fingerToPos(down.position.x)
        var lastX = down.position.x
        var lastEventMs = down.uptimeMillis

        while (true) {
            val event = if (!dragLocked) {
                val elapsedMs = (lastEventMs - down.uptimeMillis).coerceAtLeast(0L)
                val remainingHoldMs = (PILL_HOLD_ENGAGE_MS - elapsedMs).coerceAtLeast(1L)
                withTimeoutOrNull(remainingHoldMs) { awaitPointerEvent() }
            } else {
                awaitPointerEvent()
            }

            if (event == null) {
                dragLocked = true
                totalDrag = 0f
                onDragStart()
                onPositionUpdate?.invoke(latestPos)
                continue
            }

            val change = event.changes.firstOrNull { it.id == pointerId }
            if (change == null) {
                if (dragLocked) {
                    onDragCancel()
                } else if (isOnActiveThumb) {
                    onPressActiveUp()
                }
                break
            }

            if (!change.pressed) {
                if (dragLocked) {
                    onDragEnd(totalDrag)
                    onPositionEnd?.invoke(latestPos)
                } else if (!yieldedToScroll) {
                    if (isOnActiveThumb) {
                        onPressActiveUp()
                    }
                    onTapSegment?.invoke(downSeg)
                }
                break
            }

            if (change.isConsumed) {
                if (dragLocked) {
                    onDragCancel()
                } else if (isOnActiveThumb) {
                    onPressActiveUp()
                }
                break
            }

            lastEventMs = change.uptimeMillis
            if (!dragLocked) {
                val dx = change.position.x - down.position.x
                val dy = change.position.y - down.position.y
                val absDx = abs(dx)
                val absDy = abs(dy)
                latestPos = fingerToPos(change.position.x)

                // Vertical scroll won first — immediately yield without consuming events.
                if (absDy > touchSlop * 0.75f && absDy > absDx * 1.25f) {
                    yieldedToScroll = true
                    if (isOnActiveThumb) {
                        onPressActiveUp()
                    }
                    break
                }

                // Horizontal drag won first — lock drag and consume events so HorizontalPager yields.
                if (absDx > touchSlop * 0.65f && absDx > absDy * 1.15f) {
                    dragLocked = true
                    totalDrag = dx * direction
                    lastX = change.position.x
                    change.consume()
                    onDragStart()
                    onDragUpdate(totalDrag)
                    onPositionUpdate?.invoke(latestPos)
                }
            } else {
                val delta = (change.position.x - lastX) * direction
                lastX = change.position.x
                totalDrag += delta
                latestPos = fingerToPos(change.position.x)
                change.consume()
                onDragUpdate(totalDrag)
                onPositionUpdate?.invoke(latestPos)
            }
        }
    }
}

