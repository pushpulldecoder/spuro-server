package sh.recompile.spuro.manager

import kotlinx.datetime.LocalDate
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.model.pointStageable.PointStageable
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.model.gpxModel.Gpx
import sh.recompile.spuro.model.gpxModel.WayPointType
import sh.recompile.spuro.model.gpxModel.buildDegreesType
import sh.recompile.spuro.model.gpxModel.buildGpx
import sh.recompile.spuro.model.gpxModel.buildLatitudeType
import sh.recompile.spuro.model.gpxModel.buildLongitudeType
import sh.recompile.spuro.model.gpxModel.buildTrack
import sh.recompile.spuro.model.gpxModel.buildTrackSegmentType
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

    fun putPointStageable(pointStageable: PointStageable) {
        pointsRepository.putPointStageable(pointStageable)
    }

    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long> {
        return pointsRepository.getPointsCountByDate(userId, startTimestamp, endTimestamp)
    }

    fun getRawPointsInTimeRange(userId: Uuid, timeRange: TimeRange): Gpx? {
        val beaconPoints = pointsRepository.getRawPointsInTimeRange(userId, timeRange).toList()
        if (beaconPoints.isEmpty()) return null
        return buildGpx {
            creator = "Spuro"
            beaconPoints.forEachIndexed { index, (beacon, points) ->
                +buildTrack {
                    this.source = beacon
                    this.trackNumber = index

                    +buildTrackSegmentType {

                        this.addTrackPointsCountExtension(points.size)

                        points.forEach { pointStagingEntity ->

                            +buildWayPointType {
                                addIdExtension(pointStagingEntity.id.value)
                                latitude = buildLatitudeType { value = pointStagingEntity.coordinate.y }
                                longitude = buildLongitudeType { value = pointStagingEntity.coordinate.x }
                                elevation = pointStagingEntity.altitude?.toDouble()
                                magneticVariation = pointStagingEntity.direction?.toDouble()?.let { buildDegreesType { value = it } }
                                time = pointStagingEntity.timestamp
                                pointStagingEntity.speed?.toDouble()?.let { addSpeedExtension(it) }
                                pointStagingEntity.accuracy?.toDouble()?.let { addAccuracyExtension(it) }
                                pointStagingEntity.batteryPercent?.toDouble()?.let { addBatteryExtension(it) }
                                pointStagingEntity.isCharging?.let { addIsChargingExtension(it) }
                            }
                        }
                    }
                }
            }
        }
    }

    fun getLatestLocationPerBeacon(userId: Uuid): List<WayPointType> {
        val pointsList = pointsRepository.getLatestPointsPerBeacon(userId)

        return pointsList.map { pointStagingEntity ->
            buildWayPointType {
                addIdExtension(pointStagingEntity.id.value)
                latitude = buildLatitudeType { value = pointStagingEntity.coordinate.y }
                longitude = buildLongitudeType { value = pointStagingEntity.coordinate.x }
                elevation = pointStagingEntity.altitude?.toDouble()
                magneticVariation = pointStagingEntity.direction?.toDouble()?.let { buildDegreesType { value = it } }
                time = pointStagingEntity.timestamp
                pointStagingEntity.speed?.toDouble()?.let { addSpeedExtension(it) }
                pointStagingEntity.accuracy?.toDouble()?.let { addAccuracyExtension(it) }
                pointStagingEntity.batteryPercent?.toDouble()?.let { addBatteryExtension(it) }
                pointStagingEntity.isCharging?.let { addIsChargingExtension(it) }
                source = pointStagingEntity.beacon
            }
        }
    }
}
