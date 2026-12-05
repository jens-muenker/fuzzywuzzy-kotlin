/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.ratios

import com.github.jensmuenker.fuzzywuzzy.Ratio
import com.github.jensmuenker.fuzzywuzzy.ToStringFunction
import com.github.jensmuenker.fuzzywuzzy.diffutils.DiffUtils
import kotlin.math.round

class SimpleRatio : Ratio {
    /**
     * Computes a simple Levenshtein distance ratio between the strings
     *
     * @param s1 Input string
     * @param s2 Input string
     * @return The resulting ratio of similarity
     */
    override fun apply(
        s1: String,
        s2: String,
    ): Int = round(100 * DiffUtils.getRatio(s1, s2)).toInt()

    override fun apply(
        s1: String,
        s2: String,
        sp: ToStringFunction<String>,
    ): Int = apply(sp.apply(s1), sp.apply(s2))
}
