// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (fuzz_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy

import com.github.jensmuenker.fuzzywuzzy.internal.Scores

/** Scores two strings; the counterpart of `rapidfuzz.fuzz`. */
object Fuzz {
    /**
     * Compares both strings as a whole.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun ratio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor) { a, b -> Scores.ratio(a, b, scoreCutoff) }

    /**
     * Finds the best match of the shorter string inside the longer one.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun partialRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::partialRatio)

    /**
     * Compares after sorting the words, so their order does not matter.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun tokenSortRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::tokenSortRatio)

    /**
     * Compares shared and unique words, so repeated or additional words weigh little.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun tokenSetRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::tokenSetRatio)

    /**
     * The better of [tokenSetRatio] and [tokenSortRatio], for callers who need both.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun tokenRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::tokenRatio)

    /**
     * Partial comparison after sorting the words.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun partialTokenSortRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::partialTokenSortRatio)

    /**
     * Partial comparison of the words unique to each side.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun partialTokenSetRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::partialTokenSetRatio)

    /**
     * Best of the partial token comparisons.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun partialTokenRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::partialTokenRatio)

    /**
     * Weighted combination for callers who do not know which score fits their data (`WRatio`).
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0; 0.0 if either string is empty
     */
    @JvmStatic
    @JvmOverloads
    fun wRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor) { a, b -> Scores.weightedRatio(a, b, scoreCutoff) }

    /**
     * Like [ratio], but an empty string never matches (`QRatio`).
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings, none by default
     * @return score from 0.0 to 100.0
     */
    @JvmStatic
    @JvmOverloads
    fun qRatio(
        s1: String,
        s2: String,
        scoreCutoff: Double = 0.0,
        processor: ((String) -> String)? = null,
    ): Double = score(s1, s2, scoreCutoff, processor, Scores::quickRatio)

    /**
     * Applies what all public scores share, so that each of them only names its algorithm.
     *
     * @param s1 first string
     * @param s2 second string
     * @param scoreCutoff scores below this value are reported as 0.0
     * @param processor preparation applied to both strings
     * @param algorithm scoring of the prepared strings
     * @return score from 0.0 to 100.0
     */
    private fun score(
        s1: String,
        s2: String,
        scoreCutoff: Double,
        processor: ((String) -> String)?,
        algorithm: (String, String) -> Double,
    ): Double {
        val result =
            if (processor == null) algorithm(s1, s2) else algorithm(processor(s1), processor(s2))
        return if (result >= scoreCutoff) result else 0.0
    }
}
