package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.IconPresetSettings
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.components.backdrop.Backdrop
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private val EmeraldReady = Color(0xFF10B981)
private val AmberIncomplete = Color(0xFFF59E0B)
private val CoralBalance = Color(0xFFF97316)

/**
 * Marks a subtree (the 6 New Entry forms) as rendering in 100% solid Matte Studio mode:
 * zero custom wallpaper bleed-through, zero Liquid Glass, zero backdrop blur.
 */
val LocalMatteStudioForm = staticCompositionLocalOf { false }

/**
 * Non-cyclic ambient backdrop provided inside New Entry forms only when
 * Liquid Glass is active AND the user explicitly enabled [LiquidGlassArea.NEW_ENTRY_FORMS].
 * Samples a clean subtle palette gradient/orb canvas with zero custom wallpaper.
 */
val LocalNewEntryGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * True only when Liquid Glass is active AND the user explicitly enabled the
 * opt-in "New Entry Forms" toggle inside Liquid Glass Control.
 */
@Composable
fun isNewEntryLiquidGlassEnabled(): Boolean =
    isGlassSupported() &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.NEW_ENTRY_FORMS
        )

/**
 * Connects [StudioIconInputRow] with its child input field's [matteStudioInputSurface]
 * so focus changes and taps on read-only pickers/dropdowns/dates animate the external
 * bouncy icon badge with zero repetitive boolean boilerplate.
 */
class StudioFieldInteractionController {
    var isFocused by mutableStateOf(false)
    var tapBounceToken by mutableIntStateOf(0)

    fun notifyTap() {
        tapBounceToken++
    }
}

val LocalStudioFieldController = staticCompositionLocalOf<StudioFieldInteractionController?> { null }

val MATTE_CARD_SHAPE = RoundedCornerShape(20.dp)
val MATTE_FIELD_SHAPE = RoundedCornerShape(14.dp)

// ============================================================
// PALETTE-HARMONIZED STUDIO COLOR TOKENS
// ============================================================

@Composable
fun matteStudioCanvasColor(isDark: Boolean, isAmoled: Boolean): Color {
    val activePalette = LocalAppPalette.current
    val primaryAccent = activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    return when {
        isAmoled -> Color.Black
        isDark -> if (activePalette.isTwoColor) Color(0xFF0F1116) else lerp(Color(0xFF0F1116), primaryAccent, 0.06f)
        else -> if (activePalette.isTwoColor) Color(0xFFF6F7FA) else lerp(Color(0xFFF6F7FA), primaryAccent, 0.045f)
    }
}

fun matteStudioCardColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF111114)
    isDark -> Color(0xFF171A21)
    else -> Color(0xFFFFFFFF)
}

@Composable
fun matteStudioCardBorderColor(
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color = Color.Unspecified
): Color {
    val activePalette = LocalAppPalette.current
    val primaryAccent = if (accentColor != Color.Unspecified) {
        accentColor
    } else {
        activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    }
    return if (activePalette.isTwoColor) {
        when {
            isAmoled -> Color(0xFF27272A)
            isDark -> Color(0xFF2E2E34)
            else -> Color(0xFFD4D4D8)
        }
    } else {
        primaryAccent.copy(alpha = if (isDark || isAmoled) 0.20f else 0.16f)
    }
}

@Composable
fun matteStudioInputFillColor(
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color = Color.Unspecified
): Color {
    val activePalette = LocalAppPalette.current
    val primaryAccent = if (accentColor != Color.Unspecified) {
        accentColor
    } else {
        activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    }
    return when {
        isAmoled -> Color(0xFF16161B)
        isDark -> if (activePalette.isTwoColor) Color(0xFF1E1E22) else lerp(Color(0xFF1E222B), primaryAccent, 0.10f)
        else -> if (activePalette.isTwoColor) Color(0xFFF4F4F5) else lerp(Color.White, primaryAccent, 0.055f)
    }
}

@Composable
fun matteStudioInputFocusedFillColor(accentColor: Color, isDark: Boolean, isAmoled: Boolean): Color {
    val activePalette = LocalAppPalette.current
    val primaryAccent = if (accentColor != Color.Unspecified) {
        accentColor
    } else {
        activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    }
    return when {
        isAmoled -> lerp(Color(0xFF1B1B21), primaryAccent, 0.14f)
        isDark -> if (activePalette.isTwoColor) Color(0xFF25252A) else lerp(Color(0xFF232834), primaryAccent, 0.15f)
        else -> Color.White
    }
}

@Composable
fun matteStudioInputBorderColor(
    isDark: Boolean,
    isAmoled: Boolean,
    isFocused: Boolean,
    accentColor: Color = Color.Unspecified
): Color {
    val activePalette = LocalAppPalette.current
    val primaryAccent = if (accentColor != Color.Unspecified) {
        accentColor
    } else {
        activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    }
    if (isFocused) return primaryAccent
    return if (activePalette.isTwoColor) {
        when {
            isAmoled -> Color(0xFF3F3F46)
            isDark -> Color(0xFF3F3F46)
            else -> Color(0xFFA1A1AA)
        }
    } else {
        primaryAccent.copy(
            alpha = when {
                isAmoled -> 0.30f
                isDark -> 0.28f
                else -> 0.22f
            }
        )
    }
}

fun matteStudioPrimaryText(isDark: Boolean): Color =
    if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)

fun matteStudioSecondaryText(isDark: Boolean): Color =
    if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

/**
 * Resolves the vibrant external squircle badge color for a New Entry input field.
 * Uses [iconTileColor] when IconPresetSettings is enabled, otherwise draws from the
 * active curated palette's primary / secondary / tertiary tones (and high-contrast
 * ink/graphite for Monochrome and Black & White).
 */
@Composable
fun resolveStudioBadgeColor(
    icon: ImageVector,
    explicitColor: Color = Color.Unspecified,
    isDark: Boolean,
    isAmoled: Boolean
): Color {
    val activePalette = LocalAppPalette.current
    val primaryAccent = activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val secondaryAccent = activePalette.getSecondary(isDark = isDark, isAmoled = isAmoled)
    val tertiaryAccent = activePalette.getTertiary(isDark = isDark, isAmoled = isAmoled)

    if (activePalette.isTwoColor) {
        return if (IconPresetSettings.enabled) {
            if (explicitColor != Color.Unspecified && explicitColor != primaryAccent) {
                explicitColor
            } else {
                iconTileColor(icon, primaryAccent, isDark)
            }
        } else {
            if (isDark || isAmoled) Color(0xFF52525B) else Color(0xFF18181B)
        }
    }

    if (IconPresetSettings.enabled) {
        return if (explicitColor != Color.Unspecified && explicitColor != primaryAccent) {
            explicitColor
        } else {
            iconTileColor(icon, primaryAccent, isDark)
        }
    }

    val safeSecondary = if (!isDark && secondaryAccent.luminance() > 0.80f) primaryAccent else secondaryAccent
    val safeTertiary = if (!isDark && tertiaryAccent.luminance() > 0.80f) primaryAccent else tertiaryAccent
    return when (abs(icon.name.hashCode()) % 3) {
        0 -> primaryAccent
        1 -> safeSecondary
        else -> safeTertiary
    }
}

/**
 * External vibrant glossy squircle icon badge placed OUTSIDE the input box with a joyful
 * spring bounce + subtle rotation wiggle + glowing focus ring + colored shadow.
 */
@Composable
fun StudioIconInputRow(
    icon: ImageVector,
    iconColor: Color = Color.Unspecified,
    isFocused: Boolean = false,
    isCompact: Boolean = false,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    keystrokeTick: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val controller = remember { StudioFieldInteractionController() }
    val haptic = LocalHapticFeedback.current
    val effectiveFocused = isFocused || controller.isFocused
    val badgeColor = resolveStudioBadgeColor(
        icon = icon,
        explicitColor = iconColor,
        isDark = isDark,
        isAmoled = isAmoled
    )
    val badgeSize = if (isCompact) 38.dp else 46.dp
    val iconSize = if (isCompact) 21.dp else 24.dp
    val badgeShape = appInputShape()
    val spacing = if (isCompact) 8.dp else 11.dp

    val iconTint = if (badgeColor.luminance() > 0.58f) Color(0xFF0F172A) else Color.White
    val topColor = lerp(badgeColor, Color.White, 0.16f)
    val bottomColor = lerp(badgeColor, Color.Black, 0.18f)

    val scaleAnim = remember { Animatable(1f) }
    val rotationAnim = remember { Animatable(0f) }
    var lastTapToken by remember { mutableIntStateOf(0) }
    var lastKeystrokeTick by remember { mutableIntStateOf(keystrokeTick) }

    LaunchedEffect(effectiveFocused, controller.tapBounceToken) {
        val isTapBounce = controller.tapBounceToken != lastTapToken
        lastTapToken = controller.tapBounceToken

        if (effectiveFocused || isTapBounce) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val settleScale = if (effectiveFocused) 1.08f else 1f
            launch {
                scaleAnim.snapTo(1.22f)
                scaleAnim.animateTo(
                    targetValue = settleScale,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                rotationAnim.snapTo(0f)
                rotationAnim.animateTo(-10f, animationSpec = tween(durationMillis = 65))
                rotationAnim.animateTo(7f, animationSpec = tween(durationMillis = 80))
                rotationAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        } else {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            rotationAnim.animateTo(0f, animationSpec = tween(durationMillis = 120))
        }
    }

    // Subtle tactile micro-beat on the external badge as characters are typed
    LaunchedEffect(keystrokeTick) {
        val typed = keystrokeTick > lastKeystrokeTick
        lastKeystrokeTick = keystrokeTick
        if (typed && effectiveFocused) {
            scaleAnim.snapTo(1.13f)
            scaleAnim.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        }
    }

    val ringBorderColor by animateColorAsState(
        targetValue = if (effectiveFocused) badgeColor.copy(alpha = 0.75f) else Color.White.copy(alpha = if (isDark) 0.18f else 0.35f),
        animationSpec = tween(durationMillis = 160),
        label = "StudioBadgeRing"
    )
    val shadowElev by animateDpAsState(
        targetValue = if (effectiveFocused) 10.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "StudioBadgeShadow"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Box(
            modifier = Modifier
                .size(badgeSize)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    rotationZ = rotationAnim.value
                }
                .shadow(
                    elevation = shadowElev,
                    shape = badgeShape,
                    clip = false,
                    spotColor = badgeColor.copy(alpha = 0.45f),
                    ambientColor = badgeColor.copy(alpha = 0.25f)
                )
                .clip(badgeShape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)), badgeShape)
                .border(
                    width = if (effectiveFocused) 1.75.dp else 0.75.dp,
                    color = ringBorderColor,
                    shape = badgeShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle top inner glossy sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.46f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.32f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(LocalStudioFieldController provides controller) {
                content()
            }
        }
    }
}

/**
 * 100% solid elevated Studio card surface (no Liquid Glass, no backdrop blur, no haze).
 * Subtle palette-tinted hairline border harmonizes with the active curated palette.
 */
@Composable
fun Modifier.modernFormCardSurface(
    shape: CornerBasedShape = appCardShape(),
    backdrop: Backdrop? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val resolvedBackdrop = LocalNewEntryGlassBackdrop.current ?: backdrop
    val useLightDarkEdge = isLightDarkGlassEdgeActive(isDark = isDark, isAmoled = isAmoled)
    if (isNewEntryLiquidGlassEnabled() && resolvedBackdrop != null) {
        val glassVeil = if (isDark || isAmoled) {
            Color(0xFF0F1420).copy(alpha = 0.36f)
        } else {
            Color.White.copy(alpha = 0.48f)
        }
        val rimBrush = if (useLightDarkEdge) {
            lightDarkGlassEdgeBrush()
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark || isAmoled) 0.28f else 0.65f),
                    accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.12f),
                    Color.White.copy(alpha = if (isDark || isAmoled) 0.05f else 0.18f)
                )
            )
        }
        return this
            .clip(shape)
            .liquidGlassNav(
                shape = shape,
                backdrop = resolvedBackdrop,
                area = com.example.ui.theme.LiquidGlassArea.NEW_ENTRY_FORMS
            )
            .background(glassVeil, shape)
            .border(if (useLightDarkEdge) 0.85.dp else 0.9.dp, rimBrush, shape)
    }
    val bg = matteStudioCardColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = matteStudioCardBorderColor(isDark = isDark, isAmoled = isAmoled, accentColor = accentColor)
    val borderModifier = if (useLightDarkEdge) {
        Modifier.border(0.85.dp, lightDarkGlassEdgeBrush(), shape)
    } else {
        Modifier.border(0.9.dp, borderColor, shape)
    }
    return this
        .clip(shape)
        .background(bg, shape)
        .then(borderModifier)
}

/**
 * Lively palette-tinted solid input box modifier for Studio forms:
 * - Unfocused: fresh palette-tinted surface + 1.1.dp accent border (zero flat dull grey)
 * - Focused: crisp bright fill + 2.dp accentColor ring + notifies [LocalStudioFieldController]
 *   so the external bouncy icon badge springs and wiggles smoothly.
 * Also notifies on tap release so read-only picker / dropdown / date fields bounce joyfully!
 */
@Composable
fun Modifier.matteStudioInputSurface(
    shape: CornerBasedShape = appInputShape(),
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val activePalette = LocalAppPalette.current
    val resolvedAccent = if (accentColor != Color.Unspecified) {
        accentColor
    } else {
        activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    }
    val controller = LocalStudioFieldController.current
    var isFocused by remember { mutableStateOf(false) }

    val fillColor by animateColorAsState(
        targetValue = if (isFocused) {
            matteStudioInputFocusedFillColor(accentColor = resolvedAccent, isDark = isDark, isAmoled = isAmoled)
        } else {
            matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = resolvedAccent)
        },
        animationSpec = tween(durationMillis = 160),
        label = "StudioFieldFill"
    )
    val borderColor by animateColorAsState(
        targetValue = matteStudioInputBorderColor(
            isDark = isDark,
            isAmoled = isAmoled,
            isFocused = isFocused,
            accentColor = resolvedAccent
        ),
        animationSpec = tween(durationMillis = 160),
        label = "StudioFieldBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.dp else 1.1.dp,
        animationSpec = tween(durationMillis = 160),
        label = "StudioFieldBorderWidth"
    )

    return this
        .pointerInput(controller) {
            if (controller != null) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        controller.notifyTap()
                    }
                }
            }
        }
        .onFocusChanged { state ->
            val active = state.isFocused || state.hasFocus
            isFocused = active
            controller?.isFocused = active
        }
        .clip(shape)
        .background(fillColor, shape)
        .border(
            width = borderWidth,
            color = borderColor,
            shape = shape
        )
}

/**
 * Recessed modern input container fill used inside New Entry forms.
 */
@Composable
fun modernInputInnerFill(isDark: Boolean, isAmoled: Boolean): Color =
    matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled)

/**
 * Completion status badge style for [ModernFormSectionCard].
 */
enum class SectionBadgeState {
    COMPLETE,
    REQUIRED,
    OPTIONAL
}

/**
 * Compact Top Studio Entry Header with a crisp 3.dp vertical palette accent bar,
 * inline serial input + tonal save/refresh buttons, completion pill, and live total badge.
 */
@Composable
fun LiveBookingPassCard(
    serviceName: String,
    serviceIcon: ImageVector,
    serialNumber: String,
    onSerialNumberChange: (String) -> Unit,
    isSerialLocked: Boolean,
    onSaveSerial: () -> Unit,
    onNewSerial: () -> Unit,
    isEditing: Boolean,
    completedSections: Int,
    totalSections: Int,
    farmerName: String,
    scaleText: String,
    totalAmount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop? = null,
    serialInputTestTag: String = "serial_number_input",
    placeholderText: String = "Type serial (e.g. LP-1001)",
    modifier: Modifier = Modifier
) {
    val activePalette = LocalAppPalette.current
    val primaryAccent = activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val cardShape = appCardShape()
    val safeTotal = totalSections.coerceAtLeast(1)
    val rawProgress = (completedSections.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 320),
        label = "StudioHeaderProgress"
    )
    val isAllReady = completedSections >= safeTotal
    val progressColor by animateColorAsState(
        targetValue = if (isAllReady) EmeraldReady else primaryAccent,
        animationSpec = tween(durationMillis = 240),
        label = "StudioHeaderProgressColor"
    )

    val primaryText = matteStudioPrimaryText(isDark)
    val secondaryText = matteStudioSecondaryText(isDark)
    val inputFill = matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = primaryAccent)
    val inputBorder = matteStudioInputBorderColor(isDark = isDark, isAmoled = isAmoled, isFocused = false, accentColor = primaryAccent)
    val cardBorder = matteStudioCardBorderColor(isDark = isDark, isAmoled = isAmoled, accentColor = primaryAccent)

    val badgeFg = when {
        isAllReady && isDark -> Color(0xFF34D399)
        isAllReady -> Color(0xFF047857)
        else -> primaryText
    }
    val totalFg = if (totalAmount > 0.0) {
        if (isDark) lerp(primaryAccent, Color.White, 0.22f) else primaryAccent
    } else {
        secondaryText
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .modernFormCardSurface(
                shape = cardShape,
                backdrop = backdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = primaryAccent
            )
            .drawBehind {
                drawRect(
                    color = primaryAccent,
                    topLeft = Offset.Zero,
                    size = Size(3.dp.toPx(), size.height)
                )
            }
            .padding(start = 17.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
            // Top Row: Service tag pill (+ EDITING badge) | Completion pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(primaryAccent.copy(alpha = if (isDark) 0.16f else 0.10f))
                            .border(0.75.dp, primaryAccent.copy(alpha = if (isDark) 0.35f else 0.24f), RoundedCornerShape(percent = 50))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = serviceIcon,
                            contentDescription = null,
                            tint = primaryAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = serviceName,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isEditing) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(AmberIncomplete.copy(alpha = if (isDark) 0.18f else 0.14f))
                                .border(
                                    width = 0.75.dp,
                                    color = AmberIncomplete.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "EDITING",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Compact completion pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            if (isAllReady) EmeraldReady.copy(alpha = if (isDark) 0.18f else 0.12f)
                            else inputFill
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (isAllReady) EmeraldReady.copy(alpha = 0.45f) else cardBorder,
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Canvas(modifier = Modifier.size(13.dp)) {
                        val strokePx = 2.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = progressColor.copy(alpha = 0.22f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = progressColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$completedSections/$safeTotal Ready",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        maxLines = 1
                    )
                }
            }

            // Bottom Row: Inline Serial Input + Save/Refresh buttons | Live Total Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                var serialFocused by remember { mutableStateOf(false) }
                val serialTextStyle = TextStyle(
                    color = primaryText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                )
                val serialKineticTransformation = if (!isSerialLocked) {
                    rememberKineticTypingTransformation(
                        text = serialNumber,
                        accentColor = primaryAccent,
                        baseTextColor = primaryText,
                        textStyle = serialTextStyle
                    )
                } else {
                    androidx.compose.ui.text.input.VisualTransformation.None
                }
                val fieldShape = appInputShape()
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(fieldShape)
                        .background(inputFill)
                        .border(1.dp, if (serialFocused) primaryAccent else inputBorder, fieldShape)
                        .kineticKeystrokePulse(
                            textLength = serialNumber.length,
                            isFocused = serialFocused && !isSerialLocked,
                            accentColor = primaryAccent,
                            shape = fieldShape
                        )
                        .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (isSerialLocked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = primaryAccent,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                            Text(
                                text = "SERIAL NO.",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = secondaryText
                            )
                        }
                        BasicTextField(
                            value = serialNumber,
                            onValueChange = {
                                if (!isSerialLocked) onSerialNumberChange(it)
                            },
                            readOnly = isSerialLocked,
                            singleLine = true,
                            visualTransformation = serialKineticTransformation,
                            textStyle = serialTextStyle,
                            cursorBrush = SolidColor(primaryAccent),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { serialFocused = it.isFocused || it.hasFocus }
                                .testTag(serialInputTestTag),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (serialNumber.isEmpty()) {
                                        Text(
                                            text = placeholderText,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = secondaryText.copy(alpha = 0.7f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }

                    if (!isSerialLocked) {
                        IconButton(
                            onClick = onSaveSerial,
                            modifier = Modifier.testTag("save_serial_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(primaryAccent.copy(alpha = if (isDark) 0.22f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save Serial Number",
                                    tint = primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onNewSerial,
                        modifier = Modifier.testTag("new_serial_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(primaryAccent.copy(alpha = if (isDark) 0.14f else 0.08f))
                                .border(0.75.dp, primaryAccent.copy(alpha = 0.28f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "New Serial",
                                tint = primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Right-aligned live total badge
                Column(
                    modifier = Modifier
                        .clip(fieldShape)
                        .background(
                            if (totalAmount > 0.0) primaryAccent.copy(alpha = if (isDark) 0.15f else 0.10f)
                            else inputFill
                        )
                        .border(
                            width = 1.dp,
                            color = if (totalAmount > 0.0) primaryAccent.copy(alpha = 0.36f) else inputBorder,
                            shape = fieldShape
                        )
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (totalAmount > 0.0) "TOTAL" else "STATUS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = secondaryText,
                        maxLines = 1
                    )
                    Text(
                        text = if (totalAmount > 0.0) AppFormatter.formatMoneyWhole(totalAmount) else "New Entry",
                        fontSize = if (totalAmount > 0.0) 14.5.sp else 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = totalFg,
                        maxLines = 1,
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                    )
                }
            }
    }
}

/**
 * Outlined Studio Section Group: minimal external header slightly above a crisp solid card
 * with a subtle palette-tinted hairline border. Forces all child inputs into Matte Studio mode.
 */
@Composable
fun ModernFormSectionCard(
    title: String,
    icon: ImageVector,
    badgeState: SectionBadgeState = SectionBadgeState.OPTIONAL,
    iconTileColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    backdrop: Backdrop? = null,
    hazeState: dev.chrisbanes.haze.HazeState? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val activePalette = LocalAppPalette.current
    val primaryAccent = activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val secondaryText = matteStudioSecondaryText(isDark)

    val statusText = when (badgeState) {
        SectionBadgeState.COMPLETE -> "Done ✓"
        SectionBadgeState.REQUIRED -> "Required"
        SectionBadgeState.OPTIONAL -> "Optional"
    }
    val statusColor = when (badgeState) {
        SectionBadgeState.COMPLETE -> if (isDark) Color(0xFF34D399) else Color(0xFF047857)
        SectionBadgeState.REQUIRED -> if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
        SectionBadgeState.OPTIONAL -> Color(0xFF64748B)
    }

    val innerSpec = remember(isDark, isAmoled, primaryAccent) {
        FieldGlassSpec(
            backdrop = null,
            hazeState = null,
            isDark = isDark,
            flat = true,
            accent = primaryAccent,
            isAmoled = isAmoled,
            matteStudio = true
        )
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // External minimal section header above the card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(primaryAccent)
                )
                Text(
                    text = title.uppercase(),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = statusText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Crisp elevated solid card housing this section's fields
        CompositionLocalProvider(
            LocalMatteStudioForm provides true,
            LocalFieldGlassSpec provides innerSpec
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .modernFormCardSurface(
                        shape = appCardShape(),
                        backdrop = backdrop,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentColor = primaryAccent
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

/**
 * Compact solid read-only calculated readout pod matching the Studio input style.
 */
@Composable
fun ModernReadonlyBalancePod(
    label: String,
    amount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val isPending = amount > 0.0
    val podTint = if (isPending) CoralBalance else EmeraldReady
    val valueColor = when {
        isPending && isDark -> Color(0xFFFDBA74)
        isPending -> Color(0xFFC2410C)
        isDark -> Color(0xFF34D399)
        else -> Color(0xFF047857)
    }
    val secondaryText = matteStudioSecondaryText(isDark)

    val podShape = appInputShape()
    Column(
        modifier = modifier
            .clip(podShape)
            .background(
                lerp(
                    matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = podTint),
                    podTint,
                    if (isDark) 0.12f else 0.08f
                ),
                podShape
            )
            .border(
                width = 1.1.dp,
                color = podTint.copy(alpha = if (isDark) 0.38f else 0.30f),
                shape = podShape
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = AppFormatter.formatMoneyWhole(amount),
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
        )
    }
}
