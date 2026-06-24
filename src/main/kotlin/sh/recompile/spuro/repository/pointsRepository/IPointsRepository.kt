package sh.recompile.spuro.repository.pointsRepository

import kotlinx.datetime.LocalDate
import sh.recompile.spuro.database.model.PointStagingEntity
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.model.ingestable.IngestablePoint
import sh.recompile.spuro.model.soloPoint.SoloPoint
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IPointsRepository {
    fun stagePoint(ingestablePoint: IngestablePoint)
    fun putPointStageable(ingestablePointList: List<IngestablePoint>): Result<Unit>
    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long>
    fun getRawPointsInTimeRange(
        userId: Uuid,
        timeRange: TimeRange,
        page: Int,
        pageSize: Int,
    ): List<SoloPoint>
    fun getLatestPointsPerBeacon(userId: Uuid): List<PointStagingEntity>
}
