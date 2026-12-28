package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AdvanceTransactionEntity
import com.example.data.local.CrewPaymentTransactionEntity
import com.example.data.local.WordsLanguage
import com.example.domain.CrewBalanceStatus
import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.AddEditCrewDialog
import com.example.ui.components.CrewAvatar
import com.example.ui.components.SettlePaymentSheet
import com.example.ui.components.StitchBackButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrewDetailScreen(
    uiState: MyCrewUiState,
    crewId: Long,
    isSaving: Boolean,
    onSaveCrew: (
        crewId: Long?,
        fullName: String,
        mobileNumber: String?,
        photoPath: String?,
        onSuccess: (Long) -> Unit,
        onDuplicate: (String) -> Unit
    ) -> Unit,
    onOpenRecord: (Long) -> Unit,
    onAddAdvance: (Long) -> Unit,
    onEditAdvance: (crewId: Long, advanceId: Long) -> Unit,
    onDeleteAdvance: (Long) -> Unit,
    onSavePayment: (
        transactionId: Long?,
        crewId: Long,
        paymentDate: String,
        upiAmount: Long,
        cashAmount: Long,
        bankTransferAmount: Long,
        notes: String?,
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    val summary = uiState.crewSummaryById(crewId)
    val incomeHistory = remember(uiState.records, uiState.attendance, crewId) {
        uiState.incomeHistoryForCrew(crewId)
    }
    val advanceHistory = remember(uiState.advances, crewId) {
        uiState.advanceHistoryForCrew(crewId)
    }
    val paymentHistory = remember(uiState.payments, crewId) {
        uiState.paymentHistoryForCrew(crewId)
    }

    var showEditCrew by remember { mutableStateOf(false) }
    var advanceToDelete by remember { mutableStateOf<AdvanceTransactionEntity?>(null) }
    var showSettleSheet by remember { mutableStateOf(false) }
    var editingPayment by remember { mutableStateOf<CrewPaymentTransactionEntity?>(null) }
    var paymentToDelete by remember { mutableStateOf<CrewPaymentTransactionEntity?>(null) }

    BackHandler(enabled = true) {
        when {
            showSettleSheet -> showSettleSheet = false
            showEditCrew -> showEditCrew = false
            advanceToDelete != null -> advanceToDelete = null
            paymentToDelete != null -> paymentToDelete = null
            else -> onNavigateBack()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (s.languageCode == WordsLanguage.TELUGU) "సిబ్బంది వివరాలు" else "CREW DETAILS",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); onNavigateBack() },
                            testTag = "crew_detail_back_button"
                        )
                    },
                    actions = {
                        if (summary != null) {
                            Surface(
                                onClick = { beep(); showEditCrew = true },
                                shape = RoundedCornerShape(12.dp),
                                color = semantics.primaryTint,
                                modifier = Modifier
                                    .size(48.dp)
                                    .padding(4.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = s.edit,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                HorizontalDivider(thickness = 1.dp, color = semantics.cardBorder)
            }
        }
    ) { innerPadding ->
        if (summary == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(s.noActiveCrewTitle)
            }
            return@Scaffold
        }

        val dial = DateUtils.sanitizePhoneForDial(summary.crew.mobileNumber)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("crew_detail_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Header Card (matching Stitch crew_details mockup)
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CrewAvatar(
                            fullName = summary.crew.fullName,
                            photoPath = summary.crew.profilePhoto,
                            size = 66.dp,
                            borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
                            borderWidth = 2.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = summary.crew.fullName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!summary.crew.mobileNumber.isNullOrBlank()) {
                                Text(
                                    text = summary.crew.mobileNumber,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (dial != null) {
                            Surface(
                                onClick = {
                                    beep()
                                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dial"))) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Call",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Stacked Stitch Financial Summary Cards
            item {
                DetailMetricCard(
                    label = s.totalEarnedIncome.uppercase(),
                    value = IndianCurrency.formatRupees(summary.totalEarnedIncome),
                    labelColor = MaterialTheme.colorScheme.secondary,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = semantics.cardBorder,
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }
            item {
                DetailMetricCard(
                    label = s.totalAdvance.uppercase(),
                    value = IndianCurrency.formatRupees(summary.totalAdvance),
                    labelColor = semantics.warning,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = semantics.cardBorder,
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }
            if (summary.totalPaid > 0L) {
                item {
                    DetailMetricCard(
                        label = s.paidLabel.uppercase(),
                        value = IndianCurrency.formatRupees(summary.totalPaid),
                        labelColor = MaterialTheme.colorScheme.primary,
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = semantics.cardBorder,
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            // Highlighted Remaining Payable Card WITH SETTLE PAYMENT button
            item {
                when (summary.balanceStatus) {
                    CrewBalanceStatus.PENDING_PAYMENT, CrewBalanceStatus.PARTIALLY_PAID -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = semantics.successContainer,
                            border = BorderStroke(1.dp, semantics.success.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = s.remainingPayable.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = semantics.onSuccessContainer
                                    )
                                    Text(
                                        text = IndianCurrency.formatRupees(summary.remainingPayable),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = semantics.onSuccessContainer,
                                        modifier = Modifier.testTag("crew_detail_remaining_payable")
                                    )
                                    Text(
                                        text = if (summary.balanceStatus == CrewBalanceStatus.PARTIALLY_PAID) s.statusPartiallyPaid else s.statusPending,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = semantics.success
                                    )
                                }
                                Button(
                                    onClick = {
                                        beep()
                                        editingPayment = null
                                        showSettleSheet = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("crew_detail_settle_button")
                                ) {
                                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.settlePayment)
                                }
                            }
                        }
                    }
                    CrewBalanceStatus.FULLY_PAID -> Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = semantics.successContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = semantics.success)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${s.statusFullyPaid} • ₹0",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = semantics.success,
                                modifier = Modifier.testTag("crew_detail_status_paid")
                            )
                        }
                    }
                    CrewBalanceStatus.SETTLED -> DetailMetricCard(
                        label = s.balanceLabel.uppercase(),
                        value = "${s.statusSettled} (₹0)",
                        labelColor = semantics.success,
                        valueColor = semantics.onSuccessContainer,
                        containerColor = semantics.successContainer,
                        borderColor = semantics.success.copy(alpha = 0.2f),
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                    CrewBalanceStatus.EXCESS_ADVANCE -> DetailMetricCard(
                        label = s.excessAdvanceLabel.uppercase(),
                        value = IndianCurrency.formatRupees(summary.excessAdvanceAmount),
                        labelColor = semantics.danger,
                        valueColor = semantics.danger,
                        containerColor = semantics.dangerContainer,
                        borderColor = semantics.danger.copy(alpha = 0.25f),
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            // Record Advance Button
            item {
                FilledTonalButton(
                    onClick = { beep(); onAddAdvance(crewId) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = semantics.primaryTint,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .heightIn(min = 48.dp)
                        .testTag("crew_detail_add_advance_button")
                ) {
                    Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.recordAdvance.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // PAYMENT HISTORY SECTION (v1.1 preserved)
            item {
                Text(
                    text = "${s.paymentHistory.uppercase()} (${paymentHistory.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(top = 8.dp)
                )
            }

            if (paymentHistory.isEmpty()) {
                item {
                    Text(
                        text = s.noPaymentHistory,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                    )
                }
            } else {
                itemsIndexed(paymentHistory, key = { _, p -> "pay_${p.transactionId}" }) { idx, pay ->
                    val displayNumber = (paymentHistory.size - idx).toString().padStart(3, '0')
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantics.success.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${s.paymentPrefix}$displayNumber • ${pay.paymentDate}",
                                        style = MonoCodeStyle.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = IndianCurrency.formatRupees(pay.totalPaid),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = semantics.success
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            beep()
                                            editingPayment = pay
                                            showSettleSheet = true
                                        },
                                        modifier = Modifier.testTag("payment_edit_${pay.transactionId}")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = s.edit, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(
                                        onClick = { beep(); paymentToDelete = pay },
                                        modifier = Modifier.testTag("payment_delete_${pay.transactionId}")
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = s.delete, tint = semantics.danger, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (pay.upiAmount > 0L) MethodChip(Icons.Filled.QrCode2, "UPI ${IndianCurrency.formatRupees(pay.upiAmount)}")
                                if (pay.cashAmount > 0L) MethodChip(Icons.Filled.Payments, "Cash ${IndianCurrency.formatRupees(pay.cashAmount)}")
                                if (pay.bankTransferAmount > 0L) MethodChip(Icons.Filled.AccountBalance, "Bank ${IndianCurrency.formatRupees(pay.bankTransferAmount)}")
                            }
                            if (!pay.notes.isNullOrBlank()) {
                                Text(text = pay.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // INCOME HISTORY (matching Stitch crew_details rows)
            item {
                Text(
                    text = "${s.tripIncomeHistory.uppercase()} (${incomeHistory.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(top = 8.dp)
                )
            }

            if (incomeHistory.isEmpty()) {
                item {
                    Text(
                        text = s.noIncomeHistory,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                    )
                }
            } else {
                items(incomeHistory, key = { "inc_${it.attendanceId}" }) { inc ->
                    val paddedNum = inc.recordNumber.toString().padStart(3, '0')
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .clickable { beep(); onOpenRecord(inc.recordId) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantics.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "RECORD #$paddedNum",
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = inc.recordDate ?: s.noDate,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = IndianCurrency.formatRupees(inc.allocatedIncome),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = semantics.success
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ADVANCE HISTORY
            item {
                Text(
                    text = "${s.advanceHistory.uppercase()} (${advanceHistory.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(top = 8.dp)
                )
            }

            if (advanceHistory.isEmpty()) {
                item {
                    Text(
                        text = s.noAdvanceHistory,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                    )
                }
            } else {
                items(advanceHistory, key = { "adv_${it.advanceId}" }) { adv ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantics.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = IndianCurrency.formatRupees(adv.amount),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = semantics.danger
                                )
                                Text(
                                    text = adv.date + (adv.notes?.let { " • $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { beep(); onEditAdvance(crewId, adv.advanceId) },
                                modifier = Modifier.testTag("advance_edit_${adv.advanceId}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = s.edit, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(19.dp))
                            }
                            IconButton(
                                onClick = { beep(); advanceToDelete = adv },
                                modifier = Modifier.testTag("advance_delete_${adv.advanceId}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = s.delete, tint = semantics.danger, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showSettleSheet && summary != null) {
        SettlePaymentSheet(
            summary = summary,
            editingPayment = editingPayment,
            isSaving = isSaving,
            onConfirmPayment = { txId, cId, date, upi, cash, bank, notes, onError ->
                onSavePayment(
                    txId, cId, date, upi, cash, bank, notes,
                    { showSettleSheet = false; editingPayment = null },
                    onError
                )
            },
            onDismiss = { showSettleSheet = false; editingPayment = null }
        )
    }

    if (showEditCrew && summary != null) {
        AddEditCrewDialog(
            existingCrew = summary.crew,
            isSaving = isSaving,
            onSave = { id, fullName, mobile, photo, onDuplicate ->
                onSaveCrew(id, fullName, mobile, photo, { showEditCrew = false }, onDuplicate)
            },
            onDismiss = { showEditCrew = false }
        )
    }

    advanceToDelete?.let { adv ->
        AlertDialog(
            onDismissRequest = { advanceToDelete = null },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.deleteAdvanceTitle) },
            text = { Text("${IndianCurrency.formatRupees(adv.amount)} • ${adv.date}") },
            dismissButton = { TextButton(onClick = { advanceToDelete = null }) { Text(s.cancel) } },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = semantics.danger),
                    shape = RoundedCornerShape(12.dp),
                    onClick = { beep(); onDeleteAdvance(adv.advanceId); advanceToDelete = null },
                    modifier = Modifier.testTag("confirm_delete_advance_button")
                ) { Text(s.delete) }
            }
        )
    }

    paymentToDelete?.let { pay ->
        AlertDialog(
            onDismissRequest = { paymentToDelete = null },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.deletePaymentTitle) },
            text = { Text(s.deletePaymentMessage) },
            dismissButton = { TextButton(onClick = { paymentToDelete = null }) { Text(s.cancel) } },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = semantics.danger),
                    shape = RoundedCornerShape(12.dp),
                    onClick = { beep(); onDeletePayment(pay.transactionId); paymentToDelete = null },
                    modifier = Modifier.testTag("confirm_delete_payment_button")
                ) { Text(s.delete) }
            }
        )
    }
}

@Composable
private fun DetailMetricCard(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = labelColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor
            )
        }
    }
}

@Composable
private fun MethodChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MyCrewColors.semantic.primaryTint
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
