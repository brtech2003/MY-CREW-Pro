package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.BackupCodec
import com.example.data.CrewDeleteResult
import com.example.data.CrewSaveResult
import com.example.data.MyCrewRepository
import com.example.data.PaymentSaveResult
import com.example.data.local.MyCrewDatabase
import com.example.data.local.WordsLanguage
import com.example.domain.CrewBalanceStatus
import com.example.domain.FinancialCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MyCrewAcceptanceTest {

    private lateinit var context: Context
    private lateinit var db: MyCrewDatabase
    private lateinit var repo: MyCrewRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MyCrewDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = MyCrewRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `acceptance test 1 to 4 - create, aggregate, edit, and delete records accurately`() = runTest {
        val ramesh = (repo.addOrUpdateCrew(null, "Ramesh", "9876543210", null) as CrewSaveResult.Success).crewId
        val suresh = (repo.addOrUpdateCrew(null, "Suresh", null, null) as CrewSaveResult.Success).crewId
        val krishna = (repo.addOrUpdateCrew(null, "Krishna", null, null) as CrewSaveResult.Success).crewId
        val ravi = (repo.addOrUpdateCrew(null, "Ravi", null, null) as CrewSaveResult.Success).crewId
        val kumar = (repo.addOrUpdateCrew(null, "Kumar", null, null) as CrewSaveResult.Success).crewId

        val rec1 = repo.saveFinalRecord(
            editingRecordId = null,
            date = "25/12/2026",
            fullAmount = 50_000,
            ownerAmount = 15_000,
            eachCrewAmount = 1_000,
            savukariLabham = 5_000,
            remainingMigli = 2_000,
            expansionKharchu = 3_000,
            selectedCrewIdsInOrder = listOf(ramesh, suresh, krishna, ravi, kumar)
        )

        var dash = FinancialCalculator.computeDashboardSummary(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first()
        )
        assertEquals(50_000L, dash.fullAmountTotal)
        assertEquals(15_000L, dash.ownerAmountTotal)
        assertEquals(5_000L, dash.eachCrewAmountTotal)
        assertEquals(5_000L, dash.savukariLabhamTotal)
        assertEquals(20_000L, dash.ownerPlusSahukariTotal)
        assertEquals(2_000L, dash.remainingMigliTotal)
        assertEquals(3_000L, dash.expansionKharchuTotal)
        assertEquals(5, dash.totalCrewCount)

        val rec2 = repo.saveFinalRecord(
            editingRecordId = null,
            date = null,
            fullAmount = 20_000,
            ownerAmount = 8_000,
            eachCrewAmount = 2_000,
            savukariLabham = 2_000,
            remainingMigli = null,
            expansionKharchu = null,
            selectedCrewIdsInOrder = listOf(ramesh, suresh)
        )

        var summaries = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first()
        ).associateBy { it.crew.crewId }
        assertEquals(3_000L, summaries[ramesh]!!.totalEarnedIncome)
        assertEquals(3_000L, summaries[suresh]!!.totalEarnedIncome)
        assertEquals(1_000L, summaries[krishna]!!.totalEarnedIncome)

        repo.saveFinalRecord(
            editingRecordId = rec1,
            date = "25/12/2026",
            fullAmount = 50_000,
            ownerAmount = 15_000,
            eachCrewAmount = 1_500,
            savukariLabham = 5_000,
            remainingMigli = 2_000,
            expansionKharchu = 3_000,
            selectedCrewIdsInOrder = listOf(ramesh, suresh, krishna, ravi)
        )

        summaries = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first()
        ).associateBy { it.crew.crewId }
        assertEquals(3_500L, summaries[ramesh]!!.totalEarnedIncome)
        assertEquals(1_500L, summaries[krishna]!!.totalEarnedIncome)
        assertEquals(0L, summaries[kumar]!!.totalEarnedIncome)

        repo.saveDraftRecord(
            editingRecordId = null,
            date = "26/12/2026",
            fullAmount = 99_999,
            ownerAmount = 9_999,
            eachCrewAmount = 5_000,
            savukariLabham = 1_000,
            remainingMigli = null,
            expansionKharchu = null,
            selectedCrewIdsInOrder = listOf(ramesh)
        )
        dash = FinancialCalculator.computeDashboardSummary(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first()
        )
        assertEquals(70_000L, dash.fullAmountTotal)
        assertEquals(1, dash.draftRecordCount)

        repo.deleteRecord(rec2)
        dash = FinancialCalculator.computeDashboardSummary(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first()
        )
        assertEquals(50_000L, dash.fullAmountTotal)
        assertEquals(6_000L, dash.eachCrewAmountTotal)
    }

    @Test
    fun `acceptance test 5 to 8 - advance, excess advance, edit crew, and delete protection`() = runTest {
        val ramesh = (repo.addOrUpdateCrew(null, "Ramesh", "9040721920", null) as CrewSaveResult.Success).crewId
        val newcomer = (repo.addOrUpdateCrew(null, "Newcomer", null, null) as CrewSaveResult.Success).crewId
        val unused = (repo.addOrUpdateCrew(null, "Unused", null, null) as CrewSaveResult.Success).crewId

        val dup = repo.addOrUpdateCrew(null, " ramesh ", null, null)
        assertTrue(dup is CrewSaveResult.DuplicateName)

        repo.saveFinalRecord(
            null, "25/12/2026", 30_000, 10_000, 10_000, 5_000, null, null, listOf(ramesh)
        )
        repo.saveAdvance(null, ramesh, 4_000, "25/12/2026", "Trip advance")
        repo.saveAdvance(null, newcomer, 3_000, "25/12/2026", "Festival")
        repo.addOrUpdateCrew(ramesh, "Ramesh Rao", "9040721920", null)

        val summaries = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first()
        ).associateBy { it.crew.crewId }

        assertEquals("Ramesh Rao", summaries[ramesh]!!.crew.fullName)
        assertEquals(6_000L, summaries[ramesh]!!.remainingPayable)
        assertEquals(CrewBalanceStatus.PENDING_PAYMENT, summaries[ramesh]!!.balanceStatus)

        assertEquals(0L, summaries[newcomer]!!.totalEarnedIncome)
        assertEquals(3_000L, summaries[newcomer]!!.totalAdvance)
        assertEquals(CrewBalanceStatus.EXCESS_ADVANCE, summaries[newcomer]!!.balanceStatus)
        assertEquals(3_000L, summaries[newcomer]!!.excessAdvanceAmount)

        assertTrue(repo.attemptDeleteCrew(ramesh) is CrewDeleteResult.HasHistory)
        assertTrue(repo.attemptDeleteCrew(newcomer) is CrewDeleteResult.HasHistory)
        assertTrue(repo.attemptDeleteCrew(unused) is CrewDeleteResult.Deleted)

        repo.setCrewArchived(ramesh, true)
        val afterArchive = repo.crewFlow.first().first { it.crewId == ramesh }
        assertTrue(afterArchive.isArchived)
    }

    @Test
    fun `v1_1 payment settlement - split payments, partial, full, overpayment block, edit and delete`() = runTest {
        val ramesh = (repo.addOrUpdateCrew(null, "Ramesh", "9040721920", null) as CrewSaveResult.Success).crewId

        // Earned ₹25,000, Advance ₹5,000 -> Remaining Payable ₹20,000
        repo.saveFinalRecord(null, "25/12/2026", 80_000, 40_000, 25_000, 10_000, null, null, listOf(ramesh))
        repo.saveAdvance(null, ramesh, 5_000, "25/12/2026", "Trip advance")

        // First split payment: ₹6,000 UPI + ₹3,000 Cash + ₹1,000 Bank = ₹10,000 -> Remaining ₹10,000 PARTIALLY_PAID
        val firstRes = repo.saveCrewPayment(
            transactionId = null,
            crewId = ramesh,
            paymentDate = "26/12/2026",
            upiAmount = 6_000,
            cashAmount = 3_000,
            bankTransferAmount = 1_000,
            notes = "First settlement"
        )
        assertTrue(firstRes is PaymentSaveResult.Success)
        val firstTxId = (firstRes as PaymentSaveResult.Success).transactionId

        var s = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(),
            repo.recordsFlow.first(),
            repo.attendanceFlow.first(),
            repo.advancesFlow.first(),
            repo.paymentsFlow.first()
        ).first()
        assertEquals(25_000L, s.totalEarnedIncome)
        assertEquals(5_000L, s.totalAdvance)
        assertEquals(10_000L, s.totalPaid)
        assertEquals(10_000L, s.remainingPayable)
        assertEquals(CrewBalanceStatus.PARTIALLY_PAID, s.balanceStatus)

        // Zero and overpayment validation
        assertTrue(repo.saveCrewPayment(null, ramesh, "26/12/2026", 0, 0, 0, null) is PaymentSaveResult.Invalid)
        assertTrue(repo.saveCrewPayment(null, ramesh, "26/12/2026", 8_000, 3_000, 0, null) is PaymentSaveResult.Invalid)
        assertTrue(repo.saveCrewPayment(null, ramesh, "26/12/2026", -500, 1_000, 0, null) is PaymentSaveResult.Invalid)

        // Second split payment: ₹5,000 UPI + ₹5,000 Cash = ₹10,000 -> Remaining ₹0 FULLY_PAID
        val secondRes = repo.saveCrewPayment(
            transactionId = null,
            crewId = ramesh,
            paymentDate = "27/12/2026",
            upiAmount = 5_000,
            cashAmount = 5_000,
            bankTransferAmount = 0,
            notes = "Final settlement"
        )
        assertTrue(secondRes is PaymentSaveResult.Success)

        s = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(),
            repo.recordsFlow.first(),
            repo.attendanceFlow.first(),
            repo.advancesFlow.first(),
            repo.paymentsFlow.first()
        ).first()
        assertEquals(20_000L, s.totalPaid)
        assertEquals(0L, s.remainingPayable)
        assertEquals(CrewBalanceStatus.FULLY_PAID, s.balanceStatus)

        // Delete first payment -> remaining recalculates back to ₹10,000 PARTIALLY_PAID
        repo.deleteCrewPayment(firstTxId)
        s = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(),
            repo.recordsFlow.first(),
            repo.attendanceFlow.first(),
            repo.advancesFlow.first(),
            repo.paymentsFlow.first()
        ).first()
        assertEquals(10_000L, s.totalPaid)
        assertEquals(10_000L, s.remainingPayable)
        assertEquals(CrewBalanceStatus.PARTIALLY_PAID, s.balanceStatus)
    }

    @Test
    fun `acceptance test 11 - clear all data verifies PIN and preserves crew profiles`() = runTest {
        val ramesh = (repo.addOrUpdateCrew(null, "Ramesh", "9040721920", null) as CrewSaveResult.Success).crewId
        repo.saveFinalRecord(null, "25/12/2026", 50_000, 15_000, 5_000, 5_000, 1_000, 2_000, listOf(ramesh))
        repo.saveAdvance(null, ramesh, 2_000, "25/12/2026", null)
        repo.saveCrewPayment(null, ramesh, "26/12/2026", 1_000, 500, 0, "Partial")

        assertFalse(repo.verifyDataClearPin("9999"))
        assertTrue(repo.verifyDataClearPin("1234"))
        assertTrue(repo.verifyDataClearPin("0000"))

        repo.clearAllFinancialDataPreservingCrew()

        val crewAfter = repo.crewFlow.first()
        assertEquals(1, crewAfter.size)
        assertEquals("Ramesh", crewAfter.first().fullName)
        assertEquals("9040721920", crewAfter.first().mobileNumber)

        val dash = FinancialCalculator.computeDashboardSummary(
            crewAfter,
            repo.recordsFlow.first(),
            repo.attendanceFlow.first(),
            repo.advancesFlow.first(),
            repo.paymentsFlow.first()
        )
        assertEquals(0L, dash.fullAmountTotal)
        assertEquals(0L, dash.ownerAmountTotal)
        assertEquals(0L, dash.eachCrewAmountTotal)
        assertEquals(0L, dash.totalAdvance)
        assertEquals(0L, dash.totalPaid)
        assertEquals(1, dash.totalCrewCount)

        assertTrue(repo.changeDataClearPin("1234", "5678"))
        assertFalse(repo.verifyDataClearPin("1234"))
        assertTrue(repo.verifyDataClearPin("5678"))
    }

    @Test
    fun `v1_1 backup filename, v2 round trip, and v1 backward compatibility`() = runTest {
        // Filename pattern: MY_CREW_<DayName>_<DD-MM-YYYY>.json
        val cal = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 26) }
        val fileName = BackupCodec.generateExportFilename(cal.time)
        assertTrue(fileName.matches(Regex("""^MY_CREW_[A-Za-z]+_\d{2}-\d{2}-\d{4}\.json$""")))
        assertEquals("MY_CREW_Saturday_26-12-2026.json", fileName)

        // v2 round trip preserves payments, beep, and appLanguage
        val ramesh = (repo.addOrUpdateCrew(null, "Ramesh", "9040721920", null) as CrewSaveResult.Success).crewId
        repo.saveFinalRecord(null, "25/12/2026", 40_000, 12_000, 4_000, 3_000, 500, 1_500, listOf(ramesh))
        repo.saveAdvance(null, ramesh, 1_000, "25/12/2026", "Net repair")
        repo.saveCrewPayment(null, ramesh, "26/12/2026", 1_500, 500, 0, "Split")
        repo.updateSettings { it.copy(beepSoundEnabled = false, appLanguage = WordsLanguage.TELUGU) }

        val jsonV2 = repo.exportBackupJson()
        repo.clearAllFinancialDataPreservingCrew()
        assertEquals(0, repo.paymentsFlow.first().size)

        repo.restoreBackupJson(context, jsonV2)
        val dash = FinancialCalculator.computeDashboardSummary(
            repo.crewFlow.first(),
            repo.recordsFlow.first(),
            repo.attendanceFlow.first(),
            repo.advancesFlow.first(),
            repo.paymentsFlow.first()
        )
        assertEquals(40_000L, dash.fullAmountTotal)
        assertEquals(4_000L, dash.eachCrewAmountTotal)
        assertEquals(1_000L, dash.totalAdvance)
        assertEquals(2_000L, dash.totalPaid)
        assertEquals(1, dash.totalCrewCount)
        val settingsAfterV2 = repo.settingsFlow.first()
        assertFalse(settingsAfterV2.beepSoundEnabled)
        assertEquals(WordsLanguage.TELUGU, settingsAfterV2.appLanguage)

        // v1 backup without payments, beepSoundEnabled, appLanguage preserves current appLanguage & beep default
        val legacyV1Json = """
            {
              "app": "MY_CREW",
              "version": 1,
              "crew": [
                {"crewId": 1, "fullName": "Legacy Crew", "mobileNumber": "9000000000", "isArchived": false, "createdAt": 100, "updatedAt": 100}
              ],
              "records": [
                {"recordId": 1, "recordNumber": 1, "status": "SAVED", "date": "20/12/2026", "fullAmount": 10000, "ownerAmount": 5000, "eachCrewAmount": 2000, "savukariLabham": 1000, "createdAt": 100, "updatedAt": 100}
              ],
              "attendance": [
                {"attendanceId": 1, "recordId": 1, "crewId": 1, "crewNameSnapshot": "Legacy Crew", "serialNumber": 1, "allocatedIncome": 2000}
              ],
              "advances": [],
              "settings": {
                "inWordsEnabled": true,
                "inWordsLanguage": "EN",
                "ownerSahukariTotalEnabled": false,
                "microphoneEnabled": true,
                "dataClearPin": "1234"
              }
            }
        """.trimIndent()
        repo.restoreBackupJson(context, legacyV1Json)
        val restoredSettings = repo.settingsFlow.first()
        assertEquals(WordsLanguage.TELUGU, restoredSettings.appLanguage) // preserved!
        assertFalse(restoredSettings.beepSoundEnabled) // preserved because missing in v1 backup!
        assertEquals(0, repo.paymentsFlow.first().size)
        assertEquals(1, repo.crewFlow.first().size)
    }

    @Test
    fun `v1_1 room migration 1 to 2 preserves existing data and adds new schema`() {
        val dbFile = File(context.cacheDir, "migration_test_v1_v2.db")
        if (dbFile.exists()) dbFile.delete()

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbFile.absolutePath)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE `crew` (
                            `crew_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `full_name` TEXT NOT NULL,
                            `mobile_number` TEXT,
                            `profile_photo` TEXT,
                            `is_archived` INTEGER NOT NULL,
                            `created_at` INTEGER NOT NULL,
                            `updated_at` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE `app_settings` (
                            `id` INTEGER NOT NULL,
                            `in_words_enabled` INTEGER NOT NULL,
                            `in_words_language` TEXT NOT NULL,
                            `owner_sahukari_total_enabled` INTEGER NOT NULL,
                            `microphone_enabled` INTEGER NOT NULL,
                            `data_clear_pin` TEXT NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL("INSERT INTO `crew` VALUES (1, 'Suresh', '9876543210', NULL, 0, 1000, 1000)")
                    db.execSQL("INSERT INTO `app_settings` VALUES (1, 1, 'EN', 1, 1, '1234')")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val supportDb = helper.writableDatabase
        MyCrewDatabase.MIGRATION_1_2.migrate(supportDb)

        supportDb.query("SELECT full_name FROM crew WHERE crew_id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Suresh", c.getString(0))
        }
        supportDb.query("SELECT beep_sound_enabled, app_language FROM app_settings WHERE id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(1, c.getInt(0))
            assertEquals("EN", c.getString(1))
        }
        supportDb.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name='crew_payment_transactions'"
        ).use { c ->
            assertTrue(c.moveToFirst())
        }
        helper.close()
        dbFile.delete()
    }
}
