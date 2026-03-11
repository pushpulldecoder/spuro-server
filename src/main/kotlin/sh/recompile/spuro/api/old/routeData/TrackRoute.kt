package sh.recompile.spuro.api.old.routeData

import io.ktor.resources.Resource


@Resource(path = "api/old/upSink")
class TrackRoute() {
    @Resource(path = "spuro")
    class SpuroRoute(val parent: TrackRoute = TrackRoute())

    @Resource(path = "gpsLogger")
    class GpsLoggerRoute(val parent: TrackRoute = TrackRoute(), val token: String)
//    /api/old/upSink/gpsLogger?token=$token

    @Resource(path = "owntrack")
    class OwnTrackRoute(val parent: TrackRoute = TrackRoute(), val token: String)
//    /api/old/upSink/owntrack?token=$token

    @Resource(path = "osmand")
    class OsmAndRoute(val parent: TrackRoute = TrackRoute())
}

// http://192.168.2.115:8080/api/v1/track/gpsLogger?token=55697d9e26718d5fef41cb704fa57f4c31b38406efed6ca38951760dfdca80d7
