package sh.recompile.spuro.database.model

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import sh.recompile.spuro.database.postgis.stPoint.polygon
import sh.recompile.spuro.database.postgis.stPoint.stPoint
import sh.recompile.spuro.model.coordinate.Coordinate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


/**
 * Point of interest
 */
object POIsTable : LongIdTable(
    name = "spuro_pois",
    columnName = "id",
) {
    @OptIn(ExperimentalUuidApi::class)
    val userId = reference(name = "user_id", foreign = UsersTable, onDelete = ReferenceOption.CASCADE)

    val geofence = polygon("geofence")

    val name = varchar(name = "name", length = 2048)

    val center: Column<net.postgis.jdbc.geometry.Point> = stPoint(name = "center", srid = 4326)

    val magnetize = bool("magnetize")
}

class POIEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<POIEntity>(POIsTable)

    @OptIn(ExperimentalUuidApi::class)
    var user by UserEntity referencedOn POIsTable.userId

    var geofence by POIsTable.geofence
    var name by POIsTable.name
    var center by POIsTable.center
    var magnetize by POIsTable.magnetize
}

@OptIn(ExperimentalUuidApi::class)
@Serializable
sealed class POIModel {

    abstract val name: String
    abstract val center: Coordinate
    abstract val geofence: List<Coordinate>
    abstract val magnetize: Boolean

    data class New(
        override val name: String,
        override val center: Coordinate,
        override val geofence: List<Coordinate>,
        override val magnetize: Boolean,
    ) : POIModel()

    data class Stored(
        val id: Long,
        val userId: Uuid,
        override val name: String,
        override val center: Coordinate,
        override val geofence: List<Coordinate>,
        override val magnetize: Boolean
    ) : POIModel()

    companion object {
        context(jdbcTransaction: JdbcTransaction)
        fun fromResultRow(resultRow: ResultRow, userId: Uuid): POIModel {
            val geofencePolygon = resultRow[POIsTable.geofence]
            val pointCount = geofencePolygon.numPoints()
            val points = (0 until pointCount).map { Coordinate(geofencePolygon.getPoint(it)) }
            return POIModel.Stored(
                id = resultRow[POIsTable.id].value,
                userId = userId,
                name = resultRow[POIsTable.name],
                center = Coordinate(0.0, 0.0),
                geofence = points,
                magnetize = resultRow[POIsTable.magnetize],
            )
        }
    }
}
