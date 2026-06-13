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
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointAdaptable
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData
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
class PointEntity(id: EntityID<Long>) : LongEntity(id), ExtendedPointAdaptable {
    companion object : LongEntityClass<PointStagingEntity>(PointsStagingTable)

    var user by UserEntity referencedOn PointsStagingTable.userId

    var timestamp by PointsStagingTable.timestamp
    var coordinate by PointsStagingTable.coordinate

    var altitude by PointsStagingTable.altitude

    var speed by PointsStagingTable.speed
    var direction by PointsStagingTable.direction

    var accuracy by PointsStagingTable.accuracy

    var beacon by PointsStagingTable.beacon

    override fun adaptToExtendedPoint(userId: Uuid): Result<ExtendedPointData> {
        val extendedPointData = ExtendedPointData(
            userId = userId,
            timestamp = timestamp,
            coordinate = coordinate,
            altitude = altitude,
            speed = speed,
            direction = direction,
            accuracy = accuracy,
            beacon = beacon,
            batteryPercent = null,
            isCharging = null
        )
        return Result.success(extendedPointData)
    }
}
