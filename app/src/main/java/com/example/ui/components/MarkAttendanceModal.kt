package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.UserAttendance
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MarkAttendanceModal(
    onDismiss: () -> Unit,
    onSave: (UserAttendance) -> Unit,
    isSaving: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val currentDateStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    var workerName by remember { mutableStateOf("") }
    var attendanceDate by remember { mutableStateOf(currentDateStr) }
    var selectedStatus by remember { mutableStateOf("Present") } // Present | Absent | Leave
    var notes by remember { mutableStateOf("") }

    val speechToTextLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                notes = if (notes.isBlank()) spokenText else "$notes $spokenText"
            }
        }
    }

    val launchSpeechToText = {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak attendance notes...")
            }
            speechToTextLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Voice input not available on this device", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to open voice input", Toast.LENGTH_SHORT).show()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchSpeechToText()
        } else {
            Toast.makeText(context, "Microphone permission is required for voice input", Toast.LENGTH_SHORT).show()
        }
    }

    var workerNameError by remember { mutableStateOf<String?>(null) }

    MorphDialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        val requestClose = LocalMorphDialogRequestClose.current
        val dialogShape = RoundedCornerShape(24.dp)
        val isGlassMode = isMorphDialogGlassActive()
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .morphDialogGlassSurface(
                    shape = dialogShape,
                    solidFallbackColor = MaterialTheme.colorScheme.surface
                ),
            shape = dialogShape,
            color = if (isGlassMode) Color.Transparent else MaterialTheme.colorScheme.surface,
            tonalElevation = if (isGlassMode) 0.dp else 6.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.HowToReg,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Mark Attendance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                        )
                    }

                    IconButton(
                        onClick = { if (!isSaving) requestClose { onDismiss() } },
                        enabled = !isSaving,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("close_mark_attendance_modal")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 1. Worker Name (Required)
                OutlinedTextField(
                    value = workerName,
                    onValueChange = {
                        workerName = capitalizeWordsNaturally(it)
                        if (it.isNotBlank()) workerNameError = null
                    },
                    label = { Text("Worker Name *") },
                    placeholder = { Text("e.g. Tariq Ahmad, Shabir") },
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    isError = workerNameError != null,
                    supportingText = {
                        workerNameError?.let { err ->
                            Text(err, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    leadingIcon = {
                        ThemedIcon(imageVector = Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attendance_worker_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Attendance Date
                OutlinedTextField(
                    value = attendanceDate,
                    onValueChange = { attendanceDate = it },
                    label = { Text("Date (YYYY-MM-DD) *") },
                    leadingIcon = {
                        ThemedIcon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attendance_date_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Status Options (Present, Absent, Leave)
                Text(
                    text = "Attendance Status *",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusList = listOf(
                        Triple("Present", Color(0xFF2E7D32), Color(0xFFE8F5E9)),
                        Triple("Absent", Color(0xFFC62828), Color(0xFFFFEBEE)),
                        Triple("Leave", Color(0xFFEF6C00), Color(0xFFFFF3E0))
                    )

                    statusList.forEach { (status, activeColor, bgColor) ->
                        val isSelected = selectedStatus == status
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.play(Haptic.Select)
                                    selectedStatus = status
                                }
                                .testTag("status_option_$status"),
                            color = if (isSelected) bgColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        selectedStatus = status
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = activeColor,
                                        unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                Text(
                                    text = status,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Notes (Optional)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = capitalizeWordsNaturally(it) },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("e.g. Half-day shift, overtime details...") },
                    maxLines = 3,
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap)
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    launchSpeechToText()
                                } else {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.testTag("attendance_notes_voice_input_button")
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attendance_notes_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons (Cancel / Save)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { if (!isSaving) requestClose { onDismiss() } },
                        enabled = !isSaving,
                        modifier = Modifier.testTag("cancel_attendance_button")
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (workerName.trim().isEmpty()) {
                                haptics.play(Haptic.Error)
                                workerNameError = "Worker Name is required"
                                return@Button
                            }

                            val record = UserAttendance(
                                workerName = workerName.trim(),
                                date = attendanceDate.trim().ifEmpty { currentDateStr },
                                status = selectedStatus,
                                notes = notes.trim(),
                                createdAt = System.currentTimeMillis()
                            )
                            haptics.play(Haptic.Success)
                            onSave(record)
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_attendance_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Save Record", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
