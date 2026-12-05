package com.github.jensmuenker.fuzzywuzzy.algorithms

import com.github.jensmuenker.fuzzywuzzy.StringProcessor

@Deprecated("Use {@code ToStringFunction#NO_PROCESS} instead.")
class NoProcess : StringProcessor() {
    @Deprecated("")
    override fun process(`in`: String?): String = `in`!!
}
