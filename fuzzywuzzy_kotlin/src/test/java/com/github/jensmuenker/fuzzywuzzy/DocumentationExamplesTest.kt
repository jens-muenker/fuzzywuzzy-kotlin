// SPDX-License-Identifier: GPL-2.0-or-later
package com.github.jensmuenker.fuzzywuzzy

import com.github.jensmuenker.fuzzywuzzy.algorithms.DefaultStringFunction
import com.github.jensmuenker.fuzzywuzzy.ratios.SimpleRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Pins the results shown in the README and in `docs/`, because documented examples otherwise
 * become wrong without anyone noticing.
 */
class DocumentationExamplesTest {
    private val engines =
        listOf("google", "bing", "facebook", "linkedin", "twitter", "googleplus", "bingnews", "plexoogl")

    private val topThree =
        "[(string: google, score: 83, index: 0), (string: googleplus, score: 75, index: 5), " +
            "(string: plexoogl, score: 43, index: 7)]"

    /** Guards the case sensitivity that the documentation warns about. */
    @Test
    fun preprocessingExamples() {
        assertEquals(75, FuzzySearch.ratio("New York", "new york"))
        assertEquals(100, FuzzySearch.ratio("New York", "new york", DefaultStringFunction()))
        assertEquals(100, FuzzySearch.weightedRatio("New York", "new york"))
    }

    /** Guards the scores that explain how the simple and partial ratios differ. */
    @Test
    fun simpleAndPartialRatioExamples() {
        assertEquals(72, FuzzySearch.ratio("mysmilarstring", "myawfullysimilarstirng"))
        assertEquals(97, FuzzySearch.ratio("mysmilarstring", "mysimilarstring"))
        assertEquals(27, FuzzySearch.ratio("similar", "somewhresimlrbetweenthisstring"))
        assertEquals(71, FuzzySearch.partialRatio("similar", "somewhresimlrbetweenthisstring"))
    }

    /** Guards the scores that explain word order and repetitions. */
    @Test
    fun tokenRatioExamples() {
        val first = "order words out of"
        val second = "  words out of order"
        assertEquals(68, FuzzySearch.ratio(first, second))
        assertEquals(100, FuzzySearch.tokenSortRatio(first, second))
        assertEquals(100, FuzzySearch.tokenSortPartialRatio(first, second))
        assertEquals(100, FuzzySearch.tokenSetRatio("fuzzy was a bear", "fuzzy fuzzy fuzzy bear"))
        assertEquals(100, FuzzySearch.tokenSetPartialRatio("fuzzy was a bear", "fuzzy fuzzy fuzzy bear"))
    }

    /** Guards the weighted ratio example. */
    @Test
    fun weightedRatioExample() {
        assertEquals(
            97,
            FuzzySearch.weightedRatio(
                "The quick brown fox jimps ofver the small lazy dog",
                "the quick brown fox jumps over the small lazy dog",
            ),
        )
    }

    /** Guards the best-match examples, including the documented failure on empty input. */
    @Test
    fun extractOneExamples() {
        val teams = listOf("Atlanta Falcons", "New York Jets", "New York Giants", "Dallas Cowboys")
        assertEquals("(string: Dallas Cowboys, score: 90, index: 3)", FuzzySearch.extractOne("cowboys", teams).toString())
        assertEquals("(string: google, score: 83, index: 0)", FuzzySearch.extractOne("goolge", engines).toString())
        assertEquals(
            "(string: google, score: 83, index: 0)",
            FuzzySearch.extractOne("goolge", engines, SimpleRatio()).toString(),
        )
        assertThrows(NoSuchElementException::class.java) { FuzzySearch.extractOne("goolge", emptyList()) }
    }

    /** Guards the difference between limit and cutoff, which the old documentation mixed up. */
    @Test
    fun limitAndCutoffExamples() {
        assertEquals(topThree, FuzzySearch.extractTop("goolge", engines, 3).toString())
        assertEquals(
            "[(string: google, score: 83, index: 0), (string: googleplus, score: 75, index: 5)]",
            FuzzySearch.extractTop("goolge", engines, 3, 50).toString(),
        )
        assertEquals(topThree, FuzzySearch.extractSorted("goolge", engines, 40).toString())
    }

    /** Guards that `extractAll` keeps the order of the collection. */
    @Test
    fun extractAllExample() {
        assertEquals(
            listOf(83, 22, 29, 29, 15, 75, 29, 43),
            FuzzySearch.extractAll("goolge", engines).map { it.score },
        )
    }

    /** Guards the custom object example, including that it compiles as written. */
    @Test
    fun customObjectExample() {
        val byName =
            object : ToStringFunction<Team> {
                override fun apply(item: Team): String = "${item.city} ${item.name}"
            }
        val teams = listOf(Team("New York", "Jets"), Team("Dallas", "Cowboys"))

        val match = FuzzySearch.extractOne("cowboys", teams, byName)

        assertSame(teams[1], match.referent)
        assertEquals(90, match.score)
    }

    /**
     * Element type of the custom object example.
     *
     * @property city first part of the compared text
     * @property name second part of the compared text
     */
    private data class Team(
        val city: String,
        val name: String,
    )
}
