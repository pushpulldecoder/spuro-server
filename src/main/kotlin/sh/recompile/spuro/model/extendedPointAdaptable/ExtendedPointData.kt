package sh.recompile.spuro.model.extendedPointAdaptable

import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Unprocessed raw point
 */
@OptIn(ExperimentalUuidApi::class)
@Serializable
data class ExtendedPointData(
    val userId: Uuid,
    val coordinate: PointData,
    @Serializable(with = OffsetDateTimeSerializer::class) val timestamp: OffsetDateTime,
    val altitude: Float?,
    val speed: Float?,
    val direction: Float?,
    val accuracy: Float?,
    val beacon: String?,
    val batteryPercent: Float?,
    val isCharging: Boolean?,
)