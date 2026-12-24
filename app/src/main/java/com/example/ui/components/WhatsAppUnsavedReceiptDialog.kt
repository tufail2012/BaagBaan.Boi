package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.security.appLockGlassSurface
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

private val UnsavedWaEmerald = Color(0xFF25D366)
private val UnsavedWaEmeraldDeep = Color(0xFF16A34A)
private val UnsavedWaBlue = Color(0xFF0A84FF)

/**
 * Clean 3-mode (Liquid Glass / Material 3 Soft Blur / Pure Flat + Light/Dark/AMOLED)
 * dialog shown when sending a Digital Receipt on WhatsApp to a phone number that is
 * not saved in the user's phone Contacts (or when READ_CONTACTS is not granted).
 *
 * Uses a strictly closed in-dialog background-only sibling [layerBackdrop] so there is
 * zero cross-window sampling and zero cyclic RenderNode risk.
 */
@Composable
fun WhatsAppUnsavedReceiptDialog(
    farmerName: String,
    phoneNumber: String,
    isPdf: Boolean = false,
    onOpenChatPasteReceipt: () -> Unit,
    onTryDirectSend: () -> Unit,
    onSaveContactFirst: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val haptics = rememberHaptics()

    val dialogShape = RoundedCornerShape(28.dp)
    val baseBg = when {
        isAmoled -> Color(0xFF09090B)
        isDark -> Color(0xFF141821)
        else -> Color(0xFFF6F8FB)
    }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(baseBg) {
        {
            drawRect(baseBg)
            drawContent()
        }
    }
    val dialogBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    val titleColor = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    val bodyColor = if (isDark || isAmoled) Color(0xFFD1D5DB) else Color(0xFF475569)
    val displayFarmer = farmerName.ifBlank { "the farmer" }
    val displayPhone = phoneNumber.ifBlank { "No phone" }
    val kindLabel = if (isPdf) "PDF" else "image"

    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(dialogShape)
                    .testTag("whatsapp_unsaved_receipt_dialog")
            ) {
                // Closed background-only sibling layer inside the dialog window (zero cycles).
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .layerBackdrop(dialogBackdrop)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        UnsavedWaEmerald.copy(alpha = if (isDark || isAmoled) 0.16f else 0.11f),
                                        baseBg,
                                        UnsavedWaBlue.copy(alpha = if (isDark || isAmoled) 0.10f else 0.06f)
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .appLockGlassSurface(
                            shape = dialogShape,
                            backdrop = dialogBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            area = LiquidGlassArea.MENUS_AND_DIALOGS,
                            fallbackBg = if (isAmoled) Color(0xFF101014) else if (isDark) Color(0xFF1C212D) else Color.White,
                            fallbackBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                            isMenu = true
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .appLockGlassSurface(
                                    shape = CircleShape,
                                    backdrop = dialogBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    area = LiquidGlassArea.MENUS_AND_DIALOGS,
                                    fallbackBg = UnsavedWaEmerald.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f),
                                    accentBorder = UnsavedWaEmerald.copy(alpha = 0.55f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = null,
                                tint = UnsavedWaEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Send Receipt on WhatsApp",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$displayFarmer · $displayPhone",
                                style = MaterialTheme.typography.bodySmall,
                                color = UnsavedWaEmeraldDeep,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("unsaved_wa_close_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = bodyColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "WhatsApp requires saved contacts for direct $kindLabel attach. Choose how to send to $displayFarmer ($displayPhone):",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = bodyColor
                    )

                    // Recommended primary pill button
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Button(
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                onOpenChatPasteReceipt()
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UnsavedWaEmerald,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("unsaved_wa_open_chat_paste_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPasteGo,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(
                                horizontalAlignment = Alignment.Start,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isPdf) "Open Chat + Attach PDF (No Save Needed)" else "Open Chat + Paste Receipt (No Save Needed)",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPdf) "Recommended · Saves PDF to Downloads & opens chat" else "Recommended · Copies & saves to Gallery, opens chat",
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Secondary: Try direct send (works if WhatsApp chat is already cached)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .appLockGlassSurface(
                                    shape = RoundedCornerShape(16.dp),
                                    backdrop = dialogBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    area = LiquidGlassArea.MENUS_AND_DIALOGS,
                                    fallbackBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.045f),
                                    fallbackBorder = UnsavedWaEmerald.copy(alpha = if (isDark || isAmoled) 0.35f else 0.40f)
                                )
                                .clickable {
                                    haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                    onTryDirectSend()
                                }
                                .testTag("unsaved_wa_direct_send_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Send,
                                    contentDescription = null,
                                    tint = if (isDark || isAmoled) UnsavedWaEmerald else UnsavedWaEmeraldDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Try Direct WhatsApp Send",
                                    color = titleColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Tertiary: Save Contact First
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .appLockGlassSurface(
                                    shape = RoundedCornerShape(16.dp),
                                    backdrop = dialogBackdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    area = LiquidGlassArea.MENUS_AND_DIALOGS,
                                    fallbackBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.03f),
                                    fallbackBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.09f)
                                )
                                .clickable {
                                    haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                    onSaveContactFirst()
                                }
                                .testTag("unsaved_wa_save_contact_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonAddAlt1,
                                    contentDescription = null,
                                    tint = UnsavedWaBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Save Contact First",
                                    color = titleColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("unsaved_wa_cancel_button")
                        ) {
                            Text(
                                text = "Cancel",
                                color = bodyColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
