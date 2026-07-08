package sh.recompile.spuro.api.v1.resource.pois.model

import kotlinx.serialization.Serializable
import sh.recompile.spuro.database.model.POIModel
import sh.recompile.spuro.model.coordinate.Coordinate


@Serializable
data class POIModelPost(
    val name: String,
    val center: Coordinate,
    val geofence: List<Coordinate>,
    val magnetize: Boolean,
)

fun POIModelPost.toNewPOIModel() = POIModel.New(
    name = this.name,
    center = this.center,
    geofence = this.geofence,
    magnetize = this.magnetize,
)
