package com.example.ui.animation

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * No-op compatibility modifier kept for existing call sites so colored radial
 * tap ripples are disabled app-wide in favor of [com.example.ui.components.ScalePressIndication].
 */
@Composable
fun Modifier.waterDropRipple(
    color: Color = Color.Unspecified,
    shape: Shape = RoundedCornerShape(20.dp)
): Modifier = this
