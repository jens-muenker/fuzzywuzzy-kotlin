// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (fuzz_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy.internal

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

/** The characters that Python treats as whitespace when RapidFuzz splits words. */
private val whitespace = Regex("[\\t-\\r\\u001C-\\u001F\\u0085\\p{Z}]+")

/** Orders words by code points like Python; the natural order of the JVM compares UTF-16 units. */
private val byCodePoint =
    Comparator<String> { first, second ->
        val a = first.toCodePoints()
        val b = second.toCodePoints()
        val difference = a.indices.firstOrNull { it < b.size && a[it] != b[it] }
        if (difference == null) a.size - b.size else a[difference] - b[difference]
    }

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

/**
 * Converts to code points, because a character outside the basic plane must count once.
 *
 * @return code points of the string
 */
private fun String.toCodePoints(): IntArray = codePoints().toArray()

/**
 * Length as users perceive it for scoring, see [toCodePoints].
 *
 * @return number of code points
 */
private fun String.codePointLength(): Int = codePointCount(0, length)

/**
 * Splits into words for the token based scores.
 *
 * @return words without empty entries
 */
private fun String.tokens(): List<String> = split(whitespace).filter { it.isNotEmpty() }

/**
 * Joins words in a canonical order, so that the original order stops mattering.
 *
 * @return words sorted and separated by single spaces
 */
private fun Collection<String>.sortedText(): String = sortedWith(byCodePoint).joinToString(" ")

/** The scoring functions on already preprocessed strings, with the precision of the original. */
internal object Scores {
    /**
     * Compares both strings as a whole.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun ratio(
        first: String,
        second: String,
    ): Double = LcsPattern(first.toCodePoints()).similarity(second.toCodePoints())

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
    ): Double {
        val a = first.toCodePoints()
        val b = second.toCodePoints()
        if (a.isEmpty() && b.isEmpty()) return PERFECT
        val (shorter, longer) = if (a.size <= b.size) a to b else b to a
        val score = bestWindow(shorter, longer)
        // With equal lengths either side can act as the window, and the results may differ.
        return if (score < PERFECT && a.size == b.size) max(score, bestWindow(longer, shorter)) else score
    }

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
    ): Double = ratio(first.tokens().sortedText(), second.tokens().sortedText())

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
    ): Double = max(tokenSetRatio(first, second), tokenSortRatio(first, second))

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
    ): Double = partialRatio(first.tokens().sortedText(), second.tokens().sortedText())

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
    ): Double {
        val a = first.tokens().toSet()
        val b = second.tokens().toSet()
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val shared = a intersect b
        val onlyA = a - b
        val onlyB = b - a
        if (shared.isNotEmpty() && (onlyA.isEmpty() || onlyB.isEmpty())) return PERFECT

        val restA = onlyA.sortedText()
        val restB = onlyB.sortedText()
        val sharedLength = shared.sortedText().codePointLength()
        val separator = if (sharedLength == 0) 0 else 1
        val fullA = sharedLength + separator + restA.codePointLength()
        val fullB = sharedLength + separator + restB.codePointLength()
        val common = LcsPattern(restA.toCodePoints()).lcsLength(restB.toCodePoints())
        val distance = restA.codePointLength() + restB.codePointLength() - 2 * common
        val rests = normalizedScore(distance, fullA + fullB)
        if (sharedLength == 0) return rests

        val sharedToA = normalizedScore(fullA - sharedLength, sharedLength + fullA)
        val sharedToB = normalizedScore(fullB - sharedLength, sharedLength + fullB)
        return maxOf(rests, sharedToA, sharedToB)
    }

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
        val a = first.tokens().toSet()
        val b = second.tokens().toSet()
        if (a.isEmpty() || b.isEmpty()) return 0.0
        if ((a intersect b).isNotEmpty()) return PERFECT
        return partialRatio((a - b).sortedText(), (b - a).sortedText())
    }

    /**
     * Weighted combination for callers who do not know which score fits their data.
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0; 0.0 if either string is empty
     */
    fun weightedRatio(
        first: String,
        second: String,
    ): Double {
        val lengthA = first.codePointLength()
        val lengthB = second.codePointLength()
        if (lengthA == 0 || lengthB == 0) return 0.0
        val lengthRatio = max(lengthA, lengthB).toDouble() / min(lengthA, lengthB)
        val whole = ratio(first, second)
        if (lengthRatio < PARTIAL_LENGTH_RATIO) {
            return max(whole, tokenRatio(first, second) * TOKEN_SCALE)
        }
        val scale = if (lengthRatio <= LONG_LENGTH_RATIO) PARTIAL_SCALE else LONG_PARTIAL_SCALE
        val partial = max(whole, partialRatio(first, second) * scale)
        return max(partial, partialTokenRatio(first, second) * TOKEN_SCALE * scale)
    }

    /**
     * Best of the partial token comparisons, also used by [weightedRatio].
     *
     * @param first first string
     * @param second second string
     * @return score from 0.0 to 100.0
     */
    fun partialTokenRatio(
        first: String,
        second: String,
    ): Double {
        val wordsA = first.tokens()
        val wordsB = second.tokens()
        val a = wordsA.toSet()
        val b = wordsB.toSet()
        if ((a intersect b).isNotEmpty()) return PERFECT
        val sorted = partialRatio(wordsA.sortedText(), wordsB.sortedText())
        // Without repeated words the second comparison would be identical.
        if (wordsA.size == a.size && wordsB.size == b.size) return sorted
        return max(sorted, partialRatio(a.sortedText(), b.sortedText()))
    }

    /**
     * Slides the shorter string over the longer one, including windows that overlap either end.
     *
     * @param shorter code points of the string used as pattern
     * @param longer code points of the string that is searched
     * @return best window score from 0.0 to 100.0
     */
    private fun bestWindow(
        shorter: IntArray,
        longer: IntArray,
    ): Double {
        if (shorter.isEmpty()) return 0.0
        val pattern = LcsPattern(shorter)
        val lastFullStart = longer.size - shorter.size
        val leading = (1 until shorter.size).asSequence().map { Triple(0, it, it - 1) }
        val full = (0 until lastFullStart).asSequence().map { Triple(it, it + shorter.size, it + shorter.size - 1) }
        val trailing = (lastFullStart until longer.size).asSequence().map { Triple(it, longer.size, it) }
        var best = 0.0
        for ((from, to, edge) in leading + full + trailing) {
            // A window whose outer character does not occur cannot beat its neighbour.
            if (longer[edge] !in pattern) continue
            best = max(best, pattern.similarity(longer, from, to))
            if (best >= PERFECT) break
        }
        return best
    }
}
