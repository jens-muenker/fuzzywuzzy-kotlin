// SPDX-License-Identifier: MIT
// The default processing follows RapidFuzz (utils_py.py), see NOTICE.
package com.github.jensmuenker.fuzzywuzzy

/** Compiled once because every default processing uses it. */
private val nonAlphanumeric = Regex("[^\\p{L}\\p{N}]")

/** Prepares a string before it is scored. */
fun interface TextProcessor {
    /**
     * Normalizes one string; both sides of a comparison are processed the same way.
     *
     * @param text original string
     * @return string to compare
     */
    fun process(text: String): String

    /** Ready-made processors. */
    companion object {
        /** Compares strings exactly as given. */
        @JvmField
        val NONE = TextProcessor { it }

        /** Ignores punctuation, case and surrounding spaces. */
        @JvmField
        val DEFAULT = TextProcessor { nonAlphanumeric.replace(it, " ").trim().lowercase() }
    }
}
