package sh.recompile.spuro.repository.poisRepository

import sh.recompile.spuro.database.model.PoiModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IPoisRepository {
    fun putPoi(userId: Uuid, poiModel: PoiModel.New): Long
    fun getAllPoi(userId: Uuid): List<PoiModel>
}

