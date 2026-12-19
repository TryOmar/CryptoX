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
import com.omar.cryptox.databinding.FragmentOneTimePadBinding
import java.security.SecureRandom

class OneTimePadFragment : Fragment() {
    private var _binding: FragmentOneTimePadBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOneTimePadBinding.inflate(inflater, container, false)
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

            // Validate key length when plaintext changes
            etPlaintext.doAfterTextChanged { text ->
                if (!text.isNullOrEmpty()) {
                    validateKeyLength(text.toString(), etKey.text?.toString())
                }
            }

            // Validate key when it changes
            etKey.doAfterTextChanged { text ->
                if (!text.isNullOrEmpty()) {
                    validateKey(text.toString())
                    validateKeyLength(etPlaintext.text?.toString(), text.toString())
                }
            }
        }
    }

    private fun validateKey(key: String): Boolean {
        if (!key.all { it.isLetter() && it.isUpperCase() }) {
            showError(getString(R.string.error_invalid_key))
            return false
        }
        return true
    }

    private fun validateKeyLength(plaintext: String?, key: String?): Boolean {
        if (plaintext.isNullOrEmpty() || key.isNullOrEmpty()) return false
        
        val plaintextLength = plaintext.count { it.isLetter() }
        val keyLength = key.length
        
        if (plaintextLength != keyLength) {
            showError(getString(R.string.error_key_length))
            return false
        }
        return true
    }

    private fun generateKey() {
        val plaintext = binding.etPlaintext.text?.toString()
        if (plaintext.isNullOrEmpty()) {
            showError(getString(R.string.error_no_plaintext))
            return
        }

        val length = plaintext.count { it.isLetter() }
        val key = generateRandomKey(length)
        binding.etKey.setText(key)
        showMessage(getString(R.string.key_generated))
    }

    private fun generateRandomKey(length: Int): String {
        val secureRandom = SecureRandom()
        return buildString {
            repeat(length) {
                append((secureRandom.nextInt(26) + 'A'.code).toChar())
            }
        }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString()?.trim()?.uppercase() ?: ""

        if (!validateKey(key) || !validateKeyLength(plaintext, key)) {
            return
        }

        val encryptedText = encryptMod26(plaintext, key)
        binding.etEncryptionResult.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString()?.trim()?.uppercase() ?: ""

        if (!validateKey(key) || !validateKeyLength(ciphertext, key)) {
            return
        }

        val decryptedText = decryptMod26(ciphertext, key)
        binding.etDecryptionResult.setText(decryptedText)
    }

    private fun encryptMod26(text: String, key: String): String {
        val processedText = text.uppercase().filter { it.isLetter() }
        return processedText.mapIndexed { index, char ->
            val p = char.code - 'A'.code
            val k = key[index].code - 'A'.code
            (((p + k).mod(26)) + 'A'.code).toChar()
        }.joinToString("")
    }

    private fun decryptMod26(text: String, key: String): String {
        val processedText = text.uppercase().filter { it.isLetter() }
        return processedText.mapIndexed { index, char ->
            val c = char.code - 'A'.code
            val k = key[index].code - 'A'.code
            (((c - k).mod(26)) + 'A'.code).toChar()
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