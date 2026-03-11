package sh.recompile.spuro.dataStructure.model.point

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys
import sh.recompile.spuro.database.table.LocationStagingData
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonIgnoreUnknownKeys
data class OwnTracksData(
    @SerialName(value = "_type") val type: String,
)

@OptIn(ExperimentalSerializationApi::class)
@JsonIgnoreUnknownKeys
@Serializable
data class OwnTracksLocationData(
    @SerialName(value = "_type") val type: String,
    @SerialName(value = "tid") val trackerId: String? = null,
    @SerialName(value = "tst") val epochSecond: Int,
    @SerialName(value = "lat") val latitude: Double,
    @SerialName(value = "lon") val longitude: Double,
    @SerialName(value = "alt") val altitude: Int? = null,
    @SerialName(value = "acc") val accuracy: Int? = null,
    @SerialName(value = "vel") val velocity: Int? = null,
    @SerialName(value = "batt") val batteryPercent: Int? = null,
    @SerialName(value = "bs") val batteryState: Int? = null,
) {
    @OptIn(ExperimentalUuidApi::class)
    fun toLocationStagingData(userId: Uuid): LocationStagingData {
        val offsetDateTime = try {
            val utcDateTime = LocalDateTime.ofEpochSecond(epochSecond.toLong(), 0, ZoneOffset.UTC)
            OffsetDateTime.from(utcDateTime)
        } catch (e: Exception) {
            e.toString()
            OffsetDateTime.now()
        }

        return LocationStagingData(
            id = 0,
            userId = userId,
            provider = "test",
            device = this.trackerId ?: "unknown",
            latitude = this.latitude,
            longitude = this.longitude,
            altitude = this.altitude?.toFloat(),
//            speed = this.speed,
//            direction = this.direction,
//            accuracy = this.accuracy,
            timestamp = offsetDateTime,
//            batteryPercent = this.batteryPercent,
//            isCharging = this.isCharging,
        )
    }
}

@Serializable
data class OwnTracksStatusData(
    @SerialName(value = "_type") val type: String,

    )
