package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.AppThemeMode
import com.example.ui.animation.IosMotion
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.lens
import com.example.ui.components.backdrop.effects.vibrancy
import com.example.ui.components.backdrop.highlight.Highlight
import com.example.ui.components.backdrop.highlight.HighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.getAppDimBackgroundBrush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Sleek, GPU-accelerated cold-start launch overlay (~750ms total).
 * Automatically skips immediately when reduced motion is enabled or app animations are off.
 * Invokes [onFinished] once faded out so the caller removes it completely from composition.
 */
@Composable
fun BaagBaanLaunchOverlay(
    themeMode: AppThemeMode,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val skipAnimation = remember(context) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }

    if (skipAnimation) {
        LaunchedEffect(Unit) {
            onFinished()
        }
        return
    }

    val useRealLaunchGlass = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        isGlassSupported()

    val logoScale = remember { Animatable(0.78f) }
    val logoAlpha = remember { Animatable(0f) }
    val lensProgress = remember { Animatable(0.35f) }
    val sweepProgress = remember { Animatable(-0.6f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(18f) }
    val shimmerAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = 340f
                )
            )
        }
        launch {
            lensProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = 360f
                )
            )
        }
        launch {
            delay(110L)
            sweepProgress.animateTo(
                targetValue = 1.6f,
                animationSpec = tween(
                    durationMillis = 480,
                    easing = FastOutSlowInEasing
                )
            )
        }
        launch {
            shimmerAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(95L)
            launch {
                titleAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                )
            }
            launch {
                titleOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 360f
                    )
                )
            }
        }

        delay(620L)
        launch {
            exitScale.animateTo(
                targetValue = 1.04f,
                animationSpec = tween(durationMillis = 220, easing = FastOutLinearInEasing)
            )
        }
        exitAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 220, easing = FastOutLinearInEasing)
        )
        onFinished()
    }

    val baseBackdropColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val launchBackdrop = rememberLayerBackdrop(
        onDraw = {
            drawRect(baseBackdropColor)
            drawContent()
        }
    )

    val backgroundBrush = remember(accentColor, isDark, isAmoled) {
        if (isAmoled) {
            Brush.verticalGradient(listOf(Color.Black, Color.Black))
        } else {
            getAppDimBackgroundBrush(accentColor = accentColor, isDark = isDark, isAmoled = false)
        }
    }

    val titleColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground
    val subtitleColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.62f) else MaterialTheme.colorScheme.onSurfaceVariant
    val badgeShape = remember { RoundedCornerShape(30.dp) }
    val badgeBg = remember(isAmoled, isDark) {
        when {
            isAmoled -> Color.White.copy(alpha = 0.08f)
            isDark -> Color.White.copy(alpha = 0.11f)
            else -> Color.White.copy(alpha = 0.78f)
        }
    }
    val badgeBorderBrush = remember(isAmoled, isDark, accentColor) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDark || isAmoled) 0.34f else 0.92f),
                accentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.18f),
                Color.White.copy(alpha = if (isDark || isAmoled) 0.08f else 0.35f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(2000f)
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .testTag("baagbaan_launch_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Strictly non-cyclic sibling backdrop layer behind the foreground glass emblem
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (useRealLaunchGlass) Modifier.layerBackdrop(launchBackdrop) else Modifier)
                .background(backgroundBrush)
        ) {
            // Subtle radial shimmer glow + secondary highlight orb for rich lens refraction
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = shimmerAlpha.value
                    }
            ) {
                val center = Offset(size.width / 2f, size.height * 0.47f)
                val radius = (size.minDimension * 0.48f).coerceAtLeast(180f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isAmoled) 0.22f else if (isDark) 0.24f else 0.14f),
                            accentColor.copy(alpha = if (isDark || isAmoled) 0.06f else 0.04f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )

                val orbCenter = Offset(size.width * 0.36f, size.height * 0.41f)
                val orbRadius = (size.minDimension * 0.24f).coerceAtLeast(96f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isAmoled) 0.16f else if (isDark) 0.20f else 0.42f),
                            accentColor.copy(alpha = if (isDark || isAmoled) 0.10f else 0.08f),
                            Color.Transparent
                        ),
                        center = orbCenter,
                        radius = orbRadius
                    ),
                    radius = orbRadius,
                    center = orbCenter
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            val badgeSurfaceModifier = if (useRealLaunchGlass) {
                Modifier.drawBackdrop(
                    backdrop = launchBackdrop,
                    shape = { badgeShape },
                    effects = {
                        vibrancy()
                        blur(radius = 3.dp.toPx(), edgeTreatment = TileMode.Clamp)
                        val k = lensProgress.value.coerceIn(0.2f, 1.3f)
                        lens(
                            refractionHeight = (16.dp * k).toPx(),
                            refractionAmount = (32.dp * k).toPx(),
                            depthEffect = true,
                            chromaticAberration = true
                        )
                    },
                    highlight = {
                        Highlight(
                            width = 1.25.dp,
                            alpha = if (isDark || isAmoled) 0.82f else 0.92f,
                            style = HighlightStyle.Default(color = Color.White)
                        )
                    },
                    shadow = {
                        Shadow(
                            radius = 18.dp,
                            offset = DpOffset(0.dp, 8.dp),
                            color = Color.Black.copy(alpha = if (isDark || isAmoled) 0.48f else 0.16f)
                        )
                    },
                    onDrawSurface = {
                        drawRect(
                            if (isDark || isAmoled) Color.White.copy(alpha = 0.08f)
                            else Color.White.copy(alpha = 0.30f)
                        )
                    }
                )
            } else {
                Modifier
                    .clip(badgeShape)
                    .background(badgeBg, badgeShape)
                    .border(1.dp, badgeBorderBrush, badgeShape)
            }

            // Glowing glass badge wrapping the orchard emblem
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
                    .size(116.dp)
                    .then(badgeSurfaceModifier),
                contentAlignment = Alignment.Center
            ) {
                AppBrandLogo(
                    size = 90.dp,
                    shape = RoundedCornerShape(24.dp),
                    themeMode = themeMode,
                    elevation = 0.dp,
                    contentDescription = "BaagBaan Boi Logo"
                )

                if (useRealLaunchGlass) {
                    val glintPeakAlpha = if (isDark || isAmoled) 0.34f else 0.50f
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(badgeShape)
                    ) {
                        val p = sweepProgress.value
                        val bandHalf = size.width * 0.28f
                        val cx = size.width * p
                        val cy = size.height * p
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = glintPeakAlpha),
                                    Color.Transparent
                                ),
                                start = Offset(cx - bandHalf, cy - bandHalf),
                                end = Offset(cx + bandHalf, cy + bandHalf)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "BaagBaan Boi",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    letterSpacing = 0.4.sp
                ),
                color = titleColor,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = titleOffsetY.value
                    }
                    .testTag("launch_overlay_title")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Orchard & Horticulture Ledger",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp
                ),
                color = subtitleColor,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value * 0.9f
                    translationY = titleOffsetY.value * 0.7f
                }
            )
        }
    }
}
