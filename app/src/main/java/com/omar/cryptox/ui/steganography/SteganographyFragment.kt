package com.omar.cryptox.ui.steganography

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSteganographyBinding

class SteganographyFragment : Fragment() {
    private var _binding: FragmentSteganographyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSteganographyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnLSB.setOnClickListener { navigateToLSB() }
            btnPVD.setOnClickListener { navigateToPVD() }
        }
    }

    private fun navigateToLSB() {
        findNavController().navigate(R.id.action_steganography_to_lsb)
    }

    private fun navigateToPVD() {
        findNavController().navigate(R.id.action_steganography_to_pvd)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 