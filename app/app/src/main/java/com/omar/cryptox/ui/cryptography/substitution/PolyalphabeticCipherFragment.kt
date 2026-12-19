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
import com.omar.cryptox.databinding.FragmentPolyalphabeticCipherBinding
import java.security.SecureRandom

class PolyalphabeticCipherFragment : Fragment() {
    private var _binding: FragmentPolyalphabeticCipherBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPolyalphabeticCipherBinding.inflate(inflater, container, false)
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
            btnGenerateShifts.setOnClickListener { generateRandomShifts() }
            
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

            // Validate shifts as user types
            etShifts.doAfterTextChanged { text ->
                validateShifts(text?.toString())
            }
        }
    }

    private fun validateShifts(shiftsText: String?): Boolean {
        if (shiftsText.isNullOrEmpty()) return false
        return try {
            val shifts = parseShifts(shiftsText)
            shifts.all { it in 0..25 }
        } catch (e: Exception) {
            false
        }
    }

    private fun parseShifts(shiftsText: String): List<Int> {
        return shiftsText.split(",")
            .map { it.trim().toInt() }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val shiftsText = binding.etShifts.text?.toString() ?: ""

        if (!validateShifts(shiftsText)) {
            showError(getString(R.string.invalid_shifts))
            return
        }

        val shifts = parseShifts(shiftsText)
        val encryptedText = encrypt(plaintext, shifts)
        binding.etEncryptionResult.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val shiftsText = binding.etShifts.text?.toString() ?: ""

        if (!validateShifts(shiftsText)) {
            showError(getString(R.string.invalid_shifts))
            return
        }

        val shifts = parseShifts(shiftsText)
        val decryptedText = decrypt(ciphertext, shifts)
        binding.etDecryptionResult.setText(decryptedText)
    }

    private fun encrypt(text: String, shifts: List<Int>): String {
        return text.uppercase().mapIndexed { index, char ->
            if (char.isLetter()) {
                val shift = shifts[index % shifts.size]
                val base = 'A'
                val shifted = (char.code - base.code + shift).mod(26)
                (base.code + shifted).toChar()
            } else char
        }.joinToString("")
    }

    private fun decrypt(text: String, shifts: List<Int>): String {
        return text.uppercase().mapIndexed { index, char ->
            if (char.isLetter()) {
                val shift = shifts[index % shifts.size]
                val base = 'A'
                val shifted = (char.code - base.code - shift).mod(26)
                (base.code + shifted).toChar()
            } else char
        }.joinToString("")
    }

    private fun generateRandomShifts() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val length = if (plaintext.isEmpty()) 5 else plaintext.count { it.isLetter() }
        val secureRandom = SecureRandom()
        val shifts = (0 until length).map { secureRandom.nextInt(26) }
        binding.etShifts.setText(shifts.joinToString(","))
        showMessage(getString(R.string.shifts_generated))
    }

    private fun clearFields() {
        with(binding) {
            etShifts.text?.clear()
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