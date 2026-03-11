package sh.recompile.spuro.dataStructure.gpx

import kotlinx.serialization.Serializable


@Serializable
class Track {
    var name: String? = null
    var comment: String? = null
    var description: String? = null
    var trackNumber: UInt? = null
    val trackSegmentList: MutableList<TrackSegment> = mutableListOf()

    fun addTrackSegment(trackSegment: TrackSegment) {
        this.trackSegmentList.add(trackSegment)
    }
}