package com.omar.cryptox.ui.cryptography

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentCryptographyBinding

class CryptographyFragment : Fragment() {
    private var _binding: FragmentCryptographyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCryptographyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnSubstitutionCiphers.setOnClickListener {
            findNavController().navigate(R.id.action_cryptography_to_substitution)
        }
        
        binding.btnTranspositionCiphers.setOnClickListener {
            findNavController().navigate(R.id.action_cryptography_to_transposition)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 