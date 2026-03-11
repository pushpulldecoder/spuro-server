package sh.recompile.spuro.api.old.locationRoute

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.old.routeData.TrackRoute
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.dataStructure.model.point.GpsLoggerData
import sh.recompile.spuro.dataStructure.model.point.OwnTracksData
import sh.recompile.spuro.dataStructure.model.point.OwnTracksLocationData
import sh.recompile.spuro.dataStructure.repository.location.LocationRepository
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
fun Route.logLocationDataRoute() {
//    val userRepository: UserRepository by inject()
//    val apiKeyRepository: ApiKeyRepository by inject()
//    val locationRepository: LocationRepository by inject()
//
//    val json = Json
//
//    authenticate(SpuroAuthenticator.AUTH_API_KEY) {
//        post<TrackRoute.OwnTrackRoute, String> { ownTrackRoute, ownTrackDataString ->
//            println(ownTrackDataString)
//            val ownTrackData: OwnTracksData = try {
//                json.decodeFromString(string = ownTrackDataString)
//            } catch (e: Exception) {
//                e.printStackTrace()
//                this.call.respond(HttpStatusCode.UnsupportedMediaType)
//                return@post
//            }
//
//            if (ownTrackData.type == "location") {
//                val ownTracksLocationData: OwnTracksLocationData = try {
//                    json.decodeFromString(string = ownTrackDataString)
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    this.call.respond(HttpStatusCode.UnsupportedMediaType)
//                    return@post
//                }
//
//                val userId = apiKeyRepository.validateToken(token = ownTrackRoute.token)
//                if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//                else {
//                    println(ownTrackData)
//                    this.call.respond(HttpStatusCode.OK)
//                    locationRepository.putLocation(userId = userId, locationStagingData = ownTracksLocationData.toLocationStagingData(userId = userId))
//                }
//            } else {
//                this.call.respond(HttpStatusCode.OK)
//            }
//        }
//
//        post<TrackRoute.GpsLoggerRoute, String> { gpsLoggerRoute, gpsLoggerDataString ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val gpsLoggerData: GpsLoggerData = try {
//                    json.decodeFromString(string = gpsLoggerDataString)
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    this.call.respond(HttpStatusCode.UnsupportedMediaType)
//                    return@post
//                }
//
//                this.call.respond(HttpStatusCode.OK)
////                locationRepository.putLocation(userId = userId, locationStagingData = gpsLoggerData.adapt(userId = userId))
//            }
//        }
//    }
}

