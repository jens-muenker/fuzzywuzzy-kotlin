/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.diffutils

class EditOp {
    var type: EditType? = null
    var spos = 0 // source block pos
    var dpos = 0 // destination block pos

    override fun toString(): String = type!!.name + "(" + spos + "," + dpos + ")"
}
