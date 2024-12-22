package com.omar.cryptox.utils

//import javax.crypto.Cipher
//import javax.crypto.SecretKey
//import javax.crypto.spec.SecretKeySpec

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
            /*val key = createSecretKey(secretKey)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)

            return cipher.doFinal(plainBytes)*/
            return ManualDESHandler.encrypt(plainBytes, secretKey)
        } catch (e: Exception) {
            throw Exception("Encryption failed: ${e.message}", e)
        }
    }

    /**
     * Decrypts the given encrypted bytes using DES algorithm
     * @param encryptedBytes Encrypted bytes
     * @param secretKey Key used for decryption (must be 8 bytes)
     * @return Decrypted bytes
     * @throws Exception if decryption fails
     */
    fun decrypt(encryptedBytes: ByteArray, secretKey: ByteArray): ByteArray {
        try {
            /*val key = createSecretKey(secretKey)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key)

            return cipher.doFinal(encryptedBytes)*/
            return ManualDESHandler.decrypt(encryptedBytes, secretKey)
        } catch (e: Exception) {
            throw Exception("Decryption failed: ${e.message}", e)
        }
    }

    /**
     * Creates a SecretKey from the given key bytes
     * @param keyBytes Key bytes (must be 8 bytes)
     * @return SecretKey instance
     * @throws IllegalArgumentException if key length is invalid
     */
    /*private fun createSecretKey(keyBytes: ByteArray): SecretKey {
        require(keyBytes.size == 8) { "Key must be exactly 8 bytes long" }
        return SecretKeySpec(keyBytes, ALGORITHM)
    }*/
}
