package com.omar.cryptox.ui.generators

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
import com.omar.cryptox.databinding.FragmentNameGeneratorBinding

class NameGeneratorFragment : Fragment() {
    private var _binding: FragmentNameGeneratorBinding? = null
    private val binding get() = _binding!!

    private val maleNames = listOf(
        "Omar", "Zayd", "Hassan", "Rami", "Samir",
        "Yusuf", "Karim", "Faris", "Ali", "Tariq",
        "Ahmad", "Mohammed", "Ibrahim", "Khalid", "Abdullah",
        "Hussein", "Ziad", "Tarek", "Walid", "Hamza"
    )

    private val femaleNames = listOf(
        "Amina", "Layla", "Sara", "Zaynab", "Mariam",
        "Fatima", "Noor", "Rana", "Yasmin", "Amira",
        "Huda", "Amal", "Reem", "Salma", "Dana",
        "Lina", "Mona", "Hanaa", "Sumaya", "Rania"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNameGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        updateUIWithDefaults()
    }

    private fun setupListeners() {
        with(binding) {
            btnGenerate.setOnClickListener { generateNames() }
            btnCopy.setOnClickListener { copyToClipboard() }
        }
    }

    private fun updateUIWithDefaults() {
        binding.apply {
            etNameLength.setText("2")
            tvResults.text = ""
            cardResults.visibility = View.GONE
        }
    }

    private fun generateNames() {
        binding.apply {
            try {
                val length = etNameLength.text.toString().toIntOrNull() ?: 0
                val isMale = rbMale.isChecked

                // Validate length
                if (length < 2 || length > 4) {
                    showError("Please enter a name length between 2 and 4")
                    return
                }

                // Generate name
                val generatedName = if (isMale) {
                    generateMaleName(length)
                } else {
                    generateFemaleFirstName(length)
                }
                
                tvResults.text = generatedName
                cardResults.visibility = View.VISIBLE
            } catch (e: Exception) {
                showError("An error occurred while generating names")
            }
        }
    }

    private fun generateMaleName(length: Int): String {
        return maleNames.shuffled().take(length).joinToString(" ")
    }

    private fun generateFemaleFirstName(length: Int): String {
        val femaleName = femaleNames.random()
        if (length == 1) return femaleName
        
        // For remaining parts, use male names
        val maleNameParts = maleNames.shuffled().take(length - 1)
        return listOf(femaleName).plus(maleNameParts).joinToString(" ")
    }

    private fun copyToClipboard() {
        val text = binding.tvResults.text.toString()
        if (text.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Generated Names", text)
            clipboard.setPrimaryClip(clip)
            showMessage(getString(R.string.name_copied))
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