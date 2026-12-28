package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CrewEntity::class,
        RecordEntity::class,
        RecordCrewAttendanceEntity::class,
        AdvanceTransactionEntity::class,
        CrewPaymentTransactionEntity::class,
        AppSettingsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MyCrewDatabase : RoomDatabase() {
    abstract fun crewDao(): CrewDao
    abstract fun recordDao(): RecordDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun crewPaymentDao(): CrewPaymentDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        const val DATABASE_NAME = "my_crew_offline.db"

        /**
         * Backward-compatible migration from v1 to v2 preserving all existing crew,
         * records, attendance, advances, and settings without dropping tables.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `crew_payment_transactions` (
                        `transaction_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `crew_id` INTEGER NOT NULL,
                        `payment_date` TEXT NOT NULL,
                        `upi_amount` INTEGER NOT NULL,
                        `cash_amount` INTEGER NOT NULL,
                        `bank_transfer_amount` INTEGER NOT NULL,
                        `total_paid` INTEGER NOT NULL,
                        `notes` TEXT,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        FOREIGN KEY(`crew_id`) REFERENCES `crew`(`crew_id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crew_payment_transactions_crew_id` ON `crew_payment_transactions` (`crew_id`)"
                )
                db.execSQL(
                    "ALTER TABLE `app_settings` ADD COLUMN `beep_sound_enabled` INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE `app_settings` ADD COLUMN `app_language` TEXT NOT NULL DEFAULT 'EN'"
                )
            }
        }

        /**
         * Backward-compatible migration from v2 to v3 adding persistent Sahukari Labham %
         * to app_settings without modifying historical records or any existing tables.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `app_settings` ADD COLUMN `sahukari_percent` REAL NOT NULL DEFAULT 10.0"
                )
            }
        }

        @Volatile
        private var INSTANCE: MyCrewDatabase? = null

        fun getInstance(context: Context): MyCrewDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MyCrewDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
