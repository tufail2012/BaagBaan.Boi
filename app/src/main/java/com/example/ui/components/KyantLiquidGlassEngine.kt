package com.example.ui.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassConfig

/**
 * Primary Liquid Glass modifier delegating unconditionally to the 7-tap spectral
 * [higLiquidGlass] engine over the shared non-cyclic `drawBackdrop` capture pipeline.
 */
@Composable
fun Modifier.kyant0LiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    isSheet: Boolean = false
): Modifier = this.higLiquidGlass(
    shape = shape,
    backdrop = backdrop,
    config = config,
    isMenu = isMenu,
    area = area,
    isSheet = isSheet
)
