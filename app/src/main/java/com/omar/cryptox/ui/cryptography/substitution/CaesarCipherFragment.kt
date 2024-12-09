package com.omar.cryptox.ui.cryptography.substitution

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentCaesarCipherBinding

class CaesarCipherFragment : Fragment() {
    private var _binding: FragmentCaesarCipherBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaesarCipherBinding.inflate(inflater, container, false)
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

            // Validate shift value as user types
            etShiftValue.doAfterTextChanged { text ->
                validateShiftValue(text?.toString())
            }
        }
    }

    private fun validateShiftValue(value: String?): Boolean {
        if (value.isNullOrEmpty()) return false
        return try {
            val shift = value.toInt()
            shift in 0..25
        } catch (e: NumberFormatException) {
            showError(getString(R.string.invalid_shift))
            false
        }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val shift = binding.etShiftValue.text?.toString()?.toIntOrNull()

        if (shift == null || !validateShiftValue(shift.toString())) {
            showError(getString(R.string.invalid_shift))
            return
        }

        val encryptedText = encrypt(plaintext, shift)
        binding.etEncryptedText.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val shift = binding.etShiftValue.text?.toString()?.toIntOrNull()

        if (shift == null || !validateShiftValue(shift.toString())) {
            showError(getString(R.string.invalid_shift))
            return
        }

        val decryptedText = decrypt(ciphertext, shift)
        binding.etDecryptedText.setText(decryptedText)
    }

    private fun encrypt(text: String, shift: Int): String {
        return text.map { char ->
            when {
                char.isLetter() -> {
                    val base = if (char.isUpperCase()) 'A' else 'a'
                    val shifted = (char.code - base.code + shift) % 26
                    (base.code + shifted).toChar()
                }
                else -> char
            }
        }.joinToString("")
    }

    private fun decrypt(text: String, shift: Int): String {
        return encrypt(text, 26 - shift)
    }

    private fun clearFields() {
        with(binding) {
            etShiftValue.text?.clear()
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