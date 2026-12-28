package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CrewDao {
    @Query("SELECT * FROM crew ORDER BY is_archived ASC, full_name COLLATE NOCASE ASC")
    fun observeAllCrew(): Flow<List<CrewEntity>>

    @Query("SELECT * FROM crew ORDER BY crew_id ASC")
    suspend fun getAllCrewOnce(): List<CrewEntity>

    @Query("SELECT * FROM crew WHERE crew_id = :crewId")
    suspend fun getCrewById(crewId: Long): CrewEntity?

    @Query("SELECT * FROM crew WHERE LOWER(TRIM(full_name)) = LOWER(TRIM(:name)) AND crew_id != :excludeId LIMIT 1")
    suspend fun findByNormalizedName(name: String, excludeId: Long = -1L): CrewEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCrew(crew: CrewEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrewAll(crewList: List<CrewEntity>)

    @Update
    suspend fun updateCrew(crew: CrewEntity)

    @Delete
    suspend fun deleteCrew(crew: CrewEntity)

    @Query("UPDATE crew SET is_archived = :archived, updated_at = :updatedAt WHERE crew_id = :crewId")
    suspend fun setArchived(crewId: Long, archived: Boolean, updatedAt: Long)

    @Query("DELETE FROM crew")
    suspend fun deleteAllCrew()
}

@Dao
interface RecordDao {
    @Query("SELECT * FROM records ORDER BY CASE WHEN status = 'draft' THEN 0 ELSE 1 END, record_number DESC, updated_at DESC")
    fun observeAllRecords(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records ORDER BY record_id ASC")
    suspend fun getAllRecordsOnce(): List<RecordEntity>

    @Query("SELECT * FROM records WHERE record_id = :recordId")
    suspend fun getRecordById(recordId: Long): RecordEntity?

    @Query("SELECT COALESCE(MAX(record_number), 0) FROM records WHERE status = 'saved'")
    suspend fun getMaxSavedRecordNumber(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecord(record: RecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecordsAll(records: List<RecordEntity>)

    @Update
    suspend fun updateRecord(record: RecordEntity)

    @Query("DELETE FROM records WHERE record_id = :recordId")
    suspend fun deleteRecordById(recordId: Long)

    @Query("DELETE FROM records")
    suspend fun deleteAllRecords()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM record_crew_attendance ORDER BY record_id DESC, serial_number ASC")
    fun observeAllAttendance(): Flow<List<RecordCrewAttendanceEntity>>

    @Query("SELECT * FROM record_crew_attendance ORDER BY attendance_id ASC")
    suspend fun getAllAttendanceOnce(): List<RecordCrewAttendanceEntity>

    @Query("SELECT * FROM record_crew_attendance WHERE record_id = :recordId ORDER BY serial_number ASC")
    suspend fun getAttendanceForRecord(recordId: Long): List<RecordCrewAttendanceEntity>

    @Query("SELECT COUNT(*) FROM record_crew_attendance WHERE crew_id = :crewId")
    suspend fun countAttendanceForCrew(crewId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttendanceAll(items: List<RecordCrewAttendanceEntity>)

    @Query("DELETE FROM record_crew_attendance WHERE record_id = :recordId")
    suspend fun deleteAttendanceForRecord(recordId: Long)

    @Query("DELETE FROM record_crew_attendance")
    suspend fun deleteAllAttendance()
}

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advance_transactions ORDER BY created_at DESC, advance_id DESC")
    fun observeAllAdvances(): Flow<List<AdvanceTransactionEntity>>

    @Query("SELECT * FROM advance_transactions ORDER BY advance_id ASC")
    suspend fun getAllAdvancesOnce(): List<AdvanceTransactionEntity>

    @Query("SELECT * FROM advance_transactions WHERE advance_id = :advanceId")
    suspend fun getAdvanceById(advanceId: Long): AdvanceTransactionEntity?

    @Query("SELECT COUNT(*) FROM advance_transactions WHERE crew_id = :crewId")
    suspend fun countAdvancesForCrew(crewId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAdvance(advance: AdvanceTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvancesAll(items: List<AdvanceTransactionEntity>)

    @Update
    suspend fun updateAdvance(advance: AdvanceTransactionEntity)

    @Query("DELETE FROM advance_transactions WHERE advance_id = :advanceId")
    suspend fun deleteAdvanceById(advanceId: Long)

    @Query("DELETE FROM advance_transactions")
    suspend fun deleteAllAdvances()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}

@Dao
interface CrewPaymentDao {
    @Query("SELECT * FROM crew_payment_transactions ORDER BY created_at DESC, transaction_id DESC")
    fun observeAllPayments(): Flow<List<CrewPaymentTransactionEntity>>

    @Query("SELECT * FROM crew_payment_transactions ORDER BY transaction_id ASC")
    suspend fun getAllPaymentsOnce(): List<CrewPaymentTransactionEntity>

    @Query("SELECT * FROM crew_payment_transactions WHERE transaction_id = :transactionId")
    suspend fun getPaymentById(transactionId: Long): CrewPaymentTransactionEntity?

    @Query("SELECT COUNT(*) FROM crew_payment_transactions WHERE crew_id = :crewId")
    suspend fun countPaymentsForCrew(crewId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: CrewPaymentTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentsAll(items: List<CrewPaymentTransactionEntity>)

    @Update
    suspend fun updatePayment(payment: CrewPaymentTransactionEntity)

    @Query("DELETE FROM crew_payment_transactions WHERE transaction_id = :transactionId")
    suspend fun deletePaymentById(transactionId: Long)

    @Query("DELETE FROM crew_payment_transactions")
    suspend fun deleteAllPayments()
}
