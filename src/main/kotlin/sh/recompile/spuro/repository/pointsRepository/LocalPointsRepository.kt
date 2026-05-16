package sh.recompile.spuro.repository.pointsRepository

import io.klogging.noCoLogger
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.alias
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.postgresql.util.PSQLException
import sh.recompile.spuro.extensions.postgis.utils.dbTransactionBlocking
import sh.recompile.spuro.model.rawPointAdaptable.RawPointData
import sh.recompile.spuro.model.dbModel.RawPointEntity
import sh.recompile.spuro.model.dbModel.RawPointsTable
import sh.recompile.spuro.model.dbModel.UserEntity
import sh.recompile.spuro.extensions.postgis.dateTimeToDateChar2
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.extensions.time.toPrettyString
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class LocalPointsRepository(private val database: Database) : IPointsRepository {
    private val logger = noCoLogger<LocalPointsRepository>()

    override fun putPointStageable(rawPointData: RawPointData) {
        try {
            val user = dbTransactionBlocking(db = database) { UserEntity.findById(rawPointData.userId) }
            if (user == null) throw PointsRepositoryException(message = "Unknown error")
            dbTransactionBlocking(db = database) {
                RawPointEntity.new {
                    this.user = user
                    this.beacon = rawPointData.beacon
                    this.coordinate = rawPointData.coordinate
                    this.altitude = rawPointData.altitude
                    this.speed = rawPointData.speed
                    this.direction = rawPointData.direction
                    this.accuracy = rawPointData.accuracy
                    this.timestamp = rawPointData.timestamp
                    this.batteryPercent = rawPointData.batteryPercent
                    this.isCharging = rawPointData.isCharging
                }
            }
        } catch (e: ExposedSQLException) {
            logger.debug(e)
            val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
            when (constraint) {
                "unique_points_staging__user_beacon_timestamp" -> throw UniqueBeaconTimestampException(rawPointData.timestamp.toPrettyString(), rawPointData.beacon)
                else -> throw e
            }
        } catch (e: Exception) {
            logger.error(e)
            throw PointsRepositoryException(message = "Unknown error")
        }
    }

    override fun putPointStageable(rawPointDataList: List<RawPointData>): Result<Unit> {
        try {
            dbTransactionBlocking(db = database) {
                val insertResponse = RawPointsTable.batchInsert(
                    data = rawPointDataList,
                    ignore = true,
                    shouldReturnGeneratedValues = false
                ) { row ->
                    this[RawPointsTable.userId] = row.userId
                    this[RawPointsTable.beacon] = row.beacon
                    this[RawPointsTable.coordinate] = row.coordinate
                    this[RawPointsTable.altitude] = row.altitude
                    this[RawPointsTable.speed] = row.speed
                    this[RawPointsTable.direction] = row.direction
                    this[RawPointsTable.accuracy] = row.accuracy
                    this[RawPointsTable.timestamp] = row.timestamp
                    this[RawPointsTable.batteryPercent] = row.batteryPercent
                    this[RawPointsTable.isCharging] = row.isCharging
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
                val dbDate = dateTimeToDateChar2(RawPointsTable.timestamp).alias("std_date")

                val dataPointCountMap = RawPointsTable
                    .select(dbDate, RawPointsTable.id.count())
                    .where { RawPointsTable.userId eq userId }
                    .groupBy(dbDate)
                    .associate { resultRow ->
                        val date = LocalDate.parse(resultRow[dateTimeToDateChar2(RawPointsTable.timestamp)]!!)
                        Pair(date, resultRow[RawPointsTable.id.count()])
                    }

                return@dbTransactionBlocking dataPointCountMap
            }
        } catch (e: Exception) {
            logger.error(e)
            throw PointsRepositoryException(message = "Unknown error")
        }
    }

    override fun getRawPointsInTimeRange(userId: Uuid, timeRange: TimeRange): Map<String?, List<RawPointEntity>> {
        return dbTransactionBlocking(db = database, readOnly = true) {
            val dbDate = dateTimeToDateChar2(RawPointsTable.timestamp).alias("std_date")

            val beaconPointsList = RawPointsTable
                .selectAll()
                .where { (RawPointsTable.userId eq userId) and (RawPointsTable.timestamp greaterEq timeRange.startTimestamp) and (RawPointsTable.timestamp less timeRange.endTimestamp) }
                .sortedBy { it[RawPointsTable.timestamp] }
                .map { RawPointEntity.wrapRow(it) }
                .groupBy { it.beacon }

            return@dbTransactionBlocking beaconPointsList
        }
    }

    override fun getLatestPointsPerBeacon(userId: Uuid): List<RawPointEntity> {
        return dbTransactionBlocking(db = database, readOnly = true) {

            val points = RawPointsTable
                .selectAll()
                .withDistinctOn(RawPointsTable.beacon)
                .orderBy(RawPointsTable.beacon)
                .orderBy(RawPointsTable.timestamp, SortOrder.DESC)
                .map { RawPointEntity.wrapRow(it) }


            return@dbTransactionBlocking points
        }
    }
}

