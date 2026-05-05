package sh.recompile.spuro.api.v1

import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


sealed class ApiResponse<out T> {
    abstract val status: HttpStatusCode

    data class Ok<T>(override val status: HttpStatusCode, val data: T) : ApiResponse<T>()
    data object NoData : ApiResponse<Nothing>() {
        override val status: HttpStatusCode = HttpStatusCode.NoContent
    }

    data class Error(override val status: HttpStatusCode, val errorMessage: String) : ApiResponse<Nothing>()
}

suspend inline fun <reified T : Any> RoutingCall.respond(apiResponse: ApiResponse<T>) {
    when {
        apiResponse is ApiResponse.Ok<T> && apiResponse.data is Unit -> this.respond(status = apiResponse.status, message = "Ok")
        apiResponse is ApiResponse.Ok<T> && apiResponse.data !is Unit -> this.respond(status = apiResponse.status, message = apiResponse.data)
        apiResponse is ApiResponse.NoData -> this.respond(status = HttpStatusCode.NoContent, message = Unit)
        apiResponse is ApiResponse.Error -> this.respond(status = apiResponse.status, message = apiResponse.errorMessage)
    }
}
