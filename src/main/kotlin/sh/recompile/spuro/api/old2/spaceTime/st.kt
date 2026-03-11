package sh.recompile.spuro.api.old2.spaceTime

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.dataStructure.repository.location.LocationRepository
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.uuid.ExperimentalUuidApi


/**
 * ST : Space Time
 */
@OptIn(ExperimentalUuidApi::class)
fun Route.stRoute() {
//    val json = Json {
//        this.prettyPrint = false
//    }
//    val userRepository: UserRepository by inject()
//    val locationRepository: LocationRepository by inject()
//
//    authenticate(SpuroAuthenticator.AUTH_JWT) {
//        get<STStr.DayPointCount> { request ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val (startTimestamp, endTimestamp) = try {
//                    val startTimestamp = OffsetDateTime.parse(request.start)
//                    val endTimestamp = OffsetDateTime.parse(request.start)
//                    startTimestamp to endTimestamp
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    this.call.respond(status = HttpStatusCode.BadRequest, message = "Unable to parse timestamp")
//                    return@get
//                }
//
//                val dailyPointCount = locationRepository.getDataPointCount(
//                    userId = userId,
//                    startTimestamp = startTimestamp,
//                    endTimestamp = endTimestamp
//                )
//                val response = DailyPointResponse(
//                    noDays = dailyPointCount.size,
//                    dailyPointCount = dailyPointCount
//                )
//
//                if (dailyPointCount.isEmpty()) this.call.respond(status = HttpStatusCode.NoContent, message = response)
//                else this.call.respond(status = HttpStatusCode.OK, message = response)
//            }
//        }
//
//        get<STStr.DatePoints> { request ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val startTimestamp = try {
//                    LocalDate.parse(request.date).atStartOfDay().atOffset(ZoneOffset.of(request.offset))
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    this.call.respond(status = HttpStatusCode.BadRequest, message = "Unable to parse date")
//                    return@get
//                }
//
//                println(startTimestamp)
//
//                val spaceTimeDataList = locationRepository.getDataPointByDate(userId = userId, date = startTimestamp)
//
//                if (spaceTimeDataList.isEmpty()) this.call.respond(HttpStatusCode.NoContent)
//                else this.call.respond(status = HttpStatusCode.OK, message = json.encodeToString(spaceTimeDataList))
//            }
//        }
//    }
}
