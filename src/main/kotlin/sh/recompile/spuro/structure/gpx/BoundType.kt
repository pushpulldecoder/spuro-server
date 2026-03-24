package sh.recompile.spuro.structure.gpx

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class BoundType(
    @SerialName(value = "minlat") val minLat: LatitudeType,
    @SerialName(value = "minlon") val minLon: LatitudeType,
    @SerialName(value = "maxlat") val maxLat: LatitudeType,
    @SerialName(value = "maxlon") val maxLon: LatitudeType,
) {
    class Builder {
        var minLat: LatitudeType? = null
        var minLon: LatitudeType? = null
        var maxLat: LatitudeType? = null
        var maxLon: LatitudeType? = null

        fun build(): BoundType {
            checkNotNull(minLat) { "minLat is null" }
            checkNotNull(minLon) { "minLon is null" }
            checkNotNull(maxLat) { "maxLat is null" }
            checkNotNull(maxLon) { "maxLon is null" }
            return BoundType(minLat!!, minLon!!, maxLat!!, maxLon!!)
        }
    }

    companion object {
        fun build(init: BoundType.Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun boundType(init: BoundType.Builder.() -> Unit) = BoundType.build(init)
