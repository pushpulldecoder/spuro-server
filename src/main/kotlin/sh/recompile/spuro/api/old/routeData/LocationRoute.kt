package sh.recompile.spuro.api.old.routeData

import io.ktor.resources.Resource


@Resource(path = "api/old/location")
class LocationRoute() {
    @Resource(path = "24hours")
    class LocationData24Hours(val parent: LocationRoute = LocationRoute())

    @Resource(path = "dataBetweenTime")
    class LocationDataBetweenTime(val parent: LocationRoute = LocationRoute(), val startTimestamp: String, val endTimestamp: String)

    @Resource(path = "latest-location")
    class LatestLocation(val parent: LocationRoute = LocationRoute())

    @Resource(path = "count-location-data")
    class CountLocationDataPoint(val parent: LocationRoute = LocationRoute(), val startTimestamp: String, val endTimestamp: String)
}
