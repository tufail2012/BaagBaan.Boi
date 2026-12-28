package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.animation.IosMotion
import com.example.ui.animation.iosSwipeBack
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val QR_RECORD_PREFIX = "baagbaanboi://record"
private val IosCameraBlue = Color(0xFF0A84FF)
private val IosTorchAmber = Color(0xFFFF9F0A)
private val GlassScrimDark = Color(0xFF000000)
private val GlassRimWhite = Color(0xFFFFFFFF)
private val PermissionCardBg = Color(0xFF151820)
private val ErrorPillBg = Color(0xFFDC2626)
private val ErrorPillBorder = Color(0xFFFCA5A5)

/**
 * Shared glass chrome modifier for all floating QR Scanner controls.
 * Preserves high-contrast dark smoky legibility over bright live camera feeds
 * while respecting Liquid Glass, Material 3 Soft Blur, and Pure Flat modes.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
private fun Modifier.qrGlassControl(
    shape: CornerBasedShape,
    backdrop: Backdrop?,
    hazeState: HazeState?,
    isError: Boolean = false
): Modifier {
    val liquidActive = LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)
    val materialActive = MaterialLookPreference.enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val errorBorder = ErrorPillBorder.copy(alpha = 0.58f)
    val glassBorder = GlassRimWhite.copy(alpha = 0.24f)

    return when {
        liquidActive && backdrop != null -> {
            this
                .clip(shape)
                .liquidGlassNav(
                    shape = shape,
                    backdrop = backdrop,
                    area = LiquidGlassArea.NAV_AND_HEADER
                )
                .background(
                    color = if (isError) ErrorPillBg.copy(alpha = 0.30f) else GlassScrimDark.copy(alpha = 0.20f),
                    shape = shape
                )
                .then(
                    if (isError) Modifier.border(0.75.dp, errorBorder, shape)
                    else Modifier.glassEdge(shape, LiquidGlassArea.NAV_AND_HEADER)
                )
        }
        materialActive && hazeState != null -> {
            val hazeStyle = remember(isError) {
                HazeStyle(
                    backgroundColor = if (isError) ErrorPillBg.copy(alpha = 0.28f) else GlassScrimDark.copy(alpha = 0.28f),
                    blurRadius = 18.dp,
                    tints = listOf(
                        HazeTint(
                            color = if (isError) ErrorPillBg.copy(alpha = 0.28f) else GlassScrimDark.copy(alpha = 0.34f)
                        )
                    ),
                    noiseFactor = 0.025f
                )
            }
            this
                .clip(shape)
                .hazeEffect(state = hazeState, style = hazeStyle) {
                    inputScale = HazeInputScale.Fixed(0.5f)
                }
                .border(0.75.dp, if (isError) errorBorder else glassBorder, shape)
        }
        else -> {
            this
                .clip(shape)
                .background(
                    color = if (isError) ErrorPillBg.copy(alpha = 0.44f) else GlassScrimDark.copy(alpha = 0.56f),
                    shape = shape
                )
                .border(0.75.dp, if (isError) errorBorder else glassBorder, shape)
        }
    }
}

@OptIn(ExperimentalHazeApi::class)
@Composable
fun QrScannerDialog(
    onDismissRequest: () -> Unit,
    onQrScanned: (String) -> Unit,
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val scanQrAccent = customPaletteColor ?: MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = rememberHaptics()
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val currentOnQrScanned by rememberUpdatedState(onQrScanned)
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)

    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var isScanningActive by remember { mutableStateOf(true) }
    var isGalleryScanning by remember { mutableStateOf(false) }

    val isDisposed = remember { AtomicBoolean(false) }
    val barcodeScanner = remember { BarcodeScanning.getClient() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    fun dismissScannerGracefully() {
        haptics.play(Haptic.Tap)
        isScanningActive = false
        isDisposed.set(true)
        if (isFlashOn) {
            runCatching { cameraControl?.enableTorch(false) }
            isFlashOn = false
        }
        currentOnDismiss()
    }

    DisposableEffect(Unit) {
        isDisposed.set(false)
        onDispose {
            val provider = cameraProviderRef
            val scanner = barcodeScanner
            val executor = cameraExecutor
            val control = cameraControl
            isDisposed.set(true)
            cameraControl = null
            cameraProviderRef = null
            runCatching { control?.enableTorch(false) }
            if (provider != null) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    runCatching { provider.unbindAll() }
                }
            }
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                runCatching { scanner.close() }
                runCatching { executor.shutdownNow() }
            }
        }
    }

    val handleDecodedValue: (String, Boolean) -> Unit = { rawValue, fromGallery ->
        if (!isDisposed.get()) {
            if (rawValue.startsWith(QR_RECORD_PREFIX)) {
                isScanningActive = false
                haptics.play(Haptic.Success)
                mainExecutor.execute {
                    if (!isDisposed.get()) {
                        currentOnQrScanned(rawValue)
                    }
                }
            } else {
                isScanningActive = false
                haptics.play(Haptic.Error)
                errorMessage = if (fromGallery) {
                    "No valid BaagBaan Boi QR found in image"
                } else {
                    "Not a valid BaagBaan Boi receipt QR"
                }
            }
        }
    }

    // Zero-permission Android Photo Picker for scanning saved receipt screenshots
    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && !isDisposed.get()) {
            isGalleryScanning = true
            isScanningActive = false
            try {
                val inputImage = InputImage.fromFilePath(context, uri)
                barcodeScanner.process(inputImage)
                    .addOnSuccessListener(mainExecutor) { barcodes: List<Barcode> ->
                        isGalleryScanning = false
                        val matchingQr = barcodes
                            .mapNotNull { it.rawValue }
                            .firstOrNull { it.startsWith(QR_RECORD_PREFIX) }
                        if (!matchingQr.isNullOrBlank()) {
                            handleDecodedValue(matchingQr, true)
                        } else {
                            haptics.play(Haptic.Error)
                            errorMessage = "No valid BaagBaan Boi QR found in image"
                        }
                    }
                    .addOnFailureListener(mainExecutor) {
                        isGalleryScanning = false
                        haptics.play(Haptic.Error)
                        errorMessage = "No valid BaagBaan Boi QR found in image"
                    }
            } catch (_: Exception) {
                isGalleryScanning = false
                haptics.play(Haptic.Error)
                errorMessage = "No valid BaagBaan Boi QR found in image"
            }
        }
    }

    val openGalleryPicker = {
        haptics.play(Haptic.Tap)
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            delay(2800)
            errorMessage = null
            if (!isDisposed.get()) {
                isScanningActive = true
            }
        }
    }

    BackHandler(onBack = { dismissScannerGracefully() })

    val scanBeamTransition = rememberInfiniteTransition(label = "QrScanBeamTransition")
    val scanBeamProgress by scanBeamTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "QrScanBeamProgress"
    )

    val qrCameraBackdrop = rememberLayerBackdrop()
    val qrHazeState = remember { HazeState() }
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useFrostedOuterMask = supportsBlur && (
        (LiquidGlassPreference.enabled && LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)) ||
            MaterialLookPreference.enabled
        )

    Box(
        modifier = modifier
            .fillMaxSize()
            .iosSwipeBack(onBack = { dismissScannerGracefully() })
            .background(Color(0xFF0A0C10))
            .testTag("qr_scanner_dialog")
    ) {
        if (hasCameraPermission) {
            // Dedicated sibling layer capturing the live TextureView camera preview (zero cyclic refs).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(qrCameraBackdrop)
                    .hazeSource(state = qrHazeState)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            // COMPATIBLE (TextureView) allows HWUI/RenderEffect to blur & refract the live camera.
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }

                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        if (isDisposed.get()) return@addListener
                        val cameraProvider = runCatching { cameraProviderFuture.get() }.getOrNull()
                            ?: return@addListener
                        cameraProviderRef = cameraProvider

                        val preview = Preview.Builder()
                            .build()
                            .also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setTargetResolution(Size(1280, 720))
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                    if (isDisposed.get() || !isScanningActive) {
                                        imageProxy.close()
                                        return@setAnalyzer
                                    }
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null) {
                                        val image = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )
                                        barcodeScanner.process(image)
                                            .addOnSuccessListener(mainExecutor) { barcodes ->
                                                if (!isScanningActive || isDisposed.get()) return@addOnSuccessListener
                                                val rawValue = barcodes
                                                    .mapNotNull { it.rawValue }
                                                    .firstOrNull { it.isNotBlank() }
                                                if (!rawValue.isNullOrBlank()) {
                                                    handleDecodedValue(rawValue, false)
                                                }
                                            }
                                            .addOnFailureListener {
                                                // Continue scanning subsequent frames
                                            }
                                            .addOnCompleteListener {
                                                imageProxy.close()
                                            }
                                    } else {
                                        imageProxy.close()
                                    }
                                }
                            }

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            val camera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                            cameraControl = camera.cameraControl
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, mainExecutor)

                    previewView
                }
                )
            }

            // Frosted Glass outer mask (leaving the 260.dp QR cutout 100% sharp & clear) + Brackets + Laser + Helper Pill
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val frameSizeDp = minOf(260.dp, maxWidth - 56.dp, maxHeight - 280.dp).coerceAtLeast(180.dp)
                // Position viewfinder slightly above vertical center for balanced spacing above bottom dock.
                val frameTopDp = ((maxHeight - frameSizeDp) / 2f - 28.dp).coerceAtLeast(96.dp)
                val statusTopDp = frameTopDp + frameSizeDp + 30.dp

                // Layer A: Offscreen frosted mask with exact 28.dp rounded-square hole punched via BlendMode.Clear.
                val outerMaskStyle = remember {
                    HazeStyle(
                        backgroundColor = GlassScrimDark.copy(alpha = 0.24f),
                        blurRadius = 18.dp,
                        tints = listOf(HazeTint(GlassScrimDark.copy(alpha = 0.28f))),
                        noiseFactor = 0.03f
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (useFrostedOuterMask) {
                                    Modifier.hazeEffect(
                                        state = qrHazeState,
                                        style = outerMaskStyle
                                    ) {
                                        inputScale = HazeInputScale.Fixed(0.5f)
                                    }
                                } else {
                                    Modifier.background(GlassScrimDark.copy(alpha = 0.56f))
                                }
                            )
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val boxSize = frameSizeDp.toPx()
                        val left = (size.width - boxSize) / 2f
                        val top = frameTopDp.toPx()
                        val cornerRadius = 28.dp.toPx()

                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(boxSize, boxSize),
                            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                            blendMode = BlendMode.Clear
                        )
                    }
                }

                // Layer B: Sharp glass rim, 4 rounded corner brackets, and animated scan laser beam.
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val boxSize = frameSizeDp.toPx()
                    val left = (size.width - boxSize) / 2f
                    val top = frameTopDp.toPx()
                    val right = left + boxSize
                    val bottom = top + boxSize
                    val cornerRadius = 28.dp.toPx()
                    val arcDiameter = cornerRadius * 2f
                    val strokePx = 3.dp.toPx()
                    val armLen = 22.dp.toPx()

                    // Subtle glass rim around cutout
                    drawRoundRect(
                        color = GlassRimWhite.copy(alpha = 0.26f),
                        topLeft = Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(boxSize, boxSize),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // 4 Rounded Corner Brackets (28.dp arc + short straight arms)
                    val bracketStroke = Stroke(width = strokePx, cap = StrokeCap.Round)

                    // Top-left
                    drawArc(
                        color = scanQrAccent,
                        startAngle = 180f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(arcDiameter, arcDiameter),
                        style = bracketStroke
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(left, top + cornerRadius),
                        end = Offset(left, top + cornerRadius + armLen),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(left + cornerRadius, top),
                        end = Offset(left + cornerRadius + armLen, top),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )

                    // Top-right
                    drawArc(
                        color = scanQrAccent,
                        startAngle = 270f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(right - arcDiameter, top),
                        size = androidx.compose.ui.geometry.Size(arcDiameter, arcDiameter),
                        style = bracketStroke
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(right - cornerRadius, top),
                        end = Offset(right - cornerRadius - armLen, top),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(right, top + cornerRadius),
                        end = Offset(right, top + cornerRadius + armLen),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )

                    // Bottom-left
                    drawArc(
                        color = scanQrAccent,
                        startAngle = 90f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(left, bottom - arcDiameter),
                        size = androidx.compose.ui.geometry.Size(arcDiameter, arcDiameter),
                        style = bracketStroke
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(left, bottom - cornerRadius),
                        end = Offset(left, bottom - cornerRadius - armLen),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(left + cornerRadius, bottom),
                        end = Offset(left + cornerRadius + armLen, bottom),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )

                    // Bottom-right
                    drawArc(
                        color = scanQrAccent,
                        startAngle = 0f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(right - arcDiameter, bottom - arcDiameter),
                        size = androidx.compose.ui.geometry.Size(arcDiameter, arcDiameter),
                        style = bracketStroke
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(right - cornerRadius, bottom),
                        end = Offset(right - cornerRadius - armLen, bottom),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = scanQrAccent,
                        start = Offset(right, bottom - cornerRadius),
                        end = Offset(right, bottom - cornerRadius - armLen),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )

                    // Animated horizontal glowing scan laser beam inside cutout
                    if (isScanningActive && !isGalleryScanning && !reduceMotion) {
                        val verticalMargin = 20.dp.toPx()
                        val horizMargin = 22.dp.toPx()
                        val beamY = top + verticalMargin + (boxSize - verticalMargin * 2f) * scanBeamProgress
                        val beamGlowHeight = 26.dp.toPx()

                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    scanQrAccent.copy(alpha = 0.24f),
                                    scanQrAccent.copy(alpha = 0.0f)
                                ),
                                startY = beamY - beamGlowHeight,
                                endY = beamY + beamGlowHeight * 0.4f
                            ),
                            topLeft = Offset(left + horizMargin, beamY - beamGlowHeight),
                            size = androidx.compose.ui.geometry.Size(
                                width = boxSize - horizMargin * 2f,
                                height = beamGlowHeight * 1.4f
                            )
                        )

                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    scanQrAccent.copy(alpha = 0.92f),
                                    Color.White.copy(alpha = 0.95f),
                                    scanQrAccent.copy(alpha = 0.92f),
                                    Color.Transparent
                                ),
                                startX = left + horizMargin,
                                endX = right - horizMargin
                            ),
                            start = Offset(left + horizMargin, beamY),
                            end = Offset(right - horizMargin, beamY),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Helper / Error Status Pill anchored strictly 30.dp BELOW the viewfinder bottom edge (zero overlap).
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = statusTopDp, start = 24.dp, end = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = Triple(errorMessage, isGalleryScanning, isScanningActive),
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180))) togetherWith
                                (fadeOut(tween(130)) + scaleOut(targetScale = 0.96f, animationSpec = tween(130)))
                        },
                        label = "QrStatusPillTransition"
                    ) { (err, galleryBusy, _) ->
                        val isError = err != null
                        val pillShape = RoundedCornerShape(percent = 50)
                        val pillText = when {
                            isError -> err ?: ""
                            galleryBusy -> "Checking image for QR code..."
                            else -> "Align a BaagBaan Boi receipt QR inside the frame"
                        }

                        Row(
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .qrGlassControl(
                                    shape = pillShape,
                                    backdrop = qrCameraBackdrop,
                                    hazeState = qrHazeState,
                                    isError = isError
                                )
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                                .testTag(if (isError) "qr_error_pill" else "qr_status_pill"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isError) {
                                ThemedIcon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorPillBorder,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = pillText,
                                color = if (isError) Color.White else Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                fontWeight = if (isError) FontWeight.SemiBold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Bottom Floating Liquid Glass Control Dock (Flash/Torch + Gallery)
            val dockShape = RoundedCornerShape(percent = 50)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
                    .qrGlassControl(
                        shape = dockShape,
                        backdrop = qrCameraBackdrop,
                        hazeState = qrHazeState
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("qr_bottom_glass_dock"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val torchActiveColor = if (isFlashOn) IosTorchAmber else Color.White
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            if (isFlashOn) IosTorchAmber.copy(alpha = 0.20f) else Color.Transparent,
                            RoundedCornerShape(percent = 50)
                        )
                        .clickable(enabled = cameraControl != null) {
                            val next = !isFlashOn
                            isFlashOn = next
                            haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
                            runCatching { cameraControl?.enableTorch(next) }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("toggle_torch_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedIcon(
                        imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = if (isFlashOn) "Turn Flash Off" else "Turn Flash On",
                        tint = if (cameraControl != null) torchActiveColor else Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = if (isFlashOn) "Flash On" else "Flash",
                        color = if (cameraControl != null) torchActiveColor else Color.White.copy(alpha = 0.45f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .width(0.75.dp)
                        .height(22.dp)
                        .background(GlassRimWhite.copy(alpha = 0.22f))
                )

                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable(onClick = openGalleryPicker)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("scan_qr_gallery_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Scan from Gallery",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Gallery",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        } else {
            // Polished iOS 26 Permission Denied State (with working Gallery Scan fallback)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0C10))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(PermissionCardBg, RoundedCornerShape(26.dp))
                        .border(0.75.dp, GlassRimWhite.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(IosCameraBlue, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Text(
                        text = "Camera Access Needed",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Allow camera access to scan BaagBaan Boi receipt QR codes live, or pick a saved screenshot from your gallery.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFFB6C0CF),
                        textAlign = TextAlign.Center
                    )

                    AnimatedContent(
                        targetState = errorMessage,
                        label = "QrPermissionErrorPill"
                    ) { err ->
                        if (!err.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(ErrorPillBg.copy(alpha = 0.28f), RoundedCornerShape(percent = 50))
                                    .border(0.75.dp, ErrorPillBorder.copy(alpha = 0.5f), RoundedCornerShape(percent = 50))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("qr_error_pill"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorPillBorder,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = err,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(0.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            haptics.play(Haptic.Tap)
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IosCameraBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("allow_camera_button")
                    ) {
                        Text(
                            text = "Allow Camera",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = openGalleryPicker,
                        shape = RoundedCornerShape(percent = 50),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 0.75.dp,
                            color = GlassRimWhite.copy(alpha = 0.24f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.06f),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("scan_qr_gallery_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scan from Gallery",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Top Floating Liquid Glass Bar (Always visible across both Camera and Permission states)
        val topBarBackdrop = if (hasCameraPermission) qrCameraBackdrop else null
        val topBarHazeState = if (hasCameraPermission) qrHazeState else null
        val titlePillShape = RoundedCornerShape(percent = 50)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { dismissScannerGracefully() },
                modifier = Modifier.testTag("close_qr_scanner_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .qrGlassControl(
                            shape = CircleShape,
                            backdrop = topBarBackdrop,
                            hazeState = topBarHazeState
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .qrGlassControl(
                        shape = titlePillShape,
                        backdrop = topBarBackdrop,
                        hazeState = topBarHazeState
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Scan Booking QR",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Balanced right spacer matching IconButton 48.dp width
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}
