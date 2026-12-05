// SPDX-License-Identifier: GPL-2.0-or-later
package com.github.jensmuenker.fuzzywuzzy

import com.github.jensmuenker.fuzzywuzzy.diffutils.DiffUtils
import com.github.jensmuenker.fuzzywuzzy.diffutils.EditOp
import com.github.jensmuenker.fuzzywuzzy.diffutils.EditType
import com.github.jensmuenker.fuzzywuzzy.diffutils.MatchingBlock
import com.github.jensmuenker.fuzzywuzzy.diffutils.OpCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiffUtilsTest {
    @Test
    fun editDistanceOfEqualStringsIsZero() = assertEquals(0, DiffUtils.levEditDistance("abc", "abc", 1))

    @Test
    fun editDistanceCountsInsertsAndDeletes() {
        assertEquals(3, DiffUtils.levEditDistance("abc", "", 1))
        assertEquals(3, DiffUtils.levEditDistance("", "abc", 1))
        assertEquals(1, DiffUtils.levEditDistance("abc", "abcd", 1))
        assertEquals(1, DiffUtils.levEditDistance("abcd", "abc", 1))
    }

    @Test
    fun editDistanceDependsOnReplaceCost() {
        // xcost != 0: a replacement costs 2 (delete + insert)
        assertEquals(1, DiffUtils.levEditDistance("abc", "abd", 0))
        assertEquals(2, DiffUtils.levEditDistance("abc", "abd", 1))
        assertEquals(3, DiffUtils.levEditDistance("kitten", "sitting", 0))
        assertEquals(5, DiffUtils.levEditDistance("kitten", "sitting", 1))
    }

    @Test
    fun editDistanceHandlesCommonAffixes() {
        assertEquals(2, DiffUtils.levEditDistance("prefix-a-suffix", "prefix-b-suffix", 1))
        assertEquals(1, DiffUtils.levEditDistance("aaaab", "aaaa", 1))
    }

    @Test
    fun ratioRange() {
        assertEquals(1.0, DiffUtils.getRatio("abc", "abc"), 0.0)
        assertTrue(DiffUtils.getRatio("abc", "xyz") < 0.5)
    }

    @Test
    fun matchingBlocksForSimilarStrings() {
        val blocks = DiffUtils.getMatchingBlocks("abcdef", "abxdef")
        assertEquals(2, blocks[0].length)
        assertEquals(3, blocks[1].length)
    }

    @Test
    fun matchingBlocksOfDifferentLengths() {
        val blocks = DiffUtils.getMatchingBlocks("hello world", "hello brave new world")
        assertEquals("hello ".length, blocks[0].length)
    }

    @Test
    fun matchingBlocksOfEqualStrings() {
        val blocks = DiffUtils.getMatchingBlocks("abc", "abc")
        assertEquals(3, blocks[0].length)
    }

    @Test
    fun matchingBlocksForEmptyInputs() {
        assertEquals(1, DiffUtils.getMatchingBlocks("", "").size)
        assertEquals(1, DiffUtils.getMatchingBlocks("abc", "").size)
    }

    @Test
    fun matchingBlocksWithMatrixLimit() {
        val old = DiffUtils.MAX_MATRIX_SIZE
        try {
            DiffUtils.MAX_MATRIX_SIZE = 4
            assertTrue(DiffUtils.getMatchingBlocks("abcdefgh", "abxdefgh").isNotEmpty())
        } finally {
            DiffUtils.MAX_MATRIX_SIZE = old
        }
    }

    @Test
    fun valueTypesRenderAsStrings() {
        val op =
            OpCode().apply {
                type = EditType.REPLACE
                sbeg = 1
                send = 2
                dbeg = 3
                dend = 4
            }
        assertEquals("REPLACE(1,2,3,4)", op.toString())
        val edit =
            EditOp().apply {
                type = EditType.INSERT
                spos = 5
                dpos = 6
            }
        assertEquals("INSERT(5,6)", edit.toString())
        val mb =
            MatchingBlock().apply {
                spos = 1
                dpos = 2
                length = 3
            }
        assertEquals("(1,2,3)", mb.toString())
    }
}
