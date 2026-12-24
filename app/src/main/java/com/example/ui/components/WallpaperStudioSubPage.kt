package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetDivider
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.WallpaperScopePreferences
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appMediumShape
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Dedicated iOS 27 Wallpaper Studio sub-page under Appearance.
 * Contains:
 * - Master Wallpaper toggle
 * - Separate Light & Dark photo pickers + live blurred/dimmed preview
 * - Interactive pinch-zoom & pan Wallpaper Cropper dialog
 * - Wallpaper Blur & Dim optical glass sliders
 * - 16-page Wallpaper Per-Page Control toggles with Enable All / Disable All
 */
@Composable
fun WallpaperStudioSubPage(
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
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    val wallpaperEnabled = CustomBackgroundPreference.enabled
    val wallpaperBlurDp = CustomBackgroundPreference.blurDp
    val wallpaperDimAlpha = CustomBackgroundPreference.dimAlpha
    val hasLightBg = CustomBackgroundPreference.hasLight(context)
    val hasDarkBg = CustomBackgroundPreference.hasDark(context)
    val lightVersion = CustomBackgroundPreference.lightVersion
    val darkVersion = CustomBackgroundPreference.darkVersion

    var editingDarkTarget by remember { mutableStateOf(isDark) }
    var cropSourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cropTargetIsDark by remember { mutableStateOf(false) }

    val lightFile = remember(context) { CustomBackgroundPreference.lightFile(context) }
    val darkFile = remember(context) { CustomBackgroundPreference.darkFile(context) }

    var lightPreview by remember(lightFile.absolutePath, lightVersion, hasLightBg) {
        mutableStateOf<ImageBitmap?>(null)
    }
    var darkPreview by remember(darkFile.absolutePath, darkVersion, hasDarkBg) {
        mutableStateOf<ImageBitmap?>(null)
    }

    LaunchedEffect(lightFile.absolutePath, lightVersion, hasLightBg) {
        lightPreview = if (hasLightBg) {
            withContext(Dispatchers.IO) {
                decodeStudioWallpaperBitmap(lightFile.absolutePath, maxDim = 900)?.asImageBitmap()
            }
        } else null
    }
    LaunchedEffect(darkFile.absolutePath, darkVersion, hasDarkBg) {
        darkPreview = if (hasDarkBg) {
            withContext(Dispatchers.IO) {
                decodeStudioWallpaperBitmap(darkFile.absolutePath, maxDim = 900)?.asImageBitmap()
            }
        } else null
    }

    val openCropperForUri: (Uri, Boolean) -> Unit = { uri, targetDark ->
        coroutineScope.launch {
            val decoded = withContext(Dispatchers.IO) {
                decodeUriForCrop(context, uri, maxDim = 1800)
            }
            if (decoded != null) {
                cropTargetIsDark = targetDark
                cropSourceBitmap = decoded
            } else {
                Toast.makeText(
                    context,
                    "Couldn't load that photo. Please try another image.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val lightPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { openCropperForUri(it, false) }
    }

    val darkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { openCropperForUri(it, true) }
    }

    val activePreview = if (editingDarkTarget) darkPreview else lightPreview
    val activeHasBg = if (editingDarkTarget) hasDarkBg else hasLightBg

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val controlsBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val vendoredControlsBackdrop = remember(controlsBackdrop) { controlsBackdrop.asVendoredBackdrop() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("wallpaper_studio_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Strictly closed sibling background layer for optical Liquid Glass cards, toggles & sliders.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .layerBackdrop(controlsBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = currentAccentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APPEARANCE
                    )
                }
            }

            val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.APPEARANCE,
                LocalSettingsGlassBackdrop provides vendoredControlsBackdrop
            ) {
                DisablePlatformOverscroll {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.TopCenter)
                            .iosElasticOverscroll()
                            .verticalScroll(scrollState)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = rememberIosLargeTitleContentTopPadding(),
                                bottom = navBarBottom + 28.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IosLargeTitleBlock(
                            title = "Wallpaper",
                            subtitle = "Custom photos, crop, blur & per-page control",
                            isCollapsed = isLargeTitleCollapsed
                        )

                        // 1. Master Toggle & Preview Studio Card
                        SettingsInsetGroup(
                            title = "Wallpaper Studio",
                            isAmoled = isAmoled,
                            isDark = isDark
                        ) {
                            SettingsInsetRow(
                                icon = Icons.Default.Wallpaper,
                                tileColor = Color(0xFFAF52DE),
                                title = "Enable Custom Wallpaper",
                                subtitle = if (wallpaperEnabled) {
                                    "${WallpaperScopePreferences.enabledCount} / ${WallpaperScreen.entries.size} pages active"
                                } else {
                                    "Hidden across all screens"
                                },
                                trailingContent = {
                                    GlassRefractToggle(
                                        checked = wallpaperEnabled,
                                        onCheckedChange = {
                                            customHaptics.play(Haptic.Tick)
                                            CustomBackgroundPreference.setEnabled(context, it)
                                        },
                                        modifier = Modifier.testTag("custom_bg_enabled_switch"),
                                        description = "Enable Custom Wallpaper",
                                        activeColor = currentAccentColor,
                                        backdrop = controlsBackdrop
                                    )
                                },
                                onClick = {
                                    customHaptics.play(Haptic.Tick)
                                    CustomBackgroundPreference.setEnabled(context, !wallpaperEnabled)
                                }
                            )

                            SettingsInsetDivider()

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Light / Dark Target Selector
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .background(
                                            if (isAmoled) Color(0xFF1A1A1F)
                                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.55f else 0.72f)
                                        )
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(false to "Light Mode", true to "Dark / AMOLED").forEach { (isTargetDark, label) ->
                                        val selected = editingDarkTarget == isTargetDark
                                        val pillFg = if (selected) {
                                            if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White
                                        } else {
                                            secondaryTextColor
                                        }
                                        Surface(
                                            onClick = {
                                                customHaptics.play(Haptic.Tick)
                                                editingDarkTarget = isTargetDark
                                            },
                                            color = if (selected) currentAccentColor else Color.Transparent,
                                            shape = RoundedCornerShape(percent = 50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .height(38.dp)
                                                .testTag(if (isTargetDark) "wallpaper_target_dark" else "wallpaper_target_light")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isTargetDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                                    contentDescription = null,
                                                    tint = pillFg,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = label,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = pillFg,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                // Live Preview Frame
                                val previewFrameShape = appMediumShape()
                                val dashColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = if (isAmoled) 0.5f else 0.7f
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(176.dp)
                                        .clip(previewFrameShape)
                                        .background(
                                            if (isAmoled) Color(0xFF1A1A1F)
                                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.4f else 0.65f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (activePreview != null) {
                                        Image(
                                            bitmap = activePreview,
                                            contentDescription = "Active custom wallpaper preview",
                                            contentScale = ContentScale.Crop,
                                            alpha = if (wallpaperEnabled) 1f else 0.35f,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .then(
                                                    if (wallpaperEnabled && wallpaperBlurDp > 0.5f) {
                                                        Modifier.blur(
                                                            radius = wallpaperBlurDp.dp,
                                                            edgeTreatment = BlurredEdgeTreatment.Rectangle
                                                        )
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                        )
                                        if (wallpaperEnabled && wallpaperDimAlpha > 0.005f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = wallpaperDimAlpha))
                                            )
                                        }
                                    } else {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawRoundRect(
                                                color = dashColor,
                                                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                                style = Stroke(
                                                    width = 1.5.dp.toPx(),
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                                )
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Image,
                                                contentDescription = null,
                                                tint = secondaryTextColor.copy(alpha = 0.75f),
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Text(
                                                text = if (editingDarkTarget) "No Dark Mode wallpaper set" else "No Light Mode wallpaper set",
                                                fontSize = 12.5.sp,
                                                color = secondaryTextColor
                                            )
                                        }
                                    }

                                    Surface(
                                        color = if (activePreview != null) Color.Black.copy(alpha = 0.58f)
                                        else if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.06f),
                                        shape = RoundedCornerShape(percent = 50),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        val badgeLabel = when {
                                            activePreview == null -> "Default scene"
                                            !wallpaperEnabled -> "Hidden"
                                            else -> "${WallpaperScopePreferences.enabledCount} / ${WallpaperScreen.entries.size} pages"
                                        }
                                        Text(
                                            text = badgeLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (activePreview != null) Color.White else secondaryTextColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // Action Row: Choose Photo | Crop | Remove
                                val chooseTag = if (editingDarkTarget) "custom_bg_dark_choose" else "custom_bg_light_choose"
                                val removeTag = if (editingDarkTarget) "custom_bg_dark_remove" else "custom_bg_light_remove"
                                val btnOnColor = if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            val launcher = if (editingDarkTarget) darkPickerLauncher else lightPickerLauncher
                                            launcher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        color = currentAccentColor,
                                        shape = RoundedCornerShape(percent = 50),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .height(48.dp)
                                            .testTag(chooseTag)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PhotoLibrary,
                                                contentDescription = null,
                                                tint = btnOnColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Choose",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = btnOnColor,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            if (activeHasBg) {
                                                coroutineScope.launch {
                                                    val targetFile = if (editingDarkTarget) darkFile else lightFile
                                                    val decoded = withContext(Dispatchers.IO) {
                                                        decodeStudioWallpaperBitmap(targetFile.absolutePath, maxDim = 1800)
                                                    }
                                                    if (decoded != null) {
                                                        cropTargetIsDark = editingDarkTarget
                                                        cropSourceBitmap = decoded
                                                    }
                                                }
                                            }
                                        },
                                        enabled = activeHasBg,
                                        color = if (activeHasBg) {
                                            currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f)
                                        } else {
                                            if (isAmoled) Color(0xFF1A1A1F)
                                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("wallpaper_crop_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Crop,
                                                contentDescription = "Crop wallpaper",
                                                tint = if (activeHasBg) currentAccentColor else secondaryTextColor.copy(alpha = 0.45f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Crop",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (activeHasBg) currentAccentColor else secondaryTextColor.copy(alpha = 0.45f),
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    val errorColor = MaterialTheme.colorScheme.error
                                    Surface(
                                        onClick = {
                                            if (activeHasBg) {
                                                customHaptics.play(Haptic.Tick)
                                                if (editingDarkTarget) CustomBackgroundPreference.clearDark(context)
                                                else CustomBackgroundPreference.clearLight(context)
                                            }
                                        },
                                        enabled = activeHasBg,
                                        color = if (activeHasBg) {
                                            errorColor.copy(alpha = if (isDark) 0.18f else 0.1f)
                                        } else {
                                            if (isAmoled) Color(0xFF1A1A1F)
                                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        border = BorderStroke(
                                            width = 0.75.dp,
                                            color = if (activeHasBg) {
                                                errorColor.copy(alpha = if (isDark) 0.4f else 0.25f)
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag(removeTag)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Remove wallpaper",
                                                tint = if (activeHasBg) errorColor else secondaryTextColor.copy(alpha = 0.45f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Clear",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (activeHasBg) errorColor else secondaryTextColor.copy(alpha = 0.45f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsInsetDivider(startPadding = 16.dp)

                            // Blur Slider
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Wallpaper Blur",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = primaryTextColor
                                    )
                                    Text(
                                        text = "${wallpaperBlurDp.roundToInt()} dp",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = currentAccentColor
                                    )
                                }
                                GlassSlider(
                                    value = wallpaperBlurDp,
                                    onValueChange = { CustomBackgroundPreference.setBlurDp(context, it) },
                                    valueRange = 0f..24f,
                                    enabled = wallpaperEnabled,
                                    activeColor = currentAccentColor,
                                    backdrop = controlsBackdrop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wallpaper_blur_slider")
                                )
                            }

                            SettingsInsetDivider(startPadding = 16.dp)

                            // Dim Slider
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Wallpaper Dim",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = primaryTextColor
                                    )
                                    Text(
                                        text = "${(wallpaperDimAlpha * 100f).roundToInt()}%",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = currentAccentColor
                                    )
                                }
                                GlassSlider(
                                    value = wallpaperDimAlpha,
                                    onValueChange = { CustomBackgroundPreference.setDimAlpha(context, it) },
                                    valueRange = 0f..0.75f,
                                    enabled = wallpaperEnabled,
                                    activeColor = currentAccentColor,
                                    backdrop = controlsBackdrop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wallpaper_dim_slider")
                                )
                            }
                        }

                        // 2. Wallpaper Per-Page Control (all 16 screens)
                        val enabledPagesCount = WallpaperScopePreferences.enabledCount
                        val totalPagesCount = WallpaperScreen.entries.size
                        SettingsInsetGroup(
                            title = "Wallpaper Per-Page Control",
                            isAmoled = isAmoled,
                            isDark = isDark,
                            modifier = Modifier.testTag("wallpaper_per_page_group")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Show custom wallpaper on selected pages",
                                        fontSize = 13.sp,
                                        color = secondaryTextColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f),
                                        shape = RoundedCornerShape(percent = 50)
                                    ) {
                                        Text(
                                            text = "$enabledPagesCount / $totalPagesCount active",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = currentAccentColor,
                                            maxLines = 1,
                                            modifier = Modifier
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                                .testTag("wallpaper_active_count_badge")
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val enableBtnTextColor = if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White
                                    Surface(
                                        onClick = {
                                            customHaptics.play(Haptic.Tick)
                                            WallpaperScopePreferences.setAll(context, true)
                                        },
                                        color = if (enabledPagesCount == totalPagesCount) {
                                            currentAccentColor.copy(alpha = 0.20f)
                                        } else {
                                            currentAccentColor
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(40.dp)
                                            .testTag("wallpaper_enable_all_button")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Enable All",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (enabledPagesCount == totalPagesCount) currentAccentColor else enableBtnTextColor,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            customHaptics.play(Haptic.Tick)
                                            WallpaperScopePreferences.setAll(context, false)
                                        },
                                        color = if (enabledPagesCount == 0) {
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                        } else if (isAmoled) {
                                            Color(0xFF1F1F24)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                                        },
                                        shape = RoundedCornerShape(percent = 50),
                                        border = BorderStroke(
                                            width = 0.75.dp,
                                            color = if (enabledPagesCount == 0) {
                                                MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(40.dp)
                                            .testTag("wallpaper_disable_all_button")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Disable All",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (enabledPagesCount == 0) MaterialTheme.colorScheme.error else primaryTextColor,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            WallpaperScreen.entries.forEach { screen ->
                                SettingsInsetDivider(startPadding = 58.dp)
                                val isScreenEnabled = WallpaperScopePreferences.isEnabled(screen)
                                val (rowIcon, rowTint) = wallpaperScreenVisuals(screen)
                                SettingsInsetRow(
                                    title = screen.label,
                                    subtitle = screen.subtitle,
                                    icon = rowIcon,
                                    tileColor = rowTint,
                                    trailingContent = {
                                        GlassRefractToggle(
                                            checked = isScreenEnabled,
                                            onCheckedChange = { checked ->
                                                customHaptics.play(Haptic.Tick)
                                                WallpaperScopePreferences.setEnabled(context, screen, checked)
                                            },
                                            enabled = wallpaperEnabled,
                                            modifier = Modifier.testTag("wallpaper_scope_${screen.key}"),
                                            description = screen.label,
                                            activeColor = currentAccentColor,
                                            backdrop = controlsBackdrop
                                        )
                                    },
                                    onClick = {
                                        if (wallpaperEnabled) {
                                            customHaptics.play(Haptic.Tick)
                                            WallpaperScopePreferences.setEnabled(context, screen, !isScreenEnabled)
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
        IosCompactFloatingTopBar(
            title = "Wallpaper",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "wallpaper_studio_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    // Interactive Pinch-Zoom & Pan Wallpaper Cropper Dialog
    cropSourceBitmap?.let { src ->
        WallpaperCropperDialog(
            sourceBitmap = src,
            targetLabel = if (cropTargetIsDark) "Dark / AMOLED Wallpaper" else "Light Mode Wallpaper",
            accentColor = currentAccentColor,
            onDismiss = { cropSourceBitmap = null },
            onApplyCropped = { cropped ->
                coroutineScope.launch {
                    val saved = withContext(Dispatchers.IO) {
                        val ok = if (cropTargetIsDark) {
                            CustomBackgroundPreference.setDarkBitmap(context, cropped)
                        } else {
                            CustomBackgroundPreference.setLightBitmap(context, cropped)
                        }
                        if (cropped != src && !cropped.isRecycled) cropped.recycle()
                        ok
                    }
                    cropSourceBitmap = null
                    if (saved) {
                        CustomBackgroundPreference.setEnabled(context, true)
                        Toast.makeText(context, "Wallpaper saved", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Couldn't save wallpaper", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun WallpaperCropperDialog(
    sourceBitmap: Bitmap,
    targetLabel: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onApplyCropped: (Bitmap) -> Unit
) {
    val imageBitmap = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }
    var userScale by remember(sourceBitmap) { mutableFloatStateOf(1f) }
    var panOffset by remember(sourceBitmap) { mutableStateOf(Offset.Zero) }
    var isSaving by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (!isSaving) onDismiss() },
                        modifier = Modifier.testTag("wallpaper_crop_cancel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel crop",
                            tint = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Position & Crop",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = targetLabel,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(
                        onClick = {
                            userScale = 1f
                            panOffset = Offset.Zero
                        },
                        modifier = Modifier.testTag("wallpaper_crop_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset zoom and pan",
                            tint = Color.White
                        )
                    }
                }

                // Interactive crop frame (9:19.5 portrait frame)
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val cropRatio = 9f / 19.5f
                    Box(
                        modifier = Modifier
                            .aspectRatio(cropRatio, matchHeightConstraintsFirst = true)
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                            .background(Color(0xFF0A0A0C))
                            .pointerInput(sourceBitmap) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextScale = (userScale * zoom).coerceIn(1f, 4f)
                                    val maxPanX = size.width * (nextScale - 1f) * 0.6f
                                    val maxPanY = size.height * (nextScale - 1f) * 0.6f
                                    userScale = nextScale
                                    panOffset = Offset(
                                        x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                        y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                    )
                                }
                            }
                    ) {
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = "Wallpaper crop preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = userScale
                                    scaleY = userScale
                                    translationX = panOffset.x
                                    translationY = panOffset.y
                                }
                        )
                        // Subtle rule-of-thirds overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val gridColor = Color.White.copy(alpha = 0.22f)
                            drawLine(gridColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                            drawLine(gridColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                            drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                            drawLine(gridColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
                        }
                    }
                }

                Text(
                    text = "Pinch to zoom · Drag to reposition",
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val onAccent = if (accentColor.luminance() > 0.5f) Color.Black else Color.White
                Surface(
                    onClick = {
                        if (!isSaving) {
                            isSaving = true
                            val cropped = renderCroppedPortraitBitmap(
                                source = sourceBitmap,
                                scale = userScale,
                                normalizedPanX = (panOffset.x / 600f).coerceIn(-0.45f, 0.45f),
                                normalizedPanY = (panOffset.y / 1200f).coerceIn(-0.45f, 0.45f)
                            )
                            onApplyCropped(cropped)
                        }
                    },
                    color = accentColor,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 20.dp)
                        .height(52.dp)
                        .testTag("wallpaper_crop_apply_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = onAccent,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Use Wallpaper",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun renderCroppedPortraitBitmap(
    source: Bitmap,
    scale: Float,
    normalizedPanX: Float,
    normalizedPanY: Float
): Bitmap {
    return try {
        val targetAspect = 9f / 19.5f
        val srcW = source.width.toFloat()
        val srcH = source.height.toFloat()
        val baseCropW: Float
        val baseCropH: Float
        if (srcW / srcH > targetAspect) {
            baseCropH = srcH
            baseCropW = srcH * targetAspect
        } else {
            baseCropW = srcW
            baseCropH = srcW / targetAspect
        }
        val effectiveScale = scale.coerceIn(1f, 4f)
        val cropW = (baseCropW / effectiveScale).coerceIn(1f, srcW)
        val cropH = (baseCropH / effectiveScale).coerceIn(1f, srcH)
        val centerX = (srcW / 2f) - (normalizedPanX * srcW / effectiveScale)
        val centerY = (srcH / 2f) - (normalizedPanY * srcH / effectiveScale)
        val left = (centerX - cropW / 2f).coerceIn(0f, max(0f, srcW - cropW)).roundToInt()
        val top = (centerY - cropH / 2f).coerceIn(0f, max(0f, srcH - cropH)).roundToInt()
        val finalW = cropW.roundToInt().coerceIn(1, source.width - left)
        val finalH = cropH.roundToInt().coerceIn(1, source.height - top)
        val cropped = Bitmap.createBitmap(source, left, top, finalW, finalH)
        val maxOutHeight = 1920
        if (cropped.height > maxOutHeight) {
            val ratio = maxOutHeight.toFloat() / cropped.height.toFloat()
            val scaledW = (cropped.width * ratio).roundToInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(cropped, scaledW, maxOutHeight, true)
            if (scaled != cropped && !cropped.isRecycled) cropped.recycle()
            scaled
        } else {
            cropped
        }
    } catch (_: Exception) {
        source
    }
}

private fun decodeUriForCrop(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val resolver = context.applicationContext.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            var halfW = bounds.outWidth / 2
            var halfH = bounds.outHeight / 2
            while (halfW / sample >= maxDim && halfH / sample >= maxDim) sample *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply {
            inSampleSize = sample
        }) ?: return null
        val orientation = try {
            resolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val rotationDegrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated != decoded && !decoded.isRecycled) decoded.recycle()
            rotated
        } else {
            decoded
        }
    } catch (_: Exception) {
        null
    }
}

private fun wallpaperScreenVisuals(screen: WallpaperScreen): Pair<ImageVector, Color> = when (screen) {
    WallpaperScreen.RECORDS -> Icons.Default.ReceiptLong to Color(0xFF0A84FF)
    WallpaperScreen.NEW_ENTRY -> Icons.Default.EditNote to Color(0xFF30D158)
    WallpaperScreen.VIEW_DETAILS -> Icons.Default.Description to Color(0xFF5E5CE6)
    WallpaperScreen.DASHBOARD -> Icons.Default.Dashboard to Color(0xFFFF9F0A)
    WallpaperScreen.PAYFLOW -> Icons.Default.AccountBalanceWallet to Color(0xFF00C7BE)
    WallpaperScreen.CONTACTS -> Icons.Default.Contacts to Color(0xFF32ADE6)
    WallpaperScreen.ATTENDANCE -> Icons.Default.EventAvailable to Color(0xFFBF5AF2)
    WallpaperScreen.INVENTORY -> Icons.Default.Inventory2 to Color(0xFFFF6482)
    WallpaperScreen.REMINDERS -> Icons.Default.NotificationsActive to Color(0xFFFF9500)
    WallpaperScreen.GLOBAL_SEARCH -> Icons.Default.Search to Color(0xFF64D2FF)
    WallpaperScreen.NOTIFICATIONS -> Icons.Default.NotificationsActive to Color(0xFFFF453A)
    WallpaperScreen.SETTINGS -> Icons.Default.Settings to Color(0xFF8E8E93)
    WallpaperScreen.APPEARANCE -> Icons.Default.Palette to Color(0xFFAF52DE)
    WallpaperScreen.BUSINESS_AND_TEMPLATES -> Icons.Default.Business to Color(0xFF34C759)
    WallpaperScreen.BACKUP_AND_RECYCLE_BIN -> Icons.Default.Backup to Color(0xFF5856D6)
    WallpaperScreen.APP_LOCK_AND_LOGIN -> Icons.Default.Lock to Color(0xFFFF3B30)
}

private fun decodeStudioWallpaperBitmap(path: String, maxDim: Int): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            var halfW = bounds.outWidth / 2
            var halfH = bounds.outHeight / 2
            while (halfW / sample >= maxDim && halfH / sample >= maxDim) {
                sample *= 2
            }
        }
        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    } catch (_: Exception) {
        null
    }
}
