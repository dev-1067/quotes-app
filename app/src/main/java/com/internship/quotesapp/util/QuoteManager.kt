package com.internship.quotesapp.util

import com.internship.quotesapp.data.model.Quote
import kotlin.random.Random

class QuoteManager(
    private val allQuotes: List<Quote>,
    private val random: Random = Random.Default
) {
    private var activeList: List<Quote> = allQuotes
    private var currentIndex: Int = 0

    fun setFilter(category: String, favoriteIds: Set<Int> = emptySet()) {
        activeList = when (category) {
            "All" -> allQuotes
            "Favorites" -> allQuotes.filter { favoriteIds.contains(it.id) }
            else -> allQuotes.filter { it.category.equals(category, ignoreCase = true) }
        }
        currentIndex = 0
    }

    fun currentQuote(): Quote? = activeList.getOrNull(currentIndex)

    fun currentPositionLabel(): String {
        if (activeList.isEmpty()) return "0 / 0"
        return "${currentIndex + 1} / ${activeList.size}"
    }

    fun totalCount(): Int = activeList.size

    fun nextQuote(): Quote? {
        if (activeList.isEmpty()) return null
        currentIndex = (currentIndex + 1) % activeList.size
        return activeList[currentIndex]
    }

    fun previousQuote(): Quote? {
        if (activeList.isEmpty()) return null
        currentIndex = if (currentIndex - 1 < 0) activeList.size - 1 else currentIndex - 1
        return activeList[currentIndex]
    }

    fun randomQuote(): Quote? {
        if (activeList.isEmpty()) return null
        if (activeList.size == 1) {
            currentIndex = 0
            return activeList[0]
        }
        var nextIndex: Int
        do {
            nextIndex = random.nextInt(activeList.size)
        } while (nextIndex == currentIndex)
        currentIndex = nextIndex
        return activeList[currentIndex]
    }

    companion object {
        fun formatForSharing(quote: Quote): String {
            return "\"${quote.text}\"\n\n— ${quote.author}"
        }
    }
}
