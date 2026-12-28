package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BackupCodec
import com.example.data.local.WordsLanguage
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.StitchIconTile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MyCrewColors
import com.example.ui.theme.TeluguFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: MyCrewUiState,
    onInWordsToggle: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onOwnerSahukariToggle: (Boolean) -> Unit,
    onMicToggle: (Boolean) -> Unit,
    onBeepToggle: (Boolean) -> Unit,
    onAppLanguageChange: (String) -> Unit,
    onSahukariPercentSave: (Double) -> Unit,
    onClearAllData: (pin: String, onResult: (Boolean) -> Unit) -> Unit,
    onChangePin: (currentPin: String, newPin: String, onResult: (Boolean) -> Unit) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val settings = uiState.settings
    val semantics = MyCrewColors.semantic

    var wordsLangExpanded by remember { mutableStateOf(false) }
    var appLangExpanded by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var percentInput by remember(settings.sahukariPercent) {
        mutableStateOf(com.example.domain.RecordCalculator.formatPercent(settings.sahukariPercent).removeSuffix("%"))
    }
    var percentError by remember { mutableStateOf<String?>(null) }
    var percentSavedBanner by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportBackup) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportBackup) }

    val supportPhone = stringResource(R.string.support_phone)
    val supportEmail = stringResource(R.string.support_email)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Stitch Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 800.dp)
            ) {
                Text(
                    text = s.settingsTitle.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = s.settingsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Display Preferences
        item {
            StitchSettingsGroup(title = s.displayPreferences) {
                SettingSwitchRow(
                    icon = Icons.Outlined.Spellcheck,
                    title = s.inWordsTitle,
                    subtitle = s.inWordsSubtitle,
                    checked = settings.inWordsEnabled,
                    onCheckedChange = { beep(); onInWordsToggle(it) },
                    testTag = "setting_in_words_switch"
                )
                HorizontalDivider(color = semantics.cardBorder)
                SettingSwitchRow(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = s.ownerSahukariSettingTitle,
                    subtitle = s.ownerSahukariSettingSubtitle,
                    checked = settings.ownerSahukariTotalEnabled,
                    onCheckedChange = { beep(); onOwnerSahukariToggle(it) },
                    testTag = "setting_owner_sahukari_switch"
                )
                HorizontalDivider(color = semantics.cardBorder)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StitchIconTile(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            tint = MaterialTheme.colorScheme.secondary,
                            containerColor = semantics.primaryTint,
                            size = 40.dp,
                            iconSize = 20.dp,
                            cornerRadius = 10.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${s.sahukariPercentSettingTitle.uppercase()} (${com.example.domain.RecordCalculator.formatPercent(settings.sahukariPercent)})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.sahukariPercentSettingSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        OutlinedTextField(
                            value = percentInput,
                            onValueChange = { raw ->
                                val filtered = buildString {
                                    var dotSeen = false
                                    for (ch in raw) {
                                        if (ch.isDigit()) append(ch)
                                        else if (ch == '.' && !dotSeen) {
                                            append(ch); dotSeen = true
                                        }
                                    }
                                }.take(6)
                                percentInput = filtered
                                percentError = null
                                percentSavedBanner = false
                            },
                            suffix = { Text("%", fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            isError = percentError != null,
                            supportingText = when {
                                percentError != null -> ({ Text(percentError!!) })
                                percentSavedBanner -> ({ Text(s.sahukariPercentSavedMsg, color = semantics.success) })
                                else -> null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = semantics.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setting_sahukari_percent_input")
                        )
                        Button(
                            onClick = {
                                val parsed = com.example.domain.RecordCalculator.parsePercent(percentInput)
                                if (parsed == null) {
                                    percentError = s.sahukariPercentInvalid
                                    percentSavedBanner = false
                                } else {
                                    beep()
                                    percentError = null
                                    percentSavedBanner = true
                                    onSahukariPercentSave(parsed)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("setting_sahukari_percent_save")
                        ) {
                            Text(s.sahukariPercentSave)
                        }
                    }
                }
            }
        }

        // Input Preferences
        item {
            StitchSettingsGroup(title = s.inputPreferences) {
                SettingSwitchRow(
                    icon = Icons.Filled.Mic,
                    title = s.micSettingTitle,
                    subtitle = s.micSettingSubtitle,
                    checked = settings.microphoneEnabled,
                    onCheckedChange = { beep(); onMicToggle(it) },
                    testTag = "setting_mic_switch"
                )
            }
        }

        // Sound Preferences (v1.1 preserved)
        item {
            StitchSettingsGroup(title = s.soundPreferences) {
                SettingSwitchRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    title = s.beepSoundTitle,
                    subtitle = s.beepSoundSubtitle,
                    checked = settings.beepSoundEnabled,
                    onCheckedChange = { enabled -> onBeepToggle(enabled) },
                    testTag = "setting_beep_sound_switch"
                )
            }
        }

        // Language Preferences (App Language + In Words Language)
        item {
            StitchSettingsGroup(title = s.languagePreferences) {
                LanguageDropdownField(
                    icon = Icons.Filled.Language,
                    title = s.appLanguageTitle,
                    subtitle = s.appLanguageSubtitle,
                    selectedCode = settings.appLanguage,
                    expanded = appLangExpanded,
                    onExpandedChange = { beep(); appLangExpanded = it },
                    onSelect = { code ->
                        beep()
                        onAppLanguageChange(code)
                        appLangExpanded = false
                    },
                    dropdownTestTag = "setting_app_language_dropdown",
                    englishTestTag = "setting_app_lang_english",
                    teluguTestTag = "setting_app_lang_telugu"
                )
                HorizontalDivider(color = semantics.cardBorder)
                LanguageDropdownField(
                    icon = Icons.Filled.Translate,
                    title = s.inWordsLanguageTitle,
                    subtitle = s.inWordsLanguageSubtitle,
                    selectedCode = settings.inWordsLanguage,
                    expanded = wordsLangExpanded,
                    onExpandedChange = { beep(); wordsLangExpanded = it },
                    onSelect = { code ->
                        beep()
                        onLanguageChange(code)
                        wordsLangExpanded = false
                    },
                    dropdownTestTag = "setting_language_dropdown",
                    englishTestTag = "setting_lang_english",
                    teluguTestTag = "setting_lang_telugu"
                )
            }
        }

        // Data Management (Backup/Restore + Danger Clear Card matching Stitch)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 800.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.dataManagementSection.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = semantics.danger,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Backup / Restore Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantics.cardBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.backupRestoreTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = s.backupRestoreSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    beep()
                                    exportLauncher.launch(BackupCodec.generateExportFilename())
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, semantics.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_export_backup_button")
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.exportBackup)
                            }
                            OutlinedButton(
                                onClick = {
                                    beep()
                                    importLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, semantics.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_import_backup_button")
                            ) {
                                Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.restoreBackup)
                            }
                        }
                    }
                }

                // Red Clear All Data Card (matching Stitch settings mockup)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = semantics.dangerContainer,
                    border = BorderStroke(1.dp, semantics.danger.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StitchIconTile(
                                icon = Icons.Outlined.WarningAmber,
                                tint = Color.White,
                                containerColor = MaterialTheme.colorScheme.error,
                                size = 40.dp,
                                iconSize = 22.dp,
                                cornerRadius = 10.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.clearAllData,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = semantics.onDangerContainer
                                )
                                Text(
                                    text = s.clearAllDataSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantics.onDangerContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { beep(); showChangePinDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, semantics.danger.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = semantics.danger
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_change_pin_button")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.changePin, maxLines = 1)
                            }
                            Button(
                                onClick = { beep(); showClearDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_clear_all_data_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.clearAllData.uppercase(), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Customer Support Card (matching Stitch settings mockup)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 800.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = s.customerSupportTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_support_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantics.cardBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.supportMessageEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = s.supportMessageTe,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        // Phone tile (matching Stitch soft blue tint row)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = semantics.primaryTint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    beep()
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$supportPhone"))
                                        )
                                    }
                                }
                                .testTag("support_phone_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = stringResource(R.string.cd_support_call),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = supportPhone,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        // Email tile
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = semantics.primaryTint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    beep()
                                    val gmailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$supportEmail")
                                        putExtra(Intent.EXTRA_SUBJECT, "MY CREW Support")
                                        setPackage("com.google.android.gm")
                                    }
                                    val fallbackIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$supportEmail")
                                        putExtra(Intent.EXTRA_SUBJECT, "MY CREW Support")
                                    }
                                    try {
                                        context.startActivity(gmailIntent)
                                    } catch (_: Exception) {
                                        runCatching { context.startActivity(fallbackIntent) }
                                    }
                                }
                                .testTag("support_email_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = stringResource(R.string.cd_support_email),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = supportEmail,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Centered App Information Footer (matching Stitch settings mockup)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = stringResource(R.string.brand_app_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = s.appVersionLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${s.appDeveloperLabel} ${stringResource(R.string.brand_company_name)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.brand_developer_name),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showClearDialog) {
        ClearAllDataDialog(
            onConfirmPin = { pin, onWrong ->
                onClearAllData(pin) { success ->
                    if (success) showClearDialog = false else onWrong()
                }
            },
            onDismiss = { showClearDialog = false }
        )
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onSubmit = { currentPin, newPin, onError ->
                onChangePin(currentPin, newPin) { ok ->
                    if (ok) showChangePinDialog = false else onError()
                }
            },
            onDismiss = { showChangePinDialog = false }
        )
    }
}

@Composable
private fun StitchSettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    val semantics = MyCrewColors.semantic
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 800.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, semantics.cardBorder),
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageDropdownField(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selectedCode: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    dropdownTestTag: String,
    englishTestTag: String,
    teluguTestTag: String
) {
    val semantics = MyCrewColors.semantic
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StitchIconTile(
                icon = icon,
                tint = MaterialTheme.colorScheme.secondary,
                containerColor = semantics.primaryTint,
                size = 40.dp,
                iconSize = 20.dp,
                cornerRadius = 10.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { onExpandedChange(!expanded) },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = if (selectedCode == WordsLanguage.TELUGU) {
                    "తెలుగు (TELUGU)"
                } else {
                    "English"
                },
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = semantics.cardBorder
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag(dropdownTestTag)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) }
            ) {
                DropdownMenuItem(
                    text = { Text("English") },
                    onClick = { onSelect(WordsLanguage.ENGLISH) },
                    modifier = Modifier.testTag(englishTestTag)
                )
                DropdownMenuItem(
                    text = { Text("తెలుగు (TELUGU)", fontFamily = TeluguFontFamily) },
                    onClick = { onSelect(WordsLanguage.TELUGU) },
                    modifier = Modifier.testTag(teluguTestTag)
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val semantics = MyCrewColors.semantic
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StitchIconTile(
            icon = icon,
            tint = MaterialTheme.colorScheme.secondary,
            containerColor = semantics.primaryTint,
            size = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 10.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ClearAllDataDialog(
    onConfirmPin: (pin: String, onWrong: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic
    var pin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        title = { Text(s.clearAllDataDialogTitle, color = semantics.danger) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.clearAllDataDialogMessage, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it.filter { ch -> ch.isDigit() }.take(6)
                        errorText = null
                    },
                    label = { Text(s.enterPinLabel) },
                    supportingText = errorText?.let { err -> { Text(err) } }
                        ?: { Text(s.defaultPinHint) },
                    isError = errorText != null,
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_data_pin_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { beep(); onDismiss() }) { Text(s.cancel) }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    beep()
                    if (pin.isBlank()) {
                        errorText = s.enterPinLabel
                    } else {
                        onConfirmPin(pin) { errorText = s.incorrectPin }
                    }
                },
                modifier = Modifier.testTag("clear_data_confirm_button")
            ) {
                Text(s.confirmClear)
            }
        }
    )
}

@Composable
private fun ChangePinDialog(
    onSubmit: (currentPin: String, newPin: String, onError: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        title = { Text(s.changePinTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { currentPin = it.filter { ch -> ch.isDigit() }.take(6); errorText = null },
                    label = { Text(s.currentPinLabel) },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter { ch -> ch.isDigit() }.take(6); errorText = null },
                    label = { Text(s.newPinLabel) },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { beep(); onDismiss() }) { Text(s.cancel) }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    beep()
                    if (newPin.length < 4) {
                        errorText = s.newPinLabel
                    } else {
                        onSubmit(currentPin, newPin) { errorText = s.incorrectPin }
                    }
                }
            ) {
                Text(s.updatePin)
            }
        }
    )
}
