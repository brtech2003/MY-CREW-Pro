package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val DISPLAY_PATTERN = "dd/MM/yyyy"

    fun todayFormatted(): String {
        val sdf = SimpleDateFormat(DISPLAY_PATTERN, Locale.ENGLISH)
        return sdf.format(Date())
    }

    fun formatMillis(millis: Long): String {
        val sdf = SimpleDateFormat(DISPLAY_PATTERN, Locale.ENGLISH)
        return sdf.format(Date(millis))
    }

    fun parseToMillis(dateStr: String): Long? {
        if (!isValidDateOrBlank(dateStr) || dateStr.isBlank()) return null
        return try {
            val sdf = SimpleDateFormat(DISPLAY_PATTERN, Locale.ENGLISH).apply {
                isLenient = false
            }
            sdf.parse(dateStr.trim())?.time
        } catch (_: Exception) {
            null
        }
    }

    fun isValidDateOrBlank(dateStr: String): Boolean {
        val trimmed = dateStr.trim()
        if (trimmed.isEmpty()) return true
        if (!Regex("""^\d{2}/\d{2}/\d{4}$""").matches(trimmed)) return false
        return try {
            val sdf = SimpleDateFormat(DISPLAY_PATTERN, Locale.ENGLISH).apply {
                isLenient = false
            }
            val parsed = sdf.parse(trimmed) ?: return false
            val cal = Calendar.getInstance().apply { time = parsed }
            val year = cal.get(Calendar.YEAR)
            year in 2000..2100
        } catch (_: Exception) {
            false
        }
    }

    fun sanitizePhoneForDial(phone: String?): String? {
        if (phone.isNullOrBlank()) return null
        val cleaned = phone.filter { it.isDigit() || it == '+' }
        val digitCount = cleaned.count { it.isDigit() }
        return if (digitCount >= 7) cleaned else null
    }

    fun isValidOptionalPhone(phone: String): Boolean {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) return true
        val cleaned = trimmed.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }
        if (cleaned.length != trimmed.length) return false
        val digits = trimmed.count { it.isDigit() }
        return digits in 10..13
    }

    fun sanitizeDigitsOnly(input: String): String {
        return input.filter { it.isDigit() }.take(12)
    }
}
