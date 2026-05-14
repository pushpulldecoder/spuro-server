package sh.recompile.spuro.model.dbModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import sh.recompile.spuro.model.locationModel.Coordinate
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.extensions.postgis.pointData
import java.time.OffsetDateTime
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
object PointsTable : LongIdTable(
    name = "spuro_points",
    columnName = "id"
) {
    @OptIn(ExperimentalUuidApi::class)
    val userId = reference(name = "user_id", foreign = UsersTable, onDelete = ReferenceOption.CASCADE)

    val coordinate: Column<PointData> = pointData(name = "coordinate", srid = 4326)
    val altitude: Column<Float?> = float(name = "altitude").nullable()
    val accuracy: Column<Float?> = float(name = "accuracy").nullable()

    @OptIn(ExperimentalTime::class)
    val timestamp = timestampWithTimeZone(name = "timestamp")

    val speed: Column<Float?> = float(name = "speed").nullable()
    val direction: Column<Float?> = float(name = "direction").nullable()

    val beacon: Column<String?> = varchar(name = "beacon", length = 1024).nullable()

    init {
        uniqueIndex(userId, beacon, timestamp)
    }
}

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class SpaceTimeData(
    val userId: Uuid,
    val coordinate: PointData,
    val altitude: Float?,
    val accuracy: Float?,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val timestamp: OffsetDateTime,
    val speed: Float?,
    val direction: Float?,
    val provider: String?,
    val device: String?
) {
    constructor(resultRow: ResultRow) : this(
        userId = resultRow[PointsTable.userId].value,
        coordinate = resultRow[PointsTable.coordinate],
        altitude = resultRow[PointsTable.altitude],
        accuracy = resultRow[PointsTable.accuracy],
        timestamp = resultRow[PointsTable.timestamp],
        speed = resultRow[PointsTable.speed],
        direction = resultRow[PointsTable.direction],
        provider = "",
        device = "",
    )

    fun toLocationStagingData() = LocationStagingData(
        id = 0,
        userId = userId,
        provider = provider,
        device = device,
        latitude = coordinate.x,
        longitude = coordinate.y,
        altitude = altitude,
        speed = speed,
        direction = direction,
        accuracy = accuracy,
        timestamp = timestamp,
        batteryPercent = null,
        isCharging = null,
    )
}

@Serializable
data class STPoint(
    @SerialName(value = "coordinate")
    val coordinate: Coordinate,
    @SerialName(value = "altitude")
    val altitude: Float? = null,
    @SerialName(value = "accuracy")
    val accuracy: Float? = null,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val timestamp: OffsetDateTime,
    @SerialName(value = "speed")
    val speed: Float? = null,
    @SerialName(value = "direction")
    val direction: Float? = null,
) {
    constructor(spaceTimeData: SpaceTimeData) : this(
        coordinate = Coordinate(latitude = spaceTimeData.coordinate.y, longitude = spaceTimeData.coordinate.x),
        altitude = spaceTimeData.altitude,
        accuracy = spaceTimeData.accuracy,
        timestamp = spaceTimeData.timestamp,
        speed = spaceTimeData.speed,
        direction = spaceTimeData.direction,
    )
}

