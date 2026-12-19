package com.omar.cryptox.ui.cryptography.transposition

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentRailFenceBinding

class RailFenceFragment : Fragment() {
    private var _binding: FragmentRailFenceBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRailFenceBinding.inflate(inflater, container, false)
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

            etRails.doAfterTextChanged { text ->
                validateRails(text?.toString())
            }
        }
    }

    private fun validateRails(rails: String?): Boolean {
        if (rails.isNullOrEmpty()) return false
        val numRails = rails.toIntOrNull() ?: return false
        if (numRails !in 2..5) {
            showError(getString(R.string.error_invalid_rails))
            return false
        }
        return true
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val rails = binding.etRails.text?.toString()?.toIntOrNull() ?: 0

        if (!validateRails(rails.toString())) return

        val encryptedText = encrypt(plaintext, rails)
        binding.etEncryptedText.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val rails = binding.etRails.text?.toString()?.toIntOrNull() ?: 0

        if (!validateRails(rails.toString())) return

        val decryptedText = decrypt(ciphertext, rails)
        binding.etDecryptedText.setText(decryptedText)
    }

    private fun encrypt(text: String, rails: Int): String {
        val cleanText = text.filter { it.isLetterOrDigit() }.uppercase()
        if (cleanText.length <= rails) return cleanText

        val fence = Array(rails) { StringBuilder() }
        var rail = 0
        var step = 1

        cleanText.forEach { char ->
            fence[rail].append(char)
            if (rail == 0) step = 1
            else if (rail == rails - 1) step = -1
            rail += step
        }

        return fence.joinToString("")
    }

    private fun decrypt(text: String, rails: Int): String {
        val cleanText = text.filter { it.isLetterOrDigit() }.uppercase()
        if (cleanText.length <= rails) return cleanText

        val fence = Array(rails) { CharArray(cleanText.length) { ' ' } }
        var rail = 0
        var step = 1

        // Mark positions
        for (i in cleanText.indices) {
            fence[rail][i] = '*'
            if (rail == 0) step = 1
            else if (rail == rails - 1) step = -1
            rail += step
        }

        // Fill in the text
        var textIndex = 0
        for (i in 0 until rails) {
            for (j in cleanText.indices) {
                if (fence[i][j] == '*' && textIndex < cleanText.length) {
                    fence[i][j] = cleanText[textIndex++]
                }
            }
        }

        // Read off the result
        val result = StringBuilder()
        rail = 0
        step = 1
        for (i in cleanText.indices) {
            result.append(fence[rail][i])
            if (rail == 0) step = 1
            else if (rail == rails - 1) step = -1
            rail += step
        }

        return result.toString()
    }

    private fun clearFields() {
        with(binding) {
            etRails.text?.clear()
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