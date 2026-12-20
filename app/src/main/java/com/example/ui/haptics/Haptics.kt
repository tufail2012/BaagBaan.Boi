package com.example.ui.haptics

import android.content.Context
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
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
 * A handle on the device's motor and optional tactile micro-click audio,
 * obtained with [rememberHaptics].
 *
 * Cheap to hold and cheap to call: the capability probe, compiled
 * [VibrationEffect]s (cached per `(Haptic, HapticStrength)` pair), and PCM
 * click buffers all live in process-wide singletons.
 */
class Haptics internal constructor(context: Context) {
    private val app = context.applicationContext

    fun play(haptic: Haptic, area: HapticArea = defaultAreaFor(haptic)) {
        if (!HapticScopePreferences.isEnabled(area)) return
        if (DisplayPreferences.tactileClickSoundEnabled) {
            TactileClickPlayer.of(app).play(haptic)
        }
        if (!DisplayPreferences.hapticsEnabled) return
        HapticDevice.of(app)?.play(haptic, DisplayPreferences.hapticStrength)
    }

    /** Plays a single preview vibration at an explicit strength (ignoring cached toggle timing). */
    fun playStrengthPreview(haptic: Haptic = Haptic.Select, strength: HapticStrength) {
        if (!HapticScopePreferences.isEnabled(HapticArea.NAV_AND_PILLS)) return
        if (DisplayPreferences.tactileClickSoundEnabled) {
            TactileClickPlayer.of(app).play(haptic)
        }
        if (!DisplayPreferences.hapticsEnabled) return
        HapticDevice.of(app)?.play(haptic, strength)
    }

    /** Plays an immediate soft tactile click sound preview regardless of master haptic state. */
    fun playClickPreview() {
        TactileClickPlayer.of(app).play(Haptic.Select)
    }
}

/** `val haptics = rememberHaptics()`, then `haptics.play(Haptic.Select)`. */
@Composable
fun rememberHaptics(): Haptics {
    val context = LocalContext.current
    return remember(context) { Haptics(context) }
}

/**
 * Dispatches a strength-scaled haptic for Compose's [androidx.compose.ui.hapticfeedback.HapticFeedback]
 * wrapper in `Theme.kt`.
 */
fun playSystemScaledHaptic(context: Context, isLongPress: Boolean) {
    if (!DisplayPreferences.hapticsEnabled) return
    val haptic = if (isLongPress) Haptic.Select else Haptic.Tick
    val area = if (isLongPress) HapticArea.CARDS_AND_GESTURES else HapticArea.NAV_AND_PILLS
    if (!HapticScopePreferences.isEnabled(area)) return
    if (DisplayPreferences.tactileClickSoundEnabled) {
        TactileClickPlayer.of(context.applicationContext).play(haptic)
    }
    HapticDevice.of(context.applicationContext)?.play(haptic, DisplayPreferences.hapticStrength)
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
    }
}

private fun rhythmOf(haptic: Haptic): List<Beat> = when (haptic) {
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

// ── Tactile micro-click sound synthesizer ─────────────────────────────────────

/**
 * Generates and plays ultra-soft ~8ms woody/glass impulse clicks asynchronously
 * using [AudioTrack] (`USAGE_ASSISTANCE_SONIFICATION`). Respects the system
 * ringer mode so Silent and Vibrate phones never emit audio.
 */
private class TactileClickPlayer private constructor(private val app: Context) {
    private val audioManager: AudioManager? =
        runCatching { app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "TactileClickAudio").apply { isDaemon = true }
    }

    private val tickTrack: AudioTrack? by lazy {
        buildStaticTrack(synthesizeClickPcm(freq1 = 1950.0, freq2 = 3650.0, durationMs = 7.5, gain = 0.18f))
    }

    private val clickTrack: AudioTrack? by lazy {
        buildStaticTrack(synthesizeClickPcm(freq1 = 1480.0, freq2 = 2920.0, durationMs = 8.5, gain = 0.26f))
    }

    private val errorTrack: AudioTrack? by lazy {
        buildStaticTrack(synthesizeClickPcm(freq1 = 620.0, freq2 = 980.0, durationMs = 10.5, gain = 0.20f))
    }

    fun play(haptic: Haptic) {
        val manager = audioManager ?: return
        val ringerMode = runCatching { manager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_SILENT)
        if (ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        executor.execute {
            runCatching {
                val track = when (haptic) {
                    Haptic.Tick, Haptic.ToggleOff, Haptic.Pause -> tickTrack
                    Haptic.Error -> errorTrack
                    else -> clickTrack
                } ?: return@runCatching
                if (track.state != AudioTrack.STATE_INITIALIZED) return@runCatching
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.reloadStaticData()
                track.play()
            }
        }
    }

    private fun synthesizeClickPcm(
        freq1: Double,
        freq2: Double,
        durationMs: Double,
        gain: Float
    ): ShortArray {
        val sampleRate = 44100
        val count = ((sampleRate * durationMs) / 1000.0).toInt().coerceAtLeast(64)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate.toDouble()
            val norm = i.toDouble() / count.toDouble()
            // Fast initial transient with smooth exponential decay for a crisp woody/glass tap.
            val attack = (i / 10.0).coerceAtMost(1.0)
            val env = attack * exp(-norm * 6.4)
            val wave = 0.68 * sin(2.0 * PI * freq1 * t) + 0.32 * sin(2.0 * PI * freq2 * t)
            val value = (wave * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            samples[i] = value.toShort()
        }
        return samples
    }

    private fun buildStaticTrack(pcm: ShortArray): AudioTrack? = runCatching {
        val sampleRate = 44100
        val byteSize = pcm.size * 2
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = AudioFormat.Builder()
            .setSampleRate(sampleRate)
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
    private val canScaleAmplitude: Boolean,
    private val systemHapticsEnabled: () -> Boolean,
) {
    private val compiled = HashMap<Pair<Haptic, HapticStrength>, VibrationEffect>()

    fun play(haptic: Haptic, strength: HapticStrength) {
        if (!systemHapticsEnabled()) return

        val key = haptic to strength
        val effect = synchronized(compiled) {
            compiled.getOrPut(key) { compile(rhythmOf(haptic), strength.scaleMultiplier) }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            TouchVibration.send(vibrator, effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, LEGACY_ATTRIBUTES)
        }
    }

    private fun compile(beats: List<Beat>, multiplier: Float): VibrationEffect = when {
        canCompose && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
            Primitives.compose(beats, multiplier)
        canScaleAmplitude -> waveform(beats, multiplier, coarse = false)
        else -> waveform(beats.outerTwo(), multiplier, coarse = true)
    }

    private fun waveform(beats: List<Beat>, multiplier: Float, coarse: Boolean): VibrationEffect {
        val timings = LongArray(beats.size * 2)
        val amplitudes = IntArray(beats.size * 2)
        beats.forEachIndexed { i, beat ->
            val scaled = (beat.scale * multiplier).coerceIn(0.08f, 1.0f)
            timings[i * 2] = if (coarse) beat.gapMs.coerceAtLeast(if (i == 0) 0 else 20) else beat.gapMs
            timings[i * 2 + 1] = if (coarse) coarsePulseMs(beat, scaled) else beat.kind.pulseMs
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

            return HapticDevice(
                vibrator = vibrator,
                canCompose = canCompose,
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

    fun compose(beats: List<Beat>, multiplier: Float): VibrationEffect {
        var composition = VibrationEffect.startComposition()
        beats.forEach { beat ->
            val scaled = (beat.scale * multiplier).coerceIn(0.08f, 1.0f)
            composition = composition.addPrimitive(
                beat.kind.primitive(),
                scaled,
                beat.gapMs.toInt(),
            )
        }
        return composition.compose()
    }

    private fun Beat.Kind.primitive(): Int = when (this) {
        Beat.Kind.Tick -> VibrationEffect.Composition.PRIMITIVE_TICK
        Beat.Kind.Click -> VibrationEffect.Composition.PRIMITIVE_CLICK
        Beat.Kind.LowTick -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibrationEffect.Composition.PRIMITIVE_LOW_TICK
        } else {
            VibrationEffect.Composition.PRIMITIVE_TICK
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
