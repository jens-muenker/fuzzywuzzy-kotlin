/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.algorithms

internal object SetUtils {
    fun <T> intersection(
        s1: Set<T>?,
        s2: Set<T>?,
    ): Set<T> {
        val intersection: MutableSet<T> = HashSet(s1)
        intersection.retainAll(s2!!)
        return intersection
    }

    fun <T> difference(
        s1: Set<T>?,
        s2: Set<T>?,
    ): Set<T> {
        val difference: MutableSet<T> = HashSet(s1)
        difference.removeAll(s2!!)
        return difference
    }
}
