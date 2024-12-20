package com.omar.cryptox.ui.generators

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentGeneratorsBinding

class GeneratorsFragment : Fragment() {
    private var _binding: FragmentGeneratorsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGeneratorsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnNumberGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generators_to_number_generator)
        }

        binding.btnNameGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generators_to_name_generator)
        }

        binding.btnPasswordGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generators_to_password_generator)
        }

        binding.btnCustomGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generators_to_custom_generator)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 