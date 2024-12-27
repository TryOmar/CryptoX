package com.omar.cryptox.ui.trivia

import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.omar.cryptox.R
import com.omar.cryptox.data.TriviaItem
import com.omar.cryptox.databinding.ItemMcqQuestionBinding

class MCQAdapter(
    private val questions: List<TriviaItem>,
    private val onAnswerSelected: (Int) -> Unit
) : RecyclerView.Adapter<MCQAdapter.QuestionViewHolder>() {

    inner class QuestionViewHolder(private val binding: ItemMcqQuestionBinding) : RecyclerView.ViewHolder(binding.root) {
        private val buttons = listOf(
            binding.btnOptionA,
            binding.btnOptionB,
            binding.btnOptionC,
            binding.btnOptionD
        )

        fun bind(question: TriviaItem) {
            // Set progress
            val progress = ((question.questionNumber.toFloat() / questions.size) * 100).toInt()
            binding.progressIndicator.setProgress(progress, true)

            binding.tvQuestionNumber.text = "Question ${question.questionNumber} of ${questions.size}"
            binding.tvQuestion.text = question.question

            // Set up option buttons
            question.options.forEachIndexed { index, option ->
                buttons[index].apply {
                    text = option
                    isEnabled = !question.isAnswered
                    elevation = 0f // Remove elevation
                    
                    // Restore previous answer state if question was answered
                    if (question.isAnswered) {
                        when (index) {
                            question.correctAnswer -> {
                                setButtonColor(this, true)
                            }
                            question.selectedAnswer -> {
                                if (index != question.correctAnswer) {
                                    setButtonColor(this, false)
                                }
                            }
                        }
                    } else {
                        // Reset button appearance
                        strokeColor = ColorStateList.valueOf(context.getColor(com.google.android.material.R.color.material_on_surface_emphasis_medium))
                        setTextColor(context.getColor(com.google.android.material.R.color.material_on_surface_emphasis_high_type))
                        setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent))
                    }
                    
                    setOnClickListener {
                        if (!question.isAnswered) {
                            question.isAnswered = true
                            question.selectedAnswer = index
                            
                            // Disable all buttons
                            buttons.forEach { it.isEnabled = false }
                            
                            // Animate the selected button
                            animateButtonSelection(this)
                            
                            // Show correct/incorrect feedback with animation
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (index == question.correctAnswer) {
                                    setButtonColor(this, true)
                                } else {
                                    setButtonColor(this, false)
                                    // Show correct answer with animation
                                    animateButtonSelection(buttons[question.correctAnswer])
                                    setButtonColor(buttons[question.correctAnswer], true)
                                }
                                
                                // Notify fragment about answer selection
                                onAnswerSelected(adapterPosition)
                            }, 300)
                        }
                    }
                }
            }
        }

        private fun setButtonColor(button: MaterialButton, isCorrect: Boolean) {
            val context = button.context
            
            val color = if (isCorrect) {
                context.getColor(com.google.android.material.R.color.material_on_primary_emphasis_high_type)
            } else {
                context.getColor(com.google.android.material.R.color.error_color_material_light)
            }
            
            // Start color animation
            val colorAnimation = ValueAnimator.ofArgb(
                context.getColor(com.google.android.material.R.color.material_on_surface_emphasis_medium),
                color
            )

            colorAnimation.apply {
                duration = 300
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animation ->
                    val color = animation.animatedValue as Int
                    button.strokeColor = ColorStateList.valueOf(color)
                    button.setTextColor(color)
                }
                start()
            }
            
            // Keep background transparent
            button.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent))
            
            // Animate stroke width
            ValueAnimator.ofInt(2, 3).apply {
                duration = 300
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animation ->
                    button.strokeWidth = (animation.animatedValue as Int).dp
                }
                start()
            }
        }

        private fun animateButtonSelection(button: MaterialButton) {
            button.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(150)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .withEndAction {
                    button.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .start()
                }
                .start()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val binding = ItemMcqQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        holder.bind(questions[position])
    }

    override fun getItemCount() = questions.size

    private val Int.dp: Int
        get() = (this * Resources.getSystem().displayMetrics.density).toInt()
} 