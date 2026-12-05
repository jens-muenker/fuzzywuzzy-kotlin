/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.algorithms

import com.github.jensmuenker.fuzzywuzzy.Applicable
import com.github.jensmuenker.fuzzywuzzy.ToStringFunction

abstract class BasicAlgorithm : Applicable {
    var stringFunction: ToStringFunction<String>
        internal set

    constructor() {
        this.stringFunction = DefaultStringFunction()
    }

    constructor(stringFunction: ToStringFunction<String>) {
        this.stringFunction = stringFunction
    }

    abstract fun apply(
        s1: String,
        s2: String,
        stringProcessor: ToStringFunction<String>,
    ): Int

    override fun apply(
        s1: String,
        s2: String,
    ): Int = apply(s1, s2, this.stringFunction)

    fun with(stringFunction: ToStringFunction<String>): BasicAlgorithm {
        this.stringFunction = stringFunction
        return this
    }

    fun noProcessor(): BasicAlgorithm {
        this.stringFunction = ToStringFunction.NO_PROCESS
        return this
    }
}
