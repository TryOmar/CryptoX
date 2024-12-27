package com.omar.cryptox.data

import com.omar.cryptox.ui.trivia.MCQQuestion

object CryptoTriviaData {
    // Get all facts from QuizData
    val facts: List<String> = TriviaData.allTriviaData.map { it.fact }

    // Convert QuizData items to MCQQuestion format
    val mcqQuestions: List<MCQQuestion> = TriviaData.allTriviaData.mapIndexed { index, triviaItem ->
        MCQQuestion(
            questionNumber = index + 1,
            question = triviaItem.question,
            options = triviaItem.options,
            correctAnswerIndex = triviaItem.correctAnswer
        )
    }

    // Get a subset of facts and their corresponding MCQ questions
    fun getFactsAndQuestions(startIndex: Int, count: Int = 5): Pair<List<String>, List<MCQQuestion>> {
        require(startIndex >= 0 && startIndex < facts.size) { "Invalid start index" }
        require(count > 0) { "Count must be positive" }
        
        val endIndex = minOf(startIndex + count, facts.size)
        return Pair(
            facts.subList(startIndex, endIndex),
            mcqQuestions.subList(startIndex, endIndex)
        )
    }

    // Check if there are more questions available after the given index
    fun hasMoreQuestions(currentIndex: Int): Boolean {
        return currentIndex < facts.size - 1
    }
} 