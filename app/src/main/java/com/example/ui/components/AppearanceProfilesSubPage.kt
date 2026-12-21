package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppThemeMode
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppFontFamilyOption
import com.example.ui.theme.AppearanceProfileId
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.CornerRoundnessPreset
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalAppCardCornerDp
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.MotionStyle
import com.example.ui.theme.AppLook
import com.example.ui.theme.LookColors
import com.example.ui.theme.SavedCustomAppearanceProfile
import com.example.ui.theme.ThemePresets
import com.example.ui.theme.appCardShape
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

private data class ProfileCardSpec(
    val id: AppearanceProfileId,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val previewBg: Color,
    val previewCard: Color,
    val previewAccent: Color,
    val chips: List<String>
)

/**
 * Dedicated 1-Tap Appearance Profiles Studio sub-page matching ColorPalettesSubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - 3 curated full-look presets (Morning Dew, Field Sunlight, Night Studio)
 * - 1 user-saved slot (My Custom Look) with "Save Current Look" action
 */
@Composable
fun AppearanceProfilesSubPage(
    themeMode: AppThemeMode,
    pureBlackEnabled: Boolean,
    selectedPaletteId: String?,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetPureBlackEnabled: (Boolean) -> Unit,
    onSelectPaletteId: (String?) -> Unit,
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

    val activeProfileId = DisplayPreferences.activeAppearanceProfileId
    val activeLookId = DisplayPreferences.activeLookId
    val hasSavedCustom = DisplayPreferences.hasSavedCustomProfile
    val savedCustom = DisplayPreferences.savedCustomProfile
    var pendingLookApply by remember { mutableStateOf<Pair<AppLook, AppThemeMode>?>(null) }

    val presetCards = remember {
        listOf(
            ProfileCardSpec(
                id = AppearanceProfileId.MORNING_DEW,
                title = "Morning Dew",
                subtitle = "Soft daylight · Material 3 Soft Blur · Calm glide",
                icon = Icons.Default.LightMode,
                iconTint = Color(0xFF34A853),
                previewBg = Color(0xFFF3F6F4),
                previewCard = Color(0xFFFFFFFF),
                previewAccent = Color(0xFF2E7D32),
                chips = listOf("Light", "Soft Blur", "Soft 20dp", "Crisp", "Gentle 1.0x")
            ),
            ProfileCardSpec(
                id = AppearanceProfileId.FIELD_SUNLIGHT,
                title = "Field Sunlight",
                subtitle = "Outdoor high contrast · Pure Flat · Snappy speed",
                icon = Icons.Default.WbSunny,
                iconTint = Color(0xFFF59E0B),
                previewBg = Color(0xFFFFFFFF),
                previewCard = Color(0xFFF1F5F9),
                previewAccent = Color(0xFFD97706),
                chips = listOf("Light", "Pure Flat", "Crisp 12dp", "Max 105%", "Snappy 1.25x")
            ),
            ProfileCardSpec(
                id = AppearanceProfileId.NIGHT_STUDIO,
                title = "Night Studio",
                subtitle = "Pure black AMOLED · Liquid Glass · Expressive feel",
                icon = Icons.Default.DarkMode,
                iconTint = Color(0xFF60A5FA),
                previewBg = Color(0xFF000000),
                previewCard = Color(0xFF141418),
                previewAccent = Color(0xFF38BDF8),
                chips = listOf("AMOLED", "Liquid Glass", "Expressive 28dp", "Normal", "Expressive 1.0x")
            )
        )
    }

    fun applyProfile(id: AppearanceProfileId) {
        customHaptics.play(Haptic.Select)
        when (id) {
            AppearanceProfileId.MORNING_DEW -> {
                onSelectThemeMode(AppThemeMode.LIGHT)
                onSetPureBlackEnabled(false)
                MaterialLookPreference.setEnabled(context, true)
                LiquidGlassPreference.setEnabled(context, false)
                DisplayPreferences.setCornerRoundnessPreset(context, CornerRoundnessPreset.SOFT)
                DisplayPreferences.setFontVisibilityLevel(context, FontVisibilityLevel.CRISP)
                DisplayPreferences.setFontScaleMultiplier(context, 1.0f)
                DisplayPreferences.resetCustomTextColor(context)
                DisplayPreferences.setMotionStyle(context, MotionStyle.GENTLE)
                DisplayPreferences.setAnimationSpeed(context, 1.0f)
                DisplayPreferences.setAnimationsEnabled(context, true)
                DisplayPreferences.setActiveLookId(context, null)
                DisplayPreferences.setActiveAppearanceProfileId(context, id.id)
                Toast.makeText(context, "Applied Morning Dew profile", Toast.LENGTH_SHORT).show()
            }
            AppearanceProfileId.FIELD_SUNLIGHT -> {
                onSelectThemeMode(AppThemeMode.LIGHT)
                onSetPureBlackEnabled(false)
                MaterialLookPreference.setEnabled(context, false)
                LiquidGlassPreference.setEnabled(context, false)
                DisplayPreferences.setCornerRoundnessPreset(context, CornerRoundnessPreset.CRISP)
                DisplayPreferences.setFontVisibilityLevel(context, FontVisibilityLevel.HIGH_CONTRAST)
                DisplayPreferences.setFontScaleMultiplier(context, 1.05f)
                DisplayPreferences.resetCustomTextColor(context)
                DisplayPreferences.setMotionStyle(context, MotionStyle.SNAPPY)
                DisplayPreferences.setAnimationSpeed(context, 1.25f)
                DisplayPreferences.setAnimationsEnabled(context, true)
                DisplayPreferences.setActiveLookId(context, null)
                DisplayPreferences.setActiveAppearanceProfileId(context, id.id)
                Toast.makeText(context, "Applied Field Sunlight profile", Toast.LENGTH_SHORT).show()
            }
            AppearanceProfileId.NIGHT_STUDIO -> {
                onSelectThemeMode(AppThemeMode.DARK)
                onSetPureBlackEnabled(true)
                MaterialLookPreference.setEnabled(context, false)
                LiquidGlassPreference.setEnabled(context, true)
                DisplayPreferences.setCornerRoundnessPreset(context, CornerRoundnessPreset.EXPRESSIVE)
                DisplayPreferences.setFontVisibilityLevel(context, FontVisibilityLevel.NORMAL)
                DisplayPreferences.setFontScaleMultiplier(context, 1.0f)
                DisplayPreferences.resetCustomTextColor(context)
                DisplayPreferences.setMotionStyle(context, MotionStyle.EXPRESSIVE)
                DisplayPreferences.setAnimationSpeed(context, 1.0f)
                DisplayPreferences.setAnimationsEnabled(context, true)
                DisplayPreferences.setActiveLookId(context, null)
                DisplayPreferences.setActiveAppearanceProfileId(context, id.id)
                Toast.makeText(context, "Applied Night Studio profile", Toast.LENGTH_SHORT).show()
            }
            AppearanceProfileId.CUSTOM -> {
                val p = DisplayPreferences.savedCustomProfile ?: return
                val mode = AppThemeMode.entries.firstOrNull { it.name == p.themeModeName } ?: AppThemeMode.SYSTEM
                onSelectThemeMode(mode)
                onSetPureBlackEnabled(p.pureBlackEnabled)
                MaterialLookPreference.setEnabled(context, p.materialLookEnabled)
                LiquidGlassPreference.setEnabled(context, p.liquidGlassEnabled)
                onSelectPaletteId(p.selectedPaletteId)
                DisplayPreferences.setFontFamily(context, AppFontFamilyOption.fromId(p.fontFamilyId))
                DisplayPreferences.setFontScaleMultiplier(context, p.fontScale)
                DisplayPreferences.setFontVisibilityLevel(context, FontVisibilityLevel.fromId(p.fontVisibilityId))
                DisplayPreferences.setCustomTextColor(context, p.customTextColorArgb)
                DisplayPreferences.setCornerRoundnessPreset(context, CornerRoundnessPreset.fromId(p.cornerPresetId))
                DisplayPreferences.setCustomCornerDp(context, p.customCornerDp)
                DisplayPreferences.setStandardMaterialShapes(context, p.standardMaterialShapes)
                DisplayPreferences.setMotionStyle(context, MotionStyle.fromId(p.motionStyleId))
                DisplayPreferences.setAnimationSpeed(context, p.animationSpeed)
                DisplayPreferences.setAnimationsEnabled(context, p.animationsEnabled)
                DisplayPreferences.setActiveLookId(context, null)
                DisplayPreferences.setActiveAppearanceProfileId(context, id.id)
                Toast.makeText(context, "Restored My Custom Look", Toast.LENGTH_SHORT).show()
            }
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
            .testTag("appearance_profiles_subpage")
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "INSTANT FULL-LOOK PRESETS",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = secondaryTextColor,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                // 3 Curated 1-Tap Profiles
                presetCards.forEach { spec ->
                    val isSelected = activeProfileId == spec.id.id
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) currentAccentColor.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f),
                        animationSpec = tween(200),
                        label = "ProfileCardBorder_${spec.id.id}"
                    )

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = cardFill,
                        border = BorderStroke(if (isSelected) 1.5.dp else 0.75.dp, borderColor),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { applyProfile(spec.id) }
                            .testTag("appearance_profile_card_${spec.id.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Mini visual theme preview swatch
                                Box(
                                    modifier = Modifier
                                        .size(width = 58.dp, height = 46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(spec.previewBg)
                                        .border(
                                            0.75.dp,
                                            Color.Gray.copy(alpha = 0.25f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(16.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(spec.previewCard)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(width = 22.dp, height = 10.dp)
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(spec.previewAccent)
                                    )
                                    Icon(
                                        imageVector = spec.icon,
                                        contentDescription = null,
                                        tint = spec.iconTint,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .size(13.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = spec.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = spec.subtitle,
                                        fontSize = 12.sp,
                                        color = secondaryTextColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(currentAccentColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Active profile",
                                            tint = if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                spec.chips.take(4).forEach { chipLabel ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(
                                                if (isDark || isAmoled) Color.White.copy(alpha = 0.08f)
                                                else Color(0xFFF3F4F6)
                                            )
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = chipLabel,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = secondaryTextColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 6 Full-Style Looks (each with paired Light and Dark colour sets)
                ThemePresets.all.forEach { look ->
                    AppLookCard(
                        look = look,
                        isActive = activeLookId == look.id,
                        cardFill = cardFill,
                        activeAccentColor = currentAccentColor,
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onSelectMode = { chosenLook, chosenMode ->
                            customHaptics.play(Haptic.Select)
                            pendingLookApply = chosenLook to chosenMode
                        }
                    )
                }

                // 4. User-Saved Slot — My Custom Look
                val isCustomActive = activeProfileId == AppearanceProfileId.CUSTOM.id
                val customBorderColor by animateColorAsState(
                    targetValue = if (isCustomActive) currentAccentColor.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f),
                    animationSpec = tween(200),
                    label = "ProfileCardBorder_custom"
                )
                val onAccent = if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardFill,
                    border = BorderStroke(if (isCustomActive) 1.5.dp else 0.75.dp, customBorderColor),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = hasSavedCustom) { applyProfile(AppearanceProfileId.CUSTOM) }
                        .testTag("appearance_profile_card_custom")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.09f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = currentAccentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "My Custom Look",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryTextColor
                                    )
                                    Text(
                                        text = if (hasSavedCustom && savedCustom != null) {
                                            val styleSummary = when {
                                                savedCustom.liquidGlassEnabled -> "Liquid Glass"
                                                savedCustom.materialLookEnabled -> "Material 3"
                                                else -> "Pure Flat"
                                            }
                                            "Saved · ${savedCustom.themeModeName.lowercase().replaceFirstChar { it.uppercase() }} · $styleSummary"
                                        } else {
                                            "Snapshot your current setup & restore in 1 tap"
                                        },
                                        fontSize = 12.sp,
                                        color = secondaryTextColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (isCustomActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(currentAccentColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Active profile",
                                            tint = onAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        customHaptics.play(Haptic.Select)
                                        val snapshot = SavedCustomAppearanceProfile(
                                            themeModeName = themeMode.name,
                                            pureBlackEnabled = pureBlackEnabled,
                                            materialLookEnabled = MaterialLookPreference.enabled,
                                            liquidGlassEnabled = LiquidGlassPreference.enabled,
                                            selectedPaletteId = selectedPaletteId,
                                            fontFamilyId = DisplayPreferences.selectedFontFamily.id,
                                            fontScale = DisplayPreferences.fontScaleMultiplier,
                                            fontVisibilityId = DisplayPreferences.fontVisibilityLevel.id,
                                            customTextColorArgb = DisplayPreferences.customTextColorArgb,
                                            cornerPresetId = DisplayPreferences.cornerRoundnessPreset.id,
                                            customCornerDp = DisplayPreferences.customCornerDp,
                                            standardMaterialShapes = DisplayPreferences.standardMaterialShapes,
                                            motionStyleId = DisplayPreferences.motionStyle.id,
                                            animationSpeed = DisplayPreferences.animationSpeed,
                                            animationsEnabled = DisplayPreferences.animationsEnabled
                                        )
                                        DisplayPreferences.saveCustomAppearanceProfile(context, snapshot)
                                        Toast.makeText(context, "Saved current look to My Custom Look", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(percent = 50),
                                    color = currentAccentColor,
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("save_current_look_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkAdd,
                                            contentDescription = null,
                                            tint = onAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Save Current Look",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = onAccent
                                        )
                                    }
                                }

                                if (hasSavedCustom) {
                                    Surface(
                                        onClick = { applyProfile(AppearanceProfileId.CUSTOM) },
                                        shape = RoundedCornerShape(percent = 50),
                                        color = currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f),
                                        modifier = Modifier
                                            .height(40.dp)
                                            .testTag("apply_saved_custom_look_button")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = "Apply",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = currentAccentColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        TopHeaderScrollScrim(
            isScrolling = scrollState.value > 0,
            scrollOffset = scrollState.value.toFloat(),
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header ("Appearance Profiles")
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
                    modifier = Modifier.testTag("profiles_back_button")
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
                        .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Style,
                        contentDescription = null,
                        tint = currentAccentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 14.dp)
                ) {
                    Text(
                        text = "Appearance Profiles",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "1-tap full-look studio presets",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    val lookApplyRequest = pendingLookApply
    if (lookApplyRequest != null) {
        val (lookToApply, modeToApply) = lookApplyRequest
        val modeLabel = if (modeToApply == AppThemeMode.DARK) "Dark" else "Light"
        MorphAlertDialog(
            onDismissRequest = { pendingLookApply = null },
            title = {
                Text(text = "Apply ${lookToApply.name}?")
            },
            text = {
                Text(text = "Apply ${lookToApply.name} in $modeLabel? Your current look will be replaced.")
            },
            dismissButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = { requestClose { pendingLookApply = null } },
                    modifier = Modifier.testTag("theme_look_cancel_button")
                ) {
                    Text(text = "Cancel")
                }
            },
            confirmButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = {
                        requestClose {
                            ThemePresets.applyLook(
                                context = context,
                                look = lookToApply,
                                mode = modeToApply,
                                onSelectThemeMode = onSelectThemeMode,
                                onSetPureBlackEnabled = onSetPureBlackEnabled,
                                onSelectPaletteId = onSelectPaletteId
                            )
                            pendingLookApply = null
                            Toast.makeText(
                                context,
                                "Applied ${lookToApply.name} ($modeLabel)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.testTag("theme_look_apply_button")
                ) {
                    Text(text = "Apply")
                }
            }
        )
    }
}

@Composable
private fun AppLookCard(
    look: AppLook,
    isActive: Boolean,
    cardFill: Color,
    activeAccentColor: Color,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelectMode: (AppLook, AppThemeMode) -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActive) activeAccentColor.copy(alpha = 0.85f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f),
        animationSpec = tween(200),
        label = "AppLookBorder_${look.id}"
    )

    Surface(
        shape = appCardShape(),
        color = cardFill,
        border = BorderStroke(if (isActive) 1.5.dp else 0.75.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_look_card_${look.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = look.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = look.description,
                        fontSize = 12.sp,
                        color = secondaryTextColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(activeAccentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f))
                            .border(
                                width = 0.75.dp,
                                color = activeAccentColor.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                            .testTag("theme_look_active_badge_${look.id}")
                    ) {
                        Text(
                            text = "Active",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = activeAccentColor,
                            maxLines = 1
                        )
                    }
                }
            }

            // Two-panel side-by-side preview (Light set & Dark set)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LookPreviewPanel(
                    label = "Light",
                    look = look,
                    colors = look.light,
                    modifier = Modifier.weight(1f)
                )
                LookPreviewPanel(
                    label = "Dark",
                    look = look,
                    colors = look.dark,
                    modifier = Modifier.weight(1f)
                )
            }

            // Mode action buttons (Light / Dark)
            val buttonBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color(0xFFF3F4F6)
            val buttonBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.45f else 0.35f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { onSelectMode(look, AppThemeMode.LIGHT) },
                    shape = RoundedCornerShape(percent = 50),
                    color = buttonBg,
                    border = BorderStroke(0.75.dp, buttonBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("theme_look_light_button_${look.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LightMode,
                            contentDescription = null,
                            tint = primaryTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Light",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = { onSelectMode(look, AppThemeMode.DARK) },
                    shape = RoundedCornerShape(percent = 50),
                    color = buttonBg,
                    border = BorderStroke(0.75.dp, buttonBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("theme_look_dark_button_${look.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = primaryTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Dark",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LookPreviewPanel(
    label: String,
    look: AppLook,
    colors: LookColors,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(colors.backgroundArgb)
    val surfaceColor = Color(colors.surfaceArgb)
    val accentColor = Color(colors.accentArgb)
    val onSurfaceColor = Color(colors.onSurfaceArgb)
    val secondaryColor = Color(colors.secondaryTextArgb)
    val outlineColor = Color(colors.outlineArgb)
    val panelShape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .clip(panelShape)
            .background(bgColor, panelShape)
            .border(0.75.dp, outlineColor, panelShape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CompositionLocalProvider(
            LocalAppCardCornerDp provides look.cornerPreset.cardDp.dp
        ) {
            val sampleShape = RoundedCornerShape((look.cornerPreset.cardDp * 0.55f).coerceIn(6f, 14f).dp)
            val sampleShadow = when (look.cardShadowLevel) {
                CardShadowLevel.FLAT -> 0.dp
                CardShadowLevel.SOFT -> 2.dp
                CardShadowLevel.STRONG -> 4.dp
            }
            val sampleBorder = if (look.cardBorderEnabled) {
                BorderStroke(0.75.dp, outlineColor)
            } else {
                null
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = sampleShadow,
                        shape = sampleShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.16f),
                        spotColor = Color.Black.copy(alpha = 0.20f)
                    )
                    .clip(sampleShape)
                    .background(surfaceColor, sampleShape)
                    .then(
                        if (sampleBorder != null) Modifier.border(sampleBorder, sampleShape)
                        else Modifier
                    )
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor, CircleShape)
                )
                Text(
                    text = look.name,
                    fontFamily = look.fontFamily.toFontFamily(),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurfaceColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = secondaryColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}
