package sh.recompile.spuro.model.importModel

import com.fleeksoft.ksoup.nodes.Element
import sh.recompile.spuro.model.rawPointAdaptable.RawPointAdaptable
import sh.recompile.spuro.model.rawPointAdaptable.RawPointAdaptationException
import sh.recompile.spuro.model.rawPointAdaptable.RawPointData
import sh.recompile.spuro.extensions.postgis.PointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class GpxTrackRawPoint(
    private val xmlElement: Element,
    private val beacon: String?,
): RawPointAdaptable {
    val lat = xmlElement.attr("lat").toDoubleOrNull()
    val lon = xmlElement.attr("lon").toDoubleOrNull()
    val altitude = xmlElement.getElementsByTag("ele").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val time = xmlElement.getElementsByTag("time").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.let { OffsetDateTime.parse(it) }
    val dir = xmlElement.getElementsByTag("gpxtpx:bearing").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val speed = xmlElement.getElementsByTag("gpxtpx:speed").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()

    override fun adapt(userId: Uuid): Result<RawPointData> {
        if (lat == null) return Result.failure(RawPointAdaptationException(message = "Unable to parse latitude"))
        if (lon == null) return Result.failure(RawPointAdaptationException(message = "Unable to parse longitude"))
        if (time == null) return Result.failure(RawPointAdaptationException(message = "Unable to parse time"))

        val rawPointData = RawPointData(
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

        return Result.success(value = rawPointData)
    }
}