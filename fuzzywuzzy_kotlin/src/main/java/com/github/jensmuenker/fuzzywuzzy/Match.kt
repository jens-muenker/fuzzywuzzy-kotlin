// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

/**
 * One result of a search, in the order of the tuple that `rapidfuzz.process` returns.
 *
 * @param T type of the searched elements
 * @param K type of the keys
 * @property choice matched element, unprocessed
 * @property score rating of the match
 * @property key position in a collection, or key in a map
 */
data class Match<T, K>(
    val choice: T,
    val score: Double,
    val key: K,
)
