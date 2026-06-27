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


@OptIn(ExperimentalUuidApi::class)
object PointsTable : LongIdTable(
    name = "spuro_points",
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

    init {
        uniqueIndex(userId, timestamp)
    }
}

@OptIn(ExperimentalUuidApi::class)
class PointEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<PointStagingEntity>(PointsStagingTable)

    var user by UserEntity referencedOn PointsStagingTable.userId

    var timestamp by PointsStagingTable.timestamp
    var coordinate by PointsStagingTable.coordinate

    var altitude by PointsStagingTable.altitude

    var speed by PointsStagingTable.speed
    var direction by PointsStagingTable.direction

    var accuracy by PointsStagingTable.accuracy

    var beacon by PointsStagingTable.beacon
}

@OptIn(ExperimentalUuidApi::class)
data class PointModel(
    val id: Long,
    val userId: Uuid,
    val timestamp: OffsetDateTime,
    val coordinate: Coordinate,
    val altitude: Float?,
    val speed: Float?,
    val direction: Float?,
    val accuracy: Float?,
    val beacon: String?
) {
    companion object {
        context(jdbcTransaction: JdbcTransaction)
        fun fromResultRow(resultRow: ResultRow, userId: Uuid): PointModel {
            return with(jdbcTransaction) {
                PointModel(
                    id = resultRow[PointsTable.id].value,
                    userId = userId,
                    timestamp = resultRow[PointsTable.timestamp],
                    coordinate = resultRow[PointsTable.coordinate].let { Coordinate(it.y, it.x) },
                    altitude = resultRow[PointsTable.altitude],
                    speed = resultRow[PointsTable.speed],
                    direction = resultRow[PointsTable.direction],
                    accuracy = resultRow[PointsTable.accuracy],
                    beacon = resultRow[PointsTable.beacon],
                )
            }
        }
    }
}
