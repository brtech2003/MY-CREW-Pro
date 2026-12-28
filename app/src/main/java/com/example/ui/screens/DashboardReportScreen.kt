package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WordsLanguage
import com.example.domain.DashboardReportItem
import com.example.domain.DashboardReportType
import com.example.domain.IndianCurrency
import com.example.domain.RecordCalculator
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StitchBackButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardReportScreen(
    uiState: MyCrewUiState,
    reportType: DashboardReportType,
    onNavigateBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    BackHandler { onNavigateBack() }

    val reportData = remember(uiState.savedRecords, reportType) {
        RecordCalculator.buildDashboardReport(reportType, uiState.savedRecords)
    }

    val title = when (reportType) {
        DashboardReportType.SAHUKARI_LABHAM -> s.reportSahukariTitle
        DashboardReportType.OWNER_AMOUNT -> s.reportOwnerTitle
        DashboardReportType.TOTAL_CREW_INCOME -> s.reportCrewIncomeTitle
        DashboardReportType.REMAINING_MIGLI -> s.reportRemainingTitle
    }
    val accentBg = when (reportType) {
        DashboardReportType.SAHUKARI_LABHAM -> semantics.successContainer
        DashboardReportType.OWNER_AMOUNT -> semantics.infoContainer
        DashboardReportType.TOTAL_CREW_INCOME -> semantics.primaryTint
        DashboardReportType.REMAINING_MIGLI -> semantics.successContainer
    }
    val accentText = when (reportType) {
        DashboardReportType.SAHUKARI_LABHAM -> semantics.success
        DashboardReportType.OWNER_AMOUNT -> semantics.infoIconTint
        DashboardReportType.TOTAL_CREW_INCOME -> MaterialTheme.colorScheme.primary
        DashboardReportType.REMAINING_MIGLI -> semantics.success
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); onNavigateBack() },
                            testTag = "report_back_button"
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
                .testTag("dashboard_report_${reportType.name.lowercase()}"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Overall Category Total Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = accentBg,
                    border = BorderStroke(1.dp, accentText.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.reportTotalPrefix} • ${title.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = accentText,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${reportData.items.size} ${s.reportRecordsCountSuffix}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentText
                            )
                        }
                        Text(
                            text = IndianCurrency.formatRupees(reportData.totalAmount),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("report_total_value")
                        )
                    }
                }
            }

            if (reportData.items.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = s.reportEmptyTitle,
                        subtitle = s.reportEmptySubtitle,
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            } else {
                items(reportData.items, key = { it.record.record.recordId }) { item ->
                    DashboardReportRecordCard(
                        item = item,
                        reportType = reportType,
                        accentColor = accentText,
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun DashboardReportRecordCard(
    item: DashboardReportItem,
    reportType: DashboardReportType,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val semantics = MyCrewColors.semantic
    val rec = item.record.record
    val paddedNumber = rec.recordNumber.toString().padStart(3, '0')
    val recLabel = if (s.languageCode == WordsLanguage.TELUGU) "రికార్డు #$paddedNumber" else "RECORD #$paddedNumber"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("report_record_card_${rec.recordId}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantics.cardBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = recLabel,
                        style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (!rec.date.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = semantics.surfaceSubtle
                        ) {
                            Text(
                                text = rec.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = IndianCurrency.formatRupees(item.categoryAmount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accentColor
                )
            }

            HorizontalDivider(color = semantics.cardBorder)

            ReportDetailRow(s.fullAmountInputLabel, IndianCurrency.formatRupees(rec.fullAmount))
            ReportDetailRow(s.totalCrewInputLabel, "${item.record.crewCount}")

            when (reportType) {
                DashboardReportType.SAHUKARI_LABHAM -> {
                    item.historicalSahukariPercent?.let { pct ->
                        ReportDetailRow(s.reportSahukariPercentLabel, RecordCalculator.formatPercent(pct))
                    }
                    ReportDetailRow(s.savukariLabhamReq.removeSuffix(" *"), IndianCurrency.formatRupees(rec.savukariLabham), highlight = true)
                    ReportDetailRow(s.ownerAmountReq.removeSuffix(" *"), IndianCurrency.formatRupees(rec.ownerAmount))
                    ReportDetailRow(s.eachCrewIncomeLabel, IndianCurrency.formatRupees(rec.eachCrewAmount))
                }
                DashboardReportType.OWNER_AMOUNT -> {
                    ReportDetailRow(s.savukariLabhamReq.removeSuffix(" *"), IndianCurrency.formatRupees(rec.savukariLabham))
                    ReportDetailRow(s.ownerAmountReq.removeSuffix(" *"), IndianCurrency.formatRupees(rec.ownerAmount), highlight = true)
                    ReportDetailRow(s.eachCrewIncomeLabel, IndianCurrency.formatRupees(rec.eachCrewAmount))
                }
                DashboardReportType.TOTAL_CREW_INCOME -> {
                    ReportDetailRow(s.eachCrewIncomeLabel, IndianCurrency.formatRupees(rec.eachCrewAmount))
                    ReportDetailRow(s.totalCrewShareLabel, IndianCurrency.formatRupees(item.record.totalCrewAllocation), highlight = true)
                    if (item.record.attendance.isNotEmpty()) {
                        HorizontalDivider(color = semantics.cardBorder)
                        Text(
                            text = s.reportAttendingCrewLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        item.record.attendance.forEach { att ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${att.serialNumber}. ${att.crewNameSnapshot}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = IndianCurrency.formatRupees(att.allocatedIncome),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                DashboardReportType.REMAINING_MIGLI -> {
                    ReportDetailRow(s.eachCrewIncomeLabel, IndianCurrency.formatRupees(rec.eachCrewAmount))
                    ReportDetailRow(
                        s.remainingMigliOpt.removeSuffix(" (Optional)").removeSuffix(" (ఐచ్ఛికం)"),
                        IndianCurrency.formatRupees(rec.remainingMigli ?: 0L),
                        highlight = true
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportDetailRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
