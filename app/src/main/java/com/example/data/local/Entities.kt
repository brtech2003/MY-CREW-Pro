package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object RecordStatus {
    const val SAVED = "saved"
    const val DRAFT = "draft"
}

object WordsLanguage {
    const val ENGLISH = "EN"
    const val TELUGU = "TE"
}

@Entity(tableName = "crew")
data class CrewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "crew_id")
    val crewId: Long = 0L,
    @ColumnInfo(name = "profile_photo")
    val profilePhoto: String? = null,
    @ColumnInfo(name = "full_name")
    val fullName: String,
    @ColumnInfo(name = "mobile_number")
    val mobileNumber: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false
)

@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "record_id")
    val recordId: Long = 0L,
    @ColumnInfo(name = "record_number")
    val recordNumber: Int = 0,
    @ColumnInfo(name = "date")
    val date: String? = null,
    @ColumnInfo(name = "full_amount")
    val fullAmount: Long,
    @ColumnInfo(name = "owner_amount")
    val ownerAmount: Long,
    @ColumnInfo(name = "each_crew_amount")
    val eachCrewAmount: Long,
    @ColumnInfo(name = "savukari_labham")
    val savukariLabham: Long,
    @ColumnInfo(name = "remaining_migli")
    val remainingMigli: Long? = null,
    @ColumnInfo(name = "expansion_kharchu")
    val expansionKharchu: Long? = null,
    @ColumnInfo(name = "status")
    val status: String = RecordStatus.SAVED,
    @ColumnInfo(name = "draft_crew_ids")
    val draftCrewIds: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "record_crew_attendance",
    foreignKeys = [
        ForeignKey(
            entity = RecordEntity::class,
            parentColumns = ["record_id"],
            childColumns = ["record_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CrewEntity::class,
            parentColumns = ["crew_id"],
            childColumns = ["crew_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["record_id"]),
        Index(value = ["crew_id"])
    ]
)
data class RecordCrewAttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "attendance_id")
    val attendanceId: Long = 0L,
    @ColumnInfo(name = "record_id")
    val recordId: Long,
    @ColumnInfo(name = "crew_id")
    val crewId: Long,
    @ColumnInfo(name = "crew_name_snapshot")
    val crewNameSnapshot: String,
    @ColumnInfo(name = "serial_number")
    val serialNumber: Int,
    @ColumnInfo(name = "allocated_income")
    val allocatedIncome: Long
)

@Entity(
    tableName = "advance_transactions",
    foreignKeys = [
        ForeignKey(
            entity = CrewEntity::class,
            parentColumns = ["crew_id"],
            childColumns = ["crew_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["crew_id"])]
)
data class AdvanceTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "advance_id")
    val advanceId: Long = 0L,
    @ColumnInfo(name = "crew_id")
    val crewId: Long,
    @ColumnInfo(name = "amount")
    val amount: Long,
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "crew_payment_transactions",
    foreignKeys = [
        ForeignKey(
            entity = CrewEntity::class,
            parentColumns = ["crew_id"],
            childColumns = ["crew_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["crew_id"])]
)
data class CrewPaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "transaction_id")
    val transactionId: Long = 0L,
    @ColumnInfo(name = "crew_id")
    val crewId: Long,
    @ColumnInfo(name = "payment_date")
    val paymentDate: String,
    @ColumnInfo(name = "upi_amount")
    val upiAmount: Long = 0L,
    @ColumnInfo(name = "cash_amount")
    val cashAmount: Long = 0L,
    @ColumnInfo(name = "bank_transfer_amount")
    val bankTransferAmount: Long = 0L,
    @ColumnInfo(name = "total_paid")
    val totalPaid: Long,
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int = 1,
    @ColumnInfo(name = "in_words_enabled")
    val inWordsEnabled: Boolean = true,
    @ColumnInfo(name = "in_words_language")
    val inWordsLanguage: String = WordsLanguage.ENGLISH,
    @ColumnInfo(name = "owner_sahukari_total_enabled")
    val ownerSahukariTotalEnabled: Boolean = true,
    @ColumnInfo(name = "microphone_enabled")
    val microphoneEnabled: Boolean = true,
    @ColumnInfo(name = "clear_data_pin_hash")
    val clearDataPinHash: String? = null,
    @ColumnInfo(name = "beep_sound_enabled")
    val beepSoundEnabled: Boolean = true,
    @ColumnInfo(name = "app_language")
    val appLanguage: String = WordsLanguage.ENGLISH,
    @ColumnInfo(name = "sahukari_percent")
    val sahukariPercent: Double = 10.0
)
