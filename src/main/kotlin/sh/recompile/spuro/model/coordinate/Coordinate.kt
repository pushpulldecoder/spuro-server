package sh.recompile.spuro.model.coordinate

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Coordinate(
    @SerialName(value = "lat") val latitude: Double,
    @SerialName(value = "lon") val longitude: Double,
) {
    constructor(point: net.postgis.jdbc.geometry.Point) : this(point.x, point.y)
    //    fun toGeomCoordinate(): GeomCoordinate = GeomCoordinate(latitude, longitude)
//    fun toPoint() = STPoint(longitude, latitude)
    fun toPoint(): net.postgis.jdbc.geometry.Point {
        val point = net.postgis.jdbc.geometry.Point(longitude, latitude)
        point.srid = 4326
        return point
    }
}
