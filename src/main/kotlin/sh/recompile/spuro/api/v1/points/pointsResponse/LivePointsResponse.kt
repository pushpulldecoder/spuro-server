package sh.recompile.spuro.api.v1.points.pointsResponse

import com.github.ajalt.colormath.model.RGB
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import sh.recompile.spuro.model.gpxModel.WayPointType
import java.time.OffsetDateTime
import kotlin.math.abs
import kotlin.random.Random

val rand = Random.nextInt()

@Serializable
data class LivePointsResponse(
    @SerialName(value = "lat") val latitude: Double,
    @SerialName(value = "lon") val longitude: Double,
    @Serializable(with = OffsetDateTimeSerializer::class) @SerialName(value = "time") val timestamp: OffsetDateTime,
    @SerialName(value = "ele") val elevation: Double?,
    @SerialName(value = "magvar") val magneticVariation: Double?,
    @SerialName(value = "src") val source: String?,
    @SerialName(value = "address") val address: String?,
    @SerialName(value = "color") val color: String,
) {
    constructor(wayPointType: WayPointType) : this(
        latitude = wayPointType.latitude.value,
        longitude = wayPointType.longitude.value,
        timestamp = wayPointType.time!!,
        elevation = wayPointType.elevation,
        magneticVariation = wayPointType.magneticVariation?.value,
        source = wayPointType.source,
        address = null,
        color = RGB((abs(wayPointType.source?.drop(3)?.hashCode() ?: 0).plus(rand)%256).toFloat() / 256, (abs(wayPointType.source?.drop(1)?.hashCode() ?: 0).plus(rand)%256).toFloat() / 256, (abs(wayPointType.source?.drop(2)?.hashCode() ?: 0).plus(rand)%256).toFloat() / 256).toHex(),
    )
}
