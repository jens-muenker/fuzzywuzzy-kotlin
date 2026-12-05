// SPDX-License-Identifier: GPL-2.0-or-later
package com.github.jensmuenker.fuzzywuzzy

import com.github.jensmuenker.fuzzywuzzy.algorithms.DefaultStringFunction
import com.github.jensmuenker.fuzzywuzzy.algorithms.DefaultStringProcessor
import com.github.jensmuenker.fuzzywuzzy.algorithms.NoProcess
import com.github.jensmuenker.fuzzywuzzy.algorithms.PrimitiveUtils
import com.github.jensmuenker.fuzzywuzzy.algorithms.Utils
import com.github.jensmuenker.fuzzywuzzy.model.BoundExtractedResult
import com.github.jensmuenker.fuzzywuzzy.model.ExtractedResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@Suppress("DEPRECATION")
class UtilsAndModelTest {
    @Test
    fun primitiveMaxDouble() {
        assertEquals(0.0, PrimitiveUtils.max(*DoubleArray(0)), 0.0)
        assertEquals(3.5, PrimitiveUtils.max(1.0, 3.5, 2.0), 0.0)
    }

    @Test
    fun primitiveMaxInt() {
        assertEquals(0, PrimitiveUtils.max(*IntArray(0)))
        assertEquals(7, PrimitiveUtils.max(1, 7, 3))
    }

    @Test
    fun utilsTokenizeAndSort() {
        assertEquals(listOf("a", "b"), Utils.tokenize("a   b"))
        assertEquals(setOf("a", "b"), Utils.tokenizeSet("a b a"))
        assertEquals("a b c", Utils.sortAndJoin(listOf("c", "a", "b"), " "))
        assertEquals("a b", Utils.sortAndJoin(setOf("b", "a"), " "))
    }

    @Test
    fun utilsTopKAndMax() {
        assertEquals(setOf(5, 4), Utils.findTopKHeap(listOf(1, 5, 3, 4), 2).toSet())
        assertEquals(9, Utils.max(1, 9, 3))
        assertNull(Utils.max<Int>())
    }

    @Test
    fun defaultStringProcessors() {
        assertEquals("hello  world", DefaultStringProcessor().process("  Hello, World! ").replace(" +".toRegex(), "  "))
        assertEquals("a b", DefaultStringProcessor().apply("A-B"))
        assertEquals("x", DefaultStringProcessor.subNonAlphaNumeric("x", "_"))
        assertEquals("a_b", DefaultStringProcessor.subNonAlphaNumeric("a-b", "_"))
        assertEquals("abc", NoProcess().process("abc"))
        assertEquals("a b", DefaultStringFunction().apply("A-B"))
        assertEquals("x", DefaultStringFunction.subNonAlphaNumeric("x", "_"))
    }

    @Test
    fun customStringProcessor() {
        val p =
            object : StringProcessor() {
                override fun process(`in`: String?): String = `in`!!.reversed()
            }
        assertEquals("cba", p.apply("abc"))
    }

    @Test
    fun noProcessFunction() = assertEquals("A b", ToStringFunction.NO_PROCESS.apply("A b"))

    @Test
    fun extractedResultsCompareByScore() {
        val a = ExtractedResult("a", 10, 0)
        val b = ExtractedResult("b", 20, 1)
        assertTrue(a < b)
        assertEquals("(string: a, score: 10, index: 0)", a.toString())
        val x = BoundExtractedResult("ref", "x", 10, 0)
        val y = BoundExtractedResult("ref", "y", 20, 1)
        assertTrue(x < y)
        assertEquals("(string: x, score: 10, index: 0)", x.toString())
    }
}
