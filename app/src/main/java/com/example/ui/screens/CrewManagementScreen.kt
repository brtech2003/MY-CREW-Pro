package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CrewEntity
import com.example.data.local.WordsLanguage
import com.example.domain.CrewBalanceStatus
import com.example.domain.CrewFinancialSummary
import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.AddEditCrewDialog
import com.example.ui.components.CrewAvatar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StitchIconTile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors

@Composable
fun CrewManagementScreen(
    uiState: MyCrewUiState,
    isSaving: Boolean,
    onSaveCrew: (
        crewId: Long?,
        fullName: String,
        mobileNumber: String?,
        photoPath: String?,
        onSuccess: (Long) -> Unit,
        onDuplicate: (String) -> Unit
    ) -> Unit,
    onAttemptDeleteCrew: (
        crewId: Long,
        onHasHistory: (attendanceCount: Int, advanceCount: Int, paymentCount: Int) -> Unit,
        onDeleted: () -> Unit
    ) -> Unit,
    onArchiveCrew: (Long, Boolean) -> Unit,
    onOpenCrewDetail: (Long) -> Unit,
    onRecordAdvance: (Long?) -> Unit,
    onOpenAllCrewList: () -> Unit = {},
    onOpenAdvanceCrewList: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    var showArchived by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var dialogCrewTarget by remember { mutableStateOf<CrewEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    var pendingDeleteCrew by remember { mutableStateOf<CrewFinancialSummary?>(null) }
    var pendingArchiveCrew by remember { mutableStateOf<Pair<CrewFinancialSummary, Triple<Int, Int, Int>>?>(null) }

    val baseList = if (showArchived) uiState.archivedCrewSummaries else uiState.activeCrewSummaries
    val normalizedQuery = searchQuery.trim().lowercase()
    val displayed = remember(baseList, normalizedQuery) {
        if (normalizedQuery.isEmpty()) baseList
        else baseList.filter { item ->
            item.crew.fullName.lowercase().contains(normalizedQuery) ||
                item.crew.mobileNumber.orEmpty().contains(normalizedQuery)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("crew_management_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stitch Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = s.crewManagementTitle.uppercase(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.2.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${uiState.dashboard.activeCrewCount} ${s.activeLabel} • ${uiState.dashboard.archivedCrewCount} ${s.archivedLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2 Compact Summary Cards (matching Stitch crew_management mockup)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CrewHeaderStatCard(
                        title = s.totalCrew,
                        value = uiState.dashboard.totalCrewCount.toString(),
                        icon = Icons.Filled.Groups,
                        iconTint = semantics.infoIconTint,
                        iconContainer = semantics.infoContainer,
                        onClick = { beep(); onOpenAllCrewList() },
                        testTag = "crew_summary_total_crew_card",
                        modifier = Modifier.weight(1f)
                    )
                    CrewHeaderStatCard(
                        title = s.totalAdvance,
                        value = IndianCurrency.formatRupees(uiState.dashboard.totalAdvance),
                        icon = Icons.Outlined.Payments,
                        iconTint = semantics.warning,
                        iconContainer = semantics.warningContainer,
                        onClick = { beep(); onOpenAdvanceCrewList() },
                        testTag = "crew_summary_total_advance_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Clean Stitch Search Box (client-side UI filter only)
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (s.languageCode == WordsLanguage.TELUGU) {
                                "పేరుతో సిబ్బందిని వెతకండి..."
                            } else {
                                "Search crew by name..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = semantics.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .testTag("crew_search_input")
                )
            }

            if (uiState.archivedCrewSummaries.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !showArchived,
                            onClick = { beep(); showArchived = false },
                            label = { Text("${s.activeLabel} (${uiState.activeCrewSummaries.size})") },
                            modifier = Modifier.testTag("crew_filter_active")
                        )
                        FilterChip(
                            selected = showArchived,
                            onClick = { beep(); showArchived = true },
                            label = { Text("${s.archivedLabel} (${uiState.archivedCrewSummaries.size})") },
                            modifier = Modifier.testTag("crew_filter_archived")
                        )
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Groups,
                        title = if (normalizedQuery.isNotEmpty()) {
                            if (s.languageCode == WordsLanguage.TELUGU) "ఫలితాలు లేవు" else "No matching crew"
                        } else if (showArchived) s.noArchivedCrewTitle else s.noActiveCrewTitle,
                        subtitle = if (normalizedQuery.isNotEmpty()) {
                            if (s.languageCode == WordsLanguage.TELUGU) "వేరే పేరుతో వెతకండి" else "Try searching with a different name or phone."
                        } else if (showArchived) s.noArchivedCrewSubtitle else s.noActiveCrewSubtitle,
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            } else {
                items(displayed, key = { it.crew.crewId }) { summary ->
                    CrewProfileCard(
                        summary = summary,
                        onOpenDetail = { beep(); onOpenCrewDetail(summary.crew.crewId) },
                        onEdit = {
                            beep()
                            dialogCrewTarget = summary.crew
                            showAddDialog = true
                        },
                        onCall = {
                            beep()
                            val dial = DateUtils.sanitizePhoneForDial(summary.crew.mobileNumber)
                            if (dial != null) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dial"))
                                    )
                                }
                            }
                        },
                        onDeleteOrArchive = {
                            beep()
                            if (summary.crew.isArchived) {
                                onArchiveCrew(summary.crew.crewId, false)
                            } else {
                                onAttemptDeleteCrew(
                                    summary.crew.crewId,
                                    { att, adv, pay ->
                                        pendingArchiveCrew = summary to Triple(att, adv, pay)
                                    },
                                    { }
                                )
                            }
                        },
                        onRequestPermanentDeleteConfirm = {
                            beep()
                            pendingDeleteCrew = summary
                        },
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(6.dp)) }
        }

        // Bottom action bar matching Stitch crew_management mockup
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                HorizontalDivider(thickness = 1.dp, color = semantics.cardBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            beep()
                            dialogCrewTarget = null
                            showAddDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("crew_add_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.addCrew.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = {
                            beep()
                            onRecordAdvance(null)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1.05f)
                            .heightIn(min = 50.dp)
                            .testTag("crew_record_advance_button")
                    ) {
                        Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.recordAdvance.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditCrewDialog(
            existingCrew = dialogCrewTarget,
            isSaving = isSaving,
            onSave = { crewId, fullName, mobileNumber, photoPath, onDuplicate ->
                beep()
                onSaveCrew(
                    crewId,
                    fullName,
                    mobileNumber,
                    photoPath,
                    { showAddDialog = false },
                    onDuplicate
                )
            },
            onDismiss = { showAddDialog = false }
        )
    }

    pendingDeleteCrew?.let { summary ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCrew = null },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.deleteCrewTitle) },
            text = { Text("\"${summary.crew.fullName}\"") },
            dismissButton = { TextButton(onClick = { pendingDeleteCrew = null }) { Text(s.cancel) } },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = semantics.danger),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        beep()
                        val targetId = summary.crew.crewId
                        pendingDeleteCrew = null
                        onAttemptDeleteCrew(
                            targetId,
                            { att, adv, pay -> pendingArchiveCrew = summary to Triple(att, adv, pay) },
                            { }
                        )
                    },
                    modifier = Modifier.testTag("confirm_delete_crew_button")
                ) {
                    Text(s.delete)
                }
            }
        )
    }

    pendingArchiveCrew?.let { (summary, counts) ->
        AlertDialog(
            onDismissRequest = { pendingArchiveCrew = null },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.historyProtectedTitle) },
            text = {
                Text(
                    "\"${summary.crew.fullName}\" (${counts.first} ${s.tripsLabel}, ${counts.second} ${s.advanceLabel}, ${counts.third} ${s.paidLabel})"
                )
            },
            dismissButton = { TextButton(onClick = { pendingArchiveCrew = null }) { Text(s.cancel) } },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        beep()
                        onArchiveCrew(summary.crew.crewId, true)
                        pendingArchiveCrew = null
                    },
                    modifier = Modifier.testTag("confirm_archive_crew_button")
                ) {
                    Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.archiveProfile)
                }
            }
        )
    }
}

@Composable
private fun CrewHeaderStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconContainer: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val semantics = MyCrewColors.semantic
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantics.cardBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StitchIconTile(
                icon = icon,
                tint = iconTint,
                containerColor = iconContainer,
                size = 42.dp,
                iconSize = 20.dp,
                cornerRadius = 10.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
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
}

@Composable
private fun CrewProfileCard(
    summary: CrewFinancialSummary,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onCall: () -> Unit,
    onDeleteOrArchive: () -> Unit,
    onRequestPermanentDeleteConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val semantics = MyCrewColors.semantic
    val crew = summary.crew
    val dialNumber = DateUtils.sanitizePhoneForDial(crew.mobileNumber)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("crew_card_${crew.crewId}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantics.cardBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Avatar + Name/Phone + Stitch tinted action tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CrewAvatar(fullName = crew.fullName, photoPath = crew.profilePhoto, size = 48.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = crew.fullName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = semantics.danger,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("crew_name_${crew.crewId}")
                        )
                        // PRD §5.4: Clear green check mark ONLY when remaining payable == 0 after actual full settlement payment (not advance alone)
                        if (summary.remainingPayable == 0L && summary.totalPaid > 0L) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = s.statusFullyPaid,
                                tint = semantics.success,
                                modifier = Modifier
                                    .size(18.dp)
                                    .testTag("crew_fully_paid_check_${crew.crewId}")
                            )
                        }
                    }
                    // PRD §5.3: Show trip count on EVERY crew profile card
                    Text(
                        text = "${summary.attendanceCount} ${s.tripsUpperLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("crew_trip_count_${crew.crewId}")
                    )
                    if (!crew.mobileNumber.isNullOrBlank()) {
                        Text(
                            text = crew.mobileNumber,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (crew.isArchived) {
                        Text(
                            text = s.statusArchived,
                            style = MaterialTheme.typography.labelSmall,
                            color = semantics.warning
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Surface(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp),
                        color = semantics.surfaceSubtle,
                        modifier = Modifier
                            .size(48.dp)
                            .padding(5.dp)
                            .testTag("crew_edit_${crew.crewId}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = s.edit,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (dialNumber != null) {
                        Surface(
                            onClick = onCall,
                            shape = RoundedCornerShape(10.dp),
                            color = semantics.primaryTint,
                            modifier = Modifier
                                .size(48.dp)
                                .padding(5.dp)
                                .testTag("crew_call_${crew.crewId}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Call",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            if (crew.isArchived || summary.hasFinancialHistory) onDeleteOrArchive()
                            else onRequestPermanentDeleteConfirm()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            crew.isArchived -> semantics.primaryTint
                            summary.hasFinancialHistory -> semantics.warningContainer
                            else -> semantics.dangerContainer
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .padding(5.dp)
                            .testTag("crew_delete_archive_${crew.crewId}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    crew.isArchived -> Icons.Outlined.Unarchive
                                    summary.hasFinancialHistory -> Icons.Outlined.Archive
                                    else -> Icons.Filled.Delete
                                },
                                contentDescription = s.delete,
                                tint = when {
                                    crew.isArchived -> MaterialTheme.colorScheme.primary
                                    summary.hasFinancialHistory -> semantics.warning
                                    else -> semantics.danger
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Tinted Financial Stat Boxes (matching Stitch crew_management mockup)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrewTintedStat(
                    label = s.earnedLabel,
                    value = IndianCurrency.formatRupees(summary.totalEarnedIncome),
                    labelColor = MaterialTheme.colorScheme.secondary,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    bg = semantics.primaryTint,
                    modifier = Modifier.weight(1f)
                )
                CrewTintedStat(
                    label = s.advanceLabel,
                    value = IndianCurrency.formatRupees(summary.totalAdvance),
                    labelColor = semantics.warning,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    bg = semantics.warningContainer,
                    modifier = Modifier.weight(1f)
                )
                when (summary.balanceStatus) {
                    CrewBalanceStatus.PENDING_PAYMENT, CrewBalanceStatus.PARTIALLY_PAID -> CrewTintedStat(
                        label = if (summary.balanceStatus == CrewBalanceStatus.PARTIALLY_PAID) s.statusPartiallyPaid else s.payableLabel,
                        value = IndianCurrency.formatRupees(summary.remainingPayable),
                        labelColor = semantics.success,
                        valueColor = semantics.success,
                        bg = semantics.successContainer,
                        modifier = Modifier.weight(1f)
                    )
                    CrewBalanceStatus.FULLY_PAID -> CrewTintedStat(
                        label = s.statusFullyPaid,
                        value = "₹0",
                        labelColor = semantics.success,
                        valueColor = semantics.success,
                        bg = semantics.successContainer,
                        modifier = Modifier.weight(1f)
                    )
                    CrewBalanceStatus.SETTLED -> CrewTintedStat(
                        label = s.balanceLabel,
                        value = s.statusSettled,
                        labelColor = semantics.success,
                        valueColor = semantics.success,
                        bg = semantics.successContainer,
                        modifier = Modifier.weight(1f)
                    )
                    CrewBalanceStatus.EXCESS_ADVANCE -> CrewTintedStat(
                        label = s.excessAdvanceLabel,
                        value = IndianCurrency.formatRupees(summary.excessAdvanceAmount),
                        labelColor = semantics.danger,
                        valueColor = semantics.danger,
                        bg = semantics.dangerContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (summary.totalPaid > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${s.paidLabel}: ${IndianCurrency.formatRupees(summary.totalPaid)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "${summary.attendanceCount} ${s.tripsLabel} • ${summary.advanceCount} ${s.advanceLabel} • ${summary.paymentCount} ${s.paidLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CrewTintedStat(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = labelColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
