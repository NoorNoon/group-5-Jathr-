package com.example.jather

import com.example.jather.data.security.PasswordHasher
import org.junit.Assert.*
import org.junit.Test

class AuthUnitTest {

    @Test
    fun testPasswordHashingAndVerification() {
        val password = "SecurePassword123!"
        val (hash, salt) = PasswordHasher.hashPassword(password)

        assertNotNull(hash)
        assertNotNull(salt)
        assertTrue(PasswordHasher.verifyPassword(password, hash, salt))
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", hash, salt))
    }
}
