package com.gym.core.model.auth

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// [START:TASK-030] Hardened PBKDF2WithHmacSHA256 password hasher with backward-compatible SHA-256 support
object PasswordHasher {
    private const val SALT_BYTES_COUNT = 16
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256

    fun hashPassword(password: String): String {
        val random = SecureRandom()
        val saltBytes = ByteArray(SALT_BYTES_COUNT)
        random.nextBytes(saltBytes)
        val saltHex = bytesToHex(saltBytes)
        val hashHex = computePbkdf2(password, saltBytes, ITERATIONS, KEY_LENGTH_BITS)
        return "pbkdf2$$ITERATIONS$$saltHex$$hashHex"
    }

    fun verifyPassword(password: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrBlank()) return false
        val parts = storedHash.split('$')
        return when {
            // PBKDF2 format: pbkdf2$<iterations>$<saltHex>$<hashHex>
            parts.size == 4 && parts[0] == "pbkdf2" -> {
                val iterations = parts[1].toIntOrNull() ?: return false
                val saltBytes = hexToBytes(parts[2]) ?: return false
                val expectedHashHex = parts[3]
                val computedHashHex = computePbkdf2(password, saltBytes, iterations, KEY_LENGTH_BITS)
                slowEquals(expectedHashHex, computedHashHex)
            }
            // Backward-compatibility format: <saltHex>$<sha256Hex>
            parts.size == 2 -> {
                val saltHex = parts[0]
                val expectedHashHex = parts[1]
                val computedHashHex = computeSha256(saltHex, password)
                slowEquals(expectedHashHex, computedHashHex)
            }
            else -> false
        }
    }

    private fun computePbkdf2(password: String, salt: ByteArray, iterations: Int, keyLengthBits: Int): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, keyLengthBits)
        val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hashBytes = skf.generateSecret(spec).encoded
        return bytesToHex(hashBytes)
    }

    private fun computeSha256(salt: String, input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$salt$input".toByteArray(Charsets.UTF_8)
        val hashBytes = digest.digest(combined)
        return bytesToHex(hashBytes)
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return try {
            ByteArray(hex.length / 2) { i ->
                hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun slowEquals(a: String, b: String): Boolean {
        var diff = a.length xor b.length
        val len = minOf(a.length, b.length)
        for (i in 0 until len) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}
// [END:TASK-030]
