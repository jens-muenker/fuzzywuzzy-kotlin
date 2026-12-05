// SPDX-License-Identifier: GPL-2.0-or-later
package com.github.jensmuenker.fuzzywuzzy

import com.github.jensmuenker.fuzzywuzzy.ratios.SimpleRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FuzzySearchOverloadsTest {
    data class Team(
        val name: String,
    )

    private val choices = listOf("new york mets", "new york yankees", "atlanta braves", "boston red sox")
    private val teams = choices.map { Team(it) }
    private val lower =
        object : ToStringFunction<String> {
            override fun apply(item: String): String = item.lowercase()
        }
    private val team =
        object : ToStringFunction<Team> {
            override fun apply(item: Team): String = item.name
        }
    private val func = SimpleRatio()

    @Test
    fun ratiosWithStringFunction() {
        assertEquals(100, FuzzySearch.ratio("ABC", "abc", lower))
        assertEquals(100, FuzzySearch.partialRatio("ABC", "xabcx", lower))
        assertEquals(100, FuzzySearch.tokenSortRatio("B A", "a b", lower))
        assertEquals(100, FuzzySearch.tokenSortPartialRatio("B A", "a b", lower))
        assertEquals(100, FuzzySearch.tokenSetRatio("B A", "a b", lower))
        assertEquals(100, FuzzySearch.tokenSetPartialRatio("B A", "a b", lower))
        assertEquals(100, FuzzySearch.weightedRatio("ABC", "abc", lower))
    }

    @Test
    fun ratiosWithoutStringFunction() {
        assertEquals(100, FuzzySearch.ratio("abc", "abc"))
        assertEquals(100, FuzzySearch.partialRatio("abc", "xabcx"))
        assertEquals(100, FuzzySearch.tokenSortRatio("b a", "a b"))
        assertEquals(100, FuzzySearch.tokenSortPartialRatio("b a", "a b"))
        assertEquals(100, FuzzySearch.tokenSetRatio("b a", "a b"))
        assertEquals(100, FuzzySearch.tokenSetPartialRatio("b a", "a b"))
        assertEquals(100, FuzzySearch.weightedRatio("abc", "abc"))
    }

    @Test
    fun stringExtractOverloads() {
        assertEquals(2, FuzzySearch.extractTop("new york", choices, func, 2, 10).size)
        assertEquals(2, FuzzySearch.extractTop("new york", choices, 2, 10).size)
        assertEquals(2, FuzzySearch.extractTop("new york", choices, func, 2).size)
        assertEquals(2, FuzzySearch.extractTop("new york", choices, 2).size)
        assertEquals(4, FuzzySearch.extractSorted("new york", choices, func).size)
        assertTrue(FuzzySearch.extractSorted("new york", choices, func, 99).isEmpty())
        assertEquals(4, FuzzySearch.extractSorted("new york", choices).size)
        assertTrue(FuzzySearch.extractSorted("new york", choices, 99).isEmpty())
        assertEquals(4, FuzzySearch.extractAll("new york", choices, func).size)
        assertTrue(FuzzySearch.extractAll("new york", choices, func, 99).isEmpty())
        assertEquals(4, FuzzySearch.extractAll("new york", choices).size)
        assertEquals(4, FuzzySearch.extractAll("new york", choices, 0).size)
        assertEquals("new york mets", FuzzySearch.extractOne("new york mets", choices, func).string)
        assertEquals("new york mets", FuzzySearch.extractOne("new york mets", choices).string)
    }

    @Test
    fun genericExtractOverloads() {
        assertEquals(2, FuzzySearch.extractTop("new york", teams, team, func, 2, 10).size)
        assertEquals(2, FuzzySearch.extractTop("new york", teams, team, 2, 10).size)
        assertEquals(2, FuzzySearch.extractTop("new york", teams, team, func, 2).size)
        assertEquals(2, FuzzySearch.extractTop("new york", teams, team, 2).size)
        assertEquals(4, FuzzySearch.extractSorted("new york", teams, team, func).size)
        assertTrue(FuzzySearch.extractSorted("new york", teams, team, func, 99).isEmpty())
        assertEquals(4, FuzzySearch.extractSorted("new york", teams, team).size)
        assertTrue(FuzzySearch.extractSorted("new york", teams, team, 99).isEmpty())
        assertEquals(4, FuzzySearch.extractAll("new york", teams, team, func).size)
        assertTrue(FuzzySearch.extractAll("new york", teams, team, func, 99).isEmpty())
        assertEquals(4, FuzzySearch.extractAll("new york", teams, team).size)
        assertEquals(4, FuzzySearch.extractAll("new york", teams, team, 0).size)
        assertEquals(Team("new york mets"), FuzzySearch.extractOne("new york mets", teams, team, func).referent)
        assertEquals(Team("new york mets"), FuzzySearch.extractOne("new york mets", teams, team).referent)
    }
}
