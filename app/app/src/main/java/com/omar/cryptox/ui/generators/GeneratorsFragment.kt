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
            findNavController().navigate(R.id.action_generatorsFragment_to_numberGeneratorFragment)
        }

        binding.btnNameGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generatorsFragment_to_nameGeneratorFragment)
        }

        binding.btnPasswordGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generatorsFragment_to_passwordGeneratorFragment)
        }

        binding.btnTextGenerator.setOnClickListener {
            findNavController().navigate(R.id.action_generatorsFragment_to_textGeneratorFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 