package sh.recompile.spuro.dataStructure.model.point

import com.fleeksoft.ksoup.nodes.Element
import sh.recompile.spuro.dataStructure.model.point.pointStageAdaptable.PointStageAdaptable
import sh.recompile.spuro.dataStructure.model.point.pointStageAdaptable.PointStageAdaptableException
import sh.recompile.spuro.database.model.PointStageable
import sh.recompile.spuro.extensions.postgis.PointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class GpxTrackPoint(
    private val xmlElement: Element,
    private val beacon: String?,
): PointStageAdaptable {
    val lat = xmlElement.attr("lat").toDoubleOrNull()
    val lon = xmlElement.attr("lon").toDoubleOrNull()
    val altitude = xmlElement.getElementsByTag("ele").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val time = xmlElement.getElementsByTag("time").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.let { OffsetDateTime.parse(it) }
    val dir = xmlElement.getElementsByTag("gpxtpx:bearing").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val speed = xmlElement.getElementsByTag("gpxtpx:speed").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()

    override fun adapt(userId: Uuid): Result<PointStageable> {
        if (lat == null) return Result.failure(PointStageAdaptableException(message = "Unable to parse latitude"))
        if (lon == null) return Result.failure(PointStageAdaptableException(message = "Unable to parse longitude"))
        if (time == null) return Result.failure(PointStageAdaptableException(message = "Unable to parse time"))

        val pointStageable = PointStageable(
            userId = userId,
            coordinate = PointData(x = lon, y = lat),
            timestamp = time,
            altitude = altitude,
            speed = speed,
            direction = dir,
            accuracy = null,
            beacon = beacon,
            batteryPercent = null,
            isCharging = null
        )

        return Result.success(value = pointStageable)
    }
}
