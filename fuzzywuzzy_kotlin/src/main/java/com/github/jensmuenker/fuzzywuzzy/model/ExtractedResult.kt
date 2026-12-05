/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.model

class ExtractedResult(
    var string: String,
    val score: Int,
    val index: Int,
) : Comparable<ExtractedResult> {
    override fun compareTo(o: ExtractedResult): Int = score.compareTo(o.score)

    override fun toString(): String = "(string: $string, score: $score, index: $index)"
}
