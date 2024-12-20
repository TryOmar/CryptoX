package com.omar.cryptox.ui.trivia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.omar.cryptox.databinding.FragmentMcqBinding

class MCQFragment : Fragment() {
    private var _binding: FragmentMcqBinding? = null
    private val binding get() = _binding!!
    private lateinit var mcqAdapter: MCQAdapter

    // Sample questions - replace with your actual questions
    private val questions = listOf(
        MCQQuestion(
            1,
            "What is cryptography?",
            listOf(
                "A type of writing system",
                "The art of protecting information by transforming it into an unreadable format",
                "A computer programming language",
                "A method of storing data"
            ),
            1
        ),
        MCQQuestion(
            2,
            "Which of these is NOT a type of cryptographic algorithm?",
            listOf(
                "AES",
                "RSA",
                "HTML",
                "DES"
            ),
            2
        ),
        // Add more questions here
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMcqBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewPager()
    }

    private fun setupViewPager() {
        mcqAdapter = MCQAdapter(questions) { position ->
            // Auto-advance to next question after 3 seconds
            if (position < questions.size - 1) {
                binding.viewPager.postDelayed({
                    binding.viewPager.currentItem = position + 1
                }, 3000)
            }
        }

        binding.viewPager.apply {
            adapter = mcqAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            
            // Add page transformation for better visual effect
            setPageTransformer(MCQPageTransformer())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class MCQPageTransformer : ViewPager2.PageTransformer {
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