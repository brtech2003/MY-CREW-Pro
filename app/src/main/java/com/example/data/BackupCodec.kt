package com.example.data

import android.content.Context
import android.util.Base64
import com.example.data.local.AdvanceTransactionEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CrewEntity
import com.example.data.local.CrewPaymentTransactionEntity
import com.example.data.local.RecordCrewAttendanceEntity
import com.example.data.local.RecordEntity
import com.example.data.local.RecordStatus
import com.example.data.local.WordsLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BackupBundle(
    val crew: List<CrewEntity>,
    val records: List<RecordEntity>,
    val attendance: List<RecordCrewAttendanceEntity>,
    val advances: List<AdvanceTransactionEntity>,
    val payments: List<CrewPaymentTransactionEntity>,
    val settings: AppSettingsEntity,
    val hadBeepSetting: Boolean,
    val hadAppLanguageSetting: Boolean,
    val hadSahukariPercentSetting: Boolean = false
)

object BackupCodec {
    private const val BACKUP_VERSION = 3

    /**
     * Generates export filename matching PRD v1.1 §11.1:
     * MY_CREW_<DayName>_<DD-MM-YYYY>.json (e.g., MY_CREW_Friday_26-12-2026.json)
     */
    fun generateExportFilename(date: Date = Date()): String {
        val dayName = SimpleDateFormat("EEEE", Locale.ENGLISH).format(date)
        val datePart = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH).format(date)
        return "MY_CREW_${dayName}_${datePart}.json"
    }

    fun encode(
        crew: List<CrewEntity>,
        records: List<RecordEntity>,
        attendance: List<RecordCrewAttendanceEntity>,
        advances: List<AdvanceTransactionEntity>,
        payments: List<CrewPaymentTransactionEntity>,
        settings: AppSettingsEntity
    ): String {
        val root = JSONObject().apply {
            put("app", "MY_CREW")
            put("version", BACKUP_VERSION)
            put("exportedAt", System.currentTimeMillis())

            put("crew", JSONArray().apply {
                crew.forEach { member ->
                    put(JSONObject().apply {
                        put("crewId", member.crewId)
                        put("fullName", member.fullName)
                        put("mobileNumber", member.mobileNumber ?: JSONObject.NULL)
                        put("createdAt", member.createdAt)
                        put("updatedAt", member.updatedAt)
                        put("isArchived", member.isArchived)
                        val photoB64 = member.profilePhoto?.let { path ->
                            val f = File(path)
                            if (f.exists() && f.length() <= 1_500_000L) {
                                Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)
                            } else {
                                null
                            }
                        }
                        put("photoBase64", photoB64 ?: JSONObject.NULL)
                    })
                }
            })

            put("records", JSONArray().apply {
                records.forEach { r ->
                    put(JSONObject().apply {
                        put("recordId", r.recordId)
                        put("recordNumber", r.recordNumber)
                        put("date", r.date ?: JSONObject.NULL)
                        put("fullAmount", r.fullAmount)
                        put("ownerAmount", r.ownerAmount)
                        put("eachCrewAmount", r.eachCrewAmount)
                        put("savukariLabham", r.savukariLabham)
                        put("remainingMigli", r.remainingMigli ?: JSONObject.NULL)
                        put("expansionKharchu", r.expansionKharchu ?: JSONObject.NULL)
                        put("status", r.status)
                        put("draftCrewIds", r.draftCrewIds ?: JSONObject.NULL)
                        put("createdAt", r.createdAt)
                        put("updatedAt", r.updatedAt)
                    })
                }
            })

            put("attendance", JSONArray().apply {
                attendance.forEach { a ->
                    put(JSONObject().apply {
                        put("attendanceId", a.attendanceId)
                        put("recordId", a.recordId)
                        put("crewId", a.crewId)
                        put("crewNameSnapshot", a.crewNameSnapshot)
                        put("serialNumber", a.serialNumber)
                        put("allocatedIncome", a.allocatedIncome)
                    })
                }
            })

            put("advances", JSONArray().apply {
                advances.forEach { adv ->
                    put(JSONObject().apply {
                        put("advanceId", adv.advanceId)
                        put("crewId", adv.crewId)
                        put("amount", adv.amount)
                        put("date", adv.date)
                        put("notes", adv.notes ?: JSONObject.NULL)
                        put("createdAt", adv.createdAt)
                        put("updatedAt", adv.updatedAt)
                    })
                }
            })

            put("payments", JSONArray().apply {
                payments.forEach { p ->
                    put(JSONObject().apply {
                        put("transactionId", p.transactionId)
                        put("crewId", p.crewId)
                        put("paymentDate", p.paymentDate)
                        put("upiAmount", p.upiAmount)
                        put("cashAmount", p.cashAmount)
                        put("bankTransferAmount", p.bankTransferAmount)
                        put("totalPaid", p.totalPaid)
                        put("notes", p.notes ?: JSONObject.NULL)
                        put("createdAt", p.createdAt)
                        put("updatedAt", p.updatedAt)
                    })
                }
            })

            put("settings", JSONObject().apply {
                put("inWordsEnabled", settings.inWordsEnabled)
                put("inWordsLanguage", settings.inWordsLanguage)
                put("ownerSahukariTotalEnabled", settings.ownerSahukariTotalEnabled)
                put("microphoneEnabled", settings.microphoneEnabled)
                put("clearDataPinHash", settings.clearDataPinHash ?: JSONObject.NULL)
                put("beepSoundEnabled", settings.beepSoundEnabled)
                put("appLanguage", settings.appLanguage)
                put("sahukariPercent", settings.sahukariPercent)
            })
        }
        return root.toString(2)
    }

    fun decode(context: Context, jsonText: String): BackupBundle {
        val root = JSONObject(jsonText)
        require(root.optString("app") == "MY_CREW") {
            "This file is not a valid MY CREW backup."
        }

        val photosDir = File(context.filesDir, "crew_photos").apply { mkdirs() }

        val crewArr = root.getJSONArray("crew")
        val crew = (0 until crewArr.length()).map { i ->
            val obj = crewArr.getJSONObject(i)
            val photoPath = obj.optStringOrNull("photoBase64")?.let { b64 ->
                runCatching {
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    val file = File(photosDir, "crew_${UUID.randomUUID()}.jpg")
                    file.writeBytes(bytes)
                    file.absolutePath
                }.getOrNull()
            }
            CrewEntity(
                crewId = obj.getLong("crewId"),
                profilePhoto = photoPath,
                fullName = obj.getString("fullName"),
                mobileNumber = obj.optStringOrNull("mobileNumber"),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                isArchived = obj.optBoolean("isArchived", false)
            )
        }

        val recArr = root.getJSONArray("records")
        val records = (0 until recArr.length()).map { i ->
            val obj = recArr.getJSONObject(i)
            RecordEntity(
                recordId = obj.getLong("recordId"),
                recordNumber = obj.optInt("recordNumber", 0),
                date = obj.optStringOrNull("date"),
                fullAmount = obj.getLong("fullAmount"),
                ownerAmount = obj.getLong("ownerAmount"),
                eachCrewAmount = obj.getLong("eachCrewAmount"),
                savukariLabham = obj.getLong("savukariLabham"),
                remainingMigli = obj.optLongOrNull("remainingMigli"),
                expansionKharchu = obj.optLongOrNull("expansionKharchu"),
                status = obj.optString("status", RecordStatus.SAVED),
                draftCrewIds = obj.optStringOrNull("draftCrewIds"),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        }

        val attArr = root.getJSONArray("attendance")
        val attendance = (0 until attArr.length()).map { i ->
            val obj = attArr.getJSONObject(i)
            RecordCrewAttendanceEntity(
                attendanceId = obj.getLong("attendanceId"),
                recordId = obj.getLong("recordId"),
                crewId = obj.getLong("crewId"),
                crewNameSnapshot = obj.getString("crewNameSnapshot"),
                serialNumber = obj.getInt("serialNumber"),
                allocatedIncome = obj.getLong("allocatedIncome")
            )
        }

        val advArr = root.getJSONArray("advances")
        val advances = (0 until advArr.length()).map { i ->
            val obj = advArr.getJSONObject(i)
            AdvanceTransactionEntity(
                advanceId = obj.getLong("advanceId"),
                crewId = obj.getLong("crewId"),
                amount = obj.getLong("amount"),
                date = obj.getString("date"),
                notes = obj.optStringOrNull("notes"),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        }

        // Backward compatible with v1 backups that do not contain "payments"
        val payArr = root.optJSONArray("payments")
        val payments = if (payArr != null) {
            (0 until payArr.length()).map { i ->
                val obj = payArr.getJSONObject(i)
                val upi = obj.optLong("upiAmount", 0L).coerceAtLeast(0L)
                val cash = obj.optLong("cashAmount", 0L).coerceAtLeast(0L)
                val bank = obj.optLong("bankTransferAmount", 0L).coerceAtLeast(0L)
                val total = (upi + cash + bank).takeIf { it > 0L } ?: obj.optLong("totalPaid", 0L).coerceAtLeast(0L)
                CrewPaymentTransactionEntity(
                    transactionId = obj.getLong("transactionId"),
                    crewId = obj.getLong("crewId"),
                    paymentDate = obj.optString("paymentDate", ""),
                    upiAmount = upi,
                    cashAmount = cash,
                    bankTransferAmount = bank,
                    totalPaid = total,
                    notes = obj.optStringOrNull("notes"),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            }
        } else {
            emptyList()
        }

        val sObj = root.optJSONObject("settings")
        val hadBeep = sObj != null && sObj.has("beepSoundEnabled")
        val hadAppLang = sObj != null && sObj.has("appLanguage")
        val hadSahukariPct = sObj != null && sObj.has("sahukariPercent") && !sObj.isNull("sahukariPercent")
        val settings = if (sObj != null) {
            AppSettingsEntity(
                id = 1,
                inWordsEnabled = sObj.optBoolean("inWordsEnabled", true),
                inWordsLanguage = sObj.optString("inWordsLanguage", WordsLanguage.ENGLISH),
                ownerSahukariTotalEnabled = sObj.optBoolean("ownerSahukariTotalEnabled", true),
                microphoneEnabled = sObj.optBoolean("microphoneEnabled", true),
                clearDataPinHash = sObj.optStringOrNull("clearDataPinHash"),
                beepSoundEnabled = sObj.optBoolean("beepSoundEnabled", true),
                appLanguage = sObj.optString("appLanguage", WordsLanguage.ENGLISH),
                sahukariPercent = if (hadSahukariPct) {
                    sObj.optDouble("sahukariPercent", 10.0).takeIf { !it.isNaN() }?.coerceIn(0.0, 100.0) ?: 10.0
                } else {
                    10.0
                }
            )
        } else {
            AppSettingsEntity()
        }

        return BackupBundle(
            crew = crew,
            records = records,
            attendance = attendance,
            advances = advances,
            payments = payments,
            settings = settings,
            hadBeepSetting = hadBeep,
            hadAppLanguageSetting = hadAppLang,
            hadSahukariPercentSetting = hadSahukariPct
        )
    }

    private fun JSONObject.optStringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).takeIf { it.isNotEmpty() }
    }

    private fun JSONObject.optLongOrNull(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        return optLong(key)
    }
}
