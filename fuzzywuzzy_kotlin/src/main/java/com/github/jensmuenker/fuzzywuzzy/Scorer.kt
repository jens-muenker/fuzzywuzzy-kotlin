// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy

/** Rates how well a choice matches a query; used to search collections. */
fun interface Scorer {
    /**
     * Rates one pair.
     *
     * @param query searched string
     * @param choice candidate
     * @return score, where higher means more similar
     */
    fun score(
        query: String,
        choice: String,
    ): Int

    /** The scores of [FuzzySearch] with their default processing. */
    companion object {
        /** See [FuzzySearch.ratio]. */
        @JvmField
        val RATIO = Scorer { query, choice -> FuzzySearch.ratio(query, choice) }

        /** See [FuzzySearch.partialRatio]. */
        @JvmField
        val PARTIAL_RATIO = Scorer { query, choice -> FuzzySearch.partialRatio(query, choice) }

        /** See [FuzzySearch.tokenSortRatio]. */
        @JvmField
        val TOKEN_SORT_RATIO = Scorer { query, choice -> FuzzySearch.tokenSortRatio(query, choice) }

        /** See [FuzzySearch.tokenSetRatio]. */
        @JvmField
        val TOKEN_SET_RATIO = Scorer { query, choice -> FuzzySearch.tokenSetRatio(query, choice) }

        /** See [FuzzySearch.weightedRatio]. */
        @JvmField
        val WEIGHTED_RATIO = Scorer { query, choice -> FuzzySearch.weightedRatio(query, choice) }
    }
}
