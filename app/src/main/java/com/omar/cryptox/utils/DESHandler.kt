package com.omar.cryptox.utils

import android.util.Base64

object DESHandler {
    private const val ALGORITHM = "DES"
    private const val TRANSFORMATION = "DES/ECB/PKCS5Padding"

    /**
     * Encrypts the given bytes using DES algorithm
     * @param plainBytes Bytes to be encrypted
     * @param secretKey Key used for encryption (must be 8 bytes)
     * @return Encrypted bytes
     * @throws Exception if encryption fails
     */
    fun encrypt(plainBytes: ByteArray, secretKey: ByteArray): ByteArray {
        try {
            // First encrypt with DES
            val encryptedBytes = ManualDESHandler.encrypt(plainBytes, secretKey)
            
            // Then encode with Base64 to make it text-safe
            return Base64.encode(encryptedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            throw Exception("Encryption failed: ${e.message}", e)
        }
    }

    /**
     * Decrypts the given encrypted bytes using DES algorithm
     * @param encryptedBytes Base64 encoded encrypted bytes
     * @param secretKey Key used for decryption (must be 8 bytes)
     * @return Decrypted bytes
     * @throws Exception if decryption fails
     */
    fun decrypt(encryptedBytes: ByteArray, secretKey: ByteArray): ByteArray {
        try {
            // First decode from Base64
            val decodedBytes = Base64.decode(encryptedBytes, Base64.DEFAULT)
            
            // Then decrypt with DES
            return ManualDESHandler.decrypt(decodedBytes, secretKey)
        } catch (e: Exception) {
            throw Exception("Decryption failed: ${e.message}", e)
        }
    }
}
