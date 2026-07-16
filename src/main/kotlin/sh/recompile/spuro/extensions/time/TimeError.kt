package sh.recompile.spuro.extensions.time

import sh.recompile.spuro.extensions.result.Error


sealed class TimeError : Error() {
    abstract val message: String
    data class ParseError(override val message: String) : TimeError()
}

