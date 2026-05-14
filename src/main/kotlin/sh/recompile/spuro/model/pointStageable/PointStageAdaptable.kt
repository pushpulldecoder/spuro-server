package sh.recompile.spuro.model.pointStageable

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface PointStageAdaptable {
    @OptIn(ExperimentalUuidApi::class)
    fun adapt(userId: Uuid): Result<PointStageable>
}