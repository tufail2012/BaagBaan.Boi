package com.example.ui.animation

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.TypingAnimationStyle
import kotlinx.coroutines.channels.Channel
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

private const val MAX_INSERT_PULSES = 8
private const val MAX_ERASE_GHOSTS = 8
private const val MAX_SMOKE_PARTICLES = 64
private const val MAX_DIFF_BURST_LENGTH = 12
private const val MAX_INSERTS_PER_DIFF = 3
private const val MAX_ERASES_PER_DIFF = 4
private const val SMOKE_PARTICLES_PER_CHAR = 9

private const val INSERT_PULSE_DURATION_NS = 190_000_000L
private const val CRISP_GHOST_DURATION_NS = 210_000_000L
private const val SMOKE_GHOST_DURATION_NS = 110_000_000L
private const val SMOKE_PARTICLE_DURATION_NS = 260_000_000L

private data class InsertGlyphPulse(
    val rect: Rect,
    val accentColor: Color,
    val durationNanos: Long = INSERT_PULSE_DURATION_NS,
    var startTimeNanos: Long = -1L
)

private data class ErasedGlyphGhost(
    val layoutResult: TextLayoutResult,
    val originTopLeft: Offset,
    val widthPx: Float,
    val heightPx: Float,
    val textColor: Color,
    val style: TypingAnimationStyle,
    val rotationDeg: Float,
    val durationNanos: Long,
    var startTimeNanos: Long = -1L
)

private data class SmokeMicroParticle(
    val origin: Offset,
    val color: Color,
    val riseDp: Float,
    val curlSeed: Float,
    val baseRadiusDp: Float,
    val driftXBiasDp: Float,
    val durationNanos: Long = SMOKE_PARTICLE_DURATION_NS,
    var startTimeNanos: Long = -1L
)

/**
 * Draw-phase per-character Typing & Erase Animation engine.
 *
 * Strictly leaves BasicTextField's native text rendering, IME composition, cursor placement,
 * selection handles, and copy-paste untouched. All per-frame updates mutate draw-phase state
 * read exclusively inside [Modifier.drawWithContent], resulting in zero recompositions per frame.
 */
class TypingGlyphEffectState internal constructor(
    private val textMeasurer: TextMeasurer
) {
    private var hasInitializedText = false
    private var previousText: String = ""
    private var latestText: String = ""
    private var previousLayout: TextLayoutResult? = null
    private var latestLayout: TextLayoutResult? = null

    private var currentTextStyle: TextStyle = TextStyle.Default
    private var currentTextColor: Color = Color.Unspecified
    private var currentAccentColor: Color = Color.Unspecified
    private var currentStyle: TypingAnimationStyle = TypingAnimationStyle.SMOKE_PUFF
    private var animationsAllowed: Boolean = true

    private val pendingInsertIndices = ArrayList<Int>(MAX_INSERTS_PER_DIFF)
    private val activeInsertPulses = ArrayList<InsertGlyphPulse>(MAX_INSERT_PULSES)
    private val activeEraseGhosts = ArrayList<ErasedGlyphGhost>(MAX_ERASE_GHOSTS)
    private val activeSmokeParticles = ArrayList<SmokeMicroParticle>(MAX_SMOKE_PARTICLES)

    private var nextSeedCounter: Int = 1

    internal val frameClockNanos = mutableLongStateOf(0L)
    internal val wakeChannel = Channel<Unit>(Channel.CONFLATED)

    internal fun updateConfig(
        textStyle: TextStyle,
        textColor: Color,
        accentColor: Color,
        style: TypingAnimationStyle,
        enabled: Boolean
    ) {
        currentTextStyle = textStyle
        currentTextColor = textColor
        currentAccentColor = accentColor
        currentStyle = style
        animationsAllowed = enabled && style != TypingAnimationStyle.OFF
        if (!animationsAllowed) {
            clearActiveEffects()
        }
    }

    internal fun onTextChanged(newText: String) {
        latestText = newText
        if (!hasInitializedText) {
            hasInitializedText = true
            previousText = newText
            return
        }
        val oldText = previousText
        if (newText == oldText) return

        val style = currentStyle
        val allowed = animationsAllowed && style != TypingAnimationStyle.OFF
        val oldLayout = previousLayout

        if (allowed) {
            val oldLen = oldText.length
            val newLen = newText.length

            var prefixLen = 0
            while (prefixLen < oldLen && prefixLen < newLen && oldText[prefixLen] == newText[prefixLen]) {
                prefixLen++
            }
            var suffixLen = 0
            while (
                suffixLen < (oldLen - prefixLen) &&
                suffixLen < (newLen - prefixLen) &&
                oldText[oldLen - 1 - suffixLen] == newText[newLen - 1 - suffixLen]
            ) {
                suffixLen++
            }

            val deletedCount = (oldLen - prefixLen - suffixLen).coerceAtLeast(0)
            val insertedCount = (newLen - prefixLen - suffixLen).coerceAtLeast(0)

            var spawnedAny = false

            // Handle ERASE using previousLayout BEFORE it gets overwritten by the new layout.
            if (deletedCount in 1..MAX_DIFF_BURST_LENGTH && oldLayout != null && oldLen > 0) {
                val layoutTextLen = oldLayout.layoutInput.text.length
                if (layoutTextLen > 0) {
                    val startErase = prefixLen
                    val endErase = (oldLen - suffixLen).coerceAtMost(oldLen)
                    val takeCount = (endErase - startErase).coerceAtMost(MAX_ERASES_PER_DIFF)
                    val firstEraseIdx = (endErase - takeCount).coerceAtLeast(startErase)
                    for (i in firstEraseIdx until endErase) {
                        val char = oldText[i]
                        if (char.isWhitespace()) continue
                        val safeIdx = i.coerceIn(0, layoutTextLen - 1)
                        val rect = safeBoundingBox(oldLayout, safeIdx) ?: continue
                        if (rect.height <= 0f) continue
                        spawnEraseEffect(char.toString(), rect, style)
                        spawnedAny = true
                    }
                }
            }

            // Handle INSERT: queue indices for exact bounding box resolution in onTextLayout.
            if (insertedCount in 1..MAX_DIFF_BURST_LENGTH) {
                val startInsert = prefixLen
                val endInsert = (newLen - suffixLen).coerceAtLeast(startInsert)
                val takeCount = (endInsert - startInsert).coerceAtMost(MAX_INSERTS_PER_DIFF)
                val firstInsertIdx = (endInsert - takeCount).coerceAtLeast(startInsert)
                pendingInsertIndices.clear()
                for (i in firstInsertIdx until endInsert) {
                    pendingInsertIndices.add(i)
                }
                // If latestLayout already matches the new text, resolve immediately.
                val currentLayout = latestLayout
                if (currentLayout != null && currentLayout.layoutInput.text.text == newText) {
                    flushPendingInserts(currentLayout)
                    spawnedAny = spawnedAny || activeInsertPulses.isNotEmpty()
                }
            } else {
                pendingInsertIndices.clear()
            }

            if (spawnedAny) {
                wakeFrameLoop()
            }
        } else {
            pendingInsertIndices.clear()
        }

        previousText = newText
        // If layout already matched newText, keep previousLayout synced for the next erase.
        val currentLayout = latestLayout
        if (currentLayout != null && currentLayout.layoutInput.text.text == newText) {
            previousLayout = currentLayout
        }
    }

    /**
     * Stores the latest [TextLayoutResult] from `BasicTextField` and resolves any pending
     * insert pulse glyph coordinates without causing recomposition.
     */
    fun onTextLayout(result: TextLayoutResult) {
        latestLayout = result
        val layoutText = result.layoutInput.text.text
        if (layoutText == latestText) {
            previousLayout = result
            if (pendingInsertIndices.isNotEmpty()) {
                flushPendingInserts(result)
                if (activeInsertPulses.isNotEmpty()) {
                    wakeFrameLoop()
                }
            }
        }
    }

    internal fun hasActiveEffects(): Boolean {
        return activeInsertPulses.isNotEmpty() ||
            activeEraseGhosts.isNotEmpty() ||
            activeSmokeParticles.isNotEmpty()
    }

    internal fun onFrame(frameTimeNanos: Long) {
        frameClockNanos.longValue = frameTimeNanos
        stepAndPrune(frameTimeNanos)
    }

    internal fun drawOverlay(scope: ContentDrawScope) {
        // Read frameClockNanos strictly inside drawWithContent for zero-recomposition animation.
        val nowNanos = frameClockNanos.longValue
        if (!hasActiveEffects()) return

        with(scope) {
            // 1. Insert glyph pulses (accent ink-halo / micro-glint ring + vertical settle highlight)
            for (i in 0 until activeInsertPulses.size) {
                val pulse = activeInsertPulses[i]
                val elapsed = if (pulse.startTimeNanos < 0L) 0L else (nowNanos - pulse.startTimeNanos).coerceAtLeast(0L)
                val rawT = (elapsed.toFloat() / pulse.durationNanos.toFloat()).coerceIn(0f, 1f)
                if (rawT >= 1f) continue
                val eased = EaseOutCubic.transform(rawT)
                val inv = 1f - eased

                val center = pulse.rect.center
                val baseR = max(pulse.rect.width, pulse.rect.height) * 0.42f
                val minR = 4.dp.toPx()
                val ringRadius = max(baseR, minR) + eased * 7.5.dp.toPx()

                // Soft expanding accent ink halo
                drawCircle(
                    color = pulse.accentColor.copy(alpha = 0.24f * inv * inv),
                    radius = ringRadius * 1.15f,
                    center = center
                )

                // Micro-glint expanding ring
                drawCircle(
                    color = pulse.accentColor.copy(alpha = 0.52f * inv),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = (1.6f * (1f - 0.55f * eased)).dp.toPx())
                )

                // Crisp subtle vertical settle highlight right around the newly typed letter
                val glyphW = max(pulse.rect.width, 6.dp.toPx()) + 2.dp.toPx()
                val glyphH = max(pulse.rect.height, 12.dp.toPx())
                val settleShiftY = (1f - eased) * 2.5.dp.toPx()
                val topLeft = Offset(
                    x = center.x - glyphW * 0.5f,
                    y = pulse.rect.top - 1.dp.toPx() + settleShiftY
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            pulse.accentColor.copy(alpha = 0.08f * inv),
                            pulse.accentColor.copy(alpha = 0.28f * inv)
                        ),
                        startY = topLeft.y,
                        endY = topLeft.y + glyphH + 2.dp.toPx()
                    ),
                    topLeft = topLeft,
                    size = Size(glyphW, glyphH + 2.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }

            // 2. Erased glyph ghosts (Crisp float-fade or fast Smoke dissolve)
            for (i in 0 until activeEraseGhosts.size) {
                val ghost = activeEraseGhosts[i]
                val elapsed = if (ghost.startTimeNanos < 0L) 0L else (nowNanos - ghost.startTimeNanos).coerceAtLeast(0L)
                val rawT = (elapsed.toFloat() / ghost.durationNanos.toFloat()).coerceIn(0f, 1f)
                if (rawT >= 1f) continue
                val eased = EaseOutCubic.transform(rawT)

                val isCrisp = ghost.style == TypingAnimationStyle.CRISP_POP
                val liftPx = if (isCrisp) -13.dp.toPx() * eased else -5.dp.toPx() * eased
                val scale = if (isCrisp) 1f - 0.45f * eased else 1f - 0.14f * eased
                val rotation = if (isCrisp) ghost.rotationDeg * eased else ghost.rotationDeg * 0.35f * eased
                val alpha = if (isCrisp) 0.92f * (1f - eased) else 0.78f * (1f - eased) * (1f - eased)
                val pivot = Offset(
                    x = ghost.originTopLeft.x + ghost.widthPx * 0.5f,
                    y = ghost.originTopLeft.y + ghost.heightPx * 0.5f
                )

                withTransform({
                    translate(left = 0f, top = liftPx)
                    rotate(degrees = rotation, pivot = pivot)
                    scale(scaleX = scale, scaleY = scale, pivot = pivot)
                }) {
                    drawText(
                        textLayoutResult = ghost.layoutResult,
                        color = ghost.textColor,
                        topLeft = ghost.originTopLeft,
                        alpha = alpha
                    )
                }
            }

            // 3. Smoke micro-particles (Smoke Puff mode)
            for (i in 0 until activeSmokeParticles.size) {
                val p = activeSmokeParticles[i]
                val elapsed = if (p.startTimeNanos < 0L) 0L else (nowNanos - p.startTimeNanos).coerceAtLeast(0L)
                val rawT = (elapsed.toFloat() / p.durationNanos.toFloat()).coerceIn(0f, 1f)
                if (rawT >= 1f) continue
                val eased = EaseOutCubic.transform(rawT)

                val riseY = -p.riseDp.dp.toPx() * eased
                val curlX = (sin(rawT * 5f + p.curlSeed) * 4f + p.driftXBiasDp * eased).dp.toPx()
                val radiusPx = (p.baseRadiusDp + (0.5f - p.baseRadiusDp) * eased).dp.toPx().coerceAtLeast(0.4f)
                val alpha = (1f - eased) * (1f - rawT * 0.25f) * 0.72f

                // Soft outer puff halo for wispy smoke feel
                drawCircle(
                    color = p.color.copy(alpha = alpha * 0.34f),
                    radius = radiusPx * 1.65f,
                    center = Offset(p.origin.x + curlX, p.origin.y + riseY)
                )
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = radiusPx,
                    center = Offset(p.origin.x + curlX, p.origin.y + riseY)
                )
            }
        }
    }

    private fun flushPendingInserts(layout: TextLayoutResult) {
        val layoutTextLen = layout.layoutInput.text.length
        if (layoutTextLen <= 0) {
            pendingInsertIndices.clear()
            return
        }
        val accent = currentAccentColor
        for (i in 0 until pendingInsertIndices.size) {
            val idx = pendingInsertIndices[i].coerceIn(0, layoutTextLen - 1)
            val rect = safeBoundingBox(layout, idx) ?: continue
            if (activeInsertPulses.size >= MAX_INSERT_PULSES) {
                activeInsertPulses.removeAt(0)
            }
            activeInsertPulses.add(
                InsertGlyphPulse(
                    rect = rect,
                    accentColor = accent
                )
            )
        }
        pendingInsertIndices.clear()
    }

    private fun spawnEraseEffect(
        charText: String,
        rect: Rect,
        style: TypingAnimationStyle
    ) {
        val seed = nextSeed()
        val measureStyle = currentTextStyle.copy(
            color = currentTextColor,
            textAlign = TextAlign.Start
        )
        val measured = try {
            textMeasurer.measure(
                text = charText,
                style = measureStyle,
                softWrap = false,
                maxLines = 1
            )
        } catch (_: Exception) {
            return
        }

        val isCrisp = style == TypingAnimationStyle.CRISP_POP
        val rotation = if (isCrisp) {
            // Deterministic rotation in [-6f, +6f]
            (seed * 12f) - 6f
        } else {
            (seed * 8f) - 4f
        }

        if (activeEraseGhosts.size >= MAX_ERASE_GHOSTS) {
            activeEraseGhosts.removeAt(0)
        }
        activeEraseGhosts.add(
            ErasedGlyphGhost(
                layoutResult = measured,
                originTopLeft = Offset(rect.left, rect.top),
                widthPx = max(rect.width, measured.size.width.toFloat()),
                heightPx = max(rect.height, measured.size.height.toFloat()),
                textColor = currentTextColor,
                style = style,
                rotationDeg = rotation,
                durationNanos = if (isCrisp) CRISP_GHOST_DURATION_NS else SMOKE_GHOST_DURATION_NS
            )
        )

        if (style == TypingAnimationStyle.SMOKE_PUFF) {
            val w = max(rect.width, 4f)
            val h = max(rect.height, 8f)
            for (k in 0 until SMOKE_PARTICLES_PER_CHAR) {
                val u = hash01(nextSeedCounter + k * 17)
                val v = hash01(nextSeedCounter * 3 + k * 29 + 7)
                val mixT = if (k % 3 == 0) 0.55f + 0.35f * u else 0.12f * v
                val particleColor = lerp(currentTextColor, currentAccentColor, mixT)
                val origin = Offset(
                    x = rect.left + w * (0.15f + 0.70f * u),
                    y = rect.top + h * (0.20f + 0.65f * v)
                )
                val riseDp = 14f + 10f * u
                val curlSeed = (k * (2f * PI.toFloat()) / SMOKE_PARTICLES_PER_CHAR) + v * 1.8f
                val baseRadiusDp = 1.65f + 0.55f * v // stays within <= 2.2.dp -> 0.5.dp
                val driftXBiasDp = (u - 0.5f) * 7f

                if (activeSmokeParticles.size >= MAX_SMOKE_PARTICLES) {
                    activeSmokeParticles.removeAt(0)
                }
                activeSmokeParticles.add(
                    SmokeMicroParticle(
                        origin = origin,
                        color = particleColor,
                        riseDp = riseDp,
                        curlSeed = curlSeed,
                        baseRadiusDp = baseRadiusDp,
                        driftXBiasDp = driftXBiasDp
                    )
                )
            }
        }
    }

    private fun stepAndPrune(nowNanos: Long) {
        var i = activeInsertPulses.size - 1
        while (i >= 0) {
            val item = activeInsertPulses[i]
            if (item.startTimeNanos < 0L) item.startTimeNanos = nowNanos
            if (nowNanos - item.startTimeNanos >= item.durationNanos) {
                activeInsertPulses.removeAt(i)
            }
            i--
        }

        i = activeEraseGhosts.size - 1
        while (i >= 0) {
            val item = activeEraseGhosts[i]
            if (item.startTimeNanos < 0L) item.startTimeNanos = nowNanos
            if (nowNanos - item.startTimeNanos >= item.durationNanos) {
                activeEraseGhosts.removeAt(i)
            }
            i--
        }

        i = activeSmokeParticles.size - 1
        while (i >= 0) {
            val item = activeSmokeParticles[i]
            if (item.startTimeNanos < 0L) item.startTimeNanos = nowNanos
            if (nowNanos - item.startTimeNanos >= item.durationNanos) {
                activeSmokeParticles.removeAt(i)
            }
            i--
        }
    }

    private fun safeBoundingBox(layout: TextLayoutResult, index: Int): Rect? {
        return try {
            val rect = layout.getBoundingBox(index)
            if (rect.width.isNaN() || rect.height.isNaN() || rect.left.isNaN() || rect.top.isNaN()) {
                null
            } else {
                rect
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun clearActiveEffects() {
        pendingInsertIndices.clear()
        activeInsertPulses.clear()
        activeEraseGhosts.clear()
        activeSmokeParticles.clear()
    }

    private fun wakeFrameLoop() {
        wakeChannel.trySend(Unit)
    }

    private fun nextSeed(): Float {
        nextSeedCounter = (nextSeedCounter + 1) and 0x7FFF
        return hash01(nextSeedCounter)
    }

    private fun hash01(n: Int): Float {
        var x = n * 374761393 + 668265263
        x = (x xor (x ushr 13)) * 1274126177
        x = x xor (x ushr 16)
        return (x and 0xFFFF).toFloat() / 65535f
    }
}

/**
 * Remembers a draw-phase [TypingGlyphEffectState] that reacts to per-character insert and erase
 * diffs while keeping the host [androidx.compose.foundation.text.BasicTextField] completely native.
 */
@Composable
fun rememberTypingGlyphEffectState(
    text: String,
    textStyle: TextStyle,
    textColor: Color,
    accentColor: Color
): TypingGlyphEffectState {
    val context = LocalContext.current
    val textMeasurer = rememberTextMeasurer()
    val typingStyle = DisplayPreferences.typingAnimationStyle
    val animationsEnabled = DisplayPreferences.animationsEnabled
    val isReducedMotion = remember(context, animationsEnabled) {
        IosMotion.isReducedMotion(context) || !animationsEnabled
    }
    val state = remember(textMeasurer) {
        TypingGlyphEffectState(textMeasurer)
    }

    state.updateConfig(
        textStyle = textStyle,
        textColor = textColor,
        accentColor = accentColor,
        style = typingStyle,
        enabled = !isReducedMotion
    )

    SideEffect {
        state.onTextChanged(text)
    }

    // Sleeps completely when idle; ticks strictly while at least one pulse/ghost/particle is alive.
    LaunchedEffect(state) {
        for (@Suppress("UNUSED_VARIABLE") wake in state.wakeChannel) {
            while (state.hasActiveEffects()) {
                withFrameNanos { frameTimeNanos ->
                    state.onFrame(frameTimeNanos)
                }
            }
        }
    }

    return state
}

/**
 * Draws the active per-character insert pulses, erased glyph ghosts, and smoke micro-particles
 * strictly in the draw phase without triggering recompositions.
 */
fun Modifier.typingGlyphOverlay(state: TypingGlyphEffectState): Modifier =
    this.drawWithContent {
        drawContent()
        state.drawOverlay(this)
    }
