/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.algorithms

import com.github.jensmuenker.fuzzywuzzy.StringProcessor

@Deprecated("Use {@code ToStringFunction#NO_PROCESS} instead.")
class NoProcess : StringProcessor() {
    @Deprecated("")
    override fun process(`in`: String?): String = `in`!!
}
