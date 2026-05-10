package sh.recompile.spuro.api.v1


sealed class ResponseException(override val message: String = "Cannot complete the request") : RuntimeException()
class UnprocessableEntity : ResponseException()