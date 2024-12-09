package com.omar.cryptox.ui.cryptography.substitution

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSimpleSubstitutionBinding
import java.util.*

class SimpleSubstitutionFragment : Fragment() {
    private var _binding: FragmentSimpleSubstitutionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimpleSubstitutionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    private fun setupListeners() {
        with(binding) {
            // Sync encryption and decryption keys
            etEncryptionKey.doAfterTextChanged { text ->
                if (etDecryptionKey.text?.toString() != text?.toString()) {
                    etDecryptionKey.setText(text)
                }
            }
            etDecryptionKey.doAfterTextChanged { text ->
                if (etEncryptionKey.text?.toString() != text?.toString()) {
                    etEncryptionKey.setText(text)
                }
            }

            btnEncrypt.setOnClickListener { encryptText() }
            btnDecrypt.setOnClickListener { decryptText() }
            btnGenerateKey.setOnClickListener { generateRandomKey() }
            btnClear.setOnClickListener { clearFields() }
        }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val key = binding.etEncryptionKey.text?.toString() ?: ""

        if (!isValidKey(key)) {
            showError(getString(R.string.invalid_key))
            return
        }

        val encryptedText = encrypt(plaintext, key)
        binding.etEncryptedText.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val key = binding.etDecryptionKey.text?.toString() ?: ""

        if (!isValidKey(key)) {
            showError(getString(R.string.invalid_key))
            return
        }

        val decryptedText = decrypt(ciphertext, key)
        binding.etDecryptedText.setText(decryptedText)
    }

    private fun generateRandomKey() {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()
        alphabet.shuffle()
        val randomKey = String(alphabet)
        binding.etEncryptionKey.setText(randomKey)
        showMessage(getString(R.string.key_generated))
    }

    private fun clearFields() {
        with(binding) {
            etPlaintext.text?.clear()
            etEncryptionKey.text?.clear()
            etEncryptedText.text?.clear()
            etCiphertext.text?.clear()
            etDecryptionKey.text?.clear()
            etDecryptedText.text?.clear()
        }
        showMessage(getString(R.string.fields_cleared))
    }

    private fun isValidKey(key: String): Boolean {
        if (key.length != 26) return false
        val uniqueChars = key.uppercase().toSet()
        return uniqueChars.size == 26 && uniqueChars.all { it in 'A'..'Z' }
    }

    private fun encrypt(plaintext: String, key: String): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        return plaintext.uppercase().map { char ->
            if (char in 'A'..'Z') {
                key[alphabet.indexOf(char)]
            } else char
        }.joinToString("")
    }

    private fun decrypt(ciphertext: String, key: String): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        return ciphertext.uppercase().map { char ->
            if (char in 'A'..'Z') {
                alphabet[key.indexOf(char)]
            } else char
        }.joinToString("")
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