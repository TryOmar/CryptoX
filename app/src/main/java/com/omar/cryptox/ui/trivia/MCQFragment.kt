package com.omar.cryptox.ui.trivia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.omar.cryptox.R
import com.omar.cryptox.data.CryptoTriviaData
import com.omar.cryptox.data.TriviaItem
import com.omar.cryptox.databinding.FragmentMcqBinding

class MCQFragment : Fragment() {
    private var _binding: FragmentMcqBinding? = null
    private val binding get() = _binding!!
    private lateinit var mcqAdapter: MCQAdapter
    private var currentQuestions = mutableListOf<TriviaItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable options menu
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMcqBinding.inflate(inflater, container, false)
        
        // Handle system back button press
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // If we're not on the first question, go back to previous question
                    if (binding.viewPager.currentItem > 0) {
                        binding.viewPager.currentItem = binding.viewPager.currentItem - 1
                    } else {
                        // If on first question, navigate back to trivia
                        navigateToTrivia()
                    }
                }
            }
        )
        
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupQuestions()
    }

    private fun setupToolbar() {
        // Enable back button in toolbar
        (requireActivity() as androidx.appcompat.app.AppCompatActivity).supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                // Always navigate back to trivia page when toolbar back is clicked
                navigateToTrivia()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun navigateToTrivia() {
        // Always go back to trivia page, even if we came from facts
        findNavController().popBackStack(R.id.triviaFragment, false)
    }

    private fun setupQuestions() {
        // Get arguments
        val questionCount = arguments?.getInt("question_count", 5) ?: 5
        val isFromFacts = arguments?.getBoolean("from_facts", false) ?: false

        // Get questions based on source
        currentQuestions.clear()
        if (isFromFacts) {
            // Get questions from current facts session
            currentQuestions.addAll(CryptoTriviaData.getSpecificTriviaItems(questionCount))
        } else {
            // Reset and get new random questions
            CryptoTriviaData.resetAndShuffle()
            while (currentQuestions.size < questionCount && CryptoTriviaData.hasMoreQuestions()) {
                val questions = CryptoTriviaData.getTriviaItems()
                currentQuestions.addAll(questions)
            }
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
            
            // Enable swiping in both directions
            isUserInputEnabled = true

            // Register callback to update UI when page changes
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    // Update progress or any other UI elements if needed
                    binding.tvTitle.text = "Quiz (${position + 1}/${finalQuestions.size})"
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 