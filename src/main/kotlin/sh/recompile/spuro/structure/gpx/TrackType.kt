package sh.recompile.spuro.structure.gpx

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.dataStructure.gpx.TrackSegment


@Serializable
data class TrackType(
    @SerialName(value = "name") val name: String?,
    @SerialName(value = "cmt") val comment: String?,
    @SerialName(value = "desc") val description: String?,
    @SerialName(value = "src") val source: String?,
    @SerialName(value = "link") val links: List<LinkType>?,
    @SerialName(value = "number") val trackNumber: Int?,
    @SerialName(value = "type") val type: String?,
    @SerialName(value = "extensions") val extensions: Map<String, String>?,
    @SerialName(value = "trkseg") val trackSegments: List<TrackSegmentType>?,
) {
    class Builder {
        var name: String? = null
        var comment: String? = null
        var description: String? = null
        var source: String? = null
        var links: MutableList<LinkType> = mutableListOf()
        var trackNumber: Int? = null
        var type: String? = null
        var extensions: MutableMap<String, String> = mutableMapOf()
        var trackSegments: MutableList<TrackSegmentType> = mutableListOf()

        fun addTrackSegment(trackSegment: TrackSegmentType) = this.trackSegments.add(trackSegment)
        operator fun TrackSegmentType.unaryPlus() = this@Builder.addTrackSegment(this)

        fun build(): TrackType {
            return TrackType(
                name = name,
                comment = comment,
                description = description,
                source = source,
                links = links.ifEmpty { null },
                trackNumber = trackNumber,
                type = type,
                extensions = extensions.ifEmpty { null },
                trackSegments = trackSegments.ifEmpty { null },
            )
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun buildTrack(init: TrackType.Builder.() -> Unit) = TrackType.build(init)
