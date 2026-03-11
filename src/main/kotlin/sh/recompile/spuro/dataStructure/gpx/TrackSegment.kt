package sh.recompile.spuro.dataStructure.gpx

import kotlinx.serialization.Serializable


@Serializable
class TrackSegment {
    val wayPointList: MutableList<WayPoint> = mutableListOf()

    fun addWayPoint(wayPoint: WayPoint) {
        this.wayPointList.add(wayPoint)
    }
}
