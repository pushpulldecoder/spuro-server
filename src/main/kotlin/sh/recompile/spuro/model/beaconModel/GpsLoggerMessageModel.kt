package sh.recompile.spuro.model.beaconModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
@Serializable
data class GpsLoggerMessageModel(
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
)
