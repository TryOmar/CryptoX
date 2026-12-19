package com.omar.cryptox.ui.cryptography.substitution

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSubstitutionCiphersBinding

class SubstitutionCiphersFragment : Fragment() {
    private var _binding: FragmentSubstitutionCiphersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSubstitutionCiphersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnSimpleSubstitution.setOnClickListener {
                findNavController().navigate(R.id.action_substitution_to_simple_substitution)
            }
            btnCaesarCipher.setOnClickListener { navigateToCaesarCipher() }
            btnMonoalphabetic.setOnClickListener { navigateToMonoalphabeticCipher() }
            btnPolyalphabetic.setOnClickListener { navigateToPolyalphabeticCipher() }
            btnOneTimePad.setOnClickListener { navigateToOneTimePad() }
            btnHillCipher.setOnClickListener { navigateToHillCipher() }
            btnBinaryOneTimePad.setOnClickListener { navigateToBinaryOneTimePad() }
            btnDES.setOnClickListener { navigateToDES() }
        }
    }

    private fun navigateToSubstitutionCipher() {
        // Will implement navigation later
    }

    private fun navigateToCaesarCipher() {
        findNavController().navigate(R.id.action_substitution_to_caesar)
    }

    private fun navigateToMonoalphabeticCipher() {
        findNavController().navigate(R.id.action_substitution_to_simple_substitution)
    }

    private fun navigateToPolyalphabeticCipher() {
        findNavController().navigate(R.id.action_substitution_to_polyalphabetic)
    }

    private fun navigateToOneTimePad() {
        findNavController().navigate(R.id.action_substitution_to_one_time_pad)
    }

    private fun navigateToHillCipher() {
        findNavController().navigate(R.id.action_substitution_to_hill)
    }

    private fun navigateToBinaryOneTimePad() {
        findNavController().navigate(R.id.action_substitution_to_binary_one_time_pad)
    }

    private fun navigateToDES() {
        findNavController().navigate(R.id.action_substitution_to_des)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 