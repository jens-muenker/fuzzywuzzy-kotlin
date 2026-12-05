/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.algorithms

internal object PrimitiveUtils {
    fun max(vararg elems: Double): Double {
        if (elems.isEmpty()) return 0.0
        var best = elems[0]
        for (t in elems) {
            if (t > best) {
                best = t
            }
        }
        return best
    }

    fun max(vararg elems: Int): Int {
        if (elems.isEmpty()) return 0
        var best = elems[0]
        for (t in elems) {
            if (t > best) {
                best = t
            }
        }
        return best
    }
}
