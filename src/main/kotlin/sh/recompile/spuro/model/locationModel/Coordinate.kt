package sh.recompile.spuro.model.locationModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Coordinate(
    @SerialName(value = "lat")
    val latitude: Double,
    @SerialName(value = "lng")
    val longitude: Double
)