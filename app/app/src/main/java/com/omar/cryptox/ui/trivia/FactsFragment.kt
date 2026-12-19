package com.omar.cryptox.ui.trivia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.omar.cryptox.R
import com.omar.cryptox.data.CryptoTriviaData
import com.omar.cryptox.databinding.FragmentFactsBinding
import com.omar.cryptox.databinding.ItemFactBinding

class FactsFragment : Fragment() {
    private var _binding: FragmentFactsBinding? = null
    private val binding get() = _binding!!
    private lateinit var factsAdapter: FactsAdapter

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
        _binding = FragmentFactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupViewPager()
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
                // Go back to parent (trivia page)
                findNavController().popBackStack()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupViewPager() {
        // Reset and shuffle questions when starting Facts
        CryptoTriviaData.resetAndShuffle()
        
        // Get first 5 facts from trivia items
        val initialTriviaItems = CryptoTriviaData.getTriviaItems()
        val initialFacts = initialTriviaItems.map { it.fact }
        
        factsAdapter = FactsAdapter(
            onQuizSelected = { startIndex, totalFacts ->
                // Navigate to MCQ fragment with all questions read so far
                findNavController().navigate(
                    R.id.action_factsFragment_to_mcqFragment,
                    bundleOf(
                        "question_count" to totalFacts, // Include all facts read
                        "from_facts" to true // Indicate this is from facts page
                    )
                )
            },
            onContinueSelected = { currentPosition ->
                // Calculate the next fact's position
                val nextPosition = currentPosition + 1
                binding.viewPager.setCurrentItem(nextPosition, true)
                
                // If we're near the end, load more facts
                if (nextPosition >= factsAdapter.itemCount - 2) {
                    if (CryptoTriviaData.hasMoreQuestions()) {
                        val newTriviaItems = CryptoTriviaData.getTriviaItems()
                        val newFacts = newTriviaItems.map { it.fact }
                        factsAdapter.addFacts(newFacts)
                    }
                }
            }
        )

        // Add initial facts
        factsAdapter.addFacts(initialFacts)

        binding.viewPager.apply {
            adapter = factsAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            
            // Add page transformation for better visual effect
            setPageTransformer(FactPageTransformer())

            // Register page change callback
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    
                    // If we're near the end, load more facts
                    if (position >= factsAdapter.itemCount - 2) {
                        if (CryptoTriviaData.hasMoreQuestions()) {
                            val newTriviaItems = CryptoTriviaData.getTriviaItems()
                            val newFacts = newTriviaItems.map { it.fact }
                            factsAdapter.addFacts(newFacts)
                        }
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

class FactsAdapter(
    private val onQuizSelected: (Int, Int) -> Unit, // startIndex, totalFacts
    private val onContinueSelected: (Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<AdapterItem>()

    sealed class AdapterItem {
        data class Fact(val content: String) : AdapterItem()
        data class QuizOption(val startIndex: Int, val totalFacts: Int) : AdapterItem()
    }

    companion object {
        private const val VIEW_TYPE_FACT = 0
        private const val VIEW_TYPE_QUIZ_OPTION = 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_FACT -> {
                val binding = ItemFactBinding.inflate(inflater, parent, false)
                FactViewHolder(binding)
            }
            VIEW_TYPE_QUIZ_OPTION -> {
                val binding = ItemFactBinding.inflate(inflater, parent, false)
                QuizOptionViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is AdapterItem.Fact -> (holder as FactViewHolder).bind(item.content)
            is AdapterItem.QuizOption -> (holder as QuizOptionViewHolder).bind(item.startIndex, item.totalFacts)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is AdapterItem.Fact -> VIEW_TYPE_FACT
            is AdapterItem.QuizOption -> VIEW_TYPE_QUIZ_OPTION
        }
    }

    override fun getItemCount() = items.size

    fun addFacts(newFacts: List<String>) {
        val startPosition = items.size
        val totalFacts = items.count { it is AdapterItem.Fact } + newFacts.size
        
        // Add facts and quiz option
        newFacts.forEach { fact ->
            items.add(AdapterItem.Fact(fact))
        }
        items.add(AdapterItem.QuizOption(0, totalFacts))
        
        notifyItemRangeInserted(startPosition, newFacts.size + 1)
    }

    inner class FactViewHolder(private val binding: ItemFactBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(fact: String) {
            binding.tvFactContent.text = fact
            binding.quizOptionsLayout.visibility = View.GONE
        }
    }

    inner class QuizOptionViewHolder(private val binding: ItemFactBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(startIndex: Int, totalFacts: Int) {
            // Hide fact content and show only quiz options
            binding.tvFactContent.visibility = View.GONE
            binding.quizOptionsLayout.visibility = View.VISIBLE

            // Update text to show total facts
            binding.tvQuizPrompt.text = "You've read ${totalFacts} facts!"
            binding.btnTakeQuiz.text = "Take Quiz on All ${totalFacts} Facts"
            
            // Set up button click listeners
            binding.btnTakeQuiz.setOnClickListener {
                onQuizSelected(startIndex, totalFacts)
            }
            
            binding.btnContinueReading.setOnClickListener {
                onContinueSelected(adapterPosition)
            }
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