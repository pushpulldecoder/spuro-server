package sh.recompile.spuro.api.v1.resource.beacon

import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import io.ktor.utils.io.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.ResourcePermission
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.manager.PointsManager
import sh.recompile.spuro.model.beaconModel.GpsLoggerData
import sh.recompile.spuro.model.ingestable.adaptor.GpsLoggerData2IngestablePointAdaptor
import sh.recompile.spuro.repository.pointsRepository.UniqueBeaconTimestampException
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class BeaconResource : ApiV1(), KoinComponent {
    val logger = noCoLogger<BeaconResource>()
    val pointsManager: PointsManager by inject()

    fun uploadRawPointPoint(userPrincipal: UserPrincipal.Authorized, point: GpsLoggerData): ApiResponse<Unit> {
        val ingestablePointResult = GpsLoggerData2IngestablePointAdaptor(point).adapt(userPrincipal.userId)
        if (ingestablePointResult.isFailure) return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unable to upload point")
        val ingestablePoint = ingestablePointResult.getOrNull() ?: return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unable to upload point")

        try {
            pointsManager.putPointUnprocessed(ingestablePoint)
        } catch (e: UniqueBeaconTimestampException) {
            return ApiResponse.Error(status = HttpStatusCode.Conflict, errorMessage = e.message)
        } catch (e: Exception) {
            return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unable to upload point")
        }

        return ApiResponse.Ok(HttpStatusCode.OK, Unit)
    }
}

@OptIn(InternalAPI::class)
fun Route.beaconResource() {
    val logger = noCoLogger<BeaconResource>()
    val beaconResource = BeaconResource()

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        post<BeaconRoute.GpsLogger, GpsLoggerData> { _, data ->
            beaconResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.BeaconRoute.GpsLoggerPost.id in userPrincipal.permissions }
            ) { userPrincipal ->
                val apiResponse = beaconResource.uploadRawPointPoint(userPrincipal, data)
                call.respond(apiResponse = apiResponse)
            }
        }
    }
}

