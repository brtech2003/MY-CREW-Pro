package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WordsLanguage
import com.example.domain.IndianCurrency
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.CrewAvatar
import com.example.ui.components.StitchBackButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDetailScreen(
    uiState: MyCrewUiState,
    recordId: Long,
    onEdit: (Long) -> Unit,
    onDeleteConfirmed: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    val detail = uiState.recordById(recordId)
    val crewMap = remember(uiState.crew) { uiState.crew.associateBy { it.crewId } }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (showDeleteConfirm) showDeleteConfirm = false else onNavigateBack()
    }

    val isTelugu = s.languageCode == WordsLanguage.TELUGU

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = if (isTelugu) "రికార్డు వివరాలు" else "RECORD DETAILS",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (detail != null) {
                                val padded = detail.record.recordNumber.toString().padStart(3, '0')
                                val recTag = if (isTelugu) "రికార్డు #$padded" else "RECORD #$padded"
                                Text(
                                    text = "$recTag • ${detail.record.date ?: s.noDate}",
                                    style = MonoCodeStyle.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); onNavigateBack() },
                            testTag = "record_detail_back_button"
                        )
                    },
                    actions = {
                        if (detail != null) {
                            Surface(
                                onClick = { beep(); onEdit(detail.record.recordId) },
                                shape = RoundedCornerShape(12.dp),
                                color = semantics.primaryTint,
                                modifier = Modifier
                                    .size(48.dp)
                                    .padding(4.dp)
                                    .testTag("record_detail_edit_button")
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
                            Surface(
                                onClick = { beep(); showDeleteConfirm = true },
                                shape = RoundedCornerShape(12.dp),
                                color = semantics.dangerContainer,
                                modifier = Modifier
                                    .size(48.dp)
                                    .padding(4.dp)
                                    .testTag("record_detail_delete_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = s.delete,
                                        tint = semantics.danger,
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
        if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(s.recordNotFound)
            }
            return@Scaffold
        }

        val r = detail.record
        val att = detail.attendance.sortedBy { it.serialNumber }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("record_detail_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Deep Navy Hero Full Amount Card (matching Stitch record_details mockup)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.fullAmountTotal.removeSuffix(" TOTAL").uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.7.sp),
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = IndianCurrency.formatRupees(r.fullAmount),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // White Financial Breakdown Card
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
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isTelugu) "ఆర్థిక వివరాలు" else "Financial Breakdown",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        DetailRow(
                            if (isTelugu) "యజమాని వాటా" else "OWNER AMOUNT",
                            IndianCurrency.formatRupees(r.ownerAmount),
                            valueColor = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = semantics.cardBorder)
                        DetailRow(
                            if (isTelugu) "ఒక్కొక్క సిబ్బంది వాటా" else "EACH CREW AMOUNT",
                            IndianCurrency.formatRupees(r.eachCrewAmount),
                            valueColor = MaterialTheme.colorScheme.secondary
                        )
                        HorizontalDivider(color = semantics.cardBorder)
                        DetailRow(
                            if (isTelugu) "సావుకారి లాభం" else "SAVUKARI LABHAM",
                            IndianCurrency.formatRupees(r.savukariLabham),
                            valueColor = semantics.success
                        )
                        HorizontalDivider(color = semantics.cardBorder)
                        DetailRow(
                            if (isTelugu) "మిగిలిన మొత్తం (మిగిలి)" else "REMAINING (MIGLI)",
                            r.remainingMigli?.let { IndianCurrency.formatRupees(it) } ?: "—",
                            valueColor = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = semantics.cardBorder)
                        DetailRow(
                            if (isTelugu) "ఖర్చు (ఖర్చు)" else "EXPANSION (KHARCHU)",
                            r.expansionKharchu?.let { IndianCurrency.formatRupees(it) } ?: "—",
                            valueColor = semantics.warning
                        )
                        HorizontalDivider(color = semantics.cardBorder)
                        DetailRow(
                            label = if (isTelugu) "యజమాని + సావుకారి లాభం" else "OWNER + SAHUKARI LABHAM",
                            value = IndianCurrency.formatRupees(r.ownerAmount + r.savukariLabham),
                            valueColor = MaterialTheme.colorScheme.primary,
                            highlight = true
                        )
                        HorizontalDivider(color = semantics.cardBorder)
                        DetailRow(
                            label = "${s.totalCrewAllocation.uppercase()} (${att.size} × ${IndianCurrency.formatRupees(r.eachCrewAmount)})",
                            value = IndianCurrency.formatRupees(detail.totalCrewAllocation),
                            valueColor = semantics.success,
                            highlight = true
                        )
                    }
                }
            }

            // Attended Crew Members Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.attendingCrewMembers.uppercase(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = semantics.primaryTint
                            ) {
                                Text(
                                    text = "${att.size} ${s.crewCountLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        att.forEach { entry ->
                            val crewMember = crewMap[entry.crewId]
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, semantics.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${entry.serialNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                        }
                                    }
                                    CrewAvatar(
                                        fullName = crewMember?.fullName ?: entry.crewNameSnapshot,
                                        photoPath = crewMember?.profilePhoto,
                                        size = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.crewNameSnapshot,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (crewMember?.isArchived == true) {
                                            Text(
                                                text = s.statusArchived,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = semantics.warning
                                            )
                                        }
                                    }
                                    Text(
                                        text = IndianCurrency.formatRupees(entry.allocatedIncome),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = semantics.success
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.deleteRecordTitle) },
            text = { Text(s.deleteRecordMessage) },
            dismissButton = {
                TextButton(onClick = { beep(); showDeleteConfirm = false }) { Text(s.cancel) }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = semantics.danger),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        beep()
                        showDeleteConfirm = false
                        onDeleteConfirmed(recordId)
                    },
                    modifier = Modifier.testTag("confirm_delete_record_button")
                ) {
                    Text(s.delete)
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (highlight) {
                MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
    }
}
