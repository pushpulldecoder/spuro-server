package sh.recompile.spuro.model.extendedPointAdaptable

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface ExtendedPointAdaptable {
    @OptIn(ExperimentalUuidApi::class)
    fun adaptToExtendedPoint(userId: Uuid): Result<ExtendedPointData>
}

@OptIn(ExperimentalUuidApi::class)
fun Collection<ExtendedPointAdaptable>.adaptToExtendedPoint(userId: Uuid): List<ExtendedPointData> = map { it.adaptToExtendedPoint(userId) }.mapNotNull { it.getOrNull() }