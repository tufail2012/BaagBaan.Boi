package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/**
 * After a bottom-nav tap lands on [page], that page rises 16dp into place once the pager settles.
 * Only the target page moves. Swipes do not trigger it.
 */
@Composable
fun Modifier.pageOpenRise(
    pagerState: PagerState,
    page: Int,
    navTarget: Int,
    navTick: Int
): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val risePx = with(density) { (-12).dp.toPx() }
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(navTick) {
        if (navTick == 0) return@LaunchedEffect
        // Skip page open rise animation when global or page animations are disabled.
        if (page != navTarget || reduceMotion || !DisplayPreferences.animationsEnabled || !DisplayPreferences.pageAnimationsEnabled) {
            offsetY.snapTo(0f)
            return@LaunchedEffect
        }
        offsetY.snapTo(risePx)
        snapshotFlow { pagerState.settledPage == page && !pagerState.isScrollInProgress }
            .filter { it }
            .first()
        offsetY.animateTo(0f, IosMotion.IosCascadeSpring)
    }

    return this.graphicsLayer { translationY = offsetY.value }
}
