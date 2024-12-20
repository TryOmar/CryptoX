package com.omar.cryptox.ui.trivia

data class MCQQuestion(
    val questionNumber: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    var selectedAnswerIndex: Int = -1,
    var isAnswered: Boolean = false
) 