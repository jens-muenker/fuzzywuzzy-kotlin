// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (distance/LCSseq_py.py and distance/Indel_py.py), Copyright (C) 2022 Max Bachmann,
// see NOTICE. The original uses unlimited integers; the carry between 64-bit words is added here.
package com.github.jensmuenker.fuzzywuzzy.internal

/** Number of pattern positions that one state word covers. */
private const val BITS_PER_WORD = Long.SIZE_BITS

/**
 * One side of a comparison, prepared as bit masks so that it can be matched against many texts.
 *
 * Partial ratios compare the same string with many windows of another one; the bit-parallel
 * algorithm of Hyyrö avoids filling a full matrix for each of them.
 *
 * @property pattern code points of the prepared string
 */
internal class LcsPattern(
    private val pattern: IntArray,
) {
    /** Number of state words needed for the whole pattern. */
    private val words = (pattern.size + BITS_PER_WORD - 1) / BITS_PER_WORD

    /** Positions of each code point in the pattern, precomputed to reuse them across windows. */
    private val masks: Map<Int, LongArray> =
        HashMap<Int, LongArray>().also { result ->
            pattern.forEachIndexed { position, codePoint ->
                val mask = result.getOrPut(codePoint) { LongArray(words) }
                mask[position / BITS_PER_WORD] = mask[position / BITS_PER_WORD] or (1L shl (position % BITS_PER_WORD))
            }
        }

    /**
     * Lets callers skip windows that cannot improve a score.
     *
     * @param codePoint character to look for
     * @return whether the pattern contains the character
     */
    operator fun contains(codePoint: Int): Boolean = codePoint in masks

    /**
     * Length of the longest common subsequence, the basis of all scores.
     *
     * @param text code points to compare with
     * @param from first index of the compared window, inclusive
     * @param to last index of the compared window, exclusive
     * @return number of characters both share in the same order
     */
    fun lcsLength(
        text: IntArray,
        from: Int = 0,
        to: Int = text.size,
    ): Int {
        val state = LongArray(words) { -1L }
        for (index in from until to) {
            val mask = masks[text[index]] ?: continue
            advance(state, mask)
        }
        return countMatches(state)
    }

    /**
     * Similarity based on the insertions and deletions needed to turn one string into the other.
     *
     * @param text code points to compare with
     * @param from first index of the compared window, inclusive
     * @param to last index of the compared window, exclusive
     * @return score from 0.0 to 100.0
     */
    fun similarity(
        text: IntArray,
        from: Int = 0,
        to: Int = text.size,
    ): Double {
        val lengthSum = pattern.size + (to - from)
        return normalizedScore(lengthSum - 2 * lcsLength(text, from, to), lengthSum)
    }

    /**
     * Processes one character: `state = (state + matches) | (state - matches)` across all words.
     *
     * @param state bit vector, updated in place
     * @param mask positions of the character in the pattern
     */
    private fun advance(
        state: LongArray,
        mask: LongArray,
    ) {
        var carry = 0L
        for (word in 0 until words) {
            val current = state[word]
            val matches = current and mask[word]
            val sum = current + matches + carry
            carry = ((current and matches) or ((current or matches) and sum.inv())) ushr (BITS_PER_WORD - 1)
            // matches is a subset of current, so the subtraction never borrows.
            state[word] = sum or (current and matches.inv())
        }
    }

    /**
     * Every cleared bit inside the pattern stands for one matched character.
     *
     * @param state final bit vector
     * @return number of cleared bits that belong to the pattern
     */
    private fun countMatches(state: LongArray): Int {
        var matches = 0
        for (word in 0 until words) {
            val used = pattern.size - word * BITS_PER_WORD
            val relevant = if (used >= BITS_PER_WORD) -1L else (1L shl used) - 1
            matches += (state[word].inv() and relevant).countOneBits()
        }
        return matches
    }
}
