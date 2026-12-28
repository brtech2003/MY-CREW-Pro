package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CrewEntity
import com.example.data.local.RecordStatus
import com.example.data.local.WordsLanguage
import com.example.domain.DateUtils
import com.example.domain.FinancialCalculator
import com.example.domain.IndianCurrency
import com.example.domain.RecordFormPrefill
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.AddEditCrewDialog
import com.example.ui.components.CrewAvatar
import com.example.ui.components.DateInputField
import com.example.ui.components.OfflineVoiceNumberDialog
import com.example.ui.components.StitchBackButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MyCrewColors
import java.util.Locale

private enum class NumericFieldTarget {
    FULL, OWNER, EACH_CREW, SAVUKARI, REMAINING, EXPANSION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordFormScreen(
    uiState: MyCrewUiState,
    editingRecordId: Long?,
    isSaving: Boolean,
    onSaveFinal: (
        editingRecordId: Long?,
        date: String?,
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?,
        selectedCrewIds: List<Long>
    ) -> Unit,
    onSaveDraft: (
        editingRecordId: Long?,
        date: String?,
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?,
        selectedCrewIds: List<Long>
    ) -> Unit,
    onAddCrew: (
        crewId: Long?,
        fullName: String,
        mobileNumber: String?,
        photoPath: String?,
        onCreated: (Long) -> Unit,
        onDuplicate: (String) -> Unit
    ) -> Unit,
    onNavigateBack: () -> Unit,
    prefill: RecordFormPrefill? = null,
    onShowMessage: (String) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    val existing = remember(editingRecordId, uiState.records) {
        editingRecordId?.let { uiState.recordById(it) }
    }
    val initialCrewIds = remember(editingRecordId, existing) {
        uiState.initialCrewSelectionForRecord(editingRecordId)
    }

    val activePrefill = if (existing == null) prefill else null
    val initDate = remember(existing) { existing?.record?.date.orEmpty() }
    val initFull = remember(existing, activePrefill) {
        existing?.record?.fullAmount?.toString() ?: activePrefill?.fullAmount?.toString().orEmpty()
    }
    val initOwner = remember(existing, activePrefill) {
        existing?.record?.ownerAmount?.toString() ?: activePrefill?.ownerAmount?.toString().orEmpty()
    }
    val initEach = remember(existing, activePrefill) {
        existing?.record?.eachCrewAmount?.toString() ?: activePrefill?.eachCrewAmount?.toString().orEmpty()
    }
    val initSavukari = remember(existing, activePrefill) {
        existing?.record?.savukariLabham?.toString() ?: activePrefill?.savukariLabham?.toString().orEmpty()
    }
    val initRemaining = remember(existing) { existing?.record?.remainingMigli?.toString().orEmpty() }
    val initExpansion = remember(existing) { existing?.record?.expansionKharchu?.toString().orEmpty() }
    val initMaxCrewLimit = remember(existing, activePrefill) {
        activePrefill?.totalCrewLimit?.takeIf { it > 0 }?.toString().orEmpty()
    }

    var dateText by remember(existing, activePrefill) { mutableStateOf(initDate) }
    var fullAmountText by remember(existing, activePrefill) { mutableStateOf(initFull) }
    var ownerAmountText by remember(existing, activePrefill) { mutableStateOf(initOwner) }
    var eachCrewAmountText by remember(existing, activePrefill) { mutableStateOf(initEach) }
    var savukariText by remember(existing, activePrefill) { mutableStateOf(initSavukari) }
    var remainingText by remember(existing, activePrefill) { mutableStateOf(initRemaining) }
    var expansionText by remember(existing, activePrefill) { mutableStateOf(initExpansion) }
    var maxCrewLimitText by remember(existing, activePrefill) { mutableStateOf(initMaxCrewLimit) }

    val selectedCrewIds = remember(existing, activePrefill) { mutableStateListOf<Long>().apply { addAll(initialCrewIds) } }

    var dateError by remember { mutableStateOf<String?>(null) }
    var fullError by remember { mutableStateOf<String?>(null) }
    var ownerError by remember { mutableStateOf<String?>(null) }
    var eachError by remember { mutableStateOf<String?>(null) }
    var savukariError by remember { mutableStateOf<String?>(null) }
    var crewError by remember { mutableStateOf<String?>(null) }

    var voiceTarget by remember { mutableStateOf<NumericFieldTarget?>(null) }
    var showAddCrewDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showBackConfirm by remember { mutableStateOf(false) }

    val micEnabled = uiState.settings.microphoneEnabled
    val selectableCrew: List<CrewEntity> = remember(uiState.crew, selectedCrewIds.toList()) {
        val selectedSet = selectedCrewIds.toSet()
        uiState.crew.filter { !it.isArchived || it.crewId in selectedSet }
    }

    val maxCrewLimit: Int? = maxCrewLimitText.toIntOrNull()?.takeIf { it > 0 }
    val hasUnsavedChanges = activePrefill != null ||
        dateText != initDate ||
        fullAmountText != initFull ||
        ownerAmountText != initOwner ||
        eachCrewAmountText != initEach ||
        savukariText != initSavukari ||
        remainingText != initRemaining ||
        expansionText != initExpansion ||
        maxCrewLimitText != initMaxCrewLimit ||
        selectedCrewIds.toList() != initialCrewIds

    fun attemptBack() {
        when {
            voiceTarget != null -> voiceTarget = null
            showAddCrewDialog -> showAddCrewDialog = false
            showClearConfirm -> showClearConfirm = false
            showBackConfirm -> showBackConfirm = false
            hasUnsavedChanges -> showBackConfirm = true
            else -> onNavigateBack()
        }
    }

    BackHandler(enabled = true) { attemptBack() }

    fun validateAndSaveFinal(): Boolean {
        dateError = null; fullError = null; ownerError = null; eachError = null; savukariError = null; crewError = null
        var valid = true
        if (!DateUtils.isValidDateOrBlank(dateText)) { dateError = "DD/MM/YYYY"; valid = false }
        val fullVal = fullAmountText.toLongOrNull()
        if (fullVal == null) { fullError = s.fullAmountReq; valid = false }
        val ownerVal = ownerAmountText.toLongOrNull()
        if (ownerVal == null) { ownerError = s.ownerAmountReq; valid = false }
        val eachVal = eachCrewAmountText.toLongOrNull()
        if (eachVal == null) { eachError = s.eachCrewAmountReq; valid = false }
        val savVal = savukariText.toLongOrNull()
        if (savVal == null) { savukariError = s.savukariLabhamReq; valid = false }
        if (selectedCrewIds.isEmpty()) { crewError = s.crewAttendanceSubtitle; valid = false }
        if (maxCrewLimit != null && selectedCrewIds.size > maxCrewLimit) {
            crewError = String.format(Locale.ENGLISH, s.crewLimitExcessBeforeSaveMsg, selectedCrewIds.size, maxCrewLimit)
            valid = false
        }
        if (!valid) return false

        beep()
        onSaveFinal(
            editingRecordId,
            dateText.trim().takeIf { it.isNotEmpty() },
            fullVal!!, ownerVal!!, eachVal!!, savVal!!,
            remainingText.toLongOrNull(), expansionText.toLongOrNull(),
            selectedCrewIds.toList()
        )
        return true
    }

    fun saveAsDraft() {
        beep()
        onSaveDraft(
            editingRecordId,
            dateText.trim().takeIf { it.isNotEmpty() },
            fullAmountText.toLongOrNull() ?: 0L,
            ownerAmountText.toLongOrNull() ?: 0L,
            eachCrewAmountText.toLongOrNull() ?: 0L,
            savukariText.toLongOrNull() ?: 0L,
            remainingText.toLongOrNull(), expansionText.toLongOrNull(),
            selectedCrewIds.toList()
        )
    }

    val fullPreview = fullAmountText.toLongOrNull() ?: 0L
    val ownerPreview = ownerAmountText.toLongOrNull() ?: 0L
    val eachPreview = eachCrewAmountText.toLongOrNull() ?: 0L
    val savPreview = savukariText.toLongOrNull() ?: 0L
    val remPreview = remainingText.toLongOrNull()
    val expPreview = expansionText.toLongOrNull()
    val crewAllocPreview = eachPreview * selectedCrewIds.size
    val diffPreview = FinancialCalculator.computeReconciliationDifference(
        fullPreview, ownerPreview, eachPreview, selectedCrewIds.size, savPreview, remPreview, expPreview
    )

    val titleText = when {
        existing == null -> s.newFishingRecord.uppercase()
        existing.record.status == RecordStatus.DRAFT -> s.resumeDraft.uppercase()
        else -> "${s.editRecordPrefix}${existing.record.recordNumber}".uppercase()
    }
    val nextRecNum = (uiState.savedRecords.maxOfOrNull { it.record.recordNumber } ?: 0) + 1
    val subtitleText = if (existing != null) {
        val padded = existing.record.recordNumber.toString().padStart(3, '0')
        if (s.languageCode == WordsLanguage.TELUGU) "రికార్డు #$padded" else "RECORD #$padded"
    } else {
        val padded = nextRecNum.toString().padStart(3, '0')
        if (s.languageCode == WordsLanguage.TELUGU) "రికార్డు #$padded" else "RECORD #$padded"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleText,
                                style = MonoCodeStyle,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); attemptBack() },
                            testTag = "record_form_back_button"
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                HorizontalDivider(thickness = 1.dp, color = semantics.cardBorder)
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 0.dp
            ) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = semantics.cardBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { beep(); showClearConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, semantics.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(0.95f)
                                .heightIn(min = 52.dp)
                                .testTag("record_form_clear_button")
                        ) {
                            Text(
                                text = s.clear.uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Button(
                            onClick = { validateAndSaveFinal() },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1.65f)
                                .heightIn(min = 52.dp)
                                .testTag("record_form_save_button")
                        ) {
                            Text(
                                text = (if (isSaving) s.saving else s.save).uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val crewCols = when {
                maxWidth >= 700.dp -> 4
                maxWidth >= 480.dp -> 3
                else -> 2
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("record_form_screen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Card 1: Record Information
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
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
                                text = if (s.languageCode == WordsLanguage.TELUGU) "రికార్డు వివరాలు" else "Record Information",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            DateInputField(
                                value = dateText,
                                onValueChange = { dateText = it; dateError = null },
                                label = s.dateOptional,
                                supportingText = dateError,
                                isError = dateError != null,
                                testTag = "record_field_date"
                            )
                        }
                    }
                }

                // Card 2: Income Details (with inline Stitch voice mic buttons)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantics.cardBorder),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (s.languageCode == WordsLanguage.TELUGU) "ఆదాయం వివరాలు" else "Income Details",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            NumericRecordField(fullAmountText, { fullAmountText = DateUtils.sanitizeDigitsOnly(it); fullError = null }, s.fullAmountReq, fullError, micEnabled, { beep(); voiceTarget = NumericFieldTarget.FULL }, "record_field_full_amount")
                            NumericRecordField(ownerAmountText, { ownerAmountText = DateUtils.sanitizeDigitsOnly(it); ownerError = null }, s.ownerAmountReq, ownerError, micEnabled, { beep(); voiceTarget = NumericFieldTarget.OWNER }, "record_field_owner_amount")
                            NumericRecordField(eachCrewAmountText, { eachCrewAmountText = DateUtils.sanitizeDigitsOnly(it); eachError = null }, s.eachCrewAmountReq, eachError, micEnabled, { beep(); voiceTarget = NumericFieldTarget.EACH_CREW }, "record_field_each_crew_amount")
                            NumericRecordField(savukariText, { savukariText = DateUtils.sanitizeDigitsOnly(it); savukariError = null }, s.savukariLabhamReq, savukariError, micEnabled, { beep(); voiceTarget = NumericFieldTarget.SAVUKARI }, "record_field_savukari_labham")
                            NumericRecordField(remainingText, { remainingText = DateUtils.sanitizeDigitsOnly(it) }, s.remainingMigliOpt, null, micEnabled, { beep(); voiceTarget = NumericFieldTarget.REMAINING }, "record_field_remaining_migli")
                            NumericRecordField(expansionText, { expansionText = DateUtils.sanitizeDigitsOnly(it) }, s.expansionKharchuOpt, null, micEnabled, { beep(); voiceTarget = NumericFieldTarget.EXPANSION }, "record_field_expansion_kharchu")
                        }
                    }
                }

                // Live Allocation Summary Strip
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = semantics.primaryTint,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${s.selectedCrewLabel}: ${selectedCrewIds.size}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${s.totalCrewAllocation}: ${IndianCurrency.formatRupees(crewAllocPreview)}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (fullPreview > 0L && diffPreview != 0L) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = semantics.warning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Diff: ${IndianCurrency.formatRupees(kotlin.math.abs(diffPreview))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = semantics.warning
                                    )
                                }
                            }
                        }
                    }
                }

                // Card 3: Select Attended Crew (matching Stitch 2-column avatar grid)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantics.cardBorder),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = s.crewAttendanceTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = s.crewAttendanceSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (activePrefill != null || maxCrewLimitText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = maxCrewLimitText,
                                        onValueChange = { raw ->
                                            maxCrewLimitText = DateUtils.sanitizeDigitsOnly(raw).take(4)
                                            val newLimit = maxCrewLimitText.toIntOrNull()?.takeIf { it > 0 }
                                            crewError = if (newLimit != null && selectedCrewIds.size > newLimit) {
                                                String.format(Locale.ENGLISH, s.crewLimitExcessBeforeSaveMsg, selectedCrewIds.size, newLimit)
                                            } else {
                                                null
                                            }
                                        },
                                        label = { Text(s.maxCrewLimitLabel) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                            unfocusedBorderColor = semantics.cardBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("record_field_max_crew_limit")
                                    )
                                }
                                crewError?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            if (selectableCrew.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = semantics.surfaceSubtle,
                                    border = BorderStroke(1.dp, semantics.cardBorder)
                                ) {
                                    Text(
                                        text = s.noCrewRegisteredYet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                val rows = selectableCrew.chunked(crewCols)
                                rows.forEach { rowMembers ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowMembers.forEach { member ->
                                            val serialIdx = selectedCrewIds.indexOf(member.crewId)
                                            val isSelected = serialIdx >= 0
                                            val serialNum = if (isSelected) serialIdx + 1 else null
                                            CrewSelectionCard(
                                                member = member,
                                                serialNumber = serialNum,
                                                onClick = {
                                                    beep()
                                                    if (isSelected) {
                                                        selectedCrewIds.remove(member.crewId)
                                                        crewError = if (maxCrewLimit != null && selectedCrewIds.size > maxCrewLimit) {
                                                            String.format(Locale.ENGLISH, s.crewLimitExcessBeforeSaveMsg, selectedCrewIds.size, maxCrewLimit)
                                                        } else {
                                                            null
                                                        }
                                                    } else if (maxCrewLimit != null && selectedCrewIds.size >= maxCrewLimit) {
                                                        val msg = String.format(Locale.ENGLISH, s.crewLimitExceededMsg, maxCrewLimit)
                                                        crewError = msg
                                                        onShowMessage(msg)
                                                    } else {
                                                        selectedCrewIds.add(member.crewId)
                                                        crewError = null
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(crewCols - rowMembers.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { beep(); showAddCrewDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("record_form_add_crew_button")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.addCrew.uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }

    voiceTarget?.let { target ->
        val fieldLabel = when (target) {
            NumericFieldTarget.FULL -> s.fullAmountReq
            NumericFieldTarget.OWNER -> s.ownerAmountReq
            NumericFieldTarget.EACH_CREW -> s.eachCrewAmountReq
            NumericFieldTarget.SAVUKARI -> s.savukariLabhamReq
            NumericFieldTarget.REMAINING -> s.remainingMigliOpt
            NumericFieldTarget.EXPANSION -> s.expansionKharchuOpt
        }
        OfflineVoiceNumberDialog(
            fieldLabel = fieldLabel,
            defaultLanguage = uiState.settings.appLanguage,
            onApplyDigits = { digits ->
                beep()
                when (target) {
                    NumericFieldTarget.FULL -> { fullAmountText = digits; fullError = null }
                    NumericFieldTarget.OWNER -> { ownerAmountText = digits; ownerError = null }
                    NumericFieldTarget.EACH_CREW -> { eachCrewAmountText = digits; eachError = null }
                    NumericFieldTarget.SAVUKARI -> { savukariText = digits; savukariError = null }
                    NumericFieldTarget.REMAINING -> remainingText = digits
                    NumericFieldTarget.EXPANSION -> expansionText = digits
                }
                voiceTarget = null
            },
            onDismiss = { voiceTarget = null }
        )
    }

    if (showAddCrewDialog) {
        AddEditCrewDialog(
            isSaving = isSaving,
            onSave = { crewId, fullName, mobileNumber, photoPath, onDuplicate ->
                beep()
                onAddCrew(crewId, fullName, mobileNumber, photoPath, { newId ->
                    showAddCrewDialog = false
                    if (newId !in selectedCrewIds) {
                        if (maxCrewLimit != null && selectedCrewIds.size >= maxCrewLimit) {
                            val msg = String.format(Locale.ENGLISH, s.crewLimitExceededMsg, maxCrewLimit)
                            crewError = msg
                            onShowMessage(msg)
                        } else {
                            selectedCrewIds.add(newId)
                            crewError = null
                        }
                    }
                }, onDuplicate)
            },
            onDismiss = { showAddCrewDialog = false }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.clearFormTitle) },
            text = { Text(s.clearFormMessage) },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text(s.cancel) } },
            confirmButton = {
                Button(
                    onClick = {
                        beep()
                        dateText = ""; fullAmountText = ""; ownerAmountText = ""; eachCrewAmountText = ""
                        savukariText = ""; remainingText = ""; expansionText = ""; maxCrewLimitText = ""
                        selectedCrewIds.clear()
                        dateError = null; fullError = null; ownerError = null; eachError = null; savukariError = null; crewError = null
                        showClearConfirm = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_clear_form_button")
                ) {
                    Text(s.clear)
                }
            }
        )
    }

    if (showBackConfirm) {
        AlertDialog(
            onDismissRequest = { showBackConfirm = false },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.unsavedChangesTitle) },
            text = { Text(s.unsavedChangesMessage) },
            confirmButton = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showBackConfirm = false; validateAndSaveFinal() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("back_dialog_save_button")
                    ) {
                        Text(s.save)
                    }
                    OutlinedButton(
                        onClick = { showBackConfirm = false; saveAsDraft() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("back_dialog_draft_button")
                    ) {
                        Text(s.saveAsDraft)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(
                            onClick = { beep(); showBackConfirm = false; onNavigateBack() },
                            modifier = Modifier.testTag("back_dialog_discard_button")
                        ) {
                            Text(s.discard, color = MaterialTheme.colorScheme.error)
                        }
                        TextButton(
                            onClick = { beep(); showBackConfirm = false },
                            modifier = Modifier.testTag("back_dialog_cancel_button")
                        ) {
                            Text(s.cancel)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun NumericRecordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    showMic: Boolean,
    onMicClick: () -> Unit,
    testTag: String
) {
    val semantics = MyCrewColors.semantic
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("0", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)) },
            prefix = {
                Text(
                    "₹ ",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = if (showMic) {
                {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier.testTag("${testTag}_mic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Voice input",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            } else null,
            singleLine = true,
            isError = error != null,
            supportingText = if (error != null || value.toLongOrNull() != null) {
                {
                    when {
                        error != null -> Text(error)
                        value.toLongOrNull() != null -> Text(
                            text = IndianCurrency.formatRupees(value.toLong()),
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
                        )
                    }
                }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = semantics.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun CrewSelectionCard(
    member: CrewEntity,
    serialNumber: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSelected = serialNumber != null
    val semantics = MyCrewColors.semantic
    Surface(
        modifier = modifier
            .heightIn(min = 112.dp)
            .clickable(onClick = onClick)
            .testTag("attendance_crew_${member.crewId}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) semantics.primaryTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.secondary else semantics.cardBorder
        )
    ) {
        Box(modifier = Modifier.padding(10.dp)) {
            // Top-left serial number badge (matching Stitch new_record mockup)
            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.TopStart)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$serialNumber",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.testTag("attendance_serial_${member.crewId}")
                        )
                    }
                }
            }
            // Top-right selection check circle
            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, semantics.cardBorder),
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.TopEnd)
                ) {}
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrewAvatar(fullName = member.fullName, photoPath = member.profilePhoto, size = 50.dp)
                Text(
                    text = member.fullName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
