/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Translated to Kotlin from JavaWuzzy and modified since 2023. Origin and authors: see NOTICE.
 */

package com.github.jensmuenker.fuzzywuzzy.diffutils

enum class EditType {
    DELETE,
    EQUAL,
    INSERT,
    REPLACE,
    KEEP,
}
