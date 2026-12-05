/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.model

class BoundExtractedResult<T>(
    val referent: T,
    var string: String,
    val score: Int,
    val index: Int,
) : Comparable<BoundExtractedResult<T>> {
    override fun toString(): String = "(string: $string, score: $score, index: $index)"

    override fun compareTo(o: BoundExtractedResult<T>): Int = score.compareTo(o.score)
}
