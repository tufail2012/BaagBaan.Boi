package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.security.SettingsInsetDivider
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.ReceiptTemplateStyle
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.example.util.ReceiptData
import com.example.util.ReceiptGenerator
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val SAMPLE_PREVIEW_RECEIPT = ReceiptData(
    serialNumber = "#LP-85",
    bookingDate = "2026-12-18",
    farmerName = "Tariq Ah. Lone",
    contactNumber = "+91 94190 45120",
    address = "Bijbehara, Anantnag",
    orchardLocation = "Hilltop Apple Orchard",
    serviceCategory = "Local Plants",
    plantVariety = "Nerissimo Gala",
    quantity = "250",
    totalAmount = 125000.0,
    amountPaid = 75000.0,
    remainingBalance = 50000.0,
    paymentStatus = "Advance Paid",
    expectedDelivery = "2027-02-15",
    rootstock = "M9-T337",
    feathers = "5 branches",
    recordType = "croprecord",
    recordId = 85L,
    costPerPlant = 500.0
)

private fun ReceiptTemplateStyle.swatchColors(): List<Color> = when (this) {
    ReceiptTemplateStyle.CLASSIC -> listOf(Color(0xFF1B3B2B), Color(0xFF801B1B), Color(0xFFD4AF37), Color(0xFFF5F2E9))
    ReceiptTemplateStyle.EXECUTIVE_EMERALD -> listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFFD97706), Color(0xFFECFDF5))
    ReceiptTemplateStyle.MINIMAL_STUDIO -> listOf(Color(0xFF0F172A), Color(0xFF64748B), Color(0xFF059669), Color(0xFFF8FAFC))
    ReceiptTemplateStyle.ROYAL_HERITAGE -> listOf(Color(0xFF1B4332), Color(0xFFB08968), Color(0xFFFDFBF7), Color(0xFF7F5539))
}

@Composable
fun DigitalReceiptStyleSubPage(
    isDark: Boolean,
    isAmoled: Boolean,
    currentAccentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
    val customHaptics = rememberHaptics()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val cardFill = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val subtleBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f)
    )

    val selectedStyle = DisplayPreferences.receiptTemplateStyle
    var showZoomDialog by remember { mutableStateOf(false) }

    // Cache rendered receipt bitmaps per template so switching back is instant.
    val previewCache = remember { mutableStateMapOf<ReceiptTemplateStyle, Bitmap>() }
    val activeBitmap = previewCache[selectedStyle]

    LaunchedEffect(selectedStyle) {
        if (!previewCache.containsKey(selectedStyle)) {
            val rendered = withContext(Dispatchers.Default) {
                ReceiptGenerator.generateReceiptBitmap(
                    data = SAMPLE_PREVIEW_RECEIPT,
                    context = context,
                    styleOverride = selectedStyle
                )
            }
            previewCache[selectedStyle] = rendered
        }
    }

    val paintBackdrop: ContentDrawScope.() -> Unit = remember(flatBgColor) {
        {
            drawRect(flatBgColor)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(flatBgColor)
            .testTag("digital_receipt_style_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberScrollUnderHeaderTopPadding() + 10.dp,
                        bottom = navBarBottom + 28.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Live Receipt Preview Card
                Surface(
                    shape = appCardShape(),
                    color = cardFill,
                    border = subtleBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receipt_preview_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f),
                                        Color.Transparent
                                    ),
                                    center = Offset(200f, 80f),
                                    radius = 520f
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LIVE PREVIEW",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp,
                                    color = currentAccentColor
                                )
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable(enabled = activeBitmap != null) {
                                            customHaptics.play(Haptic.Tick)
                                            showZoomDialog = true
                                        }
                                        .testTag("receipt_preview_zoom_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ZoomIn,
                                            contentDescription = "Zoom preview",
                                            tint = currentAccentColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Tap to expand",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = currentAccentColor
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .widthIn(max = 310.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                                    .border(
                                        width = 1.dp,
                                        color = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = activeBitmap != null) {
                                        customHaptics.play(Haptic.Tick)
                                        showZoomDialog = true
                                    }
                                    .testTag("receipt_preview_image_container"),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = Pair(selectedStyle, activeBitmap),
                                    transitionSpec = {
                                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                                            fadeOut(tween(160))
                                    },
                                    label = "ReceiptPreviewCrossfade"
                                ) { (_, bmp) ->
                                    if (bmp != null) {
                                        val aspect = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "${selectedStyle.label} receipt preview",
                                            contentScale = ContentScale.FillWidth,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(aspect)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(340.dp)
                                                .background(if (isDark || isAmoled) Color(0xFF1A1D24) else Color(0xFFF1F5F9)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = currentAccentColor,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Sample: Tariq Ah. Lone · #LP-85 · Advance Paid",
                                fontSize = 11.5.sp,
                                color = secondaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 2. Selectable Receipt Templates List
                SettingsInsetGroup(
                    title = "Receipt Templates",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    ReceiptTemplateStyle.entries.forEachIndexed { index, style ->
                        val isSelected = style == selectedStyle
                        val checkScale by animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0.7f,
                            animationSpec = tween(200),
                            label = "ReceiptCheckScale"
                        )
                        val rowTint by animateColorAsState(
                            targetValue = if (isSelected) {
                                currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.08f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(180),
                            label = "ReceiptRowTint"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .background(rowTint)
                                .clickable {
                                    if (style != selectedStyle) {
                                        customHaptics.play(Haptic.Select)
                                        DisplayPreferences.setReceiptTemplateStyle(context, style)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("receipt_style_${style.id}_card"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Palette Color Swatch Preview Dots
                            val swatches = remember(style) { style.swatchColors() }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(appSmallShape())
                                    .background(swatches.last())
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.75.dp,
                                        color = if (isSelected) currentAccentColor else Color.Black.copy(alpha = 0.14f),
                                        shape = appSmallShape()
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(swatches[0]))
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(swatches[1]))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(swatches[2]))
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(swatches[3])
                                                .border(0.5.dp, Color.Black.copy(alpha = 0.2f), CircleShape)
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = style.label,
                                        fontSize = 15.5.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = primaryTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (style == ReceiptTemplateStyle.CLASSIC) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = secondaryTextColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "DEFAULT",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp,
                                                color = secondaryTextColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = style.subtitle,
                                    fontSize = 12.5.sp,
                                    color = secondaryTextColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Radio / Checkmark Indicator
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .scale(checkScale)
                                    .clip(CircleShape)
                                    .background(if (isSelected) currentAccentColor else Color.Transparent)
                                    .border(
                                        width = if (isSelected) 0.dp else 1.5.dp,
                                        color = if (isSelected) Color.Transparent else secondaryTextColor.copy(alpha = 0.45f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected template",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        if (index < ReceiptTemplateStyle.entries.lastIndex) {
                            SettingsInsetDivider()
                        }
                    }
                }

                // 3. Helper note
                Text(
                    text = "Applies automatically to every shared, printed, WhatsApp, and viewed digital receipt across BaagBaan Boi. All templates include your nursery details, itemized plants, payment totals, and scannable verification QR code.",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = secondaryTextColor,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        val isScrolled by remember { derivedStateOf { scrollState.value > 0 } }
        TopHeaderScrollScrim(
            isScrolling = isScrolled,
            scrollOffset = 0f,
            scrollOffsetProvider = null,
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header ("Digital Receipt Style")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        LiquidGlassPreference.enabled &&
                            isGlassSupported() &&
                            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) -> {
                            Modifier
                                .liquidGlassNav(
                                    shape = headerShape,
                                    backdrop = headerBackdrop,
                                    area = LiquidGlassArea.NAV_AND_HEADER
                                )
                                .glassEdge(headerShape, LiquidGlassArea.NAV_AND_HEADER)
                        }
                        MaterialLookPreference.enabled -> {
                            Modifier.material3SoftBlurSurface(
                                backdrop = headerBackdrop,
                                shape = headerShape
                            )
                        }
                        else -> {
                            Modifier
                                .background(
                                    color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = headerShape
                                )
                                .border(
                                    width = 0.75.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    shape = headerShape
                                )
                        }
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("digital_receipt_style_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF059669).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669),
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp, end = 14.dp)
                ) {
                    Text(
                        text = "Digital Receipt Style",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedStyle.label,
                        fontSize = 11.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showZoomDialog && activeBitmap != null) {
        ReceiptFullScreenZoomDialog(
            bitmap = activeBitmap,
            title = selectedStyle.label,
            onDismiss = { showZoomDialog = false }
        )
    }
}

@Composable
private fun ReceiptFullScreenZoomDialog(
    bitmap: Bitmap,
    title: String,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                        scale = newScale
                        if (newScale > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                }
                .testTag("receipt_zoom_dialog")
        ) {
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState(), enabled = scale <= 1.01f)
                    .padding(horizontal = 16.dp, vertical = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "$title full preview",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect)
                        .clip(RoundedCornerShape(10.dp))
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$title · Pinch to zoom",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .testTag("receipt_zoom_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close preview",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
