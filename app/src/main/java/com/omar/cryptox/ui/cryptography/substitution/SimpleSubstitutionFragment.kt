package com.omar.cryptox.ui.cryptography.substitution

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSimpleSubstitutionBinding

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
        }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString() ?: ""

        if (!isValidKey(key)) {
            showError(getString(R.string.invalid_key))
            return
        }

        val encryptedText = encrypt(plaintext, key)
        binding.etEncryptionResult.setText(encryptedText)
        showMessage(getString(R.string.des_success_encryption))
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString() ?: ""
        val key = binding.etKey.text?.toString() ?: ""

        if (!isValidKey(key)) {
            showError(getString(R.string.invalid_key))
            return
        }

        val decryptedText = decrypt(ciphertext, key)
        binding.etDecryptionResult.setText(decryptedText)
        showMessage(getString(R.string.des_success_decryption))
    }

    private fun generateKey() {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()
        alphabet.shuffle()
        val randomKey = String(alphabet)
        binding.etKey.setText(randomKey)
        showMessage(getString(R.string.des_success_key_generated))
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

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Cipher Text", text)
        clipboard.setPrimaryClip(clip)
        showMessage(getString(R.string.text_copied))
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