package com.example.ui.haptics

import android.content.Context
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.HapticScopePreferences
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HapticStyle
import com.example.ui.theme.TouchSoundPreset
import java.util.EnumMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * What a touch *meant*, not what it should feel like — the shape of the buzz is
 * this file's business, so a screen never has to know what the motor under it
 * can do.
 *
 * Everything here is deliberately brief. The longest pattern is a three-beat
 * one under 65ms; a haptic that outlasts the finger stops reading as a response
 * to the tap and starts reading as the phone ringing.
 */
enum class Haptic {
    /**
     * The lightest single beat, for something that repeats while a finger is
     * still down — a drag crossing a tab boundary, say. Anything firmer becomes
     * a rattle once it fires ten times in a row.
     */
    Tick,

    /** A plain button press with no state behind it: More, Download, Menu. */
    Tap,

    /** A discrete choice landing: a tab, a filter pill, the end of a scrub. */
    Select,

    /** Switching something on — a light lead-in *rising* into a firm beat. */
    ToggleOn,

    /** Switching it back off — the same pair mirrored, so it falls away. */
    ToggleOff,

    /** Forward through the queue: an accelerating triplet. */
    SkipNext,

    /** Backward: [SkipNext] reversed, which is what makes the pair legible. */
    SkipPrevious,

    /** Playback starting — swells into the beat that lands. */
    Resume,

    /** Playback stopping — lands first, then releases. */
    Pause,

    /** Something growing to fill the screen, e.g. the mini player opening. */
    Expand,

    /** Bright rising double-click confirming a save or completed action. */
    Success,

    /** Short low double-thud signaling a validation error or blocked action. */
    Error,
}

fun defaultAreaFor(haptic: Haptic): HapticArea = when (haptic) {
    Haptic.Tick, Haptic.Select, Haptic.SkipNext, Haptic.SkipPrevious -> HapticArea.NAV_AND_PILLS
    Haptic.ToggleOn, Haptic.ToggleOff -> HapticArea.SWITCHES_AND_SLIDERS
    Haptic.Expand, Haptic.Resume, Haptic.Pause -> HapticArea.CARDS_AND_GESTURES
    Haptic.Success, Haptic.Error -> HapticArea.SUCCESS_AND_ALERTS
    Haptic.Tap -> HapticArea.BUTTONS_AND_ACTIONS
}

/**
 * A handle on the device's motor and optional procedural touch sound synthesizer,
 * obtained with [rememberHaptics].
 *
 * Cheap to hold and cheap to call: the capability probe, compiled
 * [VibrationEffect]s (cached per `(Haptic, HapticStrength, HapticStyle)` triple),
 * and pre-synthesized PCM sound buffers all live in process-wide singletons.
 */
class Haptics internal constructor(context: Context) {
    private val app = context.applicationContext

    fun play(haptic: Haptic, area: HapticArea = defaultAreaFor(haptic)) {
        if (!HapticScopePreferences.isEnabled(area)) return
        val nowMs = SystemClock.uptimeMillis()
        synchronized(COOLDOWN_LOCK) {
            val isWeakTrailing = haptic == Haptic.Tick || haptic == Haptic.Tap
            if (isWeakTrailing && lastPlayedUptimeMs > 0L && (nowMs - lastPlayedUptimeMs) < DUPLICATE_COOLDOWN_MS) {
                return
            }
            lastPlayedUptimeMs = nowMs
            lastPlayedHaptic = haptic
        }
        val soundPreset = resolveActiveSoundPreset()
        if (soundPreset != TouchSoundPreset.NONE) {
            TactileClickPlayer.of(app).play(
                preset = soundPreset,
                haptic = haptic,
                volume = HapticScopePreferences.touchSoundVolume
            )
        }
        if (!DisplayPreferences.hapticsEnabled) return
        HapticDevice.of(app)?.play(
            haptic = haptic,
            strength = DisplayPreferences.hapticStrength,
            style = HapticScopePreferences.hapticStyle
        )
    }

    companion object {
        private const val DUPLICATE_COOLDOWN_MS = 30L
        private val COOLDOWN_LOCK = Any()
        @Volatile
        private var lastPlayedUptimeMs: Long = 0L
        @Volatile
        private var lastPlayedHaptic: Haptic? = null
    }

    /** Plays a single preview vibration at an explicit strength (ignoring cached toggle timing). */
    fun playStrengthPreview(haptic: Haptic = Haptic.Select, strength: HapticStrength) {
        if (!HapticScopePreferences.isEnabled(HapticArea.NAV_AND_PILLS)) return
        val soundPreset = resolveActiveSoundPreset()
        if (soundPreset != TouchSoundPreset.NONE) {
            TactileClickPlayer.of(app).play(
                preset = soundPreset,
                haptic = haptic,
                volume = HapticScopePreferences.touchSoundVolume
            )
        }
        if (!DisplayPreferences.hapticsEnabled) return
        HapticDevice.of(app)?.play(
            haptic = haptic,
            strength = strength,
            style = HapticScopePreferences.hapticStyle
        )
    }

    /** Plays an immediate preview vibration using the chosen [HapticStyle]. */
    fun playStylePreview(haptic: Haptic = Haptic.Select, style: HapticStyle) {
        if (!DisplayPreferences.hapticsEnabled) return
        val soundPreset = resolveActiveSoundPreset()
        if (soundPreset != TouchSoundPreset.NONE) {
            TactileClickPlayer.of(app).play(
                preset = soundPreset,
                haptic = haptic,
                volume = HapticScopePreferences.touchSoundVolume
            )
        }
        HapticDevice.of(app)?.play(
            haptic = haptic,
            strength = DisplayPreferences.hapticStrength,
            style = style
        )
    }

    /** Plays an immediate soft tactile click sound preview regardless of master haptic state. */
    fun playClickPreview() {
        val preset = resolveActiveSoundPreset().let {
            if (it == TouchSoundPreset.NONE) TouchSoundPreset.IOS_POP else it
        }
        TactileClickPlayer.of(app).play(
            preset = preset,
            haptic = Haptic.Select,
            volume = HapticScopePreferences.touchSoundVolume
        )
    }

    /** Plays an immediate preview of the specified [TouchSoundPreset]. */
    fun playSoundPreview(
        preset: TouchSoundPreset,
        volume: Float = HapticScopePreferences.touchSoundVolume
    ) {
        if (preset == TouchSoundPreset.NONE) return
        TactileClickPlayer.of(app).play(
            preset = preset,
            haptic = Haptic.Select,
            volume = volume
        )
    }
}

private fun resolveActiveSoundPreset(): TouchSoundPreset {
    val preset = HapticScopePreferences.touchSoundPreset
    return if (preset != TouchSoundPreset.NONE) {
        preset
    } else if (DisplayPreferences.tactileClickSoundEnabled) {
        TouchSoundPreset.IOS_POP
    } else {
        TouchSoundPreset.NONE
    }
}

/** `val haptics = rememberHaptics()`, then `haptics.play(Haptic.Select)`. */
@Composable
fun rememberHaptics(): Haptics {
    val context = LocalContext.current
    return remember(context) { Haptics(context) }
}

/**
 * Dispatches a strength- and style-scaled haptic for Compose's [androidx.compose.ui.hapticfeedback.HapticFeedback]
 * wrapper in `Theme.kt`.
 */
fun playSystemScaledHaptic(context: Context, isLongPress: Boolean) {
    val haptic = if (isLongPress) Haptic.Select else Haptic.Tick
    val area = if (isLongPress) HapticArea.CARDS_AND_GESTURES else HapticArea.NAV_AND_PILLS
    if (!HapticScopePreferences.isEnabled(area)) return
    val soundPreset = resolveActiveSoundPreset()
    if (soundPreset != TouchSoundPreset.NONE) {
        TactileClickPlayer.of(context.applicationContext).play(
            preset = soundPreset,
            haptic = haptic,
            volume = HapticScopePreferences.touchSoundVolume
        )
    }
    if (!DisplayPreferences.hapticsEnabled) return
    HapticDevice.of(context.applicationContext)?.play(
        haptic = haptic,
        strength = DisplayPreferences.hapticStrength,
        style = HapticScopePreferences.hapticStyle
    )
}

// ── The rhythms ───────────────────────────────────────────────────────────────

private class Beat(val kind: Kind, val scale: Float, val gapMs: Long) {
    enum class Kind(
        /** Roughly how long the primitive itself lasts, for the waveform tiers. */
        val pulseMs: Long,
        /** Its nominal amplitude, before [Beat.scale]. */
        val amplitude: Int,
    ) {
        Tick(8, 110),
        LowTick(10, 95),
        Click(14, 210),
        Thud(16, 235),
    }
}

private fun baseRhythmOf(haptic: Haptic): List<Beat> = when (haptic) {
    Haptic.Tick -> listOf(Beat(Beat.Kind.Tick, 0.35f, 0))
    Haptic.Tap -> listOf(Beat(Beat.Kind.Click, 0.5f, 0))
    Haptic.Select -> listOf(
        Beat(Beat.Kind.Tick, 0.4f, 0),
        Beat(Beat.Kind.Click, 0.75f, 18),
    )
    Haptic.ToggleOn -> listOf(
        Beat(Beat.Kind.Tick, 0.4f, 0),
        Beat(Beat.Kind.Click, 0.9f, 14),
    )
    Haptic.ToggleOff -> listOf(
        Beat(Beat.Kind.Click, 0.75f, 0),
        Beat(Beat.Kind.Tick, 0.3f, 14),
    )
    Haptic.SkipNext -> listOf(
        Beat(Beat.Kind.Tick, 0.4f, 0),
        Beat(Beat.Kind.Tick, 0.55f, 16),
        Beat(Beat.Kind.Click, 0.7f, 16),
    )
    Haptic.SkipPrevious -> listOf(
        Beat(Beat.Kind.Click, 0.7f, 0),
        Beat(Beat.Kind.Tick, 0.55f, 16),
        Beat(Beat.Kind.Tick, 0.4f, 16),
    )
    Haptic.Resume -> listOf(
        Beat(Beat.Kind.LowTick, 0.5f, 0),
        Beat(Beat.Kind.Click, 0.85f, 22),
    )
    Haptic.Pause -> listOf(
        Beat(Beat.Kind.Click, 0.85f, 0),
        Beat(Beat.Kind.LowTick, 0.4f, 22),
    )
    Haptic.Expand -> listOf(
        Beat(Beat.Kind.Tick, 0.3f, 0),
        Beat(Beat.Kind.Tick, 0.45f, 12),
        Beat(Beat.Kind.Click, 0.6f, 12),
    )
    Haptic.Success -> listOf(
        Beat(Beat.Kind.Tick, 0.48f, 0),
        Beat(Beat.Kind.Click, 0.95f, 24),
    )
    Haptic.Error -> listOf(
        Beat(Beat.Kind.LowTick, 0.82f, 0),
        Beat(Beat.Kind.LowTick, 0.72f, 34),
    )
}

private fun styledRhythmOf(haptic: Haptic, style: HapticStyle): Pair<List<Beat>, Float> {
    val base = baseRhythmOf(haptic)
    return when (style) {
        HapticStyle.TAPTIC_CRISP -> base to 1.0f
        HapticStyle.SOFT_VELVET -> {
            val softBeats = base.map { beat ->
                Beat(
                    kind = Beat.Kind.LowTick,
                    scale = beat.scale * 0.88f,
                    gapMs = (beat.gapMs + 2L).takeIf { beat.gapMs > 0L } ?: 0L
                )
            }
            softBeats to 0.55f
        }
        HapticStyle.MECHANICAL_THOCK -> {
            val thockBeats = if (base.size == 1 && haptic != Haptic.Tick) {
                listOf(
                    Beat(Beat.Kind.Thud, (base[0].scale * 1.15f).coerceAtMost(1.0f), 0),
                    Beat(Beat.Kind.Click, (base[0].scale * 0.78f).coerceAtMost(1.0f), 11)
                )
            } else {
                base.mapIndexed { idx, beat ->
                    val kind = if (idx == base.lastIndex || beat.kind == Beat.Kind.Click) {
                        Beat.Kind.Thud
                    } else {
                        Beat.Kind.Click
                    }
                    Beat(
                        kind = kind,
                        scale = beat.scale,
                        gapMs = if (beat.gapMs > 0L) (beat.gapMs - 3L).coerceAtLeast(8L) else 0L
                    )
                }
            }
            thockBeats to 1.25f
        }
        HapticStyle.ORGANIC_PULSE -> {
            val organicBeats = if (base.size == 1) {
                listOf(
                    Beat(Beat.Kind.LowTick, (base[0].scale * 0.55f).coerceAtLeast(0.22f), 0),
                    Beat(Beat.Kind.Click, (base[0].scale * 0.90f).coerceAtLeast(0.32f), 18),
                    Beat(Beat.Kind.LowTick, (base[0].scale * 0.35f).coerceAtLeast(0.16f), 20)
                )
            } else {
                base.map { beat ->
                    val kind = if (beat.kind == Beat.Kind.Tick) Beat.Kind.LowTick else beat.kind
                    Beat(
                        kind = kind,
                        scale = beat.scale * 0.92f,
                        gapMs = if (beat.gapMs > 0L) (beat.gapMs + 8L).coerceAtMost(38L) else 0L
                    )
                }
            }
            organicBeats to 0.95f
        }
    }
}

// ── Procedural touch sound synthesizer ────────────────────────────────────────

/**
 * Pre-synthesizes and plays ultra-brief (10–22ms) procedural PCM impulse audio
 * asynchronously using static [AudioTrack] buffers (`USAGE_ASSISTANCE_SONIFICATION`).
 * Automatically respects the system ringer mode so Silent and Vibrate phones
 * never emit sound.
 */
private class TactileClickPlayer private constructor(private val app: Context) {
    private val audioManager: AudioManager? =
        runCatching { app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "TactileClickAudio").apply { isDaemon = true }
    }

    private val tracks = EnumMap<TouchSoundPreset, AudioTrack>(TouchSoundPreset::class.java)
    private val prewarmed = AtomicBoolean(false)

    init {
        executor.execute { prewarmAll() }
    }

    private fun prewarmAll() {
        if (prewarmed.getAndSet(true)) return
        TouchSoundPreset.entries.forEach { preset ->
            if (preset == TouchSoundPreset.NONE) return@forEach
            val pcm = synthesizePresetPcm(preset) ?: return@forEach
            val track = buildStaticTrack(pcm) ?: return@forEach
            synchronized(tracks) {
                tracks[preset] = track
            }
        }
    }

    fun play(preset: TouchSoundPreset, haptic: Haptic, volume: Float) {
        if (preset == TouchSoundPreset.NONE) return
        val manager = audioManager ?: return
        val ringerMode = runCatching { manager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_SILENT)
        if (ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        val clampedVolume = volume.coerceIn(
            HapticScopePreferences.MIN_TOUCH_SOUND_VOLUME,
            HapticScopePreferences.MAX_TOUCH_SOUND_VOLUME
        )
        val dynamicGain = when (haptic) {
            Haptic.Tick, Haptic.ToggleOff, Haptic.Pause -> 0.72f
            Haptic.Error -> 0.85f
            else -> 1.0f
        }
        val effectiveVolume = (clampedVolume * dynamicGain).coerceIn(0.05f, 1.0f)

        executor.execute {
            runCatching {
                val track = getOrBuildTrack(preset) ?: return@runCatching
                if (track.state != AudioTrack.STATE_INITIALIZED) return@runCatching
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.reloadStaticData()
                track.setVolume(effectiveVolume)
                track.play()
            }
        }
    }

    private fun getOrBuildTrack(preset: TouchSoundPreset): AudioTrack? {
        synchronized(tracks) {
            tracks[preset]?.let { return it }
        }
        val pcm = synthesizePresetPcm(preset) ?: return null
        val track = buildStaticTrack(pcm) ?: return null
        synchronized(tracks) {
            tracks[preset] = track
        }
        return track
    }

    private fun synthesizePresetPcm(preset: TouchSoundPreset): ShortArray? = when (preset) {
        TouchSoundPreset.NONE -> null
        // Smooth rising sine sweep (820Hz -> 1480Hz) with fast exponential decay (18ms).
        TouchSoundPreset.LIQUID_DROP -> {
            val sampleRate = SAMPLE_RATE
            val durationMs = 18.0
            val count = ((sampleRate * durationMs) / 1000.0).toInt().coerceAtLeast(64)
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val norm = i.toDouble() / count.toDouble()
                val freq = 820.0 + (1480.0 - 820.0) * (1.0 - exp(-norm * 4.2))
                phase += 2.0 * PI * freq / sampleRate.toDouble()
                val attack = (i / 18.0).coerceAtMost(1.0)
                val env = attack * exp(-norm * 5.2)
                val wave = 0.86 * sin(phase) + 0.14 * sin(phase * 2.0)
                samples[i] = clampSample(wave * env * 0.48)
            }
            samples
        }
        // Crisp damped high-mid burst (1150Hz + soft 240Hz body, 10ms).
        TouchSoundPreset.IOS_POP -> {
            val sampleRate = SAMPLE_RATE
            val durationMs = 10.0
            val count = ((sampleRate * durationMs) / 1000.0).toInt().coerceAtLeast(64)
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate.toDouble()
                val norm = i.toDouble() / count.toDouble()
                val attack = (i / 8.0).coerceAtMost(1.0)
                val bodyEnv = attack * exp(-norm * 4.8)
                val pingEnv = attack * exp(-norm * 8.2)
                val wave = 0.65 * sin(2.0 * PI * 1150.0 * t) * pingEnv +
                    0.45 * sin(2.0 * PI * 240.0 * t) * bodyEnv
                samples[i] = clampSample(wave * 0.56)
            }
            samples
        }
        // Sharp transient click (2200Hz, 4ms) + subtle low thock (190Hz, 12ms).
        TouchSoundPreset.MECHANICAL_CLICK -> {
            val sampleRate = SAMPLE_RATE
            val clickCount = ((sampleRate * 4.0) / 1000.0).toInt()
            val totalCount = ((sampleRate * 16.0) / 1000.0).toInt().coerceAtLeast(128)
            val thockStart = ((sampleRate * 3.0) / 1000.0).toInt()
            val thockLen = ((sampleRate * 12.0) / 1000.0).toInt().coerceAtLeast(64)
            val samples = ShortArray(totalCount)
            for (i in 0 until totalCount) {
                val t = i.toDouble() / sampleRate.toDouble()
                var v = 0.0
                if (i < clickCount) {
                    val cn = i.toDouble() / clickCount.toDouble()
                    val cAttack = (i / 4.0).coerceAtMost(1.0)
                    val cEnv = cAttack * exp(-cn * 5.8)
                    v += (0.80 * sin(2.0 * PI * 2200.0 * t) + 0.25 * sin(2.0 * PI * 4100.0 * t)) * cEnv * 0.58
                }
                if (i in thockStart until (thockStart + thockLen)) {
                    val ti = i - thockStart
                    val tn = ti.toDouble() / thockLen.toDouble()
                    val tAttack = (ti / 10.0).coerceAtMost(1.0)
                    val tEnv = tAttack * exp(-tn * 4.2)
                    v += sin(2.0 * PI * 190.0 * (ti.toDouble() / sampleRate.toDouble())) * tEnv * 0.52
                }
                samples[i] = clampSample(v)
            }
            samples
        }
        // Warm resonant wood-block harmonic (620Hz + 1240Hz, 22ms).
        TouchSoundPreset.ORCHARD_WOOD -> {
            val sampleRate = SAMPLE_RATE
            val durationMs = 22.0
            val count = ((sampleRate * durationMs) / 1000.0).toInt().coerceAtLeast(64)
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate.toDouble()
                val norm = i.toDouble() / count.toDouble()
                val attack = (i / 12.0).coerceAtMost(1.0)
                val envFund = attack * exp(-norm * 4.4)
                val envHarm = attack * exp(-norm * 8.0)
                val wave = 0.72 * sin(2.0 * PI * 620.0 * t) * envFund +
                    0.34 * sin(2.0 * PI * 1240.0 * t) * envHarm
                samples[i] = clampSample(wave * 0.50)
            }
            samples
        }
    }

    private fun clampSample(value: Double): Short =
        (value * Short.MAX_VALUE).toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()

    private fun buildStaticTrack(pcm: ShortArray): AudioTrack? = runCatching {
        val byteSize = pcm.size * 2
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val track = AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track
    }.getOrNull()

    companion object {
        private const val SAMPLE_RATE = 44100

        @Volatile
        private var instance: TactileClickPlayer? = null

        fun of(app: Context): TactileClickPlayer {
            instance?.let { return it }
            return synchronized(this) {
                instance ?: TactileClickPlayer(app.applicationContext).also { instance = it }
            }
        }
    }
}

// ── The motor ─────────────────────────────────────────────────────────────────

private class HapticDevice private constructor(
    private val vibrator: Vibrator,
    private val canCompose: Boolean,
    private val canComposeThud: Boolean,
    private val canScaleAmplitude: Boolean,
    private val systemHapticsEnabled: () -> Boolean,
) {
    private val compiled = HashMap<Triple<Haptic, HapticStrength, HapticStyle>, VibrationEffect>()

    fun play(haptic: Haptic, strength: HapticStrength, style: HapticStyle) {
        if (!systemHapticsEnabled()) return

        val key = Triple(haptic, strength, style)
        val effect = synchronized(compiled) {
            compiled.getOrPut(key) {
                val (beats, styleScale) = styledRhythmOf(haptic, style)
                compile(beats, strength.scaleMultiplier * styleScale, style)
            }
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                TouchVibration.send(vibrator, effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect, LEGACY_ATTRIBUTES)
            }
        }
    }

    private fun compile(beats: List<Beat>, multiplier: Float, style: HapticStyle): VibrationEffect = when {
        canCompose && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
            Primitives.compose(beats, multiplier, canComposeThud)
        canScaleAmplitude -> waveform(beats, multiplier, coarse = false, style = style)
        else -> waveform(beats.outerTwo(), multiplier, coarse = true, style = style)
    }

    private fun waveform(
        beats: List<Beat>,
        multiplier: Float,
        coarse: Boolean,
        style: HapticStyle
    ): VibrationEffect {
        val timings = LongArray(beats.size * 2)
        val amplitudes = IntArray(beats.size * 2)
        beats.forEachIndexed { i, beat ->
            val scaled = (beat.scale * multiplier).coerceIn(0.08f, 1.0f)
            timings[i * 2] = if (coarse) beat.gapMs.coerceAtLeast(if (i == 0) 0 else 20) else beat.gapMs
            timings[i * 2 + 1] = when {
                coarse -> coarsePulseMs(beat, scaled)
                style == HapticStyle.ORGANIC_PULSE -> (beat.kind.pulseMs + 8L).coerceIn(18L, 26L)
                style == HapticStyle.MECHANICAL_THOCK -> beat.kind.pulseMs.coerceIn(10L, 16L)
                style == HapticStyle.SOFT_VELVET -> beat.kind.pulseMs.coerceIn(9L, 12L)
                else -> beat.kind.pulseMs.coerceIn(8L, 14L)
            }
            amplitudes[i * 2] = 0
            amplitudes[i * 2 + 1] = (beat.kind.amplitude * beat.scale * multiplier).toInt().coerceIn(20, 255)
        }
        return if (coarse) {
            VibrationEffect.createWaveform(timings, -1)
        } else {
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        }
    }

    private fun coarsePulseMs(beat: Beat, scaled: Float): Long =
        (beat.kind.pulseMs * 2.5f * (0.6f + 0.4f * scaled)).toLong().coerceIn(18, 40)

    companion object {
        private fun List<Beat>.outerTwo(): List<Beat> =
            if (size > 2) listOf(first(), last()) else this

        private val LEGACY_ATTRIBUTES by lazy {
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        }

        @Volatile
        private var instance: HapticDevice? = null

        @Volatile
        private var probed = false

        fun of(app: Context): HapticDevice? {
            instance?.let { return it }
            synchronized(this) {
                if (probed) return instance
                probed = true
                instance = probe(app)
                return instance
            }
        }

        private fun probe(app: Context): HapticDevice? {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                app.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                app.getSystemService(Vibrator::class.java)
            }
            if (vibrator == null || !vibrator.hasVibrator()) return null

            val canCompose = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                Primitives.supportedBy(vibrator)
            val canComposeThud = canCompose && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                Primitives.thudSupportedBy(vibrator)

            return HapticDevice(
                vibrator = vibrator,
                canCompose = canCompose,
                canComposeThud = canComposeThud,
                canScaleAmplitude = vibrator.hasAmplitudeControl(),
                systemHapticsEnabled = systemHapticsWatcher(app),
            )
        }

        @Suppress("DEPRECATION")
        private fun systemHapticsWatcher(app: Context): () -> Boolean {
            val resolver = app.contentResolver
            val uri = Settings.System.getUriFor(Settings.System.HAPTIC_FEEDBACK_ENABLED)
            fun read() = Settings.System.getInt(
                resolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                1,
            ) != 0

            val enabled = AtomicBoolean(read())
            val observer = object : ContentObserver(null) {
                override fun onChange(selfChange: Boolean) {
                    enabled.set(read())
                }
            }
            runCatching { resolver.registerContentObserver(uri, false, observer) }
            return { enabled.get() }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.R)
private object Primitives {
    fun supportedBy(vibrator: Vibrator): Boolean = vibrator.areAllPrimitivesSupported(
        VibrationEffect.Composition.PRIMITIVE_TICK,
        VibrationEffect.Composition.PRIMITIVE_CLICK,
    )

    @RequiresApi(Build.VERSION_CODES.S)
    fun thudSupportedBy(vibrator: Vibrator): Boolean = vibrator.areAllPrimitivesSupported(
        VibrationEffect.Composition.PRIMITIVE_THUD,
    )

    fun compose(beats: List<Beat>, multiplier: Float, canComposeThud: Boolean): VibrationEffect {
        var composition = VibrationEffect.startComposition()
        beats.forEach { beat ->
            val scaled = (beat.scale * multiplier).coerceIn(0.08f, 1.0f)
            composition = composition.addPrimitive(
                beat.kind.primitive(canComposeThud),
                scaled,
                beat.gapMs.toInt(),
            )
        }
        return composition.compose()
    }

    private fun Beat.Kind.primitive(canComposeThud: Boolean): Int = when (this) {
        Beat.Kind.Tick -> VibrationEffect.Composition.PRIMITIVE_TICK
        Beat.Kind.Click -> VibrationEffect.Composition.PRIMITIVE_CLICK
        Beat.Kind.LowTick -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibrationEffect.Composition.PRIMITIVE_LOW_TICK
        } else {
            VibrationEffect.Composition.PRIMITIVE_TICK
        }
        Beat.Kind.Thud -> if (canComposeThud && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibrationEffect.Composition.PRIMITIVE_THUD
        } else {
            VibrationEffect.Composition.PRIMITIVE_CLICK
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object TouchVibration {
    private val attributes: VibrationAttributes = VibrationAttributes.Builder()
        .setUsage(VibrationAttributes.USAGE_TOUCH)
        .build()

    fun send(vibrator: Vibrator, effect: VibrationEffect) {
        vibrator.vibrate(effect, attributes)
    }
}
