// SPDX-License-Identifier: GPL-2.0-or-later
package com.github.jensmuenker.fuzzywuzzy.sample

import com.github.jensmuenker.fuzzywuzzy.FuzzySearch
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
