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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.Payments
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CrewFinancialSummary
import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.ui.CrewSummaryListMode
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.CrewAvatar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StitchBackButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrewSummaryListScreen(
    uiState: MyCrewUiState,
    mode: CrewSummaryListMode,
    onEditCrew: (Long) -> Unit,
    onOpenCrewDetail: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    BackHandler { onNavigateBack() }

    val displayed = remember(uiState.crewSummaries, mode) {
        when (mode) {
            CrewSummaryListMode.ALL_CREW -> uiState.crewSummaries.distinctBy { it.crew.crewId }
            CrewSummaryListMode.WITH_ADVANCE -> uiState.crewSummaries
                .distinctBy { it.crew.crewId }
                .filter { it.totalAdvance != 0L }
                .sortedByDescending { it.totalAdvance }
        }
    }

    val title = if (mode == CrewSummaryListMode.ALL_CREW) s.allCrewListTitle else s.advanceCrewListTitle
    val subtitle = if (mode == CrewSummaryListMode.ALL_CREW) s.allCrewListSubtitle else s.advanceCrewListSubtitle
    val headerMetric = if (mode == CrewSummaryListMode.ALL_CREW) {
        "${displayed.size}"
    } else {
        IndianCurrency.formatRupees(displayed.sumOf { it.totalAdvance })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); onNavigateBack() },
                            testTag = "crew_summary_back_button"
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
                .testTag(
                    if (mode == CrewSummaryListMode.ALL_CREW) "all_crew_summary_screen"
                    else "advance_crew_summary_screen"
                ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 800.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (mode == CrewSummaryListMode.ALL_CREW) semantics.primaryTint else semantics.warningContainer,
                    border = BorderStroke(1.dp, semantics.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = (if (mode == CrewSummaryListMode.ALL_CREW) s.totalCrew else s.totalAdvance).uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (mode == CrewSummaryListMode.ALL_CREW) MaterialTheme.colorScheme.primary else semantics.warning
                        )
                        Text(
                            text = headerMetric,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = if (mode == CrewSummaryListMode.ALL_CREW) Icons.Filled.Groups else Icons.Outlined.Payments,
                        title = if (mode == CrewSummaryListMode.ALL_CREW) s.noActiveCrewTitle else s.noCrewWithAdvanceTitle,
                        subtitle = if (mode == CrewSummaryListMode.ALL_CREW) s.noActiveCrewSubtitle else s.noCrewWithAdvanceSubtitle,
                        modifier = Modifier.widthIn(max = 800.dp)
                    )
                }
            } else {
                items(displayed, key = { it.crew.crewId }) { summary ->
                    CompactCrewSummaryCard(
                        summary = summary,
                        mode = mode,
                        onCardClick = {
                            beep()
                            if (mode == CrewSummaryListMode.ALL_CREW) {
                                val dial = DateUtils.sanitizePhoneForDial(summary.crew.mobileNumber)
                                if (dial != null) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dial")))
                                    }
                                } else {
                                    onShowMessage(s.mobileUnavailableMsg)
                                }
                            } else {
                                onOpenCrewDetail(summary.crew.crewId)
                            }
                        },
                        onEditClick = {
                            beep()
                            onEditCrew(summary.crew.crewId)
                        },
                        modifier = Modifier.widthIn(max = 800.dp)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun CompactCrewSummaryCard(
    summary: CrewFinancialSummary,
    mode: CrewSummaryListMode,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val semantics = MyCrewColors.semantic
    val crew = summary.crew
    val dialNumber = DateUtils.sanitizePhoneForDial(crew.mobileNumber)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("crew_summary_card_${crew.crewId}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantics.cardBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CrewAvatar(fullName = crew.fullName, photoPath = crew.profilePhoto, size = 46.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = crew.fullName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = semantics.danger,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (!crew.mobileNumber.isNullOrBlank()) {
                        "${crew.mobileNumber} • ${summary.attendanceCount} ${s.tripsUpperLabel}"
                    } else {
                        "${summary.attendanceCount} ${s.tripsUpperLabel}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (mode == CrewSummaryListMode.WITH_ADVANCE) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = semantics.warningContainer
                ) {
                    Text(
                        text = IndianCurrency.formatRupees(summary.totalAdvance),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = semantics.warning,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            } else {
                if (dialNumber != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = semantics.primaryTint,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Dial",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    TextButton(onClick = onEditClick) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.editCrewAction, maxLines = 1)
                    }
                }
            }
        }
    }
}
