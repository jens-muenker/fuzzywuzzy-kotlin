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

    /** Distinct code points of the pattern, sorted so that they can be searched without boxing. */
    private val keys: IntArray = distinctSorted(pattern)

    /** For each entry of [keys] its positions in the pattern, [words] state words in a row. */
    private val masks: LongArray =
        LongArray(keys.size * words).also { result ->
            for (position in pattern.indices) {
                val index = keys.binarySearch(pattern[position]) * words + position / BITS_PER_WORD
                result[index] = result[index] or (1L shl (position % BITS_PER_WORD))
            }
        }

    /**
     * Lets callers skip windows that cannot improve a score.
     *
     * @param codePoint character to look for
     * @return whether the pattern contains the character
     */
    operator fun contains(codePoint: Int): Boolean = keys.binarySearch(codePoint) >= 0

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
    ): Int = if (words == 1) singleWordLength(text, from, to) else multiWordLength(text, from, to)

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
     * [lcsLength] for patterns that fit one state word, the usual case, which then needs no array at all.
     *
     * @param text code points to compare with
     * @param from first index of the compared window, inclusive
     * @param to last index of the compared window, exclusive
     * @return number of characters both share in the same order
     */
    private fun singleWordLength(
        text: IntArray,
        from: Int,
        to: Int,
    ): Int {
        var state = -1L
        for (index in from until to) {
            val key = keys.binarySearch(text[index])
            if (key < 0) continue
            val matches = state and masks[key]
            // matches is a subset of state, so the subtraction never borrows.
            state = (state + matches) or (state - matches)
        }
        return countMatches(state, pattern.size)
    }

    /**
     * [lcsLength] for longer patterns, with the carry passed from word to word.
     *
     * @param text code points to compare with
     * @param from first index of the compared window, inclusive
     * @param to last index of the compared window, exclusive
     * @return number of characters both share in the same order
     */
    private fun multiWordLength(
        text: IntArray,
        from: Int,
        to: Int,
    ): Int {
        val state = LongArray(words) { -1L }
        for (index in from until to) {
            val key = keys.binarySearch(text[index])
            if (key >= 0) advance(state, key * words)
        }
        var matches = 0
        for (word in 0 until words) {
            matches += countMatches(state[word], pattern.size - word * BITS_PER_WORD)
        }
        return matches
    }

    /**
     * Processes one character: `state = (state + matches) | (state - matches)` across all words.
     *
     * @param state bit vector, updated in place
     * @param base index in [masks] of the first word of the character
     */
    private fun advance(
        state: LongArray,
        base: Int,
    ) {
        var carry = 0L
        for (word in 0 until words) {
            val current = state[word]
            val matches = current and masks[base + word]
            val sum = current + matches + carry
            carry = ((current and matches) or ((current or matches) and sum.inv())) ushr (BITS_PER_WORD - 1)
            // matches is a subset of current, so the subtraction never borrows.
            state[word] = sum or (current and matches.inv())
        }
    }

    /**
     * Every cleared bit inside the pattern stands for one matched character.
     *
     * @param state final state word
     * @param used number of pattern positions from the start of this word on
     * @return number of cleared bits that belong to the pattern
     */
    private fun countMatches(
        state: Long,
        used: Int,
    ): Int {
        val relevant = if (used >= BITS_PER_WORD) -1L else (1L shl used) - 1
        return (state.inv() and relevant).countOneBits()
    }
}

/**
 * Reduces the pattern to the characters that need a mask.
 *
 * @param codePoints characters in any order, left unchanged
 * @return each of them once, in ascending order
 */
private fun distinctSorted(codePoints: IntArray): IntArray {
    val sorted = codePoints.copyOf()
    sorted.sort()
    var count = 0
    for (index in sorted.indices) {
        if (count == 0 || sorted[index] != sorted[count - 1]) sorted[count++] = sorted[index]
    }
    return sorted.copyOf(count)
}
