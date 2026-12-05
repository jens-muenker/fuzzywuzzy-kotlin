// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Pins the results shown in the README and in `docs/`, because documented examples otherwise
 * become wrong without anyone noticing.
 */
class DocumentationExamplesTest {
    /** Same list as in `docs/extraction.md`, so that its results can be compared line by line. */
    private val cities = listOf("Berlin", "Bern", "Bergen", "Dublin", "Lisbon", "East Berlin")

    /** Guards the scores that explain how plain and partial ratios differ. */
    @Test
    fun ratioExamples() {
        assertEquals(62, FuzzySearch.ratio("kitten", "sitting"))
        assertEquals(83, FuzzySearch.ratio("Berlin", "berlin"))
        assertEquals(100, FuzzySearch.ratio("Berlin", "berlin", TextProcessor.DEFAULT))
        assertEquals(53, FuzzySearch.ratio("river", "the river bank"))
        assertEquals(100, FuzzySearch.partialRatio("river", "the river bank"))
    }

    /** Guards the scores that explain word order, repetitions and the weighted combination. */
    @Test
    fun tokenAndWeightedExamples() {
        assertEquals(60, FuzzySearch.ratio("green apple pie", "pie apple green"))
        assertEquals(100, FuzzySearch.tokenSortRatio("green apple pie", "pie apple green"))
        assertEquals(80, FuzzySearch.tokenSortPartialRatio("apple pie", "pie green apple"))
        assertEquals(100, FuzzySearch.tokenSetRatio("green apple", "apple apple green green"))
        assertEquals(100, FuzzySearch.tokenSetPartialRatio("green apple", "red apple"))
        assertEquals(95, FuzzySearch.weightedRatio("apple pie", "Pie, apple!"))
    }

    /** Guards the search examples including order, limit and cutoff. */
    @Test
    fun searchExamples() {
        assertEquals(ExtractedResult("Berlin", "Berlin", 100, 0), FuzzySearch.extractOne("berlin", cities))
        assertEquals(listOf(100, 90, 80), FuzzySearch.extractTop("berlin", cities, 3).map { it.score })
        assertEquals(
            listOf("Berlin", "East Berlin"),
            FuzzySearch.extractTop("berlin", cities, 3, cutoff = 85).map { it.item },
        )
        assertEquals(listOf(100, 80, 67, 67, 50, 90), FuzzySearch.extractAll("berlin", cities).map { it.score })
        assertEquals(
            listOf("Berlin", "East Berlin", "Bern"),
            FuzzySearch.extractSorted("berlin", cities, cutoff = 70).map { it.item },
        )
        assertEquals(83, FuzzySearch.extractOne("berlin", cities, Scorer.RATIO)?.score)
    }

    /** Guards the behaviour without any match, which callers have to handle. */
    @Test
    fun noMatch() {
        assertNull(FuzzySearch.extractOne("berlin", emptyList()))
        assertNull(FuzzySearch.extractOne("berlin", cities, cutoff = 101))
        assertThrows(IllegalArgumentException::class.java) { FuzzySearch.extractTop("berlin", cities, -1) }
    }

    /** Guards the custom object example and that every search method accepts objects. */
    @Test
    fun customObjects() {
        val places = listOf(City("Dublin", "Ireland"), City("Lisbon", "Portugal"))
        val text = { city: City -> "${city.name} ${city.country}" }

        val best = FuzzySearch.extractOne("lisbon portugal", places, toText = text)

        assertSame(places[1], best?.item)
        assertEquals(100, best?.score)
        assertEquals(2, FuzzySearch.extractAll("lisbon", places, text).size)
        assertEquals("Lisbon Portugal", FuzzySearch.extractSorted("lisbon", places, text).first().text)
        assertEquals(1, FuzzySearch.extractTop("lisbon", places, 1, text).single().index)
    }

    /** Guards that every ready-made scorer is wired to its method. */
    @Test
    fun scorers() {
        val first = "green apple pie"
        val second = "pie apple"
        assertEquals(FuzzySearch.ratio(first, second), Scorer.RATIO.score(first, second))
        assertEquals(FuzzySearch.partialRatio(first, second), Scorer.PARTIAL_RATIO.score(first, second))
        assertEquals(FuzzySearch.tokenSortRatio(first, second), Scorer.TOKEN_SORT_RATIO.score(first, second))
        assertEquals(FuzzySearch.tokenSetRatio(first, second), Scorer.TOKEN_SET_RATIO.score(first, second))
        assertEquals(FuzzySearch.weightedRatio(first, second), Scorer.WEIGHTED_RATIO.score(first, second))
    }

    /**
     * Element type of the custom object example.
     *
     * @property name first part of the compared text
     * @property country second part of the compared text
     */
    private data class City(
        val name: String,
        val country: String,
    )
}
