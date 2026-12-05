// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy.sample

import org.junit.Assert.assertEquals
import org.junit.Test

class CompareStateTest {
    @Test
    fun emptyFirstInputIsMissing() = assertEquals(CompareResult.MissingInput, compare("", "abc"))

    @Test
    fun emptySecondInputIsMissing() = assertEquals(CompareResult.MissingInput, compare("abc", ""))

    @Test
    fun identicalStringsGiveHundred() = assertEquals(CompareResult.Ratio(100), compare("abc", "abc"))

    /** Pins a rounded value, because the library reports fractions and the screen shows integers. */
    @Test
    fun similarStringsGiveRatio() = assertEquals(CompareResult.Ratio(91), compare("colour", "color"))
}
