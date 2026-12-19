package com.omar.cryptox.ui.cryptography.substitution

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentMonoalphabeticCipherBinding

class MonoalphabeticCipherFragment : Fragment() {
    private var _binding: FragmentMonoalphabeticCipherBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMonoalphabeticCipherBinding.inflate(inflater, container, false)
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

            // Validate key as user types
            etSubstitutionKey.doAfterTextChanged { text ->
                validateKey(text?.toString())
            }
        }
    }

    private fun validateKey(key: String?): Boolean {
        if (key.isNullOrEmpty()) return false
        val upperKey = key.uppercase()
        if (upperKey.length != 26) return false
        
        val uniqueChars = upperKey.toSet()
        return uniqueChars.size == 26 && uniqueChars.all { it in 'A'..'Z' }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val key = binding.etSubstitutionKey.text?.toString()?.uppercase() ?: ""

        if (!validateKey(key)) {
            showError(getString(R.string.invalid_monoalphabetic_key))
            return
        }

        val encryptedText = encrypt(plaintext, key)
        binding.etEncryptedText.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val key = binding.etSubstitutionKey.text?.toString()?.uppercase() ?: ""

        if (!validateKey(key)) {
            showError(getString(R.string.invalid_monoalphabetic_key))
            return
        }

        val decryptedText = decrypt(ciphertext, key)
        binding.etDecryptedText.setText(decryptedText)
    }

    private fun encrypt(text: String, key: String): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        return text.uppercase().map { char ->
            if (char in 'A'..'Z') {
                key[alphabet.indexOf(char)]
            } else char
        }.joinToString("")
    }

    private fun decrypt(text: String, key: String): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        return text.uppercase().map { char ->
            if (char in 'A'..'Z') {
                alphabet[key.indexOf(char)]
            } else char
        }.joinToString("")
    }

    private fun clearFields() {
        with(binding) {
            etSubstitutionKey.text?.clear()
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