package sh.recompile.spuro.database.model

import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.extensions.postgis.pointData
import sh.recompile.spuro.model.coordinate.Coordinate
import java.time.OffsetDateTime
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


/**
 * Unprocessed raw points. Union of variables available from various sources. (GpsLogger)
 */
@OptIn(ExperimentalUuidApi::class)
object PointsStagingTable : LongIdTable(
    name = "spuro_points_staging",
    columnName = "id"
) {
    //    val userId = uuid(name = "user_id").references(ref = UserTable.id, onDelete = ReferenceOption.CASCADE)
    @OptIn(ExperimentalUuidApi::class)
    val userId = reference(name = "user_id", foreign = UsersTable, onDelete = ReferenceOption.CASCADE)

    @OptIn(ExperimentalTime::class)
    val timestamp = timestampWithTimeZone(name = "timestamp")

    val coordinate: Column<PointData> = pointData(name = "coordinate", srid = 4326)

    val altitude: Column<Float?> = float(name = "altitude").nullable()

    val speed: Column<Float?> = float(name = "speed").nullable()
    val direction: Column<Float?> = float(name = "direction").nullable()

    val accuracy: Column<Float?> = float(name = "accuracy").nullable()

    val beacon: Column<String?> = varchar(name = "beacon", length = 1024).nullable()

    val batteryPercent: Column<Float?> = float(name = "battery").nullable()
    val isCharging: Column<Boolean?> = bool(name = "is_charging").nullable()

    init {
        uniqueIndex(userId, timestamp)
    }
}

@OptIn(ExperimentalUuidApi::class)
class PointStagingEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<PointStagingEntity>(PointsStagingTable)

    var user by UserEntity referencedOn PointsStagingTable.userId

    var timestamp by PointsStagingTable.timestamp
    var coordinate by PointsStagingTable.coordinate

    var altitude by PointsStagingTable.altitude

    var speed by PointsStagingTable.speed
    var direction by PointsStagingTable.direction

    var accuracy by PointsStagingTable.accuracy

    var beacon by PointsStagingTable.beacon

    var batteryPercent by PointsStagingTable.batteryPercent
    var isCharging by PointsStagingTable.isCharging
}

@OptIn(ExperimentalUuidApi::class)
data class PointStagingModel(
    val id: Long,
    val userId: Uuid,
    val timestamp: OffsetDateTime,
    val coordinate: Coordinate,
    val altitude: Float?,
    val speed: Float?,
    val direction: Float?,
    val accuracy: Float?,
    val beacon: String?,
    val batteryPercent: Float?,
    val isCharging: Boolean?,
) {
    companion object {
        context(jdbcTransaction: JdbcTransaction)
        fun fromResultRow(resultRow: ResultRow, userId: Uuid): PointStagingModel {
            return with(jdbcTransaction) {
                PointStagingModel(
                    id = resultRow[PointsStagingTable.id].value,
                    userId = userId,
                    timestamp = resultRow[PointsStagingTable.timestamp],
                    coordinate = resultRow[PointsStagingTable.coordinate].let { Coordinate(it.x, it.y) },
                    altitude = resultRow[PointsStagingTable.altitude],
                    speed = resultRow[PointsStagingTable.speed],
                    direction = resultRow[PointsStagingTable.direction],
                    accuracy = resultRow[PointsStagingTable.accuracy],
                    beacon = resultRow[PointsStagingTable.beacon],
                    batteryPercent = resultRow[PointsStagingTable.batteryPercent],
                    isCharging = resultRow[PointsStagingTable.isCharging],
                )
            }
        }
    }
}
