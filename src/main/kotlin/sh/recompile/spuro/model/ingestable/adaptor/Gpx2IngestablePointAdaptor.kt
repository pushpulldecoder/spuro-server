package sh.recompile.spuro.model.ingestable.adaptor

import com.fleeksoft.ksoup.nodes.Element
import sh.recompile.spuro.model.coordinate.Coordinate
import sh.recompile.spuro.model.ingestable.IngestablePoint
import sh.recompile.spuro.model.ingestable.IngestablePointAdaptationException
import sh.recompile.spuro.model.ingestable.IngestablePointAdapter
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class GpxTrackPoint2IngestablePointAdaptor(
    trackPointElement: Element,
    private val beacon: String?
) : IngestablePointAdapter {
    val lat = trackPointElement.attr("lat").toDoubleOrNull()
    val lon = trackPointElement.attr("lon").toDoubleOrNull()
    val altitude = trackPointElement.getElementsByTag("ele").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val time = trackPointElement.getElementsByTag("time").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.let { OffsetDateTime.parse(it) }
    val dir = trackPointElement.getElementsByTag("gpxtpx:bearing").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()
    val speed = trackPointElement.getElementsByTag("gpxtpx:speed").firstOrNull()?.childNodes()?.firstOrNull()?.nodeValue()?.toFloatOrNull()

    @OptIn(ExperimentalUuidApi::class)
    override fun adapt(userId: Uuid): Result<IngestablePoint> {
        if (lat == null) return Result.failure(IngestablePointAdaptationException(message = "Unable to parse latitude"))
        if (lon == null) return Result.failure(IngestablePointAdaptationException(message = "Unable to parse longitude"))
        if (time == null) return Result.failure(IngestablePointAdaptationException(message = "Unable to parse time"))

        val extendedPointData = IngestablePoint(
            userId = userId,
            coordinate = Coordinate(latitude = lat, longitude = lon),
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
