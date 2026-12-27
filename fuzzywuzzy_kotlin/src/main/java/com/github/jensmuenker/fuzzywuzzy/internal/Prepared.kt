// SPDX-License-Identifier: MIT
// Ported from RapidFuzz (fuzz_py.py), Copyright (C) 2022 Max Bachmann, see NOTICE.
package com.github.jensmuenker.fuzzywuzzy.internal

/**
 * Orders words by code points like Python; the natural order of the JVM compares UTF-16 units. It walks the
 * strings directly, because sorting compares often enough for temporary arrays to matter.
 */
private val byCodePoint =
    Comparator<String> { first, second ->
        var i = 0
        var j = 0
        while (i < first.length && j < second.length) {
            val a = first.codePointAt(i)
            val b = second.codePointAt(j)
            if (a != b) return@Comparator a - b
            i += Character.charCount(a)
            j += Character.charCount(b)
        }
        // At least one string is used up, so the longer one is the one with characters left.
        (first.length - i).compareTo(second.length - j)
    }

/**
 * The characters that Python treats as whitespace when RapidFuzz splits words. All of them are in the basic
 * plane, so checking single UTF-16 units is enough and no regular expression is needed.
 *
 * @param character unit to check
 * @return whether it separates words
 */
private fun isSeparator(character: Char): Boolean =
    character in '\t'..'\r' ||
        character in '\u001C'..'\u001F' ||
        character == '\u0085' ||
        Character.isSpaceChar(character)

/**
 * Joins words in a canonical order, so that the original order stops mattering.
 *
 * @return words sorted and separated by single spaces
 */
internal fun Collection<String>.sortedText(): String = sortedWith(byCodePoint).joinToString(" ")

/**
 * One string of a comparison together with the forms the scores derive from it. Each form is built on first
 * use and then kept, because the weighted ratio asks for the same ones several times.
 *
 * @property value prepared string
 */
internal class Prepared(
    val value: String,
) {
    /** Code points, because a character outside the basic plane must count once. */
    val codePoints: IntArray by lazy(LazyThreadSafetyMode.NONE) {
        val result = IntArray(value.codePointCount(0, value.length))
        var unit = 0
        for (index in result.indices) {
            val codePoint = value.codePointAt(unit)
            result[index] = codePoint
            unit += Character.charCount(codePoint)
        }
        result
    }

    /** Length as users perceive it for scoring, see [codePoints]. */
    val length: Int get() = codePoints.size

    /** Bit masks for comparing this string with others. */
    val pattern: LcsPattern by lazy(LazyThreadSafetyMode.NONE) { LcsPattern(codePoints) }

    /** Words in their original order, without empty entries. */
    val words: List<String> by lazy(LazyThreadSafetyMode.NONE) { splitWords() }

    /** Words without repetitions, for the set based scores. */
    val wordSet: Set<String> by lazy(LazyThreadSafetyMode.NONE) { words.toSet() }

    /** All words in canonical order. */
    val sorted: Prepared by lazy(LazyThreadSafetyMode.NONE) { Prepared(words.sortedText()) }

    /** Unique words in canonical order; the same object as [sorted] if no word repeats. */
    val sortedUnique: Prepared by lazy(LazyThreadSafetyMode.NONE) {
        if (wordSet.size == words.size) sorted else Prepared(wordSet.sortedText())
    }

    /**
     * Splits at the separators of the original.
     *
     * @return words without empty entries
     */
    private fun splitWords(): List<String> {
        val result = ArrayList<String>()
        var start = -1
        for (index in value.indices) {
            if (isSeparator(value[index])) {
                if (start >= 0) result.add(value.substring(start, index))
                start = -1
            } else if (start < 0) {
                start = index
            }
        }
        if (start >= 0) result.add(value.substring(start))
        return result
    }
}
