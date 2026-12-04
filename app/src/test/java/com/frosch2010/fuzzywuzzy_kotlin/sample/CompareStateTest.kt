package com.frosch2010.fuzzywuzzy_kotlin.sample

import com.frosch2010.fuzzywuzzy_kotlin.FuzzySearch
import org.junit.Assert.assertEquals
import org.junit.Test

class CompareStateTest {
    @Test
    fun emptyFirstInputIsMissing() = assertEquals(CompareResult.MissingInput, compare("", "abc"))

    @Test
    fun emptySecondInputIsMissing() = assertEquals(CompareResult.MissingInput, compare("abc", ""))

    @Test
    fun identicalStringsGiveHundred() = assertEquals(CompareResult.Ratio(100), compare("abc", "abc"))

    @Test
    fun similarStringsGiveRatio() =
        assertEquals(
            CompareResult.Ratio(FuzzySearch.ratio("mysmilarstring", "mysimilarstring")),
            compare("mysmilarstring", "mysimilarstring"),
        )
}
