package sh.recompile.spuro.model.ingestable

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IngestablePointAdapter {
    fun adapt(userId: Uuid): Result<IngestablePoint>
}