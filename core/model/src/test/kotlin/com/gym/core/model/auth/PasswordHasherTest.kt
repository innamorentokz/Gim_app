package com.gym.core.model.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// [START:TASK-030] Unit tests for PasswordHasher verifying PBKDF2 and backward-compatible SHA-256
class PasswordHasherTest {

    @Test
    fun testPbkdf2HashAndVerify() {
        val password = "StrongPassword#2026"
        val hash = PasswordHasher.hashPassword(password)

        assertTrue(hash.startsWith("pbkdf2$10000$"))
        assertTrue(PasswordHasher.verifyPassword(password, hash))
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", hash))
    }

    @Test
    fun testBackwardCompatibleLegacySha256Verification() {
        // Legacy 2-part format: <saltHex>$<sha256Hex>
        // Salt: "0123456789abcdef0123456789abcdef"
        val salt = "0123456789abcdef0123456789abcdef"
        val password = "LegacyPassword123"
        // Compute SHA-256 of salt + password:
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val combined = "$salt$password".toByteArray(Charsets.UTF_8)
        val hashHex = digest.digest(combined).joinToString("") { String.format("%02x", it) }
        val legacyHash = "$salt$$hashHex"

        assertTrue(PasswordHasher.verifyPassword(password, legacyHash))
        assertFalse(PasswordHasher.verifyPassword("IncorrectPassword", legacyHash))
    }

    @Test
    fun testInvalidOrBlankHashReturnsFalse() {
        assertFalse(PasswordHasher.verifyPassword("pass", null))
        assertFalse(PasswordHasher.verifyPassword("pass", ""))
        assertFalse(PasswordHasher.verifyPassword("pass", "malformed_hash"))
    }
}
// [END:TASK-030]
