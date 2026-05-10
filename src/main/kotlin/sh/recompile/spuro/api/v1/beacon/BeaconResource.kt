package sh.recompile.spuro.api.v1.beacon

import io.klogging.noCoLogger
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.resources.post
import io.ktor.server.routing.Route
import io.ktor.utils.io.InternalAPI
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.dataStructure.model.point.GpsLoggerData
import sh.recompile.spuro.dataStructure.model.point.pointStageAdaptable.PointStageAdaptable
import sh.recompile.spuro.database.model.ResourcePermission
import sh.recompile.spuro.manager.PointsManager
import sh.recompile.spuro.repository.pointsRepository.UniqueBeaconTimestampException
import kotlin.getValue
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class BeaconResource : ApiV1(), KoinComponent {
    val logger = noCoLogger<BeaconResource>()
    val pointsManager: PointsManager by inject()

    fun uploadStagingPoint(userPrincipal: UserPrincipal.Authorized, point: PointStageAdaptable): ApiResponse<Unit> {
        val pointStageableResult = point.adapt(userPrincipal.userId)
        if (pointStageableResult.isFailure) return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unable to upload point")
        val pointStageable = pointStageableResult.getOrNull() ?: return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unable to upload point")

        try {
            pointsManager.putPointStageable(pointStageable)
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
                val apiResponse = beaconResource.uploadStagingPoint(userPrincipal, data)
                call.respond(apiResponse = apiResponse)
            }
        }
    }
}

