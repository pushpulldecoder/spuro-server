package sh.recompile.spuro.manager

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.database.model.POIModel
import sh.recompile.spuro.repository.poiRepository.IPoiRepository
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.userRepository.IUserRepository
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class PoiManager : KoinComponent {
//    !!! TODO Pluralize

    val userRepository: IUserRepository by inject()
    val pointsRepository: IPointsRepository by inject()
    val geofenceRepository: IPoiRepository by inject()

    fun putPOI(userPrincipal: UserPrincipal.Authorized, poiModel: POIModel.New) {
        geofenceRepository.putPOI(userPrincipal.userId, poiModel)
    }

    fun getPOI(userPrincipal: UserPrincipal.Authorized): List<POIModel> {
        return geofenceRepository.getAllPOI(userPrincipal.userId)
    }
}
