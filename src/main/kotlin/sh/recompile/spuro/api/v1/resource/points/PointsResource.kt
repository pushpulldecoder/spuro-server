package sh.recompile.spuro.api.v1.resource.points

import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import io.ktor.utils.io.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.ResourcePermission
import sh.recompile.spuro.api.v1.resource.points.dto.LivePointsResponse
import sh.recompile.spuro.api.v1.resource.points.model.EmptyPointsPageModel
import sh.recompile.spuro.api.v1.resource.points.model.PointsPageModel
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.extensions.result.Result
import sh.recompile.spuro.extensions.result.isSuccess
import sh.recompile.spuro.extensions.time.TimeError
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.extensions.time.timesToRange
import sh.recompile.spuro.manager.PointsManager
import sh.recompile.spuro.service.geocoder.GeocoderService
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class PointsResource : ApiV1(), KoinComponent {
    val logger = noCoLogger<PointsResource>()
    val pointsManager: PointsManager by inject()
    val geocoderService: GeocoderService by inject()

    fun getRawPointsWithinDateRange(
        userPrincipal: UserPrincipal.Authorized,
        start: String?,
        end: String?,
        type: String?,
        page: Int?,
        pageSize: Int?
    ): ApiResponse<PointsPageModel> {
        if (start == null) return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Invalid format start timestamp")
        if (end == null) return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Invalid format end timestamp")
        if (type == null) return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Invalid format type")
        if (page == null) return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Invalid format offset")
        if (pageSize == null) return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Invalid format limit")

        val timeRangeResult: Result<TimeRange, TimeError> = timesToRange(start, end)
        println(timeRangeResult)
        if (timeRangeResult.isSuccess()) {
            try {
                val pointsPage = pointsManager.getRawPointsInTimeRange(
                    userId = userPrincipal.userId,
                    timeRange = timeRangeResult.value,
                    page = page,
                    pageSize = pageSize
                )

                return if (pointsPage == EmptyPointsPageModel) ApiResponse.NoData
                else ApiResponse.Ok(status = HttpStatusCode.OK, data = pointsPage)
            } catch (e: Exception) {
                logger.error(e)
                return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Unable to process request")
            }
        } else {
            return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = timeRangeResult.error.message)
        }
    }

    fun countPointsByDate(userPrincipal: UserPrincipal.Authorized, start: String, end: String, offset: String): ApiResponse<PointsRouteResponse.PointsCountByDate> {
        val startTimestamp = try {
            LocalDate.parse(start).atStartOfDay().atOffset(ZoneOffset.of(offset))
        } catch (e: Exception) {
            logger.error(e) { "Failed to parse start timestamp" }
            return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Failed to parse start timestamp")
        }

        val endTimestamp = try {
            LocalDate.parse(end).atStartOfDay().atOffset(ZoneOffset.of(offset))
        } catch (e: Exception) {
            logger.error(e) { "Failed to parse end timestamp" }
            return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Failed to parse end timestamp")
        }

        logger.info { "Start: $startTimestamp, End: $endTimestamp, Offset: $offset" }

        try {
            val datePointCountMap = pointsManager.getPointsCountByDate(userId = userPrincipal.userId, startTimestamp = startTimestamp, endTimestamp = endTimestamp)
            val response = PointsRouteResponse.PointsCountByDate(
                noDays = datePointCountMap.size,
                datePointCountMap = datePointCountMap
            )
            return if (datePointCountMap.isEmpty()) ApiResponse.NoData
            else ApiResponse.Ok(status = HttpStatusCode.OK, data = response)
        } catch (e: Exception) {
            logger.error(e)
            return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Unable to process request")
        }
    }

    suspend fun getLiveLocation(userPrincipal: UserPrincipal.Authorized): ApiResponse<List<LivePointsResponse>> {
        try {
            val waypoints = pointsManager.getLatestLocationPerBeacon(userId = userPrincipal.userId)

            return if (waypoints.isEmpty()) ApiResponse.NoData
            else {
                val livePointsResponse = waypoints.map {
                    LivePointsResponse(wayPointType = it).copy(address = geocoderService.getAddress(it.latitude, it.longitude))
                }
                println(livePointsResponse)
                ApiResponse.Ok(status = HttpStatusCode.OK, data = livePointsResponse)
            }
        } catch (e: Exception) {
            logger.error(e)
            return ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Unable to process request")
        }
    }
}

@OptIn(InternalAPI::class)
fun Route.pointsResource() {
    val pointsResource: PointsResource by inject()
    val logger = noCoLogger<PointsResource>()

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        get<PointsRoute> { request ->
            pointsResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.PointsRoute.Raw.id in userPrincipal.permissions }
            ) { userPrincipal ->
                val apiResponse = pointsResource.getRawPointsWithinDateRange(
                    userPrincipal = userPrincipal,
                    start = request.start,
                    end = request.end,
                    type = request.type,
//                    page = request.page,
                    page = 0,
//                    pageSize = request.pageSize,
                    pageSize = 10000,
                )
                call.respond(apiResponse = apiResponse)
            }
        }

        get<PointsRoute.PointsCountDate> { request ->
            pointsResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.PointsRoute.PointsRouteCountDateGet.id in userPrincipal.permissions }
            ) { userPrincipal ->
                val apiResponse = pointsResource.countPointsByDate(userPrincipal = userPrincipal, start = request.start, end = request.end, offset = request.offset)
                call.respond(apiResponse = apiResponse)
            }
        }

        get<PointsRoute.Live> { request ->
            pointsResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.PointsRoute.PointsRouteLive.id in userPrincipal.permissions }
            ) { userPrincipal ->
                val apiResponse = pointsResource.getLiveLocation(userPrincipal = userPrincipal)
                call.respond(apiResponse)
            }
        }
    }
}

