/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy

import org.junit.Assert.assertEquals
import org.junit.Test

class BugfixTest {
    @Test
    fun testIssue39() {
        val score =
            FuzzySearch.partialRatio(
                "kaution",
                "kdeffxxxiban:de1110010060046666666datum:16.11.17zeit:01:12uft0000899999tan076601testd.-20-maisonette-z4-jobas-hagkautionauszug",
            )

        assertEquals(100, score)
    }
}
