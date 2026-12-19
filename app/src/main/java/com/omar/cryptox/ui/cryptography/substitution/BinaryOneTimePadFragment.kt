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
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentBinaryOneTimePadBinding
import java.security.SecureRandom

class BinaryOneTimePadFragment : Fragment() {
    private var _binding: FragmentBinaryOneTimePadBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBinaryOneTimePadBinding.inflate(inflater, container, false)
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

            // Validate input as user types
            etPlaintext.doAfterTextChanged { text ->
                if (!text.isNullOrEmpty() && !validateBinary(text.toString())) {
                    showError(getString(R.string.error_invalid_binary))
                }
            }

            etKey.doAfterTextChanged { text ->
                if (!text.isNullOrEmpty()) {
                    if (!validateBinary(text.toString())) {
                        showError(getString(R.string.error_invalid_binary))
                    }
                    validateKeyLength(etPlaintext.text?.toString(), text.toString())
                }
            }
        }
    }

    private fun validateBinary(text: String): Boolean {
        return text.all { it == '0' || it == '1' }
    }

    private fun validateKeyLength(plaintext: String?, key: String?): Boolean {
        if (plaintext.isNullOrEmpty() || key.isNullOrEmpty()) return false
        
        if (plaintext.length != key.length) {
            showError(getString(R.string.error_binary_key_length))
            return false
        }
        return true
    }

    private fun validateInput(text: String, key: String): Boolean {
        if (!validateBinary(text)) {
            showError(getString(R.string.error_invalid_binary))
            return false
        }

        if (!validateBinary(key)) {
            showError(getString(R.string.error_invalid_binary))
            return false
        }

        if (!validateKeyLength(text, key)) {
            return false
        }

        return true
    }

    private fun generateKey() {
        val plaintext = binding.etPlaintext.text?.toString()
        if (plaintext.isNullOrEmpty()) {
            showError(getString(R.string.error_no_binary_input))
            return
        }

        if (!validateBinary(plaintext)) {
            showError(getString(R.string.error_invalid_binary))
            return
        }

        val key = generateRandomBinaryKey(plaintext.length)
        binding.etKey.setText(key)
        showMessage(getString(R.string.binary_key_generated))
    }

    private fun generateRandomBinaryKey(length: Int): String {
        val secureRandom = SecureRandom()
        return buildString {
            repeat(length) {
                append(secureRandom.nextInt(2))
            }
        }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString() ?: ""

        if (!validateInput(plaintext, key)) {
            return
        }

        val encryptedText = xorOperation(plaintext, key)
        binding.etEncryptionResult.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString() ?: ""

        if (!validateInput(ciphertext, key)) {
            return
        }

        val decryptedText = xorOperation(ciphertext, key)
        binding.etDecryptionResult.setText(decryptedText)
    }

    private fun xorOperation(text: String, key: String): String {
        return text.zip(key) { a, b ->
            if (a == b) '0' else '1'
        }.joinToString("")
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