package com.omar.cryptox.ui.cryptography.substitution

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentDesCipherBinding
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

class DESCipherFragment : Fragment() {
    private var _binding: FragmentDesCipherBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDesCipherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    private fun setupListeners() {
        with(binding) {
            btnEncrypt.setOnClickListener { encryptText() }
            btnDecrypt.setOnClickListener { decryptText() }
            btnGenerateKey.setOnClickListener { generateKey() }
            btnClear.setOnClickListener { clearFields() }
            btnCopyEncrypted.setOnClickListener {
                etEncryptionResult.text?.toString()?.let { text ->
                    copyToClipboard(text)
                }
            }
            btnCopyDecrypted.setOnClickListener {
                etDecryptionResult.text?.toString()?.let { text ->
                    copyToClipboard(text)
                }
            }

            // Validate key length as user types
            etKey.doAfterTextChanged { text ->
                if (text?.length == 8) {
                    tilKey.error = null
                } else if (text?.isNotEmpty() == true) {
                    tilKey.error = getString(R.string.des_error_key_length)
                }
            }
        }
    }

    private fun generateKey() {
        val chars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        val key = (1..8).map { chars.random() }.joinToString("")
        binding.etKey.setText(key)
        showMessage(getString(R.string.des_success_key_generated))
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString() ?: ""

        if (!validateInput(plaintext, key)) return

        try {
            val encryptedText = performDESOperation(plaintext, key, Cipher.ENCRYPT_MODE)
            binding.etEncryptionResult.setText(encryptedText)
            showMessage(getString(R.string.des_success_encryption))
        } catch (e: Exception) {
            showError(e.message ?: getString(R.string.des_error_invalid_key))
        }
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString() ?: ""

        if (!validateInput(ciphertext, key)) return

        try {
            val decryptedText = performDESOperation(ciphertext, key, Cipher.DECRYPT_MODE)
            binding.etDecryptionResult.setText(decryptedText)
            showMessage(getString(R.string.des_success_decryption))
        } catch (e: Exception) {
            showError(e.message ?: getString(R.string.des_error_invalid_key))
        }
    }

    private fun validateInput(text: String, key: String): Boolean {
        if (text.isEmpty()) {
            showError(getString(R.string.des_error_empty_input))
            return false
        }
        if (key.length != 8) {
            showError(getString(R.string.des_error_key_length))
            return false
        }
        return true
    }

    private fun performDESOperation(input: String, keyStr: String, mode: Int): String {
        val key: SecretKey = SecretKeySpec(keyStr.toByteArray(), "DES")
        val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
        cipher.init(mode, key)

        return when (mode) {
            Cipher.ENCRYPT_MODE -> {
                val encryptedBytes = cipher.doFinal(input.toByteArray())
                android.util.Base64.encodeToString(encryptedBytes, android.util.Base64.DEFAULT)
            }
            Cipher.DECRYPT_MODE -> {
                val decryptedBytes = cipher.doFinal(
                    android.util.Base64.decode(input, android.util.Base64.DEFAULT)
                )
                String(decryptedBytes)
            }
            else -> throw IllegalArgumentException("Invalid cipher mode")
        }
    }

    private fun clearFields() {
        with(binding) {
            etKey.text?.clear()
            etPlaintext.text?.clear()
            etEncryptionResult.text?.clear()
            etCiphertext.text?.clear()
            etDecryptionResult.text?.clear()
        }
        showMessage(getString(R.string.fields_cleared))
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(resources.getColor(R.color.md_theme_light_error, null))
            .setTextColor(resources.getColor(R.color.white, null))
            .show()
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Cipher Text", text)
        clipboard.setPrimaryClip(clip)
        showMessage(getString(R.string.text_copied))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 