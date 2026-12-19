package com.omar.cryptox.ui.generators

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.fragment.app.Fragment
import com.google.android.material.slider.Slider
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.databinding.FragmentPasswordGeneratorBinding
import java.security.SecureRandom

class PasswordGeneratorFragment : Fragment() {
    private var _binding: FragmentPasswordGeneratorBinding? = null
    private val binding get() = _binding!!

    private val uppercaseChars = ('A'..'Z').toList()
    private val lowercaseChars = ('a'..'z').toList()
    private val numberChars = ('0'..'9').toList()
    private val specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?".toList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPasswordGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupListeners()
        generatePassword() // Generate initial password
    }

    private fun setupUI() {
        binding.apply {
            sliderLength.value = 12f // Default length
            updateLengthText(12)
        }
    }

    private fun setupListeners() {
        binding.apply {
            btnGenerate.setOnClickListener { generatePassword() }
            btnCopy.setOnClickListener { copyToClipboard() }
            
            // Auto-generate on slider change
            sliderLength.addOnChangeListener { _, value, _ ->
                updateLengthText(value.toInt())
                generatePassword()
            }

            btnIncrease.setOnClickListener {
                val newValue = (sliderLength.value + 1).coerceAtMost(sliderLength.valueTo)
                sliderLength.value = newValue
                updateLengthText(newValue.toInt())
                generatePassword()
            }

            btnDecrease.setOnClickListener {
                val newValue = (sliderLength.value - 1).coerceAtLeast(sliderLength.valueFrom)
                sliderLength.value = newValue
                updateLengthText(newValue.toInt())
                generatePassword()
            }

            // Auto-generate on checkbox changes
            val checkboxListener = CompoundButton.OnCheckedChangeListener { _, _ -> generatePassword() }
            checkUppercase.setOnCheckedChangeListener(checkboxListener)
            checkLowercase.setOnCheckedChangeListener(checkboxListener)
            checkNumbers.setOnCheckedChangeListener(checkboxListener)
            checkSpecial.setOnCheckedChangeListener(checkboxListener)
        }
    }

    private fun generatePassword() {
        binding.apply {
            // Validate at least one checkbox is selected
            if (!checkUppercase.isChecked && !checkLowercase.isChecked &&
                !checkNumbers.isChecked && !checkSpecial.isChecked) {
                showError("Please select at least one character type")
                return
            }

            val length = sliderLength.value.toInt()
            val availableChars = mutableListOf<Char>()
            
            if (checkUppercase.isChecked) availableChars.addAll(uppercaseChars)
            if (checkLowercase.isChecked) availableChars.addAll(lowercaseChars)
            if (checkNumbers.isChecked) availableChars.addAll(numberChars)
            if (checkSpecial.isChecked) availableChars.addAll(specialChars)

            // Generate cryptographically secure password respecting exact requested length
            val secureRandom = SecureRandom()
            val chars = mutableListOf<Char>()
            if (checkUppercase.isChecked && chars.size < length) chars.add(uppercaseChars[secureRandom.nextInt(uppercaseChars.size)])
            if (checkLowercase.isChecked && chars.size < length) chars.add(lowercaseChars[secureRandom.nextInt(lowercaseChars.size)])
            if (checkNumbers.isChecked && chars.size < length) chars.add(numberChars[secureRandom.nextInt(numberChars.size)])
            if (checkSpecial.isChecked && chars.size < length) chars.add(specialChars[secureRandom.nextInt(specialChars.size)])

            while (chars.size < length) {
                chars.add(availableChars[secureRandom.nextInt(availableChars.size)])
            }
            for (i in chars.lastIndex downTo 1) {
                val j = secureRandom.nextInt(i + 1)
                val tmp = chars[i]
                chars[i] = chars[j]
                chars[j] = tmp
            }
            val password = chars.joinToString("")

            tvGeneratedPassword.text = password
            updatePasswordStrength(password)
        }
    }

    private fun updatePasswordStrength(password: String) {
        val strength = calculatePasswordStrength(password)
        binding.tvPasswordStrength.apply {
            text = when {
                strength >= 80 -> "Very Strong"
                strength >= 60 -> "Strong"
                strength >= 40 -> "Medium"
                strength >= 20 -> "Weak"
                else -> "Very Weak"
            }
            setTextColor(when {
                strength >= 80 -> Color.parseColor("#00C853") // Very Strong - Green
                strength >= 60 -> Color.parseColor("#64DD17") // Strong - Light Green
                strength >= 40 -> Color.parseColor("#FFD600") // Medium - Yellow
                strength >= 20 -> Color.parseColor("#FF6D00") // Weak - Orange
                else -> Color.parseColor("#D50000") // Very Weak - Red
            })
        }
    }

    private fun calculatePasswordStrength(password: String): Int {
        var score = 0
        
        // Length
        score += password.length * 4
        
        // Character variety
        if (password.any { it in uppercaseChars }) score += 10
        if (password.any { it in lowercaseChars }) score += 10
        if (password.any { it in numberChars }) score += 10
        if (password.any { it in specialChars }) score += 15
        
        // Consecutive characters penalty
        score -= countConsecutiveChars(password) * 2
        
        return score.coerceIn(0, 100)
    }

    private fun countConsecutiveChars(password: String): Int {
        var count = 0
        password.windowed(2).forEach { pair ->
            if (pair[0] == pair[1]) count++
        }
        return count
    }

    private fun updateLengthText(length: Int) {
        binding.tvLength.text = "$length characters"
    }

    private fun copyToClipboard() {
        val password = binding.tvGeneratedPassword.text.toString()
        if (password.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Generated Password", password)
            clipboard.setPrimaryClip(clip)
            showMessage("Password copied to clipboard")
        }
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(Color.parseColor("#D50000"))
            .setTextColor(Color.WHITE)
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