package sh.recompile.spuro.manager

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.database.model.PoiModel
import sh.recompile.spuro.repository.poiRepository.IPoiRepository
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.userRepository.IUsersRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class PoisManager : KoinComponent {

    val usersRepository: IUsersRepository by inject()
    val pointsRepository: IPointsRepository by inject()
    val geofenceRepository: IPoiRepository by inject()

    fun putPoi(userId: Uuid, poiModel: PoiModel.New) {
        geofenceRepository.putPoi(userId, poiModel)
    }

    fun getPoi(userId: Uuid): List<PoiModel> {
        return geofenceRepository.getAllPoi(userId)
    }
}
