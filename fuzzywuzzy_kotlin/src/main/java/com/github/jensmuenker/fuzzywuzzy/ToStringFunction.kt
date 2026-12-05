/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy

/**
 * Transforms an item of type T to a String.
 *
 * @param <T> The type of the item to transform.
</T> */
interface ToStringFunction<T> {
    /**
     * Transforms the input item to a string.
     *
     * @param item The item to transform.
     * @return A string to use for comparing the item.
     */
    fun apply(item: T): String

    companion object {
        /**
         * A default ToStringFunction that returns the input string;
         * used by methods that use plain strings in [FuzzySearch].
         */
        @JvmField
        val NO_PROCESS: ToStringFunction<String> =
            object : ToStringFunction<String> {
                override fun apply(item: String): String = item
            }
    }
}
