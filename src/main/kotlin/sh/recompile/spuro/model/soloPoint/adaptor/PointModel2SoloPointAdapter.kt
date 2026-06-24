package sh.recompile.spuro.model.soloPoint.adaptor

import sh.recompile.spuro.database.model.PointModel
import sh.recompile.spuro.model.soloPoint.SoloPoint
import sh.recompile.spuro.model.soloPoint.SoloPointAdapter
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class PointModel2SoloPointAdapter(
    private val pointModel: PointModel,
) : SoloPointAdapter {
    override fun adapt() = SoloPoint(
        id = pointModel.id,
        userId = pointModel.userId,
        coordinate = pointModel.coordinate,
        timestamp = pointModel.timestamp,
        altitude = pointModel.altitude,
        speed = pointModel.speed,
        direction = pointModel.direction,
        accuracy = pointModel.accuracy,
        beacon = pointModel.beacon,
        batteryPercent = null,
        isCharging = null,
    )
}
