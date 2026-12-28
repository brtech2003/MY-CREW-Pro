package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CrewPaymentTransactionEntity
import com.example.domain.CrewFinancialSummary
import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.ui.LocalBeepPlayer
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettlePaymentSheet(
    summary: CrewFinancialSummary,
    editingPayment: CrewPaymentTransactionEntity? = null,
    isSaving: Boolean,
    onConfirmPayment: (
        transactionId: Long?,
        crewId: Long,
        paymentDate: String,
        upiAmount: Long,
        cashAmount: Long,
        bankTransferAmount: Long,
        notes: String?,
        onError: (String) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val maxPayable = if (editingPayment != null) {
        (summary.remainingPayable + editingPayment.totalPaid).coerceAtLeast(0L)
    } else {
        summary.remainingPayable.coerceAtLeast(0L)
    }
    val previouslyPaidDisplay = if (editingPayment != null) {
        (summary.totalPaid - editingPayment.totalPaid).coerceAtLeast(0L)
    } else {
        summary.totalPaid
    }

    var upiText by remember(editingPayment) {
        mutableStateOf(editingPayment?.upiAmount?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var cashText by remember(editingPayment) {
        mutableStateOf(editingPayment?.cashAmount?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var bankText by remember(editingPayment) {
        mutableStateOf(editingPayment?.bankTransferAmount?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var dateText by remember(editingPayment) {
        mutableStateOf(editingPayment?.paymentDate ?: DateUtils.todayFormatted())
    }
    var notesText by remember(editingPayment) {
        mutableStateOf(editingPayment?.notes.orEmpty())
    }
    var formError by remember { mutableStateOf<String?>(null) }

    val upiVal = upiText.toLongOrNull() ?: 0L
    val cashVal = cashText.toLongOrNull() ?: 0L
    val bankVal = bankText.toLongOrNull() ?: 0L
    val totalNow = upiVal + cashVal + bankVal
    val stillRemaining = maxPayable - totalNow

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .testTag("settle_payment_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingPayment == null) s.settlePaymentTitle else s.editPaymentTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Financial Breakdown Header Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = summary.crew.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    SettlementSummaryRow(s.totalEarnedIncome, IndianCurrency.formatRupees(summary.totalEarnedIncome))
                    SettlementSummaryRow(s.totalAdvance, IndianCurrency.formatRupees(summary.totalAdvance))
                    SettlementSummaryRow(s.previouslyPaid, IndianCurrency.formatRupees(previouslyPaidDisplay))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.remainingPayable,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = IndianCurrency.formatRupees(maxPayable),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("settle_max_payable")
                        )
                    }
                }
            }

            // Payment Method Splitting Inputs: UPI, CASH, BANK TRANSFER
            OutlinedTextField(
                value = upiText,
                onValueChange = {
                    upiText = DateUtils.sanitizeDigitsOnly(it)
                    formError = null
                },
                label = { Text(s.upiAmount) },
                leadingIcon = { Icon(Icons.Filled.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                prefix = { Text("₹ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settle_upi_input")
            )

            OutlinedTextField(
                value = cashText,
                onValueChange = {
                    cashText = DateUtils.sanitizeDigitsOnly(it)
                    formError = null
                },
                label = { Text(s.cashAmount) },
                leadingIcon = { Icon(Icons.Filled.Payments, contentDescription = null, tint = MyCrewColors.semantic.success) },
                prefix = { Text("₹ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settle_cash_input")
            )

            OutlinedTextField(
                value = bankText,
                onValueChange = {
                    bankText = DateUtils.sanitizeDigitsOnly(it)
                    formError = null
                },
                label = { Text(s.bankTransferAmount) },
                leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
                prefix = { Text("₹ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settle_bank_input")
            )

            // Live Total Paid + Still Remaining strip
            val isOverpaying = totalNow > maxPayable
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isOverpaying -> MyCrewColors.semantic.dangerContainer
                    totalNow > 0L && stillRemaining == 0L -> MyCrewColors.semantic.successContainer
                    else -> MyCrewColors.semantic.warningContainer.copy(alpha = 0.7f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.totalPaidNow, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = IndianCurrency.formatRupees(totalNow),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.testTag("settle_total_paid_preview")
                        )
                    }
                    Text(
                        text = when {
                            isOverpaying -> s.paymentExceedsError
                            totalNow > 0L && stillRemaining == 0L -> s.statusFullyPaid
                            else -> "${IndianCurrency.formatRupees(stillRemaining.coerceAtLeast(0L))} ${s.stillRemaining}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            isOverpaying -> MyCrewColors.semantic.danger
                            totalNow > 0L && stillRemaining == 0L -> MyCrewColors.semantic.success
                            else -> MyCrewColors.semantic.warning
                        },
                        modifier = Modifier.testTag("settle_remaining_preview")
                    )
                }
            }

            DateInputField(
                value = dateText,
                onValueChange = {
                    dateText = it
                    formError = null
                },
                label = s.paymentDateLabel,
                isError = dateText.isNotBlank() && !DateUtils.isValidDateOrBlank(dateText),
                testTag = "settle_date_input"
            )

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it.take(180) },
                label = { Text(s.paymentNotesLabel) },
                placeholder = { Text(s.paymentNotesPlaceholder) },
                minLines = 2,
                maxLines = 3,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settle_notes_input")
            )

            formError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        beep()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                ) {
                    Text(s.cancel)
                }
                Button(
                    enabled = !isSaving && totalNow > 0L && totalNow <= maxPayable,
                    onClick = {
                        if (totalNow <= 0L) {
                            formError = s.paymentZeroError
                            return@Button
                        }
                        if (totalNow > maxPayable) {
                            formError = s.paymentExceedsError
                            return@Button
                        }
                        if (dateText.isBlank() || !DateUtils.isValidDateOrBlank(dateText)) {
                            formError = "Enter a valid DD/MM/YYYY date."
                            return@Button
                        }
                        beep()
                        onConfirmPayment(
                            editingPayment?.transactionId,
                            summary.crew.crewId,
                            dateText.trim(),
                            upiVal,
                            cashVal,
                            bankVal,
                            notesText.trim().takeIf { it.isNotEmpty() }
                        ) { err -> formError = err }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.45f)
                        .heightIn(min = 50.dp)
                        .testTag("settle_confirm_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (editingPayment == null) s.confirmPayment else s.updatePayment)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SettlementSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
