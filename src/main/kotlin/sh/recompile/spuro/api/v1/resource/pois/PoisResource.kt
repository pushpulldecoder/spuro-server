package sh.recompile.spuro.api.v1.resource.pois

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
import sh.recompile.spuro.api.v1.resource.pois.model.POIModelPost
import sh.recompile.spuro.api.v1.resource.pois.model.toNewPOIModel
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.database.model.POIModel
import sh.recompile.spuro.manager.PoiManager


class PoiResource : ApiV1(), KoinComponent {
    val logger = noCoLogger<PoiResource>()
    val poiManager: PoiManager by inject()

    fun deployGeofence(userPrincipal: UserPrincipal.Authorized, poiModelPost: POIModelPost): ApiResponse<Unit> {
        poiManager.putPOI(userPrincipal, poiModelPost.toNewPOIModel())
        return ApiResponse.Ok(HttpStatusCode.OK, Unit)
    }

    fun getAllPOI(userPrincipal: UserPrincipal.Authorized): ApiResponse<List<POIModel>> {
        val poiList = poiManager.getPOI(userPrincipal)
        return ApiResponse.Ok(HttpStatusCode.OK, poiList)
    }
}

@OptIn(InternalAPI::class)
fun Route.poiResource() {
    val logger = noCoLogger<PoiResource>()
    val poiResource = PoiResource()

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        post<PoisRoute, POIModelPost> { _, data ->
            poiResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { true }
            ) { userPrincipal ->
                val apiResponse = poiResource.deployGeofence(userPrincipal, data)
                call.respond(apiResponse = apiResponse)
            }
        }

        get<PoisRoute> {
            poiResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { true }
            ) { userPrincipal ->
                val apiResponse = poiResource.getAllPOI(userPrincipal)
                call.respond(apiResponse = apiResponse)
            }
        }
    }
}
