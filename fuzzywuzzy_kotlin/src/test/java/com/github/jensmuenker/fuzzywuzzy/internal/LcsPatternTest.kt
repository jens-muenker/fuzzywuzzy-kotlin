// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy.internal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.random.Random

/** Fixed so that a failure can be reproduced. */
private const val SEED = 42

/** Enough random pairs to reach the carry between words many times. */
private const val ROUNDS = 500

/** Beyond three 64-bit words, where carry errors would appear. */
private const val MAX_LENGTH = 200

/** Small, so that random strings share long subsequences. */
private const val ALPHABET = "abcd "

/** Checks the bit-parallel algorithm against the textbook definition. */
class LcsPatternTest {
    /** Random strings longer than one machine word exercise the carry between words. */
    @Test
    fun matchesDynamicProgramming() {
        val random = Random(SEED)
        repeat(ROUNDS) {
            val first = random.codePoints()
            val second = random.codePoints()
            assertEquals(referenceLength(first, second), LcsPattern(first).lcsLength(second))
        }
    }

    /** The membership check decides which windows are skipped. */
    @Test
    fun knowsItsCharacters() {
        val pattern = LcsPattern(intArrayOf('a'.code))
        assertTrue('a'.code in pattern)
        assertFalse('b'.code in pattern)
    }

    /**
     * Creates test input from a small alphabet, so that matches are frequent.
     *
     * @return code points of a random string
     */
    private fun Random.codePoints(): IntArray = IntArray(nextInt(MAX_LENGTH)) { ALPHABET[nextInt(ALPHABET.length)].code }

    /**
     * Straightforward quadratic solution that serves as the oracle.
     *
     * @param first first sequence
     * @param second second sequence
     * @return length of the longest common subsequence
     */
    private fun referenceLength(
        first: IntArray,
        second: IntArray,
    ): Int {
        var previous = IntArray(second.size + 1)
        for (a in first) {
            val current = IntArray(second.size + 1)
            for (j in second.indices) {
                current[j + 1] = if (a == second[j]) previous[j] + 1 else max(current[j], previous[j + 1])
            }
            previous = current
        }
        return previous[second.size]
    }
}
