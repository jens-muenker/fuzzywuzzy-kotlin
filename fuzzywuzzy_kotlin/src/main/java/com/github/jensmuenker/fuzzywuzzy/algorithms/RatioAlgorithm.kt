/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.algorithms

import com.github.jensmuenker.fuzzywuzzy.Ratio
import com.github.jensmuenker.fuzzywuzzy.ToStringFunction
import com.github.jensmuenker.fuzzywuzzy.ratios.SimpleRatio

abstract class RatioAlgorithm : BasicAlgorithm {
    lateinit var ratio: Ratio
        internal set

    constructor() : super() {
        ratio = SimpleRatio()
    }

    constructor(stringFunction: ToStringFunction<String>) : super(stringFunction)
    constructor(ratio: Ratio) : super() {
        this.ratio = ratio
    }

    constructor(stringFunction: ToStringFunction<String>, ratio: Ratio) : super(stringFunction) {
        this.ratio = ratio
    }

    abstract fun apply(
        s1: String,
        s2: String,
        ratio: Ratio,
        stringFunction: ToStringFunction<String>,
    ): Int

    fun with(ratio: Ratio): RatioAlgorithm {
        this.ratio = ratio
        return this
    }

    fun apply(
        s1: String,
        s2: String,
        ratio: Ratio,
    ): Int = apply(s1, s2, ratio, stringFunction)

    override fun apply(
        s1: String,
        s2: String,
        stringFunction: ToStringFunction<String>,
    ): Int = apply(s1, s2, ratio, stringFunction)
}
