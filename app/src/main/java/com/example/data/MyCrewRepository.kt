package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.AdvanceTransactionEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CrewEntity
import com.example.data.local.CrewPaymentTransactionEntity
import com.example.data.local.MyCrewDatabase
import com.example.data.local.RecordCrewAttendanceEntity
import com.example.data.local.RecordEntity
import com.example.data.local.RecordStatus
import com.example.domain.PinSecurity
import com.example.domain.encodeDraftCrewIds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed class CrewSaveResult {
    data class Success(val crewId: Long) : CrewSaveResult()
    data class DuplicateName(val existingName: String) : CrewSaveResult()
    data class Error(val message: String) : CrewSaveResult()
}

sealed class CrewDeleteResult {
    data object Deleted : CrewDeleteResult()
    data class HasHistory(
        val attendanceCount: Int,
        val advanceCount: Int,
        val paymentCount: Int
    ) : CrewDeleteResult()
}

sealed class PaymentSaveResult {
    data class Success(val transactionId: Long) : PaymentSaveResult()
    data class Invalid(val message: String) : PaymentSaveResult()
}

class MyCrewRepository(private val db: MyCrewDatabase) {
    private val crewDao = db.crewDao()
    private val recordDao = db.recordDao()
    private val attendanceDao = db.attendanceDao()
    private val advanceDao = db.advanceDao()
    private val paymentDao = db.crewPaymentDao()
    private val settingsDao = db.settingsDao()

    val crewFlow: Flow<List<CrewEntity>> = crewDao.observeAllCrew()
    val recordsFlow: Flow<List<RecordEntity>> = recordDao.observeAllRecords()
    val attendanceFlow: Flow<List<RecordCrewAttendanceEntity>> = attendanceDao.observeAllAttendance()
    val advancesFlow: Flow<List<AdvanceTransactionEntity>> = advanceDao.observeAllAdvances()
    val paymentsFlow: Flow<List<CrewPaymentTransactionEntity>> = paymentDao.observeAllPayments()
    val settingsFlow: Flow<AppSettingsEntity> = settingsDao.observeSettings()
        .map { it ?: AppSettingsEntity() }

    suspend fun ensureDefaultSettings() {
        if (settingsDao.getSettingsOnce() == null) {
            settingsDao.upsertSettings(AppSettingsEntity())
        }
    }

    suspend fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        db.withTransaction {
            val current = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
            settingsDao.upsertSettings(transform(current).copy(id = 1))
        }
    }

    suspend fun addOrUpdateCrew(
        crewId: Long?,
        fullName: String,
        mobileNumber: String?,
        photoPath: String?
    ): CrewSaveResult {
        val cleanName = fullName.trim()
        if (cleanName.isEmpty()) {
            return CrewSaveResult.Error("Please enter Full Name.")
        }
        val cleanPhone = mobileNumber?.trim()?.takeIf { it.isNotEmpty() }
        val now = System.currentTimeMillis()

        val duplicate = crewDao.findByNormalizedName(cleanName, excludeId = crewId ?: -1L)
        if (duplicate != null) {
            return CrewSaveResult.DuplicateName(duplicate.fullName)
        }

        return if (crewId == null || crewId <= 0L) {
            val id = crewDao.insertCrew(
                CrewEntity(
                    fullName = cleanName,
                    mobileNumber = cleanPhone,
                    profilePhoto = photoPath,
                    createdAt = now,
                    updatedAt = now,
                    isArchived = false
                )
            )
            CrewSaveResult.Success(id)
        } else {
            val existing = crewDao.getCrewById(crewId)
                ?: return CrewSaveResult.Error("Crew member not found.")
            crewDao.updateCrew(
                existing.copy(
                    fullName = cleanName,
                    mobileNumber = cleanPhone,
                    profilePhoto = photoPath,
                    updatedAt = now
                )
            )
            CrewSaveResult.Success(crewId)
        }
    }

    suspend fun attemptDeleteCrew(crewId: Long): CrewDeleteResult {
        return db.withTransaction {
            val attCount = attendanceDao.countAttendanceForCrew(crewId)
            val advCount = advanceDao.countAdvancesForCrew(crewId)
            val payCount = paymentDao.countPaymentsForCrew(crewId)
            if (attCount > 0 || advCount > 0 || payCount > 0) {
                CrewDeleteResult.HasHistory(attCount, advCount, payCount)
            } else {
                val entity = crewDao.getCrewById(crewId)
                if (entity != null) {
                    crewDao.deleteCrew(entity)
                }
                CrewDeleteResult.Deleted
            }
        }
    }

    suspend fun setCrewArchived(crewId: Long, archived: Boolean) {
        crewDao.setArchived(crewId, archived, System.currentTimeMillis())
    }

    suspend fun saveFinalRecord(
        editingRecordId: Long?,
        date: String?,
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?,
        selectedCrewIdsInOrder: List<Long>
    ): Long {
        val now = System.currentTimeMillis()
        val orderedIds = selectedCrewIdsInOrder.distinct()
        val cleanDate = date?.trim()?.takeIf { it.isNotEmpty() }

        return db.withTransaction {
            val existing = editingRecordId?.let { recordDao.getRecordById(it) }
            val recordId = if (existing == null) {
                val nextNum = recordDao.getMaxSavedRecordNumber() + 1
                recordDao.insertRecord(
                    RecordEntity(
                        recordNumber = nextNum,
                        date = cleanDate,
                        fullAmount = fullAmount,
                        ownerAmount = ownerAmount,
                        eachCrewAmount = eachCrewAmount,
                        savukariLabham = savukariLabham,
                        remainingMigli = remainingMigli,
                        expansionKharchu = expansionKharchu,
                        status = RecordStatus.SAVED,
                        draftCrewIds = null,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                val number = if (existing.status == RecordStatus.SAVED && existing.recordNumber > 0) {
                    existing.recordNumber
                } else {
                    recordDao.getMaxSavedRecordNumber() + 1
                }
                recordDao.updateRecord(
                    existing.copy(
                        recordNumber = number,
                        date = cleanDate,
                        fullAmount = fullAmount,
                        ownerAmount = ownerAmount,
                        eachCrewAmount = eachCrewAmount,
                        savukariLabham = savukariLabham,
                        remainingMigli = remainingMigli,
                        expansionKharchu = expansionKharchu,
                        status = RecordStatus.SAVED,
                        draftCrewIds = null,
                        updatedAt = now
                    )
                )
                attendanceDao.deleteAttendanceForRecord(existing.recordId)
                existing.recordId
            }

            val allCrew = crewDao.getAllCrewOnce().associateBy { it.crewId }
            val rows = orderedIds.mapIndexedNotNull { index, crewId ->
                val member = allCrew[crewId] ?: return@mapIndexedNotNull null
                RecordCrewAttendanceEntity(
                    recordId = recordId,
                    crewId = crewId,
                    crewNameSnapshot = member.fullName,
                    serialNumber = index + 1,
                    allocatedIncome = eachCrewAmount
                )
            }
            if (rows.isNotEmpty()) {
                attendanceDao.insertAttendanceAll(rows)
            }
            recordId
        }
    }

    suspend fun saveDraftRecord(
        editingRecordId: Long?,
        date: String?,
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?,
        selectedCrewIdsInOrder: List<Long>
    ): Long {
        val now = System.currentTimeMillis()
        val cleanDate = date?.trim()?.takeIf { it.isNotEmpty() }
        val encodedCrew = encodeDraftCrewIds(selectedCrewIdsInOrder)

        return db.withTransaction {
            val existing = editingRecordId?.let { recordDao.getRecordById(it) }
            if (existing != null && existing.status == RecordStatus.DRAFT) {
                recordDao.updateRecord(
                    existing.copy(
                        date = cleanDate,
                        fullAmount = fullAmount,
                        ownerAmount = ownerAmount,
                        eachCrewAmount = eachCrewAmount,
                        savukariLabham = savukariLabham,
                        remainingMigli = remainingMigli,
                        expansionKharchu = expansionKharchu,
                        draftCrewIds = encodedCrew,
                        updatedAt = now
                    )
                )
                existing.recordId
            } else {
                recordDao.insertRecord(
                    RecordEntity(
                        recordNumber = 0,
                        date = cleanDate,
                        fullAmount = fullAmount,
                        ownerAmount = ownerAmount,
                        eachCrewAmount = eachCrewAmount,
                        savukariLabham = savukariLabham,
                        remainingMigli = remainingMigli,
                        expansionKharchu = expansionKharchu,
                        status = RecordStatus.DRAFT,
                        draftCrewIds = encodedCrew,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
    }

    suspend fun deleteRecord(recordId: Long) {
        db.withTransaction {
            attendanceDao.deleteAttendanceForRecord(recordId)
            recordDao.deleteRecordById(recordId)
        }
    }

    suspend fun saveAdvance(
        advanceId: Long?,
        crewId: Long,
        amount: Long,
        date: String,
        notes: String?
    ): Long {
        val now = System.currentTimeMillis()
        val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
        val cleanDate = date.trim()
        return if (advanceId == null || advanceId <= 0L) {
            advanceDao.insertAdvance(
                AdvanceTransactionEntity(
                    crewId = crewId,
                    amount = amount,
                    date = cleanDate,
                    notes = cleanNotes,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val existing = advanceDao.getAdvanceById(advanceId) ?: return 0L
            advanceDao.updateAdvance(
                existing.copy(
                    crewId = crewId,
                    amount = amount,
                    date = cleanDate,
                    notes = cleanNotes,
                    updatedAt = now
                )
            )
            advanceId
        }
    }

    suspend fun deleteAdvance(advanceId: Long) {
        advanceDao.deleteAdvanceById(advanceId)
    }

    /**
     * Atomically validates and saves a crew settlement payment split across UPI, Cash, and Bank Transfer.
     * Prevents overpayment and duplicate deductions.
     */
    suspend fun saveCrewPayment(
        transactionId: Long?,
        crewId: Long,
        paymentDate: String,
        upiAmount: Long,
        cashAmount: Long,
        bankTransferAmount: Long,
        notes: String?
    ): PaymentSaveResult {
        if (upiAmount < 0L || cashAmount < 0L || bankTransferAmount < 0L) {
            return PaymentSaveResult.Invalid("Payment amounts cannot be negative.")
        }
        val totalPaid = upiAmount + cashAmount + bankTransferAmount
        if (totalPaid <= 0L) {
            return PaymentSaveResult.Invalid("Payment amount must be greater than zero.")
        }

        val now = System.currentTimeMillis()
        val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
        val cleanDate = paymentDate.trim()

        return db.withTransaction {
            val savedRecordIds = recordDao.getAllRecordsOnce()
                .asSequence()
                .filter { it.status == RecordStatus.SAVED }
                .map { it.recordId }
                .toSet()
            val earned = attendanceDao.getAllAttendanceOnce()
                .filter { it.crewId == crewId && it.recordId in savedRecordIds }
                .sumOf { it.allocatedIncome }
            val advanced = advanceDao.getAllAdvancesOnce()
                .filter { it.crewId == crewId }
                .sumOf { it.amount }
            val otherPaid = paymentDao.getAllPaymentsOnce()
                .filter { it.crewId == crewId && it.transactionId != (transactionId ?: -1L) }
                .sumOf { it.totalPaid }

            val maxAllowed = earned - advanced - otherPaid
            if (maxAllowed <= 0L) {
                return@withTransaction PaymentSaveResult.Invalid("No remaining payable balance for this crew member.")
            }
            if (totalPaid > maxAllowed) {
                return@withTransaction PaymentSaveResult.Invalid(
                    "Payment exceeds remaining payable balance."
                )
            }

            if (transactionId == null || transactionId <= 0L) {
                val id = paymentDao.insertPayment(
                    CrewPaymentTransactionEntity(
                        crewId = crewId,
                        paymentDate = cleanDate,
                        upiAmount = upiAmount,
                        cashAmount = cashAmount,
                        bankTransferAmount = bankTransferAmount,
                        totalPaid = totalPaid,
                        notes = cleanNotes,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                PaymentSaveResult.Success(id)
            } else {
                val existing = paymentDao.getPaymentById(transactionId)
                    ?: return@withTransaction PaymentSaveResult.Invalid("Payment transaction not found.")
                paymentDao.updatePayment(
                    existing.copy(
                        paymentDate = cleanDate,
                        upiAmount = upiAmount,
                        cashAmount = cashAmount,
                        bankTransferAmount = bankTransferAmount,
                        totalPaid = totalPaid,
                        notes = cleanNotes,
                        updatedAt = now
                    )
                )
                PaymentSaveResult.Success(transactionId)
            }
        }
    }

    suspend fun deleteCrewPayment(transactionId: Long) {
        paymentDao.deletePaymentById(transactionId)
    }

    suspend fun verifyDataClearPin(inputPin: String): Boolean {
        val settings = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
        return PinSecurity.verifyPin(inputPin, settings.clearDataPinHash)
    }

    suspend fun changeDataClearPin(currentPin: String, newPin: String): Boolean {
        val cleanNew = newPin.trim()
        if (cleanNew.length < 4 || !cleanNew.all { it.isDigit() }) return false
        return db.withTransaction {
            val settings = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
            if (!PinSecurity.verifyPin(currentPin, settings.clearDataPinHash)) {
                return@withTransaction false
            }
            settingsDao.upsertSettings(
                settings.copy(
                    id = 1,
                    clearDataPinHash = PinSecurity.hashPin(cleanNew)
                )
            )
            true
        }
    }

    /**
     * Deletes all financial records, drafts, attendance rows, advances, and settlements
     * while preserving every crew profile (name, photo, mobile) and app settings.
     */
    suspend fun clearAllFinancialDataPreservingCrew() {
        db.withTransaction {
            attendanceDao.deleteAllAttendance()
            recordDao.deleteAllRecords()
            advanceDao.deleteAllAdvances()
            paymentDao.deleteAllPayments()
        }
    }

    suspend fun exportBackupJson(): String {
        val crew = crewDao.getAllCrewOnce()
        val records = recordDao.getAllRecordsOnce()
        val attendance = attendanceDao.getAllAttendanceOnce()
        val advances = advanceDao.getAllAdvancesOnce()
        val payments = paymentDao.getAllPaymentsOnce()
        val settings = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
        return BackupCodec.encode(crew, records, attendance, advances, payments, settings)
    }

    suspend fun restoreBackupJson(context: Context, jsonText: String) {
        val bundle = BackupCodec.decode(context, jsonText)
        db.withTransaction {
            val currentSettings = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
            attendanceDao.deleteAllAttendance()
            advanceDao.deleteAllAdvances()
            paymentDao.deleteAllPayments()
            recordDao.deleteAllRecords()
            crewDao.deleteAllCrew()

            if (bundle.crew.isNotEmpty()) crewDao.insertCrewAll(bundle.crew)
            if (bundle.records.isNotEmpty()) recordDao.insertRecordsAll(bundle.records)
            if (bundle.attendance.isNotEmpty()) attendanceDao.insertAttendanceAll(bundle.attendance)
            if (bundle.advances.isNotEmpty()) advanceDao.insertAdvancesAll(bundle.advances)
            if (bundle.payments.isNotEmpty()) paymentDao.insertPaymentsAll(bundle.payments)

            // Preserve user's active app language, beep, & Sahukari % preferences on legacy restore
            settingsDao.upsertSettings(
                bundle.settings.copy(
                    id = 1,
                    appLanguage = currentSettings.appLanguage,
                    beepSoundEnabled = if (bundle.hadBeepSetting) bundle.settings.beepSoundEnabled else currentSettings.beepSoundEnabled,
                    sahukariPercent = if (bundle.hadSahukariPercentSetting) bundle.settings.sahukariPercent else currentSettings.sahukariPercent
                )
            )
        }
    }
}
