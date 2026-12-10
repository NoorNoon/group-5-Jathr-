package com.example.jather.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Handles secure password hashing using PBKDF2WithHmacSHA256 with a unique random salt
 * and constant-time verification to prevent timing attacks. Compatible with Android API 24+ and JVM tests.
 */
object PasswordHasher {
    private const val ITERATIONS = 65536
    private const val KEY_LENGTH = 256
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"

    private val BASE64_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private fun encodeBase64(data: ByteArray): String {
        val sb = StringBuilder()
        val len = data.size
        var i = 0
        while (i < len) {
            val b1 = data[i++].toInt() and 0xFF
            val b2 = if (i < len) data[i++].toInt() and 0xFF else -1
            val b3 = if (i < len) data[i++].toInt() and 0xFF else -1

            val v1 = b1 shr 2
            val v2 = ((b1 and 0x03) shl 4) or (if (b2 >= 0) b2 shr 4 else 0)
            val v3 = if (b2 >= 0) (((b2 and 0x0F) shl 2) or (if (b3 >= 0) b3 shr 6 else 0)) else -1
            val v4 = if (b3 >= 0) (b3 and 0x3F) else -1

            sb.append(BASE64_CHARS[v1])
            sb.append(BASE64_CHARS[v2])
            if (v3 >= 0) sb.append(BASE64_CHARS[v3]) else sb.append('=')
            if (v4 >= 0) sb.append(BASE64_CHARS[v4]) else sb.append('=')
        }
        return sb.toString()
    }

    private fun decodeBase64(s: String): ByteArray {
        val clean = s.trimEnd('=')
        val len = clean.length
        val outLen = len * 3 / 4
        val out = ByteArray(outLen)
        var outIdx = 0
        var i = 0
        while (i < len) {
            val c1 = BASE64_CHARS.indexOf(clean[i++])
            val c2 = if (i < len) BASE64_CHARS.indexOf(clean[i++]) else 0
            val c3 = if (i < len) BASE64_CHARS.indexOf(clean[i++]) else -1
            val c4 = if (i < len) BASE64_CHARS.indexOf(clean[i++]) else -1

            val b1 = (c1 shl 2) or (c2 shr 4)
            out[outIdx++] = b1.toByte()
            if (c3 >= 0) {
                val b2 = ((c2 and 0x0F) shl 4) or (c3 shr 2)
                if (outIdx < out.size) out[outIdx++] = b2.toByte()
            }
            if (c4 >= 0) {
                val b3 = ((c3 and 0x03) shl 6) or c4
                if (outIdx < out.size) out[outIdx++] = b3.toByte()
            }
        }
        return out.copyOf(outIdx)
    }

    fun hashPassword(password: String): Pair<String, String> {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        val hash = factory.generateSecret(spec).encoded
        return Pair(encodeBase64(hash), encodeBase64(salt))
    }

    fun verifyPassword(password: String, storedHash: String, storedSalt: String): Boolean {
        try {
            val salt = decodeBase64(storedSalt)
            val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            val hash = factory.generateSecret(spec).encoded
            val storedHashBytes = decodeBase64(storedHash)
            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(hash, storedHashBytes)
        } catch (e: Exception) {
            return false
        }
    }
}
