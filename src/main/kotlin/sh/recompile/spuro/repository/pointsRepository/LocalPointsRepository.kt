package sh.recompile.spuro.repository.pointsRepository

import io.klogging.noCoLogger
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.postgresql.util.PSQLException
import sh.recompile.spuro.extensions.postgis.dateTimeToDateChar2
import sh.recompile.spuro.extensions.postgis.utils.dbTransactionBlocking
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.extensions.time.toPrettyString
import sh.recompile.spuro.model.dbModel.*
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData
import sh.recompile.spuro.model.extendedPointAdaptable.adaptToExtendedPoint
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class LocalPointsRepository(private val database: Database) : IPointsRepository {
    private val logger = noCoLogger<LocalPointsRepository>()

    override fun putPointStageable(extendedPointData: ExtendedPointData) {
        try {
            val user = dbTransactionBlocking(db = database) { UserEntity.findById(extendedPointData.userId) }
            if (user == null) throw PointsRepositoryException(message = "Unknown error")
            dbTransactionBlocking(db = database) {
                PointStagingEntity.new {
                    this.user = user
                    this.beacon = extendedPointData.beacon
                    this.coordinate = extendedPointData.coordinate
                    this.altitude = extendedPointData.altitude
                    this.speed = extendedPointData.speed
                    this.direction = extendedPointData.direction
                    this.accuracy = extendedPointData.accuracy
                    this.timestamp = extendedPointData.timestamp
                    this.batteryPercent = extendedPointData.batteryPercent
                    this.isCharging = extendedPointData.isCharging
                }
            }
        } catch (e: ExposedSQLException) {
            logger.debug(e)
            val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
            when (constraint) {
                "unique_points_staging__user_beacon_timestamp" -> throw UniqueBeaconTimestampException(extendedPointData.timestamp.toPrettyString(), extendedPointData.beacon)
                else -> throw e
            }
        } catch (e: Exception) {
            logger.error(e)
            throw PointsRepositoryException(message = "Unknown error")
        }
    }

    override fun putPointStageable(extendedPointDataList: List<ExtendedPointData>): Result<Unit> {
        try {
            dbTransactionBlocking(db = database) {
                val insertResponse = PointsStagingTable.batchInsert(
                    data = extendedPointDataList,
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

    override fun getRawPointsInTimeRange(
        userId: Uuid,
        timeRange: TimeRange,
        page: Int,
        pageSize: Int
    ): List<ExtendedPointData> {
        return dbTransactionBlocking(db = database, readOnly = true) {
            val dbDate = dateTimeToDateChar2(PointsStagingTable.timestamp).alias("std_date")

//            TODO Add results from [PointsTable]
//            !!!   Implement pagination
            val pointsStagingList = PointsStagingTable
                .selectAll()
                .where { (PointsStagingTable.userId eq userId) and (PointsStagingTable.timestamp greaterEq timeRange.startTimestamp) and (PointsStagingTable.timestamp less timeRange.endTimestamp) }
                .sortedBy { it[PointsStagingTable.timestamp] }
                .map { PointStagingEntity.wrapRow(it) }
                .adaptToExtendedPoint(userId = userId)

            val pointsList = PointsTable
                .selectAll()
                .where { (PointsTable.userId eq userId) and (PointsTable.timestamp greaterEq timeRange.startTimestamp) and (PointsTable.timestamp less timeRange.endTimestamp) }
                .sortedBy { it[PointsTable.timestamp] }
                .map { PointEntity.wrapRow(it) }
                .adaptToExtendedPoint(userId)

            return@dbTransactionBlocking (pointsList + pointsStagingList).sortedBy { it.timestamp }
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

