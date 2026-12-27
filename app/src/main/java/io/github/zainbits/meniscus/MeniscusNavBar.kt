package io.github.zainbits.meniscus

import android.graphics.Paint
import android.graphics.RuntimeShader
import android.view.RoundedCorner
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zainbits.cohesion.GlassPass
import io.github.zainbits.cohesion.LocalGlassMode
import io.github.zainbits.cohesion.LocalGlassStyle
import io.github.zainbits.cohesion.positionOf
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * One tab of a [MeniscusNavBar]: a label (also its accessibility name) and an icon, given either as a
 * drawable resource or as an [ImageVector]. An optional selected icon (for example the filled version of an
 * outlined icon) shows in the selected pill; the two cross-fade as the pill moves. Without one, the pill shows
 * the same icon.
 */
@Immutable
public class MeniscusNavItem private constructor(
    public val label: String,
    @param:DrawableRes @get:DrawableRes public val iconResId: Int,
    public val imageVector: ImageVector?,
    @param:DrawableRes @get:DrawableRes public val selectedIconResId: Int,
    public val selectedImageVector: ImageVector?,
) {
    public constructor(label: String, @DrawableRes iconResId: Int) : this(label, iconResId, null, 0, null)
    public constructor(label: String, imageVector: ImageVector) : this(label, 0, imageVector, 0, null)
    public constructor(label: String, @DrawableRes iconResId: Int, @DrawableRes selectedIconResId: Int) :
        this(label, iconResId, null, selectedIconResId, null)
    public constructor(label: String, imageVector: ImageVector, selectedImageVector: ImageVector) :
        this(label, 0, imageVector, 0, selectedImageVector)

    override fun equals(other: Any?): Boolean =
        other is MeniscusNavItem && label == other.label && iconResId == other.iconResId && imageVector == other.imageVector &&
            selectedIconResId == other.selectedIconResId && selectedImageVector == other.selectedImageVector

    override fun hashCode(): Int {
        var h = (label.hashCode() * 31 + iconResId) * 31 + (imageVector?.hashCode() ?: 0)
        h = (h * 31 + selectedIconResId) * 31 + (selectedImageVector?.hashCode() ?: 0)
        return h
    }

    override fun toString(): String = "MeniscusNavItem(label=$label)"
}

/**
 * Colors of a [MeniscusNavBar]; build one with [MeniscusNavBarDefaults.colors].
 *
 * @property badgeColor background of a tab's badge (see `badges` on [MeniscusNavBar]).
 * @property badgeContentColor text of a tab's badge.
 */
@Immutable
public class MeniscusNavBarColors(
    public val containerColor: Color,
    public val selectedContainerColor: Color,
    public val contentColor: Color,
    public val selectedContentColor: Color,
    public val borderColor: Color,
    public val badgeColor: Color = Color(0xFFE5484D),
    public val badgeContentColor: Color = Color.White,
) {
    override fun equals(other: Any?): Boolean =
        other is MeniscusNavBarColors &&
            containerColor == other.containerColor &&
            selectedContainerColor == other.selectedContainerColor &&
            contentColor == other.contentColor &&
            selectedContentColor == other.selectedContentColor &&
            borderColor == other.borderColor &&
            badgeColor == other.badgeColor &&
            badgeContentColor == other.badgeContentColor

    override fun hashCode(): Int {
        var h = containerColor.hashCode()
        h = 31 * h + selectedContainerColor.hashCode()
        h = 31 * h + contentColor.hashCode()
        h = 31 * h + selectedContentColor.hashCode()
        h = 31 * h + borderColor.hashCode()
        h = 31 * h + badgeColor.hashCode()
        h = 31 * h + badgeContentColor.hashCode()
        return h
    }
}

/** Defaults for [MeniscusNavBar]. The spacing values help place the floating bar and pad content above it. */
public object MeniscusNavBarDefaults {
    /** Most items a bar can hold; it is baked into the shader's uniform arrays. */
    public const val MaxItems: Int = MeniscusMotion.MAX_SLOTS

    /** Height of the bar (the default for `height` on [MeniscusNavBar]). */
    public val Height: Dp = 64.dp

    /** Smallest height that still fits an icon above a label. */
    public val MinHeight: Dp = 52.dp

    /** Suggested horizontal margin between the bar and the screen edges. */
    public val SideMargin: Dp = 12.dp

    /** Suggested gap between the bar and the navigation bar inset below it. */
    public val BottomGap: Dp = 8.dp

    /** Material 3 colors: a neutral surface group and a primary pill for the selected tab. */
    @Composable
    public fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
        contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
        borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
        badgeColor: Color = MaterialTheme.colorScheme.error,
        badgeContentColor: Color = MaterialTheme.colorScheme.onError,
    ): MeniscusNavBarColors = MeniscusNavBarColors(
        containerColor = containerColor,
        selectedContainerColor = selectedContainerColor,
        contentColor = contentColor,
        selectedContentColor = selectedContentColor,
        borderColor = borderColor,
        badgeColor = badgeColor,
        badgeContentColor = badgeContentColor,
    )
}

private object MeniscusDimensions {
    val SELECTED_PILL_WIDTH = 64.dp
    val GROUP_GAP = 10.dp
    val BORDER_WIDTH = 1.dp

    /** Outer bottom corner radius when the display reports no rounded corners (emulators, square screens). */
    val FALLBACK_OUTER_CORNER_RADIUS = 32.dp
    val ICON_SIZE = 24.dp
    val BADGE_HEIGHT = 16.dp
    val BADGE_DOT = 8.dp
    val ICON_LABEL_GAP = 2.dp
    val RIPPLE_RADIUS = 28.dp
    const val LABEL_SELECTED_SCALE = 0.85f
}

/**
 * Floating navigation bar whose selected item is a detached accent pill. Changing the selection pinches the
 * new item off its group like a drop and lets the old one coalesce back, driven by spring physics and drawn
 * by an AGSL signed-distance shader. Icons and labels are ordinary composables layered above the shape.
 *
 * The outer bottom corners follow the screen's rounded corners, so place the bar near the bottom edge
 * (for example with [MeniscusNavBarDefaults.SideMargin] and [MeniscusNavBarDefaults.BottomGap] above the
 * navigation bar inset). Respects right-to-left layouts and the system animator duration scale.
 *
 * @param items 1 to [MeniscusNavBarDefaults.MaxItems] tabs.
 * @param selectedIndex index of the selected tab in [items].
 * @param onSelect called with the index of the tab the user tapped.
 * @param colors see [MeniscusNavBarDefaults.colors].
 * @param labelStyle text style of the labels of unselected tabs.
 * @param glass draws the bar as liquid glass over a backdrop instead of solid colours; null = solid.
 * @param height bar height, at least [MeniscusNavBarDefaults.MinHeight]; the selected pill keeps its proportions.
 * @param badges a badge per tab, by index: a short text such as a count ("3", "9+"), an empty string for a dot, or
 *   null (or a missing entry) for none. The badge sits on the icon's top end and moves with it.
 */
@Composable
public fun MeniscusNavBar(
    items: List<MeniscusNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: MeniscusNavBarColors = MeniscusNavBarDefaults.colors(),
    labelStyle: TextStyle = MaterialTheme.typography.labelMedium,
    glass: MeniscusGlass? = null,
    height: Dp = MeniscusNavBarDefaults.Height,
    badges: List<String?> = emptyList(),
) {
    val count = items.size
    require(count in 1..MeniscusMotion.MAX_SLOTS) { "MeniscusNavBar supports 1..${MeniscusMotion.MAX_SLOTS} items" }
    val barHeight = height.coerceAtLeast(MeniscusNavBarDefaults.MinHeight)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val visualSelected = if (rtl) count - 1 - selectedIndex else selectedIndex
    val model = remember { MeniscusModel() }
    val renderer = remember { MeniscusRenderer() }
    val frame = remember { mutableLongStateOf(0L) }
    val view = LocalView.current
    val fallbackRadiusPx = with(LocalDensity.current) { MeniscusDimensions.FALLBACK_OUTER_CORNER_RADIUS.toPx() }
    var outerBottomLeft by remember { mutableFloatStateOf(fallbackRadiusPx) }
    var outerBottomRight by remember { mutableFloatStateOf(fallbackRadiusPx) }

    // Liquid glass (Cohesion): the bar's outline as a scene drawn by one glass pass.
    val glassScene = remember { MeniscusScene() }
    val glassPass = remember(glassScene) { GlassPass(glassScene) }
    val graphicsContext = LocalGraphicsContext.current
    DisposableEffect(glassPass, graphicsContext) {
        glassPass.attach(graphicsContext)
        onDispose { glassPass.detach(graphicsContext) }
    }
    var glassOffset by remember { mutableStateOf(Offset.Unspecified) }
    var barCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val baseGlassStyle = LocalGlassStyle.current
    val glassStyle = glass?.style ?: remember(baseGlassStyle, colors.selectedContainerColor) {
        baseGlassStyle.copy(accentTint = colors.selectedContainerColor, accentSolidColor = colors.selectedContainerColor)
    }
    val glassMode = glass?.mode ?: LocalGlassMode.current

    LaunchedEffect(model, visualSelected) {
        model.select(visualSelected)
        var last = -1L
        val onFrame: (Long) -> Boolean = { now ->
            // Same source Compose animations use for the system animator duration scale; 0 means "jump".
            val scale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
            if (scale == 0f) {
                model.snapToTarget()
            } else if (last >= 0L) {
                model.step(((now - last) / scale).toLong())
            }
            last = now
            frame.longValue = now
            !model.isAtRest
        }
        while (withFrameNanos(onFrame)) Unit
    }

    Layout(
        content = {
            items.forEachIndexed { index, item ->
                MeniscusSlot(
                    item = item,
                    selected = index == selectedIndex,
                    slot = if (rtl) count - 1 - index else index,
                    model = model,
                    frame = frame,
                    contentColor = colors.contentColor,
                    selectedContentColor = colors.selectedContentColor,
                    labelStyle = labelStyle,
                    badge = badges.getOrNull(index),
                    badgeColor = colors.badgeColor,
                    badgeContentColor = colors.badgeContentColor,
                    onClick = { onSelect(index) },
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .selectableGroup()
            .onGloballyPositioned { coordinates ->
                barCoordinates = coordinates
                if (glass != null) glassOffset = glass.backdrop.positionOf(coordinates) ?: Offset.Unspecified
                val r = coordinates.size.height * 0.5f
                val position = coordinates.positionInWindow()
                val left = position.x
                val right = position.x + coordinates.size.width
                val bottom = position.y + coordinates.size.height
                val insets = view.rootWindowInsets
                val bl = insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.takeIf { it.radius > 0 }
                val br = insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.takeIf { it.radius > 0 }
                // Concentric with the screen corner: share its centre, so radius = screen radius − distance to edge.
                outerBottomLeft = if (bl == null) {
                    min(fallbackRadiusPx, r)
                } else {
                    min(bl.center.x - left, bottom - bl.center.y).coerceIn(0f, r)
                }
                outerBottomRight = if (br == null) {
                    min(fallbackRadiusPx, r)
                } else {
                    min(right - br.center.x, bottom - br.center.y).coerceIn(0f, r)
                }
            }
            .drawBehind {
                frame.longValue
                if (glass != null) {
                    val liveOffset = barCoordinates?.let { glass.backdrop.positionOf(it) } ?: glassOffset
                    glassScene.update(model, size.height * 0.5f, outerBottomLeft, outerBottomRight)
                    with(glassPass) { draw(graphicsContext, glass.backdrop, liveOffset, glassStyle, glassMode) }
                    return@drawBehind
                }
                renderer.draw(
                    scope = this,
                    model = model,
                    outerBottomLeft = outerBottomLeft,
                    outerBottomRight = outerBottomRight,
                    neutral = colors.containerColor.toArgb(),
                    accent = colors.selectedContainerColor.toArgb(),
                    border = colors.borderColor.toArgb(),
                    borderWidth = MeniscusDimensions.BORDER_WIDTH.toPx(),
                )
            },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        model.configure(
            count = count,
            widthPx = width.toFloat(),
            heightPx = height.toFloat(),
            gapPx = MeniscusDimensions.GROUP_GAP.toPx(),
            selectedWidthPx = MeniscusDimensions.SELECTED_PILL_WIDTH.toPx() * (barHeight / MeniscusNavBarDefaults.Height),
            selected = visualSelected,
        )
        model.select(visualSelected)
        val placeables = measurables.mapIndexed { index, measurable ->
            val slot = if (rtl) count - 1 - index else index
            val slotWidth = (model.targetRight(slot) - model.targetLeft(slot)).roundToInt().coerceAtLeast(0)
            measurable.measure(Constraints.fixed(slotWidth, height))
        }
        layout(width, height) {
            frame.longValue
            for (index in placeables.indices) {
                val placeable = placeables[index]
                val slot = if (rtl) count - 1 - index else index
                placeable.place((model.slotCenter(slot) - placeable.width * 0.5f).roundToInt(), 0)
            }
        }
    }
}

@Composable
private fun MeniscusSlot(
    item: MeniscusNavItem,
    selected: Boolean,
    slot: Int,
    model: MeniscusModel,
    frame: MutableLongState,
    contentColor: Color,
    selectedContentColor: Color,
    labelStyle: TextStyle,
    badge: String?,
    badgeColor: Color,
    badgeContentColor: Color,
    onClick: () -> Unit,
) {
    val painter: Painter = item.imageVector?.let { rememberVectorPainter(it) } ?: painterResource(item.iconResId)
    val selectedPainter: Painter = item.selectedImageVector?.let { rememberVectorPainter(it) }
        ?: item.selectedIconResId.takeIf { it != 0 }?.let { painterResource(it) }
        ?: painter
    var labelHeight by remember { mutableIntStateOf(0) }
    val iconLabelGapPx = with(LocalDensity.current) { MeniscusDimensions.ICON_LABEL_GAP.toPx() }
    Box(
        modifier = Modifier
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = ripple(bounded = false, radius = MeniscusDimensions.RIPPLE_RADIUS),
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { contentDescription = if (badge.isNullOrEmpty()) item.label else "${item.label}, $badge" },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(MeniscusDimensions.ICON_SIZE)
                    .graphicsLayer {
                        frame.longValue
                        // The label fades out, so the icon slides down to the pill's centre.
                        translationY = model.slotAccent(slot) * (iconLabelGapPx + labelHeight) * 0.5f
                    },
            ) {
                Icon(
                    painter = painter,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(MeniscusDimensions.ICON_SIZE).graphicsLayer {
                        frame.longValue
                        alpha = 1f - model.slotAccent(slot)
                    },
                )
                Icon(
                    painter = selectedPainter,
                    contentDescription = null,
                    tint = selectedContentColor,
                    modifier = Modifier.size(MeniscusDimensions.ICON_SIZE).graphicsLayer {
                        frame.longValue
                        alpha = model.slotAccent(slot)
                    },
                )
                if (badge != null) MeniscusBadge(badge, badgeColor, badgeContentColor)
            }
            Spacer(Modifier.height(MeniscusDimensions.ICON_LABEL_GAP))
            Text(
                text = item.label,
                color = if (selected) selectedContentColor else contentColor,
                style = labelStyle,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .onSizeChanged { labelHeight = it.height }
                    .graphicsLayer {
                        frame.longValue
                        val accent = model.slotAccent(slot)
                        alpha = (1f - 2f * accent).coerceAtLeast(0f)
                        val scale = 1f - (1f - MeniscusDimensions.LABEL_SELECTED_SCALE) * accent
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
    }
}

/** A count or a dot over the icon's top end; it may reach past the icon box. */
@Composable
private fun BoxScope.MeniscusBadge(text: String, color: Color, contentColor: Color) {
    val dot = text.isEmpty()
    val size = if (dot) MeniscusDimensions.BADGE_DOT else MeniscusDimensions.BADGE_HEIGHT
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = if (dot) 2.dp else 8.dp, y = if (dot) (-1).dp else (-5).dp)
            .wrapContentSize(unbounded = true)
            .defaultMinSize(minWidth = size, minHeight = size)
            .height(size)
            .background(color, CircleShape)
            .padding(horizontal = if (dot) 0.dp else 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!dot) {
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/** Owns the shader, paint and uniform buffers; a frame only rewrites uniforms. */
private class MeniscusRenderer {
    private val shader = RuntimeShader(MENISCUS_AGSL)
    private val paint = Paint().apply { shader = this@MeniscusRenderer.shader }
    private val slots = FloatArray(MeniscusMotion.MAX_SLOTS * 4)
    private val bridges = FloatArray((MeniscusMotion.MAX_SLOTS - 1) * 4)
    private var neutral = 0
    private var accent = 0
    private var border = 0
    private var colorsSet = false

    fun draw(
        scope: DrawScope,
        model: MeniscusModel,
        outerBottomLeft: Float,
        outerBottomRight: Float,
        neutral: Int,
        accent: Int,
        border: Int,
        borderWidth: Float,
    ) {
        if (model.count == 0) return
        if (!colorsSet || neutral != this.neutral || accent != this.accent || border != this.border) {
            shader.setColorUniform("uNeutral", neutral)
            shader.setColorUniform("uAccent", accent)
            shader.setColorUniform("uBorderColor", border)
            this.neutral = neutral
            this.accent = accent
            this.border = border
            colorsSet = true
        }
        model.fillSlots(slots)
        model.fillBridges(bridges)
        val r = model.radius
        shader.setFloatUniform("uBorder", borderWidth)
        shader.setFloatUniform("uCount", model.count.toFloat())
        shader.setFloatUniform("uCy", scope.size.height * 0.5f)
        shader.setFloatUniform("uR", r)
        shader.setFloatUniform("uOuterBL", outerBottomLeft.coerceIn(0f, r))
        shader.setFloatUniform("uOuterBR", outerBottomRight.coerceIn(0f, r))
        shader.setFloatUniform("uSlots", slots)
        shader.setFloatUniform("uBridges", bridges)
        scope.drawContext.canvas.nativeCanvas.drawRect(0f, 0f, scope.size.width, scope.size.height, paint)
    }
}

private const val SLOTS = MeniscusMotion.MAX_SLOTS

/**
 * Union of per-slot rounded boxes (inner ends are semicircles, outer bottom corners concentric with the
 * screen) and capillary bridges (box minus two circular fillets, see MeniscusModel.bridgeGeometry).
 * Coverage is the analytic 1px anti-aliased edge of that signed distance, so outlines stay crisp.
 * Accent blends across each junction over the neck half-width, which collapses to the gap once pinched.
 */
private val MENISCUS_AGSL = """
uniform float uCount;
uniform float uCy;
uniform float uR;
uniform float uOuterBL;
uniform float uOuterBR;
uniform float uBorder;
uniform float uSlots[${SLOTS * 4}];
uniform float uBridges[${(SLOTS - 1) * 4}];
layout(color) uniform half4 uNeutral;
layout(color) uniform half4 uAccent;
layout(color) uniform half4 uBorderColor;

float sdSlot(float2 p, float l, float r, float rbl, float rbr) {
    float2 q = float2(p.x - 0.5 * (l + r), p.y - uCy);
    float rad = q.y > 0.0 ? (q.x > 0.0 ? rbr : rbl) : uR;
    float2 d = abs(q) - float2(0.5 * (r - l), uR) + rad;
    return min(max(d.x, d.y), 0.0) + length(max(d, 0.0)) - rad;
}

float sdBridge(float2 p, float xm, float hw, float k, float n) {
    float2 q = float2(p.x - xm, abs(p.y - uCy));
    float hh = n + k;
    float2 d = float2(abs(q.x) - hw, q.y - hh);
    float box = min(max(d.x, d.y), 0.0) + length(max(d, 0.0));
    return max(box, k - length(float2(q.x, q.y - hh)));
}

half4 main(float2 p) {
    float d = 10000.0;
    float a = uSlots[2];
    for (int i = 0; i < $SLOTS; i++) {
        if (float(i) < uCount) {
            float rbl = i == 0 ? uOuterBL : uR;
            float rbr = float(i) == uCount - 1.0 ? uOuterBR : uR;
            d = min(d, sdSlot(p, uSlots[i * 4], uSlots[i * 4 + 1], rbl, rbr));
        }
    }
    for (int j = 0; j < ${SLOTS - 1}; j++) {
        if (float(j) < uCount - 1.0) {
            float xm = uBridges[j * 4];
            float t = uSlots[j * 4 + 3];
            a += (uSlots[j * 4 + 6] - uSlots[j * 4 + 2]) * smoothstep(xm - t, xm + t, p.x);
            float n = uBridges[j * 4 + 3];
            if (n > 0.0) {
                d = min(d, sdBridge(p, xm, uBridges[j * 4 + 1], uBridges[j * 4 + 2], n));
            }
        }
    }
    half coverage = half(clamp(0.5 - d, 0.0, 1.0));
    // Stroke is the band within uBorder px of the outline, so it follows necks as they stretch and pinch.
    half fill = half(clamp(0.5 - d - uBorder, 0.0, 1.0));
    half4 body = mix(uNeutral, uAccent, half(clamp(a, 0.0, 1.0)));
    return mix(uBorderColor, body, fill) * coverage;
}
"""
