package com.omar.cryptox.ui.generators

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentNumberGeneratorBinding
import kotlin.math.pow
import java.security.SecureRandom

class NumberGeneratorFragment : Fragment() {
    private var _binding: FragmentNumberGeneratorBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNumberGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        updateUIWithDefaults()
    }

    private fun setupListeners() {
        with(binding) {
            rgNumberType.setOnCheckedChangeListener { _: RadioGroup, checkedId: Int ->
                layoutDecimalPlaces.visibility = if (checkedId == R.id.rbDecimal) View.VISIBLE else View.GONE
            }

            btnGenerate.setOnClickListener { generateNumbers() }
            btnCopy.setOnClickListener { copyToClipboard() }
        }
    }

    private fun updateUIWithDefaults() {
        binding.apply {
            etMinValue.setText("0")
            etMaxValue.setText("100")
            etNumberCount.setText("1")
            etDecimalPlaces.setText("2")
            tvResults.text = ""
            cardResults.visibility = View.GONE
        }
    }

    private fun generateNumbers() {
        binding.apply {
            try {
                // Validate inputs
                val min = etMinValue.text.toString().toDouble()
                val max = etMaxValue.text.toString().toDouble()
                val count = etNumberCount.text.toString().toIntOrNull() ?: 0
                val isDecimal = rbDecimal.isChecked
                val decimalPlaces = if (isDecimal) {
                    etDecimalPlaces.text.toString().toIntOrNull() ?: 2
                } else 0

                // Validate range
                if (max <= min) {
                    showError(getString(R.string.error_invalid_range))
                    return
                }

                // Validate count
                if (count < 1 || count > 1000) {
                    showError(getString(R.string.error_invalid_count))
                    return
                }

                // Validate decimal places
                if (isDecimal && (decimalPlaces < 0 || decimalPlaces > 10)) {
                    showError(getString(R.string.error_invalid_decimal_places))
                    return
                }

                // Generate numbers
                val numbers = generateRandomNumbers(min, max, count, isDecimal, decimalPlaces)
                tvResults.text = numbers.joinToString("\n")
                
                // Show results card
                cardResults.visibility = View.VISIBLE
            } catch (e: NumberFormatException) {
                showError("Please enter valid numbers")
            }
        }
    }

    private fun generateRandomNumbers(
        min: Double,
        max: Double,
        count: Int,
        isDecimal: Boolean,
        decimalPlaces: Int
    ): List<String> {
        val secureRandom = SecureRandom()
        return List(count) {
            val randomValue = min + secureRandom.nextDouble() * (max - min)
            if (isDecimal) {
                // Format decimal number with specified decimal places
                "%.${decimalPlaces}f".format(randomValue)
            } else {
                // For integers, round to nearest integer
                randomValue.toInt().toString()
            }
        }
    }

    private fun copyToClipboard() {
        val text = binding.tvResults.text.toString()
        if (text.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Generated Numbers", text)
            clipboard.setPrimaryClip(clip)
            showMessage(getString(R.string.numbers_copied))
        }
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