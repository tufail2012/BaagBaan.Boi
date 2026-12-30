package com.example.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.NavBarStyle
import com.example.ui.theme.NavIndicatorStyle
import com.example.ui.theme.getContrastingOnColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import com.slaviboy.liquidglass.backdrop.LiquidGlassBackdrop
import com.slaviboy.liquidglass.config.GlassColorScheme
import com.slaviboy.liquidglass.config.LiquidGlassSettings as SlaviboyGlassSettings
import com.slaviboy.liquidglass.tabbar.LiquidGlassTabBar
import com.slaviboy.liquidglass.tabbar.LiquidGlassTabBarDefaults
import com.slaviboy.liquidglass.tabbar.LiquidGlassTabItem
import com.slaviboy.liquidglass.tabbar.TabBarMinimizeBehavior
import com.slaviboy.liquidglass.tabbar.rememberLiquidGlassTabBarState
import io.github.zainbits.cohesion.GlassBackdrop
import io.github.zainbits.cohesion.GlassStyle
import io.github.zainbits.meniscus.MeniscusGlass
import io.github.zainbits.meniscus.MeniscusNavBar
import io.github.zainbits.meniscus.MeniscusNavBarDefaults
import io.github.zainbits.meniscus.MeniscusNavItem
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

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
 * Glass: [glassBackdrop] must be a vendored LayerBackdrop recorded from the
 * page (see AgriCropMainScreen). When it is null or glass is unsupported the
 * bar falls back to the Haze material with a flat selection pill.
 *
 * Pill: rests flat under the tabs; while lifted/travelling it is a clear lens
 * ([GlassSelectionPill]) refracting the page, the bar glass and the tab row.
 * Motion physics live in [GlassPillMotion]. A page swipe on [pagerState] feeds
 * the same physics as a direct drag on the bar.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun AgriBottomNav(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    pagerState: PagerState? = null,
    glassBackdrop: Backdrop? = null,
    meniscusGlassBackdrop: Any? = null,
    prismBackdrop: Any? = null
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
    val container = MaterialTheme.colorScheme.surface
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
        !isMaterialLook &&
        !isPureFlat
    val showLabels = true
    val indicatorStyle = DisplayPreferences.navIndicatorStyle
    val navBarStyle = DisplayPreferences.navBarStyle
    val resolvedAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val useFlatColors = isMaterialLook || isPureFlat || !navGlassEnabled
    val contentColor = if (useFlatColors) MaterialTheme.colorScheme.onSurface else glassContentColor()
    val pillActiveAccent = adaptiveGlassPillAccent(
        accent = resolvedAccent,
        isDarkOrAmoled = isDark || isAmoled
    )
    val useGlass = navGlassEnabled && glassBackdrop != null && isGlassSupported()
    val selectedTabColor = resolvedAccent
    val selectedLabelColor = resolvedAccent
    val unselectedColor = if (isDark || isAmoled) Color.White else Color.Black
    val indicatorColor = resolvedAccent

    val navAnimSpeed = com.example.ui.theme.DisplayPreferences.animationSpeed.coerceIn(
        com.example.ui.theme.DisplayPreferences.MIN_ANIMATION_SPEED,
        com.example.ui.theme.DisplayPreferences.MAX_ANIMATION_SPEED
    )
    val stiffnessScale = (
        com.example.ui.theme.DisplayPreferences.motionStyle.stiffnessMultiplier * navAnimSpeed * navAnimSpeed
    ).coerceAtLeast(0.4f)

    val containerModifier = rememberNavBarContainerModifier(
        pillShape = pillShape,
        isMaterialLook = isMaterialLook,
        isPureFlat = isPureFlat,
        navGlassEnabled = navGlassEnabled,
        useGlass = useGlass,
        isDark = isDark,
        isAmoled = isAmoled,
        containerColor = container,
        hazeState = hazeState,
        glassBackdrop = glassBackdrop
    )

    when (navBarStyle) {
        NavBarStyle.EXPRESSIVE_EXPAND -> {
            ExpressiveExpandNavBar(
                navItems = navItems,
                selectedIndex = selectedIndex,
                currentSelectedIndex = currentSelectedIndex,
                pillShape = pillShape,
                tabShape = tabShape,
                containerModifier = containerModifier,
                resolvedAccent = resolvedAccent,
                pillActiveAccent = pillActiveAccent,
                useFlatColors = useFlatColors,
                useGlass = useGlass,
                isDark = isDark,
                isAmoled = isAmoled,
                unselectedColor = unselectedColor,
                skipMotion = skipMotion,
                stiffnessScale = stiffnessScale,
                isRtl = isRtl,
                haptics = haptics,
                onCategorySelected = onCategorySelected,
                modifier = modifier
            )
            return
        }
        NavBarStyle.LIQUID_MORPH -> {
            LiquidMorphNavBar(
                navItems = navItems,
                selectedIndex = selectedIndex,
                currentSelectedIndex = currentSelectedIndex,
                pillShape = pillShape,
                tabShape = tabShape,
                containerModifier = containerModifier,
                resolvedAccent = resolvedAccent,
                pillActiveAccent = pillActiveAccent,
                selectedColor = selectedTabColor,
                selectedLabelColor = selectedLabelColor,
                unselectedColor = unselectedColor,
                showLabels = showLabels,
                useGlass = useGlass,
                isMaterialLook = isMaterialLook,
                isDark = isDark,
                isAmoled = isAmoled,
                skipMotion = skipMotion,
                stiffnessScale = stiffnessScale,
                isRtl = isRtl,
                pagerState = pagerState,
                haptics = haptics,
                onCategorySelected = onCategorySelected,
                modifier = modifier
            )
            return
        }
        NavBarStyle.MENISCUS -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                MeniscusAgriBottomNav(
                    navItems = navItems,
                    selectedIndex = selectedIndex,
                    currentSelectedIndex = currentSelectedIndex,
                    resolvedAccent = resolvedAccent,
                    unselectedColor = unselectedColor,
                    showLabels = showLabels,
                    useGlass = navGlassEnabled && meniscusGlassBackdrop != null && isGlassSupported(),
                    isMaterialLook = isMaterialLook,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    meniscusGlassBackdrop = meniscusGlassBackdrop,
                    haptics = haptics,
                    onCategorySelected = onCategorySelected,
                    modifier = modifier
                )
                return
            }
        }
        NavBarStyle.PRISM_GLASS -> {
            PrismGlassAgriBottomNav(
                navItems = navItems,
                selectedIndex = selectedIndex,
                currentSelectedIndex = currentSelectedIndex,
                resolvedAccent = resolvedAccent,
                unselectedColor = unselectedColor,
                showLabels = showLabels,
                useGlass = navGlassEnabled && prismBackdrop is LiquidGlassBackdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                prismBackdrop = prismBackdrop,
                pagerState = pagerState,
                haptics = haptics,
                onCategorySelected = onCategorySelected,
                modifier = modifier
            )
            return
        }
        NavBarStyle.CLASSIC_PILL -> Unit
    }

    // --- Pill geometry (reference ExpandedTabs — Classic Pill untouched) ------------
    val motion = remember { GlassPillMotion(coroutineScope, selectedIndex) }
    motion.reduceMotion = skipMotion
    motion.stiffnessScale = stiffnessScale
    val barGlass = rememberLayerBackdrop()
    val tabRow = rememberLayerBackdrop()

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }
    var isNavPressed by remember { mutableStateOf(false) }
    var isNavDragging by remember { mutableStateOf(false) }
    val isLensActive = (isNavPressed || isNavDragging) && !skipMotion && !isPureFlat
    val lensProgress = remember { Animatable(0f) }
    val pressGlowProgress = remember { Animatable(0f) }
    LaunchedEffect(isLensActive, skipMotion) {
        if (skipMotion || isPureFlat) {
            lensProgress.snapTo(0f)
            pressGlowProgress.snapTo(0f)
        } else {
            launch {
                lensProgress.animateTo(
                    targetValue = if (isLensActive) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f, visibilityThreshold = 0.001f)
                )
            }
            launch {
                pressGlowProgress.animateTo(
                    targetValue = if (isLensActive) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 360f, visibilityThreshold = 0.001f)
                )
            }
        }
    }
    val hoveredTabIndex by remember(selectedIndex, n) {
        derivedStateOf {
            if (isNavPressed || isNavDragging) {
                motion.position.coerceIn(0f, (n - 1).toFloat()).roundToInt()
            } else {
                selectedIndex
            }
        }
    }
    val panelOffsetAnim = remember { Animatable(0f) }
    val interactiveHighlight = remember(coroutineScope) { LiquidInteractiveHighlight(coroutineScope) }
    val panelOffsetPx by remember(density) {
        derivedStateOf {
            val fraction = (panelOffsetAnim.value / rowSize.width.coerceAtLeast(1).toFloat()).coerceIn(-1f, 1f)
            with(density) { 4.dp.toPx() * sign(fraction) * EaseOut.transform(abs(fraction)) }
        }
    }

    val tabSpacingPx = with(density) { TAB_SPACING.toPx() }
    val tabWidthPx = if (rowSize.width > 0) (rowSize.width - tabSpacingPx * (n - 1)) / n else 0f
    val tabStepPx = if (rowSize.width > 0) (rowSize.width + tabSpacingPx) / n else 0f
    motion.stepDp = tabStepPx / density.density

    val padPx = with(density) { PILL_INSET.toPx() }
    val rowHeightPx = rowSize.height.toFloat()
    val restSize = Size(tabWidthPx, rowHeightPx)
    val liftedHeightPx = rowHeightPx + padPx * 2 + with(density) { PILL_GROW_HEIGHT.toPx() }
    val liftedSize = if (rowHeightPx > 0f) {
        Size(liftedHeightPx * tabWidthPx / rowHeightPx, liftedHeightPx)
    } else {
        restSize
    }
    // Subtle 1.07x scale boost for the adaptive resting pill while travelling in non-lens modes.
    val flatLiftedSize = Size(restSize.width * 1.07f, restSize.height * 1.07f)
    val pillCenterInRow: (Float) -> Offset = { position ->
        val x = position * tabStepPx + tabWidthPx / 2f
        Offset(if (isRtl) rowSize.width - x else x, rowHeightPx / 2f)
    }
    val showPill = tabWidthPx > 0f

    // External selection (tap on a tab, or deep-link) that isn't already where
    // the pill's drag/travel has it - lift and travel there.
    LaunchedEffect(selectedIndex) {
        if (!motion.isFlat && motion.index == selectedIndex) return@LaunchedEffect
        motion.animateTo(selectedIndex)
        lastHapticTab = selectedIndex
    }

    // A manual finger swipe on the pager drives the exact same physics as a direct
    // pill drag. Programmatic animateScrollToPage() from tapping a tab MUST NOT
    // call startDrag(), otherwise it cancels the tap's liquid droplet lift/stretch.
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

    // Unclipped outer box: the lifted pill stands past the bar's edges, so it is
    // drawn here, over the bar, rather than inside the bar's clip.
    Box(
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER)
            .padding(bottom = 2.dp)
            .fillMaxWidth()
            .graphicsLayer {
                translationX = panelOffsetPx
                val breathe = if (skipMotion || isPureFlat) 1f else 1f + (PLATTER_BREATHE_SCALE - 1f) * lensProgress.value
                scaleX = breathe
                scaleY = breathe
            }
    ) {
        // The bar's glass is exported for the lens to refract.
        CompositionLocalProvider(LocalNavGlassExport provides barGlass) {
            Box(
                modifier = containerModifier
                    .drawWithContent {
                        drawContent()
                        val glowP = pressGlowProgress.value
                        if (useGlass && glowP > 0.005f && size.width > 0f && size.height > 0f) {
                            val pillX = (pillCenterInRow(motion.position).x + padPx).coerceIn(0f, size.width)
                            val center = Offset(pillX, size.height * 0.5f)
                            val radius = size.height * 1.35f
                            val isDarkOrAmoled = isDark || isAmoled
                            val peakAlpha = (if (isDarkOrAmoled) 0.25f else 0.18f) * glowP
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = peakAlpha),
                                        Color.White.copy(alpha = peakAlpha * 0.35f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = radius
                                ),
                                radius = radius,
                                center = center,
                                blendMode = if (isDarkOrAmoled) BlendMode.Screen else BlendMode.SrcOver
                            )
                        }
                    }
                    .padding(PILL_INSET)
            ) {
                if (indicatorStyle == NavIndicatorStyle.PILL && showPill && (!useGlass || motion.isFlat)) {
                    FlatSelectionPill(
                        color = resolvedAccent,
                        isGlassMode = useGlass,
                        modifier = Modifier
                            .matchParentSize()
                            .pillPlacement(
                                center = { pillCenterInRow(motion.position) },
                                size = { motion.liveSize(restSize, flatLiftedSize) },
                            ),
                    )
                }

                NavTabRow(
                    selectedIndex = selectedIndex,
                    hoveredIndex = hoveredTabIndex,
                    lensPosition = { motion.position },
                    lensProgress = { lensProgress.value },
                    navItems = navItems,
                    useGlass = useGlass,
                    tabRow = tabRow,
                    tabShape = tabShape,
                    selectedColor = selectedTabColor,
                    selectedLabelColor = selectedLabelColor,
                    unselectedColor = unselectedColor,
                    showLabels = showLabels,
                    indicatorStyle = indicatorStyle,
                    dotColor = resolvedAccent,
                    glassSpec = glassSpec,
                    onRowSize = { rowSize = it },
                    dragModifier = Modifier
                        .pointerInput(motion) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                isNavPressed = true
                                motion.beginPress()
                                waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                isNavPressed = false
                                motion.endPress()
                            }
                        }
                        .pointerInput(n, tabStepPx, currentSelectedIndex, isRtl) {
                            if (tabStepPx <= 0f) return@pointerInput

                            // In tab order, whichever way the row runs.
                            val direction = if (isRtl) -1f else 1f
                            var totalDrag = 0f
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    totalDrag = 0f
                                    isNavDragging = true
                                    coroutineScope.launch { panelOffsetAnim.snapTo(0f) }
                                    motion.startDrag()
                                },
                                onDragCancel = {
                                    isNavDragging = false
                                    coroutineScope.launch {
                                        panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                    }
                                    motion.release(currentSelectedIndex)
                                },
                                onDragEnd = {
                                    isNavDragging = false
                                    coroutineScope.launch {
                                        panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                    }
                                    val ratio = totalDrag / tabStepPx
                                    val shift = if (abs(ratio) > 0.30f) {
                                        ratio.roundToInt()
                                    } else {
                                        0
                                    }
                                    val newIndex = (currentSelectedIndex + shift).coerceIn(0, n - 1)
                                    motion.release(newIndex)
                                    if (newIndex != currentSelectedIndex) {
                                        onCategorySelected(navItems[newIndex].serviceCategory)
                                    }
                                },
                                onHorizontalDrag = { _, delta ->
                                    totalDrag += delta * direction
                                    coroutineScope.launch { panelOffsetAnim.snapTo(panelOffsetAnim.value + delta) }
                                    val dragOffset = when {
                                        totalDrag > 0 && currentSelectedIndex == n - 1 -> totalDrag * 0.25f
                                        totalDrag < 0 && currentSelectedIndex == 0 -> totalDrag * 0.25f
                                        else -> totalDrag
                                    }
                                    val livePos = (currentSelectedIndex + dragOffset / tabStepPx)
                                        .coerceIn(-0.22f, (n - 1) + 0.22f)
                                    motion.dragTo(livePos)

                                    val approximateTab = livePos
                                        .coerceIn(0f, (n - 1).toFloat())
                                        .roundToInt()
                                    if (approximateTab != lastHapticTab) {
                                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                        lastHapticTab = approximateTab
                                    }
                                }
                            )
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

        if (indicatorStyle == NavIndicatorStyle.PILL && useGlass && glassBackdrop != null && showPill && !motion.isFlat) {
            GlassSelectionPill(
                motion = motion,
                fillColor = indicatorColor,
                page = glassBackdrop,
                barGlass = barGlass,
                tabRow = tabRow,
                modifier = Modifier
                    .matchParentSize()
                    .pillPlacement(
                        center = { pillCenterInRow(motion.position) + Offset(padPx, padPx) },
                        size = { motion.liveSize(restSize, liftedSize) },
                    ),
            )
        }
    }
}

/**
 * Shared 3-mode outer floating bar container surface (Material 3 Soft Blur, Pure Flat / AMOLED,
 * Real Liquid Glass via navLiquidGlass, and HazeMaterials fallback). Kept 100% identical to the
 * original Classic Floating Pill surface tokens and alphas so all 3 nav bar styles match seamlessly.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun rememberNavBarContainerModifier(
    pillShape: RoundedCornerShape,
    isMaterialLook: Boolean,
    isPureFlat: Boolean,
    navGlassEnabled: Boolean,
    useGlass: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    containerColor: Color,
    hazeState: HazeState,
    glassBackdrop: Backdrop?
): Modifier = Modifier
    .clip(pillShape)
    .then(
        if (isMaterialLook) {
            val supportsBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
            val navBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = if (isDark) 0.35f else 0.45f
            )
            if (supportsBlur) {
                Modifier
                    .hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                alpha = if (isDark) 0.68f else 0.76f
                            ),
                            blurRadius = 20.dp,
                            tints = listOf(
                                HazeTint(
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                        alpha = if (isDark) 0.58f else 0.65f
                                    )
                                )
                            ),
                            noiseFactor = 0.02f
                        )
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
        } else if (isPureFlat) {
            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Modifier
                .background(flatNavBg, pillShape)
                .border(0.75.dp, flatNavBorder, pillShape)
        } else if (!navGlassEnabled) {
            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Modifier
                .background(flatNavBg, pillShape)
                .border(0.75.dp, flatNavBorder, pillShape)
        } else if (useGlass && glassBackdrop != null) {
            Modifier.navLiquidGlass(
                shape = pillShape,
                backdrop = glassBackdrop,
                maxSurfaceOpacity = 0.40f
            )
        } else {
            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Modifier
                .background(flatNavBg, pillShape)
                .border(0.75.dp, flatNavBorder, pillShape)
        }
    )

/**
 * Style B — Expressive Expand: Active tab expands horizontally with icon + label inside an
 * accent-tinted glass capsule while pushing neighboring icon-only tabs elastically.
 */
@Composable
private fun ExpressiveExpandNavBar(
    navItems: List<AgriNavItem>,
    selectedIndex: Int,
    currentSelectedIndex: Int,
    pillShape: RoundedCornerShape,
    tabShape: RoundedCornerShape,
    containerModifier: Modifier,
    resolvedAccent: Color,
    pillActiveAccent: Color,
    useFlatColors: Boolean,
    useGlass: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    unselectedColor: Color,
    skipMotion: Boolean,
    stiffnessScale: Float,
    isRtl: Boolean,
    haptics: com.example.ui.haptics.Haptics,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val n = navItems.size
    val isDarkOrAmoled = isDark || isAmoled
    val capsuleShape = remember { RoundedCornerShape(percent = 50) }
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }
    val tabStepPx = if (rowSize.width > 0) rowSize.width.toFloat() / n else 0f
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val panelOffsetAnim = remember { Animatable(0f) }
    val interactiveHighlight = remember(coroutineScope) { LiquidInteractiveHighlight(coroutineScope) }
    val panelOffsetPx by remember(density) {
        derivedStateOf {
            val fraction = (panelOffsetAnim.value / rowSize.width.coerceAtLeast(1).toFloat()).coerceIn(-1f, 1f)
            with(density) { 4.dp.toPx() * sign(fraction) * EaseOut.transform(abs(fraction)) }
        }
    }

    val activeFill = if (useGlass) {
        val config = LocalLiquidGlassConfig.current
        config.selectionPillColor.copy(alpha = config.selectionPillOpacity.coerceIn(0f, 1f))
    } else if (isDarkOrAmoled) {
        resolvedAccent.copy(alpha = 0.22f)
    } else {
        resolvedAccent.copy(alpha = 0.14f)
    }
    val activeBorder = if (useGlass) {
        Color.White.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.40f)
    } else if (isDarkOrAmoled) {
        resolvedAccent.copy(alpha = 0.48f)
    } else {
        resolvedAccent.copy(alpha = 0.34f)
    }
    val activeTint = if (useFlatColors && !isDarkOrAmoled) resolvedAccent else pillActiveAccent
    val navVis = com.example.ui.theme.LocalFontVisibilityLevel.current
    val weightSpec: AnimationSpec<Float> = if (skipMotion) {
        snap()
    } else {
        spring(dampingRatio = 0.72f, stiffness = (380f * stiffnessScale).coerceIn(180f, 1200f))
    }

    LaunchedEffect(selectedIndex) {
        lastHapticTab = selectedIndex
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER)
            .padding(bottom = 2.dp)
            .fillMaxWidth()
            .graphicsLayer { translationX = panelOffsetPx }
    ) {
        Box(
            modifier = containerModifier
                .then(interactiveHighlight.passiveGestureModifier(useGlass))
                .then(interactiveHighlight.drawModifier(isDark = isDarkOrAmoled, enabled = useGlass))
                .padding(PILL_INSET)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { rowSize = it }
                    .pointerInput(n, tabStepPx, currentSelectedIndex, isRtl) {
                        if (tabStepPx <= 0f) return@pointerInput
                        val direction = if (isRtl) -1f else 1f
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                coroutineScope.launch { panelOffsetAnim.snapTo(0f) }
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                }
                            },
                            onDragEnd = {
                                coroutineScope.launch {
                                    panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                }
                                val ratio = totalDrag / tabStepPx
                                val shift = when {
                                    ratio > 0.35f -> maxOf(1, ratio.roundToInt())
                                    ratio < -0.35f -> minOf(-1, ratio.roundToInt())
                                    else -> 0
                                }
                                val newIndex = (currentSelectedIndex + shift).coerceIn(0, n - 1)
                                if (newIndex != currentSelectedIndex) {
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    onCategorySelected(navItems[newIndex].serviceCategory)
                                }
                            },
                            onHorizontalDrag = { _, delta ->
                                totalDrag += delta * direction
                                coroutineScope.launch { panelOffsetAnim.snapTo(panelOffsetAnim.value + delta) }
                                val approximateTab = (currentSelectedIndex + totalDrag / tabStepPx)
                                    .coerceIn(0f, (n - 1).toFloat())
                                    .roundToInt()
                                if (approximateTab != lastHapticTab) {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    lastHapticTab = approximateTab
                                }
                            }
                        )
                    }
            ) {
                navItems.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val tabWeight by animateFloatAsState(
                        targetValue = if (isSelected) 2.35f else 0.85f,
                        animationSpec = weightSpec,
                        label = "expressiveTabWeight_$index"
                    )
                    val popScale = rememberSelectionBounce(isSelected)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(tabWeight.coerceAtLeast(0.5f))
                            .testTag(item.testTag)
                            .clip(if (isSelected) capsuleShape else tabShape)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(activeFill, capsuleShape)
                                        .drawBehind {
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.White.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.38f),
                                                        Color.Transparent
                                                    )
                                                ),
                                                cornerRadius = CornerRadius(size.height * 0.5f, size.height * 0.5f)
                                            )
                                        }
                                        .border(1.dp, activeBorder, capsuleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(
                                onClick = {
                                    if (index != currentSelectedIndex) {
                                        lastHapticTab = index
                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    }
                                    onCategorySelected(item.serviceCategory)
                                },
                                indication = LocalIndication.current,
                                interactionSource = remember { MutableInteractionSource() }
                            )
                            .padding(
                                vertical = 10.dp,
                                horizontal = if (isSelected) 10.dp else 4.dp
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    val s = if (isSelected) popScale.value else 1f
                                    scaleX = s
                                    scaleY = s
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                                    contentDescription = item.title,
                                    tint = if (isSelected) activeTint else unselectedColor,
                                    modifier = Modifier.size(if (isSelected) 21.dp else 22.dp)
                                )
                            }
                            AnimatedVisibility(
                                visible = isSelected,
                                enter = if (skipMotion) {
                                    fadeIn(snap()) + expandHorizontally(snap(), expandFrom = Alignment.Start)
                                } else {
                                    fadeIn(tween(150)) + expandHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = (420f * stiffnessScale).coerceIn(200f, 1200f)
                                        ),
                                        expandFrom = Alignment.Start
                                    )
                                },
                                exit = if (skipMotion) {
                                    fadeOut(snap()) + shrinkHorizontally(snap(), shrinkTowards = Alignment.Start)
                                } else {
                                    fadeOut(tween(100)) + shrinkHorizontally(
                                        animationSpec = tween(140),
                                        shrinkTowards = Alignment.Start
                                    )
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 12.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = com.example.ui.theme.boostTextWeight(
                                                FontWeight.SemiBold,
                                                navVis
                                            )
                                        ),
                                        color = activeTint,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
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

/**
 * Style C — Liquid Morph: 120fps zero-recomposition draw-phase split-spring liquid droplet
 * indicator with volume-conserving stretch squash and squash-and-bounce icon reveal.
 */
@Composable
private fun LiquidMorphNavBar(
    navItems: List<AgriNavItem>,
    selectedIndex: Int,
    currentSelectedIndex: Int,
    pillShape: RoundedCornerShape,
    tabShape: RoundedCornerShape,
    containerModifier: Modifier,
    resolvedAccent: Color,
    pillActiveAccent: Color,
    selectedColor: Color,
    selectedLabelColor: Color,
    unselectedColor: Color,
    showLabels: Boolean,
    useGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    skipMotion: Boolean,
    stiffnessScale: Float,
    isRtl: Boolean,
    pagerState: PagerState?,
    haptics: com.example.ui.haptics.Haptics,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val n = navItems.size
    val isDarkOrAmoled = isDark || isAmoled
    val coroutineScope = rememberCoroutineScope()
    val leadingEdge = remember { Animatable(selectedIndex.toFloat()) }
    val trailingEdge = remember { Animatable((selectedIndex + 1).toFloat()) }
    var prevIndex by remember { mutableIntStateOf(selectedIndex) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    val tabStepPx = if (rowSize.width > 0) rowSize.width.toFloat() / n else 0f

    val fastSpec: AnimationSpec<Float> = if (skipMotion) {
        snap()
    } else {
        spring(dampingRatio = 0.72f, stiffness = (620f * stiffnessScale).coerceIn(260f, 1600f))
    }
    val slowSpec: AnimationSpec<Float> = if (skipMotion) {
        snap()
    } else {
        spring(dampingRatio = 0.78f, stiffness = (270f * stiffnessScale).coerceIn(140f, 900f))
    }

    fun settleTo(targetIndex: Int) {
        val targetLead = targetIndex.toFloat()
        val targetTrail = (targetIndex + 1).toFloat()
        val movingForward = targetIndex > prevIndex
        val movingBackward = targetIndex < prevIndex
        prevIndex = targetIndex
        coroutineScope.launch {
            if (skipMotion) {
                leadingEdge.snapTo(targetLead)
            } else {
                val spec = when {
                    movingBackward -> fastSpec
                    movingForward -> slowSpec
                    else -> fastSpec
                }
                leadingEdge.animateTo(targetLead, spec)
            }
        }
        coroutineScope.launch {
            if (skipMotion) {
                trailingEdge.snapTo(targetTrail)
            } else {
                val spec = when {
                    movingForward -> fastSpec
                    movingBackward -> slowSpec
                    else -> fastSpec
                }
                trailingEdge.animateTo(targetTrail, spec)
            }
        }
    }

    LaunchedEffect(selectedIndex) {
        lastHapticTab = selectedIndex
        settleTo(selectedIndex)
    }

    // Sync live finger swipes from HorizontalPager into the droplet edges.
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
                }
                if (swiping && nowSwiping) {
                    val pos = (snap.page + snap.offsetFraction).coerceIn(0f, (n - 1).toFloat())
                    leadingEdge.snapTo(pos)
                    trailingEdge.snapTo(pos + 1f)
                } else if (swiping) {
                    swiping = false
                    settleTo(snap.page.coerceIn(0, n - 1))
                }
            }
        }
    }

    val dropletFill = if (useGlass) {
        val config = LocalLiquidGlassConfig.current
        config.selectionPillColor.copy(alpha = config.selectionPillOpacity.coerceIn(0f, 1f))
    } else if (isMaterialLook) {
        resolvedAccent.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.16f)
    } else {
        resolvedAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f)
    }
    val dropletBorder = if (useGlass || isMaterialLook) {
        Color.White.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.45f)
    } else {
        resolvedAccent.copy(alpha = 0.35f)
    }
    val navVis = com.example.ui.theme.LocalFontVisibilityLevel.current
    val density = LocalDensity.current
    val liftYPx = with(density) { (-1.5).dp.toPx() }
    val panelOffsetAnim = remember { Animatable(0f) }
    val interactiveHighlight = remember(coroutineScope) { LiquidInteractiveHighlight(coroutineScope) }
    val panelOffsetPx by remember(density) {
        derivedStateOf {
            val fraction = (panelOffsetAnim.value / rowSize.width.coerceAtLeast(1).toFloat()).coerceIn(-1f, 1f)
            with(density) { 4.dp.toPx() * sign(fraction) * EaseOut.transform(abs(fraction)) }
        }
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER)
            .padding(bottom = 2.dp)
            .fillMaxWidth()
            .graphicsLayer { translationX = panelOffsetPx }
    ) {
        Box(
            modifier = containerModifier
                .then(interactiveHighlight.passiveGestureModifier(useGlass))
                .then(interactiveHighlight.drawModifier(isDark = isDarkOrAmoled, enabled = useGlass))
                .padding(PILL_INSET)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(TAB_SPACING),
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { rowSize = it }
                    .drawBehind {
                        // Read Animatable edge values strictly inside drawBehind for zero recompositions.
                        val step = size.width / n.toFloat()
                        if (step <= 0f || size.height <= 0f) return@drawBehind
                        val leadVal = leadingEdge.value
                        val trailVal = trailingEdge.value
                        val minEdge = minOf(leadVal, trailVal)
                        val maxEdge = maxOf(leadVal, trailVal)
                        val rawLeft = minEdge * step
                        val rawRight = maxEdge * step
                        val left = if (isRtl) size.width - rawRight else rawLeft
                        val right = if (isRtl) size.width - rawLeft else rawRight
                        val widthPx = (right - left).coerceAtLeast(step * 0.6f)
                        val stretch = (maxEdge - minEdge).coerceAtLeast(1f)
                        val squashFrac = if (stretch > 1.05f) {
                            ((stretch - 1.05f) * 0.18f).coerceIn(0f, 0.12f)
                        } else {
                            0f
                        }
                        val pillH = size.height * (1f - squashFrac)
                        val top = (size.height - pillH) * 0.5f
                        val cornerR = pillH * 0.5f

                        drawRoundRect(
                            color = dropletFill,
                            topLeft = Offset(left, top),
                            size = Size(widthPx, pillH),
                            cornerRadius = CornerRadius(cornerR, cornerR)
                        )
                        drawRoundRect(
                            color = dropletBorder,
                            topLeft = Offset(left, top),
                            size = Size(widthPx, pillH),
                            cornerRadius = CornerRadius(cornerR, cornerR),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    .pointerInput(n, tabStepPx, currentSelectedIndex, isRtl) {
                        if (tabStepPx <= 0f) return@pointerInput
                        val direction = if (isRtl) -1f else 1f
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                coroutineScope.launch { panelOffsetAnim.snapTo(0f) }
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                }
                                settleTo(currentSelectedIndex)
                            },
                            onDragEnd = {
                                coroutineScope.launch {
                                    panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                }
                                val ratio = totalDrag / tabStepPx
                                val shift = when {
                                    ratio > 0.35f -> maxOf(1, ratio.roundToInt())
                                    ratio < -0.35f -> minOf(-1, ratio.roundToInt())
                                    else -> 0
                                }
                                val newIndex = (currentSelectedIndex + shift).coerceIn(0, n - 1)
                                settleTo(newIndex)
                                if (newIndex != currentSelectedIndex) {
                                    onCategorySelected(navItems[newIndex].serviceCategory)
                                }
                            },
                            onHorizontalDrag = { _, delta ->
                                totalDrag += delta * direction
                                coroutineScope.launch { panelOffsetAnim.snapTo(panelOffsetAnim.value + delta) }
                                val dragOffset = when {
                                    totalDrag > 0 && currentSelectedIndex == n - 1 -> totalDrag * 0.25f
                                    totalDrag < 0 && currentSelectedIndex == 0 -> totalDrag * 0.25f
                                    else -> totalDrag
                                }
                                val livePos = (currentSelectedIndex + dragOffset / tabStepPx)
                                    .coerceIn(-0.15f, (n - 1) + 0.15f)
                                coroutineScope.launch {
                                    leadingEdge.snapTo(livePos)
                                    trailingEdge.snapTo(livePos + 1f)
                                }
                                val approximateTab = livePos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                                if (approximateTab != lastHapticTab) {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    lastHapticTab = approximateTab
                                }
                            }
                        )
                    }
            ) {
                navItems.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val iconScaleX = remember { Animatable(if (isSelected) 1.04f else 1f) }
                    val iconScaleY = remember { Animatable(if (isSelected) 1.04f else 1f) }
                    val iconTransY = remember { Animatable(if (isSelected) liftYPx else 0f) }

                    LaunchedEffect(isSelected, skipMotion) {
                        if (skipMotion) {
                            iconScaleX.snapTo(if (isSelected) 1.04f else 1f)
                            iconScaleY.snapTo(if (isSelected) 1.04f else 1f)
                            iconTransY.snapTo(if (isSelected) liftYPx else 0f)
                        } else if (isSelected) {
                            launch { iconTransY.animateTo(liftYPx, spring(dampingRatio = 0.68f, stiffness = 520f)) }
                            launch {
                                iconScaleX.animateTo(1.18f, tween(70))
                                iconScaleX.animateTo(0.94f, tween(90))
                                iconScaleX.animateTo(1.04f, spring(dampingRatio = 0.6f, stiffness = 520f))
                            }
                            launch {
                                iconScaleY.animateTo(0.86f, tween(70))
                                iconScaleY.animateTo(1.12f, tween(90))
                                iconScaleY.animateTo(1.04f, spring(dampingRatio = 0.6f, stiffness = 520f))
                            }
                        } else {
                            launch { iconTransY.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 420f)) }
                            launch { iconScaleX.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 420f)) }
                            launch { iconScaleY.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 420f)) }
                        }
                    }

                    val iconTint = if (isSelected) pillActiveAccent.takeIf { useGlass || isDarkOrAmoled } ?: selectedColor else unselectedColor
                    val labelTint = if (isSelected) selectedLabelColor else unselectedColor

                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(item.testTag)
                            .clip(tabShape)
                            .clickable(
                                onClick = {
                                    settleTo(index)
                                    if (index != currentSelectedIndex) {
                                        lastHapticTab = index
                                        haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    }
                                    onCategorySelected(item.serviceCategory)
                                },
                                indication = LocalIndication.current,
                                interactionSource = remember { MutableInteractionSource() }
                            )
                            .padding(vertical = TAB_VERTICAL_PADDING)
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScaleX.value
                                scaleY = iconScaleY.value
                                translationY = iconTransY.value
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.icon,
                                contentDescription = item.title,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (showLabels) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = com.example.ui.theme.boostTextWeight(
                                        if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        navVis
                                    ),
                                    letterSpacing = (-0.2).sp
                                ),
                                color = labelTint,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP, start = 2.dp, end = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class PagerDragSnapshot(
    val scrolling: Boolean,
    val page: Int,
    val offsetFraction: Float,
    val dragged: Boolean,
)

/** The tab row: equal-weight tabs, recorded into [tabRow] so the lens can refract it. */
@Composable
private fun NavTabRow(
    selectedIndex: Int,
    hoveredIndex: Int = selectedIndex,
    lensPosition: () -> Float = { selectedIndex.toFloat() },
    lensProgress: () -> Float = { 0f },
    navItems: List<AgriNavItem>,
    useGlass: Boolean,
    tabRow: com.example.ui.components.backdrop.backdrops.LayerBackdrop,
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
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(TAB_SPACING),
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged(onRowSize)
            .then(if (useGlass) Modifier.layerBackdrop(tabRow) else Modifier)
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
                label = "glassTabScale"
            )
            val popScale = rememberSelectionBounce(isSelected)
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .testTag(item.testTag)
                    .clip(tabShape)
                    .clickable(
                        onClick = { onTabClick(index, item) },
                        indication = LocalIndication.current,
                        interactionSource = remember { MutableInteractionSource() }
                    )
                    .padding(vertical = TAB_VERTICAL_PADDING)
                    .graphicsLayer {
                        val p = lensProgress().coerceIn(0f, 1f)
                        val dist = abs(lensPosition() - index.toFloat())
                        val hoverFactor = (1f - dist).coerceIn(0f, 1f)
                        val magScale = 1f + (TAB_MAGNIFY_SCALE - 1f) * p * hoverFactor
                        scaleX = magScale
                        scaleY = magScale
                    }
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = lensProgress().coerceIn(0f, 1f)
                        val baseScale = if (isSelected) iconScale * popScale.value else 1f
                        val settledScale = baseScale + (1f - baseScale) * p
                        scaleX = settledScale
                        scaleY = settledScale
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
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = com.example.ui.theme.boostTextWeight(
                                if (isHovered) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium,
                                navVis
                            ),
                            letterSpacing = (-0.2).sp
                        ),
                        color = labelTint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP, start = 2.dp, end = 2.dp)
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

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun MeniscusAgriBottomNav(
    navItems: List<AgriNavItem>,
    selectedIndex: Int,
    currentSelectedIndex: Int,
    resolvedAccent: Color,
    unselectedColor: Color,
    showLabels: Boolean,
    useGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    meniscusGlassBackdrop: Any?,
    haptics: com.example.ui.haptics.Haptics,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val meniscusItems = remember(navItems, showLabels) {
        navItems.map { item ->
            MeniscusNavItem(
                label = if (showLabels) item.title else "",
                imageVector = item.icon,
                selectedImageVector = item.selectedIcon
            )
        }
    }

    val containerColor = when {
        useGlass && (isDark || isAmoled) -> Color(0xFF141416).copy(alpha = 0.62f)
        useGlass -> Color.White.copy(alpha = 0.68f)
        isAmoled -> Color(0xFF141416)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val selectedContainerColor = if (useGlass) {
        val dropletPillBase = if (isDark || isAmoled) Color(0xFF1E2028) else Color.White
        lerp(dropletPillBase, resolvedAccent, if (isDark || isAmoled) 0.18f else 0.14f)
    } else {
        resolvedAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.16f)
    }
    val selectedContentColor = resolvedAccent
    val borderColor = when {
        useGlass && (isDark || isAmoled) -> Color.White.copy(alpha = 0.22f)
        useGlass -> Color.White.copy(alpha = 0.68f)
        isMaterialLook -> Color.Transparent
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }
    val colors = MeniscusNavBarDefaults.colors(
        containerColor = containerColor,
        selectedContainerColor = selectedContainerColor,
        contentColor = unselectedColor,
        selectedContentColor = selectedContentColor,
        borderColor = borderColor
    )
    val config = LocalLiquidGlassConfig.current
    val isLiquidStyle = config.glassStyle == com.example.ui.theme.GlassStyle.LIQUID
    val isTransparentStyle = config.glassStyle == com.example.ui.theme.GlassStyle.TRANSPARENT
    val meniscusGlassStyle = remember(config, isDark, isAmoled, selectedContainerColor) {
        val resolvedTint = if (config.surfaceTintColor != Color.Unspecified && config.surfaceTintColor.alpha > 0f) {
            config.surfaceTintColor.copy(alpha = 1f)
        } else if (isAmoled) {
            Color(0xFF101216)
        } else if (isDark) {
            Color(0xFF161820)
        } else {
            Color.White
        }
        val resolvedPillColor = if (config.selectionPillColor != Color.Unspecified && config.selectionPillColor.alpha > 0f) {
            config.selectionPillColor.copy(alpha = 1f)
        } else {
            selectedContainerColor
        }
        val resolvedHighlight = if (config.highlightColor != Color.Unspecified && config.highlightColor.alpha > 0f) {
            config.highlightColor.copy(alpha = 1f)
        } else {
            Color.White
        }
        val clampedHighlight = config.highlightOpacity.coerceIn(0f, 1f)
        val isDarkOrAmoled = isDark || isAmoled
        GlassStyle(
            blurRadius = if (isTransparentStyle) 0.dp else config.blurRadius.coerceIn(0f, 32f).dp,
            refractionBand = if (isLiquidStyle) config.lensRefractionHeightDp.coerceIn(0f, 40f).dp else 0.dp,
            refractionDepth = if (isLiquidStyle) config.lensRefractionAmountDp.coerceIn(0f, 36f).dp else 0.dp,
            saturation = config.backdropSaturation.coerceIn(0.5f, 2.5f),
            tint = resolvedTint,
            tintAlpha = config.surfaceOpacity.coerceIn(0.05f, 0.92f),
            rim = if (isDarkOrAmoled) (clampedHighlight * 0.10f).coerceIn(0.02f, 0.11f) else (clampedHighlight * 0.08f).coerceIn(0.02f, 0.09f),
            rimWidth = 0.6.dp,
            lightAngle = -115f,
            dispersion = if (isLiquidStyle && config.chromaticAberration) 0.20f else 0f,
            edge = if (isDarkOrAmoled) Color(0xFF6B7280) else Color(0xFF0F172A),
            edgeAlpha = if (isDarkOrAmoled) (clampedHighlight * 0.05f).coerceIn(0.0f, 0.06f) else (clampedHighlight * 0.06f).coerceIn(0.0f, 0.08f),
            edgeWidth = 0.5.dp,
            reflection = if (isLiquidStyle) (0.20f + clampedHighlight * 0.20f).coerceIn(0f, 0.45f) else 0.10f,
            evenLight = 0.22f,
            lightDistance = 0.8f,
            shadow = if (config.depthEffect) (if (isDarkOrAmoled) 0.42f else 0.24f) else (if (isDarkOrAmoled) 0.18f else 0.08f),
            shadowRadius = if (config.depthEffect) 26.dp else 16.dp,
            shadowOffset = 4.dp,
            solidColor = if (isAmoled) Color(0xE6141416) else if (isDark) Color(0xE6181A20) else Color(0xEEF4F4F6),
            accentTint = resolvedPillColor,
            accentTintAlpha = (config.selectionPillOpacity * 0.45f).coerceIn(0.14f, 0.45f),
            accentSolidColor = resolvedPillColor
        )
    }
    val glassMode = if (isTransparentStyle) {
        io.github.zainbits.cohesion.GlassMode.NoBlur
    } else {
        io.github.zainbits.cohesion.GlassMode.Full
    }
    val glass = if (useGlass && !isMaterialLook && config.navBarGlassEnabled && meniscusGlassBackdrop is GlassBackdrop) {
        remember(meniscusGlassBackdrop, meniscusGlassStyle, glassMode) {
            MeniscusGlass(
                backdrop = meniscusGlassBackdrop,
                style = meniscusGlassStyle,
                mode = glassMode
            )
        }
    } else {
        null
    }

    MeniscusNavBar(
        items = meniscusItems,
        selectedIndex = selectedIndex.coerceIn(0, meniscusItems.lastIndex),
        onSelect = { idx ->
            if (idx in navItems.indices && idx != currentSelectedIndex) {
                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                onCategorySelected(navItems[idx].serviceCategory)
            }
        },
        colors = colors,
        labelStyle = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp
        ),
        glass = glass,
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER, vertical = 2.dp)
            .testTag("meniscus_bottom_nav")
    )
}

@Composable
private fun PrismGlassAgriBottomNav(
    navItems: List<AgriNavItem>,
    selectedIndex: Int,
    currentSelectedIndex: Int,
    resolvedAccent: Color,
    unselectedColor: Color,
    showLabels: Boolean,
    useGlass: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    prismBackdrop: Any?,
    pagerState: PagerState?,
    haptics: com.example.ui.haptics.Haptics,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeSelected = selectedIndex.coerceIn(0, navItems.lastIndex)

    if (useGlass && prismBackdrop is LiquidGlassBackdrop) {
        val prismItems = remember(navItems, showLabels) {
            navItems.map { item ->
                LiquidGlassTabItem(
                    label = if (showLabels) item.title else "",
                    icon = item.icon,
                    selectedIcon = item.selectedIcon,
                    contentDescription = item.title
                )
            }
        }
        val tabBarState = rememberLiquidGlassTabBarState(initialSelectedIndex = safeSelected)

        LaunchedEffect(safeSelected) {
            if (tabBarState.selectedIndex != safeSelected && !tabBarState.isDragging) {
                tabBarState.select(safeSelected, animate = true)
            }
        }
        LaunchedEffect(pagerState) {
            val ps = pagerState ?: return@LaunchedEffect
            snapshotFlow { ps.settledPage }.collect { page ->
                val target = page.coerceIn(0, navItems.lastIndex)
                if (tabBarState.selectedIndex != target && !tabBarState.isDragging) {
                    tabBarState.select(target, animate = true)
                }
            }
        }

        val glassColorScheme = if (isDark || isAmoled) GlassColorScheme.Dark else GlassColorScheme.Light
        val prismSettings = remember(glassColorScheme) {
            SlaviboyGlassSettings(
                colorScheme = glassColorScheme,
                haptics = false
            )
        }
        val prismColors = LiquidGlassTabBarDefaults.colors(
            selectedContentColor = resolvedAccent,
            unselectedContentColor = unselectedColor.copy(alpha = 0.78f)
        )
        val prismDimensions = LiquidGlassTabBarDefaults.dimensions(
            horizontalMargin = BAR_GUTTER,
            bottomMargin = 2.dp
        )

        LiquidGlassTabBar(
            items = prismItems,
            backdrop = prismBackdrop,
            modifier = modifier.testTag("prism_glass_bottom_nav"),
            state = tabBarState,
            settings = prismSettings,
            colors = prismColors,
            dimensions = prismDimensions,
            windowInsets = navBarInsets,
            minimizeBehavior = TabBarMinimizeBehavior.Never,
            onTabSelected = { idx ->
                if (idx in navItems.indices && idx != currentSelectedIndex) {
                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    onCategorySelected(navItems[idx].serviceCategory)
                }
            }
        )
        return
    }

    // Flat fallback surface (used when Liquid Glass is disabled or backdrop is unavailable)
    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val tabShape = remember { RoundedCornerShape(percent = 100) }
    Row(
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER, vertical = 2.dp)
            .fillMaxWidth()
            .clip(pillShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, pillShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, pillShape)
            .padding(horizontal = PILL_INSET, vertical = 6.dp)
            .testTag("prism_glass_bottom_nav_fallback"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        navItems.forEachIndexed { idx, item ->
            val isSelected = idx == safeSelected
            val itemTint = if (isSelected) resolvedAccent else unselectedColor.copy(alpha = 0.78f)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(tabShape)
                    .background(
                        if (isSelected) resolvedAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.14f) else Color.Transparent,
                        tabShape
                    )
                    .clickable {
                        if (idx != currentSelectedIndex) {
                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                            onCategorySelected(item.serviceCategory)
                        }
                    }
                    .padding(vertical = 6.dp, horizontal = 2.dp)
                    .testTag(item.testTag),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                    contentDescription = item.title,
                    tint = itemTint,
                    modifier = Modifier.size(20.dp)
                )
                if (showLabels) {
                    Spacer(modifier = Modifier.size(2.dp))
                    Text(
                        text = item.title,
                        color = itemTint,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}


