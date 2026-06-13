package sh.recompile.spuro.model.importModel

import com.fleeksoft.ksoup.nodes.Element
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointAdaptable
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointAdaptationException
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class GpxTrackExtendedPoint(
    private val xmlElement: Element,
    private val beacon: String?,
) : ExtendedPointAdaptable {
    val lat = xmlElement.attr("lat").toDoubleOrNull()
    val lon = xmlElement.attr("lon").toDoubleOrNull()
    val altitude = xmlElement.getElementsByTag("ele").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val time = xmlElement.getElementsByTag("time").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.let { OffsetDateTime.parse(it) }
    val dir = xmlElement.getElementsByTag("gpxtpx:bearing").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val speed = xmlElement.getElementsByTag("gpxtpx:speed").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()

    override fun adaptToExtendedPoint(userId: Uuid): Result<ExtendedPointData> {
        if (lat == null) return Result.failure(ExtendedPointAdaptationException(message = "Unable to parse latitude"))
        if (lon == null) return Result.failure(ExtendedPointAdaptationException(message = "Unable to parse longitude"))
        if (time == null) return Result.failure(ExtendedPointAdaptationException(message = "Unable to parse time"))

        val extendedPointData = ExtendedPointData(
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

        return Result.success(value = extendedPointData)
    }
}