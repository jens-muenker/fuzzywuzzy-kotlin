/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy

/**
 * A ratio/algorithm that can be applied
 */
interface Applicable {
    /**
     * Apply the ratio/algorithm to the input strings
     *
     * @param s1 Input string
     * @param s2 Input string
     * @return The score of similarity
     */
    fun apply(
        s1: String,
        s2: String,
    ): Int
}
