package sh.recompile.spuro.api.v1.resource.beacons

import io.ktor.resources.*
import sh.recompile.spuro.api.v1.ApiV1


@Resource(path = "${ApiV1.BASE_PATH}/beacon")
class BeaconsRoute {
    @Resource(path = "spuro")
    data class Spuro(val parent: BeaconsRoute = BeaconsRoute())

    @Resource(path = "gpslogger")
    data class GpsLogger(val path: BeaconsRoute = BeaconsRoute())

    @Resource(path = "owntracks")
    data class OwnTracks(val path: BeaconsRoute = BeaconsRoute())

    @Resource(path = "osmand")
    data class OSMAnd(val path: BeaconsRoute = BeaconsRoute())
}

