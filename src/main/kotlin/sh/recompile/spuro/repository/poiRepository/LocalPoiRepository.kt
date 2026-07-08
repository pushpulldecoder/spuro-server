package sh.recompile.spuro.repository.poiRepository

import net.postgis.jdbc.geometry.Polygon
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import sh.recompile.spuro.database.model.POIModel
import sh.recompile.spuro.database.model.POIsTable
import sh.recompile.spuro.database.utils.dbTransactionBlocking
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


class LocalPoiRepository(private val database: Database) : IPoiRepository {

    @OptIn(ExperimentalUuidApi::class)
    override fun putPOI(userId: Uuid, poiModel: POIModel.New): Long {
        return dbTransactionBlocking(db = database) {
            val polygonParam = poiModel.geofence.map { it.toPoint() }.joinToString(",") { "${it.x} ${it.y}" }
            val id = POIsTable.insertAndGetId {
                it[this.userId] = userId
                it[this.geofence] = Polygon("((${polygonParam}))")
                it[this.name] = poiModel.name
                it[this.center] = poiModel.center.toPoint()
                it[this.magnetize] = poiModel.magnetize
            }
            return@dbTransactionBlocking id.value
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun getAllPOI(userId: Uuid): List<POIModel> {
        return dbTransactionBlocking(db = database) {
            POIsTable
                .selectAll()
                .where { (POIsTable.userId eq userId) }
                .map { POIModel.fromResultRow(it, userId) }
        }
    }
}