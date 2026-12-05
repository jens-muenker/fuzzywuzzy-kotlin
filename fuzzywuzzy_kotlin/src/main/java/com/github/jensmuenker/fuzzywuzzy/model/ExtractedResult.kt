package com.github.jensmuenker.fuzzywuzzy.model

class ExtractedResult(
    var string: String,
    val score: Int,
    val index: Int,
) : Comparable<ExtractedResult> {
    override fun compareTo(o: ExtractedResult): Int = score.compareTo(o.score)

    override fun toString(): String = "(string: $string, score: $score, index: $index)"
}
