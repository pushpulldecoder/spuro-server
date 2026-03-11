package sh.recompile.spuro.api.v1

import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import sh.recompile.spuro.authenticator.SpuroAuthenticator.Companion.AUTH_API_KEY
import sh.recompile.spuro.authenticator.UserPrincipal1
import sh.recompile.spuro.database.model.ResourcePermission
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
abstract class ApiV1 {
    private val logger = noCoLogger<ApiV1>()
    suspend fun onAuthenticate(
        routingContext: RoutingContext,
        checkAccessCondition: (UserPrincipal1.Authorized) -> Boolean = { true },
        onSuccess: suspend (UserPrincipal1.Authorized) -> Unit,
    ) {
        when (val userPrincipal: UserPrincipal1? = routingContext.call.principal()) {
            null -> routingContext.call.respond(status = HttpStatusCode.Unauthorized, message = "Invalid credentials")
            is UserPrincipal1.Unauthorized -> routingContext.call.respond(status = HttpStatusCode.Unauthorized, message = "Invalid credentials")
//            is UserPrincipal1.Authorized.BasicAuth -> onSuccess(userPrincipal)
//            is UserPrincipal1.Authorized.JwtAuth -> onSuccess(userPrincipal)
//            is UserPrincipal1.Authorized.ApiKeyAuth -> {
//                if ((ResourcePermission.AllRoute.id in userPrincipal.permissions) or checkAccessCondition(userPrincipal)) onSuccess(userPrincipal)
//                else {
//                    logger.warn("{auth} Api validation failed. Resource restricted", AUTH_API_KEY)
//                    routingContext.call.respond(status = HttpStatusCode.Unauthorized, message = "Key restricted only to specific resources")
//                }
//            }
            is UserPrincipal1.Authorized -> {
                if ((ResourcePermission.AllRoute.id in userPrincipal.permissions) or checkAccessCondition(userPrincipal)) onSuccess(userPrincipal)
                else {
                    logger.warn("{auth} Api validation failed. Resource restricted", AUTH_API_KEY)
                    routingContext.call.respond(status = HttpStatusCode.Unauthorized, message = "Key restricted only to specific resources")
                }
            }
        }
    }

    companion object {
        const val BASE_PATH = "/api/v1"
    }
}


