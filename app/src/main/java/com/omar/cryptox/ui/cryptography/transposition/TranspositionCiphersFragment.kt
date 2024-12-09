package com.omar.cryptox.ui.cryptography.transposition

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentTranspositionCiphersBinding

class TranspositionCiphersFragment : Fragment() {
    private var _binding: FragmentTranspositionCiphersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTranspositionCiphersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnSimpleTransposition.setOnClickListener { navigateToSimpleTransposition() }
            btnRailFence.setOnClickListener { navigateToRailFence() }
            btnRowColumn.setOnClickListener { navigateToRowColumn() }
        }
    }

    private fun navigateToSimpleTransposition() {
        findNavController().navigate(R.id.action_transposition_to_simple)
    }

    private fun navigateToRailFence() {
        findNavController().navigate(R.id.action_transposition_to_rail_fence)
    }

    private fun navigateToRowColumn() {
        findNavController().navigate(R.id.action_transposition_to_row_column)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 