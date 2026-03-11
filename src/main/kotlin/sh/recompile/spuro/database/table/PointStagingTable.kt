package sh.recompile.spuro.database.table

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.extensions.postgis.pointData
import java.time.OffsetDateTime
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
object PointsStagingTable : LongIdTable(
    name = "spuro_points_staging",
    columnName = "id"
) {
    //    val userId = uuid(name = "user_id").references(ref = UserTable.id, onDelete = ReferenceOption.CASCADE)
    @OptIn(ExperimentalUuidApi::class)
    val userId = reference(name = "user_id", foreign = UsersTable, onDelete = ReferenceOption.CASCADE)

    val beacon: Column<String?> = varchar(name = "beacon", length = 1024).nullable()

    val coordinate: Column<PointData> = pointData(name = "coordinate", srid = 4326)
    val altitude: Column<Float?> = float(name = "altitude").nullable()

    val speed: Column<Float?> = float(name = "speed").nullable()
    val direction: Column<Float?> = float(name = "direction").nullable()

    val accuracy: Column<Float?> = float(name = "accuracy").nullable()

    @OptIn(ExperimentalTime::class)
    val timestamp = timestampWithTimeZone(name = "timestamp")

    val batteryPercent: Column<Float?> = float(name = "battery").nullable()
    val isCharging: Column<Boolean?> = bool(name = "is_charging").nullable()

    init {
        uniqueIndex(userId, beacon, timestamp)
    }
}

@OptIn(ExperimentalUuidApi::class)
class PointStagingEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object: LongEntityClass<PointStagingEntity>(PointsStagingTable)

    var user by UserEntity referencedOn PointsStagingTable.userId
    var beacon by PointsStagingTable.beacon

    var coordinate by PointsStagingTable.coordinate
    var altitude by PointsStagingTable.altitude

    var speed by PointsStagingTable.speed
    var direction by PointsStagingTable.direction

    var accuracy by PointsStagingTable.accuracy

    var timestamp by PointsStagingTable.timestamp

    var batteryPercent by PointsStagingTable.batteryPercent
    var isCharging by PointsStagingTable.isCharging
}

@OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
@Serializable
data class LocationStagingData(
    val id: Long,
    val userId: Uuid,
    val provider: String?,
    val device: String? = null,
    val latitude: Double,
    val longitude: Double,
    val altitude: Float? = null,
    val speed: Float? = null,
    val direction: Float? = null,
    val accuracy: Float? = null,
    @Serializable(with = OffsetDateTimeSerializer::class) val timestamp: OffsetDateTime,
    val batteryPercent: Float? = null,
    val isCharging: Boolean? = null,
) {
    constructor(resultRow: ResultRow) : this(
        id = resultRow[PointsStagingTable.id].value,
        userId = resultRow[PointsStagingTable.userId].value,
        provider = "resultRow[PointsStagingTable.provider]",
        device = "resultRow[PointsStagingTable.device]",
        latitude = 0.0,
        longitude = 0.0,
        altitude = resultRow[PointsStagingTable.altitude],
        speed = resultRow[PointsStagingTable.speed],
        direction = resultRow[PointsStagingTable.direction],
        accuracy = resultRow[PointsStagingTable.accuracy],
        timestamp = resultRow[PointsStagingTable.timestamp],
        batteryPercent = resultRow[PointsStagingTable.batteryPercent],
        isCharging = resultRow[PointsStagingTable.isCharging],
    )

    fun toSpaceTimeData() = SpaceTimeData(
        userId = userId,
        coordinate = PointData(x = latitude, y = longitude),
        altitude = altitude,
        accuracy = accuracy,
        timestamp = timestamp,
        speed = speed,
        direction = direction,
        provider = provider,
        device = device,
    )
}