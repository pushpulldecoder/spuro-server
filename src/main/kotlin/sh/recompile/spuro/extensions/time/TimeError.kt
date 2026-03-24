package sh.recompile.spuro.extensions.time


sealed class TimeError {
    abstract val message: String
    data class ParseError(override val message: String) : TimeError()
}

