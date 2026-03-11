package sh.recompile.spuro.repository.pointsRepository

import kotlinx.datetime.LocalDate
import sh.recompile.spuro.database.model.PointStageable
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IPointsRepository {
    fun putPointStageable(pointStageable: PointStageable)
    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long>
}
