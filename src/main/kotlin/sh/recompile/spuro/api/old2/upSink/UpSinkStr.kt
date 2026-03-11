package sh.recompile.spuro.api.old2.upSink

import io.ktor.resources.*
import sh.recompile.spuro.api.old2.ApiV1Utils


@Resource(path = "${ApiV1Utils.BASE_PATH}/upsink")
class UpSinkStr() {
    @Resource(path = "spuro")
    class Spuro(val parent: UpSinkStr = UpSinkStr())

    @Resource(path = "gpslogger")
    class GpsLogger(val parent: UpSinkStr = UpSinkStr())

    @Resource(path = "owntrack")
    class OwnTrack(val parent: UpSinkStr = UpSinkStr())

    @Resource(path = "osmand")
    class OsmAnd(val parent: UpSinkStr = UpSinkStr())
}
