/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.diffutils

class MatchingBlock {
    var spos = 0
    var dpos = 0
    var length = 0

    override fun toString(): String = "($spos,$dpos,$length)"
}
