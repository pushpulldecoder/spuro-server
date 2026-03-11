package sh.recompile.spuro.dataStructure.repository.location

import kotlinx.datetime.LocalDate
import sh.recompile.spuro.database.table.LocationStagingData
import sh.recompile.spuro.database.table.SpaceTimeData
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface LocationRepository {
    fun putLocation(userId: Uuid, locationStagingData: LocationStagingData)

    fun getAllLocation(): List<LocationStagingData>
    fun getLocationLatest(uuid: Uuid): LocationStagingData?
    fun getLocationDataBetweenTime(uuid: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): List<LocationStagingData>
    fun getLocation24Hours(uuid: Uuid): List<LocationStagingData>?
    fun getDataPointCount(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long>

    fun getDataPointByDate(userId: Uuid, date: OffsetDateTime): List<DeviceProviderLocationData>

    fun getSTPoints(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime, device: String, provider: String): List<DeviceProviderLocationData>

    fun deleteLocationStagingData(idList: List<Long>)

    fun putSTData(spaceTimeDataList: List<SpaceTimeData>)
}