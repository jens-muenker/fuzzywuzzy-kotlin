package com.github.jensmuenker.fuzzywuzzy.diffutils

class MatchingBlock {
    var spos = 0
    var dpos = 0
    var length = 0

    override fun toString(): String = "($spos,$dpos,$length)"
}
