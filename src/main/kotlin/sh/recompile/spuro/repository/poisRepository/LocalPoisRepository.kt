package sh.recompile.spuro.repository.poisRepository

import dev.zacsweers.metro.Inject
import net.postgis.jdbc.geometry.Polygon
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import sh.recompile.spuro.database.model.PoiModel
import sh.recompile.spuro.database.model.PoisTable
import sh.recompile.spuro.database.utils.dbTransactionBlocking
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Inject
class LocalPoisRepository(private val database: Database) : IPoisRepository {

    @OptIn(ExperimentalUuidApi::class)
    override fun putPoi(userId: Uuid, poiModel: PoiModel.New): Long {
        return dbTransactionBlocking(db = database) {
            val polygonParam = poiModel.geofence.map { it.toPoint() }.joinToString(",") { "${it.x} ${it.y}" }
            val id = PoisTable.insertAndGetId {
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
    override fun getAllPoi(userId: Uuid): List<PoiModel> {
        return dbTransactionBlocking(db = database) {
            PoisTable
                .selectAll()
                .where { (PoisTable.userId eq userId) }
                .map { PoiModel.fromResultRow(it, userId) }
        }
    }
}