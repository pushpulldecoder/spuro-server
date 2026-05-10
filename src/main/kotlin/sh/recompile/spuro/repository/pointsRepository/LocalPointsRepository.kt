package sh.recompile.spuro.repository.pointsRepository

import io.klogging.noCoLogger
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.ColumnSet
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.StdOutSqlLogger
import org.jetbrains.exposed.v1.core.alias
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.innerJoin
import org.jetbrains.exposed.v1.core.joinQuery
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.max
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.postgresql.util.PSQLException
import sh.recompile.spuro.dataStructure.table.dbTransactionBlocking
import sh.recompile.spuro.database.model.PointStageable
import sh.recompile.spuro.database.table.PointStagingEntity
import sh.recompile.spuro.database.table.PointsStagingTable
import sh.recompile.spuro.database.table.UserEntity
import sh.recompile.spuro.database.table.UsersTable
import sh.recompile.spuro.extensions.postgis.dateTimeToDateChar2
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.extensions.time.toPrettyString
import sh.recompile.spuro.structure.gpx.WayPointType
import java.time.OffsetDateTime
import kotlin.time.measureTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class LocalPointsRepository(private val database: Database) : IPointsRepository {
    private val logger = noCoLogger<LocalPointsRepository>()

    override fun putPointStageable(pointStageable: PointStageable) {
        try {
            val user = dbTransactionBlocking(db = database) { UserEntity.findById(pointStageable.userId) }
            if (user == null) throw PointsRepositoryException(message = "Unknown error")
            dbTransactionBlocking(db = database) {
                PointStagingEntity.new {
                    this.user = user
                    this.beacon = pointStageable.beacon
                    this.coordinate = pointStageable.coordinate
                    this.altitude = pointStageable.altitude
                    this.speed = pointStageable.speed
                    this.direction = pointStageable.direction
                    this.accuracy = pointStageable.accuracy
                    this.timestamp = pointStageable.timestamp
                    this.batteryPercent = pointStageable.batteryPercent
                    this.isCharging = pointStageable.isCharging
                }
            }
        } catch (e: ExposedSQLException) {
            logger.debug(e)
            val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
            when (constraint) {
                "unique_points_staging__user_beacon_timestamp" -> throw UniqueBeaconTimestampException(pointStageable.timestamp.toPrettyString(), pointStageable.beacon)
                else -> throw e
            }
        } catch (e: Exception) {
            logger.error(e)
            throw PointsRepositoryException(message = "Unknown error")
        }
    }

    override fun putPointStageable(pointStageableList: List<PointStageable>): Result<Unit> {
        try {
            dbTransactionBlocking(db = database) {
                val insertResponse = PointsStagingTable.batchInsert(
                    data = pointStageableList,
                    ignore = true,
                    shouldReturnGeneratedValues = false
                ) { row ->
                    this[PointsStagingTable.userId] = row.userId
                    this[PointsStagingTable.beacon] = row.beacon
                    this[PointsStagingTable.coordinate] = row.coordinate
                    this[PointsStagingTable.altitude] = row.altitude
                    this[PointsStagingTable.speed] = row.speed
                    this[PointsStagingTable.direction] = row.direction
                    this[PointsStagingTable.accuracy] = row.accuracy
                    this[PointsStagingTable.timestamp] = row.timestamp
                    this[PointsStagingTable.batteryPercent] = row.batteryPercent
                    this[PointsStagingTable.isCharging] = row.isCharging
                }
            }
            return Result.success(Unit)
        } catch (e: Exception) {
            logger.error(e)
            return Result.failure(e)
        }
    }

    override fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long> {
//        ***   Adjust by timezone
        try {
            return dbTransactionBlocking(db = database) {
                val dbDate = dateTimeToDateChar2(PointsStagingTable.timestamp).alias("std_date")

                val dataPointCountMap = PointsStagingTable
                    .select(dbDate, PointsStagingTable.id.count())
                    .where { PointsStagingTable.userId eq userId }
                    .groupBy(dbDate)
                    .associate { resultRow ->
                        val date = LocalDate.parse(resultRow[dateTimeToDateChar2(PointsStagingTable.timestamp)]!!)
                        Pair(date, resultRow[PointsStagingTable.id.count()])
                    }

                return@dbTransactionBlocking dataPointCountMap
            }
        } catch (e: Exception) {
            logger.error(e)
            throw PointsRepositoryException(message = "Unknown error")
        }
    }

    override fun getRawPointsInTimeRange(userId: Uuid, timeRange: TimeRange): Map<String?, List<PointStagingEntity>> {
        return dbTransactionBlocking(db = database, readOnly = true) {
            val dbDate = dateTimeToDateChar2(PointsStagingTable.timestamp).alias("std_date")

            val beaconPointsList = PointsStagingTable
                .selectAll()
                .where { (PointsStagingTable.userId eq userId) and (PointsStagingTable.timestamp greaterEq timeRange.startTimestamp) and (PointsStagingTable.timestamp less timeRange.endTimestamp) }
                .sortedBy { it[PointsStagingTable.timestamp] }
                .map { PointStagingEntity.wrapRow(it) }
                .groupBy { it.beacon }

            return@dbTransactionBlocking beaconPointsList
        }
    }

    override fun getLatestPointsPerBeacon(userId: Uuid): List<PointStagingEntity> {
        return dbTransactionBlocking(db = database, readOnly = true) {

            val points = PointsStagingTable
                .selectAll()
                .withDistinctOn(PointsStagingTable.beacon)
                .orderBy(PointsStagingTable.beacon)
                .orderBy(PointsStagingTable.timestamp, SortOrder.DESC)
                .map { PointStagingEntity.wrapRow(it) }


            return@dbTransactionBlocking points
        }
    }
}

