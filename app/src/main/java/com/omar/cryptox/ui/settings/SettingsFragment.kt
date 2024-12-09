package com.omar.cryptox.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSettingsBinding
import com.omar.cryptox.utils.ThemeManager

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupThemeSwitch()
    }

    private fun setupThemeSwitch() {
        // Set initial state
        binding.switchTheme.apply {
            isChecked = ThemeManager.isDarkMode(requireContext())
            text = if (isChecked) getString(R.string.dark_mode) else getString(R.string.light_mode)
            
            setOnCheckedChangeListener { buttonView, isChecked ->
                text = if (isChecked) getString(R.string.dark_mode) else getString(R.string.light_mode)
                ThemeManager.setDarkMode(requireContext(), isChecked)
                showThemeChangeMessage()
            }
        }
    }

    private fun showThemeChangeMessage() {
        Snackbar.make(
            binding.root,
            getString(R.string.theme_changed),
            Snackbar.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 