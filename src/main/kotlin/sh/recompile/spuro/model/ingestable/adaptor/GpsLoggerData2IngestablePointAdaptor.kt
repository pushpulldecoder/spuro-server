package sh.recompile.spuro.model.ingestable.adaptor

import sh.recompile.spuro.model.beaconModel.GpsLoggerData
import sh.recompile.spuro.model.coordinate.Coordinate
import sh.recompile.spuro.model.ingestable.IngestablePoint
import sh.recompile.spuro.model.ingestable.IngestablePointAdapter
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class GpsLoggerData2IngestablePointAdaptor(
    val gpsLoggerData: GpsLoggerData
) : IngestablePointAdapter {
    @OptIn(ExperimentalUuidApi::class)
    override fun adapt(userId: Uuid): Result<IngestablePoint> {
        val offsetDateTime = try {
            OffsetDateTime.parse(gpsLoggerData.localTime!!)
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val coordinate = Coordinate(latitude = gpsLoggerData.latitude, longitude = gpsLoggerData.longitude)

        val ingestablePoint = IngestablePoint(
            userId = userId,
            coordinate = coordinate,
            timestamp = offsetDateTime,
            altitude = gpsLoggerData.altitude,
            speed = gpsLoggerData.speed,
            direction = gpsLoggerData.direction,
            accuracy = gpsLoggerData.accuracy,
            beacon = gpsLoggerData.beacon,
            batteryPercent = gpsLoggerData.batteryPercent,
            isCharging = gpsLoggerData.isCharging
        )

        return Result.success(ingestablePoint)
    }
}