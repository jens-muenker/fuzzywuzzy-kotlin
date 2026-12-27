// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (fuzz_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy.internal

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Upper bound of every score. */
private const val PERFECT = 100.0

/** Keeps reordered words below an exact match in the weighted ratio. */
private const val TOKEN_SCALE = 0.95

/** Keeps a match of a part below a match of the whole in the weighted ratio. */
private const val PARTIAL_SCALE = 0.9

/** Penalizes partial matches harder when the lengths differ widely. */
private const val LONG_PARTIAL_SCALE = 0.6

/** Below this length factor partial matching would overrate similar sized strings. */
private const val PARTIAL_LENGTH_RATIO = 1.5

/** Above this length factor [LONG_PARTIAL_SCALE] applies. */
private const val LONG_LENGTH_RATIO = 8.0

/**
 * Turns an edit distance into a score, so that strings of different length stay comparable.
 *
 * @param distance number of insertions and deletions
 * @param lengthSum combined length of both strings
 * @return score from 0.0 to 100.0; two empty strings are a perfect match
 */
internal fun normalizedScore(
    distance: Int,
    lengthSum: Int,
): Double = if (lengthSum == 0) PERFECT else PERFECT - PERFECT * distance / lengthSum

/** The scoring functions on already preprocessed strings, with the precision of the original. */
internal object Scores {
    /**
     * Compares both strings as a whole.
     *
     * @param first first string
     * @param second second string
     * @param scoreCutoff lowest score that matters; pairs whose lengths rule it out are not compared
     * @return score from 0.0 to 100.0, or 0.0 if the lengths already rule out [scoreCutoff]
     */
    fun ratio(
        first: String,
        second: String,
        scoreCutoff: Double = 0.0,
    ): Double {
        if (scoreCutoff > 0.0) {
            // The distance is at least the difference of the lengths, which limits the score.
            val a = first.codePointLength()
            val b = second.codePointLength()
            if (normalizedScore(abs(a - b), a + b) < scoreCutoff) return 0.0
        }
        return ratio(Prepared(first), Prepared(second))
    }

    /**
     * Finds the best match of the shorter string inside the longer one.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun partialRatio(
        first: String,
        second: String,
    ): Double = partialRatio(Prepared(first), Prepared(second))

    /**
     * Compares after sorting the words.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun tokenSortRatio(
        first: String,
        second: String,
    ): Double = tokenSortRatio(Prepared(first), Prepared(second))

    /**
     * The better of the set and the sort comparison.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun tokenRatio(
        first: String,
        second: String,
    ): Double = tokenRatio(Prepared(first), Prepared(second))

    /**
     * Compares as a whole, but treats empty input as a mismatch.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0; 0.0 if either string is empty
     */
    fun quickRatio(
        first: String,
        second: String,
    ): Double = if (first.isEmpty() || second.isEmpty()) 0.0 else ratio(first, second)

    /**
     * Partial comparison after sorting the words.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun partialTokenSortRatio(
        first: String,
        second: String,
    ): Double = partialRatio(Prepared(first).sorted, Prepared(second).sorted)

    /**
     * Compares the shared words with the words unique to each side.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0; 0.0 if either side has no words
     */
    fun tokenSetRatio(
        first: String,
        second: String,
    ): Double = tokenSetRatio(Prepared(first), Prepared(second))

    /**
     * Partial comparison of the words unique to each side.
     *
     * @param first first string
     * @param second second string
     * @return 100.0 as soon as one word is shared; 0.0 if either side has no words
     */
    fun partialTokenSetRatio(
        first: String,
        second: String,
    ): Double {
        val a = Prepared(first).wordSet
        val b = Prepared(second).wordSet
        if (a.isEmpty() || b.isEmpty()) return 0.0
        if ((a intersect b).isNotEmpty()) return PERFECT
        return partialRatio(Prepared((a - b).sortedText()), Prepared((b - a).sortedText()))
    }

    /**
     * Weighted combination for callers who do not know which score fits their data. Both strings are prepared
     * once and shared by all parts.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0; 0.0 if either string is empty
     */
    fun weightedRatio(
        first: String,
        second: String,
    ): Double {
        val a = Prepared(first)
        val b = Prepared(second)
        if (a.length == 0 || b.length == 0) return 0.0
        val lengthRatio = max(a.length, b.length).toDouble() / min(a.length, b.length)
        val whole = ratio(a, b)
        if (lengthRatio < PARTIAL_LENGTH_RATIO) {
            return max(whole, tokenRatio(a, b) * TOKEN_SCALE)
        }
        val scale = if (lengthRatio <= LONG_LENGTH_RATIO) PARTIAL_SCALE else LONG_PARTIAL_SCALE
        val partial = max(whole, partialRatio(a, b) * scale)
        return max(partial, partialTokenRatio(a, b) * TOKEN_SCALE * scale)
    }

    /**
     * Best of the partial token comparisons.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun partialTokenRatio(
        first: String,
        second: String,
    ): Double = partialTokenRatio(Prepared(first), Prepared(second))

    /**
     * [ratio] of prepared strings.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    private fun ratio(
        first: Prepared,
        second: Prepared,
    ): Double = first.pattern.similarity(second.codePoints)

    /**
     * [partialRatio] of prepared strings.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    private fun partialRatio(
        first: Prepared,
        second: Prepared,
    ): Double {
        if (first.length == 0 && second.length == 0) return PERFECT
        val shorter = if (first.length <= second.length) first else second
        val longer = if (shorter === first) second else first
        val score = bestWindow(shorter, longer.codePoints)
        // With equal lengths either side can act as the window, and the results may differ.
        return if (score < PERFECT && first.length == second.length) {
            max(score, bestWindow(longer, shorter.codePoints))
        } else {
            score
        }
    }

    /**
     * [tokenSortRatio] of prepared strings.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    private fun tokenSortRatio(
        first: Prepared,
        second: Prepared,
    ): Double = ratio(first.sorted, second.sorted)

    /**
     * [tokenRatio] of prepared strings.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    private fun tokenRatio(
        first: Prepared,
        second: Prepared,
    ): Double = max(tokenSetRatio(first, second), tokenSortRatio(first, second))

    /**
     * [tokenSetRatio] of prepared strings.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0; 0.0 if either side has no words
     */
    private fun tokenSetRatio(
        first: Prepared,
        second: Prepared,
    ): Double {
        val a = first.wordSet
        val b = second.wordSet
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val shared = a intersect b
        // Without shared words the rests are the whole word sets, which are already prepared.
        if (shared.isEmpty()) return ratio(first.sortedUnique, second.sortedUnique)
        val onlyA = a - b
        val onlyB = b - a
        if (onlyA.isEmpty() || onlyB.isEmpty()) return PERFECT

        val restA = Prepared(onlyA.sortedText())
        val restB = Prepared(onlyB.sortedText())
        val sharedLength = shared.sortedText().codePointLength()
        // Both sides are the shared words, a space and their rest.
        val fullA = sharedLength + 1 + restA.length
        val fullB = sharedLength + 1 + restB.length
        val distance = restA.length + restB.length - 2 * restA.pattern.lcsLength(restB.codePoints)
        return maxOf(
            normalizedScore(distance, fullA + fullB),
            normalizedScore(fullA - sharedLength, sharedLength + fullA),
            normalizedScore(fullB - sharedLength, sharedLength + fullB),
        )
    }

    /**
     * [partialTokenRatio] of prepared strings, also used by [weightedRatio].
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    private fun partialTokenRatio(
        first: Prepared,
        second: Prepared,
    ): Double {
        val a = first.wordSet
        val b = second.wordSet
        if ((a intersect b).isNotEmpty()) return PERFECT
        val sorted = partialRatio(first.sorted, second.sorted)
        // Without repeated words the second comparison would be identical.
        if (first.words.size == a.size && second.words.size == b.size) return sorted
        return max(sorted, partialRatio(first.sortedUnique, second.sortedUnique))
    }

    /**
     * Slides the shorter string over the longer one, including windows that overlap either end.
     *
     * @param shorter string used as pattern
     * @param longer code points of the string that is searched
     * @return best window score from 0.0 to 100.0
     */
    private fun bestWindow(
        shorter: Prepared,
        longer: IntArray,
    ): Double {
        val size = shorter.length
        if (size == 0) return 0.0
        val pattern = shorter.pattern
        val lastFullStart = longer.size - size
        var best = 0.0

        /**
         * Rates one window of [longer] and keeps the best score.
         *
         * @param from first index of the window, inclusive
         * @param to last index of the window, exclusive
         * @param edge index of the outer character that the window adds compared with its neighbour
         * @return whether the best possible score is reached
         */
        fun rate(
            from: Int,
            to: Int,
            edge: Int,
        ): Boolean {
            // A window whose outer character does not occur cannot beat its neighbour.
            if (longer[edge] !in pattern) return false
            best = max(best, pattern.similarity(longer, from, to))
            return best >= PERFECT
        }

        for (end in 1 until size) if (rate(0, end, end - 1)) return best
        for (start in 0 until lastFullStart) if (rate(start, start + size, start + size - 1)) return best
        for (start in lastFullStart until longer.size) if (rate(start, longer.size, start)) return best
        return best
    }
}

/**
 * Length as users perceive it for scoring, without building the code points.
 *
 * @return number of code points
 */
private fun String.codePointLength(): Int = codePointCount(0, length)
