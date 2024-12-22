package com.omar.cryptox.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentMainBinding

class MainFragment : Fragment() {
    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnCryptography.setOnClickListener { navigateToCryptography() }
            btnSteganography.setOnClickListener { navigateToSteganography() }
            btnGenerators.setOnClickListener { navigateToGenerators() }
            btnTrivia.setOnClickListener { navigateToTrivia() }
            btnSettings.setOnClickListener { navigateToSettings() }
            btnAbout.setOnClickListener { navigateToAbout() }
        }
    }

    private fun navigateToCryptography() {
        findNavController().navigate(R.id.action_main_to_cryptography)
    }

    private fun navigateToSteganography() {
        findNavController().navigate(R.id.action_main_to_steganography)
    }

    private fun navigateToGenerators() {
        findNavController().navigate(R.id.action_main_to_generators)
    }

    private fun navigateToTrivia() {
        findNavController().navigate(R.id.action_main_to_trivia)
    }

    private fun navigateToSettings() {
        findNavController().navigate(R.id.action_main_to_settings)
    }

    private fun navigateToAbout() {
        findNavController().navigate(R.id.action_main_to_about)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 