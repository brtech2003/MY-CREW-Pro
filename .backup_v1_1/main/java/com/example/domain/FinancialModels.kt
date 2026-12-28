package com.example.domain

import com.example.data.local.AdvanceTransactionEntity
import com.example.data.local.CrewEntity
import com.example.data.local.CrewPaymentTransactionEntity
import com.example.data.local.RecordCrewAttendanceEntity
import com.example.data.local.RecordEntity
import com.example.data.local.RecordStatus

data class DashboardSummary(
    val fullAmountTotal: Long = 0L,
    val ownerAmountTotal: Long = 0L,
    val eachCrewAmountTotal: Long = 0L,
    val savukariLabhamTotal: Long = 0L,
    val remainingMigliTotal: Long = 0L,
    val expansionKharchuTotal: Long = 0L,
    val totalCrewCount: Int = 0,
    val activeCrewCount: Int = 0,
    val archivedCrewCount: Int = 0,
    val totalAdvance: Long = 0L,
    val totalPaid: Long = 0L,
    val ownerPlusSahukariTotal: Long = 0L,
    val savedRecordCount: Int = 0,
    val draftRecordCount: Int = 0
)

enum class CrewBalanceStatus {
    PENDING_PAYMENT,
    PARTIALLY_PAID,
    FULLY_PAID,
    SETTLED,
    EXCESS_ADVANCE
}

data class CrewFinancialSummary(
    val crew: CrewEntity,
    val totalEarnedIncome: Long,
    val totalAdvance: Long,
    val totalPaid: Long = 0L,
    val remainingPayable: Long, // earned - advance - paid
    val attendanceCount: Int,
    val advanceCount: Int,
    val paymentCount: Int = 0
) {
    val balanceStatus: CrewBalanceStatus
        get() = when {
            remainingPayable < 0L -> CrewBalanceStatus.EXCESS_ADVANCE
            remainingPayable == 0L && (totalPaid > 0L || totalEarnedIncome > 0L) -> CrewBalanceStatus.FULLY_PAID
            remainingPayable == 0L -> CrewBalanceStatus.SETTLED
            totalPaid > 0L -> CrewBalanceStatus.PARTIALLY_PAID
            else -> CrewBalanceStatus.PENDING_PAYMENT
        }

    val excessAdvanceAmount: Long
        get() = if (remainingPayable < 0L) -remainingPayable else 0L

    val hasFinancialHistory: Boolean
        get() = attendanceCount > 0 || advanceCount > 0 || paymentCount > 0
}

data class RecordWithAttendance(
    val record: RecordEntity,
    val attendance: List<RecordCrewAttendanceEntity>
) {
    val crewCount: Int
        get() = if (record.status == RecordStatus.SAVED) {
            attendance.size
        } else {
            parseDraftCrewIds(record.draftCrewIds).size
        }

    val totalCrewAllocation: Long
        get() = if (record.status == RecordStatus.SAVED) {
            attendance.sumOf { it.allocatedIncome }
        } else {
            record.eachCrewAmount * crewCount
        }
}

data class CrewIncomeHistoryItem(
    val attendanceId: Long,
    val recordId: Long,
    val recordNumber: Int,
    val recordDate: String?,
    val serialNumber: Int,
    val allocatedIncome: Long
)

fun parseDraftCrewIds(raw: String?): List<Long> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.split(",")
        .mapNotNull { it.trim().toLongOrNull() }
        .distinct()
}

fun encodeDraftCrewIds(ids: List<Long>): String? {
    val clean = ids.distinct()
    return if (clean.isEmpty()) null else clean.joinToString(",")
}

object FinancialCalculator {

    fun computeDashboardSummary(
        crew: List<CrewEntity>,
        records: List<RecordEntity>,
        attendance: List<RecordCrewAttendanceEntity>,
        advances: List<AdvanceTransactionEntity>,
        payments: List<CrewPaymentTransactionEntity> = emptyList()
    ): DashboardSummary {
        val savedRecords = records.filter { it.status == RecordStatus.SAVED }
        val savedIds = savedRecords.map { it.recordId }.toSet()
        val savedAttendance = attendance.filter { it.recordId in savedIds }

        val fullTotal = savedRecords.sumOf { it.fullAmount }
        val ownerTotal = savedRecords.sumOf { it.ownerAmount }
        val eachCrewTotal = savedAttendance.sumOf { it.allocatedIncome }
        val savukariTotal = savedRecords.sumOf { it.savukariLabham }
        val remainingTotal = savedRecords.sumOf { it.remainingMigli ?: 0L }
        val expansionTotal = savedRecords.sumOf { it.expansionKharchu ?: 0L }
        val advanceTotal = advances.sumOf { it.amount }
        val paidTotal = payments.sumOf { it.totalPaid }
        val activeCount = crew.count { !it.isArchived }
        val archivedCount = crew.count { it.isArchived }

        return DashboardSummary(
            fullAmountTotal = fullTotal,
            ownerAmountTotal = ownerTotal,
            eachCrewAmountTotal = eachCrewTotal,
            savukariLabhamTotal = savukariTotal,
            remainingMigliTotal = remainingTotal,
            expansionKharchuTotal = expansionTotal,
            totalCrewCount = crew.size,
            activeCrewCount = activeCount,
            archivedCrewCount = archivedCount,
            totalAdvance = advanceTotal,
            totalPaid = paidTotal,
            ownerPlusSahukariTotal = ownerTotal + savukariTotal,
            savedRecordCount = savedRecords.size,
            draftRecordCount = records.count { it.status == RecordStatus.DRAFT }
        )
    }

    fun computeCrewSummaries(
        crew: List<CrewEntity>,
        records: List<RecordEntity>,
        attendance: List<RecordCrewAttendanceEntity>,
        advances: List<AdvanceTransactionEntity>,
        payments: List<CrewPaymentTransactionEntity> = emptyList()
    ): List<CrewFinancialSummary> {
        val savedIds = records.asSequence()
            .filter { it.status == RecordStatus.SAVED }
            .map { it.recordId }
            .toSet()
        val attendanceByCrew = attendance
            .filter { it.recordId in savedIds }
            .groupBy { it.crewId }
        val advancesByCrew = advances.groupBy { it.crewId }
        val paymentsByCrew = payments.groupBy { it.crewId }

        return crew.map { member ->
            val memberAttendance = attendanceByCrew[member.crewId].orEmpty()
            val memberAdvances = advancesByCrew[member.crewId].orEmpty()
            val memberPayments = paymentsByCrew[member.crewId].orEmpty()
            val earned = memberAttendance.sumOf { it.allocatedIncome }
            val advanced = memberAdvances.sumOf { it.amount }
            val paid = memberPayments.sumOf { it.totalPaid }
            CrewFinancialSummary(
                crew = member,
                totalEarnedIncome = earned,
                totalAdvance = advanced,
                totalPaid = paid,
                remainingPayable = earned - advanced - paid,
                attendanceCount = memberAttendance.size,
                advanceCount = memberAdvances.size,
                paymentCount = memberPayments.size
            )
        }
    }

    fun computeRecordsWithAttendance(
        records: List<RecordEntity>,
        attendance: List<RecordCrewAttendanceEntity>
    ): List<RecordWithAttendance> {
        val grouped = attendance.groupBy { it.recordId }
        return records.map { record ->
            RecordWithAttendance(
                record = record,
                attendance = grouped[record.recordId].orEmpty().sortedBy { it.serialNumber }
            )
        }
    }

    fun computeReconciliationDifference(
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        crewCount: Int,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?
    ): Long {
        val allocated = ownerAmount +
            (eachCrewAmount * crewCount) +
            savukariLabham +
            (remainingMigli ?: 0L) +
            (expansionKharchu ?: 0L)
        return fullAmount - allocated
    }
}
