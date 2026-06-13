package sh.recompile.spuro.api.v1.resource.importer

import io.ktor.resources.*
import sh.recompile.spuro.api.v1.ApiV1Route


@Resource(path = "import")
class ImporterRoute(val path: ApiV1Route = ApiV1Route()) {
    @Resource(path = "gpslogger")
    data class GpsLoggerGpxImport(val path: ImporterRoute = ImporterRoute(), val beacon: String?)
}