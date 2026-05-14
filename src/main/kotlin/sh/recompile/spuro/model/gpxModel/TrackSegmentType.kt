package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class TrackSegmentType(
    @SerialName(value = "extensions") val extensions: Map<String, String>? = null,
    @SerialName(value = "trkpt") val trackPoints: List<WayPointType>
) {
    class Builder {
        val trackPoints = mutableListOf<WayPointType>()
        val extensions: MutableMap<String, String> = mutableMapOf()

        fun addTrackPoint(trackPoint: WayPointType) = trackPoints.add(trackPoint)
        fun removeTrackPoint(trackPoint: WayPointType) = trackPoints.remove(trackPoint)
        operator fun WayPointType.unaryPlus() = this@Builder.addTrackPoint(this)
        fun addExtension(key: String, value: String) {
            this.extensions[key] = value
        }
        fun addExtensions(extensions: Map<String, String>) = this.extensions.putAll(extensions)
        fun removeExtension(key: String, value: String) = extensions.remove(key)
        fun clearExtensions() = extensions.clear()

        fun addTrackPointsCountExtension(value: Int) = addExtension(Extension.TrackPointsCount.name1, value.toString())

        fun build(): TrackSegmentType {
            return TrackSegmentType(
                trackPoints = trackPoints,
                extensions = extensions.ifEmpty { null }
            )
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun buildTrackSegmentType(init: TrackSegmentType.Builder.() -> Unit) = TrackSegmentType.build(init)
