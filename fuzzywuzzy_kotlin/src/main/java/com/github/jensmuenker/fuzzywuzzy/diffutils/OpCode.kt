/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.diffutils

class OpCode {
    var type: EditType? = null
    var sbeg = 0
    var send = 0
    var dbeg = 0
    var dend = 0

    override fun toString(): String =
        (
            type!!.name + "(" + sbeg + "," + send + "," +
                dbeg + "," + dend + ")"
        )
}
