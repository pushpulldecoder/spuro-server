package sh.recompile.spuro.model.dbModel

import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import sh.recompile.spuro.extensions.postgis.PointData
import sh.recompile.spuro.extensions.postgis.pointData
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi


/**
 * Unprocessed raw points. Union of variables available from various sources. (GpsLogger)
 */
@OptIn(ExperimentalUuidApi::class)
object RawPointsTable : LongIdTable(
    name = "spuro_raw_points",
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
class RawPointEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object: LongEntityClass<RawPointEntity>(RawPointsTable)

    var user by UserEntity referencedOn RawPointsTable.userId
    var beacon by RawPointsTable.beacon

    var coordinate by RawPointsTable.coordinate
    var altitude by RawPointsTable.altitude

    var speed by RawPointsTable.speed
    var direction by RawPointsTable.direction

    var accuracy by RawPointsTable.accuracy

    var timestamp by RawPointsTable.timestamp

    var batteryPercent by RawPointsTable.batteryPercent
    var isCharging by RawPointsTable.isCharging
}
