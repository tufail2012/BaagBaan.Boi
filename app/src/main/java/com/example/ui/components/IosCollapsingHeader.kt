package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.boostTextWeight
import com.example.ui.components.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState

private val IOS_COMPACT_BAR_HEIGHT = 56.dp

/**
 * Top content padding for scrollable screens using [IosCompactFloatingTopBar] + [IosLargeTitleBlock]
 * so the Large Title sits cleanly at rest right below the compact floating bar.
 */
@Composable
fun rememberIosLargeTitleContentTopPadding(extraPadding: Dp = 4.dp): Dp {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return statusBarTop + IOS_COMPACT_BAR_HEIGHT + extraPadding
}

/**
 * Zero-recomposition threshold helper for `LazyColumn`: emits only a single `Boolean`
 * flip when the user scrolls past [thresholdDp] (never exposing raw pixel offsets to composition).
 */
@Composable
fun rememberIsLargeTitleCollapsed(
    listState: LazyListState,
    thresholdDp: Dp = 36.dp
): State<Boolean> {
    val density = LocalDensity.current
    val thresholdPx = with(density) { thresholdDp.toPx() }
    return remember(listState, thresholdPx) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > thresholdPx
        }
    }
}

/**
 * Zero-recomposition threshold helper for `verticalScroll` columns: emits only a single `Boolean`
 * flip when the user scrolls past [thresholdDp].
 */
@Composable
fun rememberIsLargeTitleCollapsed(
    scrollState: ScrollState,
    thresholdDp: Dp = 36.dp
): State<Boolean> {
    val density = LocalDensity.current
    val thresholdPx = with(density) { thresholdDp.toPx() }
    return remember(scrollState, thresholdPx) {
        derivedStateOf {
            scrollState.value > thresholdPx
        }
    }
}

/**
 * Lightweight zero-recomposition overscroll tracker for [IosLargeTitleBlock].
 * [pullPx] is read strictly inside `graphicsLayer` so downward rubber-band stretch
 * runs completely on the GPU without ever consuming scroll or blocking pull-to-refresh.
 */
class IosOverscrollTitleState(
    private val scope: CoroutineScope,
    val maxPullPx: Float
) {
    private val pullAnim = Animatable(0f)

    val pullPx: Float
        get() = pullAnim.value

    private fun rebound() {
        if (pullAnim.value > 0f) {
            scope.launch {
                pullAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 420f))
            }
        }
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (pullAnim.value > 0.5f && available.y < 0f) {
                val next = (pullAnim.value + available.y * 0.45f).coerceAtLeast(0f)
                scope.launch { pullAnim.snapTo(next) }
            }
            return Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (source == NestedScrollSource.UserInput && available.y > 0f && consumed.y == 0f) {
                val next = (pullAnim.value + available.y * 0.28f).coerceIn(0f, maxPullPx)
                scope.launch { pullAnim.snapTo(next) }
            }
            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            rebound()
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            rebound()
            return Velocity.Zero
        }
    }
}

@Composable
fun rememberIosOverscrollTitleState(maxPullDp: Dp = 28.dp): IosOverscrollTitleState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxPullPx = with(density) { maxPullDp.toPx() }
    return remember(scope, maxPullPx) {
        IosOverscrollTitleState(scope = scope, maxPullPx = maxPullPx)
    }
}

/**
 * iOS 27 Collapsing Large Title block placed as the first item inside a scrollable screen.
 * Driven strictly by the boolean [isCollapsed] state via `animateFloatAsState` and `graphicsLayer`
 * for locked 120fps transitions.
 */
@Composable
fun IosLargeTitleBlock(
    title: String,
    isCollapsed: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleTestTag: String? = null,
    overscrollState: IosOverscrollTitleState? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val fontVisibility = LocalFontVisibilityLevel.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled
    val liftPx = with(density) { 8.dp.toPx() }

    val collapseProgress by animateFloatAsState(
        targetValue = if (isCollapsed) 1f else 0f,
        animationSpec = if (skipMotion) snap() else IosMotion.HeaderSpring,
        label = "IosLargeTitleCollapse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 6.dp)
            .graphicsLayer {
                val rawPull = if (overscrollState != null && !skipMotion) overscrollState.pullPx else 0f
                val progress = if (overscrollState != null && rawPull > 0f) {
                    (rawPull / overscrollState.maxPullPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val scale = 1f + (0.045f * progress)
                transformOrigin = TransformOrigin(0f, 0.5f)
                scaleX = scale
                scaleY = scale
                alpha = (1f - collapseProgress * 1.15f).coerceIn(0f, 1f)
                translationY = (-liftPx * collapseProgress) + (rawPull * 0.35f)
            },
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            fontWeight = boostTextWeight(FontWeight.Bold, fontVisibility),
            letterSpacing = (-0.5).sp,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = if (titleTestTag != null) Modifier.testTag(titleTestTag) else Modifier
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                fontWeight = boostTextWeight(FontWeight.Medium, fontVisibility),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact iOS 27 floating top navigation bar paired with [IosLargeTitleBlock].
 *
 * - Renders [TopHeaderScrollScrim] behind the bar so progressive blur fades in only when collapsed.
 * - Left: circular iOS back button (Liquid Glass / Material 3 Soft Blur / Pure Flat).
 * - Center: compact title (17.sp, SemiBold) gliding into view only when [isCollapsed] is true.
 * - Right: optional trailing action controls wrapped in a matching floating capsule.
 * - Bottom hairline divider (0.5.dp) subtly fades in only when collapsed.
 */
@Composable
fun IosCompactFloatingTopBar(
    title: String,
    isCollapsed: Boolean,
    onBack: () -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    backButtonTestTag: String? = null,
    titleTestTag: String? = null,
    backIconTint: Color? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val fontVisibility = LocalFontVisibilityLevel.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val slideOffsetPx = with(density) { 6.dp.toPx() }

    val collapseProgress by animateFloatAsState(
        targetValue = if (isCollapsed) 1f else 0f,
        animationSpec = if (skipMotion) snap() else IosMotion.HeaderSpring,
        label = "IosCompactTopBarCollapse"
    )

    val useLiquidGlass = !MaterialLookPreference.enabled &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
        backdrop != null
    val isMaterialLook = MaterialLookPreference.enabled
    val capsuleShape = remember { RoundedCornerShape(percent = 50) }

    Box(modifier = modifier.fillMaxWidth()) {
        // Silky seamless progressive blur behind the compact bar — zero hard line, zero divider.
        TopHeaderScrollScrim(
            isScrolling = isCollapsed,
            scrollOffset = 0f,
            hazeState = hazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            customHeight = statusBarTop + IOS_COMPACT_BAR_HEIGHT + 8.dp,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Compact floating controls row.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(IOS_COMPACT_BAR_HEIGHT)
                .padding(horizontal = 12.dp)
                .align(Alignment.TopCenter)
        ) {
            // Left: Circular iOS back button (48.dp touch target, 40.dp visual glass circle).
            IconButton(
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                    onBack()
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .then(if (backButtonTestTag != null) Modifier.testTag(backButtonTestTag) else Modifier)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .interactiveLiquidPress(shape = CircleShape)
                        .iosCompactControlSurface(
                            shape = CircleShape,
                            useLiquidGlass = useLiquidGlass,
                            isMaterialLook = isMaterialLook,
                            backdrop = backdrop,
                            isAmoled = isAmoled
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = backIconTint ?: if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground,
                        keepTint = backIconTint != null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Center: Compact title gliding in smoothly when Large Title collapses.
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVisibility),
                letterSpacing = (-0.25).sp,
                color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 72.dp)
                    .graphicsLayer {
                        alpha = collapseProgress
                        translationY = slideOffsetPx * (1f - collapseProgress)
                    }
                    .then(if (titleTestTag != null) Modifier.testTag(titleTestTag) else Modifier)
            )

            // Right: Optional trailing action buttons in a matching pill capsule.
            if (trailingContent != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .iosCompactControlSurface(
                            shape = capsuleShape,
                            useLiquidGlass = useLiquidGlass,
                            isMaterialLook = isMaterialLook,
                            backdrop = backdrop,
                            isAmoled = isAmoled
                        )
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                            }
                        }
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }
    }
}

@Composable
private fun Modifier.iosCompactControlSurface(
    shape: RoundedCornerShape,
    useLiquidGlass: Boolean,
    isMaterialLook: Boolean,
    backdrop: Backdrop?,
    isAmoled: Boolean,
): Modifier = when {
    useLiquidGlass && backdrop != null -> this
        .clip(shape)
        .liquidGlassNav(
            shape = shape,
            backdrop = backdrop,
            area = LiquidGlassArea.NAV_AND_HEADER
        )
        .glassEdge(shape, LiquidGlassArea.NAV_AND_HEADER)
    isMaterialLook && backdrop != null -> this
        .clip(shape)
        .material3SoftBlurSurface(
            backdrop = backdrop,
            shape = shape,
            blurRadius = 20.dp,
            darkAlpha = 0.64f,
            lightAlpha = 0.72f
        )
    else -> this
        .clip(shape)
        .background(
            color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = shape
        )
        .border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            shape = shape
        )
}
