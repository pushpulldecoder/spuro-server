package sh.recompile.spuro.dataStructure.gpx

import sh.recompile.spuro.extensions.serializer.InstantSerializer
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


@OptIn(ExperimentalTime::class)
@Serializable
class WayPoint(
    val latitude: Double,
    val longitude: Double
) {
    var elevation: Double? = null

    var speed: Double? = null
    @Serializable(with = InstantSerializer::class)
    var time: Instant? = null

    var name: String? = null
    var comment: String? = null
    var description: String? = null
    var source: String? = null

}
