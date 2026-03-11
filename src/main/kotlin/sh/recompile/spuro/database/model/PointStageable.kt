package sh.recompile.spuro.database.model

import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import sh.recompile.spuro.extensions.postgis.PointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Serializable
data class PointStageable (
    val userId: Uuid,
    val coordinate: PointData,
    @Serializable(with = OffsetDateTimeSerializer::class) val timestamp: OffsetDateTime,
    val altitude: Float?,
    val speed: Float?,
    val direction: Float?,
    val accuracy: Float?,
    val provider: String?,
    val device: String?,
    val batteryPercent: Float?,
    val isCharging: Boolean?,
)
