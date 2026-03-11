package sh.recompile.spuro.extensions.postgis

import kotlinx.serialization.Serializable


@Serializable
data class PointData(
    val x: Double,  //  longitude
    val y: Double,  //  latitude
    val srid: Int = 4326
) {
    fun toWKT() = "POINT($x $y)"
}
