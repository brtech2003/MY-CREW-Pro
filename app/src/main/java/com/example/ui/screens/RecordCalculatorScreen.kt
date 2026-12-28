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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.domain.IndianCurrency
import com.example.domain.RecordCalcFieldError
import com.example.domain.RecordCalculator
import com.example.domain.RecordCalculatorOutcome
import com.example.domain.RecordCalculatorResult
import com.example.domain.RecordFormPrefill
import com.example.ui.LocalBeepPlayer
import com.example.ui.components.StitchBackButton
import com.example.ui.components.StitchIconTile
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordCalculatorScreen(
    savedSahukariPercent: Double,
    onConvertToRecord: (RecordFormPrefill) -> Unit,
    onNavigateBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val beep = LocalBeepPlayer.current
    val semantics = MyCrewColors.semantic

    var fullAmountText by remember { mutableStateOf("") }
    var totalCrewText by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf<String?>(null) }
    var crewError by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<RecordCalculatorResult?>(null) }

    BackHandler { onNavigateBack() }

    fun localizeError(err: RecordCalcFieldError?, strings: AppStrings): String? = when (err) {
        RecordCalcFieldError.REQUIRED_AMOUNT -> strings.calcErrorRequiredAmount
        RecordCalcFieldError.INVALID_AMOUNT -> strings.calcErrorInvalidAmount
        RecordCalcFieldError.AMOUNT_MUST_BE_POSITIVE -> strings.calcErrorPositiveAmount
        RecordCalcFieldError.REQUIRED_CREW -> strings.calcErrorRequiredCrew
        RecordCalcFieldError.INVALID_WHOLE_CREW -> strings.calcErrorWholeCrew
        RecordCalcFieldError.CREW_MUST_BE_POSITIVE -> strings.calcErrorPositiveCrew
        null -> null
    }

    fun clearAll() {
        fullAmountText = ""
        totalCrewText = ""
        amountError = null
        crewError = null
        result = null
    }

    fun calculateNow() {
        when (val outcome = RecordCalculator.calculate(fullAmountText, totalCrewText, savedSahukariPercent)) {
            is RecordCalculatorOutcome.Success -> {
                beep()
                amountError = null
                crewError = null
                result = outcome.result
            }
            is RecordCalculatorOutcome.Invalid -> {
                amountError = localizeError(outcome.fullAmountError, s)
                crewError = localizeError(outcome.totalCrewError, s)
                result = null
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = s.recordCalculator.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${s.sahukariPercentSettingTitle}: ${RecordCalculator.formatPercent(savedSahukariPercent)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    },
                    navigationIcon = {
                        StitchBackButton(
                            onClick = { beep(); onNavigateBack() },
                            testTag = "calc_back_button"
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
                .testTag("record_calculator_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Inputs Card (Strictly ONLY Full Amount and Total Crew)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StitchIconTile(
                                icon = Icons.Outlined.Calculate,
                                tint = MaterialTheme.colorScheme.secondary,
                                containerColor = semantics.primaryTint,
                                size = 40.dp,
                                iconSize = 20.dp,
                                cornerRadius = 10.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.recordCalculator,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = s.recordCalculatorSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.fullAmountInputLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = fullAmountText,
                                onValueChange = { raw ->
                                    // Accept digits and at most one decimal point (no negative signs)
                                    val filtered = buildString {
                                        var dotSeen = false
                                        for (ch in raw) {
                                            if (ch.isDigit()) append(ch)
                                            else if (ch == '.' && !dotSeen) {
                                                append(ch); dotSeen = true
                                            }
                                        }
                                    }.take(14)
                                    fullAmountText = filtered
                                    amountError = null
                                },
                                placeholder = { Text("50000") },
                                prefix = {
                                    Text(
                                        "₹ ",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                singleLine = true,
                                isError = amountError != null,
                                supportingText = amountError?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = semantics.cardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calc_full_amount_input")
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.totalCrewInputLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = totalCrewText,
                                onValueChange = { raw ->
                                    totalCrewText = raw.filter { it.isDigit() }.take(4)
                                    crewError = null
                                },
                                placeholder = { Text("10") },
                                singleLine = true,
                                isError = crewError != null,
                                supportingText = crewError?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = semantics.cardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calc_total_crew_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { beep(); clearAll() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, semantics.cardBorder),
                                modifier = Modifier
                                    .weight(0.85f)
                                    .heightIn(min = 50.dp)
                                    .testTag("calc_clear_button")
                            ) {
                                Text(
                                    text = s.clear.uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Button(
                                onClick = { calculateNow() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1.35f)
                                    .heightIn(min = 50.dp)
                                    .testTag("calc_calculate_button")
                            ) {
                                Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.calculate,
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

            // Results Card
            result?.let { res ->
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .testTag("calc_results_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.calculationResults,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider(color = semantics.cardBorder)

                            CalcResultRow(
                                label = s.fullAmountInputLabel,
                                value = RecordCalculator.formatDecimalRupees(res.fullAmountInput),
                                valueColor = MaterialTheme.colorScheme.onSurface
                            )
                            CalcResultRow(
                                label = "${s.savukariLabhamReq.removeSuffix(" *")} (${res.sahukariPercent.toPlainString()}%)",
                                value = IndianCurrency.formatRupees(res.sahukariRounded),
                                valueColor = semantics.warning
                            )
                            CalcResultRow(
                                label = s.remainingAmountLabel,
                                value = IndianCurrency.formatRupees(res.remainingRounded),
                                valueColor = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider(color = semantics.cardBorder)
                            CalcResultRow(
                                label = s.ownerAmountReq.removeSuffix(" *"),
                                value = IndianCurrency.formatRupees(res.ownerRounded),
                                valueColor = MaterialTheme.colorScheme.secondary
                            )
                            CalcResultRow(
                                label = s.totalCrewShareLabel,
                                value = IndianCurrency.formatRupees(res.totalCrewShareRounded),
                                valueColor = MaterialTheme.colorScheme.secondary
                            )
                            CalcResultRow(
                                label = s.totalCrewInputLabel,
                                value = res.totalCrew.toString(),
                                valueColor = MaterialTheme.colorScheme.onSurface
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = semantics.successContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = s.eachCrewIncomeLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = semantics.success
                                    )
                                    Text(
                                        text = IndianCurrency.formatRupees(res.eachCrewRounded),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = semantics.onSuccessContainer,
                                        modifier = Modifier.testTag("calc_each_crew_value")
                                    )
                                    if (res.hasFractionalDistribution) {
                                        Text(
                                            text = "${s.calcExactValueNote} ${RecordCalculator.formatDecimalRupees(res.eachCrewExact)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = semantics.success
                                        )
                                    }
                                }
                            }

                            if (res.crewRoundingDifference != 0L) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = semantics.warningContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = semantics.warning,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${s.calcRoundingNote} ${res.totalCrew} × ${IndianCurrency.formatRupees(res.eachCrewRounded)} = ${IndianCurrency.formatRupees(res.crewDistributedTotal)} (diff ${IndianCurrency.formatRupees(kotlin.math.abs(res.crewRoundingDifference))})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = semantics.onWarningContainer
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { beep(); clearAll() },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, semantics.cardBorder),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .heightIn(min = 50.dp)
                                        .testTag("calc_result_clear_button")
                                ) {
                                    Text(
                                        text = s.clear.uppercase(),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Button(
                                    onClick = {
                                        beep()
                                        onConvertToRecord(res.toPrefill())
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ),
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .heightIn(min = 50.dp)
                                        .testTag("calc_convert_to_record_button")
                                ) {
                                    Text(
                                        text = s.convertToRecord,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CalcResultRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1
        )
    }
}
