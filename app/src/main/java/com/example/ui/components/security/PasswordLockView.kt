package com.example.ui.components.security

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.backdrop.backdrops.LayerBackdrop

private val PasswordErrorRed = Color(0xFFFF453A)

@Composable
fun PasswordLockView(
    password: String,
    onPasswordChange: (String) -> Unit,
    onUnlock: () -> Unit,
    errorMessage: String? = null,
    backdrop: LayerBackdrop? = null,
    modifier: Modifier = Modifier
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val primaryText = if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val wellBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color.White
    val baseBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f)

    val isError = !errorMessage.isNullOrBlank()
    val ringColor by animateColorAsState(
        targetValue = when {
            isError -> PasswordErrorRed
            isFocused -> accentColor
            else -> baseBorder
        },
        animationSpec = tween(180),
        label = "PasswordRingColor"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    0f at 0
                    -14f at 50
                    14f at 110
                    -10f at 180
                    10f at 240
                    -5f at 300
                    0f at 360
                }
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(0.9f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Recessed frosted Liquid Glass password input with animated glowing focus ring
        val fieldShape = RoundedCornerShape(16.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .graphicsLayer { translationX = shakeOffset.value.dp.toPx() }
                .appLockGlassSurface(
                    shape = fieldShape,
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    fallbackBg = wellBg,
                    fallbackBorder = baseBorder,
                    accentBorder = if (isFocused || isError) ringColor else null
                )
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemedIcon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = if (isError) PasswordErrorRed else accentColor,
                modifier = Modifier.size(20.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (password.isEmpty()) {
                    Text(
                        text = "Enter password",
                        fontSize = 15.sp,
                        color = secondaryText
                    )
                }
                BasicTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 15.sp, color = primaryText),
                    cursorBrush = SolidColor(accentColor),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (password.isNotBlank()) onUnlock()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("password_input_field")
                )
            }
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                ThemedIcon(
                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = secondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val unlockEnabled = password.isNotBlank()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .appLockGlassSurface(
                    shape = CircleShape,
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    fallbackBg = if (unlockEnabled) accentColor else accentColor.copy(alpha = 0.35f),
                    fallbackBorder = Color.White.copy(alpha = if (unlockEnabled) 0.28f else 0.12f),
                    accentBorder = if (unlockEnabled) accentColor.copy(alpha = 0.65f) else null
                )
                .background(
                    if (unlockEnabled) accentColor.copy(alpha = 0.78f) else accentColor.copy(alpha = 0.26f),
                    CircleShape
                )
                .testTag("password_unlock_button")
        ) {
            Button(
                onClick = onUnlock,
                enabled = unlockEnabled,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = Color.White.copy(alpha = 0.65f)
                )
            ) {
                Text(
                    text = "Unlock",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
