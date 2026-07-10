package sh.recompile.spuro.api.v1.resource.pois.requestModel

import kotlinx.serialization.Serializable
import sh.recompile.spuro.database.model.PoiModel
import sh.recompile.spuro.model.coordinate.Coordinate


@Serializable
data class PostPoiModel(
    val name: String,
    val center: Coordinate,
    val geofence: List<Coordinate>,
    val magnetize: Boolean,
)

fun PostPoiModel.toNewPoiModel() = PoiModel.New(
    name = this.name,
    center = this.center,
    geofence = this.geofence,
    magnetize = this.magnetize,
)
