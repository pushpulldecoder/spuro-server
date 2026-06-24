package sh.recompile.spuro.model.coordinate

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.postgis.PointData
import org.locationtech.jts.geom.Coordinate as GeomCoordinate


@Serializable
data class Coordinate(
    @SerialName(value = "lat") val latitude: Double,
    @SerialName(value = "lon") val longitude: Double,
) {
    fun toGeomCoordinate(): GeomCoordinate = GeomCoordinate(latitude, longitude)
    fun toPoint() = PointData(latitude, longitude)
}
