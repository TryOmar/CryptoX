package com.omar.cryptox.data

object CryptoTriviaData {
    private var currentIndex = 0
    private var shuffledTriviaItems: List<TriviaItem> = emptyList()

    init {
        resetAndShuffle()
    }

    // Get 5 trivia items starting from current index and increment index
    fun getTriviaItems(): List<TriviaItem> {
        val items = shuffledTriviaItems.subList(
            currentIndex,
            minOf(currentIndex + 5, shuffledTriviaItems.size)
        )
        currentIndex += 5
        return items
    }

    // Get specific trivia items for facts-based quiz
    fun getSpecificTriviaItems(count: Int): List<TriviaItem> {
        return shuffledTriviaItems.take(count)
    }

    // Check if there are more questions available
    fun hasMoreQuestions(): Boolean {
        return currentIndex < shuffledTriviaItems.size
    }

    // Reset index and shuffle all questions
    fun resetAndShuffle() {
        currentIndex = 0
        // Get all items and shuffle them
        shuffledTriviaItems = TriviaData.allTriviaData
            .shuffled()
            .mapIndexed { index, item -> item.copy(questionNumber = index + 1) }
            .map { shuffleOptions(it) }
    }

    // Shuffle options of a single trivia item and update correct answer
    private fun shuffleOptions(item: TriviaItem): TriviaItem {
        val correctOption = item.options[item.correctAnswer]
        val shuffledOptions = item.options.shuffled()
        val newCorrectAnswer = shuffledOptions.indexOf(correctOption)
        
        return item.copy(
            options = shuffledOptions,
            correctAnswer = newCorrectAnswer
        )
    }
} 