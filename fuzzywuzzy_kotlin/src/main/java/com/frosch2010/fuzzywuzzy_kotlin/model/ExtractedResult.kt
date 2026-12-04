package com.frosch2010.fuzzywuzzy_kotlin.model

class ExtractedResult(
    var string: String,
    val score: Int,
    val index: Int,
) : Comparable<ExtractedResult> {
    override fun compareTo(o: ExtractedResult): Int = score.compareTo(o.score)

    override fun toString(): String = "(string: $string, score: $score, index: $index)"
}
