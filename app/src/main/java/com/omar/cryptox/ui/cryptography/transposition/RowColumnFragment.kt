package com.omar.cryptox.ui.cryptography.transposition

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentRowColumnBinding

class RowColumnFragment : Fragment() {
    private var _binding: FragmentRowColumnBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRowColumnBinding.inflate(inflater, container, false)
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
            btnGenerateKey.setOnClickListener { generateKey() }

            etKey.doAfterTextChanged { text ->
                if (!text.isNullOrEmpty()) {
                    validateKey(text.toString())
                }
            }
        }
    }

    private fun validateKey(keyText: String): Boolean {
        try {
            val key = parseKey(keyText)
            if (!isValidKey(key)) {
                showError(getString(R.string.error_invalid_row_column_key))
                return false
            }
            return true
        } catch (e: Exception) {
            showError(getString(R.string.error_invalid_key_format))
            return false
        }
    }

    private fun parseKey(keyText: String): List<Int> {
        return keyText.split(",").map { it.trim().toInt() }
    }

    private fun isValidKey(key: List<Int>): Boolean {
        return key.toSet().size == key.size && key.minOrNull()!! > 0
    }

    private fun generateKey() {
        val columns = 4 // Default size, could be made dynamic based on input
        val key = generateRandomKey(columns)
        binding.etKey.setText(key.joinToString(","))
        showMessage(getString(R.string.key_generated))
    }

    private fun generateRandomKey(columns: Int): List<Int> {
        return (1..columns).shuffled()
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val keyText = binding.etKey.text?.toString() ?: ""

        if (!validateKey(keyText)) return

        val key = parseKey(keyText)
        val encryptedText = encrypt(plaintext, key)
        binding.etEncryptedText.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val keyText = binding.etKey.text?.toString() ?: ""

        if (!validateKey(keyText)) return

        val key = parseKey(keyText)
        val decryptedText = decrypt(ciphertext, key)
        binding.etDecryptedText.setText(decryptedText)
    }

    private fun encrypt(text: String, key: List<Int>): String {
        val cleanText = text.filter { it.isLetterOrDigit() }.uppercase()
        val columns = key.size
        val rows = (cleanText.length + columns - 1) / columns
        val paddedText = cleanText.padEnd(rows * columns, 'X')

        // Create matrix and fill by rows
        val matrix = Array(rows) { row ->
            CharArray(columns) { col ->
                paddedText[row * columns + col]
            }
        }

        // Read by columns according to key order
        return buildString {
            val keyWithIndex = key.mapIndexed { index, value -> value to index }
                .sortedBy { it.first }
            
            for (col in keyWithIndex.map { it.second }) {
                for (row in 0 until rows) {
                    append(matrix[row][col])
                }
            }
        }
    }

    private fun decrypt(text: String, key: List<Int>): String {
        val cleanText = text.filter { it.isLetterOrDigit() }.uppercase()
        val columns = key.size
        if (cleanText.length % columns != 0) return ""
        
        val rows = cleanText.length / columns
        val matrix = Array(rows) { CharArray(columns) }

        // Fill matrix by columns according to key
        var index = 0
        val keyWithIndex = key.mapIndexed { i, value -> value to i }
            .sortedBy { it.first }
        
        for (col in keyWithIndex.map { it.second }) {
            for (row in 0 until rows) {
                matrix[row][col] = cleanText[index++]
            }
        }

        // Read by rows and remove padding
        return buildString {
            for (row in 0 until rows) {
                for (col in 0 until columns) {
                    if (matrix[row][col] != 'X') {
                        append(matrix[row][col])
                    }
                }
            }
        }
    }

    private fun clearFields() {
        with(binding) {
            etKey.text?.clear()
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