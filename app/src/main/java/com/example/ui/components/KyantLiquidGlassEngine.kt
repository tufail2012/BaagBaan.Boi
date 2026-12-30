package com.example.ui.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassConfig

/**
 * Primary Liquid Glass modifier routing between the auto-calibrated
 * [opticalFoldLiquidGlass] engine and the classic [higLiquidGlass] engine
 * over the shared non-cyclic `drawBackdrop` capture pipeline.
 */
@Composable
fun Modifier.kyant0LiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    isSheet: Boolean = false
): Modifier = if (config.opticalFoldEngineEnabled) {
    this.opticalFoldLiquidGlass(
        shape = shape,
        backdrop = backdrop,
        config = config,
        isMenu = isMenu,
        area = area,
        isSheet = isSheet
    )
} else {
    this.higLiquidGlass(
        shape = shape,
        backdrop = backdrop,
        config = config,
        isMenu = isMenu,
        area = area,
        isSheet = isSheet
    )
}
