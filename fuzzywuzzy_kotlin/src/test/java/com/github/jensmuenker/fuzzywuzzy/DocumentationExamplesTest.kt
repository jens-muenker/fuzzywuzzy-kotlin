// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import kotlin.math.roundToInt

/** The documented examples print scores with two decimals. */
private const val TOLERANCE = 0.005

/**
 * Pins the results shown in the README and in `docs/`, because documented examples otherwise
 * become wrong without anyone noticing.
 */
class DocumentationExamplesTest {
    /** Same list as in `docs/extraction.md`, so that its results can be compared line by line. */
    private val cities = listOf("Berlin", "Bern", "Bergen", "Dublin", "Lisbon", "East Berlin")

    /** Guards the scores that explain processing and how plain and partial ratios differ. */
    @Test
    fun ratioExamples() {
        assertEquals(61.54, Fuzz.ratio("kitten", "sitting"), TOLERANCE)
        assertEquals(83.33, Fuzz.ratio("Berlin", "berlin"), TOLERANCE)
        assertEquals(100.0, Fuzz.ratio("Berlin", "berlin", processor = Utils::defaultProcess), TOLERANCE)
        assertEquals(0.0, Fuzz.ratio("kitten", "sitting", scoreCutoff = 70.0), TOLERANCE)
        assertEquals(52.63, Fuzz.ratio("river", "the river bank"), TOLERANCE)
        assertEquals(100.0, Fuzz.partialRatio("river", "the river bank"), TOLERANCE)
    }

    /** Guards the scores that explain word order, repetitions and the weighted combination. */
    @Test
    fun tokenAndWeightedExamples() {
        assertEquals(60.0, Fuzz.ratio("green apple pie", "pie apple green"), TOLERANCE)
        assertEquals(100.0, Fuzz.tokenSortRatio("green apple pie", "pie apple green"), TOLERANCE)
        assertEquals(80.0, Fuzz.partialTokenSortRatio("apple pie", "pie green apple"), TOLERANCE)
        assertEquals(100.0, Fuzz.tokenSetRatio("green apple", "apple apple green green"), TOLERANCE)
        assertEquals(100.0, Fuzz.partialTokenSetRatio("green apple", "red apple"), TOLERANCE)
        assertEquals(50.0, Fuzz.wRatio("apple pie", "Pie, apple!"), TOLERANCE)
        assertEquals(95.0, Fuzz.wRatio("apple pie", "Pie, apple!", processor = Utils::defaultProcess), TOLERANCE)
        assertEquals(0.0, Fuzz.qRatio("", ""), TOLERANCE)
    }

    /** Guards the search examples including order, limit, cutoff and the choice of the scorer. */
    @Test
    fun searchExamples() {
        val process: (String) -> String = Utils::defaultProcess

        assertEquals(0, Process.extractOne("berlin", cities)?.key)
        assertEquals(83.33, Process.extractOne("berlin", cities)!!.score, TOLERANCE)
        assertEquals(
            listOf("Berlin", "East Berlin", "Bern", "Bergen", "Dublin"),
            Process.extract("berlin", cities, processor = process).map { it.choice },
        )
        assertEquals(
            listOf("Berlin", "East Berlin"),
            Process.extract("berlin", cities, processor = process, limit = 3, scoreCutoff = 85.0).map { it.choice },
        )
        assertEquals(6, Process.extract("berlin", cities, processor = process, limit = null).size)
        assertEquals(
            listOf(100, 80, 66, 66, 50, 90),
            Process.extractIter("berlin", cities, processor = process).map { it.score.toInt() }.toList(),
        )
        assertEquals("Berlin", Process.extractOne("berlin", cities, scorer = Fuzz::ratio, processor = process)?.choice)
    }

    /** Guards the example of a custom scorer. */
    @Test
    fun customScorer() {
        val sameLength: Scorer = { query, choice, _ -> if (query.length == choice.length) 100.0 else 0.0 }

        assertEquals("Bern", Process.extractOne("Oslo", cities, scorer = sameLength)?.choice)
    }

    /** Guards the example of the migration guide, which users copy while upgrading. */
    @Test
    fun migrationExample() {
        val best = Process.extract("berlin", cities, processor = Utils::defaultProcess, limit = 3, scoreCutoff = 80.0)

        assertEquals(listOf("Berlin", "East Berlin", "Bern"), best.map { it.choice })
        assertEquals(95, Fuzz.wRatio("apple pie", "Pie, apple!", processor = Utils::defaultProcess).roundToInt())
    }

    /** Guards the map and custom object examples. */
    @Test
    fun mapsAndCustomObjects() {
        val capitals = mapOf("de" to "Berlin", "ie" to "Dublin")
        assertEquals("de", Process.extractOne("Berlin", capitals)?.key)

        val places = listOf(City("Dublin", "Ireland"), City("Lisbon", "Portugal"))
        val best =
            Process.extractOne(City("lisbon", "portugal"), places, processor = { "${it.name} ${it.country}".lowercase() })

        assertSame(places[1], best?.choice)
        assertEquals(100.0, best!!.score, TOLERANCE)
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
