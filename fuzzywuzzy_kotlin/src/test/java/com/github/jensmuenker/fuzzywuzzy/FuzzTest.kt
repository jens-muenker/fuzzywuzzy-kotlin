// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

import org.junit.Assert.assertEquals
import org.junit.Test

/** Scores with fractions are compared with this precision. */
private const val TOLERANCE = 0.001

/** Verifies what the public scores add to the algorithms. */
class FuzzTest {
    /** The cutoff keeps a score equal to it and zeroes everything below. */
    @Test
    fun scoreCutoff() {
        assertEquals(100.0, Fuzz.ratio("a", "a", scoreCutoff = 100.0), TOLERANCE)
        assertEquals(0.0, Fuzz.ratio("a", "a", scoreCutoff = 101.0), TOLERANCE)
    }

    /** The combined and quick scores. */
    @Test
    fun tokenAndQuickRatios() {
        assertEquals(100.0, Fuzz.tokenRatio("b a", "a b"), TOLERANCE)
        assertEquals(100.0, Fuzz.partialTokenRatio("a x", "a y"), TOLERANCE)
        assertEquals(100.0, Fuzz.qRatio("a", "a"), TOLERANCE)
        assertEquals(0.0, Fuzz.qRatio("a", ""), TOLERANCE)
    }

    /** Words are ordered by code point like in Python; UTF-16 order would give about 57. */
    @Test
    fun wordsAreOrderedByCodePoint() {
        assertEquals(85.714, Fuzz.tokenSortRatio("😀 �x", "�x😀"), TOLERANCE)
        assertEquals(100.0, Fuzz.tokenSortRatio("ab a", "a ab"), TOLERANCE)
    }

    /** Separator characters that Python splits on but `\s` of the JVM does not. */
    @Test
    fun pythonWhitespaceSeparatesWords() {
        assertEquals(100.0, Fuzz.tokenSortRatio("b\u001Ca\u0085c", "a b c"), TOLERANCE)
    }
}
