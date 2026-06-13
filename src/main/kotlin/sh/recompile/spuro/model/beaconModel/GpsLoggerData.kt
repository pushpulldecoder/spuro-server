package sh.recompile.spuro.model.beaconModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointAdaptable
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
data class GpsLoggerData(
    @SerialName(value = "beacon") val beacon: String? = null,
    @SerialName(value = "lat") val latitude: Double,
    @SerialName(value = "lon") val longitude: Double,
    @SerialName(value = "alt") val altitude: Float? = null,
    @SerialName(value = "acc") val accuracy: Float? = null,
    @SerialName(value = "spd") val speed: Float? = null,
    @SerialName(value = "dir") val direction: Float? = null,
    @SerialName(value = "epoch") val epoch: Long,
    @SerialName(value = "local_time") val localTime: String?,
    @SerialName(value = "batt") val batteryPercent: Float? = null,
    @SerialName(value = "batt_chrg") val isCharging: Boolean? = null
) : ExtendedPointAdaptable {
    @OptIn(ExperimentalUuidApi::class)
    override fun adaptToExtendedPoint(userId: Uuid): Result<ExtendedPointData> {
        val offsetDateTime = try {
            OffsetDateTime.parse(this.localTime!!)
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val coordinate = PointData(x = longitude, y = latitude)

        val extendedPointData = ExtendedPointData(
            userId = userId,
            coordinate = coordinate,
            timestamp = offsetDateTime,
            altitude = altitude,
            speed = speed,
            direction = direction,
            accuracy = accuracy,
            beacon = beacon,
            batteryPercent = batteryPercent,
            isCharging = isCharging
        )

        return Result.success(extendedPointData)
    }
}