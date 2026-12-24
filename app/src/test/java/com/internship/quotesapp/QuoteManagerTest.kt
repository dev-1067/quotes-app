package com.internship.quotesapp

import com.internship.quotesapp.data.QuoteRepository
import com.internship.quotesapp.util.QuoteManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import kotlin.random.Random

class QuoteManagerTest {

    @Test
    fun `nextQuote and previousQuote cycle cleanly`() {
        val manager = QuoteManager(QuoteRepository.quotes)
        val first = manager.currentQuote()
        assertNotNull(first)
        assertEquals("1 / 30", manager.currentPositionLabel())

        val second = manager.nextQuote()
        assertEquals(2, second?.id)
        assertEquals("2 / 30", manager.currentPositionLabel())

        val backToFirst = manager.previousQuote()
        assertEquals(first?.id, backToFirst?.id)

        val wrappedToLast = manager.previousQuote()
        assertEquals(30, wrappedToLast?.id)
    }

    @Test
    fun `randomQuote picks a different quote when multiple exist`() {
        val manager = QuoteManager(QuoteRepository.quotes, Random(42))
        val initial = manager.currentQuote()
        val randomPicked = manager.randomQuote()
        assertNotNull(randomPicked)
        assertNotEquals(initial?.id, randomPicked?.id)
    }

    @Test
    fun `setFilter filters quotes by category`() {
        val manager = QuoteManager(QuoteRepository.quotes)
        manager.setFilter("Creativity")
        assertEquals(6, manager.totalCount())
        assertEquals("Creativity", manager.currentQuote()?.category)
    }

    @Test
    fun `formatForSharing builds clean quote and author text`() {
        val quote = QuoteRepository.quotes.first()
        val formatted = QuoteManager.formatForSharing(quote)
        assertEquals("\"${quote.text}\"\n\n— ${quote.author}", formatted)
    }
}
