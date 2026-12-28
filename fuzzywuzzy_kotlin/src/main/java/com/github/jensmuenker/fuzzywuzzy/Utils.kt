// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (utils_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy

/**
 * Whether [Utils.defaultProcess] keeps a character: the Unicode categories letter and number.
 *
 * @param codePoint character to check
 * @return `true` for letters and for every kind of number
 */
private fun isLetterOrNumber(codePoint: Int): Boolean {
    if (Character.isLetter(codePoint)) return true
    val type = Character.getType(codePoint).toByte()
    return type == Character.DECIMAL_DIGIT_NUMBER || type == Character.LETTER_NUMBER || type == Character.OTHER_NUMBER
}

/** String preparation; the counterpart of `rapidfuzz.utils`. */
object Utils {
    /**
     * Ignores punctuation, case and surrounding spaces. Pass it as `processor` where wanted.
     *
     * @param sentence original string
     * @return lower case string with every other character than letters and digits replaced by a space, trimmed
     */
    @JvmStatic
    fun defaultProcess(sentence: String): String {
        val result = StringBuilder(sentence.length)
        var unit = 0
        while (unit < sentence.length) {
            val codePoint = sentence.codePointAt(unit)
            if (isLetterOrNumber(codePoint)) result.appendCodePoint(codePoint) else result.append(' ')
            unit += Character.charCount(codePoint)
        }
        return result.toString().trim().lowercase()
    }
}
