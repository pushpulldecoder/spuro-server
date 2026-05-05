package sh.recompile.spuro.structure.gpx

import io.jenetics.jpx.GPX
import io.jenetics.jpx.Track
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Gpx(
    @SerialName(value = "version") val version: String,
    @SerialName(value = "creator") val creator: String,
    @SerialName(value = "metadata") val metadata: Metadata?,
    @SerialName(value = "extensions") val extensions: Map<String, String>?,
    @SerialName(value = "wpt") val wayPoints: List<WayPointType>?,
//    @SerialName(value = "rte") val routes: List<TrackType>?,
    @SerialName(value = "trk") val tracks: List<TrackType>?,
) {
    class Builder {
        var version: String? = "1.1"
        var creator: String? = null
        var metadata: Metadata? = null
        var wayPoints: MutableList<WayPointType> = mutableListOf()
        var tracks: MutableList<TrackType> = mutableListOf()
        var extensions: MutableMap<String, String> = mutableMapOf()

        fun addTrack(track: TrackType) = this.tracks.add(track)
        operator fun plus(track: TrackType) = this.tracks.add(track)
        operator fun TrackType.unaryPlus() = this@Builder.tracks.add(this)

        fun removeTrack(track: TrackType) = this.tracks.remove(track)

        fun addExtension(key: String, value: String) {
            extensions[key] = value
        }

        fun addExtensions(extensions: Map<String, String>) = this.extensions.putAll(extensions)

        fun removeExtension(key: String, value: String) {
            extensions.remove(key)
        }

        fun clearExtensions() = extensions.clear()

        fun build(): Gpx {
            check(version != null) { "Gpx::version must be set" }
            check(creator != null) { "Gpx::creator must be set" }

            return Gpx(
                version = version!!,
                creator = creator!!,
                metadata = metadata,
                wayPoints = wayPoints.ifEmpty { null },
                tracks = tracks.ifEmpty { null },
                extensions = extensions.ifEmpty { null },
            )
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun gpx(init: Gpx.Builder.() -> Unit): Gpx = Gpx.build(init)
fun buildGpx(init: Gpx.Builder.() -> Unit): Gpx = Gpx.build(init)
