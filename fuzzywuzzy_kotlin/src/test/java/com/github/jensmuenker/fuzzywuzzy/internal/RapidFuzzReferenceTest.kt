// SPDX-License-Identifier: MIT
// Reference values taken from the RapidFuzz test suite (tests/test_fuzz.py), see NOTICE.
package com.github.jensmuenker.fuzzywuzzy.internal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** The reference values are published with five decimals. */
private const val TOLERANCE = 0.00001

/** Short input taken from the RapidFuzz tests. */
private const val METS = "new york mets"

/** Longer input that contains [METS], taken from the RapidFuzz tests. */
private const val GAME = "new york mets vs atlanta braves"

/** [GAME] with the teams swapped, to cover word order. */
private const val REVERSED_GAME = "atlanta braves vs new york mets"

/** Verifies the port against results the original library asserts about itself. */
class RapidFuzzReferenceTest {
    /** Identical strings are the baseline of every score. */
    @Test
    fun identicalStrings() {
        assertEquals(100.0, Scores.ratio(METS, METS), TOLERANCE)
        assertEquals(100.0, Scores.tokenSortRatio(METS, METS), TOLERANCE)
        assertEquals(100.0, Scores.partialTokenSortRatio(METS, METS), TOLERANCE)
        assertEquals(100.0, Scores.weightedRatio(METS, METS), TOLERANCE)
        assertNotEquals(100.0, Scores.ratio(METS, "new YORK mets"), TOLERANCE)
    }

    /** Contained and reordered strings show what the partial and token scores are for. */
    @Test
    fun containedAndReorderedStrings() {
        assertEquals(100.0, Scores.partialRatio(METS, "the wonderful new york mets"), TOLERANCE)
        assertEquals(100.0, Scores.partialTokenSortRatio(GAME, REVERSED_GAME), TOLERANCE)
        assertEquals(100.0, Scores.tokenSetRatio(GAME, REVERSED_GAME), TOLERANCE)
        assertEquals(100.0, Scores.partialTokenSetRatio(GAME, REVERSED_GAME), TOLERANCE)
        assertEquals(100.0, Scores.tokenSetRatio("js", "vue js"), TOLERANCE)
    }

    /** The scaling factors of the weighted score. */
    @Test
    fun weightedScaling() {
        assertEquals(90.0, Scores.weightedRatio(METS, "the wonderful new york mets"), TOLERANCE)
        assertEquals(95.0, Scores.weightedRatio(GAME, REVERSED_GAME), TOLERANCE)
        assertEquals(90.0, Scores.weightedRatio("hello", "hello" + "abcde".repeat(7)), TOLERANCE)
        assertEquals(60.0, Scores.weightedRatio("b", " b daadabbb"), TOLERANCE)
        assertEquals(81.81818, Scores.weightedRatio("South Korea", "North Korea"), TOLERANCE)
    }

    /** Regressions of the original around windows at the edges and long patterns. */
    @Test
    fun partialWindows() {
        assertEquals(81.81818, Scores.partialRatio("physics 2 vid", "study physics physics 2"), TOLERANCE)
        assertEquals(100.0, Scores.partialRatio("physics 2 vid", "study physics physics 2 video"), TOLERANCE)
        assertEquals(85.71428, Scores.partialRatio("ax b", "a b a c b"), TOLERANCE)
        assertEquals(99.22481, Scores.partialRatio("a".repeat(65), "a" + 'Ā' + "a".repeat(63)), TOLERANCE)
    }

    /** Empty input is a match for some scores and a mismatch for others; the last value is derived from `fuzz_py.py`. */
    @Test
    fun emptyStrings() {
        assertEquals(100.0, Scores.ratio("", ""), TOLERANCE)
        assertEquals(100.0, Scores.partialRatio("", ""), TOLERANCE)
        assertEquals(100.0, Scores.tokenSortRatio("", ""), TOLERANCE)
        assertEquals(100.0, Scores.partialTokenSortRatio("", ""), TOLERANCE)
        assertEquals(100.0, Scores.partialTokenRatio("", ""), TOLERANCE)
        assertEquals(0.0, Scores.weightedRatio("", ""), TOLERANCE)
        assertEquals(0.0, Scores.tokenSetRatio("", ""), TOLERANCE)
        assertEquals(0.0, Scores.partialTokenSetRatio("    ", "    "), TOLERANCE)
        assertEquals(0.0, Scores.partialRatio("", "abc"), TOLERANCE)
    }
}
