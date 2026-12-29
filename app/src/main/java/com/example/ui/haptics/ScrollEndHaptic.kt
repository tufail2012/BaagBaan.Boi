package com.example.ui.haptics

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.ui.theme.HapticArea

private const val SCROLL_END_DEBOUNCE_MS = 240L
private const val SCROLL_ARM_THRESHOLD_PX = 2f
private const val SCROLL_BOUNDARY_THRESHOLD_PX = 6f

/**
 * Pure-Compose scroll-end boundary haptic modifier.
 * Arms when the user scrolls into content and fires a debounced [Haptic.Tick] once when
 * reaching either the top or bottom boundary, without ever consuming scroll deltas.
 */
@Composable
fun Modifier.scrollEndHaptic(enabled: Boolean = true): Modifier {
    if (!enabled) return this
    val haptics = rememberHaptics()
    val connection = remember(haptics) {
        object : NestedScrollConnection {
            private var armedForTopEdge = false
            private var armedForBottomEdge = false
            private var lastHapticTimeMs = 0L

            private fun fireIfDebounced() {
                val now = SystemClock.uptimeMillis()
                if (now - lastHapticTimeMs >= SCROLL_END_DEBOUNCE_MS) {
                    lastHapticTimeMs = now
                    haptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed.y > SCROLL_ARM_THRESHOLD_PX) {
                    armedForTopEdge = true
                } else if (consumed.y < -SCROLL_ARM_THRESHOLD_PX) {
                    armedForBottomEdge = true
                }

                if (available.y > SCROLL_BOUNDARY_THRESHOLD_PX && consumed.y == 0f && armedForTopEdge) {
                    armedForTopEdge = false
                    fireIfDebounced()
                } else if (available.y < -SCROLL_BOUNDARY_THRESHOLD_PX && consumed.y == 0f && armedForBottomEdge) {
                    armedForBottomEdge = false
                    fireIfDebounced()
                }

                return Offset.Zero
            }
        }
    }
    return this.nestedScroll(connection)
}
