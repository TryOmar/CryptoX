package com.omar.cryptox.ui.trivia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentFactsBinding
import com.omar.cryptox.databinding.ItemFactBinding

/**
 * A Fragment that displays interesting facts about cryptography and security.
 * Features include:
 * - Random fact display with animations
 * - Navigation through fact history
 * - No immediate fact repetition
 */
class FactsFragment : Fragment() {
    private var _binding: FragmentFactsBinding? = null
    private val binding get() = _binding!!
    private lateinit var factsAdapter: FactsAdapter
    private val viewedFacts = mutableListOf<String>()
    private val remainingFacts = mutableListOf<String>()

    /**
     * Collection of cryptography and security facts organized by categories.
     */
    private val facts = listOf(
        // Historical Facts
        "The word 'cryptography' originates from the Greek words 'kryptos' (hidden) and 'graphein' (to write).",
        "The Caesar cipher was one of the earliest known encryption techniques, used by Julius Caesar around 58 BC.",
        "Ancient Greeks developed the first known steganographic technique by writing messages on wooden tablets and covering them with wax.",

        // Modern Cryptography
        "The Data Encryption Standard (DES) became the first publicly known encryption standard in 1977.",
        "RSA encryption, developed by Rivest, Shamir, and Adleman, is based on the mathematical complexity of prime number factorization.",
        "Modern AES encryption is so secure that it would take billions of years to crack using current technology.",

        // Historical Impact
        "The Enigma machine used in World War II could generate over 158 quintillion different encryption combinations.",
        "The breaking of the Enigma code by Allied cryptanalysts is estimated to have shortened World War II by two years.",

        // Future Technology
        "Quantum cryptography represents the future of secure communication, promising theoretically unbreakable encryption.",
        "Modern steganography can conceal an entire document within a digital image while maintaining the image's visual quality."
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeFacts()
        setupViewPager()
    }

    private fun initializeFacts() {
        // Start with a random fact
        remainingFacts.addAll(facts)
        val firstFact = remainingFacts.random()
        remainingFacts.remove(firstFact)
        viewedFacts.add(firstFact)
    }

    private fun setupViewPager() {
        factsAdapter = FactsAdapter(viewedFacts)
        binding.viewPager.apply {
            adapter = factsAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            
            // Add page transformation for better visual effect
            setPageTransformer(FactPageTransformer())

            // Register page change callback
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    // If we're at the last page, add a new random fact
                    if (position == viewedFacts.size - 1 && remainingFacts.isNotEmpty()) {
                        val nextFact = remainingFacts.random()
                        remainingFacts.remove(nextFact)
                        viewedFacts.add(nextFact)
                        factsAdapter.notifyItemInserted(viewedFacts.size - 1)
                    }
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class FactsAdapter(private val facts: List<String>) : 
    RecyclerView.Adapter<FactsAdapter.FactViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FactViewHolder {
        val binding = ItemFactBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FactViewHolder, position: Int) {
        holder.bind(facts[position])
    }

    override fun getItemCount() = facts.size

    class FactViewHolder(private val binding: ItemFactBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(fact: String) {
            binding.tvFactContent.text = fact
        }
    }
}

class FactPageTransformer : ViewPager2.PageTransformer {
    private val MIN_SCALE = 0.85f
    private val MIN_ALPHA = 0.5f

    override fun transformPage(page: View, position: Float) {
        val pageWidth = page.width
        val pageHeight = page.height

        when {
            position < -1 -> { // Page is far off-screen to the left
                page.alpha = 0f
            }
            position <= 1 -> { // Page is visible or entering
                // Scale the page down (between MIN_SCALE and 1)
                val scaleFactor = MIN_SCALE.coerceAtLeast(1 - kotlin.math.abs(position))
                val vertMargin = pageHeight * (1 - scaleFactor) / 2
                val horzMargin = pageWidth * (1 - scaleFactor) / 2
                
                if (position < 0) {
                    page.translationX = horzMargin - vertMargin / 2
                } else {
                    page.translationX = -horzMargin + vertMargin / 2
                }

                // Scale the page
                page.scaleX = scaleFactor
                page.scaleY = scaleFactor

                // Fade the page relative to its size.
                page.alpha = MIN_ALPHA + (scaleFactor - MIN_SCALE) / (1 - MIN_SCALE) * (1 - MIN_ALPHA)
            }
            else -> { // Page is far off-screen to the right
                page.alpha = 0f
            }
        }
    }
} 