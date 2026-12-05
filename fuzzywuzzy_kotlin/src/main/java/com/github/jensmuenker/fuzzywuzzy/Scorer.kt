// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

/**
 * Rates a query against a choice when searching with [Process]. Functions of [Fuzz] can be passed as
 * references, for example `Fuzz::ratio`. The third argument is the lowest score that still matters; a
 * scorer may report 0.0 below it.
 */
typealias Scorer = (s1: String, s2: String, scoreCutoff: Double) -> Double
