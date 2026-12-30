package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.appCardShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.components.security.SettingsInsetDivider
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.MotionStyle
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.TabTransitionStyle
import com.example.ui.theme.TypingAnimationStyle
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Evaluates a normalized damped harmonic step response (0 -> 1, possibly overshooting > 1)
 * for [t] in [0f, 1f], used to render realistic spring curves matching [style].
 */
private fun evaluateSpringResponse(style: MotionStyle, t: Float): Float {
    val u = t.coerceIn(0f, 1f)
    if (u <= 0f) return 0f
    if (u >= 1f) return 1f
    val (zeta, omega) = when (style) {
        MotionStyle.EXPRESSIVE -> 0.44f to 10.5f // clear playful overshoot
        MotionStyle.SNAPPY -> 0.86f to 15.0f     // crisp fast rise
        MotionStyle.GENTLE -> 0.94f to 7.2f      // calm silky glide
    }
    val wd = omega * sqrt((1f - zeta * zeta).coerceAtLeast(0.01f))
    val decay = exp((-zeta * omega * u).toDouble()).toFloat()
    val cosTerm = cos((wd * u).toDouble()).toFloat()
    val sinTerm = sin((wd * u).toDouble()).toFloat()
    val raw = 1f - decay * (cosTerm + (zeta / sqrt((1f - zeta * zeta).coerceAtLeast(0.01f))) * sinTerm)
    // Ensure smooth exact landing at t == 1
    return if (u > 0.92f) {
        val blend = (u - 0.92f) / 0.08f
        raw * (1f - blend) + 1f * blend
    } else {
        raw
    }
}

private fun formatSpeedLabel(speed: Float): String {
    val rounded = (speed * 100f).roundToInt()
    return when {
        rounded % 100 == 0 -> "${rounded / 100}.0x"
        rounded % 10 == 0 -> "${rounded / 100}.${(rounded % 100) / 10}x"
        else -> String.format("%.2fx", speed)
    }
}

private fun snapAnimationSpeed(raw: Float): Float {
    val stops = floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
    return stops.minByOrNull { abs(it - raw) } ?: 1.0f
}

/**
 * Dedicated Motion & Feel Studio sub-page matching ColorPalettesSubPage / CornerRoundnessSubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - Live animated damped-spring curve preview Canvas with gliding accent dot
 * - Real Nav-Bar Liquid Glass 3-segment drag pill (Expressive | Snappy | Gentle)
 * - Smooth Animation Speed GlassSlider (0.5x..2.0x) with local draft state
 * - Enable Animations GlassRefractToggle backed by sibling non-cyclic backdrop
 */
@Composable
fun MotionFeelSubPage(
    isDark: Boolean,
    isAmoled: Boolean,
    currentAccentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val cardFill = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val subtleBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f)
    )

    val activeStyle = DisplayPreferences.motionStyle
    val activeTabTransition = DisplayPreferences.tabTransitionStyle
    val committedSpeed = DisplayPreferences.animationSpeed
    val animationsEnabled = DisplayPreferences.animationsEnabled
    val pageAnimationsEnabled = DisplayPreferences.pageAnimationsEnabled
    val popupAnimationsEnabled = DisplayPreferences.popupAnimationsEnabled
    val dialogAnimationsEnabled = DisplayPreferences.dialogAnimationsEnabled
    val keystrokePulseEnabled = DisplayPreferences.keystrokePulseEnabled
    val activeTypingAnimStyle = DisplayPreferences.typingAnimationStyle
    val fieldLiquidCutoutEnabled = DisplayPreferences.fieldLiquidCutoutEnabled
    val borderBeamEnabled = DisplayPreferences.borderBeamEnabled
    val kraftEffectsEnabled = DisplayPreferences.kraftEffectsEnabled
    val rubberTextEnabled = DisplayPreferences.rubberTextEnabled
    val sharedElementCardMorphEnabled = DisplayPreferences.sharedElementCardMorphEnabled
    val paymentBarAnimationEnabled = DisplayPreferences.paymentBarAnimationEnabled
    val scrollCardAnimationEnabled = DisplayPreferences.scrollCardAnimationEnabled
    val completionBurstAnimationEnabled = DisplayPreferences.completionBurstAnimationEnabled
    val squishyCardOverscrollEnabled = DisplayPreferences.squishyCardOverscrollEnabled
    val progressiveEdgeBlurEnabled = DisplayPreferences.progressiveEdgeBlurEnabled

    var isDraggingSpeed by remember { mutableStateOf(false) }
    var draftSpeed by remember { mutableFloatStateOf(committedSpeed) }
    LaunchedEffect(committedSpeed) {
        if (!isDraggingSpeed) {
            draftSpeed = committedSpeed
        }
    }

    // Trigger dot glide along curve whenever style, speed, enabled state, or replay count changes.
    var replayToken by remember { mutableIntStateOf(0) }
    val dotProgress = remember { Animatable(1f) }
    LaunchedEffect(activeStyle, committedSpeed, animationsEnabled, replayToken) {
        if (!animationsEnabled) {
            dotProgress.snapTo(1f)
            return@LaunchedEffect
        }
        dotProgress.snapTo(0f)
        val durationMs = (950f / (activeStyle.stiffnessMultiplier * committedSpeed)).roundToInt().coerceIn(240, 1900)
        dotProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
    }

    val animatedAccent by animateColorAsState(
        targetValue = currentAccentColor,
        animationSpec = tween(220),
        label = "MotionAccent"
    )

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val controlsBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val vendoredControlsBackdrop = controlsBackdrop
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("motion_feel_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background layer for drag pill, slider & toggle.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .layerBackdrop(controlsBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = currentAccentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APPEARANCE
                    )
                }
            }

            val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.APPEARANCE,
                LocalSettingsGlassBackdrop provides vendoredControlsBackdrop
            ) {
            DisablePlatformOverscroll {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .iosElasticOverscroll()
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = navBarBottom + 28.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IosLargeTitleBlock(
                    title = "Motion & Feel",
                    subtitle = "Spring curve physics & speed",
                    isCollapsed = isLargeTitleCollapsed
                )

                // 1. Live Animated Spring Curve Preview Card
                Surface(
                    shape = appCardShape(),
                    color = cardFill,
                    border = subtleBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            replayToken++
                        }
                        .testTag("motion_curve_preview_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        animatedAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.13f),
                                        animatedAccent.copy(alpha = if (isDark || isAmoled) 0.05f else 0.03f),
                                        Color.Transparent
                                    ),
                                    center = Offset(140f, 80f),
                                    radius = 520f
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LIVE SPRING CURVE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp,
                                    color = animatedAccent
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(percent = 50))
                                        .background(animatedAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Replay curve",
                                        tint = animatedAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (animationsEnabled) {
                                            "${activeStyle.label} · ${formatSpeedLabel(draftSpeed)}"
                                        } else {
                                            "Instant"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = animatedAccent
                                    )
                                }
                            }

                            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = if (isDark || isAmoled) 0.35f else 0.45f
                            )
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                val padX = 12.dp.toPx()
                                val topY = 26.dp.toPx()     // room above 1.0 line for Expressive overshoot
                                val baseY = size.height - 16.dp.toPx()
                                val targetY = topY + (baseY - topY) * 0.22f
                                val spanX = size.width - padX * 2f
                                val spanY = baseY - targetY

                                // Dashed baseline (0.0) & target (1.0) guide lines
                                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(padX, baseY),
                                    end = Offset(size.width - padX, baseY),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = dashEffect
                                )
                                drawLine(
                                    color = animatedAccent.copy(alpha = 0.40f),
                                    start = Offset(padX, targetY),
                                    end = Offset(size.width - padX, targetY),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = dashEffect
                                )

                                // Full curve path
                                val steps = 80
                                val curvePath = Path()
                                for (i in 0..steps) {
                                    val t = i / steps.toFloat()
                                    val response = if (animationsEnabled) evaluateSpringResponse(activeStyle, t) else 1f
                                    val x = padX + spanX * t
                                    val y = if (animationsEnabled) baseY - spanY * response else if (t < 0.02f) baseY else targetY
                                    if (i == 0) curvePath.moveTo(x, y) else curvePath.lineTo(x, y)
                                }
                                drawPath(
                                    path = curvePath,
                                    color = animatedAccent.copy(alpha = 0.30f),
                                    style = Stroke(
                                        width = 2.5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )

                                // Active traced progress path up to dotProgress
                                val progress = dotProgress.value.coerceIn(0f, 1f)
                                val activePath = Path()
                                val activeSteps = (steps * progress).roundToInt().coerceAtLeast(1)
                                for (i in 0..activeSteps) {
                                    val t = (i / steps.toFloat()).coerceAtMost(progress)
                                    val response = if (animationsEnabled) evaluateSpringResponse(activeStyle, t) else 1f
                                    val x = padX + spanX * t
                                    val y = if (animationsEnabled) baseY - spanY * response else if (t < 0.02f) baseY else targetY
                                    if (i == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
                                }
                                drawPath(
                                    path = activePath,
                                    color = animatedAccent,
                                    style = Stroke(
                                        width = 3.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )

                                // Glowing gliding dot along the curve
                                val dotVal = if (animationsEnabled) evaluateSpringResponse(activeStyle, progress) else 1f
                                val dotX = padX + spanX * progress
                                val dotY = baseY - spanY * dotVal
                                drawCircle(
                                    color = animatedAccent.copy(alpha = 0.28f),
                                    radius = 12.dp.toPx(),
                                    center = Offset(dotX, dotY)
                                )
                                drawCircle(
                                    color = animatedAccent,
                                    radius = 6.dp.toPx(),
                                    center = Offset(dotX, dotY)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 2.5.dp.toPx(),
                                    center = Offset(dotX, dotY)
                                )
                            }

                            Text(
                                text = "Tap curve to replay · Applies live to transitions, sheets & tabs",
                                fontSize = 11.5.sp,
                                color = secondaryTextColor
                            )
                        }
                    }
                }

                // 2. Motion Style — Real Nav-Bar Liquid Glass 3-Segment Drag Pill
                SettingsInsetGroup(
                    title = "Motion Style",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val motionSegments = remember {
                            listOf(
                                Triple(MotionStyle.EXPRESSIVE, "Expressive", "motion_style_expressive"),
                                Triple(MotionStyle.SNAPPY, "Snappy", "motion_style_snappy"),
                                Triple(MotionStyle.GENTLE, "Gentle", "motion_style_gentle")
                            )
                        }
                        val selectedMotionIdx = motionSegments
                            .indexOfFirst { it.first == activeStyle }
                            .coerceAtLeast(0)

                        SegmentedLiquidGlassPill(
                            segments = motionSegments,
                            selectedIndex = selectedMotionIdx,
                            onSelect = { style ->
                                DisplayPreferences.setMotionStyle(context, style)
                                if (!animationsEnabled) {
                                    DisplayPreferences.setAnimationsEnabled(context, true)
                                }
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "motion_style_glass_pill"
                        )

                        Text(
                            text = when (activeStyle) {
                                MotionStyle.EXPRESSIVE -> "Bouncy, fluid spring overshoot inspired by iOS physics"
                                MotionStyle.SNAPPY -> "Ultra-fast, crisp utility motion for rapid data entry"
                                MotionStyle.GENTLE -> "Calm, silky critically damped glide across screens"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 2B. Tab Switch Animation — Real Nav-Bar Liquid Glass 3-Segment Drag Pill
                SettingsInsetGroup(
                    title = "Tab Switch Animation",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val tabTransitionSegments = remember {
                            listOf(
                                Triple(TabTransitionStyle.DEPTH_GLIDE, "Depth Glide", "tab_transition_depth_glide"),
                                Triple(TabTransitionStyle.CLEAN_SLIDE, "Clean Slide", "tab_transition_clean_slide"),
                                Triple(TabTransitionStyle.ZOOM_FADE, "Zoom Fade", "tab_transition_zoom_fade")
                            )
                        }
                        val selectedTabTransitionIdx = tabTransitionSegments
                            .indexOfFirst { it.first == activeTabTransition }
                            .coerceAtLeast(0)

                        SegmentedLiquidGlassPill(
                            segments = tabTransitionSegments,
                            selectedIndex = selectedTabTransitionIdx,
                            onSelect = { style ->
                                DisplayPreferences.setTabTransitionStyle(context, style)
                                if (!animationsEnabled) {
                                    DisplayPreferences.setAnimationsEnabled(context, true)
                                }
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "tab_transition_glass_pill"
                        )

                        Text(
                            text = when (activeTabTransition) {
                                TabTransitionStyle.DEPTH_GLIDE -> "3D perspective glide with scale & parallax depth"
                                TabTransitionStyle.CLEAN_SLIDE -> "Crisp horizontal slide with smooth cross-fade"
                                TabTransitionStyle.ZOOM_FADE -> "Shared-axis depth zoom with smooth fade"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 3. Animation Speed GlassSlider (0.5x..2.0x)
                SettingsInsetGroup(
                    title = "Animation Speed",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Speed Multiplier",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryTextColor
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (abs(draftSpeed - 1.0f) > 0.01f) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                            .clickable {
                                                isDraggingSpeed = false
                                                draftSpeed = 1.0f
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                DisplayPreferences.setAnimationSpeed(context, 1.0f)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                            .testTag("animation_speed_reset_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset animation speed",
                                            tint = currentAccentColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Reset 1.0x",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = currentAccentColor
                                        )
                                    }
                                }
                                Text(
                                    text = formatSpeedLabel(draftSpeed),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccentColor,
                                    modifier = Modifier.testTag("animation_speed_value_label")
                                )
                            }
                        }

                        GlassSlider(
                            value = draftSpeed,
                            onValueChange = { newVal ->
                                isDraggingSpeed = true
                                draftSpeed = newVal.coerceIn(
                                    DisplayPreferences.MIN_ANIMATION_SPEED,
                                    DisplayPreferences.MAX_ANIMATION_SPEED
                                )
                            },
                            onValueChangeFinished = {
                                isDraggingSpeed = false
                                val snapped = snapAnimationSpeed(draftSpeed)
                                draftSpeed = snapped
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setAnimationSpeed(context, snapped)
                            },
                            valueRange = DisplayPreferences.MIN_ANIMATION_SPEED..DisplayPreferences.MAX_ANIMATION_SPEED,
                            activeColor = currentAccentColor,
                            backdrop = controlsBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("animation_speed_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0.5x", fontSize = 11.sp, color = secondaryTextColor)
                            Text("1.0x", fontSize = 11.sp, color = secondaryTextColor)
                            Text("1.5x", fontSize = 11.sp, color = secondaryTextColor)
                            Text("2.0x", fontSize = 11.sp, color = secondaryTextColor)
                        }
                    }
                }

                // 4. Enable Animations Toggle
                SettingsInsetGroup(
                    title = "Accessibility",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    SettingsInsetRow(
                        icon = Icons.Default.Speed,
                        tileColor = Color(0xFF0A84FF),
                        title = "Enable Animations",
                        subtitle = if (animationsEnabled) {
                            "Spring transitions & morph effects active"
                        } else {
                            "Instant zero-delay screen switches"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = animationsEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setAnimationsEnabled(context, enabled)
                                },
                                modifier = Modifier.testTag("enable_animations_switch"),
                                description = "Enable Animations",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            DisplayPreferences.setAnimationsEnabled(context, !animationsEnabled)
                        },
                        testTag = "enable_animations_row"
                    )
                }

                // 5. Per-Area Animations (active only when global Enable Animations is ON)
                val perAreaAlpha = if (animationsEnabled) 1f else 0.4f
                SettingsInsetGroup(
                    title = "Per-Area Animations",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    SettingsInsetRow(
                        icon = Icons.Default.ViewAgenda,
                        tileColor = Color(0xFF5856D6),
                        title = "Page & tab switch",
                        subtitle = "Tab glide & page open rise",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = pageAnimationsEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setPageAnimationsEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("page_animations_switch"),
                                description = "Page & tab switch animations",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setPageAnimationsEnabled(context, !pageAnimationsEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "page_animations_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Widgets,
                        tileColor = Color(0xFF34C759),
                        title = "Popups & dropdowns",
                        subtitle = "Menu morph open & close",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = popupAnimationsEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setPopupAnimationsEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("popup_animations_switch"),
                                description = "Popup & dropdown animations",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setPopupAnimationsEnabled(context, !popupAnimationsEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "popup_animations_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Layers,
                        tileColor = Color(0xFFFF9500),
                        title = "Dialogs",
                        subtitle = "Dialog zoom open & close",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = dialogAnimationsEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setDialogAnimationsEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("dialog_animations_switch"),
                                description = "Dialog animations",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setDialogAnimationsEnabled(context, !dialogAnimationsEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "dialog_animations_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Keyboard,
                        tileColor = Color(0xFFFF3B30),
                        title = "Keystroke pulse",
                        subtitle = "Border pulse while typing",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = keystrokePulseEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setKeystrokePulseEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("keystroke_pulse_switch"),
                                description = "Keystroke border pulse animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setKeystrokePulseEnabled(context, !keystrokePulseEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "keystroke_pulse_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.WaterDrop,
                        tileColor = Color(0xFF0EA5E9),
                        title = "Liquid field cutout",
                        subtitle = if (fieldLiquidCutoutEnabled) {
                            "Pinch active input fields out like a liquid drop"
                        } else {
                            "Keep grouped input fields fused"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = fieldLiquidCutoutEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setFieldLiquidCutoutEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("field_liquid_cutout_switch"),
                                description = "Liquid field cutout animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setFieldLiquidCutoutEnabled(context, !fieldLiquidCutoutEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "field_liquid_cutout_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.AutoAwesome,
                        tileColor = Color(0xFF8B5CF6),
                        title = "Focus border beam",
                        subtitle = if (borderBeamEnabled) {
                            "Animated GPU light beam around active input fields"
                        } else {
                            "Static border on active input fields"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = borderBeamEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setBorderBeamEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("border_beam_switch"),
                                description = "Focus border beam animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setBorderBeamEnabled(context, !borderBeamEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "border_beam_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.WaterDrop,
                        tileColor = Color(0xFF10B981),
                        title = "Liquid metal & sync orbs",
                        subtitle = if (kraftEffectsEnabled) {
                            "Metallic sheen on Paid badges and fluid orbs during backup/sync"
                        } else {
                            "Standard badges and progress spinner during backup/sync"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = kraftEffectsEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setKraftEffectsEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("kraft_effects_switch"),
                                description = "Liquid metal and sync orbs animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setKraftEffectsEnabled(context, !kraftEffectsEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "kraft_effects_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFFF59E0B),
                        title = "Elastic rubber pills",
                        subtitle = if (rubberTextEnabled) {
                            "Springy rubber-band stretch on Sort and Date Range pills"
                        } else {
                            "Plain text switching on Sort and Date Range pills"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = rubberTextEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setRubberTextEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("rubber_text_switch"),
                                description = "Elastic rubber pills animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setRubberTextEnabled(context, !rubberTextEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "rubber_text_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFF10B981),
                        title = "Card-to-Detail Morph",
                        subtitle = if (sharedElementCardMorphEnabled) {
                            "Records & Garden cards smoothly expand into detail view and shrink back"
                        } else {
                            "Standard horizontal slide transition"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = sharedElementCardMorphEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setSharedElementCardMorphEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("card_to_detail_morph_switch"),
                                description = "Card-to-Detail Morph",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setSharedElementCardMorphEnabled(context, !sharedElementCardMorphEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "card_to_detail_morph_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFF059669),
                        title = "Payment Bar Animation",
                        subtitle = "Liquid fill from 0% to paid status on booking cards",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = paymentBarAnimationEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setPaymentBarAnimationEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("payment_bar_animation_switch"),
                                description = "Payment Bar Animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setPaymentBarAnimationEnabled(context, !paymentBarAnimationEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "payment_bar_animation_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFF8B5CF6),
                        title = "Scroll Card Entrance",
                        subtitle = "Smooth spring scale & fade-in while scrolling Records & lists",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = scrollCardAnimationEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setScrollCardAnimationEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("scroll_card_animation_switch"),
                                description = "Scroll Card Entrance",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setScrollCardAnimationEnabled(context, !scrollCardAnimationEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "scroll_card_animation_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFF10B981),
                        title = "Completion Burst Animation",
                        subtitle = "Liquid rise & checkmark celebration on paid bookings, settled payroll, and backup restore",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = completionBurstAnimationEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setCompletionBurstAnimationEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("completion_burst_animation_switch"),
                                description = "Completion Burst Animation",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setCompletionBurstAnimationEnabled(context, !completionBurstAnimationEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "completion_burst_animation_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFF06B6D4),
                        title = "Elastic Card Overscroll",
                        subtitle = "iOS-style staggered rubber-band gap between cards when pulling past list edges",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = squishyCardOverscrollEnabled,
                                onCheckedChange = if (animationsEnabled) {
                                    { enabled ->
                                        DisplayPreferences.setSquishyCardOverscrollEnabled(context, enabled)
                                    }
                                } else {
                                    null
                                },
                                enabled = animationsEnabled,
                                modifier = Modifier.testTag("squishy_card_overscroll_switch"),
                                description = "Elastic Card Overscroll",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = if (animationsEnabled) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setSquishyCardOverscrollEnabled(context, !squishyCardOverscrollEnabled)
                            }
                        } else {
                            null
                        },
                        testTag = "squishy_card_overscroll_row",
                        modifier = Modifier.alpha(perAreaAlpha)
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Animation,
                        tileColor = Color(0xFF0EA5E9),
                        title = "Progressive edge blur",
                        subtitle = if (progressiveEdgeBlurEnabled) {
                            "Smooth depth fade under floating headers and nav bar"
                        } else {
                            "No blur scrim under floating headers and nav bar"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = progressiveEdgeBlurEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setProgressiveEdgeBlurEnabled(context, enabled)
                                },
                                enabled = true,
                                modifier = Modifier.testTag("progressive_edge_blur_switch"),
                                description = "Progressive edge blur",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            DisplayPreferences.setProgressiveEdgeBlurEnabled(context, !progressiveEdgeBlurEnabled)
                        },
                        testTag = "progressive_edge_blur_row"
                    )

                    SettingsInsetDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(perAreaAlpha)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Typing & erase effect",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        val typingAnimSegments = remember {
                            listOf(
                                Triple(TypingAnimationStyle.CRISP_POP, "Crisp", "typing_anim_crisp"),
                                Triple(TypingAnimationStyle.SMOKE_PUFF, "Smoke", "typing_anim_smoke"),
                                Triple(TypingAnimationStyle.OFF, "Off", "typing_anim_off")
                            )
                        }
                        val selectedTypingAnimIdx = typingAnimSegments
                            .indexOfFirst { it.first == activeTypingAnimStyle }
                            .coerceAtLeast(0)

                        SegmentedLiquidGlassPill(
                            segments = typingAnimSegments,
                            selectedIndex = selectedTypingAnimIdx,
                            onSelect = { style ->
                                DisplayPreferences.setTypingAnimationStyle(context, style)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "typing_anim_glass_pill"
                        )

                        Text(
                            text = when (activeTypingAnimStyle) {
                                TypingAnimationStyle.CRISP_POP -> "Typed letters pop gently; erased letters float up & fade"
                                TypingAnimationStyle.SMOKE_PUFF -> "Typed letters shimmer; erased letters dissolve in smoke"
                                TypingAnimationStyle.OFF -> "No per-character typing or erase overlay effect"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
            }
            }
        }

        val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
        IosCompactFloatingTopBar(
            title = "Motion & Feel",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "motion_feel_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
