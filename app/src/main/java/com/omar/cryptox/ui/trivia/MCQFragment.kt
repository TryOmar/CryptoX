package com.omar.cryptox.ui.trivia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.omar.cryptox.data.CryptoTriviaData
import com.omar.cryptox.databinding.FragmentMcqBinding

class MCQFragment : Fragment() {
    private var _binding: FragmentMcqBinding? = null
    private val binding get() = _binding!!
    private lateinit var mcqAdapter: MCQAdapter
    private var currentQuestions = mutableListOf<MCQQuestion>()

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
        setupQuestions()
    }

    private fun setupQuestions() {
        // Get total questions count from arguments
        val questionCount = arguments?.getInt("question_count", 5) ?: 5

        // Get all questions from CryptoTriviaData
        currentQuestions.clear()
        var currentIndex = 0
        
        // Keep fetching questions in batches of 5 until we have enough
        while (currentQuestions.size < questionCount && CryptoTriviaData.hasMoreQuestions(currentIndex)) {
            val (_, questions) = CryptoTriviaData.getFactsAndQuestions(currentIndex, 5)
            currentQuestions.addAll(questions)
            currentIndex += 5
        }

        // Take only the required number of questions
        val finalQuestions = currentQuestions.take(questionCount)

        // Update title to show total questions
        binding.tvTitle.text = "Quiz (${finalQuestions.size} Questions)"

        mcqAdapter = MCQAdapter(finalQuestions) { position ->
            // Auto-advance to next question after a delay
            if (position < finalQuestions.size - 1) {
                binding.viewPager.postDelayed({
                    binding.viewPager.currentItem = position + 1
                }, 1500)
            }
        }

        binding.viewPager.apply {
            adapter = mcqAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            
            // Add page transformation for better visual effect
            setPageTransformer(MCQPageTransformer())

            // Update question counter
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    binding.tvHint.text = "Question ${position + 1} of ${finalQuestions.size}"
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Reset all questions
        currentQuestions.forEach { question ->
            question.isAnswered = false
            question.selectedAnswerIndex = -1
        }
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