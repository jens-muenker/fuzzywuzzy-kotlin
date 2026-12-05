// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

import com.github.jensmuenker.fuzzywuzzy.internal.Scores
import kotlin.math.roundToInt

/** Entry point of the library: scores two strings or searches a collection. */
object FuzzySearch {
    /**
     * Compares both strings as a whole.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun ratio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.NONE,
    ): Int = Scores.ratio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Finds the best match of the shorter string inside the longer one.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun partialRatio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.NONE,
    ): Int = Scores.partialRatio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Compares after sorting the words, so their order does not matter.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun tokenSortRatio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.DEFAULT,
    ): Int = Scores.tokenSortRatio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Partial comparison after sorting the words.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun tokenSortPartialRatio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.DEFAULT,
    ): Int = Scores.partialTokenSortRatio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Compares shared and unique words, so repeated or additional words weigh little.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun tokenSetRatio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.DEFAULT,
    ): Int = Scores.tokenSetRatio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Partial comparison of the unique words; any shared word gives 100.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun tokenSetPartialRatio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.DEFAULT,
    ): Int = Scores.partialTokenSetRatio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Weighted combination for callers who do not know which score fits their data.
     *
     * @param first first string
     * @param second second string
     * @param processor preparation applied to both strings
     * @return score from 0 to 100
     */
    @JvmStatic
    @JvmOverloads
    fun weightedRatio(
        first: String,
        second: String,
        processor: TextProcessor = TextProcessor.DEFAULT,
    ): Int = Scores.weightedRatio(processor.process(first), processor.process(second)).roundToInt()

    /**
     * Rates every element.
     *
     * @param query searched string
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return matches in the order of the collection
     */
    @JvmStatic
    @JvmOverloads
    fun extractAll(
        query: String,
        choices: Collection<String>,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): List<ExtractedResult<String>> =
        choices.mapIndexedNotNull { index, item ->
            val text = item
            val score = scorer.score(query, text)
            if (score >= cutoff) ExtractedResult(item, text, score, index) else null
        }

    /**
     * Rates every element and orders by score.
     *
     * @param query searched string
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return matches, best first; equal scores keep their order
     */
    @JvmStatic
    @JvmOverloads
    fun extractSorted(
        query: String,
        choices: Collection<String>,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): List<ExtractedResult<String>> = extractAll(query, choices, scorer, cutoff).sortedByDescending { it.score }

    /**
     * Returns only the best matches.
     *
     * @param query searched string
     * @param choices elements to search
     * @param limit highest number of results
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return at most [limit] matches, best first
     * @throws IllegalArgumentException if [limit] is negative
     */
    @JvmStatic
    @JvmOverloads
    fun extractTop(
        query: String,
        choices: Collection<String>,
        limit: Int,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): List<ExtractedResult<String>> = extractSorted(query, choices, scorer, cutoff).take(limit)

    /**
     * Returns the single best match.
     *
     * @param query searched string
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return the first best match, or `null` if nothing reaches [cutoff]
     */
    @JvmStatic
    @JvmOverloads
    fun extractOne(
        query: String,
        choices: Collection<String>,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): ExtractedResult<String>? = extractAll(query, choices, scorer, cutoff).maxByOrNull { it.score }

    /**
     * Rates every element.
     *
     * @param T type of the searched elements
     * @param query searched string
     * @param choices elements to search
     * @param toText returns the string to compare for an element
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return matches in the order of the collection
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extractAll(
        query: String,
        choices: Collection<T>,
        toText: (T) -> String,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): List<ExtractedResult<T>> =
        choices.mapIndexedNotNull { index, item ->
            val text = toText(item)
            val score = scorer.score(query, text)
            if (score >= cutoff) ExtractedResult(item, text, score, index) else null
        }

    /**
     * Rates every element and orders by score.
     *
     * @param T type of the searched elements
     * @param query searched string
     * @param choices elements to search
     * @param toText returns the string to compare for an element
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return matches, best first; equal scores keep their order
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extractSorted(
        query: String,
        choices: Collection<T>,
        toText: (T) -> String,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): List<ExtractedResult<T>> = extractAll(query, choices, toText, scorer, cutoff).sortedByDescending { it.score }

    /**
     * Returns only the best matches.
     *
     * @param T type of the searched elements
     * @param query searched string
     * @param choices elements to search
     * @param limit highest number of results
     * @param toText returns the string to compare for an element
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return at most [limit] matches, best first
     * @throws IllegalArgumentException if [limit] is negative
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extractTop(
        query: String,
        choices: Collection<T>,
        limit: Int,
        toText: (T) -> String,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): List<ExtractedResult<T>> = extractSorted(query, choices, toText, scorer, cutoff).take(limit)

    /**
     * Returns the single best match.
     *
     * @param T type of the searched elements
     * @param query searched string
     * @param choices elements to search
     * @param toText returns the string to compare for an element
     * @param scorer rating of each pair
     * @param cutoff lowest score that is kept
     * @return the first best match, or `null` if nothing reaches [cutoff]
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extractOne(
        query: String,
        choices: Collection<T>,
        toText: (T) -> String,
        scorer: Scorer = Scorer.WEIGHTED_RATIO,
        cutoff: Int = 0,
    ): ExtractedResult<T>? = extractAll(query, choices, toText, scorer, cutoff).maxByOrNull { it.score }
}
