package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.CrewSaveResult
import com.example.data.MyCrewRepository
import com.example.data.local.MyCrewDatabase
import com.example.data.local.RecordEntity
import com.example.data.local.RecordStatus
import com.example.domain.DashboardReportType
import com.example.domain.FinancialCalculator
import com.example.domain.RecordCalcFieldError
import com.example.domain.RecordCalculator
import com.example.domain.RecordCalculatorOutcome
import com.example.domain.RecordSortOption
import com.example.domain.RecordWithAttendance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MyCrewV12Test {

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
    fun `calculator exact PRD example 50000 with 10 crew and 10 percent`() {
        val outcome = RecordCalculator.calculate("50000", "10", 10.0)
        assertTrue(outcome is RecordCalculatorOutcome.Success)
        val r = (outcome as RecordCalculatorOutcome.Success).result
        assertEquals(5_000L, r.sahukariRounded)
        assertEquals(45_000L, r.remainingRounded)
        assertEquals(22_500L, r.ownerRounded)
        assertEquals(22_500L, r.totalCrewShareRounded)
        assertEquals(2_250L, r.eachCrewRounded)
        assertEquals(22_500L, r.crewDistributedTotal)
        assertEquals(0L, r.crewRoundingDifference)
        assertFalse(r.hasFractionalDistribution)

        val prefill = r.toPrefill()
        assertEquals(50_000L, prefill.fullAmount)
        assertEquals(5_000L, prefill.savukariLabham)
        assertEquals(22_500L, prefill.ownerAmount)
        assertEquals(2_250L, prefill.eachCrewAmount)
        assertEquals(10, prefill.totalCrewLimit)
    }

    @Test
    fun `calculator fractional distribution remains traceable and reconciled`() {
        val outcome = RecordCalculator.calculate("50000", "7", 10.0)
        assertTrue(outcome is RecordCalculatorOutcome.Success)
        val r = (outcome as RecordCalculatorOutcome.Success).result
        assertEquals(5_000L, r.sahukariRounded)
        assertEquals(45_000L, r.remainingRounded)
        assertEquals(22_500L, r.ownerRounded)
        assertEquals(22_500L, r.totalCrewShareRounded)
        assertEquals(0, r.eachCrewExact.compareTo(BigDecimal("3214.29")))
        assertEquals(3_214L, r.eachCrewRounded)
        assertEquals(22_498L, r.crewDistributedTotal)
        assertEquals(2L, r.crewRoundingDifference)
        assertTrue(r.hasFractionalDistribution)
        assertEquals(r.remainingRounded, r.ownerRounded + r.totalCrewShareRounded)
    }

    @Test
    fun `calculator handles custom percentages and rejects invalid inputs`() {
        val zeroPct = (RecordCalculator.calculate("20000", "4", 0.0) as RecordCalculatorOutcome.Success).result
        assertEquals(0L, zeroPct.sahukariRounded)
        assertEquals(10_000L, zeroPct.ownerRounded)
        assertEquals(2_500L, zeroPct.eachCrewRounded)

        val hundredPct = (RecordCalculator.calculate("20000", "4", 100.0) as RecordCalculatorOutcome.Success).result
        assertEquals(20_000L, hundredPct.sahukariRounded)
        assertEquals(0L, hundredPct.remainingRounded)
        assertEquals(0L, hundredPct.ownerRounded)
        assertEquals(0L, hundredPct.eachCrewRounded)

        val custom = (RecordCalculator.calculate("40,000", "5", 12.5) as RecordCalculatorOutcome.Success).result
        assertEquals(5_000L, custom.sahukariRounded)
        assertEquals(35_000L, custom.remainingRounded)
        assertEquals(17_500L, custom.ownerRounded)
        assertEquals(3_500L, custom.eachCrewRounded)

        val blankBoth = RecordCalculator.calculate("", "", 10.0) as RecordCalculatorOutcome.Invalid
        assertEquals(RecordCalcFieldError.REQUIRED_AMOUNT, blankBoth.fullAmountError)
        assertEquals(RecordCalcFieldError.REQUIRED_CREW, blankBoth.totalCrewError)

        val zeroBoth = RecordCalculator.calculate("0", "0", 10.0) as RecordCalculatorOutcome.Invalid
        assertEquals(RecordCalcFieldError.AMOUNT_MUST_BE_POSITIVE, zeroBoth.fullAmountError)
        assertEquals(RecordCalcFieldError.CREW_MUST_BE_POSITIVE, zeroBoth.totalCrewError)

        val negativeAndDecimalCrew = RecordCalculator.calculate("-100", "2.5", 10.0) as RecordCalculatorOutcome.Invalid
        assertEquals(RecordCalcFieldError.AMOUNT_MUST_BE_POSITIVE, negativeAndDecimalCrew.fullAmountError)
        assertEquals(RecordCalcFieldError.INVALID_WHOLE_CREW, negativeAndDecimalCrew.totalCrewError)

        val nonNumeric = RecordCalculator.calculate("abc", "xyz", 10.0) as RecordCalculatorOutcome.Invalid
        assertEquals(RecordCalcFieldError.INVALID_AMOUNT, nonNumeric.fullAmountError)
        assertEquals(RecordCalcFieldError.INVALID_WHOLE_CREW, nonNumeric.totalCrewError)

        assertEquals(10.0, RecordCalculator.parsePercent("10")!!, 0.001)
        assertEquals(12.5, RecordCalculator.parsePercent("12.5")!!, 0.001)
        assertEquals(0.0, RecordCalculator.parsePercent("0")!!, 0.001)
        assertEquals(100.0, RecordCalculator.parsePercent("100")!!, 0.001)
        assertNull(RecordCalculator.parsePercent("-1"))
        assertNull(RecordCalculator.parsePercent("100.01"))
        assertNull(RecordCalculator.parsePercent("abc"))
        assertEquals("12.5%", RecordCalculator.formatPercent(12.5))
        assertEquals("10%", RecordCalculator.formatPercent(10.0))
    }

    @Test
    fun `records sorting respects exact 4 options including latest createdAt over serial number`() {
        val r1 = RecordWithAttendance(
            record = RecordEntity(recordId = 1, recordNumber = 1, fullAmount = 30_000, ownerAmount = 10_000, eachCrewAmount = 2_000, savukariLabham = 3_000, status = RecordStatus.SAVED, createdAt = 3000L),
            attendance = emptyList()
        )
        val r2 = RecordWithAttendance(
            record = RecordEntity(recordId = 2, recordNumber = 2, fullAmount = 50_000, ownerAmount = 20_000, eachCrewAmount = 3_000, savukariLabham = 5_000, status = RecordStatus.SAVED, createdAt = 1000L),
            attendance = emptyList()
        )
        val r3 = RecordWithAttendance(
            record = RecordEntity(recordId = 3, recordNumber = 3, fullAmount = 15_000, ownerAmount = 5_000, eachCrewAmount = 1_000, savukariLabham = 1_500, status = RecordStatus.SAVED, createdAt = 2000L),
            attendance = emptyList()
        )
        val list = listOf(r2, r3, r1)

        assertEquals(listOf(1, 2, 3), RecordCalculator.sortRecords(list, RecordSortOption.SERIAL_ASC).map { it.record.recordNumber })
        assertEquals(listOf(1, 3, 2), RecordCalculator.sortRecords(list, RecordSortOption.LATEST_CREATED).map { it.record.recordNumber })
        assertEquals(listOf(2, 1, 3), RecordCalculator.sortRecords(list, RecordSortOption.HIGH_AMOUNT).map { it.record.recordNumber })
        assertEquals(listOf(3, 1, 2), RecordCalculator.sortRecords(list, RecordSortOption.LOW_AMOUNT).map { it.record.recordNumber })
    }

    @Test
    fun `trip counts, advance list filter, full payment check condition, and dashboard report reconciliation`() = runTest {
        val c1 = (repo.addOrUpdateCrew(null, "Ramesh", "9876543210", null) as CrewSaveResult.Success).crewId
        val c2 = (repo.addOrUpdateCrew(null, "Suresh", null, null) as CrewSaveResult.Success).crewId
        val c3 = (repo.addOrUpdateCrew(null, "Kiran", null, null) as CrewSaveResult.Success).crewId

        // Record 1: Full 50k, Owner 20k, Savukari 5k (10%), Remaining 2k, Crew c1+c2 each 10k
        val rec1 = repo.saveFinalRecord(null, "26/12/2026", 50_000, 20_000, 10_000, 5_000, 2_000, 3_000, listOf(c1, c2))
        // Record 2: Full 40k, Owner 15k, Savukari 6k (15%), Remaining null, Crew c1 each 5k
        repo.saveFinalRecord(null, "27/12/2026", 40_000, 15_000, 5_000, 6_000, null, null, listOf(c1))
        // Draft should be excluded from trip count and dashboard reports
        repo.saveDraftRecord(null, "28/12/2026", 99_000, 40_000, 20_000, 9_000, 5_000, 1_000, listOf(c1, c2, c3))

        // Advance only for c2 (10k equal to earned -> NO full payment check mark because totalPaid == 0L)
        repo.saveAdvance(null, c2, 10_000, "26/12/2026", "Advance equals income")
        // Payment for c1 (full 15k -> check mark SHOULD appear)
        repo.saveCrewPayment(null, c1, "27/12/2026", 10_000, 5_000, 0, "Settled")

        val crew = repo.crewFlow.first()
        val recs = repo.recordsFlow.first()
        val att = repo.attendanceFlow.first()
        val adv = repo.advancesFlow.first()
        val pay = repo.paymentsFlow.first()

        val summaries = FinancialCalculator.computeCrewSummaries(crew, recs, att, adv, pay).associateBy { it.crew.crewId }
        assertEquals(2, summaries[c1]!!.attendanceCount)
        assertEquals(1, summaries[c2]!!.attendanceCount)
        assertEquals(0, summaries[c3]!!.attendanceCount)

        // Advance summary includes only non-zero advance crew
        val withAdvance = summaries.values.filter { it.totalAdvance != 0L }
        assertEquals(listOf(c2), withAdvance.map { it.crew.crewId })

        // Full payment check condition: ONLY c1 (remainingPayable == 0L && totalPaid > 0L)
        assertTrue(summaries[c1]!!.remainingPayable == 0L && summaries[c1]!!.totalPaid > 0L)
        assertFalse(summaries[c2]!!.remainingPayable == 0L && summaries[c2]!!.totalPaid > 0L)
        assertFalse(summaries[c3]!!.remainingPayable == 0L && summaries[c3]!!.totalPaid > 0L)

        // Reconcile all 4 dashboard reports with DashboardSummary totals
        val dash = FinancialCalculator.computeDashboardSummary(crew, recs, att, adv, pay)
        val savedWithAtt = recs.filter { it.status == RecordStatus.SAVED }.map { r ->
            RecordWithAttendance(r, att.filter { it.recordId == r.recordId }.sortedBy { it.serialNumber })
        }

        // Even if settings percentage changes to 25%, historical report % stays derived from saved amounts
        repo.updateSettings { it.copy(sahukariPercent = 25.0) }

        val sahukariReport = RecordCalculator.buildDashboardReport(DashboardReportType.SAHUKARI_LABHAM, savedWithAtt)
        assertEquals(dash.savukariLabhamTotal, sahukariReport.totalAmount)
        val pctByRecId = sahukariReport.items.associate { it.record.record.recordId to it.historicalSahukariPercent }
        assertEquals(10.0, pctByRecId[rec1]!!, 0.01)
        assertEquals(15.0, sahukariReport.items.first { it.record.record.recordId != rec1 }.historicalSahukariPercent!!, 0.01)

        val ownerReport = RecordCalculator.buildDashboardReport(DashboardReportType.OWNER_AMOUNT, savedWithAtt)
        assertEquals(dash.ownerAmountTotal, ownerReport.totalAmount)
        assertEquals(2, ownerReport.items.size)

        val crewIncomeReport = RecordCalculator.buildDashboardReport(DashboardReportType.TOTAL_CREW_INCOME, savedWithAtt)
        assertEquals(dash.eachCrewAmountTotal, crewIncomeReport.totalAmount)
        assertEquals(2, crewIncomeReport.items.size)

        val remainingReport = RecordCalculator.buildDashboardReport(DashboardReportType.REMAINING_MIGLI, savedWithAtt)
        assertEquals(dash.remainingMigliTotal, remainingReport.totalAmount)
        assertEquals(1, remainingReport.items.size)
        assertEquals(2_000L, remainingReport.items.first().categoryAmount)

        // Deleting record updates trip counts immediately
        repo.deleteRecord(rec1)
        val summariesAfterDelete = FinancialCalculator.computeCrewSummaries(
            repo.crewFlow.first(), repo.recordsFlow.first(), repo.attendanceFlow.first(), repo.advancesFlow.first(), repo.paymentsFlow.first()
        ).associateBy { it.crew.crewId }
        assertEquals(1, summariesAfterDelete[c1]!!.attendanceCount)
        assertEquals(0, summariesAfterDelete[c2]!!.attendanceCount)
    }

    @Test
    fun `v1_2 room migration 2 to 3 preserves existing data and defaults sahukari percent to 10`() {
        val dbFile = File(context.cacheDir, "migration_test_v2_v3.db")
        if (dbFile.exists()) dbFile.delete()

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbFile.absolutePath)
            .callback(object : SupportSQLiteOpenHelper.Callback(2) {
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
                            `beep_sound_enabled` INTEGER NOT NULL DEFAULT 1,
                            `app_language` TEXT NOT NULL DEFAULT 'EN',
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL("INSERT INTO `crew` VALUES (1, 'Ravi', '9040721920', NULL, 0, 1000, 1000)")
                    db.execSQL("INSERT INTO `app_settings` VALUES (1, 1, 'TE', 1, 1, '1234', 1, 'TE')")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val supportDb = helper.writableDatabase
        MyCrewDatabase.MIGRATION_2_3.migrate(supportDb)

        supportDb.query("SELECT full_name FROM crew WHERE crew_id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Ravi", c.getString(0))
        }
        supportDb.query("SELECT app_language, sahukari_percent FROM app_settings WHERE id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("TE", c.getString(0))
            assertEquals(10.0, c.getDouble(1), 0.001)
        }
        helper.close()
        dbFile.delete()
    }

    @Test
    fun `v1_2 backup v3 round trip and v2 backward compatibility for sahukariPercent`() = runTest {
        repo.updateSettings { it.copy(sahukariPercent = 12.5) }
        val jsonV3 = repo.exportBackupJson()

        repo.updateSettings { it.copy(sahukariPercent = 5.0) }
        repo.restoreBackupJson(context, jsonV3)
        assertEquals(12.5, repo.settingsFlow.first().sahukariPercent, 0.001)

        // Legacy v2 JSON without sahukariPercent preserves existing setting safely
        val legacyV2Json = """
            {
              "app": "MY_CREW",
              "version": 2,
              "crew": [],
              "records": [],
              "attendance": [],
              "advances": [],
              "payments": [],
              "settings": {
                "inWordsEnabled": true,
                "inWordsLanguage": "EN",
                "ownerSahukariTotalEnabled": true,
                "microphoneEnabled": true,
                "beepSoundEnabled": true,
                "appLanguage": "EN"
              }
            }
        """.trimIndent()
        repo.restoreBackupJson(context, legacyV2Json)
        assertNotNull(repo.settingsFlow.first().sahukariPercent)
        assertEquals(12.5, repo.settingsFlow.first().sahukariPercent, 0.001)
    }
}
