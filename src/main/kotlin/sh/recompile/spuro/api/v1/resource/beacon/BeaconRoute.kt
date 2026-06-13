package sh.recompile.spuro.api.v1.resource.beacon

import io.ktor.resources.*
import sh.recompile.spuro.api.v1.ApiV1


@Resource(path = "${ApiV1.BASE_PATH}/beacon")
class BeaconRoute {
    @Resource(path = "spuro")
    data class Spuro(val parent: BeaconRoute = BeaconRoute())

    @Resource(path = "gpslogger")
    data class GpsLogger(val path: BeaconRoute = BeaconRoute())

    @Resource(path = "owntracks")
    data class OwnTracks(val path: BeaconRoute = BeaconRoute())

    @Resource(path = "osmand")
    data class OSMAnd(val path: BeaconRoute = BeaconRoute())
}

