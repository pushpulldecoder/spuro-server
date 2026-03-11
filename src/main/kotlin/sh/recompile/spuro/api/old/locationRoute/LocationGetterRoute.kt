package sh.recompile.spuro.api.old.locationRoute

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.old.routeData.LocationRoute
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.dataStructure.repository.location.LocationRepository
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
fun Route.locationGetterRoute() {
//    val userRepository: UserRepository by inject()
//    val apiKeyRepository: ApiKeyRepository by inject()
//    val locationRepository: LocationRepository by inject()
//
//    val json = Json
//
//    authenticate(SpuroAuthenticator.AUTH_BASIC, SpuroAuthenticator.AUTH_API_KEY) {
//        get<LocationRoute.LocationData24Hours> {
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
////            println(userPrincipal)
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val locationStagingDataList = locationRepository.getLocation24Hours(uuid = userId)
//                if (locationStagingDataList == null) this.call.respond(HttpStatusCode.NoContent)
//                else this.call.respond(HttpStatusCode.OK, locationStagingDataList)
//            }
//        }
//
//        get<LocationRoute.LocationDataBetweenTime> { locationDataBetweenTime ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
////            println(this.call.request.uri)
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//
//                val (startTimestamp, endTimestamp) = try {
//                    val startTimestamp = OffsetDateTime.parse(locationDataBetweenTime.startTimestamp)
//                    val endTimestamp = OffsetDateTime.parse(locationDataBetweenTime.endTimestamp)
//
//                    Pair(startTimestamp, endTimestamp)
//                } catch (e: Exception) {
////                    e.printStackTrace()
//                    this.call.respond(status = HttpStatusCode.BadRequest, message = "Unable to parse timestamp. Use 2025-10-06T16%3A12%3A05.140161-04%3A00")
//                    return@get
//                }
//
//                val locationStagingDataList = locationRepository.getLocationDataBetweenTime(
//                    uuid = userId,
//                    startTimestamp = startTimestamp,
//                    endTimestamp = endTimestamp
//                )
//
//                if (locationStagingDataList.isEmpty()) this.call.respond(HttpStatusCode.NoContent)
//                else this.call.respond(HttpStatusCode.OK, locationStagingDataList)
//            }
//        }
//
//        get<LocationRoute.LatestLocation> { latestLocationRoute ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val locationStagingData = locationRepository.getLocationLatest(uuid = userId)
//                if (locationStagingData == null) this.call.respond(HttpStatusCode.NoContent)
//                else this.call.respond(HttpStatusCode.OK, locationStagingData)
//            }
//        }
//
//        get<LocationRoute.CountLocationDataPoint> { countLocationDataPoint ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val (startTimestamp, endTimestamp) = try {
//                    val startTimestamp = OffsetDateTime.parse(countLocationDataPoint.startTimestamp)
//                    val endTimestamp = OffsetDateTime.parse(countLocationDataPoint.endTimestamp)
//
//                    Pair(startTimestamp, endTimestamp)
//                } catch (e: Exception) {
////                    e.printStackTrace()
//                    this.call.respond(status = HttpStatusCode.BadRequest, message = "Unable to parse timestamp. Use 2025-10-06T16%3A12%3A05.140161-04%3A00")
//                    return@get
//                }
//
//                val datePointCountMap = locationRepository.getDataPointCount(userId = userId, startTimestamp = startTimestamp, endTimestamp = endTimestamp)
//                this.call.respond(HttpStatusCode.OK, datePointCountMap)
//            }
//        }
//    }
}
