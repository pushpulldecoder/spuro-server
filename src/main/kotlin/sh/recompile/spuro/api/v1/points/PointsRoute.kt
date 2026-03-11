package sh.recompile.spuro.api.v1.points

import io.ktor.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.v1.ApiV1


@Resource(path = "${ApiV1.BASE_PATH}/points")
class PointsRoute {
    @Resource(path = "count")
    data class PointsCountDate(val path: PointsRoute = PointsRoute(), val start: String, val end: String, val offset: String)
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
