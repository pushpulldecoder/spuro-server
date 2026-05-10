package sh.recompile.spuro.dataStructure.model.point.pointStageAdaptable

import sh.recompile.spuro.database.model.PointStageable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface PointStageAdaptable {
    @OptIn(ExperimentalUuidApi::class)
    fun adapt(userId: Uuid): Result<PointStageable>
}