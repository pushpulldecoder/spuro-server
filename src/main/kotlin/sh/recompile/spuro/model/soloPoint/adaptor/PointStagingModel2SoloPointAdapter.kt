package sh.recompile.spuro.model.soloPoint.adaptor

import sh.recompile.spuro.database.model.PointStagingModel
import sh.recompile.spuro.model.soloPoint.SoloPoint
import sh.recompile.spuro.model.soloPoint.SoloPointAdapter
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class PointStagingModel2SoloPointAdapter(
    private val pointStagingModel: PointStagingModel,
) : SoloPointAdapter {
    override fun adapt() = SoloPoint(
        id = pointStagingModel.id,
        userId = pointStagingModel.userId,
        coordinate = pointStagingModel.coordinate,
        timestamp = pointStagingModel.timestamp,
        altitude = pointStagingModel.altitude,
        speed = pointStagingModel.speed,
        direction = pointStagingModel.direction,
        accuracy = pointStagingModel.accuracy,
        beacon = pointStagingModel.beacon,
        batteryPercent = pointStagingModel.batteryPercent,
        isCharging = pointStagingModel.isCharging,
    )
}



