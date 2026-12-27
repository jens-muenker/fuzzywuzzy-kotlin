// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Verifies the search behaviour that follows `rapidfuzz.process`, using scorers with obvious results. */
class ProcessTest {
    /** Rates by length, so that expected orders can be read from the choices. */
    private val byLength: Scorer = { _, choice, _ -> choice.length.toDouble() }

    /** Callers rely on `null` and empty lists instead of exceptions when nothing matches. */
    @Test
    fun nothingFound() {
        assertNull(Process.extractOne("a", emptyList<String>()))
        assertNull(Process.extractOne("a", listOf("bb"), scorer = byLength, scoreCutoff = 3.0))
        assertEquals(0, Process.extract("a", listOf("bb"), limit = 0).size)
        assertEquals(0, Process.extract("a", listOf("bb"), limit = -1).size)
    }

    /** Equal scores must keep the input order, and the cutoff includes its own value. */
    @Test
    fun orderAndCutoff() {
        val choices = listOf("a", "ccc", "bbb", "dd")

        assertEquals("ccc", Process.extractOne("q", choices, scorer = byLength)?.choice)
        assertEquals(listOf(1, 2, 3), Process.extract("q", choices, scorer = byLength, scoreCutoff = 2.0).map { it.key })
    }

    /** The best match raises the cutoff, and a perfect score ends the search early. */
    @Test
    fun extractOneNarrowsTheSearch() {
        val cutoffs = mutableListOf<Double>()
        val recording: Scorer = { _, choice, cutoff ->
            cutoffs += cutoff
            choice.toDouble()
        }

        Process.extractOne("q", listOf("40", "100", "70"), scorer = recording)

        assertEquals(listOf(0.0, 40.0), cutoffs)
    }

    /** Once the limit is reached, only better matches count, which the scorer is told. */
    @Test
    fun extractRaisesTheCutoffAtTheLimit() {
        val cutoffs = mutableListOf<Double>()
        val recording: Scorer = { _, choice, cutoff ->
            cutoffs += cutoff
            choice.toDouble()
        }

        val matches = Process.extract("q", listOf("40", "70", "50", "90", "10"), scorer = recording, limit = 2)

        assertEquals(listOf("90", "70"), matches.map { it.choice })
        assertEquals(listOf(0.0, 0.0, 40.0, 50.0, 70.0), cutoffs)
    }

    /** Lazy iteration must not rate elements nobody asked for. */
    @Test
    fun extractIterIsLazy() {
        var calls = 0
        val counting: Scorer = { _, _, _ -> (++calls).toDouble() }

        Process.extractIter("q", listOf("a", "b", "c"), scorer = counting).first()

        assertEquals(1, calls)
    }

    /** Every search method accepts maps and objects, each with its own overload. */
    @Test
    fun overloads() {
        val strings = mapOf("x" to "a", "y" to "abc")
        val numbers = listOf(1, 22)
        val numbersByName = mapOf("one" to 1, "many" to 333)
        val text = { number: Int -> number.toString() }

        assertEquals("y", Process.extract("q", strings, scorer = byLength).first().key)
        assertEquals(2, Process.extractIter("q", strings).count())
        assertEquals(22, Process.extract(0, numbers, scorer = byLength, processor = text).first().choice)
        assertEquals(2, Process.extractIter(0, numbers, processor = text).count())
        assertEquals("many", Process.extractOne(0, numbersByName, scorer = byLength, processor = text)?.key)
        assertEquals(1, Process.extract(0, numbersByName, processor = text, limit = 1).size)
        assertEquals(2, Process.extractIter(0, numbersByName, processor = text).count())
    }
}
