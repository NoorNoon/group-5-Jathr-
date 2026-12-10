package com.example.jather.data.security

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERATIONS = 65536
    private const val KEY_LENGTH = 256
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"

    fun hashPassword(password: String): Pair<String, String> {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        val hash = factory.generateSecret(spec).encoded
        val encoder = Base64.getEncoder()
        val saltBase64 = encoder.encodeToString(salt)
        val hashBase64 = encoder.encodeToString(hash)
        return Pair(hashBase64, saltBase64)
    }

    fun verifyPassword(password: String, storedHash: String, storedSalt: String): Boolean {
        try {
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(storedSalt)
            val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            val hash = factory.generateSecret(spec).encoded
            val hashBase64 = Base64.getEncoder().encodeToString(hash)
            return hashBase64 == storedHash
        } catch (e: Exception) {
            return false
        }
    }
}
