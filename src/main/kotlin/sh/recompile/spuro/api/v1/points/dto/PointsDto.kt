package sh.recompile.spuro.api.v1.points.dto

import sh.recompile.spuro.model.dbModel.PointStagingEntity


data class PointsDto(
    val data: List<PointStagingEntity>,
)

