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
import com.omar.cryptox.databinding.FragmentHillCipherBinding
import java.security.SecureRandom

class HillCipherFragment : Fragment() {
    private var _binding: FragmentHillCipherBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHillCipherBinding.inflate(inflater, container, false)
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
            btnGenerateMatrix.setOnClickListener { generateKeyMatrix() }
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

            // Validate matrix elements as user types
            etMatrix00.doAfterTextChanged { validateMatrixInput() }
            etMatrix01.doAfterTextChanged { validateMatrixInput() }
            etMatrix10.doAfterTextChanged { validateMatrixInput() }
            etMatrix11.doAfterTextChanged { validateMatrixInput() }
        }
    }

    private fun validateMatrixInput(): Boolean {
        val matrix = getMatrixFromInput()
        if (matrix == null) {
            showError(getString(R.string.error_invalid_characters))
            return false
        }
        if (!isInvertible(matrix)) {
            showError(getString(R.string.error_invalid_matrix))
            return false
        }
        return true
    }

    private fun getMatrixFromInput(): Array<IntArray>? {
        with(binding) {
            val elements = listOf(
                etMatrix00.text.toString(),
                etMatrix01.text.toString(),
                etMatrix10.text.toString(),
                etMatrix11.text.toString()
            )

            if (elements.any { it.isEmpty() || !it[0].isLetter() }) return null

            return Array(2) { i ->
                IntArray(2) { j ->
                    elements[i * 2 + j][0].uppercaseChar() - 'A'
                }
            }
        }
    }

    private fun isInvertible(matrix: Array<IntArray>): Boolean {
        val det = (matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0]).mod(26)
        return gcd(det, 26) == 1
    }

    private fun generateKeyMatrix() {
        val matrix = generateRandomInvertibleMatrix()
        with(binding) {
            etMatrix00.setText(('A' + matrix[0][0]).toString())
            etMatrix01.setText(('A' + matrix[0][1]).toString())
            etMatrix10.setText(('A' + matrix[1][0]).toString())
            etMatrix11.setText(('A' + matrix[1][1]).toString())
        }
        showMessage(getString(R.string.matrix_generated))
    }

    private fun generateRandomInvertibleMatrix(): Array<IntArray> {
        val secureRandom = SecureRandom()
        while (true) {
            val matrix = Array(2) { IntArray(2) { secureRandom.nextInt(26) } }
            if (isInvertible(matrix)) return matrix
        }
    }

    private fun encryptText() {
        val plaintext = binding.etPlaintext.text?.toString()?.uppercase() ?: ""
        if (!validateInput(plaintext)) return

        val matrix = getMatrixFromInput() ?: return
        if (!validateMatrixInput()) return

        val paddedText = padText(plaintext)
        val encryptedText = encrypt(paddedText, matrix)
        binding.etEncryptionResult.setText(encryptedText)
    }

    private fun decryptText() {
        val ciphertext = binding.etCiphertext.text?.toString()?.uppercase() ?: ""
        if (!validateInput(ciphertext)) return

        val matrix = getMatrixFromInput() ?: return
        if (!validateMatrixInput()) return

        val decryptedText = decrypt(ciphertext, matrix)
        binding.etDecryptionResult.setText(decryptedText)
    }

    private fun validateInput(text: String): Boolean {
        if (text.isEmpty()) return false
        if (!text.all { it.isLetter() }) {
            showError(getString(R.string.error_invalid_characters))
            return false
        }
        if (text.length % 2 != 0) {
            showError(getString(R.string.error_invalid_input_length))
            return false
        }
        return true
    }

    private fun padText(text: String): String {
        return if (text.length % 2 == 0) text else text + "X"
    }

    private fun encrypt(text: String, matrix: Array<IntArray>): String {
        return text.chunked(2).joinToString("") { pair ->
            val vector = IntArray(2) { pair[it].code - 'A'.code }
            val result = multiplyMatrixVector(matrix, vector)
            result.map { (it % 26 + 'A'.code).toChar() }.joinToString("")
        }
    }

    private fun decrypt(text: String, matrix: Array<IntArray>): String {
        val inverseMatrix = findInverseMatrix(matrix)
        return encrypt(text, inverseMatrix)
    }

    private fun multiplyMatrixVector(matrix: Array<IntArray>, vector: IntArray): IntArray {
        return IntArray(2) { i ->
            (matrix[i][0] * vector[0] + matrix[i][1] * vector[1]).mod(26)
        }
    }

    private fun findInverseMatrix(matrix: Array<IntArray>): Array<IntArray> {
        val det = (matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0]).mod(26)
        val detInverse = multiplicativeInverse(det, 26)

        return Array(2) { i ->
            IntArray(2) { j ->
                val element = when {
                    i == j -> matrix[1 - i][1 - j]
                    else -> -matrix[i][j]
                }
                (detInverse * element).mod(26)
            }
        }
    }

    private fun multiplicativeInverse(a: Int, m: Int): Int {
        var t = 0
        var newT = 1
        var r = m
        var newR = a.mod(m)

        while (newR != 0) {
            val quotient = r / newR
            val tempT = t - quotient * newT
            val tempR = r - quotient * newR
            t = newT
            r = newR
            newT = tempT
            newR = tempR
        }

        return if (t < 0) t + m else t
    }

    private fun gcd(a: Int, b: Int): Int {
        return if (b == 0) a else gcd(b, a % b)
    }

    private fun clearFields() {
        with(binding) {
            etMatrix00.text?.clear()
            etMatrix01.text?.clear()
            etMatrix10.text?.clear()
            etMatrix11.text?.clear()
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