package com.omar.cryptox.ui.steganography

import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import android.util.Base64

object DESHandler {
    private const val ALGORITHM = "DES"
    private const val TRANSFORMATION = "DES/ECB/PKCS5Padding"

    fun encrypt(text: String, key: String): String {
        val keySpec = SecretKeySpec(key.toByteArray(), ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        val encrypted = cipher.doFinal(text.toByteArray())
        return Base64.encodeToString(encrypted, Base64.DEFAULT)
    }

    fun decrypt(encryptedText: String, key: String): String {
        val keySpec = SecretKeySpec(key.toByteArray(), ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keySpec)
        val decrypted = cipher.doFinal(Base64.decode(encryptedText, Base64.DEFAULT))
        return String(decrypted)
    }

    fun encrypt(bytes: ByteArray, key: String): ByteArray {
        val keySpec = SecretKeySpec(key.toByteArray(), ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        return cipher.doFinal(bytes)
    }

    fun decrypt(encryptedBytes: ByteArray, key: String): ByteArray {
        val keySpec = SecretKeySpec(key.toByteArray(), ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keySpec)
        return cipher.doFinal(encryptedBytes)
    }
} 