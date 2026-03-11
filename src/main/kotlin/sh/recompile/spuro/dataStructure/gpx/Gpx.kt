package sh.recompile.spuro.dataStructure.gpx

import kotlinx.serialization.Serializable


@Serializable
class Gpx {
    val trackList: MutableList<Track> = mutableListOf()

    fun addTrack(track: Track) {
        trackList.add(track)
    }
}