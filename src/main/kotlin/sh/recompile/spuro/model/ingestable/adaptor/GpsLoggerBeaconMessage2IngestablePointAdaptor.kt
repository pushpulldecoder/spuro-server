package sh.recompile.spuro.model.ingestable.adaptor

import sh.recompile.spuro.model.beaconModel.GpsLoggerMessageModel
import sh.recompile.spuro.model.coordinate.Coordinate
import sh.recompile.spuro.model.ingestable.IngestablePoint
import sh.recompile.spuro.model.ingestable.IngestablePointAdapter
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class GpsLoggerBeaconMessage2IngestablePointAdaptor(
    val gpsLoggerMessageModel: GpsLoggerMessageModel
) : IngestablePointAdapter {
    @OptIn(ExperimentalUuidApi::class)
    override fun adapt(userId: Uuid): Result<IngestablePoint> {
        val offsetDateTime = try {
            OffsetDateTime.parse(gpsLoggerMessageModel.localTime!!)
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val coordinate = Coordinate(latitude = gpsLoggerMessageModel.latitude, longitude = gpsLoggerMessageModel.longitude)

        val ingestablePoint = IngestablePoint(
            userId = userId,
            coordinate = coordinate,
            timestamp = offsetDateTime,
            altitude = gpsLoggerMessageModel.altitude,
            speed = gpsLoggerMessageModel.speed,
            direction = gpsLoggerMessageModel.direction,
            accuracy = gpsLoggerMessageModel.accuracy,
            beacon = gpsLoggerMessageModel.beacon,
            batteryPercent = gpsLoggerMessageModel.batteryPercent,
            isCharging = gpsLoggerMessageModel.isCharging
        )

        return Result.success(ingestablePoint)
    }
}