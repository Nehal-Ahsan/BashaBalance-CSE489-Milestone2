package com.bashabalance.app.util

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object Passwords {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hash(password: CharArray, salt: String): String {
        val spec = PBEKeySpec(password, Base64.getDecoder().decode(salt), ITERATIONS, KEY_LENGTH)
        return try {
            Base64.getEncoder().encodeToString(
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            )
        } finally {
            spec.clearPassword()
        }
    }

    fun matches(password: CharArray, salt: String, storedHash: String): Boolean =
        MessageDigest.isEqual(
            Base64.getDecoder().decode(hash(password, salt)),
            Base64.getDecoder().decode(storedHash)
        )
}

class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("session", Context.MODE_PRIVATE)
    val userId: Long get() = prefs.getLong("user_id", -1L)
    fun login(id: Long) = prefs.edit().putLong("user_id", id).apply()
    fun logout() = prefs.edit().remove("user_id").apply()
}
