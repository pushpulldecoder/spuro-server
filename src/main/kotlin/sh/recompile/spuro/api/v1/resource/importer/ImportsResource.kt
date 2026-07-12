package sh.recompile.spuro.api.v1.resource.importer

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import io.ktor.utils.io.*
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.ResourcePermission
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.manager.ImportsManager
import kotlin.uuid.ExperimentalUuidApi


@Inject
class ImportsResource(
    private val importsManager: ImportsManager
) : ApiV1() {
    val logger = noCoLogger<ImportsResource>()

    @OptIn(ExperimentalUuidApi::class)
    context(userPrincipal: UserPrincipal.Authorized)
    fun importFromGpsLoggerGpx4User(dataByteArray: ByteArray, beacon: String?): ApiResponse<Unit> {
        val importResult = importsManager.importFromGpsLoggerGpx(userPrincipal.userId, dataByteArray, beacon)
        return if (importResult.isSuccess) ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
        else ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = importResult.exceptionOrNull()?.message ?: "Unknown error")
    }

    context(route: Route)
    override fun buildRoute() {
        with(route) {
            authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
                post<ImporterRoute.GpsLoggerGpxImport, ByteReadChannel> { request, dataChannel ->
//                  !!! Limit body size

                    this@ImportsResource.onAuthenticate(
                        checkAccessCondition = { userPrincipal -> ResourcePermission.ImporterResource.GpsLoggerGpx.id in userPrincipal.permissions },
                    ) {
                        val apiResponse = this@ImportsResource.importFromGpsLoggerGpx4User(
                            dataByteArray = dataChannel.toByteArray(),
                            beacon = request.beacon
                        )
                        call.respond(apiResponse)
                    }
                }
            }
        }
    }
}
