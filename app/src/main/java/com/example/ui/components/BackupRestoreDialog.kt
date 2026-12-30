package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.AppDatabase
import com.example.data.BackupRestoreManager
import com.example.data.DriveBackupFile
import com.example.data.GoogleDriveBackupManager
import com.example.data.RestoreSummary
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.util.SafeFirebase
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.common.api.ApiException
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.settingsLiquidGlassSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val VaultBlue = Color(0xFF0A84FF)
private val VaultEmerald = Color(0xFF30D158)
private val VaultIndigo = Color(0xFF5E5CE6)
private val VaultTeal = Color(0xFF32ADE6)
private val VaultCyan = Color(0xFF00C7BE)
private val VaultAmber = Color(0xFFFF9F0A)
private val VaultRed = Color(0xFFFF453A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val completionBurst = LocalCompletionBurstController.current
    val database = remember { AppDatabase.getDatabase(context, scope) }
    val backupManager = remember { BackupRestoreManager() }
    val driveManager = remember { GoogleDriveBackupManager() }
    val auth = SafeFirebase.getAuth(context)
    val currentUserEmail = auth?.currentUser?.email

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val isMaterialLook = MaterialLookPreference.enabled
    val navGlassEnabled = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

    val pageBg = when {
        isAmoled -> Color(0xFF000000)
        isDark -> Color(0xFF0B0E13)
        else -> Color(0xFFF4F5F8)
    }
    val cardBg = when {
        isAmoled -> Color(0xFF121418)
        isDark -> Color(0xFF151820)
        else -> Color(0xFFFFFFFF)
    }
    val cardBorder = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }
    val wellBg = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.06f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.04f)
    }
    val wellBorder = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }
    val primaryText = if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)

    var googleAccount by remember { mutableStateOf<GoogleSignInAccount?>(GoogleSignIn.getLastSignedInAccount(context)) }
    var driveBackupsList by remember { mutableStateOf<List<DriveBackupFile>>(emptyList()) }
    var isFetchingDriveBackups by remember { mutableStateOf(false) }

    val prefs = remember { context.getSharedPreferences("AgriCropBackupPrefs", Context.MODE_PRIVATE) }
    var isGoogleDriveSyncEnabled by remember {
        mutableStateOf(prefs.getBoolean("auto_gdrive_sync_enabled", false))
    }
    var lastGoogleDriveSyncTimestamp by remember {
        mutableStateOf(prefs.getLong("last_gdrive_sync_timestamp", 0L))
    }
    var savedDriveEmail by remember {
        mutableStateOf(prefs.getString("gdrive_account_email", null))
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            googleAccount = account
            if (!account.email.isNullOrBlank()) {
                savedDriveEmail = account.email
                prefs.edit().putString("gdrive_account_email", account.email).apply()
            }
            Toast.makeText(context, "Google Drive Authorized: ${account.email}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Google Drive Sign In: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun fetchDriveBackups() {
        isFetchingDriveBackups = true
        scope.launch {
            val res = driveManager.fetchBackupsFromDrive(context, googleAccount)
            isFetchingDriveBackups = false
            res.onSuccess { list ->
                driveBackupsList = list
            }.onFailure { err ->
                Log.w("BackupRestoreDialog", "Fetch drive backups notice: ${err.message}")
                if (err is UserRecoverableAuthException) {
                    err.intent?.let { googleSignInLauncher.launch(it) }
                } else if (err.message?.contains("AccountNotPresent", ignoreCase = true) == true) {
                    Toast.makeText(context, "Google Account not active on device", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // 0 = Google Drive, 1 = Local File, 2 = JSON
    var selectedTab by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var loadingMessage by remember { mutableStateOf("Processing...") }

    var exportedFile by remember { mutableStateOf<File?>(null) }
    var exportedJsonText by remember { mutableStateOf<String?>(null) }
    var pasteJsonText by remember { mutableStateOf("") }
    var jsonFieldFocused by remember { mutableStateOf(false) }

    var restoreSummaryResult by remember { mutableStateOf<RestoreSummary?>(null) }
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    var cropCount by remember { mutableIntStateOf(0) }
    var gardenCount by remember { mutableIntStateOf(0) }
    var inventoryCount by remember { mutableIntStateOf(0) }
    var contactsCount by remember { mutableIntStateOf(0) }
    var payFlowPartiesCount by remember { mutableIntStateOf(0) }
    var payFlowTxCount by remember { mutableIntStateOf(0) }
    var workerCount by remember { mutableIntStateOf(0) }
    var attendanceCount by remember { mutableIntStateOf(0) }

    val activeEmail = googleAccount?.email ?: savedDriveEmail ?: currentUserEmail
    val isCloudSynced = lastGoogleDriveSyncTimestamp > 0L
    val lastSyncFormatted = remember(lastGoogleDriveSyncTimestamp) {
        if (lastGoogleDriveSyncTimestamp > 0L) {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(lastGoogleDriveSyncTimestamp))
        } else {
            "Never backed up"
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                cropCount = database.cropRecordDao().getAllRecordsList().size
                gardenCount = database.gardenPlanningDao().getAllEntriesList().size
                inventoryCount = database.inventoryDao().getAllItemsSync().size
                contactsCount = database.farmerContactDao().getAllContactsSync().size
                payFlowPartiesCount = database.payFlowDao().getAllParties().first().size
                payFlowTxCount = database.payFlowDao().getAllTransactions().first().size
                workerCount = database.attendanceDao().getAllWorkersSync().size
                attendanceCount = database.attendanceDao().getAllAttendanceRecordsSync().size
            } catch (_: Exception) {
            }
        }
    }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null && exportedFile != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        exportedFile?.inputStream()?.use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Backup saved successfully to local device storage!", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to save file: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(selectedTab, googleAccount) {
        if (selectedTab == 0) {
            fetchDriveBackups()
        }
    }

    val pickFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val jsonContent = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        inputStream.bufferedReader().readText()
                    }
                    if (!jsonContent.isNullOrEmpty()) {
                        withContext(Dispatchers.Main) {
                            pendingRestoreJson = jsonContent
                            showRestoreConfirmDialog = true
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Selected file is empty or unreadable.", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Error reading backup file: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun executeCloudBackup() {
        if (isLoading) return
        isLoading = true
        loadingMessage = "Uploading snapshot to Google Drive..."
        scope.launch {
            val exportRes = backupManager.exportDataToJson(context, database)
            exportRes.onSuccess { localFile ->
                exportedFile = localFile
                exportedJsonText = withContext(Dispatchers.IO) { localFile.readText() }
                val uploadRes = driveManager.uploadBackupToDrive(context, localFile, googleAccount)
                isLoading = false
                uploadRes.onSuccess {
                    val now = System.currentTimeMillis()
                    prefs.edit().putLong("last_gdrive_sync_timestamp", now).apply()
                    lastGoogleDriveSyncTimestamp = now
                    haptics.play(Haptic.Success)
                    fetchDriveBackups()
                    Toast.makeText(context, "Backup successfully uploaded to Google Drive!", Toast.LENGTH_LONG).show()
                }.onFailure { err ->
                    haptics.play(Haptic.Error)
                    if (err is UserRecoverableAuthException) {
                        err.intent?.let { googleSignInLauncher.launch(it) }
                    } else {
                        Toast.makeText(context, "Google Drive Upload Note: ${err.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }.onFailure { err ->
                isLoading = false
                haptics.play(Haptic.Error)
                Toast.makeText(context, "Data Export Failed: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun executeRestore(jsonToRestore: String) {
        isLoading = true
        loadingMessage = "Restoring records & syncing Firestore..."
        scope.launch {
            val result = backupManager.restoreDataFromJson(jsonToRestore, database)
            isLoading = false
            result.onSuccess { summary ->
                haptics.play(Haptic.Success)
                restoreSummaryResult = summary
                completionBurst?.trigger(
                    title = "Backup Restored",
                    subtitle = "All records synced"
                )
                Toast.makeText(context, "Data Restore Completed Successfully!", Toast.LENGTH_LONG).show()
            }.onFailure { err ->
                haptics.play(Haptic.Error)
                Toast.makeText(context, "Restore failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun exportLocalBackup(andSave: Boolean = false, andShare: Boolean = false, andCopy: Boolean = false) {
        if (isLoading) return
        isLoading = true
        loadingMessage = "Generating local JSON backup..."
        scope.launch {
            val result = backupManager.exportDataToJson(context, database)
            isLoading = false
            result.onSuccess { file ->
                exportedFile = file
                val text = withContext(Dispatchers.IO) { file.readText() }
                exportedJsonText = text
                haptics.play(Haptic.Success)
                when {
                    andSave -> saveFileLauncher.launch(file.name)
                    andShare -> {
                        try {
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Local Storage Backup"))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error sharing file: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    andCopy -> {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("BaagBaan Boi Backup JSON", text))
                        Toast.makeText(context, "Backup JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                    else -> Toast.makeText(context, "Local JSON backup generated!", Toast.LENGTH_SHORT).show()
                }
            }.onFailure { err ->
                haptics.play(Haptic.Error)
                Toast.makeText(context, "Export failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler { onDismiss() }

        val wpActive = isWallpaperActiveFor(WallpaperScreen.BACKUP_AND_RECYCLE_BIN, isDark = isDark, isAmoled = isAmoled)
        val paintBgColor = if (wpActive) Color.Transparent else pageBg
        val vaultHazeState = remember { HazeState() }
        val scrollState = rememberScrollState()
        val vaultPaintBackdrop: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit = remember(paintBgColor) {
            {
                drawRect(paintBgColor)
                drawContent()
            }
        }
        val vaultScrollBackdrop = rememberLayerBackdrop(onDraw = vaultPaintBackdrop)
        val pageGlassBackdrop = rememberLayerBackdrop(onDraw = vaultPaintBackdrop)
        val isVaultCollapsed by rememberIsLargeTitleCollapsed(scrollState)

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(paintBgColor)
        ) {
            // Scrollable Vault Content recorded into sibling backdrop + haze source for the floating header
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .hazeSource(state = vaultHazeState)
                    .layerBackdrop(vaultScrollBackdrop)
            ) {
                // Strictly closed sibling background layer for optical Liquid Glass cards (never wraps content).
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(paintBgColor)
                        .layerBackdrop(pageGlassBackdrop)
                ) {
                    if (wpActive) {
                        PremiumGlassAmbientBackdrop(
                            accentColor = accentColor,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            screen = WallpaperScreen.BACKUP_AND_RECYCLE_BIN
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(paintBgColor))
                    }
                }
                CompositionLocalProvider(
                    LocalWallpaperScreen provides WallpaperScreen.BACKUP_AND_RECYCLE_BIN,
                    LocalSettingsGlassBackdrop provides pageGlassBackdrop
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = rememberIosLargeTitleContentTopPadding(),
                            bottom = 28.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IosLargeTitleBlock(
                        title = "Backup & Restore",
                        subtitle = "Last backup: $lastSyncFormatted",
                        isCollapsed = isVaultCollapsed
                    )

                    // ── Hero Vault Status Card ────────────────────────────────
                    val cardShape = RoundedCornerShape(20.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .settingsLiquidGlassSurface(
                                shape = cardShape,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(VaultBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = if (isCloudSynced) Icons.Default.CloudDone else Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!activeEmail.isNullOrBlank()) activeEmail else "Sign in to Google Drive",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Last backup: $lastSyncFormatted",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isCloudSynced) VaultEmerald else secondaryText
                                )
                            }
                        }

                        // Compact Full-Coverage Database Metrics Well
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(wellBg)
                                .border(0.5.dp, wellBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                VaultStatChip("Bookings", "$cropCount", primaryText, secondaryText)
                                VaultStatChip("Garden", "$gardenCount", primaryText, secondaryText)
                                VaultStatChip("Inventory", "$inventoryCount", primaryText, secondaryText)
                                VaultStatChip("Contacts", "$contactsCount", primaryText, secondaryText)
                            }
                            HorizontalDivider(color = dividerColor)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                VaultStatChip("Parties", "$payFlowPartiesCount", primaryText, secondaryText)
                                VaultStatChip("PayFlow Tx", "$payFlowTxCount", primaryText, secondaryText)
                                VaultStatChip("Workers", "$workerCount", primaryText, secondaryText)
                                VaultStatChip("Attendance", "$attendanceCount", primaryText, secondaryText)
                            }
                        }

                        // Primary Backup Now Pill Button
                        Button(
                            onClick = {
                                haptics.play(Haptic.Tap)
                                if (activeEmail.isNullOrBlank()) {
                                    val client = GoogleDriveBackupManager.getGoogleSignInClient(context)
                                    googleSignInLauncher.launch(client.signInIntent)
                                } else {
                                    executeCloudBackup()
                                }
                            },
                            enabled = !isLoading,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sync_google_drive_now_button")
                        ) {
                            if (isLoading) {
                                if (com.example.ui.theme.DisplayPreferences.kraftEffectsEnabled) {
                                    KraftThinkingOrb(
                                        size = 32.dp,
                                        primaryColor = Color.White,
                                        secondaryColor = MaterialTheme.colorScheme.tertiary,
                                        active = isLoading
                                    )
                                } else {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Backing up...",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            } else {
                                ThemedIcon(
                                    imageVector = if (activeEmail.isNullOrBlank()) Icons.Default.AccountCircle else Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (activeEmail.isNullOrBlank()) "Connect Google Drive" else "Backup Now",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // ── iOS Segmented Pill Switcher ───────────────────────────
                    val segments = remember { listOf("Google Drive", "Local File", "JSON") }
                    val visLevel = com.example.ui.theme.LocalFontVisibilityLevel.current
                    val segActiveText = adaptiveGlassPillAccent(
                        accent = accentColor,
                        isDarkOrAmoled = isDark || isAmoled
                    )
                    val segInactiveText = if (isDark || isAmoled) {
                        Color.White.copy(alpha = com.example.ui.theme.boostMutedAlpha(0.68f, visLevel))
                    } else {
                        Color(0xFF0F172A).copy(alpha = com.example.ui.theme.boostMutedAlpha(0.62f, visLevel))
                    }
                    RealGlassPillBar(
                        itemCount = segments.size,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        onSelectFromDrag = { selectedTab = it },
                        testTags = listOf("backup_tab_drive", "backup_tab_local", "backup_tab_json"),
                        backdrop = null,
                        hazeState = null,
                        accentColor = accentColor,
                        barHeight = 46.dp,
                        tabContent = { index, isSelected, _ ->
                            val color by animateColorAsState(
                                targetValue = if (isSelected) segActiveText else segInactiveText,
                                animationSpec = tween(150),
                                label = "VaultSegColor_$index"
                            )
                            Text(
                                text = segments[index],
                                fontSize = 13.sp,
                                fontWeight = com.example.ui.theme.boostTextWeight(
                                    if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    visLevel
                                ),
                                color = color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )

                    // ── Tab Content ───────────────────────────────────────────
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            val dir = if (targetState >= initialState) 1 else -1
                            (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 6 * dir } + fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 6 * dir } + fadeOut(tween(140)))
                        },
                        label = "VaultTabTransition"
                    ) { tab ->
                        when (tab) {
                            0 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Settings Group: Cloud Controls
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .settingsLiquidGlassSurface(
                                                shape = cardShape,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                            )
                                    ) {
                                        // Auto-Sync Toggle
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                VaultIconBadge(Icons.Default.CloudSync, VaultBlue)
                                                Column {
                                                    Text(
                                                        text = "24h Auto-Sync",
                                                        fontSize = 14.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = primaryText
                                                    )
                                                    Text(
                                                        text = if (isGoogleDriveSyncEnabled) "Automatic daily backup active" else "Manual backups only",
                                                        fontSize = 12.sp,
                                                        color = secondaryText
                                                    )
                                                }
                                            }
                                            GlassRefractToggle(
                                                checked = isGoogleDriveSyncEnabled,
                                                onCheckedChange = { checked ->
                                                    isGoogleDriveSyncEnabled = checked
                                                    prefs.edit().putBoolean("auto_gdrive_sync_enabled", checked).apply()
                                                    if (checked) {
                                                        val now = System.currentTimeMillis()
                                                        prefs.edit().putLong("last_gdrive_sync_timestamp", now).apply()
                                                        lastGoogleDriveSyncTimestamp = now
                                                        Toast.makeText(context, "Google Drive 24h Sync Enabled", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        Toast.makeText(context, "Google Drive Auto Sync Disabled", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                modifier = Modifier.testTag("google_drive_auto_sync_switch"),
                                                description = "24-Hour Automatic Cloud Sync",
                                                activeColor = VaultBlue,
                                                inactiveColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.12f),
                                                backdrop = null
                                            )
                                        }

                                        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 60.dp))

                                        // Upload Cloud Snapshot
                                        VaultActionRow(
                                            icon = Icons.Default.CloudUpload,
                                            badgeColor = VaultEmerald,
                                            title = "Upload Cloud Snapshot",
                                            subtitle = "Save a fresh encrypted copy to Drive",
                                            primaryText = primaryText,
                                            secondaryText = secondaryText,
                                            onClick = { executeCloudBackup() }
                                        )

                                        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 60.dp))

                                        // Switch / Authorize Account
                                        VaultActionRow(
                                            icon = Icons.Default.AccountCircle,
                                            badgeColor = VaultIndigo,
                                            title = if (activeEmail.isNullOrBlank()) "Authorize Google Drive" else "Switch Google Account",
                                            subtitle = activeEmail ?: "Tap to choose backup account",
                                            primaryText = primaryText,
                                            secondaryText = secondaryText,
                                            onClick = {
                                                val client = GoogleDriveBackupManager.getGoogleSignInClient(context)
                                                googleSignInLauncher.launch(client.signInIntent)
                                            }
                                        )
                                    }

                                    // Cloud Backups List Header
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 6.dp, end = 0.dp, top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "CLOUD BACKUPS",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.85.sp,
                                            color = secondaryText
                                        )
                                        IconButton(
                                            onClick = {
                                                haptics.play(Haptic.Tick)
                                                fetchDriveBackups()
                                            }
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Refresh cloud backups",
                                                tint = accentColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    if (isFetchingDriveBackups) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .settingsLiquidGlassSurface(
                                                    shape = cardShape,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                                )
                                                .padding(20.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            if (com.example.ui.theme.DisplayPreferences.kraftEffectsEnabled) {
                                                KraftThinkingOrb(
                                                    size = 32.dp,
                                                    primaryColor = MaterialTheme.colorScheme.primary,
                                                    secondaryColor = MaterialTheme.colorScheme.tertiary,
                                                    active = true
                                                )
                                            } else {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    color = accentColor,
                                                    strokeWidth = 2.dp
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text("Loading Drive snapshots...", fontSize = 13.sp, color = secondaryText)
                                        }
                                    } else if (driveBackupsList.isEmpty()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .settingsLiquidGlassSurface(
                                                    shape = cardShape,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                                )
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(CircleShape)
                                                    .background(VaultBlue.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ThemedIcon(
                                                    imageVector = Icons.Default.FolderZip,
                                                    contentDescription = null,
                                                    tint = VaultBlue,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Text(
                                                text = "No Cloud Backups Yet",
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = primaryText
                                            )
                                            Text(
                                                text = "Tap Backup Now above to upload your first snapshot to Google Drive.",
                                                fontSize = 12.sp,
                                                color = secondaryText,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .settingsLiquidGlassSurface(
                                                    shape = cardShape,
                                                    isDark = isDark,
                                                    isAmoled = isAmoled,
                                                    area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                                )
                                        ) {
                                            driveBackupsList.forEachIndexed { idx, driveFile ->
                                                if (idx > 0) {
                                                    HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 60.dp))
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    VaultIconBadge(Icons.Default.CloudDownload, VaultTeal)
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = driveFile.name,
                                                            fontSize = 13.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = primaryText,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        val sizeKb = (driveFile.size / 1024).coerceAtLeast(1)
                                                        Text(
                                                            text = "${driveFile.createdTime.take(10)} • ${sizeKb} KB",
                                                            fontSize = 11.5.sp,
                                                            color = secondaryText,
                                                            style = TextStyle(fontFeatureSettings = "tnum")
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .clip(CircleShape)
                                                            .background(VaultBlue.copy(alpha = 0.14f), CircleShape)
                                                            .clickable {
                                                                haptics.play(Haptic.Tap)
                                                                isLoading = true
                                                                loadingMessage = "Downloading backup from Drive..."
                                                                scope.launch {
                                                                    val dlRes = driveManager.downloadBackupFromDrive(context, driveFile.id, googleAccount)
                                                                    isLoading = false
                                                                    dlRes.onSuccess { jsonContent ->
                                                                        pendingRestoreJson = jsonContent
                                                                        showRestoreConfirmDialog = true
                                                                    }.onFailure { err ->
                                                                        Toast.makeText(context, "Download failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }
                                                            .padding(horizontal = 14.dp, vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "Restore",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = VaultBlue
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Local File Actions Card
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .settingsLiquidGlassSurface(
                                                shape = cardShape,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                            )
                                    ) {
                                        VaultActionRow(
                                            icon = Icons.Default.FileDownload,
                                            badgeColor = VaultIndigo,
                                            title = "Export Backup File",
                                            subtitle = "Save a complete .json snapshot to device",
                                            primaryText = primaryText,
                                            secondaryText = secondaryText,
                                            testTag = "export_backup_button",
                                            onClick = { exportLocalBackup(andSave = true) }
                                        )

                                        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 60.dp))

                                        VaultActionRow(
                                            icon = Icons.Default.Share,
                                            badgeColor = VaultTeal,
                                            title = "Share Backup File",
                                            subtitle = "Send backup via WhatsApp, email or Drive",
                                            primaryText = primaryText,
                                            secondaryText = secondaryText,
                                            onClick = {
                                                val existing = exportedFile
                                                if (existing != null && existing.exists()) {
                                                    try {
                                                        val uri = FileProvider.getUriForFile(
                                                            context,
                                                            "${context.packageName}.fileprovider",
                                                            existing
                                                        )
                                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "application/json"
                                                            putExtra(Intent.EXTRA_STREAM, uri)
                                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                        }
                                                        context.startActivity(Intent.createChooser(intent, "Share Local Storage Backup"))
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Error sharing file: ${e.message}", Toast.LENGTH_SHORT).show()
                                                    }
                                                } else {
                                                    exportLocalBackup(andShare = true)
                                                }
                                            }
                                        )

                                        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(start = 60.dp))

                                        VaultActionRow(
                                            icon = Icons.Default.FileUpload,
                                            badgeColor = VaultAmber,
                                            title = "Import / Restore from Storage",
                                            subtitle = "Pick a saved .json backup file to restore",
                                            primaryText = primaryText,
                                            secondaryText = secondaryText,
                                            testTag = "pick_restore_file_button",
                                            onClick = { pickFileLauncher.launch("*/*") }
                                        )
                                    }

                                    // Exported ready badge
                                    exportedFile?.let { file ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(VaultEmerald.copy(alpha = if (isDark || isAmoled) 0.14f else 0.10f))
                                                .border(0.5.dp, VaultEmerald.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = VaultEmerald,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Ready: ${file.name}",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VaultEmerald,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Tap Share or Export again anytime.",
                                                    fontSize = 11.sp,
                                                    color = secondaryText
                                                )
                                            }
                                        }
                                    }

                                    // Soft-Amber Safety Note
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(VaultAmber.copy(alpha = if (isDark || isAmoled) 0.12f else 0.09f))
                                            .border(0.5.dp, VaultAmber.copy(alpha = 0.26f), RoundedCornerShape(16.dp))
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = VaultAmber,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "Before Restoring",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VaultAmber
                                            )
                                            Text(
                                                text = "Restoring merges and overwrites records matching the backup file in both local storage and Firestore. Export a fresh copy first if unsure.",
                                                fontSize = 12.sp,
                                                color = secondaryText,
                                                lineHeight = 16.5.sp
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Copy Backup JSON Action Card
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .settingsLiquidGlassSurface(
                                                shape = cardShape,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                            )
                                    ) {
                                        VaultActionRow(
                                            icon = Icons.Default.ContentCopy,
                                            badgeColor = VaultCyan,
                                            title = "Copy Backup JSON",
                                            subtitle = "Generate and copy full database JSON to clipboard",
                                            primaryText = primaryText,
                                            secondaryText = secondaryText,
                                            onClick = {
                                                val cached = exportedJsonText
                                                if (!cached.isNullOrBlank()) {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("BaagBaan Boi Backup JSON", cached))
                                                    haptics.play(Haptic.Success)
                                                    Toast.makeText(context, "Backup JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    exportLocalBackup(andCopy = true)
                                                }
                                            }
                                        )
                                    }

                                    // Paste & Restore JSON Editor Card
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .settingsLiquidGlassSurface(
                                                shape = cardShape,
                                                isDark = isDark,
                                                isAmoled = isAmoled,
                                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                            )
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                VaultIconBadge(Icons.Default.Code, VaultIndigo, sizeDp = 30.dp)
                                                Text(
                                                    text = "Paste & Restore JSON",
                                                    fontSize = 14.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = primaryText
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(CircleShape)
                                                    .background(accentColor.copy(alpha = 0.13f), CircleShape)
                                                    .clickable {
                                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        val clipText = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                                                        if (!clipText.isNullOrBlank()) {
                                                            pasteJsonText = clipText
                                                            haptics.play(Haptic.Tick)
                                                        } else {
                                                            Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.ContentPaste,
                                                        contentDescription = null,
                                                        tint = accentColor,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = "Paste",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = accentColor
                                                    )
                                                }
                                            }
                                        }

                                        val editorBorder by animateColorAsState(
                                            targetValue = if (jsonFieldFocused) accentColor else wellBorder,
                                            animationSpec = tween(160),
                                            label = "JsonEditorBorder"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 140.dp, max = 240.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(wellBg, RoundedCornerShape(14.dp))
                                                .border(
                                                    width = if (jsonFieldFocused) 1.25.dp else 0.5.dp,
                                                    color = editorBorder,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .padding(12.dp)
                                        ) {
                                            if (pasteJsonText.isEmpty()) {
                                                Text(
                                                    text = "{\n  \"backupMetadata\": { ... },\n  \"data\": { ... }\n}",
                                                    fontSize = 12.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = secondaryText.copy(alpha = 0.7f)
                                                )
                                            }
                                            BasicTextField(
                                                value = pasteJsonText,
                                                onValueChange = { pasteJsonText = it },
                                                textStyle = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = primaryText
                                                ),
                                                cursorBrush = SolidColor(accentColor),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { jsonFieldFocused = it.isFocused }
                                                    .testTag("paste_json_editor")
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                if (pasteJsonText.trim().isNotEmpty()) {
                                                    pendingRestoreJson = pasteJsonText.trim()
                                                    showRestoreConfirmDialog = true
                                                } else {
                                                    Toast.makeText(context, "Please paste JSON backup code first.", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            enabled = pasteJsonText.trim().isNotEmpty(),
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accentColor,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("restore_pasted_json_button")
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Code,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Restore From JSON",
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }

            // ── iOS 27 lineless floating compact top bar with progressive blur scrim ──
            IosCompactFloatingTopBar(
                title = "Backup & Restore",
                isCollapsed = isVaultCollapsed,
                onBack = onDismiss,
                hazeState = vaultHazeState,
                backdrop = vaultScrollBackdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                backButtonTestTag = "backup_back_button",
                modifier = Modifier.align(Alignment.TopCenter),
                trailingContent = {
                    val pillColor = if (isCloudSynced) VaultEmerald else VaultAmber
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(pillColor)
                        )
                        Text(
                            text = if (isCloudSynced) "Synced" else "Local",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = pillColor,
                            maxLines = 1
                        )
                    }
                }
            )

            // ── Full-screen Loading Scrim ─────────────────────────────────────
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(cardBg)
                            .border(0.5.dp, cardBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 28.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (com.example.ui.theme.DisplayPreferences.kraftEffectsEnabled) {
                            KraftThinkingOrb(
                                size = 32.dp,
                                primaryColor = MaterialTheme.colorScheme.primary,
                                secondaryColor = MaterialTheme.colorScheme.tertiary,
                                active = isLoading
                            )
                        } else {
                            CircularProgressIndicator(color = accentColor, strokeWidth = 2.5.dp)
                        }
                        Text(
                            text = loadingMessage,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (showRestoreConfirmDialog && pendingRestoreJson != null) {
                MorphAlertDialog(
                    onDismissRequest = { showRestoreConfirmDialog = false },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(VaultAmber.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = VaultAmber,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    title = { Text("Confirm Data Restore", fontWeight = FontWeight.Bold) },
                    text = {
                        val preview = remember(pendingRestoreJson) {
                            try {
                                val raw = pendingRestoreJson.orEmpty()
                                val root = JSONObject(raw)
                                val data = if (root.has("data")) root.optJSONObject("data") ?: root else root
                                listOf(
                                    "Bookings" to (data.optJSONArray("crop_records")?.length() ?: 0),
                                    "Garden Planning" to (data.optJSONArray("garden_planning_entries")?.length() ?: 0),
                                    "Inventory" to (data.optJSONArray("inventory_items")?.length() ?: 0),
                                    "Contacts" to (data.optJSONArray("farmer_contacts")?.length() ?: 0),
                                    "PayFlow Parties" to (data.optJSONArray("payflow_parties")?.length() ?: 0),
                                    "PayFlow Entries" to (data.optJSONArray("payflow_transactions")?.length() ?: 0),
                                    "Workers" to (data.optJSONArray("workers")?.length() ?: 0),
                                    "Attendance" to (data.optJSONArray("attendance_records")?.length() ?: 0)
                                ).filter { it.second > 0 }
                            } catch (_: Exception) {
                                emptyList()
                            }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Restoring from this backup will update your bookings, garden plans, inventory, contacts, PayFlow ledger, workers, attendance, and payments. Older backups without newer tables are handled safely.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (preview.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(wellBg)
                                        .border(0.5.dp, wellBorder, RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    preview.forEach { (label, count) ->
                                        VaultSummaryRow(label, "$count", primaryText, secondaryText)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        GlassSlideToConfirm(
                            label = "Slide to Restore Backup",
                            accentColor = MaterialTheme.colorScheme.error,
                            onConfirmed = {
                                val json = pendingRestoreJson ?: ""
                                showRestoreConfirmDialog = false
                                pendingRestoreJson = null
                                executeRestore(json)
                            },
                            modifier = Modifier.testTag("confirm_restore_backup_slider")
                        )
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showRestoreConfirmDialog = false
                                pendingRestoreJson = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel")
                        }
                    },
                    stackActions = true
                )
            }

            restoreSummaryResult?.let { summary ->
                MorphAlertDialog(
                    onDismissRequest = { restoreSummaryResult = null },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(VaultEmerald.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = VaultEmerald,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    title = {
                        Text(
                            "Restore Complete",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "All records from the backup have been restored to Firestore and local storage:",
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryText
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(wellBg)
                                    .border(0.5.dp, wellBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VaultSummaryRow("Bookings", "${summary.cropRecordsCount}", primaryText, secondaryText)
                                VaultSummaryRow("Garden Planning", "${summary.gardenPlanningCount}", primaryText, secondaryText)
                                VaultSummaryRow("Inventory Items", "${summary.inventoryItemsCount}", primaryText, secondaryText)
                                VaultSummaryRow("Contacts", "${summary.farmerContactsCount}", primaryText, secondaryText)
                                VaultSummaryRow("PayFlow Parties", "${summary.payFlowPartiesCount}", primaryText, secondaryText)
                                VaultSummaryRow("PayFlow Transactions", "${summary.payFlowTransactionsCount}", primaryText, secondaryText)
                                VaultSummaryRow("Farm Workers", "${summary.workersCount}", primaryText, secondaryText)
                                VaultSummaryRow("Attendance Log", "${summary.attendanceRecordsCount}", primaryText, secondaryText)
                                VaultSummaryRow("Advance Payments", "${summary.advancePaymentsCount}", primaryText, secondaryText)
                                if (summary.userBookingsCount > 0) {
                                    VaultSummaryRow("User Pre-Orders", "${summary.userBookingsCount}", primaryText, secondaryText)
                                }
                                if (summary.userAttendanceCount > 0) {
                                    VaultSummaryRow("User Attendance", "${summary.userAttendanceCount}", primaryText, secondaryText)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { restoreSummaryResult = null },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun VaultIconBadge(
    icon: ImageVector,
    color: Color,
    sizeDp: androidx.compose.ui.unit.Dp = 34.dp
) {
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(RoundedCornerShape(9.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(sizeDp * 0.56f)
        )
    }
}

@Composable
private fun VaultActionRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    primaryText: Color,
    secondaryText: Color,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VaultIconBadge(icon, badgeColor)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryText
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        ThemedIcon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = secondaryText.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun VaultStatChip(
    label: String,
    value: String,
    primaryText: Color,
    secondaryText: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = primaryText,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = secondaryText
        )
    }
}

@Composable
private fun VaultSummaryRow(
    label: String,
    value: String,
    primaryText: Color,
    secondaryText: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = secondaryText)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = primaryText,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}
