package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.WordsLanguage
import com.example.domain.DashboardReportType
import com.example.domain.IndianCurrency
import com.example.ui.LocalBeepPlayer
import com.example.ui.MyCrewUiState
import com.example.ui.components.AmountWordsText
import com.example.ui.components.OfflineStatusBadge
import com.example.ui.components.StitchIconTile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors
import com.example.ui.theme.OceanBright
import com.example.ui.theme.OceanDeep

private data class SummaryMetric(
    val key: String,
    val title: String,
    val valueText: String,
    val amountForWords: Long?,
    val subtitle: String? = null,
    val icon: ImageVector,
    val iconTint: Color,
    val iconContainer: Color,
    val isHighlighted: Boolean = false,
    val reportType: DashboardReportType? = null
)

@Composable
fun DashboardScreen(
    uiState: MyCrewUiState,
    onNewRecord: () -> Unit,
    onRecordAdvance: () -> Unit,
    onAddCrew: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenReport: (DashboardReportType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dash = uiState.dashboard
    val settings = uiState.settings
    val showWords = settings.inWordsEnabled
    val lang = settings.inWordsLanguage
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    val metrics = buildList {
        add(
            SummaryMetric(
                key = "owner_total",
                title = s.ownerAmountTotal,
                valueText = IndianCurrency.formatRupees(dash.ownerAmountTotal),
                amountForWords = dash.ownerAmountTotal,
                icon = Icons.Outlined.AccountBalanceWallet,
                iconTint = semantics.infoIconTint,
                iconContainer = semantics.infoContainer,
                reportType = DashboardReportType.OWNER_AMOUNT
            )
        )
        add(
            SummaryMetric(
                key = "each_crew_total",
                title = s.eachCrewAmountTotal,
                valueText = IndianCurrency.formatRupees(dash.eachCrewAmountTotal),
                amountForWords = dash.eachCrewAmountTotal,
                icon = Icons.Filled.Groups,
                iconTint = semantics.infoIconTint,
                iconContainer = semantics.infoContainer,
                reportType = DashboardReportType.TOTAL_CREW_INCOME
            )
        )
        add(
            SummaryMetric(
                key = "savukari_total",
                title = s.savukariLabhamTotal,
                valueText = IndianCurrency.formatRupees(dash.savukariLabhamTotal),
                amountForWords = dash.savukariLabhamTotal,
                icon = Icons.Outlined.TrendingUp,
                iconTint = semantics.success,
                iconContainer = semantics.successContainer,
                reportType = DashboardReportType.SAHUKARI_LABHAM
            )
        )
        add(
            SummaryMetric(
                key = "remaining_total",
                title = s.remainingMigliTotal,
                valueText = IndianCurrency.formatRupees(dash.remainingMigliTotal),
                amountForWords = dash.remainingMigliTotal,
                icon = Icons.Outlined.Savings,
                iconTint = semantics.success,
                iconContainer = semantics.successContainer,
                reportType = DashboardReportType.REMAINING_MIGLI
            )
        )
        add(
            SummaryMetric(
                key = "expansion_total",
                title = s.expansionKharchuTotal,
                valueText = IndianCurrency.formatRupees(dash.expansionKharchuTotal),
                amountForWords = dash.expansionKharchuTotal,
                icon = Icons.Outlined.ReceiptLong,
                iconTint = semantics.warning,
                iconContainer = semantics.warningContainer
            )
        )
        add(
            SummaryMetric(
                key = "total_crew",
                title = s.totalCrew,
                valueText = "${dash.totalCrewCount}",
                amountForWords = null,
                subtitle = if (dash.archivedCrewCount > 0) {
                    "${dash.activeCrewCount} ${s.activeLabel} • ${dash.archivedCrewCount} ${s.archivedLabel}"
                } else {
                    "${dash.activeCrewCount} ${s.activeLabel}"
                },
                icon = Icons.Filled.Groups,
                iconTint = MaterialTheme.colorScheme.primary,
                iconContainer = MaterialTheme.colorScheme.primaryContainer
            )
        )
        add(
            SummaryMetric(
                key = "total_advance",
                title = s.totalAdvance,
                valueText = IndianCurrency.formatRupees(dash.totalAdvance),
                amountForWords = dash.totalAdvance,
                icon = Icons.Outlined.Payments,
                iconTint = semantics.danger,
                iconContainer = semantics.dangerContainer
            )
        )
        // Highlighted Owner + Sahukari card rendered full-width below grid for large-value responsiveness
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 3
            maxWidth >= 340.dp -> 2
            else -> 1
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stitch Header: circular supplied logo + brand title + offline badge
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, semantics.cardBorder),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.my_crew_logo),
                                contentDescription = s.appTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.brand_company_name),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = s.appTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    OfflineStatusBadge()
                }
            }

            // Section Heading + current In Words language pill
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.allTimeSummary,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    if (showWords) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, semantics.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Translate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (lang == WordsLanguage.TELUGU) "తెలుగు" else "EN Words",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Hero Full Amount Card (Stitch deep navy -> secondary blue gradient)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                        .testTag("dashboard_full_amount_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = OceanDeep,
                    shadowElevation = 3.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(OceanDeep, OceanBright)
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.fullAmountTotal.uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            letterSpacing = 0.8.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = IndianCurrency.formatRupees(dash.fullAmountTotal),
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.testTag("dashboard_full_amount_value")
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier.size(44.dp)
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

                            if (showWords) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AmountWordsText(
                                    text = IndianCurrency.amountToWords(dash.fullAmountTotal, lang),
                                    language = lang,
                                    color = Color.White.copy(alpha = 0.90f),
                                    maxLines = 3,
                                    modifier = Modifier.testTag("dashboard_full_amount_words")
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${dash.savedRecordCount} ${s.tripsLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (dash.draftRecordCount > 0) {
                                    Surface(
                                        onClick = { beep(); onOpenRecords() },
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.ReceiptLong,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "${dash.draftRecordCount} ${s.draftsExcludedNote}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Crisp Stitch Quick Actions Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { beep(); onNewRecord() },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1.05f)
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_new_record_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.newRecord, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = { beep(); onRecordAdvance() },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = semantics.primaryTint,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(0.95f)
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_advance_button")
                    ) {
                        Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.advance, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = { beep(); onAddCrew() },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = semantics.primaryTint,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(0.85f)
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_add_crew_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.crewShort, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // 2-Column Stitch Metric Grid
            val chunked = metrics.chunked(columns)
            items(chunked.size) { rowIndex ->
                val rowItems = chunked[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { metric ->
                        DashboardMetricCard(
                            metric = metric,
                            showWords = showWords,
                            language = lang,
                            onClick = metric.reportType?.let { rt -> { beep(); onOpenReport(rt) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Responsive full-width Owner + Sahukari Labham card (PRD §7.1 — zero overflow on large currency values)
            if (settings.ownerSahukariTotalEnabled) {
                item {
                    DashboardMetricCard(
                        metric = SummaryMetric(
                            key = "owner_sahukari_total",
                            title = s.ownerSahukariTotal,
                            valueText = IndianCurrency.formatRupees(dash.ownerPlusSahukariTotal),
                            amountForWords = dash.ownerPlusSahukariTotal,
                            icon = Icons.Filled.AccountBalanceWallet,
                            iconTint = semantics.warning,
                            iconContainer = semantics.warningContainer,
                            isHighlighted = true
                        ),
                        showWords = showWords,
                        language = lang,
                        onClick = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 900.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun DashboardMetricCard(
    metric: SummaryMetric,
    showWords: Boolean,
    language: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val semantics = MyCrewColors.semantic
    val borderColor = if (metric.isHighlighted) {
        semantics.accentGold.copy(alpha = 0.65f)
    } else {
        semantics.cardBorder
    }
    val surfaceColor = if (metric.isHighlighted) {
        semantics.warningContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("dashboard_card_${metric.key}"),
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (metric.isHighlighted) 16.dp else 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (metric.isHighlighted) 8.dp else 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StitchIconTile(
                    icon = metric.icon,
                    tint = metric.iconTint,
                    containerColor = metric.iconContainer,
                    size = if (metric.isHighlighted) 40.dp else 36.dp,
                    iconSize = if (metric.isHighlighted) 20.dp else 18.dp,
                    cornerRadius = 10.dp
                )
                Text(
                    text = metric.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp,
                        lineHeight = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = s.viewReportHint,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = metric.valueText,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (metric.isHighlighted) 24.sp else 19.sp,
                    lineHeight = if (metric.isHighlighted) 30.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("dashboard_value_${metric.key}")
            )
            if (metric.subtitle != null) {
                Text(
                    text = metric.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showWords && metric.amountForWords != null) {
                AmountWordsText(
                    text = IndianCurrency.amountToWords(metric.amountForWords, language),
                    language = language,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    modifier = Modifier.testTag("dashboard_words_${metric.key}")
                )
            }
        }
    }
}
