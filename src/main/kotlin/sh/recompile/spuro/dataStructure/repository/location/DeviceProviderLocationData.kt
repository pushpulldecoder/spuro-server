package sh.recompile.spuro.dataStructure.repository.location

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.database.table.STPoint


@Serializable
data class DeviceProviderLocationData(
    @SerialName(value = "device")
    val device: String? = null,
    @SerialName(value = "provider")
    val provider: String? = null,
    @SerialName(value = "points_count")
    val pointsCount: Int,
    @SerialName(value = "points")
    val points: List<STPoint> = emptyList()
)

