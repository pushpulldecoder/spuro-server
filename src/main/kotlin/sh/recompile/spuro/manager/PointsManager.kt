package sh.recompile.spuro.manager

import kotlinx.datetime.LocalDate
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.api.v1.pagination.PageModel
import sh.recompile.spuro.api.v1.resource.points.model.EmptyPointsPageModel
import sh.recompile.spuro.api.v1.resource.points.model.PointsPageModel
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData
import sh.recompile.spuro.model.gpxModel.WayPointType
import sh.recompile.spuro.model.gpxModel.buildWayPointType
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.userRepository.IUserRepository
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class PointsManager : KoinComponent {
    val userRepository: IUserRepository by inject()
    val pointsRepository: IPointsRepository by inject()

    fun putPointUnprocessed(extendedPointData: ExtendedPointData) {
        pointsRepository.putPointStageable(extendedPointData)
    }

    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long> {
        return pointsRepository.getPointsCountByDate(userId, startTimestamp, endTimestamp)
    }

    fun getRawPointsInTimeRange(
        userId: Uuid,
        timeRange: TimeRange,
        page: Int,
        pageSize: Int,
    ): PointsPageModel {
        val beaconPoints = pointsRepository.getRawPointsInTimeRange(userId, timeRange, page = page, pageSize = pageSize)
        if (beaconPoints.isEmpty()) return EmptyPointsPageModel
        return PointsPageModel(
            data = beaconPoints,
            page = PageModel(page = 0, pageSize = beaconPoints.size, total = beaconPoints.size.toLong(), totalPages = 1),
        )
//        return buildGpx {
//            creator = "Spuro"
//            beaconPoints.forEachIndexed { index, (beacon, points) ->
//                +buildTrack {
//                    this.source = beacon
//                    this.trackNumber = index
//
//                    +buildTrackSegmentType {
//
//                        this.addTrackPointsCountExtension(points.size)
//
//                        points.forEach { rawPointEntity ->
//
//                            +buildWayPointType {
//                                addIdExtension(rawPointEntity.id.value)
//                                latitude = rawPointEntity.coordinate.y
//                                longitude = rawPointEntity.coordinate.x
//                                elevation = rawPointEntity.altitude?.toDouble()
//                                magneticVariation = rawPointEntity.direction?.toDouble()
//                                time = rawPointEntity.timestamp
//                                rawPointEntity.speed?.toDouble()?.let { addSpeedExtension(it) }
//                                rawPointEntity.accuracy?.toDouble()?.let { addAccuracyExtension(it) }
//                                rawPointEntity.batteryPercent?.toDouble()?.let { addBatteryExtension(it) }
//                                rawPointEntity.isCharging?.let { addIsChargingExtension(it) }
//                            }
//                        }
//                    }
//                }
//            }
//        }
    }

    fun getLatestLocationPerBeacon(userId: Uuid): List<WayPointType> {
        val pointsList = pointsRepository.getLatestPointsPerBeacon(userId)

        return pointsList.map { rawPointEntity ->
            buildWayPointType {
                addIdExtension(rawPointEntity.id.value)
                latitude = rawPointEntity.coordinate.y
                longitude = rawPointEntity.coordinate.x
                elevation = rawPointEntity.altitude?.toDouble()
                magneticVariation = rawPointEntity.direction?.toDouble()
                time = rawPointEntity.timestamp
                rawPointEntity.speed?.toDouble()?.let { addSpeedExtension(it) }
                rawPointEntity.accuracy?.toDouble()?.let { addAccuracyExtension(it) }
                rawPointEntity.batteryPercent?.toDouble()?.let { addBatteryExtension(it) }
                rawPointEntity.isCharging?.let { addIsChargingExtension(it) }
                source = rawPointEntity.beacon
            }
        }
    }
}
