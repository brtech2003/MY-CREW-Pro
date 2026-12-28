package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Result of a Record Calculator calculation using exact BigDecimal arithmetic
 * and traceable whole-rupee reconciliation so no money is silently lost or created.
 */
data class RecordCalculatorResult(
    val fullAmountInput: BigDecimal,
    val fullAmountRounded: Long,
    val sahukariPercent: BigDecimal,
    val sahukariExact: BigDecimal,
    val sahukariRounded: Long,
    val remainingExact: BigDecimal,
    val remainingRounded: Long,
    val ownerExact: BigDecimal,
    val ownerRounded: Long,
    val totalCrewShareExact: BigDecimal,
    val totalCrewShareRounded: Long,
    val totalCrew: Int,
    val eachCrewExact: BigDecimal,
    val eachCrewRounded: Long,
    val crewDistributedTotal: Long,
    val crewRoundingDifference: Long,
    val hasFractionalDistribution: Boolean
) {
    fun toPrefill(): RecordFormPrefill = RecordFormPrefill(
        fullAmount = fullAmountRounded,
        savukariLabham = sahukariRounded,
        ownerAmount = ownerRounded,
        eachCrewAmount = eachCrewRounded,
        totalCrewLimit = totalCrew
    )
}

/**
 * Values transferred from Record Calculator into Add Record form (without auto-saving).
 */
data class RecordFormPrefill(
    val fullAmount: Long,
    val savukariLabham: Long,
    val ownerAmount: Long,
    val eachCrewAmount: Long,
    val totalCrewLimit: Int
)

sealed class RecordCalculatorOutcome {
    data class Success(val result: RecordCalculatorResult) : RecordCalculatorOutcome()
    data class Invalid(
        val fullAmountError: RecordCalcFieldError? = null,
        val totalCrewError: RecordCalcFieldError? = null
    ) : RecordCalculatorOutcome()
}

enum class RecordCalcFieldError {
    REQUIRED_AMOUNT,
    INVALID_AMOUNT,
    AMOUNT_MUST_BE_POSITIVE,
    REQUIRED_CREW,
    INVALID_WHOLE_CREW,
    CREW_MUST_BE_POSITIVE
}

enum class RecordSortOption {
    SERIAL_ASC,
    LATEST_CREATED,
    HIGH_AMOUNT,
    LOW_AMOUNT
}

enum class DashboardReportType {
    SAHUKARI_LABHAM,
    OWNER_AMOUNT,
    TOTAL_CREW_INCOME,
    REMAINING_MIGLI
}

data class DashboardReportItem(
    val record: RecordWithAttendance,
    val categoryAmount: Long,
    val historicalSahukariPercent: Double?
)

data class DashboardReportData(
    val type: DashboardReportType,
    val totalAmount: Long,
    val items: List<DashboardReportItem>
)

object RecordCalculator {

    private val HUNDRED = BigDecimal(100)
    private val TWO = BigDecimal(2)

    fun parsePercent(raw: String): Double? {
        val clean = raw.trim().replace(',', '.')
        if (clean.isEmpty()) return null
        val bd = runCatching { BigDecimal(clean) }.getOrNull() ?: return null
        val value = bd.toDouble()
        if (value.isNaN() || value.isInfinite()) return null
        return if (value in 0.0..100.0) bd.setScale(2, RoundingMode.HALF_UP).toDouble() else null
    }

    fun formatPercent(value: Double): String {
        val bd = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        return "${bd.toPlainString()}%"
    }

    fun formatDecimalRupees(value: BigDecimal): String {
        val scaled = value.setScale(2, RoundingMode.HALF_UP)
        val whole = scaled.toLong()
        val frac = scaled.remainder(BigDecimal.ONE).abs()
        return if (frac.compareTo(BigDecimal.ZERO) == 0) {
            IndianCurrency.formatRupees(whole)
        } else {
            val fracStr = frac.toPlainString().substringAfter('.').padEnd(2, '0').take(2)
            val sign = if (value < BigDecimal.ZERO && whole == 0L) "-" else ""
            "$sign${IndianCurrency.formatRupees(whole)}.$fracStr"
        }
    }

    fun calculate(
        fullAmountText: String,
        totalCrewText: String,
        sahukariPercent: Double
    ): RecordCalculatorOutcome {
        var amountError: RecordCalcFieldError? = null
        var crewError: RecordCalcFieldError? = null

        val cleanAmount = fullAmountText.trim().replace(",", "").replace("₹", "")
        val fullBd = when {
            cleanAmount.isEmpty() -> {
                amountError = RecordCalcFieldError.REQUIRED_AMOUNT
                null
            }
            cleanAmount.startsWith("-") -> {
                amountError = RecordCalcFieldError.AMOUNT_MUST_BE_POSITIVE
                null
            }
            else -> runCatching { BigDecimal(cleanAmount) }.getOrNull()?.also {
                if (it.compareTo(BigDecimal.ZERO) <= 0) {
                    amountError = RecordCalcFieldError.AMOUNT_MUST_BE_POSITIVE
                }
            } ?: run {
                amountError = RecordCalcFieldError.INVALID_AMOUNT
                null
            }
        }

        val cleanCrew = totalCrewText.trim()
        val crewCount = when {
            cleanCrew.isEmpty() -> {
                crewError = RecordCalcFieldError.REQUIRED_CREW
                null
            }
            cleanCrew.startsWith("-") -> {
                crewError = RecordCalcFieldError.CREW_MUST_BE_POSITIVE
                null
            }
            cleanCrew.contains('.') -> {
                crewError = RecordCalcFieldError.INVALID_WHOLE_CREW
                null
            }
            else -> cleanCrew.toIntOrNull()?.also {
                if (it <= 0) crewError = RecordCalcFieldError.CREW_MUST_BE_POSITIVE
            } ?: run {
                crewError = RecordCalcFieldError.INVALID_WHOLE_CREW
                null
            }
        }

        if (amountError != null || crewError != null || fullBd == null || crewCount == null) {
            return RecordCalculatorOutcome.Invalid(amountError, crewError)
        }

        val clampedPct = BigDecimal.valueOf(sahukariPercent.coerceIn(0.0, 100.0))
            .setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val crewBd = BigDecimal(crewCount)

        // Exact decimal breakdown
        val sahukariExact = fullBd.multiply(clampedPct).divide(HUNDRED, 2, RoundingMode.HALF_UP)
        val remainingExact = fullBd.subtract(sahukariExact)
        val ownerExact = remainingExact.divide(TWO, 2, RoundingMode.HALF_UP)
        val totalCrewShareExact = remainingExact.subtract(ownerExact)
        val eachCrewExact = totalCrewShareExact.divide(crewBd, 2, RoundingMode.HALF_UP)

        // Whole-rupee reconciled breakdown for RecordEntity (Owner + CrewShare == Remaining always)
        val fullRounded = fullBd.setScale(0, RoundingMode.HALF_UP).toLong()
        val sahukariRounded = sahukariExact.setScale(0, RoundingMode.HALF_UP).toLong().coerceIn(0L, fullRounded)
        val remainingRounded = fullRounded - sahukariRounded
        val ownerRounded = BigDecimal(remainingRounded).divide(TWO, 0, RoundingMode.HALF_UP).toLong()
        val totalCrewShareRounded = remainingRounded - ownerRounded
        val eachCrewRounded = BigDecimal(totalCrewShareRounded).divide(crewBd, 0, RoundingMode.HALF_UP).toLong()
        val crewDistributedTotal = eachCrewRounded * crewCount
        val crewRoundingDiff = totalCrewShareRounded - crewDistributedTotal

        val hasFractional =
            fullBd.stripTrailingZeros().scale() > 0 ||
                sahukariExact.stripTrailingZeros().scale() > 0 ||
                ownerExact.stripTrailingZeros().scale() > 0 ||
                eachCrewExact.stripTrailingZeros().scale() > 0 ||
                crewRoundingDiff != 0L

        return RecordCalculatorOutcome.Success(
            RecordCalculatorResult(
                fullAmountInput = fullBd,
                fullAmountRounded = fullRounded,
                sahukariPercent = clampedPct,
                sahukariExact = sahukariExact,
                sahukariRounded = sahukariRounded,
                remainingExact = remainingExact,
                remainingRounded = remainingRounded,
                ownerExact = ownerExact,
                ownerRounded = ownerRounded,
                totalCrewShareExact = totalCrewShareExact,
                totalCrewShareRounded = totalCrewShareRounded,
                totalCrew = crewCount,
                eachCrewExact = eachCrewExact,
                eachCrewRounded = eachCrewRounded,
                crewDistributedTotal = crewDistributedTotal,
                crewRoundingDifference = crewRoundingDiff,
                hasFractionalDistribution = hasFractional
            )
        )
    }

    fun sortRecords(
        records: List<RecordWithAttendance>,
        option: RecordSortOption
    ): List<RecordWithAttendance> = when (option) {
        RecordSortOption.SERIAL_ASC -> records.sortedWith(
            compareBy<RecordWithAttendance> { it.record.recordNumber }
                .thenBy { it.record.recordId }
        )
        RecordSortOption.LATEST_CREATED -> records.sortedWith(
            compareByDescending<RecordWithAttendance> { it.record.createdAt }
                .thenByDescending { it.record.recordId }
        )
        RecordSortOption.HIGH_AMOUNT -> records.sortedWith(
            compareByDescending<RecordWithAttendance> { it.record.fullAmount }
                .thenByDescending { it.record.recordNumber }
                .thenByDescending { it.record.recordId }
        )
        RecordSortOption.LOW_AMOUNT -> records.sortedWith(
            compareBy<RecordWithAttendance> { it.record.fullAmount }
                .thenBy { it.record.recordNumber }
                .thenBy { it.record.recordId }
        )
    }

    fun buildDashboardReport(
        type: DashboardReportType,
        savedRecords: List<RecordWithAttendance>
    ): DashboardReportData {
        // Use distinct saved records ordered consistently by serial record number descending
        val uniqueSaved = savedRecords
            .distinctBy { it.record.recordId }
            .sortedWith(compareByDescending<RecordWithAttendance> { it.record.recordNumber }.thenByDescending { it.record.recordId })

        val items = when (type) {
            DashboardReportType.SAHUKARI_LABHAM -> uniqueSaved
                .filter { it.record.savukariLabham != 0L }
                .map { rec ->
                    val pct = if (rec.record.fullAmount > 0L) {
                        BigDecimal(rec.record.savukariLabham)
                            .multiply(HUNDRED)
                            .divide(BigDecimal(rec.record.fullAmount), 2, RoundingMode.HALF_UP)
                            .toDouble()
                    } else {
                        null
                    }
                    DashboardReportItem(
                        record = rec,
                        categoryAmount = rec.record.savukariLabham,
                        historicalSahukariPercent = pct
                    )
                }

            DashboardReportType.OWNER_AMOUNT -> uniqueSaved
                .filter { it.record.ownerAmount != 0L }
                .map { rec ->
                    DashboardReportItem(
                        record = rec,
                        categoryAmount = rec.record.ownerAmount,
                        historicalSahukariPercent = null
                    )
                }

            DashboardReportType.TOTAL_CREW_INCOME -> uniqueSaved
                .filter { it.totalCrewAllocation != 0L || it.attendance.isNotEmpty() }
                .map { rec ->
                    DashboardReportItem(
                        record = rec,
                        categoryAmount = rec.totalCrewAllocation,
                        historicalSahukariPercent = null
                    )
                }

            DashboardReportType.REMAINING_MIGLI -> uniqueSaved
                .filter { (it.record.remainingMigli ?: 0L) != 0L }
                .map { rec ->
                    DashboardReportItem(
                        record = rec,
                        categoryAmount = rec.record.remainingMigli ?: 0L,
                        historicalSahukariPercent = null
                    )
                }
        }

        return DashboardReportData(
            type = type,
            totalAmount = items.sumOf { it.categoryAmount },
            items = items
        )
    }
}
