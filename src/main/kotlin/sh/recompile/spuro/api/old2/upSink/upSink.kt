package sh.recompile.spuro.api.old2.upSink

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.dataStructure.model.point.GpsLoggerData
import sh.recompile.spuro.dataStructure.repository.location.LocationRepository
import kotlin.uuid.ExperimentalUuidApi


//@OptIn(ExperimentalUuidApi::class)
//fun Route.trackRoute() {
//    val json = Json
//
//    val userRepository: UserRepository by inject()
//    val apiKeyRepository: ApiKeyRepository by inject()
//    val locationRepository: LocationRepository by inject()
//
//    authenticate(SpuroAuthenticator.AUTH_API_KEY) {
//        post<UpSinkStr.GpsLogger, String> { route, gpsLoggerDataString ->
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
//                this.call.respond(HttpStatusCode.Created)
////                locationRepository.putLocation(
////                    userId = userId,
////                    locationStagingData = gpsLoggerData.adapt(userId = userId)
////                )
//            }
//        }
//    }
//}
