package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CrewBalanceStatus
import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.CrewAvatar
import com.example.ui.components.DateInputField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StitchBackButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvanceFormScreen(
    uiState: MyCrewUiState,
    preselectedCrewId: Long?,
    editingAdvanceId: Long?,
    isSaving: Boolean,
    onSaveAdvance: (advanceId: Long?, crewId: Long, amount: Long, date: String, notes: String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    val existingAdvance = remember(editingAdvanceId, uiState.advances) {
        editingAdvanceId?.let { id -> uiState.advances.firstOrNull { it.advanceId == id } }
    }

    val initCrewId = remember(preselectedCrewId, existingAdvance) { existingAdvance?.crewId ?: preselectedCrewId }
    val initAmount = remember(existingAdvance) { existingAdvance?.amount?.toString().orEmpty() }
    val initDate = remember(existingAdvance) { existingAdvance?.date ?: DateUtils.todayFormatted() }
    val initNotes = remember(existingAdvance) { existingAdvance?.notes.orEmpty() }

    var selectedCrewId by remember(initCrewId) { mutableStateOf(initCrewId) }
    var amountText by remember(existingAdvance) { mutableStateOf(initAmount) }
    var dateText by remember(existingAdvance) { mutableStateOf(initDate) }
    var notesText by remember(existingAdvance) { mutableStateOf(initNotes) }

    var amountError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var showUnsavedDialog by remember { mutableStateOf(false) }

    val hasUnsavedChanges = selectedCrewId != initCrewId ||
        amountText != initAmount ||
        dateText != initDate ||
        notesText != initNotes

    fun attemptBack() {
        when {
            showUnsavedDialog -> showUnsavedDialog = false
            hasUnsavedChanges -> showUnsavedDialog = true
            else -> onNavigateBack()
        }
    }

    BackHandler(enabled = true) { attemptBack() }

    val selectedSummary = selectedCrewId?.let { uiState.crewSummaryById(it) }
    val selectableCrew = uiState.activeCrewSummaries

    fun validateAndSave() {
        val crewTarget = selectedSummary ?: return
        val amt = amountText.toLongOrNull()
        var valid = true
        if (amt == null || amt <= 0L) { amountError = s.paymentZeroError; valid = false }
        if (dateText.isBlank() || !DateUtils.isValidDateOrBlank(dateText)) { dateError = "DD/MM/YYYY"; valid = false }
        if (!valid) return
        beep()
        onSaveAdvance(existingAdvance?.advanceId, crewTarget.crew.crewId, amt!!, dateText.trim(), notesText.trim().takeIf { it.isNotEmpty() })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = (if (existingAdvance != null) s.editAdvanceTitle else s.recordAdvance).uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = s.tapCrewReceivingAdvance,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); attemptBack() },
                            testTag = "advance_form_back_button"
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                HorizontalDivider(thickness = 1.dp, color = semantics.cardBorder)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("advance_form_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selectableCrew.isEmpty() && selectedSummary == null) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Groups,
                        title = s.noActiveCrewTitle,
                        subtitle = s.noActiveCrewSubtitle,
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            } else {
                // Card 1: Select Crew Member (2-col selectable pills matching Stitch record_advance)
                if (existingAdvance == null && selectableCrew.isNotEmpty()) {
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
                                    text = s.selectCrewForAdvance,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val rows = selectableCrew.chunked(2)
                                rows.forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { item ->
                                            val isSelected = selectedCrewId == item.crew.crewId
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        beep()
                                                        selectedCrewId = item.crew.crewId
                                                    }
                                                    .testTag("advance_select_crew_${item.crew.crewId}"),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) semantics.primaryTint else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.secondary else semantics.cardBorder
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    CrewAvatar(item.crew.fullName, item.crew.profilePhoto, size = 36.dp)
                                                    Text(
                                                        text = item.crew.fullName,
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                        repeat(2 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }

                // Card 2: Selected Crew Summary (3 tinted boxes matching Stitch record_advance)
                if (selectedSummary != null) {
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CrewAvatar(selectedSummary.crew.fullName, selectedSummary.crew.profilePhoto, size = 50.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.selectedCrewLabel.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = selectedSummary.crew.fullName,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AdvanceMiniStat(
                                        label = s.earnedLabel,
                                        value = IndianCurrency.formatRupees(selectedSummary.totalEarnedIncome),
                                        labelColor = MaterialTheme.colorScheme.secondary,
                                        bg = semantics.primaryTint,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdvanceMiniStat(
                                        label = s.advanceLabel,
                                        value = IndianCurrency.formatRupees(selectedSummary.totalAdvance),
                                        labelColor = semantics.warning,
                                        bg = semantics.warningContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    when (selectedSummary.balanceStatus) {
                                        CrewBalanceStatus.EXCESS_ADVANCE -> AdvanceMiniStat(
                                            label = s.excessAdvanceLabel,
                                            value = IndianCurrency.formatRupees(selectedSummary.excessAdvanceAmount),
                                            labelColor = semantics.danger,
                                            bg = semantics.dangerContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        else -> AdvanceMiniStat(
                                            label = s.payableLabel,
                                            value = IndianCurrency.formatRupees(selectedSummary.remainingPayable),
                                            labelColor = semantics.success,
                                            bg = semantics.successContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Card 3: Advance Form Fields + Primary Navy Save Button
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
                                    text = s.advanceAmountReq.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = DateUtils.sanitizeDigitsOnly(it); amountError = null },
                                    placeholder = { Text("0") },
                                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                                    singleLine = true,
                                    isError = amountError != null,
                                    supportingText = {
                                        when {
                                            amountError != null -> Text(amountError!!)
                                            amountText.toLongOrNull() != null -> Text(IndianCurrency.formatRupees(amountText.toLong()))
                                            else -> Text(s.advanceZeroIncomeHint)
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                        unfocusedBorderColor = semantics.cardBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("advance_amount_input")
                                )
                                DateInputField(
                                    value = dateText,
                                    onValueChange = { dateText = it; dateError = null },
                                    label = s.dateRequired,
                                    supportingText = dateError,
                                    isError = dateError != null,
                                    testTag = "advance_date_input"
                                )
                                Text(
                                    text = s.notesOptional.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = notesText,
                                    onValueChange = { notesText = it.take(160) },
                                    minLines = 3,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                        unfocusedBorderColor = semantics.cardBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("advance_notes_input")
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    enabled = !isSaving,
                                    onClick = { validateAndSave() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("advance_save_button")
                                ) {
                                    Text(
                                        text = (if (existingAdvance == null) s.saveAdvance else s.updateAdvance).uppercase(),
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
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.unsavedChangesTitle) },
            text = { Text(s.unsavedChangesMessage) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { beep(); showUnsavedDialog = false; onNavigateBack() }) {
                        Text(s.discard, color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { beep(); showUnsavedDialog = false }) { Text(s.cancel) }
                    if (selectedSummary != null) {
                        Button(
                            onClick = { showUnsavedDialog = false; validateAndSave() },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text(s.save) }
                    }
                }
            }
        )
    }
}

@Composable
private fun AdvanceMiniStat(
    label: String,
    value: String,
    labelColor: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
