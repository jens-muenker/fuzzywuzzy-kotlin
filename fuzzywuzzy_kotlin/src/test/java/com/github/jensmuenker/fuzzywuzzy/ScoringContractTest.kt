// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

import org.junit.Assert.assertEquals
import org.junit.Test

/** Separators of the original implementation, which the word splitting must keep following. */
private val referenceWhitespace = Regex("[\\t-\\r\\u001C-\\u001F\\u0085\\p{Z}]+")

/** Characters that the original implementation replaced in [Utils.defaultProcess]. */
private val referenceNonAlphanumeric = Regex("[^\\p{L}\\p{N}]")

/** Scores that the weighting of `wRatio` turns into thresholds, so that cutoffs right at them are covered. */
private val boundaries = listOf(0.0, 57.0, 60.0, 85.5, 90.0, 95.0, Math.nextUp(95.0), 100.0)

/**
 * Inputs chosen to reach every branch: empty and blank text, reordered and repeated words, strongly differing
 * lengths, patterns of more than one machine word and characters outside the basic plane.
 */
private val corpus =
    listOf(
        "",
        " ",
        "a",
        "ab",
        "new york mets",
        "New York Mets!",
        "mets york new",
        "new new york",
        "new york mets vs atlanta braves",
        "atlanta braves",
        "york",
        "  york\tmets\n",
        "müller café",
        "мир и дом",
        "\uD835\uDD18x \uD83D\uDE00",
        "a\u00a0b\u2003c\u001cd\u0085e\u200bf",
        "new york mets ".repeat(6),
        "atlanta braves stadium ".repeat(9),
        "z",
    )

/**
 * Pairs a scorer with its name for failure messages. Passing the reference to a [Scorer] parameter is what
 * adapts a function with a default argument.
 *
 * @param name shown when an assertion fails
 * @param scorer function under test
 * @return both as one entry
 */
private fun named(
    name: String,
    scorer: Scorer,
): Pair<String, Scorer> = name to scorer

/** All public scorers. */
private val scorers =
    listOf(
        named("ratio", Fuzz::ratio),
        named("partialRatio", Fuzz::partialRatio),
        named("tokenSortRatio", Fuzz::tokenSortRatio),
        named("tokenSetRatio", Fuzz::tokenSetRatio),
        named("tokenRatio", Fuzz::tokenRatio),
        named("partialTokenSortRatio", Fuzz::partialTokenSortRatio),
        named("partialTokenSetRatio", Fuzz::partialTokenSetRatio),
        named("partialTokenRatio", Fuzz::partialTokenRatio),
        named("wRatio", Fuzz::wRatio),
        named("qRatio", Fuzz::qRatio),
    )

/** Guards the behaviour that optimizations of the scoring must not change. */
class ScoringContractTest {
    /** A cutoff may save work, but it must never do more than filter the score. */
    @Test
    fun cutoffOnlyFiltersTheScore() {
        for ((name, scorer) in scorers) {
            for (first in corpus) {
                for (second in corpus) {
                    val exact = scorer(first, second, 0.0)
                    for (cutoff in boundaries + listOf(exact, Math.nextUp(exact), Math.nextDown(exact))) {
                        val expected = if (exact >= cutoff) exact else 0.0
                        assertEquals("$name [$first] [$second] $cutoff", expected, scorer(first, second, cutoff), 0.0)
                    }
                }
            }
        }
    }

    /** A limit only shortens the ranking, including the order of equal scores. */
    @Test
    fun limitedResultsStartTheFullRanking() {
        val choices = corpus + corpus
        for ((name, scorer) in scorers) {
            for (query in corpus) {
                for (cutoff in listOf(0.0, 60.0, 95.0)) {
                    val all = Process.extract(query, choices, scorer = scorer, limit = null, scoreCutoff = cutoff)
                    for (limit in listOf(1, 2, 5, choices.size + 1)) {
                        val limited = Process.extract(query, choices, scorer = scorer, limit = limit, scoreCutoff = cutoff)
                        assertEquals("$name [$query] $limit $cutoff", all.take(limit), limited)
                    }
                }
            }
        }
    }

    /** Every code point must be kept or replaced exactly as the regular expression did. */
    @Test
    fun defaultProcessMatchesTheReferencePattern() {
        for (codePoint in Character.MIN_CODE_POINT..Character.MAX_CODE_POINT) {
            val text = " A${String(Character.toChars(codePoint))}B "
            val expected = referenceNonAlphanumeric.replace(text, " ").trim().lowercase()

            assertEquals("U+%04X".format(codePoint), expected, Utils.defaultProcess(text))
        }
    }

    /** Sorting the words makes "b?a" equal to "a b" exactly if `?` separates words. */
    @Test
    fun wordsAreSplitAtTheReferenceSeparators() {
        for (codePoint in Character.MIN_CODE_POINT..Character.MAX_CODE_POINT) {
            val character = String(Character.toChars(codePoint))
            val separates = referenceWhitespace.matches(character)

            val score = Fuzz.tokenSortRatio("b${character}a", "a b")

            assertEquals("U+%04X".format(codePoint), separates, score == 100.0)
        }
    }
}
