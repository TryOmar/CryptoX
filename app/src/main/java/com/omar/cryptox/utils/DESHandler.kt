package com.omar.cryptox.utils

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import java.security.MessageDigest
import kotlin.experimental.and

object DESHandler {
    private const val ALGORITHM = "DES"
    private const val TRANSFORMATION = "DES/ECB/PKCS5Padding"
    private const val BLOCK_SIZE = 8 // DES block size in bytes

    fun encrypt(text: String, keyStr: String): String {
        validateKey(keyStr)
        val key = createKey(keyStr)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val encryptedBytes = cipher.doFinal(text.toByteArray())
        return Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
    }

    fun decrypt(encryptedText: String, keyStr: String): String {
        validateKey(keyStr)
        val key = createKey(keyStr)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key)
        val decryptedBytes = cipher.doFinal(Base64.decode(encryptedText, Base64.NO_WRAP))
        return String(decryptedBytes)
    }

    fun encrypt(bytes: ByteArray, keyStr: String): ByteArray {
        validateKey(keyStr)
        val key = createKey(keyStr)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)

        // Calculate checksum of original data
        val checksum = calculateChecksum(bytes)
        
        // Encrypt the data
        val encryptedBytes = cipher.doFinal(bytes)
        
        // Combine checksum with encrypted data
        return checksum + encryptedBytes
    }

    fun decrypt(encryptedBytes: ByteArray, keyStr: String): ByteArray {
        validateKey(keyStr)
        if (encryptedBytes.size <= 16) { // 16 bytes = checksum size
            throw IllegalArgumentException("Encrypted data is too short")
        }

        // Extract checksum and encrypted data
        val storedChecksum = encryptedBytes.slice(0..15).toByteArray()
        val actualEncryptedData = encryptedBytes.slice(16 until encryptedBytes.size).toByteArray()

        // Decrypt the data
        val key = createKey(keyStr)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key)
        
        try {
            val decryptedBytes = cipher.doFinal(actualEncryptedData)
            
            // Verify checksum
            val calculatedChecksum = calculateChecksum(decryptedBytes)
            if (!storedChecksum.contentEquals(calculatedChecksum)) {
                throw IllegalArgumentException("Data integrity check failed - the file may be corrupted or the key may be incorrect")
            }
            
            return decryptedBytes
        } catch (e: Exception) {
            throw IllegalArgumentException("Failed to decrypt data: ${e.message ?: "Unknown error"}")
        }
    }

    private fun validateKey(keyStr: String) {
        if (keyStr.length != 8) {
            throw IllegalArgumentException("DES key must be exactly 8 characters long")
        }
    }

    private fun createKey(keyStr: String): SecretKey {
        return SecretKeySpec(keyStr.toByteArray(), ALGORITHM)
    }

    private fun calculateChecksum(data: ByteArray): ByteArray {
        val md = MessageDigest.getInstance("MD5")
        return md.digest(data)
    }
} 