package sh.recompile.spuro.dataStructure.gpx

import io.jenetics.jpx.GPX
import io.jenetics.jpx.Track
import io.jenetics.jpx.TrackSegment
import io.jenetics.jpx.WayPoint
import kotlin.jvm.optionals.getOrNull
import kotlin.time.ExperimentalTime
import kotlin.time.toKotlinInstant


fun GPX.adapt(): Gpx {
    val gpx = Gpx()

    this
        .tracks
        ?.forEach { track ->
            gpx.addTrack(track.adapt())
        }

    return gpx
}

fun Track.adapt(): sh.recompile.spuro.dataStructure.gpx.Track {
    val track = Track()

    track.name = this.name.getOrNull()
    track.comment = this.comment.getOrNull()
    track.description = this.description.getOrNull()
    track.trackNumber = this.number.getOrNull()?.value?.toUInt()

    this
        .segments
        ?.forEach { trackSegment ->
            track.addTrackSegment(trackSegment.adapt())
        }

    return track
}

fun TrackSegment.adapt(): sh.recompile.spuro.dataStructure.gpx.TrackSegment {
    val trackSegment = TrackSegment()

    this
        .points
        ?.forEach { wayPoint ->
            trackSegment.addWayPoint(wayPoint.adapt())
        }

    return trackSegment
}

@OptIn(ExperimentalTime::class)
fun WayPoint.adapt(): sh.recompile.spuro.dataStructure.gpx.WayPoint {

    val wayPoint = WayPoint(
        latitude = this.latitude.toDouble(),
        longitude = this.longitude.toDouble()
    )

    wayPoint.elevation = this.elevation.getOrNull()?.toDouble()
    wayPoint.speed = this.speed.getOrNull()?.toDouble()

    wayPoint.time = this.time.getOrNull()?.toKotlinInstant()

    wayPoint.name = this.name.getOrNull()
    wayPoint.comment = this.comment.getOrNull()
    wayPoint.description = this.description.getOrNull()
    wayPoint.source = this.source.getOrNull()

    return wayPoint
}
