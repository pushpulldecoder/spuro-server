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
        uniqueIndex(userId, timestamp)
    }
}

@OptIn(ExperimentalUuidApi::class)
class PointStagingEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<PointStagingEntity>(PointsStagingTable)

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
