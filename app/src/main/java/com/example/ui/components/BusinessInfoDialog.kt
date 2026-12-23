package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessInfo
import com.example.data.BusinessInfoRepository
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

@Composable
fun BusinessInfoDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    // Observe live business info from repository
    val cloudBusinessInfo by BusinessInfoRepository.businessInfo.collectAsState()

    // Local form editing states
    var businessName by remember { mutableStateOf(cloudBusinessInfo.businessName) }
    var tagline by remember { mutableStateOf(cloudBusinessInfo.tagline) }
    var address by remember { mutableStateOf(cloudBusinessInfo.address) }
    var contactNumbers by remember {
        mutableStateOf(
            if (cloudBusinessInfo.contactNumbers.isNotEmpty()) cloudBusinessInfo.contactNumbers else listOf("+91 ")
        )
    }
    var accountNumber by remember { mutableStateOf(cloudBusinessInfo.accountNumber) }
    var accountHolderName by remember { mutableStateOf(cloudBusinessInfo.accountHolderName) }
    var ifscCode by remember { mutableStateOf(cloudBusinessInfo.ifscCode) }
    var registrationNumber by remember { mutableStateOf(cloudBusinessInfo.registrationNumber) }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Synchronize local form whenever remote business info changes (unless user is currently editing and saving)
    LaunchedEffect(cloudBusinessInfo) {
        if (!isSaving) {
            businessName = cloudBusinessInfo.businessName
            tagline = cloudBusinessInfo.tagline
            address = cloudBusinessInfo.address
            contactNumbers = if (cloudBusinessInfo.contactNumbers.isNotEmpty()) cloudBusinessInfo.contactNumbers else listOf("+91 ")
            accountNumber = cloudBusinessInfo.accountNumber
            accountHolderName = cloudBusinessInfo.accountHolderName
            ifscCode = cloudBusinessInfo.ifscCode
            registrationNumber = cloudBusinessInfo.registrationNumber
        }
    }

    BackHandler(enabled = !isSaving) {
        onDismiss()
    }

    val scrollState = rememberScrollState()
    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val accentColor = MaterialTheme.colorScheme.primary
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val cardShape = appCardShape()
    val mediumShape = appMediumShape()
    val inputShape = appInputShape()
    val headerShape = RoundedCornerShape(percent = 50)

    val paintBackdrop: ContentDrawScope.() -> Unit = remember(flatBgColor) {
        {
            drawRect(flatBgColor)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    val primaryPhonePreview = remember(contactNumbers) {
        contactNumbers
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && it != "+91" && it != "+91 " }
            ?: "+91 —"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(flatBgColor)
            .testTag("business_info_page")
    ) {
        // Scrolling content recorded into the backdrop & haze source for the floating pill header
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
                        top = rememberScrollUnderHeaderTopPadding() + 8.dp
                    )
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Error / Success feedback banners
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    errorMessage?.let { msg ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = mediumShape,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = if (isDark || isAmoled) 0.4f else 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = msg,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = successMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    successMessage?.let { msg ->
                        val successBg = if (isDark || isAmoled) Color(0xFF0E2918) else Color(0xFFE7F6EC)
                        val successFg = if (isDark || isAmoled) Color(0xFF86EFAC) else Color(0xFF166534)
                        val successBorder = Color(0xFF22C55E).copy(alpha = if (isDark || isAmoled) 0.4f else 0.3f)
                        Surface(
                            color = successBg,
                            shape = mediumShape,
                            border = BorderStroke(1.dp, successBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = successFg,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = msg,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = successFg,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Live Mini Receipt Letterhead Preview Card
                ReceiptLetterheadPreviewCard(
                    businessName = businessName,
                    tagline = tagline,
                    primaryPhone = primaryPhonePreview,
                    address = address,
                    registrationNumber = registrationNumber,
                    accentColor = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    cardShape = cardShape,
                    mediumShape = mediumShape,
                    secondaryText = secondaryText
                )

                // 1. Business Identity Card
                BusinessInfoSectionCard(
                    title = "Business Identity",
                    subtitle = "Shown on receipts, letterheads & booking cards",
                    icon = Icons.Default.Storefront,
                    accentColor = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    cardShape = cardShape,
                    secondaryText = secondaryText
                ) {
                    AppOutlinedTextField(
                        value = businessName,
                        onValueChange = {
                            businessName = it
                            if (errorMessage != null) errorMessage = null
                        },
                        label = { Text("Business Name *") },
                        placeholder = { Text("e.g. BAAGBAAN BOI") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_name_input")
                    )

                    AppOutlinedTextField(
                        value = tagline,
                        onValueChange = { tagline = it },
                        label = { Text("Tagline / Slogan") },
                        placeholder = { Text("e.g. The Streets of Kashmir") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.FormatQuote,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_tagline_input")
                    )

                    AppOutlinedTextField(
                        value = address,
                        onValueChange = {
                            address = it
                            if (errorMessage != null) errorMessage = null
                        },
                        label = { Text("Business Address *") },
                        placeholder = { Text("e.g. Ramnagri 192303, Shopian, Jammu & Kashmir") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_address_input")
                    )

                    AppOutlinedTextField(
                        value = registrationNumber,
                        onValueChange = { registrationNumber = it.uppercase() },
                        label = { Text("Registration Number / GSTIN") },
                        placeholder = { Text("e.g. 01EBWPG3946L1Z7") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        autoCapitalizeWords = false,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            keyboardType = KeyboardType.Ascii
                        ),
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_registration_input")
                    )
                }

                // 2. Contact Numbers Card
                BusinessInfoSectionCard(
                    title = "Contact Numbers",
                    subtitle = "${contactNumbers.size} ${if (contactNumbers.size == 1) "number" else "numbers"} configured",
                    icon = Icons.Default.Phone,
                    accentColor = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    cardShape = cardShape,
                    secondaryText = secondaryText
                ) {
                    contactNumbers.forEachIndexed { index, phoneVal ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppOutlinedTextField(
                                value = phoneVal,
                                onValueChange = { raw ->
                                    val prefix = "+91 "
                                    val cleanDigits = if (raw.startsWith(prefix)) {
                                        raw.substring(prefix.length).filter { it.isDigit() }
                                    } else {
                                        raw.removePrefix("+91").removePrefix("+").filter { it.isDigit() }
                                    }.take(10)

                                    val updated = contactNumbers.toMutableList()
                                    updated[index] = prefix + cleanDigits
                                    contactNumbers = updated
                                },
                                label = { Text("Phone #${index + 1}") },
                                placeholder = { Text("e.g. 6006143037") },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                autoCapitalizeWords = false,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = inputShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("business_info_phone_input_$index")
                            )

                            if (contactNumbers.size > 1) {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Tap)
                                        val updated = contactNumbers.toMutableList()
                                        updated.removeAt(index)
                                        contactNumbers = updated
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(
                                            alpha = if (isDark || isAmoled) 0.45f else 0.7f
                                        ),
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier.testTag("business_info_remove_phone_$index")
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Remove Phone",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            haptics.play(Haptic.Tap)
                            contactNumbers = contactNumbers + "+91 "
                        },
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f),
                            contentColor = accentColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("business_info_add_contact_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add Contact Number",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 3. Bank & Payment Details Card
                BusinessInfoSectionCard(
                    title = "Bank & Payment Details",
                    subtitle = "Optional transfer details shown on receipts",
                    icon = Icons.Default.AccountBalance,
                    accentColor = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    cardShape = cardShape,
                    secondaryText = secondaryText
                ) {
                    AppOutlinedTextField(
                        value = accountHolderName,
                        onValueChange = { accountHolderName = it },
                        label = { Text("Account Holder Name") },
                        placeholder = { Text("e.g. Aamir Manzoor Ganaie") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = AppDefaultWordKeyboardOptions,
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_holder_name_input")
                    )

                    AppOutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it },
                        label = { Text("Bank Account Number") },
                        placeholder = { Text("e.g. 0018010100007537") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        autoCapitalizeWords = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_account_number_input")
                    )

                    AppOutlinedTextField(
                        value = ifscCode,
                        onValueChange = { ifscCode = it.uppercase() },
                        label = { Text("Bank IFSC Code") },
                        placeholder = { Text("e.g. JAKA0SHOPAN") },
                        leadingIcon = {
                            ThemedIcon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        autoCapitalizeWords = false,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            keyboardType = KeyboardType.Ascii
                        ),
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_info_ifsc_input")
                    )
                }

                // Actions: Save primary pill + Reset Default secondary pill
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (businessName.isBlank()) {
                                errorMessage = "Business Name cannot be empty"
                                successMessage = null
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                return@Button
                            }
                            if (address.isBlank()) {
                                errorMessage = "Address cannot be empty"
                                successMessage = null
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                return@Button
                            }

                            isSaving = true
                            errorMessage = null
                            successMessage = null

                            val sanitizedContacts = contactNumbers
                                .map { it.trim() }
                                .filter { it.isNotBlank() && it != "+91" && it != "+91 " }

                            val updatedInfo = BusinessInfo(
                                businessName = businessName.trim(),
                                tagline = tagline.trim(),
                                address = address.trim(),
                                contactNumbers = if (sanitizedContacts.isNotEmpty()) sanitizedContacts else listOf("+916006143037"),
                                accountNumber = accountNumber.trim(),
                                accountHolderName = accountHolderName.trim(),
                                ifscCode = ifscCode.trim(),
                                registrationNumber = registrationNumber.trim()
                            )

                            coroutineScope.launch {
                                try {
                                    val res = BusinessInfoRepository.saveBusinessInfo(updatedInfo, context)
                                    if (res.isSuccess) {
                                        haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                        successMessage = "Business Info saved & synced across devices!"
                                        Toast.makeText(context, "Business Info saved successfully!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                        val err = res.exceptionOrNull()?.message ?: "Unknown error"
                                        errorMessage = "Failed to save: $err"
                                    }
                                } catch (e: Exception) {
                                    haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                    errorMessage = "Error: ${e.message}"
                                } finally {
                                    isSaving = false
                                }
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("business_info_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Saving...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        } else {
                            ThemedIcon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Business Info", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            haptics.play(Haptic.Tap)
                            businessName = BusinessInfo.DEFAULT.businessName
                            tagline = BusinessInfo.DEFAULT.tagline
                            address = BusinessInfo.DEFAULT.address
                            contactNumbers = BusinessInfo.DEFAULT.contactNumbers
                            accountNumber = BusinessInfo.DEFAULT.accountNumber
                            accountHolderName = BusinessInfo.DEFAULT.accountHolderName
                            ifscCode = BusinessInfo.DEFAULT.ifscCode
                            registrationNumber = BusinessInfo.DEFAULT.registrationNumber
                            errorMessage = null
                            successMessage = null
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(percent = 50),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.55f else 0.75f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("business_info_reset_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Default", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Scroll edge scrim under the floating pill header
        val isScrolled by remember { derivedStateOf { scrollState.value > 0 } }
        TopHeaderScrollScrim(
            isScrolling = isScrolled,
            scrollOffset = 0f,
            scrollOffsetProvider = null,
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header supporting Liquid Glass, Material 3 Soft Blur, and Pure Flat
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
                    onClick = { if (!isSaving) onDismiss() },
                    enabled = !isSaving,
                    modifier = Modifier.testTag("business_info_back_button")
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
                        .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Business Info",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Identity for receipts & bookings",
                        fontSize = 11.sp,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { if (!isSaving) onDismiss() },
                    enabled = !isSaving,
                    modifier = Modifier.testTag("business_info_close_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = if (isDark || isAmoled) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptLetterheadPreviewCard(
    businessName: String,
    tagline: String,
    primaryPhone: String,
    address: String,
    registrationNumber: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    cardShape: RoundedCornerShape,
    mediumShape: RoundedCornerShape,
    secondaryText: Color
) {
    val containerColor = when {
        isAmoled -> Color(0xFF0E0E10)
        isDark -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surface
    }
    val innerColor = when {
        isAmoled -> Color(0xFF16161A)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderColor = if (isAmoled) {
        Color.White.copy(alpha = 0.08f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.55f)
    }
    val shadowElevation = when (DisplayPreferences.cardShadowLevel) {
        CardShadowLevel.FLAT -> 0.dp
        CardShadowLevel.SOFT -> if (isDark || isAmoled) 0.dp else 1.5.dp
        CardShadowLevel.STRONG -> if (isDark || isAmoled) 2.dp else 4.dp
    }

    val displayName = businessName.trim().ifBlank { "Your Business Name" }
    val displayTagline = tagline.trim()
    val displayAddress = address.trim().ifBlank { "Business address will appear here" }
    val displayReg = registrationNumber.trim()

    Surface(
        shape = cardShape,
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = shadowElevation,
        border = if (DisplayPreferences.cardBorderEnabled) BorderStroke(1.dp, borderColor) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("business_info_letterhead_preview")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RECEIPT LETTERHEAD PREVIEW",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = secondaryText
                )
                Text(
                    text = "Live",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            }

            Surface(
                shape = mediumShape,
                color = innerColor,
                border = BorderStroke(
                    0.75.dp,
                    accentColor.copy(alpha = if (isDark || isAmoled) 0.28f else 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (displayTagline.isNotBlank()) {
                                Text(
                                    text = displayTagline,
                                    fontSize = 11.5.sp,
                                    color = accentColor,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (displayReg.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f)
                            ) {
                                Text(
                                    text = "GST",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.3f else 0.5f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = secondaryText,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = primaryPhone,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = secondaryText,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(13.dp)
                        )
                        Text(
                            text = displayAddress,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = secondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessInfoSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    cardShape: RoundedCornerShape,
    secondaryText: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    val containerColor = when {
        isAmoled -> Color(0xFF0E0E10)
        isDark -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isAmoled) {
        Color.White.copy(alpha = 0.08f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.55f)
    }
    val shadowElevation = when (DisplayPreferences.cardShadowLevel) {
        CardShadowLevel.FLAT -> 0.dp
        CardShadowLevel.SOFT -> if (isDark || isAmoled) 0.dp else 1.5.dp
        CardShadowLevel.STRONG -> if (isDark || isAmoled) 2.dp else 4.dp
    }

    Surface(
        shape = cardShape,
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = shadowElevation,
        border = if (DisplayPreferences.cardBorderEnabled) BorderStroke(1.dp, borderColor) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.5.sp,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            content()
        }
    }
}
