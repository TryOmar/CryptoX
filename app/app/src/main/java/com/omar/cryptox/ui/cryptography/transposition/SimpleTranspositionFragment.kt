package com.omar.cryptox.ui.cryptography.transposition

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSimpleTranspositionBinding

class SimpleTranspositionFragment : Fragment() {
    private var _binding: FragmentSimpleTranspositionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimpleTranspositionBinding.inflate(inflater, container, false)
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
            btnClear.setOnClickListener { clearFields() }

            etKeyLength.doAfterTextChanged { text ->
                validateKeyLength(text?.toString())
            }
        }
    }

    private fun validateKeyLength(length: String?): Boolean {
        if (length.isNullOrEmpty()) return false
        val keyLength = length.toIntOrNull() ?: return false
        if (keyLength < 2) {
            showError(getString(R.string.error_invalid_key_length))
            return false
        }
        return true
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val keyLength = binding.etKeyLength.text?.toString()?.toIntOrNull() ?: 0

        if (!validateKeyLength(keyLength.toString())) return

        val encryptedText = encrypt(plaintext, keyLength)
        binding.etEncryptedText.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val keyLength = binding.etKeyLength.text?.toString()?.toIntOrNull() ?: 0

        if (!validateKeyLength(keyLength.toString())) return

        val decryptedText = decrypt(ciphertext, keyLength)
        binding.etDecryptedText.setText(decryptedText)
    }

    private fun encrypt(text: String, keyLength: Int): String {
        val cleanText = text.filter { it.isLetterOrDigit() }.uppercase()
        val columns = Array(keyLength) { StringBuilder() }
        
        cleanText.forEachIndexed { index, char ->
            columns[index % keyLength].append(char)
        }
        
        return columns.joinToString("")
    }

    private fun decrypt(text: String, keyLength: Int): String {
        val cleanText = text.filter { it.isLetterOrDigit() }.uppercase()
        val textLength = cleanText.length
        val rowCount = (textLength + keyLength - 1) / keyLength
        val lastRowLength = textLength % keyLength
        val result = CharArray(textLength)
        var index = 0

        for (col in 0 until keyLength) {
            val colLength = if (col < lastRowLength || lastRowLength == 0) rowCount else rowCount - 1
            for (row in 0 until colLength) {
                result[row * keyLength + col] = cleanText[index++]
            }
        }

        return result.joinToString("")
    }

    private fun clearFields() {
        with(binding) {
            etKeyLength.text?.clear()
            etPlaintext.text?.clear()
            etEncryptedText.text?.clear()
            etCiphertext.text?.clear()
            etDecryptedText.text?.clear()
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 