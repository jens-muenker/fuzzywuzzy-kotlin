package com.github.jensmuenker.fuzzywuzzy.diffutils

class EditOp {
    var type: EditType? = null
    var spos = 0 // source block pos
    var dpos = 0 // destination block pos

    override fun toString(): String = type!!.name + "(" + spos + "," + dpos + ")"
}
