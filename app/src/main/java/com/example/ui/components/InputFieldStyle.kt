package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.animation.IosMotion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.AppThemeMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import dev.chrisbanes.haze.materials.HazeMaterials
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.kyant.backdrop.Backdrop
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape

/**
 * Forwarding function to single source of truth in Color.kt
 */
fun getSectionAccentColor(
    section: String,
    customPaletteColor: Color? = null,
    defaultColor: Color = com.example.ui.theme.AgriRedPrimary
): Color = com.example.ui.theme.getSectionAccentColor(section, customPaletteColor, defaultColor)

/**
 * Standard keyboard options for text fields that expect natural word capitalization.
 * Sends TYPE_TEXT_FLAG_CAP_WORDS to Android IMEs (Gboard, Samsung Keyboard, etc.)
 */
val AppDefaultWordKeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.Words,
    autoCorrectEnabled = true,
    keyboardType = KeyboardType.Text
)

/**
 * Pure, non-destructive natural word capitalization.
 * Capitalizes the first character of each word (following whitespace, start of string)
 * without altering length, erasing characters, or shifting cursor offsets.
 */
fun capitalizeWordsNaturally(input: String): String {
    if (input.isEmpty()) return input
    val chars = input.toCharArray()
    var capitalizeNext = true
    for (i in chars.indices) {
        val c = chars[i]
        if (c.isWhitespace()) {
            capitalizeNext = true
        } else if (capitalizeNext && c.isLetter()) {
            chars[i] = c.uppercaseChar()
            capitalizeNext = false
        } else {
            capitalizeNext = false
        }
    }
    return String(chars)
}

fun capitalizeWordsNaturally(value: TextFieldValue): TextFieldValue {
    val capitalizedText = capitalizeWordsNaturally(value.text)
    return if (capitalizedText == value.text) {
        value
    } else {
        value.copy(text = capitalizedText)
    }
}

private const val KINETIC_GLYPH_DURATION_MS = 280L
private const val KINETIC_MAX_ACTIVE_GLYPHS = 6

private data class ActiveGlyphAnim(
    val start: Int,
    val end: Int,
    val startTimeMs: Long
)

/**
 * 120Hz-smooth "Kinetic Ink-Bloom Wave" multi-character typing animation.
 *
 * Tracks up to 6 overlapping inserted glyph ranges so fast typing produces a fluid,
 * rolling wave of scale overshoot, vertical ink-drop baseline lift, palette ink-bloom
 * color reveal, and subtle font-weight pop. Always preserves the base OffsetMapping 1:1
 * so cursor position, selection handles, and Samsung/Gboard IME composition never desync.
 * Stops its frame clock automatically as soon as all active glyphs finish (0 idle CPU).
 */
@Composable
fun rememberKineticTypingTransformation(
    text: String,
    accentColor: Color,
    baseTextColor: Color = if (isAppInDarkMode()) Color.White else Color(0xFF0F172A),
    baseTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = LocalTextStyle.current
): VisualTransformation {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (reducedMotion) return baseTransformation

    var previousText by remember { mutableStateOf(text) }
    var activeAnimations by remember { mutableStateOf<List<ActiveGlyphAnim>>(emptyList()) }
    var frameTimeMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(text) {
        if (text == previousText) return@LaunchedEffect
        val oldText = previousText
        previousText = text

        if (text.isEmpty()) {
            activeAnimations = emptyList()
            return@LaunchedEffect
        }

        // Common prefix
        var prefixLen = 0
        while (prefixLen < oldText.length && prefixLen < text.length && oldText[prefixLen] == text[prefixLen]) {
            prefixLen++
        }

        if (text.length > oldText.length) {
            // Common suffix
            var suffixOld = oldText.length - 1
            var suffixNew = text.length - 1
            while (suffixOld >= prefixLen && suffixNew >= prefixLen && oldText[suffixOld] == text[suffixNew]) {
                suffixOld--
                suffixNew--
            }
            val insertStart = prefixLen
            val insertEnd = suffixNew + 1
            if (insertStart < insertEnd) {
                val delta = insertEnd - insertStart
                val now = SystemClock.uptimeMillis()
                val shifted = activeAnimations.mapNotNull { anim ->
                    if ((now - anim.startTimeMs) >= KINETIC_GLYPH_DURATION_MS) return@mapNotNull null
                    when {
                        anim.end <= insertStart -> anim
                        anim.start >= insertStart -> anim.copy(start = anim.start + delta, end = anim.end + delta)
                        else -> anim.copy(end = anim.end + delta)
                    }
                }
                activeAnimations = (shifted + ActiveGlyphAnim(insertStart, insertEnd, now))
                    .takeLast(KINETIC_MAX_ACTIVE_GLYPHS)
                frameTimeMs = now
            }
        } else {
            // Deletion / shrink: immediately clear or clamp affected active ranges for instant response
            activeAnimations = activeAnimations.mapNotNull { anim ->
                if (anim.start >= prefixLen || anim.end > text.length) null else anim
            }
        }
    }

    LaunchedEffect(activeAnimations.isNotEmpty()) {
        if (activeAnimations.isEmpty()) return@LaunchedEffect
        while (activeAnimations.isNotEmpty()) {
            withFrameMillis {
                val now = SystemClock.uptimeMillis()
                frameTimeMs = now
                val remaining = activeAnimations.filter { (now - it.startTimeMs) < KINETIC_GLYPH_DURATION_MS }
                if (remaining.size != activeAnimations.size) {
                    activeAnimations = remaining
                }
            }
        }
    }

    val currentAnims = activeAnimations
    val currentNow = frameTimeMs

    return remember(baseTransformation, accentColor, baseTextColor, textStyle, currentAnims, currentNow) {
        if (currentAnims.isEmpty()) {
            baseTransformation
        } else {
            VisualTransformation { originalText ->
                val baseTransformed = baseTransformation.filter(originalText)
                val transformedStr = baseTransformed.text.text
                if (transformedStr.isEmpty()) return@VisualTransformation baseTransformed

                val baseFontSizeSp = if (textStyle.fontSize.isSpecified) textStyle.fontSize.value else 16f
                val baseWeight = textStyle.fontWeight ?: FontWeight.Normal
                val builder = AnnotatedString.Builder(transformedStr)
                var appliedAny = false

                for (anim in currentAnims) {
                    val elapsed = (currentNow - anim.startTimeMs).coerceAtLeast(0L)
                    if (elapsed >= KINETIC_GLYPH_DURATION_MS) continue
                    val safeStart = anim.start.coerceIn(0, transformedStr.length)
                    val safeEnd = anim.end.coerceIn(safeStart, transformedStr.length)
                    if (safeStart >= safeEnd) continue

                    val t = (elapsed.toFloat() / KINETIC_GLYPH_DURATION_MS.toFloat()).coerceIn(0f, 1f)

                    // Damped spring-like overshoot scale: 0.72f -> ~1.16f at t=0.42f -> 1.0f at t=1.0f
                    val scale = if (t < 0.42f) {
                        val u = t / 0.42f
                        val easeOut = 1f - (1f - u) * (1f - u) * (1f - u)
                        0.72f + (1.16f - 0.72f) * easeOut
                    } else {
                        val u = (t - 0.42f) / 0.58f
                        val settle = 1f - (1f - u) * (1f - u)
                        1.16f + (1.0f - 1.16f) * settle
                    }

                    // Vertical "Ink Drop / Baseline Lift": +0.22f -> -0.04f landing dip -> 0.0f
                    val lift = if (t < 0.45f) {
                        val u = t / 0.45f
                        val easeOut = 1f - (1f - u) * (1f - u)
                        0.22f + (-0.04f - 0.22f) * easeOut
                    } else {
                        val u = (t - 0.45f) / 0.55f
                        val settle = 1f - (1f - u) * (1f - u)
                        -0.04f + (0.0f - (-0.04f)) * settle
                    }

                    // Ink-Bloom Color Reveal: alpha 0.25 -> 1.0 in first 35%, accent -> baseTextColor smooth bloom
                    val alpha = (0.25f + 0.75f * (t / 0.35f).coerceIn(0f, 1f)).coerceIn(0.25f, 1f)
                    val colorProgress = (t * t * (3f - 2f * t)).coerceIn(0f, 1f)
                    val animatedColor = lerp(accentColor, baseTextColor, colorProgress).copy(alpha = alpha)

                    val popWeight = when {
                        t < 0.45f -> FontWeight.Bold
                        t < 0.78f -> FontWeight.Medium
                        else -> baseWeight
                    }

                    builder.addStyle(
                        style = SpanStyle(
                            color = animatedColor,
                            fontSize = (baseFontSizeSp * scale).sp,
                            baselineShift = BaselineShift(lift),
                            fontWeight = popWeight
                        ),
                        start = safeStart,
                        end = safeEnd
                    )
                    appliedAny = true
                }

                if (appliedAny) {
                    TransformedText(
                        text = builder.toAnnotatedString(),
                        offsetMapping = baseTransformed.offsetMapping
                    )
                } else {
                    baseTransformed
                }
            }
        }
    }
}

/**
 * Legacy wrapper forwarding to [rememberKineticTypingTransformation].
 */
@Composable
fun rememberTypingAnimationTransformation(
    text: String,
    baseTransformation: VisualTransformation = VisualTransformation.None,
    baseTextColor: Color = if (isAppInDarkMode()) Color.White else Color(0xFF0F172A),
    textStyle: TextStyle = LocalTextStyle.current
): VisualTransformation = rememberKineticTypingTransformation(
    text = text,
    accentColor = MaterialTheme.colorScheme.primary,
    baseTextColor = baseTextColor,
    baseTransformation = baseTransformation,
    textStyle = textStyle
)

/**
 * Subtle 180ms GPU-only expanding accent border highlight pulse triggered whenever
 * a character is typed while the input field is focused (zero layout shift).
 */
@Composable
fun Modifier.kineticKeystrokePulse(
    textLength: Int,
    isFocused: Boolean = LocalStudioFieldController.current?.isFocused ?: false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = appInputShape()
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    // Skip keystroke border pulse when global animations or keystroke pulse are disabled.
    if (reducedMotion || !com.example.ui.theme.DisplayPreferences.animationsEnabled || !com.example.ui.theme.DisplayPreferences.keystrokePulseEnabled) return this

    var prevLength by remember { mutableIntStateOf(textLength) }
    val pulseAnim = remember { Animatable(0f) }

    LaunchedEffect(textLength) {
        val grew = textLength > prevLength
        prevLength = textLength
        if (grew && isFocused) {
            pulseAnim.snapTo(1f)
            pulseAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 180,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    return this.drawWithContent {
        drawContent()
        val p = pulseAnim.value
        if (p > 0.001f) {
            val strokePx = 1.5.dp.toPx() + (1f - p) * 2.5.dp.toPx()
            val half = strokePx / 2f
            // Stroke ko box ke andar rakhne ke liye outline ko half stroke width se andar shift karte hain
            val insetSize = Size(size.width - strokePx, size.height - strokePx)
            val outline = shape.createOutline(insetSize, layoutDirection, this)
            translate(left = half, top = half) {
                drawOutline(
                    outline = outline,
                    color = accentColor.copy(alpha = p * 0.62f),
                    style = Stroke(width = strokePx)
                )
            }
        }
    }
}

/**
 * Reusable application-wide OutlinedTextField that defaults to natural word capitalization
 * and elevated styling across all themes.
 */
@Composable
fun AppOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = AppDefaultWordKeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = appInputShape(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    colors: TextFieldColors = elevatedInputFieldColors(accentColor = accentColor),
    autoCapitalizeWords: Boolean = true
) {
    val isDark = isAppInDarkMode()
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val isFieldFocused by interactionSource.collectIsFocusedAsState()
    val animatedTransformation = rememberKineticTypingTransformation(
        text = value,
        accentColor = accentColor,
        baseTextColor = textPrimary,
        baseTransformation = visualTransformation,
        textStyle = textStyle
    )

    val typingHaptics = com.example.ui.haptics.rememberHaptics()
    val currentTextLength = androidx.compose.runtime.rememberUpdatedState(value.length)
    val effectiveOnValueChange: (String) -> Unit = remember(onValueChange, keyboardOptions, autoCapitalizeWords, typingHaptics) {
        { raw ->
            if (raw.length > currentTextLength.value &&
                com.example.ui.theme.HapticScopePreferences.isEnabled(com.example.ui.theme.HapticArea.TYPING_AND_INPUTS)
            ) {
                typingHaptics.play(com.example.ui.haptics.Haptic.Tick, com.example.ui.theme.HapticArea.TYPING_AND_INPUTS)
            }
            val shouldAutoCapitalize = autoCapitalizeWords &&
                keyboardOptions.capitalization == KeyboardCapitalization.Words &&
                (keyboardOptions.keyboardType == KeyboardType.Text || keyboardOptions.keyboardType == KeyboardType.Unspecified)
            if (shouldAutoCapitalize) {
                onValueChange(capitalizeWordsNaturally(raw))
            } else {
                onValueChange(raw)
            }
        }
    }

    val inputFieldStyle = com.example.ui.theme.DisplayPreferences.inputFieldStyle
    when (inputFieldStyle) {
        com.example.ui.theme.InputFieldStyleOption.AUTO -> {
            OutlinedTextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .boundedFormFieldRipple(
                        shape = shape,
                        accentColor = accentColor,
                        interactionSource = interactionSource,
                        enabled = enabled
                    )
                    .kineticKeystrokePulse(
                        textLength = value.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = shape,
                colors = colors
            )
        }
        com.example.ui.theme.InputFieldStyleOption.OUTLINED -> {
            val outlinedColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = accentColor,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = MaterialTheme.colorScheme.error,
                cursorColor = accentColor,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            )
            OutlinedTextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .bringIntoViewOnFocus()
                    .kineticKeystrokePulse(
                        textLength = value.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = shape,
                colors = outlinedColors
            )
        }
        com.example.ui.theme.InputFieldStyleOption.FILLED -> {
            val fillAlpha = if (isDark) 0.45f else 0.55f
            val fillColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = fillAlpha)
            val filledColors = TextFieldDefaults.colors(
                focusedContainerColor = fillColor,
                unfocusedContainerColor = fillColor,
                disabledContainerColor = fillColor.copy(alpha = fillAlpha * 0.6f),
                errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                focusedIndicatorColor = accentColor,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                errorIndicatorColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = accentColor,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = MaterialTheme.colorScheme.error,
                cursorColor = accentColor,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            )
            TextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .bringIntoViewOnFocus()
                    .kineticKeystrokePulse(
                        textLength = value.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = shape,
                colors = filledColors
            )
        }
        com.example.ui.theme.InputFieldStyleOption.UNDERLINED -> {
            val underlinedColors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = accentColor,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                errorIndicatorColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = accentColor,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = MaterialTheme.colorScheme.error,
                cursorColor = accentColor,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            )
            TextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .bringIntoViewOnFocus()
                    .kineticKeystrokePulse(
                        textLength = value.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = androidx.compose.ui.graphics.RectangleShape,
                colors = underlinedColors
            )
        }
    }
}

/**
 * TextFieldValue overload of AppOutlinedTextField
 */
@Composable
fun AppOutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = AppDefaultWordKeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = appInputShape(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    colors: TextFieldColors = elevatedInputFieldColors(accentColor = accentColor),
    autoCapitalizeWords: Boolean = true
) {
    val isDark = isAppInDarkMode()
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val isFieldFocused by interactionSource.collectIsFocusedAsState()
    val animatedTransformation = rememberKineticTypingTransformation(
        text = value.text,
        accentColor = accentColor,
        baseTextColor = textPrimary,
        baseTransformation = visualTransformation,
        textStyle = textStyle
    )

    val typingHaptics = com.example.ui.haptics.rememberHaptics()
    val currentTextLength = androidx.compose.runtime.rememberUpdatedState(value.text.length)
    val effectiveOnValueChange: (TextFieldValue) -> Unit = remember(onValueChange, keyboardOptions, autoCapitalizeWords, typingHaptics) {
        { raw ->
            if (raw.text.length > currentTextLength.value &&
                com.example.ui.theme.HapticScopePreferences.isEnabled(com.example.ui.theme.HapticArea.TYPING_AND_INPUTS)
            ) {
                typingHaptics.play(com.example.ui.haptics.Haptic.Tick, com.example.ui.theme.HapticArea.TYPING_AND_INPUTS)
            }
            val shouldAutoCapitalize = autoCapitalizeWords &&
                keyboardOptions.capitalization == KeyboardCapitalization.Words &&
                (keyboardOptions.keyboardType == KeyboardType.Text || keyboardOptions.keyboardType == KeyboardType.Unspecified)
            if (shouldAutoCapitalize) {
                onValueChange(capitalizeWordsNaturally(raw))
            } else {
                onValueChange(raw)
            }
        }
    }

    val inputFieldStyle = com.example.ui.theme.DisplayPreferences.inputFieldStyle
    when (inputFieldStyle) {
        com.example.ui.theme.InputFieldStyleOption.AUTO -> {
            OutlinedTextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .boundedFormFieldRipple(
                        shape = shape,
                        accentColor = accentColor,
                        interactionSource = interactionSource,
                        enabled = enabled
                    )
                    .kineticKeystrokePulse(
                        textLength = value.text.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = shape,
                colors = colors
            )
        }
        com.example.ui.theme.InputFieldStyleOption.OUTLINED -> {
            val outlinedColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = accentColor,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = MaterialTheme.colorScheme.error,
                cursorColor = accentColor,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            )
            OutlinedTextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .bringIntoViewOnFocus()
                    .kineticKeystrokePulse(
                        textLength = value.text.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = shape,
                colors = outlinedColors
            )
        }
        com.example.ui.theme.InputFieldStyleOption.FILLED -> {
            val fillAlpha = if (isDark) 0.45f else 0.55f
            val fillColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = fillAlpha)
            val filledColors = TextFieldDefaults.colors(
                focusedContainerColor = fillColor,
                unfocusedContainerColor = fillColor,
                disabledContainerColor = fillColor.copy(alpha = fillAlpha * 0.6f),
                errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                focusedIndicatorColor = accentColor,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                errorIndicatorColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = accentColor,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = MaterialTheme.colorScheme.error,
                cursorColor = accentColor,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            )
            TextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .bringIntoViewOnFocus()
                    .kineticKeystrokePulse(
                        textLength = value.text.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = shape,
                colors = filledColors
            )
        }
        com.example.ui.theme.InputFieldStyleOption.UNDERLINED -> {
            val underlinedColors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = accentColor,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                errorIndicatorColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = accentColor,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = MaterialTheme.colorScheme.error,
                cursorColor = accentColor,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            )
            TextField(
                value = value,
                onValueChange = effectiveOnValueChange,
                modifier = modifier
                    .bringIntoViewOnFocus()
                    .kineticKeystrokePulse(
                        textLength = value.text.length,
                        isFocused = isFieldFocused,
                        accentColor = accentColor,
                        shape = shape
                    ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = animatedTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                interactionSource = interactionSource,
                shape = androidx.compose.ui.graphics.RectangleShape,
                colors = underlinedColors
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.bringIntoViewOnFocus(): Modifier {
    val scope = rememberCoroutineScope()
    val requester = remember { BringIntoViewRequester() }
    return this
        .bringIntoViewRequester(requester)
        .onFocusEvent { focusState ->
            if (focusState.isFocused) {
                scope.launch {
                    requester.bringIntoView()
                }
            }
        }
}

@Composable
fun isAppInDarkMode(): Boolean {
    return MaterialTheme.colorScheme.surface.luminance() < 0.5f || MaterialTheme.colorScheme.background.luminance() < 0.5f
}

@Composable
fun isAppInAmoledMode(): Boolean {
    val bg = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    return bg == Color.Black || bg == Color(0xFF000000) || (surface.luminance() < 0.04f && bg.luminance() < 0.04f)
}

/**
 * Clean interaction helper for form fields.
 */
@Composable
fun Modifier.centerWaterRipple(
    shape: Shape = appInputShape(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true
): Modifier = this

/**
 * Modifier extension to apply clean frosted glass background and focus handling to form fields.
 * Maintains a clean, semi-transparent frosted glass backdrop with uniform opacity.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.boundedFormFieldRipple(
    shape: Shape = appInputShape(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    rippleColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier {
    val isDark = isAppInDarkMode()
    val isInteractionFocused by interactionSource.collectIsFocusedAsState()
    var isEventFocused by remember { mutableStateOf(false) }
    val effectiveIsFocused = isInteractionFocused || isEventFocused

    val baseMod = this
        .bringIntoViewOnFocus()
        .onFocusEvent { focusState ->
            isEventFocused = focusState.isFocused || focusState.hasFocus
        }
        .glassCardBackground(
            isDark = isDark,
            accentColor = accentColor,
            shape = shape,
            isFocused = effectiveIsFocused
        )
    return if (onClick != null) {
        baseMod.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        baseMod
    }
}

/**
 * Flat elevation helper (zero unwanted grey shadows or top shades).
 */
fun Modifier.drawElevatedShadow(
    shape: Shape = RoundedCornerShape(14.dp),
    isDark: Boolean = false,
    offsetY: Dp = 0.dp,
    blurRadius: Dp = 0.dp,
    elevationAlphaScale: Float = 1.0f
): Modifier = this

fun Modifier.elevated3dShadow(
    shape: Shape = RoundedCornerShape(14.dp),
    isDark: Boolean = false,
    offsetY: Dp = 0.dp,
    blurRadius: Dp = 0.dp
): Modifier = this

@Composable
fun elevatedInputFieldColors(
    isDark: Boolean = isAppInDarkMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary
): TextFieldColors {
    val isMatteStudio = LocalMatteStudioForm.current
    val textPrimary = if (isMatteStudio) matteStudioPrimaryText(isDark) else if (isDark) Color.White else Color.Black
    val textSecondary = if (isMatteStudio) matteStudioSecondaryText(isDark) else if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    val labelUnfocused = if (isMatteStudio) matteStudioSecondaryText(isDark) else if (isDark) Color(0xFFF1F5F9) else Color(0xFF334155)
    val unfocusedIconColor = if (isMatteStudio) matteStudioSecondaryText(isDark) else accentColor

    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        focusedTextColor = textPrimary,
        unfocusedTextColor = textPrimary,
        disabledTextColor = textSecondary.copy(alpha = 0.6f),
        errorTextColor = textPrimary,
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLabelColor = accentColor,
        unfocusedLabelColor = labelUnfocused,
        disabledLabelColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
        errorLabelColor = MaterialTheme.colorScheme.error,
        cursorColor = accentColor,
        errorCursorColor = MaterialTheme.colorScheme.error,
        focusedLeadingIconColor = accentColor,
        unfocusedLeadingIconColor = unfocusedIconColor,
        disabledLeadingIconColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
        errorLeadingIconColor = MaterialTheme.colorScheme.error,
        focusedTrailingIconColor = accentColor,
        unfocusedTrailingIconColor = if (isMatteStudio) textSecondary else accentColor,
        disabledTrailingIconColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
        errorTrailingIconColor = MaterialTheme.colorScheme.error,
        focusedPlaceholderColor = textSecondary,
        unfocusedPlaceholderColor = textSecondary,
        disabledPlaceholderColor = textSecondary.copy(alpha = 0.5f),
        errorPlaceholderColor = textSecondary,
        focusedPrefixColor = textPrimary,
        unfocusedPrefixColor = textPrimary,
        focusedSuffixColor = textPrimary,
        unfocusedSuffixColor = textPrimary,
        focusedSupportingTextColor = textSecondary,
        unfocusedSupportingTextColor = textSecondary,
        errorSupportingTextColor = MaterialTheme.colorScheme.error
    )
}

/**
 * Clean Backdrop Modifier for Input Fields, Selectors, and Cards.
 * In Dark Mode, provides a rich glossy dark bevel card with top specular highlight,
 * perfectly matching the reference screenshot.
 */
@Composable
fun Modifier.glassCardBackground(
    isDark: Boolean = isAppInDarkMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape? = null,
    cornerRadius: Dp? = null,
    themeMode: AppThemeMode? = null,
    elevation: Dp = 0.dp,
    borderWidth: Dp = 1.dp,
    flatStyle: Boolean = true,
    isFocused: Boolean = false,
    hazeState: HazeState? = null
): Modifier {
    val effectiveShape = shape ?: if (cornerRadius != null) RoundedCornerShape(cornerRadius) else appInputShape()
    if (LocalMatteStudioForm.current) {
        val matteAmoled = when (themeMode) {
            AppThemeMode.AMOLED -> true
            AppThemeMode.DARK, AppThemeMode.LIGHT -> false
            AppThemeMode.SYSTEM, null -> isAppInAmoledMode()
        }
        val matteDark = isDark || matteAmoled
        val matteShape = shape ?: appInputShape()
        val matteBg = if (isFocused) {
            matteStudioInputFocusedFillColor(accentColor = accentColor, isDark = matteDark, isAmoled = matteAmoled)
        } else {
            matteStudioInputFillColor(isDark = matteDark, isAmoled = matteAmoled, accentColor = accentColor)
        }
        val matteBorder = matteStudioInputBorderColor(
            isDark = matteDark,
            isAmoled = matteAmoled,
            isFocused = isFocused,
            accentColor = accentColor
        )
        return this
            .clip(matteShape)
            .background(matteBg, matteShape)
            .border(if (isFocused) 2.dp else 1.1.dp, matteBorder, matteShape)
    }
    if (com.example.ui.theme.MaterialLookPreference.enabled) {
        val m3Shape = if (cornerRadius != null && shape == null) RoundedCornerShape(cornerRadius) else effectiveShape
        val m3BorderColor = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        return this
            .clip(m3Shape)
            .background(MaterialTheme.colorScheme.surfaceContainer, m3Shape)
            .border(if (isFocused) 1.5.dp else 0.5.dp, m3BorderColor, m3Shape)
    }
    if (!com.example.ui.theme.LiquidGlassPreference.enabled) {
        val flatIsAmoled = when (themeMode) {
            AppThemeMode.AMOLED -> true
            AppThemeMode.DARK, AppThemeMode.LIGHT -> false
            AppThemeMode.SYSTEM, null -> isAppInAmoledMode()
        }
        val flatBg = if (flatIsAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
        val flatBorder = if (isFocused) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        return this
            .clip(effectiveShape)
            .background(flatBg, effectiveShape)
            .border(if (isFocused) 1.5.dp else 0.75.dp, flatBorder, effectiveShape)
    }

    val effectiveIsAmoled = when (themeMode) {
        AppThemeMode.AMOLED -> true
        AppThemeMode.DARK, AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM, null -> isAppInAmoledMode()
    }
    val effectiveIsDark = when (themeMode) {
        AppThemeMode.AMOLED, AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM, null -> isDark || effectiveIsAmoled
    }

    // Auto-detect focus-within on the input container
    var internalFocusState by remember { mutableStateOf(false) }
    val effectiveIsFocused = isFocused || internalFocusState

    // Animated transition between focused and unfocused states (tween 250ms)
    val focusProgress by animateFloatAsState(
        targetValue = if (effectiveIsFocused) 1f else 0f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "inputFieldFocusProgress"
    )

    // Animated continuous rotation for chromatic light ring (0f to 360f, 3000ms duration, LinearEasing, infinite repeat)
    val infiniteTransition = rememberInfiniteTransition(label = "prismaticRingTransition")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prismaticRotationAngle"
    )

    // Base elevation shadow
    val shadowModifier = if (elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
            shape = effectiveShape,
            spotColor = Color.Black.copy(alpha = if (effectiveIsDark) 0.35f else 0.08f),
            ambientColor = Color.Black.copy(alpha = if (effectiveIsDark) 0.20f else 0.04f)
        )
    } else {
        Modifier
    }

    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current

    val hazeStyle = remember(effectiveIsDark, effectiveIsAmoled) {
        HazeStyle(
            backgroundColor = Color.Transparent,
            blurRadius = 16.dp, // backdrop-filter: blur(16px)
            tints = listOf(
                HazeTint(
                    color = if (effectiveIsAmoled) Color.Black.copy(alpha = 0.08f)
                    else if (effectiveIsDark) Color(0xFF14121B).copy(alpha = 0.08f)
                    else Color.White.copy(alpha = 0.05f)
                )
            ),
            noiseFactor = 0f
        )
    }

    // Interior Content Background:
    // Strictly neutral and constant - zero fill, tint, or color overlay inside the text input box when focused.
    val cardBgBrush = if (effectiveIsDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E1C24).copy(alpha = 0.70f),
                Color(0xFF1E1C24).copy(alpha = 0.85f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.80f),
                Color.White.copy(alpha = 0.60f)
            )
        )
    }

    return this
        .onFocusEvent { focusState ->
            internalFocusState = focusState.isFocused || focusState.hasFocus
        }
        .then(shadowModifier)
        // Outer Glow: Diffused edge stroke behind the border with animated sweep gradient (alpha 0.35f-0.45f) and blur
        // Strict Constraint: Do NOT draw inside the bounds of the text field. Glow strictly disperses outward.
        .drawBehind {
            if (focusProgress > 0.001f) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f

                val cornerR = if (effectiveShape is RoundedCornerShape) {
                    effectiveShape.topStart.toPx(size, this@drawBehind)
                } else {
                    cornerRadius?.toPx() ?: 16.dp.toPx()
                }

                // Strict Constraint: Subtract the text field interior so glow ONLY bleeds outward
                val innerFieldPath = Path().apply {
                    if (effectiveShape is RoundedCornerShape) {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(0f, 0f, w, h),
                                cornerRadius = CornerRadius(cornerR, cornerR)
                            )
                        )
                    } else {
                        val outline = effectiveShape.createOutline(size, layoutDirection, this@drawBehind)
                        addOutline(outline)
                    }
                }

                clipPath(path = innerFieldPath, clipOp = ClipOp.Difference) {
                    val colorStops = floatArrayOf(0.0f, 0.25f, 0.5f, 0.75f, 1.0f)
                    val glowAlpha = (0.40f * focusProgress).coerceIn(0f, 1f)
                    val glowColorsInt = intArrayOf(
                        android.graphics.Color.argb((glowAlpha * 255).toInt(), 0xFF, 0x33, 0x66),
                        android.graphics.Color.argb((glowAlpha * 255).toInt(), 0xFF, 0x99, 0x00),
                        android.graphics.Color.argb((glowAlpha * 255).toInt(), 0x33, 0xCC, 0xFF),
                        android.graphics.Color.argb((glowAlpha * 255).toInt(), 0x99, 0x33, 0xFF),
                        android.graphics.Color.argb((glowAlpha * 255).toInt(), 0xFF, 0x33, 0x66)
                    )

                    val matrix = android.graphics.Matrix()
                    matrix.postRotate(rotationAngle, cx, cy)

                    val glowShader = android.graphics.SweepGradient(cx, cy, glowColorsInt, colorStops).apply {
                        setLocalMatrix(matrix)
                    }

                    val outerStrokeWidthPx = 5.dp.toPx()
                    val blurRadiusPx = 5.dp.toPx()

                    // Primary outer diffused edge stroke
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            style = android.graphics.Paint.Style.STROKE
                            strokeWidth = outerStrokeWidthPx
                            shader = glowShader
                            maskFilter = android.graphics.BlurMaskFilter(
                                blurRadiusPx,
                                android.graphics.BlurMaskFilter.Blur.NORMAL
                            )
                        }

                        if (effectiveShape is RoundedCornerShape) {
                            canvas.nativeCanvas.drawRoundRect(
                                0f,
                                0f,
                                w,
                                h,
                                cornerR,
                                cornerR,
                                paint
                            )
                        } else {
                            canvas.nativeCanvas.drawPath(
                                innerFieldPath.asAndroidPath(),
                                paint
                            )
                        }
                    }

                    // Secondary ambient bloom layer for smooth outward light bleeding
                    val bloomAlpha = (0.20f * focusProgress).coerceIn(0f, 1f)
                    val bloomColorsInt = intArrayOf(
                        android.graphics.Color.argb((bloomAlpha * 255).toInt(), 0xFF, 0x33, 0x66),
                        android.graphics.Color.argb((bloomAlpha * 255).toInt(), 0xFF, 0x99, 0x00),
                        android.graphics.Color.argb((bloomAlpha * 255).toInt(), 0x33, 0xCC, 0xFF),
                        android.graphics.Color.argb((bloomAlpha * 255).toInt(), 0x99, 0x33, 0xFF),
                        android.graphics.Color.argb((bloomAlpha * 255).toInt(), 0xFF, 0x33, 0x66)
                    )
                    val bloomShader = android.graphics.SweepGradient(cx, cy, bloomColorsInt, colorStops).apply {
                        setLocalMatrix(matrix)
                    }
                    val bloomStrokeWidthPx = 9.dp.toPx()
                    val bloomBlurRadiusPx = 8.dp.toPx()

                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            style = android.graphics.Paint.Style.STROKE
                            strokeWidth = bloomStrokeWidthPx
                            shader = bloomShader
                            maskFilter = android.graphics.BlurMaskFilter(
                                bloomBlurRadiusPx,
                                android.graphics.BlurMaskFilter.Blur.NORMAL
                            )
                        }

                        if (effectiveShape is RoundedCornerShape) {
                            canvas.nativeCanvas.drawRoundRect(
                                0f,
                                0f,
                                w,
                                h,
                                cornerR,
                                cornerR,
                                paint
                            )
                        } else {
                            canvas.nativeCanvas.drawPath(
                                innerFieldPath.asAndroidPath(),
                                paint
                            )
                        }
                    }
                }
            }
        }
        .clip(effectiveShape)
        .then(
            if (effectiveHazeState != null) {
                Modifier.hazeEffect(state = effectiveHazeState, style = hazeStyle)
            } else {
                Modifier
            }
        )
        .background(brush = cardBgBrush, shape = effectiveShape)
        .drawWithContent {
            drawContent()
            val w = size.width
            val h = size.height
            val cornerR = cornerRadius?.toPx() ?: if (effectiveShape is RoundedCornerShape) {
                effectiveShape.topStart.toPx(size, this)
            } else {
                16.dp.toPx()
            }

            // 1. Unfocused State: Subtle, clean 1.dp border (Color(0xFF2C2C2C)) with zero glow and clean dark surface background
            if (focusProgress < 0.999f) {
                val unfocusedStrokePx = 1.dp.toPx()
                val unfocusedHalfStroke = unfocusedStrokePx / 2f
                val unfocusedBorderColor = if (effectiveIsDark) {
                    Color(0xFF2C2C2C)
                } else {
                    Color(0xFFCBD5E1)
                }
                val unfocusedAlpha = 1f - focusProgress

                if (effectiveShape is RoundedCornerShape) {
                    drawRoundRect(
                        color = unfocusedBorderColor.copy(alpha = unfocusedAlpha),
                        topLeft = Offset(unfocusedHalfStroke, unfocusedHalfStroke),
                        size = Size(w - unfocusedStrokePx, h - unfocusedStrokePx),
                        cornerRadius = CornerRadius(maxOf(0f, cornerR - unfocusedHalfStroke), maxOf(0f, cornerR - unfocusedHalfStroke)),
                        style = Stroke(width = unfocusedStrokePx)
                    )
                } else {
                    val outline = effectiveShape.createOutline(size, layoutDirection, this)
                    drawOutline(
                        outline = outline,
                        color = unfocusedBorderColor.copy(alpha = unfocusedAlpha),
                        style = Stroke(width = unfocusedStrokePx)
                    )
                }
            }

            // 2. Focused State: Base 1.5.dp sharp border with rotating spectrum sweep gradient on rounded corner shape
            if (focusProgress > 0.001f) {
                val cx = w / 2f
                val cy = h / 2f
                val spectrumColorsInt = intArrayOf(
                    android.graphics.Color.rgb(0xFF, 0x33, 0x66), // Color(0xFFFF3366)
                    android.graphics.Color.rgb(0xFF, 0x99, 0x00), // Color(0xFFFF9900)
                    android.graphics.Color.rgb(0x33, 0xCC, 0xFF), // Color(0xFF33CCFF)
                    android.graphics.Color.rgb(0x99, 0x33, 0xFF), // Color(0xFF9933FF)
                    android.graphics.Color.rgb(0xFF, 0x33, 0x66)  // Color(0xFFFF3366)
                )
                val colorStops = floatArrayOf(0.0f, 0.25f, 0.5f, 0.75f, 1.0f)
                val coreSweepShader = android.graphics.SweepGradient(cx, cy, spectrumColorsInt, colorStops).apply {
                    val matrix = android.graphics.Matrix()
                    matrix.postRotate(rotationAngle, cx, cy)
                    setLocalMatrix(matrix)
                }
                val coreBrush = ShaderBrush(coreSweepShader)
                val strokeWidthPx = 1.5.dp.toPx()
                val halfStroke = strokeWidthPx / 2f

                if (effectiveShape is RoundedCornerShape) {
                    drawRoundRect(
                        brush = coreBrush,
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(w - strokeWidthPx, h - strokeWidthPx),
                        cornerRadius = CornerRadius(maxOf(0f, cornerR - halfStroke), maxOf(0f, cornerR - halfStroke)),
                        style = Stroke(width = strokeWidthPx),
                        alpha = focusProgress
                    )
                } else {
                    val outline = effectiveShape.createOutline(size, layoutDirection, this)
                    drawOutline(
                        outline = outline,
                        brush = coreBrush,
                        alpha = focusProgress,
                        style = Stroke(width = strokeWidthPx)
                    )
                }
            }
        }
}

@Composable
fun Modifier.staticGlassCard(
    isDark: Boolean = isAppInDarkMode(),
    shape: Shape? = null,
    cornerRadius: Dp? = null,
    elevation: Dp = 2.dp
): Modifier {
    val effectiveShape = shape ?: if (cornerRadius != null) RoundedCornerShape(cornerRadius) else appCardShape()

    val cardBgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF3A3742).copy(alpha = 0.65f),
                Color(0xFF28242E).copy(alpha = 0.75f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.40f)
            )
        )
    }

    val effectiveElevation = com.example.ui.theme.cardShadowElevationDp(softDefault = elevation)
    val showBorder = com.example.ui.theme.DisplayPreferences.cardBorderEnabled
    val borderColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.50f)

    return this
        .then(
            if (effectiveElevation > 0.dp) {
                Modifier.shadow(
                    elevation = effectiveElevation,
                    shape = effectiveShape,
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.08f),
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.20f else 0.04f)
                )
            } else {
                Modifier
            }
        )
        .clip(effectiveShape)
        .background(brush = cardBgBrush, shape = effectiveShape)
        .then(
            if (showBorder) {
                Modifier.border(width = 1.dp, color = borderColor, shape = effectiveShape)
            } else {
                Modifier
            }
        )
}

/**
 * Modern Payment Status Button Row.
 * Ensures the selected button maintains the dynamic theme color (or section accent color),
 * with glowing border, elevated shadow, and high-contrast text that is always clearly visible.
 */
@Composable
fun PaymentStatusSelector(
    selectedStatus: String,
    onStatusSelected: (String) -> Unit,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "payment_status",
    backdrop: com.kyant.backdrop.Backdrop? = null,
    hazeState: HazeState? = null
) {
    val paymentStatusOptions = listOf("Pending", "Advance Paid", "Fully Paid")
    val isMatteStudio = LocalMatteStudioForm.current
    val isAmoled = isAppInAmoledMode()

    // Pure Black on bright/lavender accents, pure White on deep dark accents
    val selectedContentColor = com.example.ui.theme.getAccessibleTextColor(
        surfaceColor = accentColor,
        fallbackLight = Color.White,
        fallbackDark = Color.Black
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        paymentStatusOptions.forEach { statusOption ->
            val isSelected = selectedStatus.equals(statusOption, ignoreCase = true)

            val buttonShape = RoundedCornerShape(24.dp)

            val backgroundBrush = if (isSelected) {
                Brush.verticalGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.lerp(accentColor, Color.White, 0.06f),
                        accentColor,
                        if (isMatteStudio) accentColor else androidx.compose.ui.graphics.lerp(accentColor, Color.Black, 0.14f)
                    )
                )
            } else {
                null
            }

            val borderStroke = if (isSelected) {
                BorderStroke(
                    width = 1.dp,
                    brush = if (isMatteStudio) {
                        androidx.compose.ui.graphics.SolidColor(accentColor)
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.55f else 0.75f),
                                accentColor,
                                accentColor.copy(alpha = 0.85f)
                            )
                        )
                    }
                )
            } else if (isMatteStudio) {
                BorderStroke(
                    width = 1.dp,
                    color = matteStudioInputBorderColor(
                        isDark = isDark,
                        isAmoled = isAmoled,
                        isFocused = false,
                        accentColor = accentColor
                    )
                )
            } else {
                BorderStroke(
                    width = GLASS_EDGE_WIDTH,
                    brush = GLASS_EDGE_COLOR
                )
            }

            val textColor = if (isSelected) {
                selectedContentColor
            } else {
                if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF1E293B)
            }

            val glassModifier = if (isSelected && backgroundBrush != null) {
                Modifier
                    .shadow(
                        elevation = if (isMatteStudio) 2.dp else 4.dp,
                        shape = buttonShape,
                        spotColor = accentColor.copy(alpha = 0.35f),
                        ambientColor = accentColor.copy(alpha = 0.18f)
                    )
                    .clip(buttonShape)
                    .background(brush = backgroundBrush, shape = buttonShape)
            } else if (isMatteStudio) {
                Modifier
                    .clip(buttonShape)
                    .background(
                        color = matteStudioInputFillColor(
                            isDark = isDark,
                            isAmoled = isAmoled,
                            accentColor = accentColor
                        ),
                        shape = buttonShape
                    )
            } else {
                val base = Modifier.clip(buttonShape)
                if (backdrop != null && isGlassSupported()) {
                    base.liquidGlassNav(shape = buttonShape, backdrop = backdrop)
                } else if (hazeState != null) {
                    val fallbackTint = if (isDark) Color(0xFF1E2026) else Color(0xFFFFFFFF)
                    base.hazeEffect(
                        state = hazeState,
                        style = HazeMaterials.regular(fallbackTint)
                    )
                } else {
                    base.background(
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF242127).copy(alpha = 0.6f), Color(0xFF151318).copy(alpha = 0.6f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.8f), Color(0xFFF1F5F9).copy(alpha = 0.7f))
                            }
                        ),
                        shape = buttonShape
                    )
                }
            }

            Surface(
                shape = buttonShape,
                color = Color.Transparent,
                border = borderStroke,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .then(glassModifier)
                    .clickable { onStatusSelected(statusOption) }
                    .testTag("${testTagPrefix}_$statusOption")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSelected) {
                            val icon = when (statusOption) {
                                "Fully Paid" -> Icons.Default.CheckCircle
                                "Advance Paid" -> Icons.Default.AccountBalanceWallet
                                else -> Icons.Default.Lock
                            }
                            ThemedIcon(
                                imageVector = icon,
                                contentDescription = "$statusOption selected",
                                tint = selectedContentColor,
                                keepTint = true,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = statusOption,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            letterSpacing = (-0.1).sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Persistent 3D Fluid Liquid Pill Indicator Modifier.
 * Features:
 * - True translucent liquid glass highlight (NOT an opaque solid pill).
 * - Persistent 3D look using graphicsLayer (subtle rotationX, slight scale, and elevation/drop shadow).
 * - Embossed physical depth with top specular meniscus reflection and subtle bottom bevel shadow.
 * - Soft liquid/glass glow layer with clear color diffusion for high contrast in both Dark and Light modes.
 * - Static while active with zero continuous looping animations.
 */
/**
 * 3D Dimensional "Bubbly Glass" Capsule (Liquid Capsule) Modifier.
 * Specifications:
 * - Full pill shape.
 * - Surface Gradient:
 *   linear-gradient(180deg, rgba(255, 255, 255, 0.85) 0%, rgba(255, 255, 255, 0.4) 60%, rgba(var(--theme-primary-rgb), 0.15) 100%)
 * - Top Specular Highlight & Depth (Inner Glow):
 *   inset 0 1.5px 2px 0 rgba(255, 255, 255, 0.95), /* Top light reflection */
 *   inset 0 -2px 3px 0 rgba(0, 0, 0, 0.04),         /* Bottom curvature shading */
 *   0 4px 12px 0 rgba(var(--theme-primary-rgb), 0.12) /* Ambient colored drop shadow */
 * - Border: 1px solid rgba(255, 255, 255, 0.7)
 * - Blur: backdrop-filter: blur(14px)
 */
@Composable
fun Modifier.bubbleDropletPillIndicator(
    hazeState: HazeState? = null,
    shape: Shape = RoundedCornerShape(percent = 50),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier {
    val surfaceGradient = if (isDark || isAmoled) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.35f),
                0.60f to Color.White.copy(alpha = 0.18f),
                1.0f to accentColor.copy(alpha = 0.22f)
            )
        )
    } else {
        // Light mode: linear-gradient(180deg, rgba(255, 255, 255, 0.85) 0%, rgba(255, 255, 255, 0.4) 60%, rgba(var(--theme-primary-rgb), 0.15) 100%)
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.85f),
                0.60f to Color.White.copy(alpha = 0.40f),
                1.0f to accentColor.copy(alpha = 0.15f)
            )
        )
    }

    // Border: 1px solid rgba(255, 255, 255, 0.7)
    val bubblyBorderBrush = if (isDark || isAmoled) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.70f),
                accentColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.25f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.70f),
                accentColor.copy(alpha = 0.25f)
            )
        )
    }

    return this
        // 0 4px 12px 0 rgba(var(--theme-primary-rgb), 0.12)
        .shadow(
            elevation = 4.dp,
            shape = shape,
            spotColor = accentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.16f),
            ambientColor = accentColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.10f)
        )
        .clip(shape)
        // backdrop-filter: blur(14px)
        .then(
            if (hazeState != null) {
                Modifier.hazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        blurRadius = 14.dp,
                        tints = listOf(
                            HazeTint(color = accentColor.copy(alpha = if (isDark) 0.08f else 0.05f))
                        ),
                        backgroundColor = Color.Transparent
                    )
                )
            } else Modifier
        )
        // Surface Gradient
        .background(
            brush = surfaceGradient,
            shape = shape
        )
        // Top Specular Highlight & Bottom Depth (Inner Glow):
        // inset 0 1.5px 2px 0 rgba(255, 255, 255, 0.95)
        // inset 0 -2px 3px 0 rgba(0, 0, 0, 0.04)
        .drawWithContent {
            drawContent()
            val w = size.width
            val h = size.height
            val cornerRadius = CornerRadius(h / 2f, h / 2f)

            // Top specular light reflection
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.85f else 0.95f),
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.35f else 0.50f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.55f
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = cornerRadius,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Bottom curvature shading
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = if (isDark || isAmoled) 0.10f else 0.04f)
                    ),
                    startY = h * 0.50f,
                    endY = h
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = cornerRadius,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        // Border: 1px solid rgba(255, 255, 255, 0.7)
        .border(
            width = 1.dp,
            brush = bubblyBorderBrush,
            shape = shape
        )
}

/**
 * Frosted Liquid Glass Detail Card Modifier
 * Directly follows specifications:
 * - background: linear-gradient(180deg, rgba(255, 255, 255, 0.65) 0%, rgba(255, 255, 255, 0.35) 100%)
 * - backdrop-filter: blur(16px)
 * - border: 1px solid rgba(255, 255, 255, 0.65)
 * - border-radius: 22px
 * - box-shadow: inset 0 1px 1.5px rgba(255, 255, 255, 0.9), 0 6px 20px rgba(0, 0, 0, 0.04)
 */
@Composable
fun Modifier.frostedLiquidGlassDetailCard(
    isDark: Boolean = isAppInDarkMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = appMediumShape(),
    hazeState: HazeState? = null,
    cornerRadius: Dp = 20.dp
): Modifier {
    return this.glassCardBackground(
        isDark = isDark,
        accentColor = accentColor,
        shape = shape,
        cornerRadius = cornerRadius,
        hazeState = hazeState
    )
}

/**
 * Frosted Circle Action Button
 * width: 38px; height: 38px; border-radius: 50%; background: rgba(255, 255, 255, 0.5); backdrop-filter: blur(10px);
 */
@Composable
fun FrostedCircleActionButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    modifier: Modifier = Modifier,
    isDark: Boolean = isAppInDarkMode(),
    hazeState: HazeState? = null,
    testTag: String? = null
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .shadow(
                elevation = 2.dp,
                shape = CircleShape,
                spotColor = Color.Black.copy(alpha = if (isDark) 0.18f else 0.05f),
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.08f else 0.02f)
            )
            .clip(CircleShape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            blurRadius = 10.dp,
                            tints = listOf(HazeTint(color = tint.copy(alpha = 0.04f))),
                            backgroundColor = Color.Transparent
                        )
                    )
                } else Modifier
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.45f)
                        )
                    }
                ),
                shape = CircleShape
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.60f else 0.85f),
                        Color.White.copy(alpha = if (isDark) 0.20f else 0.35f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun Modifier.fieldLiquidGlass(
    shape: CornerBasedShape = appInputShape(),
    backdrop: Backdrop?,
    hazeState: HazeState?,
    isDark: Boolean,
    accentColor: Color,
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier {
    if (LocalMatteStudioForm.current) {
        return this.matteStudioInputSurface(
            shape = appInputShape(),
            isDark = isDark,
            isAmoled = isAmoled,
            accentColor = accentColor
        )
    }
    var isFocused by remember { mutableStateOf(false) }
    val isLiquidGlassMode = isGlassSupported() &&
        com.example.ui.theme.LiquidGlassPreference.enabled &&
        !com.example.ui.theme.MaterialLookPreference.enabled
    val isMaterialBlurMode =
        com.example.ui.theme.MaterialLookPreference.enabled &&
            !com.example.ui.theme.LiquidGlassPreference.enabled
    val isPureFlatMode =
        !com.example.ui.theme.LiquidGlassPreference.enabled &&
            !com.example.ui.theme.MaterialLookPreference.enabled
    val fieldTint = if (isDark) Color(0xFF1E2129) else Color(0xFFFFFFFF)
    val fallbackFillAlpha = if (isDark) 0.56f else 0.72f

    if (isPureFlatMode) {
        return this.fieldFlat(
            shape = shape,
            isDark = isDark,
            isAmoled = isAmoled,
            accent = accentColor
        )
    }

    val focusBorderBrush = if (isFocused) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = if (!isDark) 0.85f else 0.78f),
                accentColor.copy(alpha = if (!isDark) 0.52f else 0.44f)
            ),
            start = Offset.Zero,
            end = Offset.Infinite
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFF0F172A).copy(alpha = 0.12f),
                if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.06f)
            ),
            start = Offset.Zero,
            end = Offset.Infinite
        )
    }

    return this
        .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
        .clip(shape)
        .then(
            when {
                isLiquidGlassMode && isFocused -> {
                    Modifier
                        .liquidGlassNav(shape = shape, backdrop = backdrop)
                        .then(
                            if (backdrop == null) {
                                if (hazeState != null) {
                                    Modifier.hazeEffect(state = hazeState, style = HazeMaterials.ultraThin(fieldTint))
                                } else {
                                    Modifier.background(fieldTint.copy(alpha = fallbackFillAlpha), shape)
                                }
                            } else {
                                Modifier
                            }
                        )
                }
                isLiquidGlassMode && !isFocused -> {
                    if (backdrop != null) {
                        Modifier.material3SoftBlurSurface(
                            backdrop = backdrop,
                            shape = shape,
                            blurRadius = 18.dp,
                            darkAlpha = 0.62f,
                            lightAlpha = 0.74f
                        )
                    } else if (hazeState != null) {
                        Modifier.hazeEffect(state = hazeState, style = HazeMaterials.ultraThin(fieldTint))
                    } else {
                        Modifier.background(fieldTint.copy(alpha = fallbackFillAlpha), shape)
                    }
                }
                isMaterialBlurMode -> {
                    if (backdrop != null) {
                        Modifier.material3SoftBlurSurface(
                            backdrop = backdrop,
                            shape = shape,
                            blurRadius = 18.dp,
                            darkAlpha = 0.62f,
                            lightAlpha = 0.74f
                        )
                    } else {
                        Modifier.background(modernInputInnerFill(isDark = isDark, isAmoled = isAmoled), shape)
                    }
                }
                else -> {
                    Modifier.background(fieldTint.copy(alpha = fallbackFillAlpha), shape)
                }
            }
        )
        .border(
            width = if (isFocused) 1.5.dp else 0.8.dp,
            brush = focusBorderBrush,
            shape = shape
        )
        .drawWithContent {
            drawContent()
            if (isLiquidGlassMode && isFocused) {
                val w = size.width
                val h = size.height
                val cornerRadiusPx = shape.topStart.toPx(size, this)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.28f else 0.45f),
                            Color.White.copy(alpha = if (isDark) 0.04f else 0.12f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = h * 0.5f
                    ),
                    topLeft = Offset(0.8.dp.toPx(), 0.8.dp.toPx()),
                    size = Size(w - 1.6.dp.toPx(), h - 1.6.dp.toPx()),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
        }
}

internal const val FIELD_GLASS_ENABLED = true   // kill switch: set false to disable all per-field glass

data class FieldGlassSpec(
    val backdrop: Backdrop?,
    val hazeState: HazeState?,
    val isDark: Boolean,
    val flat: Boolean = false,
    val accent: Color = Color.Unspecified,
    val isAmoled: Boolean = false,
    val matteStudio: Boolean = false
)

val LocalFieldGlassSpec = staticCompositionLocalOf<FieldGlassSpec?> { null }

@Composable
fun Modifier.fieldGlass(
    shape: CornerBasedShape = appInputShape(),
    accent: Color = Color.Unspecified
): Modifier {
    val spec = LocalFieldGlassSpec.current ?: return this
    val resolvedAccent = when {
        accent != Color.Unspecified -> accent
        spec.accent != Color.Unspecified -> spec.accent
        else -> MaterialTheme.colorScheme.primary
    }
    if (spec.matteStudio || LocalMatteStudioForm.current) {
        return this.matteStudioInputSurface(
            shape = appInputShape(),
            isDark = spec.isDark,
            isAmoled = spec.isAmoled,
            accentColor = resolvedAccent
        )
    }
    val isPureFlat = spec.flat || (
        !com.example.ui.theme.LiquidGlassPreference.enabled &&
            !com.example.ui.theme.MaterialLookPreference.enabled
        )
    if (isPureFlat) {
        return this.fieldFlat(
            shape = shape,
            isDark = spec.isDark,
            isAmoled = spec.isAmoled,
            accent = resolvedAccent
        )
    }
    val isMaterialBlur =
        com.example.ui.theme.MaterialLookPreference.enabled &&
            !com.example.ui.theme.LiquidGlassPreference.enabled
    if (!FIELD_GLASS_ENABLED || isMaterialBlur || !isGlassSupported()) {
        var isFocused by remember { mutableStateOf(false) }
        val idleBorder = if (spec.isDark) {
            Color.White.copy(alpha = 0.14f)
        } else {
            Color(0xFF0F172A).copy(alpha = 0.10f)
        }
        return this
            .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
            .clip(shape)
            .then(
                if (isMaterialBlur && spec.backdrop != null) {
                    Modifier.material3SoftBlurSurface(
                        backdrop = spec.backdrop,
                        shape = shape,
                        blurRadius = 18.dp,
                        darkAlpha = 0.62f,
                        lightAlpha = 0.74f
                    )
                } else {
                    Modifier.background(modernInputInnerFill(isDark = spec.isDark, isAmoled = spec.isAmoled), shape)
                }
            )
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) resolvedAccent else idleBorder,
                shape = shape
            )
    }
    return this.fieldLiquidGlass(
        shape = shape,
        backdrop = spec.backdrop,
        hazeState = spec.hazeState,
        isDark = spec.isDark,
        accentColor = resolvedAccent,
        isAmoled = spec.isAmoled
    )
}

@Composable
fun flatSheetColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.Black
    isDark -> MaterialTheme.colorScheme.background
    else -> Color.White
}

@Composable
fun flatFieldFill(accent: Color, isDark: Boolean, isAmoled: Boolean): Color {
    val amount = when {
        isAmoled -> 0.16f
        isDark -> 0.18f
        else -> 0.10f
    }
    return androidx.compose.ui.graphics.lerp(flatSheetColor(isDark, isAmoled), accent, amount)
}

@Composable
fun Modifier.fieldFlat(
    shape: CornerBasedShape = appInputShape(),
    isDark: Boolean = LocalFieldGlassSpec.current?.isDark ?: isAppInDarkMode(),
    isAmoled: Boolean = LocalFieldGlassSpec.current?.isAmoled ?: false,
    accent: Color = Color.Unspecified,
    accentColor: Color = Color.Unspecified
): Modifier {
    val spec = LocalFieldGlassSpec.current
    val resolvedAccent = when {
        accent != Color.Unspecified -> accent
        accentColor != Color.Unspecified -> accentColor
        spec != null && spec.accent != Color.Unspecified -> spec.accent
        else -> MaterialTheme.colorScheme.primary
    }
    var isFocused by remember { mutableStateOf(false) }
    val fill = flatFieldFill(resolvedAccent, isDark, isAmoled)
    val rim = resolvedAccent.copy(alpha = if (isDark) 0.30f else 0.22f)
    return this
        .onFocusChanged { isFocused = it.isFocused }
        .clip(shape)
        .background(fill, shape)
        .border(
            width = if (isFocused) 1.5.dp else 1.dp,
            color = if (isFocused) resolvedAccent.copy(alpha = if (isDark) 0.80f else 0.85f) else rim,
            shape = shape
        )
}

@Composable
fun Modifier.flatSurface(
    shape: androidx.compose.ui.graphics.Shape,
    isDark: Boolean,
    accent: Color = Color.Unspecified
): Modifier {
    val spec = LocalFieldGlassSpec.current
    val resolvedAccent = when {
        accent != Color.Unspecified -> accent
        spec != null && spec.accent != Color.Unspecified -> spec.accent
        else -> MaterialTheme.colorScheme.primary
    }
    val fill = flatFieldFill(resolvedAccent, isDark, spec?.isAmoled ?: false)
    return this
        .clip(shape)
        .background(fill, shape)
        .border(1.dp, resolvedAccent.copy(alpha = if (isDark) 0.30f else 0.22f), shape)
}




