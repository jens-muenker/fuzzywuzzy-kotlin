// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (process_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy

import java.util.PriorityQueue

/** Number of results of [Process.extract] unless the caller asks for another one. */
private const val DEFAULT_LIMIT = 5

/** Highest possible score; no later element can beat it. */
private const val OPTIMAL_SCORE = 100.0

/** Size the collection of kept matches starts with, so that a huge limit does not reserve memory up front. */
private const val INITIAL_CAPACITY = 64

/**
 * A kept match together with its place in the input, which decides between equal scores.
 *
 * @param T type of the searched elements
 * @param K type of the keys
 * @property position number of the match in input order
 * @property match rated element
 */
private class Ranked<T, K>(
    val position: Int,
    val match: Match<T, K>,
)

/**
 * The reverse of the result order: lowest score first and, among equal scores, the latest element first.
 *
 * @param T type of the searched elements
 * @param K type of the keys
 * @return comparator for the kept matches
 */
private fun <T, K> worstFirst(): Comparator<Ranked<T, K>> =
    Comparator { first, second ->
        val byScore = first.match.score.compareTo(second.match.score)
        if (byScore != 0) byScore else second.position.compareTo(first.position)
    }

/** Searches collections and maps; the counterpart of `rapidfuzz.process`. */
object Process {
    /**
     * Returns the single best match.
     *
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor preparation applied to the query and every choice; by default they stay unchanged
     * @param scoreCutoff lowest score that is kept
     * @return the first of the best matches, or `null` if nothing reaches [scoreCutoff]
     */
    @JvmStatic
    @JvmOverloads
    fun extractOne(
        query: String,
        choices: Iterable<String>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (String) -> String = { it },
        scoreCutoff: Double = 0.0,
    ): Match<String, Int>? = best(processor(query), choices.indexed(), scorer, processor, scoreCutoff)

    /**
     * Returns the single best match.
     *
     * @param K type of the keys
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor preparation applied to the query and every choice; by default they stay unchanged
     * @param scoreCutoff lowest score that is kept
     * @return the first of the best matches, or `null` if nothing reaches [scoreCutoff]
     */
    @JvmStatic
    @JvmOverloads
    fun <K> extractOne(
        query: String,
        choices: Map<K, String>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (String) -> String = { it },
        scoreCutoff: Double = 0.0,
    ): Match<String, K>? = best(processor(query), choices.keyed(), scorer, processor, scoreCutoff)

    /**
     * Returns the single best match.
     *
     * @param T type of the searched elements
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor returns the string to compare, for the query and every choice
     * @param scoreCutoff lowest score that is kept
     * @return the first of the best matches, or `null` if nothing reaches [scoreCutoff]
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extractOne(
        query: T,
        choices: Iterable<T>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (T) -> String,
        scoreCutoff: Double = 0.0,
    ): Match<T, Int>? = best(processor(query), choices.indexed(), scorer, processor, scoreCutoff)

    /**
     * Returns the single best match.
     *
     * @param K type of the keys
     * @param T type of the searched elements
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor returns the string to compare, for the query and every choice
     * @param scoreCutoff lowest score that is kept
     * @return the first of the best matches, or `null` if nothing reaches [scoreCutoff]
     */
    @JvmStatic
    @JvmOverloads
    fun <K, T> extractOne(
        query: T,
        choices: Map<K, T>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (T) -> String,
        scoreCutoff: Double = 0.0,
    ): Match<T, K>? = best(processor(query), choices.keyed(), scorer, processor, scoreCutoff)

    /**
     * Returns the best matches.
     *
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor preparation applied to the query and every choice; by default they stay unchanged
     * @param limit highest number of results, `null` for all; nothing is returned below 1
     * @param scoreCutoff lowest score that is kept
     * @return at most [limit] matches, best first; equal scores keep their order
     */
    @JvmStatic
    @JvmOverloads
    fun extract(
        query: String,
        choices: Iterable<String>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (String) -> String = { it },
        limit: Int? = DEFAULT_LIMIT,
        scoreCutoff: Double = 0.0,
    ): List<Match<String, Int>> = ranked(processor(query), choices.indexed(), scorer, processor, limit, scoreCutoff)

    /**
     * Returns the best matches.
     *
     * @param K type of the keys
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor preparation applied to the query and every choice; by default they stay unchanged
     * @param limit highest number of results, `null` for all; nothing is returned below 1
     * @param scoreCutoff lowest score that is kept
     * @return at most [limit] matches, best first; equal scores keep their order
     */
    @JvmStatic
    @JvmOverloads
    fun <K> extract(
        query: String,
        choices: Map<K, String>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (String) -> String = { it },
        limit: Int? = DEFAULT_LIMIT,
        scoreCutoff: Double = 0.0,
    ): List<Match<String, K>> = ranked(processor(query), choices.keyed(), scorer, processor, limit, scoreCutoff)

    /**
     * Returns the best matches.
     *
     * @param T type of the searched elements
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor returns the string to compare, for the query and every choice
     * @param limit highest number of results, `null` for all; nothing is returned below 1
     * @param scoreCutoff lowest score that is kept
     * @return at most [limit] matches, best first; equal scores keep their order
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extract(
        query: T,
        choices: Iterable<T>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (T) -> String,
        limit: Int? = DEFAULT_LIMIT,
        scoreCutoff: Double = 0.0,
    ): List<Match<T, Int>> = ranked(processor(query), choices.indexed(), scorer, processor, limit, scoreCutoff)

    /**
     * Returns the best matches.
     *
     * @param K type of the keys
     * @param T type of the searched elements
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor returns the string to compare, for the query and every choice
     * @param limit highest number of results, `null` for all; nothing is returned below 1
     * @param scoreCutoff lowest score that is kept
     * @return at most [limit] matches, best first; equal scores keep their order
     */
    @JvmStatic
    @JvmOverloads
    fun <K, T> extract(
        query: T,
        choices: Map<K, T>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (T) -> String,
        limit: Int? = DEFAULT_LIMIT,
        scoreCutoff: Double = 0.0,
    ): List<Match<T, K>> = ranked(processor(query), choices.keyed(), scorer, processor, limit, scoreCutoff)

    /**
     * Rates the elements lazily, so that large inputs need no intermediate list.
     *
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor preparation applied to the query and every choice; by default they stay unchanged
     * @param scoreCutoff lowest score that is kept
     * @return matches in the order of [choices]
     */
    @JvmStatic
    @JvmOverloads
    fun extractIter(
        query: String,
        choices: Iterable<String>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (String) -> String = { it },
        scoreCutoff: Double = 0.0,
    ): Sequence<Match<String, Int>> = matches(processor(query), choices.indexed(), scorer, processor, scoreCutoff)

    /**
     * Rates the elements lazily, so that large inputs need no intermediate list.
     *
     * @param K type of the keys
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor preparation applied to the query and every choice; by default they stay unchanged
     * @param scoreCutoff lowest score that is kept
     * @return matches in the order of [choices]
     */
    @JvmStatic
    @JvmOverloads
    fun <K> extractIter(
        query: String,
        choices: Map<K, String>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (String) -> String = { it },
        scoreCutoff: Double = 0.0,
    ): Sequence<Match<String, K>> = matches(processor(query), choices.keyed(), scorer, processor, scoreCutoff)

    /**
     * Rates the elements lazily, so that large inputs need no intermediate list.
     *
     * @param T type of the searched elements
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor returns the string to compare, for the query and every choice
     * @param scoreCutoff lowest score that is kept
     * @return matches in the order of [choices]
     */
    @JvmStatic
    @JvmOverloads
    fun <T> extractIter(
        query: T,
        choices: Iterable<T>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (T) -> String,
        scoreCutoff: Double = 0.0,
    ): Sequence<Match<T, Int>> = matches(processor(query), choices.indexed(), scorer, processor, scoreCutoff)

    /**
     * Rates the elements lazily, so that large inputs need no intermediate list.
     *
     * @param K type of the keys
     * @param T type of the searched elements
     * @param query searched element
     * @param choices elements to search
     * @param scorer rating of each pair
     * @param processor returns the string to compare, for the query and every choice
     * @param scoreCutoff lowest score that is kept
     * @return matches in the order of [choices]
     */
    @JvmStatic
    @JvmOverloads
    fun <K, T> extractIter(
        query: T,
        choices: Map<K, T>,
        scorer: Scorer = Fuzz::wRatio,
        processor: (T) -> String,
        scoreCutoff: Double = 0.0,
    ): Sequence<Match<T, K>> = matches(processor(query), choices.keyed(), scorer, processor, scoreCutoff)

    /**
     * Uses the position as key, so that collections and maps can be searched the same way.
     *
     * @return pairs of key and element
     */
    private fun <T> Iterable<T>.indexed(): Sequence<Pair<Int, T>> = asSequence().mapIndexed { index, item -> index to item }

    /**
     * Counterpart of [indexed] for maps.
     *
     * @return pairs of key and element
     */
    private fun <K, T> Map<K, T>.keyed(): Sequence<Pair<K, T>> = entries.asSequence().map { it.key to it.value }

    /**
     * Rates every element and keeps those that reach the cutoff.
     *
     * @param query prepared query
     * @param entries pairs of key and element
     * @param scorer rating of each pair
     * @param toText returns the string to compare for an element
     * @param scoreCutoff lowest score that is kept
     * @return matches in the order of the entries
     */
    private fun <K, T> matches(
        query: String,
        entries: Sequence<Pair<K, T>>,
        scorer: Scorer,
        toText: (T) -> String,
        scoreCutoff: Double,
    ): Sequence<Match<T, K>> =
        entries.mapNotNull { (key, item) ->
            val score = scorer(query, toText(item), scoreCutoff)
            if (score >= scoreCutoff) Match(item, score, key) else null
        }

    /**
     * Searches the best element, raising the cutoff on the way so that scorers can give up early.
     *
     * @param query prepared query
     * @param entries pairs of key and element
     * @param scorer rating of each pair
     * @param toText returns the string to compare for an element
     * @param scoreCutoff lowest score that is kept
     * @return the first of the best matches, or `null`
     */
    private fun <K, T> best(
        query: String,
        entries: Sequence<Pair<K, T>>,
        scorer: Scorer,
        toText: (T) -> String,
        scoreCutoff: Double,
    ): Match<T, K>? {
        var result: Match<T, K>? = null
        var cutoff = scoreCutoff
        for ((key, item) in entries) {
            val score = scorer(query, toText(item), cutoff)
            if (score >= cutoff && (result == null || score > result.score)) {
                cutoff = score
                result = Match(item, score, key)
            }
            if (score == OPTIMAL_SCORE) break
        }
        return result
    }

    /**
     * Returns the best matches in result order. Only `limit` of them are held, and once that many are found
     * the cutoff handed to the scorer rises to the worst of them, so that it can give up on the rest early.
     *
     * @param query prepared query
     * @param entries pairs of key and element
     * @param scorer rating of each pair
     * @param toText returns the string to compare for an element
     * @param limit highest number of results, `null` for all
     * @param scoreCutoff lowest score that is kept
     * @return matches, best first
     */
    private fun <K, T> ranked(
        query: String,
        entries: Sequence<Pair<K, T>>,
        scorer: Scorer,
        toText: (T) -> String,
        limit: Int?,
        scoreCutoff: Double,
    ): List<Match<T, K>> {
        if (limit == null) {
            return matches(query, entries, scorer, toText, scoreCutoff).toList().sortedByDescending { it.score }
        }
        if (limit <= 0) return emptyList()
        // The head is the match that the next better one replaces.
        val kept = PriorityQueue(minOf(limit, INITIAL_CAPACITY), worstFirst<T, K>())
        var needed = scoreCutoff
        entries.forEachIndexed { position, (key, item) ->
            val score = scorer(query, toText(item), needed)
            if (score >= scoreCutoff) {
                if (kept.size < limit) {
                    kept.add(Ranked(position, Match(item, score, key)))
                } else if (score.compareTo(kept.element().match.score) > 0) {
                    kept.remove()
                    kept.add(Ranked(position, Match(item, score, key)))
                }
                if (kept.size == limit) needed = maxOf(scoreCutoff, kept.element().match.score)
            }
        }
        return List(kept.size) { kept.remove().match }.asReversed()
    }
}
