package sh.recompile.spuro.repository.pointsRepository

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.postgresql.util.PSQLException
import sh.recompile.spuro.database.model.*
import sh.recompile.spuro.database.utils.dbTransactionBlocking
import sh.recompile.spuro.extensions.postgis.dateTimeToDateChar2
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.extensions.time.toPrettyString
import sh.recompile.spuro.model.ingestable.IngestablePoint
import sh.recompile.spuro.model.soloPoint.SoloPoint
import sh.recompile.spuro.model.soloPoint.adaptor.PointModel2SoloPointAdapter
import sh.recompile.spuro.model.soloPoint.adaptor.PointStagingModel2SoloPointAdapter
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class LocalPointsRepository(private val database: Database) : IPointsRepository {
    private val logger = noCoLogger<LocalPointsRepository>()

    override fun stagePoint(ingestablePoint: IngestablePoint) {
        try {
            val user = dbTransactionBlocking(db = database) { UserEntity.findById(ingestablePoint.userId) }
            if (user == null) throw PointsRepositoryException(message = "Unknown error")
            dbTransactionBlocking(db = database) {
                PointStagingEntity.new {
                    this.user = user
                    this.beacon = ingestablePoint.beacon
                    this.coordinate = ingestablePoint.coordinate.toPoint()
                    this.altitude = ingestablePoint.altitude
                    this.speed = ingestablePoint.speed
                    this.direction = ingestablePoint.direction
                    this.accuracy = ingestablePoint.accuracy
                    this.timestamp = ingestablePoint.timestamp
                    this.batteryPercent = ingestablePoint.batteryPercent
                    this.isCharging = ingestablePoint.isCharging
                }
            }
        } catch (e: ExposedSQLException) {
            logger.debug(e)
            val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
            when (constraint) {
                "unique_points_staging__user_beacon_timestamp" -> throw UniqueBeaconTimestampException(ingestablePoint.timestamp.toPrettyString(), ingestablePoint.beacon)
                else -> throw e
            }
        } catch (e: Exception) {
            logger.error(e)
            throw PointsRepositoryException(message = "Unknown error")
        }
    }

    override fun putPointStageable(ingestablePointList: List<IngestablePoint>): Result<Unit> {
        try {
            dbTransactionBlocking(db = database) {
                val insertResponse = PointsStagingTable.batchInsert(
                    data = ingestablePointList,
                    ignore = true,
                    shouldReturnGeneratedValues = false
                ) { row ->
                    this[PointsStagingTable.userId] = row.userId
                    this[PointsStagingTable.beacon] = row.beacon
                    this[PointsStagingTable.coordinate] = row.coordinate.toPoint()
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
    ): List<SoloPoint> {
        return dbTransactionBlocking(db = database, readOnly = true) {
            val dbDate = dateTimeToDateChar2(PointsStagingTable.timestamp).alias("std_date")

//            TODO Add results from [PointsTable]
//            !!!   Implement pagination
            val pointsStagingList = PointsStagingTable
                .selectAll()
                .where { (PointsStagingTable.userId eq userId) and (PointsStagingTable.timestamp greaterEq timeRange.startTimestamp) and (PointsStagingTable.timestamp less timeRange.endTimestamp) }
                .sortedBy { it[PointsStagingTable.timestamp] }
                .map { PointStagingModel.fromResultRow(it, userId) }
                .map { PointStagingModel2SoloPointAdapter(it).adapt() }

            val pointsList = PointsTable
                .selectAll()
                .where { (PointsTable.userId eq userId) and (PointsTable.timestamp greaterEq timeRange.startTimestamp) and (PointsTable.timestamp less timeRange.endTimestamp) }
                .sortedBy { it[PointsTable.timestamp] }
                .map { PointModel.fromResultRow(it, userId) }
                .map { PointModel2SoloPointAdapter(it).adapt() }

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

