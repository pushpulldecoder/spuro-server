package sh.recompile.spuro.database.model

import kotlinx.serialization.Serializable


@Serializable
sealed class ResourcePermission {

    abstract val id: Int

    object AllRoute : ResourcePermission() {
        override val id: Int = 0
    }

    sealed class UserRoute : ResourcePermission() {

        object PingGet : UserRoute() {
            override val id: Int = 1
        }

        object ProfileGet : UserRoute() {
            override val id: Int = 2
        }

        object AvatarPost : UserRoute() {
            override val id: Int = 3
        }
    }

    sealed class BeaconRoute : ResourcePermission() {
        object GpsLoggerPost : PointsRoute() {
            override val id: Int = 4
        }
    }

    sealed class PointsRoute : ResourcePermission() {
        object Raw : PointsRoute() {
            override val id: Int = 5
        }

        object PointsRouteCountDateGet : PointsRoute() {
            override val id: Int = 6
        }

        object PointsRouteLive: PointsRoute() {
            override val id: Int = 7
        }
    }

    sealed class ImporterResource : ResourcePermission() {
        object GpsLoggerGpx: ImporterResource() {
            override val id: Int = 8
        }
    }
}

val ResourcePermissionIdMap = mutableMapOf(
    0 to ResourcePermission.AllRoute,
    1 to ResourcePermission.UserRoute.PingGet,
    2 to ResourcePermission.UserRoute.ProfileGet,
    3 to ResourcePermission.UserRoute.AvatarPost,
    4 to ResourcePermission.BeaconRoute.GpsLoggerPost,
    5 to ResourcePermission.PointsRoute.Raw,
    6 to ResourcePermission.PointsRoute.PointsRouteCountDateGet
)
