package com.example.ui.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.example.ui.theme.DisplayPreferences

/**
 * Direction-aware Rolling Digit Odometer counter for hero KPI and financial totals.
 *
 * Uses tabular numerals (`tnum`) so digit widths never shift horizontally while rolling,
 * animates only digit characters ('0'..'9') up or down based on whether [numericValue]
 * increased or decreased, and falls back to a static [Text] when reduced motion is active.
 */
@Composable
fun RollingOdometerText(
    text: String,
    numericValue: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    maxLines: Int = 1
) {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }

    val effectiveStyle = style.copy(
        fontFeatureSettings = "tnum",
        fontSize = if (fontSize != TextUnit.Unspecified) fontSize else style.fontSize,
        fontWeight = fontWeight ?: style.fontWeight
    )

    if (reduceMotion) {
        Text(
            text = text,
            modifier = modifier,
            style = effectiveStyle,
            color = color,
            maxLines = maxLines,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        return
    }

    val previousValueRef = remember { mutableDoubleStateOf(numericValue) }
    val rollDirection = if (numericValue >= previousValueRef.doubleValue) 1 else -1
    SideEffect {
        previousValueRef.doubleValue = numericValue
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val len = text.length
        for (i in 0 until len) {
            val ch = text[i]
            // Anchor digit slots from the right so ones/tens/hundreds stay aligned as totals grow.
            val slotKey = len - 1 - i
            key(slotKey) {
                if (ch in '0'..'9') {
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            (
                                slideInVertically(
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                                ) { h -> h * rollDirection } +
                                    fadeIn(animationSpec = tween(durationMillis = 180))
                                ) togetherWith (
                                slideOutVertically(
                                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 420f)
                                ) { h -> -h * rollDirection } +
                                    fadeOut(animationSpec = tween(durationMillis = 150))
                                ) using SizeTransform(clip = true)
                        },
                        label = "odometer_digit_$slotKey"
                    ) { digit ->
                        Text(
                            text = digit.toString(),
                            style = effectiveStyle,
                            color = color,
                            maxLines = maxLines,
                            softWrap = false
                        )
                    }
                } else {
                    Text(
                        text = ch.toString(),
                        style = effectiveStyle,
                        color = color,
                        maxLines = maxLines,
                        softWrap = false
                    )
                }
            }
        }
    }
}
