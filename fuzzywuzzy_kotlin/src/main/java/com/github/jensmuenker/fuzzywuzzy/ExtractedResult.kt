// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

/**
 * One match found in a collection.
 *
 * @param T type of the searched elements
 * @property item matched element
 * @property text string that was compared
 * @property score rating of the match
 * @property index position of the element in the collection
 */
data class ExtractedResult<T>(
    val item: T,
    val text: String,
    val score: Int,
    val index: Int,
)
