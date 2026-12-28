package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RecordStatus
import com.example.data.local.WordsLanguage
import com.example.domain.IndianCurrency
import com.example.domain.RecordCalculator
import com.example.domain.RecordSortOption
import com.example.domain.RecordWithAttendance
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StitchIconTile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MyCrewColors

@Composable
fun RecordsScreen(
    uiState: MyCrewUiState,
    onNewRecord: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenRecordDetail: (Long) -> Unit,
    onResumeDraft: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val saved = uiState.savedRecords
    val drafts = uiState.draftRecords
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    var searchQuery by remember { mutableStateOf("") }
    var sortOptionName by rememberSaveable { mutableStateOf(RecordSortOption.LATEST_CREATED.name) }
    val sortOption = runCatching { RecordSortOption.valueOf(sortOptionName) }
        .getOrDefault(RecordSortOption.LATEST_CREATED)
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val normalizedQuery = searchQuery.trim().lowercase()

    fun sortLabel(option: RecordSortOption): String = when (option) {
        RecordSortOption.SERIAL_ASC -> s.sortSerialAsc
        RecordSortOption.LATEST_CREATED -> s.sortLatestCreated
        RecordSortOption.HIGH_AMOUNT -> s.sortHighAmount
        RecordSortOption.LOW_AMOUNT -> s.sortLowAmount
    }

    val filteredDrafts = remember(drafts, normalizedQuery) {
        if (normalizedQuery.isEmpty()) drafts
        else drafts.filter { item ->
            item.record.recordNumber.toString().contains(normalizedQuery) ||
                item.record.date.orEmpty().lowercase().contains(normalizedQuery) ||
                item.record.fullAmount.toString().contains(normalizedQuery)
        }
    }

    val filteredSaved = remember(saved, normalizedQuery, sortOption) {
        val searched = if (normalizedQuery.isEmpty()) saved
        else saved.filter { item ->
            item.record.recordNumber.toString().contains(normalizedQuery) ||
                item.record.recordNumber.toString().padStart(3, '0').contains(normalizedQuery) ||
                item.record.date.orEmpty().lowercase().contains(normalizedQuery) ||
                item.record.fullAmount.toString().contains(normalizedQuery) ||
                IndianCurrency.formatRupees(item.record.fullAmount).lowercase().contains(normalizedQuery)
        }
        RecordCalculator.sortRecords(searched, sortOption)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("records_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stitch Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                ) {
                    Text(
                        text = s.recordsTitle.uppercase(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.2.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.recordsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2 Compact Summary Cards (matching Stitch records mockup)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeaderStatPill(
                        title = s.totalRecords,
                        value = saved.size.toString(),
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    HeaderStatPill(
                        title = s.totalCrewMembers,
                        value = uiState.dashboard.totalCrewCount.toString(),
                        icon = Icons.Filled.Groups,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Top Record Calculator button (v1.2 PRD §3.1)
            item {
                OutlinedButton(
                    onClick = { beep(); onOpenCalculator() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = semantics.primaryTint,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .heightIn(min = 48.dp)
                        .testTag("records_calculator_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.recordCalculator,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Search Box + SORT BY control (v1.2 PRD §4)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (s.languageCode == WordsLanguage.TELUGU) {
                                    "రికార్డులను వెతకండి..."
                                } else {
                                    "Search records..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
                            .weight(1f)
                            .testTag("records_search_input")
                    )

                    Box {
                        OutlinedButton(
                            onClick = { beep(); sortMenuExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, semantics.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                            modifier = Modifier
                                .heightIn(min = 54.dp)
                                .testTag("records_sort_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = s.sortByLabel,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = s.sortByLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            listOf(
                                RecordSortOption.SERIAL_ASC,
                                RecordSortOption.LATEST_CREATED,
                                RecordSortOption.HIGH_AMOUNT,
                                RecordSortOption.LOW_AMOUNT
                            ).forEach { opt ->
                                val isSelected = sortOption == opt
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = sortLabel(opt),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        beep()
                                        sortOptionName = opt.name
                                        sortMenuExpanded = false
                                    },
                                    modifier = Modifier.testTag("records_sort_${opt.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Drafts Section (preserved from v1.1)
            if (filteredDrafts.isNotEmpty()) {
                item {
                    Text(
                        text = "${s.draftsSection} (${filteredDrafts.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantics.warning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(top = 4.dp)
                    )
                }
                items(filteredDrafts, key = { "draft_${it.record.recordId}" }) { item ->
                    RecordPreviewCard(
                        item = item,
                        onClick = { beep(); onResumeDraft(item.record.recordId) },
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            }

            if (saved.isNotEmpty() && filteredDrafts.isNotEmpty()) {
                item {
                    Text(
                        text = s.savedRecordsSection,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(top = 4.dp)
                    )
                }
            }

            if (saved.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = s.noRecordsTitle,
                        subtitle = s.noRecordsSubtitle,
                        modifier = Modifier.widthIn(max = 840.dp),
                        action = {
                            Button(
                                onClick = { beep(); onNewRecord() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.createFirstRecord)
                            }
                        }
                    )
                }
            } else if (filteredSaved.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Search,
                        title = if (s.languageCode == WordsLanguage.TELUGU) "ఫలితాలు లేవు" else "No matching records",
                        subtitle = if (s.languageCode == WordsLanguage.TELUGU) "వేరే తేదీ లేదా నంబర్ తో వెతకండి" else "Try searching by record number, date, or amount.",
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            } else {
                items(filteredSaved, key = { "rec_${it.record.recordId}" }) { item ->
                    RecordPreviewCard(
                        item = item,
                        onClick = { beep(); onOpenRecordDetail(item.record.recordId) },
                        modifier = Modifier.widthIn(max = 840.dp)
                    )
                }
            }
        }

        // Fixed prominent bottom-right NEW RECORD button matching Stitch records mockup
        Button(
            onClick = { beep(); onNewRecord() },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .heightIn(min = 50.dp)
                .testTag("records_new_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = s.newRecord.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeaderStatPill(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val semantics = MyCrewColors.semantic
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantics.cardBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StitchIconTile(
                icon = icon,
                tint = semantics.infoIconTint,
                containerColor = semantics.infoContainer,
                size = 42.dp,
                iconSize = 20.dp,
                cornerRadius = 10.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        lineHeight = 13.sp,
                        letterSpacing = 0.3.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun RecordPreviewCard(
    item: RecordWithAttendance,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val semantics = MyCrewColors.semantic
    val isDraft = item.record.status == RecordStatus.DRAFT
    val paddedNumber = item.record.recordNumber.toString().padStart(3, '0')
    val recLabel = if (s.languageCode == WordsLanguage.TELUGU) "రికార్డు #$paddedNumber" else "RECORD #$paddedNumber"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("record_card_${item.record.recordId}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isDraft) semantics.warningContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDraft) semantics.warning.copy(alpha = 0.45f) else semantics.cardBorder),
        shadowElevation = if (isDraft) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isDraft) {
                        Icon(
                            Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = semantics.warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Surface(shape = RoundedCornerShape(6.dp), color = semantics.warning) {
                            Text(
                                text = "DRAFT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = recLabel,
                            style = MonoCodeStyle,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = semantics.surfaceSubtle
                    ) {
                        Text(
                            text = item.record.date ?: s.noDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.fullAmountTotal.removeSuffix(" TOTAL").uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                    Text(
                        text = IndianCurrency.formatRupees(item.record.fullAmount),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${item.crewCount} ${s.crewCountLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
