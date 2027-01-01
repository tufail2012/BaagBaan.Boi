package com.example.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Size
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sign
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * iOS 26 UIKit-measured liquid selection-pill physics with Kyant0 `DampedDragAnimation`-style
 * velocity squash & stretch:
 * - Horizontal travel spring: dampingRatio = 0.68, stiffness = 380.
 * - Lift / settle spring: dampingRatio = 0.62, stiffness = 460.
 * - Smooth horizontal velocity drives damped jelly stretch along X and compression along Y,
 *   returning smoothly to (1f, 1f) on settle with damped rebound.
 * - Pressing down immediately begins a gentle finger-tracking lift (`lift -> 1f`); dragging
 *   tracks the finger 1:1 and snaps cleanly to the nearest tab on release.
 */
@Stable
class GlassPillMotion(
    private val scope: CoroutineScope,
    initialIndex: Int,
) {
    var position by mutableFloatStateOf(initialIndex.toFloat())
        private set
    var lift by mutableFloatStateOf(0f)
        private set
    var liftX by mutableFloatStateOf(0f)
        private set
    var liftY by mutableFloatStateOf(0f)
        private set
    var material by mutableFloatStateOf(0f)
        private set
    var deviation by mutableFloatStateOf(0f)
        private set
    var dragVelocity by mutableFloatStateOf(0f)
        private set
    var squashScaleX by mutableFloatStateOf(1f)
        private set
    var squashScaleY by mutableFloatStateOf(1f)
        private set
    var glassPresence by mutableFloatStateOf(0f)
        private set
    var isFlat by mutableStateOf(true)
        private set
    var isDraggingNow by mutableStateOf(false)
        private set
    var index: Int = initialIndex
        private set

    /** One tab step in dp — kept for compatibility with callers measuring step width. */
    var stepDp: Float = 0f
    var reduceMotion: Boolean = false
    var stiffnessScale: Float = 1f

    private var travelPos = initialIndex.toDouble()
    private var travelVel = 0.0
    private var travelTarget = travelPos
    private var travelFrom = travelPos
    private var travelActive = false

    private var lifted = false
    private var pressing = false
    private var liftXPos = 0.0
    private var liftXVel = 0.0
    private var liftYPos = 0.0
    private var liftYVel = 0.0
    private var liftPos = 0.0
    private var liftVel = 0.0

    private var dragging = false
    private var dragTarget = 0.0
    private var dragFollow = 0.0

    private var lastFramePos = initialIndex.toDouble()
    private var smoothVel = 0.0
    private var squashXPos = 1.0
    private var squashXVel = 0.0
    private var squashYPos = 1.0
    private var squashYVel = 0.0

    private var travelSign = 0.0
    private var handover = 1.0

    private var running = false

    fun beginPress() {
        if (reduceMotion) return
        pressing = true
        lifted = true
        isFlat = false
        start()
    }

    fun endPress() {
        if (!pressing) return
        pressing = false
        if (!dragging && !travelActive) {
            lifted = false
            start()
        }
    }

    fun animateTo(next: Int) {
        if (next == index) {
            if (!dragging && !pressing && !travelActive && !isFlat) {
                lifted = false
                start()
            }
            return
        }
        if (reduceMotion) {
            snapTo(next)
            return
        }
        index = next
        pressing = false
        travelActive = true
        lifted = true
        travelFrom = travelPos
        travelTarget = next.toDouble()
        travelSign = signOfTravel(travelTarget - travelFrom)
        isFlat = false
        start()
    }

    fun snapTo(target: Int) {
        index = target
        travelPos = target.toDouble()
        travelTarget = travelPos
        travelFrom = travelPos
        travelVel = 0.0
        travelActive = false
        dragging = false
        isDraggingNow = false
        pressing = false
        lifted = false
        liftXPos = 0.0; liftXVel = 0.0
        liftYPos = 0.0; liftYVel = 0.0
        liftPos = 0.0; liftVel = 0.0
        lastFramePos = travelPos
        smoothVel = 0.0
        squashXPos = 1.0; squashXVel = 0.0
        squashYPos = 1.0; squashYVel = 0.0
        handover = 1.0
        travelSign = 0.0
        publish()
        isFlat = true
    }

    fun startDrag() {
        dragging = true
        isDraggingNow = true
        pressing = false
        travelActive = false
        lifted = !reduceMotion
        travelSign = 0.0
        dragFollow = travelPos
        dragTarget = travelPos
        lastFramePos = travelPos
        travelVel = 0.0
        isFlat = false
        start()
    }

    fun dragTo(positionInSteps: Float) {
        if (dragging) dragTarget = positionInSteps.toDouble()
    }

    fun release(next: Int) {
        if (!dragging) return
        val from = dragFollow
        val releaseVel = smoothVel
        dragging = false
        isDraggingNow = false
        pressing = false
        index = next
        if (reduceMotion) {
            snapTo(next)
            return
        }
        travelActive = true
        travelPos = from
        travelVel = releaseVel.coerceIn(-5.5, 5.5)
        travelFrom = from
        travelTarget = next.toDouble()
        travelSign = signOfTravel(travelTarget - travelFrom)
        start()
    }

    private fun start() {
        if (running) return
        running = true
        scope.launch {
            var last = -1L
            try {
                while (true) {
                    val now = withFrameNanos { it }
                    val dt = if (last < 0) 0.0 else ((now - last) / 1e9).coerceAtMost(0.05)
                    last = now
                    if (!tick(dt)) break
                }
            } finally {
                running = false
            }
        }
    }

    private fun tick(dt: Double): Boolean {
        var travelSettled = true
        if (travelActive) {
            val scale = stiffnessScale.toDouble().coerceAtLeast(0.4)
            val r = springStep(
                travelPos,
                travelVel,
                travelTarget,
                dt,
                TRAVEL_STIFFNESS * scale,
                TRAVEL_DAMPING * sqrt(scale)
            )
            travelPos = r.first
            travelVel = r.second
            travelSettled = abs(travelPos - travelTarget) < 0.002 && abs(travelVel) < 0.04
            if (travelSettled) {
                travelPos = travelTarget
                travelVel = 0.0
            }
        }

        if (dragging) {
            dragFollow += if (reduceMotion) {
                dragTarget - dragFollow
            } else {
                (dragTarget - dragFollow) * (1 - exp(-dt / FOLLOW_TAU))
            }
        }

        if (!dragging && !pressing && (travelSettled || travelProgress() >= HANDOVER_START)) {
            lifted = false
        }
        val liftTarget = if (lifted) 1.0 else 0.0
        val liftScale = stiffnessScale.toDouble().coerceAtLeast(0.4)
        val activeLiftStiffness = (if (lifted) LIFT_UP_STIFFNESS else LIFT_SETTLE_STIFFNESS) * liftScale
        val activeLiftDamping = (if (lifted) LIFT_UP_DAMPING else LIFT_SETTLE_DAMPING) * sqrt(liftScale)
        stepLift(liftXPos, liftXVel, liftTarget, dt, activeLiftStiffness, activeLiftDamping).let {
            liftXPos = it.first; liftXVel = it.second
        }
        stepLift(liftYPos, liftYVel, liftTarget, dt, activeLiftStiffness, activeLiftDamping).let {
            liftYPos = it.first; liftYVel = it.second
        }
        stepLift(liftPos, liftVel, liftTarget, dt, activeLiftStiffness, activeLiftDamping).let {
            liftPos = it.first; liftVel = it.second
        }
        val liftSettled = !lifted && liftXPos == 0.0 && liftYPos == 0.0 && liftPos == 0.0

        if (travelActive && travelSettled && liftSettled && !dragging && !pressing) {
            travelActive = false
        }

        val currentPos = if (dragging) dragFollow else travelPos
        val rawVel = if (dt > 1e-4) (currentPos - lastFramePos) / dt else 0.0
        lastFramePos = currentPos
        val velAlpha = if (dt > 0.0) (1.0 - exp(-dt / VELOCITY_TAU)) else 1.0
        smoothVel += (rawVel - smoothVel) * velAlpha
        if (!dragging && travelSettled && abs(smoothVel) < 0.01) smoothVel = 0.0

        val targetSquashX: Double
        val targetSquashY: Double
        if (reduceMotion) {
            targetSquashX = 1.0
            targetSquashY = 1.0
        } else {
            val vFactor = tanh(abs(smoothVel) * 0.45)
            targetSquashX = 1.0 + 0.045 * vFactor
            targetSquashY = 1.0 - 0.03 * vFactor
        }
        stepLift(squashXPos, squashXVel, targetSquashX, dt, SQUASH_STIFFNESS, SQUASH_DAMPING).let {
            squashXPos = it.first; squashXVel = it.second
        }
        stepLift(squashYPos, squashYVel, targetSquashY, dt, SQUASH_STIFFNESS, SQUASH_DAMPING).let {
            squashYPos = it.first; squashYVel = it.second
        }
        val squashSettled = abs(squashXPos - 1.0) < 0.001 &&
            abs(squashYPos - 1.0) < 0.001 &&
            abs(squashXVel) < 0.01 &&
            abs(squashYVel) < 0.01

        val handoverTarget = if (lifted) 0.0 else 1.0
        val tau = if (handoverTarget > handover) HANDOVER_TAU else GLASS_RETURN_TAU
        handover += (handoverTarget - handover) * (1 - exp(-dt / tau))
        if (abs(handoverTarget - handover) < 0.002) handover = handoverTarget

        val settled = !travelActive && !dragging && !pressing && liftSettled && squashSettled && handover >= 1.0
        if (settled) {
            smoothVel = 0.0
            squashXPos = 1.0; squashXVel = 0.0
            squashYPos = 1.0; squashYVel = 0.0
            travelSign = 0.0
        }
        publish()
        isFlat = settled
        return !settled
    }

    private fun publish() {
        position = (if (dragging) dragFollow else travelPos).toFloat()
        lift = liftPos.coerceIn(0.0, 1.0).toFloat()
        liftX = liftXPos.toFloat()
        liftY = liftYPos.toFloat()
        material = liftPos.coerceIn(0.0, 1.0).toFloat()
        dragVelocity = smoothVel.toFloat()
        squashScaleX = squashXPos.toFloat().coerceIn(0.88f, 1.22f)
        squashScaleY = squashYPos.toFloat().coerceIn(0.84f, 1.12f)
        deviation = (squashScaleX - 1f)
        glassPresence = (1 - handover).coerceIn(0.0, 1.0).toFloat()
    }

    private fun travelProgress(): Double {
        val span = abs(travelTarget - travelFrom)
        if (span < 1e-6) return 1.0
        return (1 - abs(travelTarget - travelPos) / span).coerceIn(0.0, 1.0)
    }

    private fun signOfTravel(span: Double): Double = if (abs(span) < 1e-6) 0.0 else sign(span)

    fun liveSize(rest: Size, liftedSize: Size): Size {
        val w = rest.width + (liftedSize.width - rest.width) * liftX
        val h = rest.height + (liftedSize.height - rest.height) * liftY
        return Size(w, h)
    }

    private companion object {
        // Travel spring: silky critically-damped glide, dampingRatio = 0.82, stiffness = 480
        const val TRAVEL_STIFFNESS = 480.0
        val TRAVEL_DAMPING = 2.0 * 0.82 * sqrt(TRAVEL_STIFFNESS)

        // Crisp lift-up spring for immediate finger response: dampingRatio = 0.88, stiffness = 900
        const val LIFT_UP_STIFFNESS = 900.0
        val LIFT_UP_DAMPING = 2.0 * 0.88 * sqrt(LIFT_UP_STIFFNESS)

        // Silky release settle spring (eliminates bounce): dampingRatio = 0.80, stiffness = 420
        const val LIFT_SETTLE_STIFFNESS = 420.0
        val LIFT_SETTLE_DAMPING = 2.0 * 0.80 * sqrt(LIFT_SETTLE_STIFFNESS)

        // Damped spring rebound for velocity squash/stretch returning to (1f, 1f)
        const val SQUASH_STIFFNESS = 560.0
        val SQUASH_DAMPING = 2.0 * 0.72 * sqrt(SQUASH_STIFFNESS)

        const val HANDOVER_START = 0.86
        const val HANDOVER_TAU = 0.045
        const val GLASS_RETURN_TAU = 0.022
        const val FOLLOW_TAU = 0.022
        const val VELOCITY_TAU = 0.040

        fun springStep(
            x: Double, vel: Double, target: Double, dt: Double,
            stiffness: Double, damping: Double,
        ): Pair<Double, Double> {
            var t = dt
            var px = x
            var pv = vel
            while (t > 0) {
                val step = if (t > 1 / 240.0) 1 / 240.0 else t
                val accel = -stiffness * (px - target) - damping * pv
                pv += accel * step
                px += pv * step
                t -= step
            }
            return px to pv
        }

        fun stepLift(
            x: Double, vel: Double, target: Double, dt: Double,
            stiffness: Double, damping: Double,
        ): Pair<Double, Double> {
            val r = springStep(x, vel, target, dt, stiffness, damping)
            return if (abs(r.first - target) < 0.0008 && abs(r.second) < 0.01) target to 0.0 else r
        }
    }
}
