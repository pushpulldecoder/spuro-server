package sh.recompile.spuro.api.old2.spaceTime

import io.ktor.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.old2.ApiV1Utils


@Resource(path = "${ApiV1Utils.BASE_PATH}")
class STStr {
    @Resource(path = "/points")
    class Points(val parent: STStr = STStr())

    @Resource(path = "/points/daily-count")
    class DayPointCount(val parent: STStr = STStr(), val start: String, val end: String) {
    }

    @Resource(path = "/points")
    class DatePoints(val parent: STStr = STStr(), val date: String, val offset: String) {}
}

@Serializable
data class DailyPointResponse(
    @SerialName(value = "days_count")
    val noDays: Int,
    @SerialName(value = "daily_points_count")
    val dailyPointCount: Map<LocalDate, Long>
)

//@Serializable
//data class DatePointsResponse(
//    @SerialName(value = "device")
//    val deviceProviderCount: String,
//    @SerialName(value = "provider")
//    val provider: String,
//    @SerialName(value = "points_count")
//    val noPoints: Int,
//    @SerialName(value = "points")
//    val points: List<STPoints>
//)

