package sh.recompile.spuro.model.soloPoint

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import sh.recompile.spuro.model.coordinate.Coordinate
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Serializable
data class SoloPoint(
    @SerialName(value = "id") val id: Long,
    @SerialName(value = "user_id") val userId: Uuid,
    @SerialName(value = "coor") val coordinate: Coordinate,
    @Serializable(with = OffsetDateTimeSerializer::class) @SerialName(value = "time") val timestamp: OffsetDateTime,
    @SerialName(value = "alt") val altitude: Float?,
    @SerialName(value = "spd") val speed: Float?,
    @SerialName(value = "dir") val direction: Float?,
    @SerialName(value = "acc") val accuracy: Float?,
    @SerialName(value = "bcon") val beacon: String?,
    @SerialName(value = "batt") val batteryPercent: Float?,
    @SerialName(value = "chrg") val isCharging: Boolean?,
)
