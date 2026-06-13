package sh.recompile.spuro.repository.pointsRepository

import kotlinx.datetime.LocalDate
import sh.recompile.spuro.extensions.time.TimeRange
import sh.recompile.spuro.model.dbModel.PointStagingEntity
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IPointsRepository {
    fun putPointStageable(extendedPointData: ExtendedPointData)
    fun putPointStageable(extendedPointDataList: List<ExtendedPointData>): Result<Unit>
    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long>
    fun getRawPointsInTimeRange(
        userId: Uuid,
        timeRange: TimeRange,
        page: Int,
        pageSize: Int,
    ): List<ExtendedPointData>
    fun getLatestPointsPerBeacon(userId: Uuid): List<PointStagingEntity>
}
