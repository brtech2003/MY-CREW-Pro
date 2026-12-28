package com.example.domain

import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

object PinSecurity {
    private val DEFAULT_PINS = setOf("1234", "0000")

    fun hashPin(pin: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val digest = sha256(saltB64 + ":" + pin.trim())
        return "$saltB64:$digest"
    }

    fun verifyPin(inputPin: String, storedHash: String?): Boolean {
        val clean = inputPin.trim()
        if (clean.isEmpty()) return false
        if (storedHash.isNullOrBlank()) {
            return clean in DEFAULT_PINS
        }
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        val saltB64 = parts[0]
        val expected = parts[1]
        val actual = sha256("$saltB64:$clean")
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            actual.toByteArray(Charsets.UTF_8)
        )
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
