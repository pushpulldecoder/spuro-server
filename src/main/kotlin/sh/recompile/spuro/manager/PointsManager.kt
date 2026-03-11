package sh.recompile.spuro.manager

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.database.model.PointStageable
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.userRepository.IUserRepository
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class PointsManager : KoinComponent {
    val userRepository: IUserRepository by inject()
    val pointsRepository: IPointsRepository by inject()

    fun putPointStageable(pointStageable: PointStageable) {
        pointsRepository.putPointStageable(pointStageable)
    }

    fun getPointsCountByDate(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long> {
        return pointsRepository.getPointsCountByDate(userId, startTimestamp, endTimestamp)
    }
}
