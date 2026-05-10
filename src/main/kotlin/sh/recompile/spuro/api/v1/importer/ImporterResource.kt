package sh.recompile.spuro.api.v1.importer

import io.klogging.noCoLogger
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.resources.post
import io.ktor.server.routing.Route
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.InternalAPI
import io.ktor.utils.io.toByteArray
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.database.model.ResourcePermission
import sh.recompile.spuro.manager.ImportManager
import kotlin.getValue
import kotlin.uuid.ExperimentalUuidApi


class ImporterResource: ApiV1(), KoinComponent {
    val logger = noCoLogger<ImporterResource>()
    val importManager: ImportManager by inject()

    @OptIn(ExperimentalUuidApi::class)
    fun importFromGpsLoggerGpx(userPrincipal: UserPrincipal.Authorized, dataByteArray: ByteArray, beacon: String?): ApiResponse<Unit> {
        val importResult = importManager.importFromGpsLoggerGpx(userPrincipal.userId, dataByteArray, beacon)
        return if (importResult.isSuccess) ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
        else ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = importResult.exceptionOrNull()?.message ?: "Unknown error")
    }
}

@OptIn(InternalAPI::class)
fun Route.importerResource() {
    val importerResource: ImporterResource by inject()
    val logger = noCoLogger<ImporterResource>()

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        post<ImporterRoute.GpsLoggerGpxImport, ByteReadChannel> { request, dataChannel ->
//            !!! Limit body size

            importerResource.onAuthenticate(
                routingContext = this@post,
                checkAccessCondition = { userPrincipal -> ResourcePermission.ImporterResource.GpsLoggerGpx.id in userPrincipal.permissions },
            ) { userPrincipal ->
                val apiResponse = importerResource.importFromGpsLoggerGpx(userPrincipal = userPrincipal, dataByteArray = dataChannel.toByteArray(), beacon = request.beacon)
                call.respond(apiResponse)
            }
        }
    }
}
