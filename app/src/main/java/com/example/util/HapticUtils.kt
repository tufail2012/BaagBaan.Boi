package com.example.util

import android.os.SystemClock
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.HapticScopePreferences

private const val SCROLL_HAPTIC_MIN_INTERVAL_MS = 45L

private fun canPlayScrollHaptic(): Boolean =
    DisplayPreferences.hapticsEnabled &&
        HapticScopePreferences.isEnabled(HapticArea.CARDS_AND_GESTURES)

/**
 * Attaches subtle haptic feedback whenever a user scrolls across items or [offsetStepPx]
 * scroll increments inside tall items in a LazyListState, throttled so fast flings never rattle.
 */
@Composable
fun LazyListState.rememberScrollHapticFeedback(offsetStepPx: Int = 140) {
    val haptic = LocalHapticFeedback.current
    val safeStep = offsetStepPx.coerceAtLeast(1)
    val lastTickMs = remember(this) { longArrayOf(0L) }
    val scrollStep by remember(this, safeStep) {
        derivedStateOf {
            firstVisibleItemIndex to (firstVisibleItemScrollOffset / safeStep)
        }
    }

    LaunchedEffect(scrollStep) {
        if (!isScrollInProgress || !canPlayScrollHaptic()) return@LaunchedEffect
        val nowMs = SystemClock.uptimeMillis()
        if (nowMs - lastTickMs[0] < SCROLL_HAPTIC_MIN_INTERVAL_MS) return@LaunchedEffect
        lastTickMs[0] = nowMs
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}

/**
 * Attaches subtle haptic feedback whenever a user scrolls through pixels in a ScrollState.
 */
@Composable
fun ScrollState.rememberScrollHapticFeedback(stepPx: Int = 100) {
    val haptic = LocalHapticFeedback.current
    val safeStep = stepPx.coerceAtLeast(1)
    val lastTickMs = remember(this) { longArrayOf(0L) }
    val step by remember(this, safeStep) { derivedStateOf { value / safeStep } }

    LaunchedEffect(step) {
        if (!isScrollInProgress || !canPlayScrollHaptic()) return@LaunchedEffect
        val nowMs = SystemClock.uptimeMillis()
        if (nowMs - lastTickMs[0] < SCROLL_HAPTIC_MIN_INTERVAL_MS) return@LaunchedEffect
        lastTickMs[0] = nowMs
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}

/**
 * Attaches subtle haptic feedback when changing pages in a PagerState.
 */
@Composable
fun PagerState.rememberPagerHapticFeedback() {
    val haptic = LocalHapticFeedback.current
    val lastTickMs = remember(this) { longArrayOf(0L) }
    val page by remember(this) { derivedStateOf { currentPage } }

    LaunchedEffect(page) {
        if (!isScrollInProgress || !canPlayScrollHaptic()) return@LaunchedEffect
        val nowMs = SystemClock.uptimeMillis()
        if (nowMs - lastTickMs[0] < SCROLL_HAPTIC_MIN_INTERVAL_MS) return@LaunchedEffect
        lastTickMs[0] = nowMs
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}
