package sh.recompile.spuro.api.v1.resource.points

import io.ktor.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.v1.ApiV1Route


@Resource(path = "points")
class PointsRoute(
    val path: ApiV1Route = ApiV1Route(),
    val start: String? = null,
    val end: String? = null,
    val type: String? = null,
    val page: Int? = null,
    val pageSize: Int? = null,
) {
    @Resource(path = "raw")
    data class Raw(val path: PointsRoute = PointsRoute(), val start: String? = null, val end: String? = null)

    @Resource(path = "count")
    data class PointsCountDate(val path: PointsRoute = PointsRoute(), val start: String, val end: String, val offset: String)

    @Resource(path = "live")
    data class Live(val path: PointsRoute = PointsRoute())
}

object PointsRouteResponse {
    @Serializable
    data class PointsCountByDate(
        @SerialName(value = "days_count")
        val noDays: Int,
        @SerialName(value = "date_point_count")
        val datePointCountMap: Map<LocalDate, Long>
    )
}
