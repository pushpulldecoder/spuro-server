package sh.recompile.spuro.model.rawPointAdaptable

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface RawPointAdaptable {
    @OptIn(ExperimentalUuidApi::class)
    fun adapt(userId: Uuid): Result<RawPointData>
}