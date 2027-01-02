package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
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
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.NavIndicatorStyle
import com.wexpa.liquidglass.GlassTabBar
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

data class AgriNavItem(
    val title: String,
    val serviceCategory: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val testTag: String
)

// Same numbers as the reference design (FloatingBottomBar / GlassNavBar / FloatingTabBar defaults).
private val PILL_INSET = 6.dp
private val TAB_VERTICAL_PADDING = 7.dp
private val TAB_ICON_LABEL_GAP = 2.dp
private val TAB_SPACING = 0.dp
private val BAR_GUTTER = 12.dp
private val GESTURE_BAR_FLOOR = 15.dp
private const val TAB_MAGNIFY_SCALE = 1.15f
private const val PLATTER_BREATHE_SCALE = 1.018f

private val navBarInsets: WindowInsets
    @Composable get() = WindowInsets.navigationBars.union(WindowInsets(bottom = GESTURE_BAR_FLOOR))

/**
 * Floating pill bottom navigation bar - a 1:1 port of the reference app's expanded
 * liquid-glass tab bar (GlassNavBar + FloatingTabBar's ExpandedTabs).
 *
 * Glass: [hazeState] must be a live [HazeState] wired to the page's [dev.chrisbanes.haze.hazeSource]
 * layers (see AgriCropMainScreen). When Liquid Glass is off or unsupported the
 * bar uses Material blur or a flat surface with a flat selection pill.
 *
 * Pill: rests flat under the tabs; while lifted/travelling it is a clear lens
 * ([GlassSelectionPill]) refracting the page, the bar glass and the tab row.
 * Motion physics live in [GlassPillMotion]. A page swipe on [pagerState] feeds
 * the same physics as a direct drag on the bar.
 */
@Composable
fun AgriBottomNav(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    pagerState: PagerState? = null
) {
    val navItems = remember {
        listOf(
            AgriNavItem("Local", "Local Plants", AgriNavIcons.LocalPlantsOutlined, AgriNavIcons.LocalPlantsFilled, "nav_local"),
            AgriNavItem("Imported", "Imported", AgriNavIcons.ImportedPlantsOutlined, AgriNavIcons.ImportedPlantsFilled, "nav_imported"),
            AgriNavItem("Rootstock", "Rootstocks", AgriNavIcons.RootstocksOutlined, AgriNavIcons.RootstocksFilled, "nav_rootstocks"),
            AgriNavItem("Visits", "Site Visit", AgriNavIcons.SiteVisitOutlined, AgriNavIcons.SiteVisitFilled, "nav_site_visit"),
            AgriNavItem("Pruning", "Pruning", AgriNavIcons.PruningOutlined, AgriNavIcons.PruningFilled, "nav_pruning"),
            AgriNavItem("Garden", "Garden Planning", AgriNavIcons.GardenPlanningOutlined, AgriNavIcons.GardenPlanningFilled, "nav_garden_planning")
        )
    }

    val haptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val context = LocalContext.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled
    val glassSpec: AnimationSpec<Float> = if (skipMotion) snap() else NavGlassSpring
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val selectedIndex = remember(selectedCategory) {
        val idx = navItems.indexOfFirst { item ->
            selectedCategory.equals(item.serviceCategory, ignoreCase = true) ||
                    (selectedCategory.equals("Local", ignoreCase = true) && item.serviceCategory.equals("Local Plants", ignoreCase = true)) ||
                    (selectedCategory.equals("Garden", ignoreCase = true) && item.serviceCategory.equals("Garden Planning", ignoreCase = true))
        }
        if (idx >= 0) idx else 0
    }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)

    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val tabShape = remember { RoundedCornerShape(percent = 100) }
    val n = navItems.size

    val isMaterialLook = com.example.ui.theme.MaterialLookPreference.enabled
    val navGlassAreaOn = com.example.ui.theme.LiquidGlassPreference.enabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
        )
    val isPureFlat = !isMaterialLook && !navGlassAreaOn
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val config = LocalLiquidGlassConfig.current
    val navGlassEnabled = config.navBarGlassEnabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.navAndHeaderEnabled &&
        com.example.ui.theme.isRealGlassActive() &&
        !isPureFlat
    val showLabels = true
    val indicatorStyle = DisplayPreferences.navIndicatorStyle
    val resolvedAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val selectedTabColor = if (navGlassEnabled) {
        adaptiveGlassPillAccent(resolvedAccent, isDark || isAmoled)
    } else {
        resolvedAccent
    }
    val selectedLabelColor = selectedTabColor
    val unselectedColor = if (isDark || isAmoled) Color(0xFFF8FAFC) else Color(0xFF0F172A)

    if (navGlassEnabled && indicatorStyle == NavIndicatorStyle.PILL) {
        val navVis = com.example.ui.theme.LocalFontVisibilityLevel.current
        val uniformFontWeight = com.example.ui.theme.boostTextWeight(FontWeight.Medium, navVis)
        val liveGlassSelectedIndex by remember(pagerState, selectedIndex, n) {
            derivedStateOf {
                if (pagerState != null && pagerState.isScrollInProgress) {
                    pagerState.targetPage.coerceIn(0, n - 1)
                } else {
                    selectedIndex
                }
            }
        }
        val tabBarStyle = remember(isDark, isAmoled, resolvedAccent) {
            navGlassTabBarStyle(
                isDark = isDark,
                isAmoled = isAmoled,
                accent = resolvedAccent,
            )
        }
        val labelColors = rememberNavGlassLabelColors(
            accent = resolvedAccent,
            style = tabBarStyle,
            isDark = isDark,
            isAmoled = isAmoled,
        )
        Box(
            modifier = modifier
                .windowInsetsPadding(navBarInsets)
                .padding(horizontal = BAR_GUTTER)
                .padding(bottom = 2.dp)
                .fillMaxWidth()
        ) {
            GlassTabBar(
                itemCount = n,
                selectedIndex = liveGlassSelectedIndex,
                onSelected = { idx ->
                    val safeIdx = idx.coerceIn(0, n - 1)
                    if (safeIdx != currentSelectedIndex) {
                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    }
                    onCategorySelected(navItems[safeIdx].serviceCategory)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(15.dp, pillShape, clip = false),
                style = tabBarStyle,
                motionEnabled = !skipMotion
            ) { index, isSelected ->
                val item = navItems[index]
                val tint = if (isSelected) labelColors.selected else labelColors.unselected
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            role = Role.Tab
                            selected = isSelected
                        }
                        .testTag(item.testTag)
                        .padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    if (showLabels) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                lineHeight = 11.sp,
                                fontWeight = uniformFontWeight,
                                letterSpacing = (-0.3).sp
                            ),
                            color = tint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP)
                        )
                    }
                }
            }
        }
        return
    }

    val navAnimSpeed = com.example.ui.theme.DisplayPreferences.animationSpeed.coerceIn(
        com.example.ui.theme.DisplayPreferences.MIN_ANIMATION_SPEED,
        com.example.ui.theme.DisplayPreferences.MAX_ANIMATION_SPEED
    )
    val stiffnessScale = (
        com.example.ui.theme.DisplayPreferences.motionStyle.stiffnessMultiplier * navAnimSpeed * navAnimSpeed
    ).coerceAtLeast(0.4f)

    // Material 3 Expressive & Pure Flat / AMOLED branches
    val motion = remember { GlassPillMotion(coroutineScope, selectedIndex) }
    motion.reduceMotion = skipMotion
    motion.stiffnessScale = stiffnessScale

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }
    var panelOffsetRaw by remember { mutableFloatStateOf(0f) }
    var panelDragHeld by remember { mutableStateOf(false) }
    LaunchedEffect(panelDragHeld) {
        if (panelDragHeld || panelOffsetRaw == 0f) return@LaunchedEffect
        Animatable(panelOffsetRaw).animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = 1f, stiffness = 300f)
        ) {
            panelOffsetRaw = value
        }
    }
    val panelOffsetPx by remember(density) {
        derivedStateOf {
            val fraction = (panelOffsetRaw / rowSize.width.coerceAtLeast(1).toFloat()).coerceIn(-1f, 1f)
            val sign = if (fraction < 0f) -1f else if (fraction > 0f) 1f else 0f
            with(density) { 4.dp.toPx() * sign * EaseOut.transform(abs(fraction)) }
        }
    }

    val tabSpacingPx = with(density) { TAB_SPACING.toPx() }
    val tabWidthPx = if (rowSize.width > 0) (rowSize.width - tabSpacingPx * (n - 1)) / n else 0f
    val tabStepPx = if (rowSize.width > 0) (rowSize.width + tabSpacingPx) / n else 0f
    motion.stepDp = tabStepPx / density.density

    val rowHeightPx = rowSize.height.toFloat()
    val lensOverhangPx = with(density) { 10.dp.toPx() }
    val pillWidthPx = if (rowSize.width > 0) (tabWidthPx + lensOverhangPx).coerceAtMost(rowSize.width.toFloat()) else 0f
    val restSize = androidx.compose.ui.geometry.Size(pillWidthPx, rowHeightPx)
    val pillGrowPx = with(density) { PILL_GROW_HEIGHT.toPx() }
    val flatLiftedSize = if (navGlassEnabled) {
        androidx.compose.ui.geometry.Size(
            width = restSize.width + pillGrowPx,
            height = restSize.height + pillGrowPx
        )
    } else {
        androidx.compose.ui.geometry.Size(
            width = restSize.width * 1.05f,
            height = restSize.height * 1.05f
        )
    }
    val platterScale = if (skipMotion) 1f else 1f + (PLATTER_BREATHE_SCALE - 1f) * motion.lift.coerceIn(0f, 1f)
    val hoveredIndex by remember(n, selectedIndex) {
        derivedStateOf {
            if (motion.isDraggingNow) {
                motion.position.coerceIn(0f, (n - 1).toFloat()).roundToInt()
            } else {
                selectedIndex
            }
        }
    }
    val pillCenterInRow: (Float) -> androidx.compose.ui.geometry.Offset = { position ->
        val centerX = position * tabStepPx + tabWidthPx / 2f
        val visualX = if (isRtl) rowSize.width - centerX else centerX
        val halfW = pillWidthPx / 2f
        val minCenter = halfW
        val maxCenter = (rowSize.width - halfW).coerceAtLeast(halfW)
        val overshootLimit = if (motion.isDraggingNow) with(density) { 4.dp.toPx() } else 0f
        val clampedX = visualX.coerceIn(minCenter - overshootLimit, maxCenter + overshootLimit)
        androidx.compose.ui.geometry.Offset(clampedX, rowHeightPx / 2f)
    }
    val showPill = tabWidthPx > 0f

    LaunchedEffect(selectedIndex) {
        if (!motion.isFlat && motion.index == selectedIndex) return@LaunchedEffect
        motion.animateTo(selectedIndex)
        lastHapticTab = selectedIndex
    }

    if (pagerState != null) {
        val isPagerDragged by pagerState.interactionSource.collectIsDraggedAsState()
        val currentIsPagerDragged by rememberUpdatedState(isPagerDragged)
        LaunchedEffect(pagerState) {
            var swiping = false
            snapshotFlow {
                PagerDragSnapshot(
                    scrolling = pagerState.isScrollInProgress,
                    page = pagerState.currentPage,
                    offsetFraction = pagerState.currentPageOffsetFraction,
                    dragged = currentIsPagerDragged
                )
            }.collect { snap ->
                val nowSwiping = snap.scrolling && snap.offsetFraction != 0f
                if (nowSwiping && !swiping && snap.dragged) {
                    swiping = true
                    motion.startDrag()
                }
                if (swiping && nowSwiping) {
                    motion.dragTo((snap.page + snap.offsetFraction).coerceIn(0f, (n - 1).toFloat()))
                } else if (swiping) {
                    swiping = false
                    motion.release(snap.page.coerceIn(0, n - 1))
                }
            }
        }
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER)
            .padding(bottom = 2.dp)
            .fillMaxWidth()
            .graphicsLayer {
                translationX = panelOffsetPx
                scaleX = platterScale
                scaleY = platterScale
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CompositionLocalProvider(LocalAppGlassHazeState provides hazeState) {
                val containerModifier = rememberNavBarContainerModifier(
                    pillShape = pillShape,
                    isMaterialLook = isMaterialLook,
                    isPureFlat = isPureFlat,
                    navGlassEnabled = navGlassEnabled,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    hazeState = hazeState
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(containerModifier)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PILL_INSET)
            ) {
                if (indicatorStyle == NavIndicatorStyle.PILL && showPill) {
                    if (navGlassEnabled) {
                        CompositionLocalProvider(LocalAppGlassHazeState provides hazeState) {
                            GlassSelectionPill(
                                motion = motion,
                                fillColor = resolvedAccent,
                                modifier = Modifier
                                    .matchParentSize()
                                    .pillPlacement(
                                        center = { pillCenterInRow(motion.position) },
                                        size = { motion.liveSize(restSize, flatLiftedSize) },
                                    ),
                            )
                        }
                    } else {
                        FlatSelectionPill(
                            color = resolvedAccent,
                            isGlassMode = false,
                            modifier = Modifier
                                .matchParentSize()
                                .pillPlacement(
                                    center = { pillCenterInRow(motion.position) },
                                    size = { motion.liveSize(restSize, flatLiftedSize) },
                                ),
                        )
                    }
                }

                NavTabRow(
                    selectedIndex = selectedIndex,
                    hoveredIndex = hoveredIndex,
                    magnifyLift = if (skipMotion) 0f else motion.lift.coerceIn(0f, 1f),
                    navItems = navItems,
                    tabShape = tabShape,
                    selectedColor = selectedTabColor,
                    selectedLabelColor = selectedLabelColor,
                    unselectedColor = unselectedColor,
                    showLabels = showLabels,
                    indicatorStyle = indicatorStyle,
                    dotColor = resolvedAccent,
                    glassSpec = glassSpec,
                    onRowSize = { rowSize = it },
                    dragModifier = Modifier.pointerInput(n, tabStepPx, rowSize.width, isRtl) {
                        if (tabStepPx <= 0f || rowSize.width <= 0) return@pointerInput
                        fun fingerToPosition(xPx: Float): Float {
                            val logicalX = if (isRtl) rowSize.width - xPx else xPx
                            val rawPos = (logicalX / tabStepPx) - 0.5f
                            return when {
                                rawPos < 0f -> (rawPos * 0.25f).coerceAtLeast(-0.22f)
                                rawPos > (n - 1).toFloat() -> ((n - 1) + (rawPos - (n - 1)) * 0.25f).coerceAtMost((n - 1) + 0.22f)
                                else -> rawPos
                            }
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val pointerId = down.id
                            val touchSlop = viewConfiguration.touchSlop
                            val downPos = fingerToPosition(down.position.x)
                            val touchedTab = downPos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                            val pressedSelectedTab = touchedTab == currentSelectedIndex
                            if (pressedSelectedTab) {
                                motion.beginPress()
                            }

                            var dragStarted = false
                            var latestPos = downPos
                            var lastX = down.position.x
                            var lastEventMs = down.uptimeMillis

                            while (true) {
                                val event = if (!dragStarted) {
                                    val elapsedMs = (lastEventMs - down.uptimeMillis).coerceAtLeast(0L)
                                    val remainingHoldMs = (130L - elapsedMs).coerceAtLeast(1L)
                                    withTimeoutOrNull(remainingHoldMs) { awaitPointerEvent() }
                                } else {
                                    awaitPointerEvent()
                                }

                                if (event == null) {
                                    dragStarted = true
                                    panelDragHeld = true
                                    panelOffsetRaw = 0f
                                    motion.startDrag()
                                    motion.dragTo(latestPos)
                                    lastHapticTab = latestPos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    continue
                                }

                                val change = event.changes.firstOrNull { it.id == pointerId }
                                if (change == null) {
                                    panelDragHeld = false
                                    if (dragStarted) {
                                        motion.release(currentSelectedIndex)
                                    } else if (pressedSelectedTab) {
                                        motion.endPress()
                                    }
                                    break
                                }

                                if (!change.pressed) {
                                    panelDragHeld = false
                                    if (dragStarted) {
                                        val newIndex = latestPos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                                        motion.release(newIndex)
                                        if (newIndex != currentSelectedIndex) {
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                            onCategorySelected(navItems[newIndex].serviceCategory)
                                        }
                                    } else {
                                        if (pressedSelectedTab) {
                                            motion.endPress()
                                        }
                                        motion.animateTo(touchedTab)
                                        if (touchedTab != currentSelectedIndex) {
                                            lastHapticTab = touchedTab
                                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                        }
                                        onCategorySelected(navItems[touchedTab].serviceCategory)
                                    }
                                    break
                                }

                                if (change.isConsumed) {
                                    panelDragHeld = false
                                    if (dragStarted) {
                                        motion.release(currentSelectedIndex)
                                    } else if (pressedSelectedTab) {
                                        motion.endPress()
                                    }
                                    break
                                }

                                lastEventMs = change.uptimeMillis
                                if (!dragStarted) {
                                    val dx = change.position.x - down.position.x
                                    latestPos = fingerToPosition(change.position.x)
                                    if (abs(dx) > touchSlop * 0.55f) {
                                        dragStarted = true
                                        panelDragHeld = true
                                        panelOffsetRaw = 0f
                                        lastX = change.position.x
                                        change.consume()
                                        motion.startDrag()
                                        motion.dragTo(latestPos)
                                        lastHapticTab = latestPos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                                    }
                                } else {
                                    val deltaX = change.position.x - lastX
                                    lastX = change.position.x
                                    change.consume()
                                    panelOffsetRaw += deltaX
                                    latestPos = fingerToPosition(change.position.x)
                                    motion.dragTo(latestPos)

                                    val approximateTab = latestPos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                                    if (approximateTab != lastHapticTab) {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        lastHapticTab = approximateTab
                                    }
                                }
                            }
                        }
                    },
                    onTabClick = { index, item ->
                        motion.animateTo(index)
                        if (index != currentSelectedIndex) {
                            lastHapticTab = index
                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        }
                        onCategorySelected(item.serviceCategory)
                    }
                )
            }
        }
    }
}

/**
 * Shared 3-mode outer floating bar container surface (Material 3 Soft Blur, Pure Flat / AMOLED,
 * Real Liquid Glass via navLiquidGlass, and HazeMaterials fallback). Kept 100% identical to the
 * original Classic Floating Pill surface tokens and alphas so all 3 nav bar styles match seamlessly.
 */
@Composable
private fun rememberNavBarContainerModifier(
    pillShape: RoundedCornerShape,
    isMaterialLook: Boolean,
    isPureFlat: Boolean,
    navGlassEnabled: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    hazeState: HazeState
): Modifier = Modifier
    .clip(pillShape)
    .then(
        if (isMaterialLook) {
            val supportsBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
            val navBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = if (isDark) 0.35f else 0.45f
            )
            if (supportsBlur) {
                val navBgColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                    alpha = if (isDark) 0.68f else 0.76f
                )
                val navTintColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                    alpha = if (isDark) 0.58f else 0.65f
                )
                val navBlurStyle = remember(navBgColor, navTintColor) {
                    HazeBlurStyle {
                        backgroundColor(navBgColor)
                        blurRadius(20.dp)
                        colorEffects(listOf(HazeColorEffect.tint(navTintColor)))
                        noiseFactor(0.02f)
                    }
                }
                Modifier
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = navBlurStyle
                    )
                    .border(0.75.dp, navBorderColor, pillShape)
            } else {
                Modifier
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                            alpha = if (isDark) 0.72f else 0.78f
                        ),
                        pillShape
                    )
                    .border(0.75.dp, navBorderColor, pillShape)
            }
        } else if (navGlassEnabled) {
            Modifier.liquidGlassNav(
                shape = pillShape,
                allowOverlayGlass = true
            )
        } else {
            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Modifier
                .background(flatNavBg, pillShape)
                .border(0.75.dp, flatNavBorder, pillShape)
        }
    )

private data class PagerDragSnapshot(
    val scrolling: Boolean,
    val page: Int,
    val offsetFraction: Float,
    val dragged: Boolean,
)

/** Equal-weight tab row used by Material 3 Expressive and Pure Flat / AMOLED modes. */
@Composable
private fun NavTabRow(
    selectedIndex: Int,
    hoveredIndex: Int = selectedIndex,
    magnifyLift: Float = 0f,
    navItems: List<AgriNavItem>,
    tabShape: androidx.compose.ui.graphics.Shape,
    selectedColor: Color,
    selectedLabelColor: Color = selectedColor,
    unselectedColor: Color,
    showLabels: Boolean,
    indicatorStyle: NavIndicatorStyle,
    dotColor: Color,
    glassSpec: AnimationSpec<Float>,
    onRowSize: (IntSize) -> Unit,
    dragModifier: Modifier,
    onTabClick: (Int, AgriNavItem) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(TAB_SPACING),
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .onSizeChanged(onRowSize)
            .then(dragModifier)
    ) {
        navItems.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val isHovered = index == hoveredIndex
            val iconTint = if (isHovered) selectedColor else unselectedColor
            val labelTint = if (isHovered) selectedLabelColor else unselectedColor
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.05f else 1f,
                animationSpec = glassSpec,
                label = "navTabScale"
            )
            val popScale = rememberSelectionBounce(isSelected)
            val lensMagnify = if (isHovered && magnifyLift > 0.01f) {
                1f + (TAB_MAGNIFY_SCALE - 1f) * magnifyLift
            } else {
                1f
            }
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = lensMagnify
                        scaleY = lensMagnify
                    }
                    .semantics(mergeDescendants = true) {
                        role = Role.Tab
                        selected = isSelected
                        onClick {
                            onTabClick(index, item)
                            true
                        }
                    }
                    .testTag(item.testTag)
                    .clip(tabShape)
                    .padding(vertical = TAB_VERTICAL_PADDING)
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        val baseScale = when {
                            magnifyLift > 0.01f -> 1f
                            isSelected -> iconScale * popScale.value
                            else -> 1f
                        }
                        scaleX = baseScale
                        scaleY = baseScale
                    }
                ) {
                    Icon(
                        imageVector = if (isHovered) item.selectedIcon else item.icon,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (showLabels) {
                    val navVis = com.example.ui.theme.LocalFontVisibilityLevel.current
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            fontWeight = com.example.ui.theme.boostTextWeight(
                                if (isHovered) FontWeight.SemiBold else FontWeight.Medium,
                                navVis
                            ),
                            letterSpacing = (-0.3).sp
                        ),
                        color = labelTint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP)
                    )
                }
                if (indicatorStyle == NavIndicatorStyle.DOT) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) dotColor else Color.Transparent)
                    )
                }
            }
        }
    }
}


