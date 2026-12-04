package com.frosch2010.fuzzywuzzy_kotlin.sample

import com.frosch2010.fuzzywuzzy_kotlin.FuzzySearch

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
        CompareResult.Ratio(FuzzySearch.ratio(first, second))
    }
