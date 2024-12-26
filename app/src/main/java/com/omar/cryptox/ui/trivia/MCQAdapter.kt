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
                        // Reset button appearance
                        strokeColor = ColorStateList.valueOf(
                            ContextCompat.getColor(context, 
                                if ((context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) 
                                    == Configuration.UI_MODE_NIGHT_YES)
                                R.color.outline_color_dark else R.color.outline_color_light
                            )
                        )
                        setTextColor(ContextCompat.getColor(context, 
                            if ((context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) 
                                == Configuration.UI_MODE_NIGHT_YES)
                            android.R.color.white else android.R.color.black))
                        setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent))
                    }

                    setOnClickListener {
                        if (!question.isAnswered) {
                            question.isAnswered = true
                            question.selectedAnswerIndex = index
                            
                            // Disable all buttons
                            buttons.forEach { it.isEnabled = false }
                            
                            // Animate the selected button
                            animateButtonSelection(this)
                            
                            // Show correct/incorrect feedback with animation
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (index == question.correctAnswerIndex) {
                                    setButtonColor(this, true)
                                } else {
                                    setButtonColor(this, false)
                                    // Show correct answer with animation
                                    animateButtonSelection(buttons[question.correctAnswerIndex])
                                    setButtonColor(buttons[question.correctAnswerIndex], true)
                                }
                            }, 300)

                            // Notify answer selection
                            onAnswerSelected(adapterPosition)
                        }
                    }
                }
            }
        }

        private fun animateButtonSelection(button: MaterialButton) {
            val scaleX = button.scaleX
            val scaleY = button.scaleY
            
            // First, add a subtle elevation animation
            ValueAnimator.ofFloat(4f, 8f).apply {
                duration = 150
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animation ->
                    button.elevation = animation.animatedValue as Float
                }
                start()
            }
            
            // Then, add the scale animation
            button.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(150)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .withEndAction {
                    button.animate()
                        .scaleX(scaleX)
                        .scaleY(scaleY)
                        .setDuration(150)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()
                }
                .start()
        }

        private fun setButtonColor(button: MaterialButton, isCorrect: Boolean) {
            val context = button.context
            val isNightMode = (context.resources.configuration.uiMode and 
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            
            // Get theme-appropriate colors
            val correctColor = if (isNightMode) R.color.correct_answer_dark else R.color.correct_answer_light
            val correctBgColor = if (isNightMode) R.color.correct_answer_bg_dark else R.color.correct_answer_bg_light
            val wrongColor = if (isNightMode) R.color.wrong_answer_dark else R.color.wrong_answer_light
            val wrongBgColor = if (isNightMode) R.color.wrong_answer_bg_dark else R.color.wrong_answer_bg_light
            val outlineColor = if (isNightMode) R.color.outline_color_dark else R.color.outline_color_light

            // First, animate the elevation subtly
            ValueAnimator.ofFloat(button.elevation, 4f).apply {
                duration = 300
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animation ->
                    button.elevation = animation.animatedValue as Float
                }
                start()
            }

            // Then set the colors with a fade effect
            val colorAnimation = if (isCorrect) {
                ValueAnimator.ofArgb(
                    ContextCompat.getColor(context, outlineColor),
                    ContextCompat.getColor(context, correctColor)
                )
            } else {
                ValueAnimator.ofArgb(
                    ContextCompat.getColor(context, outlineColor),
                    ContextCompat.getColor(context, wrongColor)
                )
            }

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

            // Animate the background color very subtly
            val bgColor = if (isCorrect) {
                ContextCompat.getColor(context, correctBgColor)
            } else {
                ContextCompat.getColor(context, wrongBgColor)
            }
            
            ValueAnimator.ofArgb(
                ContextCompat.getColor(context, android.R.color.transparent),
                bgColor
            ).apply {
                duration = 300
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animation ->
                    button.setBackgroundColor(animation.animatedValue as Int)
                }
                start()
            }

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