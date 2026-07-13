package sh.recompile.spuro.manager

import dev.zacsweers.metro.Inject
import sh.recompile.spuro.database.model.PoiModel
import sh.recompile.spuro.repository.poisRepository.IPoisRepository
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.usersRepository.IUsersRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class PoisManager(
    private val usersRepository: IUsersRepository,
    private val pointsRepository: IPointsRepository,
    private val poisRepository: IPoisRepository,
) {
    fun putPoi(userId: Uuid, poiModel: PoiModel.New) {
        poisRepository.putPoi(userId, poiModel)
    }

    fun getPoi(userId: Uuid): List<PoiModel> {
        return poisRepository.getAllPoi(userId)
    }
}
