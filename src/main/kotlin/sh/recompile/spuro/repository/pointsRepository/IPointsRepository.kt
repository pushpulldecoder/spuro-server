package sh.recompile.spuro.repository.pointsRepository

import kotlinx.datetime.LocalDate
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.model.dbModel.PointStagingEntity
import sh.recompile.spuro.model.rawPointAdaptable.RawPointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IPointsRepository {
    fun putPointStageable(rawPointData: RawPointData)
    fun putPointStageable(rawPointDataList: List<RawPointData>): Result<Unit>
    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long>
    fun getRawPointsInTimeRange(userId: Uuid, timeRange: TimeRange): Map<String?, List<PointStagingEntity>>
    fun getLatestPointsPerBeacon(userId: Uuid): List<PointStagingEntity>
}
