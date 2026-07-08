package sh.recompile.spuro.repository.poiRepository

import sh.recompile.spuro.database.model.POIModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IPoiRepository {
    fun putPOI(userId: Uuid, poiModel: POIModel.New): Long
    fun getAllPOI(userId: Uuid): List<POIModel>
}

