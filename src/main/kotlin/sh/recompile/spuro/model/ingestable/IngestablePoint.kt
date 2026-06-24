package sh.recompile.spuro.model.ingestable

import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import sh.recompile.spuro.model.coordinate.Coordinate
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


data class IngestablePoint @OptIn(ExperimentalUuidApi::class) constructor(
    val userId: Uuid,
    val coordinate: Coordinate,
    @Serializable(with = OffsetDateTimeSerializer::class) val timestamp: OffsetDateTime,
    val altitude: Float?,
    val speed: Float?,
    val direction: Float?,
    val accuracy: Float?,
    val beacon: String?,
    val batteryPercent: Float?,
    val isCharging: Boolean?,
)
