// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (utils_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy

/** Compiled once because every call of [Utils.defaultProcess] uses it. */
private val nonAlphanumeric = Regex("[^\\p{L}\\p{N}]")

/** String preparation; the counterpart of `rapidfuzz.utils`. */
object Utils {
    /**
     * Ignores punctuation, case and surrounding spaces. Pass it as `processor` where wanted.
     *
     * @param sentence original string
     * @return lower case string with every other character than letters and digits replaced by a space, trimmed
     */
    @JvmStatic
    fun defaultProcess(sentence: String): String = nonAlphanumeric.replace(sentence, " ").trim().lowercase()
}
