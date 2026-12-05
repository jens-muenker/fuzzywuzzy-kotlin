// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy.sample

import com.github.jensmuenker.fuzzywuzzy.Fuzz
import kotlin.math.roundToInt

/** Result of a comparison, testable without Android dependencies. */
sealed interface CompareResult {
    data object MissingInput : CompareResult

    data class Ratio(
        val value: Int,
    ) : CompareResult
}

/** Computes the result for two inputs. */
fun compare(
    first: String,
    second: String,
): CompareResult =
    if (first.isEmpty() || second.isEmpty()) {
        CompareResult.MissingInput
    } else {
        CompareResult.Ratio(Fuzz.ratio(first, second).roundToInt())
    }
