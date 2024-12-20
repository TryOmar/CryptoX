package com.omar.cryptox.ui.trivia

import android.content.res.ColorStateList
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.omar.cryptox.R
import com.omar.cryptox.databinding.ItemMcqQuestionBinding

class MCQAdapter(
    private val questions: List<MCQQuestion>,
    private val onAnswerSelected: (Int) -> Unit
) : RecyclerView.Adapter<MCQAdapter.QuestionViewHolder>() {

    inner class QuestionViewHolder(private val binding: ItemMcqQuestionBinding) : RecyclerView.ViewHolder(binding.root) {
        private val buttons = listOf(
            binding.btnOptionA,
            binding.btnOptionB,
            binding.btnOptionC,
            binding.btnOptionD
        )

        fun bind(question: MCQQuestion) {
            binding.tvQuestionNumber.text = "Question ${question.questionNumber}"
            binding.tvQuestion.text = question.question

            // Set up option buttons
            question.options.forEachIndexed { index, option ->
                buttons[index].apply {
                    text = option
                    isEnabled = !question.isAnswered
                    
                    // Restore previous answer state if question was answered
                    if (question.isAnswered) {
                        when (index) {
                            question.correctAnswerIndex -> {
                                setButtonColor(this, true)
                            }
                            question.selectedAnswerIndex -> {
                                if (index != question.correctAnswerIndex) {
                                    setButtonColor(this, false)
                                }
                            }
                        }
                    } else {
                        // Reset button appearance using default colors
                        strokeColor = ColorStateList.valueOf(
                            ContextCompat.getColor(context, android.R.color.darker_gray)
                        )
                        setTextColor(ContextCompat.getColor(context, android.R.color.tab_indicator_text))
                    }

                    setOnClickListener {
                        if (!question.isAnswered) {
                            question.isAnswered = true
                            question.selectedAnswerIndex = index
                            
                            // Disable all buttons
                            buttons.forEach { it.isEnabled = false }
                            
                            // Show correct/incorrect feedback
                            if (index == question.correctAnswerIndex) {
                                setButtonColor(this, true)
                            } else {
                                setButtonColor(this, false)
                                // Show correct answer
                                setButtonColor(buttons[question.correctAnswerIndex], true)
                            }

                            // Notify answer selection
                            onAnswerSelected(adapterPosition)
                            
                            // Auto-advance after 3 seconds if not the last question
                            if (adapterPosition < questions.size - 1) {
                                Handler(Looper.getMainLooper()).postDelayed({
                                    onAnswerSelected(adapterPosition)
                                }, 3000)
                            }
                        }
                    }
                }
            }
        }

        private fun setButtonColor(button: MaterialButton, isCorrect: Boolean) {
            val context = button.context
            if (isCorrect) {
                button.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(context, android.R.color.holo_green_light))
                button.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark))
            } else {
                button.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(context, android.R.color.holo_red_light))
                button.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark))
            }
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
} 